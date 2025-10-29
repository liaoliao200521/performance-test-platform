package com.performance.dto;

import com.performance.model.ApprovalProcess;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批流程DTO类，用于API传输
 */
public class ApprovalProcessDTO {
    
    private Long id;
    private String processName;
    private ApprovalProcess.ApprovalType approvalType;
    private Long testPlanId;
    private Integer currentStep;
    private Integer totalSteps;
    private ApprovalProcess.ProcessStatus status;
    private String applicant;
    private LocalDateTime applicationTime;
    private LocalDateTime completionTime;
    private String approvalComment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ApprovalStepDTO> approvalSteps;
    
    // Constructors
    public ApprovalProcessDTO() {}
    
    public ApprovalProcessDTO(ApprovalProcess approvalProcess) {
        this.id = approvalProcess.getId();
        this.processName = approvalProcess.getProcessName();
        this.approvalType = approvalProcess.getApprovalType();
        this.testPlanId = approvalProcess.getTestPlanId();
        this.currentStep = approvalProcess.getCurrentStep();
        this.totalSteps = approvalProcess.getTotalSteps();
        this.status = approvalProcess.getStatus();
        this.applicant = approvalProcess.getApplicant();
        this.applicationTime = approvalProcess.getApplicationTime();
        this.completionTime = approvalProcess.getCompletionTime();
        this.approvalComment = approvalProcess.getApprovalComment();
        this.createdAt = approvalProcess.getCreatedAt();
        this.updatedAt = approvalProcess.getUpdatedAt();
        // 注意：这里不直接转换ApprovalStep实体列表，因为可能会导致循环引用
        // 如果需要转换，应该在服务层手动处理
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
    
    public ApprovalProcess.ApprovalType getApprovalType() {
        return approvalType;
    }
    
    public void setApprovalType(ApprovalProcess.ApprovalType approvalType) {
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
    
    public ApprovalProcess.ProcessStatus getStatus() {
        return status;
    }
    
    public void setStatus(ApprovalProcess.ProcessStatus status) {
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
    
    public List<ApprovalStepDTO> getApprovalSteps() {
        return approvalSteps;
    }
    
    public void setApprovalSteps(List<ApprovalStepDTO> approvalSteps) {
        this.approvalSteps = approvalSteps;
    }
}