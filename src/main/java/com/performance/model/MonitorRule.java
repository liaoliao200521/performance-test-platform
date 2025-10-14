package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 监控规则实体类
 * 用于定义具体的监控规则和告警条件
 */
@Entity
@Table(name = "monitor_rules", indexes = {
    @Index(name = "idx_monitor_config_id", columnList = "monitor_config_id"),
    @Index(name = "idx_rule_type", columnList = "rule_type"),
    @Index(name = "idx_enabled", columnList = "enabled")
})
public class MonitorRule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 规则名称
     */
    @NotBlank(message = "规则名称不能为空")
    @Size(max = 100, message = "规则名称长度不能超过100字符")
    @Column(name = "rule_name", nullable = false, length = 100)
    private String ruleName;
    
    /**
     * 规则描述
     */
    @Size(max = 500, message = "规则描述长度不能超过500字符")
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 规则类型
     */
    @NotNull(message = "规则类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false)
    private RuleType ruleType;
    
    /**
     * 监控指标名称
     */
    @NotBlank(message = "监控指标名称不能为空")
    @Size(max = 100, message = "监控指标名称长度不能超过100字符")
    @Column(name = "metric_name", nullable = false, length = 100)
    private String metricName;
    
    /**
     * 比较操作符
     */
    @NotNull(message = "比较操作符不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "operator", nullable = false)
    private ComparisonOperator operator;
    
    /**
     * 阈值
     */
    @NotNull(message = "阈值不能为空")
    @Column(name = "threshold_value", nullable = false)
    private Double thresholdValue;
    
    /**
     * 持续时间（秒）- 达到阈值后持续多久触发告警
     */
    @Min(value = 0, message = "持续时间不能为负数")
    @Column(name = "duration_seconds")
    private Integer durationSeconds = 60;
    
    /**
     * 告警级别
     */
    @NotNull(message = "告警级别不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "alert_level", nullable = false)
    private AlertLevel alertLevel;
    
    /**
     * 告警消息模板
     */
    @Size(max = 1000, message = "告警消息模板长度不能超过1000字符")
    @Column(name = "alert_message", length = 1000)
    private String alertMessage;
    
    /**
     * 是否启用
     */
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;
    
    /**
     * 静默时间（分钟）- 告警后多久内不再重复告警
     */
    @Min(value = 0, message = "静默时间不能为负数")
    @Column(name = "silence_minutes")
    private Integer silenceMinutes = 30;
    
    /**
     * 关联的监控配置
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "monitor_config_id", nullable = false)
    private MonitorConfig monitorConfig;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * 规则类型枚举
     */
    public enum RuleType {
        THRESHOLD("阈值监控"),
        TREND("趋势监控"),
        ANOMALY("异常检测"),
        BASELINE("基线对比"),
        COMPOSITE("复合规则");
        
        private final String description;
        
        RuleType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 比较操作符枚举
     */
    public enum ComparisonOperator {
        GREATER_THAN(">", "大于"),
        GREATER_THAN_OR_EQUAL(">=", "大于等于"),
        LESS_THAN("<", "小于"),
        LESS_THAN_OR_EQUAL("<=", "小于等于"),
        EQUAL("=", "等于"),
        NOT_EQUAL("!=", "不等于");
        
        private final String symbol;
        private final String description;
        
        ComparisonOperator(String symbol, String description) {
            this.symbol = symbol;
            this.description = description;
        }
        
        public String getSymbol() {
            return symbol;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 告警级别枚举
     */
    public enum AlertLevel {
        INFO("信息", 1),
        WARNING("警告", 2),
        ERROR("错误", 3),
        CRITICAL("严重", 4);
        
        private final String description;
        private final int priority;
        
        AlertLevel(String description, int priority) {
            this.description = description;
            this.priority = priority;
        }
        
        public String getDescription() {
            return description;
        }
        
        public int getPriority() {
            return priority;
        }
    }
    
    // 构造函数
    public MonitorRule() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public MonitorRule(String ruleName, String metricName, ComparisonOperator operator, 
                      Double thresholdValue, AlertLevel alertLevel) {
        this();
        this.ruleName = ruleName;
        this.metricName = metricName;
        this.operator = operator;
        this.thresholdValue = thresholdValue;
        this.alertLevel = alertLevel;
        this.ruleType = RuleType.THRESHOLD;
    }
    
    // JPA回调方法
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 业务方法
    
    /**
     * 检查指标值是否触发规则
     */
    public boolean evaluate(Double metricValue) {
        if (metricValue == null || thresholdValue == null) {
            return false;
        }
        
        switch (operator) {
            case GREATER_THAN:
                return metricValue > thresholdValue;
            case GREATER_THAN_OR_EQUAL:
                return metricValue >= thresholdValue;
            case LESS_THAN:
                return metricValue < thresholdValue;
            case LESS_THAN_OR_EQUAL:
                return metricValue <= thresholdValue;
            case EQUAL:
                return metricValue.equals(thresholdValue);
            case NOT_EQUAL:
                return !metricValue.equals(thresholdValue);
            default:
                return false;
        }
    }
    
    /**
     * 生成告警消息
     */
    public String generateAlertMessage(Double currentValue) {
        if (alertMessage != null && !alertMessage.trim().isEmpty()) {
            return alertMessage
                    .replace("${metricName}", metricName)
                    .replace("${currentValue}", String.valueOf(currentValue))
                    .replace("${thresholdValue}", String.valueOf(thresholdValue))
                    .replace("${operator}", operator.getDescription());
        }
        
        return String.format("监控指标 [%s] 当前值 %.2f %s 阈值 %.2f", 
                metricName, currentValue, operator.getDescription(), thresholdValue);
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getRuleName() {
        return ruleName;
    }
    
    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public RuleType getRuleType() {
        return ruleType;
    }
    
    public void setRuleType(RuleType ruleType) {
        this.ruleType = ruleType;
    }
    
    public String getMetricName() {
        return metricName;
    }
    
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    public ComparisonOperator getOperator() {
        return operator;
    }
    
    public void setOperator(ComparisonOperator operator) {
        this.operator = operator;
    }
    
    public Double getThresholdValue() {
        return thresholdValue;
    }
    
    public void setThresholdValue(Double thresholdValue) {
        this.thresholdValue = thresholdValue;
    }
    
    public Integer getDurationSeconds() {
        return durationSeconds;
    }
    
    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
    
    public AlertLevel getAlertLevel() {
        return alertLevel;
    }
    
    public void setAlertLevel(AlertLevel alertLevel) {
        this.alertLevel = alertLevel;
    }
    
    public String getAlertMessage() {
        return alertMessage;
    }
    
    public void setAlertMessage(String alertMessage) {
        this.alertMessage = alertMessage;
    }
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
    
    public Integer getSilenceMinutes() {
        return silenceMinutes;
    }
    
    public void setSilenceMinutes(Integer silenceMinutes) {
        this.silenceMinutes = silenceMinutes;
    }
    
    public MonitorConfig getMonitorConfig() {
        return monitorConfig;
    }
    
    public void setMonitorConfig(MonitorConfig monitorConfig) {
        this.monitorConfig = monitorConfig;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MonitorRule that = (MonitorRule) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(ruleName, that.ruleName) &&
               Objects.equals(metricName, that.metricName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, ruleName, metricName);
    }
    
    @Override
    public String toString() {
        return "MonitorRule{" +
                "id=" + id +
                ", ruleName='" + ruleName + '\'' +
                ", ruleType=" + ruleType +
                ", metricName='" + metricName + '\'' +
                ", operator=" + operator +
                ", thresholdValue=" + thresholdValue +
                ", alertLevel=" + alertLevel +
                ", enabled=" + enabled +
                '}';
    }
}