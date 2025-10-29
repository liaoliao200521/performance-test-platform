package com.performance.service;

/**
 * 任务执行助手接口
 * 用于避免循环依赖，提供任务执行相关的核心功能
 */
public interface TaskExecutionHelper {
    
    /**
     * 将任务放入执行队列
     * 
     * @param taskId 任务ID
     * @param executor 执行人
     */
    void enqueueTask(Long taskId, String executor);
    
    /**
     * 启动任务队列消费者
     */
    void startConsumer();
    
    /**
     * 停止任务队列消费者
     */
    void stopConsumer();
}