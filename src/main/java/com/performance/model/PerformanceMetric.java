package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 性能监控指标实体类
 * 用于存储性能测试过程中的各种监控指标数据
 */
@Entity
@Table(name = "performance_metrics", indexes = {
    @Index(name = "idx_execution_id", columnList = "execution_id"),
    @Index(name = "idx_metric_type", columnList = "metric_type"),
    @Index(name = "idx_timestamp", columnList = "timestamp"),
    @Index(name = "idx_execution_metric", columnList = "execution_id,metric_type")
})
public class PerformanceMetric {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 执行ID - 关联到具体的测试执行
     */
    @NotBlank(message = "执行ID不能为空")
    @Size(max = 50, message = "执行ID长度不能超过50字符")
    @Column(name = "execution_id", nullable = false, length = 50)
    private String executionId;
    
    /**
     * 指标类型
     */
    @NotNull(message = "指标类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "metric_type", nullable = false)
    private MetricType metricType;
    
    /**
     * 指标名称
     */
    @NotBlank(message = "指标名称不能为空")
    @Size(max = 100, message = "指标名称长度不能超过100字符")
    @Column(name = "metric_name", nullable = false, length = 100)
    private String metricName;
    
    /**
     * 指标值
     */
    @NotNull(message = "指标值不能为空")
    @Column(name = "metric_value", nullable = false)
    private Double metricValue;
    
    /**
     * 指标单位
     */
    @Size(max = 20, message = "指标单位长度不能超过20字符")
    @Column(name = "metric_unit", length = 20)
    private String metricUnit;
    
    /**
     * 采集时间戳
     */
    @NotNull(message = "采集时间不能为空")
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    /**
     * 标签信息 - 用于分类和过滤，JSON格式存储
     */
    @Lob
    @Column(name = "tags")
    private String tags;
    
    /**
     * 节点ID - 用于标识采集数据的节点
     */
    @Size(max = 50, message = "节点ID长度不能超过50字符")
    @Column(name = "node_id", length = 50)
    private String nodeId;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 指标类型枚举
     */
    public enum MetricType {
        RESPONSE_TIME("响应时间"),
        THROUGHPUT("吞吐量"),
        ERROR_RATE("错误率"),
        CPU_USAGE("CPU使用率"),
        MEMORY_USAGE("内存使用率"),
        DISK_IO("磁盘IO"),
        NETWORK_IO("网络IO"),
        CONNECTION_COUNT("连接数"),
        QUEUE_SIZE("队列大小"),
        CUSTOM("自定义指标");
        
        private final String description;
        
        MetricType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public PerformanceMetric() {
        this.createdAt = LocalDateTime.now();
        this.timestamp = LocalDateTime.now();
    }
    
    public PerformanceMetric(String executionId, MetricType metricType, String metricName, Double metricValue) {
        this();
        this.executionId = executionId;
        this.metricType = metricType;
        this.metricName = metricName;
        this.metricValue = metricValue;
    }
    
    // JPA回调方法
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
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
    
    public MetricType getMetricType() {
        return metricType;
    }
    
    public void setMetricType(MetricType metricType) {
        this.metricType = metricType;
    }
    
    public String getMetricName() {
        return metricName;
    }
    
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    public Double getMetricValue() {
        return metricValue;
    }
    
    public void setMetricValue(Double metricValue) {
        this.metricValue = metricValue;
    }
    
    public String getMetricUnit() {
        return metricUnit;
    }
    
    public void setMetricUnit(String metricUnit) {
        this.metricUnit = metricUnit;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getTags() {
        return tags;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PerformanceMetric that = (PerformanceMetric) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(executionId, that.executionId) &&
               metricType == that.metricType &&
               Objects.equals(metricName, that.metricName) &&
               Objects.equals(timestamp, that.timestamp);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, executionId, metricType, metricName, timestamp);
    }
    
    @Override
    public String toString() {
        return "PerformanceMetric{" +
                "id=" + id +
                ", executionId='" + executionId + '\'' +
                ", metricType=" + metricType +
                ", metricName='" + metricName + '\'' +
                ", metricValue=" + metricValue +
                ", metricUnit='" + metricUnit + '\'' +
                ", timestamp=" + timestamp +
                ", nodeId='" + nodeId + '\'' +
                '}';
    }
}