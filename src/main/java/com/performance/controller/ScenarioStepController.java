package com.performance.controller;

import com.performance.model.ScenarioStep;
import com.performance.service.ScenarioStepService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * 场景步骤控制器
 * 提供场景步骤管理的RESTful API
 */
@RestController
@RequestMapping("/api/scenario-steps")
@CrossOrigin(origins = "*")
public class ScenarioStepController {
    
    private static final Logger logger = LoggerFactory.getLogger(ScenarioStepController.class);
    
    @Autowired
    private ScenarioStepService scenarioStepService;
    
    /**
     * 创建场景步骤
     */
    @PostMapping
    public ResponseEntity<?> createScenarioStep(@Valid @RequestBody ScenarioStep scenarioStep) {
        try {
            logger.info("Creating scenario step: {}", scenarioStep.getName());
            ScenarioStep createdStep = scenarioStepService.createScenarioStep(scenarioStep);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdStep);
        } catch (IllegalArgumentException e) {
            logger.error("Create scenario step failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("创建失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Create scenario step error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("创建步骤时发生错误");
        }
    }
    
    /**
     * 根据ID获取场景步骤
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getScenarioStepById(@PathVariable Long id) {
        try {
            logger.debug("Fetching scenario step by ID: {}", id);
            Optional<ScenarioStep> step = scenarioStepService.getScenarioStepById(id);
            
            if (step.isPresent()) {
                return ResponseEntity.ok(step.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Get scenario step error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取步骤时发生错误");
        }
    }
    
    /**
     * 根据场景配置ID获取所有步骤
     */
    @GetMapping("/scenario-config/{scenarioConfigId}")
    public ResponseEntity<?> getStepsByScenarioConfigId(
            @PathVariable Long scenarioConfigId,
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            logger.debug("Fetching steps by scenario config ID: {}", scenarioConfigId);
            
            // 修复：确保正确处理响应数据
            if (activeOnly) {
                List<ScenarioStep> steps = scenarioStepService.getActiveStepsByScenarioConfigId(scenarioConfigId);
                return ResponseEntity.ok(steps);
            }
            
            if (page >= 0 && size > 0) {
                Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "stepOrder"));
                Page<ScenarioStep> steps = scenarioStepService.getStepsByScenarioConfigId(scenarioConfigId, pageable);
                return ResponseEntity.ok(steps);
            } else {
                List<ScenarioStep> steps = scenarioStepService.getStepsByScenarioConfigId(scenarioConfigId);
                return ResponseEntity.ok(steps);
            }
        } catch (Exception e) {
            logger.error("Get steps by scenario config error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取步骤列表时发生错误: " + e.getMessage());
        }
    }
    
    /**
     * 搜索步骤
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchSteps(
            @RequestParam(required = false) Long scenarioConfigId,
            @RequestParam(required = false) ScenarioStep.StepType type,
            @RequestParam(required = false) ScenarioStep.StepStatus status,
            @RequestParam(required = false) String httpMethod) {
        try {
            logger.debug("Searching steps with multiple conditions");
            List<ScenarioStep> steps = scenarioStepService.searchSteps(scenarioConfigId, type, status, httpMethod);
            return ResponseEntity.ok(steps);
        } catch (Exception e) {
            logger.error("Search steps error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("搜索步骤时发生错误");
        }
    }
    
    /**
     * 更新场景步骤
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateScenarioStep(@PathVariable Long id, 
                                              @Valid @RequestBody ScenarioStep scenarioStep) {
        try {
            logger.info("Updating scenario step with ID: {}", id);
            ScenarioStep updatedStep = scenarioStepService.updateScenarioStep(id, scenarioStep);
            return ResponseEntity.ok(updatedStep);
        } catch (IllegalArgumentException e) {
            logger.error("Update scenario step failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("更新失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Update scenario step error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新步骤时发生错误");
        }
    }
    
    /**
     * 更新步骤状态
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStepStatus(@PathVariable Long id, 
                                            @RequestParam ScenarioStep.StepStatus status) {
        try {
            logger.info("Updating scenario step status to {} for ID: {}", status, id);
            ScenarioStep updatedStep = scenarioStepService.updateStepStatus(id, status);
            return ResponseEntity.ok(updatedStep);
        } catch (IllegalArgumentException e) {
            logger.error("Update step status failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("状态更新失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Update step status error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新状态时发生错误");
        }
    }
    
    /**
     * 调整步骤顺序
     */
    @PutMapping("/{stepId}/reorder")
    public ResponseEntity<?> reorderSteps(@PathVariable Long stepId,
                                        @RequestParam Long scenarioConfigId,
                                        @RequestParam Integer newOrder) {
        try {
            logger.info("Reordering step {} to position {}", stepId, newOrder);
            scenarioStepService.reorderSteps(scenarioConfigId, stepId, newOrder);
            return ResponseEntity.ok().body("步骤顺序调整成功");
        } catch (IllegalArgumentException e) {
            logger.error("Reorder steps failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("调整顺序失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Reorder steps error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("调整步骤顺序时发生错误");
        }
    }
    
    /**
     * 向上移动步骤
     */
    @PutMapping("/{stepId}/move-up")
    public ResponseEntity<?> moveStepUp(@PathVariable Long stepId) {
        try {
            logger.info("Moving step up: {}", stepId);
            scenarioStepService.moveStepUp(stepId);
            return ResponseEntity.ok().body("步骤上移成功");
        } catch (IllegalArgumentException | IllegalStateException e) {
            logger.error("Move step up failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("上移失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Move step up error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("移动步骤时发生错误");
        }
    }
    
    /**
     * 向下移动步骤
     */
    @PutMapping("/{stepId}/move-down")
    public ResponseEntity<?> moveStepDown(@PathVariable Long stepId) {
        try {
            logger.info("Moving step down: {}", stepId);
            scenarioStepService.moveStepDown(stepId);
            return ResponseEntity.ok().body("步骤下移成功");
        } catch (IllegalArgumentException | IllegalStateException e) {
            logger.error("Move step down failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("下移失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Move step down error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("移动步骤时发生错误");
        }
    }
    
    /**
     * 复制步骤
     */
    @PostMapping("/{stepId}/copy")
    public ResponseEntity<?> copyStep(@PathVariable Long stepId, @RequestParam String newName) {
        try {
            logger.info("Copying scenario step with ID: {}", stepId);
            ScenarioStep copiedStep = scenarioStepService.copyStep(stepId, newName);
            return ResponseEntity.status(HttpStatus.CREATED).body(copiedStep);
        } catch (IllegalArgumentException e) {
            logger.error("Copy scenario step failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("复制失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Copy scenario step error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("复制步骤时发生错误");
        }
    }
    
    /**
     * 删除场景步骤
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteScenarioStep(@PathVariable Long id) {
        try {
            logger.info("Deleting scenario step with ID: {}", id);
            scenarioStepService.deleteScenarioStep(id);
            return ResponseEntity.ok().body("删除成功");
        } catch (IllegalArgumentException e) {
            logger.error("Delete scenario step failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("删除失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Delete scenario step error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("删除步骤时发生错误");
        }
    }
    
    /**
     * 批量删除步骤
     */
    @DeleteMapping("/scenario-config/{scenarioConfigId}")
    public ResponseEntity<?> deleteStepsByScenarioConfigId(@PathVariable Long scenarioConfigId) {
        try {
            logger.info("Batch deleting steps by scenario config ID: {}", scenarioConfigId);
            scenarioStepService.deleteStepsByScenarioConfigId(scenarioConfigId);
            return ResponseEntity.ok().body("批量删除成功");
        } catch (Exception e) {
            logger.error("Batch delete steps error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("批量删除时发生错误");
        }
    }
    
    /**
     * 获取步骤统计信息
     */
    @GetMapping("/statistics/type")
    public ResponseEntity<?> getStepTypeStatistics(@RequestParam(required = false) Long scenarioConfigId) {
        try {
            logger.debug("Getting step type statistics");
            List<Object[]> statistics = scenarioStepService.getStepTypeStatistics(scenarioConfigId);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            logger.error("Get step type statistics error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取统计信息时发生错误");
        }
    }
    
    /**
     * 统计步骤数量
     */
    @GetMapping("/count/scenario-config/{scenarioConfigId}")
    public ResponseEntity<?> countStepsByScenarioConfigId(@PathVariable Long scenarioConfigId,
                                                        @RequestParam(defaultValue = "false") boolean activeOnly) {
        try {
            logger.debug("Counting steps for scenario config: {}", scenarioConfigId);
            
            long count;
            if (activeOnly) {
                count = scenarioStepService.countActiveStepsByScenarioConfigId(scenarioConfigId);
            } else {
                count = scenarioStepService.countStepsByScenarioConfigId(scenarioConfigId);
            }
            
            return ResponseEntity.ok().body("步骤数量: " + count);
        } catch (Exception e) {
            logger.error("Count steps error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("统计步骤数量时发生错误");
        }
    }
}