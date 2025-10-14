package com.performance.service;

import com.performance.model.PerformanceMetric;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 性能监控指标服务接口
 * 提供监控指标相关的业务操作
 */
public interface PerformanceMetricService {
    
    /**
     * 保存性能指标
     */
    PerformanceMetric saveMetric(PerformanceMetric metric);
    
    /**
     * 批量保存性能指标
     */
    List<PerformanceMetric> saveMetrics(List<PerformanceMetric> metrics);
    
    /**
     * 根据ID查找指标
     */
    Optional<PerformanceMetric> findById(Long id);
    
    /**
     * 根据执行ID查找所有指标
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
     * 查找指定时间范围内的指标
     */
    List<PerformanceMetric> findByTimeRange(String executionId, String metricName, 
                                           LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取指标的统计信息
     */
    MetricStatistics getMetricStatistics(String executionId, String metricName, 
                                       LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取时间序列数据
     */
    List<PerformanceMetric> getTimeSeriesData(String executionId, String metricName, 
                                             LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取聚合数据（按时间间隔分组）
     */
    List<MetricAggregation> getAggregatedData(String executionId, String metricName, 
                                            LocalDateTime startTime, LocalDateTime endTime, 
                                            String interval);
    
    /**
     * 获取执行的所有指标名称
     */
    List<String> getMetricNames(String executionId);
    
    /**
     * 获取执行的所有指标类型
     */
    List<PerformanceMetric.MetricType> getMetricTypes(String executionId);
    
    /**
     * 获取最新的指标值
     */
    Optional<Double> getLatestMetricValue(String executionId, String metricName);
    
    /**
     * 获取指标趋势（上升、下降、稳定）
     */
    MetricTrend getMetricTrend(String executionId, String metricName, int dataPoints);
    
    /**
     * 删除执行的所有指标
     */
    void deleteByExecutionId(String executionId);
    
    /**
     * 清理过期数据
     */
    void cleanupExpiredData(LocalDateTime cutoffTime);
    
    /**
     * 实时收集指标
     */
    void collectRealTimeMetric(String executionId, String metricName, 
                              PerformanceMetric.MetricType metricType, 
                              Double value, String unit);
    
    /**
     * 批量收集指标
     */
    void collectMetricsBatch(String executionId, Map<String, Double> metrics, 
                           PerformanceMetric.MetricType metricType);
    
    /**
     * 指标统计信息内部类
     */
    class MetricStatistics {
        private Double average;
        private Double maximum;
        private Double minimum;
        private Long count;
        private Double sum;
        private Double standardDeviation;
        
        // 构造函数、getter和setter方法
        public MetricStatistics() {}
        
        public MetricStatistics(Double average, Double maximum, Double minimum, Long count) {
            this.average = average;
            this.maximum = maximum;
            this.minimum = minimum;
            this.count = count;
        }
        
        public Double getAverage() { return average; }
        public void setAverage(Double average) { this.average = average; }
        
        public Double getMaximum() { return maximum; }
        public void setMaximum(Double maximum) { this.maximum = maximum; }
        
        public Double getMinimum() { return minimum; }
        public void setMinimum(Double minimum) { this.minimum = minimum; }
        
        public Long getCount() { return count; }
        public void setCount(Long count) { this.count = count; }
        
        public Double getSum() { return sum; }
        public void setSum(Double sum) { this.sum = sum; }
        
        public Double getStandardDeviation() { return standardDeviation; }
        public void setStandardDeviation(Double standardDeviation) { this.standardDeviation = standardDeviation; }
    }
    
    /**
     * 指标聚合数据内部类
     */
    class MetricAggregation {
        private String timeInterval;
        private Double averageValue;
        private Double maxValue;
        private Double minValue;
        private Long count;
        
        // 构造函数、getter和setter方法
        public MetricAggregation() {}
        
        public MetricAggregation(String timeInterval, Double averageValue, Double maxValue, 
                               Double minValue, Long count) {
            this.timeInterval = timeInterval;
            this.averageValue = averageValue;
            this.maxValue = maxValue;
            this.minValue = minValue;
            this.count = count;
        }
        
        public String getTimeInterval() { return timeInterval; }
        public void setTimeInterval(String timeInterval) { this.timeInterval = timeInterval; }
        
        public Double getAverageValue() { return averageValue; }
        public void setAverageValue(Double averageValue) { this.averageValue = averageValue; }
        
        public Double getMaxValue() { return maxValue; }
        public void setMaxValue(Double maxValue) { this.maxValue = maxValue; }
        
        public Double getMinValue() { return minValue; }
        public void setMinValue(Double minValue) { this.minValue = minValue; }
        
        public Long getCount() { return count; }
        public void setCount(Long count) { this.count = count; }
    }
    
    /**
     * 指标趋势枚举
     */
    enum MetricTrend {
        RISING("上升"),
        FALLING("下降"),
        STABLE("稳定"),
        UNKNOWN("未知");
        
        private final String description;
        
        MetricTrend(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}