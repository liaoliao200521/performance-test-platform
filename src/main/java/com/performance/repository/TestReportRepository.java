package com.performance.repository;

import com.performance.model.TestReport;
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
 * 测试报告数据访问层接口
 * 提供测试报告的数据库操作
 */
@Repository
public interface TestReportRepository extends JpaRepository<TestReport, Long> {
    
    /**
     * 根据执行ID查找报告
     */
    List<TestReport> findByExecutionId(String executionId);
    
    /**
     * 根据执行ID分页查找报告
     */
    Page<TestReport> findByExecutionId(String executionId, Pageable pageable);
    
    /**
     * 根据报告类型查找报告
     */
    List<TestReport> findByReportType(TestReport.ReportType reportType);
    
    /**
     * 根据报告类型分页查找报告
     */
    Page<TestReport> findByReportType(TestReport.ReportType reportType, Pageable pageable);
    
    /**
     * 根据报告状态查找报告
     */
    List<TestReport> findByReportStatus(TestReport.ReportStatus reportStatus);
    
    /**
     * 根据报告状态分页查找报告
     */
    Page<TestReport> findByReportStatus(TestReport.ReportStatus reportStatus, Pageable pageable);
    
    /**
     * 根据报告格式查找报告
     */
    List<TestReport> findByReportFormat(TestReport.ReportFormat reportFormat);
    
    /**
     * 根据生成者查找报告
     */
    List<TestReport> findByGeneratedBy(String generatedBy);
    
    /**
     * 根据报告名称查找
     */
    List<TestReport> findByReportName(String reportName);

    /**
     * 根据报告名称模糊查找
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.reportName LIKE %:reportName%")
    List<TestReport> findByReportNameContaining(@Param("reportName") String reportName);

    /**
     * 根据报告名称模糊查找（分页）
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.reportName LIKE %:reportName%")
    Page<TestReport> findByReportNameContaining(@Param("reportName") String reportName, Pageable pageable);
    
    /**
     * 查找指定时间范围内创建的报告
     */
    List<TestReport> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找指定时间范围内创建的报告
     */
    Page<TestReport> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 查找已完成的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.reportStatus = 'COMPLETED'")
    List<TestReport> findCompletedReports();
    
    /**
     * 分页查找已完成的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.reportStatus = 'COMPLETED'")
    Page<TestReport> findCompletedReports(Pageable pageable);
    
    /**
     * 查找正在生成的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.reportStatus = 'GENERATING'")
    List<TestReport> findGeneratingReports();
    
    /**
     * 查找生成失败的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.reportStatus = 'FAILED'")
    List<TestReport> findFailedReports();
    
    /**
     * 查找最新的N个报告
     */
    @Query("SELECT tr FROM TestReport tr ORDER BY tr.createdAt DESC")
    Page<TestReport> findLatestReports(Pageable pageable);
    
    /**
     * 查找指定执行的最新报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.executionId = :executionId " +
           "ORDER BY tr.createdAt DESC")
    Optional<TestReport> findLatestByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 查找指定执行和报告类型的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.executionId = :executionId " +
           "AND tr.reportType = :reportType")
    Optional<TestReport> findByExecutionIdAndReportType(@Param("executionId") String executionId,
                                                        @Param("reportType") TestReport.ReportType reportType);
    
    /**
     * 查找性能评分高于指定值的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.performanceScore > :score")
    List<TestReport> findByPerformanceScoreGreaterThan(@Param("score") Integer score);
    
    /**
     * 查找文件大小超过指定值的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.fileSize > :fileSize")
    List<TestReport> findByFileSizeGreaterThan(@Param("fileSize") Long fileSize);
    
    /**
     * 查找下载次数超过指定值的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.downloadCount > :downloadCount")
    List<TestReport> findByDownloadCountGreaterThan(@Param("downloadCount") Integer downloadCount);
    
    /**
     * 查找生成耗时超过指定时间的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.generationDurationMs > :durationMs")
    List<TestReport> findByGenerationDurationMsGreaterThan(@Param("durationMs") Long durationMs);
    
    /**
     * 统计指定时间范围内的报告数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计各报告状态的数量
     */
    @Query("SELECT tr.reportStatus, COUNT(tr) FROM TestReport tr GROUP BY tr.reportStatus")
    List<Object[]> countByReportStatus();

    /**
     * 统计指定报告状态的数量
     */
    long countByReportStatus(TestReport.ReportStatus reportStatus);
    
    /**
     * 统计各报告类型的数量
     */
    @Query("SELECT tr.reportType, COUNT(tr) FROM TestReport tr GROUP BY tr.reportType")
    List<Object[]> countByReportType();

    /**
     * 统计指定报告类型的数量
     */
    long countByReportType(TestReport.ReportType reportType);
    
    /**
     * 统计各报告格式的数量
     */
    @Query("SELECT tr.reportFormat, COUNT(tr) FROM TestReport tr GROUP BY tr.reportFormat")
    List<Object[]> countByReportFormat();
    
    /**
     * 统计各生成者的报告数量
     */
    @Query("SELECT tr.generatedBy, COUNT(tr) FROM TestReport tr GROUP BY tr.generatedBy")
    List<Object[]> countByGeneratedBy();
    
    /**
     * 统计总下载次数
     */
    @Query("SELECT SUM(tr.downloadCount) FROM TestReport tr WHERE tr.downloadCount IS NOT NULL")
    Long getTotalDownloadCount();
    
    /**
     * 统计平均生成耗时
     */
    @Query("SELECT AVG(tr.generationDurationMs) FROM TestReport tr WHERE tr.generationDurationMs IS NOT NULL")
    Double getAverageGenerationDuration();
    
    /**
     * 统计总文件大小
     */
    @Query("SELECT SUM(tr.fileSize) FROM TestReport tr WHERE tr.fileSize IS NOT NULL")
    Long getTotalFileSize();
    
    /**
     * 查找热门报告（基于下载次数）
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.reportStatus = 'COMPLETED' " +
           "ORDER BY tr.downloadCount DESC")
    Page<TestReport> findPopularReports(Pageable pageable);
    
    /**
     * 查找最近下载的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.lastDownloadTime IS NOT NULL " +
           "ORDER BY tr.lastDownloadTime DESC")
    Page<TestReport> findRecentlyDownloadedReports(Pageable pageable);
    
    /**
     * 查找长时间未下载的报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.reportStatus = 'COMPLETED' " +
           "AND (tr.lastDownloadTime IS NULL OR tr.lastDownloadTime < :cutoffTime)")
    List<TestReport> findUnusedReports(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 查找大文件报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.fileSize > :sizeThreshold " +
           "ORDER BY tr.fileSize DESC")
    Page<TestReport> findLargeReports(@Param("sizeThreshold") Long sizeThreshold, Pageable pageable);
    
    /**
     * 获取报告生成统计信息
     */
    @Query("SELECT " +
           "COUNT(tr) as totalReports, " +
           "SUM(CASE WHEN tr.reportStatus = 'COMPLETED' THEN 1 ELSE 0 END) as completedReports, " +
           "SUM(CASE WHEN tr.reportStatus = 'FAILED' THEN 1 ELSE 0 END) as failedReports, " +
           "SUM(CASE WHEN tr.reportStatus = 'GENERATING' THEN 1 ELSE 0 END) as generatingReports, " +
           "AVG(tr.generationDurationMs) as avgGenerationTime, " +
           "SUM(tr.downloadCount) as totalDownloads " +
           "FROM TestReport tr")
    Object[] getReportStatistics();

    /**
     * 获取平均性能评分
     */
    @Query("SELECT AVG(tr.performanceScore) FROM TestReport tr WHERE tr.performanceScore IS NOT NULL")
    Double getAveragePerformanceScore();
    
    /**
     * 获取性能评分分布
     */
    @Query("SELECT " +
           "SUM(CASE WHEN tr.performanceScore >= 90 THEN 1 ELSE 0 END) as excellent, " +
           "SUM(CASE WHEN tr.performanceScore >= 80 AND tr.performanceScore < 90 THEN 1 ELSE 0 END) as good, " +
           "SUM(CASE WHEN tr.performanceScore >= 70 AND tr.performanceScore < 80 THEN 1 ELSE 0 END) as fair, " +
           "SUM(CASE WHEN tr.performanceScore >= 60 AND tr.performanceScore < 70 THEN 1 ELSE 0 END) as poor, " +
           "SUM(CASE WHEN tr.performanceScore < 60 THEN 1 ELSE 0 END) as bad " +
           "FROM TestReport tr WHERE tr.performanceScore IS NOT NULL")
    Object[] getPerformanceScoreDistribution();
    
    /**
     * 根据性能评分范围查找报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE tr.performanceScore BETWEEN :minScore AND :maxScore")
    List<TestReport> findByPerformanceScoreBetween(@Param("minScore") Integer minScore, @Param("maxScore") Integer maxScore);
    
    /**
     * 更新报告状态
     */
    @Modifying
    @Query("UPDATE TestReport tr SET tr.reportStatus = :status, tr.updatedAt = :updatedAt " +
           "WHERE tr.id = :id")
    int updateReportStatus(@Param("id") Long id, 
                          @Param("status") TestReport.ReportStatus status,
                          @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 更新报告文件信息
     */
    @Modifying
    @Query("UPDATE TestReport tr SET tr.filePath = :filePath, tr.fileSize = :fileSize, " +
           "tr.reportStatus = 'COMPLETED', tr.generationEndTime = :endTime, " +
           "tr.updatedAt = :updatedAt WHERE tr.id = :id")
    int updateReportFile(@Param("id") Long id,
                        @Param("filePath") String filePath,
                        @Param("fileSize") Long fileSize,
                        @Param("endTime") LocalDateTime endTime,
                        @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 更新下载统计
     */
    @Modifying
    @Query("UPDATE TestReport tr SET tr.downloadCount = tr.downloadCount + 1, " +
           "tr.lastDownloadTime = :downloadTime, tr.updatedAt = :updatedAt " +
           "WHERE tr.id = :id")
    int updateDownloadStats(@Param("id") Long id,
                           @Param("downloadTime") LocalDateTime downloadTime,
                           @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 删除指定时间之前创建的报告
     */
    @Modifying
    @Query("DELETE FROM TestReport tr WHERE tr.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 删除指定状态的报告
     */
    @Modifying
    @Query("DELETE FROM TestReport tr WHERE tr.reportStatus = :status")
    void deleteByReportStatus(@Param("status") TestReport.ReportStatus status);
    
    /**
     * 删除指定执行的所有报告
     */
    @Modifying
    @Query("DELETE FROM TestReport tr WHERE tr.executionId = :executionId")
    void deleteByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 复杂查询：根据多个条件查找报告
     */
    @Query("SELECT tr FROM TestReport tr WHERE " +
           "(:executionId IS NULL OR tr.executionId = :executionId) AND " +
           "(:reportType IS NULL OR tr.reportType = :reportType) AND " +
           "(:reportStatus IS NULL OR tr.reportStatus = :reportStatus) AND " +
           "(:reportFormat IS NULL OR tr.reportFormat = :reportFormat) AND " +
           "(:generatedBy IS NULL OR tr.generatedBy = :generatedBy) AND " +
           "(:startTime IS NULL OR tr.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR tr.createdAt <= :endTime) AND " +
           "(:minScore IS NULL OR tr.performanceScore >= :minScore) AND " +
           "(:maxScore IS NULL OR tr.performanceScore <= :maxScore)")
    Page<TestReport> findByMultipleConditions(
            @Param("executionId") String executionId,
            @Param("reportType") TestReport.ReportType reportType,
            @Param("reportStatus") TestReport.ReportStatus reportStatus,
            @Param("reportFormat") TestReport.ReportFormat reportFormat,
            @Param("generatedBy") String generatedBy,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("minScore") Integer minScore,
            @Param("maxScore") Integer maxScore,
            Pageable pageable);
}