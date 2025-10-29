package com.performance.controller;

import com.performance.model.LoadTestTask;
import com.performance.model.LoadTestTask.TaskStatus;
import com.performance.model.LoadTestTask.TaskType;
import com.performance.model.TaskExecution;
import com.performance.model.LoadTestEngine;
import com.performance.model.LoadTestRequirement;
import com.performance.model.Project;
import com.performance.model.ScenarioConfig;
import com.performance.model.TestPlan;
import com.performance.service.LoadTestTaskService;
import com.performance.dto.LoadTestTaskDTO;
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
import java.util.stream.Collectors;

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
    public ResponseEntity<LoadTestTaskDTO> createTask(@Valid @RequestBody LoadTestTaskDTO taskDTO) {
        try {
            LoadTestTask task = convertToEntity(taskDTO);
            LoadTestTask created = taskService.createTask(task);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(created);
            return ResponseEntity.status(HttpStatus.CREATED).body(resultDTO);
        } catch (IllegalArgumentException e) {
            logger.error("创建压测任务失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("更新压测任务")
    @PutMapping("/{id}")
    public ResponseEntity<LoadTestTaskDTO> updateTask(@PathVariable Long id, @Valid @RequestBody LoadTestTaskDTO taskDTO) {
        try {
            LoadTestTask task = convertToEntity(taskDTO);
            task.setId(id);
            LoadTestTask updated = taskService.updateTask(id, task);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(updated);
            return ResponseEntity.ok(resultDTO);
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
    public ResponseEntity<LoadTestTaskDTO> getTaskById(@PathVariable Long id) {
        Optional<LoadTestTask> task = taskService.findById(id);
        return task.map(t -> ResponseEntity.ok(new LoadTestTaskDTO(t))).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("分页查询所有压测任务")
    @GetMapping
    public ResponseEntity<Page<LoadTestTaskDTO>> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LoadTestTask> tasks = taskService.findAll(pageable);
        Page<LoadTestTaskDTO> taskDTOs = tasks.map(LoadTestTaskDTO::new);
        return ResponseEntity.ok(taskDTOs);
    }
    
    @ApiOperation("根据需求ID查询任务")
    @GetMapping("/requirement/{requirementId}")
    public ResponseEntity<List<LoadTestTaskDTO>> getTasksByRequirement(@PathVariable Long requirementId) {
        List<LoadTestTask> tasks = taskService.findByRequirementId(requirementId);
        List<LoadTestTaskDTO> taskDTOs = tasks.stream().map(LoadTestTaskDTO::new).toList();
        return ResponseEntity.ok(taskDTOs);
    }
    
    @ApiOperation("根据状态查询任务")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<LoadTestTaskDTO>> getTasksByStatus(@PathVariable TaskStatus status) {
        List<LoadTestTask> tasks = taskService.findByStatus(status);
        List<LoadTestTaskDTO> taskDTOs = tasks.stream().map(LoadTestTaskDTO::new).toList();
        return ResponseEntity.ok(taskDTOs);
    }
    
    @ApiOperation("开始执行任务")
    @PostMapping("/{id}/start")
    public ResponseEntity<LoadTestTaskDTO> startTask(@PathVariable Long id, @RequestParam String executor) {
        try {
            LoadTestTask task = taskService.startTask(id, executor);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(task);
            return ResponseEntity.ok(resultDTO);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("暂停任务")
    @PostMapping("/{id}/pause")
    public ResponseEntity<LoadTestTaskDTO> pauseTask(@PathVariable Long id) {
        try {
            LoadTestTask task = taskService.pauseTask(id);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(task);
            return ResponseEntity.ok(resultDTO);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("恢复任务")
    @PostMapping("/{id}/resume")
    public ResponseEntity<LoadTestTaskDTO> resumeTask(@PathVariable Long id) {
        try {
            LoadTestTask task = taskService.resumeTask(id);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(task);
            return ResponseEntity.ok(resultDTO);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("停止任务")
    @PostMapping("/{id}/stop")
    public ResponseEntity<LoadTestTaskDTO> stopTask(@PathVariable Long id, @RequestParam String reason) {
        try {
            LoadTestTask task = taskService.stopTask(id, reason);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(task);
            return ResponseEntity.ok(resultDTO);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("完成任务")
    @PostMapping("/{id}/complete")
    public ResponseEntity<LoadTestTaskDTO> completeTask(@PathVariable Long id, 
            @RequestBody(required = false) Map<String, Object> result) {
        try {
            LoadTestTask task = taskService.completeTask(id, result);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(task);
            return ResponseEntity.ok(resultDTO);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("取消任务")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<LoadTestTaskDTO> cancelTask(@PathVariable Long id, @RequestParam String reason) {
        try {
            LoadTestTask task = taskService.cancelTask(id, reason);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(task);
            return ResponseEntity.ok(resultDTO);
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
    public ResponseEntity<LoadTestTaskDTO> reExecuteTask(@PathVariable Long id, @RequestParam String executor) {
        try {
            LoadTestTask task = taskService.reExecuteTask(id, executor);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(task);
            return ResponseEntity.ok(resultDTO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("克隆任务")
    @PostMapping("/{id}/clone")
    public ResponseEntity<LoadTestTaskDTO> cloneTask(@PathVariable Long id, @RequestParam String newName) {
        try {
            LoadTestTask task = taskService.cloneTask(id, newName);
            LoadTestTaskDTO resultDTO = new LoadTestTaskDTO(task);
            return ResponseEntity.ok(resultDTO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据场景配置ID查询任务")
    @GetMapping("/scenario-config/{scenarioConfigId}")
    public ResponseEntity<List<LoadTestTaskDTO>> getTasksByScenarioConfig(@PathVariable Long scenarioConfigId) {
        List<LoadTestTask> tasks = taskService.findByScenarioConfigId(scenarioConfigId);
        List<LoadTestTaskDTO> taskDTOs = tasks.stream().map(LoadTestTaskDTO::new).toList();
        return ResponseEntity.ok(taskDTOs);
    }
    
    // 将DTO转换为实体对象
    private LoadTestTask convertToEntity(LoadTestTaskDTO dto) {
        LoadTestTask entity = new LoadTestTask();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setTaskCode(dto.getTaskCode());
        entity.setDescription(dto.getDescription());
        entity.setExecutor(dto.getExecutor());
        entity.setAssignee(dto.getAssignee());
        entity.setPlannedStartTime(dto.getPlannedStartTime());
        entity.setPlannedEndTime(dto.getPlannedEndTime());
        entity.setActualStartTime(dto.getActualStartTime());
        entity.setActualEndTime(dto.getActualEndTime());
        entity.setStatus(dto.getStatus());
        entity.setType(dto.getType());
        entity.setPriority(dto.getPriority());
        entity.setProgressPercentage(dto.getProgressPercentage());
        entity.setTestEnvironment(dto.getTestEnvironment());
        entity.setTestData(dto.getTestData());
        entity.setTestConfiguration(dto.getTestConfiguration());
        entity.setConcurrentUsers(dto.getConcurrentUsers());
        entity.setTestDuration(dto.getTestDuration());
        entity.setRampUpTime(dto.getRampUpTime());
        entity.setTargetThroughput(dto.getTargetThroughput());
        entity.setMaxResponseTime(dto.getMaxResponseTime());
        if (dto.getLoadTestEngine() != null) {
            try {
                entity.setLoadTestEngine(LoadTestEngine.valueOf(dto.getLoadTestEngine()));
            } catch (IllegalArgumentException e) {
                // 如果转换失败，使用默认值
                entity.setLoadTestEngine(LoadTestEngine.JMETER);
            }
        }
        entity.setTestScripts(dto.getTestScripts());
        entity.setTestResult(dto.getTestResult());
        entity.setExecutionLogs(dto.getExecutionLogs());
        entity.setErrorMessages(dto.getErrorMessages());
        entity.setSuccessRate(dto.getSuccessRate());
        entity.setAverageResponseTime(dto.getAverageResponseTime());
        entity.setMaxActualResponseTime(dto.getMaxActualResponseTime());
        entity.setThroughput(dto.getThroughput());
        entity.setErrorRate(dto.getErrorRate());
        entity.setConcurrentMode(dto.getConcurrentMode());
        entity.setRampUpStrategy(dto.getRampUpStrategy());
        entity.setInitialValue(dto.getInitialValue());
        entity.setStepInterval(dto.getStepInterval());
        entity.setStepIncrement(dto.getStepIncrement());
        entity.setMaxValue(dto.getMaxValue());
        entity.setStartTimeType(dto.getStartTimeType());
        entity.setPressureSources(dto.getPressureSources());
        entity.setMaxBandwidth(dto.getMaxBandwidth());
        entity.setTimeout(dto.getTimeout());
        entity.setDataLoopMode(dto.getDataLoopMode());
        entity.setMonitorMetrics(dto.getMonitorMetrics());
        entity.setNotificationMethods(dto.getNotificationMethods());
        entity.setNotificationReceivers(dto.getNotificationReceivers());
        entity.setReportPath(dto.getReportPath());
        entity.setCreatedAt(dto.getCreatedAt());
        entity.setUpdatedAt(dto.getUpdatedAt());
        
        // 处理关联对象
        if (dto.getRequirementId() != null && dto.getRequirementId() > 0) {
            LoadTestRequirement requirement = new LoadTestRequirement();
            requirement.setId(dto.getRequirementId());
            entity.setRequirement(requirement);
        }
        
        if (dto.getProjectId() != null && dto.getProjectId() > 0) {
            Project project = new Project();
            project.setId(dto.getProjectId());
            entity.setProject(project);
        }
        
        if (dto.getScenarioConfigId() != null && dto.getScenarioConfigId() > 0) {
            ScenarioConfig scenarioConfig = new ScenarioConfig();
            scenarioConfig.setId(dto.getScenarioConfigId());
            entity.setScenarioConfig(scenarioConfig);
        }
        
        if (dto.getTestPlanId() != null && dto.getTestPlanId() > 0) {
            TestPlan testPlan = new TestPlan();
            testPlan.setId(dto.getTestPlanId());
            entity.setTestPlan(testPlan);
        }
        
        return entity;
    }
}