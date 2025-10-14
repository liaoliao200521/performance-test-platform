package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 任务执行记录模型类
 * 用于记录每次任务执行的详细信息
 */
@Entity
@Table(name = "task_executions")
public class TaskExecution {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "关联任务不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private LoadTestTask task;
    
    @Column(nullable = false, length = 50)
    private String executionId; // 执行批次ID
    
    @NotNull(message = "执行状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExecutionStatus status = ExecutionStatus.PENDING;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "duration_seconds")
    private Long durationSeconds; // 执行持续时间（秒）
    
    @Column(length = 100)
    private String executor; // 执行人
    
    @Column(columnDefinition = "TEXT")
    private String executionParameters; // 执行参数（JSON格式）
    
    @Column(columnDefinition = "TEXT")
    private String executionResult; // 执行结果
    
    @Column(columnDefinition = "TEXT")
    private String logs; // 执行日志
    
    @Column(columnDefinition = "TEXT")
    private String errorMessage; // 错误信息
    
    @Column(name = "total_requests")
    private Long totalRequests; // 总请求数
    
    @Column(name = "successful_requests")
    private Long successfulRequests; // 成功请求数
    
    @Column(name = "failed_requests")
    private Long failedRequests; // 失败请求数
    
    @Column(name = "average_response_time", columnDefinition = "DECIMAL(10,2)")
    private Double averageResponseTime; // 平均响应时间（毫秒）
    
    @Column(name = "min_response_time", columnDefinition = "DECIMAL(10,2)")
    private Double minResponseTime; // 最小响应时间（毫秒）
    
    @Column(name = "max_response_time", columnDefinition = "DECIMAL(10,2)")
    private Double maxResponseTime; // 最大响应时间（毫秒）
    
    @Column(name = "throughput", columnDefinition = "DECIMAL(10,2)")
    private Double throughput; // 吞吐量（TPS）
    
    @Column(name = "error_rate", columnDefinition = "DECIMAL(5,2)")
    private Double errorRate; // 错误率
    
    @Column(name = "cpu_usage", columnDefinition = "DECIMAL(5,2)")
    private Double cpuUsage; // CPU使用率
    
    @Column(name = "memory_usage", columnDefinition = "DECIMAL(5,2)")
    private Double memoryUsage; // 内存使用率
    
    @Column(name = "report_file_path")
    private String reportFilePath; // 报告文件路径
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 执行状态枚举
    public enum ExecutionStatus {
        PENDING("待执行"),
        STARTING("启动中"),
        RUNNING("执行中"),
        STOPPING("停止中"),
        COMPLETED("已完成"),
        FAILED("执行失败"),
        TIMEOUT("执行超时"),
        CANCELLED("已取消");
        
        private final String description;
        
        ExecutionStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public LoadTestTask getTask() {
        return task;
    }
    
    public void setTask(LoadTestTask task) {
        this.task = task;
    }
    
    public String getExecutionId() {
        return executionId;
    }
    
    public void setExecutionId(String executionId) {
        this.executionId = executionId;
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
    
    public Long getDurationSeconds() {
        return durationSeconds;
    }
    
    public void setDurationSeconds(Long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
    
    public String getExecutor() {
        return executor;
    }
    
    public void setExecutor(String executor) {
        this.executor = executor;
    }
    
    public String getExecutionParameters() {
        return executionParameters;
    }
    
    public void setExecutionParameters(String executionParameters) {
        this.executionParameters = executionParameters;
    }
    
    public String getExecutionResult() {
        return executionResult;
    }
    
    public void setExecutionResult(String executionResult) {
        this.executionResult = executionResult;
    }
    
    public String getLogs() {
        return logs;
    }
    
    public void setLogs(String logs) {
        this.logs = logs;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public Long getTotalRequests() {
        return totalRequests;
    }
    
    public void setTotalRequests(Long totalRequests) {
        this.totalRequests = totalRequests;
    }
    
    public Long getSuccessfulRequests() {
        return successfulRequests;
    }
    
    public void setSuccessfulRequests(Long successfulRequests) {
        this.successfulRequests = successfulRequests;
    }
    
    public Long getFailedRequests() {
        return failedRequests;
    }
    
    public void setFailedRequests(Long failedRequests) {
        this.failedRequests = failedRequests;
    }
    
    public Double getAverageResponseTime() {
        return averageResponseTime;
    }
    
    public void setAverageResponseTime(Double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }
    
    public Double getMinResponseTime() {
        return minResponseTime;
    }
    
    public void setMinResponseTime(Double minResponseTime) {
        this.minResponseTime = minResponseTime;
    }
    
    public Double getMaxResponseTime() {
        return maxResponseTime;
    }
    
    public void setMaxResponseTime(Double maxResponseTime) {
        this.maxResponseTime = maxResponseTime;
    }
    
    public Double getThroughput() {
        return throughput;
    }
    
    public void setThroughput(Double throughput) {
        this.throughput = throughput;
    }
    
    public Double getErrorRate() {
        return errorRate;
    }
    
    public void setErrorRate(Double errorRate) {
        this.errorRate = errorRate;
    }
    
    public Double getCpuUsage() {
        return cpuUsage;
    }
    
    public void setCpuUsage(Double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }
    
    public Double getMemoryUsage() {
        return memoryUsage;
    }
    
    public void setMemoryUsage(Double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }
    
    public String getReportFilePath() {
        return reportFilePath;
    }
    
    public void setReportFilePath(String reportFilePath) {
        this.reportFilePath = reportFilePath;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}