package com.performance.dto;

import com.performance.model.RiskAssessment;

import java.time.LocalDateTime;

/**
 * 风险评估DTO类，用于API传输
 */
public class RiskAssessmentDTO {
    
    private Long id;
    private String riskName;
    private String description;
    private RiskAssessment.RiskLevel riskLevel;
    private Double probability;
    private Integer impactLevel;
    private Double riskValue;
    private Long testPlanId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public RiskAssessmentDTO() {}
    
    public RiskAssessmentDTO(RiskAssessment riskAssessment) {
        this.id = riskAssessment.getId();
        this.riskName = riskAssessment.getRiskName();
        this.description = riskAssessment.getDescription();
        this.riskLevel = riskAssessment.getRiskLevel();
        this.probability = riskAssessment.getProbability();
        this.impactLevel = riskAssessment.getImpactLevel();
        this.riskValue = riskAssessment.getRiskValue();
        if (riskAssessment.getTestPlan() != null) {
            this.testPlanId = riskAssessment.getTestPlan().getId();
        }
        this.createdAt = riskAssessment.getCreatedAt();
        this.updatedAt = riskAssessment.getUpdatedAt();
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
    
    public RiskAssessment.RiskLevel getRiskLevel() {
        return riskLevel;
    }
    
    public void setRiskLevel(RiskAssessment.RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }
    
    public Double getProbability() {
        return probability;
    }
    
    public void setProbability(Double probability) {
        this.probability = probability;
    }
    
    public Integer getImpactLevel() {
        return impactLevel;
    }
    
    public void setImpactLevel(Integer impactLevel) {
        this.impactLevel = impactLevel;
    }
    
    public Double getRiskValue() {
        return riskValue;
    }
    
    public void setRiskValue(Double riskValue) {
        this.riskValue = riskValue;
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