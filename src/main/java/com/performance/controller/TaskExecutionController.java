package com.performance.controller;

import com.performance.model.TaskExecution;
import com.performance.service.LoadTestTaskService;
import com.performance.repository.TaskExecutionRepository;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;

/**
 * 任务执行记录Controller
 * 提供任务执行记录的API接口
 */
@Api(tags = "任务执行记录管理")
@RestController
@RequestMapping("/api/task-executions")
@CrossOrigin(origins = "*")
public class TaskExecutionController {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskExecutionController.class);
    
    @Autowired
    private TaskExecutionRepository executionRepository;
    
    /**
     * 根据ID获取任务执行记录
     */
    @ApiOperation("根据ID获取任务执行记录")
    @GetMapping("/{id}")
    public ResponseEntity<TaskExecution> getTaskExecutionById(@PathVariable Long id) {
        try {
            logger.debug("Fetching task execution by ID: {}", id);
            Optional<TaskExecution> execution = executionRepository.findById(id);
            
            return execution.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            logger.error("Get task execution by ID error", e);
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * 根据任务ID获取执行历史
     */
    @ApiOperation("根据任务ID获取执行历史")
    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<TaskExecution>> getExecutionsByTaskId(
            @ApiParam("任务ID") @PathVariable Long taskId) {
        try {
            logger.debug("Fetching task executions by task ID: {}", taskId);
            List<TaskExecution> executions = executionRepository.findByTaskIdOrderByCreatedAtDesc(taskId);
            return ResponseEntity.ok(executions);
        } catch (Exception e) {
            logger.error("Get task executions by task ID error", e);
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * 分页获取任务执行记录
     */
    @ApiOperation("分页获取任务执行记录")
    @GetMapping
    public ResponseEntity<Page<TaskExecution>> getAllTaskExecutions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            logger.debug("Fetching all task executions with pagination");
            Pageable pageable = PageRequest.of(page, size);
            Page<TaskExecution> executions = executionRepository.findAll(pageable);
            return ResponseEntity.ok(executions);
        } catch (Exception e) {
            logger.error("Get all task executions error", e);
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * 根据执行状态获取任务执行记录
     */
    @ApiOperation("根据执行状态获取任务执行记录")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TaskExecution>> getExecutionsByStatus(
            @ApiParam("执行状态") @PathVariable TaskExecution.ExecutionStatus status) {
        try {
            logger.debug("Fetching task executions by status: {}", status);
            List<TaskExecution> executions = executionRepository.findByStatusOrderByCreatedAtDesc(status);
            return ResponseEntity.ok(executions);
        } catch (Exception e) {
            logger.error("Get task executions by status error", e);
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * 根据执行人获取任务执行记录
     */
    @ApiOperation("根据执行人获取任务执行记录")
    @GetMapping("/executor/{executor}")
    public ResponseEntity<List<TaskExecution>> getExecutionsByExecutor(
            @ApiParam("执行人") @PathVariable String executor) {
        try {
            logger.debug("Fetching task executions by executor: {}", executor);
            List<TaskExecution> executions = executionRepository.findByExecutorOrderByCreatedAtDesc(executor);
            return ResponseEntity.ok(executions);
        } catch (Exception e) {
            logger.error("Get task executions by executor error", e);
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * 获取指定时间范围内的任务执行记录
     */
    @ApiOperation("获取指定时间范围内的任务执行记录")
    @GetMapping("/time-range")
    public ResponseEntity<List<TaskExecution>> getExecutionsByTimeRange(
            @ApiParam("开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @ApiParam("结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        try {
            logger.debug("Fetching task executions by time range: {} to {}", startTime, endTime);
            List<TaskExecution> executions = executionRepository.findByExecutionTimeRange(startTime, endTime);
            return ResponseEntity.ok(executions);
        } catch (Exception e) {
            logger.error("Get task executions by time range error", e);
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * 获取执行统计信息
     */
    @ApiOperation("获取执行统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getExecutionStatistics() {
        try {
            logger.debug("Fetching execution statistics");
            
            Map<String, Object> statistics = new HashMap<>();
            
            // 使用现有的countByStatus方法获取统计信息
            List<Object[]> statusCounts = executionRepository.countByStatus();
            
            // 初始化所有状态计数为0
            statistics.put("pending", 0L);
            statistics.put("starting", 0L);
            statistics.put("running", 0L);
            statistics.put("stopping", 0L);
            statistics.put("completed", 0L);
            statistics.put("failed", 0L);
            statistics.put("timeout", 0L);
            statistics.put("cancelled", 0L);
            
            // 更新实际计数
            for (Object[] statusCount : statusCounts) {
                if (statusCount.length >= 2) {
                    String status = statusCount[0].toString().toLowerCase();
                    Long count = ((Number) statusCount[1]).longValue();
                    
                    switch (status) {
                        case "pending":
                            statistics.put("pending", count);
                            break;
                        case "starting":
                            statistics.put("starting", count);
                            break;
                        case "running":
                            statistics.put("running", count);
                            break;
                        case "stopping":
                            statistics.put("stopping", count);
                            break;
                        case "completed":
                            statistics.put("completed", count);
                            break;
                        case "failed":
                            statistics.put("failed", count);
                            break;
                        case "timeout":
                            statistics.put("timeout", count);
                            break;
                        case "cancelled":
                            statistics.put("cancelled", count);
                            break;
                    }
                }
            }
            
            // 计算总执行次数
            long totalCount = statusCounts.stream()
                .mapToLong(statusCount -> ((Number) statusCount[1]).longValue())
                .sum();
            statistics.put("total", totalCount);
            
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            logger.error("Get execution statistics error", e);
            return ResponseEntity.status(500).build();
        }
    }
}