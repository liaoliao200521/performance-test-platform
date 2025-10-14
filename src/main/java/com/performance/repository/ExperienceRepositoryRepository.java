package com.performance.repository;

import com.performance.report.ExperienceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 经验沉淀数据访问层接口
 * 提供经验沉淀的数据库操作
 */
@Repository
public interface ExperienceRepositoryRepository extends JpaRepository<ExperienceRepository, Long> {
    
    /**
     * 根据标题查找经验
     */
    List<ExperienceRepository> findByTitle(String title);
    
    /**
     * 根据分类查找经验
     */
    List<ExperienceRepository> findByCategory(String category);
    
    /**
     * 根据创建者查找经验
     */
    List<ExperienceRepository> findByCreatedBy(String createdBy);
    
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
     * 根据标题分页查找经验
     */
    Page<ExperienceRepository> findByTitle(String title, Pageable pageable);
    
    /**
     * 根据分类分页查找经验
     */
    Page<ExperienceRepository> findByCategory(String category, Pageable pageable);
    
    /**
     * 根据创建者分页查找经验
     */
    Page<ExperienceRepository> findByCreatedBy(String createdBy, Pageable pageable);
    
    /**
     * 根据标题模糊查找经验
     */
    @Query("SELECT er FROM ExperienceRepository er WHERE er.title LIKE %:title%")
    List<ExperienceRepository> findByTitleContaining(@Param("title") String title);
    
    /**
     * 根据标题模糊查找经验（分页）
     */
    @Query("SELECT er FROM ExperienceRepository er WHERE er.title LIKE %:title%")
    Page<ExperienceRepository> findByTitleContaining(@Param("title") String title, Pageable pageable);
    
    /**
     * 根据分类和是否公开查找经验
     */
    List<ExperienceRepository> findByCategoryAndIsPublic(String category, Boolean isPublic);
    
    /**
     * 查找公开的经验
     */
    @Query("SELECT er FROM ExperienceRepository er WHERE er.isPublic = true")
    List<ExperienceRepository> findPublicExperiences();
    
    /**
     * 查找高重要性的经验
     */
    @Query("SELECT er FROM ExperienceRepository er WHERE er.importanceLevel >= :minLevel")
    List<ExperienceRepository> findHighImportanceExperiences(@Param("minLevel") Integer minLevel);
    
    /**
     * 查找高频使用的经验
     */
    @Query("SELECT er FROM ExperienceRepository er WHERE er.usageFrequency >= :minFrequency")
    List<ExperienceRepository> findHighFrequencyExperiences(@Param("minFrequency") Integer minFrequency);
    
    /**
     * 查找最新的N个经验
     */
    @Query("SELECT er FROM ExperienceRepository er ORDER BY er.createdAt DESC")
    Page<ExperienceRepository> findLatestExperiences(Pageable pageable);
    
    /**
     * 根据相关技术查找经验
     */
    @Query("SELECT er FROM ExperienceRepository er WHERE er.relatedTechnologies LIKE CONCAT('%', :technology, '%')")
    List<ExperienceRepository> findByRelatedTechnology(@Param("technology") String technology);
    
    /**
     * 增加使用频率
     */
    @Modifying
    @Query("UPDATE ExperienceRepository er SET er.usageFrequency = er.usageFrequency + 1, er.updatedAt = :updatedAt WHERE er.id = :id")
    int incrementUsageFrequency(@Param("id") Long id, @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * 查找指定时间范围内的经验数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计各分类的经验数量
     */
    @Query("SELECT er.category, COUNT(er) FROM ExperienceRepository er GROUP BY er.category")
    List<Object[]> countByCategory();
    
    /**
     * 统计各重要性等级的经验数量
     */
    @Query("SELECT er.importanceLevel, COUNT(er) FROM ExperienceRepository er GROUP BY er.importanceLevel")
    List<Object[]> countByImportanceLevel();
    
    /**
     * 统计公开与非公开的经验数量
     */
    @Query("SELECT er.isPublic, COUNT(er) FROM ExperienceRepository er GROUP BY er.isPublic")
    List<Object[]> countByIsPublic();
    
    /**
     * 获取经验统计信息
     */
    @Query("SELECT " +
           "COUNT(er) as totalExperiences, " +
           "SUM(CASE WHEN er.isPublic = true THEN 1 ELSE 0 END) as publicExperiences, " +
           "AVG(er.importanceLevel) as avgImportanceLevel, " +
           "SUM(er.usageFrequency) as totalUsageFrequency, " +
           "COUNT(DISTINCT er.category) as totalCategories " +
           "FROM ExperienceRepository er")
    Object[] getExperienceStatistics();
    
    /**
     * 删除指定时间之前的经验
     */
    @Modifying
    @Query("DELETE FROM ExperienceRepository er WHERE er.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
}