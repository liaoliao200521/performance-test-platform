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
    
    @NotBlank(message = "任务编号不能为空") 
    @Column(nullable = false, unique = true, length = 50)
    private String taskCode;
    
    @Column(length = 2000)
    private String description;
    
    @NotNull(message = "关联需求不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id", nullable = false)
    private LoadTestRequirement requirement;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_config_id")
    private ScenarioConfig scenarioConfig;
    
    @NotBlank(message = "任务执行人不能为空")
    @Column(nullable = false, length = 100)
    private String executor;
    
    @Column(length = 100)
    private String assignee;
    
    @NotNull(message = "计划开始时间不能为空")
    @Column(name = "planned_start_time", nullable = false)
    private LocalDateTime plannedStartTime;
    
    @NotNull(message = "计划结束时间不能为空")
    @Column(name = "planned_end_time", nullable = false)
    private LocalDateTime plannedEndTime;
    
    @Column(name = "actual_start_time")
    private LocalDateTime actualStartTime;
    
    @Column(name = "actual_end_time")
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
    
    @Column(columnDefinition = "TEXT")
    private String reportPath; // 测试报告路径
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TaskExecution> executions;
    
    // 与TestPlan的关联关系
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_plan_id")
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
    
    // TestPlan的getter和setter
    public TestPlan getTestPlan() {
        return testPlan;
    }
    
    public void setTestPlan(TestPlan testPlan) {
        this.testPlan = testPlan;
    }
}    