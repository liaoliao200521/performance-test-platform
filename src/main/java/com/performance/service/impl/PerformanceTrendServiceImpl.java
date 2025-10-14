package com.performance.service.impl;

import com.performance.model.PerformanceTrend;
import com.performance.repository.PerformanceTrendRepository;
import com.performance.service.PerformanceTrendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 性能趋势分析服务实现类
 * 实现性能趋势分析的业务逻辑处理
 */
@Service
@Transactional
public class PerformanceTrendServiceImpl implements PerformanceTrendService {
    
    @Autowired
    private PerformanceTrendRepository performanceTrendRepository;
    
    @Override
    public PerformanceTrend saveTrend(PerformanceTrend trend) {
        return performanceTrendRepository.save(trend);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<PerformanceTrend> findById(Long id) {
        return performanceTrendRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<PerformanceTrend> findByTrendName(String trendName) {
        return performanceTrendRepository.findByTrendName(trendName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceTrend> findByMetricName(String metricName) {
        return performanceTrendRepository.findByMetricName(metricName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceTrend> findByTrendStatus(PerformanceTrend.TrendStatus trendStatus) {
        return performanceTrendRepository.findByTrendStatus(trendStatus);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceTrend> findByAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType analysisPeriodType) {
        return performanceTrendRepository.findByAnalysisPeriodType(analysisPeriodType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceTrend> findByTrendDirection(PerformanceTrend.TrendDirection trendDirection) {
        return performanceTrendRepository.findByTrendDirection(trendDirection);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceTrend> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return performanceTrendRepository.findByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceTrend> findAll(Pageable pageable) {
        return performanceTrendRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceTrend> findByMetricName(String metricName, Pageable pageable) {
        return performanceTrendRepository.findByMetricName(metricName, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceTrend> findByTrendStatus(PerformanceTrend.TrendStatus trendStatus, Pageable pageable) {
        return performanceTrendRepository.findByTrendStatus(trendStatus, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceTrend> findByAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType analysisPeriodType, Pageable pageable) {
        return performanceTrendRepository.findByAnalysisPeriodType(analysisPeriodType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceTrend> findByTrendDirection(PerformanceTrend.TrendDirection trendDirection, Pageable pageable) {
        return performanceTrendRepository.findByTrendDirection(trendDirection, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceTrend> findByTrendNameContaining(String trendName, Pageable pageable) {
        return performanceTrendRepository.findByTrendNameContaining(trendName, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceTrend> findByAnalyzedBy(String analyzedBy) {
        return performanceTrendRepository.findByAnalyzedBy(analyzedBy);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceTrend> findHighCorrelationTrends(Double minCorrelation) {
        return performanceTrendRepository.findHighCorrelationTrends(minCorrelation);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceTrend> findStrongTrends(Double minStrength) {
        return performanceTrendRepository.findStrongTrends(minStrength);
    }
    
    @Override
    public PerformanceTrend createTrend(String trendName, String metricName, 
                                      PerformanceTrend.AnalysisPeriodType analysisPeriodType) {
        PerformanceTrend trend = new PerformanceTrend();
        trend.setTrendName(trendName);
        trend.setMetricName(metricName);
        trend.setAnalysisPeriodType(analysisPeriodType);
        trend.setTrendStatus(PerformanceTrend.TrendStatus.PENDING);
        return saveTrend(trend);
    }
    
    @Override
    public PerformanceTrend startTrendAnalysis(Long id, String analyzedBy) {
        Optional<PerformanceTrend> trendOpt = findById(id);
        if (trendOpt.isPresent()) {
            PerformanceTrend trend = trendOpt.get();
            trend.setTrendStatus(PerformanceTrend.TrendStatus.ANALYZING);
            trend.setAnalyzedBy(analyzedBy);
            trend.setStartTime(LocalDateTime.now());
            return saveTrend(trend);
        }
        return null;
    }
    
    @Override
    public PerformanceTrend completeTrendAnalysis(Long id, PerformanceTrend.TrendDirection trendDirection,
                                                Double trendStrength, Double correlationCoefficient) {
        Optional<PerformanceTrend> trendOpt = findById(id);
        if (trendOpt.isPresent()) {
            PerformanceTrend trend = trendOpt.get();
            trend.setTrendDirection(trendDirection);
            trend.setTrendStrength(trendStrength);
            trend.setCorrelationCoefficient(correlationCoefficient);
            trend.setTrendStatus(PerformanceTrend.TrendStatus.COMPLETED);
            trend.setEndTime(LocalDateTime.now());
            return saveTrend(trend);
        }
        return null;
    }
    
    @Override
    public PerformanceTrend failTrendAnalysis(Long id, String errorMessage) {
        Optional<PerformanceTrend> trendOpt = findById(id);
        if (trendOpt.isPresent()) {
            PerformanceTrend trend = trendOpt.get();
            trend.setTrendStatus(PerformanceTrend.TrendStatus.FAILED);
            trend.setEndTime(LocalDateTime.now());
            trend.setErrorMessage(errorMessage);
            return saveTrend(trend);
        }
        return null;
    }
    
    @Override
    public PerformanceTrend updateTrendResults(Long id, String trendSummary, String trendAnalysisData,
                                             String trendRecommendations) {
        Optional<PerformanceTrend> trendOpt = findById(id);
        if (trendOpt.isPresent()) {
            PerformanceTrend trend = trendOpt.get();
            trend.setTrendSummary(trendSummary);
            trend.setTrendAnalysisData(trendAnalysisData);
            trend.setTrendRecommendations(trendRecommendations);
            return saveTrend(trend);
        }
        return null;
    }
    
    @Override
    public void deleteById(Long id) {
        performanceTrendRepository.deleteById(id);
    }
    
    @Override
    public void deleteByMetricName(String metricName) {
        performanceTrendRepository.deleteByMetricName(metricName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PerformanceTrend.TrendStatistics getTrendStatistics() {
        Object[] stats = performanceTrendRepository.getTrendStatistics();
        if (stats != null && stats.length > 0) {
            Object[] data = (Object[]) stats[0];
            return new PerformanceTrend.TrendStatistics(
                data[0] != null ? ((Number) data[0]).longValue() : 0L,  // totalTrends
                data[1] != null ? ((Number) data[1]).longValue() : 0L,  // completedTrends
                data[2] != null ? ((Number) data[2]).longValue() : 0L,  // failedTrends
                data[3] != null ? ((Number) data[3]).longValue() : 0L,  // analyzingTrends
                data[4] != null ? ((Number) data[4]).doubleValue() : 0.0, // avgAnalysisTime
                data[5] != null ? ((Number) data[5]).longValue() : 0L,  // upwardTrends
                data[6] != null ? ((Number) data[6]).longValue() : 0L   // downwardTrends
            );
        }
        return new PerformanceTrend.TrendStatistics();
    }
    
    @Override
    @Transactional(readOnly = true)
    public PerformanceTrend.TrendDirectionDistribution getTrendDirectionDistribution() {
        Object[] distribution = performanceTrendRepository.getTrendDirectionDistribution();
        if (distribution != null && distribution.length > 0) {
            Object[] data = (Object[]) distribution[0];
            return new PerformanceTrend.TrendDirectionDistribution(
                data[0] != null ? ((Number) data[0]).longValue() : 0L,  // upward
                data[1] != null ? ((Number) data[1]).longValue() : 0L,  // downward
                data[2] != null ? ((Number) data[2]).longValue() : 0L,  // stable
                data[3] != null ? ((Number) data[3]).longValue() : 0L   // volatile
            );
        }
        return new PerformanceTrend.TrendDirectionDistribution();
    }
    
    @Override
    @Transactional(readOnly = true)
    public PerformanceTrend.TrendStrengthStatistics getTrendStrengthStatistics() {
        Object[] stats = performanceTrendRepository.getTrendStrengthStatistics();
        if (stats != null && stats.length > 0) {
            Object[] data = (Object[]) stats[0];
            return new PerformanceTrend.TrendStrengthStatistics(
                data[0] != null ? ((Number) data[0]).doubleValue() : 0.0,  // average
                data[1] != null ? ((Number) data[1]).doubleValue() : 0.0,  // minimum
                data[2] != null ? ((Number) data[2]).doubleValue() : 0.0,  // maximum
                data[3] != null ? ((Number) data[3]).doubleValue() : 0.0   // standardDeviation
            );
        }
        return new PerformanceTrend.TrendStrengthStatistics();
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return performanceTrendRepository.countByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByTrendStatus(PerformanceTrend.TrendStatus trendStatus) {
        return performanceTrendRepository.countByTrendStatus(trendStatus);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType analysisPeriodType) {
        return performanceTrendRepository.countByAnalysisPeriodType(analysisPeriodType);
    }
}