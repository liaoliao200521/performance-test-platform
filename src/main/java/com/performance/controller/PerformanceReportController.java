package com.performance.controller;

import com.performance.report.PerformanceReport;
import com.performance.service.PerformanceReportService;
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

/**
 * 性能测试报告Controller
 * 提供性能测试报告的API接口
 */
@Api(tags = "性能测试报告管理")
@RestController
@RequestMapping("/api/performance-reports")
@CrossOrigin(origins = "*")
public class PerformanceReportController {
    
    private static final Logger logger = LoggerFactory.getLogger(PerformanceReportController.class);
    
    @Autowired
    private PerformanceReportService reportService;
    
    @ApiOperation("保存性能测试报告")
    @PostMapping
    public ResponseEntity<PerformanceReport> saveReport(@Valid @RequestBody PerformanceReport report) {
        try {
            PerformanceReport saved = reportService.saveReport(report);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            logger.error("保存性能测试报告失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据报告ID查找报告")
    @GetMapping("/{id}")
    public ResponseEntity<PerformanceReport> getReportById(@PathVariable Long id) {
        try {
            PerformanceReport report = reportService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Report not found with ID: " + id));
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            logger.error("查找报告失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("根据执行ID查找报告")
    @GetMapping("/execution/{executionId}")
    public ResponseEntity<List<PerformanceReport>> getReportsByExecutionId(@PathVariable String executionId) {
        List<PerformanceReport> reports = reportService.findByExecutionId(executionId);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("分页查询所有报告")
    @GetMapping
    public ResponseEntity<Page<PerformanceReport>> getAllReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PerformanceReport> reports = reportService.findAll(pageable);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据报告名称查找报告")
    @GetMapping("/name/{reportName}")
    public ResponseEntity<List<PerformanceReport>> getReportsByName(@PathVariable String reportName) {
        List<PerformanceReport> reports = reportService.findByReportName(reportName);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据报告状态查找报告")
    @GetMapping("/status/{reportStatus}")
    public ResponseEntity<List<PerformanceReport>> getReportsByStatus(@PathVariable PerformanceReport.ReportStatus reportStatus) {
        List<PerformanceReport> reports = reportService.findByReportStatus(reportStatus);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据报告类型查找报告")
    @GetMapping("/type/{reportType}")
    public ResponseEntity<List<PerformanceReport>> getReportsByType(@PathVariable PerformanceReport.ReportType reportType) {
        List<PerformanceReport> reports = reportService.findByReportType(reportType);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据创建时间范围查找报告")
    @GetMapping("/date-range")
    public ResponseEntity<List<PerformanceReport>> getReportsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<PerformanceReport> reports = reportService.findByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据报告名称模糊查找报告")
    @GetMapping("/search")
    public ResponseEntity<Page<PerformanceReport>> searchReports(
            @RequestParam String reportName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PerformanceReport> reports = reportService.findByReportNameContaining(reportName, pageable);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据生成者查找报告")
    @GetMapping("/generated-by/{generatedBy}")
    public ResponseEntity<List<PerformanceReport>> getReportsByGeneratedBy(@PathVariable String generatedBy) {
        List<PerformanceReport> reports = reportService.findByGeneratedBy(generatedBy);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("根据性能评分范围查找报告")
    @GetMapping("/score-range")
    public ResponseEntity<List<PerformanceReport>> getReportsByScoreRange(
            @RequestParam Integer minScore,
            @RequestParam Integer maxScore) {
        List<PerformanceReport> reports = reportService.findByPerformanceScoreBetween(minScore, maxScore);
        return ResponseEntity.ok(reports);
    }
    
    @ApiOperation("生成性能测试报告")
    @PostMapping("/generate")
    public ResponseEntity<PerformanceReport> generateReport(
            @RequestParam String executionId,
            @RequestParam String reportName,
            @RequestParam PerformanceReport.ReportType reportType,
            @RequestParam PerformanceReport.ReportFormat reportFormat) {
        try {
            PerformanceReport report = reportService.generateReport(executionId, reportName, reportType, reportFormat);
            return ResponseEntity.status(HttpStatus.CREATED).body(report);
        } catch (Exception e) {
            logger.error("生成性能测试报告失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("更新报告状态")
    @PutMapping("/{id}/status")
    public ResponseEntity<PerformanceReport> updateReportStatus(
            @PathVariable Long id,
            @RequestParam PerformanceReport.ReportStatus status) {
        try {
            PerformanceReport report = reportService.updateReportStatus(id, status);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            logger.error("更新报告状态失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("更新报告内容")
    @PutMapping("/{id}/content")
    public ResponseEntity<PerformanceReport> updateReportContent(
            @PathVariable Long id,
            @RequestBody String reportContent) {
        try {
            PerformanceReport report = reportService.updateReportContent(id, reportContent);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            logger.error("更新报告内容失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("增加下载次数")
    @PostMapping("/{id}/download")
    public ResponseEntity<PerformanceReport> incrementDownloadCount(@PathVariable Long id) {
        try {
            PerformanceReport report = reportService.incrementDownloadCount(id);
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
    public ResponseEntity<PerformanceReportService.ReportStatistics> getReportStatistics() {
        PerformanceReportService.ReportStatistics statistics = reportService.getReportStatistics();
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
    public ResponseEntity<Long> countReportsByStatus(@PathVariable PerformanceReport.ReportStatus reportStatus) {
        long count = reportService.countByReportStatus(reportStatus);
        return ResponseEntity.ok(count);
    }
    
    @ApiOperation("获取指定类型的报告数量")
    @GetMapping("/count/type/{reportType}")
    public ResponseEntity<Long> countReportsByType(@PathVariable PerformanceReport.ReportType reportType) {
        long count = reportService.countByReportType(reportType);
        return ResponseEntity.ok(count);
    }
}