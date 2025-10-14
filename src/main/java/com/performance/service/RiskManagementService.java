package com.performance.service;

import com.performance.model.RiskAssessment;
import com.performance.model.RiskResponse;
import com.performance.model.RollbackPlan;
import java.util.List;

/**
 * 风险管理服务接口
 */
public interface RiskManagementService {
    
    /**
     * 创建风险评估
     */
    RiskAssessment createRiskAssessment(RiskAssessment riskAssessment);
    
    /**
     * 获取测试计划的所有风险评估
     */
    List<RiskAssessment> getRiskAssessmentsByTestPlanId(Long testPlanId);
    
    /**
     * 根据ID获取风险评估
     */
    RiskAssessment getRiskAssessmentById(Long id);
    
    /**
     * 更新风险评估
     */
    RiskAssessment updateRiskAssessment(RiskAssessment riskAssessment);
    
    /**
     * 删除风险评估
     */
    void deleteRiskAssessment(Long id);
    
    /**
     * 创建风险应对方案
     */
    RiskResponse createRiskResponse(RiskResponse riskResponse);
    
    /**
     * 获取风险评估的所有应对方案
     */
    List<RiskResponse> getRiskResponsesByRiskAssessmentId(Long riskAssessmentId);
    
    /**
     * 根据ID获取风险应对方案
     */
    RiskResponse getRiskResponseById(Long id);
    
    /**
     * 更新风险应对方案
     */
    RiskResponse updateRiskResponse(RiskResponse riskResponse);
    
    /**
     * 删除风险应对方案
     */
    void deleteRiskResponse(Long id);
    
    /**
     * 创建回滚方案
     */
    RollbackPlan createRollbackPlan(RollbackPlan rollbackPlan);
    
    /**
     * 获取测试计划的回滚方案
     */
    RollbackPlan getRollbackPlanByTestPlanId(Long testPlanId);
    
    /**
     * 根据ID获取回滚方案
     */
    RollbackPlan getRollbackPlanById(Long id);
    
    /**
     * 更新回滚方案
     */
    RollbackPlan updateRollbackPlan(RollbackPlan rollbackPlan);
    
    /**
     * 删除回滚方案
     */
    void deleteRollbackPlan(Long id);
}