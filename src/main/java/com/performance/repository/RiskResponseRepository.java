package com.performance.repository;

import com.performance.model.RiskResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 风险应对方案Repository接口
 * 提供风险应对方案的数据访问功能
 */
@Repository
public interface RiskResponseRepository extends JpaRepository<RiskResponse, Long> {
    
    /**
     * 根据风险评估ID查找风险应对方案
     */
    List<RiskResponse> findByRiskAssessmentId(Long riskAssessmentId);
    
    /**
     * 根据责任人查找风险应对方案
     */
    List<RiskResponse> findByResponsiblePerson(String responsiblePerson);
    
    /**
     * 根据状态查找风险应对方案
     */
    List<RiskResponse> findByStatus(RiskResponse.ResponseStatus status);
}