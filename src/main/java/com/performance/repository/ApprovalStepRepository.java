package com.performance.repository;

import com.performance.model.ApprovalStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 审批节点Repository接口
 * 提供审批节点的数据访问功能
 */
@Repository
public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, Long> {
    
    /**
     * 根据审批流程ID查找审批节点
     */
    List<ApprovalStep> findByApprovalProcessId(Long approvalProcessId);
    
    /**
     * 根据审批人查找审批节点
     */
    List<ApprovalStep> findByApprover(String approver);
    
    /**
     * 根据状态查找审批节点
     */
    List<ApprovalStep> findByStatus(ApprovalStep.StepStatus status);
    
    /**
     * 根据审批流程ID和节点顺序查找审批节点
     */
    ApprovalStep findByApprovalProcessIdAndStepOrder(Long approvalProcessId, Integer stepOrder);
    
    /**
     * 根据审批人和状态查找审批节点
     */
    List<ApprovalStep> findByApproverAndStatus(String approver, ApprovalStep.StepStatus status);
}