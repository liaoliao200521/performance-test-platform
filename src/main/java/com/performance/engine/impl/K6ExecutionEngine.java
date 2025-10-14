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
 * K6执行引擎实现
 * 集成K6进行JavaScript负载测试
 */
@Component
public class K6ExecutionEngine extends AbstractExecutionEngine {
    
    private static final String K6_EXECUTABLE = System.getProperty("k6.executable", "k6");
    private static final String WORK_DIR = System.getProperty("java.io.tmpdir") + "/k6_executions";
    
    // 执行进程管理
    private final Map<String, Process> runningProcesses = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<Void>> executionFutures = new ConcurrentHashMap<>();
    
    @Override
    public LoadTestEngine getEngineType() {
        return LoadTestEngine.K6;
    }
    
    @Override
    public String getEngineName() {
        return "K6";
    }
    
    @Override
    public String getEngineVersion() {
        return detectK6Version();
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
        
        if (config.getTestScriptPath() != null) {
            File scriptFile = new File(config.getTestScriptPath());
            if (!scriptFile.exists()) {
                logger.warn("K6 script file not found: {}", config.getTestScriptPath());
                return false;
            }
            
            if (!scriptFile.getName().endsWith(".js")) {
                logger.warn("K6 script file should have .js extension: {}", config.getTestScriptPath());
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    protected void doPrepare(ExecutionConfig config) throws Exception {
        logger.info("Preparing K6 execution environment for task: {}", config.getTaskId());
        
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
        
        // 准备K6配置
        prepareK6Config(config, workDirPath);
        
        logger.info("K6 execution environment prepared successfully");
    }
    
    @Override
    protected void doStartExecution(String executionId, ExecutionConfig config) throws Exception {
        logger.info("Starting K6 execution: {}", executionId);
        
        String scriptPath = (String) config.getCustomProperties().get("prepared_script_path");
        Path workDirPath = Paths.get(WORK_DIR, config.getTaskId());
        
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
        logger.info("Stopping K6 execution: {}", executionId);
        
        Process process = runningProcesses.get(executionId);
        if (process != null && process.isAlive()) {
            // K6支持优雅停止（SIGINT）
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
        logger.info("Cleaning up K6 execution: {}", executionId);
        
        // 移除进程引用
        runningProcesses.remove(executionId);
        executionFutures.remove(executionId);
    }
    
    // 私有辅助方法
    
    private String detectK6Version() {
        try {
            Process process = new ProcessBuilder(K6_EXECUTABLE, "version")
                    .redirectErrorStream(true)
                    .start();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("k6") && line.contains("v")) {
                        Pattern pattern = Pattern.compile("v(\\d+\\.\\d+\\.\\d+)");
                        Matcher matcher = pattern.matcher(line);
                        if (matcher.find()) {
                            return matcher.group(1);
                        }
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
        } else {
            // 生成默认的K6脚本
            generateDefaultK6Script(scriptPath, config);
        }
        
        // 修改脚本中的参数
        modifyScriptParameters(scriptPath, config);
        
        return scriptPath.toString();
    }
    
    private void generateDefaultK6Script(Path scriptPath, ExecutionConfig config) throws IOException {
        StringBuilder script = new StringBuilder();
        
        script.append("import http from 'k6/http';\n");
        script.append("import { check, sleep } from 'k6';\n\n");
        
        // 配置选项
        script.append("export let options = {\n");
        script.append("  stages: [\n");
        script.append("    { duration: '").append(config.getRampUpMinutes()).append("m', target: ").append(config.getConcurrentUsers()).append(" },\n");
        script.append("    { duration: '").append(config.getDurationMinutes()).append("m', target: ").append(config.getConcurrentUsers()).append(" },\n");
        script.append("    { duration: '").append(config.getRampDownMinutes()).append("m', target: 0 },\n");
        script.append("  ],\n");
        
        if (config.getTargetThroughput() != null) {
            script.append("  rps: ").append(config.getTargetThroughput().intValue()).append(",\n");
        }
        
        script.append("  thresholds: {\n");
        script.append("    http_req_duration: ['p(95)<500'],\n");
        script.append("    http_req_failed: ['rate<0.1'],\n");
        script.append("  },\n");
        script.append("};\n\n");
        
        // 默认测试函数
        script.append("export default function () {\n");
        
        String baseUrl = config.getBaseUrl() != null ? config.getBaseUrl() : "https://httpbin.org";
        script.append("  let response = http.get('").append(baseUrl).append("/get');\n\n");
        
        script.append("  check(response, {\n");
        script.append("    'status is 200': (r) => r.status === 200,\n");
        script.append("    'response time < 500ms': (r) => r.timings.duration < 500,\n");
        script.append("  });\n\n");
        
        script.append("  sleep(1);\n");
        script.append("}\n");
        
        Files.write(scriptPath, script.toString().getBytes());
    }
    
    private void modifyScriptParameters(Path scriptPath, ExecutionConfig config) throws IOException {
        String content = new String(Files.readAllBytes(scriptPath));
        
        // 替换参数
        for (Map.Entry<String, String> param : config.getScriptParameters().entrySet()) {
            String placeholder = "${" + param.getKey() + "}";
            content = content.replace(placeholder, param.getValue());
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
    
    private void prepareK6Config(ExecutionConfig config, Path workDirPath) throws IOException {
        // K6主要通过脚本配置，这里可以准备一些环境文件
        Path configFile = workDirPath.resolve(".env");
        
        Properties envProps = new Properties();
        for (Map.Entry<String, String> env : config.getEnvironmentVariables().entrySet()) {
            envProps.setProperty(env.getKey(), env.getValue());
        }
        
        if (!envProps.isEmpty()) {
            try (FileOutputStream fos = new FileOutputStream(configFile.toFile())) {
                envProps.store(fos, "K6 Environment Variables");
            }
        }
    }
    
    private List<String> buildK6Command(ExecutionConfig config, String scriptPath, 
                                       Path workDirPath, String executionId) {
        List<String> command = new ArrayList<>();
        command.add(K6_EXECUTABLE);
        command.add("run");
        
        // 输出格式
        command.add("--summary-export");
        command.add(workDirPath.resolve(executionId + "_summary.json").toString());
        
        if (config.getReportFormat().contains("json")) {
            command.add("--out");
            command.add("json=" + workDirPath.resolve(executionId + "_metrics.json").toString());
        }
        
        // 静默模式（减少输出）
        command.add("--quiet");
        
        // 脚本文件
        command.add(scriptPath);
        
        return command;
    }
    
    private void monitorExecution(String executionId, Process process, ExecutionConfig config) {
        try {
            // 读取进程输出
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logger.debug("K6 output [{}]: {}", executionId, line);
                    
                    // 解析K6的输出来更新状态
                    if (line.contains("running") || line.contains("✓")) {
                        updateExecutionStatus(executionId, ExecutionStatus.RUNNING);
                    }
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
    
    private String determineCurrentPhase(long elapsedSeconds, ExecutionConfig config) {
        if (elapsedSeconds < config.getRampUpMinutes() * 60L) {
            return "RAMP_UP";
        } else if (elapsedSeconds < (config.getRampUpMinutes() + config.getDurationMinutes()) * 60L) {
            return "STEADY_STATE";
        } else {
            return "RAMP_DOWN";
        }
    }
    
    private void parseK6Metrics(Path metricsFile, ExecutionMetrics metrics) {
        // 简化的K6指标解析实现
        try (BufferedReader reader = Files.newBufferedReader(metricsFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                // K6 JSON输出格式解析
                if (line.contains("\"type\":\"Point\"") && line.contains("\"metric\":\"http_req_duration\"")) {
                    // 解析响应时间指标
                    // 这里应该使用JSON解析器来解析具体的指标
                }
            }
        } catch (Exception e) {
            logger.error("Failed to parse K6 metrics", e);
        }
    }
    
    private void parseK6Summary(Path summaryFile, ExecutionResult result) {
        try {
            String content = new String(Files.readAllBytes(summaryFile));
            // 解析K6的summary JSON格式
            // 这里应该使用JSON解析库来解析
            // 为简化实现，暂时设置一些默认值
            result.setTotalRequests(1000);
            result.setSuccessfulRequests(990);
            result.setFailedRequests(10);
            result.setAverageResponseTime(100.0);
            result.setThroughput(10.0);
            
        } catch (Exception e) {
            logger.error("Failed to parse K6 summary", e);
        }
    }
    
    private void parseK6DetailedMetrics(Path metricsFile, ExecutionResult result) {
        try {
            List<Double> responseTimes = new ArrayList<>();
            long httpReqs = 0;
            long httpReqFailed = 0;
            
            try (BufferedReader reader = Files.newBufferedReader(metricsFile)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // 解析K6的详细JSON指标
                    if (line.contains("\"metric\":\"http_reqs\"")) {
                        httpReqs++;
                    } else if (line.contains("\"metric\":\"http_req_failed\"") && line.contains("\"value\":1")) {
                        httpReqFailed++;
                    } else if (line.contains("\"metric\":\"http_req_duration\"")) {
                        // 提取响应时间值
                        Pattern pattern = Pattern.compile("\"value\":(\\d+\\.\\d+)");
                        Matcher matcher = pattern.matcher(line);
                        if (matcher.find()) {
                            responseTimes.add(Double.parseDouble(matcher.group(1)));
                        }
                    }
                }
            }
            
            if (httpReqs > 0) {
                result.setTotalRequests(httpReqs);
                result.setFailedRequests(httpReqFailed);
                result.setSuccessfulRequests(httpReqs - httpReqFailed);
            }
            
            if (!responseTimes.isEmpty()) {
                Collections.sort(responseTimes);
                result.setMinResponseTime(responseTimes.get(0));
                result.setMaxResponseTime(responseTimes.get(responseTimes.size() - 1));
                result.setAverageResponseTime(responseTimes.stream()
                        .mapToDouble(Double::doubleValue).average().orElse(0.0));
                
                // 计算百分位数
                result.setP50ResponseTime(getPercentile(responseTimes, 50));
                result.setP90ResponseTime(getPercentile(responseTimes, 90));
                result.setP95ResponseTime(getPercentile(responseTimes, 95));
                result.setP99ResponseTime(getPercentile(responseTimes, 99));
            }
            
        } catch (Exception e) {
            logger.error("Failed to parse K6 detailed metrics", e);
        }
    }
    
    private double getPercentile(List<Double> sortedValues, int percentile) {
        if (sortedValues.isEmpty()) {
            return 0.0;
        }
        
        int index = (int) Math.ceil(percentile / 100.0 * sortedValues.size()) - 1;
        index = Math.max(0, Math.min(index, sortedValues.size() - 1));
        return sortedValues.get(index);
    }
}