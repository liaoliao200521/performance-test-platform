package com.performance.service;

import com.performance.model.LoadTestRequirement;
import com.performance.model.LoadTestRequirement.RequirementStatus;
import com.performance.model.LoadTestRequirement.RequirementType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// 添加分页相关的导入
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// 添加DTO导入
import com.performance.dto.LoadTestRequirementDTO;

/**
 * 压测需求管理Service接口
 */
public interface LoadTestRequirementService {
    
    /**
     * 创建压测需求
     * @param requirement 压测需求对象
     * @return 创建的压测需求
     */
    LoadTestRequirement createRequirement(LoadTestRequirement requirement);
    
    /**
     * 创建压测需求（从DTO）
     * @param requirementDTO 压测需求DTO对象
     * @return 创建的压测需求
     */
    LoadTestRequirement createRequirementFromDTO(LoadTestRequirementDTO requirementDTO);
    
    /**
     * 更新压测需求
     * @param id 需求ID
     * @param requirement 压测需求对象
     * @return 更新后的压测需求
     */
    LoadTestRequirement updateRequirement(Long id, LoadTestRequirement requirement);
    
    /**
     * 根据ID删除压测需求
     */
    void deleteRequirement(Long id);
    
    /**
     * 根据ID查找压测需求
     */
    Optional<LoadTestRequirement> findById(Long id);
    
    /**
     * 根据需求编号查找压测需求
     */
    Optional<LoadTestRequirement> findByRequirementCode(String requirementCode);
    
    /**
     * 查找所有压测需求
     */
    List<LoadTestRequirement> findAll();
    
    /**
     * 分页查找压测需求
     */
    Page<LoadTestRequirement> findAll(Pageable pageable);
    
    /**
     * 根据项目ID查找压测需求
     */
    List<LoadTestRequirement> findByProjectId(Long projectId);
    
    /**
     * 根据状态查找压测需求
     */
    List<LoadTestRequirement> findByStatus(RequirementStatus status);
    
    /**
     * 根据需求提出人查找压测需求
     */
    List<LoadTestRequirement> findByRequester(String requester);
    
    /**
     * 根据分配人查找压测需求
     */
    List<LoadTestRequirement> findByAssignee(String assignee);
    
    /**
     * 根据部门查找压测需求
     */
    List<LoadTestRequirement> findByDepartment(String department);
    
    /**
     * 根据需求类型查找压测需求
     */
    List<LoadTestRequirement> findByType(RequirementType type);
    
    /**
     * 根据优先级查找压测需求
     */
    List<LoadTestRequirement> findByPriority(Integer priority);
    
    /**
     * 根据多个条件查询压测需求
     */
    Page<LoadTestRequirement> findByConditions(Long projectId, RequirementStatus status, RequirementType type,
                                               String requester, String assignee, Integer priority, Pageable pageable);
    
    /**
     * 根据关键词搜索压测需求
     */
    Page<LoadTestRequirement> searchByKeyword(String keyword, Pageable pageable);
    
    /**
     * 根据时间范围查找压测需求
     */
    List<LoadTestRequirement> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找过期未完成的压测需求
     */
    List<LoadTestRequirement> findOverdueRequirements();
    
    /**
     * 查找即将到期的压测需求
     */
    List<LoadTestRequirement> findUpcomingDeadlines(int days);
    
    /**
     * 提交压测需求
     */
    LoadTestRequirement submitRequirement(Long id, String submitter);
    
    /**
     * 审核压测需求
     */
    LoadTestRequirement reviewRequirement(Long id, String reviewer, boolean approved, String comments);
    
    /**
     * 批准压测需求
     */
    LoadTestRequirement approveRequirement(Long id, String approver, String comments);
    
    /**
     * 拒绝压测需求
     */
    LoadTestRequirement rejectRequirement(Long id, String reviewer, String comments);
    
    /**
     * 分配压测需求
     */
    LoadTestRequirement assignRequirement(Long id, String assignee);
    
    /**
     * 开始执行压测需求
     */
    LoadTestRequirement startRequirement(Long id);
    
    /**
     * 完成压测需求
     */
    LoadTestRequirement completeRequirement(Long id);
    
    /**
     * 取消压测需求
     */
    LoadTestRequirement cancelRequirement(Long id, String reason);
    
    /**
     * 生成需求编号
     */
    String generateRequirementCode(Long projectId);
    
    /**
     * 验证需求编号是否唯一
     */
    boolean isRequirementCodeUnique(String requirementCode);
    
    /**
     * 获取需求统计信息
     */
    Map<String, Object> getRequirementStatistics();
    
    /**
     * 获取各状态需求数量统计
     */
    Map<RequirementStatus, Long> getStatusStatistics();
    
    /**
     * 获取各类型需求数量统计
     */
    Map<RequirementType, Long> getTypeStatistics();
    
    /**
     * 获取各优先级需求数量统计
     */
    Map<Integer, Long> getPriorityStatistics();
    
    /**
     * 获取各项目需求数量统计
     */
    Map<String, Object> getProjectStatistics();
    
    /**
     * 批量更新需求状态
     */
    List<LoadTestRequirement> batchUpdateStatus(List<Long> ids, RequirementStatus status);
    
    /**
     * 批量分配需求
     */
    List<LoadTestRequirement> batchAssignRequirements(List<Long> ids, String assignee);
    
    /**
     * 查找高优先级未分配的需求
     */
    List<LoadTestRequirement> findHighPriorityUnassignedRequirements(Integer minPriority);
    
    /**
     * 查找待审核的需求
     */
    List<LoadTestRequirement> findPendingReviewRequirements(String reviewer);
    
    /**
     * 导出需求数据
     */
    byte[] exportRequirements(List<Long> ids);
    
    /**
     * 导入需求数据
     */
    List<LoadTestRequirement> importRequirements(byte[] data);
}