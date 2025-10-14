package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 监控配置实体类
 * 用于配置和管理性能监控的各种设置
 */
@Entity
@Table(name = "monitor_configs")
public class MonitorConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 配置名称
     */
    @NotBlank(message = "配置名称不能为空")
    @Size(max = 100, message = "配置名称长度不能超过100字符")
    @Column(name = "config_name", nullable = false, length = 100)
    private String configName;
    
    /**
     * 配置描述
     */
    @Size(max = 500, message = "配置描述长度不能超过500字符")
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 监控类型
     */
    @NotNull(message = "监控类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "monitor_type", nullable = false)
    private MonitorType monitorType;
    
    /**
     * 采集间隔（秒）
     */
    @Min(value = 1, message = "采集间隔必须大于0秒")
    @Max(value = 3600, message = "采集间隔不能超过3600秒")
    @Column(name = "collection_interval", nullable = false)
    private Integer collectionInterval = 30;
    
    /**
     * 是否启用
     */
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;
    
    /**
     * 监控目标（JSON格式存储）
     */
    @Lob
    @Column(name = "targets")
    private String targets;
    
    /**
     * 阈值配置（JSON格式存储）
     */
    @Lob
    @Column(name = "thresholds")
    private String thresholds;
    
    /**
     * 告警规则配置（JSON格式存储）
     */
    @Lob
    @Column(name = "alert_rules")
    private String alertRules;
    
    /**
     * 数据保留天数
     */
    @Min(value = 1, message = "数据保留天数必须大于0")
    @Max(value = 365, message = "数据保留天数不能超过365天")
    @Column(name = "retention_days")
    private Integer retentionDays = 30;
    
    /**
     * 创建者
     */
    @Size(max = 50, message = "创建者长度不能超过50字符")
    @Column(name = "created_by", length = 50)
    private String createdBy;
    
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
     * 监控类型枚举
     */
    public enum MonitorType {
        SYSTEM_RESOURCE("系统资源监控"),
        APPLICATION_PERFORMANCE("应用性能监控"),
        BUSINESS_METRIC("业务指标监控"),
        NETWORK_MONITORING("网络监控"),
        DATABASE_MONITORING("数据库监控"),
        CUSTOM("自定义监控");
        
        private final String description;
        
        MonitorType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 关联的监控规则
     */
    @OneToMany(mappedBy = "monitorConfig", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MonitorRule> monitorRules;
    
    // 构造函数
    public MonitorConfig() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public MonitorConfig(String configName, MonitorType monitorType) {
        this();
        this.configName = configName;
        this.monitorType = monitorType;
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
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getConfigName() {
        return configName;
    }
    
    public void setConfigName(String configName) {
        this.configName = configName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public MonitorType getMonitorType() {
        return monitorType;
    }
    
    public void setMonitorType(MonitorType monitorType) {
        this.monitorType = monitorType;
    }
    
    public Integer getCollectionInterval() {
        return collectionInterval;
    }
    
    public void setCollectionInterval(Integer collectionInterval) {
        this.collectionInterval = collectionInterval;
    }
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
    
    public String getTargets() {
        return targets;
    }
    
    public void setTargets(String targets) {
        this.targets = targets;
    }
    
    public String getThresholds() {
        return thresholds;
    }
    
    public void setThresholds(String thresholds) {
        this.thresholds = thresholds;
    }
    
    public String getAlertRules() {
        return alertRules;
    }
    
    public void setAlertRules(String alertRules) {
        this.alertRules = alertRules;
    }
    
    public Integer getRetentionDays() {
        return retentionDays;
    }
    
    public void setRetentionDays(Integer retentionDays) {
        this.retentionDays = retentionDays;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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
    
    public List<MonitorRule> getMonitorRules() {
        return monitorRules;
    }
    
    public void setMonitorRules(List<MonitorRule> monitorRules) {
        this.monitorRules = monitorRules;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MonitorConfig that = (MonitorConfig) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(configName, that.configName) &&
               monitorType == that.monitorType;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, configName, monitorType);
    }
    
    @Override
    public String toString() {
        return "MonitorConfig{" +
                "id=" + id +
                ", configName='" + configName + '\'' +
                ", description='" + description + '\'' +
                ", monitorType=" + monitorType +
                ", collectionInterval=" + collectionInterval +
                ", enabled=" + enabled +
                ", retentionDays=" + retentionDays +
                ", createdBy='" + createdBy + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}