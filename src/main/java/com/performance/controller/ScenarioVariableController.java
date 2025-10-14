package com.performance.controller;

import com.performance.model.ScenarioVariable;
import com.performance.service.ScenarioVariableService;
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
 * 场景变量控制器
 * 提供场景变量管理的RESTful API
 */
@RestController
@RequestMapping("/api/scenario-variables")
@CrossOrigin(origins = "*")
public class ScenarioVariableController {
    
    private static final Logger logger = LoggerFactory.getLogger(ScenarioVariableController.class);
    
    @Autowired
    private ScenarioVariableService scenarioVariableService;
    
    /**
     * 创建场景变量
     */
    @PostMapping
    public ResponseEntity<?> createScenarioVariable(@Valid @RequestBody ScenarioVariable scenarioVariable) {
        try {
            logger.info("Creating scenario variable: {}", scenarioVariable.getName());
            ScenarioVariable createdVariable = scenarioVariableService.createScenarioVariable(scenarioVariable);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdVariable);
        } catch (IllegalArgumentException e) {
            logger.error("Create scenario variable failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("创建失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Create scenario variable error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("创建变量时发生错误");
        }
    }
    
    /**
     * 根据ID获取场景变量
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getScenarioVariableById(@PathVariable Long id) {
        try {
            logger.debug("Fetching scenario variable by ID: {}", id);
            Optional<ScenarioVariable> variable = scenarioVariableService.getScenarioVariableById(id);
            
            if (variable.isPresent()) {
                return ResponseEntity.ok(variable.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Get scenario variable error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取变量时发生错误");
        }
    }
    
    /**
     * 根据场景配置ID获取所有变量
     */
    @GetMapping("/scenario-config/{scenarioConfigId}")
    public ResponseEntity<?> getVariablesByScenarioConfigId(
            @PathVariable Long scenarioConfigId,
            @RequestParam(defaultValue = "false") boolean requiredOnly,
            @RequestParam(defaultValue = "false") boolean encryptedOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            logger.debug("Fetching variables by scenario config ID: {}", scenarioConfigId);
            
            if (requiredOnly) {
                List<ScenarioVariable> variables = scenarioVariableService.getRequiredVariablesByScenarioConfigId(scenarioConfigId);
                return ResponseEntity.ok(variables);
            }
            
            if (encryptedOnly) {
                List<ScenarioVariable> variables = scenarioVariableService.getEncryptedVariablesByScenarioConfigId(scenarioConfigId);
                return ResponseEntity.ok(variables);
            }
            
            if (page >= 0 && size > 0) {
                Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
                Page<ScenarioVariable> variables = scenarioVariableService.getVariablesByScenarioConfigId(scenarioConfigId, pageable);
                return ResponseEntity.ok(variables);
            } else {
                List<ScenarioVariable> variables = scenarioVariableService.getVariablesByScenarioConfigId(scenarioConfigId);
                return ResponseEntity.ok(variables);
            }
        } catch (Exception e) {
            logger.error("Get variables by scenario config error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取变量列表时发生错误");
        }
    }
    
    /**
     * 根据场景配置ID和变量名称获取变量
     */
    @GetMapping("/scenario-config/{scenarioConfigId}/name/{name}")
    public ResponseEntity<?> getVariableByName(@PathVariable Long scenarioConfigId, @PathVariable String name) {
        try {
            logger.debug("Fetching variable by name: {} in scenario config: {}", name, scenarioConfigId);
            Optional<ScenarioVariable> variable = scenarioVariableService.getVariableByName(scenarioConfigId, name);
            
            if (variable.isPresent()) {
                return ResponseEntity.ok(variable.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Get variable by name error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取变量时发生错误");
        }
    }
    
    /**
     * 根据变量类型获取变量
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<?> getVariablesByType(@PathVariable ScenarioVariable.VariableType type) {
        try {
            logger.debug("Fetching variables by type: {}", type);
            List<ScenarioVariable> variables = scenarioVariableService.getVariablesByType(type);
            return ResponseEntity.ok(variables);
        } catch (Exception e) {
            logger.error("Get variables by type error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取变量时发生错误");
        }
    }
    
    /**
     * 根据作用域获取变量
     */
    @GetMapping("/scope/{scope}")
    public ResponseEntity<?> getVariablesByScope(@PathVariable ScenarioVariable.VariableScope scope) {
        try {
            logger.debug("Fetching variables by scope: {}", scope);
            List<ScenarioVariable> variables = scenarioVariableService.getVariablesByScope(scope);
            return ResponseEntity.ok(variables);
        } catch (Exception e) {
            logger.error("Get variables by scope error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取变量时发生错误");
        }
    }
    
    /**
     * 搜索变量
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchVariables(
            @RequestParam(required = false) Long scenarioConfigId,
            @RequestParam(required = false) ScenarioVariable.VariableType type,
            @RequestParam(required = false) ScenarioVariable.DataType dataType,
            @RequestParam(required = false) ScenarioVariable.VariableScope scope,
            @RequestParam(required = false) Boolean isRequired) {
        try {
            logger.debug("Searching variables with multiple conditions");
            List<ScenarioVariable> variables = scenarioVariableService.searchVariables(
                    scenarioConfigId, type, dataType, scope, isRequired);
            return ResponseEntity.ok(variables);
        } catch (Exception e) {
            logger.error("Search variables error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("搜索变量时发生错误");
        }
    }
    
    /**
     * 更新场景变量
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateScenarioVariable(@PathVariable Long id, 
                                                  @Valid @RequestBody ScenarioVariable scenarioVariable) {
        try {
            logger.info("Updating scenario variable with ID: {}", id);
            ScenarioVariable updatedVariable = scenarioVariableService.updateScenarioVariable(id, scenarioVariable);
            return ResponseEntity.ok(updatedVariable);
        } catch (IllegalArgumentException e) {
            logger.error("Update scenario variable failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("更新失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Update scenario variable error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新变量时发生错误");
        }
    }
    
    /**
     * 更新变量当前值
     */
    @PutMapping("/scenario-config/{scenarioConfigId}/name/{name}/current-value")
    public ResponseEntity<?> updateVariableCurrentValue(@PathVariable Long scenarioConfigId,
                                                       @PathVariable String name,
                                                       @RequestParam String currentValue) {
        try {
            logger.info("Updating current value for variable: {} in scenario config: {}", name, scenarioConfigId);
            int updatedCount = scenarioVariableService.updateVariableCurrentValue(scenarioConfigId, name, currentValue);
            return ResponseEntity.ok().body("更新成功，影响变量数量: " + updatedCount);
        } catch (Exception e) {
            logger.error("Update variable current value error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新变量值时发生错误");
        }
    }
    
    /**
     * 清空所有变量的当前值
     */
    @PutMapping("/scenario-config/{scenarioConfigId}/clear-current-values")
    public ResponseEntity<?> clearAllCurrentValues(@PathVariable Long scenarioConfigId) {
        try {
            logger.info("Clearing all current values for scenario config: {}", scenarioConfigId);
            int clearedCount = scenarioVariableService.clearAllCurrentValues(scenarioConfigId);
            return ResponseEntity.ok().body("清空成功，影响变量数量: " + clearedCount);
        } catch (Exception e) {
            logger.error("Clear all current values error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("清空变量值时发生错误");
        }
    }
    
    /**
     * 生成随机值
     */
    @PostMapping("/{id}/generate-value")
    public ResponseEntity<?> generateRandomValue(@PathVariable Long id) {
        try {
            logger.info("Generating random value for variable ID: {}", id);
            Optional<ScenarioVariable> variableOpt = scenarioVariableService.getScenarioVariableById(id);
            
            if (!variableOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            ScenarioVariable variable = variableOpt.get();
            String randomValue = scenarioVariableService.generateRandomValue(variable);
            return ResponseEntity.ok().body("生成的随机值: " + randomValue);
        } catch (Exception e) {
            logger.error("Generate random value error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("生成随机值时发生错误");
        }
    }
    
    /**
     * 验证变量值
     */
    @PostMapping("/{id}/validate-value")
    public ResponseEntity<?> validateVariableValue(@PathVariable Long id, @RequestParam String value) {
        try {
            logger.info("Validating value for variable ID: {}", id);
            Optional<ScenarioVariable> variableOpt = scenarioVariableService.getScenarioVariableById(id);
            
            if (!variableOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            ScenarioVariable variable = variableOpt.get();
            boolean isValid = scenarioVariableService.validateVariableValue(variable, value);
            
            if (isValid) {
                return ResponseEntity.ok().body("变量值验证通过");
            } else {
                return ResponseEntity.badRequest().body("变量值验证失败");
            }
        } catch (Exception e) {
            logger.error("Validate variable value error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("验证变量值时发生错误");
        }
    }
    
    /**
     * 复制变量
     */
    @PostMapping("/{variableId}/copy")
    public ResponseEntity<?> copyVariable(@PathVariable Long variableId, @RequestParam String newName) {
        try {
            logger.info("Copying scenario variable with ID: {}", variableId);
            ScenarioVariable copiedVariable = scenarioVariableService.copyVariable(variableId, newName);
            return ResponseEntity.status(HttpStatus.CREATED).body(copiedVariable);
        } catch (IllegalArgumentException e) {
            logger.error("Copy scenario variable failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("复制失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Copy scenario variable error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("复制变量时发生错误");
        }
    }
    
    /**
     * 删除场景变量
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteScenarioVariable(@PathVariable Long id) {
        try {
            logger.info("Deleting scenario variable with ID: {}", id);
            scenarioVariableService.deleteScenarioVariable(id);
            return ResponseEntity.ok().body("删除成功");
        } catch (IllegalArgumentException e) {
            logger.error("Delete scenario variable failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("删除失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Delete scenario variable error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("删除变量时发生错误");
        }
    }
    
    /**
     * 批量删除变量
     */
    @DeleteMapping("/scenario-config/{scenarioConfigId}")
    public ResponseEntity<?> deleteVariablesByScenarioConfigId(@PathVariable Long scenarioConfigId) {
        try {
            logger.info("Batch deleting variables by scenario config ID: {}", scenarioConfigId);
            scenarioVariableService.deleteVariablesByScenarioConfigId(scenarioConfigId);
            return ResponseEntity.ok().body("批量删除成功");
        } catch (Exception e) {
            logger.error("Batch delete variables error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("批量删除时发生错误");
        }
    }
    
    /**
     * 获取变量统计信息
     */
    @GetMapping("/statistics/type")
    public ResponseEntity<?> getVariableTypeStatistics(@RequestParam(required = false) Long scenarioConfigId) {
        try {
            logger.debug("Getting variable type statistics");
            List<Object[]> statistics = scenarioVariableService.getVariableTypeStatistics(scenarioConfigId);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            logger.error("Get variable type statistics error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取统计信息时发生错误");
        }
    }
    
    /**
     * 统计变量数量
     */
    @GetMapping("/count/scenario-config/{scenarioConfigId}")
    public ResponseEntity<?> countVariablesByScenarioConfigId(@PathVariable Long scenarioConfigId,
                                                            @RequestParam(defaultValue = "false") boolean requiredOnly) {
        try {
            logger.debug("Counting variables for scenario config: {}", scenarioConfigId);
            
            long count;
            if (requiredOnly) {
                count = scenarioVariableService.countRequiredVariablesByScenarioConfigId(scenarioConfigId);
            } else {
                count = scenarioVariableService.countVariablesByScenarioConfigId(scenarioConfigId);
            }
            
            return ResponseEntity.ok().body("变量数量: " + count);
        } catch (Exception e) {
            logger.error("Count variables error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("统计变量数量时发生错误");
        }
    }
}