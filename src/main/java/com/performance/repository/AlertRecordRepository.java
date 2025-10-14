package com.performance.repository;

import com.performance.model.AlertRecord;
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
 * 告警记录数据访问层接口
 * 提供告警记录的数据库操作
 */
@Repository
public interface AlertRecordRepository extends JpaRepository<AlertRecord, Long> {
    
    /**
     * 根据执行ID查找告警记录
     */
    List<AlertRecord> findByExecutionId(String executionId);
    
    /**
     * 根据执行ID分页查找告警记录
     */
    Page<AlertRecord> findByExecutionId(String executionId, Pageable pageable);
    
    /**
     * 根据规则ID查找告警记录
     */
    List<AlertRecord> findByRuleId(Long ruleId);
    
    /**
     * 根据告警级别查找记录
     */
    List<AlertRecord> findByAlertLevel(AlertRecord.AlertLevel alertLevel);
    
    /**
     * 根据告警状态查找记录
     */
    List<AlertRecord> findByAlertStatus(AlertRecord.AlertStatus alertStatus);
    
    /**
     * 根据告警级别和状态查找记录
     */
    List<AlertRecord> findByAlertLevelAndAlertStatus(AlertRecord.AlertLevel alertLevel, 
                                                   AlertRecord.AlertStatus alertStatus);
    
    /**
     * 根据指标名称查找告警记录
     */
    List<AlertRecord> findByMetricName(String metricName);
    
    /**
     * 根据节点ID查找告警记录
     */
    List<AlertRecord> findByNodeId(String nodeId);
    
    /**
     * 根据确认人查找告警记录
     */
    List<AlertRecord> findByAcknowledgedBy(String acknowledgedBy);
    
    /**
     * 查找活跃告警（未解决的告警）
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.alertStatus = 'ACTIVE'")
    List<AlertRecord> findActiveAlerts();
    
    /**
     * 分页查找活跃告警
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.alertStatus = 'ACTIVE'")
    Page<AlertRecord> findActiveAlerts(Pageable pageable);
    
    /**
     * 查找高优先级活跃告警
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.alertStatus = 'ACTIVE' " +
           "AND ar.alertLevel IN ('ERROR', 'CRITICAL')")
    List<AlertRecord> findHighPriorityActiveAlerts();
    
    /**
     * 查找指定时间范围内的告警记录
     */
    List<AlertRecord> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找指定时间范围内首次告警的记录
     */
    List<AlertRecord> findByFirstAlertTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找指定时间范围内恢复的告警
     */
    List<AlertRecord> findByRecoveredTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找告警次数大于指定值的记录
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.alertCount > :count")
    List<AlertRecord> findByAlertCountGreaterThan(@Param("count") Integer count);
    
    /**
     * 查找持续时间超过指定分钟数的告警
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.alertStatus = 'ACTIVE' " +
           "AND TIMESTAMPDIFF(MINUTE, ar.firstAlertTime, CURRENT_TIMESTAMP) > :minutes")
    List<AlertRecord> findLongRunningAlerts(@Param("minutes") Integer minutes);
    
    /**
     * 根据告警标题模糊查找
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.alertTitle LIKE %:title%")
    List<AlertRecord> findByAlertTitleContaining(@Param("title") String title);
    
    /**
     * 统计各种告警级别的数量
     */
    @Query("SELECT ar.alertLevel, COUNT(ar) FROM AlertRecord ar GROUP BY ar.alertLevel")
    List<Object[]> countByAlertLevel();
    
    /**
     * 统计各种告警状态的数量
     */
    @Query("SELECT ar.alertStatus, COUNT(ar) FROM AlertRecord ar GROUP BY ar.alertStatus")
    List<Object[]> countByAlertStatus();
    
    /**
     * 统计指定时间范围内的告警数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计活跃告警数量
     */
    @Query("SELECT COUNT(ar) FROM AlertRecord ar WHERE ar.alertStatus = 'ACTIVE'")
    long countActiveAlerts();
    
    /**
     * 统计高优先级活跃告警数量
     */
    @Query("SELECT COUNT(ar) FROM AlertRecord ar WHERE ar.alertStatus = 'ACTIVE' " +
           "AND ar.alertLevel IN ('ERROR', 'CRITICAL')")
    long countHighPriorityActiveAlerts();
    
    /**
     * 查找最近的告警记录
     */
    @Query("SELECT ar FROM AlertRecord ar ORDER BY ar.createdAt DESC")
    Page<AlertRecord> findRecentAlerts(Pageable pageable);
    
    /**
     * 查找最近恢复的告警
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.recoveredTime IS NOT NULL ORDER BY ar.recoveredTime DESC")
    Page<AlertRecord> findRecentlyResolvedAlerts(Pageable pageable);
    
    /**
     * 查找需要关注的告警（高频率或高优先级）
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.alertStatus = 'ACTIVE' " +
           "AND (ar.alertLevel IN ('ERROR', 'CRITICAL') OR ar.alertCount > 5)")
    List<AlertRecord> findCriticalAlerts();
    
    /**
     * 查找特定执行的活跃告警
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.executionId = :executionId AND ar.alertStatus = 'ACTIVE'")
    List<AlertRecord> findActiveAlertsByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 查找指定规则的最新告警
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.ruleId = :ruleId ORDER BY ar.lastAlertTime DESC")
    Optional<AlertRecord> findLatestAlertByRuleId(@Param("ruleId") Long ruleId);
    
    /**
     * 查找未确认的告警
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.acknowledgedTime IS NULL")
    List<AlertRecord> findUnacknowledgedAlerts();
    
    /**
     * 分页查找未确认的告警
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE ar.acknowledgedTime IS NULL")
    Page<AlertRecord> findUnacknowledgedAlerts(Pageable pageable);
    
    /**
     * 更新告警状态
     */
    @Modifying
    @Query("UPDATE AlertRecord ar SET ar.alertStatus = :status, ar.updatedAt = :updatedAt WHERE ar.id = :id")
    int updateAlertStatus(@Param("id") Long id, @Param("status") AlertRecord.AlertStatus status, 
                         @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 确认告警
     */
    @Modifying
    @Query("UPDATE AlertRecord ar SET ar.alertStatus = 'ACKNOWLEDGED', " +
           "ar.acknowledgedTime = :acknowledgedTime, ar.acknowledgedBy = :acknowledgedBy, " +
           "ar.updatedAt = :updatedAt WHERE ar.id = :id")
    int acknowledgeAlert(@Param("id") Long id, @Param("acknowledgedTime") LocalDateTime acknowledgedTime,
                        @Param("acknowledgedBy") String acknowledgedBy, @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 解决告警
     */
    @Modifying
    @Query("UPDATE AlertRecord ar SET ar.alertStatus = 'RESOLVED', " +
           "ar.recoveredTime = :recoveredTime, ar.resolutionNotes = :resolutionNotes, " +
           "ar.updatedAt = :updatedAt WHERE ar.id = :id")
    int resolveAlert(@Param("id") Long id, @Param("recoveredTime") LocalDateTime recoveredTime,
                    @Param("resolutionNotes") String resolutionNotes, @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 批量确认告警
     */
    @Modifying
    @Query("UPDATE AlertRecord ar SET ar.alertStatus = 'ACKNOWLEDGED', " +
           "ar.acknowledgedTime = :acknowledgedTime, ar.acknowledgedBy = :acknowledgedBy, " +
           "ar.updatedAt = :updatedAt WHERE ar.id IN :ids")
    int acknowledgeAlertsBatch(@Param("ids") List<Long> ids, 
                              @Param("acknowledgedTime") LocalDateTime acknowledgedTime,
                              @Param("acknowledgedBy") String acknowledgedBy, 
                              @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 删除指定执行的所有告警记录
     */
    @Modifying
    @Query("DELETE FROM AlertRecord ar WHERE ar.executionId = :executionId")
    void deleteByExecutionId(@Param("executionId") String executionId);
    
    /**
     * 删除指定时间之前首次告警的记录（用于数据清理）
     */
    @Modifying
    @Query("DELETE FROM AlertRecord ar WHERE ar.firstAlertTime < :cutoffTime")
    void deleteByFirstAlertTimeBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 删除指定时间之前的告警记录（用于数据清理）
     */
    @Modifying
    @Query("DELETE FROM AlertRecord ar WHERE ar.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 删除已解决且超过保留期的告警记录
     */
    @Modifying
    @Query("DELETE FROM AlertRecord ar WHERE ar.alertStatus IN ('RESOLVED', 'CLOSED') " +
           "AND ar.recoveredTime < :cutoffTime")
    void deleteResolvedAlertsBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 复杂查询：根据多个条件查找告警记录
     */
    @Query("SELECT ar FROM AlertRecord ar WHERE " +
           "(:executionId IS NULL OR ar.executionId = :executionId) AND " +
           "(:alertLevel IS NULL OR ar.alertLevel = :alertLevel) AND " +
           "(:alertStatus IS NULL OR ar.alertStatus = :alertStatus) AND " +
           "(:metricName IS NULL OR ar.metricName = :metricName) AND " +
           "(:startTime IS NULL OR ar.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR ar.createdAt <= :endTime)")
    Page<AlertRecord> findByMultipleConditions(
            @Param("executionId") String executionId,
            @Param("alertLevel") AlertRecord.AlertLevel alertLevel,
            @Param("alertStatus") AlertRecord.AlertStatus alertStatus,
            @Param("metricName") String metricName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);
}