package com.performance.service.impl;

import com.performance.model.PerformanceMetric;
import com.performance.repository.PerformanceMetricRepository;
import com.performance.service.PerformanceMetricService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 性能监控指标服务实现类
 */
@Service
@Transactional
public class PerformanceMetricServiceImpl implements PerformanceMetricService {
    
    public PerformanceMetricRepository performanceMetricRepository;
    
    private static final Logger logger = LoggerFactory.getLogger(PerformanceMetricServiceImpl.class);
    
    @Autowired
    public void setPerformanceMetricRepository(PerformanceMetricRepository performanceMetricRepository) {
        this.performanceMetricRepository = performanceMetricRepository;
    }
    
    @Override
    public PerformanceMetric saveMetric(PerformanceMetric metric) {
        logger.debug("Saving performance metric: {}", metric);
        validateMetric(metric);
        return performanceMetricRepository.save(metric);
    }
    
    @Override
    public List<PerformanceMetric> saveMetrics(List<PerformanceMetric> metrics) {
        logger.debug("Saving {} performance metrics", metrics.size());
        metrics.forEach(this::validateMetric);
        return performanceMetricRepository.saveAll(metrics);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<PerformanceMetric> findById(Long id) {
        return performanceMetricRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceMetric> findByExecutionId(String executionId) {
        return performanceMetricRepository.findByExecutionId(executionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<PerformanceMetric> findByExecutionId(String executionId, Pageable pageable) {
        return performanceMetricRepository.findByExecutionId(executionId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceMetric> findByExecutionIdAndMetricType(String executionId, 
                                                                PerformanceMetric.MetricType metricType) {
        return performanceMetricRepository.findByExecutionIdAndMetricType(executionId, metricType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceMetric> findByExecutionIdAndMetricName(String executionId, String metricName) {
        return performanceMetricRepository.findByExecutionIdAndMetricName(executionId, metricName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceMetric> findByTimeRange(String executionId, String metricName, 
                                                  LocalDateTime startTime, LocalDateTime endTime) {
        return performanceMetricRepository.findByExecutionIdAndMetricNameAndTimestampBetween(
                executionId, metricName, startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public MetricStatistics getMetricStatistics(String executionId, String metricName, 
                                               LocalDateTime startTime, LocalDateTime endTime) {
        List<PerformanceMetric> metrics = findByTimeRange(executionId, metricName, startTime, endTime);
        
        if (metrics.isEmpty()) {
            return new MetricStatistics(0.0, 0.0, 0.0, 0L);
        }
        
        OptionalDouble average = metrics.stream().mapToDouble(PerformanceMetric::getMetricValue).average();
        OptionalDouble max = metrics.stream().mapToDouble(PerformanceMetric::getMetricValue).max();
        OptionalDouble min = metrics.stream().mapToDouble(PerformanceMetric::getMetricValue).min();
        double sum = metrics.stream().mapToDouble(PerformanceMetric::getMetricValue).sum();
        
        MetricStatistics statistics = new MetricStatistics();
        statistics.setAverage(average.orElse(0.0));
        statistics.setMaximum(max.orElse(0.0));
        statistics.setMinimum(min.orElse(0.0));
        statistics.setCount((long) metrics.size());
        statistics.setSum(sum);
        
        // 计算标准差
        if (metrics.size() > 1) {
            double avg = statistics.getAverage();
            double variance = metrics.stream()
                    .mapToDouble(m -> Math.pow(m.getMetricValue() - avg, 2))
                    .average()
                    .orElse(0.0);
            statistics.setStandardDeviation(Math.sqrt(variance));
        } else {
            statistics.setStandardDeviation(0.0);
        }
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceMetric> getTimeSeriesData(String executionId, String metricName, 
                                                   LocalDateTime startTime, LocalDateTime endTime) {
        return performanceMetricRepository.findTimeSeriesData(executionId, metricName, startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<MetricAggregation> getAggregatedData(String executionId, String metricName, 
                                                   LocalDateTime startTime, LocalDateTime endTime, 
                                                   String interval) {
        List<Object[]> rawData = performanceMetricRepository.findAggregatedData(
                executionId, metricName, startTime, endTime);
        
        return rawData.stream()
                .map(row -> new MetricAggregation(
                        (String) row[0],           // timeInterval
                        (Double) row[1],           // avgValue
                        (Double) row[2],           // maxValue
                        (Double) row[3],           // minValue
                        ((Number) row[4]).longValue() // count
                ))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getMetricNames(String executionId) {
        return performanceMetricRepository.findDistinctMetricNamesByExecutionId(executionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PerformanceMetric.MetricType> getMetricTypes(String executionId) {
        return performanceMetricRepository.findDistinctMetricTypesByExecutionId(executionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Double> getLatestMetricValue(String executionId, String metricName) {
        Optional<PerformanceMetric> latestMetric = performanceMetricRepository
                .findLatestByExecutionIdAndMetricName(executionId, metricName);
        return latestMetric.map(PerformanceMetric::getMetricValue);
    }
    
    @Override
    @Transactional(readOnly = true)
    public MetricTrend getMetricTrend(String executionId, String metricName, int dataPoints) {
        List<PerformanceMetric> recentMetrics = performanceMetricRepository
                .findByExecutionIdAndMetricName(executionId, metricName)
                .stream()
                .sorted((m1, m2) -> m2.getTimestamp().compareTo(m1.getTimestamp()))
                .limit(dataPoints)
                .collect(Collectors.toList());
        
        if (recentMetrics.size() < 2) {
            return MetricTrend.UNKNOWN;
        }
        
        List<Double> values = recentMetrics.stream()
                .map(PerformanceMetric::getMetricValue)
                .collect(Collectors.toList());
        
        return analyzeTrend(values);
    }
    
    @Override
    public void deleteByExecutionId(String executionId) {
        logger.info("Deleting all metrics for execution: {}", executionId);
        performanceMetricRepository.deleteByExecutionId(executionId);
    }
    
    @Override
    public void cleanupExpiredData(LocalDateTime cutoffTime) {
        logger.info("Cleaning up metrics data before: {}", cutoffTime);
        performanceMetricRepository.deleteByTimestampBefore(cutoffTime);
    }
    
    @Override
    public void collectRealTimeMetric(String executionId, String metricName, 
                                    PerformanceMetric.MetricType metricType, 
                                    Double value, String unit) {
        PerformanceMetric metric = new PerformanceMetric();
        metric.setExecutionId(executionId);
        metric.setMetricName(metricName);
        metric.setMetricType(metricType);
        metric.setMetricValue(value);
        metric.setMetricUnit(unit);
        metric.setTimestamp(LocalDateTime.now());
        
        saveMetric(metric);
        logger.debug("Collected real-time metric: {} = {} {}", metricName, value, unit);
    }
    
    @Override
    public void collectMetricsBatch(String executionId, Map<String, Double> metrics, 
                                  PerformanceMetric.MetricType metricType) {
        LocalDateTime timestamp = LocalDateTime.now();
        List<PerformanceMetric> metricList = new ArrayList<>();
        
        for (Map.Entry<String, Double> entry : metrics.entrySet()) {
            PerformanceMetric metric = new PerformanceMetric();
            metric.setExecutionId(executionId);
            metric.setMetricName(entry.getKey());
            metric.setMetricType(metricType);
            metric.setMetricValue(entry.getValue());
            metric.setTimestamp(timestamp);
            metricList.add(metric);
        }
        
        saveMetrics(metricList);
        logger.debug("Collected {} metrics in batch for execution: {}", metrics.size(), executionId);
    }
    
    // 私有方法
    
    private void validateMetric(PerformanceMetric metric) {
        if (metric.getExecutionId() == null || metric.getExecutionId().trim().isEmpty()) {
            throw new IllegalArgumentException("执行ID不能为空");
        }
        if (metric.getMetricName() == null || metric.getMetricName().trim().isEmpty()) {
            throw new IllegalArgumentException("指标名称不能为空");
        }
        if (metric.getMetricValue() == null) {
            throw new IllegalArgumentException("指标值不能为空");
        }
        if (metric.getMetricType() == null) {
            throw new IllegalArgumentException("指标类型不能为空");
        }
    }
    
    private MetricTrend analyzeTrend(List<Double> values) {
        if (values.size() < 2) {
            return MetricTrend.UNKNOWN;
        }
        
        int risingCount = 0;
        int fallingCount = 0;
        int stableCount = 0;
        
        for (int i = 1; i < values.size(); i++) {
            double current = values.get(i);
            double previous = values.get(i - 1);
            double change = Math.abs(current - previous);
            double threshold = Math.max(previous * 0.05, 1.0); // 5%变化阈值
            
            if (change < threshold) {
                stableCount++;
            } else if (current > previous) {
                risingCount++;
            } else {
                fallingCount++;
            }
        }
        
        int total = risingCount + fallingCount + stableCount;
        if (stableCount > total * 0.6) {
            return MetricTrend.STABLE;
        } else if (risingCount > fallingCount) {
            return MetricTrend.RISING;
        } else if (fallingCount > risingCount) {
            return MetricTrend.FALLING;
        } else {
            return MetricTrend.STABLE;
        }
    }
}