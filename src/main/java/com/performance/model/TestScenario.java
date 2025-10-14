package com.performance.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 测试场景模型类
 */
@Entity
@Table(name = "test_scenarios")
public class TestScenario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 1000)
    private String description;
    
    @Column
    private String category; // 场景分类
    
    @Column
    private String businessFlow; // 业务流程
    
    @Column
    private String preconditions; // 前置条件
    
    @Column
    private String testSteps; // 测试步骤
    
    @Column
    private String expectedResults; // 预期结果
    
    @Column
    private String riskLevel; // 风险等级：LOW, MEDIUM, HIGH, CRITICAL
    
    @Column
    private Integer priority = 1; // 优先级（1-5，1最高）
    
    @Column
    private Boolean enabled = true; // 是否启用
    
    @Column(name = "creator")
    private String creator; // 创建人
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 添加projectId字段，用于存储项目ID
    @Column(name = "project_id", insertable = false, updatable = false)
    private Long projectId;
    
    @ManyToOne
    @JoinColumn(name = "project_id")
    @JsonIgnore
    private Project project;
    
    // 添加@JsonIgnoreProperties注解，避免循环引用，但允许序列化projectId
    @JsonProperty("projectId")
    public Long getProjectId() {
        if (projectId != null) {
            return projectId;
        }
        return project != null ? project.getId() : null;
    }
    
    // 添加setter方法，用于接收前端传入的projectId
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
        // 如果设置了projectId但没有设置project对象，则根据projectId查找并设置project对象
        if (this.project == null && projectId != null) {
            // 注意：这里我们不能直接访问ProjectRepository，所以需要在service层处理
        }
    }
    
    @OneToMany(mappedBy = "scenario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<TestPlan> testPlans;
    
    // 与ScenarioConfig的关联关系
    @OneToMany(mappedBy = "scenario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ScenarioConfig> scenarioConfigs;
    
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
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getBusinessFlow() {
        return businessFlow;
    }
    
    public void setBusinessFlow(String businessFlow) {
        this.businessFlow = businessFlow;
    }
    
    public String getPreconditions() {
        return preconditions;
    }
    
    public void setPreconditions(String preconditions) {
        this.preconditions = preconditions;
    }
    
    public String getTestSteps() {
        return testSteps;
    }
    
    public void setTestSteps(String testSteps) {
        this.testSteps = testSteps;
    }
    
    public String getExpectedResults() {
        return expectedResults;
    }
    
    public void setExpectedResults(String expectedResults) {
        this.expectedResults = expectedResults;
    }
    
    public String getRiskLevel() {
        return riskLevel;
    }
    
    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
    
    public String getCreator() {
        return creator;
    }
    
    public void setCreator(String creator) {
        this.creator = creator;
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
    
    public Project getProject() {
        return project;
    }
    
    public void setProject(Project project) {
        this.project = project;
    }
    
    public List<TestPlan> getTestPlans() {
        return testPlans;
    }
    
    public void setTestPlans(List<TestPlan> testPlans) {
        this.testPlans = testPlans;
    }
    
    // ScenarioConfigs的getter和setter
    public List<ScenarioConfig> getScenarioConfigs() {
        return scenarioConfigs;
    }
    
    public void setScenarioConfigs(List<ScenarioConfig> scenarioConfigs) {
        this.scenarioConfigs = scenarioConfigs;
    }
}





