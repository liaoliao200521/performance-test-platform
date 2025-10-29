package com.performance.dto;

import com.performance.model.ScenarioConfig;

import java.time.LocalDateTime;

/**
 * 场景配置DTO类，用于API传输
 */
public class ScenarioConfigDTO {
    
    private Long id;
    private String name;
    private String configCode;
    private String description;
    private Long projectId;
    private String projectName; // 添加项目名称字段
    private Long scenarioId;
    private String scenarioName; // 添加测试场景名称字段
    private String creator;
    private String maintainer;
    private ScenarioConfig.ConfigStatus status;
    private ScenarioConfig.ScenarioType type;
    private String category;
    private String tags;
    private Integer priority;
    private Boolean isTemplate;
    private Integer concurrentUsers;
    private Integer durationMinutes;
    private Integer rampUpMinutes;
    private Integer steadyStateMinutes;
    private Integer rampDownMinutes;
    private Integer targetThroughput;
    private Integer maxResponseTime;
    private Double targetSuccessRate;
    private Double maxErrorRate;
    private Integer loadGeneratorCount;
    private String loadGeneratorType;
    private String resourceRequirements;
    private String targetEnvironment;
    private String baseUrl;
    private String environmentVariables;
    private String networkConfig;
    private String testDataConfig;
    private Boolean dataIsolation;
    private Boolean dataCleanup;
    private Boolean enableMonitoring;
    private String monitoringConfig;
    private String alertRules;
    private String customParams;
    private String advancedSettings;
    private Long testScriptId; // 关联的测试脚本ID
    private ScenarioConfig.TestScriptType testScriptType = ScenarioConfig.TestScriptType.NONE; // 测试脚本类型
    private Integer executionCount;
    private LocalDateTime lastExecutionTime;
    private String lastExecutionResult;
    private String validationStatus;
    private String validationMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public ScenarioConfigDTO() {}
    
    public ScenarioConfigDTO(ScenarioConfig scenarioConfig) {
        this.id = scenarioConfig.getId();
        this.name = scenarioConfig.getName();
        this.configCode = scenarioConfig.getConfigCode();
        this.description = scenarioConfig.getDescription();
        this.projectId = scenarioConfig.getProjectId();
        // 添加项目名称
        if (scenarioConfig.getProject() != null) {
            this.projectName = scenarioConfig.getProject().getName();
        }
        this.scenarioId = scenarioConfig.getScenarioId();
        // 添加测试场景名称
        if (scenarioConfig.getScenario() != null) {
            this.scenarioName = scenarioConfig.getScenario().getName();
        }
        this.creator = scenarioConfig.getCreator();
        this.maintainer = scenarioConfig.getMaintainer();
        this.status = scenarioConfig.getStatus();
        this.type = scenarioConfig.getType();
        this.category = scenarioConfig.getCategory();
        this.tags = scenarioConfig.getTags();
        this.priority = scenarioConfig.getPriority();
        this.isTemplate = scenarioConfig.getIsTemplate();
        this.concurrentUsers = scenarioConfig.getConcurrentUsers();
        this.durationMinutes = scenarioConfig.getDurationMinutes();
        this.rampUpMinutes = scenarioConfig.getRampUpMinutes();
        this.steadyStateMinutes = scenarioConfig.getSteadyStateMinutes();
        this.rampDownMinutes = scenarioConfig.getRampDownMinutes();
        this.targetThroughput = scenarioConfig.getTargetThroughput();
        this.maxResponseTime = scenarioConfig.getMaxResponseTime();
        this.targetSuccessRate = scenarioConfig.getTargetSuccessRate();
        this.maxErrorRate = scenarioConfig.getMaxErrorRate();
        this.loadGeneratorCount = scenarioConfig.getLoadGeneratorCount();
        this.loadGeneratorType = scenarioConfig.getLoadGeneratorType();
        this.resourceRequirements = scenarioConfig.getResourceRequirements();
        this.targetEnvironment = scenarioConfig.getTargetEnvironment();
        this.baseUrl = scenarioConfig.getBaseUrl();
        this.environmentVariables = scenarioConfig.getEnvironmentVariables();
        this.networkConfig = scenarioConfig.getNetworkConfig();
        this.testDataConfig = scenarioConfig.getTestDataConfig();
        this.dataIsolation = scenarioConfig.getDataIsolation();
        this.dataCleanup = scenarioConfig.getDataCleanup();
        this.enableMonitoring = scenarioConfig.getEnableMonitoring();
        this.monitoringConfig = scenarioConfig.getMonitoringConfig();
        this.alertRules = scenarioConfig.getAlertRules();
        this.customParams = scenarioConfig.getCustomParams();
        this.advancedSettings = scenarioConfig.getAdvancedSettings();
        this.testScriptId = scenarioConfig.getTestScriptId(); // 设置测试脚本ID
        this.testScriptType = scenarioConfig.getTestScriptType(); // 设置测试脚本类型
        this.executionCount = scenarioConfig.getExecutionCount();
        this.lastExecutionTime = scenarioConfig.getLastExecutionTime();
        this.lastExecutionResult = scenarioConfig.getLastExecutionResult();
        this.validationStatus = scenarioConfig.getValidationStatus();
        this.validationMessage = scenarioConfig.getValidationMessage();
        this.createdAt = scenarioConfig.getCreatedAt();
        this.updatedAt = scenarioConfig.getUpdatedAt();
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
    
    public String getConfigCode() {
        return configCode;
    }
    
    public void setConfigCode(String configCode) {
        this.configCode = configCode;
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
    
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
    
    public Long getScenarioId() {
        return scenarioId;
    }
    
    public void setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
    }
    
    public String getScenarioName() {
        return scenarioName;
    }
    
    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }
    
    public String getCreator() {
        return creator;
    }
    
    public void setCreator(String creator) {
        this.creator = creator;
    }
    
    public String getMaintainer() {
        return maintainer;
    }
    
    public void setMaintainer(String maintainer) {
        this.maintainer = maintainer;
    }
    
    public ScenarioConfig.ConfigStatus getStatus() {
        return status;
    }
    
    public void setStatus(ScenarioConfig.ConfigStatus status) {
        this.status = status;
    }
    
    public ScenarioConfig.ScenarioType getType() {
        return type;
    }
    
    public void setType(ScenarioConfig.ScenarioType type) {
        this.type = type;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getTags() {
        return tags;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public Boolean getIsTemplate() {
        return isTemplate;
    }
    
    public void setIsTemplate(Boolean isTemplate) {
        this.isTemplate = isTemplate;
    }
    
    public Integer getConcurrentUsers() {
        return concurrentUsers;
    }
    
    public void setConcurrentUsers(Integer concurrentUsers) {
        this.concurrentUsers = concurrentUsers;
    }
    
    public Integer getDurationMinutes() {
        return durationMinutes;
    }
    
    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    
    public Integer getRampUpMinutes() {
        return rampUpMinutes;
    }
    
    public void setRampUpMinutes(Integer rampUpMinutes) {
        this.rampUpMinutes = rampUpMinutes;
    }
    
    public Integer getSteadyStateMinutes() {
        return steadyStateMinutes;
    }
    
    public void setSteadyStateMinutes(Integer steadyStateMinutes) {
        this.steadyStateMinutes = steadyStateMinutes;
    }
    
    public Integer getRampDownMinutes() {
        return rampDownMinutes;
    }
    
    public void setRampDownMinutes(Integer rampDownMinutes) {
        this.rampDownMinutes = rampDownMinutes;
    }
    
    public Integer getTargetThroughput() {
        return targetThroughput;
    }
    
    public void setTargetThroughput(Integer targetThroughput) {
        this.targetThroughput = targetThroughput;
    }
    
    public Integer getMaxResponseTime() {
        return maxResponseTime;
    }
    
    public void setMaxResponseTime(Integer maxResponseTime) {
        this.maxResponseTime = maxResponseTime;
    }
    
    public Double getTargetSuccessRate() {
        return targetSuccessRate;
    }
    
    public void setTargetSuccessRate(Double targetSuccessRate) {
        this.targetSuccessRate = targetSuccessRate;
    }
    
    public Double getMaxErrorRate() {
        return maxErrorRate;
    }
    
    public void setMaxErrorRate(Double maxErrorRate) {
        this.maxErrorRate = maxErrorRate;
    }
    
    public Integer getLoadGeneratorCount() {
        return loadGeneratorCount;
    }
    
    public void setLoadGeneratorCount(Integer loadGeneratorCount) {
        this.loadGeneratorCount = loadGeneratorCount;
    }
    
    public String getLoadGeneratorType() {
        return loadGeneratorType;
    }
    
    public void setLoadGeneratorType(String loadGeneratorType) {
        this.loadGeneratorType = loadGeneratorType;
    }
    
    public String getResourceRequirements() {
        return resourceRequirements;
    }
    
    public void setResourceRequirements(String resourceRequirements) {
        this.resourceRequirements = resourceRequirements;
    }
    
    public String getTargetEnvironment() {
        return targetEnvironment;
    }
    
    public void setTargetEnvironment(String targetEnvironment) {
        this.targetEnvironment = targetEnvironment;
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
    
    public String getEnvironmentVariables() {
        return environmentVariables;
    }
    
    public void setEnvironmentVariables(String environmentVariables) {
        this.environmentVariables = environmentVariables;
    }
    
    public String getNetworkConfig() {
        return networkConfig;
    }
    
    public void setNetworkConfig(String networkConfig) {
        this.networkConfig = networkConfig;
    }
    
    public String getTestDataConfig() {
        return testDataConfig;
    }
    
    public void setTestDataConfig(String testDataConfig) {
        this.testDataConfig = testDataConfig;
    }
    
    public Boolean getDataIsolation() {
        return dataIsolation;
    }
    
    public void setDataIsolation(Boolean dataIsolation) {
        this.dataIsolation = dataIsolation;
    }
    
    public Boolean getDataCleanup() {
        return dataCleanup;
    }
    
    public void setDataCleanup(Boolean dataCleanup) {
        this.dataCleanup = dataCleanup;
    }
    
    public Boolean getEnableMonitoring() {
        return enableMonitoring;
    }
    
    public void setEnableMonitoring(Boolean enableMonitoring) {
        this.enableMonitoring = enableMonitoring;
    }
    
    public String getMonitoringConfig() {
        return monitoringConfig;
    }
    
    public void setMonitoringConfig(String monitoringConfig) {
        this.monitoringConfig = monitoringConfig;
    }
    
    public String getAlertRules() {
        return alertRules;
    }
    
    public void setAlertRules(String alertRules) {
        this.alertRules = alertRules;
    }
    
    public String getCustomParams() {
        return customParams;
    }
    
    public void setCustomParams(String customParams) {
        this.customParams = customParams;
    }
    
    public String getAdvancedSettings() {
        return advancedSettings;
    }
    
    public void setAdvancedSettings(String advancedSettings) {
        this.advancedSettings = advancedSettings;
    }

    public Long getTestScriptId() {
        return testScriptId;
    }

    public void setTestScriptId(Long testScriptId) {
        this.testScriptId = testScriptId;
    }

    public ScenarioConfig.TestScriptType getTestScriptType() {
        return testScriptType;
    }

    public void setTestScriptType(ScenarioConfig.TestScriptType testScriptType) {
        this.testScriptType = testScriptType;
    }
    
    public Integer getExecutionCount() {
        return executionCount;
    }
    
    public void setExecutionCount(Integer executionCount) {
        this.executionCount = executionCount;
    }
    
    public LocalDateTime getLastExecutionTime() {
        return lastExecutionTime;
    }
    
    public void setLastExecutionTime(LocalDateTime lastExecutionTime) {
        this.lastExecutionTime = lastExecutionTime;
    }
    
    public String getLastExecutionResult() {
        return lastExecutionResult;
    }
    
    public void setLastExecutionResult(String lastExecutionResult) {
        this.lastExecutionResult = lastExecutionResult;
    }
    
    public String getValidationStatus() {
        return validationStatus;
    }
    
    public void setValidationStatus(String validationStatus) {
        this.validationStatus = validationStatus;
    }
    
    public String getValidationMessage() {
        return validationMessage;
    }
    
    public void setValidationMessage(String validationMessage) {
        this.validationMessage = validationMessage;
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