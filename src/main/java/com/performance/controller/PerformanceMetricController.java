package com.performance.controller;

import com.performance.common.ApiResponse;
import com.performance.model.PerformanceMetric;
import com.performance.service.PerformanceMetricService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 性能指标控制器
 * 提供监控指标相关的RESTful API接口
 */
@RestController
@RequestMapping("/api/metrics")
@Api(tags = "性能监控指标管理")
@CrossOrigin(origins = "*")
public class PerformanceMetricController {
    
    private static final Logger logger = LoggerFactory.getLogger(PerformanceMetricController.class);
    
    @Autowired
    private PerformanceMetricService performanceMetricService;
    
    /**
     * 保存性能指标
     */
    @PostMapping
    @ApiOperation("保存性能指标")
    public ResponseEntity<ApiResponse<PerformanceMetric>> saveMetric(
            @Valid @RequestBody PerformanceMetric metric) {
        try {
            PerformanceMetric savedMetric = performanceMetricService.saveMetric(metric);
            return ResponseEntity.ok(ApiResponse.success(savedMetric));
        } catch (Exception e) {
            logger.error("Failed to save performance metric", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("保存性能指标失败: " + e.getMessage()));
        }
    }
    
    /**
     * 批量保存性能指标
     */
    @PostMapping("/batch")
    @ApiOperation("批量保存性能指标")
    public ResponseEntity<ApiResponse<List<PerformanceMetric>>> saveMetricsBatch(
            @Valid @RequestBody List<PerformanceMetric> metrics) {
        try {
            List<PerformanceMetric> savedMetrics = performanceMetricService.saveMetrics(metrics);
            return ResponseEntity.ok(ApiResponse.success(savedMetrics));
        } catch (Exception e) {
            logger.error("Failed to save performance metrics in batch", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("批量保存性能指标失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据ID查询指标
     */
    @GetMapping("/{id}")
    @ApiOperation("根据ID查询指标")
    public ResponseEntity<ApiResponse<PerformanceMetric>> getMetricById(
            @ApiParam("指标ID") @PathVariable Long id) {
        Optional<PerformanceMetric> metric = performanceMetricService.findById(id);
        if (metric.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(metric.get()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 根据执行ID查询所有指标
     */
    @GetMapping("/execution/{executionId}")
    @ApiOperation("根据执行ID查询所有指标")
    public ResponseEntity<ApiResponse<List<PerformanceMetric>>> getMetricsByExecutionId(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            List<PerformanceMetric> metrics = performanceMetricService.findByExecutionId(executionId);
            return ResponseEntity.ok(ApiResponse.success(metrics));
        } catch (Exception e) {
            logger.error("Failed to get metrics by execution ID: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查询指标失败: " + e.getMessage()));
        }
    }
    
    /**
     * 分页查询执行的指标
     */
    @GetMapping("/execution/{executionId}/page")
    @ApiOperation("分页查询执行的指标")
    public ResponseEntity<ApiResponse<Page<PerformanceMetric>>> getMetricsByExecutionIdPaged(
            @ApiParam("执行ID") @PathVariable String executionId,
            Pageable pageable) {
        try {
            Page<PerformanceMetric> metrics = performanceMetricService.findByExecutionId(executionId, pageable);
            return ResponseEntity.ok(ApiResponse.success(metrics));
        } catch (Exception e) {
            logger.error("Failed to get paged metrics by execution ID: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("分页查询指标失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据执行ID和指标类型查询指标
     */
    @GetMapping("/execution/{executionId}/type/{metricType}")
    @ApiOperation("根据执行ID和指标类型查询指标")
    public ResponseEntity<ApiResponse<List<PerformanceMetric>>> getMetricsByExecutionIdAndType(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标类型") @PathVariable PerformanceMetric.MetricType metricType) {
        try {
            List<PerformanceMetric> metrics = performanceMetricService
                    .findByExecutionIdAndMetricType(executionId, metricType);
            return ResponseEntity.ok(ApiResponse.success(metrics));
        } catch (Exception e) {
            logger.error("Failed to get metrics by execution ID and type: {} - {}", executionId, metricType, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查询指标失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据执行ID和指标名称查询指标
     */
    @GetMapping("/execution/{executionId}/name/{metricName}")
    @ApiOperation("根据执行ID和指标名称查询指标")
    public ResponseEntity<ApiResponse<List<PerformanceMetric>>> getMetricsByExecutionIdAndName(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标名称") @PathVariable String metricName) {
        try {
            List<PerformanceMetric> metrics = performanceMetricService
                    .findByExecutionIdAndMetricName(executionId, metricName);
            return ResponseEntity.ok(ApiResponse.success(metrics));
        } catch (Exception e) {
            logger.error("Failed to get metrics by execution ID and name: {} - {}", executionId, metricName, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查询指标失败: " + e.getMessage()));
        }
    }
    
    /**
     * 查询时间范围内的指标
     */
    @GetMapping("/execution/{executionId}/name/{metricName}/timerange")
    @ApiOperation("查询时间范围内的指标")
    public ResponseEntity<ApiResponse<List<PerformanceMetric>>> getMetricsByTimeRange(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标名称") @PathVariable String metricName,
            @ApiParam("开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @ApiParam("结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        try {
            List<PerformanceMetric> metrics = performanceMetricService
                    .findByTimeRange(executionId, metricName, startTime, endTime);
            return ResponseEntity.ok(ApiResponse.success(metrics));
        } catch (Exception e) {
            logger.error("Failed to get metrics by time range: {} - {} ({} to {})", 
                    executionId, metricName, startTime, endTime, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查询时间范围指标失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取指标统计信息
     */
    @GetMapping("/execution/{executionId}/name/{metricName}/statistics")
    @ApiOperation("获取指标统计信息")
    public ResponseEntity<ApiResponse<PerformanceMetricService.MetricStatistics>> getMetricStatistics(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标名称") @PathVariable String metricName,
            @ApiParam("开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @ApiParam("结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        try {
            PerformanceMetricService.MetricStatistics statistics = performanceMetricService
                    .getMetricStatistics(executionId, metricName, startTime, endTime);
            return ResponseEntity.ok(ApiResponse.success(statistics));
        } catch (Exception e) {
            logger.error("Failed to get metric statistics: {} - {}", executionId, metricName, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("获取指标统计信息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取时间序列数据
     */
    @GetMapping("/execution/{executionId}/name/{metricName}/timeseries")
    @ApiOperation("获取时间序列数据")
    public ResponseEntity<ApiResponse<List<PerformanceMetric>>> getTimeSeriesData(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标名称") @PathVariable String metricName,
            @ApiParam("开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @ApiParam("结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        try {
            List<PerformanceMetric> timeSeriesData = performanceMetricService
                    .getTimeSeriesData(executionId, metricName, startTime, endTime);
            return ResponseEntity.ok(ApiResponse.success(timeSeriesData));
        } catch (Exception e) {
            logger.error("Failed to get time series data: {} - {}", executionId, metricName, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("获取时间序列数据失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取聚合数据
     */
    @GetMapping("/execution/{executionId}/name/{metricName}/aggregated")
    @ApiOperation("获取聚合数据")
    public ResponseEntity<ApiResponse<List<PerformanceMetricService.MetricAggregation>>> getAggregatedData(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标名称") @PathVariable String metricName,
            @ApiParam("开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @ApiParam("结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @ApiParam("聚合间隔") @RequestParam(defaultValue = "1m") String interval) {
        try {
            List<PerformanceMetricService.MetricAggregation> aggregatedData = performanceMetricService
                    .getAggregatedData(executionId, metricName, startTime, endTime, interval);
            return ResponseEntity.ok(ApiResponse.success(aggregatedData));
        } catch (Exception e) {
            logger.error("Failed to get aggregated data: {} - {}", executionId, metricName, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("获取聚合数据失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取执行的所有指标名称
     */
    @GetMapping("/execution/{executionId}/names")
    @ApiOperation("获取执行的所有指标名称")
    public ResponseEntity<ApiResponse<List<String>>> getMetricNames(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            List<String> metricNames = performanceMetricService.getMetricNames(executionId);
            return ResponseEntity.ok(ApiResponse.success(metricNames));
        } catch (Exception e) {
            logger.error("Failed to get metric names for execution: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("获取指标名称失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取执行的所有指标类型
     */
    @GetMapping("/execution/{executionId}/types")
    @ApiOperation("获取执行的所有指标类型")
    public ResponseEntity<ApiResponse<List<PerformanceMetric.MetricType>>> getMetricTypes(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            List<PerformanceMetric.MetricType> metricTypes = performanceMetricService.getMetricTypes(executionId);
            return ResponseEntity.ok(ApiResponse.success(metricTypes));
        } catch (Exception e) {
            logger.error("Failed to get metric types for execution: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("获取指标类型失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取最新的指标值
     */
    @GetMapping("/execution/{executionId}/name/{metricName}/latest")
    @ApiOperation("获取最新的指标值")
    public ResponseEntity<ApiResponse<Double>> getLatestMetricValue(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标名称") @PathVariable String metricName) {
        try {
            Optional<Double> latestValue = performanceMetricService.getLatestMetricValue(executionId, metricName);
            if (latestValue.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(latestValue.get()));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Failed to get latest metric value: {} - {}", executionId, metricName, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("获取最新指标值失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取指标趋势
     */
    @GetMapping("/execution/{executionId}/name/{metricName}/trend")
    @ApiOperation("获取指标趋势")
    public ResponseEntity<ApiResponse<PerformanceMetricService.MetricTrend>> getMetricTrend(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标名称") @PathVariable String metricName,
            @ApiParam("数据点数量") @RequestParam(defaultValue = "10") int dataPoints) {
        try {
            PerformanceMetricService.MetricTrend trend = performanceMetricService
                    .getMetricTrend(executionId, metricName, dataPoints);
            return ResponseEntity.ok(ApiResponse.success(trend));
        } catch (Exception e) {
            logger.error("Failed to get metric trend: {} - {}", executionId, metricName, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("获取指标趋势失败: " + e.getMessage()));
        }
    }
    
    /**
     * 实时收集指标
     */
    @PostMapping("/collect")
    @ApiOperation("实时收集指标")
    public ResponseEntity<ApiResponse<Void>> collectRealTimeMetric(
            @ApiParam("执行ID") @RequestParam String executionId,
            @ApiParam("指标名称") @RequestParam String metricName,
            @ApiParam("指标类型") @RequestParam PerformanceMetric.MetricType metricType,
            @ApiParam("指标值") @RequestParam Double value,
            @ApiParam("单位") @RequestParam(required = false) String unit) {
        try {
            performanceMetricService.collectRealTimeMetric(executionId, metricName, metricType, value, unit);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            logger.error("Failed to collect real-time metric: {} - {}", executionId, metricName, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("收集实时指标失败: " + e.getMessage()));
        }
    }
    
    /**
     * 批量收集指标
     */
    @PostMapping("/collect/batch")
    @ApiOperation("批量收集指标")
    public ResponseEntity<ApiResponse<Void>> collectMetricsBatch(
            @ApiParam("执行ID") @RequestParam String executionId,
            @ApiParam("指标类型") @RequestParam PerformanceMetric.MetricType metricType,
            @ApiParam("指标数据") @RequestBody Map<String, Double> metrics) {
        try {
            performanceMetricService.collectMetricsBatch(executionId, metrics, metricType);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            logger.error("Failed to collect metrics in batch: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("批量收集指标失败: " + e.getMessage()));
        }
    }
    
    /**
     * 删除执行的所有指标
     */
    @DeleteMapping("/execution/{executionId}")
    @ApiOperation("删除执行的所有指标")
    public ResponseEntity<ApiResponse<Void>> deleteMetricsByExecutionId(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            performanceMetricService.deleteByExecutionId(executionId);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            logger.error("Failed to delete metrics for execution: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("删除指标失败: " + e.getMessage()));
        }
    }
}