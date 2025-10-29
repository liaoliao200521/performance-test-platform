package com.performance.dto;

import com.performance.model.ApprovalStep;

import java.time.LocalDateTime;

/**
 * 审批节点DTO类，用于API传输
 */
public class ApprovalStepDTO {
    
    private Long id;
    private String stepName;
    private Integer stepOrder;
    private String approver;
    private String approverRole;
    private String approvalComment;
    private ApprovalStep.StepStatus status;
    private LocalDateTime approvalTime;
    private Long approvalProcessId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public ApprovalStepDTO() {}
    
    public ApprovalStepDTO(ApprovalStep approvalStep) {
        this.id = approvalStep.getId();
        this.stepName = approvalStep.getStepName();
        this.stepOrder = approvalStep.getStepOrder();
        this.approver = approvalStep.getApprover();
        this.approverRole = approvalStep.getApproverRole();
        this.approvalComment = approvalStep.getApprovalComment();
        this.status = approvalStep.getStatus();
        this.approvalTime = approvalStep.getApprovalTime();
        if (approvalStep.getApprovalProcess() != null) {
            this.approvalProcessId = approvalStep.getApprovalProcess().getId();
        }
        this.createdAt = approvalStep.getCreatedAt();
        this.updatedAt = approvalStep.getUpdatedAt();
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
    
    public ApprovalStep.StepStatus getStatus() {
        return status;
    }
    
    public void setStatus(ApprovalStep.StepStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getApprovalTime() {
        return approvalTime;
    }
    
    public void setApprovalTime(LocalDateTime approvalTime) {
        this.approvalTime = approvalTime;
    }
    
    public Long getApprovalProcessId() {
        return approvalProcessId;
    }
    
    public void setApprovalProcessId(Long approvalProcessId) {
        this.approvalProcessId = approvalProcessId;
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
}