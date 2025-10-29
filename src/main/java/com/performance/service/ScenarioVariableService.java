package com.performance.service;

import com.performance.model.ScenarioVariable;
import com.performance.model.ScenarioConfig;
import com.performance.repository.ScenarioVariableRepository;
import com.performance.repository.ScenarioConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 场景变量服务类
 * 提供场景变量的业务逻辑处理
 */
@Service
@Transactional
public class ScenarioVariableService {
    
    private static final Logger logger = LoggerFactory.getLogger(ScenarioVariableService.class);
    
    @Autowired
    private ScenarioVariableRepository scenarioVariableRepository;
    
    @Autowired
    private ScenarioConfigRepository scenarioConfigRepository;
    
    /**
     * 创建场景变量
     */
    public ScenarioVariable createScenarioVariable(ScenarioVariable variable) {
        logger.info("Creating scenario variable: {}", variable.getName());
        
        // 验证场景配置存在（但允许场景配置为null）
        if (variable.getScenarioConfig() != null && variable.getScenarioConfig().getId() != null && variable.getScenarioConfig().getId() > 0) {
            // 如果提供了有效的场景配置ID，需要查找完整的场景配置对象
            Optional<ScenarioConfig> configOpt = scenarioConfigRepository.findById(variable.getScenarioConfig().getId());
            if (!configOpt.isPresent()) {
                throw new IllegalArgumentException("场景配置不存在");
            }
            variable.setScenarioConfig(configOpt.get());
        } else {
            // 如果没有提供有效的场景配置ID，设置为null
            variable.setScenarioConfig(null);
        }
        
        // 验证变量名称唯一性（仅在场景配置存在时验证）
        if (variable.getScenarioConfig() != null && variable.getScenarioConfig().getId() != null) {
            if (scenarioVariableRepository.existsByScenarioConfigIdAndName(
                    variable.getScenarioConfig().getId(), variable.getName())) {
                throw new IllegalArgumentException("变量名称已存在: " + variable.getName());
            }
        }
        
        // 设置默认值并验证
        setDefaultValues(variable);
        validateScenarioVariable(variable);
        
        ScenarioVariable savedVariable = scenarioVariableRepository.save(variable);
        logger.info("Successfully created scenario variable with ID: {}", savedVariable.getId());
        
        return savedVariable;
    }
    
    /**
     * 根据ID获取场景变量
     */
    @Transactional(readOnly = true)
    public Optional<ScenarioVariable> getScenarioVariableById(Long id) {
        logger.debug("Fetching scenario variable by ID: {}", id);
        return scenarioVariableRepository.findById(id);
    }
    
    /**
     * 根据场景配置ID获取所有变量
     */
    @Transactional(readOnly = true)
    public List<ScenarioVariable> getVariablesByScenarioConfigId(Long scenarioConfigId) {
        logger.debug("Fetching variables by scenario config ID: {}", scenarioConfigId);
        return scenarioVariableRepository.findByScenarioConfigId(scenarioConfigId);
    }
    
    /**
     * 根据场景配置ID分页获取变量
     */
    @Transactional(readOnly = true)
    public Page<ScenarioVariable> getVariablesByScenarioConfigId(Long scenarioConfigId, Pageable pageable) {
        logger.debug("Fetching variables by scenario config ID with pagination: {}", scenarioConfigId);
        return scenarioVariableRepository.findByScenarioConfigId(scenarioConfigId, pageable);
    }
    
    /**
     * 根据场景配置ID和变量名称获取变量
     */
    @Transactional(readOnly = true)
    public Optional<ScenarioVariable> getVariableByName(Long scenarioConfigId, String name) {
        logger.debug("Fetching variable by name: {} in scenario config: {}", name, scenarioConfigId);
        return scenarioVariableRepository.findByScenarioConfigIdAndName(scenarioConfigId, name);
    }
    
    /**
     * 根据变量类型获取变量
     */
    @Transactional(readOnly = true)
    public List<ScenarioVariable> getVariablesByType(ScenarioVariable.VariableType type) {
        logger.debug("Fetching variables by type: {}", type);
        return scenarioVariableRepository.findByType(type);
    }
    
    /**
     * 根据作用域获取变量
     */
    @Transactional(readOnly = true)
    public List<ScenarioVariable> getVariablesByScope(ScenarioVariable.VariableScope scope) {
        logger.debug("Fetching variables by scope: {}", scope);
        return scenarioVariableRepository.findByScope(scope);
    }
    
    /**
     * 获取必需的变量
     */
    @Transactional(readOnly = true)
    public List<ScenarioVariable> getRequiredVariablesByScenarioConfigId(Long scenarioConfigId) {
        logger.debug("Fetching required variables by scenario config ID: {}", scenarioConfigId);
        return scenarioVariableRepository.findByScenarioConfigIdAndIsRequiredTrue(scenarioConfigId);
    }
    
    /**
     * 获取加密的变量
     */
    @Transactional(readOnly = true)
    public List<ScenarioVariable> getEncryptedVariablesByScenarioConfigId(Long scenarioConfigId) {
        logger.debug("Fetching encrypted variables by scenario config ID: {}", scenarioConfigId);
        return scenarioVariableRepository.findByScenarioConfigIdAndIsEncryptedTrue(scenarioConfigId);
    }
    
    /**
     * 多条件查询变量
     */
    @Transactional(readOnly = true)
    public List<ScenarioVariable> searchVariables(Long scenarioConfigId, ScenarioVariable.VariableType type, 
                                                ScenarioVariable.DataType dataType, 
                                                ScenarioVariable.VariableScope scope, Boolean isRequired) {
        logger.debug("Searching variables with multiple conditions");
        return scenarioVariableRepository.findByMultipleConditions(scenarioConfigId, type, dataType, scope, isRequired);
    }
    
    /**
     * 更新场景变量
     */
    public ScenarioVariable updateScenarioVariable(Long id, ScenarioVariable updatedVariable) {
        logger.info("Updating scenario variable with ID: {}", id);
        
        Optional<ScenarioVariable> existingVariableOpt = scenarioVariableRepository.findById(id);
        if (!existingVariableOpt.isPresent()) {
            throw new IllegalArgumentException("场景变量不存在，ID: " + id);
        }
        
        ScenarioVariable existingVariable = existingVariableOpt.get();
        updateVariableFields(existingVariable, updatedVariable);
        validateScenarioVariable(existingVariable);
        
        ScenarioVariable savedVariable = scenarioVariableRepository.save(existingVariable);
        logger.info("Successfully updated scenario variable with ID: {}", savedVariable.getId());
        
        return savedVariable;
    }
    
    /**
     * 更新变量当前值
     */
    public int updateVariableCurrentValue(Long scenarioConfigId, String name, String currentValue) {
        logger.info("Updating current value for variable: {} in scenario config: {}", name, scenarioConfigId);
        
        int updatedCount = scenarioVariableRepository.updateCurrentValue(scenarioConfigId, name, currentValue);
        logger.info("Successfully updated current value for {} variables", updatedCount);
        
        return updatedCount;
    }
    
    /**
     * 清空所有变量的当前值
     */
    public int clearAllCurrentValues(Long scenarioConfigId) {
        logger.info("Clearing all current values for scenario config: {}", scenarioConfigId);
        
        int clearedCount = scenarioVariableRepository.clearCurrentValues(scenarioConfigId);
        logger.info("Successfully cleared current values for {} variables", clearedCount);
        
        return clearedCount;
    }
    
    /**
     * 复制变量
     */
    public ScenarioVariable copyVariable(Long variableId, String newName) {
        logger.info("Copying scenario variable with ID: {}", variableId);
        
        Optional<ScenarioVariable> originalVariableOpt = scenarioVariableRepository.findById(variableId);
        if (!originalVariableOpt.isPresent()) {
            throw new IllegalArgumentException("原始变量不存在，ID: " + variableId);
        }
        
        ScenarioVariable originalVariable = originalVariableOpt.get();
        ScenarioVariable copiedVariable = createCopyOfVariable(originalVariable, newName);
        
        ScenarioVariable savedVariable = scenarioVariableRepository.save(copiedVariable);
        logger.info("Successfully copied scenario variable, new ID: {}", savedVariable.getId());
        
        return savedVariable;
    }
    
    /**
     * 删除场景变量
     */
    public void deleteScenarioVariable(Long id) {
        logger.info("Deleting scenario variable with ID: {}", id);
        
        if (!scenarioVariableRepository.existsById(id)) {
            throw new IllegalArgumentException("场景变量不存在，ID: " + id);
        }
        
        scenarioVariableRepository.deleteById(id);
        logger.info("Successfully deleted scenario variable with ID: {}", id);
    }
    
    /**
     * 批量删除变量
     */
    public void deleteVariablesByScenarioConfigId(Long scenarioConfigId) {
        logger.info("Batch deleting variables by scenario config ID: {}", scenarioConfigId);
        scenarioVariableRepository.deleteByScenarioConfigId(scenarioConfigId);
        logger.info("Successfully batch deleted variables for scenario config: {}", scenarioConfigId);
    }
    
    /**
     * 生成随机值
     */
    public String generateRandomValue(ScenarioVariable variable) {
        logger.debug("Generating random value for variable: {}", variable.getName());
        
        switch (variable.getDataType()) {
            case STRING:
                return generateRandomString(variable);
            case INTEGER:
                return generateRandomInteger(variable);
            case DOUBLE:
                return generateRandomDouble(variable);
            case BOOLEAN:
                return String.valueOf(Math.random() > 0.5);
            case UUID:
                return UUID.randomUUID().toString();
            case EMAIL:
                return generateRandomEmail();
            case PHONE:
                return generateRandomPhone();
            default:
                return "default_value";
        }
    }
    
    /**
     * 验证变量值
     */
    public boolean validateVariableValue(ScenarioVariable variable, String value) {
        logger.debug("Validating value for variable: {}", variable.getName());
        
        if (variable.getIsRequired() && (value == null || value.trim().isEmpty())) {
            return false;
        }
        
        // 根据数据类型验证
        try {
            switch (variable.getDataType()) {
                case INTEGER:
                    Integer.parseInt(value);
                    break;
                case DOUBLE:
                    Double.parseDouble(value);
                    break;
                case BOOLEAN:
                    Boolean.parseBoolean(value);
                    break;
                // 其他验证逻辑...
            }
            return true;
        } catch (Exception e) {
            logger.warn("Variable value validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 获取变量统计信息
     */
    @Transactional(readOnly = true)
    public List<Object[]> getVariableTypeStatistics(Long scenarioConfigId) {
        logger.debug("Getting variable type statistics for scenario config: {}", scenarioConfigId);
        return scenarioVariableRepository.getVariableTypeStatistics(scenarioConfigId);
    }
    
    /**
     * 统计变量数量
     */
    @Transactional(readOnly = true)
    public long countVariablesByScenarioConfigId(Long scenarioConfigId) {
        return scenarioVariableRepository.countByScenarioConfigId(scenarioConfigId);
    }
    
    /**
     * 统计必需变量数量
     */
    @Transactional(readOnly = true)
    public long countRequiredVariablesByScenarioConfigId(Long scenarioConfigId) {
        return scenarioVariableRepository.countByScenarioConfigIdAndIsRequiredTrue(scenarioConfigId);
    }
    
    // 私有辅助方法
    
    private void setDefaultValues(ScenarioVariable variable) {
        if (variable.getDataType() == null) {
            variable.setDataType(ScenarioVariable.DataType.STRING);
        }
        if (variable.getScope() == null) {
            variable.setScope(ScenarioVariable.VariableScope.GLOBAL);
        }
        if (variable.getIsRequired() == null) {
            variable.setIsRequired(false);
        }
        if (variable.getIsEncrypted() == null) {
            variable.setIsEncrypted(false);
        }
        if (variable.getUpdateStrategy() == null) {
            variable.setUpdateStrategy(ScenarioVariable.UpdateStrategy.ONCE);
        }
        if (variable.getSharingMode() == null) {
            variable.setSharingMode("UNIQUE");
        }
    }
    
    private void validateScenarioVariable(ScenarioVariable variable) {
        if (variable.getName() == null || variable.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("变量名称不能为空");
        }
        if (variable.getType() == null) {
            throw new IllegalArgumentException("变量类型不能为空");
        }
        if (variable.getDataType() == null) {
            throw new IllegalArgumentException("数据类型不能为空");
        }
        if (variable.getScope() == null) {
            throw new IllegalArgumentException("变量作用域不能为空");
        }
        
        // 验证数值范围
        if (variable.getStringLength() != null && variable.getStringLength() <= 0) {
            throw new IllegalArgumentException("字符串长度必须大于0");
        }
        if (variable.getDecimalPlaces() != null && variable.getDecimalPlaces() < 0) {
            throw new IllegalArgumentException("小数位数不能为负数");
        }
        if (variable.getUpdateFrequency() != null && variable.getUpdateFrequency() <= 0) {
            throw new IllegalArgumentException("更新频率必须大于0");
        }
    }
    
    private void updateVariableFields(ScenarioVariable existingVariable, ScenarioVariable updatedVariable) {
        if (updatedVariable.getName() != null) {
            existingVariable.setName(updatedVariable.getName());
        }
        if (updatedVariable.getDescription() != null) {
            existingVariable.setDescription(updatedVariable.getDescription());
        }
        if (updatedVariable.getType() != null) {
            existingVariable.setType(updatedVariable.getType());
        }
        if (updatedVariable.getDataType() != null) {
            existingVariable.setDataType(updatedVariable.getDataType());
        }
        if (updatedVariable.getScope() != null) {
            existingVariable.setScope(updatedVariable.getScope());
        }
        if (updatedVariable.getDefaultValue() != null) {
            existingVariable.setDefaultValue(updatedVariable.getDefaultValue());
        }
        if (updatedVariable.getCurrentValue() != null) {
            existingVariable.setCurrentValue(updatedVariable.getCurrentValue());
        }
        if (updatedVariable.getIsRequired() != null) {
            existingVariable.setIsRequired(updatedVariable.getIsRequired());
        }
        if (updatedVariable.getIsEncrypted() != null) {
            existingVariable.setIsEncrypted(updatedVariable.getIsEncrypted());
        }
        // 更多字段更新...
    }
    
    private ScenarioVariable createCopyOfVariable(ScenarioVariable original, String newName) {
        ScenarioVariable copy = new ScenarioVariable();
        copy.setScenarioConfig(original.getScenarioConfig());
        copy.setName(newName);
        copy.setDescription(original.getDescription());
        copy.setType(original.getType());
        copy.setDataType(original.getDataType());
        copy.setScope(original.getScope());
        copy.setDefaultValue(original.getDefaultValue());
        copy.setIsRequired(original.getIsRequired());
        copy.setIsEncrypted(original.getIsEncrypted());
        copy.setDataSourceType(original.getDataSourceType());
        copy.setDataSourceConfig(original.getDataSourceConfig());
        copy.setGenerationRule(original.getGenerationRule());
        copy.setUpdateStrategy(original.getUpdateStrategy());
        copy.setValidationRules(original.getValidationRules());
        
        return copy;
    }
    
    private String generateRandomString(ScenarioVariable variable) {
        int length = variable.getStringLength() != null ? variable.getStringLength() : 10;
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            result.append(chars.charAt(index));
        }
        
        String prefix = variable.getPrefix() != null ? variable.getPrefix() : "";
        String suffix = variable.getSuffix() != null ? variable.getSuffix() : "";
        
        return prefix + result.toString() + suffix;
    }
    
    private String generateRandomInteger(ScenarioVariable variable) {
        int min = variable.getMinValue() != null ? Integer.parseInt(variable.getMinValue()) : 0;
        int max = variable.getMaxValue() != null ? Integer.parseInt(variable.getMaxValue()) : 100;
        return String.valueOf(min + (int) (Math.random() * (max - min + 1)));
    }
    
    private String generateRandomDouble(ScenarioVariable variable) {
        double min = variable.getMinValue() != null ? Double.parseDouble(variable.getMinValue()) : 0.0;
        double max = variable.getMaxValue() != null ? Double.parseDouble(variable.getMaxValue()) : 100.0;
        double value = min + (Math.random() * (max - min));
        
        int decimalPlaces = variable.getDecimalPlaces() != null ? variable.getDecimalPlaces() : 2;
        return String.format("%." + decimalPlaces + "f", value);
    }
    
    private String generateRandomEmail() {
        String[] domains = {"example.com", "test.com", "demo.org"};
        String username = generateRandomString(8);
        String domain = domains[(int) (Math.random() * domains.length)];
        return username + "@" + domain;
    }
    
    private String generateRandomPhone() {
        StringBuilder phone = new StringBuilder("1");
        for (int i = 0; i < 10; i++) {
            phone.append((int) (Math.random() * 10));
        }
        return phone.toString();
    }
    
    private String generateRandomString(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyz";
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < length; i++) {
            result.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return result.toString();
    }
}