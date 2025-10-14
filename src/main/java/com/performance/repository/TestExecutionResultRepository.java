package com.performance.repository;

import com.performance.model.TestExecutionResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 测试执行结果数据访问层接口
 * 提供测试执行结果的数据库操作
 */
@Repository
public interface TestExecutionResultRepository extends JpaRepository<TestExecutionResult, Long> {
    
    /**
     * 根据执行ID查找测试结果
     */
    Optional<TestExecutionResult> findByExecutionId(String executionId);
    
    /**
     * 根据测试场景查找执行结果
     */
    List<TestExecutionResult> findByTestScenario(String testScenario);
    
    /**
     * 根据测试场景分页查找执行结果
     */
    Page<TestExecutionResult> findByTestScenario(String testScenario, Pageable pageable);
    
    /**
     * 根据执行状态查找结果
     */
    List<TestExecutionResult> findByExecutionStatus(TestExecutionResult.ExecutionStatus executionStatus);
    
    /**
     * 根据执行状态分页查找结果
     */
    Page<TestExecutionResult> findByExecutionStatus(TestExecutionResult.ExecutionStatus executionStatus, Pageable pageable);
    
    /**
     * 根据测试环境查找结果
     */
    List<TestExecutionResult> findByTestEnvironment(String testEnvironment);
    
    /**
     * 根据执行引擎查找结果
     */
    List<TestExecutionResult> findByExecutionEngine(String executionEngine);
    
    /**
     * 查找指定时间范围内的执行结果
     */
    List<TestExecutionResult> findByStartTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找指定时间范围内的执行结果
     */
    Page<TestExecutionResult> findByStartTimeBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 查找指定时间范围内已完成的执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.executionStatus = 'COMPLETED' " +
           "AND ter.startTime BETWEEN :startTime AND :endTime")
    List<TestExecutionResult> findCompletedExecutionsBetween(@Param("startTime") LocalDateTime startTime, 
                                                           @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找已完成的执行
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.executionStatus = 'COMPLETED'")
    List<TestExecutionResult> findCompletedExecutions();
    
    /**
     * 查找正在运行的执行
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.executionStatus = 'RUNNING'")
    List<TestExecutionResult> findRunningExecutions();
    
    /**
     * 查找失败的执行
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.executionStatus IN ('FAILED', 'CANCELLED', 'TIMEOUT')")
    List<TestExecutionResult> findFailedExecutions();
    
    /**
     * 查找最新的N个执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter ORDER BY ter.startTime DESC")
    Page<TestExecutionResult> findLatestExecutions(Pageable pageable);
    
    /**
     * 查找指定场景的最新执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.testScenario = :testScenario " +
           "ORDER BY ter.startTime DESC")
    Optional<TestExecutionResult> findLatestByTestScenario(@Param("testScenario") String testScenario);
    
    /**
     * 查找错误率高于指定值的执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.errorRate > :errorRate")
    List<TestExecutionResult> findByErrorRateGreaterThan(@Param("errorRate") Double errorRate);
    
    /**
     * 查找平均响应时间高于指定值的执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.avgResponseTime > :responseTime")
    List<TestExecutionResult> findByAvgResponseTimeGreaterThan(@Param("responseTime") Double responseTime);
    
    /**
     * 查找TPS低于指定值的执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.avgTps < :tps")
    List<TestExecutionResult> findByAvgTpsLessThan(@Param("tps") Double tps);
    
    /**
     * 查找持续时间超过指定秒数的执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.durationSeconds > :durationSeconds")
    List<TestExecutionResult> findByDurationSecondsGreaterThan(@Param("durationSeconds") Long durationSeconds);
    
    /**
     * 查找并发用户数在指定范围内的执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.concurrentUsers BETWEEN :minUsers AND :maxUsers")
    List<TestExecutionResult> findByConcurrentUsersBetween(@Param("minUsers") Integer minUsers, 
                                                          @Param("maxUsers") Integer maxUsers);
    
    /**
     * 统计指定时间范围内的执行总数
     */
    long countByStartTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计成功执行数量
     */
    @Query("SELECT COUNT(ter) FROM TestExecutionResult ter WHERE ter.executionStatus = 'COMPLETED'")
    long countSuccessfulExecutions();
    
    /**
     * 统计失败执行数量
     */
    @Query("SELECT COUNT(ter) FROM TestExecutionResult ter WHERE ter.executionStatus IN ('FAILED', 'CANCELLED', 'TIMEOUT')")
    long countFailedExecutions();
    
    /**
     * 统计各执行状态的数量
     */
    @Query("SELECT ter.executionStatus, COUNT(ter) FROM TestExecutionResult ter GROUP BY ter.executionStatus")
    List<Object[]> countByExecutionStatus();
    
    /**
     * 统计各测试场景的执行数量
     */
    @Query("SELECT ter.testScenario, COUNT(ter) FROM TestExecutionResult ter GROUP BY ter.testScenario")
    List<Object[]> countByTestScenario();
    
    /**
     * 统计各执行引擎的使用情况
     */
    @Query("SELECT ter.executionEngine, COUNT(ter) FROM TestExecutionResult ter GROUP BY ter.executionEngine")
    List<Object[]> countByExecutionEngine();
    
    /**
     * 查找性能最好的执行结果（基于平均响应时间）
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.executionStatus = 'COMPLETED' " +
           "AND ter.avgResponseTime IS NOT NULL ORDER BY ter.avgResponseTime ASC")
    Page<TestExecutionResult> findBestPerformanceByResponseTime(Pageable pageable);
    
    /**
     * 查找性能最好的执行结果（基于TPS）
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.executionStatus = 'COMPLETED' " +
           "AND ter.avgTps IS NOT NULL ORDER BY ter.avgTps DESC")
    Page<TestExecutionResult> findBestPerformanceByTps(Pageable pageable);
    
    /**
     * 查找错误率最低的执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.executionStatus = 'COMPLETED' " +
           "ORDER BY ter.errorRate ASC")
    Page<TestExecutionResult> findBestPerformanceByErrorRate(Pageable pageable);
    
    /**
     * 获取指定场景的性能趋势数据
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE ter.testScenario = :testScenario " +
           "AND ter.executionStatus = 'COMPLETED' AND ter.startTime BETWEEN :startTime AND :endTime " +
           "ORDER BY ter.startTime ASC")
    List<TestExecutionResult> findPerformanceTrendByScenario(@Param("testScenario") String testScenario,
                                                           @Param("startTime") LocalDateTime startTime,
                                                           @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取指定时间段内的性能摘要统计
     */
    @Query("SELECT AVG(ter.avgResponseTime), AVG(ter.avgTps), AVG(ter.errorRate), " +
           "MIN(ter.avgResponseTime), MAX(ter.avgResponseTime), " +
           "MIN(ter.avgTps), MAX(ter.avgTps), COUNT(ter) " +
           "FROM TestExecutionResult ter WHERE ter.executionStatus = 'COMPLETED' " +
           "AND ter.startTime BETWEEN :startTime AND :endTime")
    Object[] getPerformanceSummary(@Param("startTime") LocalDateTime startTime, 
                                  @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取响应时间分布统计
     */
    @Query("SELECT " +
           "SUM(CASE WHEN ter.avgResponseTime <= 100 THEN 1 ELSE 0 END) as excellent, " +
           "SUM(CASE WHEN ter.avgResponseTime > 100 AND ter.avgResponseTime <= 500 THEN 1 ELSE 0 END) as good, " +
           "SUM(CASE WHEN ter.avgResponseTime > 500 AND ter.avgResponseTime <= 1000 THEN 1 ELSE 0 END) as fair, " +
           "SUM(CASE WHEN ter.avgResponseTime > 1000 AND ter.avgResponseTime <= 3000 THEN 1 ELSE 0 END) as poor, " +
           "SUM(CASE WHEN ter.avgResponseTime > 3000 THEN 1 ELSE 0 END) as bad " +
           "FROM TestExecutionResult ter WHERE ter.executionStatus = 'COMPLETED' " +
           "AND ter.avgResponseTime IS NOT NULL")
    Object[] getResponseTimeDistribution();
    
    /**
     * 更新执行结果状态
     */
    @Modifying
    @Query("UPDATE TestExecutionResult ter SET ter.executionStatus = :status, ter.endTime = :endTime, " +
           "ter.updatedAt = :updatedAt WHERE ter.executionId = :executionId")
    int updateExecutionStatus(@Param("executionId") String executionId, 
                             @Param("status") TestExecutionResult.ExecutionStatus status,
                             @Param("endTime") LocalDateTime endTime,
                             @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 更新执行结果的性能指标
     */
    @Modifying
    @Query("UPDATE TestExecutionResult ter SET " +
           "ter.totalRequests = :totalRequests, ter.successfulRequests = :successfulRequests, " +
           "ter.failedRequests = :failedRequests, ter.errorRate = :errorRate, " +
           "ter.avgResponseTime = :avgResponseTime, ter.avgTps = :avgTps, " +
           "ter.updatedAt = :updatedAt WHERE ter.executionId = :executionId")
    int updatePerformanceMetrics(@Param("executionId") String executionId,
                                @Param("totalRequests") Long totalRequests,
                                @Param("successfulRequests") Long successfulRequests,
                                @Param("failedRequests") Long failedRequests,
                                @Param("errorRate") Double errorRate,
                                @Param("avgResponseTime") Double avgResponseTime,
                                @Param("avgTps") Double avgTps,
                                @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 删除指定时间之前的执行结果
     */
    @Modifying
    @Query("DELETE FROM TestExecutionResult ter WHERE ter.startTime < :cutoffTime")
    void deleteByStartTimeBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 删除指定执行状态的结果
     */
    @Modifying
    @Query("DELETE FROM TestExecutionResult ter WHERE ter.executionStatus = :status")
    void deleteByExecutionStatus(@Param("status") TestExecutionResult.ExecutionStatus status);
    
    /**
     * 复杂查询：根据多个条件查找执行结果
     */
    @Query("SELECT ter FROM TestExecutionResult ter WHERE " +
           "(:testScenario IS NULL OR ter.testScenario = :testScenario) AND " +
           "(:executionStatus IS NULL OR ter.executionStatus = :executionStatus) AND " +
           "(:testEnvironment IS NULL OR ter.testEnvironment = :testEnvironment) AND " +
           "(:executionEngine IS NULL OR ter.executionEngine = :executionEngine) AND " +
           "(:startTime IS NULL OR ter.startTime >= :startTime) AND " +
           "(:endTime IS NULL OR ter.startTime <= :endTime) AND " +
           "(:minResponseTime IS NULL OR ter.avgResponseTime >= :minResponseTime) AND " +
           "(:maxResponseTime IS NULL OR ter.avgResponseTime <= :maxResponseTime) AND " +
           "(:minTps IS NULL OR ter.avgTps >= :minTps) AND " +
           "(:maxTps IS NULL OR ter.avgTps <= :maxTps)")
    Page<TestExecutionResult> findByMultipleConditions(
            @Param("testScenario") String testScenario,
            @Param("executionStatus") TestExecutionResult.ExecutionStatus executionStatus,
            @Param("testEnvironment") String testEnvironment,
            @Param("executionEngine") String executionEngine,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("minResponseTime") Double minResponseTime,
            @Param("maxResponseTime") Double maxResponseTime,
            @Param("minTps") Double minTps,
            @Param("maxTps") Double maxTps,
            Pageable pageable);
}