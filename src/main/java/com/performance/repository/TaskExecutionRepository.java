package com.performance.repository;

import com.performance.model.TaskExecution;
import com.performance.model.TaskExecution.ExecutionStatus;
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
 * 任务执行记录Repository接口
 */
@Repository
public interface TaskExecutionRepository extends JpaRepository<TaskExecution, Long> {
    
    /**
     * 根据执行批次ID查找执行记录
     */
    Optional<TaskExecution> findByExecutionId(String executionId);
    
    /**
     * 根据任务ID查找执行记录列表
     */
    List<TaskExecution> findByTaskIdOrderByCreatedAtDesc(Long taskId);
    
    /**
     * 根据执行状态查找执行记录
     */
    List<TaskExecution> findByStatusOrderByCreatedAtDesc(ExecutionStatus status);
    
    /**
     * 根据执行人查找执行记录
     */
    List<TaskExecution> findByExecutorOrderByCreatedAtDesc(String executor);
    
    /**
     * 根据时间范围查找执行记录
     */
    @Query("SELECT e FROM TaskExecution e WHERE e.startTime BETWEEN :startTime AND :endTime ORDER BY e.startTime DESC")
    List<TaskExecution> findByExecutionTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找正在执行的记录
     */
    List<TaskExecution> findByStatusInOrderByStartTimeDesc(List<ExecutionStatus> statuses);
    
    /**
     * 查找长时间运行的执行记录
     */
    @Query("SELECT e FROM TaskExecution e WHERE " +
           "e.startTime < :cutoffTime AND " +
           "e.status IN ('STARTING', 'RUNNING') " +
           "ORDER BY e.startTime ASC")
    List<TaskExecution> findLongRunningExecutions(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 根据任务和状态查找最新执行记录
     */
    Optional<TaskExecution> findFirstByTaskIdAndStatusOrderByCreatedAtDesc(Long taskId, ExecutionStatus status);
    
    /**
     * 查找任务的最新执行记录
     */
    Optional<TaskExecution> findFirstByTaskIdOrderByCreatedAtDesc(Long taskId);
    
    /**
     * 根据成功率范围查找执行记录
     */
    @Query("SELECT e FROM TaskExecution e WHERE " +
           "(e.successfulRequests * 100.0 / NULLIF(e.totalRequests, 0)) BETWEEN :minRate AND :maxRate " +
           "ORDER BY (e.successfulRequests * 100.0 / NULLIF(e.totalRequests, 0)) DESC")
    List<TaskExecution> findBySuccessRateRange(@Param("minRate") Double minRate, @Param("maxRate") Double maxRate);
    
    /**
     * 根据响应时间范围查找执行记录
     */
    @Query("SELECT e FROM TaskExecution e WHERE e.averageResponseTime BETWEEN :minTime AND :maxTime ORDER BY e.averageResponseTime ASC")
    List<TaskExecution> findByAvgResponseTimeRange(@Param("minTime") Double minTime, @Param("maxTime") Double maxTime);
    
    /**
     * 根据吞吐量范围查找执行记录
     */
    @Query("SELECT e FROM TaskExecution e WHERE e.throughput BETWEEN :minThroughput AND :maxThroughput ORDER BY e.throughput DESC")
    List<TaskExecution> findByThroughputRange(@Param("minThroughput") Double minThroughput, @Param("maxThroughput") Double maxThroughput);
    
    /**
     * 统计各状态的执行记录数量
     */
    @Query("SELECT e.status, COUNT(e) FROM TaskExecution e GROUP BY e.status")
    List<Object[]> countByStatus();
    
    /**
     * 统计执行人的执行次数
     */
    @Query("SELECT e.executor, COUNT(e) FROM TaskExecution e WHERE e.executor IS NOT NULL GROUP BY e.executor")
    List<Object[]> countByExecutor();
    
    /**
     * 统计每日执行次数
     */
    @Query("SELECT YEAR(e.startTime), MONTH(e.startTime), DAY(e.startTime), COUNT(e) FROM TaskExecution e WHERE e.startTime IS NOT NULL GROUP BY YEAR(e.startTime), MONTH(e.startTime), DAY(e.startTime) ORDER BY YEAR(e.startTime) DESC, MONTH(e.startTime) DESC, DAY(e.startTime) DESC")
    List<Object[]> countByExecutionDate();
    
    /**
     * 计算平均执行时间
     */
    @Query("SELECT AVG(e.durationSeconds) FROM TaskExecution e WHERE e.durationSeconds IS NOT NULL AND e.status = 'COMPLETED'")
    Double getAverageExecutionDuration();
    
    /**
     * 根据任务ID统计执行次数和成功率
     */
    @Query("SELECT e.task.id, " +
           "COUNT(e) as totalExecutions, " +
           "SUM(CASE WHEN e.status = 'COMPLETED' THEN 1 ELSE 0 END) as successfulExecutions, " +
           "AVG(e.averageResponseTime) as avgResponseTime, " +
           "AVG(e.throughput) as avgThroughput, " +
           "AVG(e.errorRate) as avgErrorRate " +
           "FROM TaskExecution e GROUP BY e.task.id")
    List<Object[]> getExecutionStatisticsByTask();
    
    /**
     * 查找最近失败的执行记录
     */
    @Query("SELECT e FROM TaskExecution e WHERE e.status = 'FAILED' AND e.endTime > :sinceTime ORDER BY e.endTime DESC")
    List<TaskExecution> findRecentFailedExecutions(@Param("sinceTime") LocalDateTime sinceTime);
    
    /**
     * 查找错误率高的执行记录
     */
    @Query("SELECT e FROM TaskExecution e WHERE e.errorRate > :maxErrorRate AND e.status = 'COMPLETED' ORDER BY e.errorRate DESC")
    List<TaskExecution> findHighErrorRateExecutions(@Param("maxErrorRate") Double maxErrorRate);
    
    /**
     * 根据条件搜索执行记录（支持分页）
     */
    @Query("SELECT e FROM TaskExecution e WHERE " +
           "(:taskId IS NULL OR e.task.id = :taskId) AND " +
           "(:status IS NULL OR e.status = :status) AND " +
           "(:executor IS NULL OR e.executor LIKE %:executor%) AND " +
           "(:executionId IS NULL OR e.executionId LIKE %:executionId%) " +
           "ORDER BY e.createdAt DESC")
    Page<TaskExecution> findByConditions(
            @Param("taskId") Long taskId,
            @Param("status") ExecutionStatus status,
            @Param("executor") String executor,
            @Param("executionId") String executionId,
            Pageable pageable);
    
    /**
     * 检查执行批次ID是否存在
     */
    boolean existsByExecutionId(String executionId);
    
    /**
     * 删除指定时间之前的执行记录
     */
    @Query("DELETE FROM TaskExecution e WHERE e.createdAt < :cutoffTime")
    void deleteExecutionsOlderThan(@Param("cutoffTime") LocalDateTime cutoffTime);
}