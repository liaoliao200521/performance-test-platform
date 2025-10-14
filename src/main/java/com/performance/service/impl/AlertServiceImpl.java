package com.performance.service.impl;

import com.performance.model.AlertRecord;
import com.performance.model.MonitorRule;
import com.performance.repository.AlertRecordRepository;
import com.performance.repository.MonitorRuleRepository;
import com.performance.service.AlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 告警服务实现类
 */
@Service
@Transactional
public class AlertServiceImpl implements AlertService {
    
    private AlertRecordRepository alertRecordRepository;
    
    private MonitorRuleRepository monitorRuleRepository;
    
    private static final Logger logger = LoggerFactory.getLogger(AlertServiceImpl.class);
    
    @Autowired
    public void setAlertRecordRepository(AlertRecordRepository alertRecordRepository) {
        this.alertRecordRepository = alertRecordRepository;
    }
    
    @Autowired
    public void setMonitorRuleRepository(MonitorRuleRepository monitorRuleRepository) {
        this.monitorRuleRepository = monitorRuleRepository;
    }
    
    @Override
    public void evaluateRules(String executionId, String metricName, Double metricValue) {
        logger.debug("Evaluating rules for metric: {} = {}", metricName, metricValue);
        
        List<MonitorRule> rules = monitorRuleRepository.findByMetricNameAndEnabled(metricName, true);
        
        for (MonitorRule rule : rules) {
            if (isThresholdExceeded(metricValue, rule)) {
                AlertRecord alert = createAlertFromRule(executionId, metricName, metricValue, rule);
                alertRecordRepository.save(alert);
                logger.warn("Alert triggered: {} for metric {} = {}", rule.getRuleName(), metricName, metricValue);
            }
        }
    }
    
    @Override
    public AlertRecord createAlert(AlertRecord alertRecord) {
        logger.info("Creating alert: {}", alertRecord.getAlertMessage());
        alertRecord.setFirstAlertTime(LocalDateTime.now());
        alertRecord.setAlertStatus(AlertRecord.AlertStatus.ACTIVE);
        return alertRecordRepository.save(alertRecord);
    }
    
    @Override
    public void acknowledgeAlert(Long alertId, String acknowledgedBy) {
        Optional<AlertRecord> alertOpt = alertRecordRepository.findById(alertId);
        if (alertOpt.isPresent()) {
            AlertRecord alert = alertOpt.get();
            alert.setAlertStatus(AlertRecord.AlertStatus.ACKNOWLEDGED);
            alert.setAcknowledgedBy(acknowledgedBy);
            alert.setAcknowledgedTime(LocalDateTime.now());
            alertRecordRepository.save(alert);
            logger.info("Alert {} acknowledged by {}", alertId, acknowledgedBy);
        } else {
            throw new RuntimeException("Alert not found: " + alertId);
        }
    }
    
    @Override
    public void resolveAlert(Long alertId, String resolutionNotes) {
        Optional<AlertRecord> alertOpt = alertRecordRepository.findById(alertId);
        if (alertOpt.isPresent()) {
            AlertRecord alert = alertOpt.get();
            alert.setAlertStatus(AlertRecord.AlertStatus.RESOLVED);
            alert.setResolutionNotes(resolutionNotes);
            alert.setRecoveredTime(LocalDateTime.now());
            alertRecordRepository.save(alert);
            logger.info("Alert {} resolved with notes: {}", alertId, resolutionNotes);
        } else {
            throw new RuntimeException("Alert not found: " + alertId);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AlertRecord> getActiveAlerts() {
        return alertRecordRepository.findByAlertStatus(AlertRecord.AlertStatus.ACTIVE);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AlertRecord> getAlertsByExecutionId(String executionId) {
        return alertRecordRepository.findByExecutionId(executionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AlertRecord> findAlerts(Pageable pageable) {
        return alertRecordRepository.findAll(pageable);
    }
    
    @Transactional(readOnly = true)
    public Optional<AlertRecord> findById(Long id) {
        return alertRecordRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AlertRecord> findByAlertLevel(AlertRecord.AlertLevel alertLevel) {
        return alertRecordRepository.findByAlertLevel(alertLevel);
    }
    
    @Override
    public void acknowledgeAlertsBatch(List<Long> alertIds, String acknowledgedBy) {
        List<AlertRecord> alerts = alertRecordRepository.findAllById(alertIds);
        LocalDateTime acknowledgedAt = LocalDateTime.now();
        
        for (AlertRecord alert : alerts) {
            alert.setAlertStatus(AlertRecord.AlertStatus.ACKNOWLEDGED);
            alert.setAcknowledgedBy(acknowledgedBy);
            alert.setAcknowledgedTime(acknowledgedAt);
        }
        
        alertRecordRepository.saveAll(alerts);
        logger.info("Batch acknowledged {} alerts by {}", alerts.size(), acknowledgedBy);
    }
    
    @Override
    public void sendAlertNotification(AlertRecord alertRecord) {
        // TODO: 实现告警通知功能
        // 可以集成邮件、短信、钉钉等通知方式
        logger.info("Sending alert notification: {}", alertRecord.getAlertMessage());
    }
    
    @Override
    public void cleanupExpiredAlerts(LocalDateTime cutoffTime) {
        logger.info("Cleaning up alerts before: {}", cutoffTime);
        alertRecordRepository.deleteByFirstAlertTimeBefore(cutoffTime);
    }
    
    // 私有辅助方法
    
    private boolean isThresholdExceeded(Double metricValue, MonitorRule rule) {
        Double threshold = rule.getThresholdValue();
        MonitorRule.ComparisonOperator operator = rule.getOperator();
        
        switch (operator) {
            case GREATER_THAN:
                return metricValue > threshold;
            case LESS_THAN:
                return metricValue < threshold;
            case EQUAL:
                return metricValue.equals(threshold);
            case GREATER_THAN_OR_EQUAL:
                return metricValue >= threshold;
            case LESS_THAN_OR_EQUAL:
                return metricValue <= threshold;
            case NOT_EQUAL:
                return !metricValue.equals(threshold);
            default:
                logger.warn("Unknown comparison operator: {}", operator);
                return false;
        }
    }
    
    private AlertRecord createAlertFromRule(String executionId, String metricName, 
                                          Double metricValue, MonitorRule rule) {
        AlertRecord alert = new AlertRecord();
        alert.setExecutionId(executionId);
        alert.setMetricName(metricName);
        alert.setCurrentValue(metricValue);
        // Convert MonitorRule.AlertLevel to AlertRecord.AlertLevel
        AlertRecord.AlertLevel alertLevel = convertAlertLevel(rule.getAlertLevel());
        alert.setAlertLevel(alertLevel);
        alert.setAlertMessage(String.format("告警规则 '%s' 被触发: %s %s %.2f (阈值: %.2f)", 
                rule.getRuleName(), metricName, rule.getOperator().getDescription(), 
                metricValue, rule.getThresholdValue()));
        alert.setAlertStatus(AlertRecord.AlertStatus.ACTIVE);
        alert.setFirstAlertTime(LocalDateTime.now());
        return alert;
    }
    
    /**
     * 转换告警级别
     */
    private AlertRecord.AlertLevel convertAlertLevel(MonitorRule.AlertLevel ruleAlertLevel) {
        switch (ruleAlertLevel) {
            case INFO:
                return AlertRecord.AlertLevel.INFO;
            case WARNING:
                return AlertRecord.AlertLevel.WARNING;
            case ERROR:
                return AlertRecord.AlertLevel.ERROR;
            case CRITICAL:
                return AlertRecord.AlertLevel.CRITICAL;
            default:
                return AlertRecord.AlertLevel.INFO;
        }
    }
}