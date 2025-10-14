package com.performance.service.impl;

import com.performance.model.MonitorRule;
import com.performance.repository.MonitorRuleRepository;
import com.performance.service.MonitorRuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 监控规则服务实现类
 */
@Service
@Transactional
public class MonitorRuleServiceImpl implements MonitorRuleService {
    
    private static final Logger logger = LoggerFactory.getLogger(MonitorRuleServiceImpl.class);
    
    @Autowired
    public MonitorRuleRepository monitorRuleRepository;
    
    @Override
    public MonitorRule createMonitorRule(MonitorRule monitorRule) {
        logger.info("Creating monitor rule: {}", monitorRule.getRuleName());
        validateRule(monitorRule);
        return monitorRuleRepository.save(monitorRule);
    }
    
    @Override
    public MonitorRule updateMonitorRule(Long id, MonitorRule monitorRule) {
        logger.info("Updating monitor rule: {}", id);
        
        Optional<MonitorRule> existingRule = monitorRuleRepository.findById(id);
        if (!existingRule.isPresent()) {
            throw new RuntimeException("Monitor rule not found: " + id);
        }
        
        MonitorRule ruleToUpdate = existingRule.get();
        ruleToUpdate.setRuleName(monitorRule.getRuleName());
        ruleToUpdate.setDescription(monitorRule.getDescription());
        ruleToUpdate.setRuleType(monitorRule.getRuleType());
        ruleToUpdate.setMetricName(monitorRule.getMetricName());
        ruleToUpdate.setOperator(monitorRule.getOperator());
        ruleToUpdate.setThresholdValue(monitorRule.getThresholdValue());
        ruleToUpdate.setAlertLevel(monitorRule.getAlertLevel());
        ruleToUpdate.setEnabled(monitorRule.getEnabled());
        ruleToUpdate.setDurationSeconds(monitorRule.getDurationSeconds());
        ruleToUpdate.setSilenceMinutes(monitorRule.getSilenceMinutes());
        ruleToUpdate.setAlertMessage(monitorRule.getAlertMessage());
        ruleToUpdate.setUpdatedAt(LocalDateTime.now());
        
        validateRule(ruleToUpdate);
        return monitorRuleRepository.save(ruleToUpdate);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<MonitorRule> findById(Long id) {
        return monitorRuleRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<MonitorRule> findByRuleName(String ruleName) {
        return monitorRuleRepository.findByRuleName(ruleName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MonitorRule> findAll(Pageable pageable) {
        return monitorRuleRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<MonitorRule> findByMonitorConfigId(Long monitorConfigId) {
        return monitorRuleRepository.findByMonitorConfigId(monitorConfigId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<MonitorRule> findByRuleType(MonitorRule.RuleType ruleType) {
        return monitorRuleRepository.findByRuleType(ruleType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<MonitorRule> findByEnabled(Boolean enabled) {
        return monitorRuleRepository.findByEnabled(enabled);
    }
    
    @Override
    public void updateRuleStatus(Long id, Boolean enabled) {
        logger.info("Updating monitor rule status: {} to {}", id, enabled);
        monitorRuleRepository.updateEnabledStatus(id, enabled, LocalDateTime.now());
    }
    
    @Override
    public void deleteById(Long id) {
        logger.info("Deleting monitor rule: {}", id);
        monitorRuleRepository.deleteById(id);
    }
    
    @Override
    public ValidationResult validateRule(MonitorRule rule) {
        ValidationResult result = new ValidationResult();
        
        // 验证规则名称
        if (!StringUtils.hasText(rule.getRuleName())) {
            result.addError("规则名称不能为空");
        }
        
        // 验证指标名称
        if (!StringUtils.hasText(rule.getMetricName())) {
            result.addError("监控指标名称不能为空");
        }
        
        // 验证阈值
        if (rule.getThresholdValue() == null) {
            result.addError("阈值不能为空");
        }
        
        // 验证操作符
        if (rule.getOperator() == null) {
            result.addError("比较操作符不能为空");
        }
        
        // 验证告警级别
        if (rule.getAlertLevel() == null) {
            result.addError("告警级别不能为空");
        }
        
        return result;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<MonitorRule> findHighPriorityRules() {
        return monitorRuleRepository.findHighPriorityRules();
    }
    
    @Override
    public void updateThresholdValue(Long id, Double thresholdValue) {
        logger.info("Updating threshold value for rule: {} to {}", id, thresholdValue);
        monitorRuleRepository.updateThresholdValue(id, thresholdValue, LocalDateTime.now());
    }
    
    @Override
    public void updateAlertLevel(Long id, MonitorRule.AlertLevel alertLevel) {
        logger.info("Updating alert level for rule: {} to {}", id, alertLevel);
        monitorRuleRepository.updateAlertLevel(id, alertLevel, LocalDateTime.now());
    }
    
    @Override
    public void deleteByMonitorConfigId(Long monitorConfigId) {
        logger.info("Deleting monitor rules by config ID: {}", monitorConfigId);
        monitorRuleRepository.deleteByMonitorConfigId(monitorConfigId);
    }
    
    @Override
    public void cleanupExpiredRules(LocalDateTime cutoffTime) {
        logger.info("Cleaning up monitor rules before: {}", cutoffTime);
        monitorRuleRepository.deleteByCreatedAtBefore(cutoffTime);
    }
}