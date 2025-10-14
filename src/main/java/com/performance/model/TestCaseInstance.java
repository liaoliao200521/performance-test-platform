package com.performance.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 测试用例实例模型类
 * 用于管理测试用例的执行实例
 */
@Entity
@Table(name = "test_case_instances")
public class TestCaseInstance {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name; // 实例名称
    
    @Column(length = 1000)
    private String description; // 实例描述
    
    @Column(nullable = false)
    private LocalDateTime startTime; // 测试开始时间
    
    @Column
    private LocalDateTime endTime; // 测试结束时间
    
    @Column
    private Long duration; // 测试持续时间（毫秒）
    
    @Enumerated(EnumType.STRING)
    private TestInstanceStatus status = TestInstanceStatus.PENDING; // 测试状态
    
    @Column
    private String result; // 测试结果：PASS, FAIL, ERROR, SKIPPED
    
    @Column(columnDefinition = "TEXT")
    private String resultDetails; // 测试结果详情
    
    @Column
    private String errorMessage; // 错误信息
    
    @Column
    private String stackTrace; // 错误堆栈
    
    @Column
    private Integer retryCount = 0; // 重试次数
    
    @Column
    private String environment; // 测试环境
    
    @Column
    private String browser; // 浏览器（如果是Web测试）
    
    @Column
    private String device; // 设备信息
    
    @Column
    private String os; // 操作系统
    
    @Column
    private String version; // 版本信息
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 关联关系
    @ManyToOne
    @JoinColumn(name = "test_case_id", nullable = false)
    private TestCase testCase; // 关联的测试用例
    
    @ManyToOne
    @JoinColumn(name = "test_plan_id")
    private TestPlan testPlan; // 关联的测试计划
    
    @ManyToOne
    @JoinColumn(name = "test_suite_id")
    private TestSuite testSuite; // 关联的测试用例集
    
    @OneToMany(mappedBy = "testCaseInstance", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TestCaseResult> testCaseResults; // 测试结果列表
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 计算测试持续时间
    public void calculateDuration() {
        if (startTime != null && endTime != null) {
            this.duration = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }
    
    // 开始测试
    public void startTest() {
        this.startTime = LocalDateTime.now();
        this.status = TestInstanceStatus.RUNNING;
        this.updatedAt = LocalDateTime.now();
    }
    
    // 结束测试
    public void endTest(String result, String resultDetails) {
        this.endTime = LocalDateTime.now();
        this.result = result;
        this.resultDetails = resultDetails;
        this.status = TestInstanceStatus.COMPLETED;
        this.calculateDuration();
        this.updatedAt = LocalDateTime.now();
    }
    
    // 测试失败
    public void failTest(String errorMessage, String stackTrace) {
        this.endTime = LocalDateTime.now();
        this.result = "FAIL";
        this.errorMessage = errorMessage;
        this.stackTrace = stackTrace;
        this.status = TestInstanceStatus.FAILED;
        this.calculateDuration();
        this.updatedAt = LocalDateTime.now();
    }
    
    // 跳过测试
    public void skipTest(String reason) {
        this.endTime = LocalDateTime.now();
        this.result = "SKIPPED";
        this.resultDetails = reason;
        this.status = TestInstanceStatus.SKIPPED;
        this.calculateDuration();
        this.updatedAt = LocalDateTime.now();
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
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public Long getDuration() {
        return duration;
    }
    
    public void setDuration(Long duration) {
        this.duration = duration;
    }
    
    public TestInstanceStatus getStatus() {
        return status;
    }
    
    public void setStatus(TestInstanceStatus status) {
        this.status = status;
    }
    
    public String getResult() {
        return result;
    }
    
    public void setResult(String result) {
        this.result = result;
    }
    
    public String getResultDetails() {
        return resultDetails;
    }
    
    public void setResultDetails(String resultDetails) {
        this.resultDetails = resultDetails;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public String getStackTrace() {
        return stackTrace;
    }
    
    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    public String getEnvironment() {
        return environment;
    }
    
    public void setEnvironment(String environment) {
        this.environment = environment;
    }
    
    public String getBrowser() {
        return browser;
    }
    
    public void setBrowser(String browser) {
        this.browser = browser;
    }
    
    public String getDevice() {
        return device;
    }
    
    public void setDevice(String device) {
        this.device = device;
    }
    
    public String getOs() {
        return os;
    }
    
    public void setOs(String os) {
        this.os = os;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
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
    
    public TestCase getTestCase() {
        return testCase;
    }
    
    public void setTestCase(TestCase testCase) {
        this.testCase = testCase;
    }
    
    public TestPlan getTestPlan() {
        return testPlan;
    }
    
    public void setTestPlan(TestPlan testPlan) {
        this.testPlan = testPlan;
    }
    
    public TestSuite getTestSuite() {
        return testSuite;
    }
    
    public void setTestSuite(TestSuite testSuite) {
        this.testSuite = testSuite;
    }
    
    public List<TestCaseResult> getTestCaseResults() {
        return testCaseResults;
    }
    
    public void setTestCaseResults(List<TestCaseResult> testCaseResults) {
        this.testCaseResults = testCaseResults;
    }
    
    /**
     * 测试实例状态枚举
     */
    public enum TestInstanceStatus {
        PENDING("待执行"),
        RUNNING("执行中"),
        COMPLETED("已完成"),
        FAILED("执行失败"),
        SKIPPED("已跳过"),
        CANCELLED("已取消");
        
        private final String description;
        
        TestInstanceStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
        
        @Override
        public String toString() {
            return description;
        }
    }
}
