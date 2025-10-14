package com.performance.repository;

import com.performance.model.PerformanceMetric;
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
 * 性能监控指标数据访问层接口
 * 提供监控指标的数据库操作
 */
@Repository
public interface PerformanceMetricRepository extends JpaRepository<PerformanceMetric, Long> {
    
    /**
     * 根据执行ID查找指标
     */
    List<PerformanceMetric> findByExecutionId(String executionId);
    
    /**
     * 根据执行ID分页查找指标
     */
    Page<PerformanceMetric> findByExecutionId(String executionId, Pageable pageable);
    
    /**
     * 根据执行ID和指标类型查找指标
     */
    List<PerformanceMetric> findByExecutionIdAndMetricType(String executionId, 
                                                          PerformanceMetric.MetricType metricType);
    
    /**
     * 根据执行ID和指标名称查找指标
     */
    List<PerformanceMetric> findByExecutionIdAndMetricName(String executionId, String metricName);
    
    /**
     * 根据执行ID、指标名称和时间范围查找指标
     */
    @Query("SELECT pm FROM PerformanceMetric pm WHERE pm.executionId = :executionId " +
           "AND pm.metricName = :metricName AND pm.timestamp BETWEEN :startTime AND :endTime " +
           "ORDER BY pm.timestamp ASC")
    List<PerformanceMetric> findByExecutionIdAndMetricNameAndTimestampBetween(
            @Param("executionId") String executionId,
            @Param("metricName") String metricName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据指标类型查找指标
     */
    List<PerformanceMetric> findByMetricType(PerformanceMetric.MetricType metricType);
    
    /**
     * 根据时间范围查找指标
     */
    List<PerformanceMetric> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据节点ID查找指标
     */
    List<PerformanceMetric> findByNodeId(String nodeId);
    
    /**
     * 查找最新的指标记录
     */
    @Query("SELECT pm FROM PerformanceMetric pm WHERE pm.executionId = :executionId " +
           "AND pm.metricName = :metricName ORDER BY pm.timestamp DESC")
    Optional<PerformanceMetric> findLatestByExecutionIdAndMetricName(
            @Param("executionId") String executionId,
            @Param("metricName") String metricName);
    
    /**
     * 查找指定时间段内的平均值
     */
    @Query("SELECT AVG(pm.metricValue) FROM PerformanceMetric pm WHERE pm.executionId = :executionId " +
           "AND pm.metricName = :metricName AND pm.timestamp BETWEEN :startTime AND :endTime")
    Optional<Double> findAverageValueByExecutionIdAndMetricNameAndTimestampBetween(
            @Param("executionId") String executionId,
            @Param("metricName") String metricName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找指定时间段内的最大值
     */
    @Query("SELECT MAX(pm.metricValue) FROM PerformanceMetric pm WHERE pm.executionId = :executionId " +
           "AND pm.metricName = :metricName AND pm.timestamp BETWEEN :startTime AND :endTime")
    Optional<Double> findMaxValueByExecutionIdAndMetricNameAndTimestampBetween(
            @Param("executionId") String executionId,
            @Param("metricName") String metricName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找指定时间段内的最小值
     */
    @Query("SELECT MIN(pm.metricValue) FROM PerformanceMetric pm WHERE pm.executionId = :executionId " +
           "AND pm.metricName = :metricName AND pm.timestamp BETWEEN :startTime AND :endTime")
    Optional<Double> findMinValueByExecutionIdAndMetricNameAndTimestampBetween(
            @Param("executionId") String executionId,
            @Param("metricName") String metricName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找指定执行的所有不同指标名称
     */
    @Query("SELECT DISTINCT pm.metricName FROM PerformanceMetric pm WHERE pm.executionId = :executionId")
    List<String> findDistinctMetricNamesByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 查找指定执行的所有不同指标类型
     */
    @Query("SELECT DISTINCT pm.metricType FROM PerformanceMetric pm WHERE pm.executionId = :executionId")
    List<PerformanceMetric.MetricType> findDistinctMetricTypesByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 统计指定执行的指标数量
     */
    long countByExecutionId(String executionId);
    
    /**
     * 统计指定时间范围内的指标数量
     */
    long countByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 删除指定执行的所有指标
     */
    @Modifying
    @Query("DELETE FROM PerformanceMetric pm WHERE pm.executionId = :executionId")
    void deleteByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 删除指定时间之前的指标（用于数据清理）
     */
    @Modifying
    @Query("DELETE FROM PerformanceMetric pm WHERE pm.timestamp < :cutoffTime")
    void deleteByTimestampBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 查询执行的时间序列数据（用于图表展示）
     */
    @Query("SELECT pm FROM PerformanceMetric pm WHERE pm.executionId = :executionId " +
           "AND pm.metricName = :metricName " +
           "AND pm.timestamp BETWEEN :startTime AND :endTime " +
           "ORDER BY pm.timestamp ASC")
    List<PerformanceMetric> findTimeSeriesData(
            @Param("executionId") String executionId,
            @Param("metricName") String metricName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查询聚合数据（按时间间隔分组）
     */
    @Query("SELECT " +
           "pm.timestamp as timeInterval, " +
           "AVG(pm.metricValue) as avgValue, " +
           "MAX(pm.metricValue) as maxValue, " +
           "MIN(pm.metricValue) as minValue, " +
           "COUNT(pm.id) as count " +
           "FROM PerformanceMetric pm " +
           "WHERE pm.executionId = :executionId AND pm.metricName = :metricName " +
           "AND pm.timestamp BETWEEN :startTime AND :endTime " +
           "GROUP BY pm.timestamp " +
           "ORDER BY timeInterval ASC")
    List<Object[]> findAggregatedData(
            @Param("executionId") String executionId,
            @Param("metricName") String metricName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 检查指定执行是否存在指标数据
     */
    boolean existsByExecutionId(String executionId);
    
    /**
     * 查找最近的指标记录
     */
    @Query("SELECT pm FROM PerformanceMetric pm ORDER BY pm.timestamp DESC")
    Page<PerformanceMetric> findRecentMetrics(Pageable pageable);
}