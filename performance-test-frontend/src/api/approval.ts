import axios from 'axios'
import { ApprovalProcess, ApprovalStep } from '@/types/test'

const APPROVAL_API_URL = '/api/approval'

// 审批流程相关API
export const createApprovalProcess = (approvalProcess: ApprovalProcess) => {
  return axios.post<ApprovalProcess>(`${APPROVAL_API_URL}/processes`, approvalProcess)
}

export const updateApprovalProcess = (id: number, approvalProcess: ApprovalProcess) => {
  return axios.put<ApprovalProcess>(`${APPROVAL_API_URL}/processes/${id}`, approvalProcess)
}

export const getApprovalProcessById = (id: number) => {
  return axios.get<ApprovalProcess>(`${APPROVAL_API_URL}/processes/${id}`)
}

export const getApprovalProcessesByTestPlanId = (testPlanId: number) => {
  return axios.get<ApprovalProcess[]>(`${APPROVAL_API_URL}/processes/testplan/${testPlanId}`)
}

export const deleteApprovalProcess = (id: number) => {
  return axios.delete(`${APPROVAL_API_URL}/processes/${id}`)
}

export const submitForApproval = (testPlanId: number, applicant: string) => {
  return axios.post<ApprovalProcess>(`${APPROVAL_API_URL}/processes/submit`, {
    testPlanId,
    applicant
  })
}

// 审批节点相关API
export const createApprovalStep = (approvalStep: ApprovalStep) => {
  return axios.post<ApprovalStep>(`${APPROVAL_API_URL}/steps`, approvalStep)
}

export const updateApprovalStep = (id: number, approvalStep: ApprovalStep) => {
  return axios.put<ApprovalStep>(`${APPROVAL_API_URL}/steps/${id}`, approvalStep)
}

export const getApprovalStepById = (id: number) => {
  return axios.get<ApprovalStep>(`${APPROVAL_API_URL}/steps/${id}`)
}

export const getApprovalStepsByProcessId = (processId: number) => {
  return axios.get<ApprovalStep[]>(`${APPROVAL_API_URL}/steps/process/${processId}`)
}

export const deleteApprovalStep = (id: number) => {
  return axios.delete(`${APPROVAL_API_URL}/steps/${id}`)
}

export const approveStep = (stepId: number, approver: string, comment: string, approved: boolean) => {
  return axios.post<ApprovalStep>(`${APPROVAL_API_URL}/steps/${stepId}/approve`, {
    approver,
    comment,
    approved
  })
}

export const isTestPlanApproved = (testPlanId: number) => {
  return axios.get<boolean>(`${APPROVAL_API_URL}/processes/testplan/${testPlanId}/approved`)
}