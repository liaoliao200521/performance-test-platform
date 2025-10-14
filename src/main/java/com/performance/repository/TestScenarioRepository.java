package com.performance.repository;

import com.performance.model.TestScenario;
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
 * 测试场景Repository接口
 * 提供测试场景的数据访问功能
 */
@Repository
public interface TestScenarioRepository extends JpaRepository<TestScenario, Long> {
    
    /**
     * 根据场景名称查找测试场景
     */
    List<TestScenario> findByNameContainingIgnoreCase(String name);
    
    /**
     * 根据项目ID查找测试场景
     */
    @Query("SELECT ts FROM TestScenario ts WHERE ts.project.id = :projectId")
    List<TestScenario> findByProjectId(@Param("projectId") Long projectId);
    
    /**
     * 根据项目ID分页查询测试场景
     */
    @Query("SELECT ts FROM TestScenario ts WHERE ts.project.id = :projectId")
    Page<TestScenario> findByProjectId(@Param("projectId") Long projectId, Pageable pageable);
    
    /**
     * 根据分类查找测试场景
     */
    List<TestScenario> findByCategory(String category);
    
    /**
     * 根据风险等级查找测试场景
     */
    List<TestScenario> findByRiskLevel(String riskLevel);
    
    /**
     * 根据优先级查找测试场景
     */
    List<TestScenario> findByPriority(Integer priority);
    
    /**
     * 根据启用状态查找测试场景
     */
    List<TestScenario> findByEnabled(Boolean enabled);
    
    /**
     * 根据创建人查找测试场景
     */
    List<TestScenario> findByCreator(String creator);
    
    /**
     * 根据创建时间范围查找测试场景
     */
    List<TestScenario> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据多个条件查询测试场景
     */
    @Query("SELECT ts FROM TestScenario ts WHERE " +
           "(:projectId IS NULL OR ts.project.id = :projectId) AND " +
           "(:category IS NULL OR ts.category = :category) AND " +
           "(:riskLevel IS NULL OR ts.riskLevel = :riskLevel) AND " +
           "(:enabled IS NULL OR ts.enabled = :enabled)")
    Page<TestScenario> findByMultipleConditions(
            @Param("projectId") Long projectId,
            @Param("category") String category,
            @Param("riskLevel") String riskLevel,
            @Param("enabled") Boolean enabled,
            Pageable pageable);
    
    /**
     * 根据名称和项目ID查找测试场景
     */
    @Query("SELECT ts FROM TestScenario ts WHERE " +
           "ts.name LIKE %:name% AND " +
           "(:projectId IS NULL OR ts.project.id = :projectId)")
    List<TestScenario> findByNameAndProject(@Param("name") String name, @Param("projectId") Long projectId);
    
    /**
     * 查找最近创建的测试场景
     */
    @Query("SELECT ts FROM TestScenario ts ORDER BY ts.createdAt DESC")
    Page<TestScenario> findRecentScenarios(Pageable pageable);
    
    /**
     * 查找最近更新的测试场景
     */
    @Query("SELECT ts FROM TestScenario ts ORDER BY ts.updatedAt DESC")
    Page<TestScenario> findRecentlyUpdatedScenarios(Pageable pageable);
    
    /**
     * 统计指定项目的测试场景数量
     */
    @Query("SELECT COUNT(ts) FROM TestScenario ts WHERE ts.project.id = :projectId")
    long countByProjectId(@Param("projectId") Long projectId);
    
    /**
     * 统计指定分类的测试场景数量
     */
    long countByCategory(String category);
    
    /**
     * 统计指定风险等级的测试场景数量
     */
    long countByRiskLevel(String riskLevel);
    
    /**
     * 统计启用的测试场景数量
     */
    long countByEnabledTrue();
    
    /**
     * 按分类分组统计测试场景数量
     */
    @Query("SELECT ts.category, COUNT(ts) FROM TestScenario ts GROUP BY ts.category")
    List<Object[]> countByCategoryGrouped();
    
    /**
     * 按风险等级分组统计测试场景数量
     */
    @Query("SELECT ts.riskLevel, COUNT(ts) FROM TestScenario ts GROUP BY ts.riskLevel")
    List<Object[]> countByRiskLevelGrouped();
    
    /**
     * 删除指定项目的所有测试场景
     */
    @Query("DELETE FROM TestScenario ts WHERE ts.project.id = :projectId")
    void deleteByProjectId(@Param("projectId") Long projectId);
}