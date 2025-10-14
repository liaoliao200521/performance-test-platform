package com.performance.repository;

import com.performance.model.MonitorConfig;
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
 * 监控配置数据访问层接口
 * 提供监控配置的数据库操作
 */
@Repository
public interface MonitorConfigRepository extends JpaRepository<MonitorConfig, Long> {
    
    /**
     * 根据配置名称查找监控配置
     */
    Optional<MonitorConfig> findByConfigName(String configName);
    
    /**
     * 检查配置名称是否存在
     */
    boolean existsByConfigName(String configName);
    
    /**
     * 根据监控类型查找配置
     */
    List<MonitorConfig> findByMonitorType(MonitorConfig.MonitorType monitorType);
    
    /**
     * 查找已启用的监控配置
     */
    List<MonitorConfig> findByEnabled(Boolean enabled);
    
    /**
     * 根据监控类型和启用状态查找配置
     */
    List<MonitorConfig> findByMonitorTypeAndEnabled(MonitorConfig.MonitorType monitorType, Boolean enabled);
    
    /**
     * 根据创建者查找配置
     */
    List<MonitorConfig> findByCreatedBy(String createdBy);
    
    /**
     * 分页查找启用的监控配置
     */
    Page<MonitorConfig> findByEnabled(Boolean enabled, Pageable pageable);
    
    /**
     * 根据配置名称模糊查找
     */
    @Query("SELECT mc FROM MonitorConfig mc WHERE mc.configName LIKE %:name%")
    List<MonitorConfig> findByConfigNameContaining(@Param("name") String name);
    
    /**
     * 根据描述模糊查找
     */
    @Query("SELECT mc FROM MonitorConfig mc WHERE mc.description LIKE %:description%")
    List<MonitorConfig> findByDescriptionContaining(@Param("description") String description);
    
    /**
     * 查找指定时间范围内创建的配置
     */
    List<MonitorConfig> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找指定采集间隔范围内的配置
     */
    @Query("SELECT mc FROM MonitorConfig mc WHERE mc.collectionInterval BETWEEN :minInterval AND :maxInterval")
    List<MonitorConfig> findByCollectionIntervalBetween(@Param("minInterval") Integer minInterval, 
                                                       @Param("maxInterval") Integer maxInterval);
    
    /**
     * 查找数据保留天数小于指定值的配置
     */
    @Query("SELECT mc FROM MonitorConfig mc WHERE mc.retentionDays < :days")
    List<MonitorConfig> findByRetentionDaysLessThan(@Param("days") Integer days);
    
    /**
     * 统计各种监控类型的配置数量
     */
    @Query("SELECT mc.monitorType, COUNT(mc) FROM MonitorConfig mc GROUP BY mc.monitorType")
    List<Object[]> countByMonitorType();
    
    /**
     * 统计启用和禁用的配置数量
     */
    @Query("SELECT mc.enabled, COUNT(mc) FROM MonitorConfig mc GROUP BY mc.enabled")
    List<Object[]> countByEnabled();
    
    /**
     * 查找最近创建的配置
     */
    @Query("SELECT mc FROM MonitorConfig mc ORDER BY mc.createdAt DESC")
    Page<MonitorConfig> findRecentConfigs(Pageable pageable);
    
    /**
     * 查找最近更新的配置
     */
    @Query("SELECT mc FROM MonitorConfig mc WHERE mc.updatedAt IS NOT NULL ORDER BY mc.updatedAt DESC")
    Page<MonitorConfig> findRecentlyUpdatedConfigs(Pageable pageable);
    
    /**
     * 更新配置的启用状态
     */
    @Modifying
    @Query("UPDATE MonitorConfig mc SET mc.enabled = :enabled, mc.updatedAt = :updatedAt WHERE mc.id = :id")
    int updateEnabledStatus(@Param("id") Long id, @Param("enabled") Boolean enabled, 
                           @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 批量更新配置的启用状态
     */
    @Modifying
    @Query("UPDATE MonitorConfig mc SET mc.enabled = :enabled, mc.updatedAt = :updatedAt WHERE mc.id IN :ids")
    int updateEnabledStatusBatch(@Param("ids") List<Long> ids, @Param("enabled") Boolean enabled, 
                                @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 更新配置的采集间隔
     */
    @Modifying
    @Query("UPDATE MonitorConfig mc SET mc.collectionInterval = :interval, mc.updatedAt = :updatedAt WHERE mc.id = :id")
    int updateCollectionInterval(@Param("id") Long id, @Param("interval") Integer interval, 
                                @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 删除指定创建者的所有配置
     */
    @Modifying
    @Query("DELETE FROM MonitorConfig mc WHERE mc.createdBy = :createdBy")
    void deleteByCreatedBy(@Param("createdBy") String createdBy);
    
    /**
     * 删除指定时间之前创建的配置
     */
    @Modifying
    @Query("DELETE FROM MonitorConfig mc WHERE mc.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 查找具有告警规则的配置
     */
    @Query("SELECT mc FROM MonitorConfig mc WHERE mc.alertRules IS NOT NULL AND mc.alertRules != ''")
    List<MonitorConfig> findConfigsWithAlertRules();
    
    /**
     * 查找具有阈值配置的配置
     */
    @Query("SELECT mc FROM MonitorConfig mc WHERE mc.thresholds IS NOT NULL AND mc.thresholds != ''")
    List<MonitorConfig> findConfigsWithThresholds();
    
    /**
     * 复杂查询：根据多个条件查找配置
     */
    @Query("SELECT mc FROM MonitorConfig mc WHERE " +
           "(:monitorType IS NULL OR mc.monitorType = :monitorType) AND " +
           "(:enabled IS NULL OR mc.enabled = :enabled) AND " +
           "(:createdBy IS NULL OR mc.createdBy = :createdBy) AND " +
           "(:configName IS NULL OR mc.configName LIKE %:configName%)")
    Page<MonitorConfig> findByMultipleConditions(
            @Param("monitorType") MonitorConfig.MonitorType monitorType,
            @Param("enabled") Boolean enabled,
            @Param("createdBy") String createdBy,
            @Param("configName") String configName,
            Pageable pageable);
    
    /**
     * 查找需要清理数据的配置（超过保留期限）
     */
    @Query("SELECT mc FROM MonitorConfig mc WHERE mc.retentionDays > 0 AND " +
           "mc.createdAt < :cutoffTime")
    List<MonitorConfig> findConfigsForDataCleanup(@Param("cutoffTime") LocalDateTime cutoffTime);
}