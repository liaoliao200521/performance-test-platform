package com.performance.service.impl;

import com.performance.repository.ReportTemplateRepository;
import com.performance.report.ReportTemplate;
import com.performance.service.ReportTemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 报告模板服务实现类
 * 实现报告模板的业务逻辑处理
 */
@Service
@Transactional
public class ReportTemplateServiceImpl implements ReportTemplateService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportTemplateServiceImpl.class);
    
    @Autowired
    private ReportTemplateRepository reportTemplateRepository;
    
    @Override
    public ReportTemplate saveTemplate(ReportTemplate template) {
        logger.debug("Saving report template: {}", template.getTemplateName());
        return reportTemplateRepository.save(template);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<ReportTemplate> findById(Long id) {
        logger.debug("Finding report template by ID: {}", id);
        return reportTemplateRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ReportTemplate> findByTemplateName(String templateName) {
        logger.debug("Finding report templates by name: {}", templateName);
        return reportTemplateRepository.findByTemplateName(templateName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ReportTemplate> findByTemplateType(String templateType) {
        logger.debug("Finding report templates by type: {}", templateType);
        return reportTemplateRepository.findByTemplateType(templateType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ReportTemplate> findByIsDefault(Boolean isDefault) {
        logger.debug("Finding report templates by isDefault: {}", isDefault);
        return reportTemplateRepository.findByIsDefault(isDefault);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ReportTemplate> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        logger.debug("Finding report templates between {} and {}", startTime, endTime);
        return reportTemplateRepository.findByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ReportTemplate> findAll(Pageable pageable) {
        logger.debug("Finding all report templates with pagination");
        return reportTemplateRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ReportTemplate> findByTemplateType(String templateType, Pageable pageable) {
        logger.debug("Finding report templates by type: {} with pagination", templateType);
        return reportTemplateRepository.findByTemplateType(templateType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ReportTemplate> findByTemplateNameContaining(String templateName, Pageable pageable) {
        logger.debug("Finding report templates by name containing: {} with pagination", templateName);
        return reportTemplateRepository.findByTemplateNameContaining(templateName, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ReportTemplate> findByCreatedBy(String createdBy) {
        logger.debug("Finding report templates by created by: {}", createdBy);
        return reportTemplateRepository.findByCreatedBy(createdBy);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<ReportTemplate> findDefaultByTemplateType(String templateType) {
        logger.debug("Finding default report template by type: {}", templateType);
        return reportTemplateRepository.findDefaultByTemplateType(templateType);
    }
    
    @Override
    public ReportTemplate setAsDefault(Long id) {
        logger.info("Setting report template ID: {} as default", id);
        
        // 先取消其他同类型模板的默认状态
        Optional<ReportTemplate> templateOpt = reportTemplateRepository.findById(id);
        if (templateOpt.isPresent()) {
            ReportTemplate template = templateOpt.get();
            List<ReportTemplate> sameTypeTemplates = reportTemplateRepository
                    .findByTemplateType(template.getTemplateType());
            for (ReportTemplate sameTypeTemplate : sameTypeTemplates) {
                if (!sameTypeTemplate.getId().equals(id) && sameTypeTemplate.getIsDefault()) {
                    reportTemplateRepository.unsetAsDefault(sameTypeTemplate.getId(), LocalDateTime.now());
                }
            }
            
            // 设置当前模板为默认
            reportTemplateRepository.setAsDefault(id, LocalDateTime.now());
            return reportTemplateRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Template not found with ID: " + id));
        } else {
            throw new RuntimeException("Template not found with ID: " + id);
        }
    }
    
    @Override
    public ReportTemplate unsetAsDefault(Long id) {
        logger.info("Unsetting report template ID: {} as default", id);
        
        reportTemplateRepository.unsetAsDefault(id, LocalDateTime.now());
        return reportTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found with ID: " + id));
    }
    
    @Override
    public void deleteById(Long id) {
        logger.info("Deleting report template by ID: {}", id);
        reportTemplateRepository.deleteById(id);
    }
    
    @Override
    public void deleteByCreatedBy(String createdBy) {
        logger.info("Deleting report templates by created by: {}", createdBy);
        List<ReportTemplate> templates = reportTemplateRepository.findByCreatedBy(createdBy);
        for (ReportTemplate template : templates) {
            reportTemplateRepository.deleteById(template.getId());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public TemplateStatistics getTemplateStatistics() {
        logger.debug("Getting template statistics");
        
        Object[] statsData = reportTemplateRepository.getTemplateStatistics();
        if (statsData != null && statsData.length > 0) {
            return new TemplateStatistics(
                    ((Number) statsData[0]).longValue(),  // totalTemplates
                    ((Number) statsData[1]).longValue(),  // defaultTemplates
                    ((Number) statsData[2]).longValue()   // templateTypes
            );
        }
        return new TemplateStatistics();
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        logger.debug("Counting templates between {} and {}", startTime, endTime);
        return reportTemplateRepository.countByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByTemplateType(String templateType) {
        logger.debug("Counting templates by type: {}", templateType);
        return reportTemplateRepository.findByTemplateType(templateType).size();
    }
}