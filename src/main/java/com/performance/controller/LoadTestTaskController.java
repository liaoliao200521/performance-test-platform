package com.performance.controller;

import com.performance.model.LoadTestTask;
import com.performance.model.LoadTestTask.TaskStatus;
import com.performance.model.LoadTestTask.TaskType;
import com.performance.model.TaskExecution;
import com.performance.model.LoadTestEngine;
import com.performance.service.LoadTestTaskService;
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
import java.util.Map;
import java.util.Optional;

/**
 * 压测任务管理Controller
 */
@Api(tags = "压测任务管理")
@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class LoadTestTaskController {
    
    private static final Logger logger = LoggerFactory.getLogger(LoadTestTaskController.class);
    
    @Autowired
    private LoadTestTaskService taskService;
    
    @ApiOperation("创建压测任务")
    @PostMapping
    public ResponseEntity<LoadTestTask> createTask(@Valid @RequestBody LoadTestTask task) {
        try {
            LoadTestTask created = taskService.createTask(task);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            logger.error("创建压测任务失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("更新压测任务")
    @PutMapping("/{id}")
    public ResponseEntity<LoadTestTask> updateTask(@PathVariable Long id, @Valid @RequestBody LoadTestTask task) {
        try {
            LoadTestTask updated = taskService.updateTask(id, task);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("删除压测任务")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        try {
            taskService.deleteTask(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("查询压测任务")
    @GetMapping("/{id}")
    public ResponseEntity<LoadTestTask> getTaskById(@PathVariable Long id) {
        Optional<LoadTestTask> task = taskService.findById(id);
        return task.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("分页查询所有压测任务")
    @GetMapping
    public ResponseEntity<Page<LoadTestTask>> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LoadTestTask> tasks = taskService.findAll(pageable);
        return ResponseEntity.ok(tasks);
    }
    
    @ApiOperation("根据需求ID查询任务")
    @GetMapping("/requirement/{requirementId}")
    public ResponseEntity<List<LoadTestTask>> getTasksByRequirement(@PathVariable Long requirementId) {
        List<LoadTestTask> tasks = taskService.findByRequirementId(requirementId);
        return ResponseEntity.ok(tasks);
    }
    
    @ApiOperation("根据状态查询任务")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<LoadTestTask>> getTasksByStatus(@PathVariable TaskStatus status) {
        List<LoadTestTask> tasks = taskService.findByStatus(status);
        return ResponseEntity.ok(tasks);
    }
    
    @ApiOperation("开始执行任务")
    @PostMapping("/{id}/start")
    public ResponseEntity<LoadTestTask> startTask(@PathVariable Long id, @RequestParam String executor) {
        try {
            LoadTestTask task = taskService.startTask(id, executor);
            return ResponseEntity.ok(task);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("完成任务")
    @PostMapping("/{id}/complete")
    public ResponseEntity<LoadTestTask> completeTask(@PathVariable Long id, 
            @RequestBody(required = false) Map<String, Object> result) {
        try {
            LoadTestTask task = taskService.completeTask(id, result);
            return ResponseEntity.ok(task);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("取消任务")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<LoadTestTask> cancelTask(@PathVariable Long id, @RequestParam String reason) {
        try {
            LoadTestTask task = taskService.cancelTask(id, reason);
            return ResponseEntity.ok(task);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("获取任务统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getTaskStatistics() {
        Map<String, Object> statistics = taskService.getTaskStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取任务执行历史")
    @GetMapping("/{id}/executions")
    public ResponseEntity<List<TaskExecution>> getTaskExecutionHistory(@PathVariable Long id) {
        List<TaskExecution> executions = taskService.getTaskExecutionHistory(id);
        return ResponseEntity.ok(executions);
    }
    
    @ApiOperation("重新执行任务")
    @PostMapping("/{id}/re-execute")
    public ResponseEntity<LoadTestTask> reExecuteTask(@PathVariable Long id, @RequestParam String executor) {
        try {
            LoadTestTask task = taskService.reExecuteTask(id, executor);
            return ResponseEntity.ok(task);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("克隆任务")
    @PostMapping("/{id}/clone")
    public ResponseEntity<LoadTestTask> cloneTask(@PathVariable Long id, @RequestParam String newName) {
        try {
            LoadTestTask task = taskService.cloneTask(id, newName);
            return ResponseEntity.ok(task);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据场景配置ID查询任务")
    @GetMapping("/scenario-config/{scenarioConfigId}")
    public ResponseEntity<List<LoadTestTask>> getTasksByScenarioConfig(@PathVariable Long scenarioConfigId) {
        List<LoadTestTask> tasks = taskService.findByScenarioConfigId(scenarioConfigId);
        return ResponseEntity.ok(tasks);
    }
}