package com.performance.report;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 报告模板实体类
 * 用于存储和管理报告生成模板
 */
@Entity
@Table(name = "report_templates")
public class ReportTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 模板名称
     */
    @NotBlank(message = "模板名称不能为空")
    @Size(max = 100, message = "模板名称长度不能超过100字符")
    @Column(name = "template_name", nullable = false, length = 100)
    private String templateName;
    
    /**
     * 模板类型
     */
    @NotBlank(message = "模板类型不能为空")
    @Size(max = 50, message = "模板类型长度不能超过50字符")
    @Column(name = "template_type", nullable = false, length = 50)
    private String templateType;
    
    /**
     * 模板内容（JSON格式）
     */
    @Lob
    @Column(name = "template_content")
    private String templateContent;
    
    /**
     * 模板描述
     */
    @Size(max = 500, message = "模板描述长度不能超过500字符")
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 是否为默认模板
     */
    @Column(name = "is_default")
    private Boolean isDefault = false;
    
    /**
     * 创建者
     */
    @Size(max = 50, message = "创建者长度不能超过50字符")
    @Column(name = "created_by", length = 50)
    private String createdBy;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 构造函数
    public ReportTemplate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public ReportTemplate(String templateName, String templateType, String templateContent) {
        this();
        this.templateName = templateName;
        this.templateType = templateType;
        this.templateContent = templateContent;
    }
    
    // JPA回调方法
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 业务方法
    
    /**
     * 设置为默认模板
     */
    public void setAsDefault() {
        this.isDefault = true;
    }
    
    /**
     * 取消默认模板
     */
    public void unsetAsDefault() {
        this.isDefault = false;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTemplateName() {
        return templateName;
    }
    
    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }
    
    public String getTemplateType() {
        return templateType;
    }
    
    public void setTemplateType(String templateType) {
        this.templateType = templateType;
    }
    
    public String getTemplateContent() {
        return templateContent;
    }
    
    public void setTemplateContent(String templateContent) {
        this.templateContent = templateContent;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Boolean getIsDefault() {
        return isDefault;
    }
    
    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReportTemplate that = (ReportTemplate) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "ReportTemplate{" +
                "id=" + id +
                ", templateName='" + templateName + '\'' +
                ", templateType='" + templateType + '\'' +
                ", isDefault=" + isDefault +
                ", createdAt=" + createdAt +
                '}';
    }
}