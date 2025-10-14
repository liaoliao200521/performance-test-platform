package com.performance.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 测试用例结果模型类
 */
@Entity
@Table(name = "test_case_results")
public class TestCaseResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "test_case_id", nullable = false)
    private TestCase testCase;
    
    @ManyToOne
    @JoinColumn(name = "test_plan_id")
    private TestPlan testPlan;
    
    // 新增与TestCaseInstance的关联关系
    @ManyToOne
    @JoinColumn(name = "test_case_instance_id")
    private TestCaseInstance testCaseInstance;
    
    @Column(nullable = false)
    private String requestUrl;
    
    @Column(nullable = false)
    private String httpMethod;
    
    @Column(columnDefinition = "TEXT")
    private String requestHeaders;
    
    @Column(columnDefinition = "TEXT")
    private String requestBody;
    
    @Column(nullable = false)
    private Integer responseTime; // 响应时间（毫秒）
    
    @Column(nullable = false)
    private Integer statusCode;
    
    @Column(columnDefinition = "TEXT")
    private String responseBody;
    
    @Column(columnDefinition = "TEXT")
    private String responseHeaders;
    
    @Column
    private String errorMessage;
    
    @Enumerated(EnumType.STRING)
    private TestResultStatus status = TestResultStatus.PENDING;
    
    @Column
    private Boolean assertionPassed; // 断言是否通过
    
    @Column
    private String assertionMessage; // 断言消息
    
    @Column(nullable = false)
    private Long timestamp; // 请求时间戳
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    // 新增TestCaseInstance的getter和setter
    public TestCaseInstance getTestCaseInstance() {
        return testCaseInstance;
    }
    
    public void setTestCaseInstance(TestCaseInstance testCaseInstance) {
        this.testCaseInstance = testCaseInstance;
    }
    
    public String getRequestUrl() {
        return requestUrl;
    }
    
    public void setRequestUrl(String requestUrl) {
        this.requestUrl = requestUrl;
    }
    
    public String getHttpMethod() {
        return httpMethod;
    }
    
    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }
    
    public String getRequestHeaders() {
        return requestHeaders;
    }
    
    public void setRequestHeaders(String requestHeaders) {
        this.requestHeaders = requestHeaders;
    }
    
    public String getRequestBody() {
        return requestBody;
    }
    
    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }
    
    public Integer getResponseTime() {
        return responseTime;
    }
    
    public void setResponseTime(Integer responseTime) {
        this.responseTime = responseTime;
    }
    
    public Integer getStatusCode() {
        return statusCode;
    }
    
    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }
    
    public String getResponseBody() {
        return responseBody;
    }
    
    public void setResponseBody(String responseBody) {
        this.responseBody = responseBody;
    }
    
    public String getResponseHeaders() {
        return responseHeaders;
    }
    
    public void setResponseHeaders(String responseHeaders) {
        this.responseHeaders = responseHeaders;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public TestResultStatus getStatus() {
        return status;
    }
    
    public void setStatus(TestResultStatus status) {
        this.status = status;
    }
    
    public Boolean getAssertionPassed() {
        return assertionPassed;
    }
    
    public void setAssertionPassed(Boolean assertionPassed) {
        this.assertionPassed = assertionPassed;
    }
    
    public String getAssertionMessage() {
        return assertionMessage;
    }
    
    public void setAssertionMessage(String assertionMessage) {
        this.assertionMessage = assertionMessage;
    }
    
    public Long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public enum TestResultStatus {
        PENDING, RUNNING, PASSED, FAILED, ERROR, SKIPPED
    }
}


