package com.performance.service;

import com.performance.model.PerformanceComparison;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 性能比较分析服务接口
 * 提供性能比较分析的业务逻辑处理
 */
public interface PerformanceComparisonService {
    
    /**
     * 保存性能比较分析
     */
    PerformanceComparison saveComparison(PerformanceComparison comparison);
    
    /**
     * 根据ID查找比较分析
     */
    Optional<PerformanceComparison> findById(Long id);
    
    /**
     * 根据比较名称查找比较分析
     */
    Optional<PerformanceComparison> findByComparisonName(String comparisonName);
    
    /**
     * 根据基线执行ID查找比较分析
     */
    List<PerformanceComparison> findByBaselineExecutionId(String baselineExecutionId);
    
    /**
     * 根据目标执行ID查找比较分析
     */
    List<PerformanceComparison> findByTargetExecutionId(String targetExecutionId);
    
    /**
     * 根据比较状态查找比较分析
     */
    List<PerformanceComparison> findByComparisonStatus(PerformanceComparison.ComparisonStatus comparisonStatus);
    
    /**
     * 根据比较类型查找比较分析
     */
    List<PerformanceComparison> findByComparisonType(PerformanceComparison.ComparisonType comparisonType);
    
    /**
     * 根据创建时间范围查找比较分析
     */
    List<PerformanceComparison> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找所有比较分析
     */
    Page<PerformanceComparison> findAll(Pageable pageable);
    
    /**
     * 根据基线执行ID分页查找比较分析
     */
    Page<PerformanceComparison> findByBaselineExecutionId(String baselineExecutionId, Pageable pageable);
    
    /**
     * 根据目标执行ID分页查找比较分析
     */
    Page<PerformanceComparison> findByTargetExecutionId(String targetExecutionId, Pageable pageable);
    
    /**
     * 根据比较状态分页查找比较分析
     */
    Page<PerformanceComparison> findByComparisonStatus(PerformanceComparison.ComparisonStatus comparisonStatus, Pageable pageable);
    
    /**
     * 根据比较类型分页查找比较分析
     */
    Page<PerformanceComparison> findByComparisonType(PerformanceComparison.ComparisonType comparisonType, Pageable pageable);
    
    /**
     * 根据比较名称模糊查找比较分析
     */
    Page<PerformanceComparison> findByComparisonNameContaining(String comparisonName, Pageable pageable);
    
    /**
     * 根据执行者查找比较分析
     */
    List<PerformanceComparison> findByExecutedBy(String executedBy);
    
    /**
     * 根据总体性能变化查找比较分析
     */
    List<PerformanceComparison> findByOverallPerformanceChange(PerformanceComparison.PerformanceChange overallPerformanceChange);
    
    /**
     * 查找包含指定执行ID的比较分析（基线或目标）
     */
    List<PerformanceComparison> findByExecutionId(String executionId);
    
    /**
     * 查找已完成的比较分析
     */
    List<PerformanceComparison> findCompletedComparisons();
    
    /**
     * 查找正在处理的比较分析
     */
    List<PerformanceComparison> findProcessingComparisons();
    
    /**
     * 查找处理失败的比较分析
     */
    List<PerformanceComparison> findFailedComparisons();
    
    /**
     * 创建性能比较分析
     */
    PerformanceComparison createComparison(String comparisonName, String baselineExecutionId, 
                                        String targetExecutionId, PerformanceComparison.ComparisonType comparisonType);
    
    /**
     * 开始比较分析
     */
    PerformanceComparison startComparison(Long id, String executedBy);
    
    /**
     * 完成比较分析
     */
    PerformanceComparison completeComparison(Long id, Double responseTimeChangePercent, Double tpsChangePercent,
                                           Double errorRateChangePercent, Double p95ChangePercent,
                                           PerformanceComparison.PerformanceChange overallPerformanceChange);
    
    /**
     * 比较分析失败
     */
    PerformanceComparison failComparison(Long id, String errorMessage);
    
    /**
     * 更新比较分析结果
     */
    PerformanceComparison updateComparisonResults(Long id, String comparisonSummary, String detailedComparisonResults,
                                               String comparisonRecommendations);
    
    /**
     * 删除比较分析
     */
    void deleteById(Long id);
    
    /**
     * 根据执行ID删除比较分析
     */
    void deleteByExecutionId(String executionId);
    
    /**
     * 获取比较分析统计信息
     */
    PerformanceComparison.ComparisonStatistics getComparisonStatistics();
    
    /**
     * 获取性能变化分布
     */
    PerformanceComparison.PerformanceChangeDistribution getPerformanceChangeDistribution();
    
    /**
     * 获取响应时间变化统计
     */
    PerformanceComparison.ChangeStatistics getResponseTimeChangeStatistics();
    
    /**
     * 获取TPS变化统计
     */
    PerformanceComparison.ChangeStatistics getTpsChangeStatistics();
    
    /**
     * 获取指定时间范围内的比较分析数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取指定状态的比较分析数量
     */
    long countByComparisonStatus(PerformanceComparison.ComparisonStatus comparisonStatus);
    
    /**
     * 获取指定类型的比较分析数量
     */
    long countByComparisonType(PerformanceComparison.ComparisonType comparisonType);
}