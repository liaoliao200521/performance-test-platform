package com.performance.controller;

import com.performance.model.TestExecutionResult;
import com.performance.service.TestExecutionResultService;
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
 * 测试执行结果Controller
 * 提供测试执行结果的API接口
 */
@Api(tags = "测试执行结果管理")
@RestController
@RequestMapping("/api/execution-results")
@CrossOrigin(origins = "*")
public class TestExecutionResultController {
    
    private static final Logger logger = LoggerFactory.getLogger(TestExecutionResultController.class);
    
    @Autowired
    private TestExecutionResultService executionResultService;
    
    @ApiOperation("保存测试执行结果")
    @PostMapping
    public ResponseEntity<TestExecutionResult> saveResult(@Valid @RequestBody TestExecutionResult result) {
        try {
            TestExecutionResult saved = executionResultService.saveResult(result);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            logger.error("保存测试执行结果失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("批量保存测试执行结果")
    @PostMapping("/batch")
    public ResponseEntity<List<TestExecutionResult>> saveResults(@Valid @RequestBody List<TestExecutionResult> results) {
        try {
            List<TestExecutionResult> saved = executionResultService.saveResults(results);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            logger.error("批量保存测试执行结果失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据ID查找测试执行结果")
    @GetMapping("/{id}")
    public ResponseEntity<TestExecutionResult> getResultById(@PathVariable Long id) {
        Optional<TestExecutionResult> result = executionResultService.findById(id);
        return result.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("根据执行ID查找测试执行结果")
    @GetMapping("/execution/{executionId}")
    public ResponseEntity<TestExecutionResult> getResultByExecutionId(@PathVariable String executionId) {
        Optional<TestExecutionResult> result = executionResultService.findByExecutionId(executionId);
        return result.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("分页查询所有执行结果")
    @GetMapping
    public ResponseEntity<Page<TestExecutionResult>> getAllResults(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TestExecutionResult> results = executionResultService.findLatestExecutions(pageable);
        return ResponseEntity.ok(results);
    }
    
    @ApiOperation("根据测试场景查找执行结果")
    @GetMapping("/scenario/{testScenario}")
    public ResponseEntity<List<TestExecutionResult>> getResultsByScenario(@PathVariable String testScenario) {
        List<TestExecutionResult> results = executionResultService.findByTestScenario(testScenario);
        return ResponseEntity.ok(results);
    }
    
    @ApiOperation("根据测试场景分页查找执行结果")
    @GetMapping("/scenario/{testScenario}/page")
    public ResponseEntity<Page<TestExecutionResult>> getResultsByScenarioPage(
            @PathVariable String testScenario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TestExecutionResult> results = executionResultService.findByTestScenario(testScenario, pageable);
        return ResponseEntity.ok(results);
    }
    
    @ApiOperation("根据执行状态查找结果")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TestExecutionResult>> getResultsByStatus(
            @PathVariable TestExecutionResult.ExecutionStatus status) {
        List<TestExecutionResult> results = executionResultService.findByExecutionStatus(status);
        return ResponseEntity.ok(results);
    }
    
    @ApiOperation("查找指定时间范围内的执行结果")
    @GetMapping("/time-range")
    public ResponseEntity<List<TestExecutionResult>> getResultsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<TestExecutionResult> results = executionResultService.findByTimeRange(startTime, endTime);
        return ResponseEntity.ok(results);
    }
    
    @ApiOperation("查找正在运行的执行")
    @GetMapping("/running")
    public ResponseEntity<List<TestExecutionResult>> getRunningExecutions() {
        List<TestExecutionResult> results = executionResultService.findRunningExecutions();
        return ResponseEntity.ok(results);
    }
    
    @ApiOperation("查找已完成的执行")
    @GetMapping("/completed")
    public ResponseEntity<List<TestExecutionResult>> getCompletedExecutions() {
        List<TestExecutionResult> results = executionResultService.findCompletedExecutions();
        return ResponseEntity.ok(results);
    }
    
    @ApiOperation("查找失败的执行")
    @GetMapping("/failed")
    public ResponseEntity<List<TestExecutionResult>> getFailedExecutions() {
        List<TestExecutionResult> results = executionResultService.findFailedExecutions();
        return ResponseEntity.ok(results);
    }
    
    @ApiOperation("更新执行结果状态")
    @PutMapping("/{executionId}/status")
    public ResponseEntity<Void> updateExecutionStatus(
            @PathVariable String executionId,
            @RequestParam TestExecutionResult.ExecutionStatus status,
            @RequestParam(required = false) String notes) {
        try {
            executionResultService.updateExecutionStatus(executionId, status, notes);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("更新执行结果状态失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("完成执行")
    @PostMapping("/{executionId}/complete")
    public ResponseEntity<Void> completeExecution(@PathVariable String executionId) {
        try {
            executionResultService.completeExecution(executionId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("完成执行失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("失败执行")
    @PostMapping("/{executionId}/fail")
    public ResponseEntity<Void> failExecution(
            @PathVariable String executionId,
            @RequestParam String reason) {
        try {
            executionResultService.failExecution(executionId, reason);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("失败执行失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("取消执行")
    @PostMapping("/{executionId}/cancel")
    public ResponseEntity<Void> cancelExecution(@PathVariable String executionId) {
        try {
            executionResultService.cancelExecution(executionId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("取消执行失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("删除指定执行结果")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResult(@PathVariable Long id) {
        try {
            executionResultService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除执行结果失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("获取性能摘要统计")
    @GetMapping("/statistics/summary")
    public ResponseEntity<TestExecutionResultService.PerformanceSummary> getPerformanceSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        TestExecutionResultService.PerformanceSummary summary = executionResultService.getPerformanceSummary(startTime, endTime);
        return ResponseEntity.ok(summary);
    }
    
    @ApiOperation("获取响应时间分布统计")
    @GetMapping("/statistics/response-time-distribution")
    public ResponseEntity<TestExecutionResultService.ResponseTimeDistribution> getResponseTimeDistribution() {
        TestExecutionResultService.ResponseTimeDistribution distribution = executionResultService.getResponseTimeDistribution();
        return ResponseEntity.ok(distribution);
    }
}