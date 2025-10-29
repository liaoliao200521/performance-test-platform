package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 场景配置模型类
 * 用于管理性能测试场景的详细配置信息
 */
@Entity
@Table(name = "scenario_configs")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ScenarioConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "场景配置名称不能为空")
    @Column(nullable = false, length = 200)
    private String name;
    
    // configCode字段不再使用@NotBlank注解，因为该字段由系统自动生成
    @Column(nullable = false, unique = true, length = 50)
    private String configCode;
    
    @Column(length = 1000)
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @JsonIgnore
    private Project project;
    
    // 添加projectId字段，用于存储项目ID
    @Column(name = "project_id", insertable = false, updatable = false)
    private Long projectId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_id")
    @JsonIgnore
    private TestScenario scenario;
    
    // 添加scenarioId字段，用于存储测试场景ID
    @Column(name = "scenario_id", insertable = false, updatable = false)
    private Long scenarioId;
    
    @NotBlank(message = "配置创建人不能为空")
    @Column(nullable = false, length = 100)
    private String creator;
    
    @Column(length = 100)
    private String maintainer;
    
    @NotNull(message = "配置状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConfigStatus status = ConfigStatus.DRAFT;
    
    @NotNull(message = "场景类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ScenarioType type = ScenarioType.LOAD_TEST;
    
    @Column(length = 100)
    private String category; // 配置分类
    
    @Column(length = 500)
    private String tags; // 标签，逗号分隔
    
    @NotNull(message = "优先级不能为空")
    @Min(value = 1, message = "优先级最小为1")
    @Max(value = 5, message = "优先级最大为5")
    @Column(nullable = false)
    private Integer priority = 3;
    
    @Column(name = "is_template", nullable = false)
    private Boolean isTemplate = false; // 是否为模板配置
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_config_id")
    @JsonIgnore
    private ScenarioConfig parentConfig; // 父配置（用于继承）
    
    // 负载配置
    @NotNull(message = "并发用户数不能为空")
    @Min(value = 1, message = "并发用户数最小为1")
    @Column(name = "concurrent_users", nullable = false)
    private Integer concurrentUsers = 1;
    
    @NotNull(message = "测试持续时间不能为空")
    @Min(value = 1, message = "测试持续时间最小为1分钟")
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes = 5;
    
    @Min(value = 0, message = "加压时间不能为负数")
    @Column(name = "ramp_up_minutes", columnDefinition = "INT DEFAULT 1")
    private Integer rampUpMinutes = 1;
    
    @Min(value = 0, message = "稳定运行时间不能为负数")
    @Column(name = "steady_state_minutes", columnDefinition = "INT DEFAULT 0")
    private Integer steadyStateMinutes = 0;
    
    @Min(value = 0, message = "降压时间不能为负数")
    @Column(name = "ramp_down_minutes", columnDefinition = "INT DEFAULT 0")
    private Integer rampDownMinutes = 0;
    
    // 性能指标配置
    @Column(name = "target_throughput")
    private Integer targetThroughput; // 目标吞吐量（TPS）
    
    @Column(name = "max_response_time")
    private Integer maxResponseTime = 3000; // 最大响应时间（毫秒）
    
    @Column(name = "target_success_rate", columnDefinition = "DECIMAL(5,2) DEFAULT 99.00")
    private Double targetSuccessRate = 99.0; // 目标成功率（%）
    
    @Column(name = "max_error_rate", columnDefinition = "DECIMAL(5,2) DEFAULT 1.00")
    private Double maxErrorRate = 1.0; // 最大错误率（%）
    
    // 资源配置
    @Column(name = "load_generator_count", columnDefinition = "INT DEFAULT 1")
    private Integer loadGeneratorCount = 1; // 负载生成器数量
    
    @Column(length = 100)
    private String loadGeneratorType; // 负载生成器类型
    
    @Column(columnDefinition = "TEXT")
    private String resourceRequirements; // 资源需求（JSON格式）
    
    // 环境配置
    @NotBlank(message = "目标环境不能为空")
    @Column(name = "target_environment", nullable = false, length = 50)
    private String targetEnvironment; // 目标环境：DEV, TEST, STAGING, PROD
    
    @Column(name = "base_url", length = 500)
    private String baseUrl; // 基础URL
    
    @Column(columnDefinition = "TEXT")
    private String environmentVariables; // 环境变量（JSON格式）
    
    @Column(columnDefinition = "TEXT")
    private String networkConfig; // 网络配置（JSON格式）
    
    // 数据配置
    @Column(columnDefinition = "TEXT")
    private String testDataConfig; // 测试数据配置（JSON格式）
    
    @Column(name = "data_isolation", nullable = false)
    private Boolean dataIsolation = false; // 数据隔离
    
    @Column(name = "data_cleanup", nullable = false)
    private Boolean dataCleanup = false; // 数据清理
    
    // 监控配置
    @Column(name = "enable_monitoring", nullable = false)
    private Boolean enableMonitoring = true; // 启用监控
    
    @Column(columnDefinition = "TEXT")
    private String monitoringConfig; // 监控配置（JSON格式）
    
    @Column(name = "alert_rules", columnDefinition = "TEXT")
    private String alertRules; // 告警规则（JSON格式）
    
    // 扩展配置
    @Column(columnDefinition = "TEXT")
    private String customParams; // 自定义参数（JSON格式）
    
    @Column(name = "advanced_settings", columnDefinition = "TEXT")
    private String advancedSettings; // 高级设置（JSON格式）
    
    // 添加测试脚本ID字段
    @Column(name = "test_script_id")
    private Long testScriptId; // 关联的测试脚本ID
    
    // 添加测试脚本类型字段
    @Enumerated(EnumType.STRING)
    @Column(name = "test_script_type", length = 20)
    private TestScriptType testScriptType = TestScriptType.NONE; // 测试脚本类型
    
    // 执行统计
    @Column(name = "execution_count", columnDefinition = "INT DEFAULT 0")
    private Integer executionCount = 0; // 执行次数
    
    @Column(name = "last_execution_time")
    private LocalDateTime lastExecutionTime; // 最后执行时间
    
    @Column(name = "last_execution_result", length = 20)
    private String lastExecutionResult; // 最后执行结果
    
    @Column(name = "validation_status", length = 20)
    private String validationStatus; // 验证状态
    
    @Column(name = "validation_message", columnDefinition = "TEXT")
    private String validationMessage; // 验证信息
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "scenarioConfig", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ScenarioStep> steps; // 场景步骤
    
    @OneToMany(mappedBy = "scenarioConfig", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ScenarioVariable> variables; // 场景变量
    
    // 与TestPlan的关联关系
    @OneToMany(mappedBy = "scenarioConfig", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<TestPlan> testPlans; // 关联的测试计划
    
    // 与LoadTestTask的关联关系
    @OneToMany(mappedBy = "scenarioConfig", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<LoadTestTask> loadTestTasks; // 关联的压测任务
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 配置状态枚举
    public enum ConfigStatus {
        DRAFT("草稿"),
        VALIDATING("验证中"),
        VALID("验证通过"),
        INVALID("验证失败"),
        PUBLISHED("已发布"),
        DEPRECATED("已废弃"),
        ARCHIVED("已归档");
        
        private final String description;
        
        ConfigStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 场景类型枚举
    public enum ScenarioType {
        LOAD_TEST("负载测试"),
        STRESS_TEST("压力测试"),
        SPIKE_TEST("峰值测试"),
        VOLUME_TEST("容量测试"),
        ENDURANCE_TEST("持久性测试"),
        SCALABILITY_TEST("可扩展性测试"),
        BASELINE_TEST("基准测试");
        
        private final String description;
        
        ScenarioType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 测试脚本类型枚举
    public enum TestScriptType {
        NONE("无脚本"),
        UPLOAD("上传脚本"),
        CONFIG("配置步骤");
        
        private final String description;
        
        TestScriptType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 添加@JsonProperty注解，确保在JSON序列化时包含projectId和scenarioId字段
    @JsonProperty("projectId")
    public Long getProjectId() {
        if (projectId != null) {
            return projectId;
        }
        return project != null ? project.getId() : null;
    }
    
    @JsonProperty("scenarioId")
    public Long getScenarioId() {
        if (scenarioId != null) {
            return scenarioId;
        }
        return scenario != null ? scenario.getId() : null;
    }
    
    // 添加测试脚本ID的getter和setter
    @JsonProperty("testScriptId")
    public Long getTestScriptId() {
        return testScriptId;
    }
    
    public void setTestScriptId(Long testScriptId) {
        this.testScriptId = testScriptId;
    }
    
    // 添加测试脚本类型的getter和setter
    @JsonProperty("testScriptType")
    public TestScriptType getTestScriptType() {
        return testScriptType;
    }
    
    public void setTestScriptType(TestScriptType testScriptType) {
        this.testScriptType = testScriptType;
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
    
    public Project getProject() {
        return project;
    }
    
    public void setProject(Project project) {
        this.project = project;
    }
    
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
    
    public TestScenario getScenario() {
        return scenario;
    }
    
    public void setScenario(TestScenario scenario) {
        this.scenario = scenario;
    }
    
    public void setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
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
    
    public ConfigStatus getStatus() {
        return status;
    }
    
    public void setStatus(ConfigStatus status) {
        this.status = status;
    }
    
    public ScenarioType getType() {
        return type;
    }
    
    public void setType(ScenarioType type) {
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
    
    public ScenarioConfig getParentConfig() {
        return parentConfig;
    }
    
    public void setParentConfig(ScenarioConfig parentConfig) {
        this.parentConfig = parentConfig;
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
    
    public List<ScenarioStep> getSteps() {
        return steps;
    }
    
    public void setSteps(List<ScenarioStep> steps) {
        this.steps = steps;
    }
    
    public List<ScenarioVariable> getVariables() {
        return variables;
    }
    
    public void setVariables(List<ScenarioVariable> variables) {
        this.variables = variables;
    }
    
    // TestPlans的getter和setter
    public List<TestPlan> getTestPlans() {
        return testPlans;
    }
    
    public void setTestPlans(List<TestPlan> testPlans) {
        this.testPlans = testPlans;
    }
    
    // LoadTestTasks的getter和setter
    public List<LoadTestTask> getLoadTestTasks() {
        return loadTestTasks;
    }
    
    public void setLoadTestTasks(List<LoadTestTask> loadTestTasks) {
        this.loadTestTasks = loadTestTasks;
    }
}