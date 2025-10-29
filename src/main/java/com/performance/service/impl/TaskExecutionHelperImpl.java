package com.performance.service.impl;

import com.performance.service.TaskExecutionHelper;
import com.performance.service.TaskQueueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 任务执行助手实现类
 * 用于避免循环依赖，提供任务执行相关的核心功能
 */
@Component
public class TaskExecutionHelperImpl implements TaskExecutionHelper {
    
    @Autowired
    private TaskQueueService taskQueueService;
    
    @Override
    public void enqueueTask(Long taskId, String executor) {
        taskQueueService.enqueueTask(taskId, executor);
    }
    
    @Override
    public void startConsumer() {
        taskQueueService.startConsumer();
    }
    
    @Override
    public void stopConsumer() {
        taskQueueService.stopConsumer();
    }
}