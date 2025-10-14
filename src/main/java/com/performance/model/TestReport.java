package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 测试报告实体类
 * 用于存储和管理性能测试报告
 */
@Entity
@Table(name = "test_reports", indexes = {
    @Index(name = "idx_test_execution_id", columnList = "execution_id"),
    @Index(name = "idx_test_report_type", columnList = "report_type"),
    @Index(name = "idx_report_status", columnList = "report_status"),
    @Index(name = "idx_test_created_at", columnList = "created_at")
})
public class TestReport {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 执行ID - 关联到测试执行结果
     */
    @NotBlank(message = "执行ID不能为空")
    @Size(max = 50, message = "执行ID长度不能超过50字符")
    @Column(name = "execution_id", nullable = false, length = 50)
    private String executionId;
    
    /**
     * 报告名称
     */
    @NotBlank(message = "报告名称不能为空")
    @Size(max = 100, message = "报告名称长度不能超过100字符")
    @Column(name = "report_name", nullable = false, length = 100)
    private String reportName;
    
    /**
     * 报告类型
     */
    @NotNull(message = "报告类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false)
    private ReportType reportType;
    
    /**
     * 报告状态
     */
    @NotNull(message = "报告状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "report_status", nullable = false)
    private ReportStatus reportStatus = ReportStatus.GENERATING;
    
    /**
     * 报告格式
     */
    @NotNull(message = "报告格式不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "report_format", nullable = false)
    private ReportFormat reportFormat;
    
    /**
     * 报告内容（JSON格式）
     */
    @Lob
    @Column(name = "report_content")
    private String reportContent;
    
    /**
     * 报告摘要
     */
    @Size(max = 1000, message = "报告摘要长度不能超过1000字符")
    @Column(name = "report_summary", length = 1000)
    private String reportSummary;
    
    /**
     * 测试结论
     */
    @Size(max = 500, message = "测试结论长度不能超过500字符")
    @Column(name = "test_conclusion", length = 500)
    private String testConclusion;
    
    /**
     * 性能评分（0-100）
     */
    @Min(value = 0, message = "性能评分不能小于0")
    @Max(value = 100, message = "性能评分不能大于100")
    @Column(name = "performance_score")
    private Integer performanceScore;
    
    /**
     * 报告文件路径
     */
    @Size(max = 500, message = "报告文件路径长度不能超过500字符")
    @Column(name = "file_path", length = 500)
    private String filePath;
    
    /**
     * 报告文件大小（字节）
     */
    @Min(value = 0, message = "文件大小不能为负数")
    @Column(name = "file_size")
    private Long fileSize;
    
    /**
     * 生成者
     */
    @Size(max = 50, message = "生成者长度不能超过50字符")
    @Column(name = "generated_by", length = 50)
    private String generatedBy;
    
    /**
     * 生成开始时间
     */
    @Column(name = "generation_start_time")
    private LocalDateTime generationStartTime;
    
    /**
     * 生成结束时间
     */
    @Column(name = "generation_end_time")
    private LocalDateTime generationEndTime;

    /**
     * 生成时间
     */
    @Column(name = "generated_at")
    private LocalDateTime generatedAt;
    
    /**
     * 生成耗时（毫秒）
     */
    @Min(value = 0, message = "生成耗时不能为负数")
    @Column(name = "generation_duration_ms")
    private Long generationDurationMs;
    
    /**
     * 错误信息
     */
    @Size(max = 1000, message = "错误信息长度不能超过1000字符")
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    
    /**
     * 下载次数
     */
    @Min(value = 0, message = "下载次数不能为负数")
    @Column(name = "download_count")
    private Integer downloadCount = 0;
    
    /**
     * 最后下载时间
     */
    @Column(name = "last_download_time")
    private LocalDateTime lastDownloadTime;

    /**
     * 最后下载时间
     */
    @Column(name = "last_downloaded_at")
    private LocalDateTime lastDownloadedAt;
    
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
     * 报告类型枚举
     */
    public enum ReportType {
        SUMMARY("摘要报告"),
        DETAILED("详细报告"),
        COMPARISON("对比报告"),
        TREND("趋势报告"),
        EXECUTIVE("管理层报告");
        
        private final String description;
        
        ReportType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 报告状态枚举
     */
    public enum ReportStatus {
        GENERATING("生成中"),
        COMPLETED("已完成"),
        FAILED("生成失败"),
        CANCELLED("已取消");
        
        private final String description;
        
        ReportStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 报告格式枚举
     */
    public enum ReportFormat {
        HTML("HTML网页"),
        PDF("PDF文档"),
        EXCEL("Excel表格"),
        JSON("JSON数据"),
        CSV("CSV表格");
        
        private final String description;
        
        ReportFormat(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 报告统计信息类
     */
    public static class ReportStatistics {
        private long totalReports;
        private long completedReports;
        private long failedReports;
        private long generatingReports;
        private double averageGenerationTime;
        private long totalDownloads;
        private Double averagePerformanceScore;
        
        public ReportStatistics() {}
        
        // Getters and Setters
        public long getTotalReports() {
            return totalReports;
        }
        
        public void setTotalReports(long totalReports) {
            this.totalReports = totalReports;
        }
        
        public long getCompletedReports() {
            return completedReports;
        }
        
        public void setCompletedReports(long completedReports) {
            this.completedReports = completedReports;
        }
        
        public long getFailedReports() {
            return failedReports;
        }
        
        public void setFailedReports(long failedReports) {
            this.failedReports = failedReports;
        }
        
        public long getGeneratingReports() {
            return generatingReports;
        }
        
        public void setGeneratingReports(long generatingReports) {
            this.generatingReports = generatingReports;
        }
        
        public double getAverageGenerationTime() {
            return averageGenerationTime;
        }
        
        public void setAverageGenerationTime(double averageGenerationTime) {
            this.averageGenerationTime = averageGenerationTime;
        }
        
        public long getTotalDownloads() {
            return totalDownloads;
        }
        
        public void setTotalDownloads(long totalDownloads) {
            this.totalDownloads = totalDownloads;
        }
        
        public Double getAveragePerformanceScore() {
            return averagePerformanceScore;
        }
        
        public void setAveragePerformanceScore(Double averagePerformanceScore) {
            this.averagePerformanceScore = averagePerformanceScore;
        }
    }
    
    // 构造函数
    public TestReport() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.reportStatus = ReportStatus.GENERATING;
        this.downloadCount = 0;
    }
    
    public TestReport(String executionId, String reportName, ReportType reportType, ReportFormat reportFormat) {
        this();
        this.executionId = executionId;
        this.reportName = reportName;
        this.reportType = reportType;
        this.reportFormat = reportFormat;
        this.generationStartTime = LocalDateTime.now();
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
        
        // 自动计算生成耗时
        if (generationStartTime != null && generationEndTime != null) {
            generationDurationMs = java.time.Duration.between(generationStartTime, generationEndTime).toMillis();
        }
    }
    
    // 业务方法
    
    /**
     * 开始生成报告
     */
    public void startGeneration(String generatedBy) {
        this.reportStatus = ReportStatus.GENERATING;
        this.generatedBy = generatedBy;
        this.generationStartTime = LocalDateTime.now();
        this.errorMessage = null;
    }
    
    /**
     * 完成报告生成
     */
    public void completeGeneration(String filePath, Long fileSize) {
        this.reportStatus = ReportStatus.COMPLETED;
        this.generationEndTime = LocalDateTime.now();
        this.filePath = filePath;
        this.fileSize = fileSize;
        
        if (this.generationStartTime != null) {
            this.generationDurationMs = java.time.Duration.between(this.generationStartTime, this.generationEndTime).toMillis();
        }
    }
    
    /**
     * 报告生成失败
     */
    public void failGeneration(String errorMessage) {
        this.reportStatus = ReportStatus.FAILED;
        this.generationEndTime = LocalDateTime.now();
        this.errorMessage = errorMessage;
        
        if (this.generationStartTime != null) {
            this.generationDurationMs = java.time.Duration.between(this.generationStartTime, this.generationEndTime).toMillis();
        }
    }
    
    /**
     * 取消报告生成
     */
    public void cancelGeneration() {
        this.reportStatus = ReportStatus.CANCELLED;
        this.generationEndTime = LocalDateTime.now();
        
        if (this.generationStartTime != null) {
            this.generationDurationMs = java.time.Duration.between(this.generationStartTime, this.generationEndTime).toMillis();
        }
    }
    
    /**
     * 记录下载
     */
    public void recordDownload() {
        this.downloadCount++;
        this.lastDownloadTime = LocalDateTime.now();
    }
    
    /**
     * 检查报告是否可用
     */
    public boolean isAvailable() {
        return ReportStatus.COMPLETED.equals(this.reportStatus) && 
               this.filePath != null && !this.filePath.trim().isEmpty();
    }
    
    /**
     * 检查报告是否正在生成
     */
    public boolean isGenerating() {
        return ReportStatus.GENERATING.equals(this.reportStatus);
    }
    
    /**
     * 获取生成耗时描述
     */
    public String getGenerationDurationDescription() {
        if (generationDurationMs == null) {
            return "未知";
        }
        
        if (generationDurationMs < 1000) {
            return generationDurationMs + "毫秒";
        } else if (generationDurationMs < 60000) {
            return String.format("%.1f秒", generationDurationMs / 1000.0);
        } else {
            return String.format("%.1f分钟", generationDurationMs / 60000.0);
        }
    }
    
    /**
     * 获取文件大小描述
     */
    public String getFileSizeDescription() {
        if (fileSize == null) {
            return "未知";
        }
        
        if (fileSize < 1024) {
            return fileSize + "B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.1fKB", fileSize / 1024.0);
        } else {
            return String.format("%.1fMB", fileSize / (1024.0 * 1024.0));
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getExecutionId() {
        return executionId;
    }
    
    public void setExecutionId(String executionId) {
        this.executionId = executionId;
    }
    
    public String getReportName() {
        return reportName;
    }
    
    public void setReportName(String reportName) {
        this.reportName = reportName;
    }
    
    public ReportType getReportType() {
        return reportType;
    }
    
    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }
    
    public ReportStatus getReportStatus() {
        return reportStatus;
    }
    
    public void setReportStatus(ReportStatus reportStatus) {
        this.reportStatus = reportStatus;
    }
    
    public ReportFormat getReportFormat() {
        return reportFormat;
    }
    
    public void setReportFormat(ReportFormat reportFormat) {
        this.reportFormat = reportFormat;
    }
    
    public String getReportContent() {
        return reportContent;
    }
    
    public void setReportContent(String reportContent) {
        this.reportContent = reportContent;
    }
    
    public String getReportSummary() {
        return reportSummary;
    }
    
    public void setReportSummary(String reportSummary) {
        this.reportSummary = reportSummary;
    }
    
    public String getTestConclusion() {
        return testConclusion;
    }
    
    public void setTestConclusion(String testConclusion) {
        this.testConclusion = testConclusion;
    }
    
    public Integer getPerformanceScore() {
        return performanceScore;
    }
    
    public void setPerformanceScore(Integer performanceScore) {
        this.performanceScore = performanceScore;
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
    
    public String getGeneratedBy() {
        return generatedBy;
    }
    
    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = generatedBy;
    }
    
    public LocalDateTime getGenerationStartTime() {
        return generationStartTime;
    }
    
    public void setGenerationStartTime(LocalDateTime generationStartTime) {
        this.generationStartTime = generationStartTime;
    }
    
    public LocalDateTime getGenerationEndTime() {
        return generationEndTime;
    }
    
    public void setGenerationEndTime(LocalDateTime generationEndTime) {
        this.generationEndTime = generationEndTime;
    }
    
    public Long getGenerationDurationMs() {
        return generationDurationMs;
    }
    
    public void setGenerationDurationMs(Long generationDurationMs) {
        this.generationDurationMs = generationDurationMs;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public Integer getDownloadCount() {
        return downloadCount;
    }
    
    public void setDownloadCount(Integer downloadCount) {
        this.downloadCount = downloadCount;
    }
    
    public LocalDateTime getLastDownloadTime() {
        return lastDownloadTime;
    }
    
    public void setLastDownloadTime(LocalDateTime lastDownloadTime) {
        this.lastDownloadTime = lastDownloadTime;
    }
    
    public LocalDateTime getLastDownloadedAt() {
        return lastDownloadedAt;
    }
    
    public void setLastDownloadedAt(LocalDateTime lastDownloadedAt) {
        this.lastDownloadedAt = lastDownloadedAt;
    }
    
    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }
    
    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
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
        TestReport that = (TestReport) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "TestReport{" +
                "id=" + id +
                ", executionId='" + executionId + '\'' +
                ", reportName='" + reportName + '\'' +
                ", reportType=" + reportType +
                ", reportStatus=" + reportStatus +
                ", reportFormat=" + reportFormat +
                ", performanceScore=" + performanceScore +
                ", createdAt=" + createdAt +
                '}';
    }
}