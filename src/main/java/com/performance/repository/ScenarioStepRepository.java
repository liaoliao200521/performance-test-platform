package com.performance.repository;

import com.performance.model.ScenarioStep;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 场景步骤Repository接口
 * 提供场景步骤的数据访问功能
 */
@Repository
public interface ScenarioStepRepository extends JpaRepository<ScenarioStep, Long> {
    
    /**
     * 根据场景配置ID查找所有步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId")
    List<ScenarioStep> findByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 根据场景配置ID查找所有步骤，按步骤顺序排序
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId ORDER BY s.stepOrder")
    List<ScenarioStep> findByScenarioConfigIdOrderByStepOrder(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 根据场景配置ID分页查询步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId")
    Page<ScenarioStep> findByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId, Pageable pageable);
    
    /**
     * 根据步骤名称查找步骤
     */
    List<ScenarioStep> findByNameContainingIgnoreCase(String name);
    
    /**
     * 根据步骤类型查找步骤
     */
    List<ScenarioStep> findByType(ScenarioStep.StepType type);
    
    /**
     * 根据步骤状态查找步骤
     */
    List<ScenarioStep> findByStatus(ScenarioStep.StepStatus status);
    
    /**
     * 根据HTTP方法查找步骤
     */
    List<ScenarioStep> findByHttpMethod(String httpMethod);
    
    /**
     * 根据期望状态码查找步骤
     */
    List<ScenarioStep> findByExpectedStatusCode(Integer expectedStatusCode);
    
    /**
     * 根据权重查找步骤
     */
    List<ScenarioStep> findByWeight(Integer weight);
    
    /**
     * 根据权重范围查找步骤
     */
    List<ScenarioStep> findByWeightBetween(Integer minWeight, Integer maxWeight);
    
    /**
     * 根据场景配置ID和步骤顺序查找步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.stepOrder = :stepOrder")
    Optional<ScenarioStep> findByScenarioConfigIdAndStepOrder(@Param("scenarioConfigId") Long scenarioConfigId, @Param("stepOrder") Integer stepOrder);
    
    /**
     * 根据场景配置ID和步骤名称查找步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.name = :name")
    Optional<ScenarioStep> findByScenarioConfigIdAndName(@Param("scenarioConfigId") Long scenarioConfigId, @Param("name") String name);
    
    /**
     * 查找指定场景配置的激活步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.status = :status ORDER BY s.stepOrder")
    List<ScenarioStep> findByScenarioConfigIdAndStatusOrderByStepOrder(
            @Param("scenarioConfigId") Long scenarioConfigId, @Param("status") ScenarioStep.StepStatus status);
    
    /**
     * 根据场景配置ID和步骤类型查找步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.type = :type")
    List<ScenarioStep> findByScenarioConfigIdAndType(@Param("scenarioConfigId") Long scenarioConfigId, @Param("type") ScenarioStep.StepType type);
    
    /**
     * 查找指定场景配置的最大步骤顺序
     */
    @Query("SELECT MAX(s.stepOrder) FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId")
    Integer findMaxStepOrderByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 查找指定场景配置的最小步骤顺序
     */
    @Query("SELECT MIN(s.stepOrder) FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId")
    Integer findMinStepOrderByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 根据URL关键字查找步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.requestUrl LIKE %:urlKeyword%")
    List<ScenarioStep> findByRequestUrlContaining(@Param("urlKeyword") String urlKeyword);
    
    /**
     * 根据多个条件查询步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE " +
           "s.scenarioConfig.id = :scenarioConfigId AND " +
           "(:type IS NULL OR s.type = :type) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:httpMethod IS NULL OR s.httpMethod = :httpMethod)")
    List<ScenarioStep> findByMultipleConditions(
            @Param("scenarioConfigId") Long scenarioConfigId,
            @Param("type") ScenarioStep.StepType type,
            @Param("status") ScenarioStep.StepStatus status,
            @Param("httpMethod") String httpMethod);
    
    /**
     * 根据标签查找步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.tags LIKE %:tag%")
    List<ScenarioStep> findByTag(@Param("tag") String tag);
    
    /**
     * 查找包含前置脚本的步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.preScript IS NOT NULL AND s.preScript != ''")
    List<ScenarioStep> findStepsWithPreScript();
    
    /**
     * 查找包含后置脚本的步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.postScript IS NOT NULL AND s.postScript != ''")
    List<ScenarioStep> findStepsWithPostScript();
    
    /**
     * 查找启用监控的步骤
     */
    List<ScenarioStep> findByEnableMonitoringTrue();
    
    /**
     * 查找失败时跳过的步骤
     */
    List<ScenarioStep> findBySkipOnFailureTrue();
    
    /**
     * 查找失败时停止的步骤
     */
    List<ScenarioStep> findByStopOnFailureTrue();
    
    /**
     * 统计指定场景配置的步骤数量
     */
    @Query("SELECT COUNT(s) FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId")
    long countByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 统计指定状态的步骤数量
     */
    long countByStatus(ScenarioStep.StepStatus status);
    
    /**
     * 统计指定类型的步骤数量
     */
    long countByType(ScenarioStep.StepType type);
    
    /**
     * 统计指定场景配置的激活步骤数量
     */
    @Query("SELECT COUNT(s) FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.status = :status")
    long countByScenarioConfigIdAndStatus(@Param("scenarioConfigId") Long scenarioConfigId, @Param("status") ScenarioStep.StepStatus status);
    
    /**
     * 检查步骤顺序是否存在
     */
    @Query("SELECT COUNT(s) > 0 FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.stepOrder = :stepOrder")
    boolean existsByScenarioConfigIdAndStepOrder(@Param("scenarioConfigId") Long scenarioConfigId, @Param("stepOrder") Integer stepOrder);
    
    /**
     * 检查步骤名称是否存在
     */
    @Query("SELECT COUNT(s) > 0 FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.name = :name")
    boolean existsByScenarioConfigIdAndName(@Param("scenarioConfigId") Long scenarioConfigId, @Param("name") String name);
    
    /**
     * 删除指定场景配置的所有步骤
     */
    @Query("DELETE FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId")
    void deleteByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 删除指定步骤顺序之后的所有步骤
     */
    @Query("DELETE FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.stepOrder > :stepOrder")
    void deleteByScenarioConfigIdAndStepOrderGreaterThan(
            @Param("scenarioConfigId") Long scenarioConfigId,
            @Param("stepOrder") Integer stepOrder);
    
    /**
     * 查找步骤类型统计信息
     */
    @Query("SELECT s.type, COUNT(s) FROM ScenarioStep s " +
           "WHERE (:scenarioConfigId IS NULL OR s.scenarioConfig.id = :scenarioConfigId) " +
           "GROUP BY s.type")
    List<Object[]> getStepTypeStatistics(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 查找步骤状态统计信息
     */
    @Query("SELECT s.status, COUNT(s) FROM ScenarioStep s " +
           "WHERE (:scenarioConfigId IS NULL OR s.scenarioConfig.id = :scenarioConfigId) " +
           "GROUP BY s.status")
    List<Object[]> getStepStatusStatistics(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 查找HTTP方法统计信息
     */
    @Query("SELECT s.httpMethod, COUNT(s) FROM ScenarioStep s " +
           "WHERE s.httpMethod IS NOT NULL AND " +
           "(:scenarioConfigId IS NULL OR s.scenarioConfig.id = :scenarioConfigId) " +
           "GROUP BY s.httpMethod")
    List<Object[]> getHttpMethodStatistics(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 批量更新步骤状态
     */
    @Query("UPDATE ScenarioStep s SET s.status = :newStatus " +
           "WHERE s.scenarioConfig.id = :scenarioConfigId AND s.status = :oldStatus")
    int updateStepStatusBatch(
            @Param("scenarioConfigId") Long scenarioConfigId,
            @Param("oldStatus") ScenarioStep.StepStatus oldStatus,
            @Param("newStatus") ScenarioStep.StepStatus newStatus);
    
    /**
     * 查找大于指定步骤顺序的所有步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.stepOrder > :stepOrder ORDER BY s.stepOrder")
    List<ScenarioStep> findByScenarioConfigIdAndStepOrderGreaterThanOrderByStepOrder(
            @Param("scenarioConfigId") Long scenarioConfigId, @Param("stepOrder") Integer stepOrder);
    
    /**
     * 查找小于指定步骤顺序的所有步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.stepOrder < :stepOrder ORDER BY s.stepOrder")
    List<ScenarioStep> findByScenarioConfigIdAndStepOrderLessThanOrderByStepOrder(
            @Param("scenarioConfigId") Long scenarioConfigId, @Param("stepOrder") Integer stepOrder);
    
    /**
     * 查找步骤顺序范围内的所有步骤
     */
    @Query("SELECT s FROM ScenarioStep s WHERE s.scenarioConfig.id = :scenarioConfigId AND s.stepOrder BETWEEN :startOrder AND :endOrder ORDER BY s.stepOrder")
    List<ScenarioStep> findByScenarioConfigIdAndStepOrderBetweenOrderByStepOrder(
            @Param("scenarioConfigId") Long scenarioConfigId, @Param("startOrder") Integer startOrder, @Param("endOrder") Integer endOrder);
}