package com.performance.service;

import com.performance.model.Project;
import com.performance.model.ScenarioConfig;
import com.performance.model.TestScenario;
import com.performance.repository.ProjectRepository;
import com.performance.repository.ScenarioConfigRepository;
import com.performance.repository.TestScenarioRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 场景配置服务类
 * 提供场景配置的业务逻辑处理
 */
@Service
@Transactional
public class ScenarioConfigService {
    
    private static final Logger logger = LoggerFactory.getLogger(ScenarioConfigService.class);
    
    @Autowired
    private ScenarioConfigRepository scenarioConfigRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private TestScenarioRepository testScenarioRepository;
    
    /**
     * 创建场景配置
     */
    public ScenarioConfig createScenarioConfig(ScenarioConfig scenarioConfig) {
        logger.info("Creating scenario config: {}", scenarioConfig.getName());
        
        // 生成配置编号
        if (scenarioConfig.getConfigCode() == null || scenarioConfig.getConfigCode().isEmpty()) {
            scenarioConfig.setConfigCode(generateConfigCode());
        }
        
        // 验证配置编号唯一性
        if (scenarioConfigRepository.existsByConfigCode(scenarioConfig.getConfigCode())) {
            throw new IllegalArgumentException("配置编号已存在: " + scenarioConfig.getConfigCode());
        }
        
        // 验证项目下配置名称唯一性
        if (scenarioConfig.getProjectId() != null && 
            scenarioConfigRepository.existsByNameAndProjectId(scenarioConfig.getName(), scenarioConfig.getProjectId())) {
            throw new IllegalArgumentException("项目下配置名称已存在: " + scenarioConfig.getName());
        }
        
        // 如果提供了projectId但没有设置project对象，则根据projectId查找并设置project对象
        if (scenarioConfig.getProjectId() != null && scenarioConfig.getProject() == null) {
            Optional<Project> projectOpt = projectRepository.findById(scenarioConfig.getProjectId());
            if (projectOpt.isPresent()) {
                scenarioConfig.setProject(projectOpt.get());
            }
        }
        
        // 如果提供了scenarioId但没有设置scenario对象，则根据scenarioId查找并设置scenario对象
        if (scenarioConfig.getScenarioId() != null && scenarioConfig.getScenario() == null) {
            Optional<TestScenario> scenarioOpt = testScenarioRepository.findById(scenarioConfig.getScenarioId());
            if (scenarioOpt.isPresent()) {
                scenarioConfig.setScenario(scenarioOpt.get());
            }
        }
        
        // 设置默认值
        setDefaultValues(scenarioConfig);
        
        // 验证配置
        validateScenarioConfig(scenarioConfig);
        
        ScenarioConfig savedConfig = scenarioConfigRepository.save(scenarioConfig);
        logger.info("Successfully created scenario config with ID: {}", savedConfig.getId());
        
        return savedConfig;
    }
    
    /**
     * 根据ID获取场景配置
     */
    @Transactional(readOnly = true)
    public Optional<ScenarioConfig> getScenarioConfigById(Long id) {
        logger.debug("Fetching scenario config by ID: {}", id);
        return scenarioConfigRepository.findById(id);
    }
    
    /**
     * 根据配置编号获取场景配置
     */
    @Transactional(readOnly = true)
    public Optional<ScenarioConfig> getScenarioConfigByCode(String configCode) {
        logger.debug("Fetching scenario config by code: {}", configCode);
        return scenarioConfigRepository.findByConfigCode(configCode);
    }
    
    /**
     * 获取所有场景配置
     */
    @Transactional(readOnly = true)
    public List<ScenarioConfig> getAllScenarioConfigs() {
        logger.debug("Fetching all scenario configs");
        return scenarioConfigRepository.findAll();
    }
    
    /**
     * 分页获取场景配置
     */
    @Transactional(readOnly = true)
    public Page<ScenarioConfig> getScenarioConfigs(Pageable pageable) {
        logger.debug("Fetching scenario configs with pagination");
        return scenarioConfigRepository.findAll(pageable);
    }
    
    /**
     * 根据项目ID获取场景配置
     */
    @Transactional(readOnly = true)
    public List<ScenarioConfig> getScenarioConfigsByProject(Long projectId) {
        logger.debug("Fetching scenario configs by project ID: {}", projectId);
        return scenarioConfigRepository.findByProjectId(projectId);
    }
    
    /**
     * 根据项目ID分页获取场景配置
     */
    @Transactional(readOnly = true)
    public Page<ScenarioConfig> getScenarioConfigsByProject(Long projectId, Pageable pageable) {
        logger.debug("Fetching scenario configs by project ID with pagination: {}", projectId);
        return scenarioConfigRepository.findByProjectId(projectId, pageable);
    }
    
    /**
     * 根据创建人获取场景配置
     */
    @Transactional(readOnly = true)
    public List<ScenarioConfig> getScenarioConfigsByCreator(String creator) {
        logger.debug("Fetching scenario configs by creator: {}", creator);
        return scenarioConfigRepository.findByCreator(creator);
    }
    
    /**
     * 根据状态获取场景配置
     */
    @Transactional(readOnly = true)
    public List<ScenarioConfig> getScenarioConfigsByStatus(ScenarioConfig.ConfigStatus status) {
        logger.debug("Fetching scenario configs by status: {}", status);
        return scenarioConfigRepository.findByStatus(status);
    }
    
    /**
     * 根据场景类型获取配置
     */
    @Transactional(readOnly = true)
    public List<ScenarioConfig> getScenarioConfigsByType(ScenarioConfig.ScenarioType type) {
        logger.debug("Fetching scenario configs by type: {}", type);
        return scenarioConfigRepository.findByType(type);
    }
    
    /**
     * 获取模板配置
     */
    @Transactional(readOnly = true)
    public List<ScenarioConfig> getTemplateConfigs() {
        logger.debug("Fetching template configs");
        return scenarioConfigRepository.findByIsTemplateTrue();
    }
    
    /**
     * 根据名称搜索配置
     */
    @Transactional(readOnly = true)
    public List<ScenarioConfig> searchConfigsByName(String name) {
        logger.debug("Searching scenario configs by name: {}", name);
        return scenarioConfigRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * 多条件查询配置
     */
    @Transactional(readOnly = true)
    public Page<ScenarioConfig> searchConfigs(Long projectId, String creator, 
                                            ScenarioConfig.ConfigStatus status, 
                                            ScenarioConfig.ScenarioType type, 
                                            String targetEnvironment, 
                                            Pageable pageable) {
        logger.debug("Searching scenario configs with multiple conditions");
        return scenarioConfigRepository.findByMultipleConditions(
                projectId, creator, status, type, targetEnvironment, pageable);
    }
    
    /**
     * 更新场景配置
     */
    public ScenarioConfig updateScenarioConfig(Long id, ScenarioConfig updatedConfig) {
        logger.info("Updating scenario config with ID: {}", id);
        
        Optional<ScenarioConfig> existingConfigOpt = scenarioConfigRepository.findById(id);
        if (!existingConfigOpt.isPresent()) {
            throw new IllegalArgumentException("场景配置不存在，ID: " + id);
        }
        
        ScenarioConfig existingConfig = existingConfigOpt.get();
        
        // 更新字段
        updateConfigFields(existingConfig, updatedConfig);
        
        // 如果提供了projectId但没有设置project对象，则根据projectId查找并设置project对象
        if (updatedConfig.getProjectId() != null && existingConfig.getProject() == null) {
            Optional<Project> projectOpt = projectRepository.findById(updatedConfig.getProjectId());
            if (projectOpt.isPresent()) {
                existingConfig.setProject(projectOpt.get());
            }
        }
        
        // 如果提供了scenarioId但没有设置scenario对象，则根据scenarioId查找并设置scenario对象
        if (updatedConfig.getScenarioId() != null && existingConfig.getScenario() == null) {
            Optional<TestScenario> scenarioOpt = testScenarioRepository.findById(updatedConfig.getScenarioId());
            if (scenarioOpt.isPresent()) {
                existingConfig.setScenario(scenarioOpt.get());
            }
        }
        
        // 验证更新后的配置
        validateScenarioConfig(existingConfig);
        
        ScenarioConfig savedConfig = scenarioConfigRepository.save(existingConfig);
        logger.info("Successfully updated scenario config with ID: {}", savedConfig.getId());
        
        return savedConfig;
    }
    
    /**
     * 更新配置状态
     */
    public ScenarioConfig updateConfigStatus(Long id, ScenarioConfig.ConfigStatus status) {
        logger.info("Updating scenario config status to {} for ID: {}", status, id);
        
        Optional<ScenarioConfig> configOpt = scenarioConfigRepository.findById(id);
        if (!configOpt.isPresent()) {
            throw new IllegalArgumentException("场景配置不存在，ID: " + id);
        }
        
        ScenarioConfig config = configOpt.get();
        
        // 验证状态转换
        validateStatusTransition(config.getStatus(), status);
        
        config.setStatus(status);
        ScenarioConfig savedConfig = scenarioConfigRepository.save(config);
        
        logger.info("Successfully updated scenario config status to {} for ID: {}", status, id);
        return savedConfig;
    }
    
    /**
     * 删除场景配置
     */
    public void deleteScenarioConfig(Long id) {
        logger.info("Deleting scenario config with ID: {}", id);
        
        if (!scenarioConfigRepository.existsById(id)) {
            throw new IllegalArgumentException("场景配置不存在，ID: " + id);
        }
        
        // 检查是否有子配置
        List<ScenarioConfig> childConfigs = scenarioConfigRepository.findByParentConfigId(id);
        if (!childConfigs.isEmpty()) {
            throw new IllegalStateException("无法删除配置，存在子配置");
        }
        
        scenarioConfigRepository.deleteById(id);
        logger.info("Successfully deleted scenario config with ID: {}", id);
    }
    
    /**
     * 批量删除场景配置
     */
    public void deleteScenarioConfigs(List<Long> ids) {
        logger.info("Batch deleting scenario configs, count: {}", ids.size());
        
        for (Long id : ids) {
            deleteScenarioConfig(id);
        }
        
        logger.info("Successfully batch deleted scenario configs");
    }
    
    /**
     * 复制配置
     */
    public ScenarioConfig copyConfig(Long id, String newName, String newCreator) {
        logger.info("Copying scenario config with ID: {}", id);
        
        Optional<ScenarioConfig> originalConfigOpt = scenarioConfigRepository.findById(id);
        if (!originalConfigOpt.isPresent()) {
            throw new IllegalArgumentException("原始配置不存在，ID: " + id);
        }
        
        ScenarioConfig originalConfig = originalConfigOpt.get();
        ScenarioConfig copiedConfig = createCopyOfConfig(originalConfig, newName, newCreator);
        
        ScenarioConfig savedConfig = scenarioConfigRepository.save(copiedConfig);
        logger.info("Successfully copied scenario config, new ID: {}", savedConfig.getId());
        
        return savedConfig;
    }
    
    /**
     * 创建模板配置
     */
    public ScenarioConfig createTemplate(Long id, String templateName) {
        logger.info("Creating template from scenario config with ID: {}", id);
        
        Optional<ScenarioConfig> configOpt = scenarioConfigRepository.findById(id);
        if (!configOpt.isPresent()) {
            throw new IllegalArgumentException("场景配置不存在，ID: " + id);
        }
        
        ScenarioConfig config = configOpt.get();
        ScenarioConfig template = createCopyOfConfig(config, templateName, config.getCreator());
        template.setIsTemplate(true);
        template.setStatus(ScenarioConfig.ConfigStatus.PUBLISHED);
        
        ScenarioConfig savedTemplate = scenarioConfigRepository.save(template);
        logger.info("Successfully created template, ID: {}", savedTemplate.getId());
        
        return savedTemplate;
    }
    
    /**
     * 从模板创建配置
     */
    public ScenarioConfig createFromTemplate(Long templateId, String configName, String creator) {
        logger.info("Creating config from template with ID: {}", templateId);
        
        Optional<ScenarioConfig> templateOpt = scenarioConfigRepository.findById(templateId);
        if (!templateOpt.isPresent() || !templateOpt.get().getIsTemplate()) {
            throw new IllegalArgumentException("模板配置不存在，ID: " + templateId);
        }
        
        ScenarioConfig template = templateOpt.get();
        ScenarioConfig newConfig = createCopyOfConfig(template, configName, creator);
        newConfig.setIsTemplate(false);
        newConfig.setParentConfig(template);
        newConfig.setStatus(ScenarioConfig.ConfigStatus.DRAFT);
        
        ScenarioConfig savedConfig = scenarioConfigRepository.save(newConfig);
        logger.info("Successfully created config from template, new ID: {}", savedConfig.getId());
        
        return savedConfig;
    }
    
    /**
     * 验证配置
     */
    public boolean validateConfig(Long id) {
        logger.info("Validating scenario config with ID: {}", id);
        
        Optional<ScenarioConfig> configOpt = scenarioConfigRepository.findById(id);
        if (!configOpt.isPresent()) {
            throw new IllegalArgumentException("场景配置不存在，ID: " + id);
        }
        
        ScenarioConfig config = configOpt.get();
        
        try {
            validateScenarioConfig(config);
            
            // 更新验证状态
            config.setValidationStatus("VALID");
            config.setValidationMessage("配置验证通过");
            scenarioConfigRepository.save(config);
            
            logger.info("Scenario config validation successful for ID: {}", id);
            return true;
        } catch (Exception e) {
            // 更新验证状态
            config.setValidationStatus("INVALID");
            config.setValidationMessage(e.getMessage());
            scenarioConfigRepository.save(config);
            
            logger.warn("Scenario config validation failed for ID: {}, error: {}", id, e.getMessage());
            return false;
        }
    }
    
    /**
     * 获取配置统计信息
     */
    @Transactional(readOnly = true)
    public List<Object[]> getConfigStatistics(Long projectId) {
        logger.debug("Getting config statistics for project: {}", projectId);
        return scenarioConfigRepository.getConfigStatistics(projectId);
    }
    
    /**
     * 统计配置数量
     */
    @Transactional(readOnly = true)
    public long countConfigsByProject(Long projectId) {
        return scenarioConfigRepository.countByProjectId(projectId);
    }
    
    /**
     * 统计配置数量按状态
     */
    @Transactional(readOnly = true)
    public long countConfigsByStatus(ScenarioConfig.ConfigStatus status) {
        return scenarioConfigRepository.countByStatus(status);
    }
    
    /**
     * 查找相似配置
     */
    @Transactional(readOnly = true)
    public List<ScenarioConfig> findSimilarConfigs(Integer concurrentUsers, Integer duration, String environment) {
        logger.debug("Finding similar configs with users: {}, duration: {}, environment: {}", 
                    concurrentUsers, duration, environment);
        
        // 设置相似度范围（±20%）
        int userRange = (int) (concurrentUsers * 0.2);
        int durationRange = (int) (duration * 0.2);
        
        return scenarioConfigRepository.findSimilarConfigs(
                concurrentUsers - userRange, concurrentUsers + userRange,
                duration - durationRange, duration + durationRange,
                environment);
    }
    
    /**
     * 清理过期配置
     */
    public int cleanupExpiredConfigs(int daysOld) {
        logger.info("Cleaning up expired configs older than {} days", daysOld);
        
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(daysOld);
        List<ScenarioConfig> expiredConfigs = scenarioConfigRepository.findExpiredConfigs(
                ScenarioConfig.ConfigStatus.DRAFT, cutoffTime);
        
        int deletedCount = 0;
        for (ScenarioConfig config : expiredConfigs) {
            try {
                deleteScenarioConfig(config.getId());
                deletedCount++;
            } catch (Exception e) {
                logger.warn("Failed to delete expired config ID: {}, error: {}", config.getId(), e.getMessage());
            }
        }
        
        logger.info("Successfully cleaned up {} expired configs", deletedCount);
        return deletedCount;
    }
    
    /**
     * 根据测试场景ID获取场景配置
     */
    @Transactional(readOnly = true)
    public List<ScenarioConfig> getScenarioConfigsByScenarioId(Long scenarioId) {
        logger.debug("Fetching scenario configs by scenario ID: {}", scenarioId);
        return scenarioConfigRepository.findByScenarioId(scenarioId);
    }
    
    // 私有辅助方法
    
    private String generateConfigCode() {
        return "SC_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private void setDefaultValues(ScenarioConfig config) {
        if (config.getStatus() == null) {
            config.setStatus(ScenarioConfig.ConfigStatus.DRAFT);
        }
        if (config.getType() == null) {
            config.setType(ScenarioConfig.ScenarioType.LOAD_TEST);
        }
        if (config.getPriority() == null) {
            config.setPriority(3);
        }
        if (config.getIsTemplate() == null) {
            config.setIsTemplate(false);
        }
        if (config.getConcurrentUsers() == null) {
            config.setConcurrentUsers(1);
        }
        if (config.getDurationMinutes() == null) {
            config.setDurationMinutes(5);
        }
        if (config.getRampUpMinutes() == null) {
            config.setRampUpMinutes(1);
        }
        if (config.getTargetSuccessRate() == null) {
            config.setTargetSuccessRate(99.0);
        }
        if (config.getMaxErrorRate() == null) {
            config.setMaxErrorRate(1.0);
        }
        if (config.getLoadGeneratorCount() == null) {
            config.setLoadGeneratorCount(1);
        }
        if (config.getDataIsolation() == null) {
            config.setDataIsolation(false);
        }
        if (config.getDataCleanup() == null) {
            config.setDataCleanup(false);
        }
        if (config.getEnableMonitoring() == null) {
            config.setEnableMonitoring(true);
        }
        if (config.getExecutionCount() == null) {
            config.setExecutionCount(0);
        }
    }
    
    private void validateScenarioConfig(ScenarioConfig config) {
        if (config.getName() == null || config.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("配置名称不能为空");
        }
        
        if (config.getCreator() == null || config.getCreator().trim().isEmpty()) {
            throw new IllegalArgumentException("创建人不能为空");
        }
        
        if (config.getTargetEnvironment() == null || config.getTargetEnvironment().trim().isEmpty()) {
            throw new IllegalArgumentException("目标环境不能为空");
        }
        
        if (config.getConcurrentUsers() <= 0) {
            throw new IllegalArgumentException("并发用户数必须大于0");
        }
        
        if (config.getDurationMinutes() <= 0) {
            throw new IllegalArgumentException("测试持续时间必须大于0");
        }
        
        if (config.getRampUpMinutes() < 0) {
            throw new IllegalArgumentException("加压时间不能为负数");
        }
        
        if (config.getTargetSuccessRate() != null && 
            (config.getTargetSuccessRate() < 0 || config.getTargetSuccessRate() > 100)) {
            throw new IllegalArgumentException("目标成功率必须在0-100之间");
        }
        
        if (config.getMaxErrorRate() != null && 
            (config.getMaxErrorRate() < 0 || config.getMaxErrorRate() > 100)) {
            throw new IllegalArgumentException("最大错误率必须在0-100之间");
        }
    }
    
    private void validateStatusTransition(ScenarioConfig.ConfigStatus currentStatus, 
                                        ScenarioConfig.ConfigStatus newStatus) {
        // 实现状态转换验证逻辑
        if (currentStatus == ScenarioConfig.ConfigStatus.ARCHIVED && 
            newStatus != ScenarioConfig.ConfigStatus.DRAFT) {
            throw new IllegalStateException("已归档的配置只能恢复为草稿状态");
        }
        
        if (currentStatus == ScenarioConfig.ConfigStatus.PUBLISHED && 
            newStatus == ScenarioConfig.ConfigStatus.DRAFT) {
            throw new IllegalStateException("已发布的配置不能回退为草稿状态");
        }
    }
    
    private void updateConfigFields(ScenarioConfig existingConfig, ScenarioConfig updatedConfig) {
        if (updatedConfig.getName() != null) {
            existingConfig.setName(updatedConfig.getName());
        }
        if (updatedConfig.getDescription() != null) {
            existingConfig.setDescription(updatedConfig.getDescription());
        }
        if (updatedConfig.getMaintainer() != null) {
            existingConfig.setMaintainer(updatedConfig.getMaintainer());
        }
        if (updatedConfig.getType() != null) {
            existingConfig.setType(updatedConfig.getType());
        }
        if (updatedConfig.getCategory() != null) {
            existingConfig.setCategory(updatedConfig.getCategory());
        }
        if (updatedConfig.getTags() != null) {
            existingConfig.setTags(updatedConfig.getTags());
        }
        if (updatedConfig.getPriority() != null) {
            existingConfig.setPriority(updatedConfig.getPriority());
        }
        if (updatedConfig.getConcurrentUsers() != null) {
            existingConfig.setConcurrentUsers(updatedConfig.getConcurrentUsers());
        }
        if (updatedConfig.getDurationMinutes() != null) {
            existingConfig.setDurationMinutes(updatedConfig.getDurationMinutes());
        }
        if (updatedConfig.getRampUpMinutes() != null) {
            existingConfig.setRampUpMinutes(updatedConfig.getRampUpMinutes());
        }
        if (updatedConfig.getSteadyStateMinutes() != null) {
            existingConfig.setSteadyStateMinutes(updatedConfig.getSteadyStateMinutes());
        }
        if (updatedConfig.getRampDownMinutes() != null) {
            existingConfig.setRampDownMinutes(updatedConfig.getRampDownMinutes());
        }
        if (updatedConfig.getTargetThroughput() != null) {
            existingConfig.setTargetThroughput(updatedConfig.getTargetThroughput());
        }
        if (updatedConfig.getMaxResponseTime() != null) {
            existingConfig.setMaxResponseTime(updatedConfig.getMaxResponseTime());
        }
        if (updatedConfig.getTargetSuccessRate() != null) {
            existingConfig.setTargetSuccessRate(updatedConfig.getTargetSuccessRate());
        }
        if (updatedConfig.getMaxErrorRate() != null) {
            existingConfig.setMaxErrorRate(updatedConfig.getMaxErrorRate());
        }
        if (updatedConfig.getLoadGeneratorCount() != null) {
            existingConfig.setLoadGeneratorCount(updatedConfig.getLoadGeneratorCount());
        }
        if (updatedConfig.getLoadGeneratorType() != null) {
            existingConfig.setLoadGeneratorType(updatedConfig.getLoadGeneratorType());
        }
        if (updatedConfig.getResourceRequirements() != null) {
            existingConfig.setResourceRequirements(updatedConfig.getResourceRequirements());
        }
        if (updatedConfig.getTargetEnvironment() != null) {
            existingConfig.setTargetEnvironment(updatedConfig.getTargetEnvironment());
        }
        if (updatedConfig.getBaseUrl() != null) {
            existingConfig.setBaseUrl(updatedConfig.getBaseUrl());
        }
        if (updatedConfig.getEnvironmentVariables() != null) {
            existingConfig.setEnvironmentVariables(updatedConfig.getEnvironmentVariables());
        }
        if (updatedConfig.getNetworkConfig() != null) {
            existingConfig.setNetworkConfig(updatedConfig.getNetworkConfig());
        }
        if (updatedConfig.getTestDataConfig() != null) {
            existingConfig.setTestDataConfig(updatedConfig.getTestDataConfig());
        }
        if (updatedConfig.getDataIsolation() != null) {
            existingConfig.setDataIsolation(updatedConfig.getDataIsolation());
        }
        if (updatedConfig.getDataCleanup() != null) {
            existingConfig.setDataCleanup(updatedConfig.getDataCleanup());
        }
        if (updatedConfig.getEnableMonitoring() != null) {
            existingConfig.setEnableMonitoring(updatedConfig.getEnableMonitoring());
        }
        if (updatedConfig.getMonitoringConfig() != null) {
            existingConfig.setMonitoringConfig(updatedConfig.getMonitoringConfig());
        }
        if (updatedConfig.getAlertRules() != null) {
            existingConfig.setAlertRules(updatedConfig.getAlertRules());
        }
        if (updatedConfig.getCustomParams() != null) {
            existingConfig.setCustomParams(updatedConfig.getCustomParams());
        }
        if (updatedConfig.getAdvancedSettings() != null) {
            existingConfig.setAdvancedSettings(updatedConfig.getAdvancedSettings());
        }
        // 添加测试脚本相关字段的更新
        if (updatedConfig.getTestScriptId() != null) {
            existingConfig.setTestScriptId(updatedConfig.getTestScriptId());
        }
        if (updatedConfig.getTestScriptType() != null) {
            existingConfig.setTestScriptType(updatedConfig.getTestScriptType());
        }
    }
    
    private ScenarioConfig createCopyOfConfig(ScenarioConfig original, String newName, String newCreator) {
        ScenarioConfig copy = new ScenarioConfig();
        
        // 基本信息
        copy.setName(newName);
        copy.setConfigCode(generateConfigCode());
        copy.setDescription(original.getDescription());
        copy.setProject(original.getProject());
        copy.setScenario(original.getScenario());
        copy.setCreator(newCreator);
        copy.setMaintainer(newCreator);
        copy.setStatus(ScenarioConfig.ConfigStatus.DRAFT);
        copy.setType(original.getType());
        copy.setCategory(original.getCategory());
        copy.setTags(original.getTags());
        copy.setPriority(original.getPriority());
        copy.setIsTemplate(false);
        
        // 负载配置
        copy.setConcurrentUsers(original.getConcurrentUsers());
        copy.setDurationMinutes(original.getDurationMinutes());
        copy.setRampUpMinutes(original.getRampUpMinutes());
        copy.setSteadyStateMinutes(original.getSteadyStateMinutes());
        copy.setRampDownMinutes(original.getRampDownMinutes());
        
        // 性能指标配置
        copy.setTargetThroughput(original.getTargetThroughput());
        copy.setMaxResponseTime(original.getMaxResponseTime());
        copy.setTargetSuccessRate(original.getTargetSuccessRate());
        copy.setMaxErrorRate(original.getMaxErrorRate());
        
        // 资源配置
        copy.setLoadGeneratorCount(original.getLoadGeneratorCount());
        copy.setLoadGeneratorType(original.getLoadGeneratorType());
        copy.setResourceRequirements(original.getResourceRequirements());
        
        // 环境配置
        copy.setTargetEnvironment(original.getTargetEnvironment());
        copy.setBaseUrl(original.getBaseUrl());
        copy.setEnvironmentVariables(original.getEnvironmentVariables());
        copy.setNetworkConfig(original.getNetworkConfig());
        
        // 数据配置
        copy.setTestDataConfig(original.getTestDataConfig());
        copy.setDataIsolation(original.getDataIsolation());
        copy.setDataCleanup(original.getDataCleanup());
        
        // 监控配置
        copy.setEnableMonitoring(original.getEnableMonitoring());
        copy.setMonitoringConfig(original.getMonitoringConfig());
        copy.setAlertRules(original.getAlertRules());
        
        // 扩展配置
        copy.setCustomParams(original.getCustomParams());
        copy.setAdvancedSettings(original.getAdvancedSettings());
        
        // 重置执行统计
        copy.setExecutionCount(0);
        copy.setLastExecutionTime(null);
        copy.setLastExecutionResult(null);
        copy.setValidationStatus(null);
        copy.setValidationMessage(null);
        
        return copy;
    }
}