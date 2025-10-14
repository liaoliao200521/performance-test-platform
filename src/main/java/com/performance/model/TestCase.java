package com.performance.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import com.performance.model.LoadTestEngine;

/**
 * 测试用例模型类
 */
@Entity
@Table(name = "test_cases")
public class TestCase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private String targetUrl;
    
    @Column(nullable = false)
    private String httpMethod = "GET";
    
    @Column(columnDefinition = "TEXT")
    private String requestHeaders; // JSON格式的请求头
    
    @Column(columnDefinition = "TEXT")
    private String requestBody; // 请求体
    
    @Column(columnDefinition = "TEXT")
    private String expectedResponse; // 期望的响应内容
    
    @Column
    private Integer expectedStatusCode = 200;
    
    @Column
    private Integer timeout = 30000; // 超时时间（毫秒）
    
    @Column
    private Integer retryCount = 0; // 重试次数
    
    @Column
    private Boolean enabled = true; // 是否启用
    
    @Column
    private String category; // 测试用例分类
    
    @Column
    private String tags; // 标签，逗号分隔
    
    @Column
    private Integer priority = 1; // 优先级 1-5，5最高
    
    // 新增属性
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project; // 所属项目
    
    @Column
    private String service; // 所属服务
    
    @ManyToOne
    @JoinColumn(name = "test_suite_id")
    private TestSuite testSuite; // 用例集
    
    @Column
    private String creator; // 创建人
    
    @Column(columnDefinition = "TEXT")
    private String testData; // 测试数据（JSON格式）
    
    @Column
    private Boolean hasTestScript = false; // 是否有测试脚本
    
    @Column(columnDefinition = "TEXT")
    private String testScript; // 测试脚本内容
    
    @Enumerated(EnumType.STRING)
    private LoadTestEngine loadTestEngine = LoadTestEngine.JMETER; // 压测引擎，默认JMETER
    
    @Column
    private Boolean hasPlugin = false; // 是否有插件
    
    @Column
    private String pluginName; // 插件名称
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne
    @JoinColumn(name = "test_plan_id")
    private TestPlan testPlan;
    
    @OneToMany(mappedBy = "testCase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TestCaseResult> testCaseResults;
    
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
    
    public String getTargetUrl() {
        return targetUrl;
    }
    
    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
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
    
    public String getExpectedResponse() {
        return expectedResponse;
    }
    
    public void setExpectedResponse(String expectedResponse) {
        this.expectedResponse = expectedResponse;
    }
    
    public Integer getExpectedStatusCode() {
        return expectedStatusCode;
    }
    
    public void setExpectedStatusCode(Integer expectedStatusCode) {
        this.expectedStatusCode = expectedStatusCode;
    }
    
    public Integer getTimeout() {
        return timeout;
    }
    
    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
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
    
    // 新增属性的getter和setter
    public Project getProject() {
        return project;
    }
    
    public void setProject(Project project) {
        this.project = project;
    }
    
    public String getService() {
        return service;
    }
    
    public void setService(String service) {
        this.service = service;
    }
    
    public TestSuite getTestSuite() {
        return testSuite;
    }
    
    public void setTestSuite(TestSuite testSuite) {
        this.testSuite = testSuite;
    }
    
    public String getCreator() {
        return creator;
    }
    
    public void setCreator(String creator) {
        this.creator = creator;
    }
    
    public String getTestData() {
        return testData;
    }
    
    public void setTestData(String testData) {
        this.testData = testData;
    }
    
    public Boolean getHasTestScript() {
        return hasTestScript;
    }
    
    public void setHasTestScript(Boolean hasTestScript) {
        this.hasTestScript = hasTestScript;
    }
    
    public String getTestScript() {
        return testScript;
    }
    
    public void setTestScript(String testScript) {
        this.testScript = testScript;
    }
    
    public LoadTestEngine getLoadTestEngine() {
        return loadTestEngine;
    }
    
    public void setLoadTestEngine(LoadTestEngine loadTestEngine) {
        this.loadTestEngine = loadTestEngine;
    }
    
    public Boolean getHasPlugin() {
        return hasPlugin;
    }
    
    public void setHasPlugin(Boolean hasPlugin) {
        this.hasPlugin = hasPlugin;
    }
    
    public String getPluginName() {
        return pluginName;
    }
    
    public void setPluginName(String pluginName) {
        this.pluginName = pluginName;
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
    
    public TestPlan getTestPlan() {
        return testPlan;
    }
    
    public void setTestPlan(TestPlan testPlan) {
        this.testPlan = testPlan;
    }
    
    public List<TestCaseResult> getTestCaseResults() {
        return testCaseResults;
    }
    
    public void setTestCaseResults(List<TestCaseResult> testCaseResults) {
        this.testCaseResults = testCaseResults;
    }
}
