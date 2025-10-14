package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 测试脚本模型类
 * 用于管理性能测试脚本的创建、存储、版本控制等
 */
@Entity
@Table(name = "test_scripts")
public class TestScript {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "脚本名称不能为空")
    @Column(nullable = false, length = 200)
    private String name;
    
    @NotBlank(message = "脚本编号不能为空")
    @Column(nullable = false, unique = true, length = 50)
    private String scriptCode;
    
    @Column(length = 1000)
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;
    
    @NotNull(message = "脚本类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ScriptType type = ScriptType.JMETER;
    
    @NotNull(message = "脚本状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ScriptStatus status = ScriptStatus.DRAFT;
    
    @NotBlank(message = "脚本创建人不能为空")
    @Column(nullable = false, length = 100)
    private String creator;
    
    @Column(length = 100)
    private String maintainer;
    
    @Column(length = 100)
    private String category; // 脚本分类
    
    @Column(length = 500)
    private String tags; // 标签，逗号分隔
    
    @NotNull(message = "版本号不能为空")
    @Column(nullable = false, length = 20)
    private String version = "1.0.0";
    
    @Column(name = "is_template", nullable = false)
    private Boolean isTemplate = false; // 是否为模板脚本
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_script_id")
    private TestScript parentScript; // 父脚本（用于版本控制）
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_script_id")
    private ScriptTemplate templateScript; // 基于的模板脚本
    
    @Column(columnDefinition = "LONGTEXT")
    private String content; // 脚本内容
    
    @Column(name = "file_path", length = 500)
    private String filePath; // 脚本文件路径
    
    @Column(name = "file_size")
    private Long fileSize; // 文件大小（字节）
    
    @Column(name = "file_hash", length = 64)
    private String fileHash; // 文件MD5哈希值
    
    @Enumerated(EnumType.STRING)
    @Column(name = "load_test_engine", length = 20)
    private LoadTestEngine loadTestEngine = LoadTestEngine.JMETER;
    
    @Column(columnDefinition = "TEXT")
    private String parameters; // 脚本参数配置（JSON格式）
    
    @Column(columnDefinition = "TEXT")
    private String variables; // 脚本变量配置（JSON格式）
    
    @Column(columnDefinition = "TEXT")
    private String testData; // 测试数据配置
    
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
    
    @OneToMany(mappedBy = "script", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ScriptVersion> versions; // 版本历史
    
    @OneToMany(mappedBy = "testScript", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TestCase> testCases; // 关联的测试用例
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 脚本类型枚举
    public enum ScriptType {
        JMETER("JMeter脚本"),
        GATLING("Gatling脚本"),
        LOCUST("Locust脚本"),
        K6("K6脚本"),
        ARTILLERY("Artillery脚本"),
        CUSTOM("自定义脚本");
        
        private final String description;
        
        ScriptType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 脚本状态枚举
    public enum ScriptStatus {
        DRAFT("草稿"),
        VALIDATING("验证中"),
        VALID("验证通过"),
        INVALID("验证失败"),
        PUBLISHED("已发布"),
        DEPRECATED("已废弃"),
        ARCHIVED("已归档");
        
        private final String description;
        
        ScriptStatus(String description) {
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
    
    public String getScriptCode() {
        return scriptCode;
    }
    
    public void setScriptCode(String scriptCode) {
        this.scriptCode = scriptCode;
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
    
    public ScriptType getType() {
        return type;
    }
    
    public void setType(ScriptType type) {
        this.type = type;
    }
    
    public ScriptStatus getStatus() {
        return status;
    }
    
    public void setStatus(ScriptStatus status) {
        this.status = status;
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
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
    
    public Boolean getIsTemplate() {
        return isTemplate;
    }
    
    public void setIsTemplate(Boolean isTemplate) {
        this.isTemplate = isTemplate;
    }
    
    public TestScript getParentScript() {
        return parentScript;
    }
    
    public void setParentScript(TestScript parentScript) {
        this.parentScript = parentScript;
    }
    
    public ScriptTemplate getTemplateScript() {
        return templateScript;
    }
    
    public void setTemplateScript(ScriptTemplate templateScript) {
        this.templateScript = templateScript;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getFileHash() {
        return fileHash;
    }
    
    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }
    
    public LoadTestEngine getLoadTestEngine() {
        return loadTestEngine;
    }
    
    public void setLoadTestEngine(LoadTestEngine loadTestEngine) {
        this.loadTestEngine = loadTestEngine;
    }
    
    public String getParameters() {
        return parameters;
    }
    
    public void setParameters(String parameters) {
        this.parameters = parameters;
    }
    
    public String getVariables() {
        return variables;
    }
    
    public void setVariables(String variables) {
        this.variables = variables;
    }
    
    public String getTestData() {
        return testData;
    }
    
    public void setTestData(String testData) {
        this.testData = testData;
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
    
    public List<ScriptVersion> getVersions() {
        return versions;
    }
    
    public void setVersions(List<ScriptVersion> versions) {
        this.versions = versions;
    }
    
    public List<TestCase> getTestCases() {
        return testCases;
    }
    
    public void setTestCases(List<TestCase> testCases) {
        this.testCases = testCases;
    }
}