package com.performance.service.impl;

import com.performance.model.LoadTestRequirement;
import com.performance.model.LoadTestRequirement.RequirementStatus;
import com.performance.model.LoadTestRequirement.RequirementType;
import com.performance.model.Project;
import com.performance.repository.LoadTestRequirementRepository;
import com.performance.repository.ProjectRepository;
import com.performance.service.LoadTestRequirementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 添加DTO导入
import com.performance.dto.LoadTestRequirementDTO;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 压测需求管理Service实现类
 */
@Service
@Transactional
public class LoadTestRequirementServiceImpl implements LoadTestRequirementService {
    
    private static final Logger logger = LoggerFactory.getLogger(LoadTestRequirementServiceImpl.class);
    
    @Autowired
    private LoadTestRequirementRepository requirementRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Override
    public LoadTestRequirement createRequirement(LoadTestRequirement requirement) {
        logger.info("Creating load test requirement: {}", requirement.getName());
        
        // 预处理：如果提供了projectId但没有设置project对象，则根据projectId查找并设置project对象
        if (requirement.getProjectId() != null && requirement.getProject() == null) {
            projectRepository.findById(requirement.getProjectId()).ifPresent(requirement::setProject);
        }
        
        // 预处理：生成需求编号（如果未提供）
        if (requirement.getRequirementCode() == null || requirement.getRequirementCode().isEmpty()) {
            if (requirement.getProject() != null) {
                requirement.setRequirementCode(generateRequirementCode(requirement.getProject().getId()));
            }
        }
        
        // 验证必填字段
        validateRequirement(requirement);
        
        // 验证需求编号唯一性
        if (!isRequirementCodeUnique(requirement.getRequirementCode())) {
            throw new IllegalArgumentException("需求编号已存在: " + requirement.getRequirementCode());
        }
        
        // 设置默认状态
        if (requirement.getStatus() == null) {
            requirement.setStatus(RequirementStatus.DRAFT);
        }
        
        // 保存需求
        LoadTestRequirement savedRequirement = requirementRepository.save(requirement);
        logger.info("Created load test requirement with ID: {}", savedRequirement.getId());
        
        return savedRequirement;
    }
    
    @Override
    public LoadTestRequirement createRequirementFromDTO(LoadTestRequirementDTO requirementDTO) {
        // 将DTO转换为实体对象
        LoadTestRequirement requirement = new LoadTestRequirement();
        requirement.setName(requirementDTO.getName());
        requirement.setDescription(requirementDTO.getDescription());
        requirement.setRequester(requirementDTO.getRequester());
        requirement.setDepartment(requirementDTO.getDepartment());
        requirement.setExpectedStartTime(requirementDTO.getExpectedStartTime());
        requirement.setExpectedEndTime(requirementDTO.getExpectedEndTime());
        requirement.setPriority(requirementDTO.getPriority());
        requirement.setStatus(requirementDTO.getStatus());
        requirement.setType(requirementDTO.getType());
        requirement.setTargetSystem(requirementDTO.getTargetSystem());
        requirement.setTestObjectives(requirementDTO.getTestObjectives());
        requirement.setAcceptanceCriteria(requirementDTO.getAcceptanceCriteria());
        requirement.setTechnicalRequirements(requirementDTO.getTechnicalRequirements());
        requirement.setEnvironmentRequirements(requirementDTO.getEnvironmentRequirements());
        requirement.setDataRequirements(requirementDTO.getDataRequirements());
        requirement.setRiskAssessment(requirementDTO.getRiskAssessment());
        requirement.setAssignee(requirementDTO.getAssignee());
        requirement.setReviewer(requirementDTO.getReviewer());
        requirement.setReviewedAt(requirementDTO.getReviewedAt());
        requirement.setReviewComments(requirementDTO.getReviewComments());
        requirement.setApprovedAt(requirementDTO.getApprovedAt());
        requirement.setApprover(requirementDTO.getApprover());
        requirement.setApprovalComments(requirementDTO.getApprovalComments());
        
        // 设置projectId，让后续处理逻辑处理转换为project对象
        if (requirementDTO.getProjectId() != null) {
            requirement.setProjectId(requirementDTO.getProjectId());
        }
        
        // 调用原有的创建方法
        return createRequirement(requirement);
    }
    
    @Override
    public LoadTestRequirement updateRequirement(Long id, LoadTestRequirement requirement) {
        logger.info("Updating load test requirement with ID: {}", id);
        
        Optional<LoadTestRequirement> existingOpt = requirementRepository.findById(id);
        if (!existingOpt.isPresent()) {
            throw new IllegalArgumentException("需求不存在，ID: " + id);
        }
        
        LoadTestRequirement existing = existingOpt.get();
        
        // 更新可修改字段
        updateRequirementFields(existing, requirement);
        
        // 保存更新
        LoadTestRequirement updatedRequirement = requirementRepository.save(existing);
        logger.info("Updated load test requirement with ID: {}", updatedRequirement.getId());
        
        return updatedRequirement;
    }
    
    @Override
    public void deleteRequirement(Long id) {
        logger.info("Deleting load test requirement with ID: {}", id);
        
        if (!requirementRepository.existsById(id)) {
            throw new IllegalArgumentException("需求不存在，ID: " + id);
        }
        
        requirementRepository.deleteById(id);
        logger.info("Deleted load test requirement with ID: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<LoadTestRequirement> findById(Long id) {
        return requirementRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<LoadTestRequirement> findByRequirementCode(String requirementCode) {
        return requirementRepository.findByRequirementCode(requirementCode);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findAll() {
        return requirementRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LoadTestRequirement> findAll(Pageable pageable) {
        return requirementRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findByProjectId(Long projectId) {
        return requirementRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findByStatus(RequirementStatus status) {
        return requirementRepository.findByStatusOrderByPriorityDescCreatedAtDesc(status);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findByRequester(String requester) {
        return requirementRepository.findByRequesterOrderByCreatedAtDesc(requester);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findByAssignee(String assignee) {
        return requirementRepository.findByAssigneeOrderByCreatedAtDesc(assignee);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findByDepartment(String department) {
        return requirementRepository.findByDepartmentOrderByCreatedAtDesc(department);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findByType(RequirementType type) {
        return requirementRepository.findByTypeOrderByPriorityDescCreatedAtDesc(type);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findByPriority(Integer priority) {
        return requirementRepository.findByPriorityOrderByCreatedAtDesc(priority);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LoadTestRequirement> findByConditions(Long projectId, RequirementStatus status, RequirementType type,
                                                     String requester, String assignee, Integer priority, Pageable pageable) {
        return requirementRepository.findByConditions(projectId, status, type, requester, assignee, priority, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LoadTestRequirement> searchByKeyword(String keyword, Pageable pageable) {
        return requirementRepository.searchByKeyword(keyword, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return requirementRepository.findByTimeRange(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findOverdueRequirements() {
        return requirementRepository.findOverdueRequirements(LocalDateTime.now());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findUpcomingDeadlines(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusDays(days);
        return requirementRepository.findUpcomingDeadlines(now, future);
    }
    
    @Override
    public LoadTestRequirement submitRequirement(Long id, String submitter) {
        logger.info("Submitting requirement with ID: {} by {}", id, submitter);
        
        LoadTestRequirement requirement = getRequirementById(id);
        
        if (requirement.getStatus() != RequirementStatus.DRAFT) {
            throw new IllegalStateException("只有草稿状态的需求可以提交");
        }
        
        requirement.setStatus(RequirementStatus.SUBMITTED);
        
        return requirementRepository.save(requirement);
    }
    
    @Override
    public LoadTestRequirement reviewRequirement(Long id, String reviewer, boolean approved, String comments) {
        logger.info("Reviewing requirement with ID: {} by {}, approved: {}", id, reviewer, approved);
        
        LoadTestRequirement requirement = getRequirementById(id);
        
        if (requirement.getStatus() != RequirementStatus.SUBMITTED) {
            throw new IllegalStateException("只有已提交状态的需求可以审核");
        }
        
        requirement.setReviewer(reviewer);
        requirement.setReviewedAt(LocalDateTime.now());
        requirement.setReviewComments(comments);
        requirement.setStatus(approved ? RequirementStatus.APPROVED : RequirementStatus.REJECTED);
        
        return requirementRepository.save(requirement);
    }
    
    @Override
    public LoadTestRequirement approveRequirement(Long id, String approver, String comments) {
        logger.info("Approving requirement with ID: {} by {}", id, approver);
        
        LoadTestRequirement requirement = getRequirementById(id);
        
        if (requirement.getStatus() != RequirementStatus.UNDER_REVIEW) {
            throw new IllegalStateException("只有审核中状态的需求可以批准");
        }
        
        requirement.setApprover(approver);
        requirement.setApprovedAt(LocalDateTime.now());
        requirement.setApprovalComments(comments);
        requirement.setStatus(RequirementStatus.APPROVED);
        
        return requirementRepository.save(requirement);
    }
    
    @Override
    public LoadTestRequirement rejectRequirement(Long id, String reviewer, String comments) {
        logger.info("Rejecting requirement with ID: {} by {}", id, reviewer);
        
        LoadTestRequirement requirement = getRequirementById(id);
        
        requirement.setReviewer(reviewer);
        requirement.setReviewedAt(LocalDateTime.now());
        requirement.setReviewComments(comments);
        requirement.setStatus(RequirementStatus.REJECTED);
        
        return requirementRepository.save(requirement);
    }
    
    @Override
    public LoadTestRequirement assignRequirement(Long id, String assignee) {
        logger.info("Assigning requirement with ID: {} to {}", id, assignee);
        
        LoadTestRequirement requirement = getRequirementById(id);
        requirement.setAssignee(assignee);
        
        return requirementRepository.save(requirement);
    }
    
    @Override
    public LoadTestRequirement startRequirement(Long id) {
        logger.info("Starting requirement with ID: {}", id);
        
        LoadTestRequirement requirement = getRequirementById(id);
        
        if (requirement.getStatus() != RequirementStatus.APPROVED) {
            throw new IllegalStateException("只有已批准状态的需求可以开始执行");
        }
        
        requirement.setStatus(RequirementStatus.IN_PROGRESS);
        
        return requirementRepository.save(requirement);
    }
    
    @Override
    public LoadTestRequirement completeRequirement(Long id) {
        logger.info("Completing requirement with ID: {}", id);
        
        LoadTestRequirement requirement = getRequirementById(id);
        
        if (requirement.getStatus() != RequirementStatus.IN_PROGRESS) {
            throw new IllegalStateException("只有执行中状态的需求可以完成");
        }
        
        requirement.setStatus(RequirementStatus.COMPLETED);
        
        return requirementRepository.save(requirement);
    }
    
    @Override
    public LoadTestRequirement cancelRequirement(Long id, String reason) {
        logger.info("Cancelling requirement with ID: {} with reason: {}", id, reason);
        
        LoadTestRequirement requirement = getRequirementById(id);
        requirement.setStatus(RequirementStatus.CANCELLED);
        requirement.setReviewComments(reason);
        
        return requirementRepository.save(requirement);
    }
    
    @Override
    public String generateRequirementCode(Long projectId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "REQ-" + projectId + "-" + timestamp;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isRequirementCodeUnique(String requirementCode) {
        return !requirementRepository.existsByRequirementCode(requirementCode);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getRequirementStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        long totalCount = requirementRepository.count();
        statistics.put("totalCount", totalCount);
        
        List<LoadTestRequirement> overdue = findOverdueRequirements();
        statistics.put("overdueCount", overdue.size());
        
        List<LoadTestRequirement> upcoming = findUpcomingDeadlines(7);
        statistics.put("upcomingDeadlineCount", upcoming.size());
        
        statistics.put("statusStatistics", getStatusStatistics());
        statistics.put("typeStatistics", getTypeStatistics());
        statistics.put("priorityStatistics", getPriorityStatistics());
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<RequirementStatus, Long> getStatusStatistics() {
        List<Object[]> results = requirementRepository.countByStatus();
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (RequirementStatus) row[0],
                        row -> (Long) row[1],
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<RequirementType, Long> getTypeStatistics() {
        List<Object[]> results = requirementRepository.countByType();
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (RequirementType) row[0],
                        row -> (Long) row[1],
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<Integer, Long> getPriorityStatistics() {
        List<Object[]> results = requirementRepository.countByPriority();
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (Integer) row[0],
                        row -> (Long) row[1],
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getProjectStatistics() {
        List<Object[]> results = requirementRepository.countByProject();
        Map<String, Object> projectStats = new HashMap<>();
        
        for (Object[] row : results) {
            Map<String, Object> projectInfo = new HashMap<>();
            projectInfo.put("projectId", row[0]);
            projectInfo.put("projectName", row[1]);
            projectInfo.put("requirementCount", row[2]);
            projectStats.put("project_" + row[0], projectInfo);
        }
        
        return projectStats;
    }
    
    @Override
    public List<LoadTestRequirement> batchUpdateStatus(List<Long> ids, RequirementStatus status) {
        logger.info("Batch updating status for {} requirements to {}", ids.size(), status);
        
        List<LoadTestRequirement> requirements = new ArrayList<>();
        for (Long id : ids) {
            Optional<LoadTestRequirement> reqOpt = requirementRepository.findById(id);
            if (reqOpt.isPresent()) {
                LoadTestRequirement req = reqOpt.get();
                req.setStatus(status);
                requirements.add(requirementRepository.save(req));
            }
        }
        
        return requirements;
    }
    
    @Override
    public List<LoadTestRequirement> batchAssignRequirements(List<Long> ids, String assignee) {
        logger.info("Batch assigning {} requirements to {}", ids.size(), assignee);
        
        List<LoadTestRequirement> requirements = new ArrayList<>();
        for (Long id : ids) {
            Optional<LoadTestRequirement> reqOpt = requirementRepository.findById(id);
            if (reqOpt.isPresent()) {
                LoadTestRequirement req = reqOpt.get();
                req.setAssignee(assignee);
                requirements.add(requirementRepository.save(req));
            }
        }
        
        return requirements;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findHighPriorityUnassignedRequirements(Integer minPriority) {
        return requirementRepository.findHighPriorityUnassignedRequirements(minPriority);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoadTestRequirement> findPendingReviewRequirements(String reviewer) {
        return requirementRepository.findByReviewerAndStatusOrderByCreatedAtDesc(reviewer, RequirementStatus.UNDER_REVIEW);
    }
    
    @Override
    public byte[] exportRequirements(List<Long> ids) {
        // TODO: 实现需求数据导出功能
        logger.info("Exporting {} requirements", ids.size());
        throw new UnsupportedOperationException("导出功能待实现");
    }
    
    @Override
    public List<LoadTestRequirement> importRequirements(byte[] data) {
        // TODO: 实现需求数据导入功能
        logger.info("Importing requirements from data");
        throw new UnsupportedOperationException("导入功能待实现");
    }
    
    // 私有辅助方法
    
    private LoadTestRequirement getRequirementById(Long id) {
        return requirementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("需求不存在，ID: " + id));
    }
    
    private void validateRequirement(LoadTestRequirement requirement) {
        if (requirement.getName() == null || requirement.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("需求名称不能为空");
        }
        
        // 检查是否提供了project对象或projectId
        if (requirement.getProject() == null && requirement.getProjectId() == null) {
            throw new IllegalArgumentException("所属项目不能为空");
        }
        
        if (requirement.getRequester() == null || requirement.getRequester().trim().isEmpty()) {
            throw new IllegalArgumentException("需求提出人不能为空");
        }
        
        if (requirement.getExpectedStartTime() == null) {
            throw new IllegalArgumentException("期望开始时间不能为空");
        }
        
        if (requirement.getExpectedEndTime() == null) {
            throw new IllegalArgumentException("期望完成时间不能为空");
        }
        
        if (requirement.getExpectedStartTime().isAfter(requirement.getExpectedEndTime())) {
            throw new IllegalArgumentException("期望开始时间不能晚于期望完成时间");
        }
    }
    
    private void updateRequirementFields(LoadTestRequirement existing, LoadTestRequirement updated) {
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getDescription() != null) {
            existing.setDescription(updated.getDescription());
        }
        if (updated.getProject() != null) {
            existing.setProject(updated.getProject());
        }
        if (updated.getDepartment() != null) {
            existing.setDepartment(updated.getDepartment());
        }
        if (updated.getExpectedStartTime() != null) {
            existing.setExpectedStartTime(updated.getExpectedStartTime());
        }
        if (updated.getExpectedEndTime() != null) {
            existing.setExpectedEndTime(updated.getExpectedEndTime());
        }
        if (updated.getPriority() != null) {
            existing.setPriority(updated.getPriority());
        }
        if (updated.getType() != null) {
            existing.setType(updated.getType());
        }
        if (updated.getTargetSystem() != null) {
            existing.setTargetSystem(updated.getTargetSystem());
        }
        if (updated.getTestObjectives() != null) {
            existing.setTestObjectives(updated.getTestObjectives());
        }
        if (updated.getAcceptanceCriteria() != null) {
            existing.setAcceptanceCriteria(updated.getAcceptanceCriteria());
        }
        if (updated.getTechnicalRequirements() != null) {
            existing.setTechnicalRequirements(updated.getTechnicalRequirements());
        }
        if (updated.getEnvironmentRequirements() != null) {
            existing.setEnvironmentRequirements(updated.getEnvironmentRequirements());
        }
        if (updated.getDataRequirements() != null) {
            existing.setDataRequirements(updated.getDataRequirements());
        }
        if (updated.getRiskAssessment() != null) {
            existing.setRiskAssessment(updated.getRiskAssessment());
        }
    }
}