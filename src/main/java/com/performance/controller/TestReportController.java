package com.performance.controller;

import com.performance.model.TestReport;
import com.performance.service.TestReportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 测试报告Controller
 * 提供测试报告的API接口
 */
@Api(tags = "测试报告管理")
@RestController
@RequestMapping("/api/test-reports")
@CrossOrigin(origins = "*")
public class TestReportController {
    
    private static final Logger logger = LoggerFactory.getLogger(TestReportController.class);
    
    @Autowired
    private TestReportService reportService;
    
    @ApiOperation("保存测试报告")
    @PostMapping
    public ResponseEntity<TestReport> saveReport(@Valid @RequestBody TestReport report) {
        try {
            TestReport saved = reportService.saveReport(report);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            logger.error("保存测试报告失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据报告ID查找报告")
    @GetMapping("/{id}")
    public ResponseEntity<TestReport> getReportById(@PathVariable Long id) {
        Optional<TestReport> report = reportService.findById(id);
        return report.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("根据执行ID查找报告")
    @GetMapping("/execution/{executionId}")
    public ResponseEntity<TestReport> getReportByExecutionId(@PathVariable String executionId) {
        Optional<TestReport> report = reportService.findByExecutionId(executionId);
        return report.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("分页查询所有报告")
    @GetMapping
    public ResponseEntity<Page<TestReport>> getAllReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TestReport> reports = reportService.findAll(pageable);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据报告名称查找报告")
    @GetMapping("/name/{reportName}")
    public ResponseEntity<List<TestReport>> getReportsByName(@PathVariable String reportName) {
        List<TestReport> reports = reportService.findByReportName(reportName);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据报告状态查找报告")
    @GetMapping("/status/{reportStatus}")
    public ResponseEntity<List<TestReport>> getReportsByStatus(@PathVariable TestReport.ReportStatus reportStatus) {
        List<TestReport> reports = reportService.findByReportStatus(reportStatus);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据报告类型查找报告")
    @GetMapping("/type/{reportType}")
    public ResponseEntity<List<TestReport>> getReportsByType(@PathVariable TestReport.ReportType reportType) {
        List<TestReport> reports = reportService.findByReportType(reportType);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据创建时间范围查找报告")
    @GetMapping("/date-range")
    public ResponseEntity<List<TestReport>> getReportsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<TestReport> reports = reportService.findByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据报告名称模糊查找报告")
    @GetMapping("/search")
    public ResponseEntity<Page<TestReport>> searchReports(
            @RequestParam String reportName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TestReport> reports = reportService.findByReportNameContaining(reportName, pageable);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据执行者查找报告")
    @GetMapping("/generated-by/{generatedBy}")
    public ResponseEntity<List<TestReport>> getReportsByGeneratedBy(@PathVariable String generatedBy) {
        List<TestReport> reports = reportService.findByGeneratedBy(generatedBy);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据性能评分范围查找报告")
    @GetMapping("/score-range")
    public ResponseEntity<List<TestReport>> getReportsByScoreRange(
            @RequestParam Integer minScore,
            @RequestParam Integer maxScore) {
        List<TestReport> reports = reportService.findByPerformanceScoreBetween(minScore, maxScore);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("生成测试报告")
    @PostMapping("/generate")
    public ResponseEntity<TestReport> generateReport(
            @RequestParam String executionId,
            @RequestParam String reportName,
            @RequestParam TestReport.ReportType reportType,
            @RequestParam TestReport.ReportFormat reportFormat) {
        try {
            TestReport report = reportService.generateReport(executionId, reportName, reportType, reportFormat);
            return ResponseEntity.status(HttpStatus.CREATED).body(report);
        } catch (Exception e) {
            logger.error("生成测试报告失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("更新报告状态")
    @PutMapping("/{id}/status")
    public ResponseEntity<TestReport> updateReportStatus(
            @PathVariable Long id,
            @RequestParam TestReport.ReportStatus status) {
        try {
            TestReport report = reportService.updateReportStatus(id, status);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            logger.error("更新报告状态失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("增加下载次数")
    @PostMapping("/{id}/download")
    public ResponseEntity<TestReport> incrementDownloadCount(@PathVariable Long id) {
        try {
            TestReport report = reportService.incrementDownloadCount(id);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            logger.error("增加下载次数失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("删除报告")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id) {
        try {
            reportService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除报告失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("获取报告统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<TestReport.ReportStatistics> getReportStatistics() {
        TestReport.ReportStatistics statistics = reportService.getReportStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取指定时间范围内的报告数量")
    @GetMapping("/count/date-range")
    public ResponseEntity<Long> countReportsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        long count = reportService.countByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(count);
    }
    
    @ApiOperation("获取指定状态的报告数量")
    @GetMapping("/count/status/{reportStatus}")
    public ResponseEntity<Long> countReportsByStatus(@PathVariable TestReport.ReportStatus reportStatus) {
        long count = reportService.countByReportStatus(reportStatus);
        return ResponseEntity.ok(count);
    }
    
    @ApiOperation("获取指定类型的报告数量")
    @GetMapping("/count/type/{reportType}")
    public ResponseEntity<Long> countReportsByType(@PathVariable TestReport.ReportType reportType) {
        long count = reportService.countByReportType(reportType);
        return ResponseEntity.ok(count);
    }
}