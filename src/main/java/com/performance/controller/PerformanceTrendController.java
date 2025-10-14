package com.performance.controller;

import com.performance.model.PerformanceTrend;
import com.performance.service.PerformanceTrendService;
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
 * 性能趋势分析Controller
 * 提供性能趋势分析的API接口
 */
@Api(tags = "性能趋势分析管理")
@RestController
@RequestMapping("/api/trends")
@CrossOrigin(origins = "*")
public class PerformanceTrendController {
    
    private static final Logger logger = LoggerFactory.getLogger(PerformanceTrendController.class);
    
    @Autowired
    private PerformanceTrendService trendService;
    
    @ApiOperation("保存性能趋势分析")
    @PostMapping
    public ResponseEntity<PerformanceTrend> saveTrend(@Valid @RequestBody PerformanceTrend trend) {
        try {
            PerformanceTrend saved = trendService.saveTrend(trend);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            logger.error("保存性能趋势分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据ID查找趋势分析")
    @GetMapping("/{id}")
    public ResponseEntity<PerformanceTrend> getTrendById(@PathVariable Long id) {
        Optional<PerformanceTrend> trend = trendService.findById(id);
        return trend.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("根据趋势名称查找趋势分析")
    @GetMapping("/name/{trendName}")
    public ResponseEntity<PerformanceTrend> getTrendByName(@PathVariable String trendName) {
        Optional<PerformanceTrend> trend = trendService.findByTrendName(trendName);
        return trend.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("分页查询所有趋势分析")
    @GetMapping
    public ResponseEntity<Page<PerformanceTrend>> getAllTrends(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PerformanceTrend> trends = trendService.findAll(pageable);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("根据指标名称查找趋势分析")
    @GetMapping("/metric/{metricName}")
    public ResponseEntity<List<PerformanceTrend>> getTrendsByMetric(@PathVariable String metricName) {
        List<PerformanceTrend> trends = trendService.findByMetricName(metricName);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("根据趋势状态查找趋势分析")
    @GetMapping("/status/{trendStatus}")
    public ResponseEntity<List<PerformanceTrend>> getTrendsByStatus(
            @PathVariable PerformanceTrend.TrendStatus trendStatus) {
        List<PerformanceTrend> trends = trendService.findByTrendStatus(trendStatus);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("根据分析周期类型查找趋势分析")
    @GetMapping("/period-type/{analysisPeriodType}")
    public ResponseEntity<List<PerformanceTrend>> getTrendsByPeriodType(
            @PathVariable PerformanceTrend.AnalysisPeriodType analysisPeriodType) {
        List<PerformanceTrend> trends = trendService.findByAnalysisPeriodType(analysisPeriodType);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("根据趋势方向查找趋势分析")
    @GetMapping("/direction/{trendDirection}")
    public ResponseEntity<List<PerformanceTrend>> getTrendsByDirection(
            @PathVariable PerformanceTrend.TrendDirection trendDirection) {
        List<PerformanceTrend> trends = trendService.findByTrendDirection(trendDirection);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("根据创建时间范围查找趋势分析")
    @GetMapping("/date-range")
    public ResponseEntity<List<PerformanceTrend>> getTrendsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<PerformanceTrend> trends = trendService.findByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("根据指标名称分页查找趋势分析")
    @GetMapping("/metric/{metricName}/page")
    public ResponseEntity<Page<PerformanceTrend>> getTrendsByMetricPage(
            @PathVariable String metricName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PerformanceTrend> trends = trendService.findByMetricName(metricName, pageable);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("根据趋势名称模糊查找趋势分析")
    @GetMapping("/search")
    public ResponseEntity<Page<PerformanceTrend>> searchTrends(
            @RequestParam String trendName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PerformanceTrend> trends = trendService.findByTrendNameContaining(trendName, pageable);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("根据分析者查找趋势分析")
    @GetMapping("/analyzed-by/{analyzedBy}")
    public ResponseEntity<List<PerformanceTrend>> getTrendsByAnalyzedBy(@PathVariable String analyzedBy) {
        List<PerformanceTrend> trends = trendService.findByAnalyzedBy(analyzedBy);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("查找高相关性趋势分析")
    @GetMapping("/high-correlation")
    public ResponseEntity<List<PerformanceTrend>> getHighCorrelationTrends(@RequestParam Double minCorrelation) {
        List<PerformanceTrend> trends = trendService.findHighCorrelationTrends(minCorrelation);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("查找强趋势分析")
    @GetMapping("/strong")
    public ResponseEntity<List<PerformanceTrend>> getStrongTrends(@RequestParam Double minStrength) {
        List<PerformanceTrend> trends = trendService.findStrongTrends(minStrength);
        return ResponseEntity.ok(trends);
    }
    
    @ApiOperation("创建性能趋势分析")
    @PostMapping("/create")
    public ResponseEntity<PerformanceTrend> createTrend(
            @RequestParam String trendName,
            @RequestParam String metricName,
            @RequestParam PerformanceTrend.AnalysisPeriodType analysisPeriodType) {
        try {
            PerformanceTrend trend = trendService.createTrend(trendName, metricName, analysisPeriodType);
            return ResponseEntity.status(HttpStatus.CREATED).body(trend);
        } catch (Exception e) {
            logger.error("创建性能趋势分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("开始趋势分析")
    @PostMapping("/{id}/start")
    public ResponseEntity<PerformanceTrend> startTrendAnalysis(
            @PathVariable Long id,
            @RequestParam String analyzedBy) {
        try {
            PerformanceTrend trend = trendService.startTrendAnalysis(id, analyzedBy);
            return ResponseEntity.ok(trend);
        } catch (Exception e) {
            logger.error("开始趋势分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("完成趋势分析")
    @PostMapping("/{id}/complete")
    public ResponseEntity<PerformanceTrend> completeTrendAnalysis(
            @PathVariable Long id,
            @RequestParam PerformanceTrend.TrendDirection trendDirection,
            @RequestParam Double trendStrength,
            @RequestParam Double correlationCoefficient) {
        try {
            PerformanceTrend trend = trendService.completeTrendAnalysis(id, trendDirection, trendStrength, correlationCoefficient);
            return ResponseEntity.ok(trend);
        } catch (Exception e) {
            logger.error("完成趋势分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("趋势分析失败")
    @PostMapping("/{id}/fail")
    public ResponseEntity<PerformanceTrend> failTrendAnalysis(
            @PathVariable Long id,
            @RequestParam String errorMessage) {
        try {
            PerformanceTrend trend = trendService.failTrendAnalysis(id, errorMessage);
            return ResponseEntity.ok(trend);
        } catch (Exception e) {
            logger.error("趋势分析失败处理失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("更新趋势分析结果")
    @PutMapping("/{id}/results")
    public ResponseEntity<PerformanceTrend> updateTrendResults(
            @PathVariable Long id,
            @RequestParam String trendSummary,
            @RequestParam String trendAnalysisData,
            @RequestParam String trendRecommendations) {
        try {
            PerformanceTrend trend = trendService.updateTrendResults(id, trendSummary, trendAnalysisData, trendRecommendations);
            return ResponseEntity.ok(trend);
        } catch (Exception e) {
            logger.error("更新趋势分析结果失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("删除趋势分析")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrend(@PathVariable Long id) {
        try {
            trendService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除趋势分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据指标名称删除趋势分析")
    @DeleteMapping("/metric/{metricName}")
    public ResponseEntity<Void> deleteTrendsByMetric(@PathVariable String metricName) {
        try {
            trendService.deleteByMetricName(metricName);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("根据指标名称删除趋势分析失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("获取趋势分析统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<PerformanceTrend.TrendStatistics> getTrendStatistics() {
        PerformanceTrend.TrendStatistics statistics = trendService.getTrendStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取趋势方向分布")
    @GetMapping("/statistics/direction-distribution")
    public ResponseEntity<PerformanceTrend.TrendDirectionDistribution> getTrendDirectionDistribution() {
        PerformanceTrend.TrendDirectionDistribution distribution = trendService.getTrendDirectionDistribution();
        return ResponseEntity.ok(distribution);
    }
    
    @ApiOperation("获取趋势强度统计")
    @GetMapping("/statistics/strength-statistics")
    public ResponseEntity<PerformanceTrend.TrendStrengthStatistics> getTrendStrengthStatistics() {
        PerformanceTrend.TrendStrengthStatistics statistics = trendService.getTrendStrengthStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取指定时间范围内的趋势分析数量")
    @GetMapping("/count/date-range")
    public ResponseEntity<Long> countTrendsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        long count = trendService.countByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(count);
    }
    
    @ApiOperation("获取指定状态的趋势分析数量")
    @GetMapping("/count/status/{trendStatus}")
    public ResponseEntity<Long> countTrendsByStatus(@PathVariable PerformanceTrend.TrendStatus trendStatus) {
        long count = trendService.countByTrendStatus(trendStatus);
        return ResponseEntity.ok(count);
    }
    
    @ApiOperation("获取指定周期类型的趋势分析数量")
    @GetMapping("/count/period-type/{analysisPeriodType}")
    public ResponseEntity<Long> countTrendsByPeriodType(@PathVariable PerformanceTrend.AnalysisPeriodType analysisPeriodType) {
        long count = trendService.countByAnalysisPeriodType(analysisPeriodType);
        return ResponseEntity.ok(count);
    }
}