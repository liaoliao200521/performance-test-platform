package com.performance.service;

import com.performance.model.PerformanceMetric;
import com.performance.model.MonitorConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * 监控数据采集服务
 * 负责实时采集和处理监控指标数据
 */
@Service
public class MetricCollectionService {
    
    public PerformanceMetricService performanceMetricService;
    
    public MonitorConfigService monitorConfigService;
    
    public AlertService alertService;
    
    private static final Logger logger = LoggerFactory.getLogger(MetricCollectionService.class);
    
    @Autowired
    public void setPerformanceMetricService(PerformanceMetricService performanceMetricService) {
        this.performanceMetricService = performanceMetricService;
    }
    
    @Autowired
    public void setMonitorConfigService(MonitorConfigService monitorConfigService) {
        this.monitorConfigService = monitorConfigService;
    }
    
    @Autowired
    public void setAlertService(AlertService alertService) {
        this.alertService = alertService;
    }
    
    // 当前正在监控的执行
    private final Set<String> activeExecutions = Collections.synchronizedSet(new HashSet<>());
    
    /**
     * 开始监控指定执行
     */
    public void startMonitoring(String executionId) {
        logger.info("Starting monitoring for execution: {}", executionId);
        activeExecutions.add(executionId);
    }
    
    /**
     * 停止监控指定执行
     */
    public void stopMonitoring(String executionId) {
        logger.info("Stopping monitoring for execution: {}", executionId);
        activeExecutions.remove(executionId);
    }
    
    /**
     * 异步收集指标
     */
    @Async
    public CompletableFuture<Void> collectMetricsAsync(String executionId, Map<String, Double> metrics) {
        try {
            collectMetrics(executionId, metrics);
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            logger.error("Failed to collect metrics asynchronously for execution: {}", executionId, e);
            return CompletableFuture.failedFuture(e);
        }
    }
    
    /**
     * 收集指标数据
     */
    public void collectMetrics(String executionId, Map<String, Double> metrics) {
        if (!activeExecutions.contains(executionId)) {
            logger.debug("Execution {} is not being monitored, skipping metric collection", executionId);
            return;
        }
        
        LocalDateTime timestamp = LocalDateTime.now();
        List<PerformanceMetric> metricList = new ArrayList<>();
        
        for (Map.Entry<String, Double> entry : metrics.entrySet()) {
            String metricName = entry.getKey();
            Double value = entry.getValue();
            
            PerformanceMetric metric = new PerformanceMetric();
            metric.setExecutionId(executionId);
            metric.setMetricName(metricName);
            metric.setMetricValue(value);
            metric.setTimestamp(timestamp);
            metric.setMetricType(determineMetricType(metricName));
            metric.setMetricUnit(determineMetricUnit(metricName));
            
            metricList.add(metric);
        }
        
        // 保存指标数据
        performanceMetricService.saveMetrics(metricList);
        
        // 检查告警规则
        checkAlertRules(executionId, metricList);
        
        logger.debug("Collected {} metrics for execution: {}", metricList.size(), executionId);
    }
    
    /**
     * 定期清理过期数据
     */
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点执行
    public void cleanupExpiredData() {
        logger.info("Starting cleanup of expired monitoring data");
        
        try {
            // 获取所有启用的监控配置
            List<MonitorConfig> configs = monitorConfigService.findEnabledConfigs();
            
            for (MonitorConfig config : configs) {
                if (config.getRetentionDays() != null && config.getRetentionDays() > 0) {
                    LocalDateTime cutoffTime = LocalDateTime.now().minusDays(config.getRetentionDays());
                    performanceMetricService.cleanupExpiredData(cutoffTime);
                }
            }
            
            logger.info("Completed cleanup of expired monitoring data");
        } catch (Exception e) {
            logger.error("Failed to cleanup expired monitoring data", e);
        }
    }
    
    /**
     * 系统资源监控
     */
    @Scheduled(fixedRate = 30000) // 每30秒执行一次
    public void collectSystemMetrics() {
        if (activeExecutions.isEmpty()) {
            return;
        }
        
        try {
            Map<String, Double> systemMetrics = collectSystemResourceMetrics();
            
            for (String executionId : activeExecutions) {
                collectMetrics(executionId, systemMetrics);
            }
        } catch (Exception e) {
            logger.error("Failed to collect system metrics", e);
        }
    }
    
    // 私有辅助方法
    
    private PerformanceMetric.MetricType determineMetricType(String metricName) {
        String lowerName = metricName.toLowerCase();
        
        if (lowerName.contains("response") || lowerName.contains("latency")) {
            return PerformanceMetric.MetricType.RESPONSE_TIME;
        } else if (lowerName.contains("throughput") || lowerName.contains("tps") || lowerName.contains("qps")) {
            return PerformanceMetric.MetricType.THROUGHPUT;
        } else if (lowerName.contains("error") || lowerName.contains("fail")) {
            return PerformanceMetric.MetricType.ERROR_RATE;
        } else if (lowerName.contains("cpu")) {
            return PerformanceMetric.MetricType.CPU_USAGE;
        } else if (lowerName.contains("memory") || lowerName.contains("mem")) {
            return PerformanceMetric.MetricType.MEMORY_USAGE;
        } else if (lowerName.contains("connection") || lowerName.contains("conn")) {
            return PerformanceMetric.MetricType.CONNECTION_COUNT;
        } else {
            return PerformanceMetric.MetricType.CUSTOM;
        }
    }
    
    private String determineMetricUnit(String metricName) {
        String lowerName = metricName.toLowerCase();
        
        if (lowerName.contains("response") || lowerName.contains("latency")) {
            return "ms";
        } else if (lowerName.contains("throughput") || lowerName.contains("tps") || lowerName.contains("qps")) {
            return "req/s";
        } else if (lowerName.contains("rate") || lowerName.contains("percentage")) {
            return "%";
        } else if (lowerName.contains("size") || lowerName.contains("bytes")) {
            return "bytes";
        } else if (lowerName.contains("count")) {
            return "count";
        } else {
            return "";
        }
    }
    
    private void checkAlertRules(String executionId, List<PerformanceMetric> metrics) {
        // 这里应该检查告警规则并触发告警
        // 由于AlertService还未完全实现，这里只是占位
        try {
            for (PerformanceMetric metric : metrics) {
                alertService.evaluateRules(executionId, metric.getMetricName(), metric.getMetricValue());
            }
        } catch (Exception e) {
            logger.error("Failed to check alert rules for execution: {}", executionId, e);
        }
    }
    
    private Map<String, Double> collectSystemResourceMetrics() {
        Map<String, Double> metrics = new HashMap<>();
        
        try {
            // 获取CPU使用率
            double cpuUsage = getCpuUsage();
            metrics.put("system.cpu.usage", cpuUsage);
            
            // 获取内存使用率
            double memoryUsage = getMemoryUsage();
            metrics.put("system.memory.usage", memoryUsage);
            
            // 获取活跃线程数
            int activeThreads = Thread.activeCount();
            metrics.put("system.threads.active", (double) activeThreads);
            
        } catch (Exception e) {
            logger.error("Failed to collect system resource metrics", e);
        }
        
        return metrics;
    }
    
    private double getCpuUsage() {
        // 简化实现，实际应该使用更准确的方法
        return Math.random() * 100; // 模拟CPU使用率
    }
    
    private double getMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        return (double) usedMemory / totalMemory * 100;
    }
}