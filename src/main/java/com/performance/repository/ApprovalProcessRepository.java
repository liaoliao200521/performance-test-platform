package com.performance.repository;

import com.performance.model.ApprovalProcess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 审批流程Repository接口
 * 提供审批流程的数据访问功能
 */
@Repository
public interface ApprovalProcessRepository extends JpaRepository<ApprovalProcess, Long> {
    
    /**
     * 根据测试计划ID查找审批流程
     */
    List<ApprovalProcess> findByTestPlanId(Long testPlanId);
    
    /**
     * 根据申请人查找审批流程
     */
    List<ApprovalProcess> findByApplicant(String applicant);
    
    /**
     * 根据状态查找审批流程
     */
    List<ApprovalProcess> findByStatus(ApprovalProcess.ProcessStatus status);
    
    /**
     * 根据审批类型查找审批流程
     */
    List<ApprovalProcess> findByApprovalType(ApprovalProcess.ApprovalType approvalType);
}