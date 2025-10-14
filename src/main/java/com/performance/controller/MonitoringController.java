package com.performance.controller;

import com.performance.common.ApiResponse;
import com.performance.service.MetricCollectionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 监控数据采集控制器
 * 提供监控数据采集相关的RESTful API接口
 */
@RestController
@RequestMapping("/api/monitoring")
@Api(tags = "监控数据采集管理")
@CrossOrigin(origins = "*")
public class MonitoringController {
    
    private static final Logger logger = LoggerFactory.getLogger(MonitoringController.class);
    
    @Autowired
    private MetricCollectionService metricCollectionService;
    
    /**
     * 开始监控指定执行
     */
    @PostMapping("/start/{executionId}")
    @ApiOperation("开始监控指定执行")
    public ResponseEntity<ApiResponse<Void>> startMonitoring(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            metricCollectionService.startMonitoring(executionId);
            return ResponseEntity.ok(ApiResponse.success(null, "开始监控执行: " + executionId));
        } catch (Exception e) {
            logger.error("Failed to start monitoring for execution: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("开始监控失败: " + e.getMessage()));
        }
    }
    
    /**
     * 停止监控指定执行
     */
    @PostMapping("/stop/{executionId}")
    @ApiOperation("停止监控指定执行")
    public ResponseEntity<ApiResponse<Void>> stopMonitoring(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            metricCollectionService.stopMonitoring(executionId);
            return ResponseEntity.ok(ApiResponse.success(null, "停止监控执行: " + executionId));
        } catch (Exception e) {
            logger.error("Failed to stop monitoring for execution: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("停止监控失败: " + e.getMessage()));
        }
    }
    
    /**
     * 收集指标数据
     */
    @PostMapping("/collect/{executionId}")
    @ApiOperation("收集指标数据")
    public ResponseEntity<ApiResponse<Void>> collectMetrics(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标数据") @RequestBody Map<String, Double> metrics) {
        try {
            metricCollectionService.collectMetrics(executionId, metrics);
            return ResponseEntity.ok(ApiResponse.success(null, "指标数据收集成功"));
        } catch (Exception e) {
            logger.error("Failed to collect metrics for execution: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("指标数据收集失败: " + e.getMessage()));
        }
    }
    
    /**
     * 异步收集指标数据
     */
    @PostMapping("/collect/{executionId}/async")
    @ApiOperation("异步收集指标数据")
    public ResponseEntity<ApiResponse<Void>> collectMetricsAsync(
            @ApiParam("执行ID") @PathVariable String executionId,
            @ApiParam("指标数据") @RequestBody Map<String, Double> metrics) {
        try {
            CompletableFuture<Void> future = metricCollectionService.collectMetricsAsync(executionId, metrics);
            // 不等待完成，立即返回
            return ResponseEntity.ok(ApiResponse.success(null, "异步指标数据收集已启动"));
        } catch (Exception e) {
            logger.error("Failed to collect metrics asynchronously for execution: {}", executionId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("异步指标数据收集失败: " + e.getMessage()));
        }
    }
}