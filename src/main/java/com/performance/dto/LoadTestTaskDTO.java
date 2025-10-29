package com.performance.dto;

import com.performance.model.LoadTestTask;

import java.time.LocalDateTime;

/**
 * 压测任务DTO类，用于API传输
 */
public class LoadTestTaskDTO {
    
    private Long id;
    private String name;
    private String taskCode;
    private String description;
    private Long requirementId;
    private Long projectId;
    private Long scenarioConfigId;
    private Long testPlanId;
    private String executor;
    private String assignee;
    private LocalDateTime plannedStartTime;
    private LocalDateTime plannedEndTime;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private LoadTestTask.TaskStatus status;
    private LoadTestTask.TaskType type;
    private Integer priority;
    private Double progressPercentage;
    private String testEnvironment;
    private String testData;
    private String testConfiguration;
    private Integer concurrentUsers;
    private Integer testDuration;
    private Integer rampUpTime;
    private Integer targetThroughput;
    private Integer maxResponseTime;
    private String loadTestEngine;
    private String testScripts;
    private String testResult;
    private String executionLogs;
    private String errorMessages;
    private Double successRate;
    private Double averageResponseTime;
    private Double maxActualResponseTime;
    private Double throughput;
    private Double errorRate;
    private String concurrentMode;
    private String rampUpStrategy;
    private Integer initialValue;
    private Integer stepInterval;
    private Integer stepIncrement;
    private Integer maxValue;
    private String startTimeType;
    private String pressureSources;
    private Integer maxBandwidth;
    private Integer timeout;
    private String dataLoopMode;
    private String monitorMetrics;
    private String notificationMethods;
    private String notificationReceivers;
    private String reportPath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private ScenarioConfigDTO scenarioConfig; // 新增场景配置字段
    private TestPlanDTO testPlan; // 新增测试计划字段
    private LoadTestRequirementDTO requirement; // 新增压测需求字段
    private ProjectDTO project; // 新增项目字段
    
    // Constructors
    public LoadTestTaskDTO() {}
    
    public LoadTestTaskDTO(LoadTestTask task) {
        this.id = task.getId();
        this.name = task.getName();
        this.taskCode = task.getTaskCode();
        this.description = task.getDescription();
        if (task.getRequirement() != null) {
            this.requirementId = task.getRequirement().getId();
            this.requirement = new LoadTestRequirementDTO(task.getRequirement());
        }
        if (task.getProject() != null) {
            this.projectId = task.getProject().getId();
            this.project = new ProjectDTO(task.getProject());
        }
        if (task.getScenarioConfig() != null) {
            this.scenarioConfigId = task.getScenarioConfig().getId();
            this.scenarioConfig = new ScenarioConfigDTO(task.getScenarioConfig());
        }
        if (task.getTestPlan() != null) {
            this.testPlanId = task.getTestPlan().getId();
            this.testPlan = new TestPlanDTO(task.getTestPlan());
        }
        this.executor = task.getExecutor();
        this.assignee = task.getAssignee();
        this.plannedStartTime = task.getPlannedStartTime();
        this.plannedEndTime = task.getPlannedEndTime();
        this.actualStartTime = task.getActualStartTime();
        this.actualEndTime = task.getActualEndTime();
        this.status = task.getStatus();
        this.type = task.getType();
        this.priority = task.getPriority();
        this.progressPercentage = task.getProgressPercentage();
        this.testEnvironment = task.getTestEnvironment();
        this.testData = task.getTestData();
        this.testConfiguration = task.getTestConfiguration();
        this.concurrentUsers = task.getConcurrentUsers();
        this.testDuration = task.getTestDuration();
        this.rampUpTime = task.getRampUpTime();
        this.targetThroughput = task.getTargetThroughput();
        this.maxResponseTime = task.getMaxResponseTime();
        if (task.getLoadTestEngine() != null) {
            this.loadTestEngine = task.getLoadTestEngine().name();
        }
        this.testScripts = task.getTestScripts();
        this.testResult = task.getTestResult();
        this.executionLogs = task.getExecutionLogs();
        this.errorMessages = task.getErrorMessages();
        this.successRate = task.getSuccessRate();
        this.averageResponseTime = task.getAverageResponseTime();
        this.maxActualResponseTime = task.getMaxActualResponseTime();
        this.throughput = task.getThroughput();
        this.errorRate = task.getErrorRate();
        this.concurrentMode = task.getConcurrentMode();
        this.rampUpStrategy = task.getRampUpStrategy();
        this.initialValue = task.getInitialValue();
        this.stepInterval = task.getStepInterval();
        this.stepIncrement = task.getStepIncrement();
        this.maxValue = task.getMaxValue();
        this.startTimeType = task.getStartTimeType();
        this.pressureSources = task.getPressureSources();
        this.maxBandwidth = task.getMaxBandwidth();
        this.timeout = task.getTimeout();
        this.dataLoopMode = task.getDataLoopMode();
        this.monitorMetrics = task.getMonitorMetrics();
        this.notificationMethods = task.getNotificationMethods();
        this.notificationReceivers = task.getNotificationReceivers();
        this.reportPath = task.getReportPath();
        this.createdAt = task.getCreatedAt();
        this.updatedAt = task.getUpdatedAt();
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
    
    public String getTaskCode() {
        return taskCode;
    }
    
    public void setTaskCode(String taskCode) {
        this.taskCode = taskCode;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Long getRequirementId() {
        return requirementId;
    }
    
    public void setRequirementId(Long requirementId) {
        this.requirementId = requirementId;
    }
    
    public Long getProjectId() {
        return projectId;
    }
    
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
    
    public Long getScenarioConfigId() {
        return scenarioConfigId;
    }
    
    public void setScenarioConfigId(Long scenarioConfigId) {
        this.scenarioConfigId = scenarioConfigId;
    }
    
    public Long getTestPlanId() {
        return testPlanId;
    }
    
    public void setTestPlanId(Long testPlanId) {
        this.testPlanId = testPlanId;
    }
    
    public String getExecutor() {
        return executor;
    }
    
    public void setExecutor(String executor) {
        this.executor = executor;
    }
    
    public String getAssignee() {
        return assignee;
    }
    
    public void setAssignee(String assignee) {
        this.assignee = assignee;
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
    
    public LocalDateTime getActualStartTime() {
        return actualStartTime;
    }
    
    public void setActualStartTime(LocalDateTime actualStartTime) {
        this.actualStartTime = actualStartTime;
    }
    
    public LocalDateTime getActualEndTime() {
        return actualEndTime;
    }
    
    public void setActualEndTime(LocalDateTime actualEndTime) {
        this.actualEndTime = actualEndTime;
    }
    
    public LoadTestTask.TaskStatus getStatus() {
        return status;
    }
    
    public void setStatus(LoadTestTask.TaskStatus status) {
        this.status = status;
    }
    
    public LoadTestTask.TaskType getType() {
        return type;
    }
    
    public void setType(LoadTestTask.TaskType type) {
        this.type = type;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public Double getProgressPercentage() {
        return progressPercentage;
    }
    
    public void setProgressPercentage(Double progressPercentage) {
        this.progressPercentage = progressPercentage;
    }
    
    public String getTestEnvironment() {
        return testEnvironment;
    }
    
    public void setTestEnvironment(String testEnvironment) {
        this.testEnvironment = testEnvironment;
    }
    
    public String getTestData() {
        return testData;
    }
    
    public void setTestData(String testData) {
        this.testData = testData;
    }
    
    public String getTestConfiguration() {
        return testConfiguration;
    }
    
    public void setTestConfiguration(String testConfiguration) {
        this.testConfiguration = testConfiguration;
    }
    
    public Integer getConcurrentUsers() {
        return concurrentUsers;
    }
    
    public void setConcurrentUsers(Integer concurrentUsers) {
        this.concurrentUsers = concurrentUsers;
    }
    
    public Integer getTestDuration() {
        return testDuration;
    }
    
    public void setTestDuration(Integer testDuration) {
        this.testDuration = testDuration;
    }
    
    public Integer getRampUpTime() {
        return rampUpTime;
    }
    
    public void setRampUpTime(Integer rampUpTime) {
        this.rampUpTime = rampUpTime;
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
    
    public String getLoadTestEngine() {
        return loadTestEngine;
    }
    
    public void setLoadTestEngine(String loadTestEngine) {
        this.loadTestEngine = loadTestEngine;
    }
    
    public String getTestScripts() {
        return testScripts;
    }
    
    public void setTestScripts(String testScripts) {
        this.testScripts = testScripts;
    }
    
    public String getTestResult() {
        return testResult;
    }
    
    public void setTestResult(String testResult) {
        this.testResult = testResult;
    }
    
    public String getExecutionLogs() {
        return executionLogs;
    }
    
    public void setExecutionLogs(String executionLogs) {
        this.executionLogs = executionLogs;
    }
    
    public String getErrorMessages() {
        return errorMessages;
    }
    
    public void setErrorMessages(String errorMessages) {
        this.errorMessages = errorMessages;
    }
    
    public Double getSuccessRate() {
        return successRate;
    }
    
    public void setSuccessRate(Double successRate) {
        this.successRate = successRate;
    }
    
    public Double getAverageResponseTime() {
        return averageResponseTime;
    }
    
    public void setAverageResponseTime(Double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }
    
    public Double getMaxActualResponseTime() {
        return maxActualResponseTime;
    }
    
    public void setMaxActualResponseTime(Double maxActualResponseTime) {
        this.maxActualResponseTime = maxActualResponseTime;
    }
    
    public Double getThroughput() {
        return throughput;
    }
    
    public void setThroughput(Double throughput) {
        this.throughput = throughput;
    }
    
    public Double getErrorRate() {
        return errorRate;
    }
    
    public void setErrorRate(Double errorRate) {
        this.errorRate = errorRate;
    }
    
    public String getConcurrentMode() {
        return concurrentMode;
    }
    
    public void setConcurrentMode(String concurrentMode) {
        this.concurrentMode = concurrentMode;
    }
    
    public String getRampUpStrategy() {
        return rampUpStrategy;
    }
    
    public void setRampUpStrategy(String rampUpStrategy) {
        this.rampUpStrategy = rampUpStrategy;
    }
    
    public Integer getInitialValue() {
        return initialValue;
    }
    
    public void setInitialValue(Integer initialValue) {
        this.initialValue = initialValue;
    }
    
    public Integer getStepInterval() {
        return stepInterval;
    }
    
    public void setStepInterval(Integer stepInterval) {
        this.stepInterval = stepInterval;
    }
    
    public Integer getStepIncrement() {
        return stepIncrement;
    }
    
    public void setStepIncrement(Integer stepIncrement) {
        this.stepIncrement = stepIncrement;
    }
    
    public Integer getMaxValue() {
        return maxValue;
    }
    
    public void setMaxValue(Integer maxValue) {
        this.maxValue = maxValue;
    }
    
    public String getStartTimeType() {
        return startTimeType;
    }
    
    public void setStartTimeType(String startTimeType) {
        this.startTimeType = startTimeType;
    }
    
    public String getPressureSources() {
        return pressureSources;
    }
    
    public void setPressureSources(String pressureSources) {
        this.pressureSources = pressureSources;
    }
    
    public Integer getMaxBandwidth() {
        return maxBandwidth;
    }
    
    public void setMaxBandwidth(Integer maxBandwidth) {
        this.maxBandwidth = maxBandwidth;
    }
    
    public Integer getTimeout() {
        return timeout;
    }
    
    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }
    
    public String getDataLoopMode() {
        return dataLoopMode;
    }
    
    public void setDataLoopMode(String dataLoopMode) {
        this.dataLoopMode = dataLoopMode;
    }
    
    public String getMonitorMetrics() {
        return monitorMetrics;
    }
    
    public void setMonitorMetrics(String monitorMetrics) {
        this.monitorMetrics = monitorMetrics;
    }
    
    public String getNotificationMethods() {
        return notificationMethods;
    }
    
    public void setNotificationMethods(String notificationMethods) {
        this.notificationMethods = notificationMethods;
    }
    
    public String getNotificationReceivers() {
        return notificationReceivers;
    }
    
    public void setNotificationReceivers(String notificationReceivers) {
        this.notificationReceivers = notificationReceivers;
    }
    
    public String getReportPath() {
        return reportPath;
    }
    
    public void setReportPath(String reportPath) {
        this.reportPath = reportPath;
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
    
    // 新增场景配置的getter和setter方法
    public ScenarioConfigDTO getScenarioConfig() {
        return scenarioConfig;
    }
    
    public void setScenarioConfig(ScenarioConfigDTO scenarioConfig) {
        this.scenarioConfig = scenarioConfig;
    }
    
    // 新增测试计划的getter和setter方法
    public TestPlanDTO getTestPlan() {
        return testPlan;
    }
    
    public void setTestPlan(TestPlanDTO testPlan) {
        this.testPlan = testPlan;
    }
    
    // 新增压测需求的getter和setter方法
    public LoadTestRequirementDTO getRequirement() {
        return requirement;
    }
    
    public void setRequirement(LoadTestRequirementDTO requirement) {
        this.requirement = requirement;
    }
    
    // 新增项目的getter和setter方法
    public ProjectDTO getProject() {
        return project;
    }
    
    public void setProject(ProjectDTO project) {
        this.project = project;
    }
}