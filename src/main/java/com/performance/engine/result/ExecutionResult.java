package com.performance.engine.result;

import com.performance.engine.ExecutionEngine.ExecutionStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 执行结果类
 * 包含执行完成后的详细结果数据
 */
public class ExecutionResult {
    
    // 基础信息
    private String executionId;
    private String taskId;
    private ExecutionStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long durationSeconds;
    
    // 性能指标
    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;
    private double successRate;
    private double errorRate;
    
    // 响应时间指标
    private double averageResponseTime;
    private double minResponseTime;
    private double maxResponseTime;
    private double p50ResponseTime;
    private double p90ResponseTime;
    private double p95ResponseTime;
    private double p99ResponseTime;
    
    // 吞吐量指标
    private double throughput; // 请求/秒
    private double maxThroughput;
    private double averageThroughput;
    
    // 错误分析
    private Map<String, Long> errorCounts = new HashMap<>();
    private List<ErrorDetail> errorDetails = new ArrayList<>();
    
    // 资源使用情况
    private double cpuUsage;
    private double memoryUsage;
    private double networkUsage;
    
    // 报告文件
    private String reportFilePath;
    private String logFilePath;
    private List<String> outputFiles = new ArrayList<>();
    
    // 自定义指标
    private Map<String, Object> customMetrics = new HashMap<>();
    
    // 时间序列数据
    private List<TimeSeriesData> timeSeriesData = new ArrayList<>();
    
    // 构造函数
    public ExecutionResult() {}
    
    public ExecutionResult(String executionId, String taskId) {
        this.executionId = executionId;
        this.taskId = taskId;
    }
    
    // 计算衍生指标
    public void calculateDerivedMetrics() {
        if (totalRequests > 0) {
            this.successfulRequests = totalRequests - failedRequests;
            this.successRate = (double) successfulRequests / totalRequests * 100;
            this.errorRate = (double) failedRequests / totalRequests * 100;
        }
        
        if (durationSeconds > 0) {
            this.throughput = (double) totalRequests / durationSeconds;
        }
    }
    
    // 添加错误详情
    public void addErrorDetail(String errorType, String errorMessage, long count) {
        ErrorDetail detail = new ErrorDetail(errorType, errorMessage, count);
        this.errorDetails.add(detail);
        this.errorCounts.put(errorType, this.errorCounts.getOrDefault(errorType, 0L) + count);
    }
    
    // 添加时间序列数据
    public void addTimeSeriesData(LocalDateTime timestamp, double throughput, 
                                 double responseTime, double errorRate) {
        TimeSeriesData data = new TimeSeriesData(timestamp, throughput, responseTime, errorRate);
        this.timeSeriesData.add(data);
    }
    
    // 添加自定义指标
    public void addCustomMetric(String name, Object value) {
        this.customMetrics.put(name, value);
    }
    
    // 添加输出文件
    public void addOutputFile(String filePath) {
        this.outputFiles.add(filePath);
    }
    
    // 获取执行摘要
    public ExecutionSummary getSummary() {
        ExecutionSummary summary = new ExecutionSummary();
        summary.setExecutionId(executionId);
        summary.setTaskId(taskId);
        summary.setStatus(status);
        summary.setDurationSeconds(durationSeconds);
        summary.setTotalRequests(totalRequests);
        summary.setSuccessRate(successRate);
        summary.setAverageResponseTime(averageResponseTime);
        summary.setThroughput(throughput);
        return summary;
    }
    
    // Getters and Setters
    public String getExecutionId() {
        return executionId;
    }
    
    public void setExecutionId(String executionId) {
        this.executionId = executionId;
    }
    
    public String getTaskId() {
        return taskId;
    }
    
    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }
    
    public ExecutionStatus getStatus() {
        return status;
    }
    
    public void setStatus(ExecutionStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public long getDurationSeconds() {
        return durationSeconds;
    }
    
    public void setDurationSeconds(long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
    
    public long getTotalRequests() {
        return totalRequests;
    }
    
    public void setTotalRequests(long totalRequests) {
        this.totalRequests = totalRequests;
    }
    
    public long getSuccessfulRequests() {
        return successfulRequests;
    }
    
    public void setSuccessfulRequests(long successfulRequests) {
        this.successfulRequests = successfulRequests;
    }
    
    public long getFailedRequests() {
        return failedRequests;
    }
    
    public void setFailedRequests(long failedRequests) {
        this.failedRequests = failedRequests;
    }
    
    public double getSuccessRate() {
        return successRate;
    }
    
    public void setSuccessRate(double successRate) {
        this.successRate = successRate;
    }
    
    public double getErrorRate() {
        return errorRate;
    }
    
    public void setErrorRate(double errorRate) {
        this.errorRate = errorRate;
    }
    
    public double getAverageResponseTime() {
        return averageResponseTime;
    }
    
    public void setAverageResponseTime(double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }
    
    public double getMinResponseTime() {
        return minResponseTime;
    }
    
    public void setMinResponseTime(double minResponseTime) {
        this.minResponseTime = minResponseTime;
    }
    
    public double getMaxResponseTime() {
        return maxResponseTime;
    }
    
    public void setMaxResponseTime(double maxResponseTime) {
        this.maxResponseTime = maxResponseTime;
    }
    
    public double getP50ResponseTime() {
        return p50ResponseTime;
    }
    
    public void setP50ResponseTime(double p50ResponseTime) {
        this.p50ResponseTime = p50ResponseTime;
    }
    
    public double getP90ResponseTime() {
        return p90ResponseTime;
    }
    
    public void setP90ResponseTime(double p90ResponseTime) {
        this.p90ResponseTime = p90ResponseTime;
    }
    
    public double getP95ResponseTime() {
        return p95ResponseTime;
    }
    
    public void setP95ResponseTime(double p95ResponseTime) {
        this.p95ResponseTime = p95ResponseTime;
    }
    
    public double getP99ResponseTime() {
        return p99ResponseTime;
    }
    
    public void setP99ResponseTime(double p99ResponseTime) {
        this.p99ResponseTime = p99ResponseTime;
    }
    
    public double getThroughput() {
        return throughput;
    }
    
    public void setThroughput(double throughput) {
        this.throughput = throughput;
    }
    
    public double getMaxThroughput() {
        return maxThroughput;
    }
    
    public void setMaxThroughput(double maxThroughput) {
        this.maxThroughput = maxThroughput;
    }
    
    public double getAverageThroughput() {
        return averageThroughput;
    }
    
    public void setAverageThroughput(double averageThroughput) {
        this.averageThroughput = averageThroughput;
    }
    
    public Map<String, Long> getErrorCounts() {
        return errorCounts;
    }
    
    public void setErrorCounts(Map<String, Long> errorCounts) {
        this.errorCounts = errorCounts;
    }
    
    public List<ErrorDetail> getErrorDetails() {
        return errorDetails;
    }
    
    public void setErrorDetails(List<ErrorDetail> errorDetails) {
        this.errorDetails = errorDetails;
    }
    
    public double getCpuUsage() {
        return cpuUsage;
    }
    
    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }
    
    public double getMemoryUsage() {
        return memoryUsage;
    }
    
    public void setMemoryUsage(double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }
    
    public double getNetworkUsage() {
        return networkUsage;
    }
    
    public void setNetworkUsage(double networkUsage) {
        this.networkUsage = networkUsage;
    }
    
    public String getReportFilePath() {
        return reportFilePath;
    }
    
    public void setReportFilePath(String reportFilePath) {
        this.reportFilePath = reportFilePath;
    }
    
    public String getLogFilePath() {
        return logFilePath;
    }
    
    public void setLogFilePath(String logFilePath) {
        this.logFilePath = logFilePath;
    }
    
    public List<String> getOutputFiles() {
        return outputFiles;
    }
    
    public void setOutputFiles(List<String> outputFiles) {
        this.outputFiles = outputFiles;
    }
    
    public Map<String, Object> getCustomMetrics() {
        return customMetrics;
    }
    
    public void setCustomMetrics(Map<String, Object> customMetrics) {
        this.customMetrics = customMetrics;
    }
    
    public List<TimeSeriesData> getTimeSeriesData() {
        return timeSeriesData;
    }
    
    public void setTimeSeriesData(List<TimeSeriesData> timeSeriesData) {
        this.timeSeriesData = timeSeriesData;
    }
    
    /**
     * 错误详情内部类
     */
    public static class ErrorDetail {
        private String errorType;
        private String errorMessage;
        private long count;
        
        public ErrorDetail(String errorType, String errorMessage, long count) {
            this.errorType = errorType;
            this.errorMessage = errorMessage;
            this.count = count;
        }
        
        // Getters and Setters
        public String getErrorType() {
            return errorType;
        }
        
        public void setErrorType(String errorType) {
            this.errorType = errorType;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
        
        public long getCount() {
            return count;
        }
        
        public void setCount(long count) {
            this.count = count;
        }
    }
    
    /**
     * 时间序列数据内部类
     */
    public static class TimeSeriesData {
        private LocalDateTime timestamp;
        private double throughput;
        private double responseTime;
        private double errorRate;
        
        public TimeSeriesData(LocalDateTime timestamp, double throughput, 
                             double responseTime, double errorRate) {
            this.timestamp = timestamp;
            this.throughput = throughput;
            this.responseTime = responseTime;
            this.errorRate = errorRate;
        }
        
        // Getters and Setters
        public LocalDateTime getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
        
        public double getThroughput() {
            return throughput;
        }
        
        public void setThroughput(double throughput) {
            this.throughput = throughput;
        }
        
        public double getResponseTime() {
            return responseTime;
        }
        
        public void setResponseTime(double responseTime) {
            this.responseTime = responseTime;
        }
        
        public double getErrorRate() {
            return errorRate;
        }
        
        public void setErrorRate(double errorRate) {
            this.errorRate = errorRate;
        }
    }
    
    /**
     * 执行摘要内部类
     */
    public static class ExecutionSummary {
        private String executionId;
        private String taskId;
        private ExecutionStatus status;
        private long durationSeconds;
        private long totalRequests;
        private double successRate;
        private double averageResponseTime;
        private double throughput;
        
        // Getters and Setters
        public String getExecutionId() {
            return executionId;
        }
        
        public void setExecutionId(String executionId) {
            this.executionId = executionId;
        }
        
        public String getTaskId() {
            return taskId;
        }
        
        public void setTaskId(String taskId) {
            this.taskId = taskId;
        }
        
        public ExecutionStatus getStatus() {
            return status;
        }
        
        public void setStatus(ExecutionStatus status) {
            this.status = status;
        }
        
        public long getDurationSeconds() {
            return durationSeconds;
        }
        
        public void setDurationSeconds(long durationSeconds) {
            this.durationSeconds = durationSeconds;
        }
        
        public long getTotalRequests() {
            return totalRequests;
        }
        
        public void setTotalRequests(long totalRequests) {
            this.totalRequests = totalRequests;
        }
        
        public double getSuccessRate() {
            return successRate;
        }
        
        public void setSuccessRate(double successRate) {
            this.successRate = successRate;
        }
        
        public double getAverageResponseTime() {
            return averageResponseTime;
        }
        
        public void setAverageResponseTime(double averageResponseTime) {
            this.averageResponseTime = averageResponseTime;
        }
        
        public double getThroughput() {
            return throughput;
        }
        
        public void setThroughput(double throughput) {
            this.throughput = throughput;
        }
    }
}