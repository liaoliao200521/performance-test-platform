package com.performance.service;

import com.performance.report.PerformanceReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 性能测试报告服务接口
 * 提供性能测试报告的业务逻辑处理
 */
public interface PerformanceReportService {
    
    /**
     * 保存性能测试报告
     */
    PerformanceReport saveReport(PerformanceReport report);
    
    /**
     * 根据报告ID查找报告
     */
    Optional<PerformanceReport> findById(Long id);
    
    /**
     * 根据执行ID查找报告
     */
    List<PerformanceReport> findByExecutionId(String executionId);
    
    /**
     * 根据报告名称查找报告
     */
    List<PerformanceReport> findByReportName(String reportName);
    
    /**
     * 根据报告状态查找报告
     */
    List<PerformanceReport> findByReportStatus(PerformanceReport.ReportStatus reportStatus);
    
    /**
     * 根据报告类型查找报告
     */
    List<PerformanceReport> findByReportType(PerformanceReport.ReportType reportType);
    
    /**
     * 根据创建时间范围查找报告
     */
    List<PerformanceReport> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找所有报告
     */
    Page<PerformanceReport> findAll(Pageable pageable);
    
    /**
     * 根据执行ID分页查找报告
     */
    Page<PerformanceReport> findByExecutionId(String executionId, Pageable pageable);
    
    /**
     * 根据报告状态分页查找报告
     */
    Page<PerformanceReport> findByReportStatus(PerformanceReport.ReportStatus reportStatus, Pageable pageable);
    
    /**
     * 根据报告类型分页查找报告
     */
    Page<PerformanceReport> findByReportType(PerformanceReport.ReportType reportType, Pageable pageable);
    
    /**
     * 根据报告名称模糊查找报告
     */
    Page<PerformanceReport> findByReportNameContaining(String reportName, Pageable pageable);
    
    /**
     * 根据生成者查找报告
     */
    List<PerformanceReport> findByGeneratedBy(String generatedBy);
    
    /**
     * 根据性能评分范围查找报告
     */
    List<PerformanceReport> findByPerformanceScoreBetween(Integer minScore, Integer maxScore);
    
    /**
     * 生成性能测试报告
     */
    PerformanceReport generateReport(String executionId, String reportName, PerformanceReport.ReportType reportType, 
                                   PerformanceReport.ReportFormat reportFormat);
    
    /**
     * 更新报告状态
     */
    PerformanceReport updateReportStatus(Long id, PerformanceReport.ReportStatus status);
    
    /**
     * 更新报告内容
     */
    PerformanceReport updateReportContent(Long id, String reportContent);
    
    /**
     * 更新性能评分
     */
    PerformanceReport updatePerformanceScore(Long id, Integer score);
    
    /**
     * 增加下载次数
     */
    PerformanceReport incrementDownloadCount(Long id);
    
    /**
     * 删除报告
     */
    void deleteById(Long id);
    
    /**
     * 根据执行ID删除报告
     */
    void deleteByExecutionId(String executionId);
    
    /**
     * 获取报告统计信息
     */
    ReportStatistics getReportStatistics();
    
    /**
     * 获取指定时间范围内的报告数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取指定状态的报告数量
     */
    long countByReportStatus(PerformanceReport.ReportStatus reportStatus);
    
    /**
     * 获取指定类型的报告数量
     */
    long countByReportType(PerformanceReport.ReportType reportType);
    
    /**
     * 报告统计信息类
     */
    class ReportStatistics {
        private long totalReports;
        private long completedReports;
        private long failedReports;
        private long generatingReports;
        private double avgGenerationTime;
        private long totalDownloads;
        private Double avgPerformanceScore;
        
        public ReportStatistics() {}
        
        public ReportStatistics(long totalReports, long completedReports, long failedReports, 
                              long generatingReports, double avgGenerationTime, long totalDownloads,
                              Double avgPerformanceScore) {
            this.totalReports = totalReports;
            this.completedReports = completedReports;
            this.failedReports = failedReports;
            this.generatingReports = generatingReports;
            this.avgGenerationTime = avgGenerationTime;
            this.totalDownloads = totalDownloads;
            this.avgPerformanceScore = avgPerformanceScore;
        }
        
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
        
        public double getAvgGenerationTime() {
            return avgGenerationTime;
        }
        
        public void setAvgGenerationTime(double avgGenerationTime) {
            this.avgGenerationTime = avgGenerationTime;
        }
        
        public long getTotalDownloads() {
            return totalDownloads;
        }
        
        public void setTotalDownloads(long totalDownloads) {
            this.totalDownloads = totalDownloads;
        }
        
        public Double getAvgPerformanceScore() {
            return avgPerformanceScore;
        }
        
        public void setAvgPerformanceScore(Double avgPerformanceScore) {
            this.avgPerformanceScore = avgPerformanceScore;
        }
    }
}