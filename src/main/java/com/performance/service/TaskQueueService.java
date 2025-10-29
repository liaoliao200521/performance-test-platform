package com.performance.service;

import com.performance.model.LoadTestTask;
import com.performance.engine.manager.ExecutionEngineManager;
import com.performance.engine.ExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 任务队列服务
 * 提供基于队列的异步任务处理机制
 */
@Service
public class TaskQueueService {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskQueueService.class);
    
    @Autowired
    private ApplicationContext applicationContext;
    
    // 通过ApplicationContext获取，避免循环依赖
    // @Autowired
    // private LoadTestTaskService taskService;
    
    // 任务队列
    private final BlockingQueue<TaskQueueItem> taskQueue = new LinkedBlockingQueue<>();
    
    // 服务运行状态
    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    
    // 消费者线程
    private Thread consumerThread;
    
    /**
     * 获取任务服务实例
     * 通过ApplicationContext获取，避免循环依赖
     */
    private LoadTestTaskService getTaskService() {
        return applicationContext.getBean(LoadTestTaskService.class);
    }
    
    /**
     * 任务队列项
     */
    public static class TaskQueueItem {
        private final Long taskId;
        private final String executor;
        
        public TaskQueueItem(Long taskId, String executor) {
            this.taskId = taskId;
            this.executor = executor;
        }
        
        public Long getTaskId() {
            return taskId;
        }
        
        public String getExecutor() {
            return executor;
        }
    }
    
    /**
     * 将任务放入队列
     */
    public void enqueueTask(Long taskId, String executor) {
        TaskQueueItem item = new TaskQueueItem(taskId, executor);
        try {
            taskQueue.put(item);
            logger.info("Task enqueued: taskId={}, executor={}", taskId, executor);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Failed to enqueue task: taskId={}", taskId, e);
        }
    }
    
    /**
     * 启动队列消费者
     */
    public void startConsumer() {
        if (isRunning.compareAndSet(false, true)) {
            consumerThread = new Thread(this::consumeTasks, "TaskQueueConsumer");
            consumerThread.setDaemon(true);
            consumerThread.start();
            logger.info("Task queue consumer started");
        }
    }
    
    /**
     * 停止队列消费者
     */
    public void stopConsumer() {
        if (isRunning.compareAndSet(true, false)) {
            if (consumerThread != null) {
                consumerThread.interrupt();
                try {
                    consumerThread.join(5000); // 等待最多5秒
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            logger.info("Task queue consumer stopped");
        }
    }
    
    /**
     * 消费任务队列中的任务
     */
    private void consumeTasks() {
        while (isRunning.get() && !Thread.currentThread().isInterrupted()) {
            try {
                TaskQueueItem item = taskQueue.take(); // 阻塞等待任务
                processTask(item);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.info("Task queue consumer interrupted");
                break;
            } catch (Exception e) {
                logger.error("Error consuming task from queue", e);
            }
        }
    }
    
    /**
     * 处理单个任务
     */
    @Async
    public void processTask(TaskQueueItem item) {
        Long taskId = item.getTaskId();
        String executor = item.getExecutor();
        
        logger.info("Processing task from queue: taskId={}, executor={}", taskId, executor);
        
        try {
            // 通过ApplicationContext获取ExecutionEngineManager，避免循环依赖
            ExecutionEngineManager executionEngineManager = applicationContext.getBean(ExecutionEngineManager.class);
            
            // 调用执行引擎管理器启动任务执行
            String executionId = executionEngineManager.startTaskExecution(taskId, executor);
            logger.info("Task execution started successfully: taskId={}, executionId={}", taskId, executionId);
        } catch (ExecutionException e) {
            logger.error("Failed to start task execution: taskId={}", taskId, e);
            // 更新任务状态为失败
            try {
                getTaskService().failTask(taskId, "任务执行启动失败: " + e.getMessage());
            } catch (Exception updateError) {
                logger.error("Failed to update task status to failed: taskId={}", taskId, updateError);
            }
        } catch (Exception e) {
            logger.error("Unexpected error processing task: taskId={}", taskId, e);
            // 更新任务状态为失败
            try {
                getTaskService().failTask(taskId, "处理任务时发生未知错误: " + e.getMessage());
            } catch (Exception updateError) {
                logger.error("Failed to update task status to failed: taskId={}", taskId, updateError);
            }
        }
    }
    
    /**
     * 获取队列大小
     */
    public int getQueueSize() {
        return taskQueue.size();
    }
    
    /**
     * 检查队列是否为空
     */
    public boolean isQueueEmpty() {
        return taskQueue.isEmpty();
    }
}