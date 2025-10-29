package com.performance.service.impl;

import com.performance.model.LoadTestTask;
import com.performance.model.LoadTestTask.TaskStatus;
import com.performance.model.LoadTestTask.TaskType;
import com.performance.model.TaskExecution;
import com.performance.model.LoadTestEngine;
import com.performance.repository.LoadTestTaskRepository;
import com.performance.repository.TaskExecutionRepository;
import com.performance.repository.ProjectRepository;
import com.performance.repository.ScenarioConfigRepository;
import com.performance.service.LoadTestTaskService;
import com.performance.service.TaskExecutionHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 压测任务管理Service实现类
 */
@Service
@Transactional
public class LoadTestTaskServiceImpl implements LoadTestTaskService {
    
    private static final Logger logger = LoggerFactory.getLogger(LoadTestTaskServiceImpl.class);
    
    @Autowired
    private LoadTestTaskRepository taskRepository;
    
    @Autowired
    private TaskExecutionRepository executionRepository;
    
    // 添加缺失的字段
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private ScenarioConfigRepository scenarioConfigRepository;
    
    // 使用TaskExecutionHelper替代直接依赖TaskQueueService
    @Autowired
    private TaskExecutionHelper taskExecutionHelper;

    @Override
    public LoadTestTask createTask(LoadTestTask task) {
        logger.info("Creating load test task: {}", task.getName());
        
        // 设置默认执行人（如果未提供）
        if (task.getExecutor() == null || task.getExecutor().trim().isEmpty()) {
            task.setExecutor("系统用户");
        }
        
        // 验证必填字段
        validateTask(task);
        
        // 为立即执行模式设置默认开始时间（在验证之后）
        if ("immediate".equals(task.getStartTimeType()) && task.getPlannedStartTime() == null) {
            task.setPlannedStartTime(LocalDateTime.now());
        }
        
        // 生成任务编号（如果未提供）
        if (task.getTaskCode() == null || task.getTaskCode().isEmpty()) {
            Long requirementId = task.getRequirement() != null ? task.getRequirement().getId() : null;
            task.setTaskCode(generateTaskCode(requirementId));
        }
        
        // 验证任务编号唯一性
        if (!isTaskCodeUnique(task.getTaskCode())) {
            throw new IllegalArgumentException("任务编号已存在: " + task.getTaskCode());
        }
        
        // 设置默认状态和进度
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.PENDING);
        }
        if (task.getProgressPercentage() == null) {
            task.setProgressPercentage(0.0);
        }
        
        // 如果提供了projectId但没有设置project对象，则根据projectId查找并设置project对象
        if (task.getProjectId() != null && task.getProject() == null) {
            projectRepository.findById(task.getProjectId()).ifPresent(task::setProject);
        }
        
        // 如果提供了scenarioConfigId但没有设置scenarioConfig对象，则根据scenarioConfigId查找并设置scenarioConfig对象
        if (task.getScenarioConfigId() != null && task.getScenarioConfig() == null) {
            scenarioConfigRepository.findById(task.getScenarioConfigId()).ifPresent(task::setScenarioConfig);
        }
        
        // 保存任务
        LoadTestTask savedTask = taskRepository.save(task);
        logger.info("Created load test task with ID: {}", savedTask.getId());
        
        return savedTask;
    }
    
    @Override
    public LoadTestTask updateTask(Long id, LoadTestTask task) {
        logger.info("Updating load test task with ID: {}", id);
        
        Optional<LoadTestTask> existingOpt = taskRepository.findById(id);
        if (!existingOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask existing = existingOpt.get();
        
        // 更新可修改字段
        updateTaskFields(existing, task);
        
        // 保存更新
        LoadTestTask updatedTask = taskRepository.save(existing);
        logger.info("Updated load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public void deleteTask(Long id) {
        logger.info("Deleting load test task with ID: {}", id);
        
        if (!taskRepository.existsById(id)) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        taskRepository.deleteById(id);
        logger.info("Deleted load test task with ID: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<LoadTestTask> findById(Long id) {
        return taskRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<LoadTestTask> findByTaskCode(String taskCode) {
        return taskRepository.findByTaskCode(taskCode);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findAll() {
        return taskRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LoadTestTask> findAll(Pageable pageable) {
        return taskRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByRequirementId(Long requirementId) {
        return taskRepository.findByRequirementIdOrderByCreatedAtDesc(requirementId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByProjectId(Long projectId) {
        return taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByStatus(TaskStatus status) {
        return taskRepository.findByStatusOrderByPriorityDescCreatedAtDesc(status);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByExecutor(String executor) {
        return taskRepository.findByExecutorOrderByCreatedAtDesc(executor);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByAssignee(String assignee) {
        return taskRepository.findByAssigneeOrderByCreatedAtDesc(assignee);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByType(TaskType type) {
        return taskRepository.findByTypeOrderByPriorityDescCreatedAtDesc(type);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByLoadTestEngine(LoadTestEngine loadTestEngine) {
        return taskRepository.findByLoadTestEngineOrderByCreatedAtDesc(loadTestEngine);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByPriority(Integer priority) {
        return taskRepository.findByPriorityOrderByCreatedAtDesc(priority);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LoadTestTask> findByConditions(Long requirementId, Long projectId, TaskStatus status, TaskType type,
                                              String executor, String assignee, Integer priority,
                                              LoadTestEngine loadTestEngine, Pageable pageable) {
        return taskRepository.findByConditions(requirementId, projectId, status, type, executor, assignee, priority, loadTestEngine, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LoadTestTask> searchByKeyword(String keyword, Pageable pageable) {
        return taskRepository.searchByKeyword(keyword, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return taskRepository.findByTimeRange(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findRunningTasks() {
        List<TaskStatus> runningStatuses = Arrays.asList(TaskStatus.RUNNING, TaskStatus.READY);
        return taskRepository.findByStatusInOrderByActualStartTimeDesc(runningStatuses);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findOverdueTasks() {
        LocalDateTime currentTime = LocalDateTime.now();
        return taskRepository.findOverdueTasks(currentTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findUpcomingTasks(int hours) {
        LocalDateTime currentTime = LocalDateTime.now();
        LocalDateTime futureTime = currentTime.plusHours(hours);
        return taskRepository.findUpcomingTasks(currentTime, futureTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findLongRunningTasks(int hours) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(hours);
        return taskRepository.findLongRunningTasks(cutoffTime);
    }
    
    @Override
    public LoadTestTask prepareTask(Long id) {
        logger.info("Preparing load test task with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        
        // 验证任务状态
        if (task.getStatus() != TaskStatus.PENDING) {
            throw new IllegalStateException("只有待执行状态的任务才能准备执行");
        }
        
        // 更新状态为就绪
        task.setStatus(TaskStatus.READY);
        task.setActualStartTime(LocalDateTime.now());
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Prepared load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask startTask(Long id, String executor) {
        logger.info("Enqueuing load test task with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        
        // 验证任务状态
        if (task.getStatus() != TaskStatus.READY && task.getStatus() != TaskStatus.PAUSED) {
            // 如果任务是PENDING状态，将其设置为READY状态
            if (task.getStatus() == TaskStatus.PENDING) {
                task.setStatus(TaskStatus.READY);
                task = taskRepository.save(task);
                logger.info("Task with ID: {} status changed from PENDING to READY", id);
            } else {
                throw new IllegalStateException("只有就绪或已暂停状态的任务才能开始执行");
            }
        }
        
        // 使用TaskExecutionHelper将任务放入队列
        taskExecutionHelper.enqueueTask(id, executor);
        logger.info("Task enqueued for execution: taskId={}, executor={}", id, executor);
        
        // 不再在这里更新状态为RUNNING，而是让ExecutionEngineManager在实际开始执行时更新状态
        // task.setStatus(TaskStatus.RUNNING);
        task.setExecutor(executor);
        // if (task.getActualStartTime() == null) {
        //     task.setActualStartTime(LocalDateTime.now());
        // }
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Started load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask pauseTask(Long id) {
        logger.info("Pausing load test task with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        
        // 验证任务状态
        if (task.getStatus() != TaskStatus.RUNNING) {
            throw new IllegalStateException("只有执行中状态的任务才能暂停");
        }
        
        // 更新状态为已暂停
        task.setStatus(TaskStatus.PAUSED);
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Paused load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask resumeTask(Long id) {
        logger.info("Resuming load test task with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        
        // 验证任务状态
        if (task.getStatus() != TaskStatus.PAUSED) {
            throw new IllegalStateException("只有已暂停状态的任务才能恢复执行");
        }
        
        // 更新状态为执行中
        task.setStatus(TaskStatus.RUNNING);
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Resumed load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask stopTask(Long id, String reason) {
        logger.info("Stopping load test task with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        
        // 验证任务状态
        if (task.getStatus() != TaskStatus.RUNNING && task.getStatus() != TaskStatus.READY) {
            throw new IllegalStateException("只有执行中或就绪状态的任务才能停止");
        }
        
        // 更新状态为已取消
        task.setStatus(TaskStatus.CANCELLED);
        task.setActualEndTime(LocalDateTime.now());
        task.setErrorMessages(reason);
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Stopped load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask completeTask(Long id, Map<String, Object> result) {
        logger.info("Completing load test task with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        
        // 验证任务状态
        if (task.getStatus() != TaskStatus.RUNNING) {
            throw new IllegalStateException("只有执行中状态的任务才能完成");
        }
        
        // 更新状态为已完成
        task.setStatus(TaskStatus.COMPLETED);
        task.setActualEndTime(LocalDateTime.now());
        task.setProgressPercentage(100.0);
        
        // 更新执行结果
        if (result != null) {
            updateTaskResultFromMap(task, result);
        }
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Completed load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask failTask(Long id, String errorMessage) {
        logger.info("Marking load test task as failed with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        
        // 更新状态为执行失败
        task.setStatus(TaskStatus.FAILED);
        task.setActualEndTime(LocalDateTime.now());
        task.setErrorMessages(errorMessage);
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Marked load test task as failed with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask cancelTask(Long id, String reason) {
        logger.info("Cancelling load test task with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        
        // 更新状态为已取消
        task.setStatus(TaskStatus.CANCELLED);
        task.setActualEndTime(LocalDateTime.now());
        task.setErrorMessages(reason);
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Cancelled load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask assignTask(Long id, String assignee) {
        logger.info("Assigning load test task with ID: {} to {}", id, assignee);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        task.setAssignee(assignee);
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Assigned load test task with ID: {} to {}", updatedTask.getId(), assignee);
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask updateProgress(Long id, Double progressPercentage) {
        logger.info("Updating progress for load test task with ID: {} to {}", id, progressPercentage);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        task.setProgressPercentage(progressPercentage);
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Updated progress for load test task with ID: {} to {}", updatedTask.getId(), progressPercentage);
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask updateTaskResult(Long id, Map<String, Object> executionResult) {
        logger.info("Updating result for load test task with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        updateTaskResultFromMap(task, executionResult);
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Updated result for load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public String generateTaskCode(Long requirementId) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String requirementPart = requirementId != null ? String.valueOf(requirementId) : "0";
        String randomPart = String.format("%03d", new Random().nextInt(1000));
        return "TASK_" + dateStr + "_" + requirementPart + "_" + randomPart;
    }
    
    @Override
    public boolean isTaskCodeUnique(String taskCode) {
        return !taskRepository.existsByTaskCode(taskCode);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTaskStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 各状态任务数量统计
        statistics.put("statusStats", getStatusStatistics());
        
        // 各类型任务数量统计
        statistics.put("typeStats", getTypeStatistics());
        
        // 各压测引擎任务数量统计
        statistics.put("engineStats", getLoadTestEngineStatistics());
        
        // 各优先级任务数量统计
        statistics.put("priorityStats", getPriorityStatistics());
        
        // 各项目任务数量统计
        statistics.put("projectStats", getProjectStatistics());
        
        // 各执行人任务数量统计
        statistics.put("executorStats", getExecutorStatistics());
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<TaskStatus, Long> getStatusStatistics() {
        List<Object[]> stats = taskRepository.countByStatus();
        return stats.stream()
            .collect(Collectors.toMap(
                row -> (TaskStatus) row[0],
                row -> (Long) row[1]
            ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<TaskType, Long> getTypeStatistics() {
        List<Object[]> stats = taskRepository.countByType();
        return stats.stream()
            .collect(Collectors.toMap(
                row -> (TaskType) row[0],
                row -> (Long) row[1]
            ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<LoadTestEngine, Long> getLoadTestEngineStatistics() {
        List<Object[]> stats = taskRepository.countByLoadTestEngine();
        return stats.stream()
            .collect(Collectors.toMap(
                row -> (LoadTestEngine) row[0],
                row -> (Long) row[1]
            ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<Integer, Long> getPriorityStatistics() {
        List<Object[]> stats = taskRepository.countByPriority();
        return stats.stream()
            .collect(Collectors.toMap(
                row -> (Integer) row[0],
                row -> (Long) row[1]
            ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getProjectStatistics() {
        List<Object[]> stats = taskRepository.countByProject();
        Map<String, Object> projectStats = new HashMap<>();
        for (Object[] row : stats) {
            Long projectId = (Long) row[0];
            String projectName = (String) row[1];
            Long count = (Long) row[2];
            projectStats.put(projectName + "(" + projectId + ")", count);
        }
        return projectStats;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getExecutorStatistics() {
        List<Object[]> stats = taskRepository.countByExecutor();
        return stats.stream()
            .collect(Collectors.toMap(
                row -> (String) row[0],
                row -> (Long) row[1]
            ));
    }
    
    @Override
    public List<LoadTestTask> batchUpdateStatus(List<Long> ids, TaskStatus status) {
        logger.info("Batch updating status for {} tasks to {}", ids.size(), status);
        
        List<LoadTestTask> updatedTasks = new ArrayList<>();
        for (Long id : ids) {
            try {
                Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
                if (taskOpt.isPresent()) {
                    LoadTestTask task = taskOpt.get();
                    task.setStatus(status);
                    updatedTasks.add(taskRepository.save(task));
                }
            } catch (Exception e) {
                logger.warn("Failed to update status for task ID: {}", id, e);
            }
        }
        
        logger.info("Batch updated status for {} tasks", updatedTasks.size());
        return updatedTasks;
    }
    
    @Override
    public List<LoadTestTask> batchAssignTasks(List<Long> ids, String assignee) {
        logger.info("Batch assigning {} tasks to {}", ids.size(), assignee);
        
        List<LoadTestTask> updatedTasks = new ArrayList<>();
        for (Long id : ids) {
            try {
                Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
                if (taskOpt.isPresent()) {
                    LoadTestTask task = taskOpt.get();
                    task.setAssignee(assignee);
                    updatedTasks.add(taskRepository.save(task));
                }
            } catch (Exception e) {
                logger.warn("Failed to assign task ID: {}", id, e);
            }
        }
        
        logger.info("Batch assigned {} tasks", updatedTasks.size());
        return updatedTasks;
    }
    
    @Override
    public List<LoadTestTask> batchCancelTasks(List<Long> ids, String reason) {
        logger.info("Batch cancelling {} tasks with reason: {}", ids.size(), reason);
        
        List<LoadTestTask> updatedTasks = new ArrayList<>();
        for (Long id : ids) {
            try {
                Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
                if (taskOpt.isPresent()) {
                    LoadTestTask task = taskOpt.get();
                    task.setStatus(TaskStatus.CANCELLED);
                    task.setActualEndTime(LocalDateTime.now());
                    task.setErrorMessages(reason);
                    updatedTasks.add(taskRepository.save(task));
                }
            } catch (Exception e) {
                logger.warn("Failed to cancel task ID: {}", id, e);
            }
        }
        
        logger.info("Batch cancelled {} tasks", updatedTasks.size());
        return updatedTasks;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findHighPriorityUnassignedTasks(Integer minPriority) {
        return taskRepository.findHighPriorityUnassignedTasks(minPriority);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findHighErrorRateTasks(Double maxErrorRate) {
        return taskRepository.findHighErrorRateTasks(maxErrorRate);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findRecentFailedTasks(int hours) {
        LocalDateTime sinceTime = LocalDateTime.now().minusHours(hours);
        return taskRepository.findRecentFailedTasks(sinceTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findTasksByPerformanceMetrics(Double minSuccessRate, Double maxAvgResponseTime, 
                                                           Double minThroughput, Double maxErrorRate) {
        List<LoadTestTask> result = new ArrayList<>();
        
        if (minSuccessRate != null) {
            result.addAll(taskRepository.findBySuccessRateRange(minSuccessRate, 100.0));
        }
        
        if (maxAvgResponseTime != null) {
            result.addAll(taskRepository.findByAvgResponseTimeRange(0.0, maxAvgResponseTime));
        }
        
        if (minThroughput != null) {
            result.addAll(taskRepository.findByThroughputRange(minThroughput, Double.MAX_VALUE));
        }
        
        if (maxErrorRate != null) {
            result.addAll(taskRepository.findBySuccessRateRange(0.0, maxErrorRate));
        }
        
        // 去重
        return result.stream().distinct().collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaskExecution> getTaskExecutionHistory(Long taskId) {
        return executionRepository.findByTaskIdOrderByCreatedAtDesc(taskId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TaskExecution> getLatestExecution(Long taskId) {
        List<TaskExecution> executions = executionRepository.findByTaskIdOrderByCreatedAtDesc(taskId);
        return executions.isEmpty() ? Optional.empty() : Optional.of(executions.get(0));
    }
    
    @Override
    public TaskExecution createTaskExecution(TaskExecution execution) {
        logger.info("Creating task execution record for task: {}", 
                   execution.getTask() != null ? execution.getTask().getId() : "unknown");
        
        TaskExecution savedExecution = executionRepository.save(execution);
        logger.info("Created task execution record with ID: {}", savedExecution.getId());
        
        return savedExecution;
    }
    
    @Override
    public LoadTestTask reExecuteTask(Long id, String executor) {
        logger.info("Re-executing load test task with ID: {}", id);
        
        Optional<LoadTestTask> taskOpt = taskRepository.findById(id);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask task = taskOpt.get();
        
        // 重置任务状态和时间
        task.setStatus(TaskStatus.READY); // 直接设置为READY状态，避免需要额外的启动步骤
        task.setActualStartTime(null);
        task.setActualEndTime(null);
        task.setProgressPercentage(0.0);
        task.setExecutor(executor);
        task.setErrorMessages(null);
        task.setTestResult(null);
        task.setExecutionLogs(null);
        task.setSuccessRate(null);
        task.setAverageResponseTime(null);
        task.setMaxActualResponseTime(null);
        task.setThroughput(null);
        task.setErrorRate(null);
        
        LoadTestTask updatedTask = taskRepository.save(task);
        logger.info("Re-executed load test task with ID: {}", updatedTask.getId());
        
        return updatedTask;
    }
    
    @Override
    public LoadTestTask cloneTask(Long id, String newName) {
        logger.info("Cloning load test task with ID: {} to new name: {}", id, newName);
        
        Optional<LoadTestTask> originalOpt = taskRepository.findById(id);
        if (!originalOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在，ID: " + id);
        }
        
        LoadTestTask original = originalOpt.get();
        LoadTestTask clone = createCloneOfTask(original, newName);
        
        LoadTestTask savedClone = taskRepository.save(clone);
        logger.info("Cloned load test task with ID: {} to new ID: {}", id, savedClone.getId());
        
        return savedClone;
    }
    
    @Override
    public byte[] exportTasks(List<Long> ids) {
        // 实现任务导出逻辑
        logger.info("Exporting {} tasks", ids.size());
        return new byte[0]; // 简化实现
    }
    
    @Override
    public List<LoadTestTask> importTasks(byte[] data) {
        // 实现任务导入逻辑
        logger.info("Importing tasks from data");
        return new ArrayList<>(); // 简化实现
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTaskPerformanceTrend(Long taskId, int days) {
        // 实现任务性能趋势分析逻辑
        logger.info("Getting performance trend for task ID: {} for {} days", taskId, days);
        return new HashMap<>(); // 简化实现
    }
    
    @Override
    public byte[] generateTaskReport(Long taskId, String reportType) {
        // 实现任务报告生成逻辑
        logger.info("Generating {} report for task ID: {}", reportType, taskId);
        return new byte[0]; // 简化实现
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestTask> findByScenarioConfigId(Long scenarioConfigId) {
        return taskRepository.findByScenarioConfigId(scenarioConfigId);
    }
    
    // 私有辅助方法
    
    private void validateTask(LoadTestTask task) {
        if (task.getName() == null || task.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("任务名称不能为空");
        }
        
        
        // 定时执行模式下，需要验证时间
        if ("scheduled".equals(task.getStartTimeType())) {
            if (task.getPlannedStartTime() == null) {
                throw new IllegalArgumentException("定时执行模式下计划开始时间不能为空");
            }
            if (task.getPlannedStartTime() != null && task.getPlannedEndTime() != null 
                && task.getPlannedStartTime().isAfter(task.getPlannedEndTime())) {
                throw new IllegalArgumentException("计划开始时间不能晚于计划结束时间");
            }
        }
        
        if (task.getPlannedEndTime() == null) {
            throw new IllegalArgumentException("计划结束时间不能为空");
        }
        
        // 验证开始时间不能晚于结束时间（如果开始时间不为空，且不是立即执行模式）
        if (task.getPlannedStartTime() != null && task.getPlannedEndTime() != null
            && task.getPlannedStartTime().isAfter(task.getPlannedEndTime()) 
            && !"immediate".equals(task.getStartTimeType())) {
            throw new IllegalArgumentException("计划开始时间不能晚于计划结束时间");
        }
        
        if (task.getExecutor() == null || task.getExecutor().trim().isEmpty()) {
            throw new IllegalArgumentException("任务执行人不能为空");
        }
    }
    
    private void updateTaskFields(LoadTestTask existing, LoadTestTask updated) {
        if (updated.getName() != null) existing.setName(updated.getName());
        if (updated.getDescription() != null) existing.setDescription(updated.getDescription());
        if (updated.getProject() != null) existing.setProject(updated.getProject());
        if (updated.getScenarioConfig() != null) existing.setScenarioConfig(updated.getScenarioConfig());
        if (updated.getExecutor() != null) existing.setExecutor(updated.getExecutor());
        if (updated.getAssignee() != null) existing.setAssignee(updated.getAssignee());
        if (updated.getPlannedStartTime() != null) existing.setPlannedStartTime(updated.getPlannedStartTime());
        if (updated.getPlannedEndTime() != null) existing.setPlannedEndTime(updated.getPlannedEndTime());
        if (updated.getStatus() != null) existing.setStatus(updated.getStatus());
        if (updated.getType() != null) existing.setType(updated.getType());
        if (updated.getPriority() != null) existing.setPriority(updated.getPriority());
        if (updated.getTestEnvironment() != null) existing.setTestEnvironment(updated.getTestEnvironment());
        if (updated.getTestData() != null) existing.setTestData(updated.getTestData());
        if (updated.getTestConfiguration() != null) existing.setTestConfiguration(updated.getTestConfiguration());
        if (updated.getConcurrentUsers() != null) existing.setConcurrentUsers(updated.getConcurrentUsers());
        if (updated.getTestDuration() != null) existing.setTestDuration(updated.getTestDuration());
        if (updated.getRampUpTime() != null) existing.setRampUpTime(updated.getRampUpTime());
        if (updated.getTargetThroughput() != null) existing.setTargetThroughput(updated.getTargetThroughput());
        if (updated.getMaxResponseTime() != null) existing.setMaxResponseTime(updated.getMaxResponseTime());
        if (updated.getLoadTestEngine() != null) existing.setLoadTestEngine(updated.getLoadTestEngine());
        if (updated.getTestScripts() != null) existing.setTestScripts(updated.getTestScripts());
    }
    
    private void updateTaskResultFromMap(LoadTestTask task, Map<String, Object> result) {
        if (result.containsKey("testResult")) {
            task.setTestResult((String) result.get("testResult"));
        }
        if (result.containsKey("executionLogs")) {
            task.setExecutionLogs((String) result.get("executionLogs"));
        }
        if (result.containsKey("errorMessages")) {
            task.setErrorMessages((String) result.get("errorMessages"));
        }
        if (result.containsKey("successRate")) {
            task.setSuccessRate(((Number) result.get("successRate")).doubleValue());
        }
        if (result.containsKey("averageResponseTime")) {
            task.setAverageResponseTime(((Number) result.get("averageResponseTime")).doubleValue());
        }
        if (result.containsKey("maxActualResponseTime")) {
            task.setMaxActualResponseTime(((Number) result.get("maxActualResponseTime")).doubleValue());
        }
        if (result.containsKey("throughput")) {
            task.setThroughput(((Number) result.get("throughput")).doubleValue());
        }
        if (result.containsKey("errorRate")) {
            task.setErrorRate(((Number) result.get("errorRate")).doubleValue());
        }
    }
    
    private LoadTestTask createCloneOfTask(LoadTestTask original, String newName) {
        LoadTestTask clone = new LoadTestTask();
        
        // 基本信息
        clone.setName(newName);
        Long requirementId = original.getRequirement() != null ? original.getRequirement().getId() : null;
        clone.setTaskCode(generateTaskCode(requirementId));
        clone.setDescription(original.getDescription());
        clone.setRequirement(original.getRequirement());
        clone.setProject(original.getProject());
        clone.setScenarioConfig(original.getScenarioConfig());
        clone.setExecutor(original.getExecutor());
        clone.setAssignee(original.getAssignee());
        clone.setPlannedStartTime(original.getPlannedStartTime());
        clone.setPlannedEndTime(original.getPlannedEndTime());
        clone.setStatus(TaskStatus.PENDING);
        clone.setType(original.getType());
        clone.setPriority(original.getPriority());
        clone.setTestEnvironment(original.getTestEnvironment());
        clone.setTestData(original.getTestData());
        clone.setTestConfiguration(original.getTestConfiguration());
        clone.setConcurrentUsers(original.getConcurrentUsers());
        clone.setTestDuration(original.getTestDuration());
        clone.setRampUpTime(original.getRampUpTime());
        clone.setTargetThroughput(original.getTargetThroughput());
        clone.setMaxResponseTime(original.getMaxResponseTime());
        clone.setLoadTestEngine(original.getLoadTestEngine());
        clone.setTestScripts(original.getTestScripts());
        
        // 重置执行相关字段
        clone.setProgressPercentage(0.0);
        clone.setActualStartTime(null);
        clone.setActualEndTime(null);
        clone.setTestResult(null);
        clone.setExecutionLogs(null);
        clone.setErrorMessages(null);
        clone.setSuccessRate(null);
        clone.setAverageResponseTime(null);
        clone.setMaxActualResponseTime(null);
        clone.setThroughput(null);
        clone.setErrorRate(null);
        clone.setReportPath(null);
        
        return clone;
    }
}