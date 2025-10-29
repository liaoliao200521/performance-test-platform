package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 审批流程模型类
 * 用于管理测试计划的审批流程
 */
@Entity
@Table(name = "approval_processes")
public class ApprovalProcess {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 审批流程名称
     */
    @NotBlank(message = "审批流程名称不能为空")
    @Size(max = 200, message = "审批流程名称长度不能超过200字符")
    @Column(name = "process_name", nullable = false, length = 200)
    private String processName;
    
    /**
     * 审批类型
     */
    @NotNull(message = "审批类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "approval_type", nullable = false, length = 50)
    private ApprovalType approvalType;
    
    /**
     * 关联的测试计划ID
     */
    @Column(name = "test_plan_id")
    private Long testPlanId;
    
    /**
     * 当前审批节点
     */
    @Column(name = "current_step")
    private Integer currentStep = 1;
    
    /**
     * 总审批步骤数
     */
    @Min(value = 1, message = "审批步骤数最小为1")
    @Column(name = "total_steps")
    private Integer totalSteps;
    
    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProcessStatus status = ProcessStatus.PENDING;
    
    /**
     * 申请人
     */
    @NotBlank(message = "申请人不能为空")
    @Size(max = 100, message = "申请人长度不能超过100字符")
    @Column(name = "applicant", nullable = false, length = 100)
    private String applicant;
    
    /**
     * 申请时间
     */
    @Column(name = "application_time", nullable = false)
    private LocalDateTime applicationTime;
    
    /**
     * 完成时间
     */
    @Column(name = "completion_time", nullable = true)
    private LocalDateTime completionTime;
    
    /**
     * 审批意见
     */
    @Size(max = 1000, message = "审批意见长度不能超过1000字符")
    @Column(name = "approval_comment", length = 1000)
    private String approvalComment;
    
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
     * 审批节点列表
     */
    @OneToMany(mappedBy = "approvalProcess", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ApprovalStep> approvalSteps;
    
    /**
     * 审批类型枚举
     */
    public enum ApprovalType {
        TEST_PLAN("测试计划审批"),
        RISK_ASSESSMENT("风险评估审批"),
        ROLLBACK_PLAN("回滚方案审批");
        
        private final String description;
        
        ApprovalType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 流程状态枚举
     */
    public enum ProcessStatus {
        PENDING("待审批"),
        APPROVING("审批中"),
        APPROVED("已通过"),
        REJECTED("已拒绝"),
        CANCELLED("已取消");
        
        private final String description;
        
        ProcessStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public ApprovalProcess() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.applicationTime = LocalDateTime.now();
    }
    
    // JPA回调方法
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
        if (applicationTime == null) {
            applicationTime = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 业务方法
    
    /**
     * 检查是否所有步骤都已完成
     */
    public boolean isCompleted() {
        return status == ProcessStatus.APPROVED || status == ProcessStatus.REJECTED;
    }
    
    /**
     * 获取当前审批节点
     */
    public ApprovalStep getCurrentApprovalStep() {
        if (approvalSteps != null && currentStep <= approvalSteps.size()) {
            return approvalSteps.get(currentStep - 1);
        }
        return null;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getProcessName() {
        return processName;
    }
    
    public void setProcessName(String processName) {
        this.processName = processName;
    }
    
    public ApprovalType getApprovalType() {
        return approvalType;
    }
    
    public void setApprovalType(ApprovalType approvalType) {
        this.approvalType = approvalType;
    }
    
    public Long getTestPlanId() {
        return testPlanId;
    }
    
    public void setTestPlanId(Long testPlanId) {
        this.testPlanId = testPlanId;
    }
    
    public Integer getCurrentStep() {
        return currentStep;
    }
    
    public void setCurrentStep(Integer currentStep) {
        this.currentStep = currentStep;
    }
    
    public Integer getTotalSteps() {
        return totalSteps;
    }
    
    public void setTotalSteps(Integer totalSteps) {
        this.totalSteps = totalSteps;
    }
    
    public ProcessStatus getStatus() {
        return status;
    }
    
    public void setStatus(ProcessStatus status) {
        this.status = status;
    }
    
    public String getApplicant() {
        return applicant;
    }
    
    public void setApplicant(String applicant) {
        this.applicant = applicant;
    }
    
    public LocalDateTime getApplicationTime() {
        return applicationTime;
    }
    
    public void setApplicationTime(LocalDateTime applicationTime) {
        this.applicationTime = applicationTime;
    }
    
    public LocalDateTime getCompletionTime() {
        return completionTime;
    }
    
    public void setCompletionTime(LocalDateTime completionTime) {
        this.completionTime = completionTime;
    }
    
    public String getApprovalComment() {
        return approvalComment;
    }
    
    public void setApprovalComment(String approvalComment) {
        this.approvalComment = approvalComment;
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
    
    public List<ApprovalStep> getApprovalSteps() {
        return approvalSteps;
    }
    
    public void setApprovalSteps(List<ApprovalStep> approvalSteps) {
        this.approvalSteps = approvalSteps;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ApprovalProcess that = (ApprovalProcess) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(processName, that.processName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, processName);
    }
    
    @Override
    public String toString() {
        return "ApprovalProcess{" +
                "id=" + id +
                ", processName='" + processName + '\'' +
                ", approvalType=" + approvalType +
                ", status=" + status +
                ", applicant='" + applicant + '\'' +
                '}';
    }
}