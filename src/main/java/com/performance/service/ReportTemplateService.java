package com.performance.service;

import com.performance.report.ReportTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 报告模板服务接口
 * 提供报告模板的业务逻辑处理
 */
public interface ReportTemplateService {
    
    /**
     * 保存报告模板
     */
    ReportTemplate saveTemplate(ReportTemplate template);
    
    /**
     * 根据模板ID查找模板
     */
    Optional<ReportTemplate> findById(Long id);
    
    /**
     * 根据模板名称查找模板
     */
    List<ReportTemplate> findByTemplateName(String templateName);
    
    /**
     * 根据模板类型查找模板
     */
    List<ReportTemplate> findByTemplateType(String templateType);
    
    /**
     * 根据是否为默认模板查找模板
     */
    List<ReportTemplate> findByIsDefault(Boolean isDefault);
    
    /**
     * 根据创建时间范围查找模板
     */
    List<ReportTemplate> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找所有模板
     */
    Page<ReportTemplate> findAll(Pageable pageable);
    
    /**
     * 根据模板类型分页查找模板
     */
    Page<ReportTemplate> findByTemplateType(String templateType, Pageable pageable);
    
    /**
     * 根据模板名称模糊查找模板
     */
    Page<ReportTemplate> findByTemplateNameContaining(String templateName, Pageable pageable);
    
    /**
     * 根据创建者查找模板
     */
    List<ReportTemplate> findByCreatedBy(String createdBy);
    
    /**
     * 根据模板类型查找默认模板
     */
    Optional<ReportTemplate> findDefaultByTemplateType(String templateType);
    
    /**
     * 设置默认模板
     */
    ReportTemplate setAsDefault(Long id);
    
    /**
     * 取消默认模板
     */
    ReportTemplate unsetAsDefault(Long id);
    
    /**
     * 删除模板
     */
    void deleteById(Long id);
    
    /**
     * 根据创建者删除模板
     */
    void deleteByCreatedBy(String createdBy);
    
    /**
     * 获取模板统计信息
     */
    TemplateStatistics getTemplateStatistics();
    
    /**
     * 获取指定时间范围内的模板数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取指定类型的模板数量
     */
    long countByTemplateType(String templateType);
    
    /**
     * 模板统计信息类
     */
    class TemplateStatistics {
        private long totalTemplates;
        private long defaultTemplates;
        private long templateTypes;
        
        public TemplateStatistics() {}
        
        public TemplateStatistics(long totalTemplates, long defaultTemplates, long templateTypes) {
            this.totalTemplates = totalTemplates;
            this.defaultTemplates = defaultTemplates;
            this.templateTypes = templateTypes;
        }
        
        // Getters and Setters
        public long getTotalTemplates() {
            return totalTemplates;
        }
        
        public void setTotalTemplates(long totalTemplates) {
            this.totalTemplates = totalTemplates;
        }
        
        public long getDefaultTemplates() {
            return defaultTemplates;
        }
        
        public void setDefaultTemplates(long defaultTemplates) {
            this.defaultTemplates = defaultTemplates;
        }
        
        public long getTemplateTypes() {
            return templateTypes;
        }
        
        public void setTemplateTypes(long templateTypes) {
            this.templateTypes = templateTypes;
        }
    }
}