package com.performance.model;

import com.performance.model.ScenarioConfig;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 压测任务模型类
 * 用于管理压测任务的创建、执行、监控等
 */
@Entity
@Table(name = "load_test_tasks")
public class LoadTestTask {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "任务名称不能为空")
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(unique = true, length = 50)
    private String taskCode;
    
    @Column(length = 2000)
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id", nullable = true)
    private LoadTestRequirement requirement;
    
    // 添加requirementId字段，用于存储需求ID
    @Column(name = "requirement_id", insertable = false, updatable = false, nullable = true)
    private Long requirementId;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "project_id", nullable = true)
    private Project project;
    
    // 添加projectId字段，用于存储项目ID
    @Column(name = "project_id", insertable = false, updatable = false, nullable = true)
    private Long projectId;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "scenario_config_id", nullable = true)
    private ScenarioConfig scenarioConfig;
    
    // 添加scenarioConfigId字段，用于存储场景配置ID
    @Column(name = "scenario_config_id", insertable = false, updatable = false, nullable = true)
    private Long scenarioConfigId;
    
    // 添加testPlanId字段，用于存储测试计划ID
    @Column(name = "test_plan_id", insertable = false, updatable = false, nullable = true)
    private Long testPlanId;
    
    @NotBlank(message = "任务执行人不能为空")
    @Column(nullable = false, length = 100)
    private String executor;
    
    @Column(length = 100)
    private String assignee;
    
    @Column(name = "planned_start_time", nullable = true)
    private LocalDateTime plannedStartTime;
    
    @Column(name = "planned_end_time", nullable = true)
    private LocalDateTime plannedEndTime;
    
    @Column(name = "actual_start_time", nullable = true)
    private LocalDateTime actualStartTime;
    
    @Column(name = "actual_end_time", nullable = true)
    private LocalDateTime actualEndTime;
    
    @NotNull(message = "任务状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.PENDING;
    
    @NotNull(message = "任务类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskType type = TaskType.PERFORMANCE_TEST;
    
    @NotNull(message = "优先级不能为空")
    @Min(value = 1, message = "优先级最小为1")
    @Max(value = 5, message = "优先级最大为5")
    @Column(nullable = false)
    private Integer priority = 3;
    
    @Column(name = "progress_percentage", columnDefinition = "DECIMAL(5,2) DEFAULT 0")
    private Double progressPercentage = 0.0;
    
    @Column(columnDefinition = "TEXT")
    private String testEnvironment;
    
    @Column(columnDefinition = "TEXT")
    private String testData;
    
    @Column(columnDefinition = "TEXT")
    private String testConfiguration;
    
    @Column(name = "concurrent_users")
    private Integer concurrentUsers;
    
    @Column(name = "test_duration")
    private Integer testDuration; // 测试持续时间（分钟）
    
    @Column(name = "ramp_up_time")
    private Integer rampUpTime; // 加压时间（分钟）
    
    @Column(name = "target_throughput")
    private Integer targetThroughput; // 目标吞吐量（TPS）
    
    @Column(name = "max_response_time")
    private Integer maxResponseTime; // 最大响应时间（毫秒）
    
    @Enumerated(EnumType.STRING)
    @Column(name = "load_test_engine", length = 20)
    private LoadTestEngine loadTestEngine = LoadTestEngine.JMETER;
    
    @Column(columnDefinition = "TEXT")
    private String testScripts; // 测试脚本路径或内容
    
    @Column(columnDefinition = "TEXT")
    private String testResult; // 测试结果摘要
    
    @Column(columnDefinition = "TEXT")
    private String executionLogs; // 执行日志
    
    @Column(columnDefinition = "TEXT")
    private String errorMessages; // 错误信息
    
    @Column(name = "success_rate", columnDefinition = "DECIMAL(5,2)")
    private Double successRate; // 成功率
    
    @Column(name = "average_response_time", columnDefinition = "DECIMAL(10,2)")
    private Double averageResponseTime; // 平均响应时间（毫秒）
    
    @Column(name = "max_actual_response_time", columnDefinition = "DECIMAL(10,2)")
    private Double maxActualResponseTime; // 实际最大响应时间（毫秒）
    
    @Column(name = "throughput", columnDefinition = "DECIMAL(10,2)")
    private Double throughput; // 实际吞吐量（TPS）
    
    @Column(name = "error_rate", columnDefinition = "DECIMAL(5,2)")
    private Double errorRate; // 错误率
    
    // 新增字段
    @Column(name = "concurrent_mode", length = 10)
    private String concurrentMode; // 并发模式：VU(虚拟用户数)或QPS
    
    @Column(name = "ramp_up_strategy", length = 10)
    private String rampUpStrategy; // 加压策略：fixed(固定值)或step(阶梯加压)
    
    @Column(name = "initial_value")
    private Integer initialValue; // 初始值
    
    @Column(name = "step_interval")
    private Integer stepInterval; // 每间隔(分钟)
    
    @Column(name = "step_increment")
    private Integer stepIncrement; // 每次增加
    
    @Column(name = "max_value")
    private Integer maxValue; // 上限值
    
    @Column(name = "start_time_type", length = 20)
    private String startTimeType; // 启动时间类型：immediate(立即执行)或scheduled(定时执行)
    
    @Column(name = "pressure_sources", columnDefinition = "TEXT")
    private String pressureSources; // 压测源（JSON格式存储）
    
    @Column(name = "max_bandwidth")
    private Integer maxBandwidth; // 最大带宽(Mbps)
    
    @Column(name = "timeout")
    private Integer timeout; // 超时时间(秒)
    
    @Column(name = "data_loop_mode", length = 20)
    private String dataLoopMode; // 数据循环方式：sequential(顺序)或random(随机)
    
    @Column(name = "monitor_metrics", columnDefinition = "TEXT")
    private String monitorMetrics; // 监控指标（JSON格式存储）
    
    @Column(name = "notification_methods", columnDefinition = "TEXT")
    private String notificationMethods; // 通知方式（JSON格式存储）
    
    @Column(name = "notification_receivers", columnDefinition = "TEXT")
    private String notificationReceivers; // 通知接收人
    
    @Column(columnDefinition = "TEXT")
    private String reportPath; // 测试报告路径
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = true)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TaskExecution> executions;
    
    // 与TestPlan的关联关系
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_plan_id", nullable = true)
    private TestPlan testPlan;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 任务状态枚举
    public enum TaskStatus {
        PENDING("待执行"),
        READY("就绪"),
        RUNNING("执行中"),
        PAUSED("已暂停"),
        COMPLETED("已完成"),
        FAILED("执行失败"),
        CANCELLED("已取消"),
        TIMEOUT("执行超时");
        
        private final String description;
        
        TaskStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 任务类型枚举
    public enum TaskType {
        PERFORMANCE_TEST("性能测试"),
        LOAD_TEST("负载测试"),
        STRESS_TEST("压力测试"),
        STABILITY_TEST("稳定性测试"),
        CAPACITY_TEST("容量测试"),
        BASELINE_TEST("基准测试");
        
        private final String description;
        
        TaskType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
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
    
    public LoadTestRequirement getRequirement() {
        return requirement;
    }
    
    public void setRequirement(LoadTestRequirement requirement) {
        this.requirement = requirement;
    }
    
    public Project getProject() {
        return project;
    }
    
    public void setProject(Project project) {
        this.project = project;
    }
    
    public ScenarioConfig getScenarioConfig() {
        return scenarioConfig;
    }
    
    public void setScenarioConfig(ScenarioConfig scenarioConfig) {
        this.scenarioConfig = scenarioConfig;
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
    
    public TaskStatus getStatus() {
        return status;
    }
    
    public void setStatus(TaskStatus status) {
        this.status = status;
    }
    
    public TaskType getType() {
        return type;
    }
    
    public void setType(TaskType type) {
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
    
    public LoadTestEngine getLoadTestEngine() {
        return loadTestEngine;
    }
    
    public void setLoadTestEngine(LoadTestEngine loadTestEngine) {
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
    
    // 新增字段的getter和setter方法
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
    
    public List<TaskExecution> getExecutions() {
        return executions;
    }
    
    public void setExecutions(List<TaskExecution> executions) {
        this.executions = executions;
    }
    
    // projectId的getter和setter
    public Long getProjectId() {
        return projectId;
    }
    
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
    
    // scenarioConfigId的getter和setter
    public Long getScenarioConfigId() {
        return scenarioConfigId;
    }
    
    public void setScenarioConfigId(Long scenarioConfigId) {
        this.scenarioConfigId = scenarioConfigId;
    }
    
    // TestPlan的getter和setter
    public TestPlan getTestPlan() {
        return testPlan;
    }
    
    public void setTestPlan(TestPlan testPlan) {
        this.testPlan = testPlan;
    }
    
    // testPlanId的getter和setter
    public Long getTestPlanId() {
        return testPlanId;
    }
    
    public void setTestPlanId(Long testPlanId) {
        this.testPlanId = testPlanId;
    }
    
    // requirementId的getter和setter
    public Long getRequirementId() {
        return requirementId;
    }
    
    public void setRequirementId(Long requirementId) {
        this.requirementId = requirementId;
    }
}