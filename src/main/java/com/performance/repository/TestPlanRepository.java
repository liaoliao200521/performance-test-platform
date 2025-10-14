package com.performance.repository;

import com.performance.model.TestPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 测试计划Repository接口
 * 提供测试计划的数据访问功能
 */
@Repository
public interface TestPlanRepository extends JpaRepository<TestPlan, Long> {
    
    /**
     * 根据状态查找测试计划
     */
    List<TestPlan> findByStatus(TestPlan.TestStatus status);
    
    /**
     * 根据执行人查找测试计划
     */
    List<TestPlan> findByExecutor(String executor);
    
    /**
     * 根据项目ID查找测试计划
     */
    @Query("SELECT tp FROM TestPlan tp WHERE tp.project.id = :projectId")
    List<TestPlan> findByProjectId(@Param("projectId") Long projectId);
    
    /**
     * 根据测试场景ID查找测试计划
     */
    @Query("SELECT tp FROM TestPlan tp WHERE tp.scenario.id = :scenarioId")
    List<TestPlan> findByScenarioId(@Param("scenarioId") Long scenarioId);
    
    /**
     * 根据场景配置ID查找测试计划
     */
    @Query("SELECT tp FROM TestPlan tp WHERE tp.scenarioConfig.id = :scenarioConfigId")
    List<TestPlan> findByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
}