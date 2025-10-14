package com.performance.repository;

import com.performance.model.ScriptTemplate;
import com.performance.model.ScriptTemplate.TemplateStatus;
import com.performance.model.TestScript.ScriptType;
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
 * 脚本模板管理Repository接口
 */
@Repository
public interface ScriptTemplateRepository extends JpaRepository<ScriptTemplate, Long> {
    
    /**
     * 根据模板编号查找模板
     */
    Optional<ScriptTemplate> findByTemplateCode(String templateCode);
    
    /**
     * 根据模板状态查找模板列表
     */
    List<ScriptTemplate> findByStatusOrderBySortOrderAscCreatedAtDesc(TemplateStatus status);
    
    /**
     * 根据模板类型查找模板列表
     */
    List<ScriptTemplate> findByTypeOrderBySortOrderAscCreatedAtDesc(ScriptType type);
    
    /**
     * 根据创建人查找模板列表
     */
    List<ScriptTemplate> findByCreatorOrderByCreatedAtDesc(String creator);
    
    /**
     * 根据分类查找模板列表
     */
    List<ScriptTemplate> findByCategoryOrderBySortOrderAscCreatedAtDesc(String category);
    
    /**
     * 查找公开模板
     */
    List<ScriptTemplate> findByIsPublicTrueAndStatusOrderBySortOrderAscCreatedAtDesc(TemplateStatus status);
    
    /**
     * 查找系统内置模板
     */
    List<ScriptTemplate> findByIsSystemTrueOrderBySortOrderAscCreatedAtDesc();
    
    /**
     * 根据多个条件查询模板（支持分页）
     */
    @Query("SELECT t FROM ScriptTemplate t WHERE " +
           "(:type IS NULL OR t.type = :type) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:creator IS NULL OR t.creator LIKE %:creator%) AND " +
           "(:category IS NULL OR t.category LIKE %:category%) AND " +
           "(:isPublic IS NULL OR t.isPublic = :isPublic) AND " +
           "(:isSystem IS NULL OR t.isSystem = :isSystem) " +
           "ORDER BY t.sortOrder ASC, t.createdAt DESC")
    Page<ScriptTemplate> findByConditions(
            @Param("type") ScriptType type,
            @Param("status") TemplateStatus status,
            @Param("creator") String creator,
            @Param("category") String category,
            @Param("isPublic") Boolean isPublic,
            @Param("isSystem") Boolean isSystem,
            Pageable pageable);
    
    /**
     * 搜索模板（根据名称、描述或标签）
     */
    @Query("SELECT t FROM ScriptTemplate t WHERE " +
           "(t.name LIKE %:keyword% OR t.description LIKE %:keyword% OR " +
           "t.templateCode LIKE %:keyword% OR t.tags LIKE %:keyword%) AND " +
           "(:includePrivate = true OR t.isPublic = true) " +
           "ORDER BY t.sortOrder ASC, t.createdAt DESC")
    Page<ScriptTemplate> searchByKeyword(@Param("keyword") String keyword, 
                                        @Param("includePrivate") boolean includePrivate, 
                                        Pageable pageable);
    
    /**
     * 根据时间范围查找模板
     */
    @Query("SELECT t FROM ScriptTemplate t WHERE t.createdAt BETWEEN :startTime AND :endTime ORDER BY t.createdAt DESC")
    List<ScriptTemplate> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计各状态的模板数量
     */
    @Query("SELECT t.status, COUNT(t) FROM ScriptTemplate t GROUP BY t.status")
    List<Object[]> countByStatus();
    
    /**
     * 统计各类型的模板数量
     */
    @Query("SELECT t.type, COUNT(t) FROM ScriptTemplate t GROUP BY t.type")
    List<Object[]> countByType();
    
    /**
     * 统计各分类的模板数量
     */
    @Query("SELECT t.category, COUNT(t) FROM ScriptTemplate t WHERE t.category IS NOT NULL GROUP BY t.category")
    List<Object[]> countByCategory();
    
    /**
     * 统计创建人的模板数量
     */
    @Query("SELECT t.creator, COUNT(t) FROM ScriptTemplate t GROUP BY t.creator")
    List<Object[]> countByCreator();
    
    /**
     * 查找最常用的模板
     */
    @Query("SELECT t FROM ScriptTemplate t WHERE t.status = 'ACTIVE' ORDER BY t.usageCount DESC")
    Page<ScriptTemplate> findMostUsedTemplates(Pageable pageable);
    
    /**
     * 查找最近更新的模板
     */
    @Query("SELECT t FROM ScriptTemplate t WHERE t.updatedAt > :sinceTime ORDER BY t.updatedAt DESC")
    List<ScriptTemplate> findRecentlyUpdated(@Param("sinceTime") LocalDateTime sinceTime);
    
    /**
     * 根据标签查找模板
     */
    @Query("SELECT t FROM ScriptTemplate t WHERE t.tags LIKE %:tag% AND " +
           "(:includePrivate = true OR t.isPublic = true) " +
           "ORDER BY t.sortOrder ASC, t.createdAt DESC")
    List<ScriptTemplate> findByTag(@Param("tag") String tag, @Param("includePrivate") boolean includePrivate);
    
    /**
     * 查找未使用的模板
     */
    @Query("SELECT t FROM ScriptTemplate t WHERE t.usageCount = 0 AND t.createdAt < :cutoffTime ORDER BY t.createdAt ASC")
    List<ScriptTemplate> findUnusedTemplates(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 获取下一个排序顺序
     */
    @Query("SELECT COALESCE(MAX(t.sortOrder), 0) + 1 FROM ScriptTemplate t")
    Integer getNextSortOrder();
    
    /**
     * 检查模板编号是否存在
     */
    boolean existsByTemplateCode(String templateCode);
    
    /**
     * 检查模板名称是否唯一
     */
    boolean existsByName(String name);
    
    /**
     * 获取激活状态的公开模板数量
     */
    @Query("SELECT COUNT(t) FROM ScriptTemplate t WHERE t.status = 'ACTIVE' AND t.isPublic = true")
    long getActivePublicTemplateCount();
    
    /**
     * 获取系统内置模板数量
     */
    @Query("SELECT COUNT(t) FROM ScriptTemplate t WHERE t.isSystem = true")
    long getSystemTemplateCount();
}