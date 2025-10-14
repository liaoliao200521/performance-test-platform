package com.performance.service;

import com.performance.model.TestReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 测试报告服务接口
 * 提供测试报告的业务逻辑处理
 */
public interface TestReportService {
    
    /**
     * 保存测试报告
     */
    TestReport saveReport(TestReport report);
    
    /**
     * 根据报告ID查找报告
     */
    Optional<TestReport> findById(Long id);
    
    /**
     * 根据执行ID查找报告
     */
    Optional<TestReport> findByExecutionId(String executionId);
    
    /**
     * 根据报告名称查找报告
     */
    List<TestReport> findByReportName(String reportName);
    
    /**
     * 根据报告状态查找报告
     */
    List<TestReport> findByReportStatus(TestReport.ReportStatus reportStatus);
    
    /**
     * 根据报告类型查找报告
     */
    List<TestReport> findByReportType(TestReport.ReportType reportType);
    
    /**
     * 根据创建时间范围查找报告
     */
    List<TestReport> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找所有报告
     */
    Page<TestReport> findAll(Pageable pageable);
    
    /**
     * 根据执行ID分页查找报告
     */
    Page<TestReport> findByExecutionId(String executionId, Pageable pageable);
    
    /**
     * 根据报告状态分页查找报告
     */
    Page<TestReport> findByReportStatus(TestReport.ReportStatus reportStatus, Pageable pageable);
    
    /**
     * 根据报告类型分页查找报告
     */
    Page<TestReport> findByReportType(TestReport.ReportType reportType, Pageable pageable);
    
    /**
     * 根据报告名称模糊查找报告
     */
    Page<TestReport> findByReportNameContaining(String reportName, Pageable pageable);
    
    /**
     * 根据执行者查找报告
     */
    List<TestReport> findByGeneratedBy(String generatedBy);
    
    /**
     * 根据性能评分范围查找报告
     */
    List<TestReport> findByPerformanceScoreBetween(Integer minScore, Integer maxScore);
    
    /**
     * 生成测试报告
     */
    TestReport generateReport(String executionId, String reportName, TestReport.ReportType reportType, 
                             TestReport.ReportFormat reportFormat);
    
    /**
     * 更新报告状态
     */
    TestReport updateReportStatus(Long id, TestReport.ReportStatus status);
    
    /**
     * 更新报告内容
     */
    TestReport updateReportContent(Long id, String reportContent);
    
    /**
     * 更新性能评分
     */
    TestReport updatePerformanceScore(Long id, Integer score);
    
    /**
     * 增加下载次数
     */
    TestReport incrementDownloadCount(Long id);
    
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
    TestReport.ReportStatistics getReportStatistics();
    
    /**
     * 获取指定时间范围内的报告数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取指定状态的报告数量
     */
    long countByReportStatus(TestReport.ReportStatus reportStatus);
    
    /**
     * 获取指定类型的报告数量
     */
    long countByReportType(TestReport.ReportType reportType);
}