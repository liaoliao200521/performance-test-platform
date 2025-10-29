package com.performance.engine.manager;

import com.performance.engine.ExecutionEngine;
import com.performance.engine.ExecutionException;
import com.performance.engine.config.ExecutionConfig;
import com.performance.engine.factory.ExecutionEngineFactory;
import com.performance.engine.jmx.JmxScriptGenerator;
import com.performance.engine.result.ExecutionResult;
import com.performance.model.LoadTestEngine;
import com.performance.model.LoadTestTask;
import com.performance.model.ScenarioConfig;
import com.performance.model.ScenarioStep;
import com.performance.model.TaskExecution;
import com.performance.service.LoadTestTaskService;
import com.performance.service.ScenarioConfigService;
import com.performance.service.ScenarioStepService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;

/**
 * 执行引擎管理器
 * 提供统一的执行管理接口，协调执行引擎、任务管理和配置服务
 */
@Service
public class ExecutionEngineManager {
    
    private static final Logger logger = LoggerFactory.getLogger(ExecutionEngineManager.class);
    
    @Autowired
    private ApplicationContext applicationContext;
    
    @Autowired
    private ExecutionEngineFactory engineFactory;
    
    @Autowired
    private ScenarioConfigService scenarioConfigService;
    
    @Autowired
    private ScenarioStepService scenarioStepService;
    
    @Autowired
    private JmxScriptGenerator jmxScriptGenerator;
    
    // 分布式执行管理器
    @Autowired(required = false)
    private DistributedExecutionManager distributedExecutionManager;
    
    // 执行状态管理
    private final Map<String, ExecutionContext> executionContexts = new ConcurrentHashMap<>();
    
    /**
     * 获取任务服务实例
     * 通过ApplicationContext获取，避免循环依赖
     */
    private LoadTestTaskService getTaskService() {
        return applicationContext.getBean(LoadTestTaskService.class);
    }
    
    /**
     * 启动任务执行
     */
    public String startTaskExecution(Long taskId, String executor) throws ExecutionException {
        logger.info("Starting task execution: {} by {}", taskId, executor);
        
        try {
            // 获取任务信息
            Optional<LoadTestTask> taskOpt = getTaskService().findById(taskId);
            if (!taskOpt.isPresent()) {
                throw new ExecutionException("TASK_NOT_FOUND", 
                        "Task not found: " + taskId);
            }
            
            LoadTestTask task = taskOpt.get();
            
            // 验证任务状态
            if (task.getStatus() != LoadTestTask.TaskStatus.PENDING && 
                task.getStatus() != LoadTestTask.TaskStatus.READY) {
                throw new ExecutionException("INVALID_TASK_STATUS", 
                        "Task is not in executable state: " + task.getStatus());
            }
            
            // 构建执行配置
            ExecutionConfig config = buildExecutionConfig(task);
            
            // 验证执行配置
            if (!config.isValid()) {
                logger.error("Invalid execution configuration: {}", config);
                throw new ExecutionException("INVALID_EXECUTION_CONFIG", 
                        "Invalid execution configuration: " + config);
            }
            
            // 检查是否启用分布式执行
            if (config.isEnableDistributedExecution() && distributedExecutionManager != null) {
                // 使用分布式执行
                logger.info("Using distributed execution for task: {}", taskId);
                String executionId = distributedExecutionManager.startDistributedExecution(config);
                
                // 创建执行上下文
                ExecutionContext context = new ExecutionContext();
                context.setExecutionId(executionId);
                context.setTaskId(taskId);
                context.setEngine(null); // 分布式执行不使用单个引擎
                context.setConfig(config);
                context.setStartTime(LocalDateTime.now());
                context.setExecutor(executor);
                
                executionContexts.put(executionId, context);
                
                // 异步监控执行
                monitorDistributedExecutionAsync(executionId);
                
                logger.info("Distributed task execution started successfully: {} -> {}", taskId, executionId);
                return executionId;
            } else {
                // 使用传统执行方式
                return startTraditionalExecution(taskId, executor, task, config);
            }
            
        } catch (Exception e) {
            logger.error("Failed to start task execution: {}", taskId, e);
            
            // 更新任务状态为失败
            try {
                getTaskService().failTask(taskId, e.getMessage());
            } catch (Exception updateError) {
                logger.error("Failed to update task status to failed", updateError);
            }
            
            if (e instanceof ExecutionException) {
                throw e;
            } else {
                throw new ExecutionException("EXECUTION_START_FAILED", 
                        "Failed to start execution", e);
            }
        }
    }
    
    /**
     * 启动传统执行方式
     */
    private String startTraditionalExecution(Long taskId, String executor, LoadTestTask task, ExecutionConfig config) throws ExecutionException {
        // 获取执行引擎
        LoadTestEngine engineType = task.getLoadTestEngine();
        if (engineType == null) {
            // 自动选择引擎
            engineType = selectOptimalEngine(config);
            task.setLoadTestEngine(engineType);
        }
        
        // 检查引擎是否可用，如果不可用则尝试选择其他可用引擎
        if (!engineFactory.isEngineAvailable(engineType)) {
            logger.warn("Engine {} is not available, trying to select alternative engine", engineType);
            Set<LoadTestEngine> availableEngines = engineFactory.getAvailableEngines();
            if (!availableEngines.isEmpty()) {
                // 选择第一个可用的引擎
                engineType = availableEngines.iterator().next();
                logger.info("Selected alternative engine: {}", engineType);
                task.setLoadTestEngine(engineType);
            } else {
                throw new ExecutionException("NO_AVAILABLE_ENGINES", 
                        "No available execution engines found");
            }
        }
        
        ExecutionEngine engine = engineFactory.getEngine(engineType);
        
        // 准备执行环境
        engine.prepare(config);
        
        // 更新任务状态为RUNNING（在这里更新状态，而不是在startTask方法中）
        task.setStatus(LoadTestTask.TaskStatus.RUNNING);
        task.setExecutor(executor);
        if (task.getActualStartTime() == null) {
            task.setActualStartTime(LocalDateTime.now());
        }
        task = getTaskService().updateTask(taskId, task); // 保存更新后的任务状态
        
        // 启动执行
        String executionId = engine.startExecution(config);
        
        // 创建执行上下文
        ExecutionContext context = new ExecutionContext();
        context.setExecutionId(executionId);
        context.setTaskId(taskId);
        context.setEngine(engine);
        context.setConfig(config);
        context.setStartTime(LocalDateTime.now());
        context.setExecutor(executor);
        
        executionContexts.put(executionId, context);
        
        // 异步监控执行
        monitorExecutionAsync(executionId);
        
        logger.info("Task execution started successfully: {} -> {}", taskId, executionId);
        return executionId;
    }
    
    /**
     * 停止任务执行
     */
    public void stopTaskExecution(String executionId) throws ExecutionException {
        logger.info("Stopping task execution: {}", executionId);
        
        ExecutionContext context = executionContexts.get(executionId);
        if (context == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        
        try {
            // 检查是否为分布式执行
            if (context.getEngine() == null && distributedExecutionManager != null) {
                // 分布式执行
                distributedExecutionManager.stopDistributedExecution(executionId);
            } else {
                // 传统执行
                context.getEngine().stopExecution(executionId);
            }
            
            // 更新任务状态
            getTaskService().completeTask(context.getTaskId(), null);
            
            // 清理执行上下文
            executionContexts.remove(executionId);
            
            logger.info("Task execution stopped successfully: {}", executionId);
            
        } catch (Exception e) {
            logger.error("Failed to stop task execution: {}", executionId, e);
            
            // 标记任务为失败
            try {
                getTaskService().failTask(context.getTaskId(), e.getMessage());
            } catch (Exception updateError) {
                logger.error("Failed to update task status", updateError);
            }
            
            throw new ExecutionException("EXECUTION_STOP_FAILED", 
                    "Failed to stop execution", executionId, e);
        }
    }
    
    /**
     * 暂停任务执行
     */
    public void pauseTaskExecution(String executionId) throws ExecutionException {
        logger.info("Pausing task execution: {}", executionId);
        
        ExecutionContext context = executionContexts.get(executionId);
        if (context == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        
        try {
            context.getEngine().pauseExecution(executionId);
            getTaskService().pauseTask(context.getTaskId());
            
            logger.info("Task execution paused successfully: {}", executionId);
            
        } catch (Exception e) {
            logger.error("Failed to pause task execution: {}", executionId, e);
            throw new ExecutionException("EXECUTION_PAUSE_FAILED", 
                    "Failed to pause execution", executionId, e);
        }
    }
    
    /**
     * 恢复任务执行
     */
    public void resumeTaskExecution(String executionId) throws ExecutionException {
        logger.info("Resuming task execution: {}", executionId);
        
        ExecutionContext context = executionContexts.get(executionId);
        if (context == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        
        try {
            context.getEngine().resumeExecution(executionId);
            getTaskService().resumeTask(context.getTaskId());
            
            logger.info("Task execution resumed successfully: {}", executionId);
            
        } catch (Exception e) {
            logger.error("Failed to resume task execution: {}", executionId, e);
            throw new ExecutionException("EXECUTION_RESUME_FAILED", 
                    "Failed to resume execution", executionId, e);
        }
    }
    
    /**
     * 获取执行状态
     */
    public ExecutionEngine.ExecutionStatus getExecutionStatus(String executionId) throws ExecutionException {
        ExecutionContext context = executionContexts.get(executionId);
        if (context == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        
        // 检查是否为分布式执行
        if (context.getEngine() == null && distributedExecutionManager != null) {
            // 分布式执行
            return distributedExecutionManager.getExecutionStatus(executionId);
        } else {
            // 传统执行
            return context.getEngine().getExecutionStatus(executionId);
        }
    }
    
    /**
     * 获取执行进度
     */
    public ExecutionEngine.ExecutionProgress getExecutionProgress(String executionId) throws ExecutionException {
        ExecutionContext context = executionContexts.get(executionId);
        if (context == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        
        // 检查是否为分布式执行
        if (context.getEngine() == null && distributedExecutionManager != null) {
            // 分布式执行
            return distributedExecutionManager.getExecutionProgress(executionId);
        } else {
            // 传统执行
            return context.getEngine().getExecutionProgress(executionId);
        }
    }
    
    /**
     * 获取实时指标
     */
    public ExecutionEngine.ExecutionMetrics getRealtimeMetrics(String executionId) throws ExecutionException {
        ExecutionContext context = executionContexts.get(executionId);
        if (context == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        
        // 检查是否为分布式执行
        if (context.getEngine() == null) {
            // 对于分布式执行，暂时返回空指标
            return new ExecutionEngine.ExecutionMetrics();
        } else {
            // 传统执行
            return context.getEngine().getRealtimeMetrics(executionId);
        }
    }
    
    /**
     * 获取执行结果
     */
    public ExecutionResult getExecutionResult(String executionId) throws ExecutionException {
        ExecutionContext context = executionContexts.get(executionId);
        if (context == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        
        // 检查是否为分布式执行
        if (context.getEngine() == null && distributedExecutionManager != null) {
            // 分布式执行
            Object result = distributedExecutionManager.getExecutionResult(executionId);
            if (result instanceof ExecutionResult) {
                return (ExecutionResult) result;
            } else {
                // 如果不是ExecutionResult类型，创建一个新的
                ExecutionResult executionResult = new ExecutionResult(executionId, context.getConfig().getTaskId());
                executionResult.setStatus(ExecutionEngine.ExecutionStatus.COMPLETED);
                return executionResult;
            }
        } else {
            // 传统执行
            return context.getEngine().getExecutionResult(executionId);
        }
    }
    
    /**
     * 获取所有活动的执行
     */
    public Map<String, ExecutionSummary> getActiveExecutions() {
        Map<String, ExecutionSummary> activeExecutions = new HashMap<>();
        
        for (Map.Entry<String, ExecutionContext> entry : executionContexts.entrySet()) {
            String executionId = entry.getKey();
            ExecutionContext context = entry.getValue();
            
            try {
                ExecutionSummary summary = new ExecutionSummary();
                summary.setExecutionId(executionId);
                summary.setTaskId(context.getTaskId());
                summary.setEngineType(context.getEngine().getEngineType());
                summary.setStatus(context.getEngine().getExecutionStatus(executionId));
                summary.setStartTime(context.getStartTime());
                summary.setExecutor(context.getExecutor());
                
                activeExecutions.put(executionId, summary);
                
            } catch (Exception e) {
                logger.warn("Failed to get status for execution: {}", executionId, e);
            }
        }
        
        return activeExecutions;
    }
    
    /**
     * 清理已完成的执行
     */
    public void cleanupCompletedExecutions() {
        logger.info("Cleaning up completed executions");
        
        Iterator<Map.Entry<String, ExecutionContext>> iterator = executionContexts.entrySet().iterator();
        int cleanedCount = 0;
        
        while (iterator.hasNext()) {
            Map.Entry<String, ExecutionContext> entry = iterator.next();
            String executionId = entry.getKey();
            ExecutionContext context = entry.getValue();
            
            try {
                ExecutionEngine.ExecutionStatus status = context.getEngine().getExecutionStatus(executionId);
                
                if (status == ExecutionEngine.ExecutionStatus.COMPLETED ||
                    status == ExecutionEngine.ExecutionStatus.FAILED ||
                    status == ExecutionEngine.ExecutionStatus.CANCELLED) {
                    
                    // 清理执行环境
                    context.getEngine().cleanup(executionId);
                    iterator.remove();
                    cleanedCount++;
                    
                    logger.debug("Cleaned up execution: {} with status: {}", executionId, status);
                }
                
            } catch (Exception e) {
                logger.error("Error cleaning up execution: {}", executionId, e);
                // 强制清理有问题的执行
                iterator.remove();
                cleanedCount++;
            }
        }
        
        logger.info("Cleaned up {} completed executions", cleanedCount);
    }
    
    // 私有辅助方法
    
    private ExecutionConfig buildExecutionConfig(LoadTestTask task) {
        ExecutionConfig config = new ExecutionConfig();
        
        // 基础配置
        config.setTaskId(task.getId() != null ? task.getId().toString() : "unknown");
        config.setTaskName(task.getName() != null ? task.getName() : "Unknown Task");
        config.setEngineType(task.getLoadTestEngine() != null ? task.getLoadTestEngine() : LoadTestEngine.JMETER);
        
        // 负载配置
        config.setConcurrentUsers(task.getConcurrentUsers() != null ? task.getConcurrentUsers() : 1);
        config.setDurationMinutes(task.getTestDuration() != null ? task.getTestDuration() : 5);
        config.setRampUpMinutes(task.getRampUpTime() != null ? task.getRampUpTime() : 1);
        
        // 性能目标
        if (task.getTargetThroughput() != null) {
            config.setTargetThroughput(task.getTargetThroughput().doubleValue());
        }
        if (task.getMaxResponseTime() != null) {
            config.setMaxResponseTime(task.getMaxResponseTime().doubleValue());
        }
        
        // 脚本配置 - 优先使用任务中的脚本，如果没有则尝试生成
        String testScripts = task.getTestScripts();
        if (testScripts == null || testScripts.trim().isEmpty()) {
            // 尝试根据场景配置生成JMX脚本
            testScripts = generateJmxScriptFromScenario(task);
        }
        
        // 如果仍然没有脚本内容，则使用默认脚本
        if (testScripts == null || testScripts.trim().isEmpty()) {
            testScripts = generateDefaultJmxScript(task);
        }
        
        config.setTestScriptContent(testScripts);
        
        // 环境配置
        config.setTargetEnvironment(task.getTestEnvironment());
        
        logger.debug("Built execution config: {}", config);
        
        return config;
    }
    
    /**
     * 根据场景配置生成JMX脚本
     */
    private String generateJmxScriptFromScenario(LoadTestTask task) {
        try {
            // 检查是否有场景配置
            if (task.getScenarioConfig() == null && task.getScenarioConfigId() == null) {
                logger.debug("No scenario config found for task: {}", task.getId());
                return null;
            }
            
            // 获取场景配置
            ScenarioConfig scenarioConfig;
            if (task.getScenarioConfig() != null) {
                scenarioConfig = task.getScenarioConfig();
            } else {
                Optional<ScenarioConfig> configOpt = scenarioConfigService.getScenarioConfigById(task.getScenarioConfigId());
                if (!configOpt.isPresent()) {
                    logger.warn("Scenario config not found: {}", task.getScenarioConfigId());
                    return null;
                }
                scenarioConfig = configOpt.get();
            }
            
            // 获取场景步骤
            List<ScenarioStep> steps = scenarioStepService.getStepsByScenarioConfigId(scenarioConfig.getId());
            if (steps.isEmpty()) {
                logger.warn("No steps found for scenario config: {}", scenarioConfig.getId());
                return null;
            }
            
            // 生成JMX脚本
            String jmxScript = jmxScriptGenerator.generateJmxScript(scenarioConfig, steps);
            logger.info("Generated JMX script from scenario config: {}", scenarioConfig.getId());
            return jmxScript;
            
        } catch (Exception e) {
            logger.error("Failed to generate JMX script from scenario config", e);
            return null;
        }
    }
    
    /**
     * 生成默认的JMX脚本内容
     */
    private String generateDefaultJmxScript(LoadTestTask task) {
        StringBuilder script = new StringBuilder();
        script.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        script.append("<jmeterTestPlan version=\"1.2\" properties=\"5.0\" jmeter=\"5.6.3\">\n");
        script.append("  <hashTree>\n");
        script.append("    <TestPlan guiclass=\"TestPlanGui\" testclass=\"TestPlan\" testname=\"默认测试计划\" enabled=\"true\">\n");
        script.append("      <stringProp name=\"TestPlan.comments\"></stringProp>\n");
        script.append("      <boolProp name=\"TestPlan.functional_mode\">false</boolProp>\n");
        script.append("      <boolProp name=\"TestPlan.serialize_threadgroups\">false</boolProp>\n");
        script.append("      <elementProp name=\"TestPlan.user_defined_variables\" elementType=\"Arguments\" guiclass=\"ArgumentsPanel\" testclass=\"Arguments\" testname=\"用户定义的变量\" enabled=\"true\">\n");
        script.append("        <collectionProp name=\"Arguments.arguments\"/>\n");
        script.append("      </elementProp>\n");
        script.append("      <stringProp name=\"TestPlan.user_define_classpath\"></stringProp>\n");
        script.append("    </TestPlan>\n");
        script.append("    <hashTree>\n");
        script.append("      <ThreadGroup guiclass=\"ThreadGroupGui\" testclass=\"ThreadGroup\" testname=\"默认线程组\" enabled=\"true\">\n");
        script.append("        <stringProp name=\"ThreadGroup.on_sample_error\">continue</stringProp>\n");
        script.append("        <elementProp name=\"ThreadGroup.main_controller\" elementType=\"LoopController\" guiclass=\"LoopControlPanel\" testclass=\"LoopController\" testname=\"循环控制器\" enabled=\"true\">\n");
        script.append("          <boolProp name=\"LoopController.continue_forever\">false</boolProp>\n");
        script.append("          <stringProp name=\"LoopController.loops\">1</stringProp>\n");
        script.append("        </elementProp>\n");
        script.append("        <stringProp name=\"ThreadGroup.num_threads\">${__P(threads,1)}</stringProp>\n");
        script.append("        <stringProp name=\"ThreadGroup.ramp_time\">${__P(rampup,1)}</stringProp>\n");
        script.append("        <boolProp name=\"ThreadGroup.scheduler\">false</boolProp>\n");
        script.append("        <stringProp name=\"ThreadGroup.duration\"></stringProp>\n");
        script.append("        <stringProp name=\"ThreadGroup.delay\"></stringProp>\n");
        script.append("        <boolProp name=\"ThreadGroup.same_user_on_next_iteration\">true</boolProp>\n");
        script.append("      </ThreadGroup>\n");
        script.append("      <hashTree>\n");
        script.append("        <HTTPSamplerProxy guiclass=\"HttpTestSampleGui\" testclass=\"HTTPSamplerProxy\" testname=\"默认HTTP请求\" enabled=\"true\">\n");
        script.append("          <elementProp name=\"HTTPsampler.Arguments\" elementType=\"Arguments\" guiclass=\"HTTPArgumentsPanel\" testclass=\"Arguments\" testname=\"用户定义的变量\" enabled=\"true\">\n");
        script.append("            <collectionProp name=\"Arguments.arguments\"/>\n");
        script.append("          </elementProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.domain\">example.com</stringProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.port\"></stringProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.protocol\">https</stringProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.contentEncoding\"></stringProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.path\">/</stringProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.method\">GET</stringProp>\n");
        script.append("          <boolProp name=\"HTTPSampler.follow_redirects\">true</boolProp>\n");
        script.append("          <boolProp name=\"HTTPSampler.auto_redirects\">false</boolProp>\n");
        script.append("          <boolProp name=\"HTTPSampler.use_keepalive\">true</boolProp>\n");
        script.append("          <boolProp name=\"HTTPSampler.DO_MULTIPART_POST\">false</boolProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.embedded_url_re\"></stringProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.connect_timeout\"></stringProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.response_timeout\"></stringProp>\n");
        script.append("        </HTTPSamplerProxy>\n");
        script.append("        <hashTree/>\n");
        script.append("      </hashTree>\n");
        script.append("    </hashTree>\n");
        script.append("  </hashTree>\n");
        script.append("</jmeterTestPlan>\n");
        
        return script.toString();
    }
    
    private LoadTestEngine selectOptimalEngine(ExecutionConfig config) {
        ExecutionEngineFactory.EngineSelectionCriteria criteria = 
                new ExecutionEngineFactory.EngineSelectionCriteria();
        
        criteria.setConcurrentUsers(config.getConcurrentUsers());
        criteria.setDurationMinutes(config.getDurationMinutes());
        criteria.setScriptType(config.getScriptType());
        
        return engineFactory.getRecommendedEngine(criteria);
    }
    
    @Async
    private void monitorExecutionAsync(String executionId) {
        logger.debug("Starting async monitoring for execution: {}", executionId);
        
        ExecutionContext context = executionContexts.get(executionId);
        if (context == null) {
            logger.warn("Execution context not found for monitoring: {}", executionId);
            return;
        }
        
        try {
            while (executionContexts.containsKey(executionId)) {
                ExecutionEngine.ExecutionStatus status = context.getEngine().getExecutionStatus(executionId);
                
                // 检查是否已完成
                if (status == ExecutionEngine.ExecutionStatus.COMPLETED) {
                    handleExecutionCompletion(executionId, context);
                    break;
                } else if (status == ExecutionEngine.ExecutionStatus.FAILED) {
                    handleExecutionFailure(executionId, context);
                    break;
                }
                
                // 等待一段时间再检查
                Thread.sleep(5000); // 5秒检查一次
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.info("Execution monitoring interrupted: {}", executionId);
        } catch (Exception e) {
            logger.error("Error monitoring execution: {}", executionId, e);
            handleExecutionFailure(executionId, context);
        }
    }
    
    /**
     * 异步监控分布式执行
     */
    @Async
    private void monitorDistributedExecutionAsync(String executionId) {
        logger.debug("Starting async monitoring for distributed execution: {}", executionId);
        
        ExecutionContext context = executionContexts.get(executionId);
        if (context == null) {
            logger.warn("Execution context not found for distributed monitoring: {}", executionId);
            return;
        }
        
        try {
            while (executionContexts.containsKey(executionId) && distributedExecutionManager != null) {
                ExecutionEngine.ExecutionStatus status = distributedExecutionManager.getExecutionStatus(executionId);
                
                // 检查是否已完成
                if (status == ExecutionEngine.ExecutionStatus.COMPLETED) {
                    handleExecutionCompletion(executionId, context);
                    break;
                } else if (status == ExecutionEngine.ExecutionStatus.FAILED) {
                    handleExecutionFailure(executionId, context);
                    break;
                }
                
                // 等待一段时间再检查
                Thread.sleep(5000); // 5秒检查一次
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.info("Distributed execution monitoring interrupted: {}", executionId);
        } catch (Exception e) {
            logger.error("Error monitoring distributed execution: {}", executionId, e);
            handleExecutionFailure(executionId, context);
        }
    }
    
    private void handleExecutionCompletion(String executionId, ExecutionContext context) {
        logger.info("Execution completed: {}", executionId);
        
        try {
            // 获取执行结果
            ExecutionResult result = context.getEngine().getExecutionResult(executionId);
            
            // 创建任务执行记录
            createTaskExecutionRecord(context, result, com.performance.model.TaskExecution.ExecutionStatus.COMPLETED);
            
            // 更新任务状态
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("totalRequests", result.getTotalRequests());
            resultData.put("successRate", result.getSuccessRate());
            resultData.put("averageResponseTime", result.getAverageResponseTime());
            resultData.put("throughput", result.getThroughput());
            
            getTaskService().completeTask(context.getTaskId(), resultData);
            
        } catch (Exception e) {
            logger.error("Error handling execution completion: {}", executionId, e);
            handleExecutionFailure(executionId, context);
        }
    }
    
    private void handleExecutionFailure(String executionId, ExecutionContext context) {
        logger.error("Execution failed: {}", executionId);
        
        try {
            // 创建任务执行记录
            createTaskExecutionRecord(context, null, com.performance.model.TaskExecution.ExecutionStatus.FAILED);
            
            getTaskService().failTask(context.getTaskId(), "Execution failed");
        } catch (Exception e) {
            logger.error("Error updating task status to failed", e);
        }
    }
    
    /**
     * 创建任务执行记录
     */
    private void createTaskExecutionRecord(ExecutionContext context, ExecutionResult result, com.performance.model.TaskExecution.ExecutionStatus status) {
        try {
            // 获取任务服务和执行记录仓库
            LoadTestTaskService taskService = getTaskService();
            Optional<LoadTestTask> taskOpt = taskService.findById(context.getTaskId());
            
            if (!taskOpt.isPresent()) {
                logger.warn("Task not found when creating execution record: {}", context.getTaskId());
                return;
            }
            
            LoadTestTask task = taskOpt.get();
            
            // 创建执行记录
            com.performance.model.TaskExecution execution = new com.performance.model.TaskExecution();
            execution.setTask(task);
            execution.setExecutionId(context.getExecutionId());
            execution.setStatus(status);
            execution.setStartTime(context.getStartTime());
            execution.setEndTime(LocalDateTime.now());
            execution.setExecutor(context.getExecutor());
            
            // 计算执行持续时间
            if (context.getStartTime() != null) {
                execution.setDurationSeconds(java.time.Duration.between(context.getStartTime(), LocalDateTime.now()).getSeconds());
            }
            
            // 设置执行结果
            if (result != null) {
                execution.setTotalRequests(result.getTotalRequests());
                execution.setSuccessfulRequests(result.getSuccessfulRequests());
                execution.setFailedRequests(result.getFailedRequests());
                execution.setAverageResponseTime(result.getAverageResponseTime());
                execution.setMinResponseTime(result.getMinResponseTime());
                execution.setMaxResponseTime(result.getMaxResponseTime());
                execution.setThroughput(result.getThroughput());
                execution.setErrorRate(result.getErrorRate());
            }
            
            // 保存执行记录
            com.performance.model.TaskExecution savedExecution = taskService.createTaskExecution(execution);
            logger.info("Created task execution record: {}", savedExecution.getId());
            
        } catch (Exception e) {
            logger.error("Failed to create task execution record", e);
        }
    }
    
    /**
     * 执行上下文内部类
     */
    private static class ExecutionContext {
        private String executionId;
        private Long taskId;
        private ExecutionEngine engine;
        private ExecutionConfig config;
        private LocalDateTime startTime;
        private String executor;
        
        // Getters and Setters
        public String getExecutionId() {
            return executionId;
        }
        
        public void setExecutionId(String executionId) {
            this.executionId = executionId;
        }
        
        public Long getTaskId() {
            return taskId;
        }
        
        public void setTaskId(Long taskId) {
            this.taskId = taskId;
        }
        
        public ExecutionEngine getEngine() {
            return engine;
        }
        
        public void setEngine(ExecutionEngine engine) {
            this.engine = engine;
        }
        
        public ExecutionConfig getConfig() {
            return config;
        }
        
        public void setConfig(ExecutionConfig config) {
            this.config = config;
        }
        
        public LocalDateTime getStartTime() {
            return startTime;
        }
        
        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }
        
        public String getExecutor() {
            return executor;
        }
        
        public void setExecutor(String executor) {
            this.executor = executor;
        }
    }
    
    /**
     * 执行摘要内部类
     */
    public static class ExecutionSummary {
        private String executionId;
        private Long taskId;
        private LoadTestEngine engineType;
        private ExecutionEngine.ExecutionStatus status;
        private LocalDateTime startTime;
        private String executor;
        
        // Getters and Setters
        public String getExecutionId() {
            return executionId;
        }
        
        public void setExecutionId(String executionId) {
            this.executionId = executionId;
        }
        
        public Long getTaskId() {
            return taskId;
        }
        
        public void setTaskId(Long taskId) {
            this.taskId = taskId;
        }
        
        public LoadTestEngine getEngineType() {
            return engineType;
        }
        
        public void setEngineType(LoadTestEngine engineType) {
            this.engineType = engineType;
        }
        
        public ExecutionEngine.ExecutionStatus getStatus() {
            return status;
        }
        
        public void setStatus(ExecutionEngine.ExecutionStatus status) {
            this.status = status;
        }
        
        public LocalDateTime getStartTime() {
            return startTime;
        }
        
        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }
        
        public String getExecutor() {
            return executor;
        }
        
        public void setExecutor(String executor) {
            this.executor = executor;
        }
    }
}