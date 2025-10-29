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
 * JMeter执行引擎实现
 * 集成Apache JMeter进行负载测试
 */
@Component
public class JMeterExecutionEngine extends AbstractExecutionEngine {
    
    private static final String JMETER_HOME = determineJMeterHome();
    private static final String JMETER_EXECUTABLE = JMETER_HOME + "/bin/jmeter";
    private static final String WORK_DIR = System.getProperty("java.io.tmpdir") + "/jmeter_executions";
    
    // 执行进程管理
    private final Map<String, Process> runningProcesses = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<Void>> executionFutures = new ConcurrentHashMap<>();
    
    /**
     * 确定JMeter主目录
     */
    private static String determineJMeterHome() {
        // 1. 检查系统属性
        String jmeterHome = System.getProperty("jmeter.home");
        if (jmeterHome != null && !jmeterHome.isEmpty()) {
            return jmeterHome;
        }
        
        // 2. 检查环境变量
        jmeterHome = System.getenv("JMETER_HOME");
        if (jmeterHome != null && !jmeterHome.isEmpty()) {
            return jmeterHome;
        }
        
        // 3. 检查用户指定的常见路径
        String[] commonPaths = {
            "/Users/hugo/Downloads/apache-jmeter-5.6.3_2",
            "/opt/jmeter",
            "/usr/local/jmeter",
            "/Applications/JMeter"
        };
        
        for (String path : commonPaths) {
            File jmeterDir = new File(path);
            if (jmeterDir.exists() && new File(jmeterDir, "bin/jmeter").exists()) {
                return path;
            }
        }
        
        // 4. 检查PATH中的jmeter
        if (isJMeterInPath()) {
            return ""; // 空字符串表示使用PATH中的jmeter命令
        }
        
        // 5. 返回默认路径
        return "/opt/jmeter";
    }
    
    /**
     * 检查JMeter是否在系统PATH中
     */
    private static boolean isJMeterInPath() {
        try {
            Process process = new ProcessBuilder("which", "jmeter")
                    .redirectErrorStream(true)
                    .start();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line = reader.readLine();
                return line != null && !line.isEmpty();
            }
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public LoadTestEngine getEngineType() {
        return LoadTestEngine.JMETER;
    }
    
    @Override
    public String getEngineName() {
        return "Apache JMeter";
    }
    
    @Override
    public String getEngineVersion() {
        return detectJMeterVersion();
    }
    
    @Override
    public boolean isAvailable() {
        try {
            // 如果JMETER_HOME为空，表示使用PATH中的jmeter
            if (JMETER_HOME.isEmpty()) {
                return isJMeterInPath();
            }
            
            File jmeterExecutable = new File(JMETER_EXECUTABLE);
            if (!jmeterExecutable.exists() || !jmeterExecutable.canExecute()) {
                logger.warn("JMeter executable not found or not executable: {}", JMETER_EXECUTABLE);
                // 检查是否在PATH中
                if (isJMeterInPath()) {
                    logger.info("JMeter found in PATH, engine is available");
                    return true;
                }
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
        
        // 验证测试脚本内容是否有效
        if (config.getTestScriptContent() != null) {
            if (!isValidJmxContent(config.getTestScriptContent())) {
                logger.warn("JMeter script content is not valid JMX format");
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 验证JMX内容是否有效
     */
    private boolean isValidJmxContent(String content) {
        // 简单验证JMX文件是否包含必要的元素
        if (!content.contains("<jmeterTestPlan") || !content.contains("<hashTree")) {
            logger.warn("JMX content missing required elements: jmeterTestPlan or hashTree");
            return false;
        }
        
        // 检查是否有明显的格式错误
        if (content.contains("com.thoughtworks.xstream.io.StreamException")) {
            logger.warn("JMX content contains StreamException markers");
            return false;
        }
        
        return true;
    }
    
    @Override
    protected void doPrepare(ExecutionConfig config) throws Exception {
        logger.info("Preparing JMeter execution environment for task: {}", config.getTaskId());
        
        // 创建工作目录
        Path workDirPath = Paths.get(WORK_DIR, config.getTaskId());
        Files.createDirectories(workDirPath);
        
        // 准备测试脚本
        String scriptPath = prepareTestScript(config, workDirPath);
        config.addCustomProperty("prepared_script_path", scriptPath);
        
        // 记录脚本内容用于调试
        logScriptContent(scriptPath);
        
        // 验证准备好的脚本
        validatePreparedScript(scriptPath);
        
        // 准备测试数据
        if (config.getTestDataPath() != null) {
            prepareTestData(config, workDirPath);
        }
        
        // 准备JMeter属性文件
        prepareJMeterProperties(config, workDirPath);
        
        logger.info("JMeter execution environment prepared successfully");
    }
    
    /**
     * 验证准备好的脚本
     */
    private void validatePreparedScript(String scriptPath) throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(scriptPath)));
        
        // 检查是否包含有效的XML结构
        if (!content.trim().startsWith("<?xml") && !content.trim().startsWith("<jmeterTestPlan")) {
            logger.warn("Prepared script does not start with valid XML declaration or jmeterTestPlan tag");
        }
        
        // 检查是否包含必要的元素
        if (!content.contains("<TestPlan") || !content.contains("<ThreadGroup")) {
            logger.warn("Prepared script missing TestPlan or ThreadGroup elements");
        }
        
        logger.debug("Script validation completed for: {}", scriptPath);
    }
    
    /**
     * 记录脚本内容用于调试
     */
    private void logScriptContent(String scriptPath) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(scriptPath)));
            logger.debug("JMX script content (first 2000 chars): {}", 
                content.substring(0, Math.min(2000, content.length())));
        } catch (Exception e) {
            logger.warn("Failed to log script content: {}", e.getMessage());
        }
    }
    
    @Override
    protected void doStartExecution(String executionId, ExecutionConfig config) throws Exception {
        logger.info("Starting JMeter execution: {}", executionId);
        
        String scriptPath = (String) config.getCustomProperties().get("prepared_script_path");
        Path workDirPath = Paths.get(WORK_DIR, config.getTaskId());
        
        // 检查脚本文件是否存在
        File scriptFile = new File(scriptPath);
        if (!scriptFile.exists()) {
            throw new ExecutionException("SCRIPT_NOT_FOUND", 
                "JMeter script file not found: " + scriptPath, executionId);
        }
        
        // 构建JMeter命令
        List<String> command = buildJMeterCommand(config, scriptPath, workDirPath, executionId);
        
        logger.info("JMeter command: {}", String.join(" ", command));
        
        // 启动JMeter进程
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(workDirPath.toFile());
        processBuilder.redirectErrorStream(true);
        
        Process process = processBuilder.start();
        runningProcesses.put(executionId, process);
        
        // 异步监控执行
        CompletableFuture<Void> executionFuture = CompletableFuture.runAsync(() -> {
            try {
                monitorExecution(executionId, process, config);
            } catch (Exception e) {
                logger.error("Error monitoring JMeter execution: {}", executionId, e);
                updateExecutionStatus(executionId, ExecutionStatus.FAILED);
            }
        });
        
        executionFutures.put(executionId, executionFuture);
    }
    
    @Override
    protected void doPauseExecution(String executionId) throws Exception {
        logger.warn("JMeter does not support pause operation, stopping execution instead: {}", executionId);
        doStopExecution(executionId);
    }
    
    @Override
    protected void doResumeExecution(String executionId) throws Exception {
        throw new ExecutionException("UNSUPPORTED_OPERATION", 
                "JMeter does not support resume operation", executionId);
    }
    
    @Override
    protected void doStopExecution(String executionId) throws Exception {
        logger.info("Stopping JMeter execution: {}", executionId);
        
        Process process = runningProcesses.get(executionId);
        if (process != null && process.isAlive()) {
            // 优雅停止
            process.destroy();
            
            // 等待进程结束
            boolean finished = process.waitFor(30, TimeUnit.SECONDS);
            if (!finished) {
                logger.warn("JMeter process did not stop gracefully, forcing termination: {}", executionId);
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
        
        String currentPhase;
        if (elapsedSeconds < config.getRampUpMinutes() * 60L) {
            currentPhase = "RAMP_UP";
        } else if (elapsedSeconds < (config.getRampUpMinutes() + config.getDurationMinutes()) * 60L) {
            currentPhase = "STEADY_STATE";
        } else {
            currentPhase = "RAMP_DOWN";
        }
        
        ExecutionProgress progress = new ExecutionProgress(
                progressPercentage, elapsedSeconds, remainingSeconds, currentPhase);
        progress.setTotalVirtualUsers(config.getConcurrentUsers());
        
        return progress;
    }
    
    @Override
    public ExecutionMetrics getRealtimeMetrics(String executionId) throws ExecutionException {
        // JMeter实时指标获取（简化实现）
        ExecutionMetrics metrics = new ExecutionMetrics();
        
        // 从JMeter日志文件或JTL文件解析实时指标
        try {
            Path workDirPath = Paths.get(WORK_DIR, getExecutionConfig(executionId).getTaskId());
            Path jtlFile = workDirPath.resolve(executionId + "_results.jtl");
            
            if (Files.exists(jtlFile)) {
                parseJTLMetrics(jtlFile, metrics);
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
            
            // 解析JTL结果文件
            Path jtlFile = workDirPath.resolve(executionId + "_results.jtl");
            if (Files.exists(jtlFile)) {
                parseJTLResults(jtlFile, result);
            }
            
            // 解析JMeter报告
            Path reportDir = workDirPath.resolve(executionId + "_report");
            if (Files.exists(reportDir)) {
                result.setReportFilePath(reportDir.resolve("index.html").toString());
            }
            
            // 设置日志文件路径
            Path logFile = workDirPath.resolve(executionId + ".log");
            if (Files.exists(logFile)) {
                result.setLogFilePath(logFile.toString());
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
        logger.info("Cleaning up JMeter execution: {}", executionId);
        
        // 移除进程引用
        runningProcesses.remove(executionId);
        executionFutures.remove(executionId);
        
        // 可选：清理临时文件（根据配置决定是否保留）
        // Path workDirPath = Paths.get(WORK_DIR, getExecutionConfig(executionId).getTaskId());
        // Files.deleteIfExists(workDirPath);
    }
    
    // 私有辅助方法
    
    private String detectJMeterVersion() {
        try {
            // 如果JMETER_HOME为空，表示使用PATH中的jmeter
            String jmeterCommand = JMETER_HOME.isEmpty() ? "jmeter" : JMETER_EXECUTABLE;
            
            Process process = new ProcessBuilder(jmeterCommand, "--version")
                    .redirectErrorStream(true)
                    .start();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("Version")) {
                        Pattern pattern = Pattern.compile("\\d+\\.\\d+\\.\\d+");
                        Matcher matcher = pattern.matcher(line);
                        if (matcher.find()) {
                            return matcher.group();
                        }
                    }
                }
            }
            
            process.waitFor(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.debug("Failed to detect JMeter version", e);
        }
        
        return "unknown";
    }
    
    private String prepareTestScript(ExecutionConfig config, Path workDirPath) throws IOException {
        String scriptFileName = config.getTaskId() + ".jmx";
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
        
        // 替换用户数和持续时间
        content = content.replaceAll("ThreadGroup\\.num_threads\">[^<]*</stringProp>", 
                "ThreadGroup.num_threads\">" + config.getConcurrentUsers() + "</stringProp>");
        content = content.replaceAll("ThreadGroup\\.ramp_time\">[^<]*</stringProp>", 
                "ThreadGroup.ramp_time\">" + (config.getRampUpMinutes() * 60) + "</stringProp>");
        
        // 替换其他参数
        for (Map.Entry<String, String> param : config.getScriptParameters().entrySet()) {
            String paramPattern = "name=\"" + param.getKey() + "\"[^>]*>([^<]*)";
            content = content.replaceAll(paramPattern, 
                    "name=\"" + param.getKey() + "\">" + param.getValue());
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
    
    private void prepareJMeterProperties(ExecutionConfig config, Path workDirPath) throws IOException {
        Path propertiesPath = workDirPath.resolve("jmeter.properties");
        
        Properties props = new Properties();
        props.setProperty("jmeter.save.saveservice.output_format", "csv");
        props.setProperty("jmeter.save.saveservice.response_data", "false");
        props.setProperty("jmeter.save.saveservice.samplerData", "false");
        props.setProperty("jmeter.save.saveservice.requestHeaders", "false");
        props.setProperty("jmeter.save.saveservice.responseHeaders", "false");
        
        // 添加自定义属性
        for (Map.Entry<String, Object> prop : config.getCustomProperties().entrySet()) {
            if (prop.getValue() instanceof String) {
                props.setProperty(prop.getKey(), (String) prop.getValue());
            }
        }
        
        try (FileOutputStream fos = new FileOutputStream(propertiesPath.toFile())) {
            props.store(fos, "JMeter Properties for execution: " + config.getTaskId());
        }
    }
    
    private List<String> buildJMeterCommand(ExecutionConfig config, String scriptPath, 
                                          Path workDirPath, String executionId) {
        List<String> command = new ArrayList<>();
        
        // 如果JMETER_HOME为空，表示使用PATH中的jmeter
        if (JMETER_HOME.isEmpty()) {
            command.add("jmeter");
        } else {
            command.add(JMETER_EXECUTABLE);
        }
        
        command.add("-n"); // 非GUI模式
        command.add("-t");
        command.add(scriptPath);
        
        // 结果文件
        String jtlFile = workDirPath.resolve(executionId + "_results.jtl").toString();
        command.add("-l");
        command.add(jtlFile);
        
        // 日志文件
        String logFile = workDirPath.resolve(executionId + ".log").toString();
        command.add("-j");
        command.add(logFile);
        
        // 报告输出
        if (config.getReportFormat().contains("html")) {
            String reportDir = workDirPath.resolve(executionId + "_report").toString();
            command.add("-e");
            command.add("-o");
            command.add(reportDir);
        }
        
        // 属性文件
        Path propertiesPath = workDirPath.resolve("jmeter.properties");
        if (Files.exists(propertiesPath)) {
            command.add("-q");
            command.add(propertiesPath.toString());
        }
        
        // 系统属性
        command.add("-Djmeter.reportgenerator.overall_granularity=1000");
        
        return command;
    }
    
    private void monitorExecution(String executionId, Process process, ExecutionConfig config) {
        try {
            // 读取进程输出
            StringBuilder outputBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logger.debug("JMeter output [{}]: {}", executionId, line);
                    outputBuilder.append(line).append("\n");
                    
                    // 检查是否有错误信息
                    if (line.contains("ERROR") || line.contains("Error") || line.contains("Exception")) {
                        logger.warn("JMeter error detected: {}", line);
                    }
                    
                    // 检查NonGUIDriver错误
                    if (line.contains("Error in NonGUIDriver")) {
                        logger.error("NonGUIDriver error detected in JMeter output: {}", line);
                    }
                }
            }
            
            // 等待进程结束
            int exitCode = process.waitFor();
            
            logger.info("JMeter process finished with exit code: {}", exitCode);
            
            // 如果进程失败，记录完整的输出
            if (exitCode != 0) {
                logger.error("JMeter execution failed. Full output:\n{}", outputBuilder.toString());
            }
            
            if (exitCode == 0) {
                updateExecutionStatus(executionId, ExecutionStatus.COMPLETED);
            } else {
                updateExecutionStatus(executionId, ExecutionStatus.FAILED);
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            updateExecutionStatus(executionId, ExecutionStatus.CANCELLED);
        } catch (Exception e) {
            logger.error("Error monitoring JMeter execution: {}", executionId, e);
            updateExecutionStatus(executionId, ExecutionStatus.FAILED);
        }
    }
    
    private void parseJTLMetrics(Path jtlFile, ExecutionMetrics metrics) {
        // 简化的JTL文件解析实现
        try (BufferedReader reader = Files.newBufferedReader(jtlFile)) {
            String line;
            long totalRequests = 0;
            long failedRequests = 0;
            double totalResponseTime = 0;
            
            // 跳过标题行
            reader.readLine();
            
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                if (fields.length >= 3) {
                    totalRequests++;
                    double responseTime = Double.parseDouble(fields[1]);
                    totalResponseTime += responseTime;
                    
                    if (!"true".equals(fields[7])) { // success field
                        failedRequests++;
                    }
                }
            }
            
            if (totalRequests > 0) {
                metrics.setTotalRequests(totalRequests);
                metrics.setSuccessfulRequests(totalRequests - failedRequests);
                metrics.setFailedRequests(failedRequests);
                metrics.setAverageResponseTime(totalResponseTime / totalRequests);
                metrics.setErrorRate((double) failedRequests / totalRequests * 100);
            }
            
        } catch (Exception e) {
            logger.error("Failed to parse JTL metrics", e);
        }
    }
    
    private void parseJTLResults(Path jtlFile, ExecutionResult result) {
        // 详细的JTL文件解析实现
        try (BufferedReader reader = Files.newBufferedReader(jtlFile)) {
            String line;
            List<Double> responseTimes = new ArrayList<>();
            long totalRequests = 0;
            long failedRequests = 0;
            long startTime = Long.MAX_VALUE;
            long endTime = Long.MIN_VALUE;
            
            // 跳过标题行
            reader.readLine();
            
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                if (fields.length >= 3) {
                    totalRequests++;
                    
                    long timestamp = Long.parseLong(fields[0]);
                    double responseTime = Double.parseDouble(fields[1]);
                    responseTimes.add(responseTime);
                    
                    startTime = Math.min(startTime, timestamp);
                    endTime = Math.max(endTime, timestamp + (long)responseTime);
                    
                    if (!"true".equals(fields[7])) { // success field
                        failedRequests++;
                    }
                }
            }
            
            // 设置基础指标
            result.setTotalRequests(totalRequests);
            result.setFailedRequests(failedRequests);
            result.setSuccessfulRequests(totalRequests - failedRequests);
            
            if (totalRequests > 0) {
                // 计算响应时间指标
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
                
                // 计算吞吐量
                if (startTime < endTime) {
                    long durationMs = endTime - startTime;
                    result.setDurationSeconds(durationMs / 1000);
                    result.setThroughput((double) totalRequests / (durationMs / 1000.0));
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to parse JTL results", e);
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