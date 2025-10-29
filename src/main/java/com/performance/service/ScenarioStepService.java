package com.performance.service;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.performance.model.ScenarioStep;
import com.performance.model.ScenarioConfig;
import com.performance.repository.ScenarioStepRepository;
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

/**
 * 场景步骤服务类
 * 提供场景步骤的业务逻辑处理
 */
@Service
@Transactional
public class ScenarioStepService {
    
    private static final Logger logger = LoggerFactory.getLogger(ScenarioStepService.class);
    
    @Autowired
    private ScenarioStepRepository scenarioStepRepository;
    
    @Autowired
    private ScenarioConfigRepository scenarioConfigRepository;
    
    /**
     * 创建场景步骤
     */
    public ScenarioStep createScenarioStep(ScenarioStep step) {
        logger.info("Creating scenario step: {}", step.getName());
        
        // 如果提供了场景配置ID，则验证场景配置存在
        if (step.getScenarioConfig() != null && step.getScenarioConfig().getId() != null && step.getScenarioConfig().getId() > 0) {
            Long scenarioConfigId = step.getScenarioConfig().getId();
            
            // 检查场景配置是否存在
            Optional<ScenarioConfig> configOpt = scenarioConfigRepository.findById(scenarioConfigId);
            if (!configOpt.isPresent()) {
                throw new IllegalArgumentException("场景配置不存在，ID: " + scenarioConfigId);
            }
            step.setScenarioConfig(configOpt.get());
        } else {
            // 如果没有提供有效的场景配置ID，设置为null
            step.setScenarioConfig(null);
        }
        
        // 设置步骤顺序
        if (step.getStepOrder() == null) {
            // 如果有场景配置ID，基于该配置的步骤数设置顺序
            if (step.getScenarioConfig() != null && step.getScenarioConfig().getId() != null) {
                Integer maxOrder = scenarioStepRepository.findMaxStepOrderByScenarioConfigId(step.getScenarioConfig().getId());
                step.setStepOrder(maxOrder == null ? 1 : maxOrder + 1);
            } else {
                // 如果没有场景配置ID，设置默认顺序为1
                step.setStepOrder(1);
            }
        }
        
        // 如果有场景配置ID，验证步骤顺序和名称唯一性
        if (step.getScenarioConfig() != null && step.getScenarioConfig().getId() != null) {
            Long scenarioConfigId = step.getScenarioConfig().getId();
            
            if (scenarioStepRepository.existsByScenarioConfigIdAndStepOrder(
                    scenarioConfigId, step.getStepOrder())) {
                throw new IllegalArgumentException("步骤顺序已存在: " + step.getStepOrder());
            }
            
            if (scenarioStepRepository.existsByScenarioConfigIdAndName(
                    scenarioConfigId, step.getName())) {
                throw new IllegalArgumentException("步骤名称已存在: " + step.getName());
            }
        }
        
        // 设置默认值并验证
        setDefaultValues(step);
        validateScenarioStep(step);
        
        ScenarioStep savedStep = scenarioStepRepository.save(step);
        logger.info("Successfully created scenario step with ID: {}", savedStep.getId());
        
        return savedStep;
    }
    
    /**
     * 根据ID获取场景步骤
     */
    @Transactional(readOnly = true)
    public Optional<ScenarioStep> getScenarioStepById(Long id) {
        logger.debug("Fetching scenario step by ID: {}", id);
        return scenarioStepRepository.findById(id);
    }
    
    /**
     * 根据场景配置ID获取所有步骤
     */
    @Transactional(readOnly = true)
    public List<ScenarioStep> getStepsByScenarioConfigId(Long scenarioConfigId) {
        logger.debug("Fetching steps by scenario config ID: {}", scenarioConfigId);
        return scenarioStepRepository.findByScenarioConfigIdOrderByStepOrder(scenarioConfigId);
    }
    
    /**
     * 根据场景配置ID分页获取步骤
     */
    @Transactional(readOnly = true)
    public Page<ScenarioStep> getStepsByScenarioConfigId(Long scenarioConfigId, Pageable pageable) {
        logger.debug("Fetching steps by scenario config ID with pagination: {}", scenarioConfigId);
        return scenarioStepRepository.findByScenarioConfigId(scenarioConfigId, pageable);
    }
    
    /**
     * 根据场景配置ID和状态获取激活步骤
     */
    @Transactional(readOnly = true)
    public List<ScenarioStep> getActiveStepsByScenarioConfigId(Long scenarioConfigId) {
        logger.debug("Fetching active steps by scenario config ID: {}", scenarioConfigId);
        return scenarioStepRepository.findByScenarioConfigIdAndStatusOrderByStepOrder(
                scenarioConfigId, ScenarioStep.StepStatus.ACTIVE);
    }
    
    /**
     * 多条件查询步骤
     */
    @Transactional(readOnly = true)
    public List<ScenarioStep> searchSteps(Long scenarioConfigId, ScenarioStep.StepType type, 
                                        ScenarioStep.StepStatus status, String httpMethod) {
        logger.debug("Searching steps with multiple conditions");
        return scenarioStepRepository.findByMultipleConditions(scenarioConfigId, type, status, httpMethod);
    }
    
    /**
     * 更新场景步骤
     */
    public ScenarioStep updateScenarioStep(Long id, ScenarioStep updatedStep) {
        logger.info("Updating scenario step with ID: {}", id);
        
        Optional<ScenarioStep> existingStepOpt = scenarioStepRepository.findById(id);
        if (!existingStepOpt.isPresent()) {
            throw new IllegalArgumentException("场景步骤不存在，ID: " + id);
        }
        
        ScenarioStep existingStep = existingStepOpt.get();
        updateStepFields(existingStep, updatedStep);
        validateScenarioStep(existingStep);
        
        ScenarioStep savedStep = scenarioStepRepository.save(existingStep);
        logger.info("Successfully updated scenario step with ID: {}", savedStep.getId());
        
        return savedStep;
    }
    
    /**
     * 更新步骤状态
     */
    public ScenarioStep updateStepStatus(Long id, ScenarioStep.StepStatus status) {
        logger.info("Updating scenario step status to {} for ID: {}", status, id);
        
        Optional<ScenarioStep> stepOpt = scenarioStepRepository.findById(id);
        if (!stepOpt.isPresent()) {
            throw new IllegalArgumentException("场景步骤不存在，ID: " + id);
        }
        
        ScenarioStep step = stepOpt.get();
        step.setStatus(status);
        
        ScenarioStep savedStep = scenarioStepRepository.save(step);
        logger.info("Successfully updated scenario step status to {} for ID: {}", status, id);
        
        return savedStep;
    }
    
    /**
     * 调整步骤顺序
     */
    public void reorderSteps(Long scenarioConfigId, Long stepId, Integer newOrder) {
        logger.info("Reordering step {} to position {} in scenario config {}", stepId, newOrder, scenarioConfigId);
        
        Optional<ScenarioStep> stepOpt = scenarioStepRepository.findById(stepId);
        if (!stepOpt.isPresent()) {
            throw new IllegalArgumentException("场景步骤不存在，ID: " + stepId);
        }
        
        ScenarioStep step = stepOpt.get();
        Integer oldOrder = step.getStepOrder();
        
        if (oldOrder.equals(newOrder)) {
            return; // 位置没有变化
        }
        
        // 获取所有步骤并调整顺序
        List<ScenarioStep> allSteps = scenarioStepRepository.findByScenarioConfigIdOrderByStepOrder(scenarioConfigId);
        
        if (newOrder > oldOrder) {
            // 向后移动
            for (ScenarioStep s : allSteps) {
                if (s.getStepOrder() > oldOrder && s.getStepOrder() <= newOrder) {
                    s.setStepOrder(s.getStepOrder() - 1);
                    scenarioStepRepository.save(s);
                }
            }
        } else {
            // 向前移动
            for (ScenarioStep s : allSteps) {
                if (s.getStepOrder() >= newOrder && s.getStepOrder() < oldOrder) {
                    s.setStepOrder(s.getStepOrder() + 1);
                    scenarioStepRepository.save(s);
                }
            }
        }
        
        // 设置新位置
        step.setStepOrder(newOrder);
        scenarioStepRepository.save(step);
        
        logger.info("Successfully reordered step {} from position {} to {}", stepId, oldOrder, newOrder);
    }
    
    /**
     * 移动步骤位置（向上）
     */
    public void moveStepUp(Long stepId) {
        logger.info("Moving step up: {}", stepId);
        
        Optional<ScenarioStep> stepOpt = scenarioStepRepository.findById(stepId);
        if (!stepOpt.isPresent()) {
            throw new IllegalArgumentException("场景步骤不存在，ID: " + stepId);
        }
        
        ScenarioStep step = stepOpt.get();
        Integer currentOrder = step.getStepOrder();
        
        if (currentOrder <= 1) {
            throw new IllegalStateException("步骤已在最前面，无法上移");
        }
        
        reorderSteps(step.getScenarioConfig().getId(), stepId, currentOrder - 1);
    }
    
    /**
     * 移动步骤位置（向下）
     */
    public void moveStepDown(Long stepId) {
        logger.info("Moving step down: {}", stepId);
        
        Optional<ScenarioStep> stepOpt = scenarioStepRepository.findById(stepId);
        if (!stepOpt.isPresent()) {
            throw new IllegalArgumentException("场景步骤不存在，ID: " + stepId);
        }
        
        ScenarioStep step = stepOpt.get();
        Integer currentOrder = step.getStepOrder();
        Integer maxOrder = scenarioStepRepository.findMaxStepOrderByScenarioConfigId(step.getScenarioConfig().getId());
        
        if (currentOrder >= maxOrder) {
            throw new IllegalStateException("步骤已在最后面，无法下移");
        }
        
        reorderSteps(step.getScenarioConfig().getId(), stepId, currentOrder + 1);
    }
    
    /**
     * 复制步骤
     */
    public ScenarioStep copyStep(Long stepId, String newName) {
        logger.info("Copying scenario step with ID: {}", stepId);
        
        Optional<ScenarioStep> originalStepOpt = scenarioStepRepository.findById(stepId);
        if (!originalStepOpt.isPresent()) {
            throw new IllegalArgumentException("原始步骤不存在，ID: " + stepId);
        }
        
        ScenarioStep originalStep = originalStepOpt.get();
        ScenarioStep copiedStep = createCopyOfStep(originalStep, newName);
        
        ScenarioStep savedStep = scenarioStepRepository.save(copiedStep);
        logger.info("Successfully copied scenario step, new ID: {}", savedStep.getId());
        
        return savedStep;
    }
    
    /**
     * 删除场景步骤
     */
    public void deleteScenarioStep(Long id) {
        logger.info("Deleting scenario step with ID: {}", id);
        
        Optional<ScenarioStep> stepOpt = scenarioStepRepository.findById(id);
        if (!stepOpt.isPresent()) {
            throw new IllegalArgumentException("场景步骤不存在，ID: " + id);
        }
        
        ScenarioStep step = stepOpt.get();
        Long scenarioConfigId = step.getScenarioConfig().getId();
        Integer deletedOrder = step.getStepOrder();
        
        // 删除步骤
        scenarioStepRepository.deleteById(id);
        
        // 调整后续步骤的顺序
        List<ScenarioStep> followingSteps = scenarioStepRepository
                .findByScenarioConfigIdAndStepOrderGreaterThanOrderByStepOrder(scenarioConfigId, deletedOrder);
        
        for (ScenarioStep followingStep : followingSteps) {
            followingStep.setStepOrder(followingStep.getStepOrder() - 1);
            scenarioStepRepository.save(followingStep);
        }
        
        logger.info("Successfully deleted scenario step with ID: {}", id);
    }
    
    /**
     * 批量删除步骤
     */
    public void deleteStepsByScenarioConfigId(Long scenarioConfigId) {
        logger.info("Batch deleting steps by scenario config ID: {}", scenarioConfigId);
        scenarioStepRepository.deleteByScenarioConfigId(scenarioConfigId);
        logger.info("Successfully batch deleted steps for scenario config: {}", scenarioConfigId);
    }
    
    /**
     * 获取步骤统计信息
     */
    @Transactional(readOnly = true)
    public List<Object[]> getStepTypeStatistics(Long scenarioConfigId) {
        logger.debug("Getting step type statistics for scenario config: {}", scenarioConfigId);
        return scenarioStepRepository.getStepTypeStatistics(scenarioConfigId);
    }
    
    /**
     * 统计步骤数量
     */
    @Transactional(readOnly = true)
    public long countStepsByScenarioConfigId(Long scenarioConfigId) {
        return scenarioStepRepository.countByScenarioConfigId(scenarioConfigId);
    }
    
    /**
     * 统计激活步骤数量
     */
    @Transactional(readOnly = true)
    public long countActiveStepsByScenarioConfigId(Long scenarioConfigId) {
        return scenarioStepRepository.countByScenarioConfigIdAndStatus(scenarioConfigId, ScenarioStep.StepStatus.ACTIVE);
    }
    
    // 私有辅助方法
    
    private void setDefaultValues(ScenarioStep step) {
        if (step.getStatus() == null) {
            step.setStatus(ScenarioStep.StepStatus.ACTIVE);
        }
        if (step.getHttpMethod() == null && step.getType() == ScenarioStep.StepType.HTTP_REQUEST) {
            step.setHttpMethod("GET");
        }
        if (step.getExpectedStatusCode() == null && step.getType() == ScenarioStep.StepType.HTTP_REQUEST) {
            step.setExpectedStatusCode(200);
        }
        if (step.getTimeoutSeconds() == null) {
            step.setTimeoutSeconds(30);
        }
        if (step.getThinkTimeSeconds() == null) {
            step.setThinkTimeSeconds(0);
        }
        if (step.getRetryCount() == null) {
            step.setRetryCount(0);
        }
        if (step.getSkipOnFailure() == null) {
            step.setSkipOnFailure(false);
        }
        if (step.getStopOnFailure() == null) {
            step.setStopOnFailure(false);
        }
        if (step.getWeight() == null) {
            step.setWeight(1);
        }
        if (step.getExecutionPercentage() == null) {
            step.setExecutionPercentage(100.0);
        }
        if (step.getEnableMonitoring() == null) {
            step.setEnableMonitoring(true);
        }
    }
    
    private void validateScenarioStep(ScenarioStep step) {
        if (step.getName() == null || step.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("步骤名称不能为空");
        }
        if (step.getType() == null) {
            throw new IllegalArgumentException("步骤类型不能为空");
        }
        if (step.getStepOrder() == null || step.getStepOrder() <= 0) {
            throw new IllegalArgumentException("步骤顺序必须大于0");
        }
        // HTTP请求类型的特殊验证（只有在场景配置存在时才验证URL）
        if ((step.getType() == ScenarioStep.StepType.HTTP_REQUEST || 
            step.getType() == ScenarioStep.StepType.API_CALL) &&
            step.getScenarioConfig() != null) {
            if (step.getRequestUrl() == null || step.getRequestUrl().trim().isEmpty()) {
                throw new IllegalArgumentException("HTTP请求步骤必须设置请求URL");
            }
        }
    }
    
    private void updateStepFields(ScenarioStep existingStep, ScenarioStep updatedStep) {
        if (updatedStep.getName() != null) {
            existingStep.setName(updatedStep.getName());
        }
        if (updatedStep.getDescription() != null) {
            existingStep.setDescription(updatedStep.getDescription());
        }
        if (updatedStep.getType() != null) {
            existingStep.setType(updatedStep.getType());
        }
        if (updatedStep.getRequestUrl() != null) {
            existingStep.setRequestUrl(updatedStep.getRequestUrl());
        }
        if (updatedStep.getHttpMethod() != null) {
            existingStep.setHttpMethod(updatedStep.getHttpMethod());
        }
        if (updatedStep.getRequestHeaders() != null) {
            existingStep.setRequestHeaders(updatedStep.getRequestHeaders());
        }
        if (updatedStep.getRequestBody() != null) {
            existingStep.setRequestBody(updatedStep.getRequestBody());
        }
        // 更多字段更新...
    }
    
    private ScenarioStep createCopyOfStep(ScenarioStep original, String newName) {
        ScenarioStep copy = new ScenarioStep();
        copy.setScenarioConfig(original.getScenarioConfig());
        copy.setName(newName);
        copy.setDescription(original.getDescription());
        copy.setType(original.getType());
        copy.setStatus(ScenarioStep.StepStatus.ACTIVE);
        
        // 设置新的步骤顺序
        Integer maxOrder = scenarioStepRepository.findMaxStepOrderByScenarioConfigId(original.getScenarioConfig().getId());
        copy.setStepOrder(maxOrder == null ? 1 : maxOrder + 1);
        
        // 复制主要配置
        copy.setRequestUrl(original.getRequestUrl());
        copy.setHttpMethod(original.getHttpMethod());
        copy.setRequestHeaders(original.getRequestHeaders());
        copy.setRequestBody(original.getRequestBody());
        copy.setExpectedStatusCode(original.getExpectedStatusCode());
        copy.setTimeoutSeconds(original.getTimeoutSeconds());
        copy.setWeight(original.getWeight());
        copy.setExecutionPercentage(original.getExecutionPercentage());
        
        return copy;
    }
}