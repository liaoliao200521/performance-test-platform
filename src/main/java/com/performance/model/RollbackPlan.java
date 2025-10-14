package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 回滚方案模型类
 * 用于管理测试计划的回滚策略
 */
@Entity
@Table(name = "rollback_plans")
public class RollbackPlan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 回滚方案名称
     */
    @NotBlank(message = "回滚方案名称不能为空")
    @Size(max = 200, message = "回滚方案名称长度不能超过200字符")
    @Column(name = "plan_name", nullable = false, length = 200)
    private String planName;
    
    /**
     * 回滚方案描述
     */
    @Size(max = 1000, message = "回滚方案描述长度不能超过1000字符")
    @Column(name = "description", length = 1000)
    private String description;
    
    /**
     *  触发条件
     */
    @Size(max = 500, message = "触发条件长度不能超过500字符")
    @Column(name = "trigger_conditions", length = 500)
    private String triggerConditions;
    
    /**
     * 回滚步骤（JSON格式存储）
     */
    @Lob
    @Column(name = "rollback_steps")
    private String rollbackSteps;
    
    /**
     * 责任人
     */
    @NotBlank(message = "责任人不能为空")
    @Size(max = 100, message = "责任人长度不能超过100字符")
    @Column(name = "responsible_person", nullable = false, length = 100)
    private String responsiblePerson;
    
    /**
     * 预计回滚时间（分钟）
     */
    @Min(value = 1, message = "预计回滚时间最小为1分钟")
    @Column(name = "estimated_rollback_time")
    private Integer estimatedRollbackTime;
    
    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PlanStatus status = PlanStatus.DRAFT;
    
    /**
     * 关联的测试计划
     */
    @OneToOne(fetch = FetchType.LAZY)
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
     * 计划状态枚举
     */
    public enum PlanStatus {
        DRAFT("草稿"),
        APPROVED("已审批"),
        ACTIVE("生效中"),
        ARCHIVED("已归档");
        
        private final String description;
        
        PlanStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public RollbackPlan() {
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
    
    public String getPlanName() {
        return planName;
    }
    
    public void setPlanName(String planName) {
        this.planName = planName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getTriggerConditions() {
        return triggerConditions;
    }
    
    public void setTriggerConditions(String triggerConditions) {
        this.triggerConditions = triggerConditions;
    }
    
    public String getRollbackSteps() {
        return rollbackSteps;
    }
    
    public void setRollbackSteps(String rollbackSteps) {
        this.rollbackSteps = rollbackSteps;
    }
    
    public String getResponsiblePerson() {
        return responsiblePerson;
    }
    
    public void setResponsiblePerson(String responsiblePerson) {
        this.responsiblePerson = responsiblePerson;
    }
    
    public Integer getEstimatedRollbackTime() {
        return estimatedRollbackTime;
    }
    
    public void setEstimatedRollbackTime(Integer estimatedRollbackTime) {
        this.estimatedRollbackTime = estimatedRollbackTime;
    }
    
    public PlanStatus getStatus() {
        return status;
    }
    
    public void setStatus(PlanStatus status) {
        this.status = status;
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
        RollbackPlan that = (RollbackPlan) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(planName, that.planName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, planName);
    }
    
    @Override
    public String toString() {
        return "RollbackPlan{" +
                "id=" + id +
                ", planName='" + planName + '\'' +
                ", status=" + status +
                ", responsiblePerson='" + responsiblePerson + '\'' +
                '}';
    }
}