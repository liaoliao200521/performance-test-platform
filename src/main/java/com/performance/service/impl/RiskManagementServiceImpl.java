package com.performance.service.impl;

import com.performance.model.RiskAssessment;
import com.performance.model.RiskResponse;
import com.performance.model.RollbackPlan;
import com.performance.repository.RiskAssessmentRepository;
import com.performance.repository.RiskResponseRepository;
import com.performance.repository.RollbackPlanRepository;
import com.performance.service.RiskManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 风险管理服务实现类
 */
@Service
public class RiskManagementServiceImpl implements RiskManagementService {
    
    @Autowired
    private RiskAssessmentRepository riskAssessmentRepository;
    
    @Autowired
    private RiskResponseRepository riskResponseRepository;
    
    @Autowired
    private RollbackPlanRepository rollbackPlanRepository;
    
    @Override
    public RiskAssessment createRiskAssessment(RiskAssessment riskAssessment) {
        return riskAssessmentRepository.save(riskAssessment);
    }
    
    @Override
    public List<RiskAssessment> getRiskAssessmentsByTestPlanId(Long testPlanId) {
        return riskAssessmentRepository.findByTestPlanId(testPlanId);
    }
    
    @Override
    public RiskAssessment getRiskAssessmentById(Long id) {
        Optional<RiskAssessment> riskAssessment = riskAssessmentRepository.findById(id);
        return riskAssessment.orElse(null);
    }
    
    @Override
    public RiskAssessment updateRiskAssessment(RiskAssessment riskAssessment) {
        if (riskAssessment.getId() != null && riskAssessmentRepository.existsById(riskAssessment.getId())) {
            return riskAssessmentRepository.save(riskAssessment);
        }
        throw new IllegalArgumentException("风险评估不存在");
    }
    
    @Override
    public void deleteRiskAssessment(Long id) {
        riskAssessmentRepository.deleteById(id);
    }
    
    @Override
    public RiskResponse createRiskResponse(RiskResponse riskResponse) {
        return riskResponseRepository.save(riskResponse);
    }
    
    @Override
    public List<RiskResponse> getRiskResponsesByRiskAssessmentId(Long riskAssessmentId) {
        return riskResponseRepository.findByRiskAssessmentId(riskAssessmentId);
    }
    
    @Override
    public RiskResponse getRiskResponseById(Long id) {
        Optional<RiskResponse> riskResponse = riskResponseRepository.findById(id);
        return riskResponse.orElse(null);
    }
    
    @Override
    public RiskResponse updateRiskResponse(RiskResponse riskResponse) {
        if (riskResponse.getId() != null && riskResponseRepository.existsById(riskResponse.getId())) {
            return riskResponseRepository.save(riskResponse);
        }
        throw new IllegalArgumentException("风险应对方案不存在");
    }
    
    @Override
    public void deleteRiskResponse(Long id) {
        riskResponseRepository.deleteById(id);
    }
    
    @Override
    public RollbackPlan createRollbackPlan(RollbackPlan rollbackPlan) {
        return rollbackPlanRepository.save(rollbackPlan);
    }
    
    @Override
    public RollbackPlan getRollbackPlanByTestPlanId(Long testPlanId) {
        Optional<RollbackPlan> rollbackPlan = rollbackPlanRepository.findByTestPlanId(testPlanId);
        return rollbackPlan.orElse(null);
    }
    
    @Override
    public RollbackPlan getRollbackPlanById(Long id) {
        Optional<RollbackPlan> rollbackPlan = rollbackPlanRepository.findById(id);
        return rollbackPlan.orElse(null);
    }
    
    @Override
    public RollbackPlan updateRollbackPlan(RollbackPlan rollbackPlan) {
        if (rollbackPlan.getId() != null && rollbackPlanRepository.existsById(rollbackPlan.getId())) {
            return rollbackPlanRepository.save(rollbackPlan);
        }
        throw new IllegalArgumentException("回滚方案不存在");
    }
    
    @Override
    public void deleteRollbackPlan(Long id) {
        rollbackPlanRepository.deleteById(id);
    }
}