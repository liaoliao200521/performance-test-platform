package com.performance.service;

import com.performance.model.PerformanceTrend;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 性能趋势分析服务接口
 * 提供性能趋势分析的业务逻辑处理
 */
public interface PerformanceTrendService {
    
    /**
     * 保存性能趋势分析
     */
    PerformanceTrend saveTrend(PerformanceTrend trend);
    
    /**
     * 根据ID查找趋势分析
     */
    Optional<PerformanceTrend> findById(Long id);
    
    /**
     * 根据趋势名称查找趋势分析
     */
    Optional<PerformanceTrend> findByTrendName(String trendName);
    
    /**
     * 根据指标名称查找趋势分析
     */
    List<PerformanceTrend> findByMetricName(String metricName);
    
    /**
     * 根据趋势状态查找趋势分析
     */
    List<PerformanceTrend> findByTrendStatus(PerformanceTrend.TrendStatus trendStatus);
    
    /**
     * 根据分析周期类型查找趋势分析
     */
    List<PerformanceTrend> findByAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType analysisPeriodType);
    
    /**
     * 根据趋势方向查找趋势分析
     */
    List<PerformanceTrend> findByTrendDirection(PerformanceTrend.TrendDirection trendDirection);
    
    /**
     * 根据创建时间范围查找趋势分析
     */
    List<PerformanceTrend> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找所有趋势分析
     */
    Page<PerformanceTrend> findAll(Pageable pageable);
    
    /**
     * 根据指标名称分页查找趋势分析
     */
    Page<PerformanceTrend> findByMetricName(String metricName, Pageable pageable);
    
    /**
     * 根据趋势状态分页查找趋势分析
     */
    Page<PerformanceTrend> findByTrendStatus(PerformanceTrend.TrendStatus trendStatus, Pageable pageable);
    
    /**
     * 根据分析周期类型分页查找趋势分析
     */
    Page<PerformanceTrend> findByAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType analysisPeriodType, Pageable pageable);
    
    /**
     * 根据趋势方向分页查找趋势分析
     */
    Page<PerformanceTrend> findByTrendDirection(PerformanceTrend.TrendDirection trendDirection, Pageable pageable);
    
    /**
     * 根据趋势名称模糊查找趋势分析
     */
    Page<PerformanceTrend> findByTrendNameContaining(String trendName, Pageable pageable);
    
    /**
     * 根据分析者查找趋势分析
     */
    List<PerformanceTrend> findByAnalyzedBy(String analyzedBy);
    
    /**
     * 查找高相关性趋势分析
     */
    List<PerformanceTrend> findHighCorrelationTrends(Double minCorrelation);
    
    /**
     * 查找强趋势分析
     */
    List<PerformanceTrend> findStrongTrends(Double minStrength);
    
    /**
     * 创建性能趋势分析
     */
    PerformanceTrend createTrend(String trendName, String metricName, 
                               PerformanceTrend.AnalysisPeriodType analysisPeriodType);
    
    /**
     * 开始趋势分析
     */
    PerformanceTrend startTrendAnalysis(Long id, String analyzedBy);
    
    /**
     * 完成趋势分析
     */
    PerformanceTrend completeTrendAnalysis(Long id, PerformanceTrend.TrendDirection trendDirection,
                                         Double trendStrength, Double correlationCoefficient);
    
    /**
     * 趋势分析失败
     */
    PerformanceTrend failTrendAnalysis(Long id, String errorMessage);
    
    /**
     * 更新趋势分析结果
     */
    PerformanceTrend updateTrendResults(Long id, String trendSummary, String trendAnalysisData,
                                      String trendRecommendations);
    
    /**
     * 删除趋势分析
     */
    void deleteById(Long id);
    
    /**
     * 根据指标名称删除趋势分析
     */
    void deleteByMetricName(String metricName);
    
    /**
     * 获取趋势分析统计信息
     */
    PerformanceTrend.TrendStatistics getTrendStatistics();
    
    /**
     * 获取趋势方向分布
     */
    PerformanceTrend.TrendDirectionDistribution getTrendDirectionDistribution();
    
    /**
     * 获取趋势强度统计
     */
    PerformanceTrend.TrendStrengthStatistics getTrendStrengthStatistics();
    
    /**
     * 获取指定时间范围内的趋势分析数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取指定状态的趋势分析数量
     */
    long countByTrendStatus(PerformanceTrend.TrendStatus trendStatus);
    
    /**
     * 获取指定周期类型的趋势分析数量
     */
    long countByAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType analysisPeriodType);
}