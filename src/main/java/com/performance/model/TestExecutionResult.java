package com.performance.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 测试执行结果模型类
 * 用于记录和分析性能测试的执行结果
 */
@Entity
@Table(name = "test_execution_results", indexes = {
    @Index(name = "idx_result_execution_id", columnList = "execution_id"),
    @Index(name = "idx_result_status", columnList = "execution_status"),
    @Index(name = "idx_result_start_time", columnList = "start_time")
})
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class TestExecutionResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 关联的场景配置
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_config_id")
    @JsonIgnore
    private ScenarioConfig scenarioConfig;
    
    /**
     * 执行ID - 唯一标识一次测试执行
     */
    @NotBlank(message = "执行ID不能为空")
    @Size(max = 50, message = "执行ID长度不能超过50字符")
    @Column(name = "execution_id", nullable = false, unique = true, length = 50)
    private String executionId;
    
    /**
     * 测试场景名称
     */
    @NotBlank(message = "测试场景不能为空")
    @Size(max = 100, message = "测试场景长度不能超过100字符")
    @Column(name = "test_scenario", nullable = false, length = 100)
    private String testScenario;
    
    /**
     * 执行状态
     */
    @NotNull(message = "执行状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "execution_status", nullable = false)
    private ExecutionStatus executionStatus;
    
    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    /**
     * 执行持续时间（秒）
     */
    @Min(value = 0, message = "持续时间不能为负数")
    @Column(name = "duration_seconds")
    private Long durationSeconds;
    
    /**
     * 总请求数
     */
    @Min(value = 0, message = "总请求数不能为负数")
    @Column(name = "total_requests")
    private Long totalRequests = 0L;
    
    /**
     * 成功请求数
     */
    @Min(value = 0, message = "成功请求数不能为负数")
    @Column(name = "successful_requests")
    private Long successfulRequests = 0L;
    
    /**
     * 失败请求数
     */
    @Min(value = 0, message = "失败请求数不能为负数")
    @Column(name = "failed_requests")
    private Long failedRequests = 0L;
    
    /**
     * 错误率（百分比）
     */
    @DecimalMin(value = "0.0", message = "错误率不能为负数")
    @DecimalMax(value = "100.0", message = "错误率不能超过100%")
    @Column(name = "error_rate")
    private Double errorRate = 0.0;
    
    /**
     * 平均响应时间（毫秒）
     */
    @Min(value = 0, message = "平均响应时间不能为负数")
    @Column(name = "avg_response_time")
    private Double avgResponseTime;
    
    /**
     * 最小响应时间（毫秒）
     */
    @Min(value = 0, message = "最小响应时间不能为负数")
    @Column(name = "min_response_time")
    private Double minResponseTime;
    
    /**
     * 最大响应时间（毫秒）
     */
    @Min(value = 0, message = "最大响应时间不能为负数")
    @Column(name = "max_response_time")
    private Double maxResponseTime;
    
    /**
     * P50响应时间（毫秒）
     */
    @Min(value = 0, message = "P50响应时间不能为负数")
    @Column(name = "p50_response_time")
    private Double p50ResponseTime;
    
    /**
     * P90响应时间（毫秒）
     */
    @Min(value = 0, message = "P90响应时间不能为负数")
    @Column(name = "p90_response_time")
    private Double p90ResponseTime;
    
    /**
     * P95响应时间（毫秒）
     */
    @Min(value = 0, message = "P95响应时间不能为负数")
    @Column(name = "p95_response_time")
    private Double p95ResponseTime;
    
    /**
     * P99响应时间（毫秒）
     */
    @Min(value = 0, message = "P99响应时间不能为负数")
    @Column(name = "p99_response_time")
    private Double p99ResponseTime;
    
    /**
     * 平均TPS（每秒事务数）
     */
    @Min(value = 0, message = "平均TPS不能为负数")
    @Column(name = "avg_tps")
    private Double avgTps;
    
    /**
     * 峰值TPS
     */
    @Min(value = 0, message = "峰值TPS不能为负数")
    @Column(name = "peak_tps")
    private Double peakTps;
    
    /**
     * 并发用户数
     */
    @Min(value = 1, message = "并发用户数必须大于0")
    @Column(name = "concurrent_users")
    private Integer concurrentUsers;
    
    /**
     * 测试环境
     */
    @Size(max = 50, message = "测试环境长度不能超过50字符")
    @Column(name = "test_environment", length = 50)
    private String testEnvironment;
    
    /**
     * 使用的执行引擎
     */
    @Size(max = 30, message = "执行引擎长度不能超过30字符")
    @Column(name = "execution_engine", length = 30)
    private String executionEngine;
    
    /**
     * 执行备注
     */
    @Size(max = 500, message = "执行备注长度不能超过500字符")
    @Column(name = "execution_notes", length = 500)
    private String executionNotes;
    
    /**
     * 详细结果JSON数据
     */
    @Lob
    @Column(name = "detailed_results")
    private String detailedResults;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * 执行状态枚举
     */
    public enum ExecutionStatus {
        RUNNING("执行中"),
        COMPLETED("已完成"),
        FAILED("执行失败"),
        CANCELLED("已取消"),
        TIMEOUT("执行超时");
        
        private final String description;
        
        ExecutionStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public TestExecutionResult() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.executionStatus = ExecutionStatus.RUNNING;
    }
    
    public TestExecutionResult(String executionId, String testScenario) {
        this();
        this.executionId = executionId;
        this.testScenario = testScenario;
        this.startTime = LocalDateTime.now();
    }
    
    // JPA回调方法
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        
        // 自动计算持续时间
        if (startTime != null && endTime != null) {
            durationSeconds = java.time.Duration.between(startTime, endTime).getSeconds();
        }
        
        // 自动计算错误率
        if (totalRequests != null && totalRequests > 0) {
            errorRate = (failedRequests != null ? failedRequests : 0) * 100.0 / totalRequests;
        }
    }
    
    // 业务方法
    
    /**
     * 完成执行
     */
    public void completeExecution() {
        this.executionStatus = ExecutionStatus.COMPLETED;
        this.endTime = LocalDateTime.now();
        if (this.startTime != null) {
            this.durationSeconds = java.time.Duration.between(this.startTime, this.endTime).getSeconds();
        }
    }
    
    /**
     * 失败执行
     */
    public void failExecution(String reason) {
        this.executionStatus = ExecutionStatus.FAILED;
        this.endTime = LocalDateTime.now();
        this.executionNotes = reason;
        if (this.startTime != null) {
            this.durationSeconds = java.time.Duration.between(this.startTime, this.endTime).getSeconds();
        }
    }
    
    /**
     * 取消执行
     */
    public void cancelExecution() {
        this.executionStatus = ExecutionStatus.CANCELLED;
        this.endTime = LocalDateTime.now();
        if (this.startTime != null) {
            this.durationSeconds = java.time.Duration.between(this.startTime, this.endTime).getSeconds();
        }
    }
    
    /**
     * 检查执行是否完成
     */
    public boolean isCompleted() {
        return ExecutionStatus.COMPLETED.equals(this.executionStatus) ||
               ExecutionStatus.FAILED.equals(this.executionStatus) ||
               ExecutionStatus.CANCELLED.equals(this.executionStatus) ||
               ExecutionStatus.TIMEOUT.equals(this.executionStatus);
    }
    
    /**
     * 检查执行是否成功
     */
    public boolean isSuccessful() {
        return ExecutionStatus.COMPLETED.equals(this.executionStatus);
    }
    
    /**
     * 计算成功率
     */
    public Double getSuccessRate() {
        if (totalRequests == null || totalRequests == 0) {
            return 100.0;
        }
        return (successfulRequests != null ? successfulRequests : 0) * 100.0 / totalRequests;
    }
    
    /**
     * 获取执行效率评级
     */
    public String getPerformanceGrade() {
        if (avgResponseTime == null) {
            return "未知";
        }
        
        if (avgResponseTime <= 100) {
            return "优秀";
        } else if (avgResponseTime <= 500) {
            return "良好";
        } else if (avgResponseTime <= 1000) {
            return "一般";
        } else if (avgResponseTime <= 3000) {
            return "较差";
        } else {
            return "差";
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public ScenarioConfig getScenarioConfig() {
        return scenarioConfig;
    }
    
    public void setScenarioConfig(ScenarioConfig scenarioConfig) {
        this.scenarioConfig = scenarioConfig;
    }
    
    public String getExecutionId() {
        return executionId;
    }
    
    public void setExecutionId(String executionId) {
        this.executionId = executionId;
    }
    
    public String getTestScenario() {
        return testScenario;
    }
    
    public void setTestScenario(String testScenario) {
        this.testScenario = testScenario;
    }
    
    public ExecutionStatus getExecutionStatus() {
        return executionStatus;
    }
    
    public void setExecutionStatus(ExecutionStatus executionStatus) {
        this.executionStatus = executionStatus;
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
    
    public Double getErrorRate() {
        return errorRate;
    }
    
    public void setErrorRate(Double errorRate) {
        this.errorRate = errorRate;
    }
    
    public Double getAvgResponseTime() {
        return avgResponseTime;
    }
    
    public void setAvgResponseTime(Double avgResponseTime) {
        this.avgResponseTime = avgResponseTime;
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
    
    public Double getP50ResponseTime() {
        return p50ResponseTime;
    }
    
    public void setP50ResponseTime(Double p50ResponseTime) {
        this.p50ResponseTime = p50ResponseTime;
    }
    
    public Double getP90ResponseTime() {
        return p90ResponseTime;
    }
    
    public void setP90ResponseTime(Double p90ResponseTime) {
        this.p90ResponseTime = p90ResponseTime;
    }
    
    public Double getP95ResponseTime() {
        return p95ResponseTime;
    }
    
    public void setP95ResponseTime(Double p95ResponseTime) {
        this.p95ResponseTime = p95ResponseTime;
    }
    
    public Double getP99ResponseTime() {
        return p99ResponseTime;
    }
    
    public void setP99ResponseTime(Double p99ResponseTime) {
        this.p99ResponseTime = p99ResponseTime;
    }
    
    public Double getAvgTps() {
        return avgTps;
    }
    
    public void setAvgTps(Double avgTps) {
        this.avgTps = avgTps;
    }
    
    public Double getPeakTps() {
        return peakTps;
    }
    
    public void setPeakTps(Double peakTps) {
        this.peakTps = peakTps;
    }
    
    public Integer getConcurrentUsers() {
        return concurrentUsers;
    }
    
    public void setConcurrentUsers(Integer concurrentUsers) {
        this.concurrentUsers = concurrentUsers;
    }
    
    public String getTestEnvironment() {
        return testEnvironment;
    }
    
    public void setTestEnvironment(String testEnvironment) {
        this.testEnvironment = testEnvironment;
    }
    
    public String getExecutionEngine() {
        return executionEngine;
    }
    
    public void setExecutionEngine(String executionEngine) {
        this.executionEngine = executionEngine;
    }
    
    public String getExecutionNotes() {
        return executionNotes;
    }
    
    public void setExecutionNotes(String executionNotes) {
        this.executionNotes = executionNotes;
    }
    
    public String getDetailedResults() {
        return detailedResults;
    }
    
    public void setDetailedResults(String detailedResults) {
        this.detailedResults = detailedResults;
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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TestExecutionResult that = (TestExecutionResult) o;
        return Objects.equals(executionId, that.executionId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(executionId);
    }
    
    @Override
    public String toString() {
        return "TestExecutionResult{" +
                "id=" + id +
                ", executionId='" + executionId + '\'' +
                ", testScenario='" + testScenario + '\'' +
                ", executionStatus=" + executionStatus +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", durationSeconds=" + durationSeconds +
                ", totalRequests=" + totalRequests +
                ", errorRate=" + errorRate +
                ", avgResponseTime=" + avgResponseTime +
                ", avgTps=" + avgTps +
                '}';
    }
}
