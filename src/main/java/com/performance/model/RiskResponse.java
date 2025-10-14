package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 风险应对方案模型类
 * 用于管理测试计划的风险应对策略
 */
@Entity
@Table(name = "risk_responses")
public class RiskResponse {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 应对方案名称
     */
    @NotBlank(message = "应对方案名称不能为空")
    @Size(max = 200, message = "应对方案名称长度不能超过200字符")
    @Column(name = "response_name", nullable = false, length = 200)
    private String responseName;
    
    /**
     * 应对方案描述
     */
    @Size(max = 1000, message = "应对方案描述长度不能超过1000字符")
    @Column(name = "description", length = 1000)
    private String description;
    
    /**
     * 应对策略类型
     */
    @NotNull(message = "应对策略类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "response_type", nullable = false, length = 20)
    private ResponseType responseType;
    
    /**
     * 责任人
     */
    @NotBlank(message = "责任人不能为空")
    @Size(max = 100, message = "责任人长度不能超过100字符")
    @Column(name = "responsible_person", nullable = false, length = 100)
    private String responsiblePerson;
    
    /**
     * 操作步骤（JSON格式存储）
     */
    @Lob
    @Column(name = "action_steps")
    private String actionSteps;
    
    /**
     * 预计完成时间
     */
    @Column(name = "estimated_completion_time")
    private LocalDateTime estimatedCompletionTime;
    
    /**
     * 实际完成时间
     */
    @Column(name = "actual_completion_time")
    private LocalDateTime actualCompletionTime;
    
    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ResponseStatus status = ResponseStatus.PENDING;
    
    /**
     * 关联的风险评估
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "risk_assessment_id", nullable = false)
    private RiskAssessment riskAssessment;
    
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
     * 应对策略类型枚举
     */
    public enum ResponseType {
        AVOID("规避"),
        MITIGATE("减轻"),
        TRANSFER("转移"),
        ACCEPT("接受");
        
        private final String description;
        
        ResponseType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 应对状态枚举
     */
    public enum ResponseStatus {
        PENDING("待处理"),
        IN_PROGRESS("处理中"),
        COMPLETED("已完成"),
        CANCELLED("已取消");
        
        private final String description;
        
        ResponseStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public RiskResponse() {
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
    
    public String getResponseName() {
        return responseName;
    }
    
    public void setResponseName(String responseName) {
        this.responseName = responseName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public ResponseType getResponseType() {
        return responseType;
    }
    
    public void setResponseType(ResponseType responseType) {
        this.responseType = responseType;
    }
    
    public String getResponsiblePerson() {
        return responsiblePerson;
    }
    
    public void setResponsiblePerson(String responsiblePerson) {
        this.responsiblePerson = responsiblePerson;
    }
    
    public String getActionSteps() {
        return actionSteps;
    }
    
    public void setActionSteps(String actionSteps) {
        this.actionSteps = actionSteps;
    }
    
    public LocalDateTime getEstimatedCompletionTime() {
        return estimatedCompletionTime;
    }
    
    public void setEstimatedCompletionTime(LocalDateTime estimatedCompletionTime) {
        this.estimatedCompletionTime = estimatedCompletionTime;
    }
    
    public LocalDateTime getActualCompletionTime() {
        return actualCompletionTime;
    }
    
    public void setActualCompletionTime(LocalDateTime actualCompletionTime) {
        this.actualCompletionTime = actualCompletionTime;
    }
    
    public ResponseStatus getStatus() {
        return status;
    }
    
    public void setStatus(ResponseStatus status) {
        this.status = status;
    }
    
    public RiskAssessment getRiskAssessment() {
        return riskAssessment;
    }
    
    public void setRiskAssessment(RiskAssessment riskAssessment) {
        this.riskAssessment = riskAssessment;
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
        RiskResponse that = (RiskResponse) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(responseName, that.responseName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, responseName);
    }
    
    @Override
    public String toString() {
        return "RiskResponse{" +
                "id=" + id +
                ", responseName='" + responseName + '\'' +
                ", responseType=" + responseType +
                ", responsiblePerson='" + responsiblePerson + '\'' +
                ", status=" + status +
                '}';
    }
}