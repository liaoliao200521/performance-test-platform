package com.performance.service;

import com.performance.model.AlertRecord;
import com.performance.model.MonitorRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 告警服务接口
 * 负责监控告警的处理和管理
 */
public interface AlertService {
    
    /**
     * 评估监控规则
     */
    void evaluateRules(String executionId, String metricName, Double metricValue);
    
    /**
     * 创建告警记录
     */
    AlertRecord createAlert(AlertRecord alertRecord);
    
    /**
     * 确认告警
     */
    void acknowledgeAlert(Long alertId, String acknowledgedBy);
    
    /**
     * 解决告警
     */
    void resolveAlert(Long alertId, String resolutionNotes);
    
    /**
     * 获取活跃告警
     */
    List<AlertRecord> getActiveAlerts();
    
    /**
     * 根据执行ID获取告警
     */
    List<AlertRecord> getAlertsByExecutionId(String executionId);
    
    /**
     * 分页查询告警记录
     */
    Page<AlertRecord> findAlerts(Pageable pageable);
    
    /**
     * 根据告警级别查询
     */
    List<AlertRecord> findByAlertLevel(AlertRecord.AlertLevel alertLevel);
    
    /**
     * 批量确认告警
     */
    void acknowledgeAlertsBatch(List<Long> alertIds, String acknowledgedBy);
    
    /**
     * 发送告警通知
     */
    void sendAlertNotification(AlertRecord alertRecord);
    
    /**
     * 清理过期告警
     */
    void cleanupExpiredAlerts(LocalDateTime cutoffTime);
}