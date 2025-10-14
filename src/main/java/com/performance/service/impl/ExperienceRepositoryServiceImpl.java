package com.performance.service.impl;

import com.performance.repository.ExperienceRepositoryRepository;
import com.performance.report.ExperienceRepository;
import com.performance.service.ExperienceRepositoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 经验沉淀服务实现类
 * 实现经验沉淀的业务逻辑处理
 */
@Service
@Transactional
public class ExperienceRepositoryServiceImpl implements ExperienceRepositoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExperienceRepositoryServiceImpl.class);
    
    @Autowired
    private ExperienceRepositoryRepository experienceRepositoryRepository;
    
    @Override
    public ExperienceRepository saveExperience(ExperienceRepository experience) {
        logger.debug("Saving experience: {}", experience.getTitle());
        return experienceRepositoryRepository.save(experience);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ExperienceRepository findById(Long id) {
        logger.debug("Finding experience by ID: {}", id);
        return experienceRepositoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Experience not found with ID: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findByTitle(String title) {
        logger.debug("Finding experiences by title: {}", title);
        return experienceRepositoryRepository.findByTitle(title);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findByCategory(String category) {
        logger.debug("Finding experiences by category: {}", category);
        return experienceRepositoryRepository.findByCategory(category);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findByIsPublic(Boolean isPublic) {
        logger.debug("Finding experiences by isPublic: {}", isPublic);
        return experienceRepositoryRepository.findByIsPublic(isPublic);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findByImportanceLevel(Integer importanceLevel) {
        logger.debug("Finding experiences by importance level: {}", importanceLevel);
        return experienceRepositoryRepository.findByImportanceLevel(importanceLevel);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        logger.debug("Finding experiences between {} and {}", startTime, endTime);
        return experienceRepositoryRepository.findByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ExperienceRepository> findAll(Pageable pageable) {
        logger.debug("Finding all experiences with pagination");
        return experienceRepositoryRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ExperienceRepository> findByCategory(String category, Pageable pageable) {
        logger.debug("Finding experiences by category: {} with pagination", category);
        return experienceRepositoryRepository.findByCategory(category, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ExperienceRepository> findByTitleContaining(String title, Pageable pageable) {
        logger.debug("Finding experiences by title containing: {} with pagination", title);
        return experienceRepositoryRepository.findByTitleContaining(title, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findByCreatedBy(String createdBy) {
        logger.debug("Finding experiences by created by: {}", createdBy);
        return experienceRepositoryRepository.findByCreatedBy(createdBy);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findByCategoryAndIsPublic(String category, Boolean isPublic) {
        logger.debug("Finding experiences by category: {} and isPublic: {}", category, isPublic);
        return experienceRepositoryRepository.findByCategoryAndIsPublic(category, isPublic);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findPublicExperiences() {
        logger.debug("Finding public experiences");
        return experienceRepositoryRepository.findPublicExperiences();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findHighImportanceExperiences(Integer minLevel) {
        logger.debug("Finding high importance experiences with min level: {}", minLevel);
        return experienceRepositoryRepository.findHighImportanceExperiences(minLevel);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExperienceRepository> findHighFrequencyExperiences(Integer minFrequency) {
        logger.debug("Finding high frequency experiences with min frequency: {}", minFrequency);
        return experienceRepositoryRepository.findHighFrequencyExperiences(minFrequency);
    }
    
    @Override
    public ExperienceRepository incrementUsageFrequency(Long id) {
        logger.info("Incrementing usage frequency for experience ID: {}", id);
        
        experienceRepositoryRepository.incrementUsageFrequency(id, LocalDateTime.now());
        return experienceRepositoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Experience not found with ID: " + id));
    }
    
    @Override
    public ExperienceRepository setImportanceLevel(Long id, Integer level) {
        logger.info("Setting importance level for experience ID: {} to {}", id, level);
        
        ExperienceRepository experience = experienceRepositoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Experience not found with ID: " + id));
        experience.setImportanceLevel(level);
        return experienceRepositoryRepository.save(experience);
    }
    
    @Override
    public ExperienceRepository setIsPublic(Long id, Boolean isPublic) {
        logger.info("Setting isPublic for experience ID: {} to {}", id, isPublic);
        
        ExperienceRepository experience = experienceRepositoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Experience not found with ID: " + id));
        experience.setIsPublic(isPublic);
        return experienceRepositoryRepository.save(experience);
    }
    
    @Override
    public void deleteById(Long id) {
        logger.info("Deleting experience by ID: {}", id);
        experienceRepositoryRepository.deleteById(id);
    }
    
    @Override
    public void deleteByCreatedBy(String createdBy) {
        logger.info("Deleting experiences by created by: {}", createdBy);
        List<ExperienceRepository> experiences = experienceRepositoryRepository.findByCreatedBy(createdBy);
        for (ExperienceRepository experience : experiences) {
            experienceRepositoryRepository.deleteById(experience.getId());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public ExperienceStatistics getExperienceStatistics() {
        logger.debug("Getting experience statistics");
        
        Object[] statsData = experienceRepositoryRepository.getExperienceStatistics();
        if (statsData != null && statsData.length > 0) {
            return new ExperienceStatistics(
                    ((Number) statsData[0]).longValue(),  // totalExperiences
                    ((Number) statsData[1]).longValue(),  // publicExperiences
                    statsData[2] != null ? ((Number) statsData[2]).doubleValue() : 0.0,  // avgImportanceLevel
                    ((Number) statsData[3]).longValue(),  // totalUsageFrequency
                    ((Number) statsData[4]).longValue()   // totalCategories
            );
        }
        return new ExperienceStatistics();
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        logger.debug("Counting experiences between {} and {}", startTime, endTime);
        return experienceRepositoryRepository.countByCreatedAtBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countByCategory(String category) {
        logger.debug("Counting experiences by category: {}", category);
        return experienceRepositoryRepository.findByCategory(category).size();
    }
}