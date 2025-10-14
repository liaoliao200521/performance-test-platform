package com.performance.repository;

import com.performance.model.LoadTestRequirement;
import com.performance.model.LoadTestRequirement.RequirementStatus;
import com.performance.model.LoadTestRequirement.RequirementType;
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
 * 压测需求管理Repository接口
 */
@Repository
public interface LoadTestRequirementRepository extends JpaRepository<LoadTestRequirement, Long> {
    
    /**
     * 根据需求编号查找需求
     */
    Optional<LoadTestRequirement> findByRequirementCode(String requirementCode);
    
    /**
     * 根据项目ID查找需求列表
     */
    List<LoadTestRequirement> findByProjectIdOrderByCreatedAtDesc(Long projectId);
    
    /**
     * 根据状态查找需求列表
     */
    List<LoadTestRequirement> findByStatusOrderByPriorityDescCreatedAtDesc(RequirementStatus status);
    
    /**
     * 根据需求提出人查找需求列表
     */
    List<LoadTestRequirement> findByRequesterOrderByCreatedAtDesc(String requester);
    
    /**
     * 根据分配人查找需求列表
     */
    List<LoadTestRequirement> findByAssigneeOrderByCreatedAtDesc(String assignee);
    
    /**
     * 根据部门查找需求列表
     */
    List<LoadTestRequirement> findByDepartmentOrderByCreatedAtDesc(String department);
    
    /**
     * 根据需求类型查找需求列表
     */
    List<LoadTestRequirement> findByTypeOrderByPriorityDescCreatedAtDesc(RequirementType type);
    
    /**
     * 根据优先级查找需求列表
     */
    List<LoadTestRequirement> findByPriorityOrderByCreatedAtDesc(Integer priority);
    
    /**
     * 查找过期未完成的需求
     */
    @Query("SELECT r FROM LoadTestRequirement r WHERE r.expectedEndTime < :currentTime AND r.status NOT IN ('COMPLETED', 'CANCELLED')")
    List<LoadTestRequirement> findOverdueRequirements(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根据时间范围查找需求
     */
    @Query("SELECT r FROM LoadTestRequirement r WHERE r.createdAt BETWEEN :startTime AND :endTime ORDER BY r.createdAt DESC")
    List<LoadTestRequirement> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据多个条件查询需求（支持分页）
     */
    @Query("SELECT r FROM LoadTestRequirement r WHERE " +
           "(:projectId IS NULL OR r.project.id = :projectId) AND " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:type IS NULL OR r.type = :type) AND " +
           "(:requester IS NULL OR r.requester LIKE %:requester%) AND " +
           "(:assignee IS NULL OR r.assignee LIKE %:assignee%) AND " +
           "(:priority IS NULL OR r.priority = :priority) " +
           "ORDER BY r.priority DESC, r.createdAt DESC")
    Page<LoadTestRequirement> findByConditions(
            @Param("projectId") Long projectId,
            @Param("status") RequirementStatus status,
            @Param("type") RequirementType type,
            @Param("requester") String requester,
            @Param("assignee") String assignee,
            @Param("priority") Integer priority,
            Pageable pageable);
    
    /**
     * 搜索需求（根据名称或描述）
     */
    @Query("SELECT r FROM LoadTestRequirement r WHERE " +
           "r.name LIKE %:keyword% OR r.description LIKE %:keyword% OR r.requirementCode LIKE %:keyword% " +
           "ORDER BY r.priority DESC, r.createdAt DESC")
    Page<LoadTestRequirement> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 统计各状态的需求数量
     */
    @Query("SELECT r.status, COUNT(r) FROM LoadTestRequirement r GROUP BY r.status")
    List<Object[]> countByStatus();
    
    /**
     * 统计各类型的需求数量
     */
    @Query("SELECT r.type, COUNT(r) FROM LoadTestRequirement r GROUP BY r.type")
    List<Object[]> countByType();
    
    /**
     * 统计各优先级的需求数量
     */
    @Query("SELECT r.priority, COUNT(r) FROM LoadTestRequirement r GROUP BY r.priority ORDER BY r.priority")
    List<Object[]> countByPriority();
    
    /**
     * 统计项目的需求数量
     */
    @Query("SELECT r.project.id, r.project.name, COUNT(r) FROM LoadTestRequirement r GROUP BY r.project.id, r.project.name")
    List<Object[]> countByProject();
    
    /**
     * 查找即将到期的需求（未来N天内到期）
     */
    @Query("SELECT r FROM LoadTestRequirement r WHERE " +
           "r.expectedEndTime BETWEEN :currentTime AND :futureTime AND " +
           "r.status NOT IN ('COMPLETED', 'CANCELLED') " +
           "ORDER BY r.expectedEndTime ASC")
    List<LoadTestRequirement> findUpcomingDeadlines(
            @Param("currentTime") LocalDateTime currentTime,
            @Param("futureTime") LocalDateTime futureTime);
    
    /**
     * 根据审核人查找待审核的需求
     */
    List<LoadTestRequirement> findByReviewerAndStatusOrderByCreatedAtDesc(String reviewer, RequirementStatus status);
    
    /**
     * 查找高优先级未分配的需求
     */
    @Query("SELECT r FROM LoadTestRequirement r WHERE r.priority >= :minPriority AND r.assignee IS NULL AND r.status = 'APPROVED' ORDER BY r.priority DESC, r.createdAt ASC")
    List<LoadTestRequirement> findHighPriorityUnassignedRequirements(@Param("minPriority") Integer minPriority);
    
    /**
     * 检查需求编号是否存在
     */
    boolean existsByRequirementCode(String requirementCode);
}