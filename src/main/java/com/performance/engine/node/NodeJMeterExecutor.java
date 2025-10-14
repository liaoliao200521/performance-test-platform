package com.performance.engine.node;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 节点JMeter执行器
 * 负责在压测节点上启动和管理JMeter进程
 */
@Component
public class NodeJMeterExecutor {
    
    private static final Logger logger = LoggerFactory.getLogger(NodeJMeterExecutor.class);
    private static final String JMETER_HOME = System.getProperty("jmeter.home", "/opt/jmeter");
    private static final String JMETER_EXECUTABLE = JMETER_HOME + "/bin/jmeter";
    private static final String WORK_DIR = System.getProperty("java.io.tmpdir") + "/jmeter_distributed_executions";
    
    private final Map<String, Process> runningProcesses = new ConcurrentHashMap<>();
    private final Map<String, AtomicBoolean> executionCancelled = new ConcurrentHashMap<>();
    
    /**
     * 启动JMeter进程
     */
    public void startJMeterProcess(String executionId, String testScriptPath, Map<String, String> parameters)
            throws IOException {
        logger.info("Starting JMeter process for execution: {}", executionId);
        
        // 准备工作目录
        prepareWorkingDirectory(executionId);
        
        // 准备执行命令
        List<String> command = prepareCommand(executionId, testScriptPath, parameters);
        
        // 记录命令用于调试
        logger.debug("Executing JMeter command: {}", String.join(" ", command));
        
        // 创建进程构建器
        ProcessBuilder processBuilder = new ProcessBuilder(command)
                .redirectErrorStream(true);
        
        // 设置环境变量
        Map<String, String> env = processBuilder.environment();
        env.put("JMETER_HOME", JMETER_HOME);
        
        // 启动进程
        Process process = processBuilder.start();
        runningProcesses.put(executionId, process);
        executionCancelled.put(executionId, new AtomicBoolean(false));
        
        // 启动线程监控进程输出
        startProcessMonitor(executionId, process.getInputStream());
        
        logger.info("JMeter process started successfully for execution: {}", executionId);
    }
    
    /**
     * 停止JMeter进程
     */
    public void stopJMeterProcess(String executionId) {
        logger.info("Stopping JMeter process for execution: {}", executionId);
        
        Process process = runningProcesses.get(executionId);
        if (process != null) {
            // 标记执行为已取消
            AtomicBoolean cancelled = executionCancelled.get(executionId);
            if (cancelled != null) {
                cancelled.set(true);
            }
            
            // 先尝试优雅关闭
            process.destroy();
            
            // 如果5秒内没有关闭，则强制终止
            try {
                if (!process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)) {
                    process.destroyForcibly();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                process.destroyForcibly();
            }
            
            // 从运行进程列表中移除
            runningProcesses.remove(executionId);
            executionCancelled.remove(executionId);

            logger.info("JMeter process stopped for execution: {}", executionId);
        } else {
            logger.warn("No running JMeter process found for execution: {}", executionId);
        }
    }
    
    /**
     * 检查JMeter进程是否正在运行
     */
    public boolean isJMeterRunning(String executionId) {
        Process process = runningProcesses.get(executionId);
        if (process == null) {
            return false;
        }
        
        try {
            process.exitValue();
            return false; // 如果没有抛出异常，说明进程已退出
        } catch (IllegalThreadStateException e) {
            return true; // 进程仍在运行
        }
    }
    
    /**
     * 准备工作目录
     */
    private void prepareWorkingDirectory(String executionId) throws IOException {
        Path executionDir = Paths.get(WORK_DIR, executionId);
        Files.createDirectories(executionDir);
        
        // 创建结果目录
        Path resultsDir = Paths.get(executionDir.toString(), "results");
        Files.createDirectories(resultsDir);
        
        // 创建日志目录
        Path logsDir = Paths.get(executionDir.toString(), "logs");
        Files.createDirectories(logsDir);
    }
    
    /**
     * 准备JMeter执行命令
     */
    private List<String> prepareCommand(String executionId, String testScriptPath, Map<String, String> parameters) {
        List<String> command = new ArrayList<>();
        
        // 添加可执行文件
        command.add(JMETER_EXECUTABLE);
        
        // 添加基本参数
        command.add("-n"); // 非GUI模式
        command.add("-t");
        command.add(testScriptPath);
        
        // 设置结果文件路径
        String resultsPath = Paths.get(WORK_DIR, executionId, "results", "result.csv").toString();
        command.add("-l");
        command.add(resultsPath);
        
        // 设置日志级别
        command.add("-j");
        String logFilePath = Paths.get(WORK_DIR, executionId, "logs", "jmeter.log").toString();
        command.add(logFilePath);
        
        // 添加其他参数
        if (parameters != null && !parameters.isEmpty()) {
            for (Map.Entry<String, String> entry : parameters.entrySet()) {
                command.add("-J" + entry.getKey() + "=" + entry.getValue());
            }
        }
        
        return command;
    }
    
    /**
     * 启动进程监控线程
     */
    private void startProcessMonitor(String executionId, InputStream inputStream) {
        Thread monitorThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logger.debug("[JMeter {}] {}", executionId, line);
                    
                    // 处理特殊行
                    if (line.contains("Started")) {
                        logger.info("JMeter execution started for: {}", executionId);
                    } else if (line.contains("Finished")) {
                        logger.info("JMeter execution finished for: {}", executionId);
                    } else if (line.contains("ERROR")) {
                        logger.error("Error in JMeter execution ({}): {}", executionId, line);
                    }
                }
            } catch (IOException e) {
                AtomicBoolean cancelled = executionCancelled.get(executionId);
                if (cancelled == null || !cancelled.get()) {
                    logger.error("Error reading JMeter output for execution: {}", executionId, e);
                }
            } finally {
                // 进程结束，移除监控
                runningProcesses.remove(executionId);
                executionCancelled.remove(executionId);
                
                logger.info("JMeter process monitor thread terminated for execution: {}", executionId);
            }
        });
        
        monitorThread.setDaemon(true);
        monitorThread.setName("jmeter-monitor-" + executionId);
        monitorThread.start();
    }
    
    /**
     * 获取正在运行的执行ID列表
     */
    public List<String> getRunningExecutionIds() {
        return new ArrayList<>(runningProcesses.keySet());
    }
    
    /**
     * 获取正在运行的进程数量
     */
    public int getRunningProcessCount() {
        return runningProcesses.size();
    }
}