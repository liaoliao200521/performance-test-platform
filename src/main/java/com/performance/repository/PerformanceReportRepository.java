package com.performance.repository;

import com.performance.report.PerformanceReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 性能测试报告数据访问层接口
 * 提供性能测试报告的数据库操作
 */
@Repository
public interface PerformanceReportRepository extends JpaRepository<PerformanceReport, Long> {
    
    /**
     * 根据报告名称查找报告
     */
    List<PerformanceReport> findByReportName(String reportName);
    
    /**
     * 根据执行ID查找报告
     */
    List<PerformanceReport> findByExecutionId(String executionId);
    
    /**
     * 根据报告类型查找报告
     */
    List<PerformanceReport> findByReportType(PerformanceReport.ReportType reportType);
    
    /**
     * 根据报告状态查找报告
     */
    List<PerformanceReport> findByReportStatus(PerformanceReport.ReportStatus reportStatus);
    
    /**
     * 根据报告格式查找报告
     */
    List<PerformanceReport> findByReportFormat(PerformanceReport.ReportFormat reportFormat);
    
    /**
     * 根据生成者查找报告
     */
    List<PerformanceReport> findByGeneratedBy(String generatedBy);
    
    /**
     * 根据创建时间范围查找报告
     */
    List<PerformanceReport> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据报告名称分页查找报告
     */
    Page<PerformanceReport> findByReportName(String reportName, Pageable pageable);
    
    /**
     * 根据执行ID分页查找报告
     */
    Page<PerformanceReport> findByExecutionId(String executionId, Pageable pageable);
    
    /**
     * 根据报告类型分页查找报告
     */
    Page<PerformanceReport> findByReportType(PerformanceReport.ReportType reportType, Pageable pageable);
    
    /**
     * 根据报告状态分页查找报告
     */
    Page<PerformanceReport> findByReportStatus(PerformanceReport.ReportStatus reportStatus, Pageable pageable);
    
    /**
     * 根据生成者分页查找报告
     */
    Page<PerformanceReport> findByGeneratedBy(String generatedBy, Pageable pageable);
    
    /**
     * 根据报告名称模糊查找报告
     */
    @Query("SELECT pr FROM PerformanceReport pr WHERE pr.reportName LIKE %:reportName%")
    List<PerformanceReport> findByReportNameContaining(@Param("reportName") String reportName);
    
    /**
     * 根据报告名称模糊查找报告（分页）
     */
    @Query("SELECT pr FROM PerformanceReport pr WHERE pr.reportName LIKE %:reportName%")
    Page<PerformanceReport> findByReportNameContaining(@Param("reportName") String reportName, Pageable pageable);
    
    /**
     * 查找已完成的报告
     */
    @Query("SELECT pr FROM PerformanceReport pr WHERE pr.reportStatus = 'COMPLETED'")
    List<PerformanceReport> findCompletedReports();
    
    /**
     * 查找正在生成的报告
     */
    @Query("SELECT pr FROM PerformanceReport pr WHERE pr.reportStatus = 'GENERATING'")
    List<PerformanceReport> findGeneratingReports();
    
    /**
     * 查找生成失败的报告
     */
    @Query("SELECT pr FROM PerformanceReport pr WHERE pr.reportStatus = 'FAILED'")
    List<PerformanceReport> findFailedReports();
    
    /**
     * 查找最新的N个报告
     */
    @Query("SELECT pr FROM PerformanceReport pr ORDER BY pr.createdAt DESC")
    Page<PerformanceReport> findLatestReports(Pageable pageable);
    
    /**
     * 根据执行ID查找最新的报告
     */
    @Query("SELECT pr FROM PerformanceReport pr WHERE pr.executionId = :executionId ORDER BY pr.createdAt DESC")
    Optional<PerformanceReport> findLatestByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 根据性能评分范围查找报告
     */
    @Query("SELECT pr FROM PerformanceReport pr WHERE pr.performanceScore BETWEEN :minScore AND :maxScore")
    List<PerformanceReport> findByPerformanceScoreBetween(@Param("minScore") Integer minScore, @Param("maxScore") Integer maxScore);
    
    /**
     * 查找高分报告（性能评分大于等于指定值）
     */
    @Query("SELECT pr FROM PerformanceReport pr WHERE pr.performanceScore >= :minScore")
    List<PerformanceReport> findHighScoreReports(@Param("minScore") Integer minScore);
    
    /**
     * 查找指定时间范围内的报告数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计各报告状态的数量
     */
    @Query("SELECT pr.reportStatus, COUNT(pr) FROM PerformanceReport pr GROUP BY pr.reportStatus")
    List<Object[]> countByReportStatus();
    
    /**
     * 根据报告状态统计报告数量
     */
    @Query("SELECT COUNT(pr) FROM PerformanceReport pr WHERE pr.reportStatus = :reportStatus")
    long countByReportStatus(@Param("reportStatus") PerformanceReport.ReportStatus reportStatus);
    
    /**
     * 统计各报告类型的数量
     */
    @Query("SELECT pr.reportType, COUNT(pr) FROM PerformanceReport pr GROUP BY pr.reportType")
    List<Object[]> countByReportType();
    
    /**
     * 根据报告类型统计报告数量
     */
    @Query("SELECT COUNT(pr) FROM PerformanceReport pr WHERE pr.reportType = :reportType")
    long countByReportType(@Param("reportType") PerformanceReport.ReportType reportType);
    
    /**
     * 统计各报告格式的数量
     */
    @Query("SELECT pr.reportFormat, COUNT(pr) FROM PerformanceReport pr GROUP BY pr.reportFormat")
    List<Object[]> countByReportFormat();
    
    /**
     * 统计各生成者的报告数量
     */
    @Query("SELECT pr.generatedBy, COUNT(pr) FROM PerformanceReport pr WHERE pr.generatedBy IS NOT NULL GROUP BY pr.generatedBy")
    List<Object[]> countByGeneratedBy();
    
    /**
     * 获取报告统计信息
     */
    @Query("SELECT " +
           "COUNT(pr) as totalReports, " +
           "SUM(CASE WHEN pr.reportStatus = 'COMPLETED' THEN 1 ELSE 0 END) as completedReports, " +
           "SUM(CASE WHEN pr.reportStatus = 'FAILED' THEN 1 ELSE 0 END) as failedReports, " +
           "SUM(CASE WHEN pr.reportStatus = 'GENERATING' THEN 1 ELSE 0 END) as generatingReports, " +
           "AVG(pr.generationDurationMs) as avgGenerationTime, " +
           "SUM(pr.downloadCount) as totalDownloads, " +
           "AVG(pr.performanceScore) as avgPerformanceScore " +
           "FROM PerformanceReport pr")
    Object[] getReportStatistics();
    
    /**
     * 更新报告状态
     */
    @Modifying
    @Query("UPDATE PerformanceReport pr SET pr.reportStatus = :status, pr.updatedAt = :updatedAt WHERE pr.id = :id")
    int updateReportStatus(@Param("id") Long id, 
                          @Param("status") PerformanceReport.ReportStatus status, 
                          @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 更新报告内容
     */
    @Modifying
    @Query("UPDATE PerformanceReport pr SET pr.reportContent = :content, pr.updatedAt = :updatedAt WHERE pr.id = :id")
    int updateReportContent(@Param("id") Long id, 
                           @Param("content") String content, 
                           @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 增加下载次数
     */
    @Modifying
    @Query("UPDATE PerformanceReport pr SET pr.downloadCount = pr.downloadCount + 1, pr.updatedAt = :updatedAt WHERE pr.id = :id")
    int incrementDownloadCount(@Param("id") Long id, @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 删除指定时间之前的报告
     */
    @Modifying
    @Query("DELETE FROM PerformanceReport pr WHERE pr.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
}