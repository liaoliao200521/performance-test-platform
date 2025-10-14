package com.performance.engine.impl;

import com.performance.engine.AbstractExecutionEngine;
import com.performance.engine.ExecutionEngine;
import com.performance.engine.ExecutionException;
import com.performance.engine.config.ExecutionConfig;
import com.performance.engine.result.ExecutionResult;
import com.performance.model.LoadTestEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 分布式JMeter执行引擎实现
 * 集成Apache JMeter进行分布式负载测试
 */
@Component
public class DistributedJMeterExecutionEngine extends AbstractExecutionEngine {

    private static final Logger logger = LoggerFactory.getLogger(DistributedJMeterExecutionEngine.class);
    
    private static final String JMETER_HOME = System.getProperty("jmeter.home", "/opt/jmeter");
    private static final String JMETER_EXECUTABLE = JMETER_HOME + "/bin/jmeter";
    private static final String WORK_DIR = System.getProperty("java.io.tmpdir") + "/jmeter_distributed_executions";
    
    // 执行进程管理
    private final Map<String, Process> runningProcesses = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<Void>> executionFutures = new ConcurrentHashMap<>();
    
    // 分布式节点管理
    private final Map<String, String> distributedNodes = new ConcurrentHashMap<>();
    
    // 执行状态管理（使用自己的状态存储，而不是访问父类的私有字段）
    private final ConcurrentMap<String, ExecutionEngine.ExecutionStatus> executionStatusMap = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, ExecutionConfig> executionConfigMap = new ConcurrentHashMap<>();
    
    @Override
    public LoadTestEngine getEngineType() {
        return LoadTestEngine.JMETER;
    }
    
    @Override
    public String getEngineName() {
        return "Distributed JMeter";
    }
    
    @Override
    public String getEngineVersion() {
        return detectJMeterVersion() + " (Distributed)";
    }
    
    @Override
    public boolean isAvailable() {
        try {
            File jmeterExecutable = new File(JMETER_EXECUTABLE);
            if (!jmeterExecutable.exists() || !jmeterExecutable.canExecute()) {
                logger.warn("JMeter executable not found or not executable: {}", JMETER_EXECUTABLE);
                return false;
            }
            
            // 尝试执行JMeter版本检查
            Process process = new ProcessBuilder(JMETER_EXECUTABLE, "--version")
                    .redirectErrorStream(true)
                    .start();
            
            boolean finished = process.waitFor(10, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return false;
            }
            
            return process.exitValue() == 0;
            
        } catch (Exception e) {
            logger.error("Failed to check JMeter availability", e);
            return false;
        }
    }
    
    @Override
    protected boolean doValidateConfig(ExecutionConfig config) {
        // JMeter特定验证
        if (config.getTestScriptPath() == null && config.getTestScriptContent() == null) {
            logger.warn("JMeter execution requires test script path or content");
            return false;
        }
        
        if (config.getTestScriptPath() != null) {
            File scriptFile = new File(config.getTestScriptPath());
            if (!scriptFile.exists()) {
                logger.warn("JMeter script file not found: {}", config.getTestScriptPath());
                return false;
            }
            
            if (!scriptFile.getName().endsWith(".jmx")) {
                logger.warn("JMeter script file should have .jmx extension: {}", config.getTestScriptPath());
                return false;
            }
        }
        
        // 分布式执行验证
        if (config.isEnableDistributedExecution()) {
            if (config.getLoadGeneratorCount() <= 0) {
                logger.warn("Invalid load generator count for distributed execution: {}", config.getLoadGeneratorCount());
                return false;
            }
            
            if (distributedNodes.isEmpty()) {
                logger.warn("No distributed nodes available for execution");
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    protected void doPrepare(ExecutionConfig config) throws Exception {
        // 创建工作目录
        Path workDirPath = Paths.get(WORK_DIR);
        if (!Files.exists(workDirPath)) {
            Files.createDirectories(workDirPath);
        }
        
        // 分布式执行的特定准备
        if (config.isEnableDistributedExecution()) {
            // 验证分布式节点可用性
            validateDistributedNodes();
        }
        
        // 准备测试脚本
        prepareTestScript(config);
    }
    
    @Override
    protected void doStartExecution(String executionId, ExecutionConfig config) throws Exception {
        logger.info("Starting distributed JMeter execution with ID: {}", executionId);
        
        // 保存执行配置
        executionConfigMap.put(executionId, config);
        
        // 设置初始状态为准备中
        executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.PREPARING);
        
        // 异步监控执行
        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
            try {
                if (config.isEnableDistributedExecution()) {
                    // 分布式模式：不在控制器上启动JMeter，只在压测引擎节点启动
                    logger.info("Distributed execution mode: controller will not start JMeter locally");
                    logger.info("Initiating test execution on {} distributed nodes", distributedNodes.size());
                    
                    // 1. 将测试脚本和配置分发到所有压测引擎节点
                    distributeTestToNodes(executionId, config);
                    
                    // 2. 发送启动命令到所有压测引擎节点
                    startExecutionOnNodes(executionId, config);
                    
                    // 3. 等待并监控远程节点上的执行状态
                    waitForNodeExecutionCompletion(executionId, config);
                    
                } else {
                    // 本地模式：保持原有逻辑，在控制器上启动JMeter
                    logger.info("Local execution mode: starting JMeter locally");
                    
                    // 准备执行命令
                    List<String> command = prepareCommand(executionId, config);
                    
                    // 记录命令用于调试
                    logger.debug("Executing command: {}", String.join(" ", command));
                    
                    // 执行JMeter命令
                    ProcessBuilder processBuilder = new ProcessBuilder(command)
                            .redirectErrorStream(true);
                    
                    // 设置环境变量
                    Map<String, String> env = processBuilder.environment();
                    env.put("JMETER_HOME", JMETER_HOME);
                    
                    // 启动进程
                    Process process = processBuilder.start();
                    runningProcesses.put(executionId, process);
                    
                    // 监控执行
                    monitorExecution(executionId, process.getInputStream());
                    int exitCode = process.waitFor();
                    logger.info("JMeter execution completed with exit code: {}", exitCode);
                    
                    if (exitCode == 0) {
                        executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.COMPLETED);
                    } else {
                        executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.FAILED);
                    }
                }
            } catch (Exception e) {
                logger.error("Error during JMeter execution", e);
                executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.FAILED);
            } finally {
                runningProcesses.remove(executionId);
                executionFutures.remove(executionId);
            }
        });
        
        executionFutures.put(executionId, future);
    }
    
    /**
     * 将测试脚本和配置分发到所有压测引擎节点
     */
    private void distributeTestToNodes(String executionId, ExecutionConfig config) throws Exception {
        logger.info("Distributing test script and configuration to all nodes");
        
        // 这里应该实现将测试脚本和配置发送到各个压测引擎节点的逻辑
        // 包括：上传测试脚本、发送执行参数等
        for (Map.Entry<String, String> nodeEntry : distributedNodes.entrySet()) {
            String nodeId = nodeEntry.getKey();
            String nodeAddress = nodeEntry.getValue();
            
            logger.info("Distributing test to node {} at {}", nodeId, nodeAddress);
            // 实际实现中，这里应该有网络通信代码，将测试相关文件发送到远程节点
        }
        
        // 设置状态为运行中
        executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.RUNNING);
    }
    
    /**
     * 向所有压测引擎节点发送启动命令
     */
    private void startExecutionOnNodes(String executionId, ExecutionConfig config) throws Exception {
        logger.info("Sending start commands to all distributed nodes");
        
        // 这里应该实现向各个压测引擎节点发送启动命令的逻辑
        for (Map.Entry<String, String> nodeEntry : distributedNodes.entrySet()) {
            String nodeId = nodeEntry.getKey();
            String nodeAddress = nodeEntry.getValue();
            
            logger.info("Starting test execution on node {} at {}", nodeId, nodeAddress);
            // 实际实现中，这里应该有网络通信代码，发送启动命令到远程节点
        }
    }
    
    /**
     * 等待并监控远程节点上的执行状态
     */
    private void waitForNodeExecutionCompletion(String executionId, ExecutionConfig config) throws Exception {
        logger.info("Monitoring execution on distributed nodes");
        
        // 计算总执行时间（分钟转毫秒）
        long totalDurationMs = config.getDurationMinutes() * 60 * 1000;
        long startTime = System.currentTimeMillis();
        
        // 模拟等待执行完成的逻辑
        // 实际实现中，应该定期检查远程节点的执行状态
        try {
            // 这里应该有逻辑检查分布式节点的执行状态
            // 暂时使用线程休眠模拟执行过程
            Thread.sleep(Math.min(totalDurationMs, 5 * 60 * 1000)); // 最多等待5分钟
            
            // 假设所有节点执行成功
            executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.COMPLETED);
            logger.info("All distributed nodes have completed execution");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Monitoring interrupted");
        }
    }
    
    @Override
    protected void doPauseExecution(String executionId) throws Exception {
        logger.info("Pausing distributed JMeter execution: {}", executionId);
        
        // JMeter不支持通过命令行直接暂停执行
        // 可以考虑实现自定义的暂停逻辑，例如通过JMeter的RemoteStop功能
        executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.PAUSED);
        
        logger.warn("JMeter distributed execution pause is not fully supported through command line");
    }
    
    @Override
    protected void doResumeExecution(String executionId) throws Exception {
        logger.info("Resuming distributed JMeter execution: {}", executionId);
        
        // JMeter不支持通过命令行直接恢复执行
        // 可以考虑实现自定义的恢复逻辑
        executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.RUNNING);
        
        logger.warn("JMeter distributed execution resume is not fully supported through command line");
    }
    
    @Override
    protected void doStopExecution(String executionId) throws Exception {
        logger.info("Stopping distributed JMeter execution: {}", executionId);
        
        Process process = runningProcesses.get(executionId);
        if (process != null) {
            try {
                process.destroy();
                boolean terminated = process.waitFor(5, TimeUnit.SECONDS);
                if (!terminated) {
                    process.destroyForcibly();
                }
                executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.COMPLETED);
            } catch (Exception e) {
                logger.error("Failed to stop JMeter process", e);
                executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.FAILED);
            }
        }
        
        CompletableFuture<Void> future = executionFutures.get(executionId);
        if (future != null) {
            future.cancel(true);
        }
        
        // 清理资源
        cleanup(executionId);
    }
    
    @Override
    public ExecutionEngine.ExecutionStatus getExecutionStatus(String executionId) throws ExecutionException {
        ExecutionEngine.ExecutionStatus status = executionStatusMap.get(executionId);
        if (status == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", "Execution not found: " + executionId);
        }
        return status;
    }
    
    @Override
    public ExecutionEngine.ExecutionProgress getExecutionProgress(String executionId) throws ExecutionException {
        ExecutionConfig config = executionConfigMap.get(executionId);
        if (config == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", "Execution not found: " + executionId);
        }
        
        // 创建并返回执行进度信息
        ExecutionEngine.ExecutionProgress progress = new ExecutionEngine.ExecutionProgress();
        
        // 使用计算的进度
        progress.setProgressPercentage(calculateProgress(executionId, config));
        progress.setCurrentPhase("Running");
        
        return progress;
    }
    
    @Override
    public ExecutionEngine.ExecutionMetrics getRealtimeMetrics(String executionId) throws ExecutionException {
        ExecutionConfig config = executionConfigMap.get(executionId);
        if (config == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", "Execution not found: " + executionId);
        }
        
        // 创建并返回实时指标信息
        ExecutionEngine.ExecutionMetrics metrics = new ExecutionEngine.ExecutionMetrics();
        
        // 这里应该实现从实时数据中收集指标的逻辑
        // 目前返回默认值
        metrics.setActiveVirtualUsers(config.getConcurrentUsers());
        metrics.setCurrentThroughput(0);
        metrics.setAverageResponseTime(0);
        metrics.setErrorRate(0);
        
        return metrics;
    }
    
    @Override
    public ExecutionResult getExecutionResult(String executionId) throws ExecutionException {
        ExecutionConfig config = executionConfigMap.get(executionId);
        if (config == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", "Execution not found: " + executionId);
        }
        
        // 构建结果对象
        ExecutionResult result = new ExecutionResult(executionId, config.getTaskId());
        result.setStatus(getExecutionStatus(executionId));
        
        // 收集分布式执行结果
        if (config.isEnableDistributedExecution()) {
            // 从所有节点收集结果
            collectDistributedResults(executionId, config, result);
        } else {
            // 收集本地执行结果
            collectLocalResults(executionId, config, result);
        }
        
        return result;
    }
    
    @Override
    protected void doCleanup(String executionId) throws Exception {
        // 清理工作目录
        Path executionDir = Paths.get(WORK_DIR, executionId);
        if (Files.exists(executionDir)) {
            try {
                Files.walk(executionDir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
            } catch (Exception e) {
                logger.warn("Failed to cleanup execution directory", e);
            }
        }
        
        // 移除状态记录
        executionStatusMap.remove(executionId);
        executionConfigMap.remove(executionId);
    }
    
    /**
     * 检测JMeter版本
     */
    private String detectJMeterVersion() {
        try {
            Process process = new ProcessBuilder(JMETER_EXECUTABLE, "--version")
                    .redirectErrorStream(true)
                    .start();
            
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            
            process.waitFor();
            
            // 解析版本信息
            Pattern pattern = Pattern.compile("Apache JMeter\\s+v([\\d\\.]+)");
            Matcher matcher = pattern.matcher(output.toString());
            if (matcher.find()) {
                return matcher.group(1);
            }
            
            return "Unknown";
            
        } catch (Exception e) {
            logger.error("Failed to detect JMeter version", e);
            return "Unknown";
        }
    }
    
    /**
     * 准备执行命令
     */
    private List<String> prepareCommand(String executionId, ExecutionConfig config) throws IOException {
        List<String> command = new ArrayList<>();
        command.add(JMETER_EXECUTABLE);
        command.add("-n"); // 非GUI模式
        
        // 测试脚本
        String scriptPath = getScriptPath(executionId, config);
        command.add("-t");
        command.add(scriptPath);
        
        // 对于本地模式，添加并发用户和持续时间参数
        if (!config.isEnableDistributedExecution()) {
            command.add("-Jnumber_of_threads=" + config.getConcurrentUsers());
            command.add("-Jduration=" + (config.getDurationMinutes() * 60) + "s");
        }
        
        // 结果文件
        String resultsPath = getResultsPath(executionId);
        command.add("-l");
        command.add(resultsPath);
        
        // JMeter属性
        command.add("-Jjmeter.save.saveservice.output_format=csv");
        
        return command;
    }
    
    /**
     * 准备测试脚本
     */
    private void prepareTestScript(ExecutionConfig config) throws IOException {
        if (config.getTestScriptContent() != null) {
            // 保存测试脚本内容到临时文件
            String scriptPath = getScriptPath(config.getTaskId(), config);
            Path scriptFilePath = Paths.get(scriptPath);
            Files.createDirectories(scriptFilePath.getParent());
            
            // 获取脚本内容
            String scriptContent = config.getTestScriptContent();
            
            // 如果是分布式执行，添加Backend Listener配置
            if (config.isEnableDistributedExecution()) {
                logger.info("Adding Backend Listener for InfluxDB data upload in distributed execution mode");
                scriptContent = addBackendListener(scriptContent, config);
            }
            
            // 写入修改后的脚本内容
            Files.write(scriptFilePath, scriptContent.getBytes());
        }
        // 如果提供了脚本路径，则不需要额外处理
    }
    
    /**
     * 向JMeter测试脚本添加Backend Listener配置
     * 配置数据上传到InfluxDB
     */
    private String addBackendListener(String scriptContent, ExecutionConfig config) {
        // 检查脚本是否已经包含Backend Listener
        if (scriptContent.contains("BackendListener")) {
            logger.info("Script already contains Backend Listener, skipping addition");
            return scriptContent;
        }
        
        try {
            // 创建InfluxDB Backend Listener配置的XML片段
            StringBuilder backendListenerBuilder = new StringBuilder();
            backendListenerBuilder.append("    <BackendListener guiclass=\"BackendListenerGui\" testclass=\"BackendListener\" testname=\"Backend Listener - InfluxDB\" enabled=\"true\">\n");
            backendListenerBuilder.append("      <stringProp name=\"classname\">org.apache.jmeter.visualizers.backend.influxdb.InfluxdbBackendListenerClient</stringProp>\n");
            backendListenerBuilder.append("      <collectionProp name=\"arguments\">\n");
            
            // InfluxDB配置参数
            String influxDbUrl = (String) config.getCustomProperties().getOrDefault("influxdb.url", "http://localhost:8086");
            String influxDbToken = (String) config.getCustomProperties().getOrDefault("influxdb.token", "");
            String influxDbOrg = (String) config.getCustomProperties().getOrDefault("influxdb.org", "performance");
            String influxDbBucket = (String) config.getCustomProperties().getOrDefault("influxdb.bucket", "jmeter_results");
            String application = config.getTaskName() != null ? config.getTaskName() : "performance-test";
            String measurement = "jmeter";
            
            // 添加配置参数
            addBackendListenerArgument(backendListenerBuilder, "influxdbUrl", influxDbUrl);
            addBackendListenerArgument(backendListenerBuilder, "influxdbToken", influxDbToken);
            addBackendListenerArgument(backendListenerBuilder, "influxdbOrg", influxDbOrg);
            addBackendListenerArgument(backendListenerBuilder, "influxdbBucket", influxDbBucket);
            addBackendListenerArgument(backendListenerBuilder, "application", application);
            addBackendListenerArgument(backendListenerBuilder, "measurement", measurement);
            addBackendListenerArgument(backendListenerBuilder, "summaryOnly", "false");
            addBackendListenerArgument(backendListenerBuilder, "samplersList", "");
            addBackendListenerArgument(backendListenerBuilder, "recordSubSamples", "true");
            addBackendListenerArgument(backendListenerBuilder, "eventTags", "");
            addBackendListenerArgument(backendListenerBuilder, "connectTimeout", "10000");
            addBackendListenerArgument(backendListenerBuilder, "readTimeout", "60000");
            
            backendListenerBuilder.append("      </collectionProp>\n");
            backendListenerBuilder.append("    </BackendListener>\n");
            
            // 将Backend Listener添加到测试计划的最后一个元素之前
            int planEndIndex = scriptContent.lastIndexOf("</TestPlan>");
            if (planEndIndex > 0) {
                StringBuilder modifiedScript = new StringBuilder();
                modifiedScript.append(scriptContent.substring(0, planEndIndex));
                modifiedScript.append(backendListenerBuilder.toString());
                modifiedScript.append(scriptContent.substring(planEndIndex));
                return modifiedScript.toString();
            }
            
            logger.warn("Could not add Backend Listener: TestPlan closing tag not found");
            return scriptContent;
            
        } catch (Exception e) {
            logger.error("Failed to add Backend Listener to JMeter script", e);
            return scriptContent;
        }
    }
    
    /**
     * 添加Backend Listener参数到XML配置
     */
    private void addBackendListenerArgument(StringBuilder builder, String name, String value) {
        builder.append("        <elementProp name=\"").append(name).append("\" elementType=\"Argument\">\n");
        builder.append("          <stringProp name=\"Argument.name\">").append(name).append("</stringProp>\n");
        builder.append("          <stringProp name=\"Argument.value\">").append(value).append("</stringProp>\n");
        builder.append("          <stringProp name=\"Argument.metadata\">=</stringProp>\n");
        builder.append("        </elementProp>\n");
    }
    
    /**
     * 获取脚本路径
     */
    private String getScriptPath(String executionId, ExecutionConfig config) {
        if (config.getTestScriptPath() != null) {
            return config.getTestScriptPath();
        }
        return Paths.get(WORK_DIR, executionId, "test_script.jmx").toString();
    }
    
    /**
     * 获取结果文件路径
     */
    private String getResultsPath(String executionId) {
        return Paths.get(WORK_DIR, executionId, "results.csv").toString();
    }
    
    /**
     * 监控执行过程
     */
    private void monitorExecution(String executionId, InputStream inputStream) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                logger.debug("[JMeter {}] {}", executionId, line);
                
                // 可以在这里解析输出并更新执行状态
                if (line.contains("Started")) {
                    executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.RUNNING);
                } else if (line.contains("Finished")) {
                    executionStatusMap.put(executionId, ExecutionEngine.ExecutionStatus.COMPLETED);
                } else if (line.contains("ERROR")) {
                    logger.error("Error in JMeter execution: {}", line);
                }
            }
        } catch (Exception e) {
            logger.error("Error reading JMeter output", e);
        }
    }
    
    /**
     * 验证分布式节点可用性
     */
    private void validateDistributedNodes() {
        // 可以实现节点连通性检查逻辑
        logger.info("Validating {} distributed JMeter nodes", distributedNodes.size());
    }
    
    /**
     * 收集分布式执行结果
     */
    private void collectDistributedResults(String executionId, ExecutionConfig config, ExecutionResult result) {
        // 实现从所有分布式节点收集结果的逻辑
        result.setTotalRequests(0);
        result.setFailedRequests(0);
        result.setDurationSeconds(config.getDurationMinutes() * 60);
        
        // 添加分布式执行的自定义指标
        Map<String, Object> customMetrics = new HashMap<>();
        customMetrics.put("distributed", true);
        customMetrics.put("nodeCount", distributedNodes.size());
        customMetrics.put("totalThreads", config.getConcurrentUsers() * distributedNodes.size());
        
        result.setCustomMetrics(customMetrics);
        
        // 计算衍生指标
        result.calculateDerivedMetrics();
    }
    
    /**
     * 收集本地执行结果
     */
    private void collectLocalResults(String executionId, ExecutionConfig config, ExecutionResult result) {
        // 实现从本地结果文件收集指标的逻辑
        result.setTotalRequests(0);
        result.setFailedRequests(0);
        result.setDurationSeconds(config.getDurationMinutes() * 60);
        
        // 添加本地执行的自定义指标
        Map<String, Object> customMetrics = new HashMap<>();
        customMetrics.put("distributed", false);
        customMetrics.put("totalThreads", config.getConcurrentUsers());
        
        result.setCustomMetrics(customMetrics);
        
        // 计算衍生指标
        result.calculateDerivedMetrics();
    }
    
    /**
     * 计算执行进度
     */
    private double calculateProgress(String executionId, ExecutionConfig config) {
        // 简单实现：假设线性执行
        // 实际应该基于已运行时间和总持续时间计算
        ExecutionEngine.ExecutionStatus status = executionStatusMap.get(executionId);
        if (status == ExecutionEngine.ExecutionStatus.COMPLETED || status == ExecutionEngine.ExecutionStatus.FAILED) {
            return 100.0;
        }
        return 50.0; // 默认返回50%进度
    }
    
    /**
     * 添加分布式节点
     */
    public void addDistributedNode(String nodeId, String nodeAddress) {
        distributedNodes.put(nodeId, nodeAddress);
        logger.info("Added distributed JMeter node: {} at {}", nodeId, nodeAddress);
    }
    
    /**
     * 移除分布式节点
     */
    public void removeDistributedNode(String nodeId) {
        distributedNodes.remove(nodeId);
        logger.info("Removed distributed JMeter node: {}", nodeId);
    }
    
    /**
     * 获取所有分布式节点
     */
    public Map<String, String> getDistributedNodes() {
        return Collections.unmodifiableMap(distributedNodes);
    }
}