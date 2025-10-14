package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 风险评估模型类
 * 用于管理测试计划的风险评估信息
 */
@Entity
@Table(name = "risk_assessments")
public class RiskAssessment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 风险名称
     */
    @NotBlank(message = "风险名称不能为空")
    @Size(max = 200, message = "风险名称长度不能超过200字符")
    @Column(name = "risk_name", nullable = false, length = 200)
    private String riskName;
    
    /**
     * 风险描述
     */
    @Size(max = 1000, message = "风险描述长度不能超过1000字符")
    @Column(name = "description", length = 1000)
    private String description;
    
    /**
     * 风险等级
     */
    @NotNull(message = "风险等级不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 20)
    private RiskLevel riskLevel;
    
    /**
     * 发生概率
     */
    @DecimalMin(value = "0.0", message = "发生概率不能小于0")
    @DecimalMax(value = "1.0", message = "发生概率不能大于1")
    @Column(name = "probability", columnDefinition = "DECIMAL(3,2) DEFAULT 0.5")
    private Double probability = 0.5;
    
    /**
     * 影响程度
     */
    @Min(value = 1, message = "影响程度最小为1")
    @Max(value = 5, message = "影响程度最大为5")
    @Column(name = "impact_level", nullable = false)
    private Integer impactLevel = 3;
    
    /**
     * 风险值 = 概率 * 影响程度
     */
    @Column(name = "risk_value", columnDefinition = "DECIMAL(4,2)")
    private Double riskValue;
    
    /**
     * 关联的测试计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_plan_id", nullable = false)
    private TestPlan testPlan;
    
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
     * 风险等级枚举
     */
    public enum RiskLevel {
        LOW("低风险"),
        MEDIUM("中风险"),
        HIGH("高风险"),
        CRITICAL("严重风险");
        
        private final String description;
        
        RiskLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public RiskAssessment() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // JPA回调方法
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
        calculateRiskValue();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateRiskValue();
    }
    
    /**
     * 计算风险值
     */
    private void calculateRiskValue() {
        if (probability != null && impactLevel != null) {
            riskValue = probability * impactLevel;
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getRiskName() {
        return riskName;
    }
    
    public void setRiskName(String riskName) {
        this.riskName = riskName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public RiskLevel getRiskLevel() {
        return riskLevel;
    }
    
    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }
    
    public Double getProbability() {
        return probability;
    }
    
    public void setProbability(Double probability) {
        this.probability = probability;
        calculateRiskValue();
    }
    
    public Integer getImpactLevel() {
        return impactLevel;
    }
    
    public void setImpactLevel(Integer impactLevel) {
        this.impactLevel = impactLevel;
        calculateRiskValue();
    }
    
    public Double getRiskValue() {
        return riskValue;
    }
    
    public void setRiskValue(Double riskValue) {
        this.riskValue = riskValue;
    }
    
    public TestPlan getTestPlan() {
        return testPlan;
    }
    
    public void setTestPlan(TestPlan testPlan) {
        this.testPlan = testPlan;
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
        RiskAssessment that = (RiskAssessment) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(riskName, that.riskName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, riskName);
    }
    
    @Override
    public String toString() {
        return "RiskAssessment{" +
                "id=" + id +
                ", riskName='" + riskName + '\'' +
                ", riskLevel=" + riskLevel +
                ", probability=" + probability +
                ", impactLevel=" + impactLevel +
                ", riskValue=" + riskValue +
                '}';
    }
}