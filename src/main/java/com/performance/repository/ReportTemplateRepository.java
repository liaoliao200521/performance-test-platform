package com.performance.repository;

import com.performance.report.ReportTemplate;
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
 * 报告模板数据访问层接口
 * 提供报告模板的数据库操作
 */
@Repository
public interface ReportTemplateRepository extends JpaRepository<ReportTemplate, Long> {
    
    /**
     * 根据模板名称查找模板
     */
    List<ReportTemplate> findByTemplateName(String templateName);
    
    /**
     * 根据模板类型查找模板
     */
    List<ReportTemplate> findByTemplateType(String templateType);
    
    /**
     * 根据创建者查找模板
     */
    List<ReportTemplate> findByCreatedBy(String createdBy);
    
    /**
     * 根据是否为默认模板查找模板
     */
    List<ReportTemplate> findByIsDefault(Boolean isDefault);
    
    /**
     * 根据创建时间范围查找模板
     */
    List<ReportTemplate> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据模板名称分页查找模板
     */
    Page<ReportTemplate> findByTemplateName(String templateName, Pageable pageable);
    
    /**
     * 根据模板类型分页查找模板
     */
    Page<ReportTemplate> findByTemplateType(String templateType, Pageable pageable);
    
    /**
     * 根据创建者分页查找模板
     */
    Page<ReportTemplate> findByCreatedBy(String createdBy, Pageable pageable);
    
    /**
     * 根据模板名称模糊查找模板
     */
    @Query("SELECT rt FROM ReportTemplate rt WHERE rt.templateName LIKE %:templateName%")
    List<ReportTemplate> findByTemplateNameContaining(@Param("templateName") String templateName);
    
    /**
     * 根据模板名称模糊查找模板（分页）
     */
    @Query("SELECT rt FROM ReportTemplate rt WHERE rt.templateName LIKE %:templateName%")
    Page<ReportTemplate> findByTemplateNameContaining(@Param("templateName") String templateName, Pageable pageable);
    
    /**
     * 根据模板类型和是否为默认模板查找模板
     */
    List<ReportTemplate> findByTemplateTypeAndIsDefault(String templateType, Boolean isDefault);
    
    /**
     * 查找默认模板
     */
    @Query("SELECT rt FROM ReportTemplate rt WHERE rt.isDefault = true")
    List<ReportTemplate> findDefaultTemplates();
    
    /**
     * 根据模板类型查找默认模板
     */
    @Query("SELECT rt FROM ReportTemplate rt WHERE rt.templateType = :templateType AND rt.isDefault = true")
    Optional<ReportTemplate> findDefaultByTemplateType(@Param("templateType") String templateType);
    
    /**
     * 查找最新的N个模板
     */
    @Query("SELECT rt FROM ReportTemplate rt ORDER BY rt.createdAt DESC")
    Page<ReportTemplate> findLatestTemplates(Pageable pageable);
    
    /**
     * 查找指定时间范围内的模板数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计各模板类型的数量
     */
    @Query("SELECT rt.templateType, COUNT(rt) FROM ReportTemplate rt GROUP BY rt.templateType")
    List<Object[]> countByTemplateType();
    
    /**
     * 统计默认与非默认模板的数量
     */
    @Query("SELECT rt.isDefault, COUNT(rt) FROM ReportTemplate rt GROUP BY rt.isDefault")
    List<Object[]> countByIsDefault();
    
    /**
     * 统计各创建者的模板数量
     */
    @Query("SELECT rt.createdBy, COUNT(rt) FROM ReportTemplate rt WHERE rt.createdBy IS NOT NULL GROUP BY rt.createdBy")
    List<Object[]> countByCreatedBy();
    
    /**
     * 获取模板统计信息
     */
    @Query("SELECT " +
           "COUNT(rt) as totalTemplates, " +
           "SUM(CASE WHEN rt.isDefault = true THEN 1 ELSE 0 END) as defaultTemplates, " +
           "COUNT(DISTINCT rt.templateType) as templateTypes " +
           "FROM ReportTemplate rt")
    Object[] getTemplateStatistics();
    
    /**
     * 设置默认模板
     */
    @Modifying
    @Query("UPDATE ReportTemplate rt SET rt.isDefault = true, rt.updatedAt = :updatedAt WHERE rt.id = :id")
    int setAsDefault(@Param("id") Long id, @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 取消默认模板
     */
    @Modifying
    @Query("UPDATE ReportTemplate rt SET rt.isDefault = false, rt.updatedAt = :updatedAt WHERE rt.id = :id")
    int unsetAsDefault(@Param("id") Long id, @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 删除指定时间之前的模板
     */
    @Modifying
    @Query("DELETE FROM ReportTemplate rt WHERE rt.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
}