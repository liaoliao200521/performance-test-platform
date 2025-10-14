package com.performance.repository;

import com.performance.model.RollbackPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 回滚方案Repository接口
 * 提供回滚方案的数据访问功能
 */
@Repository
public interface RollbackPlanRepository extends JpaRepository<RollbackPlan, Long> {
    
    /**
     * 根据测试计划ID查找回滚方案
     */
    Optional<RollbackPlan> findByTestPlanId(Long testPlanId);
    
    /**
     * 根据责任人查找回滚方案
     */
    List<RollbackPlan> findByResponsiblePerson(String responsiblePerson);
    
    /**
     * 根据状态查找回滚方案
     */
    List<RollbackPlan> findByStatus(RollbackPlan.PlanStatus status);
}