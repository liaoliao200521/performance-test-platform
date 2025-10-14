package com.performance.service.impl;

import com.performance.model.ScriptTemplate;
import com.performance.model.ScriptTemplate.TemplateStatus;
import com.performance.model.TestScript.ScriptType;
import com.performance.repository.ScriptTemplateRepository;
import com.performance.service.ScriptTemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 脚本模板管理Service实现类
 */
@Service
@Transactional
public class ScriptTemplateServiceImpl implements ScriptTemplateService {
    
    private static final Logger logger = LoggerFactory.getLogger(ScriptTemplateServiceImpl.class);
    
    @Autowired
    private ScriptTemplateRepository templateRepository;
    
    @Override
    public ScriptTemplate createTemplate(ScriptTemplate template) {
        logger.info("Creating script template: {}", template.getName());
        
        // 生成模板编号（如果未提供）
        if (template.getTemplateCode() == null || template.getTemplateCode().isEmpty()) {
            template.setTemplateCode(generateTemplateCode(template.getType()));
        }
        
        // 验证模板编号唯一性
        if (!isTemplateCodeUnique(template.getTemplateCode())) {
            throw new IllegalArgumentException("模板编号已存在: " + template.getTemplateCode());
        }
        
        // 设置默认值
        if (template.getStatus() == null) {
            template.setStatus(TemplateStatus.ACTIVE);
        }
        
        template.setCreatedAt(LocalDateTime.now());
        template.setUpdatedAt(LocalDateTime.now());
        
        ScriptTemplate savedTemplate = templateRepository.save(template);
        logger.info("Created script template with ID: {}", savedTemplate.getId());
        return savedTemplate;
    }
    
    @Override
    public ScriptTemplate updateTemplate(Long id, ScriptTemplate template) {
        logger.info("Updating script template with ID: {}", id);
        
        ScriptTemplate existingTemplate = getTemplateById(id);
        
        // 更新可编辑字段
        existingTemplate.setName(template.getName());
        existingTemplate.setDescription(template.getDescription());
        existingTemplate.setCategory(template.getCategory());
        existingTemplate.setTags(template.getTags());
        existingTemplate.setStatus(template.getStatus());
        existingTemplate.setIsPublic(template.getIsPublic());
        existingTemplate.setIsSystem(template.getIsSystem());
        // 注意：defaultParameters 和 defaultVariables 在实体类中是 String 类型
        existingTemplate.setDefaultParameters(template.getDefaultParameters());
        existingTemplate.setDefaultVariables(template.getDefaultVariables());
        existingTemplate.setSortOrder(template.getSortOrder());
        existingTemplate.setUpdatedAt(LocalDateTime.now());
        
        ScriptTemplate updatedTemplate = templateRepository.save(existingTemplate);
        logger.info("Updated script template with ID: {}", updatedTemplate.getId());
        return updatedTemplate;
    }
    
    @Override
    public void deleteTemplate(Long id) {
        logger.info("Deleting script template with ID: {}", id);
        
        ScriptTemplate template = getTemplateById(id);
        templateRepository.delete(template);
        logger.info("Deleted script template with ID: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<ScriptTemplate> findById(Long id) {
        return templateRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<ScriptTemplate> findByTemplateCode(String templateCode) {
        return templateRepository.findByTemplateCode(templateCode);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptTemplate> findAll() {
        return templateRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ScriptTemplate> findAll(Pageable pageable) {
        return templateRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptTemplate> findByStatus(TemplateStatus status) {
        return templateRepository.findByStatusOrderBySortOrderAscCreatedAtDesc(status);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptTemplate> findByType(ScriptType type) {
        return templateRepository.findByTypeOrderBySortOrderAscCreatedAtDesc(type);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptTemplate> findByCreator(String creator) {
        return templateRepository.findByCreatorOrderByCreatedAtDesc(creator);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptTemplate> findByCategory(String category) {
        return templateRepository.findByCategoryOrderBySortOrderAscCreatedAtDesc(category);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptTemplate> findPublicTemplates(TemplateStatus status) {
        return templateRepository.findByIsPublicTrueAndStatusOrderBySortOrderAscCreatedAtDesc(status);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptTemplate> findSystemTemplates() {
        return templateRepository.findByIsSystemTrueOrderBySortOrderAscCreatedAtDesc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ScriptTemplate> findByConditions(ScriptType type, TemplateStatus status, String creator, 
                                               String category, Boolean isPublic, Boolean isSystem, Pageable pageable) {
        return templateRepository.findByConditions(type, status, creator, category, isPublic, isSystem, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ScriptTemplate> searchByKeyword(String keyword, boolean includePrivate, Pageable pageable) {
        return templateRepository.searchByKeyword(keyword, includePrivate, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptTemplate> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return templateRepository.findByTimeRange(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ScriptTemplate> findMostUsedTemplates(Pageable pageable) {
        return templateRepository.findMostUsedTemplates(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptTemplate> findRecentlyUpdated(int hours) {
        LocalDateTime sinceTime = LocalDateTime.now().minusHours(hours);
        return templateRepository.findRecentlyUpdated(sinceTime);
    }
    
    @Override
    public ScriptTemplate activateTemplate(Long id) {
        ScriptTemplate template = getTemplateById(id);
        template.setStatus(TemplateStatus.ACTIVE);
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    @Override
    public ScriptTemplate deactivateTemplate(Long id) {
        ScriptTemplate template = getTemplateById(id);
        template.setStatus(TemplateStatus.INACTIVE);
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    @Override
    public ScriptTemplate deprecateTemplate(Long id, String reason) {
        ScriptTemplate template = getTemplateById(id);
        template.setStatus(TemplateStatus.DEPRECATED);
        // 注意：实体类中没有 setDeprecationReason 方法，暂时不设置原因
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    @Override
    public ScriptTemplate copyTemplate(Long id, String newName) {
        ScriptTemplate originalTemplate = getTemplateById(id);
        
        ScriptTemplate newTemplate = new ScriptTemplate();
        newTemplate.setName(newName);
        newTemplate.setTemplateCode(generateTemplateCode(originalTemplate.getType()));
        newTemplate.setDescription(originalTemplate.getDescription());
        newTemplate.setType(originalTemplate.getType());
        newTemplate.setCreator(originalTemplate.getCreator());
        newTemplate.setCategory(originalTemplate.getCategory());
        newTemplate.setTags(originalTemplate.getTags());
        newTemplate.setStatus(TemplateStatus.ACTIVE);
        newTemplate.setContent(originalTemplate.getContent());
        // 注意：defaultParameters 和 defaultVariables 在实体类中是 String 类型
        newTemplate.setDefaultParameters(originalTemplate.getDefaultParameters());
        newTemplate.setDefaultVariables(originalTemplate.getDefaultVariables());
        newTemplate.setIsPublic(originalTemplate.getIsPublic());
        newTemplate.setIsSystem(false); // 复制的模板不是系统模板
        newTemplate.setSortOrder(templateRepository.getNextSortOrder());
        newTemplate.setCreatedAt(LocalDateTime.now());
        newTemplate.setUpdatedAt(LocalDateTime.now());
        
        ScriptTemplate savedTemplate = templateRepository.save(newTemplate);
        logger.info("Copied script template from ID {} to new ID {}", id, savedTemplate.getId());
        return savedTemplate;
    }
    
    @Override
    public ScriptTemplate updateTemplateContent(Long id, String content) {
        ScriptTemplate template = getTemplateById(id);
        template.setContent(content);
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    @Override
    public ScriptTemplate updateDefaultParameters(Long id, Map<String, Object> parameters) {
        ScriptTemplate template = getTemplateById(id);
        // 注意：实体类中 defaultParameters 是 String 类型，需要转换
        template.setDefaultParameters(parameters.toString()); // 简单转换为字符串
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    @Override
    public ScriptTemplate updateDefaultVariables(Long id, Map<String, Object> variables) {
        ScriptTemplate template = getTemplateById(id);
        // 注意：实体类中 defaultVariables 是 String 类型，需要转换
        template.setDefaultVariables(variables.toString()); // 简单转换为字符串
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    @Override
    public ScriptTemplate recordUsage(Long id) {
        ScriptTemplate template = getTemplateById(id);
        template.setUsageCount(template.getUsageCount() + 1);
        // 注意：实体类中没有 setLastUsedAt 方法，暂时不设置
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    @Override
    public ScriptTemplate updateSortOrder(Long id, Integer sortOrder) {
        ScriptTemplate template = getTemplateById(id);
        template.setSortOrder(sortOrder);
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    @Override
    public String generateTemplateCode(ScriptType type) {
        String typePrefix = "GEN";
        if (type != null) {
            switch (type) {
                case JMETER:
                    typePrefix = "JMETER";
                    break;
                case GATLING:
                    typePrefix = "GATLING";
                    break;
                case LOCUST:
                    typePrefix = "LOCUST";
                    break;
                case K6:
                    typePrefix = "K6";
                    break;
                case ARTILLERY:
                    typePrefix = "ARTILLERY";
                    break;
                case CUSTOM:
                    typePrefix = "CUST";
                    break;
            }
        }
        
        String timestamp = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "TPL-" + typePrefix + "-" + timestamp;
    }
    
    @Override
    public boolean isTemplateCodeUnique(String templateCode) {
        return !templateRepository.existsByTemplateCode(templateCode);
    }
    
    @Override
    public Map<String, Object> getTemplateStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", templateRepository.count());
        // 注意：需要根据实际的查询结果来统计各状态的数量
        Map<TemplateStatus, Long> statusStats = getStatusStatistics();
        stats.put("active", statusStats.getOrDefault(TemplateStatus.ACTIVE, 0L));
        stats.put("inactive", statusStats.getOrDefault(TemplateStatus.INACTIVE, 0L));
        stats.put("deprecated", statusStats.getOrDefault(TemplateStatus.DEPRECATED, 0L));
        stats.put("public", templateRepository.getActivePublicTemplateCount());
        stats.put("system", templateRepository.getSystemTemplateCount());
        return stats;
    }
    
    @Override
    public Map<TemplateStatus, Long> getStatusStatistics() {
        List<Object[]> results = templateRepository.countByStatus();
        Map<TemplateStatus, Long> stats = new HashMap<>();
        for (Object[] result : results) {
            TemplateStatus status = (TemplateStatus) result[0];
            Long count = (Long) result[1];
            stats.put(status, count);
        }
        return stats;
    }
    
    @Override
    public Map<ScriptType, Long> getTypeStatistics() {
        List<Object[]> results = templateRepository.countByType();
        Map<ScriptType, Long> stats = new HashMap<>();
        for (Object[] result : results) {
            ScriptType type = (ScriptType) result[0];
            Long count = (Long) result[1];
            stats.put(type, count);
        }
        return stats;
    }
    
    @Override
    public Map<String, Long> getCategoryStatistics() {
        List<Object[]> results = templateRepository.countByCategory();
        Map<String, Long> stats = new HashMap<>();
        for (Object[] result : results) {
            String category = (String) result[0];
            Long count = (Long) result[1];
            stats.put(category, count);
        }
        return stats;
    }
    
    @Override
    public List<ScriptTemplate> batchUpdateStatus(List<Long> ids, TemplateStatus status) {
        List<ScriptTemplate> templates = templateRepository.findAllById(ids);
        for (ScriptTemplate template : templates) {
            template.setStatus(status);
            template.setUpdatedAt(LocalDateTime.now());
        }
        return templateRepository.saveAll(templates);
    }
    
    @Override
    public void batchDeleteTemplates(List<Long> ids) {
        templateRepository.deleteAllById(ids);
    }
    
    @Override
    public byte[] exportTemplate(Long id) {
        // TODO: 实现模板导出功能
        throw new UnsupportedOperationException("模板导出功能待实现");
    }
    
    @Override
    public byte[] batchExportTemplates(List<Long> ids) {
        // TODO: 实现批量模板导出功能
        throw new UnsupportedOperationException("批量模板导出功能待实现");
    }
    
    @Override
    public void cleanupUnusedTemplates(int days) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(days);
        List<ScriptTemplate> unusedTemplates = templateRepository.findUnusedTemplates(cutoffTime);
        logger.info("Found {} unused templates for cleanup", unusedTemplates.size());
        // TODO: 实现模板清理逻辑
    }
    
    // 私有辅助方法
    private ScriptTemplate getTemplateById(Long id) {
        return templateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("模板不存在，ID: " + id));
    }
}