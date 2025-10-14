package com.performance.report;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 经验沉淀实体类
 * 用于存储和管理性能测试中的经验、问题和解决方案
 */
@Entity
@Table(name = "experience_repositories", indexes = {
    @Index(name = "idx_title", columnList = "title"),
    @Index(name = "idx_category", columnList = "category"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
public class ExperienceRepository {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200字符")
    @Column(name = "title", nullable = false, length = 200)
    private String title;
    
    /**
     * 分类
     */
    @NotBlank(message = "分类不能为空")
    @Size(max = 50, message = "分类长度不能超过50字符")
    @Column(name = "category", nullable = false, length = 50)
    private String category;
    
    /**
     * 问题描述
     */
    @NotBlank(message = "问题描述不能为空")
    @Lob
    @Column(name = "problem_description")
    private String problemDescription;
    
    /**
     * 解决方案
     */
    @Lob
    @Column(name = "solution")
    private String solution;
    
    /**
     * 相关技术
     */
    @Size(max = 200, message = "相关技术长度不能超过200字符")
    @Column(name = "related_technologies", length = 200)
    private String relatedTechnologies;
    
    /**
     * 重要性等级
     */
    @Min(value = 1, message = "重要性等级不能小于1")
    @Max(value = 5, message = "重要性等级不能大于5")
    @Column(name = "importance_level")
    private Integer importanceLevel = 3;
    
    /**
     * 使用频率
     */
    @Min(value = 0, message = "使用频率不能为负数")
    @Column(name = "usage_frequency")
    private Integer usageFrequency = 0;
    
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
    
    /**
     * 是否公开
     */
    @Column(name = "is_public")
    private Boolean isPublic = false;
    
    // 构造函数
    public ExperienceRepository() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public ExperienceRepository(String title, String category, String problemDescription, String solution) {
        this();
        this.title = title;
        this.category = category;
        this.problemDescription = problemDescription;
        this.solution = solution;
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
     * 增加使用频率
     */
    public void incrementUsageFrequency() {
        this.usageFrequency = (this.usageFrequency == null) ? 1 : this.usageFrequency + 1;
    }
    
    /**
     * 检查是否为高重要性
     */
    public boolean isHighImportance() {
        return this.importanceLevel != null && this.importanceLevel >= 4;
    }
    
    /**
     * 检查是否为高频使用
     */
    public boolean isHighFrequency() {
        return this.usageFrequency != null && this.usageFrequency >= 10;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getProblemDescription() {
        return problemDescription;
    }
    
    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }
    
    public String getSolution() {
        return solution;
    }
    
    public void setSolution(String solution) {
        this.solution = solution;
    }
    
    public String getRelatedTechnologies() {
        return relatedTechnologies;
    }
    
    public void setRelatedTechnologies(String relatedTechnologies) {
        this.relatedTechnologies = relatedTechnologies;
    }
    
    public Integer getImportanceLevel() {
        return importanceLevel;
    }
    
    public void setImportanceLevel(Integer importanceLevel) {
        this.importanceLevel = importanceLevel;
    }
    
    public Integer getUsageFrequency() {
        return usageFrequency;
    }
    
    public void setUsageFrequency(Integer usageFrequency) {
        this.usageFrequency = usageFrequency;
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
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExperienceRepository that = (ExperienceRepository) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "ExperienceRepository{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", importanceLevel=" + importanceLevel +
                ", usageFrequency=" + usageFrequency +
                ", isPublic=" + isPublic +
                ", createdAt=" + createdAt +
                '}';
    }
}