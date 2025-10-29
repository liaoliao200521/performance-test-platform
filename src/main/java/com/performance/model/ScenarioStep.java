package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 场景步骤模型类
 * 用于定义场景配置中的具体执行步骤
 */
@Entity
@Table(name = "scenario_steps")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ScenarioStep {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_config_id", nullable = true)
    private ScenarioConfig scenarioConfig;
    
    // 添加scenarioConfigId字段，用于存储场景配置ID
    @Column(name = "scenario_config_id", insertable = false, updatable = false)
    private Long scenarioConfigId;
    
    @NotBlank(message = "步骤名称不能为空")
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(length = 1000)
    private String description;
    
    @NotNull(message = "步骤顺序不能为空")
    @Min(value = 1, message = "步骤顺序最小为1")
    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;
    
    @NotNull(message = "步骤类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StepType type;
    
    @NotNull(message = "步骤状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StepStatus status = StepStatus.ACTIVE;
    
    // HTTP请求配置
    @Column(name = "request_url", length = 1000)
    private String requestUrl;
    
    @Column(name = "http_method", length = 10)
    private String httpMethod = "GET";
    
    @Column(name = "request_headers", columnDefinition = "TEXT")
    private String requestHeaders; // JSON格式
    
    @Column(name = "request_body", columnDefinition = "TEXT")
    private String requestBody;
    
    @Column(name = "content_type", length = 100)
    private String contentType;
    
    // 参数配置
    @Column(name = "query_parameters", columnDefinition = "TEXT")
    private String queryParameters; // JSON格式
    
    @Column(name = "path_parameters", columnDefinition = "TEXT")
    private String pathParameters; // JSON格式
    
    @Column(name = "form_parameters", columnDefinition = "TEXT")
    private String formParameters; // JSON格式
    
    // 验证配置
    @Column(name = "expected_status_code")
    private Integer expectedStatusCode = 200;
    
    @Column(name = "response_assertions", columnDefinition = "TEXT")
    private String responseAssertions; // JSON格式的响应断言
    
    @Column(name = "response_extractors", columnDefinition = "TEXT")
    private String responseExtractors; // JSON格式的响应提取器
    
    // 时间配置
    @Column(name = "timeout_seconds")
    private Integer timeoutSeconds = 30;
    
    @Column(name = "think_time_seconds")
    private Integer thinkTimeSeconds = 0; // 思考时间
    
    @Column(name = "delay_before_seconds")
    private Integer delayBeforeSeconds = 0; // 执行前延迟
    
    @Column(name = "delay_after_seconds")
    private Integer delayAfterSeconds = 0; // 执行后延迟
    
    // 重试配置
    @Column(name = "retry_count")
    private Integer retryCount = 0;
    
    @Column(name = "retry_interval_seconds")
    private Integer retryIntervalSeconds = 1;
    
    @Column(name = "retry_condition", length = 500)
    private String retryCondition; // 重试条件
    
    // 条件执行
    @Column(name = "execution_condition", columnDefinition = "TEXT")
    private String executionCondition; // 执行条件（表达式）
    
    @Column(name = "skip_on_failure", nullable = false)
    private Boolean skipOnFailure = false; // 失败时跳过
    
    @Column(name = "stop_on_failure", nullable = false)
    private Boolean stopOnFailure = false; // 失败时停止
    
    // 权重和比例
    @Column(name = "weight")
    private Integer weight = 1; // 权重
    
    @Column(name = "execution_percentage", columnDefinition = "DECIMAL(5,2)")
    private Double executionPercentage = 100.0; // 执行比例
    
    // 数据驱动
    @Column(name = "data_source", length = 200)
    private String dataSource; // 数据源
    
    @Column(name = "data_parameters", columnDefinition = "TEXT")
    private String dataParameters; // 数据参数（JSON格式）
    
    @Column(name = "parameterization", columnDefinition = "TEXT")
    private String parameterization; // 参数化配置（JSON格式）
    
    // 脚本配置
    @Column(name = "pre_script", columnDefinition = "TEXT")
    private String preScript; // 前置脚本
    
    @Column(name = "post_script", columnDefinition = "TEXT")
    private String postScript; // 后置脚本
    
    @Column(name = "script_language", length = 20)
    private String scriptLanguage = "JavaScript"; // 脚本语言
    
    // 监控配置
    @Column(name = "enable_monitoring", nullable = false)
    private Boolean enableMonitoring = true;
    
    @Column(name = "custom_metrics", columnDefinition = "TEXT")
    private String customMetrics; // 自定义指标（JSON格式）
    
    // 扩展属性
    @Column(name = "custom_properties", columnDefinition = "TEXT")
    private String customProperties; // 自定义属性（JSON格式）
    
    @Column(length = 500)
    private String tags; // 标签
    
    @Column(length = 1000)
    private String notes; // 备注
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 步骤类型枚举
    public enum StepType {
        HTTP_REQUEST("HTTP请求"),
        API_CALL("API调用"),
        DATABASE_QUERY("数据库查询"),
        FILE_UPLOAD("文件上传"),
        FILE_DOWNLOAD("文件下载"),
        SOAP_REQUEST("SOAP请求"),
        TCP_REQUEST("TCP请求"),
        UDP_REQUEST("UDP请求"),
        WEBSOCKET("WebSocket"),
        SCRIPT_EXECUTION("脚本执行"),
        WAIT("等待"),
        LOOP_START("循环开始"),
        LOOP_END("循环结束"),
        CONDITION("条件判断"),
        TRANSACTION_START("事务开始"),
        TRANSACTION_END("事务结束"),
        ASSERTION("断言"),
        EXTRACTION("数据提取"),
        CUSTOM("自定义");
        
        private final String description;
        
        StepType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 步骤状态枚举
    public enum StepStatus {
        ACTIVE("激活"),
        INACTIVE("禁用"),
        DEBUG("调试"),
        DEPRECATED("已弃用");
        
        private final String description;
        
        StepStatus(String description) {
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
    
    @JsonProperty("scenarioConfigId")
    public Long getScenarioConfigId() {
        if (scenarioConfigId != null) {
            return scenarioConfigId;
        }
        return scenarioConfig != null ? scenarioConfig.getId() : null;
    }
    
    @JsonProperty("scenarioConfigId")
    public void setScenarioConfigId(Long scenarioConfigId) {
        this.scenarioConfigId = scenarioConfigId;
        if (scenarioConfigId != null && scenarioConfigId > 0) {
            ScenarioConfig config = new ScenarioConfig();
            config.setId(scenarioConfigId);
            this.scenarioConfig = config;
        } else {
            this.scenarioConfig = null;
        }
    }

    public ScenarioConfig getScenarioConfig() {
        return scenarioConfig;
    }
    
    public void setScenarioConfig(ScenarioConfig scenarioConfig) {
        this.scenarioConfig = scenarioConfig;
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
    
    public Integer getStepOrder() {
        return stepOrder;
    }
    
    public void setStepOrder(Integer stepOrder) {
        this.stepOrder = stepOrder;
    }
    
    public StepType getType() {
        return type;
    }
    
    public void setType(StepType type) {
        this.type = type;
    }
    
    public StepStatus getStatus() {
        return status;
    }
    
    public void setStatus(StepStatus status) {
        this.status = status;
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
    
    public String getContentType() {
        return contentType;
    }
    
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
    
    public String getQueryParameters() {
        return queryParameters;
    }
    
    public void setQueryParameters(String queryParameters) {
        this.queryParameters = queryParameters;
    }
    
    public String getPathParameters() {
        return pathParameters;
    }
    
    public void setPathParameters(String pathParameters) {
        this.pathParameters = pathParameters;
    }
    
    public String getFormParameters() {
        return formParameters;
    }
    
    public void setFormParameters(String formParameters) {
        this.formParameters = formParameters;
    }
    
    public Integer getExpectedStatusCode() {
        return expectedStatusCode;
    }
    
    public void setExpectedStatusCode(Integer expectedStatusCode) {
        this.expectedStatusCode = expectedStatusCode;
    }
    
    public String getResponseAssertions() {
        return responseAssertions;
    }
    
    public void setResponseAssertions(String responseAssertions) {
        this.responseAssertions = responseAssertions;
    }
    
    public String getResponseExtractors() {
        return responseExtractors;
    }
    
    public void setResponseExtractors(String responseExtractors) {
        this.responseExtractors = responseExtractors;
    }
    
    public Integer getTimeoutSeconds() {
        return timeoutSeconds;
    }
    
    public void setTimeoutSeconds(Integer timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }
    
    public Integer getThinkTimeSeconds() {
        return thinkTimeSeconds;
    }
    
    public void setThinkTimeSeconds(Integer thinkTimeSeconds) {
        this.thinkTimeSeconds = thinkTimeSeconds;
    }
    
    public Integer getDelayBeforeSeconds() {
        return delayBeforeSeconds;
    }
    
    public void setDelayBeforeSeconds(Integer delayBeforeSeconds) {
        this.delayBeforeSeconds = delayBeforeSeconds;
    }
    
    public Integer getDelayAfterSeconds() {
        return delayAfterSeconds;
    }
    
    public void setDelayAfterSeconds(Integer delayAfterSeconds) {
        this.delayAfterSeconds = delayAfterSeconds;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    public Integer getRetryIntervalSeconds() {
        return retryIntervalSeconds;
    }
    
    public void setRetryIntervalSeconds(Integer retryIntervalSeconds) {
        this.retryIntervalSeconds = retryIntervalSeconds;
    }
    
    public String getRetryCondition() {
        return retryCondition;
    }
    
    public void setRetryCondition(String retryCondition) {
        this.retryCondition = retryCondition;
    }
    
    public String getExecutionCondition() {
        return executionCondition;
    }
    
    public void setExecutionCondition(String executionCondition) {
        this.executionCondition = executionCondition;
    }
    
    public Boolean getSkipOnFailure() {
        return skipOnFailure;
    }
    
    public void setSkipOnFailure(Boolean skipOnFailure) {
        this.skipOnFailure = skipOnFailure;
    }
    
    public Boolean getStopOnFailure() {
        return stopOnFailure;
    }
    
    public void setStopOnFailure(Boolean stopOnFailure) {
        this.stopOnFailure = stopOnFailure;
    }
    
    public Integer getWeight() {
        return weight;
    }
    
    public void setWeight(Integer weight) {
        this.weight = weight;
    }
    
    public Double getExecutionPercentage() {
        return executionPercentage;
    }
    
    public void setExecutionPercentage(Double executionPercentage) {
        this.executionPercentage = executionPercentage;
    }
    
    public String getDataSource() {
        return dataSource;
    }
    
    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }
    
    public String getDataParameters() {
        return dataParameters;
    }
    
    public void setDataParameters(String dataParameters) {
        this.dataParameters = dataParameters;
    }
    
    public String getParameterization() {
        return parameterization;
    }
    
    public void setParameterization(String parameterization) {
        this.parameterization = parameterization;
    }
    
    public String getPreScript() {
        return preScript;
    }
    
    public void setPreScript(String preScript) {
        this.preScript = preScript;
    }
    
    public String getPostScript() {
        return postScript;
    }
    
    public void setPostScript(String postScript) {
        this.postScript = postScript;
    }
    
    public String getScriptLanguage() {
        return scriptLanguage;
    }
    
    public void setScriptLanguage(String scriptLanguage) {
        this.scriptLanguage = scriptLanguage;
    }
    
    public Boolean getEnableMonitoring() {
        return enableMonitoring;
    }
    
    public void setEnableMonitoring(Boolean enableMonitoring) {
        this.enableMonitoring = enableMonitoring;
    }
    
    public String getCustomMetrics() {
        return customMetrics;
    }
    
    public void setCustomMetrics(String customMetrics) {
        this.customMetrics = customMetrics;
    }
    
    public String getCustomProperties() {
        return customProperties;
    }
    
    public void setCustomProperties(String customProperties) {
        this.customProperties = customProperties;
    }
    
    public String getTags() {
        return tags;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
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