package com.performance.controller;

import com.performance.model.PerformanceComparison;
import com.performance.service.PerformanceComparisonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
 * 性能比较分析Controller
 * 提供性能比较分析的API接口
 */
@Api(tags = "性能比较分析管理")
@RestController
@RequestMapping("/api/comparisons")
@CrossOrigin(origins = "*")
public class PerformanceComparisonController {
    
    private static final Logger logger = LoggerFactory.getLogger(PerformanceComparisonController.class);
    
    @Autowired
    private PerformanceComparisonService comparisonService;
    
    @ApiOperation("保存性能比较分析")
    @PostMapping
    public ResponseEntity<PerformanceComparison> saveComparison(@Valid @RequestBody PerformanceComparison comparison) {
        try {
            PerformanceComparison saved = comparisonService.saveComparison(comparison);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            logger.error("保存性能比较分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据ID查找比较分析")
    @GetMapping("/{id}")
    public ResponseEntity<PerformanceComparison> getComparisonById(@PathVariable Long id) {
        Optional<PerformanceComparison> comparison = comparisonService.findById(id);
        return comparison.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("根据比较名称查找比较分析")
    @GetMapping("/name/{comparisonName}")
    public ResponseEntity<PerformanceComparison> getComparisonByName(@PathVariable String comparisonName) {
        Optional<PerformanceComparison> comparison = comparisonService.findByComparisonName(comparisonName);
        return comparison.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("分页查询所有比较分析")
    @GetMapping
    public ResponseEntity<Page<PerformanceComparison>> getAllComparisons(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PerformanceComparison> comparisons = comparisonService.findAll(pageable);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("根据基线执行ID查找比较分析")
    @GetMapping("/baseline/{baselineExecutionId}")
    public ResponseEntity<List<PerformanceComparison>> getComparisonsByBaseline(@PathVariable String baselineExecutionId) {
        List<PerformanceComparison> comparisons = comparisonService.findByBaselineExecutionId(baselineExecutionId);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("根据目标执行ID查找比较分析")
    @GetMapping("/target/{targetExecutionId}")
    public ResponseEntity<List<PerformanceComparison>> getComparisonsByTarget(@PathVariable String targetExecutionId) {
        List<PerformanceComparison> comparisons = comparisonService.findByTargetExecutionId(targetExecutionId);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("根据比较状态查找比较分析")
    @GetMapping("/status/{comparisonStatus}")
    public ResponseEntity<List<PerformanceComparison>> getComparisonsByStatus(
            @PathVariable PerformanceComparison.ComparisonStatus comparisonStatus) {
        List<PerformanceComparison> comparisons = comparisonService.findByComparisonStatus(comparisonStatus);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("根据比较类型查找比较分析")
    @GetMapping("/type/{comparisonType}")
    public ResponseEntity<List<PerformanceComparison>> getComparisonsByType(
            @PathVariable PerformanceComparison.ComparisonType comparisonType) {
        List<PerformanceComparison> comparisons = comparisonService.findByComparisonType(comparisonType);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("根据创建时间范围查找比较分析")
    @GetMapping("/date-range")
    public ResponseEntity<List<PerformanceComparison>> getComparisonsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<PerformanceComparison> comparisons = comparisonService.findByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("根据比较名称模糊查找比较分析")
    @GetMapping("/search")
    public ResponseEntity<Page<PerformanceComparison>> searchComparisons(
            @RequestParam String comparisonName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PerformanceComparison> comparisons = comparisonService.findByComparisonNameContaining(comparisonName, pageable);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("根据执行者查找比较分析")
    @GetMapping("/executed-by/{executedBy}")
    public ResponseEntity<List<PerformanceComparison>> getComparisonsByExecutedBy(@PathVariable String executedBy) {
        List<PerformanceComparison> comparisons = comparisonService.findByExecutedBy(executedBy);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("根据总体性能变化查找比较分析")
    @GetMapping("/performance-change/{overallPerformanceChange}")
    public ResponseEntity<List<PerformanceComparison>> getComparisonsByPerformanceChange(
            @PathVariable PerformanceComparison.PerformanceChange overallPerformanceChange) {
        List<PerformanceComparison> comparisons = comparisonService.findByOverallPerformanceChange(overallPerformanceChange);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("查找包含指定执行ID的比较分析")
    @GetMapping("/execution/{executionId}")
    public ResponseEntity<List<PerformanceComparison>> getComparisonsByExecutionId(@PathVariable String executionId) {
        List<PerformanceComparison> comparisons = comparisonService.findByExecutionId(executionId);
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("查找已完成的比较分析")
    @GetMapping("/completed")
    public ResponseEntity<List<PerformanceComparison>> getCompletedComparisons() {
        List<PerformanceComparison> comparisons = comparisonService.findCompletedComparisons();
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("查找正在处理的比较分析")
    @GetMapping("/processing")
    public ResponseEntity<List<PerformanceComparison>> getProcessingComparisons() {
        List<PerformanceComparison> comparisons = comparisonService.findProcessingComparisons();
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("查找处理失败的比较分析")
    @GetMapping("/failed")
    public ResponseEntity<List<PerformanceComparison>> getFailedComparisons() {
        List<PerformanceComparison> comparisons = comparisonService.findFailedComparisons();
        return ResponseEntity.ok(comparisons);
    }
    
    @ApiOperation("创建性能比较分析")
    @PostMapping("/create")
    public ResponseEntity<PerformanceComparison> createComparison(
            @RequestParam String comparisonName,
            @RequestParam String baselineExecutionId,
            @RequestParam String targetExecutionId,
            @RequestParam PerformanceComparison.ComparisonType comparisonType) {
        try {
            PerformanceComparison comparison = comparisonService.createComparison(
                    comparisonName, baselineExecutionId, targetExecutionId, comparisonType);
            return ResponseEntity.status(HttpStatus.CREATED).body(comparison);
        } catch (Exception e) {
            logger.error("创建性能比较分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("开始比较分析")
    @PostMapping("/{id}/start")
    public ResponseEntity<PerformanceComparison> startComparison(
            @PathVariable Long id,
            @RequestParam String executedBy) {
        try {
            PerformanceComparison comparison = comparisonService.startComparison(id, executedBy);
            return ResponseEntity.ok(comparison);
        } catch (Exception e) {
            logger.error("开始比较分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("完成比较分析")
    @PostMapping("/{id}/complete")
    public ResponseEntity<PerformanceComparison> completeComparison(
            @PathVariable Long id,
            @RequestParam Double responseTimeChangePercent,
            @RequestParam Double tpsChangePercent,
            @RequestParam Double errorRateChangePercent,
            @RequestParam Double p95ChangePercent,
            @RequestParam PerformanceComparison.PerformanceChange overallPerformanceChange) {
        try {
            PerformanceComparison comparison = comparisonService.completeComparison(
                    id, responseTimeChangePercent, tpsChangePercent, errorRateChangePercent, 
                    p95ChangePercent, overallPerformanceChange);
            return ResponseEntity.ok(comparison);
        } catch (Exception e) {
            logger.error("完成比较分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("比较分析失败")
    @PostMapping("/{id}/fail")
    public ResponseEntity<PerformanceComparison> failComparison(
            @PathVariable Long id,
            @RequestParam String errorMessage) {
        try {
            PerformanceComparison comparison = comparisonService.failComparison(id, errorMessage);
            return ResponseEntity.ok(comparison);
        } catch (Exception e) {
            logger.error("比较分析失败处理失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("更新比较分析结果")
    @PutMapping("/{id}/results")
    public ResponseEntity<PerformanceComparison> updateComparisonResults(
            @PathVariable Long id,
            @RequestParam String comparisonSummary,
            @RequestParam String detailedComparisonResults,
            @RequestParam String comparisonRecommendations) {
        try {
            PerformanceComparison comparison = comparisonService.updateComparisonResults(
                    id, comparisonSummary, detailedComparisonResults, comparisonRecommendations);
            return ResponseEntity.ok(comparison);
        } catch (Exception e) {
            logger.error("更新比较分析结果失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("删除比较分析")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComparison(@PathVariable Long id) {
        try {
            comparisonService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除比较分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("获取比较分析统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<PerformanceComparison.ComparisonStatistics> getComparisonStatistics() {
        PerformanceComparison.ComparisonStatistics statistics = comparisonService.getComparisonStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取性能变化分布")
    @GetMapping("/statistics/performance-change-distribution")
    public ResponseEntity<PerformanceComparison.PerformanceChangeDistribution> getPerformanceChangeDistribution() {
        PerformanceComparison.PerformanceChangeDistribution distribution = comparisonService.getPerformanceChangeDistribution();
        return ResponseEntity.ok(distribution);
    }
    
    @ApiOperation("获取响应时间变化统计")
    @GetMapping("/statistics/response-time-change")
    public ResponseEntity<PerformanceComparison.ChangeStatistics> getResponseTimeChangeStatistics() {
        PerformanceComparison.ChangeStatistics statistics = comparisonService.getResponseTimeChangeStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取TPS变化统计")
    @GetMapping("/statistics/tps-change")
    public ResponseEntity<PerformanceComparison.ChangeStatistics> getTpsChangeStatistics() {
        PerformanceComparison.ChangeStatistics statistics = comparisonService.getTpsChangeStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取指定时间范围内的比较分析数量")
    @GetMapping("/count/date-range")
    public ResponseEntity<Long> countComparisonsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        long count = comparisonService.countByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(count);
    }
    
    @ApiOperation("获取指定状态的比较分析数量")
    @GetMapping("/count/status/{comparisonStatus}")
    public ResponseEntity<Long> countComparisonsByStatus(
            @PathVariable PerformanceComparison.ComparisonStatus comparisonStatus) {
        long count = comparisonService.countByComparisonStatus(comparisonStatus);
        return ResponseEntity.ok(count);
    }
    
    @ApiOperation("获取指定类型的比较分析数量")
    @GetMapping("/count/type/{comparisonType}")
    public ResponseEntity<Long> countComparisonsByType(
            @PathVariable PerformanceComparison.ComparisonType comparisonType) {
        long count = comparisonService.countByComparisonType(comparisonType);
        return ResponseEntity.ok(count);
    }
}