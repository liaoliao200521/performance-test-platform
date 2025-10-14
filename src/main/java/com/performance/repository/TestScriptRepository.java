package com.performance.repository;

import com.performance.model.TestScript;
import com.performance.model.TestScript.ScriptStatus;
import com.performance.model.TestScript.ScriptType;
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
 * 测试脚本管理Repository接口
 */
@Repository
public interface TestScriptRepository extends JpaRepository<TestScript, Long> {
    
    /**
     * 根据脚本编号查找脚本
     */
    Optional<TestScript> findByScriptCode(String scriptCode);
    
    /**
     * 根据项目ID查找脚本列表
     */
    List<TestScript> findByProjectIdOrderByCreatedAtDesc(Long projectId);
    
    /**
     * 根据脚本状态查找脚本列表
     */
    List<TestScript> findByStatusOrderByCreatedAtDesc(ScriptStatus status);
    
    /**
     * 根据脚本类型查找脚本列表
     */
    List<TestScript> findByTypeOrderByCreatedAtDesc(ScriptType type);
    
    /**
     * 根据创建人查找脚本列表
     */
    List<TestScript> findByCreatorOrderByCreatedAtDesc(String creator);
    
    /**
     * 根据维护人查找脚本列表
     */
    List<TestScript> findByMaintainerOrderByCreatedAtDesc(String maintainer);
    
    /**
     * 根据分类查找脚本列表
     */
    List<TestScript> findByCategoryOrderByCreatedAtDesc(String category);
    
    /**
     * 根据压测引擎查找脚本列表
     */
    List<TestScript> findByLoadTestEngineOrderByCreatedAtDesc(LoadTestEngine loadTestEngine);
    
    /**
     * 查找模板脚本
     */
    List<TestScript> findByIsTemplateOrderByCreatedAtDesc(Boolean isTemplate);
    
    /**
     * 根据父脚本查找子脚本
     */
    List<TestScript> findByParentScriptOrderByVersionDesc(TestScript parentScript);
    
    /**
     * 根据模板脚本查找基于该模板的脚本
     */
    List<TestScript> findByTemplateScriptOrderByCreatedAtDesc(TestScript templateScript);
    
    /**
     * 根据多个条件查询脚本（支持分页）
     */
    @Query("SELECT s FROM TestScript s WHERE " +
           "(:projectId IS NULL OR s.project.id = :projectId) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:type IS NULL OR s.type = :type) AND " +
           "(:creator IS NULL OR s.creator LIKE %:creator%) AND " +
           "(:maintainer IS NULL OR s.maintainer LIKE %:maintainer%) AND " +
           "(:category IS NULL OR s.category LIKE %:category%) AND " +
           "(:loadTestEngine IS NULL OR s.loadTestEngine = :loadTestEngine) AND " +
           "(:isTemplate IS NULL OR s.isTemplate = :isTemplate) " +
           "ORDER BY s.createdAt DESC")
    Page<TestScript> findByConditions(
            @Param("projectId") Long projectId,
            @Param("status") ScriptStatus status,
            @Param("type") ScriptType type,
            @Param("creator") String creator,
            @Param("maintainer") String maintainer,
            @Param("category") String category,
            @Param("loadTestEngine") LoadTestEngine loadTestEngine,
            @Param("isTemplate") Boolean isTemplate,
            Pageable pageable);
    
    /**
     * 搜索脚本（根据名称、描述或标签）
     */
    @Query("SELECT s FROM TestScript s WHERE " +
           "s.name LIKE %:keyword% OR s.description LIKE %:keyword% OR " +
           "s.scriptCode LIKE %:keyword% OR s.tags LIKE %:keyword% " +
           "ORDER BY s.createdAt DESC")
    Page<TestScript> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据时间范围查找脚本
     */
    @Query("SELECT s FROM TestScript s WHERE s.createdAt BETWEEN :startTime AND :endTime ORDER BY s.createdAt DESC")
    List<TestScript> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计各状态的脚本数量
     */
    @Query("SELECT s.status, COUNT(s) FROM TestScript s GROUP BY s.status")
    List<Object[]> countByStatus();
    
    /**
     * 统计各类型的脚本数量
     */
    @Query("SELECT s.type, COUNT(s) FROM TestScript s GROUP BY s.type")
    List<Object[]> countByType();
    
    /**
     * 统计各压测引擎的脚本数量
     */
    @Query("SELECT s.loadTestEngine, COUNT(s) FROM TestScript s GROUP BY s.loadTestEngine")
    List<Object[]> countByLoadTestEngine();
    
    /**
     * 统计各分类的脚本数量
     */
    @Query("SELECT s.category, COUNT(s) FROM TestScript s WHERE s.category IS NOT NULL GROUP BY s.category")
    List<Object[]> countByCategory();
    
    /**
     * 统计项目的脚本数量
     */
    @Query("SELECT s.project.id, s.project.name, COUNT(s) FROM TestScript s WHERE s.project IS NOT NULL GROUP BY s.project.id, s.project.name")
    List<Object[]> countByProject();
    
    /**
     * 统计创建人的脚本数量
     */
    @Query("SELECT s.creator, COUNT(s) FROM TestScript s GROUP BY s.creator")
    List<Object[]> countByCreator();
    
    /**
     * 查找最近修改的脚本
     */
    @Query("SELECT s FROM TestScript s WHERE s.updatedAt > :sinceTime ORDER BY s.updatedAt DESC")
    List<TestScript> findRecentlyModified(@Param("sinceTime") LocalDateTime sinceTime);
    
    /**
     * 查找最常用的脚本
     */
    @Query("SELECT s FROM TestScript s ORDER BY s.executionCount DESC")
    Page<TestScript> findMostUsedScripts(Pageable pageable);
    
    /**
     * 查找验证失败的脚本
     */
    @Query("SELECT s FROM TestScript s WHERE s.validationStatus = 'FAILED' ORDER BY s.updatedAt DESC")
    List<TestScript> findValidationFailedScripts();
    
    /**
     * 根据文件哈希查找脚本（用于去重）
     */
    List<TestScript> findByFileHash(String fileHash);
    
    /**
     * 根据标签查找脚本
     */
    @Query("SELECT s FROM TestScript s WHERE s.tags LIKE %:tag% ORDER BY s.createdAt DESC")
    List<TestScript> findByTag(@Param("tag") String tag);
    
    /**
     * 查找过期未使用的脚本
     */
    @Query("SELECT s FROM TestScript s WHERE " +
           "(s.lastExecutionTime IS NULL AND s.createdAt < :cutoffTime) OR " +
           "(s.lastExecutionTime IS NOT NULL AND s.lastExecutionTime < :cutoffTime) " +
           "ORDER BY s.lastExecutionTime ASC NULLS FIRST")
    List<TestScript> findUnusedScripts(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 检查脚本编号是否存在
     */
    boolean existsByScriptCode(String scriptCode);
    
    /**
     * 检查脚本名称在项目中是否唯一
     */
    boolean existsByProjectIdAndName(Long projectId, String name);
    
    /**
     * 获取脚本的最新版本号
     */
    @Query("SELECT MAX(s.version) FROM TestScript s WHERE s.parentScript = :parentScript")
    String getLatestVersion(@Param("parentScript") TestScript parentScript);
    
    /**
     * 查找需要升级的脚本（基于模板更新）
     */
    @Query("SELECT s FROM TestScript s WHERE s.templateScript IS NOT NULL AND " +
           "s.templateScript.updatedAt > s.createdAt ORDER BY s.createdAt DESC")
    List<TestScript> findScriptsNeedingUpgrade();
}