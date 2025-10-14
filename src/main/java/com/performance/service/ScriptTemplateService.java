package com.performance.service;

import com.performance.model.ScriptTemplate;
import com.performance.model.ScriptTemplate.TemplateStatus;
import com.performance.model.TestScript.ScriptType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 脚本模板管理Service接口
 */
public interface ScriptTemplateService {
    
    /**
     * 创建模板
     */
    ScriptTemplate createTemplate(ScriptTemplate template);
    
    /**
     * 更新模板
     */
    ScriptTemplate updateTemplate(Long id, ScriptTemplate template);
    
    /**
     * 删除模板
     */
    void deleteTemplate(Long id);
    
    /**
     * 根据ID查找模板
     */
    Optional<ScriptTemplate> findById(Long id);
    
    /**
     * 根据模板编号查找模板
     */
    Optional<ScriptTemplate> findByTemplateCode(String templateCode);
    
    /**
     * 查找所有模板
     */
    List<ScriptTemplate> findAll();
    
    /**
     * 分页查找模板
     */
    Page<ScriptTemplate> findAll(Pageable pageable);
    
    /**
     * 根据模板状态查找模板
     */
    List<ScriptTemplate> findByStatus(TemplateStatus status);
    
    /**
     * 根据模板类型查找模板
     */
    List<ScriptTemplate> findByType(ScriptType type);
    
    /**
     * 根据创建人查找模板
     */
    List<ScriptTemplate> findByCreator(String creator);
    
    /**
     * 根据分类查找模板
     */
    List<ScriptTemplate> findByCategory(String category);
    
    /**
     * 查找公开模板
     */
    List<ScriptTemplate> findPublicTemplates(TemplateStatus status);
    
    /**
     * 查找系统内置模板
     */
    List<ScriptTemplate> findSystemTemplates();
    
    /**
     * 根据多个条件查询模板
     */
    Page<ScriptTemplate> findByConditions(ScriptType type, TemplateStatus status, String creator,
                                         String category, Boolean isPublic, Boolean isSystem, Pageable pageable);
    
    /**
     * 根据关键词搜索模板
     */
    Page<ScriptTemplate> searchByKeyword(String keyword, boolean includePrivate, Pageable pageable);
    
    /**
     * 根据时间范围查找模板
     */
    List<ScriptTemplate> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找最常用的模板
     */
    Page<ScriptTemplate> findMostUsedTemplates(Pageable pageable);
    
    /**
     * 查找最近更新的模板
     */
    List<ScriptTemplate> findRecentlyUpdated(int hours);
    
    /**
     * 激活模板
     */
    ScriptTemplate activateTemplate(Long id);
    
    /**
     * 停用模板
     */
    ScriptTemplate deactivateTemplate(Long id);
    
    /**
     * 废弃模板
     */
    ScriptTemplate deprecateTemplate(Long id, String reason);
    
    /**
     * 复制模板
     */
    ScriptTemplate copyTemplate(Long id, String newName);
    
    /**
     * 更新模板内容
     */
    ScriptTemplate updateTemplateContent(Long id, String content);
    
    /**
     * 更新默认参数配置
     */
    ScriptTemplate updateDefaultParameters(Long id, Map<String, Object> parameters);
    
    /**
     * 更新默认变量配置
     */
    ScriptTemplate updateDefaultVariables(Long id, Map<String, Object> variables);
    
    /**
     * 记录模板使用
     */
    ScriptTemplate recordUsage(Long id);
    
    /**
     * 更新排序顺序
     */
    ScriptTemplate updateSortOrder(Long id, Integer sortOrder);
    
    /**
     * 生成模板编号
     */
    String generateTemplateCode(ScriptType type);
    
    /**
     * 验证模板编号是否唯一
     */
    boolean isTemplateCodeUnique(String templateCode);
    
    /**
     * 获取模板统计信息
     */
    Map<String, Object> getTemplateStatistics();
    
    /**
     * 获取各状态模板数量统计
     */
    Map<TemplateStatus, Long> getStatusStatistics();
    
    /**
     * 获取各类型模板数量统计
     */
    Map<ScriptType, Long> getTypeStatistics();
    
    /**
     * 获取各分类模板数量统计
     */
    Map<String, Long> getCategoryStatistics();
    
    /**
     * 批量更新模板状态
     */
    List<ScriptTemplate> batchUpdateStatus(List<Long> ids, TemplateStatus status);
    
    /**
     * 批量删除模板
     */
    void batchDeleteTemplates(List<Long> ids);
    
    /**
     * 导出模板
     */
    byte[] exportTemplate(Long id);
    
    /**
     * 批量导出模板
     */
    byte[] batchExportTemplates(List<Long> ids);
    
    /**
     * 清理未使用的模板
     */
    void cleanupUnusedTemplates(int days);
}