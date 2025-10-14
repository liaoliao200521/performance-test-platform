package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 告警记录实体类
 * 用于记录监控系统产生的告警信息
 */
@Entity
@Table(name = "alert_records", indexes = {
    @Index(name = "idx_execution_id", columnList = "execution_id"),
    @Index(name = "idx_alert_level", columnList = "alert_level"),
    @Index(name = "idx_alert_status", columnList = "alert_status"),
    @Index(name = "idx_created_at", columnList = "created_at"),
    @Index(name = "idx_rule_id", columnList = "rule_id")
})
public class AlertRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 执行ID - 关联到具体的测试执行
     */
    @Size(max = 50, message = "执行ID长度不能超过50字符")
    @Column(name = "execution_id", length = 50)
    private String executionId;
    
    /**
     * 监控规则ID
     */
    @Column(name = "rule_id")
    private Long ruleId;
    
    /**
     * 告警标题
     */
    @NotBlank(message = "告警标题不能为空")
    @Size(max = 200, message = "告警标题长度不能超过200字符")
    @Column(name = "alert_title", nullable = false, length = 200)
    private String alertTitle;
    
    /**
     * 告警消息
     */
    @NotBlank(message = "告警消息不能为空")
    @Lob
    @Column(name = "alert_message", nullable = false)
    private String alertMessage;
    
    /**
     * 告警级别
     */
    @NotNull(message = "告警级别不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "alert_level", nullable = false)
    private AlertLevel alertLevel;
    
    /**
     * 告警状态
     */
    @NotNull(message = "告警状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "alert_status", nullable = false)
    private AlertStatus alertStatus = AlertStatus.ACTIVE;
    
    /**
     * 指标名称
     */
    @Size(max = 100, message = "指标名称长度不能超过100字符")
    @Column(name = "metric_name", length = 100)
    private String metricName;
    
    /**
     * 当前值
     */
    @Column(name = "current_value")
    private Double currentValue;
    
    /**
     * 阈值
     */
    @Column(name = "threshold_value")
    private Double thresholdValue;
    
    /**
     * 节点ID
     */
    @Size(max = 50, message = "节点ID长度不能超过50字符")
    @Column(name = "node_id", length = 50)
    private String nodeId;
    
    /**
     * 告警次数
     */
    @Min(value = 1, message = "告警次数必须大于0")
    @Column(name = "alert_count", nullable = false)
    private Integer alertCount = 1;
    
    /**
     * 首次告警时间
     */
    @Column(name = "first_alert_time", nullable = false)
    private LocalDateTime firstAlertTime;
    
    /**
     * 最后告警时间
     */
    @Column(name = "last_alert_time")
    private LocalDateTime lastAlertTime;
    
    /**
     * 恢复时间
     */
    @Column(name = "recovered_time")
    private LocalDateTime recoveredTime;
    
    /**
     * 确认时间
     */
    @Column(name = "acknowledged_time")
    private LocalDateTime acknowledgedTime;
    
    /**
     * 确认人
     */
    @Size(max = 50, message = "确认人长度不能超过50字符")
    @Column(name = "acknowledged_by", length = 50)
    private String acknowledgedBy;
    
    /**
     * 处理备注
     */
    @Size(max = 1000, message = "处理备注长度不能超过1000字符")
    @Column(name = "resolution_notes", length = 1000)
    private String resolutionNotes;
    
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
     * 告警级别枚举（重用MonitorRule中的定义）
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
    
    /**
     * 告警状态枚举
     */
    public enum AlertStatus {
        ACTIVE("活跃"),
        ACKNOWLEDGED("已确认"),
        RESOLVED("已解决"),
        CLOSED("已关闭"),
        SUPPRESSED("已抑制");
        
        private final String description;
        
        AlertStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public AlertRecord() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.firstAlertTime = LocalDateTime.now();
        this.lastAlertTime = LocalDateTime.now();
    }
    
    public AlertRecord(String alertTitle, String alertMessage, AlertLevel alertLevel) {
        this();
        this.alertTitle = alertTitle;
        this.alertMessage = alertMessage;
        this.alertLevel = alertLevel;
    }
    
    // JPA回调方法
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (firstAlertTime == null) {
            firstAlertTime = LocalDateTime.now();
        }
        if (lastAlertTime == null) {
            lastAlertTime = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 业务方法
    
    /**
     * 确认告警
     */
    public void acknowledge(String acknowledgedBy) {
        this.alertStatus = AlertStatus.ACKNOWLEDGED;
        this.acknowledgedTime = LocalDateTime.now();
        this.acknowledgedBy = acknowledgedBy;
    }
    
    /**
     * 解决告警
     */
    public void resolve(String resolutionNotes) {
        this.alertStatus = AlertStatus.RESOLVED;
        this.recoveredTime = LocalDateTime.now();
        this.resolutionNotes = resolutionNotes;
    }
    
    /**
     * 关闭告警
     */
    public void close() {
        this.alertStatus = AlertStatus.CLOSED;
        if (this.recoveredTime == null) {
            this.recoveredTime = LocalDateTime.now();
        }
    }
    
    /**
     * 增加告警次数
     */
    public void incrementAlertCount() {
        this.alertCount++;
        this.lastAlertTime = LocalDateTime.now();
    }
    
    /**
     * 检查是否是活跃告警
     */
    public boolean isActive() {
        return AlertStatus.ACTIVE.equals(this.alertStatus);
    }
    
    /**
     * 获取告警持续时间（分钟）
     */
    public long getDurationMinutes() {
        LocalDateTime endTime = recoveredTime != null ? recoveredTime : LocalDateTime.now();
        return java.time.Duration.between(firstAlertTime, endTime).toMinutes();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getExecutionId() {
        return executionId;
    }
    
    public void setExecutionId(String executionId) {
        this.executionId = executionId;
    }
    
    public Long getRuleId() {
        return ruleId;
    }
    
    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
    }
    
    public String getAlertTitle() {
        return alertTitle;
    }
    
    public void setAlertTitle(String alertTitle) {
        this.alertTitle = alertTitle;
    }
    
    public String getAlertMessage() {
        return alertMessage;
    }
    
    public void setAlertMessage(String alertMessage) {
        this.alertMessage = alertMessage;
    }
    
    public AlertLevel getAlertLevel() {
        return alertLevel;
    }
    
    public void setAlertLevel(AlertLevel alertLevel) {
        this.alertLevel = alertLevel;
    }
    
    public AlertStatus getAlertStatus() {
        return alertStatus;
    }
    
    public void setAlertStatus(AlertStatus alertStatus) {
        this.alertStatus = alertStatus;
    }
    
    public String getMetricName() {
        return metricName;
    }
    
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    public Double getCurrentValue() {
        return currentValue;
    }
    
    public void setCurrentValue(Double currentValue) {
        this.currentValue = currentValue;
    }
    
    public Double getThresholdValue() {
        return thresholdValue;
    }
    
    public void setThresholdValue(Double thresholdValue) {
        this.thresholdValue = thresholdValue;
    }
    
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public Integer getAlertCount() {
        return alertCount;
    }
    
    public void setAlertCount(Integer alertCount) {
        this.alertCount = alertCount;
    }
    
    public LocalDateTime getFirstAlertTime() {
        return firstAlertTime;
    }
    
    public void setFirstAlertTime(LocalDateTime firstAlertTime) {
        this.firstAlertTime = firstAlertTime;
    }
    
    public LocalDateTime getLastAlertTime() {
        return lastAlertTime;
    }
    
    public void setLastAlertTime(LocalDateTime lastAlertTime) {
        this.lastAlertTime = lastAlertTime;
    }
    
    public LocalDateTime getRecoveredTime() {
        return recoveredTime;
    }
    
    public void setRecoveredTime(LocalDateTime recoveredTime) {
        this.recoveredTime = recoveredTime;
    }
    
    public LocalDateTime getAcknowledgedTime() {
        return acknowledgedTime;
    }
    
    public void setAcknowledgedTime(LocalDateTime acknowledgedTime) {
        this.acknowledgedTime = acknowledgedTime;
    }
    
    public String getAcknowledgedBy() {
        return acknowledgedBy;
    }
    
    public void setAcknowledgedBy(String acknowledgedBy) {
        this.acknowledgedBy = acknowledgedBy;
    }
    
    public String getResolutionNotes() {
        return resolutionNotes;
    }
    
    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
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
        AlertRecord that = (AlertRecord) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(alertTitle, that.alertTitle) &&
               Objects.equals(firstAlertTime, that.firstAlertTime);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, alertTitle, firstAlertTime);
    }
    
    @Override
    public String toString() {
        return "AlertRecord{" +
                "id=" + id +
                ", alertTitle='" + alertTitle + '\'' +
                ", alertLevel=" + alertLevel +
                ", alertStatus=" + alertStatus +
                ", metricName='" + metricName + '\'' +
                ", currentValue=" + currentValue +
                ", alertCount=" + alertCount +
                ", firstAlertTime=" + firstAlertTime +
                '}';
    }
}