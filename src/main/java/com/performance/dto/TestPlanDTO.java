package com.performance.dto;

import com.performance.model.NotificationMethod;
import com.performance.model.TestPlan;

import java.time.LocalDateTime;

/**
 * 测试计划DTO类，用于API传输
 */
public class TestPlanDTO {
    
    private Long id;
    private String name;
    private String description;
    private Long projectId;
    private String testPurpose;
    private Integer machineCount;
    private String machineModel;
    private String executor;
    private String serviceIds;
    private Long scenarioId;
    private Long scenarioConfigId;
    private Long requirementId;
    private String department;
    private String participants;
    private String notificationContent;
    private String monitorUrl;
    private LocalDateTime plannedStartTime;
    private LocalDateTime plannedEndTime;
    private NotificationMethod notificationMethod;
    private TestPlan.TestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public TestPlanDTO() {}
    
    public TestPlanDTO(TestPlan testPlan) {
        this.id = testPlan.getId();
        this.name = testPlan.getName();
        this.description = testPlan.getDescription();
        if (testPlan.getProject() != null) {
            this.projectId = testPlan.getProject().getId();
        }
        this.testPurpose = testPlan.getTestPurpose();
        this.machineCount = testPlan.getMachineCount();
        this.machineModel = testPlan.getMachineModel();
        this.executor = testPlan.getExecutor();
        this.serviceIds = testPlan.getServiceIds();
        if (testPlan.getScenario() != null) {
            this.scenarioId = testPlan.getScenario().getId();
        }
        if (testPlan.getScenarioConfig() != null) {
            this.scenarioConfigId = testPlan.getScenarioConfig().getId();
        }
        if (testPlan.getRequirement() != null) {
            this.requirementId = testPlan.getRequirement().getId();
        }
        this.department = testPlan.getDepartment();
        this.participants = testPlan.getParticipants();
        this.notificationContent = testPlan.getNotificationContent();
        this.monitorUrl = testPlan.getMonitorUrl();
        this.plannedStartTime = testPlan.getPlannedStartTime();
        this.plannedEndTime = testPlan.getPlannedEndTime();
        this.notificationMethod = testPlan.getNotificationMethod();
        this.status = testPlan.getStatus();
        this.createdAt = testPlan.getCreatedAt();
        this.updatedAt = testPlan.getUpdatedAt();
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Long getProjectId() {
        return projectId;
    }
    
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
    
    public String getTestPurpose() {
        return testPurpose;
    }
    
    public void setTestPurpose(String testPurpose) {
        this.testPurpose = testPurpose;
    }
    
    public Integer getMachineCount() {
        return machineCount;
    }
    
    public void setMachineCount(Integer machineCount) {
        this.machineCount = machineCount;
    }
    
    public String getMachineModel() {
        return machineModel;
    }
    
    public void setMachineModel(String machineModel) {
        this.machineModel = machineModel;
    }
    
    public String getExecutor() {
        return executor;
    }
    
    public void setExecutor(String executor) {
        this.executor = executor;
    }
    
    public String getServiceIds() {
        return serviceIds;
    }
    
    public void setServiceIds(String serviceIds) {
        this.serviceIds = serviceIds;
    }
    
    public Long getScenarioId() {
        return scenarioId;
    }
    
    public void setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
    }
    
    public Long getScenarioConfigId() {
        return scenarioConfigId;
    }
    
    public void setScenarioConfigId(Long scenarioConfigId) {
        this.scenarioConfigId = scenarioConfigId;
    }
    
    public Long getRequirementId() {
        return requirementId;
    }
    
    public void setRequirementId(Long requirementId) {
        this.requirementId = requirementId;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getParticipants() {
        return participants;
    }
    
    public void setParticipants(String participants) {
        this.participants = participants;
    }
    
    public String getNotificationContent() {
        return notificationContent;
    }
    
    public void setNotificationContent(String notificationContent) {
        this.notificationContent = notificationContent;
    }
    
    public String getMonitorUrl() {
        return monitorUrl;
    }
    
    public void setMonitorUrl(String monitorUrl) {
        this.monitorUrl = monitorUrl;
    }
    
    public LocalDateTime getPlannedStartTime() {
        return plannedStartTime;
    }
    
    public void setPlannedStartTime(LocalDateTime plannedStartTime) {
        this.plannedStartTime = plannedStartTime;
    }
    
    public LocalDateTime getPlannedEndTime() {
        return plannedEndTime;
    }
    
    public void setPlannedEndTime(LocalDateTime plannedEndTime) {
        this.plannedEndTime = plannedEndTime;
    }
    
    public NotificationMethod getNotificationMethod() {
        return notificationMethod;
    }
    
    public void setNotificationMethod(NotificationMethod notificationMethod) {
        this.notificationMethod = notificationMethod;
    }
    
    public TestPlan.TestStatus getStatus() {
        return status;
    }
    
    public void setStatus(TestPlan.TestStatus status) {
        this.status = status;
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