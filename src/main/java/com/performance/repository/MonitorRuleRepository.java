package com.performance.repository;

import com.performance.model.MonitorRule;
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
 * 监控规则数据访问层接口
 * 提供监控规则的数据库操作
 */
@Repository
public interface MonitorRuleRepository extends JpaRepository<MonitorRule, Long> {
    
    /**
     * 根据规则名称查找监控规则
     */
    Optional<MonitorRule> findByRuleName(String ruleName);
    
    /**
     * 检查规则名称是否存在
     */
    boolean existsByRuleName(String ruleName);
    
    /**
     * 根据监控配置ID查找规则
     */
    List<MonitorRule> findByMonitorConfigId(Long monitorConfigId);
    
    /**
     * 根据监控配置ID分页查找规则
     */
    Page<MonitorRule> findByMonitorConfigId(Long monitorConfigId, Pageable pageable);
    
    /**
     * 根据规则类型查找规则
     */
    List<MonitorRule> findByRuleType(MonitorRule.RuleType ruleType);
    
    /**
     * 根据指标名称查找规则
     */
    List<MonitorRule> findByMetricName(String metricName);
    
    /**
     * 根据告警级别查找规则
     */
    List<MonitorRule> findByAlertLevel(MonitorRule.AlertLevel alertLevel);
    
    /**
     * 查找已启用的规则
     */
    List<MonitorRule> findByEnabled(Boolean enabled);
    
    /**
     * 根据监控配置ID和启用状态查找规则
     */
    List<MonitorRule> findByMonitorConfigIdAndEnabled(Long monitorConfigId, Boolean enabled);
    
    /**
     * 根据指标名称和启用状态查找规则
     */
    List<MonitorRule> findByMetricNameAndEnabled(String metricName, Boolean enabled);
    
    /**
     * 根据比较操作符查找规则
     */
    List<MonitorRule> findByOperator(MonitorRule.ComparisonOperator operator);
    
    /**
     * 查找阈值在指定范围内的规则
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.thresholdValue BETWEEN :minThreshold AND :maxThreshold")
    List<MonitorRule> findByThresholdValueBetween(@Param("minThreshold") Double minThreshold, 
                                                 @Param("maxThreshold") Double maxThreshold);
    
    /**
     * 查找持续时间大于指定值的规则
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.durationSeconds > :seconds")
    List<MonitorRule> findByDurationSecondsGreaterThan(@Param("seconds") Integer seconds);
    
    /**
     * 查找静默时间小于指定值的规则
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.silenceMinutes < :minutes")
    List<MonitorRule> findBySilenceMinutesLessThan(@Param("minutes") Integer minutes);
    
    /**
     * 根据规则名称模糊查找
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.ruleName LIKE %:name%")
    List<MonitorRule> findByRuleNameContaining(@Param("name") String name);
    
    /**
     * 根据描述模糊查找
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.description LIKE %:description%")
    List<MonitorRule> findByDescriptionContaining(@Param("description") String description);
    
    /**
     * 查找指定时间范围内创建的规则
     */
    List<MonitorRule> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计各种规则类型的数量
     */
    @Query("SELECT mr.ruleType, COUNT(mr) FROM MonitorRule mr GROUP BY mr.ruleType")
    List<Object[]> countByRuleType();
    
    /**
     * 统计各种告警级别的数量
     */
    @Query("SELECT mr.alertLevel, COUNT(mr) FROM MonitorRule mr GROUP BY mr.alertLevel")
    List<Object[]> countByAlertLevel();
    
    /**
     * 统计启用和禁用的规则数量
     */
    @Query("SELECT mr.enabled, COUNT(mr) FROM MonitorRule mr GROUP BY mr.enabled")
    List<Object[]> countByEnabled();
    
    /**
     * 查找最近创建的规则
     */
    @Query("SELECT mr FROM MonitorRule mr ORDER BY mr.createdAt DESC")
    Page<MonitorRule> findRecentRules(Pageable pageable);
    
    /**
     * 查找最近更新的规则
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.updatedAt IS NOT NULL ORDER BY mr.updatedAt DESC")
    Page<MonitorRule> findRecentlyUpdatedRules(Pageable pageable);
    
    /**
     * 查找高优先级告警规则（ERROR和CRITICAL级别）
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.alertLevel IN ('ERROR', 'CRITICAL') AND mr.enabled = true")
    List<MonitorRule> findHighPriorityRules();
    
    /**
     * 查找特定监控配置下的高优先级规则
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.monitorConfig.id = :configId " +
           "AND mr.alertLevel IN ('ERROR', 'CRITICAL') AND mr.enabled = true")
    List<MonitorRule> findHighPriorityRulesByConfigId(@Param("configId") Long configId);
    
    /**
     * 更新规则的启用状态
     */
    @Modifying
    @Query("UPDATE MonitorRule mr SET mr.enabled = :enabled, mr.updatedAt = :updatedAt WHERE mr.id = :id")
    int updateEnabledStatus(@Param("id") Long id, @Param("enabled") Boolean enabled, 
                           @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 批量更新规则的启用状态
     */
    @Modifying
    @Query("UPDATE MonitorRule mr SET mr.enabled = :enabled, mr.updatedAt = :updatedAt WHERE mr.id IN :ids")
    int updateEnabledStatusBatch(@Param("ids") List<Long> ids, @Param("enabled") Boolean enabled, 
                                @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 更新规则的阈值
     */
    @Modifying
    @Query("UPDATE MonitorRule mr SET mr.thresholdValue = :thresholdValue, mr.updatedAt = :updatedAt WHERE mr.id = :id")
    int updateThresholdValue(@Param("id") Long id, @Param("thresholdValue") Double thresholdValue, 
                            @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 更新规则的告警级别
     */
    @Modifying
    @Query("UPDATE MonitorRule mr SET mr.alertLevel = :alertLevel, mr.updatedAt = :updatedAt WHERE mr.id = :id")
    int updateAlertLevel(@Param("id") Long id, @Param("alertLevel") MonitorRule.AlertLevel alertLevel, 
                        @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 删除指定监控配置的所有规则
     */
    @Modifying
    @Query("DELETE FROM MonitorRule mr WHERE mr.monitorConfig.id = :configId")
    void deleteByMonitorConfigId(@Param("configId") Long configId);
    
    /**
     * 删除指定时间之前创建的规则
     */
    @Modifying
    @Query("DELETE FROM MonitorRule mr WHERE mr.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 复杂查询：根据多个条件查找规则
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE " +
           "(:ruleType IS NULL OR mr.ruleType = :ruleType) AND " +
           "(:alertLevel IS NULL OR mr.alertLevel = :alertLevel) AND " +
           "(:enabled IS NULL OR mr.enabled = :enabled) AND " +
           "(:metricName IS NULL OR mr.metricName = :metricName) AND " +
           "(:configId IS NULL OR mr.monitorConfig.id = :configId)")
    Page<MonitorRule> findByMultipleConditions(
            @Param("ruleType") MonitorRule.RuleType ruleType,
            @Param("alertLevel") MonitorRule.AlertLevel alertLevel,
            @Param("enabled") Boolean enabled,
            @Param("metricName") String metricName,
            @Param("configId") Long configId,
            Pageable pageable);
    
    /**
     * 查找需要评估的规则（针对特定指标）
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.metricName = :metricName AND mr.enabled = true")
    List<MonitorRule> findRulesForEvaluation(@Param("metricName") String metricName);
    
    /**
     * 查找具有自定义告警消息的规则
     */
    @Query("SELECT mr FROM MonitorRule mr WHERE mr.alertMessage IS NOT NULL AND mr.alertMessage != ''")
    List<MonitorRule> findRulesWithCustomAlertMessage();
}