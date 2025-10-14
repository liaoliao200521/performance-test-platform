package com.performance.controller;

import com.performance.engine.ExecutionEngine;
import com.performance.engine.ExecutionException;
import com.performance.engine.factory.ExecutionEngineFactory;
import com.performance.engine.manager.ExecutionEngineManager;
import com.performance.engine.result.ExecutionResult;
import com.performance.model.LoadTestEngine;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 执行引擎控制器
 * 提供执行引擎管理和任务执行的RESTful API接口
 */
@Api(tags = "执行引擎管理")
@RestController
@RequestMapping("/api/execution-engine")
@CrossOrigin(origins = "*")
public class ExecutionEngineController {
    
    private static final Logger logger = LoggerFactory.getLogger(ExecutionEngineController.class);
    
    @Autowired
    private ExecutionEngineManager executionManager;
    
    @Autowired
    private ExecutionEngineFactory engineFactory;
    
    /**
     * 启动任务执行
     */
    @ApiOperation("启动任务执行")
    @PostMapping("/tasks/{taskId}/start")
    public ResponseEntity<?> startTaskExecution(
            @ApiParam("任务ID") @PathVariable Long taskId,
            @ApiParam("执行人") @RequestParam String executor) {
        try {
            logger.info("Starting task execution: {} by {}", taskId, executor);
            String executionId = executionManager.startTaskExecution(taskId, executor);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "任务执行启动成功",
                    "executionId", executionId
            ));
            
        } catch (ExecutionException e) {
            logger.error("Failed to start task execution: {}", taskId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "启动任务执行失败: " + e.getMessage(),
                    "errorCode", e.getErrorCode()
            ));
        } catch (Exception e) {
            logger.error("Unexpected error starting task execution: {}", taskId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 停止任务执行
     */
    @ApiOperation("停止任务执行")
    @PostMapping("/executions/{executionId}/stop")
    public ResponseEntity<?> stopTaskExecution(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            logger.info("Stopping task execution: {}", executionId);
            executionManager.stopTaskExecution(executionId);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "任务执行停止成功"
            ));
            
        } catch (ExecutionException e) {
            logger.error("Failed to stop task execution: {}", executionId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "停止任务执行失败: " + e.getMessage(),
                    "errorCode", e.getErrorCode()
            ));
        } catch (Exception e) {
            logger.error("Unexpected error stopping task execution: {}", executionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 暂停任务执行
     */
    @ApiOperation("暂停任务执行")
    @PostMapping("/executions/{executionId}/pause")
    public ResponseEntity<?> pauseTaskExecution(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            logger.info("Pausing task execution: {}", executionId);
            executionManager.pauseTaskExecution(executionId);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "任务执行暂停成功"
            ));
            
        } catch (ExecutionException e) {
            logger.error("Failed to pause task execution: {}", executionId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "暂停任务执行失败: " + e.getMessage(),
                    "errorCode", e.getErrorCode()
            ));
        } catch (Exception e) {
            logger.error("Unexpected error pausing task execution: {}", executionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 恢复任务执行
     */
    @ApiOperation("恢复任务执行")
    @PostMapping("/executions/{executionId}/resume")
    public ResponseEntity<?> resumeTaskExecution(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            logger.info("Resuming task execution: {}", executionId);
            executionManager.resumeTaskExecution(executionId);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "任务执行恢复成功"
            ));
            
        } catch (ExecutionException e) {
            logger.error("Failed to resume task execution: {}", executionId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "恢复任务执行失败: " + e.getMessage(),
                    "errorCode", e.getErrorCode()
            ));
        } catch (Exception e) {
            logger.error("Unexpected error resuming task execution: {}", executionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取执行状态
     */
    @ApiOperation("获取执行状态")
    @GetMapping("/executions/{executionId}/status")
    public ResponseEntity<?> getExecutionStatus(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            ExecutionEngine.ExecutionStatus status = executionManager.getExecutionStatus(executionId);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "status", status.name(),
                    "statusDescription", status.getDescription()
            ));
            
        } catch (ExecutionException e) {
            logger.error("Failed to get execution status: {}", executionId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "获取执行状态失败: " + e.getMessage(),
                    "errorCode", e.getErrorCode()
            ));
        } catch (Exception e) {
            logger.error("Unexpected error getting execution status: {}", executionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取执行进度
     */
    @ApiOperation("获取执行进度")
    @GetMapping("/executions/{executionId}/progress")
    public ResponseEntity<?> getExecutionProgress(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            ExecutionEngine.ExecutionProgress progress = executionManager.getExecutionProgress(executionId);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "progress", progress
            ));
            
        } catch (ExecutionException e) {
            logger.error("Failed to get execution progress: {}", executionId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "获取执行进度失败: " + e.getMessage(),
                    "errorCode", e.getErrorCode()
            ));
        } catch (Exception e) {
            logger.error("Unexpected error getting execution progress: {}", executionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取实时指标
     */
    @ApiOperation("获取实时指标")
    @GetMapping("/executions/{executionId}/metrics")
    public ResponseEntity<?> getRealtimeMetrics(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            ExecutionEngine.ExecutionMetrics metrics = executionManager.getRealtimeMetrics(executionId);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "metrics", metrics
            ));
            
        } catch (ExecutionException e) {
            logger.error("Failed to get realtime metrics: {}", executionId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "获取实时指标失败: " + e.getMessage(),
                    "errorCode", e.getErrorCode()
            ));
        } catch (Exception e) {
            logger.error("Unexpected error getting realtime metrics: {}", executionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取执行结果
     */
    @ApiOperation("获取执行结果")
    @GetMapping("/executions/{executionId}/result")
    public ResponseEntity<?> getExecutionResult(
            @ApiParam("执行ID") @PathVariable String executionId) {
        try {
            ExecutionResult result = executionManager.getExecutionResult(executionId);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "result", result
            ));
            
        } catch (ExecutionException e) {
            logger.error("Failed to get execution result: {}", executionId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "获取执行结果失败: " + e.getMessage(),
                    "errorCode", e.getErrorCode()
            ));
        } catch (Exception e) {
            logger.error("Unexpected error getting execution result: {}", executionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取所有活动执行
     */
    @ApiOperation("获取所有活动执行")
    @GetMapping("/executions/active")
    public ResponseEntity<?> getActiveExecutions() {
        try {
            Map<String, ExecutionEngineManager.ExecutionSummary> activeExecutions = 
                    executionManager.getActiveExecutions();
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "executions", activeExecutions,
                    "count", activeExecutions.size()
            ));
            
        } catch (Exception e) {
            logger.error("Unexpected error getting active executions", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 清理已完成的执行
     */
    @ApiOperation("清理已完成的执行")
    @PostMapping("/executions/cleanup")
    public ResponseEntity<?> cleanupCompletedExecutions() {
        try {
            executionManager.cleanupCompletedExecutions();
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "清理已完成执行成功"
            ));
            
        } catch (Exception e) {
            logger.error("Unexpected error cleaning up executions", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取支持的执行引擎
     */
    @ApiOperation("获取支持的执行引擎")
    @GetMapping("/engines/supported")
    public ResponseEntity<?> getSupportedEngines() {
        try {
            Set<LoadTestEngine> supportedEngines = engineFactory.getSupportedEngines();
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "engines", supportedEngines
            ));
            
        } catch (Exception e) {
            logger.error("Unexpected error getting supported engines", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取可用的执行引擎
     */
    @ApiOperation("获取可用的执行引擎")
    @GetMapping("/engines/available")
    public ResponseEntity<?> getAvailableEngines() {
        try {
            Set<LoadTestEngine> availableEngines = engineFactory.getAvailableEngines();
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "engines", availableEngines
            ));
            
        } catch (Exception e) {
            logger.error("Unexpected error getting available engines", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取所有引擎信息
     */
    @ApiOperation("获取所有引擎信息")
    @GetMapping("/engines/info")
    public ResponseEntity<?> getAllEngineInfo() {
        try {
            List<ExecutionEngineFactory.EngineInfo> engineInfoList = engineFactory.getAllEngineInfo();
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "engines", engineInfoList
            ));
            
        } catch (Exception e) {
            logger.error("Unexpected error getting engine info", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 检查引擎可用性
     */
    @ApiOperation("检查引擎可用性")
    @GetMapping("/engines/{engineType}/availability")
    public ResponseEntity<?> checkEngineAvailability(
            @ApiParam("引擎类型") @PathVariable LoadTestEngine engineType) {
        try {
            boolean isAvailable = engineFactory.isEngineAvailable(engineType);
            ExecutionEngineFactory.EngineInfo engineInfo = engineFactory.getEngineInfo(engineType);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "engineType", engineType,
                    "available", isAvailable,
                    "engineInfo", engineInfo
            ));
            
        } catch (Exception e) {
            logger.error("Unexpected error checking engine availability: {}", engineType, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 刷新引擎可用性
     */
    @ApiOperation("刷新引擎可用性")
    @PostMapping("/engines/refresh")
    public ResponseEntity<?> refreshEngineAvailability() {
        try {
            engineFactory.refreshEngineAvailability();
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "引擎可用性刷新成功"
            ));
            
        } catch (Exception e) {
            logger.error("Unexpected error refreshing engine availability", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取推荐引擎
     */
    @ApiOperation("获取推荐引擎")
    @PostMapping("/engines/recommend")
    public ResponseEntity<?> getRecommendedEngine(
            @RequestParam(required = false) LoadTestEngine preferredEngine,
            @RequestParam(required = false) String scriptType,
            @RequestParam(defaultValue = "1") int concurrentUsers,
            @RequestParam(defaultValue = "5") int durationMinutes,
            @RequestParam(defaultValue = "false") boolean distributedExecution) {
        try {
            ExecutionEngineFactory.EngineSelectionCriteria criteria = 
                    new ExecutionEngineFactory.EngineSelectionCriteria();
            
            criteria.setPreferredEngine(preferredEngine);
            criteria.setScriptType(scriptType);
            criteria.setConcurrentUsers(concurrentUsers);
            criteria.setDurationMinutes(durationMinutes);
            criteria.setDistributedExecution(distributedExecution);
            
            LoadTestEngine recommendedEngine = engineFactory.getRecommendedEngine(criteria);
            ExecutionEngineFactory.EngineInfo engineInfo = engineFactory.getEngineInfo(recommendedEngine);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "recommendedEngine", recommendedEngine,
                    "engineInfo", engineInfo,
                    "criteria", Map.of(
                            "preferredEngine", preferredEngine,
                            "scriptType", scriptType,
                            "concurrentUsers", concurrentUsers,
                            "durationMinutes", durationMinutes,
                            "distributedExecution", distributedExecution
                    )
            ));
            
        } catch (Exception e) {
            logger.error("Unexpected error getting recommended engine", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "系统错误: " + e.getMessage()
            ));
        }
    }
}