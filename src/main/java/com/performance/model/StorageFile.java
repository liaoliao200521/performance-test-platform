package com.performance.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 文件存储模型类
 * 用于管理OSS中存储的各种文件类型
 */
@Entity
@Table(name = "storage_files")
public class StorageFile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String fileName; // 文件名
    
    @Column(nullable = false)
    private String originalFileName; // 原始文件名
    
    @Column(nullable = false)
    private String filePath; // OSS中的文件路径
    
    @Column(nullable = false)
    private String fileUrl; // 文件访问URL
    
    @Column(nullable = false)
    private String fileType; // 文件类型：JMX, CSV, PLUGIN, OTHER
    
    @Column(nullable = false)
    private String mimeType; // MIME类型
    
    @Column(nullable = false)
    private Long fileSize; // 文件大小（字节）
    
    @Column(length = 1000)
    private String description; // 文件描述
    
    @Column
    private String tags; // 标签，逗号分隔
    
    @Column
    private String version; // 文件版本
    
    @Column
    private String checksum; // 文件校验和（MD5/SHA256）
    
    @Column
    private String bucketName; // OSS存储桶名称
    
    @Column
    private String region; // OSS区域
    
    @Column
    private Boolean isPublic = false; // 是否公开访问
    
    @Column
    private String uploader; // 上传者
    
    @Column(name = "upload_time")
    private LocalDateTime uploadTime; // 上传时间
    
    @Column(name = "last_access_time")
    private LocalDateTime lastAccessTime; // 最后访问时间
    
    @Column(name = "access_count")
    private Long accessCount = 0L; // 访问次数
    
    @Column
    private String status = "ACTIVE"; // 文件状态：ACTIVE, DELETED, ARCHIVED
    
    @Column(name = "expire_time")
    private LocalDateTime expireTime; // 过期时间
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 关联关系
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project; // 关联的项目
    
    @ManyToOne
    @JoinColumn(name = "test_case_id")
    private TestCase testCase; // 关联的测试用例
    
    @ManyToOne
    @JoinColumn(name = "test_suite_id")
    private TestSuite testSuite; // 关联的测试用例集
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (uploadTime == null) {
            uploadTime = LocalDateTime.now();
        }
        if (lastAccessTime == null) {
            lastAccessTime = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 增加访问次数
    public void incrementAccessCount() {
        this.accessCount++;
        this.lastAccessTime = LocalDateTime.now();
    }
    
    // 检查文件是否过期
    public boolean isExpired() {
        return expireTime != null && LocalDateTime.now().isAfter(expireTime);
    }
    
    // 检查文件是否可访问
    public boolean isAccessible() {
        return "ACTIVE".equals(status) && !isExpired();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getOriginalFileName() {
        return originalFileName;
    }
    
    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public String getFileUrl() {
        return fileUrl;
    }
    
    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }
    
    public String getFileType() {
        return fileType;
    }
    
    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
    
    public String getMimeType() {
        return mimeType;
    }
    
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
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
    
    public String getChecksum() {
        return checksum;
    }
    
    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }
    
    public String getBucketName() {
        return bucketName;
    }
    
    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }
    
    public String getRegion() {
        return region;
    }
    
    public void setRegion(String region) {
        this.region = region;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public String getUploader() {
        return uploader;
    }
    
    public void setUploader(String uploader) {
        this.uploader = uploader;
    }
    
    public LocalDateTime getUploadTime() {
        return uploadTime;
    }
    
    public void setUploadTime(LocalDateTime uploadTime) {
        this.uploadTime = uploadTime;
    }
    
    public LocalDateTime getLastAccessTime() {
        return lastAccessTime;
    }
    
    public void setLastAccessTime(LocalDateTime lastAccessTime) {
        this.lastAccessTime = lastAccessTime;
    }
    
    public Long getAccessCount() {
        return accessCount;
    }
    
    public void setAccessCount(Long accessCount) {
        this.accessCount = accessCount;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getExpireTime() {
        return expireTime;
    }
    
    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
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
    
    public TestCase getTestCase() {
        return testCase;
    }
    
    public void setTestCase(TestCase testCase) {
        this.testCase = testCase;
    }
    
    public TestSuite getTestSuite() {
        return testSuite;
    }
    
    public void setTestSuite(TestSuite testSuite) {
        this.testSuite = testSuite;
    }
    
    /**
     * 文件类型枚举
     */
    public enum FileType {
        JMX("JMeter测试脚本"),
        CSV("数据文件"),
        PLUGIN("插件文件"),
        LOG("日志文件"),
        REPORT("测试报告"),
        CONFIG("配置文件"),
        OTHER("其他文件");
        
        private final String description;
        
        FileType(String description) {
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
