package com.performance.repository;

import com.performance.model.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 风险评估Repository接口
 * 提供风险评估的数据访问功能
 */
@Repository
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {
    
    /**
     * 根据测试计划ID查找风险评估
     */
    List<RiskAssessment> findByTestPlanId(Long testPlanId);
    
    /**
     * 根据风险等级查找风险评估
     */
    List<RiskAssessment> findByRiskLevel(RiskAssessment.RiskLevel riskLevel);
    
    /**
     * 根据测试计划ID和风险等级查找风险评估
     */
    List<RiskAssessment> findByTestPlanIdAndRiskLevel(Long testPlanId, RiskAssessment.RiskLevel riskLevel);
}