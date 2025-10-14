package com.performance.engine.monitor;

import com.performance.engine.ExecutionEngine;
import com.performance.engine.ExecutionException;
import com.performance.engine.manager.ExecutionEngineManager;
import com.performance.engine.result.ExecutionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 执行监控服务
 * 提供执行过程的实时监控、统计分析和告警功能
 */
@Service
public class ExecutionMonitorService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExecutionMonitorService.class);
    
    @Autowired
    private ExecutionEngineManager executionManager;
    
    // 监控数据存储
    private final Map<String, ExecutionMonitorData> monitorDataCache = new ConcurrentHashMap<>();
    private final Map<String, List<MetricsSnapshot>> metricsHistory = new ConcurrentHashMap<>();
    private final List<MonitorEventListener> eventListeners = new CopyOnWriteArrayList<>();
    
    // 告警配置
    private final Map<String, AlertRule> alertRules = new ConcurrentHashMap<>();
    private final List<AlertEvent> recentAlerts = new CopyOnWriteArrayList<>();
    
    @PostConstruct
    public void initialize() {
        logger.info("Initializing ExecutionMonitorService");
        initializeDefaultAlertRules();
    }
    
    /**
     * 开始监控执行
     */
    public void startMonitoring(String executionId) {
        logger.info("Starting monitoring for execution: {}", executionId);
        
        ExecutionMonitorData monitorData = new ExecutionMonitorData();
        monitorData.setExecutionId(executionId);
        monitorData.setStartTime(LocalDateTime.now());
        monitorData.setStatus(MonitorStatus.ACTIVE);
        
        monitorDataCache.put(executionId, monitorData);
        metricsHistory.put(executionId, new CopyOnWriteArrayList<>());
        
        // 通知监听器
        notifyEventListeners(new MonitorEvent(MonitorEvent.Type.MONITORING_STARTED, executionId));
    }
    
    /**
     * 停止监控执行
     */
    public void stopMonitoring(String executionId) {
        logger.info("Stopping monitoring for execution: {}", executionId);
        
        ExecutionMonitorData monitorData = monitorDataCache.get(executionId);
        if (monitorData != null) {
            monitorData.setStatus(MonitorStatus.STOPPED);
            monitorData.setEndTime(LocalDateTime.now());
        }
        
        // 通知监听器
        notifyEventListeners(new MonitorEvent(MonitorEvent.Type.MONITORING_STOPPED, executionId));
    }
    
    /**
     * 获取执行监控数据
     */
    public ExecutionMonitorData getMonitorData(String executionId) {
        return monitorDataCache.get(executionId);
    }
    
    /**
     * 获取指标历史
     */
    public List<MetricsSnapshot> getMetricsHistory(String executionId) {
        return metricsHistory.getOrDefault(executionId, Collections.emptyList());
    }
    
    /**
     * 获取指标历史（时间范围）
     */
    public List<MetricsSnapshot> getMetricsHistory(String executionId, LocalDateTime from, LocalDateTime to) {
        List<MetricsSnapshot> history = metricsHistory.getOrDefault(executionId, Collections.emptyList());
        
        return history.stream()
                .filter(snapshot -> !snapshot.getTimestamp().isBefore(from) && 
                                  !snapshot.getTimestamp().isAfter(to))
                .collect(Collectors.toList());
    }
    
    /**
     * 获取所有活动监控
     */
    public Map<String, ExecutionMonitorData> getActiveMonitors() {
        return monitorDataCache.entrySet().stream()
                .filter(entry -> entry.getValue().getStatus() == MonitorStatus.ACTIVE)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
    
    /**
     * 获取监控统计信息
     */
    public MonitorStatistics getMonitorStatistics() {
        MonitorStatistics stats = new MonitorStatistics();
        
        int activeCount = 0;
        int completedCount = 0;
        int failedCount = 0;
        
        for (ExecutionMonitorData data : monitorDataCache.values()) {
            switch (data.getStatus()) {
                case ACTIVE:
                    activeCount++;
                    break;
                case COMPLETED:
                    completedCount++;
                    break;
                case FAILED:
                    failedCount++;
                    break;
            }
        }
        
        stats.setActiveMonitors(activeCount);
        stats.setCompletedMonitors(completedCount);
        stats.setFailedMonitors(failedCount);
        stats.setTotalMonitors(monitorDataCache.size());
        stats.setRecentAlerts(recentAlerts.size());
        
        return stats;
    }
    
    /**
     * 添加告警规则
     */
    public void addAlertRule(String name, AlertRule rule) {
        alertRules.put(name, rule);
        logger.info("Added alert rule: {}", name);
    }
    
    /**
     * 移除告警规则
     */
    public void removeAlertRule(String name) {
        alertRules.remove(name);
        logger.info("Removed alert rule: {}", name);
    }
    
    /**
     * 获取最近的告警
     */
    public List<AlertEvent> getRecentAlerts(int limit) {
        return recentAlerts.stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    /**
     * 添加监控事件监听器
     */
    public void addEventListener(MonitorEventListener listener) {
        eventListeners.add(listener);
    }
    
    /**
     * 移除监控事件监听器
     */
    public void removeEventListener(MonitorEventListener listener) {
        eventListeners.remove(listener);
    }
    
    /**
     * 清理历史数据
     */
    public void cleanupHistoryData(int daysToKeep) {
        logger.info("Cleaning up monitor history data older than {} days", daysToKeep);
        
        LocalDateTime cutoff = LocalDateTime.now().minusDays(daysToKeep);
        int removedCount = 0;
        
        Iterator<Map.Entry<String, ExecutionMonitorData>> iterator = monitorDataCache.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, ExecutionMonitorData> entry = iterator.next();
            ExecutionMonitorData data = entry.getValue();
            
            if (data.getEndTime() != null && data.getEndTime().isBefore(cutoff)) {
                iterator.remove();
                metricsHistory.remove(entry.getKey());
                removedCount++;
            }
        }
        
        // 清理告警历史
        recentAlerts.removeIf(alert -> alert.getTimestamp().isBefore(cutoff));
        
        logger.info("Cleaned up {} monitor records", removedCount);
    }
    
    // 定时任务
    
    /**
     * 定时收集指标数据
     */
    @Scheduled(fixedRate = 5000) // 每5秒执行一次
    public void collectMetrics() {
        Map<String, ExecutionEngineManager.ExecutionSummary> activeExecutions = 
                executionManager.getActiveExecutions();
        
        for (String executionId : activeExecutions.keySet()) {
            if (monitorDataCache.containsKey(executionId)) {
                collectExecutionMetrics(executionId);
            }
        }
    }
    
    /**
     * 定时检查告警
     */
    @Scheduled(fixedRate = 10000) // 每10秒执行一次
    public void checkAlerts() {
        for (Map.Entry<String, ExecutionMonitorData> entry : monitorDataCache.entrySet()) {
            String executionId = entry.getKey();
            ExecutionMonitorData monitorData = entry.getValue();
            
            if (monitorData.getStatus() == MonitorStatus.ACTIVE) {
                checkAlertsForExecution(executionId, monitorData);
            }
        }
    }
    
    /**
     * 定时清理过期数据
     */
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点执行
    public void scheduledCleanup() {
        cleanupHistoryData(30); // 保留30天数据
    }
    
    // 私有辅助方法
    
    @Async
    private void collectExecutionMetrics(String executionId) {
        try {
            // 获取执行状态和进度
            ExecutionEngine.ExecutionStatus status = executionManager.getExecutionStatus(executionId);
            ExecutionEngine.ExecutionProgress progress = executionManager.getExecutionProgress(executionId);
            ExecutionEngine.ExecutionMetrics metrics = executionManager.getRealtimeMetrics(executionId);
            
            // 创建指标快照
            MetricsSnapshot snapshot = new MetricsSnapshot();
            snapshot.setTimestamp(LocalDateTime.now());
            snapshot.setExecutionId(executionId);
            snapshot.setStatus(status);
            snapshot.setProgress(progress.getProgressPercentage());
            snapshot.setThroughput(metrics.getCurrentThroughput());
            snapshot.setAverageResponseTime(metrics.getAverageResponseTime());
            snapshot.setErrorRate(metrics.getErrorRate());
            snapshot.setActiveVirtualUsers(metrics.getActiveVirtualUsers());
            
            // 添加到历史记录
            List<MetricsSnapshot> history = metricsHistory.get(executionId);
            if (history != null) {
                history.add(snapshot);
                
                // 限制历史记录数量
                if (history.size() > 1000) {
                    history.remove(0);
                }
            }
            
            // 更新监控数据
            ExecutionMonitorData monitorData = monitorDataCache.get(executionId);
            if (monitorData != null) {
                monitorData.setLastUpdateTime(LocalDateTime.now());
                monitorData.setCurrentThroughput(metrics.getCurrentThroughput());
                monitorData.setCurrentResponseTime(metrics.getAverageResponseTime());
                monitorData.setCurrentErrorRate(metrics.getErrorRate());
                monitorData.setProgressPercentage(progress.getProgressPercentage());
                
                // 更新最大值
                if (metrics.getCurrentThroughput() > monitorData.getMaxThroughput()) {
                    monitorData.setMaxThroughput(metrics.getCurrentThroughput());
                }
                if (metrics.getAverageResponseTime() > monitorData.getMaxResponseTime()) {
                    monitorData.setMaxResponseTime(metrics.getAverageResponseTime());
                }
                if (metrics.getErrorRate() > monitorData.getMaxErrorRate()) {
                    monitorData.setMaxErrorRate(metrics.getErrorRate());
                }
            }
            
        } catch (ExecutionException e) {
            logger.warn("Failed to collect metrics for execution: {} - {}", executionId, e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error collecting metrics for execution: {}", executionId, e);
        }
    }
    
    private void checkAlertsForExecution(String executionId, ExecutionMonitorData monitorData) {
        for (Map.Entry<String, AlertRule> entry : alertRules.entrySet()) {
            String ruleName = entry.getKey();
            AlertRule rule = entry.getValue();
            
            try {
                if (rule.evaluate(monitorData)) {
                    triggerAlert(executionId, ruleName, rule, monitorData);
                }
            } catch (Exception e) {
                logger.error("Error evaluating alert rule {} for execution {}", ruleName, executionId, e);
            }
        }
    }
    
    private void triggerAlert(String executionId, String ruleName, AlertRule rule, 
                             ExecutionMonitorData monitorData) {
        AlertEvent alert = new AlertEvent();
        alert.setExecutionId(executionId);
        alert.setRuleName(ruleName);
        alert.setSeverity(rule.getSeverity());
        alert.setMessage(rule.getDescription());
        alert.setTimestamp(LocalDateTime.now());
        alert.setMetricValue(rule.getCurrentValue(monitorData));
        alert.setThreshold(rule.getThreshold());
        
        recentAlerts.add(alert);
        
        // 限制告警历史数量
        if (recentAlerts.size() > 1000) {
            recentAlerts.remove(0);
        }
        
        logger.warn("Alert triggered for execution {}: {} - {}", 
                executionId, ruleName, alert.getMessage());
        
        // 通知监听器
        notifyEventListeners(new MonitorEvent(MonitorEvent.Type.ALERT_TRIGGERED, executionId, alert));
    }
    
    private void notifyEventListeners(MonitorEvent event) {
        for (MonitorEventListener listener : eventListeners) {
            try {
                listener.onMonitorEvent(event);
            } catch (Exception e) {
                logger.error("Error notifying monitor event listener", e);
            }
        }
    }
    
    private void initializeDefaultAlertRules() {
        // 错误率告警
        addAlertRule("high_error_rate", new AlertRule() {
            @Override
            public boolean evaluate(ExecutionMonitorData data) {
                return data.getCurrentErrorRate() > 10.0; // 错误率超过10%
            }
            
            @Override
            public AlertSeverity getSeverity() {
                return AlertSeverity.HIGH;
            }
            
            @Override
            public String getDescription() {
                return "错误率过高";
            }
            
            @Override
            public double getThreshold() {
                return 10.0;
            }
            
            @Override
            public double getCurrentValue(ExecutionMonitorData data) {
                return data.getCurrentErrorRate();
            }
        });
        
        // 响应时间告警
        addAlertRule("high_response_time", new AlertRule() {
            @Override
            public boolean evaluate(ExecutionMonitorData data) {
                return data.getCurrentResponseTime() > 2000; // 响应时间超过2秒
            }
            
            @Override
            public AlertSeverity getSeverity() {
                return AlertSeverity.MEDIUM;
            }
            
            @Override
            public String getDescription() {
                return "响应时间过长";
            }
            
            @Override
            public double getThreshold() {
                return 2000.0;
            }
            
            @Override
            public double getCurrentValue(ExecutionMonitorData data) {
                return data.getCurrentResponseTime();
            }
        });
        
        // 吞吐量告警
        addAlertRule("low_throughput", new AlertRule() {
            @Override
            public boolean evaluate(ExecutionMonitorData data) {
                return data.getCurrentThroughput() < 1.0 && 
                       data.getProgressPercentage() > 20.0; // 进度超过20%但吞吐量仍很低
            }
            
            @Override
            public AlertSeverity getSeverity() {
                return AlertSeverity.MEDIUM;
            }
            
            @Override
            public String getDescription() {
                return "吞吐量过低";
            }
            
            @Override
            public double getThreshold() {
                return 1.0;
            }
            
            @Override
            public double getCurrentValue(ExecutionMonitorData data) {
                return data.getCurrentThroughput();
            }
        });
    }
    
    // 内部类和接口定义
    
    /**
     * 监控状态枚举
     */
    public enum MonitorStatus {
        ACTIVE("监控中"),
        STOPPED("已停止"),
        COMPLETED("已完成"),
        FAILED("监控失败");
        
        private final String description;
        
        MonitorStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 告警严重级别枚举
     */
    public enum AlertSeverity {
        LOW("低"),
        MEDIUM("中"),
        HIGH("高"),
        CRITICAL("严重");
        
        private final String description;
        
        AlertSeverity(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 执行监控数据
     */
    public static class ExecutionMonitorData {
        private String executionId;
        private MonitorStatus status;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private LocalDateTime lastUpdateTime;
        
        // 当前指标
        private double currentThroughput;
        private double currentResponseTime;
        private double currentErrorRate;
        private double progressPercentage;
        
        // 最大值记录
        private double maxThroughput;
        private double maxResponseTime;
        private double maxErrorRate;
        
        // Getters and Setters
        public String getExecutionId() {
            return executionId;
        }
        
        public void setExecutionId(String executionId) {
            this.executionId = executionId;
        }
        
        public MonitorStatus getStatus() {
            return status;
        }
        
        public void setStatus(MonitorStatus status) {
            this.status = status;
        }
        
        public LocalDateTime getStartTime() {
            return startTime;
        }
        
        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }
        
        public LocalDateTime getEndTime() {
            return endTime;
        }
        
        public void setEndTime(LocalDateTime endTime) {
            this.endTime = endTime;
        }
        
        public LocalDateTime getLastUpdateTime() {
            return lastUpdateTime;
        }
        
        public void setLastUpdateTime(LocalDateTime lastUpdateTime) {
            this.lastUpdateTime = lastUpdateTime;
        }
        
        public double getCurrentThroughput() {
            return currentThroughput;
        }
        
        public void setCurrentThroughput(double currentThroughput) {
            this.currentThroughput = currentThroughput;
        }
        
        public double getCurrentResponseTime() {
            return currentResponseTime;
        }
        
        public void setCurrentResponseTime(double currentResponseTime) {
            this.currentResponseTime = currentResponseTime;
        }
        
        public double getCurrentErrorRate() {
            return currentErrorRate;
        }
        
        public void setCurrentErrorRate(double currentErrorRate) {
            this.currentErrorRate = currentErrorRate;
        }
        
        public double getProgressPercentage() {
            return progressPercentage;
        }
        
        public void setProgressPercentage(double progressPercentage) {
            this.progressPercentage = progressPercentage;
        }
        
        public double getMaxThroughput() {
            return maxThroughput;
        }
        
        public void setMaxThroughput(double maxThroughput) {
            this.maxThroughput = maxThroughput;
        }
        
        public double getMaxResponseTime() {
            return maxResponseTime;
        }
        
        public void setMaxResponseTime(double maxResponseTime) {
            this.maxResponseTime = maxResponseTime;
        }
        
        public double getMaxErrorRate() {
            return maxErrorRate;
        }
        
        public void setMaxErrorRate(double maxErrorRate) {
            this.maxErrorRate = maxErrorRate;
        }
    }
    
    /**
     * 指标快照
     */
    public static class MetricsSnapshot {
        private LocalDateTime timestamp;
        private String executionId;
        private ExecutionEngine.ExecutionStatus status;
        private double progress;
        private double throughput;
        private double averageResponseTime;
        private double errorRate;
        private int activeVirtualUsers;
        
        // Getters and Setters
        public LocalDateTime getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
        
        public String getExecutionId() {
            return executionId;
        }
        
        public void setExecutionId(String executionId) {
            this.executionId = executionId;
        }
        
        public ExecutionEngine.ExecutionStatus getStatus() {
            return status;
        }
        
        public void setStatus(ExecutionEngine.ExecutionStatus status) {
            this.status = status;
        }
        
        public double getProgress() {
            return progress;
        }
        
        public void setProgress(double progress) {
            this.progress = progress;
        }
        
        public double getThroughput() {
            return throughput;
        }
        
        public void setThroughput(double throughput) {
            this.throughput = throughput;
        }
        
        public double getAverageResponseTime() {
            return averageResponseTime;
        }
        
        public void setAverageResponseTime(double averageResponseTime) {
            this.averageResponseTime = averageResponseTime;
        }
        
        public double getErrorRate() {
            return errorRate;
        }
        
        public void setErrorRate(double errorRate) {
            this.errorRate = errorRate;
        }
        
        public int getActiveVirtualUsers() {
            return activeVirtualUsers;
        }
        
        public void setActiveVirtualUsers(int activeVirtualUsers) {
            this.activeVirtualUsers = activeVirtualUsers;
        }
    }
    
    /**
     * 告警事件
     */
    public static class AlertEvent {
        private String executionId;
        private String ruleName;
        private AlertSeverity severity;
        private String message;
        private LocalDateTime timestamp;
        private double metricValue;
        private double threshold;
        
        // Getters and Setters
        public String getExecutionId() {
            return executionId;
        }
        
        public void setExecutionId(String executionId) {
            this.executionId = executionId;
        }
        
        public String getRuleName() {
            return ruleName;
        }
        
        public void setRuleName(String ruleName) {
            this.ruleName = ruleName;
        }
        
        public AlertSeverity getSeverity() {
            return severity;
        }
        
        public void setSeverity(AlertSeverity severity) {
            this.severity = severity;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
        
        public LocalDateTime getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
        
        public double getMetricValue() {
            return metricValue;
        }
        
        public void setMetricValue(double metricValue) {
            this.metricValue = metricValue;
        }
        
        public double getThreshold() {
            return threshold;
        }
        
        public void setThreshold(double threshold) {
            this.threshold = threshold;
        }
    }
    
    /**
     * 监控统计信息
     */
    public static class MonitorStatistics {
        private int activeMonitors;
        private int completedMonitors;
        private int failedMonitors;
        private int totalMonitors;
        private int recentAlerts;
        
        // Getters and Setters
        public int getActiveMonitors() {
            return activeMonitors;
        }
        
        public void setActiveMonitors(int activeMonitors) {
            this.activeMonitors = activeMonitors;
        }
        
        public int getCompletedMonitors() {
            return completedMonitors;
        }
        
        public void setCompletedMonitors(int completedMonitors) {
            this.completedMonitors = completedMonitors;
        }
        
        public int getFailedMonitors() {
            return failedMonitors;
        }
        
        public void setFailedMonitors(int failedMonitors) {
            this.failedMonitors = failedMonitors;
        }
        
        public int getTotalMonitors() {
            return totalMonitors;
        }
        
        public void setTotalMonitors(int totalMonitors) {
            this.totalMonitors = totalMonitors;
        }
        
        public int getRecentAlerts() {
            return recentAlerts;
        }
        
        public void setRecentAlerts(int recentAlerts) {
            this.recentAlerts = recentAlerts;
        }
    }
    
    /**
     * 告警规则接口
     */
    public interface AlertRule {
        boolean evaluate(ExecutionMonitorData data);
        AlertSeverity getSeverity();
        String getDescription();
        double getThreshold();
        double getCurrentValue(ExecutionMonitorData data);
    }
    
    /**
     * 监控事件
     */
    public static class MonitorEvent {
        public enum Type {
            MONITORING_STARTED,
            MONITORING_STOPPED,
            ALERT_TRIGGERED,
            METRICS_COLLECTED
        }
        
        private Type type;
        private String executionId;
        private LocalDateTime timestamp;
        private Object data;
        
        public MonitorEvent(Type type, String executionId) {
            this.type = type;
            this.executionId = executionId;
            this.timestamp = LocalDateTime.now();
        }
        
        public MonitorEvent(Type type, String executionId, Object data) {
            this.type = type;
            this.executionId = executionId;
            this.data = data;
            this.timestamp = LocalDateTime.now();
        }
        
        // Getters and Setters
        public Type getType() {
            return type;
        }
        
        public void setType(Type type) {
            this.type = type;
        }
        
        public String getExecutionId() {
            return executionId;
        }
        
        public void setExecutionId(String executionId) {
            this.executionId = executionId;
        }
        
        public LocalDateTime getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
        
        public Object getData() {
            return data;
        }
        
        public void setData(Object data) {
            this.data = data;
        }
    }
    
    /**
     * 监控事件监听器接口
     */
    public interface MonitorEventListener {
        void onMonitorEvent(MonitorEvent event);
    }
}