package com.performance.service;

import com.performance.model.ApprovalProcess;
import com.performance.model.ApprovalStep;
import java.util.List;

/**
 * 审批流程服务接口
 */
public interface ApprovalService {
    
    /**
     * 创建审批流程
     */
    ApprovalProcess createApprovalProcess(ApprovalProcess approvalProcess);
    
    /**
     * 获取测试计划的所有审批流程
     */
    List<ApprovalProcess> getApprovalProcessesByTestPlanId(Long testPlanId);
    
    /**
     * 根据ID获取审批流程
     */
    ApprovalProcess getApprovalProcessById(Long id);
    
    /**
     * 更新审批流程
     */
    ApprovalProcess updateApprovalProcess(ApprovalProcess approvalProcess);
    
    /**
     * 删除审批流程
     */
    void deleteApprovalProcess(Long id);
    
    /**
     * 创建审批节点
     */
    ApprovalStep createApprovalStep(ApprovalStep approvalStep);
    
    /**
     * 获取审批流程的所有节点
     */
    List<ApprovalStep> getApprovalStepsByProcessId(Long processId);
    
    /**
     * 根据ID获取审批节点
     */
    ApprovalStep getApprovalStepById(Long id);
    
    /**
     * 更新审批节点
     */
    ApprovalStep updateApprovalStep(ApprovalStep approvalStep);
    
    /**
     * 删除审批节点
     */
    void deleteApprovalStep(Long id);
    
    /**
     * 获取待处理的审批节点
     */
    List<ApprovalStep> getPendingApprovals(String approver);
    
    /**
     * 审批节点
     */
    ApprovalStep approveStep(Long stepId, String approver, boolean approved, String comment);
}