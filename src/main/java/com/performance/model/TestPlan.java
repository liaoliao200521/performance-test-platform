package com.performance.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import com.performance.model.NotificationMethod;

/**
 * 测试计划模型类
 */
@Entity
@Table(name = "test_plans")
public class TestPlan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 1000)
    private String description;
    
    // 新增属性
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project; // 所属项目
    
    @Column(length = 2000)
    private String testPurpose; // 测试目的
    
    @Column
    private LocalDateTime testTime; // 测试时间
    
    @Column
    private Integer machineCount; // 机器数量
    
    @Column
    private String machineModel; // 机器型号
    
    @Column
    private String executor; // 执行人
    
    @Column(columnDefinition = "TEXT")
    private String serviceIds; // 涉及的服务ID（JSON格式）
    
    @ManyToOne
    @JoinColumn(name = "scenario_id")
    private TestScenario scenario; // 测试场景
    
    // 新增与ScenarioConfig的关联关系
    @ManyToOne
    @JoinColumn(name = "scenario_config_id")
    private ScenarioConfig scenarioConfig; // 关联的场景配置
    
    @Column
    private String department; // 部门
    
    @Column(columnDefinition = "TEXT")
    private String participants; // 参与人员（JSON格式）
    
    @Column(columnDefinition = "TEXT")
    private String notificationContent; // 通知内容
    
    @Column(name = "monitor_url", columnDefinition = "TEXT") // 新增监控URL字段
    private String monitorUrl; // 监控URL
    
    @Enumerated(EnumType.STRING)
    private NotificationMethod notificationMethod = NotificationMethod.NONE; // 发通知方式
    
    @Enumerated(EnumType.STRING)
    private TestStatus status = TestStatus.CREATED;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "testPlan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TestCase> testCases;
    
    // 新增与LoadTestTask的关联关系
    @OneToMany(mappedBy = "testPlan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<LoadTestTask> loadTestTasks;
    
    // 新增风险评估关联关系
    @OneToMany(mappedBy = "testPlan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RiskAssessment> riskAssessments;
    
    // 新增回滚方案关联关系（一对一）
    @OneToOne(mappedBy = "testPlan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private RollbackPlan rollbackPlan;
    
    // 新增审批流程关联关系
    @OneToMany(mappedBy = "testPlanId", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ApprovalProcess> approvalProcesses;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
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
    
    public TestStatus getStatus() {
        return status;
    }
    
    public void setStatus(TestStatus status) {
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
    
    public List<TestCase> getTestCases() {
        return testCases;
    }
    
    public void setTestCases(List<TestCase> testCases) {
        this.testCases = testCases;
    }
    
    // 新增属性的getter和setter
    public Project getProject() {
        return project;
    }
    
    public void setProject(Project project) {
        this.project = project;
    }
    
    public String getTestPurpose() {
        return testPurpose;
    }
    
    public void setTestPurpose(String testPurpose) {
        this.testPurpose = testPurpose;
    }
    
    public LocalDateTime getTestTime() {
        return testTime;
    }
    
    public void setTestTime(LocalDateTime testTime) {
        this.testTime = testTime;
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
    
    public TestScenario getScenario() {
        return scenario;
    }
    
    public void setScenario(TestScenario scenario) {
        this.scenario = scenario;
    }
    
    // 新增ScenarioConfig的getter和setter
    public ScenarioConfig getScenarioConfig() {
        return scenarioConfig;
    }
    
    public void setScenarioConfig(ScenarioConfig scenarioConfig) {
        this.scenarioConfig = scenarioConfig;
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
    
    // 新增monitorUrl的getter和setter方法
    public String getMonitorUrl() {
        return monitorUrl;
    }
    
    public void setMonitorUrl(String monitorUrl) {
        this.monitorUrl = monitorUrl;
    }
    
    public NotificationMethod getNotificationMethod() {
        return notificationMethod;
    }
    
    public void setNotificationMethod(NotificationMethod notificationMethod) {
        this.notificationMethod = notificationMethod;
    }
    
    // 新增LoadTestTask的getter和setter
    public List<LoadTestTask> getLoadTestTasks() {
        return loadTestTasks;
    }
    
    public void setLoadTestTasks(List<LoadTestTask> loadTestTasks) {
        this.loadTestTasks = loadTestTasks;
    }
    
    // 新增风险评估的getter和setter
    public List<RiskAssessment> getRiskAssessments() {
        return riskAssessments;
    }
    
    public void setRiskAssessments(List<RiskAssessment> riskAssessments) {
        this.riskAssessments = riskAssessments;
    }
    
    // 新增回滚方案的getter和setter
    public RollbackPlan getRollbackPlan() {
        return rollbackPlan;
    }
    
    public void setRollbackPlan(RollbackPlan rollbackPlan) {
        this.rollbackPlan = rollbackPlan;
    }
    
    // 新增审批流程的getter和setter
    public List<ApprovalProcess> getApprovalProcesses() {
        return approvalProcesses;
    }
    
    public void setApprovalProcesses(List<ApprovalProcess> approvalProcesses) {
        this.approvalProcesses = approvalProcesses;
    }
    
    // 为前端API添加获取关联对象ID的方法
    public Long getProjectId() {
        return project != null ? project.getId() : null;
    }
    
    public Long getScenarioId() {
        return scenario != null ? scenario.getId() : null;
    }
    
    public Long getScenarioConfigId() {
        return scenarioConfig != null ? scenarioConfig.getId() : null;
    }
    
    public enum TestStatus {
        CREATED, RUNNING, COMPLETED, FAILED, STOPPED
    }
}