package com.performance.service;

import com.performance.report.ExperienceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 经验沉淀服务接口
 * 提供经验沉淀的业务逻辑处理
 */
public interface ExperienceRepositoryService {
    
    /**
     * 保存经验沉淀
     */
    ExperienceRepository saveExperience(ExperienceRepository experience);
    
    /**
     * 根据ID查找经验
     */
    ExperienceRepository findById(Long id);
    
    /**
     * 根据标题查找经验
     */
    List<ExperienceRepository> findByTitle(String title);
    
    /**
     * 根据分类查找经验
     */
    List<ExperienceRepository> findByCategory(String category);
    
    /**
     * 根据是否公开查找经验
     */
    List<ExperienceRepository> findByIsPublic(Boolean isPublic);
    
    /**
     * 根据重要性等级查找经验
     */
    List<ExperienceRepository> findByImportanceLevel(Integer importanceLevel);
    
    /**
     * 根据创建时间范围查找经验
     */
    List<ExperienceRepository> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找所有经验
     */
    Page<ExperienceRepository> findAll(Pageable pageable);
    
    /**
     * 根据分类分页查找经验
     */
    Page<ExperienceRepository> findByCategory(String category, Pageable pageable);
    
    /**
     * 根据标题模糊查找经验
     */
    Page<ExperienceRepository> findByTitleContaining(String title, Pageable pageable);
    
    /**
     * 根据创建者查找经验
     */
    List<ExperienceRepository> findByCreatedBy(String createdBy);
    
    /**
     * 根据分类和是否公开查找经验
     */
    List<ExperienceRepository> findByCategoryAndIsPublic(String category, Boolean isPublic);
    
    /**
     * 查找公开的经验
     */
    List<ExperienceRepository> findPublicExperiences();
    
    /**
     * 查找高重要性的经验
     */
    List<ExperienceRepository> findHighImportanceExperiences(Integer minLevel);
    
    /**
     * 查找高频使用的经验
     */
    List<ExperienceRepository> findHighFrequencyExperiences(Integer minFrequency);
    
    /**
     * 增加使用频率
     */
    ExperienceRepository incrementUsageFrequency(Long id);
    
    /**
     * 设置重要性等级
     */
    ExperienceRepository setImportanceLevel(Long id, Integer level);
    
    /**
     * 设置是否公开
     */
    ExperienceRepository setIsPublic(Long id, Boolean isPublic);
    
    /**
     * 删除经验
     */
    void deleteById(Long id);
    
    /**
     * 根据创建者删除经验
     */
    void deleteByCreatedBy(String createdBy);
    
    /**
     * 获取经验统计信息
     */
    ExperienceStatistics getExperienceStatistics();
    
    /**
     * 获取指定时间范围内的经验数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取指定分类的经验数量
     */
    long countByCategory(String category);
    
    /**
     * 经验统计信息类
     */
    class ExperienceStatistics {
        private long totalExperiences;
        private long publicExperiences;
        private double avgImportanceLevel;
        private long totalUsageFrequency;
        private long totalCategories;
        
        public ExperienceStatistics() {}
        
        public ExperienceStatistics(long totalExperiences, long publicExperiences, double avgImportanceLevel,
                                 long totalUsageFrequency, long totalCategories) {
            this.totalExperiences = totalExperiences;
            this.publicExperiences = publicExperiences;
            this.avgImportanceLevel = avgImportanceLevel;
            this.totalUsageFrequency = totalUsageFrequency;
            this.totalCategories = totalCategories;
        }
        
        // Getters and Setters
        public long getTotalExperiences() {
            return totalExperiences;
        }
        
        public void setTotalExperiences(long totalExperiences) {
            this.totalExperiences = totalExperiences;
        }
        
        public long getPublicExperiences() {
            return publicExperiences;
        }
        
        public void setPublicExperiences(long publicExperiences) {
            this.publicExperiences = publicExperiences;
        }
        
        public double getAvgImportanceLevel() {
            return avgImportanceLevel;
        }
        
        public void setAvgImportanceLevel(double avgImportanceLevel) {
            this.avgImportanceLevel = avgImportanceLevel;
        }
        
        public long getTotalUsageFrequency() {
            return totalUsageFrequency;
        }
        
        public void setTotalUsageFrequency(long totalUsageFrequency) {
            this.totalUsageFrequency = totalUsageFrequency;
        }
        
        public long getTotalCategories() {
            return totalCategories;
        }
        
        public void setTotalCategories(long totalCategories) {
            this.totalCategories = totalCategories;
        }
    }
}