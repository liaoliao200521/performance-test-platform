package com.performance.repository;

import com.performance.model.PerformanceTrend;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 趋势分析数据访问层接口
 * 提供趋势分析的数据库操作
 */
@Repository
public interface PerformanceTrendRepository extends JpaRepository<PerformanceTrend, Long> {
    
    /**
     * 根据趋势名称查找
     */
    Optional<PerformanceTrend> findByTrendName(String trendName);
    
    /**
     * 根据指标名称查找趋势
     */
    List<PerformanceTrend> findByMetricName(String metricName);
    
    /**
     * 根据指标名称分页查找趋势
     */
    Page<PerformanceTrend> findByMetricName(String metricName, Pageable pageable);
    
    /**
     * 根据测试场景查找趋势
     */
    List<PerformanceTrend> findByTestScenario(String testScenario);
    
    /**
     * 根据测试场景分页查找趋势
     */
    Page<PerformanceTrend> findByTestScenario(String testScenario, Pageable pageable);
    
    /**
     * 根据趋势状态查找
     */
    List<PerformanceTrend> findByTrendStatus(PerformanceTrend.TrendStatus trendStatus);
    
    /**
     * 根据趋势状态分页查找
     */
    Page<PerformanceTrend> findByTrendStatus(PerformanceTrend.TrendStatus trendStatus, Pageable pageable);
    
    /**
     * 根据分析周期类型查找
     */
    List<PerformanceTrend> findByAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType analysisPeriodType);

    /**
     * 根据分析周期类型分页查找
     */
    Page<PerformanceTrend> findByAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType analysisPeriodType, Pageable pageable);
    
    /**
     * 根据趋势方向查找
     */
    List<PerformanceTrend> findByTrendDirection(PerformanceTrend.TrendDirection trendDirection);

    /**
     * 根据趋势方向分页查找
     */
    Page<PerformanceTrend> findByTrendDirection(PerformanceTrend.TrendDirection trendDirection, Pageable pageable);
    
    /**
     * 根据分析者查找趋势
     */
    List<PerformanceTrend> findByAnalyzedBy(String analyzedBy);
    
    /**
     * 查找指定时间范围内创建的趋势分析
     */
    List<PerformanceTrend> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找指定时间范围内创建的趋势分析
     */
    Page<PerformanceTrend> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 查找指定分析时间范围的趋势
     */
    List<PerformanceTrend> findByAnalysisStartTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找指定指标和测试场景的趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.metricName = :metricName " +
           "AND (:testScenario IS NULL OR pt.testScenario = :testScenario)")
    List<PerformanceTrend> findByMetricNameAndTestScenario(@Param("metricName") String metricName,
                                                          @Param("testScenario") String testScenario);
    
    /**
     * 查找已完成的趋势分析
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendStatus = 'COMPLETED'")
    List<PerformanceTrend> findCompletedTrends();
    
    /**
     * 分页查找已完成的趋势分析
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendStatus = 'COMPLETED'")
    Page<PerformanceTrend> findCompletedTrends(Pageable pageable);
    
    /**
     * 查找正在分析的趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendStatus = 'ANALYZING'")
    List<PerformanceTrend> findAnalyzingTrends();
    
    /**
     * 查找分析失败的趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendStatus = 'FAILED'")
    List<PerformanceTrend> findFailedTrends();
    
    /**
     * 查找最新的N个趋势分析
     */
    @Query("SELECT pt FROM PerformanceTrend pt ORDER BY pt.createdAt DESC")
    Page<PerformanceTrend> findLatestTrends(Pageable pageable);
    
    /**
     * 查找指定指标的最新趋势分析
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.metricName = :metricName " +
           "ORDER BY pt.createdAt DESC")
    Optional<PerformanceTrend> findLatestByMetricName(@Param("metricName") String metricName);
    
    /**
     * 查找强趋势（趋势强度大于指定值）
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendStrength > :strength")
    List<PerformanceTrend> findStrongTrends(@Param("strength") Double strength);
    
    /**
     * 查找高相关性趋势（相关系数绝对值大于指定值）
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE ABS(pt.correlationCoefficient) > :correlation")
    List<PerformanceTrend> findHighCorrelationTrends(@Param("correlation") Double correlation);
    
    /**
     * 查找数据点数量超过指定值的趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.dataPointsCount > :dataPoints")
    List<PerformanceTrend> findTrendsWithSufficientData(@Param("dataPoints") Integer dataPoints);
    
    /**
     * 查找检测到季节性的趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.seasonalityDetected = true")
    List<PerformanceTrend> findSeasonalTrends();
    
    /**
     * 查找异常点数量超过指定值的趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.outlierCount > :outlierCount")
    List<PerformanceTrend> findTrendsWithManyOutliers(@Param("outlierCount") Integer outlierCount);
    
    /**
     * 查找分析耗时超过指定时间的趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.analysisDurationMs > :durationMs")
    List<PerformanceTrend> findLongRunningAnalyses(@Param("durationMs") Long durationMs);
    
    /**
     * 查找预测准确性高于指定值的趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.predictionAccuracy > :accuracy")
    List<PerformanceTrend> findHighAccuracyPredictions(@Param("accuracy") Double accuracy);
    
    /**
     * 根据趋势名称模糊查找
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendName LIKE %:trendName%")
    List<PerformanceTrend> findByTrendNameContaining(@Param("trendName") String trendName);

    /**
     * 根据趋势名称模糊查找（分页）
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendName LIKE %:trendName%")
    Page<PerformanceTrend> findByTrendNameContaining(@Param("trendName") String trendName, Pageable pageable);
    
    /**
     * 查找上升趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendDirection IN ('INCREASING', 'STRONGLY_INCREASING')")
    List<PerformanceTrend> findIncreasingTrends();
    
    /**
     * 查找下降趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendDirection IN ('DECREASING', 'STRONGLY_DECREASING')")
    List<PerformanceTrend> findDecreasingTrends();
    
    /**
     * 查找稳定趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendDirection = 'STABLE'")
    List<PerformanceTrend> findStableTrends();
    
    /**
     * 查找波动趋势
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE pt.trendDirection = 'FLUCTUATING'")
    List<PerformanceTrend> findFluctuatingTrends();
    
    /**
     * 统计指定时间范围内的趋势分析数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计各趋势状态的数量
     */
    @Query("SELECT pt.trendStatus, COUNT(pt) FROM PerformanceTrend pt GROUP BY pt.trendStatus")
    List<Object[]> countByTrendStatus();

    /**
     * 统计指定趋势状态的数量
     */
    long countByTrendStatus(PerformanceTrend.TrendStatus trendStatus);
    
    /**
     * 统计各趋势方向的数量
     */
    @Query("SELECT pt.trendDirection, COUNT(pt) FROM PerformanceTrend pt " +
           "WHERE pt.trendDirection IS NOT NULL GROUP BY pt.trendDirection")
    List<Object[]> countByTrendDirection();
    
    /**
     * 统计各分析周期类型的数量
     */
    @Query("SELECT pt.analysisPeriodType, COUNT(pt) FROM PerformanceTrend pt GROUP BY pt.analysisPeriodType")
    List<Object[]> countByAnalysisPeriodType();

    /**
     * 统计指定分析周期类型的数量
     */
    long countByAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType analysisPeriodType);
    
    /**
     * 统计各指标名称的趋势分析数量
     */
    @Query("SELECT pt.metricName, COUNT(pt) FROM PerformanceTrend pt GROUP BY pt.metricName")
    List<Object[]> countByMetricName();
    
    /**
     * 统计各分析者的趋势分析数量
     */
    @Query("SELECT pt.analyzedBy, COUNT(pt) FROM PerformanceTrend pt " +
           "WHERE pt.analyzedBy IS NOT NULL GROUP BY pt.analyzedBy")
    List<Object[]> countByAnalyzedBy();
    
    /**
     * 统计成功分析数量
     */
    @Query("SELECT COUNT(pt) FROM PerformanceTrend pt WHERE pt.trendStatus = 'COMPLETED'")
    long countSuccessfulAnalyses();
    
    /**
     * 统计失败分析数量
     */
    @Query("SELECT COUNT(pt) FROM PerformanceTrend pt WHERE pt.trendStatus = 'FAILED'")
    long countFailedAnalyses();
    
    /**
     * 统计检测到季节性的数量
     */
    @Query("SELECT COUNT(pt) FROM PerformanceTrend pt WHERE pt.seasonalityDetected = true")
    long countSeasonalTrends();
    
    /**
     * 统计平均分析耗时
     */
    @Query("SELECT AVG(pt.analysisDurationMs) FROM PerformanceTrend pt " +
           "WHERE pt.analysisDurationMs IS NOT NULL")
    Double getAverageAnalysisDuration();
    
    /**
     * 统计平均趋势强度
     */
    @Query("SELECT AVG(pt.trendStrength) FROM PerformanceTrend pt " +
           "WHERE pt.trendStrength IS NOT NULL")
    Double getAverageTrendStrength();
    
    /**
     * 统计平均相关系数
     */
    @Query("SELECT AVG(ABS(pt.correlationCoefficient)) FROM PerformanceTrend pt " +
           "WHERE pt.correlationCoefficient IS NOT NULL")
    Double getAverageAbsCorrelationCoefficient();
    
    /**
     * 获取趋势分析统计信息
     */
    @Query("SELECT " +
           "COUNT(pt) as totalTrends, " +
           "SUM(CASE WHEN pt.trendStatus = 'COMPLETED' THEN 1 ELSE 0 END) as completedTrends, " +
           "SUM(CASE WHEN pt.trendStatus = 'FAILED' THEN 1 ELSE 0 END) as failedTrends, " +
           "SUM(CASE WHEN pt.trendStatus = 'ANALYZING' THEN 1 ELSE 0 END) as analyzingTrends, " +
           "AVG(pt.analysisDurationMs) as avgAnalysisTime, " +
           "AVG(pt.trendStrength) as avgTrendStrength, " +
           "SUM(CASE WHEN pt.seasonalityDetected = true THEN 1 ELSE 0 END) as seasonalTrends " +
           "FROM PerformanceTrend pt")
    Object[] getTrendStatistics();
    
    /**
     * 获取趋势方向分布
     */
    @Query("SELECT " +
           "SUM(CASE WHEN pt.trendDirection = 'STRONGLY_INCREASING' THEN 1 ELSE 0 END) as stronglyIncreasing, " +
           "SUM(CASE WHEN pt.trendDirection = 'INCREASING' THEN 1 ELSE 0 END) as increasing, " +
           "SUM(CASE WHEN pt.trendDirection = 'STABLE' THEN 1 ELSE 0 END) as stable, " +
           "SUM(CASE WHEN pt.trendDirection = 'DECREASING' THEN 1 ELSE 0 END) as decreasing, " +
           "SUM(CASE WHEN pt.trendDirection = 'STRONGLY_DECREASING' THEN 1 ELSE 0 END) as stronglyDecreasing, " +
           "SUM(CASE WHEN pt.trendDirection = 'FLUCTUATING' THEN 1 ELSE 0 END) as fluctuating, " +
           "SUM(CASE WHEN pt.trendDirection = 'NO_CLEAR_TREND' THEN 1 ELSE 0 END) as noClearTrend " +
           "FROM PerformanceTrend pt WHERE pt.trendDirection IS NOT NULL")
    Object[] getTrendDirectionDistribution();

    /**
     * 获取趋势强度统计
     */
    @Query("SELECT " +
           "AVG(pt.trendStrength) as average, " +
           "MIN(pt.trendStrength) as minimum, " +
           "MAX(pt.trendStrength) as maximum, " +
           "STDDEV(pt.trendStrength) as standardDeviation " +
           "FROM PerformanceTrend pt WHERE pt.trendStrength IS NOT NULL")
    Object[] getTrendStrengthStatistics();
    
    /**
     * 获取趋势强度分布
     */
    @Query("SELECT " +
           "SUM(CASE WHEN pt.trendStrength >= 0.8 THEN 1 ELSE 0 END) as strong, " +
           "SUM(CASE WHEN pt.trendStrength >= 0.5 AND pt.trendStrength < 0.8 THEN 1 ELSE 0 END) as medium, " +
           "SUM(CASE WHEN pt.trendStrength >= 0.3 AND pt.trendStrength < 0.5 THEN 1 ELSE 0 END) as weak, " +
           "SUM(CASE WHEN pt.trendStrength < 0.3 THEN 1 ELSE 0 END) as veryWeak " +
           "FROM PerformanceTrend pt WHERE pt.trendStrength IS NOT NULL")
    Object[] getTrendStrengthDistribution();
    
    /**
     * 更新趋势分析状态
     */
    @Modifying
    @Query("UPDATE PerformanceTrend pt SET pt.trendStatus = :status, " +
           "pt.updatedAt = :updatedAt WHERE pt.id = :id")
    int updateTrendStatus(@Param("id") Long id,
                         @Param("status") PerformanceTrend.TrendStatus status,
                         @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 更新趋势分析结果
     */
    @Modifying
    @Query("UPDATE PerformanceTrend pt SET " +
           "pt.trendDirection = :trendDirection, " +
           "pt.trendStrength = :trendStrength, " +
           "pt.correlationCoefficient = :correlationCoefficient, " +
           "pt.linearRegressionSlope = :slope, " +
           "pt.linearRegressionIntercept = :intercept, " +
           "pt.meanValue = :meanValue, " +
           "pt.standardDeviation = :standardDeviation, " +
           "pt.minValue = :minValue, " +
           "pt.maxValue = :maxValue, " +
           "pt.dataPointsCount = :dataPointsCount, " +
           "pt.trendStatus = 'COMPLETED', " +
           "pt.analysisExecutionEndTime = :endTime, " +
           "pt.updatedAt = :updatedAt " +
           "WHERE pt.id = :id")
    int updateTrendResults(@Param("id") Long id,
                          @Param("trendDirection") PerformanceTrend.TrendDirection trendDirection,
                          @Param("trendStrength") Double trendStrength,
                          @Param("correlationCoefficient") Double correlationCoefficient,
                          @Param("slope") Double linearRegressionSlope,
                          @Param("intercept") Double linearRegressionIntercept,
                          @Param("meanValue") Double meanValue,
                          @Param("standardDeviation") Double standardDeviation,
                          @Param("minValue") Double minValue,
                          @Param("maxValue") Double maxValue,
                          @Param("dataPointsCount") Integer dataPointsCount,
                          @Param("endTime") LocalDateTime endTime,
                          @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 删除指定时间之前创建的趋势分析
     */
    @Modifying
    @Query("DELETE FROM PerformanceTrend pt WHERE pt.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 删除指定状态的趋势分析
     */
    @Modifying
    @Query("DELETE FROM PerformanceTrend pt WHERE pt.trendStatus = :status")
    void deleteByTrendStatus(@Param("status") PerformanceTrend.TrendStatus status);
    
    /**
     * 删除指定指标的趋势分析
     */
    @Modifying
    @Query("DELETE FROM PerformanceTrend pt WHERE pt.metricName = :metricName")
    void deleteByMetricName(@Param("metricName") String metricName);
    
    /**
     * 复杂查询：根据多个条件查找趋势分析
     */
    @Query("SELECT pt FROM PerformanceTrend pt WHERE " +
           "(:trendName IS NULL OR pt.trendName LIKE %:trendName%) AND " +
           "(:metricName IS NULL OR pt.metricName = :metricName) AND " +
           "(:testScenario IS NULL OR pt.testScenario = :testScenario) AND " +
           "(:trendStatus IS NULL OR pt.trendStatus = :trendStatus) AND " +
           "(:analysisPeriodType IS NULL OR pt.analysisPeriodType = :analysisPeriodType) AND " +
           "(:trendDirection IS NULL OR pt.trendDirection = :trendDirection) AND " +
           "(:analyzedBy IS NULL OR pt.analyzedBy = :analyzedBy) AND " +
           "(:startTime IS NULL OR pt.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR pt.createdAt <= :endTime) AND " +
           "(:minStrength IS NULL OR pt.trendStrength >= :minStrength) AND " +
           "(:maxStrength IS NULL OR pt.trendStrength <= :maxStrength)")
    Page<PerformanceTrend> findByMultipleConditions(
            @Param("trendName") String trendName,
            @Param("metricName") String metricName,
            @Param("testScenario") String testScenario,
            @Param("trendStatus") PerformanceTrend.TrendStatus trendStatus,
            @Param("analysisPeriodType") PerformanceTrend.AnalysisPeriodType analysisPeriodType,
            @Param("trendDirection") PerformanceTrend.TrendDirection trendDirection,
            @Param("analyzedBy") String analyzedBy,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("minStrength") Double minStrength,
            @Param("maxStrength") Double maxStrength,
            Pageable pageable);
}