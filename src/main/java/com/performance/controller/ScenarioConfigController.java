package com.performance.controller;

import com.performance.dto.ScenarioConfigDTO;
import com.performance.model.ScenarioConfig;
import com.performance.service.ScenarioConfigService;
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
import java.util.stream.Collectors;

/**
 * 场景配置控制器
 * 提供场景配置管理的RESTful API
 */
@RestController
@RequestMapping("/api/scenario-configs")
@CrossOrigin(origins = "*")
public class ScenarioConfigController {
    
    private static final Logger logger = LoggerFactory.getLogger(ScenarioConfigController.class);
    
    @Autowired
    private ScenarioConfigService scenarioConfigService;
    
    /**
     * 创建场景配置
     */
    @PostMapping
    public ResponseEntity<?> createScenarioConfig(@Valid @RequestBody ScenarioConfig scenarioConfig) {
        try {
            logger.info("Creating scenario config: {}", scenarioConfig.getName());
            ScenarioConfig createdConfig = scenarioConfigService.createScenarioConfig(scenarioConfig);
            // 使用DTO返回，确保关联信息能够正确序列化
            ScenarioConfigDTO configDTO = new ScenarioConfigDTO(createdConfig);
            return ResponseEntity.status(HttpStatus.CREATED).body(configDTO);
        } catch (IllegalArgumentException e) {
            logger.error("Create scenario config failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("创建失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Create scenario config error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("创建配置时发生错误");
        }
    }
    
    /**
     * 根据ID获取场景配置
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getScenarioConfigById(@PathVariable Long id) {
        try {
            logger.debug("Fetching scenario config by ID: {}", id);
            Optional<ScenarioConfig> config = scenarioConfigService.getScenarioConfigById(id);
            
            if (config.isPresent()) {
                // 使用DTO返回，确保关联信息能够正确序列化
                ScenarioConfigDTO configDTO = new ScenarioConfigDTO(config.get());
                return ResponseEntity.ok(configDTO);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Get scenario config error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取配置时发生错误");
        }
    }
    
    /**
     * 根据配置编号获取场景配置
     */
    @GetMapping("/code/{configCode}")
    public ResponseEntity<?> getScenarioConfigByCode(@PathVariable String configCode) {
        try {
            logger.debug("Fetching scenario config by code: {}", configCode);
            Optional<ScenarioConfig> config = scenarioConfigService.getScenarioConfigByCode(configCode);
            
            if (config.isPresent()) {
                // 使用DTO返回，确保关联信息能够正确序列化
                ScenarioConfigDTO configDTO = new ScenarioConfigDTO(config.get());
                return ResponseEntity.ok(configDTO);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Get scenario config by code error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取配置时发生错误");
        }
    }
    
    /**
     * 分页获取场景配置
     */
    @GetMapping
    public ResponseEntity<?> getScenarioConfigs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        try {
            logger.debug("Fetching scenario configs with pagination");
            
            Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
            
            Page<ScenarioConfig> configs = scenarioConfigService.getScenarioConfigs(pageable);
            // 转换为DTO
            Page<ScenarioConfigDTO> configDTOs = configs.map(ScenarioConfigDTO::new);
            return ResponseEntity.ok(configDTOs);
        } catch (Exception e) {
            logger.error("Get scenario configs error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取配置列表时发生错误");
        }
    }
    
    /**
     * 根据项目ID获取场景配置
     */
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getScenarioConfigsByProject(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            logger.debug("Fetching scenario configs by project ID: {}", projectId);
            
            if (page >= 0 && size > 0) {
                Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
                Page<ScenarioConfig> configs = scenarioConfigService.getScenarioConfigsByProject(projectId, pageable);
                // 转换为DTO
                Page<ScenarioConfigDTO> configDTOs = configs.map(ScenarioConfigDTO::new);
                return ResponseEntity.ok(configDTOs);
            } else {
                List<ScenarioConfig> configs = scenarioConfigService.getScenarioConfigsByProject(projectId);
                // 转换为DTO
                List<ScenarioConfigDTO> configDTOs = configs.stream()
                    .map(ScenarioConfigDTO::new)
                    .collect(java.util.stream.Collectors.toList());
                return ResponseEntity.ok(configDTOs);
            }
        } catch (Exception e) {
            logger.error("Get scenario configs by project error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取项目配置时发生错误");
        }
    }
    
    /**
     * 根据创建人获取场景配置
     */
    @GetMapping("/creator/{creator}")
    public ResponseEntity<?> getScenarioConfigsByCreator(@PathVariable String creator) {
        try {
            logger.debug("Fetching scenario configs by creator: {}", creator);
            List<ScenarioConfig> configs = scenarioConfigService.getScenarioConfigsByCreator(creator);
            // 转换为DTO
            List<ScenarioConfigDTO> configDTOs = configs.stream()
                .map(ScenarioConfigDTO::new)
                .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(configDTOs);
        } catch (Exception e) {
            logger.error("Get scenario configs by creator error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取配置时发生错误");
        }
    }
    
    /**
     * 根据状态获取场景配置
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getScenarioConfigsByStatus(@PathVariable ScenarioConfig.ConfigStatus status) {
        try {
            logger.debug("Fetching scenario configs by status: {}", status);
            List<ScenarioConfig> configs = scenarioConfigService.getScenarioConfigsByStatus(status);
            // 转换为DTO
            List<ScenarioConfigDTO> configDTOs = configs.stream()
                .map(ScenarioConfigDTO::new)
                .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(configDTOs);
        } catch (Exception e) {
            logger.error("Get scenario configs by status error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取配置时发生错误");
        }
    }
    
    /**
     * 获取模板配置
     */
    @GetMapping("/templates")
    public ResponseEntity<?> getTemplateConfigs() {
        try {
            logger.debug("Fetching template configs");
            List<ScenarioConfig> configs = scenarioConfigService.getTemplateConfigs();
            // 转换为DTO
            List<ScenarioConfigDTO> configDTOs = configs.stream()
                .map(ScenarioConfigDTO::new)
                .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(configDTOs);
        } catch (Exception e) {
            logger.error("Get template configs error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取模板配置时发生错误");
        }
    }
    
    /**
     * 搜索场景配置
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchConfigs(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String creator,
            @RequestParam(required = false) ScenarioConfig.ConfigStatus status,
            @RequestParam(required = false) ScenarioConfig.ScenarioType type,
            @RequestParam(required = false) String targetEnvironment,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            logger.debug("Searching scenario configs with multiple conditions");
            
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
            Page<ScenarioConfig> configs = scenarioConfigService.searchConfigs(
                projectId, creator, status, type, targetEnvironment, pageable);
            
            // 转换为DTO
            Page<ScenarioConfigDTO> configDTOs = configs.map(ScenarioConfigDTO::new);
            return ResponseEntity.ok(configDTOs);
        } catch (Exception e) {
            logger.error("Search configs error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("搜索配置时发生错误");
        }
    }
    
    /**
     * 更新场景配置
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateScenarioConfig(@PathVariable Long id, 
                                                @Valid @RequestBody ScenarioConfig scenarioConfig) {
        try {
            logger.info("Updating scenario config with ID: {}", id);
            ScenarioConfig updatedConfig = scenarioConfigService.updateScenarioConfig(id, scenarioConfig);
            // 使用DTO返回，确保关联信息能够正确序列化
            ScenarioConfigDTO configDTO = new ScenarioConfigDTO(updatedConfig);
            return ResponseEntity.ok(configDTO);
        } catch (IllegalArgumentException e) {
            logger.error("Update scenario config failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("更新失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Update scenario config error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新配置时发生错误");
        }
    }
    
    /**
     * 更新配置状态
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateConfigStatus(@PathVariable Long id, 
                                              @RequestParam ScenarioConfig.ConfigStatus status) {
        try {
            logger.info("Updating scenario config status to {} for ID: {}", status, id);
            ScenarioConfig updatedConfig = scenarioConfigService.updateConfigStatus(id, status);
            // 使用DTO返回，确保关联信息能够正确序列化
            ScenarioConfigDTO configDTO = new ScenarioConfigDTO(updatedConfig);
            return ResponseEntity.ok(configDTO);
        } catch (IllegalArgumentException | IllegalStateException e) {
            logger.error("Update config status failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("状态更新失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Update config status error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新状态时发生错误");
        }
    }
    
    /**
     * 复制配置
     */
    @PostMapping("/{id}/copy")
    public ResponseEntity<?> copyConfig(@PathVariable Long id, 
                                      @RequestParam String newName,
                                      @RequestParam String newCreator) {
        try {
            logger.info("Copying scenario config with ID: {}", id);
            ScenarioConfig copiedConfig = scenarioConfigService.copyConfig(id, newName, newCreator);
            // 使用DTO返回，确保关联信息能够正确序列化
            ScenarioConfigDTO configDTO = new ScenarioConfigDTO(copiedConfig);
            return ResponseEntity.status(HttpStatus.CREATED).body(configDTO);
        } catch (IllegalArgumentException e) {
            logger.error("Copy scenario config failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("复制失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Copy scenario config error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("复制配置时发生错误");
        }
    }
    
    /**
     * 创建模板配置
     */
    @PostMapping("/{id}/template")
    public ResponseEntity<?> createTemplate(@PathVariable Long id, @RequestParam String templateName) {
        try {
            logger.info("Creating template from scenario config with ID: {}", id);
            ScenarioConfig template = scenarioConfigService.createTemplate(id, templateName);
            // 使用DTO返回，确保关联信息能够正确序列化
            ScenarioConfigDTO configDTO = new ScenarioConfigDTO(template);
            return ResponseEntity.status(HttpStatus.CREATED).body(configDTO);
        } catch (IllegalArgumentException e) {
            logger.error("Create template failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("创建模板失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Create template error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("创建模板时发生错误");
        }
    }
    
    /**
     * 从模板创建配置
     */
    @PostMapping("/template/{templateId}/create")
    public ResponseEntity<?> createFromTemplate(@PathVariable Long templateId, 
                                              @RequestParam String configName,
                                              @RequestParam String creator) {
        try {
            logger.info("Creating config from template with ID: {}", templateId);
            ScenarioConfig config = scenarioConfigService.createFromTemplate(templateId, configName, creator);
            // 使用DTO返回，确保关联信息能够正确序列化
            ScenarioConfigDTO configDTO = new ScenarioConfigDTO(config);
            return ResponseEntity.status(HttpStatus.CREATED).body(configDTO);
        } catch (IllegalArgumentException e) {
            logger.error("Create from template failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("从模板创建失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Create from template error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("从模板创建配置时发生错误");
        }
    }
    
    /**
     * 验证配置
     */
    @PostMapping("/{id}/validate")
    public ResponseEntity<?> validateConfig(@PathVariable Long id) {
        try {
            logger.info("Validating scenario config with ID: {}", id);
            boolean isValid = scenarioConfigService.validateConfig(id);
            
            if (isValid) {
                return ResponseEntity.ok().body("配置验证通过");
            } else {
                return ResponseEntity.badRequest().body("配置验证失败");
            }
        } catch (IllegalArgumentException e) {
            logger.error("Validate config failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("验证失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Validate config error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("验证配置时发生错误");
        }
    }
    
    /**
     * 删除场景配置
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteScenarioConfig(@PathVariable Long id) {
        try {
            logger.info("Deleting scenario config with ID: {}", id);
            scenarioConfigService.deleteScenarioConfig(id);
            return ResponseEntity.ok().body("删除成功");
        } catch (IllegalArgumentException | IllegalStateException e) {
            logger.error("Delete scenario config failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("删除失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Delete scenario config error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("删除配置时发生错误");
        }
    }
    
    /**
     * 批量删除场景配置
     */
    @DeleteMapping("/batch")
    public ResponseEntity<?> deleteScenarioConfigs(@RequestBody List<Long> ids) {
        try {
            logger.info("Batch deleting scenario configs, count: {}", ids.size());
            scenarioConfigService.deleteScenarioConfigs(ids);
            return ResponseEntity.ok().body("批量删除成功");
        } catch (Exception e) {
            logger.error("Batch delete scenario configs error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("批量删除时发生错误");
        }
    }
    
    /**
     * 获取配置统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getConfigStatistics(@RequestParam(required = false) Long projectId) {
        try {
            logger.debug("Getting config statistics for project: {}", projectId);
            List<Object[]> statistics = scenarioConfigService.getConfigStatistics(projectId);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            logger.error("Get config statistics error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取统计信息时发生错误");
        }
    }
    
    /**
     * 查找相似配置
     */
    @GetMapping("/similar")
    public ResponseEntity<?> findSimilarConfigs(@RequestParam Integer concurrentUsers,
                                               @RequestParam Integer duration,
                                               @RequestParam String environment) {
        try {
            logger.debug("Finding similar configs");
            List<ScenarioConfig> configs = scenarioConfigService.findSimilarConfigs(
                    concurrentUsers, duration, environment);
            return ResponseEntity.ok(configs);
        } catch (Exception e) {
            logger.error("Find similar configs error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("查找相似配置时发生错误");
        }
    }
    
    /**
     * 清理过期配置
     */
    @DeleteMapping("/cleanup")
    public ResponseEntity<?> cleanupExpiredConfigs(@RequestParam(defaultValue = "30") int daysOld) {
        try {
            logger.info("Cleaning up expired configs older than {} days", daysOld);
            int deletedCount = scenarioConfigService.cleanupExpiredConfigs(daysOld);
            return ResponseEntity.ok().body("清理完成，删除了 " + deletedCount + " 个过期配置");
        } catch (Exception e) {
            logger.error("Cleanup expired configs error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("清理过期配置时发生错误");
        }
    }
    
    /**
     * 根据测试场景ID获取场景配置
     */
    @GetMapping("/scenario/{scenarioId}")
    public ResponseEntity<?> getScenarioConfigsByScenarioId(@PathVariable Long scenarioId) {
        try {
            logger.debug("Fetching scenario configs by scenario ID: {}", scenarioId);
            List<ScenarioConfig> configs = scenarioConfigService.getScenarioConfigsByScenarioId(scenarioId);
            // 转换为DTO
            List<ScenarioConfigDTO> configDTOs = configs.stream()
                .map(ScenarioConfigDTO::new)
                .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(configDTOs);
        } catch (Exception e) {
            logger.error("Get scenario configs by scenario ID error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取场景配置时发生错误");
        }
    }
}