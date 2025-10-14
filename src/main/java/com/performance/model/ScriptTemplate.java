package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 脚本模板管理模型类
 * 用于管理预定义的脚本模板
 */
@Entity
@Table(name = "script_templates")
public class ScriptTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "模板名称不能为空")
    @Column(nullable = false, length = 200)
    private String name;
    
    @NotBlank(message = "模板编号不能为空")
    @Column(nullable = false, unique = true, length = 50)
    private String templateCode;
    
    @Column(length = 1000)
    private String description;
    
    @NotNull(message = "模板类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TestScript.ScriptType type;
    
    @NotBlank(message = "模板创建人不能为空")
    @Column(nullable = false, length = 100)
    private String creator;
    
    @Column(length = 100)
    private String category; // 模板分类
    
    @Column(length = 500)
    private String tags; // 标签
    
    @NotNull(message = "模板状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TemplateStatus status = TemplateStatus.ACTIVE;
    
    @Column(columnDefinition = "LONGTEXT")
    private String content; // 模板内容
    
    @Column(name = "file_path", length = 500)
    private String filePath; // 模板文件路径
    
    @Column(columnDefinition = "TEXT")
    private String defaultParameters; // 默认参数配置
    
    @Column(columnDefinition = "TEXT")
    private String defaultVariables; // 默认变量配置
    
    @Column(columnDefinition = "TEXT")
    private String configSchema; // 配置参数的JSON Schema
    
    @Column(name = "usage_count", columnDefinition = "INT DEFAULT 0")
    private Integer usageCount = 0; // 使用次数
    
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = true; // 是否公开模板
    
    @Column(name = "is_system", nullable = false)
    private Boolean isSystem = false; // 是否系统内置模板
    
    @Column(name = "sort_order", columnDefinition = "INT DEFAULT 0")
    private Integer sortOrder = 0; // 排序顺序
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "templateScript", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TestScript> derivedScripts; // 基于此模板创建的脚本
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 模板状态枚举
    public enum TemplateStatus {
        ACTIVE("激活"),
        INACTIVE("未激活"),
        DEPRECATED("废弃");
        
        private final String description;
        
        TemplateStatus(String description) {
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
    
    public String getTemplateCode() {
        return templateCode;
    }
    
    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public TestScript.ScriptType getType() {
        return type;
    }
    
    public void setType(TestScript.ScriptType type) {
        this.type = type;
    }
    
    public String getCreator() {
        return creator;
    }
    
    public void setCreator(String creator) {
        this.creator = creator;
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
    
    public TemplateStatus getStatus() {
        return status;
    }
    
    public void setStatus(TemplateStatus status) {
        this.status = status;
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
    
    public String getDefaultParameters() {
        return defaultParameters;
    }
    
    public void setDefaultParameters(String defaultParameters) {
        this.defaultParameters = defaultParameters;
    }
    
    public String getDefaultVariables() {
        return defaultVariables;
    }
    
    public void setDefaultVariables(String defaultVariables) {
        this.defaultVariables = defaultVariables;
    }
    
    public String getConfigSchema() {
        return configSchema;
    }
    
    public void setConfigSchema(String configSchema) {
        this.configSchema = configSchema;
    }
    
    public Integer getUsageCount() {
        return usageCount;
    }
    
    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public Boolean getIsSystem() {
        return isSystem;
    }
    
    public void setIsSystem(Boolean isSystem) {
        this.isSystem = isSystem;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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
    
    public List<TestScript> getDerivedScripts() {
        return derivedScripts;
    }
    
    public void setDerivedScripts(List<TestScript> derivedScripts) {
        this.derivedScripts = derivedScripts;
    }
}