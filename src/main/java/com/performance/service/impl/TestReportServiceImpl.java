package com.performance.service.impl;

import com.performance.model.TestReport;
import com.performance.repository.TestReportRepository;
import com.performance.service.TestReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 测试报告服务实现类
 * 实现测试报告的业务逻辑处理
 */
@Service
@Transactional
public class TestReportServiceImpl implements TestReportService {
    
    @Autowired
    private TestReportRepository testReportRepository;
    
    @Override
    public TestReport saveReport(TestReport report) {
        return testReportRepository.save(report);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TestReport> findById(Long id) {
        return testReportRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TestReport> findByExecutionId(String executionId) {
        List<TestReport> reports = testReportRepository.findByExecutionId(executionId);
        return reports.isEmpty() ? Optional.empty() : Optional.of(reports.get(0));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestReport> findByReportName(String reportName) {
        return testReportRepository.findByReportName(reportName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestReport> findByReportStatus(TestReport.ReportStatus reportStatus) {
        return testReportRepository.findByReportStatus(reportStatus);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestReport> findByReportType(TestReport.ReportType reportType) {
        return testReportRepository.findByReportType(reportType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestReport> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return testReportRepository.findByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestReport> findAll(Pageable pageable) {
        return testReportRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestReport> findByExecutionId(String executionId, Pageable pageable) {
        return testReportRepository.findByExecutionId(executionId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestReport> findByReportStatus(TestReport.ReportStatus reportStatus, Pageable pageable) {
        return testReportRepository.findByReportStatus(reportStatus, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestReport> findByReportType(TestReport.ReportType reportType, Pageable pageable) {
        return testReportRepository.findByReportType(reportType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestReport> findByReportNameContaining(String reportName, Pageable pageable) {
        return testReportRepository.findByReportNameContaining(reportName, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestReport> findByGeneratedBy(String generatedBy) {
        return testReportRepository.findByGeneratedBy(generatedBy);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestReport> findByPerformanceScoreBetween(Integer minScore, Integer maxScore) {
        return testReportRepository.findByPerformanceScoreBetween(minScore, maxScore);
    }
    
    @Override
    public TestReport generateReport(String executionId, String reportName, TestReport.ReportType reportType,
                                   TestReport.ReportFormat reportFormat) {
        TestReport report = new TestReport();
        report.setExecutionId(executionId);
        report.setReportName(reportName);
        report.setReportType(reportType);
        report.setReportFormat(reportFormat);
        report.setReportStatus(TestReport.ReportStatus.GENERATING);
        report.setGeneratedBy("System");
        return saveReport(report);
    }
    
    @Override
    public TestReport updateReportStatus(Long id, TestReport.ReportStatus status) {
        Optional<TestReport> reportOpt = findById(id);
        if (reportOpt.isPresent()) {
            TestReport report = reportOpt.get();
            report.setReportStatus(status);
            return saveReport(report);
        }
        return null;
    }
    
    @Override
    public TestReport updateReportContent(Long id, String reportContent) {
        Optional<TestReport> reportOpt = findById(id);
        if (reportOpt.isPresent()) {
            TestReport report = reportOpt.get();
            report.setReportContent(reportContent);
            report.setReportStatus(TestReport.ReportStatus.COMPLETED);
            report.setGeneratedAt(LocalDateTime.now());
            return saveReport(report);
        }
        return null;
    }
    
    @Override
    public TestReport updatePerformanceScore(Long id, Integer score) {
        Optional<TestReport> reportOpt = findById(id);
        if (reportOpt.isPresent()) {
            TestReport report = reportOpt.get();
            report.setPerformanceScore(score);
            return saveReport(report);
        }
        return null;
    }
    
    @Override
    public TestReport incrementDownloadCount(Long id) {
        Optional<TestReport> reportOpt = findById(id);
        if (reportOpt.isPresent()) {
            TestReport report = reportOpt.get();
            report.setDownloadCount(report.getDownloadCount() + 1);
            report.setLastDownloadedAt(LocalDateTime.now());
            return saveReport(report);
        }
        return null;
    }
    
    @Override
    public void deleteById(Long id) {
        testReportRepository.deleteById(id);
    }
    
    @Override
    public void deleteByExecutionId(String executionId) {
        testReportRepository.deleteByExecutionId(executionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public TestReport.ReportStatistics getReportStatistics() {
        Object[] stats = testReportRepository.getReportStatistics();
        TestReport.ReportStatistics statistics = new TestReport.ReportStatistics();
        if (stats != null && stats.length > 0) {
            Object[] data = (Object[]) stats[0];
            statistics.setTotalReports(data[0] != null ? ((Number) data[0]).longValue() : 0L);
            statistics.setCompletedReports(data[1] != null ? ((Number) data[1]).longValue() : 0L);
            statistics.setFailedReports(data[2] != null ? ((Number) data[2]).longValue() : 0L);
            statistics.setGeneratingReports(data[3] != null ? ((Number) data[3]).longValue() : 0L);
            statistics.setAverageGenerationTime(data[4] != null ? ((Number) data[4]).doubleValue() : 0.0);
            statistics.setTotalDownloads(data[5] != null ? ((Number) data[5]).longValue() : 0L);
        }
        statistics.setAveragePerformanceScore(testReportRepository.getAveragePerformanceScore());
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return testReportRepository.countByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByReportStatus(TestReport.ReportStatus reportStatus) {
        return testReportRepository.countByReportStatus(reportStatus);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByReportType(TestReport.ReportType reportType) {
        return testReportRepository.countByReportType(reportType);
    }
}