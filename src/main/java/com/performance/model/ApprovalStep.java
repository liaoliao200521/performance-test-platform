package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 审批节点模型类
 * 用于管理审批流程中的具体审批节点
 */
@Entity
@Table(name = "approval_steps")
public class ApprovalStep {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 节点名称
     */
    @NotBlank(message = "节点名称不能为空")
    @Size(max = 100, message = "节点名称长度不能超过100字符")
    @Column(name = "step_name", nullable = false, length = 100)
    private String stepName;
    
    /**
     * 审批顺序
     */
    @Min(value = 1, message = "审批顺序最小为1")
    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;
    
    /**
     * 审批人
     */
    @NotBlank(message = "审批人不能为空")
    @Size(max = 100, message = "审批人长度不能超过100字符")
    @Column(name = "approver", nullable = false, length = 100)
    private String approver;
    
    /**
     * 审批角色
     */
    @Size(max = 50, message = "审批角色长度不能超过50字符")
    @Column(name = "approver_role", length = 50)
    private String approverRole;
    
    /**
     * 审批意见
     */
    @Size(max = 1000, message = "审批意见长度不能超过1000字符")
    @Column(name = "approval_comment", length = 1000)
    private String approvalComment;
    
    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StepStatus status = StepStatus.PENDING;
    
    /**
     * 审批时间
     */
    @Column(name = "approval_time", nullable = true)
    private LocalDateTime approvalTime;
    
    /**
     * 关联的审批流程
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approval_process_id", nullable = false)
    private ApprovalProcess approvalProcess;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = true)
    private LocalDateTime updatedAt;
    
    /**
     * 节点状态枚举
     */
    public enum StepStatus {
        PENDING("待审批"),
        APPROVED("已通过"),
        REJECTED("已拒绝");
        
        private final String description;
        
        StepStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public ApprovalStep() {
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
    
    public String getStepName() {
        return stepName;
    }
    
    public void setStepName(String stepName) {
        this.stepName = stepName;
    }
    
    public Integer getStepOrder() {
        return stepOrder;
    }
    
    public void setStepOrder(Integer stepOrder) {
        this.stepOrder = stepOrder;
    }
    
    public String getApprover() {
        return approver;
    }
    
    public void setApprover(String approver) {
        this.approver = approver;
    }
    
    public String getApproverRole() {
        return approverRole;
    }
    
    public void setApproverRole(String approverRole) {
        this.approverRole = approverRole;
    }
    
    public String getApprovalComment() {
        return approvalComment;
    }
    
    public void setApprovalComment(String approvalComment) {
        this.approvalComment = approvalComment;
    }
    
    public StepStatus getStatus() {
        return status;
    }
    
    public void setStatus(StepStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getApprovalTime() {
        return approvalTime;
    }
    
    public void setApprovalTime(LocalDateTime approvalTime) {
        this.approvalTime = approvalTime;
    }
    
    public ApprovalProcess getApprovalProcess() {
        return approvalProcess;
    }
    
    public void setApprovalProcess(ApprovalProcess approvalProcess) {
        this.approvalProcess = approvalProcess;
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
        ApprovalStep that = (ApprovalStep) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(stepName, that.stepName) &&
               Objects.equals(stepOrder, that.stepOrder);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, stepName, stepOrder);
    }
    
    @Override
    public String toString() {
        return "ApprovalStep{" +
                "id=" + id +
                ", stepName='" + stepName + '\'' +
                ", stepOrder=" + stepOrder +
                ", approver='" + approver + '\'' +
                ", status=" + status +
                '}';
    }
}