package com.performance.controller;

import com.performance.common.ApiResponse;
import com.performance.model.RiskAssessment;
import com.performance.model.RiskResponse;
import com.performance.model.RollbackPlan;
import com.performance.service.RiskManagementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 风险管理控制器
 * 提供风险评估、风险应对方案和回滚方案相关的RESTful API接口
 */
@RestController
@RequestMapping("/api/risk-management")
@Api(tags = "风险管理")
@CrossOrigin(origins = "*")
public class RiskManagementController {
    
    @Autowired
    private RiskManagementService riskManagementService;
    
    // 风险评估相关接口
    
    /**
     * 创建风险评估
     */
    @PostMapping("/assessments")
    @ApiOperation("创建风险评估")
    public ResponseEntity<ApiResponse<RiskAssessment>> createRiskAssessment(
            @ApiParam("风险评估信息") @RequestBody RiskAssessment riskAssessment) {
        try {
            RiskAssessment created = riskManagementService.createRiskAssessment(riskAssessment);
            return ResponseEntity.ok(ApiResponse.success(created, "风险评估创建成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险评估创建失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取测试计划的所有风险评估
     */
    @GetMapping("/assessments/test-plan/{testPlanId}")
    @ApiOperation("获取测试计划的所有风险评估")
    public ResponseEntity<ApiResponse<List<RiskAssessment>>> getRiskAssessmentsByTestPlanId(
            @ApiParam("测试计划ID") @PathVariable Long testPlanId) {
        try {
            List<RiskAssessment> assessments = riskManagementService.getRiskAssessmentsByTestPlanId(testPlanId);
            return ResponseEntity.ok(ApiResponse.success(assessments, "风险评估获取成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险评估获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据ID获取风险评估
     */
    @GetMapping("/assessments/{id}")
    @ApiOperation("根据ID获取风险评估")
    public ResponseEntity<ApiResponse<RiskAssessment>> getRiskAssessmentById(
            @ApiParam("风险评估ID") @PathVariable Long id) {
        try {
            RiskAssessment assessment = riskManagementService.getRiskAssessmentById(id);
            if (assessment != null) {
                return ResponseEntity.ok(ApiResponse.success(assessment, "风险评估获取成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("风险评估不存在"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险评估获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新风险评估
     */
    @PutMapping("/assessments/{id}")
    @ApiOperation("更新风险评估")
    public ResponseEntity<ApiResponse<RiskAssessment>> updateRiskAssessment(
            @ApiParam("风险评估ID") @PathVariable Long id,
            @ApiParam("风险评估信息") @RequestBody RiskAssessment riskAssessment) {
        try {
            riskAssessment.setId(id);
            RiskAssessment updated = riskManagementService.updateRiskAssessment(riskAssessment);
            return ResponseEntity.ok(ApiResponse.success(updated, "风险评估更新成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险评估更新失败: " + e.getMessage()));
        }
    }
    
    /**
     * 删除风险评估
     */
    @DeleteMapping("/assessments/{id}")
    @ApiOperation("删除风险评估")
    public ResponseEntity<ApiResponse<Void>> deleteRiskAssessment(
            @ApiParam("风险评估ID") @PathVariable Long id) {
        try {
            riskManagementService.deleteRiskAssessment(id);
            return ResponseEntity.ok(ApiResponse.success(null, "风险评估删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险评估删除失败: " + e.getMessage()));
        }
    }
    
    // 风险应对方案相关接口
    
    /**
     * 创建风险应对方案
     */
    @PostMapping("/responses")
    @ApiOperation("创建风险应对方案")
    public ResponseEntity<ApiResponse<RiskResponse>> createRiskResponse(
            @ApiParam("风险应对方案信息") @RequestBody RiskResponse riskResponse) {
        try {
            RiskResponse created = riskManagementService.createRiskResponse(riskResponse);
            return ResponseEntity.ok(ApiResponse.success(created, "风险应对方案创建成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险应对方案创建失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取风险评估的所有应对方案
     */
    @GetMapping("/responses/risk-assessment/{riskAssessmentId}")
    @ApiOperation("获取风险评估的所有应对方案")
    public ResponseEntity<ApiResponse<List<RiskResponse>>> getRiskResponsesByRiskAssessmentId(
            @ApiParam("风险评估ID") @PathVariable Long riskAssessmentId) {
        try {
            List<RiskResponse> responses = riskManagementService.getRiskResponsesByRiskAssessmentId(riskAssessmentId);
            return ResponseEntity.ok(ApiResponse.success(responses, "风险应对方案获取成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险应对方案获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据ID获取风险应对方案
     */
    @GetMapping("/responses/{id}")
    @ApiOperation("根据ID获取风险应对方案")
    public ResponseEntity<ApiResponse<RiskResponse>> getRiskResponseById(
            @ApiParam("风险应对方案ID") @PathVariable Long id) {
        try {
            RiskResponse response = riskManagementService.getRiskResponseById(id);
            if (response != null) {
                return ResponseEntity.ok(ApiResponse.success(response, "风险应对方案获取成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("风险应对方案不存在"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险应对方案获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新风险应对方案
     */
    @PutMapping("/responses/{id}")
    @ApiOperation("更新风险应对方案")
    public ResponseEntity<ApiResponse<RiskResponse>> updateRiskResponse(
            @ApiParam("风险应对方案ID") @PathVariable Long id,
            @ApiParam("风险应对方案信息") @RequestBody RiskResponse riskResponse) {
        try {
            riskResponse.setId(id);
            RiskResponse updated = riskManagementService.updateRiskResponse(riskResponse);
            return ResponseEntity.ok(ApiResponse.success(updated, "风险应对方案更新成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险应对方案更新失败: " + e.getMessage()));
        }
    }
    
    /**
     * 删除风险应对方案
     */
    @DeleteMapping("/responses/{id}")
    @ApiOperation("删除风险应对方案")
    public ResponseEntity<ApiResponse<Void>> deleteRiskResponse(
            @ApiParam("风险应对方案ID") @PathVariable Long id) {
        try {
            riskManagementService.deleteRiskResponse(id);
            return ResponseEntity.ok(ApiResponse.success(null, "风险应对方案删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("风险应对方案删除失败: " + e.getMessage()));
        }
    }
    
    // 回滚方案相关接口
    
    /**
     * 创建回滚方案
     */
    @PostMapping("/rollback-plans")
    @ApiOperation("创建回滚方案")
    public ResponseEntity<ApiResponse<RollbackPlan>> createRollbackPlan(
            @ApiParam("回滚方案信息") @RequestBody RollbackPlan rollbackPlan) {
        try {
            RollbackPlan created = riskManagementService.createRollbackPlan(rollbackPlan);
            return ResponseEntity.ok(ApiResponse.success(created, "回滚方案创建成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("回滚方案创建失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取测试计划的回滚方案
     */
    @GetMapping("/rollback-plans/test-plan/{testPlanId}")
    @ApiOperation("获取测试计划的回滚方案")
    public ResponseEntity<ApiResponse<RollbackPlan>> getRollbackPlanByTestPlanId(
            @ApiParam("测试计划ID") @PathVariable Long testPlanId) {
        try {
            RollbackPlan rollbackPlan = riskManagementService.getRollbackPlanByTestPlanId(testPlanId);
            if (rollbackPlan != null) {
                return ResponseEntity.ok(ApiResponse.success(rollbackPlan, "回滚方案获取成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("回滚方案不存在"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("回滚方案获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据ID获取回滚方案
     */
    @GetMapping("/rollback-plans/{id}")
    @ApiOperation("根据ID获取回滚方案")
    public ResponseEntity<ApiResponse<RollbackPlan>> getRollbackPlanById(
            @ApiParam("回滚方案ID") @PathVariable Long id) {
        try {
            RollbackPlan rollbackPlan = riskManagementService.getRollbackPlanById(id);
            if (rollbackPlan != null) {
                return ResponseEntity.ok(ApiResponse.success(rollbackPlan, "回滚方案获取成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("回滚方案不存在"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("回滚方案获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新回滚方案
     */
    @PutMapping("/rollback-plans/{id}")
    @ApiOperation("更新回滚方案")
    public ResponseEntity<ApiResponse<RollbackPlan>> updateRollbackPlan(
            @ApiParam("回滚方案ID") @PathVariable Long id,
            @ApiParam("回滚方案信息") @RequestBody RollbackPlan rollbackPlan) {
        try {
            rollbackPlan.setId(id);
            RollbackPlan updated = riskManagementService.updateRollbackPlan(rollbackPlan);
            return ResponseEntity.ok(ApiResponse.success(updated, "回滚方案更新成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("回滚方案更新失败: " + e.getMessage()));
        }
    }
    
    /**
     * 删除回滚方案
     */
    @DeleteMapping("/rollback-plans/{id}")
    @ApiOperation("删除回滚方案")
    public ResponseEntity<ApiResponse<Void>> deleteRollbackPlan(
            @ApiParam("回滚方案ID") @PathVariable Long id) {
        try {
            riskManagementService.deleteRollbackPlan(id);
            return ResponseEntity.ok(ApiResponse.success(null, "回滚方案删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("回滚方案删除失败: " + e.getMessage()));
        }
    }
}