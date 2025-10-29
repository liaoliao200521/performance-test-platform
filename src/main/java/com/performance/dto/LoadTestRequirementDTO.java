package com.performance.dto;

import com.performance.model.LoadTestRequirement;

import java.time.LocalDateTime;

/**
 * 压测需求DTO类，用于API传输
 */
public class LoadTestRequirementDTO {
    
    private Long id;
    private String name;
    private Long projectId;
    private String requirementCode;
    private String description;
    private String requester;
    private String department;
    private LocalDateTime expectedStartTime;
    private LocalDateTime expectedEndTime;
    private Integer priority;
    private LoadTestRequirement.RequirementStatus status;
    private LoadTestRequirement.RequirementType type;
    private String targetSystem;
    private String testObjectives;
    private String acceptanceCriteria;
    private String technicalRequirements;
    private String environmentRequirements;
    private String dataRequirements;
    private String riskAssessment;
    private String assignee;
    private String reviewer;
    private LocalDateTime reviewedAt;
    private String reviewComments;
    private LocalDateTime approvedAt;
    private String approver;
    private String approvalComments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public LoadTestRequirementDTO() {}
    
    public LoadTestRequirementDTO(LoadTestRequirement requirement) {
        this.id = requirement.getId();
        this.name = requirement.getName();
        if (requirement.getProject() != null) {
            this.projectId = requirement.getProject().getId();
        }
        this.requirementCode = requirement.getRequirementCode();
        this.description = requirement.getDescription();
        this.requester = requirement.getRequester();
        this.department = requirement.getDepartment();
        this.expectedStartTime = requirement.getExpectedStartTime();
        this.expectedEndTime = requirement.getExpectedEndTime();
        this.priority = requirement.getPriority();
        this.status = requirement.getStatus();
        this.type = requirement.getType();
        this.targetSystem = requirement.getTargetSystem();
        this.testObjectives = requirement.getTestObjectives();
        this.acceptanceCriteria = requirement.getAcceptanceCriteria();
        this.technicalRequirements = requirement.getTechnicalRequirements();
        this.environmentRequirements = requirement.getEnvironmentRequirements();
        this.dataRequirements = requirement.getDataRequirements();
        this.riskAssessment = requirement.getRiskAssessment();
        this.assignee = requirement.getAssignee();
        this.reviewer = requirement.getReviewer();
        this.reviewedAt = requirement.getReviewedAt();
        this.reviewComments = requirement.getReviewComments();
        this.approvedAt = requirement.getApprovedAt();
        this.approver = requirement.getApprover();
        this.approvalComments = requirement.getApprovalComments();
        this.createdAt = requirement.getCreatedAt();
        this.updatedAt = requirement.getUpdatedAt();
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
    
    public Long getProjectId() {
        return projectId;
    }
    
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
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
    
    public LoadTestRequirement.RequirementStatus getStatus() {
        return status;
    }
    
    public void setStatus(LoadTestRequirement.RequirementStatus status) {
        this.status = status;
    }
    
    public LoadTestRequirement.RequirementType getType() {
        return type;
    }
    
    public void setType(LoadTestRequirement.RequirementType type) {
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
}