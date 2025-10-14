package com.performance.repository;

import com.performance.model.PerformanceComparison;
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
 * 性能比较分析数据访问层接口
 * 提供性能比较分析的数据库操作
 */
@Repository
public interface PerformanceComparisonRepository extends JpaRepository<PerformanceComparison, Long> {
    
    /**
     * 根据比较名称查找
     */
    Optional<PerformanceComparison> findByComparisonName(String comparisonName);
    
    /**
     * 根据基线执行ID查找比较
     */
    List<PerformanceComparison> findByBaselineExecutionId(String baselineExecutionId);
    
    /**
     * 根据基线执行ID分页查找比较
     */
    Page<PerformanceComparison> findByBaselineExecutionId(String baselineExecutionId, Pageable pageable);
    
    /**
     * 根据目标执行ID查找比较
     */
    List<PerformanceComparison> findByTargetExecutionId(String targetExecutionId);
    
    /**
     * 根据目标执行ID分页查找比较
     */
    Page<PerformanceComparison> findByTargetExecutionId(String targetExecutionId, Pageable pageable);
    
    /**
     * 根据比较状态查找
     */
    List<PerformanceComparison> findByComparisonStatus(PerformanceComparison.ComparisonStatus comparisonStatus);
    
    /**
     * 根据比较状态分页查找
     */
    Page<PerformanceComparison> findByComparisonStatus(PerformanceComparison.ComparisonStatus comparisonStatus, Pageable pageable);
    
    /**
     * 根据比较类型查找
     */
    List<PerformanceComparison> findByComparisonType(PerformanceComparison.ComparisonType comparisonType);

    /**
     * 根据比较类型分页查找
     */
    Page<PerformanceComparison> findByComparisonType(PerformanceComparison.ComparisonType comparisonType, Pageable pageable);
    
    /**
     * 根据执行者查找比较
     */
    List<PerformanceComparison> findByExecutedBy(String executedBy);
    
    /**
     * 根据总体性能变化查找比较
     */
    List<PerformanceComparison> findByOverallPerformanceChange(PerformanceComparison.PerformanceChange overallPerformanceChange);
    
    /**
     * 查找指定时间范围内创建的比较
     */
    List<PerformanceComparison> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找指定时间范围内创建的比较
     */
    Page<PerformanceComparison> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 查找包含指定执行ID的比较（基线或目标）
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.baselineExecutionId = :executionId " +
           "OR pc.targetExecutionId = :executionId")
    List<PerformanceComparison> findByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 查找已完成的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.comparisonStatus = 'COMPLETED'")
    List<PerformanceComparison> findCompletedComparisons();
    
    /**
     * 分页查找已完成的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.comparisonStatus = 'COMPLETED'")
    Page<PerformanceComparison> findCompletedComparisons(Pageable pageable);
    
    /**
     * 查找正在处理的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.comparisonStatus = 'PROCESSING'")
    List<PerformanceComparison> findProcessingComparisons();
    
    /**
     * 查找处理失败的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.comparisonStatus = 'FAILED'")
    List<PerformanceComparison> findFailedComparisons();
    
    /**
     * 查找最新的N个比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc ORDER BY pc.createdAt DESC")
    Page<PerformanceComparison> findLatestComparisons(Pageable pageable);
    
    /**
     * 查找性能改善的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.overallPerformanceChange IN ('IMPROVED', 'SIGNIFICANTLY_IMPROVED')")
    List<PerformanceComparison> findPerformanceImprovements();
    
    /**
     * 查找性能下降的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.overallPerformanceChange IN ('DEGRADED', 'SIGNIFICANTLY_DEGRADED')")
    List<PerformanceComparison> findPerformanceDegradations();
    
    /**
     * 查找响应时间改善超过指定百分比的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.responseTimeChangePercent < :threshold")
    List<PerformanceComparison> findResponseTimeImprovements(@Param("threshold") Double threshold);
    
    /**
     * 查找TPS提升超过指定百分比的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.tpsChangePercent > :threshold")
    List<PerformanceComparison> findTpsImprovements(@Param("threshold") Double threshold);
    
    /**
     * 查找错误率降低超过指定百分比的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.errorRateChangePercent < :threshold")
    List<PerformanceComparison> findErrorRateImprovements(@Param("threshold") Double threshold);
    
    /**
     * 查找执行时间超过指定毫秒数的比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.executionDurationMs > :durationMs")
    List<PerformanceComparison> findLongRunningComparisons(@Param("durationMs") Long durationMs);
    
    /**
     * 根据比较名称模糊查找
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.comparisonName LIKE %:comparisonName%")
    List<PerformanceComparison> findByComparisonNameContaining(@Param("comparisonName") String comparisonName);

    /**
     * 根据比较名称模糊查找（分页）
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE pc.comparisonName LIKE %:comparisonName%")
    Page<PerformanceComparison> findByComparisonNameContaining(@Param("comparisonName") String comparisonName, Pageable pageable);
    
    /**
     * 检查两个执行ID的比较是否已存在
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE " +
           "(pc.baselineExecutionId = :baselineId AND pc.targetExecutionId = :targetId) OR " +
           "(pc.baselineExecutionId = :targetId AND pc.targetExecutionId = :baselineId)")
    List<PerformanceComparison> findExistingComparison(@Param("baselineId") String baselineExecutionId,
                                                       @Param("targetId") String targetExecutionId);
    
    /**
     * 统计指定时间范围内的比较数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计各比较状态的数量
     */
    @Query("SELECT pc.comparisonStatus, COUNT(pc) FROM PerformanceComparison pc GROUP BY pc.comparisonStatus")
    List<Object[]> countByComparisonStatus();

    /**
     * 统计指定比较状态的数量
     */
    long countByComparisonStatus(PerformanceComparison.ComparisonStatus comparisonStatus);
    
    /**
     * 统计各比较类型的数量
     */
    @Query("SELECT pc.comparisonType, COUNT(pc) FROM PerformanceComparison pc GROUP BY pc.comparisonType")
    List<Object[]> countByComparisonType();

    /**
     * 统计指定比较类型的数量
     */
    long countByComparisonType(PerformanceComparison.ComparisonType comparisonType);
    
    /**
     * 统计各性能变化类型的数量
     */
    @Query("SELECT pc.overallPerformanceChange, COUNT(pc) FROM PerformanceComparison pc " +
           "WHERE pc.overallPerformanceChange IS NOT NULL GROUP BY pc.overallPerformanceChange")
    List<Object[]> countByPerformanceChange();
    
    /**
     * 统计各执行者的比较数量
     */
    @Query("SELECT pc.executedBy, COUNT(pc) FROM PerformanceComparison pc " +
           "WHERE pc.executedBy IS NOT NULL GROUP BY pc.executedBy")
    List<Object[]> countByExecutedBy();
    
    /**
     * 统计成功比较数量
     */
    @Query("SELECT COUNT(pc) FROM PerformanceComparison pc WHERE pc.comparisonStatus = 'COMPLETED'")
    long countSuccessfulComparisons();
    
    /**
     * 统计失败比较数量
     */
    @Query("SELECT COUNT(pc) FROM PerformanceComparison pc WHERE pc.comparisonStatus = 'FAILED'")
    long countFailedComparisons();
    
    /**
     * 统计平均执行时间
     */
    @Query("SELECT AVG(pc.executionDurationMs) FROM PerformanceComparison pc " +
           "WHERE pc.executionDurationMs IS NOT NULL")
    Double getAverageExecutionDuration();
    
    /**
     * 获取比较统计信息
     */
    @Query("SELECT " +
           "COUNT(pc) as totalComparisons, " +
           "SUM(CASE WHEN pc.comparisonStatus = 'COMPLETED' THEN 1 ELSE 0 END) as completedComparisons, " +
           "SUM(CASE WHEN pc.comparisonStatus = 'FAILED' THEN 1 ELSE 0 END) as failedComparisons, " +
           "SUM(CASE WHEN pc.comparisonStatus = 'PROCESSING' THEN 1 ELSE 0 END) as processingComparisons, " +
           "AVG(pc.executionDurationMs) as avgExecutionTime, " +
           "SUM(CASE WHEN pc.overallPerformanceChange IN ('IMPROVED', 'SIGNIFICANTLY_IMPROVED') THEN 1 ELSE 0 END) as improvements, " +
           "SUM(CASE WHEN pc.overallPerformanceChange IN ('DEGRADED', 'SIGNIFICANTLY_DEGRADED') THEN 1 ELSE 0 END) as degradations " +
           "FROM PerformanceComparison pc")
    Object[] getComparisonStatistics();
    
    /**
     * 获取性能变化分布
     */
    @Query("SELECT " +
           "SUM(CASE WHEN pc.overallPerformanceChange = 'SIGNIFICANTLY_IMPROVED' THEN 1 ELSE 0 END) as significantlyImproved, " +
           "SUM(CASE WHEN pc.overallPerformanceChange = 'IMPROVED' THEN 1 ELSE 0 END) as improved, " +
           "SUM(CASE WHEN pc.overallPerformanceChange = 'NO_SIGNIFICANT_CHANGE' THEN 1 ELSE 0 END) as noChange, " +
           "SUM(CASE WHEN pc.overallPerformanceChange = 'DEGRADED' THEN 1 ELSE 0 END) as degraded, " +
           "SUM(CASE WHEN pc.overallPerformanceChange = 'SIGNIFICANTLY_DEGRADED' THEN 1 ELSE 0 END) as significantlyDegraded " +
           "FROM PerformanceComparison pc WHERE pc.overallPerformanceChange IS NOT NULL")
    Object[] getPerformanceChangeDistribution();
    
    /**
     * 获取响应时间变化统计
     */
    @Query("SELECT AVG(pc.responseTimeChangePercent), MIN(pc.responseTimeChangePercent), " +
           "MAX(pc.responseTimeChangePercent), STDDEV(pc.responseTimeChangePercent) " +
           "FROM PerformanceComparison pc WHERE pc.responseTimeChangePercent IS NOT NULL")
    Object[] getResponseTimeChangeStatistics();
    
    /**
     * 获取TPS变化统计
     */
    @Query("SELECT AVG(pc.tpsChangePercent), MIN(pc.tpsChangePercent), " +
           "MAX(pc.tpsChangePercent), STDDEV(pc.tpsChangePercent) " +
           "FROM PerformanceComparison pc WHERE pc.tpsChangePercent IS NOT NULL")
    Object[] getTpsChangeStatistics();
    
    /**
     * 更新比较状态
     */
    @Modifying
    @Query("UPDATE PerformanceComparison pc SET pc.comparisonStatus = :status, " +
           "pc.updatedAt = :updatedAt WHERE pc.id = :id")
    int updateComparisonStatus(@Param("id") Long id,
                              @Param("status") PerformanceComparison.ComparisonStatus status,
                              @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 更新比较结果
     */
    @Modifying
    @Query("UPDATE PerformanceComparison pc SET " +
           "pc.responseTimeChangePercent = :responseTimeChange, " +
           "pc.tpsChangePercent = :tpsChange, " +
           "pc.errorRateChangePercent = :errorRateChange, " +
           "pc.p95ChangePercent = :p95Change, " +
           "pc.overallPerformanceChange = :overallChange, " +
           "pc.comparisonStatus = 'COMPLETED', " +
           "pc.endTime = :endTime, " +
           "pc.updatedAt = :updatedAt " +
           "WHERE pc.id = :id")
    int updateComparisonResults(@Param("id") Long id,
                               @Param("responseTimeChange") Double responseTimeChangePercent,
                               @Param("tpsChange") Double tpsChangePercent,
                               @Param("errorRateChange") Double errorRateChangePercent,
                               @Param("p95Change") Double p95ChangePercent,
                               @Param("overallChange") PerformanceComparison.PerformanceChange overallPerformanceChange,
                               @Param("endTime") LocalDateTime endTime,
                               @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 删除指定时间之前创建的比较
     */
    @Modifying
    @Query("DELETE FROM PerformanceComparison pc WHERE pc.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 删除指定状态的比较
     */
    @Modifying
    @Query("DELETE FROM PerformanceComparison pc WHERE pc.comparisonStatus = :status")
    void deleteByComparisonStatus(@Param("status") PerformanceComparison.ComparisonStatus status);
    
    /**
     * 删除包含指定执行ID的比较
     */
    @Modifying
    @Query("DELETE FROM PerformanceComparison pc WHERE pc.baselineExecutionId = :executionId " +
           "OR pc.targetExecutionId = :executionId")
    void deleteByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 复杂查询：根据多个条件查找比较
     */
    @Query("SELECT pc FROM PerformanceComparison pc WHERE " +
           "(:comparisonName IS NULL OR pc.comparisonName LIKE %:comparisonName%) AND " +
           "(:baselineExecutionId IS NULL OR pc.baselineExecutionId = :baselineExecutionId) AND " +
           "(:targetExecutionId IS NULL OR pc.targetExecutionId = :targetExecutionId) AND " +
           "(:comparisonStatus IS NULL OR pc.comparisonStatus = :comparisonStatus) AND " +
           "(:comparisonType IS NULL OR pc.comparisonType = :comparisonType) AND " +
           "(:overallPerformanceChange IS NULL OR pc.overallPerformanceChange = :overallPerformanceChange) AND " +
           "(:executedBy IS NULL OR pc.executedBy = :executedBy) AND " +
           "(:startTime IS NULL OR pc.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR pc.createdAt <= :endTime)")
    Page<PerformanceComparison> findByMultipleConditions(
            @Param("comparisonName") String comparisonName,
            @Param("baselineExecutionId") String baselineExecutionId,
            @Param("targetExecutionId") String targetExecutionId,
            @Param("comparisonStatus") PerformanceComparison.ComparisonStatus comparisonStatus,
            @Param("comparisonType") PerformanceComparison.ComparisonType comparisonType,
            @Param("overallPerformanceChange") PerformanceComparison.PerformanceChange overallPerformanceChange,
            @Param("executedBy") String executedBy,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);
}