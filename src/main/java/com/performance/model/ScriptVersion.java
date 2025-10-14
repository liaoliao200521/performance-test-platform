package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 脚本版本管理模型类
 * 用于管理测试脚本的版本控制
 */
@Entity
@Table(name = "script_versions")
public class ScriptVersion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "关联脚本不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "script_id", nullable = false)
    private TestScript script;
    
    @NotBlank(message = "版本号不能为空")
    @Column(nullable = false, length = 20)
    private String version;
    
    @Column(length = 500)
    private String changeLog; // 变更日志
    
    @NotBlank(message = "创建人不能为空")
    @Column(nullable = false, length = 100)
    private String creator;
    
    @NotNull(message = "版本状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VersionStatus status = VersionStatus.ACTIVE;
    
    @Column(columnDefinition = "LONGTEXT")
    private String content; // 该版本的脚本内容
    
    @Column(name = "file_path", length = 500)
    private String filePath; // 该版本的文件路径
    
    @Column(name = "file_size")
    private Long fileSize; // 文件大小
    
    @Column(name = "file_hash", length = 64)
    private String fileHash; // 文件哈希值
    
    @Column(columnDefinition = "TEXT")
    private String parameters; // 该版本的参数配置
    
    @Column(columnDefinition = "TEXT")
    private String variables; // 该版本的变量配置
    
    @Column(name = "is_stable", nullable = false)
    private Boolean isStable = false; // 是否为稳定版本
    
    @Column(name = "is_current", nullable = false)
    private Boolean isCurrent = false; // 是否为当前版本
    
    @Column(name = "download_count", columnDefinition = "INT DEFAULT 0")
    private Integer downloadCount = 0; // 下载次数
    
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
    
    // 版本状态枚举
    public enum VersionStatus {
        ACTIVE("激活"),
        DEPRECATED("废弃"),
        DELETED("已删除");
        
        private final String description;
        
        VersionStatus(String description) {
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
    
    public TestScript getScript() {
        return script;
    }
    
    public void setScript(TestScript script) {
        this.script = script;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
    
    public String getChangeLog() {
        return changeLog;
    }
    
    public void setChangeLog(String changeLog) {
        this.changeLog = changeLog;
    }
    
    public String getCreator() {
        return creator;
    }
    
    public void setCreator(String creator) {
        this.creator = creator;
    }
    
    public VersionStatus getStatus() {
        return status;
    }
    
    public void setStatus(VersionStatus status) {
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
    
    public Boolean getIsStable() {
        return isStable;
    }
    
    public void setIsStable(Boolean isStable) {
        this.isStable = isStable;
    }
    
    public Boolean getIsCurrent() {
        return isCurrent;
    }
    
    public void setIsCurrent(Boolean isCurrent) {
        this.isCurrent = isCurrent;
    }
    
    public Integer getDownloadCount() {
        return downloadCount;
    }
    
    public void setDownloadCount(Integer downloadCount) {
        this.downloadCount = downloadCount;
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