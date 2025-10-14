package com.performance.service;

import com.performance.model.MonitorRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 监控规则服务接口
 */
public interface MonitorRuleService {
    
    /**
     * 创建监控规则
     */
    MonitorRule createMonitorRule(MonitorRule monitorRule);
    
    /**
     * 更新监控规则
     */
    MonitorRule updateMonitorRule(Long id, MonitorRule monitorRule);
    
    /**
     * 根据ID查找监控规则
     */
    Optional<MonitorRule> findById(Long id);
    
    /**
     * 根据规则名称查找
     */
    Optional<MonitorRule> findByRuleName(String ruleName);
    
    /**
     * 分页查询所有规则
     */
    Page<MonitorRule> findAll(Pageable pageable);
    
    /**
     * 根据监控配置ID查找规则
     */
    List<MonitorRule> findByMonitorConfigId(Long monitorConfigId);
    
    /**
     * 根据规则类型查找规则
     */
    List<MonitorRule> findByRuleType(MonitorRule.RuleType ruleType);
    
    /**
     * 查找已启用的规则
     */
    List<MonitorRule> findByEnabled(Boolean enabled);
    
    /**
     * 启用/禁用规则
     */
    void updateRuleStatus(Long id, Boolean enabled);
    
    /**
     * 删除规则
     */
    void deleteById(Long id);
    
    /**
     * 验证规则
     */
    ValidationResult validateRule(MonitorRule rule);
    
    /**
     * 查找高优先级规则
     */
    List<MonitorRule> findHighPriorityRules();
    
    /**
     * 更新阈值
     */
    void updateThresholdValue(Long id, Double thresholdValue);
    
    /**
     * 更新告警级别
     */
    void updateAlertLevel(Long id, MonitorRule.AlertLevel alertLevel);
    
    /**
     * 根据监控配置ID删除规则
     */
    void deleteByMonitorConfigId(Long monitorConfigId);
    
    /**
     * 数据清理
     */
    void cleanupExpiredRules(LocalDateTime cutoffTime);
    
    /**
     * 验证结果类
     */
    class ValidationResult {
        private boolean valid = true;
        private List<String> errors = new java.util.ArrayList<>();
        private List<String> warnings = new java.util.ArrayList<>();
        
        public boolean isValid() { return valid && errors.isEmpty(); }
        public void setValid(boolean valid) { this.valid = valid; }
        
        public List<String> getErrors() { return errors; }
        public void addError(String error) { this.errors.add(error); this.valid = false; }
        
        public List<String> getWarnings() { return warnings; }
        public void addWarning(String warning) { this.warnings.add(warning); }
        
        public String getErrorMessage() {
            if (errors.isEmpty()) {
                return null;
            }
            return String.join("; ", errors);
        }
    }
}