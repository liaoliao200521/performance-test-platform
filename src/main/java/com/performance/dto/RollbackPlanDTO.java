package com.performance.dto;

import com.performance.model.RollbackPlan;

import java.time.LocalDateTime;

/**
 * 回滚方案DTO类，用于API传输
 */
public class RollbackPlanDTO {
    
    private Long id;
    private String planName;
    private String description;
    private String triggerConditions;
    private String rollbackSteps;
    private String responsiblePerson;
    private Integer estimatedRollbackTime;
    private RollbackPlan.PlanStatus status;
    private Long testPlanId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public RollbackPlanDTO() {}
    
    public RollbackPlanDTO(RollbackPlan rollbackPlan) {
        this.id = rollbackPlan.getId();
        this.planName = rollbackPlan.getPlanName();
        this.description = rollbackPlan.getDescription();
        this.triggerConditions = rollbackPlan.getTriggerConditions();
        this.rollbackSteps = rollbackPlan.getRollbackSteps();
        this.responsiblePerson = rollbackPlan.getResponsiblePerson();
        this.estimatedRollbackTime = rollbackPlan.getEstimatedRollbackTime();
        this.status = rollbackPlan.getStatus();
        if (rollbackPlan.getTestPlan() != null) {
            this.testPlanId = rollbackPlan.getTestPlan().getId();
        }
        this.createdAt = rollbackPlan.getCreatedAt();
        this.updatedAt = rollbackPlan.getUpdatedAt();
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
    
    public RollbackPlan.PlanStatus getStatus() {
        return status;
    }
    
    public void setStatus(RollbackPlan.PlanStatus status) {
        this.status = status;
    }
    
    public Long getTestPlanId() {
        return testPlanId;
    }
    
    public void setTestPlanId(Long testPlanId) {
        this.testPlanId = testPlanId;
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