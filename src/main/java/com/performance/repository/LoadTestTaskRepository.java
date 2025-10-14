package com.performance.repository;

import com.performance.model.LoadTestTask;
import com.performance.model.LoadTestTask.TaskStatus;
import com.performance.model.LoadTestTask.TaskType;
import com.performance.model.LoadTestEngine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 压测任务管理Repository接口
 */
@Repository
public interface LoadTestTaskRepository extends JpaRepository<LoadTestTask, Long> {
    
    /**
     * 根据任务编号查找任务
     */
    Optional<LoadTestTask> findByTaskCode(String taskCode);
    
    /**
     * 根据需求ID查找任务列表
     */
    List<LoadTestTask> findByRequirementIdOrderByCreatedAtDesc(Long requirementId);
    
    /**
     * 根据项目ID查找任务列表
     */
    List<LoadTestTask> findByProjectIdOrderByCreatedAtDesc(Long projectId);
    
    /**
     * 根据状态查找任务列表
     */
    List<LoadTestTask> findByStatusOrderByPriorityDescCreatedAtDesc(TaskStatus status);
    
    /**
     * 根据执行人查找任务列表
     */
    List<LoadTestTask> findByExecutorOrderByCreatedAtDesc(String executor);
    
    /**
     * 根据分配人查找任务列表
     */
    List<LoadTestTask> findByAssigneeOrderByCreatedAtDesc(String assignee);
    
    /**
     * 根据任务类型查找任务列表
     */
    List<LoadTestTask> findByTypeOrderByPriorityDescCreatedAtDesc(TaskType type);
    
    /**
     * 根据压测引擎查找任务列表
     */
    List<LoadTestTask> findByLoadTestEngineOrderByCreatedAtDesc(LoadTestEngine loadTestEngine);
    
    /**
     * 根据优先级查找任务列表
     */
    List<LoadTestTask> findByPriorityOrderByCreatedAtDesc(Integer priority);
    
    /**
     * 查找正在执行的任务
     */
    List<LoadTestTask> findByStatusInOrderByActualStartTimeDesc(List<TaskStatus> statuses);
    
    /**
     * 查找过期未完成的任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE t.plannedEndTime < :currentTime AND t.status NOT IN ('COMPLETED', 'FAILED', 'CANCELLED')")
    List<LoadTestTask> findOverdueTasks(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根据时间范围查找任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE t.createdAt BETWEEN :startTime AND :endTime ORDER BY t.createdAt DESC")
    List<LoadTestTask> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据多个条件查询任务（支持分页）
     */
    @Query("SELECT t FROM LoadTestTask t WHERE " +
           "(:requirementId IS NULL OR t.requirement.id = :requirementId) AND " +
           "(:projectId IS NULL OR t.project.id = :projectId) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:type IS NULL OR t.type = :type) AND " +
           "(:executor IS NULL OR t.executor LIKE %:executor%) AND " +
           "(:assignee IS NULL OR t.assignee LIKE %:assignee%) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:loadTestEngine IS NULL OR t.loadTestEngine = :loadTestEngine) " +
           "ORDER BY t.priority DESC, t.createdAt DESC")
    Page<LoadTestTask> findByConditions(
            @Param("requirementId") Long requirementId,
            @Param("projectId") Long projectId,
            @Param("status") TaskStatus status,
            @Param("type") TaskType type,
            @Param("executor") String executor,
            @Param("assignee") String assignee,
            @Param("priority") Integer priority,
            @Param("loadTestEngine") LoadTestEngine loadTestEngine,
            Pageable pageable);
    
    /**
     * 搜索任务（根据名称或描述）
     */
    @Query("SELECT t FROM LoadTestTask t WHERE " +
           "t.name LIKE %:keyword% OR t.description LIKE %:keyword% OR t.taskCode LIKE %:keyword% " +
           "ORDER BY t.priority DESC, t.createdAt DESC")
    Page<LoadTestTask> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 统计各状态的任务数量
     */
    @Query("SELECT t.status, COUNT(t) FROM LoadTestTask t GROUP BY t.status")
    List<Object[]> countByStatus();
    
    /**
     * 统计各类型的任务数量
     */
    @Query("SELECT t.type, COUNT(t) FROM LoadTestTask t GROUP BY t.type")
    List<Object[]> countByType();
    
    /**
     * 统计各压测引擎的任务数量
     */
    @Query("SELECT t.loadTestEngine, COUNT(t) FROM LoadTestTask t GROUP BY t.loadTestEngine")
    List<Object[]> countByLoadTestEngine();
    
    /**
     * 统计各优先级的任务数量
     */
    @Query("SELECT t.priority, COUNT(t) FROM LoadTestTask t GROUP BY t.priority ORDER BY t.priority")
    List<Object[]> countByPriority();
    
    /**
     * 统计项目的任务数量
     */
    @Query("SELECT t.project.id, t.project.name, COUNT(t) FROM LoadTestTask t WHERE t.project IS NOT NULL GROUP BY t.project.id, t.project.name")
    List<Object[]> countByProject();
    
    /**
     * 统计执行人的任务数量
     */
    @Query("SELECT t.executor, COUNT(t) FROM LoadTestTask t WHERE t.executor IS NOT NULL GROUP BY t.executor")
    List<Object[]> countByExecutor();
    
    /**
     * 查找即将开始的任务（未来N小时内开始）
     */
    @Query("SELECT t FROM LoadTestTask t WHERE " +
           "t.plannedStartTime BETWEEN :currentTime AND :futureTime AND " +
           "t.status = 'PENDING' " +
           "ORDER BY t.plannedStartTime ASC")
    List<LoadTestTask> findUpcomingTasks(
            @Param("currentTime") LocalDateTime currentTime,
            @Param("futureTime") LocalDateTime futureTime);
    
    /**
     * 查找长时间运行的任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE " +
           "t.actualStartTime < :cutoffTime AND " +
           "t.status = 'RUNNING' " +
           "ORDER BY t.actualStartTime ASC")
    List<LoadTestTask> findLongRunningTasks(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 根据成功率范围查找任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE t.successRate BETWEEN :minRate AND :maxRate ORDER BY t.successRate DESC")
    List<LoadTestTask> findBySuccessRateRange(@Param("minRate") Double minRate, @Param("maxRate") Double maxRate);
    
    /**
     * 根据平均响应时间范围查找任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE t.averageResponseTime BETWEEN :minTime AND :maxTime ORDER BY t.averageResponseTime ASC")
    List<LoadTestTask> findByAvgResponseTimeRange(@Param("minTime") Double minTime, @Param("maxTime") Double maxTime);
    
    /**
     * 根据吞吐量范围查找任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE t.throughput BETWEEN :minThroughput AND :maxThroughput ORDER BY t.throughput DESC")
    List<LoadTestTask> findByThroughputRange(@Param("minThroughput") Double minThroughput, @Param("maxThroughput") Double maxThroughput);
    
    /**
     * 查找高优先级未分配的任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE t.priority >= :minPriority AND t.assignee IS NULL AND t.status = 'PENDING' ORDER BY t.priority DESC, t.createdAt ASC")
    List<LoadTestTask> findHighPriorityUnassignedTasks(@Param("minPriority") Integer minPriority);
    
    /**
     * 查找失败率高的任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE t.errorRate > :maxErrorRate AND t.status = 'COMPLETED' ORDER BY t.errorRate DESC")
    List<LoadTestTask> findHighErrorRateTasks(@Param("maxErrorRate") Double maxErrorRate);
    
    /**
     * 查找需要重新执行的失败任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE t.status = 'FAILED' AND t.actualEndTime > :sinceTime ORDER BY t.actualEndTime DESC")
    List<LoadTestTask> findRecentFailedTasks(@Param("sinceTime") LocalDateTime sinceTime);
    
    /**
     * 检查任务编号是否存在
     */
    boolean existsByTaskCode(String taskCode);
    
    /**
     * 根据需求统计任务完成情况
     */
    @Query("SELECT t.requirement.id, " +
           "COUNT(t) as totalTasks, " +
           "SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END) as completedTasks, " +
           "SUM(CASE WHEN t.status = 'FAILED' THEN 1 ELSE 0 END) as failedTasks, " +
           "SUM(CASE WHEN t.status = 'RUNNING' THEN 1 ELSE 0 END) as runningTasks " +
           "FROM LoadTestTask t GROUP BY t.requirement.id")
    List<Object[]> getTaskStatisticsByRequirement();
    
    /**
     * 根据场景配置ID查找压测任务
     */
    @Query("SELECT t FROM LoadTestTask t WHERE t.scenarioConfig.id = :scenarioConfigId")
    List<LoadTestTask> findByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
}