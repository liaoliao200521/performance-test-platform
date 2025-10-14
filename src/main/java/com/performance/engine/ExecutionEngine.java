package com.performance.engine;

import com.performance.engine.config.ExecutionConfig;
import com.performance.engine.result.ExecutionResult;
import com.performance.model.LoadTestEngine;

/**
 * 执行引擎接口
 * 定义所有负载测试引擎必须实现的基本操作
 */
public interface ExecutionEngine {
    
    /**
     * 获取引擎类型
     */
    LoadTestEngine getEngineType();
    
    /**
     * 获取引擎名称
     */
    String getEngineName();
    
    /**
     * 获取引擎版本
     */
    String getEngineVersion();
    
    /**
     * 检查引擎是否可用
     */
    boolean isAvailable();
    
    /**
     * 验证执行配置
     */
    boolean validateConfig(ExecutionConfig config);
    
    /**
     * 准备执行环境
     */
    void prepare(ExecutionConfig config) throws ExecutionException;
    
    /**
     * 开始执行测试
     */
    String startExecution(ExecutionConfig config) throws ExecutionException;
    
    /**
     * 暂停执行
     */
    void pauseExecution(String executionId) throws ExecutionException;
    
    /**
     * 恢复执行
     */
    void resumeExecution(String executionId) throws ExecutionException;
    
    /**
     * 停止执行
     */
    void stopExecution(String executionId) throws ExecutionException;
    
    /**
     * 获取执行状态
     */
    ExecutionStatus getExecutionStatus(String executionId) throws ExecutionException;
    
    /**
     * 获取执行进度
     */
    ExecutionProgress getExecutionProgress(String executionId) throws ExecutionException;
    
    /**
     * 获取实时指标
     */
    ExecutionMetrics getRealtimeMetrics(String executionId) throws ExecutionException;
    
    /**
     * 获取执行结果
     */
    ExecutionResult getExecutionResult(String executionId) throws ExecutionException;
    
    /**
     * 清理执行环境
     */
    void cleanup(String executionId) throws ExecutionException;
    
    /**
     * 执行状态枚举
     */
    enum ExecutionStatus {
        PREPARING("准备中"),
        READY("就绪"),
        STARTING("启动中"),
        RUNNING("执行中"),
        PAUSING("暂停中"),
        PAUSED("已暂停"),
        RESUMING("恢复中"),
        STOPPING("停止中"),
        COMPLETED("已完成"),
        FAILED("执行失败"),
        TIMEOUT("执行超时"),
        CANCELLED("已取消");
        
        private final String description;
        
        ExecutionStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 执行进度信息
     */
    class ExecutionProgress {
        private double progressPercentage;
        private long elapsedTimeSeconds;
        private long remainingTimeSeconds;
        private String currentPhase;
        private long completedVirtualUsers;
        private long totalVirtualUsers;
        
        // 构造函数
        public ExecutionProgress() {}
        
        public ExecutionProgress(double progressPercentage, long elapsedTimeSeconds, 
                               long remainingTimeSeconds, String currentPhase) {
            this.progressPercentage = progressPercentage;
            this.elapsedTimeSeconds = elapsedTimeSeconds;
            this.remainingTimeSeconds = remainingTimeSeconds;
            this.currentPhase = currentPhase;
        }
        
        // Getters and Setters
        public double getProgressPercentage() {
            return progressPercentage;
        }
        
        public void setProgressPercentage(double progressPercentage) {
            this.progressPercentage = progressPercentage;
        }
        
        public long getElapsedTimeSeconds() {
            return elapsedTimeSeconds;
        }
        
        public void setElapsedTimeSeconds(long elapsedTimeSeconds) {
            this.elapsedTimeSeconds = elapsedTimeSeconds;
        }
        
        public long getRemainingTimeSeconds() {
            return remainingTimeSeconds;
        }
        
        public void setRemainingTimeSeconds(long remainingTimeSeconds) {
            this.remainingTimeSeconds = remainingTimeSeconds;
        }
        
        public String getCurrentPhase() {
            return currentPhase;
        }
        
        public void setCurrentPhase(String currentPhase) {
            this.currentPhase = currentPhase;
        }
        
        public long getCompletedVirtualUsers() {
            return completedVirtualUsers;
        }
        
        public void setCompletedVirtualUsers(long completedVirtualUsers) {
            this.completedVirtualUsers = completedVirtualUsers;
        }
        
        public long getTotalVirtualUsers() {
            return totalVirtualUsers;
        }
        
        public void setTotalVirtualUsers(long totalVirtualUsers) {
            this.totalVirtualUsers = totalVirtualUsers;
        }
    }
    
    /**
     * 执行指标信息
     */
    class ExecutionMetrics {
        private double currentThroughput;
        private double averageResponseTime;
        private double maxResponseTime;
        private double minResponseTime;
        private double errorRate;
        private long totalRequests;
        private long successfulRequests;
        private long failedRequests;
        private int activeVirtualUsers;
        
        // 构造函数
        public ExecutionMetrics() {}
        
        // Getters and Setters
        public double getCurrentThroughput() {
            return currentThroughput;
        }
        
        public void setCurrentThroughput(double currentThroughput) {
            this.currentThroughput = currentThroughput;
        }
        
        public double getAverageResponseTime() {
            return averageResponseTime;
        }
        
        public void setAverageResponseTime(double averageResponseTime) {
            this.averageResponseTime = averageResponseTime;
        }
        
        public double getMaxResponseTime() {
            return maxResponseTime;
        }
        
        public void setMaxResponseTime(double maxResponseTime) {
            this.maxResponseTime = maxResponseTime;
        }
        
        public double getMinResponseTime() {
            return minResponseTime;
        }
        
        public void setMinResponseTime(double minResponseTime) {
            this.minResponseTime = minResponseTime;
        }
        
        public double getErrorRate() {
            return errorRate;
        }
        
        public void setErrorRate(double errorRate) {
            this.errorRate = errorRate;
        }
        
        public long getTotalRequests() {
            return totalRequests;
        }
        
        public void setTotalRequests(long totalRequests) {
            this.totalRequests = totalRequests;
        }
        
        public long getSuccessfulRequests() {
            return successfulRequests;
        }
        
        public void setSuccessfulRequests(long successfulRequests) {
            this.successfulRequests = successfulRequests;
        }
        
        public long getFailedRequests() {
            return failedRequests;
        }
        
        public void setFailedRequests(long failedRequests) {
            this.failedRequests = failedRequests;
        }
        
        public int getActiveVirtualUsers() {
            return activeVirtualUsers;
        }
        
        public void setActiveVirtualUsers(int activeVirtualUsers) {
            this.activeVirtualUsers = activeVirtualUsers;
        }
    }
}