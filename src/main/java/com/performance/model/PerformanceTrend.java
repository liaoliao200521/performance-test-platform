package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 趋势分析实体类
 * 用于存储和管理性能指标的趋势分析结果
 */
@Entity
@Table(name = "performance_trends", indexes = {
    @Index(name = "idx_trend_name", columnList = "trend_name"),
    @Index(name = "idx_trend_status", columnList = "trend_status"),
    @Index(name = "idx_metric_name", columnList = "metric_name"),
    @Index(name = "idx_analysis_period", columnList = "analysis_start_time,analysis_end_time"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
public class PerformanceTrend {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 趋势分析名称
     */
    @NotBlank(message = "趋势分析名称不能为空")
    @Size(max = 100, message = "趋势分析名称长度不能超过100字符")
    @Column(name = "trend_name", nullable = false, length = 100)
    private String trendName;
    
    /**
     * 指标名称
     */
    @NotBlank(message = "指标名称不能为空")
    @Size(max = 100, message = "指标名称长度不能超过100字符")
    @Column(name = "metric_name", nullable = false, length = 100)
    private String metricName;
    
    /**
     * 测试场景名称
     */
    @Size(max = 100, message = "测试场景名称长度不能超过100字符")
    @Column(name = "test_scenario", length = 100)
    private String testScenario;
    
    /**
     * 趋势分析状态
     */
    @NotNull(message = "趋势分析状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "trend_status", nullable = false)
    private TrendStatus trendStatus = TrendStatus.PENDING;
    
    /**
     * 分析周期类型
     */
    @NotNull(message = "分析周期类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "analysis_period_type", nullable = false)
    private AnalysisPeriodType analysisPeriodType;
    
    /**
     * 分析开始时间
     */
    @NotNull(message = "分析开始时间不能为空")
    @Column(name = "analysis_start_time", nullable = false)
    private LocalDateTime analysisStartTime;
    
    /**
     * 分析结束时间
     */
    @NotNull(message = "分析结束时间不能为空")
    @Column(name = "analysis_end_time", nullable = false)
    private LocalDateTime analysisEndTime;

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
     * 分析的数据点数量
     */
    @Min(value = 2, message = "数据点数量必须至少为2")
    @Column(name = "data_points_count")
    private Integer dataPointsCount;
    
    /**
     * 趋势方向
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "trend_direction")
    private TrendDirection trendDirection;
    
    /**
     * 趋势强度（0-1之间的值）
     */
    @DecimalMin(value = "0.0", message = "趋势强度不能小于0")
    @DecimalMax(value = "1.0", message = "趋势强度不能大于1")
    @Column(name = "trend_strength")
    private Double trendStrength;
    
    /**
     * 相关系数（R值）
     */
    @DecimalMin(value = "-1.0", message = "相关系数不能小于-1")
    @DecimalMax(value = "1.0", message = "相关系数不能大于1")
    @Column(name = "correlation_coefficient")
    private Double correlationCoefficient;
    
    /**
     * 线性回归斜率
     */
    @Column(name = "linear_regression_slope")
    private Double linearRegressionSlope;
    
    /**
     * 线性回归截距
     */
    @Column(name = "linear_regression_intercept")
    private Double linearRegressionIntercept;
    
    /**
     * 均值
     */
    @Min(value = 0, message = "均值不能为负数")
    @Column(name = "mean_value")
    private Double meanValue;
    
    /**
     * 标准差
     */
    @Min(value = 0, message = "标准差不能为负数")
    @Column(name = "standard_deviation")
    private Double standardDeviation;
    
    /**
     * 最小值
     */
    @Column(name = "min_value")
    private Double minValue;
    
    /**
     * 最大值
     */
    @Column(name = "max_value")
    private Double maxValue;
    
    /**
     * 变异系数
     */
    @Min(value = 0, message = "变异系数不能为负数")
    @Column(name = "coefficient_of_variation")
    private Double coefficientOfVariation;
    
    /**
     * 季节性检测结果
     */
    @Column(name = "seasonality_detected")
    private Boolean seasonalityDetected = false;
    
    /**
     * 季节性周期（小时）
     */
    @Min(value = 1, message = "季节性周期必须大于0")
    @Column(name = "seasonality_period_hours")
    private Integer seasonalityPeriodHours;
    
    /**
     * 异常点数量
     */
    @Min(value = 0, message = "异常点数量不能为负数")
    @Column(name = "outlier_count")
    private Integer outlierCount = 0;
    
    /**
     * 预测准确性（如果有预测的话）
     */
    @DecimalMin(value = "0.0", message = "预测准确性不能小于0")
    @DecimalMax(value = "100.0", message = "预测准确性不能大于100")
    @Column(name = "prediction_accuracy")
    private Double predictionAccuracy;
    
    /**
     * 趋势分析摘要
     */
    @Size(max = 1000, message = "趋势分析摘要长度不能超过1000字符")
    @Column(name = "trend_summary", length = 1000)
    private String trendSummary;
    
    /**
     * 详细分析结果（JSON格式）
     */
    @Lob
    @Column(name = "detailed_analysis_results")
    private String detailedAnalysisResults;
    
    /**
     * 趋势建议
     */
    @Size(max = 2000, message = "趋势建议长度不能超过2000字符")
    @Column(name = "trend_recommendations", length = 2000)
    private String trendRecommendations;
    
    /**
     * 趋势分析数据
     */
    @Lob
    @Column(name = "trend_analysis_data")
    private String trendAnalysisData;
    
    /**
     * 分析者
     */
    @Size(max = 50, message = "分析者长度不能超过50字符")
    @Column(name = "analyzed_by", length = 50)
    private String analyzedBy;
    
    /**
     * 分析开始时间
     */
    @Column(name = "analysis_execution_start_time")
    private LocalDateTime analysisExecutionStartTime;
    
    /**
     * 分析结束时间
     */
    @Column(name = "analysis_execution_end_time")
    private LocalDateTime analysisExecutionEndTime;
    
    /**
     * 分析执行耗时（毫秒）
     */
    @Min(value = 0, message = "分析执行耗时不能为负数")
    @Column(name = "analysis_duration_ms")
    private Long analysisDurationMs;
    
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
     * 趋势分析状态枚举
     */
    public enum TrendStatus {
        PENDING("待分析"),
        ANALYZING("分析中"),
        COMPLETED("已完成"),
        FAILED("分析失败");
        
        private final String description;
        
        TrendStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 分析周期类型枚举
     */
    public enum AnalysisPeriodType {
        HOURLY("小时"),
        DAILY("天"),
        WEEKLY("周"),
        MONTHLY("月"),
        CUSTOM("自定义");
        
        private final String description;
        
        AnalysisPeriodType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 趋势方向枚举
     */
    public enum TrendDirection {
        STRONGLY_INCREASING("强烈上升"),
        INCREASING("上升"),
        STABLE("稳定"),
        DECREASING("下降"),
        STRONGLY_DECREASING("强烈下降"),
        FLUCTUATING("波动"),
        NO_CLEAR_TREND("无明显趋势");
        
        private final String description;
        
        TrendDirection(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 趋势统计信息类
     */
    public static class TrendStatistics {
        private long totalTrends;
        private long completedTrends;
        private long failedTrends;
        private long analyzingTrends;
        private double avgAnalysisTime;
        private long upwardTrends;
        private long downwardTrends;
        
        public TrendStatistics() {}
        
        public TrendStatistics(long totalTrends, long completedTrends, long failedTrends,
                             long analyzingTrends, double avgAnalysisTime, long upwardTrends, long downwardTrends) {
            this.totalTrends = totalTrends;
            this.completedTrends = completedTrends;
            this.failedTrends = failedTrends;
            this.analyzingTrends = analyzingTrends;
            this.avgAnalysisTime = avgAnalysisTime;
            this.upwardTrends = upwardTrends;
            this.downwardTrends = downwardTrends;
        }
        
        // Getters and Setters
        public long getTotalTrends() {
            return totalTrends;
        }
        
        public void setTotalTrends(long totalTrends) {
            this.totalTrends = totalTrends;
        }
        
        public long getCompletedTrends() {
            return completedTrends;
        }
        
        public void setCompletedTrends(long completedTrends) {
            this.completedTrends = completedTrends;
        }
        
        public long getFailedTrends() {
            return failedTrends;
        }
        
        public void setFailedTrends(long failedTrends) {
            this.failedTrends = failedTrends;
        }
        
        public long getAnalyzingTrends() {
            return analyzingTrends;
        }
        
        public void setAnalyzingTrends(long analyzingTrends) {
            this.analyzingTrends = analyzingTrends;
        }
        
        public double getAvgAnalysisTime() {
            return avgAnalysisTime;
        }
        
        public void setAvgAnalysisTime(double avgAnalysisTime) {
            this.avgAnalysisTime = avgAnalysisTime;
        }
        
        public long getUpwardTrends() {
            return upwardTrends;
        }
        
        public void setUpwardTrends(long upwardTrends) {
            this.upwardTrends = upwardTrends;
        }
        
        public long getDownwardTrends() {
            return downwardTrends;
        }
        
        public void setDownwardTrends(long downwardTrends) {
            this.downwardTrends = downwardTrends;
        }
    }
    
    /**
     * 趋势方向分布类
     */
    public static class TrendDirectionDistribution {
        private long upward;
        private long downward;
        private long stable;
        private long volatileCount;
        
        public TrendDirectionDistribution() {}
        
        public TrendDirectionDistribution(long upward, long downward, long stable, long volatileCount) {
            this.upward = upward;
            this.downward = downward;
            this.stable = stable;
            this.volatileCount = volatileCount;
        }
        
        // Getters and Setters
        public long getUpward() {
            return upward;
        }
        
        public void setUpward(long upward) {
            this.upward = upward;
        }
        
        public long getDownward() {
            return downward;
        }
        
        public void setDownward(long downward) {
            this.downward = downward;
        }
        
        public long getStable() {
            return stable;
        }
        
        public void setStable(long stable) {
            this.stable = stable;
        }
        
        public long getVolatileCount() {
            return volatileCount;
        }
        
        public void setVolatileCount(long volatileCount) {
            this.volatileCount = volatileCount;
        }
    }
    
    /**
     * 趋势强度统计信息类
     */
    public static class TrendStrengthStatistics {
        private double average;
        private double minimum;
        private double maximum;
        private double standardDeviation;
        
        public TrendStrengthStatistics() {}
        
        public TrendStrengthStatistics(double average, double minimum, double maximum, double standardDeviation) {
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
    public PerformanceTrend() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.trendStatus = TrendStatus.PENDING;
        this.outlierCount = 0;
        this.seasonalityDetected = false;
    }
    
    public PerformanceTrend(String trendName, String metricName, AnalysisPeriodType analysisPeriodType) {
        this();
        this.trendName = trendName;
        this.metricName = metricName;
        this.analysisPeriodType = analysisPeriodType;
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
        
        // 自动计算分析执行耗时
        if (analysisExecutionStartTime != null && analysisExecutionEndTime != null) {
            analysisDurationMs = java.time.Duration.between(analysisExecutionStartTime, analysisExecutionEndTime).toMillis();
        }
        
        // 自动计算变异系数
        if (meanValue != null && standardDeviation != null && meanValue > 0) {
            coefficientOfVariation = standardDeviation / meanValue;
        }
    }
    
    // 业务方法
    
    /**
     * 开始趋势分析
     */
    public void startAnalysis(String analyzedBy) {
        this.trendStatus = TrendStatus.ANALYZING;
        this.analyzedBy = analyzedBy;
        this.analysisExecutionStartTime = LocalDateTime.now();
        this.errorMessage = null;
    }
    
    /**
     * 完成趋势分析
     */
    public void completeAnalysis() {
        this.trendStatus = TrendStatus.COMPLETED;
        this.analysisExecutionEndTime = LocalDateTime.now();
        
        if (this.analysisExecutionStartTime != null) {
            this.analysisDurationMs = java.time.Duration.between(this.analysisExecutionStartTime, this.analysisExecutionEndTime).toMillis();
        }
        
        // 根据相关系数确定趋势方向和强度
        determineTrendDirectionAndStrength();
    }
    
    /**
     * 趋势分析失败
     */
    public void failAnalysis(String errorMessage) {
        this.trendStatus = TrendStatus.FAILED;
        this.analysisExecutionEndTime = LocalDateTime.now();
        this.errorMessage = errorMessage;
        
        if (this.analysisExecutionStartTime != null) {
            this.analysisDurationMs = java.time.Duration.between(this.analysisExecutionStartTime, this.analysisExecutionEndTime).toMillis();
        }
    }
    
    /**
     * 根据相关系数确定趋势方向和强度
     */
    private void determineTrendDirectionAndStrength() {
        if (correlationCoefficient == null) {
            return;
        }
        
        double absCorr = Math.abs(correlationCoefficient);
        this.trendStrength = absCorr;
        
        if (absCorr < 0.3) {
            this.trendDirection = TrendDirection.NO_CLEAR_TREND;
        } else if (correlationCoefficient > 0) {
            if (absCorr >= 0.8) {
                this.trendDirection = TrendDirection.STRONGLY_INCREASING;
            } else {
                this.trendDirection = TrendDirection.INCREASING;
            }
        } else {
            if (absCorr >= 0.8) {
                this.trendDirection = TrendDirection.STRONGLY_DECREASING;
            } else {
                this.trendDirection = TrendDirection.DECREASING;
            }
        }
        
        // 如果标准差相对于均值较大，可能是波动趋势
        if (coefficientOfVariation != null && coefficientOfVariation > 0.5 && absCorr < 0.6) {
            this.trendDirection = TrendDirection.FLUCTUATING;
        }
    }
    
    /**
     * 检查分析是否完成
     */
    public boolean isCompleted() {
        return TrendStatus.COMPLETED.equals(this.trendStatus);
    }
    
    /**
     * 检查分析是否成功
     */
    public boolean isSuccessful() {
        return TrendStatus.COMPLETED.equals(this.trendStatus) && 
               this.errorMessage == null;
    }
    
    /**
     * 获取趋势强度描述
     */
    public String getTrendStrengthDescription() {
        if (trendStrength == null) {
            return "未知";
        }
        
        if (trendStrength >= 0.8) {
            return "强";
        } else if (trendStrength >= 0.5) {
            return "中等";
        } else if (trendStrength >= 0.3) {
            return "弱";
        } else {
            return "很弱";
        }
    }
    
    /**
     * 获取变异程度描述
     */
    public String getVariabilityDescription() {
        if (coefficientOfVariation == null) {
            return "未知";
        }
        
        if (coefficientOfVariation <= 0.1) {
            return "变异很小";
        } else if (coefficientOfVariation <= 0.25) {
            return "变异较小";
        } else if (coefficientOfVariation <= 0.5) {
            return "变异中等";
        } else {
            return "变异较大";
        }
    }
    
    /**
     * 获取分析执行耗时描述
     */
    public String getAnalysisDurationDescription() {
        if (analysisDurationMs == null) {
            return "未知";
        }
        
        if (analysisDurationMs < 1000) {
            return analysisDurationMs + "毫秒";
        } else if (analysisDurationMs < 60000) {
            return String.format("%.1f秒", analysisDurationMs / 1000.0);
        } else {
            return String.format("%.1f分钟", analysisDurationMs / 60000.0);
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTrendName() {
        return trendName;
    }
    
    public void setTrendName(String trendName) {
        this.trendName = trendName;
    }
    
    public String getMetricName() {
        return metricName;
    }
    
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    public String getTestScenario() {
        return testScenario;
    }
    
    public void setTestScenario(String testScenario) {
        this.testScenario = testScenario;
    }
    
    public TrendStatus getTrendStatus() {
        return trendStatus;
    }
    
    public void setTrendStatus(TrendStatus trendStatus) {
        this.trendStatus = trendStatus;
    }
    
    public AnalysisPeriodType getAnalysisPeriodType() {
        return analysisPeriodType;
    }
    
    public void setAnalysisPeriodType(AnalysisPeriodType analysisPeriodType) {
        this.analysisPeriodType = analysisPeriodType;
    }
    
    public LocalDateTime getAnalysisStartTime() {
        return analysisStartTime;
    }
    
    public void setAnalysisStartTime(LocalDateTime analysisStartTime) {
        this.analysisStartTime = analysisStartTime;
    }
    
    public LocalDateTime getAnalysisEndTime() {
        return analysisEndTime;
    }
    
    public void setAnalysisEndTime(LocalDateTime analysisEndTime) {
        this.analysisEndTime = analysisEndTime;
    }
    
    public Integer getDataPointsCount() {
        return dataPointsCount;
    }
    
    public void setDataPointsCount(Integer dataPointsCount) {
        this.dataPointsCount = dataPointsCount;
    }
    
    public TrendDirection getTrendDirection() {
        return trendDirection;
    }
    
    public void setTrendDirection(TrendDirection trendDirection) {
        this.trendDirection = trendDirection;
    }
    
    public Double getTrendStrength() {
        return trendStrength;
    }
    
    public void setTrendStrength(Double trendStrength) {
        this.trendStrength = trendStrength;
    }
    
    public Double getCorrelationCoefficient() {
        return correlationCoefficient;
    }
    
    public void setCorrelationCoefficient(Double correlationCoefficient) {
        this.correlationCoefficient = correlationCoefficient;
    }
    
    public Double getLinearRegressionSlope() {
        return linearRegressionSlope;
    }
    
    public void setLinearRegressionSlope(Double linearRegressionSlope) {
        this.linearRegressionSlope = linearRegressionSlope;
    }
    
    public Double getLinearRegressionIntercept() {
        return linearRegressionIntercept;
    }
    
    public void setLinearRegressionIntercept(Double linearRegressionIntercept) {
        this.linearRegressionIntercept = linearRegressionIntercept;
    }
    
    public Double getMeanValue() {
        return meanValue;
    }
    
    public void setMeanValue(Double meanValue) {
        this.meanValue = meanValue;
    }
    
    public Double getStandardDeviation() {
        return standardDeviation;
    }
    
    public void setStandardDeviation(Double standardDeviation) {
        this.standardDeviation = standardDeviation;
    }
    
    public Double getMinValue() {
        return minValue;
    }
    
    public void setMinValue(Double minValue) {
        this.minValue = minValue;
    }
    
    public Double getMaxValue() {
        return maxValue;
    }
    
    public void setMaxValue(Double maxValue) {
        this.maxValue = maxValue;
    }
    
    public Double getCoefficientOfVariation() {
        return coefficientOfVariation;
    }
    
    public void setCoefficientOfVariation(Double coefficientOfVariation) {
        this.coefficientOfVariation = coefficientOfVariation;
    }
    
    public Boolean getSeasonalityDetected() {
        return seasonalityDetected;
    }
    
    public void setSeasonalityDetected(Boolean seasonalityDetected) {
        this.seasonalityDetected = seasonalityDetected;
    }
    
    public Integer getSeasonalityPeriodHours() {
        return seasonalityPeriodHours;
    }
    
    public void setSeasonalityPeriodHours(Integer seasonalityPeriodHours) {
        this.seasonalityPeriodHours = seasonalityPeriodHours;
    }
    
    public Integer getOutlierCount() {
        return outlierCount;
    }
    
    public void setOutlierCount(Integer outlierCount) {
        this.outlierCount = outlierCount;
    }
    
    public Double getPredictionAccuracy() {
        return predictionAccuracy;
    }
    
    public void setPredictionAccuracy(Double predictionAccuracy) {
        this.predictionAccuracy = predictionAccuracy;
    }
    
    public String getTrendSummary() {
        return trendSummary;
    }
    
    public void setTrendSummary(String trendSummary) {
        this.trendSummary = trendSummary;
    }
    
    public String getDetailedAnalysisResults() {
        return detailedAnalysisResults;
    }
    
    public void setDetailedAnalysisResults(String detailedAnalysisResults) {
        this.detailedAnalysisResults = detailedAnalysisResults;
    }
    
    public String getTrendRecommendations() {
        return trendRecommendations;
    }
    
    public void setTrendRecommendations(String trendRecommendations) {
        this.trendRecommendations = trendRecommendations;
    }
    
    public String getTrendAnalysisData() {
        return trendAnalysisData;
    }
    
    public void setTrendAnalysisData(String trendAnalysisData) {
        this.trendAnalysisData = trendAnalysisData;
    }
    
    public String getAnalyzedBy() {
        return analyzedBy;
    }
    
    public void setAnalyzedBy(String analyzedBy) {
        this.analyzedBy = analyzedBy;
    }
    
    public LocalDateTime getAnalysisExecutionStartTime() {
        return analysisExecutionStartTime;
    }
    
    public void setAnalysisExecutionStartTime(LocalDateTime analysisExecutionStartTime) {
        this.analysisExecutionStartTime = analysisExecutionStartTime;
    }
    
    public LocalDateTime getAnalysisExecutionEndTime() {
        return analysisExecutionEndTime;
    }
    
    public void setAnalysisExecutionEndTime(LocalDateTime analysisExecutionEndTime) {
        this.analysisExecutionEndTime = analysisExecutionEndTime;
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
    
    public Long getAnalysisDurationMs() {
        return analysisDurationMs;
    }
    
    public void setAnalysisDurationMs(Long analysisDurationMs) {
        this.analysisDurationMs = analysisDurationMs;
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
        PerformanceTrend that = (PerformanceTrend) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "PerformanceTrend{" +
                "id=" + id +
                ", trendName='" + trendName + '\'' +
                ", metricName='" + metricName + '\'' +
                ", trendStatus=" + trendStatus +
                ", analysisPeriodType=" + analysisPeriodType +
                ", trendDirection=" + trendDirection +
                ", trendStrength=" + trendStrength +
                ", correlationCoefficient=" + correlationCoefficient +
                ", createdAt=" + createdAt +
                '}';
    }
}