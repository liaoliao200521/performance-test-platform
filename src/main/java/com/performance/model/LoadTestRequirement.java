package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// 定义验证组接口
interface OnCreate {}

/**
 * 压测需求模型类
 * 用于管理压测需求的创建、审核、执行等全生命周期
 */
@Entity
@Table(name = "load_test_requirements")
public class LoadTestRequirement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "需求名称不能为空")
    @Column(nullable = false, length = 200)
    private String name;
    
    @NotNull(message = "所属项目不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Project project;
    
    // 添加projectId字段，用于存储项目ID
    @Column(name = "project_id", insertable = false, updatable = false)
    private Long projectId;
    
    @NotBlank(message = "需求编号不能为空")
    @Column(nullable = false, unique = true, length = 50)
    private String requirementCode;
    
    @Column(length = 2000)
    private String description;
    
    @NotBlank(message = "需求提出人不能为空")
    @Column(nullable = false, length = 100)
    private String requester;
    
    @Column(length = 100)
    private String department;
    
    @NotNull(message = "期望开始时间不能为空")
    @Column(name = "expected_start_time", nullable = false)
    private LocalDateTime expectedStartTime;
    
    @NotNull(message = "期望完成时间不能为空")
    @Column(name = "expected_end_time", nullable = false)
    private LocalDateTime expectedEndTime;
    
    @NotNull(message = "优先级不能为空")
    @Min(value = 1, message = "优先级最小为1")
    @Max(value = 5, message = "优先级最大为5")
    @Column(nullable = false)
    private Integer priority = 3;
    
    @NotNull(message = "需求状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequirementStatus status = RequirementStatus.DRAFT;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private RequirementType type = RequirementType.PERFORMANCE_TEST;
    
    @Column(length = 200)
    private String targetSystem;
    
    @Column(columnDefinition = "TEXT")
    private String testObjectives;
    
    @Column(columnDefinition = "TEXT")
    private String acceptanceCriteria;
    
    @Column(columnDefinition = "TEXT")
    private String technicalRequirements;
    
    @Column(columnDefinition = "TEXT")
    private String environmentRequirements;
    
    @Column(columnDefinition = "TEXT")
    private String dataRequirements;
    
    @Column(columnDefinition = "TEXT")
    private String riskAssessment;
    
    @Column(length = 100)
    private String assignee;
    
    @Column(length = 100)
    private String reviewer;
    
    @Column(name = "reviewed_at", nullable = true)
    private LocalDateTime reviewedAt;
    
    @Column(columnDefinition = "TEXT")
    private String reviewComments;
    
    @Column(name = "approved_at", nullable = true)
    private LocalDateTime approvedAt;
    
    @Column(length = 100)
    private String approver;
    
    @Column(columnDefinition = "TEXT")
    private String approvalComments;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = true)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "requirement", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<LoadTestTask> tasks;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 需求状态枚举
    public enum RequirementStatus {
        DRAFT("草稿"),
        SUBMITTED("已提交"), 
        UNDER_REVIEW("审核中"),
        APPROVED("已批准"),
        REJECTED("已拒绝"),
        IN_PROGRESS("执行中"),
        COMPLETED("已完成"),
        CANCELLED("已取消");
        
        private final String description;
        
        RequirementStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 需求类型枚举
    public enum RequirementType {
        PERFORMANCE_TEST("性能测试"),
        LOAD_TEST("负载测试"),
        STRESS_TEST("压力测试"),
        STABILITY_TEST("稳定性测试"),
        CAPACITY_TEST("容量测试");
        
        private final String description;
        
        RequirementType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getRequirementCode() {
        return requirementCode;
    }
    
    public void setRequirementCode(String requirementCode) {
        this.requirementCode = requirementCode;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Project getProject() {
        return project;
    }
    
    public void setProject(Project project) {
        this.project = project;
    }
    
    public String getRequester() {
        return requester;
    }
    
    public void setRequester(String requester) {
        this.requester = requester;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public LocalDateTime getExpectedStartTime() {
        return expectedStartTime;
    }
    
    public void setExpectedStartTime(LocalDateTime expectedStartTime) {
        this.expectedStartTime = expectedStartTime;
    }
    
    public LocalDateTime getExpectedEndTime() {
        return expectedEndTime;
    }
    
    public void setExpectedEndTime(LocalDateTime expectedEndTime) {
        this.expectedEndTime = expectedEndTime;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public RequirementStatus getStatus() {
        return status;
    }
    
    public void setStatus(RequirementStatus status) {
        this.status = status;
    }
    
    public RequirementType getType() {
        return type;
    }
    
    public void setType(RequirementType type) {
        this.type = type;
    }
    
    public String getTargetSystem() {
        return targetSystem;
    }
    
    public void setTargetSystem(String targetSystem) {
        this.targetSystem = targetSystem;
    }
    
    public String getTestObjectives() {
        return testObjectives;
    }
    
    public void setTestObjectives(String testObjectives) {
        this.testObjectives = testObjectives;
    }
    
    public String getAcceptanceCriteria() {
        return acceptanceCriteria;
    }
    
    public void setAcceptanceCriteria(String acceptanceCriteria) {
        this.acceptanceCriteria = acceptanceCriteria;
    }
    
    public String getTechnicalRequirements() {
        return technicalRequirements;
    }
    
    public void setTechnicalRequirements(String technicalRequirements) {
        this.technicalRequirements = technicalRequirements;
    }
    
    public String getEnvironmentRequirements() {
        return environmentRequirements;
    }
    
    public void setEnvironmentRequirements(String environmentRequirements) {
        this.environmentRequirements = environmentRequirements;
    }
    
    public String getDataRequirements() {
        return dataRequirements;
    }
    
    public void setDataRequirements(String dataRequirements) {
        this.dataRequirements = dataRequirements;
    }
    
    public String getRiskAssessment() {
        return riskAssessment;
    }
    
    public void setRiskAssessment(String riskAssessment) {
        this.riskAssessment = riskAssessment;
    }
    
    public String getAssignee() {
        return assignee;
    }
    
    public void setAssignee(String assignee) {
        this.assignee = assignee;
    }
    
    public String getReviewer() {
        return reviewer;
    }
    
    public void setReviewer(String reviewer) {
        this.reviewer = reviewer;
    }
    
    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }
    
    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
    
    public String getReviewComments() {
        return reviewComments;
    }
    
    public void setReviewComments(String reviewComments) {
        this.reviewComments = reviewComments;
    }
    
    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }
    
    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }
    
    public String getApprover() {
        return approver;
    }
    
    public void setApprover(String approver) {
        this.approver = approver;
    }
    
    public String getApprovalComments() {
        return approvalComments;
    }
    
    public void setApprovalComments(String approvalComments) {
        this.approvalComments = approvalComments;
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
    
    public Long getProjectId() {
        return projectId;
    }
    
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
    
    public List<LoadTestTask> getTasks() {
        return tasks;
    }
    
    public void setTasks(List<LoadTestTask> tasks) {
        this.tasks = tasks;
    }
}