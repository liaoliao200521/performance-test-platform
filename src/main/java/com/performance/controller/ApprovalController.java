package com.performance.controller;

import com.performance.common.ApiResponse;
import com.performance.model.ApprovalProcess;
import com.performance.model.ApprovalStep;
import com.performance.service.ApprovalService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批流程控制器
 * 提供审批流程和审批节点相关的RESTful API接口
 */
@RestController
@RequestMapping("/api/approval")
@Api(tags = "审批流程管理")
@CrossOrigin(origins = "*")
public class ApprovalController {
    
    @Autowired
    private ApprovalService approvalService;
    
    // 审批流程相关接口
    
    /**
     * 创建审批流程
     */
    @PostMapping("/processes")
    @ApiOperation("创建审批流程")
    public ResponseEntity<ApiResponse<ApprovalProcess>> createApprovalProcess(
            @ApiParam("审批流程信息") @RequestBody ApprovalProcess approvalProcess) {
        try {
            ApprovalProcess created = approvalService.createApprovalProcess(approvalProcess);
            return ResponseEntity.ok(ApiResponse.success(created, "审批流程创建成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批流程创建失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取测试计划的所有审批流程
     */
    @GetMapping("/processes/test-plan/{testPlanId}")
    @ApiOperation("获取测试计划的所有审批流程")
    public ResponseEntity<ApiResponse<List<ApprovalProcess>>> getApprovalProcessesByTestPlanId(
            @ApiParam("测试计划ID") @PathVariable Long testPlanId) {
        try {
            List<ApprovalProcess> processes = approvalService.getApprovalProcessesByTestPlanId(testPlanId);
            return ResponseEntity.ok(ApiResponse.success(processes, "审批流程获取成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批流程获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据ID获取审批流程
     */
    @GetMapping("/processes/{id}")
    @ApiOperation("根据ID获取审批流程")
    public ResponseEntity<ApiResponse<ApprovalProcess>> getApprovalProcessById(
            @ApiParam("审批流程ID") @PathVariable Long id) {
        try {
            ApprovalProcess process = approvalService.getApprovalProcessById(id);
            if (process != null) {
                return ResponseEntity.ok(ApiResponse.success(process, "审批流程获取成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("审批流程不存在"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批流程获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新审批流程
     */
    @PutMapping("/processes/{id}")
    @ApiOperation("更新审批流程")
    public ResponseEntity<ApiResponse<ApprovalProcess>> updateApprovalProcess(
            @ApiParam("审批流程ID") @PathVariable Long id,
            @ApiParam("审批流程信息") @RequestBody ApprovalProcess approvalProcess) {
        try {
            approvalProcess.setId(id);
            ApprovalProcess updated = approvalService.updateApprovalProcess(approvalProcess);
            return ResponseEntity.ok(ApiResponse.success(updated, "审批流程更新成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批流程更新失败: " + e.getMessage()));
        }
    }
    
    /**
     * 删除审批流程
     */
    @DeleteMapping("/processes/{id}")
    @ApiOperation("删除审批流程")
    public ResponseEntity<ApiResponse<Void>> deleteApprovalProcess(
            @ApiParam("审批流程ID") @PathVariable Long id) {
        try {
            approvalService.deleteApprovalProcess(id);
            return ResponseEntity.ok(ApiResponse.success(null, "审批流程删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批流程删除失败: " + e.getMessage()));
        }
    }
    
    // 审批节点相关接口
    
    /**
     * 创建审批节点
     */
    @PostMapping("/steps")
    @ApiOperation("创建审批节点")
    public ResponseEntity<ApiResponse<ApprovalStep>> createApprovalStep(
            @ApiParam("审批节点信息") @RequestBody ApprovalStep approvalStep) {
        try {
            ApprovalStep created = approvalService.createApprovalStep(approvalStep);
            return ResponseEntity.ok(ApiResponse.success(created, "审批节点创建成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批节点创建失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取审批流程的所有节点
     */
    @GetMapping("/steps/process/{processId}")
    @ApiOperation("获取审批流程的所有节点")
    public ResponseEntity<ApiResponse<List<ApprovalStep>>> getApprovalStepsByProcessId(
            @ApiParam("审批流程ID") @PathVariable Long processId) {
        try {
            List<ApprovalStep> steps = approvalService.getApprovalStepsByProcessId(processId);
            return ResponseEntity.ok(ApiResponse.success(steps, "审批节点获取成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批节点获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据ID获取审批节点
     */
    @GetMapping("/steps/{id}")
    @ApiOperation("根据ID获取审批节点")
    public ResponseEntity<ApiResponse<ApprovalStep>> getApprovalStepById(
            @ApiParam("审批节点ID") @PathVariable Long id) {
        try {
            ApprovalStep step = approvalService.getApprovalStepById(id);
            if (step != null) {
                return ResponseEntity.ok(ApiResponse.success(step, "审批节点获取成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("审批节点不存在"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批节点获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新审批节点
     */
    @PutMapping("/steps/{id}")
    @ApiOperation("更新审批节点")
    public ResponseEntity<ApiResponse<ApprovalStep>> updateApprovalStep(
            @ApiParam("审批节点ID") @PathVariable Long id,
            @ApiParam("审批节点信息") @RequestBody ApprovalStep approvalStep) {
        try {
            approvalStep.setId(id);
            ApprovalStep updated = approvalService.updateApprovalStep(approvalStep);
            return ResponseEntity.ok(ApiResponse.success(updated, "审批节点更新成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批节点更新失败: " + e.getMessage()));
        }
    }
    
    /**
     * 删除审批节点
     */
    @DeleteMapping("/steps/{id}")
    @ApiOperation("删除审批节点")
    public ResponseEntity<ApiResponse<Void>> deleteApprovalStep(
            @ApiParam("审批节点ID") @PathVariable Long id) {
        try {
            approvalService.deleteApprovalStep(id);
            return ResponseEntity.ok(ApiResponse.success(null, "审批节点删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批节点删除失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取待处理的审批节点
     */
    @GetMapping("/steps/pending/{approver}")
    @ApiOperation("获取待处理的审批节点")
    public ResponseEntity<ApiResponse<List<ApprovalStep>>> getPendingApprovals(
            @ApiParam("审批人") @PathVariable String approver) {
        try {
            List<ApprovalStep> steps = approvalService.getPendingApprovals(approver);
            return ResponseEntity.ok(ApiResponse.success(steps, "待处理审批节点获取成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("待处理审批节点获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 审批节点
     */
    @PostMapping("/steps/{id}/approve")
    @ApiOperation("审批节点")
    public ResponseEntity<ApiResponse<ApprovalStep>> approveStep(
            @ApiParam("审批节点ID") @PathVariable Long id,
            @ApiParam("审批人") @RequestParam String approver,
            @ApiParam("是否批准") @RequestParam boolean approved,
            @ApiParam("审批意见") @RequestParam(required = false) String comment) {
        try {
            ApprovalStep step = approvalService.approveStep(id, approver, approved, comment);
            return ResponseEntity.ok(ApiResponse.success(step, "审批节点处理成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("审批节点处理失败: " + e.getMessage()));
        }
    }
}