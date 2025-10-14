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
 * Gatling执行引擎实现
 * 集成Gatling进行高性能负载测试
 */
@Component
public class GatlingExecutionEngine extends AbstractExecutionEngine {
    
    private static final String GATLING_HOME = System.getProperty("gatling.home", "/opt/gatling");
    private static final String GATLING_EXECUTABLE = GATLING_HOME + "/bin/gatling.sh";
    private static final String WORK_DIR = System.getProperty("java.io.tmpdir") + "/gatling_executions";
    
    // 执行进程管理
    private final Map<String, Process> runningProcesses = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<Void>> executionFutures = new ConcurrentHashMap<>();
    
    @Override
    public LoadTestEngine getEngineType() {
        return LoadTestEngine.GATLING;
    }
    
    @Override
    public String getEngineName() {
        return "Gatling";
    }
    
    @Override
    public String getEngineVersion() {
        return detectGatlingVersion();
    }
    
    @Override
    public boolean isAvailable() {
        try {
            File gatlingExecutable = new File(GATLING_EXECUTABLE);
            if (!gatlingExecutable.exists() || !gatlingExecutable.canExecute()) {
                logger.warn("Gatling executable not found or not executable: {}", GATLING_EXECUTABLE);
                return false;
            }
            
            // 检查Gatling版本
            Process process = new ProcessBuilder(GATLING_EXECUTABLE, "--help")
                    .redirectErrorStream(true)
                    .start();
            
            boolean finished = process.waitFor(10, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return false;
            }
            
            return process.exitValue() == 0;
            
        } catch (Exception e) {
            logger.error("Failed to check Gatling availability", e);
            return false;
        }
    }
    
    @Override
    protected boolean doValidateConfig(ExecutionConfig config) {
        // Gatling特定验证
        if (config.getTestScriptPath() == null && config.getTestScriptContent() == null) {
            logger.warn("Gatling execution requires test script path or content");
            return false;
        }
        
        if (config.getTestScriptPath() != null) {
            File scriptFile = new File(config.getTestScriptPath());
            if (!scriptFile.exists()) {
                logger.warn("Gatling script file not found: {}", config.getTestScriptPath());
                return false;
            }
            
            if (!scriptFile.getName().endsWith(".scala")) {
                logger.warn("Gatling script file should have .scala extension: {}", config.getTestScriptPath());
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    protected void doPrepare(ExecutionConfig config) throws Exception {
        logger.info("Preparing Gatling execution environment for task: {}", config.getTaskId());
        
        // 创建工作目录结构
        Path workDirPath = Paths.get(WORK_DIR, config.getTaskId());
        Path simulations = workDirPath.resolve("simulations");
        Path resources = workDirPath.resolve("resources");
        Path results = workDirPath.resolve("results");
        
        Files.createDirectories(simulations);
        Files.createDirectories(resources);
        Files.createDirectories(results);
        
        // 准备测试脚本
        String scriptPath = prepareTestScript(config, simulations);
        config.addCustomProperty("prepared_script_path", scriptPath);
        config.addCustomProperty("simulation_class", extractSimulationClassName(scriptPath));
        
        // 准备测试数据
        if (config.getTestDataPath() != null) {
            prepareTestData(config, resources);
        }
        
        // 准备Gatling配置文件
        prepareGatlingConfig(config, workDirPath);
        
        logger.info("Gatling execution environment prepared successfully");
    }
    
    @Override
    protected void doStartExecution(String executionId, ExecutionConfig config) throws Exception {
        logger.info("Starting Gatling execution: {}", executionId);
        
        String simulationClass = (String) config.getCustomProperties().get("simulation_class");
        Path workDirPath = Paths.get(WORK_DIR, config.getTaskId());
        
        // 构建Gatling命令
        List<String> command = buildGatlingCommand(config, simulationClass, workDirPath, executionId);
        
        logger.debug("Gatling command: {}", String.join(" ", command));
        
        // 启动Gatling进程
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(workDirPath.toFile());
        processBuilder.redirectErrorStream(true);
        
        // 设置环境变量
        Map<String, String> env = processBuilder.environment();
        env.put("GATLING_HOME", GATLING_HOME);
        env.put("JAVA_OPTS", "-Xmx2g -Xms1g");
        
        Process process = processBuilder.start();
        runningProcesses.put(executionId, process);
        
        // 异步监控执行
        CompletableFuture<Void> executionFuture = CompletableFuture.runAsync(() -> {
            try {
                monitorExecution(executionId, process, config);
            } catch (Exception e) {
                logger.error("Error monitoring Gatling execution: {}", executionId, e);
                updateExecutionStatus(executionId, ExecutionStatus.FAILED);
            }
        });
        
        executionFutures.put(executionId, executionFuture);
    }
    
    @Override
    protected void doPauseExecution(String executionId) throws Exception {
        logger.warn("Gatling does not support pause operation, stopping execution instead: {}", executionId);
        doStopExecution(executionId);
    }
    
    @Override
    protected void doResumeExecution(String executionId) throws Exception {
        throw new ExecutionException("UNSUPPORTED_OPERATION", 
                "Gatling does not support resume operation", executionId);
    }
    
    @Override
    protected void doStopExecution(String executionId) throws Exception {
        logger.info("Stopping Gatling execution: {}", executionId);
        
        Process process = runningProcesses.get(executionId);
        if (process != null && process.isAlive()) {
            // 优雅停止
            process.destroy();
            
            // 等待进程结束
            boolean finished = process.waitFor(30, TimeUnit.SECONDS);
            if (!finished) {
                logger.warn("Gatling process did not stop gracefully, forcing termination: {}", executionId);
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
        // Gatling实时指标获取（从Gatling实时监控获取）
        ExecutionMetrics metrics = new ExecutionMetrics();
        
        try {
            Path workDirPath = Paths.get(WORK_DIR, getExecutionConfig(executionId).getTaskId());
            Path resultsDir = workDirPath.resolve("results");
            
            // 查找最新的结果目录
            if (Files.exists(resultsDir)) {
                Optional<Path> latestResultDir = Files.list(resultsDir)
                        .filter(Files::isDirectory)
                        .max((p1, p2) -> Long.compare(
                                p1.toFile().lastModified(),
                                p2.toFile().lastModified()));
                
                if (latestResultDir.isPresent()) {
                    parseGatlingRealtimeMetrics(latestResultDir.get(), metrics);
                }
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
            Path resultsDir = workDirPath.resolve("results");
            
            // 查找最新的结果目录
            if (Files.exists(resultsDir)) {
                Optional<Path> latestResultDir = Files.list(resultsDir)
                        .filter(Files::isDirectory)
                        .max((p1, p2) -> Long.compare(
                                p1.toFile().lastModified(),
                                p2.toFile().lastModified()));
                
                if (latestResultDir.isPresent()) {
                    parseGatlingResults(latestResultDir.get(), result);
                    
                    // 设置报告路径
                    Path reportIndex = latestResultDir.get().resolve("index.html");
                    if (Files.exists(reportIndex)) {
                        result.setReportFilePath(reportIndex.toString());
                    }
                }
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
        logger.info("Cleaning up Gatling execution: {}", executionId);
        
        // 移除进程引用
        runningProcesses.remove(executionId);
        executionFutures.remove(executionId);
        
        // 可选：清理临时文件
        // Path workDirPath = Paths.get(WORK_DIR, getExecutionConfig(executionId).getTaskId());
        // Files.deleteIfExists(workDirPath);
    }
    
    // 私有辅助方法
    
    private String detectGatlingVersion() {
        try {
            Process process = new ProcessBuilder(GATLING_EXECUTABLE, "--help")
                    .redirectErrorStream(true)
                    .start();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("Gatling") && line.contains("version")) {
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
            logger.debug("Failed to detect Gatling version", e);
        }
        
        return "unknown";
    }
    
    private String prepareTestScript(ExecutionConfig config, Path simulationsDir) throws IOException {
        String scriptFileName = config.getTaskId() + "Simulation.scala";
        Path scriptPath = simulationsDir.resolve(scriptFileName);
        
        if (config.getTestScriptContent() != null) {
            // 从内容创建脚本文件
            Files.write(scriptPath, config.getTestScriptContent().getBytes());
        } else if (config.getTestScriptPath() != null) {
            // 复制现有脚本文件
            Files.copy(Paths.get(config.getTestScriptPath()), scriptPath);
        } else {
            // 生成默认的Gatling脚本
            generateDefaultGatlingScript(scriptPath, config);
        }
        
        // 修改脚本中的参数
        modifyScriptParameters(scriptPath, config);
        
        return scriptPath.toString();
    }
    
    private void generateDefaultGatlingScript(Path scriptPath, ExecutionConfig config) throws IOException {
        StringBuilder script = new StringBuilder();
        script.append("import io.gatling.core.Predef._\n");
        script.append("import io.gatling.http.Predef._\n");
        script.append("import scala.concurrent.duration._\n\n");
        
        String className = config.getTaskId() + "Simulation";
        script.append("class ").append(className).append(" extends Simulation {\n\n");
        
        // HTTP协议配置
        script.append("  val httpProtocol = http\n");
        if (config.getBaseUrl() != null) {
            script.append("    .baseUrl(\"").append(config.getBaseUrl()).append("\")\n");
        }
        script.append("    .acceptHeader(\"text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8\")\n");
        script.append("    .acceptLanguageHeader(\"en-US,en;q=0.5\")\n");
        script.append("    .acceptEncodingHeader(\"gzip, deflate\")\n");
        script.append("    .userAgentHeader(\"Mozilla/5.0 (Macintosh; Intel Mac OS X 10.8; rv:16.0) Gecko/20100101 Firefox/16.0\")\n\n");
        
        // 场景定义
        script.append("  val scn = scenario(\"").append(config.getTaskName() != null ? config.getTaskName() : "Load Test").append("\")\n");
        script.append("    .exec(http(\"request_1\")\n");
        script.append("      .get(\"/\"))\n\n");
        
        // 负载设置
        script.append("  setUp(\n");
        script.append("    scn.inject(\n");
        script.append("      rampUsers(").append(config.getConcurrentUsers()).append(") during (").append(config.getRampUpMinutes()).append(" minutes)\n");
        script.append("    ).protocols(httpProtocol)\n");
        script.append("  ).maxDuration(").append(config.getDurationMinutes()).append(" minutes)\n");
        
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
    
    private String extractSimulationClassName(String scriptPath) throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(scriptPath)));
        
        Pattern pattern = Pattern.compile("class\\s+(\\w+)\\s+extends\\s+Simulation");
        Matcher matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        // 如果找不到，从文件名推断
        Path path = Paths.get(scriptPath);
        String fileName = path.getFileName().toString();
        return fileName.replace(".scala", "");
    }
    
    private void prepareTestData(ExecutionConfig config, Path resourcesDir) throws IOException {
        if (config.getTestDataPath() != null) {
            Path sourceDataPath = Paths.get(config.getTestDataPath());
            if (Files.exists(sourceDataPath)) {
                Path targetDataPath = resourcesDir.resolve(sourceDataPath.getFileName());
                Files.copy(sourceDataPath, targetDataPath);
            }
        }
    }
    
    private void prepareGatlingConfig(ExecutionConfig config, Path workDirPath) throws IOException {
        Path configPath = workDirPath.resolve("gatling.conf");
        
        Properties props = new Properties();
        props.setProperty("gatling.core.outputDirectoryBaseName", "");
        props.setProperty("gatling.core.runDescription", config.getTaskName() != null ? config.getTaskName() : "Load Test");
        props.setProperty("gatling.http.maxConnectionsPerHost", String.valueOf(config.getMaxConnectionsPerHost()));
        props.setProperty("gatling.http.connectionTimeout", String.valueOf(config.getConnectionTimeout()));
        props.setProperty("gatling.http.requestTimeout", String.valueOf(config.getResponseTimeout()));
        
        // 写入配置文件
        StringBuilder configContent = new StringBuilder();
        configContent.append("gatling {\n");
        configContent.append("  core {\n");
        configContent.append("    outputDirectoryBaseName = \"\"\n");
        configContent.append("    runDescription = \"").append(config.getTaskName() != null ? config.getTaskName() : "Load Test").append("\"\n");
        configContent.append("  }\n");
        configContent.append("  http {\n");
        configContent.append("    maxConnectionsPerHost = ").append(config.getMaxConnectionsPerHost()).append("\n");
        configContent.append("    connectionTimeout = ").append(config.getConnectionTimeout()).append("\n");
        configContent.append("    requestTimeout = ").append(config.getResponseTimeout()).append("\n");
        configContent.append("  }\n");
        configContent.append("}\n");
        
        Files.write(configPath, configContent.toString().getBytes());
    }
    
    private List<String> buildGatlingCommand(ExecutionConfig config, String simulationClass, 
                                           Path workDirPath, String executionId) {
        List<String> command = new ArrayList<>();
        command.add(GATLING_EXECUTABLE);
        command.add("--simulation");
        command.add(simulationClass);
        command.add("--simulations-folder");
        command.add(workDirPath.resolve("simulations").toString());
        command.add("--resources-folder");
        command.add(workDirPath.resolve("resources").toString());
        command.add("--results-folder");
        command.add(workDirPath.resolve("results").toString());
        command.add("--run-description");
        command.add(executionId);
        
        // 配置文件
        Path configPath = workDirPath.resolve("gatling.conf");
        if (Files.exists(configPath)) {
            command.add("--config");
            command.add(configPath.toString());
        }
        
        return command;
    }
    
    private void monitorExecution(String executionId, Process process, ExecutionConfig config) {
        try {
            // 读取进程输出
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logger.debug("Gatling output [{}]: {}", executionId, line);
                    
                    // 解析Gatling的实时输出
                    if (line.contains("Simulation") && line.contains("started")) {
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
            logger.error("Error monitoring Gatling execution: {}", executionId, e);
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
    
    private void parseGatlingRealtimeMetrics(Path resultDir, ExecutionMetrics metrics) {
        // 解析Gatling实时指标（从stats.json等文件）
        try {
            Path statsFile = resultDir.resolve("js").resolve("stats.json");
            if (Files.exists(statsFile)) {
                // 简化实现：解析stats.json文件
                String statsContent = new String(Files.readAllBytes(statsFile));
                // 这里应该使用JSON解析器来解析具体的指标
                // 为简化实现，这里只设置一些默认值
                metrics.setCurrentThroughput(0.0);
                metrics.setAverageResponseTime(0.0);
                metrics.setErrorRate(0.0);
            }
        } catch (Exception e) {
            logger.error("Failed to parse Gatling realtime metrics", e);
        }
    }
    
    private void parseGatlingResults(Path resultDir, ExecutionResult result) {
        try {
            // 解析simulation.log文件
            Path logFile = resultDir.resolve("simulation.log");
            if (Files.exists(logFile)) {
                parseSimulationLog(logFile, result);
            }
            
            // 解析global_stats.json文件
            Path globalStatsFile = resultDir.resolve("js").resolve("global_stats.json");
            if (Files.exists(globalStatsFile)) {
                parseGlobalStats(globalStatsFile, result);
            }
            
        } catch (Exception e) {
            logger.error("Failed to parse Gatling results", e);
        }
    }
    
    private void parseSimulationLog(Path logFile, ExecutionResult result) throws IOException {
        long totalRequests = 0;
        long failedRequests = 0;
        List<Double> responseTimes = new ArrayList<>();
        long minTime = Long.MAX_VALUE;
        long maxTime = Long.MIN_VALUE;
        
        try (BufferedReader reader = Files.newBufferedReader(logFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\t");
                if (parts.length >= 7 && "REQUEST".equals(parts[0])) {
                    totalRequests++;
                    
                    long startTime = Long.parseLong(parts[3]);
                    long endTime = Long.parseLong(parts[4]);
                    double responseTime = endTime - startTime;
                    responseTimes.add(responseTime);
                    
                    minTime = Math.min(minTime, startTime);
                    maxTime = Math.max(maxTime, endTime);
                    
                    String status = parts[5];
                    if (!"OK".equals(status)) {
                        failedRequests++;
                    }
                }
            }
        }
        
        // 设置基础指标
        result.setTotalRequests(totalRequests);
        result.setFailedRequests(failedRequests);
        result.setSuccessfulRequests(totalRequests - failedRequests);
        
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
        
        // 计算持续时间和吞吐量
        if (minTime < maxTime) {
            long durationMs = maxTime - minTime;
            result.setDurationSeconds(durationMs / 1000);
            if (durationMs > 0) {
                result.setThroughput((double) totalRequests / (durationMs / 1000.0));
            }
        }
    }
    
    private void parseGlobalStats(Path globalStatsFile, ExecutionResult result) throws IOException {
        // 解析全局统计文件（JSON格式）
        // 这里应该使用JSON解析器，为简化实现，暂时跳过
        logger.debug("Parsing global stats file: {}", globalStatsFile);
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