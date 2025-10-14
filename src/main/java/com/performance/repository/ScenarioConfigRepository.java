package com.performance.repository;

import com.performance.model.ScenarioConfig;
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
 * 场景配置Repository接口
 * 提供场景配置的数据访问功能
 */
@Repository
public interface ScenarioConfigRepository extends JpaRepository<ScenarioConfig, Long> {
    
    /**
     * 根据配置编号查找场景配置
     */
    Optional<ScenarioConfig> findByConfigCode(String configCode);
    
    /**
     * 根据配置名称查找场景配置
     */
    List<ScenarioConfig> findByNameContainingIgnoreCase(String name);
    
    /**
     * 根据项目ID查找场景配置
     */
    List<ScenarioConfig> findByProjectId(Long projectId);
    
    /**
     * 根据项目ID分页查询场景配置
     */
    Page<ScenarioConfig> findByProjectId(Long projectId, Pageable pageable);
    
    /**
     * 根据场景ID查找配置
     */
    List<ScenarioConfig> findByScenarioId(Long scenarioId);
    
    /**
     * 根据创建人查找场景配置
     */
    List<ScenarioConfig> findByCreator(String creator);
    
    /**
     * 根据配置状态查找场景配置
     */
    List<ScenarioConfig> findByStatus(ScenarioConfig.ConfigStatus status);
    
    /**
     * 根据场景类型查找配置
     */
    List<ScenarioConfig> findByType(ScenarioConfig.ScenarioType type);
    
    /**
     * 根据优先级查找配置
     */
    List<ScenarioConfig> findByPriority(Integer priority);
    
    /**
     * 查找模板配置
     */
    List<ScenarioConfig> findByIsTemplateTrue();
    
    /**
     * 根据父配置ID查找子配置
     */
    List<ScenarioConfig> findByParentConfigId(Long parentConfigId);
    
    /**
     * 根据目标环境查找配置
     */
    List<ScenarioConfig> findByTargetEnvironment(String targetEnvironment);
    
    /**
     * 根据并发用户数范围查找配置
     */
    List<ScenarioConfig> findByConcurrentUsersBetween(Integer minUsers, Integer maxUsers);
    
    /**
     * 根据测试持续时间范围查找配置
     */
    List<ScenarioConfig> findByDurationMinutesBetween(Integer minDuration, Integer maxDuration);
    
    /**
     * 根据创建时间范围查找配置
     */
    List<ScenarioConfig> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据多个条件查询场景配置
     */
    @Query("SELECT sc FROM ScenarioConfig sc WHERE " +
           "(:projectId IS NULL OR sc.project.id = :projectId) AND " +
           "(:creator IS NULL OR sc.creator = :creator) AND " +
           "(:status IS NULL OR sc.status = :status) AND " +
           "(:type IS NULL OR sc.type = :type) AND " +
           "(:targetEnvironment IS NULL OR sc.targetEnvironment = :targetEnvironment)")
    Page<ScenarioConfig> findByMultipleConditions(
            @Param("projectId") Long projectId,
            @Param("creator") String creator,
            @Param("status") ScenarioConfig.ConfigStatus status,
            @Param("type") ScenarioConfig.ScenarioType type,
            @Param("targetEnvironment") String targetEnvironment,
            Pageable pageable);
    
    /**
     * 根据名称和项目ID查找配置
     */
    @Query("SELECT sc FROM ScenarioConfig sc WHERE " +
           "sc.name LIKE %:name% AND " +
           "(:projectId IS NULL OR sc.project.id = :projectId)")
    List<ScenarioConfig> findByNameAndProject(@Param("name") String name, @Param("projectId") Long projectId);
    
    /**
     * 根据标签查找配置
     */
    @Query("SELECT sc FROM ScenarioConfig sc WHERE sc.tags LIKE %:tag%")
    List<ScenarioConfig> findByTag(@Param("tag") String tag);
    
    /**
     * 查找最近创建的配置
     */
    @Query("SELECT sc FROM ScenarioConfig sc ORDER BY sc.createdAt DESC")
    Page<ScenarioConfig> findRecentConfigs(Pageable pageable);
    
    /**
     * 查找最近更新的配置
     */
    @Query("SELECT sc FROM ScenarioConfig sc ORDER BY sc.updatedAt DESC")
    Page<ScenarioConfig> findRecentlyUpdatedConfigs(Pageable pageable);
    
    /**
     * 查找最常用的配置（按执行次数排序）
     */
    @Query("SELECT sc FROM ScenarioConfig sc ORDER BY sc.executionCount DESC")
    Page<ScenarioConfig> findMostUsedConfigs(Pageable pageable);
    
    /**
     * 统计指定项目的配置数量
     */
    long countByProjectId(Long projectId);
    
    /**
     * 统计指定状态的配置数量
     */
    long countByStatus(ScenarioConfig.ConfigStatus status);
    
    /**
     * 统计指定创建人的配置数量
     */
    long countByCreator(String creator);
    
    /**
     * 统计模板配置数量
     */
    long countByIsTemplateTrue();
    
    /**
     * 检查配置编号是否存在
     */
    boolean existsByConfigCode(String configCode);
    
    /**
     * 检查指定项目下的配置名称是否存在
     */
    boolean existsByNameAndProjectId(String name, Long projectId);
    
    /**
     * 删除指定项目的所有配置
     */
    void deleteByProjectId(Long projectId);
    
    /**
     * 删除指定创建人的所有配置
     */
    void deleteByCreator(String creator);
    
    /**
     * 查找需要清理的过期配置
     */
    @Query("SELECT sc FROM ScenarioConfig sc WHERE " +
           "sc.status = :status AND " +
           "sc.updatedAt < :cutoffTime")
    List<ScenarioConfig> findExpiredConfigs(
            @Param("status") ScenarioConfig.ConfigStatus status,
            @Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 根据负载配置查找相似配置
     */
    @Query("SELECT sc FROM ScenarioConfig sc WHERE " +
           "sc.concurrentUsers BETWEEN :minUsers AND :maxUsers AND " +
           "sc.durationMinutes BETWEEN :minDuration AND :maxDuration AND " +
           "sc.targetEnvironment = :environment")
    List<ScenarioConfig> findSimilarConfigs(
            @Param("minUsers") Integer minUsers,
            @Param("maxUsers") Integer maxUsers,
            @Param("minDuration") Integer minDuration,
            @Param("maxDuration") Integer maxDuration,
            @Param("environment") String environment);
    
    /**
     * 查找配置统计信息
     */
    @Query("SELECT new map(" +
           "sc.status as status, " +
           "COUNT(sc) as count, " +
           "AVG(sc.concurrentUsers) as avgUsers, " +
           "AVG(sc.durationMinutes) as avgDuration) " +
           "FROM ScenarioConfig sc " +
           "WHERE (:projectId IS NULL OR sc.project.id = :projectId) " +
           "GROUP BY sc.status")
    List<Object[]> getConfigStatistics(@Param("projectId") Long projectId);
}