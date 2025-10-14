package com.performance.service.impl;

import com.performance.model.PerformanceComparison;
import com.performance.repository.PerformanceComparisonRepository;
import com.performance.service.PerformanceComparisonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 性能比较分析服务实现类
 * 实现性能比较分析的业务逻辑处理
 */
@Service
@Transactional
public class PerformanceComparisonServiceImpl implements PerformanceComparisonService {
    
    @Autowired
    private PerformanceComparisonRepository performanceComparisonRepository;
    
    @Override
    public PerformanceComparison saveComparison(PerformanceComparison comparison) {
        return performanceComparisonRepository.save(comparison);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<PerformanceComparison> findById(Long id) {
        return performanceComparisonRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<PerformanceComparison> findByComparisonName(String comparisonName) {
        return performanceComparisonRepository.findByComparisonName(comparisonName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findByBaselineExecutionId(String baselineExecutionId) {
        return performanceComparisonRepository.findByBaselineExecutionId(baselineExecutionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findByTargetExecutionId(String targetExecutionId) {
        return performanceComparisonRepository.findByTargetExecutionId(targetExecutionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findByComparisonStatus(PerformanceComparison.ComparisonStatus comparisonStatus) {
        return performanceComparisonRepository.findByComparisonStatus(comparisonStatus);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findByComparisonType(PerformanceComparison.ComparisonType comparisonType) {
        return performanceComparisonRepository.findByComparisonType(comparisonType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return performanceComparisonRepository.findByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceComparison> findAll(Pageable pageable) {
        return performanceComparisonRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceComparison> findByBaselineExecutionId(String baselineExecutionId, Pageable pageable) {
        return performanceComparisonRepository.findByBaselineExecutionId(baselineExecutionId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceComparison> findByTargetExecutionId(String targetExecutionId, Pageable pageable) {
        return performanceComparisonRepository.findByTargetExecutionId(targetExecutionId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceComparison> findByComparisonStatus(PerformanceComparison.ComparisonStatus comparisonStatus, Pageable pageable) {
        return performanceComparisonRepository.findByComparisonStatus(comparisonStatus, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceComparison> findByComparisonType(PerformanceComparison.ComparisonType comparisonType, Pageable pageable) {
        return performanceComparisonRepository.findByComparisonType(comparisonType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceComparison> findByComparisonNameContaining(String comparisonName, Pageable pageable) {
        return performanceComparisonRepository.findByComparisonNameContaining(comparisonName, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findByExecutedBy(String executedBy) {
        return performanceComparisonRepository.findByExecutedBy(executedBy);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findByOverallPerformanceChange(PerformanceComparison.PerformanceChange overallPerformanceChange) {
        return performanceComparisonRepository.findByOverallPerformanceChange(overallPerformanceChange);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findByExecutionId(String executionId) {
        return performanceComparisonRepository.findByExecutionId(executionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findCompletedComparisons() {
        return performanceComparisonRepository.findCompletedComparisons();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findProcessingComparisons() {
        return performanceComparisonRepository.findProcessingComparisons();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceComparison> findFailedComparisons() {
        return performanceComparisonRepository.findFailedComparisons();
    }
    
    @Override
    public PerformanceComparison createComparison(String comparisonName, String baselineExecutionId, 
                                                String targetExecutionId, PerformanceComparison.ComparisonType comparisonType) {
        PerformanceComparison comparison = new PerformanceComparison(comparisonName, baselineExecutionId, 
                                                                   targetExecutionId, comparisonType);
        return saveComparison(comparison);
    }
    
    @Override
    public PerformanceComparison startComparison(Long id, String executedBy) {
        Optional<PerformanceComparison> comparisonOpt = findById(id);
        if (comparisonOpt.isPresent()) {
            PerformanceComparison comparison = comparisonOpt.get();
            comparison.startComparison(executedBy);
            return saveComparison(comparison);
        }
        return null;
    }
    
    @Override
    public PerformanceComparison completeComparison(Long id, Double responseTimeChangePercent, Double tpsChangePercent,
                                                  Double errorRateChangePercent, Double p95ChangePercent,
                                                  PerformanceComparison.PerformanceChange overallPerformanceChange) {
        Optional<PerformanceComparison> comparisonOpt = findById(id);
        if (comparisonOpt.isPresent()) {
            PerformanceComparison comparison = comparisonOpt.get();
            comparison.setResponseTimeChangePercent(responseTimeChangePercent);
            comparison.setTpsChangePercent(tpsChangePercent);
            comparison.setErrorRateChangePercent(errorRateChangePercent);
            comparison.setP95ChangePercent(p95ChangePercent);
            comparison.setOverallPerformanceChange(overallPerformanceChange);
            comparison.completeComparison();
            return saveComparison(comparison);
        }
        return null;
    }
    
    @Override
    public PerformanceComparison failComparison(Long id, String errorMessage) {
        Optional<PerformanceComparison> comparisonOpt = findById(id);
        if (comparisonOpt.isPresent()) {
            PerformanceComparison comparison = comparisonOpt.get();
            comparison.failComparison(errorMessage);
            return saveComparison(comparison);
        }
        return null;
    }
    
    @Override
    public PerformanceComparison updateComparisonResults(Long id, String comparisonSummary, String detailedComparisonResults,
                                                       String comparisonRecommendations) {
        Optional<PerformanceComparison> comparisonOpt = findById(id);
        if (comparisonOpt.isPresent()) {
            PerformanceComparison comparison = comparisonOpt.get();
            comparison.setComparisonSummary(comparisonSummary);
            comparison.setDetailedComparisonResults(detailedComparisonResults);
            comparison.setComparisonRecommendations(comparisonRecommendations);
            return saveComparison(comparison);
        }
        return null;
    }
    
    @Override
    public void deleteById(Long id) {
        performanceComparisonRepository.deleteById(id);
    }
    
    @Override
    public void deleteByExecutionId(String executionId) {
        performanceComparisonRepository.deleteByExecutionId(executionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PerformanceComparison.ComparisonStatistics getComparisonStatistics() {
        Object[] stats = performanceComparisonRepository.getComparisonStatistics();
        if (stats != null && stats.length > 0) {
            Object[] data = (Object[]) stats[0];
            return new PerformanceComparison.ComparisonStatistics(
                data[0] != null ? ((Number) data[0]).longValue() : 0L,  // totalComparisons
                data[1] != null ? ((Number) data[1]).longValue() : 0L,  // completedComparisons
                data[2] != null ? ((Number) data[2]).longValue() : 0L,  // failedComparisons
                data[3] != null ? ((Number) data[3]).longValue() : 0L,  // processingComparisons
                data[4] != null ? ((Number) data[4]).doubleValue() : 0.0, // avgExecutionTime
                data[5] != null ? ((Number) data[5]).longValue() : 0L,  // improvements
                data[6] != null ? ((Number) data[6]).longValue() : 0L   // degradations
            );
        }
        return new PerformanceComparison.ComparisonStatistics();
    }
    
    @Override
    @Transactional(readOnly = true)
    public PerformanceComparison.PerformanceChangeDistribution getPerformanceChangeDistribution() {
        Object[] distribution = performanceComparisonRepository.getPerformanceChangeDistribution();
        if (distribution != null && distribution.length > 0) {
            Object[] data = (Object[]) distribution[0];
            return new PerformanceComparison.PerformanceChangeDistribution(
                data[0] != null ? ((Number) data[0]).longValue() : 0L,  // significantlyImproved
                data[1] != null ? ((Number) data[1]).longValue() : 0L,  // improved
                data[2] != null ? ((Number) data[2]).longValue() : 0L,  // noChange
                data[3] != null ? ((Number) data[3]).longValue() : 0L,  // degraded
                data[4] != null ? ((Number) data[4]).longValue() : 0L   // significantlyDegraded
            );
        }
        return new PerformanceComparison.PerformanceChangeDistribution();
    }
    
    @Override
    @Transactional(readOnly = true)
    public PerformanceComparison.ChangeStatistics getResponseTimeChangeStatistics() {
        Object[] stats = performanceComparisonRepository.getResponseTimeChangeStatistics();
        if (stats != null && stats.length > 0) {
            Object[] data = (Object[]) stats[0];
            return new PerformanceComparison.ChangeStatistics(
                data[0] != null ? ((Number) data[0]).doubleValue() : 0.0,  // average
                data[1] != null ? ((Number) data[1]).doubleValue() : 0.0,  // minimum
                data[2] != null ? ((Number) data[2]).doubleValue() : 0.0,  // maximum
                data[3] != null ? ((Number) data[3]).doubleValue() : 0.0   // standardDeviation
            );
        }
        return new PerformanceComparison.ChangeStatistics();
    }
    
    @Override
    @Transactional(readOnly = true)
    public PerformanceComparison.ChangeStatistics getTpsChangeStatistics() {
        Object[] stats = performanceComparisonRepository.getTpsChangeStatistics();
        if (stats != null && stats.length > 0) {
            Object[] data = (Object[]) stats[0];
            return new PerformanceComparison.ChangeStatistics(
                data[0] != null ? ((Number) data[0]).doubleValue() : 0.0,  // average
                data[1] != null ? ((Number) data[1]).doubleValue() : 0.0,  // minimum
                data[2] != null ? ((Number) data[2]).doubleValue() : 0.0,  // maximum
                data[3] != null ? ((Number) data[3]).doubleValue() : 0.0   // standardDeviation
            );
        }
        return new PerformanceComparison.ChangeStatistics();
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return performanceComparisonRepository.countByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByComparisonStatus(PerformanceComparison.ComparisonStatus comparisonStatus) {
        return performanceComparisonRepository.countByComparisonStatus(comparisonStatus);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByComparisonType(PerformanceComparison.ComparisonType comparisonType) {
        return performanceComparisonRepository.countByComparisonType(comparisonType);
    }
}