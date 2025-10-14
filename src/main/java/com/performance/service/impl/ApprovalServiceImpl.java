package com.performance.service.impl;

import com.performance.model.ApprovalProcess;
import com.performance.model.ApprovalStep;
import com.performance.repository.ApprovalProcessRepository;
import com.performance.repository.ApprovalStepRepository;
import com.performance.service.ApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 审批流程服务实现类
 */
@Service
public class ApprovalServiceImpl implements ApprovalService {
    
    @Autowired
    private ApprovalProcessRepository approvalProcessRepository;
    
    @Autowired
    private ApprovalStepRepository approvalStepRepository;
    
    @Override
    public ApprovalProcess createApprovalProcess(ApprovalProcess approvalProcess) {
        return approvalProcessRepository.save(approvalProcess);
    }
    
    @Override
    public List<ApprovalProcess> getApprovalProcessesByTestPlanId(Long testPlanId) {
        return approvalProcessRepository.findByTestPlanId(testPlanId);
    }
    
    @Override
    public ApprovalProcess getApprovalProcessById(Long id) {
        Optional<ApprovalProcess> approvalProcess = approvalProcessRepository.findById(id);
        return approvalProcess.orElse(null);
    }
    
    @Override
    public ApprovalProcess updateApprovalProcess(ApprovalProcess approvalProcess) {
        if (approvalProcess.getId() != null && approvalProcessRepository.existsById(approvalProcess.getId())) {
            return approvalProcessRepository.save(approvalProcess);
        }
        throw new IllegalArgumentException("审批流程不存在");
    }
    
    @Override
    public void deleteApprovalProcess(Long id) {
        approvalProcessRepository.deleteById(id);
    }
    
    @Override
    public ApprovalStep createApprovalStep(ApprovalStep approvalStep) {
        return approvalStepRepository.save(approvalStep);
    }
    
    @Override
    public List<ApprovalStep> getApprovalStepsByProcessId(Long processId) {
        return approvalStepRepository.findByApprovalProcessId(processId);
    }
    
    @Override
    public ApprovalStep getApprovalStepById(Long id) {
        Optional<ApprovalStep> approvalStep = approvalStepRepository.findById(id);
        return approvalStep.orElse(null);
    }
    
    @Override
    public ApprovalStep updateApprovalStep(ApprovalStep approvalStep) {
        if (approvalStep.getId() != null && approvalStepRepository.existsById(approvalStep.getId())) {
            return approvalStepRepository.save(approvalStep);
        }
        throw new IllegalArgumentException("审批节点不存在");
    }
    
    @Override
    public void deleteApprovalStep(Long id) {
        approvalStepRepository.deleteById(id);
    }
    
    @Override
    public List<ApprovalStep> getPendingApprovals(String approver) {
        return approvalStepRepository.findByApproverAndStatus(approver, ApprovalStep.StepStatus.PENDING);
    }
    
    @Override
    public ApprovalStep approveStep(Long stepId, String approver, boolean approved, String comment) {
        ApprovalStep step = getApprovalStepById(stepId);
        if (step != null && step.getApprover().equals(approver) && 
            step.getStatus() == ApprovalStep.StepStatus.PENDING) {
            step.setStatus(approved ? ApprovalStep.StepStatus.APPROVED : ApprovalStep.StepStatus.REJECTED);
            step.setApprovalTime(LocalDateTime.now());
            step.setApprovalComment(comment);
            return updateApprovalStep(step);
        }
        throw new IllegalArgumentException("审批节点不存在或无权限审批");
    }
}