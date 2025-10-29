package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 性能比较分析实体类
 * 用于存储和管理多次测试执行的比较分析结果
 */
@Entity
@Table(name = "performance_comparisons", indexes = {
    @Index(name = "idx_baseline_execution", columnList = "baseline_execution_id"),
    @Index(name = "idx_target_execution", columnList = "target_execution_id"),
    @Index(name = "idx_comparison_created_at", columnList = "created_at")
})
public class PerformanceComparison {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     @Column(name = "test_time")
    private LocalDateTime testTime;

    // getter/setter 必须存在（避免属性无法映射）
    public LocalDateTime getTestTime() {
        return testTime;
    }

    public void setTestTime(LocalDateTime testTime) {
        this.testTime = testTime;
    }
    
    /**
     * 比较分析名称
     */
    @NotBlank(message = "比较分析名称不能为空")
    @Size(max = 100, message = "比较分析名称长度不能超过100字符")
    @Column(name = "comparison_name", nullable = false, length = 100)
    private String comparisonName;
    
    /**
     * 基线执行ID
     */
    @NotBlank(message = "基线执行ID不能为空")
    @Size(max = 50, message = "基线执行ID长度不能超过50字符")
    @Column(name = "baseline_execution_id", nullable = false, length = 50)
    private String baselineExecutionId;
    
    /**
     * 目标执行ID
     */
    @NotBlank(message = "目标执行ID不能为空")
    @Size(max = 50, message = "目标执行ID长度不能超过50字符")
    @Column(name = "target_execution_id", nullable = false, length = 50)
    private String targetExecutionId;
    
    /**
     * 比较状态
     */
    @NotNull(message = "比较状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "comparison_status", nullable = false)
    private ComparisonStatus comparisonStatus = ComparisonStatus.PENDING;
    
    /**
     * 比较类型
     */
    @NotNull(message = "比较类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "comparison_type", nullable = false)
    private ComparisonType comparisonType;
    
    /**
     * 响应时间变化百分比
     */
    @Column(name = "response_time_change_percent")
    private Double responseTimeChangePercent;
    
    /**
     * TPS变化百分比
     */
    @Column(name = "tps_change_percent")
    private Double tpsChangePercent;
    
    /**
     * 错误率变化百分比
     */
    @Column(name = "error_rate_change_percent")
    private Double errorRateChangePercent;
    
    /**
     * P95响应时间变化百分比
     */
    @Column(name = "p95_change_percent")
    private Double p95ChangePercent;
    
    /**
     * 总体性能变化评级
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "overall_performance_change")
    private PerformanceChange overallPerformanceChange;
    
    /**
     * 比较结果摘要
     */
    @Size(max = 1000, message = "比较结果摘要长度不能超过1000字符")
    @Column(name = "comparison_summary", length = 1000)
    private String comparisonSummary;
    
    /**
     * 详细比较结果（JSON格式）
     */
    @Lob
    @Column(name = "detailed_comparison_results")
    private String detailedComparisonResults;
    
    /**
     * 比较建议
     */
    @Size(max = 2000, message = "比较建议长度不能超过2000字符")
    @Column(name = "comparison_recommendations", length = 2000)
    private String comparisonRecommendations;
    
    /**
     * 执行者
     */
    @Size(max = 50, message = "执行者长度不能超过50字符")
    @Column(name = "executed_by", length = 50)
    private String executedBy;
    
    /**
     * 开始时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    /**
     * 执行耗时（毫秒）
     */
    @Min(value = 0, message = "执行耗时不能为负数")
    @Column(name = "execution_duration_ms")
    private Long executionDurationMs;
    
    /**
     * 错误信息
     */
    @Size(max = 1000, message = "错误信息长度不能超过1000字符")
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    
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
     * 比较状态枚举
     */
    public enum ComparisonStatus {
        PENDING("待处理"),
        PROCESSING("处理中"),
        COMPLETED("已完成"),
        FAILED("处理失败");
        
        private final String description;
        
        ComparisonStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 比较类型枚举
     */
    public enum ComparisonType {
        VERSION_COMPARISON("版本对比"),
        ENVIRONMENT_COMPARISON("环境对比"),
        CONFIG_COMPARISON("配置对比"),
        TIME_COMPARISON("时间对比"),
        OPTIMIZATION_COMPARISON("优化对比");
        
        private final String description;
        
        ComparisonType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 性能变化枚举
     */
    public enum PerformanceChange {
        SIGNIFICANTLY_IMPROVED("显著改善", 2),
        IMPROVED("改善", 1),
        NO_SIGNIFICANT_CHANGE("无显著变化", 0),
        DEGRADED("性能下降", -1),
        SIGNIFICANTLY_DEGRADED("显著下降", -2);
        
        private final String description;
        private final int score;
        
        PerformanceChange(String description, int score) {
            this.description = description;
            this.score = score;
        }
        
        public String getDescription() {
            return description;
        }
        
        public int getScore() {
            return score;
        }
    }
    
    /**
     * 比较统计信息类
     */
    public static class ComparisonStatistics {
        private long totalComparisons;
        private long completedComparisons;
        private long failedComparisons;
        private long processingComparisons;
        private double avgExecutionTime;
        private long improvements;
        private long degradations;
        
        public ComparisonStatistics() {}
        
        public ComparisonStatistics(long totalComparisons, long completedComparisons, long failedComparisons,
                                  long processingComparisons, double avgExecutionTime, long improvements, long degradations) {
            this.totalComparisons = totalComparisons;
            this.completedComparisons = completedComparisons;
            this.failedComparisons = failedComparisons;
            this.processingComparisons = processingComparisons;
            this.avgExecutionTime = avgExecutionTime;
            this.improvements = improvements;
            this.degradations = degradations;
        }
        
        // Getters and Setters
        public long getTotalComparisons() {
            return totalComparisons;
        }
        
        public void setTotalComparisons(long totalComparisons) {
            this.totalComparisons = totalComparisons;
        }
        
        public long getCompletedComparisons() {
            return completedComparisons;
        }
        
        public void setCompletedComparisons(long completedComparisons) {
            this.completedComparisons = completedComparisons;
        }
        
        public long getFailedComparisons() {
            return failedComparisons;
        }
        
        public void setFailedComparisons(long failedComparisons) {
            this.failedComparisons = failedComparisons;
        }
        
        public long getProcessingComparisons() {
            return processingComparisons;
        }
        
        public void setProcessingComparisons(long processingComparisons) {
            this.processingComparisons = processingComparisons;
        }
        
        public double getAvgExecutionTime() {
            return avgExecutionTime;
        }
        
        public void setAvgExecutionTime(double avgExecutionTime) {
            this.avgExecutionTime = avgExecutionTime;
        }
        
        public long getImprovements() {
            return improvements;
        }
        
        public void setImprovements(long improvements) {
            this.improvements = improvements;
        }
        
        public long getDegradations() {
            return degradations;
        }
        
        public void setDegradations(long degradations) {
            this.degradations = degradations;
        }
    }
    
    /**
     * 性能变化分布类
     */
    public static class PerformanceChangeDistribution {
        private long significantlyImproved;
        private long improved;
        private long noChange;
        private long degraded;
        private long significantlyDegraded;
        
        public PerformanceChangeDistribution() {}
        
        public PerformanceChangeDistribution(long significantlyImproved, long improved, long noChange,
                                           long degraded, long significantlyDegraded) {
            this.significantlyImproved = significantlyImproved;
            this.improved = improved;
            this.noChange = noChange;
            this.degraded = degraded;
            this.significantlyDegraded = significantlyDegraded;
        }
        
        // Getters and Setters
        public long getSignificantlyImproved() {
            return significantlyImproved;
        }
        
        public void setSignificantlyImproved(long significantlyImproved) {
            this.significantlyImproved = significantlyImproved;
        }
        
        public long getImproved() {
            return improved;
        }
        
        public void setImproved(long improved) {
            this.improved = improved;
        }
        
        public long getNoChange() {
            return noChange;
        }
        
        public void setNoChange(long noChange) {
            this.noChange = noChange;
        }
        
        public long getDegraded() {
            return degraded;
        }
        
        public void setDegraded(long degraded) {
            this.degraded = degraded;
        }
        
        public long getSignificantlyDegraded() {
            return significantlyDegraded;
        }
        
        public void setSignificantlyDegraded(long significantlyDegraded) {
            this.significantlyDegraded = significantlyDegraded;
        }
    }
    
    /**
     * 变化统计信息类
     */
    public static class ChangeStatistics {
        private double average;
        private double minimum;
        private double maximum;
        private double standardDeviation;
        
        public ChangeStatistics() {}
        
        public ChangeStatistics(double average, double minimum, double maximum, double standardDeviation) {
            this.average = average;
            this.minimum = minimum;
            this.maximum = maximum;
            this.standardDeviation = standardDeviation;
        }
        
        // Getters and Setters
        public double getAverage() {
            return average;
        }
        
        public void setAverage(double average) {
            this.average = average;
        }
        
        public double getMinimum() {
            return minimum;
        }
        
        public void setMinimum(double minimum) {
            this.minimum = minimum;
        }
        
        public double getMaximum() {
            return maximum;
        }
        
        public void setMaximum(double maximum) {
            this.maximum = maximum;
        }
        
        public double getStandardDeviation() {
            return standardDeviation;
        }
        
        public void setStandardDeviation(double standardDeviation) {
            this.standardDeviation = standardDeviation;
        }
    }
    
    // 构造函数
    public PerformanceComparison() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.comparisonStatus = ComparisonStatus.PENDING;
    }
    
    public PerformanceComparison(String comparisonName, String baselineExecutionId, 
                               String targetExecutionId, ComparisonType comparisonType) {
        this();
        this.comparisonName = comparisonName;
        this.baselineExecutionId = baselineExecutionId;
        this.targetExecutionId = targetExecutionId;
        this.comparisonType = comparisonType;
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
        
        // 自动计算执行耗时
        if (startTime != null && endTime != null) {
            executionDurationMs = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }
    
    // 业务方法
    
    /**
     * 开始比较
     */
    public void startComparison(String executedBy) {
        this.comparisonStatus = ComparisonStatus.PROCESSING;
        this.executedBy = executedBy;
        this.startTime = LocalDateTime.now();
        this.errorMessage = null;
    }
    
    /**
     * 完成比较
     */
    public void completeComparison() {
        this.comparisonStatus = ComparisonStatus.COMPLETED;
        this.endTime = LocalDateTime.now();
        
        if (this.startTime != null) {
            this.executionDurationMs = java.time.Duration.between(this.startTime, this.endTime).toMillis();
        }
        
        // 计算总体性能变化
        calculateOverallPerformanceChange();
    }
    
    /**
     * 比较失败
     */
    public void failComparison(String errorMessage) {
        this.comparisonStatus = ComparisonStatus.FAILED;
        this.endTime = LocalDateTime.now();
        this.errorMessage = errorMessage;
        
        if (this.startTime != null) {
            this.executionDurationMs = java.time.Duration.between(this.startTime, this.endTime).toMillis();
        }
    }
    
    /**
     * 计算总体性能变化
     */
    private void calculateOverallPerformanceChange() {
        int score = 0;
        int factors = 0;
        
        // 响应时间变化（权重：40%）
        if (responseTimeChangePercent != null) {
            if (responseTimeChangePercent <= -20) {
                score += 2; // 显著改善
            } else if (responseTimeChangePercent <= -5) {
                score += 1; // 改善
            } else if (responseTimeChangePercent <= 5) {
                score += 0; // 无显著变化
            } else if (responseTimeChangePercent <= 20) {
                score -= 1; // 性能下降
            } else {
                score -= 2; // 显著下降
            }
            factors++;
        }
        
        // TPS变化（权重：30%）
        if (tpsChangePercent != null) {
            if (tpsChangePercent >= 20) {
                score += 2; // 显著改善
            } else if (tpsChangePercent >= 5) {
                score += 1; // 改善
            } else if (tpsChangePercent >= -5) {
                score += 0; // 无显著变化
            } else if (tpsChangePercent >= -20) {
                score -= 1; // 性能下降
            } else {
                score -= 2; // 显著下降
            }
            factors++;
        }
        
        // 错误率变化（权重：30%）
        if (errorRateChangePercent != null) {
            if (errorRateChangePercent <= -50) {
                score += 2; // 显著改善
            } else if (errorRateChangePercent <= -10) {
                score += 1; // 改善
            } else if (errorRateChangePercent <= 10) {
                score += 0; // 无显著变化
            } else if (errorRateChangePercent <= 50) {
                score -= 1; // 性能下降
            } else {
                score -= 2; // 显著下降
            }
            factors++;
        }
        
        if (factors > 0) {
            double avgScore = (double) score / factors;
            if (avgScore >= 1.5) {
                this.overallPerformanceChange = PerformanceChange.SIGNIFICANTLY_IMPROVED;
            } else if (avgScore >= 0.5) {
                this.overallPerformanceChange = PerformanceChange.IMPROVED;
            } else if (avgScore >= -0.5) {
                this.overallPerformanceChange = PerformanceChange.NO_SIGNIFICANT_CHANGE;
            } else if (avgScore >= -1.5) {
                this.overallPerformanceChange = PerformanceChange.DEGRADED;
            } else {
                this.overallPerformanceChange = PerformanceChange.SIGNIFICANTLY_DEGRADED;
            }
        }
    }
    
    /**
     * 检查比较是否完成
     */
    public boolean isCompleted() {
        return ComparisonStatus.COMPLETED.equals(this.comparisonStatus);
    }
    
    /**
     * 检查比较是否成功
     */
    public boolean isSuccessful() {
        return ComparisonStatus.COMPLETED.equals(this.comparisonStatus) && 
               this.errorMessage == null;
    }
    
    /**
     * 获取执行耗时描述
     */
    public String getExecutionDurationDescription() {
        if (executionDurationMs == null) {
            return "未知";
        }
        
        if (executionDurationMs < 1000) {
            return executionDurationMs + "毫秒";
        } else if (executionDurationMs < 60000) {
            return String.format("%.1f秒", executionDurationMs / 1000.0);
        } else {
            return String.format("%.1f分钟", executionDurationMs / 60000.0);
        }
    }
    
    /**
     * 获取性能变化描述
     */
    public String getPerformanceChangeDescription() {
        if (overallPerformanceChange == null) {
            return "未分析";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append(overallPerformanceChange.getDescription());
        
        if (responseTimeChangePercent != null) {
            sb.append("，响应时间变化").append(String.format("%.1f%%", responseTimeChangePercent));
        }
        
        if (tpsChangePercent != null) {
            sb.append("，TPS变化").append(String.format("%.1f%%", tpsChangePercent));
        }
        
        return sb.toString();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getComparisonName() {
        return comparisonName;
    }
    
    public void setComparisonName(String comparisonName) {
        this.comparisonName = comparisonName;
    }
    
    public String getBaselineExecutionId() {
        return baselineExecutionId;
    }
    
    public void setBaselineExecutionId(String baselineExecutionId) {
        this.baselineExecutionId = baselineExecutionId;
    }
    
    public String getTargetExecutionId() {
        return targetExecutionId;
    }
    
    public void setTargetExecutionId(String targetExecutionId) {
        this.targetExecutionId = targetExecutionId;
    }
    
    public ComparisonStatus getComparisonStatus() {
        return comparisonStatus;
    }
    
    public void setComparisonStatus(ComparisonStatus comparisonStatus) {
        this.comparisonStatus = comparisonStatus;
    }
    
    public ComparisonType getComparisonType() {
        return comparisonType;
    }
    
    public void setComparisonType(ComparisonType comparisonType) {
        this.comparisonType = comparisonType;
    }
    
    public Double getResponseTimeChangePercent() {
        return responseTimeChangePercent;
    }
    
    public void setResponseTimeChangePercent(Double responseTimeChangePercent) {
        this.responseTimeChangePercent = responseTimeChangePercent;
    }
    
    public Double getTpsChangePercent() {
        return tpsChangePercent;
    }
    
    public void setTpsChangePercent(Double tpsChangePercent) {
        this.tpsChangePercent = tpsChangePercent;
    }
    
    public Double getErrorRateChangePercent() {
        return errorRateChangePercent;
    }
    
    public void setErrorRateChangePercent(Double errorRateChangePercent) {
        this.errorRateChangePercent = errorRateChangePercent;
    }
    
    public Double getP95ChangePercent() {
        return p95ChangePercent;
    }
    
    public void setP95ChangePercent(Double p95ChangePercent) {
        this.p95ChangePercent = p95ChangePercent;
    }
    
    public PerformanceChange getOverallPerformanceChange() {
        return overallPerformanceChange;
    }
    
    public void setOverallPerformanceChange(PerformanceChange overallPerformanceChange) {
        this.overallPerformanceChange = overallPerformanceChange;
    }
    
    public String getComparisonSummary() {
        return comparisonSummary;
    }
    
    public void setComparisonSummary(String comparisonSummary) {
        this.comparisonSummary = comparisonSummary;
    }
    
    public String getDetailedComparisonResults() {
        return detailedComparisonResults;
    }
    
    public void setDetailedComparisonResults(String detailedComparisonResults) {
        this.detailedComparisonResults = detailedComparisonResults;
    }
    
    public String getComparisonRecommendations() {
        return comparisonRecommendations;
    }
    
    public void setComparisonRecommendations(String comparisonRecommendations) {
        this.comparisonRecommendations = comparisonRecommendations;
    }
    
    public String getExecutedBy() {
        return executedBy;
    }
    
    public void setExecutedBy(String executedBy) {
        this.executedBy = executedBy;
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
    
    public Long getExecutionDurationMs() {
        return executionDurationMs;
    }
    
    public void setExecutionDurationMs(Long executionDurationMs) {
        this.executionDurationMs = executionDurationMs;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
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
        PerformanceComparison that = (PerformanceComparison) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "PerformanceComparison{" +
                "id=" + id +
                ", comparisonName='" + comparisonName + '\'' +
                ", baselineExecutionId='" + baselineExecutionId + '\'' +
                ", targetExecutionId='" + targetExecutionId + '\'' +
                ", comparisonStatus=" + comparisonStatus +
                ", comparisonType=" + comparisonType +
                ", overallPerformanceChange=" + overallPerformanceChange +
                ", createdAt=" + createdAt +
                '}';
    }
}