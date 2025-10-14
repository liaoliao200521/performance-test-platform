package com.performance.engine.impl;

import com.performance.engine.AbstractExecutionEngine;
import com.performance.engine.ExecutionEngine;
import com.performance.engine.ExecutionException;
import com.performance.engine.config.ExecutionConfig;
import com.performance.engine.result.ExecutionResult;
import com.performance.model.LoadTestEngine;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 分布式K6执行引擎实现
 * 集成K6进行分布式JavaScript负载测试
 */
@Component
public class DistributedK6ExecutionEngine extends AbstractExecutionEngine {
    
    private static final String K6_EXECUTABLE = System.getProperty("k6.executable", "k6");
    private static final String WORK_DIR = System.getProperty("java.io.tmpdir") + "/k6_distributed_executions";
    
    // 执行进程管理
    private final Map<String, Process> runningProcesses = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<Void>> executionFutures = new ConcurrentHashMap<>();
    
    // 分布式节点管理
    private final Map<String, String> distributedNodes = new ConcurrentHashMap<>();
    
    @Override
    public LoadTestEngine getEngineType() {
        return LoadTestEngine.K6;
    }
    
    @Override
    public String getEngineName() {
        return "Distributed K6";
    }
    
    @Override
    public String getEngineVersion() {
        return detectK6Version() + " (Distributed)";
    }
    
    @Override
    public boolean isAvailable() {
        try {
            // 检查K6是否安装
            Process process = new ProcessBuilder(K6_EXECUTABLE, "version")
                    .redirectErrorStream(true)
                    .start();
            
            boolean finished = process.waitFor(10, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return false;
            }
            
            return process.exitValue() == 0;
            
        } catch (Exception e) {
            logger.error("Failed to check K6 availability", e);
            return false;
        }
    }
    
    @Override
    protected boolean doValidateConfig(ExecutionConfig config) {
        // K6特定验证
        if (config.getTestScriptPath() == null && config.getTestScriptContent() == null) {
            logger.warn("K6 execution requires test script path or content");
            return false;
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
        logger.info("Preparing distributed K6 execution environment for task: {}", config.getTaskId());
        
        // 创建工作目录
        Path workDirPath = Paths.get(WORK_DIR, config.getTaskId());
        Files.createDirectories(workDirPath);
        
        // 准备测试脚本
        String scriptPath = prepareTestScript(config, workDirPath);
        config.addCustomProperty("prepared_script_path", scriptPath);
        
        // 准备测试数据
        if (config.getTestDataPath() != null) {
            prepareTestData(config, workDirPath);
        }
        
        // 准备分布式执行配置
        if (config.isEnableDistributedExecution()) {
            prepareDistributedConfig(config, workDirPath);
        }
        
        logger.info("Distributed K6 execution environment prepared successfully");
    }
    
    @Override
    protected void doStartExecution(String executionId, ExecutionConfig config) throws Exception {
        logger.info("Starting distributed K6 execution: {}", executionId);
        
        String scriptPath = (String) config.getCustomProperties().get("prepared_script_path");
        Path workDirPath = Paths.get(WORK_DIR, config.getTaskId());
        
        if (config.isEnableDistributedExecution()) {
            // 启动分布式执行
            startDistributedExecution(executionId, config, scriptPath, workDirPath);
        } else {
            // 启动单机执行
            startSingleExecution(executionId, config, scriptPath, workDirPath);
        }
    }
    
    @Override
    protected void doPauseExecution(String executionId) throws Exception {
        logger.warn("K6 does not support pause operation, stopping execution instead: {}", executionId);
        doStopExecution(executionId);
    }
    
    @Override
    protected void doResumeExecution(String executionId) throws Exception {
        throw new ExecutionException("UNSUPPORTED_OPERATION", 
                "K6 does not support resume operation", executionId);
    }
    
    @Override
    protected void doStopExecution(String executionId) throws Exception {
        logger.info("Stopping distributed K6 execution: {}", executionId);
        
        Process process = runningProcesses.get(executionId);
        if (process != null && process.isAlive()) {
            // 优雅停止
            process.destroy();
            
            // 等待进程结束
            boolean finished = process.waitFor(30, TimeUnit.SECONDS);
            if (!finished) {
                logger.warn("K6 process did not stop gracefully, forcing termination: {}", executionId);
                process.destroyForcibly();
                process.waitFor(10, TimeUnit.SECONDS);
            }
        }
        
        // 取消监控任务
        CompletableFuture<Void> future = executionFutures.get(executionId);
        if (future != null) {
            future.cancel(true);
        }
    }
    
    @Override
    public ExecutionProgress getExecutionProgress(String executionId) throws ExecutionException {
        ExecutionConfig config = getExecutionConfig(executionId);
        if (config == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        
        LocalDateTime startTime = getExecutionStartTime(executionId);
        if (startTime == null) {
            return new ExecutionProgress(0.0, 0, 0, "PREPARING");
        }
        
        long elapsedSeconds = java.time.Duration.between(startTime, LocalDateTime.now()).getSeconds();
        long totalDurationSeconds = config.getTotalDurationMinutes() * 60L;
        
        double progressPercentage = Math.min(100.0, (double) elapsedSeconds / totalDurationSeconds * 100);
        long remainingSeconds = Math.max(0, totalDurationSeconds - elapsedSeconds);
        
        String currentPhase = determineCurrentPhase(elapsedSeconds, config);
        
        ExecutionProgress progress = new ExecutionProgress(
                progressPercentage, elapsedSeconds, remainingSeconds, currentPhase);
        progress.setTotalVirtualUsers(config.getConcurrentUsers());
        
        return progress;
    }
    
    @Override
    public ExecutionMetrics getRealtimeMetrics(String executionId) throws ExecutionException {
        // K6实时指标获取（从输出流解析）
        ExecutionMetrics metrics = new ExecutionMetrics();
        
        try {
            Path workDirPath = Paths.get(WORK_DIR, getExecutionConfig(executionId).getTaskId());
            Path metricsFile = workDirPath.resolve(executionId + "_metrics.json");
            
            if (Files.exists(metricsFile)) {
                parseK6Metrics(metricsFile, metrics);
            }
        } catch (Exception e) {
            logger.error("Failed to get realtime metrics for execution: {}", executionId, e);
        }
        
        return metrics;
    }
    
    @Override
    public ExecutionResult getExecutionResult(String executionId) throws ExecutionException {
        ExecutionConfig config = getExecutionConfig(executionId);
        if (config == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        
        ExecutionResult result = new ExecutionResult(executionId, config.getTaskId());
        
        try {
            Path workDirPath = Paths.get(WORK_DIR, config.getTaskId());
            
            // 解析K6输出结果
            Path summaryFile = workDirPath.resolve(executionId + "_summary.json");
            if (Files.exists(summaryFile)) {
                parseK6Summary(summaryFile, result);
            }
            
            // 解析详细指标文件
            Path metricsFile = workDirPath.resolve(executionId + "_metrics.json");
            if (Files.exists(metricsFile)) {
                parseK6DetailedMetrics(metricsFile, result);
            }
            
            result.setStatus(getExecutionStatus(executionId));
            result.calculateDerivedMetrics();
            
        } catch (Exception e) {
            logger.error("Failed to get execution result: {}", executionId, e);
            throw new ExecutionException("RESULT_PARSING_FAILED", 
                    "Failed to parse execution result", executionId, e);
        }
        
        return result;
    }
    
    @Override
    protected void doCleanup(String executionId) throws Exception {
        logger.info("Cleaning up distributed K6 execution: {}", executionId);
        
        // 移除进程引用
        runningProcesses.remove(executionId);
        executionFutures.remove(executionId);
        
        // 可选：清理临时文件
        // Path workDirPath = Paths.get(WORK_DIR, getExecutionConfig(executionId).getTaskId());
        // Files.deleteIfExists(workDirPath);
    }
    
    // 私有辅助方法
    
    private String detectK6Version() {
        try {
            Process process = new ProcessBuilder(K6_EXECUTABLE, "version")
                    .redirectErrorStream(true)
                    .start();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line = reader.readLine();
                if (line != null && line.contains("k6")) {
                    Pattern pattern = Pattern.compile("v\\d+\\.\\d+\\.\\d+");
                    Matcher matcher = pattern.matcher(line);
                    if (matcher.find()) {
                        return matcher.group();
                    }
                }
            }
            
            process.waitFor(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.debug("Failed to detect K6 version", e);
        }
        
        return "unknown";
    }
    
    private String prepareTestScript(ExecutionConfig config, Path workDirPath) throws IOException {
        String scriptFileName = config.getTaskId() + ".js";
        Path scriptPath = workDirPath.resolve(scriptFileName);
        
        if (config.getTestScriptContent() != null) {
            // 从内容创建脚本文件
            Files.write(scriptPath, config.getTestScriptContent().getBytes());
        } else if (config.getTestScriptPath() != null) {
            // 复制现有脚本文件
            Files.copy(Paths.get(config.getTestScriptPath()), scriptPath);
        }
        
        // 修改脚本中的参数
        modifyScriptParameters(scriptPath, config);
        
        return scriptPath.toString();
    }
    
    private void modifyScriptParameters(Path scriptPath, ExecutionConfig config) throws IOException {
        String content = new String(Files.readAllBytes(scriptPath));
        
        // 替换其他参数
        for (Map.Entry<String, String> param : config.getScriptParameters().entrySet()) {
            content = content.replace("${" + param.getKey() + "}", param.getValue());
        }
        
        Files.write(scriptPath, content.getBytes());
    }
    
    private void prepareTestData(ExecutionConfig config, Path workDirPath) throws IOException {
        if (config.getTestDataPath() != null) {
            Path sourceDataPath = Paths.get(config.getTestDataPath());
            if (Files.exists(sourceDataPath)) {
                Path targetDataPath = workDirPath.resolve(sourceDataPath.getFileName());
                Files.copy(sourceDataPath, targetDataPath);
            }
        }
    }
    
    private void prepareDistributedConfig(ExecutionConfig config, Path workDirPath) throws IOException {
        Path configPath = workDirPath.resolve("distributed_config.json");
        
        // 创建分布式执行配置文件
        Map<String, Object> distributedConfig = new HashMap<>();
        distributedConfig.put("nodes", new ArrayList<>(distributedNodes.keySet()));
        distributedConfig.put("loadGeneratorCount", config.getLoadGeneratorCount());
        
        // 可以添加更多分布式配置项
        if (config.getResourceRequirements() != null) {
            distributedConfig.put("resourceRequirements", config.getResourceRequirements());
        }
        
        // 将配置写入文件
        Files.write(configPath, distributedConfig.toString().getBytes());
        config.addCustomProperty("distributed_config_path", configPath.toString());
    }
    
    private void startSingleExecution(String executionId, ExecutionConfig config, String scriptPath, Path workDirPath) throws Exception {
        // 构建K6命令
        List<String> command = buildK6Command(config, scriptPath, workDirPath, executionId);
        
        logger.debug("K6 command: {}", String.join(" ", command));
        
        // 启动K6进程
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(workDirPath.toFile());
        processBuilder.redirectErrorStream(true);
        
        // 设置环境变量
        Map<String, String> env = processBuilder.environment();
        for (Map.Entry<String, String> envVar : config.getEnvironmentVariables().entrySet()) {
            env.put(envVar.getKey(), envVar.getValue());
        }
        
        Process process = processBuilder.start();
        runningProcesses.put(executionId, process);
        
        // 异步监控执行
        CompletableFuture<Void> executionFuture = CompletableFuture.runAsync(() -> {
            try {
                monitorExecution(executionId, process, config);
            } catch (Exception e) {
                logger.error("Error monitoring K6 execution: {}", executionId, e);
                updateExecutionStatus(executionId, ExecutionStatus.FAILED);
            }
        });
        
        executionFutures.put(executionId, executionFuture);
    }
    
    private void startDistributedExecution(String executionId, ExecutionConfig config, String scriptPath, Path workDirPath) throws Exception {
        // 在分布式模式下，需要协调多个节点执行
        logger.info("Starting distributed execution with {} nodes", config.getLoadGeneratorCount());
        
        // 这里应该实现分布式协调逻辑
        // 例如：将任务分发到不同的节点，收集结果等
        
        // 简化实现：在主节点上执行，模拟分布式执行
        startSingleExecution(executionId, config, scriptPath, workDirPath);
        
        // 实际实现应该：
        // 1. 将脚本和配置分发到各个节点
        // 2. 在各个节点上启动执行
        // 3. 收集各个节点的结果
        // 4. 聚合结果
    }
    
    private List<String> buildK6Command(ExecutionConfig config, String scriptPath, 
                                      Path workDirPath, String executionId) {
        List<String> command = new ArrayList<>();
        command.add(K6_EXECUTABLE);
        command.add("run");
        
        // 添加脚本路径
        command.add(scriptPath);
        
        // 添加并发用户数
        command.add("--vus");
        command.add(String.valueOf(config.getConcurrentUsers()));
        
        // 添加持续时间
        command.add("--duration");
        command.add(config.getDurationMinutes() + "m");
        
        // 添加爬坡时间
        if (config.getRampUpMinutes() > 0) {
            command.add("--ramp-up");
            command.add(config.getRampUpMinutes() + "m");
        }
        
        // 输出文件
        String outputFile = workDirPath.resolve(executionId + "_result.json").toString();
        command.add("--out");
        command.add("json=" + outputFile);
        
        // 环境变量
        for (Map.Entry<String, String> envVar : config.getEnvironmentVariables().entrySet()) {
            command.add("--env");
            command.add(envVar.getKey() + "=" + envVar.getValue());
        }
        
        return command;
    }
    
    private String determineCurrentPhase(long elapsedSeconds, ExecutionConfig config) {
        if (elapsedSeconds < config.getRampUpMinutes() * 60L) {
            return "RAMP_UP";
        } else if (elapsedSeconds < (config.getRampUpMinutes() + config.getDurationMinutes()) * 60L) {
            return "STEADY_STATE";
        } else {
            return "RAMP_DOWN";
        }
    }
    
    private void monitorExecution(String executionId, Process process, ExecutionConfig config) {
        try {
            // 读取进程输出
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logger.debug("K6 output [{}]: {}", executionId, line);
                }
            }
            
            // 等待进程结束
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                updateExecutionStatus(executionId, ExecutionStatus.COMPLETED);
            } else {
                updateExecutionStatus(executionId, ExecutionStatus.FAILED);
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            updateExecutionStatus(executionId, ExecutionStatus.CANCELLED);
        } catch (Exception e) {
            logger.error("Error monitoring K6 execution: {}", executionId, e);
            updateExecutionStatus(executionId, ExecutionStatus.FAILED);
        }
    }
    
    private void parseK6Metrics(Path metricsFile, ExecutionMetrics metrics) {
        // 解析K6指标文件
        try {
            String content = new String(Files.readAllBytes(metricsFile));
            // 简化的解析逻辑，实际实现需要根据K6输出格式进行解析
            logger.debug("Parsing K6 metrics from file: {}", metricsFile);
            // 这里应该解析实际的指标数据
        } catch (Exception e) {
            logger.error("Failed to parse K6 metrics", e);
        }
    }
    
    private void parseK6Summary(Path summaryFile, ExecutionResult result) {
        // 解析K6摘要文件
        try {
            String content = new String(Files.readAllBytes(summaryFile));
            // 简化的解析逻辑，实际实现需要根据K6输出格式进行解析
            logger.debug("Parsing K6 summary from file: {}", summaryFile);
            // 这里应该解析实际的摘要数据
        } catch (Exception e) {
            logger.error("Failed to parse K6 summary", e);
        }
    }
    
    private void parseK6DetailedMetrics(Path metricsFile, ExecutionResult result) {
        // 解析K6详细指标文件
        try {
            String content = new String(Files.readAllBytes(metricsFile));
            // 简化的解析逻辑，实际实现需要根据K6输出格式进行解析
            logger.debug("Parsing K6 detailed metrics from file: {}", metricsFile);
            // 这里应该解析实际的详细指标数据
        } catch (Exception e) {
            logger.error("Failed to parse K6 detailed metrics", e);
        }
    }
    
    // 分布式节点管理方法
    
    /**
     * 注册分布式节点
     */
    public void registerNode(String nodeId, String nodeAddress) {
        logger.info("Registering distributed node: {} at {}", nodeId, nodeAddress);
        distributedNodes.put(nodeId, nodeAddress);
    }
    
    /**
     * 注销分布式节点
     */
    public void unregisterNode(String nodeId) {
        logger.info("Unregistering distributed node: {}", nodeId);
        distributedNodes.remove(nodeId);
    }
    
    /**
     * 获取所有注册的分布式节点
     */
    public Map<String, String> getRegisteredNodes() {
        return new HashMap<>(distributedNodes);
    }
    
    /**
     * 检查节点是否可用
     */
    public boolean isNodeAvailable(String nodeId) {
        return distributedNodes.containsKey(nodeId);
    }
} 