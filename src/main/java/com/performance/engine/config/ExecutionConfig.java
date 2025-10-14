package com.performance.engine.config;

import com.performance.model.LoadTestEngine;

import java.util.HashMap;
import java.util.Map;

/**
 * 执行配置类
 * 定义执行引擎所需的配置参数
 */
public class ExecutionConfig {
    
    // 基础配置
    private String taskId;
    private String taskName;
    private LoadTestEngine engineType;
    
    // 负载配置
    private int concurrentUsers;
    private int durationMinutes;
    private int rampUpMinutes = 1;
    private int steadyStateMinutes = 0;
    private int rampDownMinutes = 1;
    
    // 性能目标
    private Double targetThroughput;
    private Double maxResponseTime;
    private Double targetSuccessRate = 99.0;
    private Double maxErrorRate = 1.0;
    
    // 执行环境
    private String targetEnvironment;
    private String baseUrl;
    private Map<String, String> environmentVariables = new HashMap<>();
    
    // 脚本配置
    private String testScriptPath;
    private String testScriptContent;
    private String scriptType = "jmx"; // jmx, scala, js等
    private Map<String, String> scriptParameters = new HashMap<>();
    
    // 数据配置
    private String testDataPath;
    private Map<String, String> testDataConfig = new HashMap<>();
    private boolean dataIsolation = false;
    private boolean dataCleanup = false;
    
    // 监控配置
    private boolean enableMonitoring = true;
    private String monitoringConfig;
    private String reportOutputPath;
    private String reportFormat = "html,csv"; // html, csv, json, xml
    
    // 网络配置
    private int connectionTimeout = 30000;
    private int responseTimeout = 60000;
    private int maxConnectionsPerHost = 100;
    private int maxTotalConnections = 1000;
    
    // 高级配置
    private boolean enableDistributedExecution = false;
    private int loadGeneratorCount = 1;
    private String resourceRequirements;
    private Map<String, Object> customProperties = new HashMap<>();
    
    // 构造函数
    public ExecutionConfig() {}
    
    public ExecutionConfig(String taskId, LoadTestEngine engineType, 
                          int concurrentUsers, int durationMinutes) {
        this.taskId = taskId;
        this.engineType = engineType;
        this.concurrentUsers = concurrentUsers;
        this.durationMinutes = durationMinutes;
    }
    
    // 验证配置的有效性
    public boolean isValid() {
        if (taskId == null || taskId.trim().isEmpty()) {
            return false;
        }
        if (engineType == null) {
            return false;
        }
        if (concurrentUsers <= 0) {
            return false;
        }
        if (durationMinutes <= 0) {
            return false;
        }
        if (rampUpMinutes < 0) {
            return false;
        }
        return true;
    }
    
    // 获取总执行时间（分钟）
    public int getTotalDurationMinutes() {
        return rampUpMinutes + durationMinutes + rampDownMinutes;
    }
    
    // 添加环境变量
    public void addEnvironmentVariable(String key, String value) {
        this.environmentVariables.put(key, value);
    }
    
    // 添加脚本参数
    public void addScriptParameter(String key, String value) {
        this.scriptParameters.put(key, value);
    }
    
    // 添加测试数据配置
    public void addTestDataConfig(String key, String value) {
        this.testDataConfig.put(key, value);
    }
    
    // 添加自定义属性
    public void addCustomProperty(String key, Object value) {
        this.customProperties.put(key, value);
    }
    
    // Getters and Setters
    public String getTaskId() {
        return taskId;
    }
    
    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }
    
    public String getTaskName() {
        return taskName;
    }
    
    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }
    
    public LoadTestEngine getEngineType() {
        return engineType;
    }
    
    public void setEngineType(LoadTestEngine engineType) {
        this.engineType = engineType;
    }
    
    public int getConcurrentUsers() {
        return concurrentUsers;
    }
    
    public void setConcurrentUsers(int concurrentUsers) {
        this.concurrentUsers = concurrentUsers;
    }
    
    public int getDurationMinutes() {
        return durationMinutes;
    }
    
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    
    public int getRampUpMinutes() {
        return rampUpMinutes;
    }
    
    public void setRampUpMinutes(int rampUpMinutes) {
        this.rampUpMinutes = rampUpMinutes;
    }
    
    public int getSteadyStateMinutes() {
        return steadyStateMinutes;
    }
    
    public void setSteadyStateMinutes(int steadyStateMinutes) {
        this.steadyStateMinutes = steadyStateMinutes;
    }
    
    public int getRampDownMinutes() {
        return rampDownMinutes;
    }
    
    public void setRampDownMinutes(int rampDownMinutes) {
        this.rampDownMinutes = rampDownMinutes;
    }
    
    public Double getTargetThroughput() {
        return targetThroughput;
    }
    
    public void setTargetThroughput(Double targetThroughput) {
        this.targetThroughput = targetThroughput;
    }
    
    public Double getMaxResponseTime() {
        return maxResponseTime;
    }
    
    public void setMaxResponseTime(Double maxResponseTime) {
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
    
    public Map<String, String> getEnvironmentVariables() {
        return environmentVariables;
    }
    
    public void setEnvironmentVariables(Map<String, String> environmentVariables) {
        this.environmentVariables = environmentVariables;
    }
    
    public String getTestScriptPath() {
        return testScriptPath;
    }
    
    public void setTestScriptPath(String testScriptPath) {
        this.testScriptPath = testScriptPath;
    }
    
    public String getTestScriptContent() {
        return testScriptContent;
    }
    
    public void setTestScriptContent(String testScriptContent) {
        this.testScriptContent = testScriptContent;
    }
    
    public String getScriptType() {
        return scriptType;
    }
    
    public void setScriptType(String scriptType) {
        this.scriptType = scriptType;
    }
    
    public Map<String, String> getScriptParameters() {
        return scriptParameters;
    }
    
    public void setScriptParameters(Map<String, String> scriptParameters) {
        this.scriptParameters = scriptParameters;
    }
    
    public String getTestDataPath() {
        return testDataPath;
    }
    
    public void setTestDataPath(String testDataPath) {
        this.testDataPath = testDataPath;
    }
    
    public Map<String, String> getTestDataConfig() {
        return testDataConfig;
    }
    
    public void setTestDataConfig(Map<String, String> testDataConfig) {
        this.testDataConfig = testDataConfig;
    }
    
    public boolean isDataIsolation() {
        return dataIsolation;
    }
    
    public void setDataIsolation(boolean dataIsolation) {
        this.dataIsolation = dataIsolation;
    }
    
    public boolean isDataCleanup() {
        return dataCleanup;
    }
    
    public void setDataCleanup(boolean dataCleanup) {
        this.dataCleanup = dataCleanup;
    }
    
    public boolean isEnableMonitoring() {
        return enableMonitoring;
    }
    
    public void setEnableMonitoring(boolean enableMonitoring) {
        this.enableMonitoring = enableMonitoring;
    }
    
    public String getMonitoringConfig() {
        return monitoringConfig;
    }
    
    public void setMonitoringConfig(String monitoringConfig) {
        this.monitoringConfig = monitoringConfig;
    }
    
    public String getReportOutputPath() {
        return reportOutputPath;
    }
    
    public void setReportOutputPath(String reportOutputPath) {
        this.reportOutputPath = reportOutputPath;
    }
    
    public String getReportFormat() {
        return reportFormat;
    }
    
    public void setReportFormat(String reportFormat) {
        this.reportFormat = reportFormat;
    }
    
    public int getConnectionTimeout() {
        return connectionTimeout;
    }
    
    public void setConnectionTimeout(int connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
    }
    
    public int getResponseTimeout() {
        return responseTimeout;
    }
    
    public void setResponseTimeout(int responseTimeout) {
        this.responseTimeout = responseTimeout;
    }
    
    public int getMaxConnectionsPerHost() {
        return maxConnectionsPerHost;
    }
    
    public void setMaxConnectionsPerHost(int maxConnectionsPerHost) {
        this.maxConnectionsPerHost = maxConnectionsPerHost;
    }
    
    public int getMaxTotalConnections() {
        return maxTotalConnections;
    }
    
    public void setMaxTotalConnections(int maxTotalConnections) {
        this.maxTotalConnections = maxTotalConnections;
    }
    
    public boolean isEnableDistributedExecution() {
        return enableDistributedExecution;
    }
    
    public void setEnableDistributedExecution(boolean enableDistributedExecution) {
        this.enableDistributedExecution = enableDistributedExecution;
    }
    
    public int getLoadGeneratorCount() {
        return loadGeneratorCount;
    }
    
    public void setLoadGeneratorCount(int loadGeneratorCount) {
        this.loadGeneratorCount = loadGeneratorCount;
    }
    
    public String getResourceRequirements() {
        return resourceRequirements;
    }
    
    public void setResourceRequirements(String resourceRequirements) {
        this.resourceRequirements = resourceRequirements;
    }
    
    public Map<String, Object> getCustomProperties() {
        return customProperties;
    }
    
    public void setCustomProperties(Map<String, Object> customProperties) {
        this.customProperties = customProperties;
    }
    
    @Override
    public String toString() {
        return "ExecutionConfig{" +
                "taskId='" + taskId + '\'' +
                ", engineType=" + engineType +
                ", concurrentUsers=" + concurrentUsers +
                ", durationMinutes=" + durationMinutes +
                ", targetEnvironment='" + targetEnvironment + '\'' +
                '}';
    }
}