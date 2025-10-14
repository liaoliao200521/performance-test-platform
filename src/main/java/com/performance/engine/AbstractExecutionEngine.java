package com.performance.engine;

import com.performance.engine.config.ExecutionConfig;
import com.performance.engine.result.ExecutionResult;
import com.performance.model.LoadTestEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 抽象执行引擎基类
 * 提供执行引擎的通用实现和模板方法
 */
public abstract class AbstractExecutionEngine implements ExecutionEngine {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    // 执行状态管理
    private final ConcurrentMap<String, ExecutionStatus> executionStatuses = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, LocalDateTime> executionStartTimes = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, ExecutionConfig> executionConfigs = new ConcurrentHashMap<>();
    
    @Override
    public boolean validateConfig(ExecutionConfig config) {
        logger.debug("Validating execution config for engine: {}", getEngineName());
        
        if (config == null) {
            logger.warn("Execution config is null");
            return false;
        }
        
        // 基础验证
        if (config.getConcurrentUsers() <= 0) {
            logger.warn("Invalid concurrent users: {}", config.getConcurrentUsers());
            return false;
        }
        
        if (config.getDurationMinutes() <= 0) {
            logger.warn("Invalid duration: {}", config.getDurationMinutes());
            return false;
        }
        
        // 调用子类的具体验证
        return doValidateConfig(config);
    }
    
    @Override
    public void prepare(ExecutionConfig config) throws ExecutionException {
        logger.info("Preparing execution environment for engine: {}", getEngineName());
        
        if (!validateConfig(config)) {
            throw new ExecutionException("CONFIG_INVALID", "Invalid execution configuration");
        }
        
        try {
            doPrepare(config);
            logger.info("Execution environment prepared successfully");
        } catch (Exception e) {
            logger.error("Failed to prepare execution environment", e);
            throw new ExecutionException("PREPARE_FAILED", "Failed to prepare execution environment", e);
        }
    }
    
    @Override
    public String startExecution(ExecutionConfig config) throws ExecutionException {
        logger.info("Starting execution with engine: {}", getEngineName());
        
        String executionId = generateExecutionId();
        
        try {
            // 更新状态
            executionStatuses.put(executionId, ExecutionStatus.STARTING);
            executionStartTimes.put(executionId, LocalDateTime.now());
            executionConfigs.put(executionId, config);
            
            // 调用子类实现
            doStartExecution(executionId, config);
            
            // 更新状态为运行中
            executionStatuses.put(executionId, ExecutionStatus.RUNNING);
            
            logger.info("Execution started successfully with ID: {}", executionId);
            return executionId;
            
        } catch (Exception e) {
            logger.error("Failed to start execution", e);
            executionStatuses.put(executionId, ExecutionStatus.FAILED);
            throw new ExecutionException("START_FAILED", "Failed to start execution", executionId, e);
        }
    }
    
    @Override
    public void pauseExecution(String executionId) throws ExecutionException {
        logger.info("Pausing execution: {}", executionId);
        
        ExecutionStatus currentStatus = executionStatuses.get(executionId);
        if (currentStatus != ExecutionStatus.RUNNING) {
            throw new ExecutionException("INVALID_STATUS", 
                    "Cannot pause execution in status: " + currentStatus, executionId);
        }
        
        try {
            executionStatuses.put(executionId, ExecutionStatus.PAUSING);
            doPauseExecution(executionId);
            executionStatuses.put(executionId, ExecutionStatus.PAUSED);
            
            logger.info("Execution paused successfully: {}", executionId);
        } catch (Exception e) {
            logger.error("Failed to pause execution: {}", executionId, e);
            throw new ExecutionException("PAUSE_FAILED", "Failed to pause execution", executionId, e);
        }
    }
    
    @Override
    public void resumeExecution(String executionId) throws ExecutionException {
        logger.info("Resuming execution: {}", executionId);
        
        ExecutionStatus currentStatus = executionStatuses.get(executionId);
        if (currentStatus != ExecutionStatus.PAUSED) {
            throw new ExecutionException("INVALID_STATUS", 
                    "Cannot resume execution in status: " + currentStatus, executionId);
        }
        
        try {
            executionStatuses.put(executionId, ExecutionStatus.RESUMING);
            doResumeExecution(executionId);
            executionStatuses.put(executionId, ExecutionStatus.RUNNING);
            
            logger.info("Execution resumed successfully: {}", executionId);
        } catch (Exception e) {
            logger.error("Failed to resume execution: {}", executionId, e);
            throw new ExecutionException("RESUME_FAILED", "Failed to resume execution", executionId, e);
        }
    }
    
    @Override
    public void stopExecution(String executionId) throws ExecutionException {
        logger.info("Stopping execution: {}", executionId);
        
        ExecutionStatus currentStatus = executionStatuses.get(executionId);
        if (currentStatus == ExecutionStatus.COMPLETED || 
            currentStatus == ExecutionStatus.FAILED ||
            currentStatus == ExecutionStatus.CANCELLED) {
            logger.warn("Execution already finished: {}, status: {}", executionId, currentStatus);
            return;
        }
        
        try {
            executionStatuses.put(executionId, ExecutionStatus.STOPPING);
            doStopExecution(executionId);
            executionStatuses.put(executionId, ExecutionStatus.COMPLETED);
            
            logger.info("Execution stopped successfully: {}", executionId);
        } catch (Exception e) {
            logger.error("Failed to stop execution: {}", executionId, e);
            executionStatuses.put(executionId, ExecutionStatus.FAILED);
            throw new ExecutionException("STOP_FAILED", "Failed to stop execution", executionId, e);
        }
    }
    
    @Override
    public ExecutionStatus getExecutionStatus(String executionId) throws ExecutionException {
        ExecutionStatus status = executionStatuses.get(executionId);
        if (status == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Execution not found: " + executionId, executionId);
        }
        return status;
    }
    
    @Override
    public void cleanup(String executionId) throws ExecutionException {
        logger.info("Cleaning up execution: {}", executionId);
        
        try {
            doCleanup(executionId);
            
            // 清理状态信息
            executionStatuses.remove(executionId);
            executionStartTimes.remove(executionId);
            executionConfigs.remove(executionId);
            
            logger.info("Execution cleanup completed: {}", executionId);
        } catch (Exception e) {
            logger.error("Failed to cleanup execution: {}", executionId, e);
            throw new ExecutionException("CLEANUP_FAILED", "Failed to cleanup execution", executionId, e);
        }
    }
    
    /**
     * 生成执行ID
     */
    protected String generateExecutionId() {
        return getEngineType().name().toLowerCase() + "_" + 
               System.currentTimeMillis() + "_" + 
               Thread.currentThread().getId();
    }
    
    /**
     * 获取执行配置
     */
    protected ExecutionConfig getExecutionConfig(String executionId) {
        return executionConfigs.get(executionId);
    }
    
    /**
     * 获取执行开始时间
     */
    protected LocalDateTime getExecutionStartTime(String executionId) {
        return executionStartTimes.get(executionId);
    }
    
    /**
     * 更新执行状态
     */
    protected void updateExecutionStatus(String executionId, ExecutionStatus status) {
        executionStatuses.put(executionId, status);
    }
    
    // 抽象方法，由子类实现
    
    /**
     * 子类实现具体的配置验证
     */
    protected abstract boolean doValidateConfig(ExecutionConfig config);
    
    /**
     * 子类实现具体的准备逻辑
     */
    protected abstract void doPrepare(ExecutionConfig config) throws Exception;
    
    /**
     * 子类实现具体的启动逻辑
     */
    protected abstract void doStartExecution(String executionId, ExecutionConfig config) throws Exception;
    
    /**
     * 子类实现具体的暂停逻辑
     */
    protected abstract void doPauseExecution(String executionId) throws Exception;
    
    /**
     * 子类实现具体的恢复逻辑
     */
    protected abstract void doResumeExecution(String executionId) throws Exception;
    
    /**
     * 子类实现具体的停止逻辑
     */
    protected abstract void doStopExecution(String executionId) throws Exception;
    
    /**
     * 子类实现具体的清理逻辑
     */
    protected abstract void doCleanup(String executionId) throws Exception;
}