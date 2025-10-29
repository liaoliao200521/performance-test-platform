package com.performance.controller;

import com.performance.model.LoadTestRequirement;
import com.performance.model.LoadTestRequirement.RequirementStatus;
import com.performance.model.LoadTestRequirement.RequirementType;
import com.performance.service.LoadTestRequirementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// 添加验证相关的导入
import javax.validation.Validator;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 压测需求管理Controller
 */
@Api(tags = "压测需求管理")
@RestController
@RequestMapping("/api/requirements")
@CrossOrigin(origins = "*")
public class LoadTestRequirementController {
    
    private static final Logger logger = LoggerFactory.getLogger(LoadTestRequirementController.class);
    
    @Autowired
    private LoadTestRequirementService requirementService;
    
    // 注入Validator
    @Autowired
    private Validator validator;
    
    @ApiOperation("创建压测需求")
    @PostMapping
    public ResponseEntity<LoadTestRequirement> createRequirement(
            @RequestBody com.performance.dto.LoadTestRequirementDTO requirementDTO) {
        try {
            LoadTestRequirement created = requirementService.createRequirementFromDTO(requirementDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            logger.error("创建压测需求失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("创建压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("更新压测需求")
    @PutMapping("/{id}")
    public ResponseEntity<LoadTestRequirement> updateRequirement(
            @ApiParam("需求ID") @PathVariable Long id,
            @Valid @RequestBody LoadTestRequirement requirement) {
        try {
            LoadTestRequirement updated = requirementService.updateRequirement(id, requirement);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            logger.error("更新压测需求失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("更新压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("删除压测需求")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequirement(
            @ApiParam("需求ID") @PathVariable Long id) {
        try {
            requirementService.deleteRequirement(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            logger.error("删除压测需求失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("删除压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("根据ID查询压测需求")
    @GetMapping("/{id}")
    public ResponseEntity<LoadTestRequirement> getRequirementById(
            @ApiParam("需求ID") @PathVariable Long id) {
        Optional<LoadTestRequirement> requirement = requirementService.findById(id);
        return requirement.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("根据需求编号查询压测需求")
    @GetMapping("/code/{requirementCode}")
    public ResponseEntity<LoadTestRequirement> getRequirementByCode(
            @ApiParam("需求编号") @PathVariable String requirementCode) {
        Optional<LoadTestRequirement> requirement = requirementService.findByRequirementCode(requirementCode);
        return requirement.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("分页查询所有压测需求")
    @GetMapping
    public ResponseEntity<Page<LoadTestRequirement>> getAllRequirements(
            @ApiParam("页码") @RequestParam(defaultValue = "0") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LoadTestRequirement> requirements = requirementService.findAll(pageable);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("根据项目ID查询压测需求")
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<LoadTestRequirement>> getRequirementsByProject(
            @ApiParam("项目ID") @PathVariable Long projectId) {
        List<LoadTestRequirement> requirements = requirementService.findByProjectId(projectId);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("根据状态查询压测需求")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<LoadTestRequirement>> getRequirementsByStatus(
            @ApiParam("需求状态") @PathVariable RequirementStatus status) {
        List<LoadTestRequirement> requirements = requirementService.findByStatus(status);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("根据需求提出人查询压测需求")
    @GetMapping("/requester/{requester}")
    public ResponseEntity<List<LoadTestRequirement>> getRequirementsByRequester(
            @ApiParam("需求提出人") @PathVariable String requester) {
        List<LoadTestRequirement> requirements = requirementService.findByRequester(requester);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("根据分配人查询压测需求")
    @GetMapping("/assignee/{assignee}")
    public ResponseEntity<List<LoadTestRequirement>> getRequirementsByAssignee(
            @ApiParam("分配人") @PathVariable String assignee) {
        List<LoadTestRequirement> requirements = requirementService.findByAssignee(assignee);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("根据部门查询压测需求")
    @GetMapping("/department/{department}")
    public ResponseEntity<List<LoadTestRequirement>> getRequirementsByDepartment(
            @ApiParam("部门") @PathVariable String department) {
        List<LoadTestRequirement> requirements = requirementService.findByDepartment(department);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("根据需求类型查询压测需求")
    @GetMapping("/type/{type}")
    public ResponseEntity<List<LoadTestRequirement>> getRequirementsByType(
            @ApiParam("需求类型") @PathVariable RequirementType type) {
        List<LoadTestRequirement> requirements = requirementService.findByType(type);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("根据优先级查询压测需求")
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<LoadTestRequirement>> getRequirementsByPriority(
            @ApiParam("优先级") @PathVariable Integer priority) {
        List<LoadTestRequirement> requirements = requirementService.findByPriority(priority);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("多条件查询压测需求")
    @GetMapping("/search")
    public ResponseEntity<Page<LoadTestRequirement>> searchRequirements(
            @ApiParam("项目ID") @RequestParam(required = false) Long projectId,
            @ApiParam("需求状态") @RequestParam(required = false) RequirementStatus status,
            @ApiParam("需求类型") @RequestParam(required = false) RequirementType type,
            @ApiParam("需求提出人") @RequestParam(required = false) String requester,
            @ApiParam("分配人") @RequestParam(required = false) String assignee,
            @ApiParam("优先级") @RequestParam(required = false) Integer priority,
            @ApiParam("页码") @RequestParam(defaultValue = "0") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<LoadTestRequirement> requirements = requirementService.findByConditions(
                projectId, status, type, requester, assignee, priority, pageable);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("关键词搜索压测需求")
    @GetMapping("/search/keyword")
    public ResponseEntity<Page<LoadTestRequirement>> searchByKeyword(
            @ApiParam("搜索关键词") @RequestParam String keyword,
            @ApiParam("页码") @RequestParam(defaultValue = "0") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<LoadTestRequirement> requirements = requirementService.searchByKeyword(keyword, pageable);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("根据时间范围查询压测需求")
    @GetMapping("/timerange")
    public ResponseEntity<List<LoadTestRequirement>> getRequirementsByTimeRange(
            @ApiParam("开始时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @ApiParam("结束时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        List<LoadTestRequirement> requirements = requirementService.findByTimeRange(startTime, endTime);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("查询过期未完成的压测需求")
    @GetMapping("/overdue")
    public ResponseEntity<List<LoadTestRequirement>> getOverdueRequirements() {
        List<LoadTestRequirement> requirements = requirementService.findOverdueRequirements();
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("查询即将到期的压测需求")
    @GetMapping("/upcoming-deadlines")
    public ResponseEntity<List<LoadTestRequirement>> getUpcomingDeadlines(
            @ApiParam("天数") @RequestParam(defaultValue = "7") int days) {
        List<LoadTestRequirement> requirements = requirementService.findUpcomingDeadlines(days);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("提交压测需求")
    @PostMapping("/{id}/submit")
    public ResponseEntity<LoadTestRequirement> submitRequirement(
            @ApiParam("需求ID") @PathVariable Long id,
            @ApiParam("提交人") @RequestParam String submitter) {
        try {
            LoadTestRequirement requirement = requirementService.submitRequirement(id, submitter);
            return ResponseEntity.ok(requirement);
        } catch (IllegalStateException | IllegalArgumentException e) {
            logger.error("提交压测需求失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("提交压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("审核压测需求")
    @PostMapping("/{id}/review")
    public ResponseEntity<LoadTestRequirement> reviewRequirement(
            @ApiParam("需求ID") @PathVariable Long id,
            @ApiParam("审核人") @RequestParam String reviewer,
            @ApiParam("是否通过") @RequestParam boolean approved,
            @ApiParam("审核意见") @RequestParam(required = false) String comments) {
        try {
            LoadTestRequirement requirement = requirementService.reviewRequirement(id, reviewer, approved, comments);
            return ResponseEntity.ok(requirement);
        } catch (IllegalStateException | IllegalArgumentException e) {
            logger.error("审核压测需求失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("审核压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("批准压测需求")
    @PostMapping("/{id}/approve")
    public ResponseEntity<LoadTestRequirement> approveRequirement(
            @ApiParam("需求ID") @PathVariable Long id,
            @ApiParam("批准人") @RequestParam String approver,
            @ApiParam("批准意见") @RequestParam(required = false) String comments) {
        try {
            LoadTestRequirement requirement = requirementService.approveRequirement(id, approver, comments);
            return ResponseEntity.ok(requirement);
        } catch (IllegalStateException | IllegalArgumentException e) {
            logger.error("批准压测需求失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("批准压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("拒绝压测需求")
    @PostMapping("/{id}/reject")
    public ResponseEntity<LoadTestRequirement> rejectRequirement(
            @ApiParam("需求ID") @PathVariable Long id,
            @ApiParam("审核人") @RequestParam String reviewer,
            @ApiParam("拒绝原因") @RequestParam String comments) {
        try {
            LoadTestRequirement requirement = requirementService.rejectRequirement(id, reviewer, comments);
            return ResponseEntity.ok(requirement);
        } catch (IllegalStateException | IllegalArgumentException e) {
            logger.error("拒绝压测需求失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("拒绝压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("分配压测需求")
    @PostMapping("/{id}/assign")
    public ResponseEntity<LoadTestRequirement> assignRequirement(
            @ApiParam("需求ID") @PathVariable Long id,
            @ApiParam("分配人") @RequestParam String assignee) {
        try {
            LoadTestRequirement requirement = requirementService.assignRequirement(id, assignee);
            return ResponseEntity.ok(requirement);
        } catch (IllegalArgumentException e) {
            logger.error("分配压测需求失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("分配压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("开始执行压测需求")
    @PostMapping("/{id}/start")
    public ResponseEntity<LoadTestRequirement> startRequirement(
            @ApiParam("需求ID") @PathVariable Long id) {
        try {
            LoadTestRequirement requirement = requirementService.startRequirement(id);
            return ResponseEntity.ok(requirement);
        } catch (IllegalStateException | IllegalArgumentException e) {
            logger.error("开始执行压测需求失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("开始执行压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("完成压测需求")
    @PostMapping("/{id}/complete")
    public ResponseEntity<LoadTestRequirement> completeRequirement(
            @ApiParam("需求ID") @PathVariable Long id) {
        try {
            LoadTestRequirement requirement = requirementService.completeRequirement(id);
            return ResponseEntity.ok(requirement);
        } catch (IllegalStateException | IllegalArgumentException e) {
            logger.error("完成压测需求失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("完成压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("取消压测需求")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<LoadTestRequirement> cancelRequirement(
            @ApiParam("需求ID") @PathVariable Long id,
            @ApiParam("取消原因") @RequestParam String reason) {
        try {
            LoadTestRequirement requirement = requirementService.cancelRequirement(id, reason);
            return ResponseEntity.ok(requirement);
        } catch (IllegalArgumentException e) {
            logger.error("取消压测需求失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("取消压测需求时发生未知错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("生成需求编号")
    @GetMapping("/generate-code/{projectId}")
    public ResponseEntity<Map<String, String>> generateRequirementCode(
            @ApiParam("项目ID") @PathVariable Long projectId) {
        String code = requirementService.generateRequirementCode(projectId);
        return ResponseEntity.ok(Map.of("requirementCode", code));
    }
    
    @ApiOperation("检查需求编号唯一性")
    @GetMapping("/check-code/{requirementCode}")
    public ResponseEntity<Map<String, Boolean>> checkRequirementCodeUnique(
            @ApiParam("需求编号") @PathVariable String requirementCode) {
        boolean isUnique = requirementService.isRequirementCodeUnique(requirementCode);
        return ResponseEntity.ok(Map.of("isUnique", isUnique));
    }
    
    @ApiOperation("获取需求统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getRequirementStatistics() {
        Map<String, Object> statistics = requirementService.getRequirementStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取各状态需求数量统计")
    @GetMapping("/statistics/status")
    public ResponseEntity<Map<RequirementStatus, Long>> getStatusStatistics() {
        Map<RequirementStatus, Long> statistics = requirementService.getStatusStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取各类型需求数量统计")
    @GetMapping("/statistics/type")
    public ResponseEntity<Map<RequirementType, Long>> getTypeStatistics() {
        Map<RequirementType, Long> statistics = requirementService.getTypeStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取各优先级需求数量统计")
    @GetMapping("/statistics/priority")
    public ResponseEntity<Map<Integer, Long>> getPriorityStatistics() {
        Map<Integer, Long> statistics = requirementService.getPriorityStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取各项目需求数量统计")
    @GetMapping("/statistics/project")
    public ResponseEntity<Map<String, Object>> getProjectStatistics() {
        Map<String, Object> statistics = requirementService.getProjectStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("批量更新需求状态")
    @PostMapping("/batch/update-status")
    public ResponseEntity<List<LoadTestRequirement>> batchUpdateStatus(
            @ApiParam("需求ID列表") @RequestBody List<Long> ids,
            @ApiParam("目标状态") @RequestParam RequirementStatus status) {
        try {
            List<LoadTestRequirement> requirements = requirementService.batchUpdateStatus(ids, status);
            return ResponseEntity.ok(requirements);
        } catch (Exception e) {
            logger.error("批量更新需求状态时发生错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("批量分配需求")
    @PostMapping("/batch/assign")
    public ResponseEntity<List<LoadTestRequirement>> batchAssignRequirements(
            @ApiParam("需求ID列表") @RequestBody List<Long> ids,
            @ApiParam("分配人") @RequestParam String assignee) {
        try {
            List<LoadTestRequirement> requirements = requirementService.batchAssignRequirements(ids, assignee);
            return ResponseEntity.ok(requirements);
        } catch (Exception e) {
            logger.error("批量分配需求时发生错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("查询高优先级未分配的需求")
    @GetMapping("/high-priority-unassigned")
    public ResponseEntity<List<LoadTestRequirement>> getHighPriorityUnassignedRequirements(
            @ApiParam("最低优先级") @RequestParam(defaultValue = "4") Integer minPriority) {
        List<LoadTestRequirement> requirements = requirementService.findHighPriorityUnassignedRequirements(minPriority);
        return ResponseEntity.ok(requirements);
    }
    
    @ApiOperation("查询待审核的需求")
    @GetMapping("/pending-review/{reviewer}")
    public ResponseEntity<List<LoadTestRequirement>> getPendingReviewRequirements(
            @ApiParam("审核人") @PathVariable String reviewer) {
        List<LoadTestRequirement> requirements = requirementService.findPendingReviewRequirements(reviewer);
        return ResponseEntity.ok(requirements);
    }
}