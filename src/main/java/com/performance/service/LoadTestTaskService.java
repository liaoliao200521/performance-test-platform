package com.performance.service;

import com.performance.model.LoadTestTask;
import com.performance.model.LoadTestTask.TaskStatus;
import com.performance.model.LoadTestTask.TaskType;
import com.performance.model.TaskExecution;
import com.performance.model.LoadTestEngine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 压测任务管理Service接口
 */
public interface LoadTestTaskService {
    
    /**
     * 创建压测任务
     */
    LoadTestTask createTask(LoadTestTask task);
    
    /**
     * 更新压测任务
     */
    LoadTestTask updateTask(Long id, LoadTestTask task);
    
    /**
     * 根据ID删除压测任务
     */
    void deleteTask(Long id);
    
    /**
     * 根据ID查找压测任务
     */
    Optional<LoadTestTask> findById(Long id);
    
    /**
     * 根据任务编号查找压测任务
     */
    Optional<LoadTestTask> findByTaskCode(String taskCode);
    
    /**
     * 查找所有压测任务
     */
    List<LoadTestTask> findAll();
    
    /**
     * 分页查找压测任务
     */
    Page<LoadTestTask> findAll(Pageable pageable);
    
    /**
     * 根据需求ID查找压测任务
     */
    List<LoadTestTask> findByRequirementId(Long requirementId);
    
    /**
     * 根据项目ID查找压测任务
     */
    List<LoadTestTask> findByProjectId(Long projectId);
    
    /**
     * 根据状态查找压测任务
     */
    List<LoadTestTask> findByStatus(TaskStatus status);
    
    /**
     * 根据执行人查找压测任务
     */
    List<LoadTestTask> findByExecutor(String executor);
    
    /**
     * 根据分配人查找压测任务
     */
    List<LoadTestTask> findByAssignee(String assignee);
    
    /**
     * 根据任务类型查找压测任务
     */
    List<LoadTestTask> findByType(TaskType type);
    
    /**
     * 根据压测引擎查找压测任务
     */
    List<LoadTestTask> findByLoadTestEngine(LoadTestEngine loadTestEngine);
    
    /**
     * 根据优先级查找压测任务
     */
    List<LoadTestTask> findByPriority(Integer priority);
    
    /**
     * 根据多个条件查询压测任务
     */
    Page<LoadTestTask> findByConditions(Long requirementId, Long projectId, TaskStatus status, TaskType type,
                                       String executor, String assignee, Integer priority, 
                                       LoadTestEngine loadTestEngine, Pageable pageable);
    
    /**
     * 根据关键词搜索压测任务
     */
    Page<LoadTestTask> searchByKeyword(String keyword, Pageable pageable);
    
    /**
     * 根据时间范围查找压测任务
     */
    List<LoadTestTask> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找正在执行的压测任务
     */
    List<LoadTestTask> findRunningTasks();
    
    /**
     * 查找过期未完成的压测任务
     */
    List<LoadTestTask> findOverdueTasks();
    
    /**
     * 查找即将开始的压测任务
     */
    List<LoadTestTask> findUpcomingTasks(int hours);
    
    /**
     * 查找长时间运行的压测任务
     */
    List<LoadTestTask> findLongRunningTasks(int hours);
    
    /**
     * 准备执行压测任务
     */
    LoadTestTask prepareTask(Long id);
    
    /**
     * 开始执行压测任务
     */
    LoadTestTask startTask(Long id, String executor);
    
    /**
     * 暂停压测任务
     */
    LoadTestTask pauseTask(Long id);
    
    /**
     * 恢复压测任务
     */
    LoadTestTask resumeTask(Long id);
    
    /**
     * 停止压测任务
     */
    LoadTestTask stopTask(Long id, String reason);
    
    /**
     * 完成压测任务
     */
    LoadTestTask completeTask(Long id, Map<String, Object> result);
    
    /**
     * 标记任务失败
     */
    LoadTestTask failTask(Long id, String errorMessage);
    
    /**
     * 取消压测任务
     */
    LoadTestTask cancelTask(Long id, String reason);
    
    /**
     * 分配压测任务
     */
    LoadTestTask assignTask(Long id, String assignee);
    
    /**
     * 更新任务进度
     */
    LoadTestTask updateProgress(Long id, Double progressPercentage);
    
    /**
     * 更新任务执行结果
     */
    LoadTestTask updateTaskResult(Long id, Map<String, Object> executionResult);
    
    /**
     * 生成任务编号
     */
    String generateTaskCode(Long requirementId);
    
    /**
     * 验证任务编号是否唯一
     */
    boolean isTaskCodeUnique(String taskCode);
    
    /**
     * 获取任务统计信息
     */
    Map<String, Object> getTaskStatistics();
    
    /**
     * 获取各状态任务数量统计
     */
    Map<TaskStatus, Long> getStatusStatistics();
    
    /**
     * 获取各类型任务数量统计
     */
    Map<TaskType, Long> getTypeStatistics();
    
    /**
     * 获取各压测引擎任务数量统计
     */
    Map<LoadTestEngine, Long> getLoadTestEngineStatistics();
    
    /**
     * 获取各优先级任务数量统计
     */
    Map<Integer, Long> getPriorityStatistics();
    
    /**
     * 获取各项目任务数量统计
     */
    Map<String, Object> getProjectStatistics();
    
    /**
     * 获取各执行人任务数量统计
     */
    Map<String, Long> getExecutorStatistics();
    
    /**
     * 批量更新任务状态
     */
    List<LoadTestTask> batchUpdateStatus(List<Long> ids, TaskStatus status);
    
    /**
     * 批量分配任务
     */
    List<LoadTestTask> batchAssignTasks(List<Long> ids, String assignee);
    
    /**
     * 批量取消任务
     */
    List<LoadTestTask> batchCancelTasks(List<Long> ids, String reason);
    
    /**
     * 查找高优先级未分配的任务
     */
    List<LoadTestTask> findHighPriorityUnassignedTasks(Integer minPriority);
    
    /**
     * 查找失败率高的任务
     */
    List<LoadTestTask> findHighErrorRateTasks(Double maxErrorRate);
    
    /**
     * 查找需要重新执行的失败任务
     */
    List<LoadTestTask> findRecentFailedTasks(int hours);
    
    /**
     * 根据性能指标查找任务
     */
    List<LoadTestTask> findTasksByPerformanceMetrics(Double minSuccessRate, Double maxAvgResponseTime, 
                                                    Double minThroughput, Double maxErrorRate);
    
    /**
     * 获取任务执行历史
     */
    List<TaskExecution> getTaskExecutionHistory(Long taskId);
    
    /**
     * 获取任务最新执行记录
     */
    Optional<TaskExecution> getLatestExecution(Long taskId);
    
    /**
     * 创建任务执行记录
     */
    TaskExecution createTaskExecution(TaskExecution execution);
    
    /**
     * 重新执行任务
     */
    LoadTestTask reExecuteTask(Long id, String executor);
    
    /**
     * 克隆任务
     */
    LoadTestTask cloneTask(Long id, String newName);
    
    /**
     * 导出任务数据
     */
    byte[] exportTasks(List<Long> ids);
    
    /**
     * 导入任务数据
     */
    List<LoadTestTask> importTasks(byte[] data);
    
    /**
     * 获取任务性能趋势数据
     */
    Map<String, Object> getTaskPerformanceTrend(Long taskId, int days);
    
    /**
     * 生成任务执行报告
     */
    byte[] generateTaskReport(Long taskId, String reportType);
    
    /**
     * 根据场景配置ID查找压测任务
     */
    List<LoadTestTask> findByScenarioConfigId(Long scenarioConfigId);
}