import axios from 'axios'
import { TestPlan, TestResult, RiskAssessment, RiskResponse, RollbackPlan, ApprovalProcess, ApprovalStep } from '@/types/test'
import { Project } from '@/types/project'
import { TestScenario } from '@/types/scenario'
import { ScenarioConfig } from '@/types/scenario'

const TEST_API_URL = '/api/tests'

// 测试计划相关API
// 创建测试计划
export const createTestPlan = (testPlan: TestPlan) => {
  return axios.post<TestPlan>(`${TEST_API_URL}/plans`, testPlan)
}

// 获取所有测试计划
export const getAllTestPlans = () => {
  return axios.get<TestPlan[]>(`${TEST_API_URL}/plans`)
}

// 根据ID获取测试计划
export const getTestPlanById = (id: number) => {
  return axios.get<TestPlan>(`${TEST_API_URL}/plans/${id}`)
}

// 根据测试场景ID获取测试计划
export const getTestPlansByScenarioId = (scenarioId: number) => {
  return axios.get<TestPlan[]>(`${TEST_API_URL}/plans/scenario/${scenarioId}`)
}

// 根据场景配置ID获取测试计划
export const getTestPlansByScenarioConfigId = (scenarioConfigId: number) => {
  return axios.get<TestPlan[]>(`${TEST_API_URL}/plans/scenario-config/${scenarioConfigId}`)
}

// 更新测试计划
export const updateTestPlan = (id: number, testPlan: TestPlan) => {
  return axios.put<TestPlan>(`${TEST_API_URL}/plans/${id}`, testPlan)
}

// 删除测试计划
export const deleteTestPlan = (id: number) => {
  return axios.delete(`${TEST_API_URL}/plans/${id}`)
}

// 启动测试计划
export const startTest = (id: number) => {
  return axios.post(`${TEST_API_URL}/plans/${id}/start`)
}

// 停止测试计划
export const stopTest = (id: number) => {
  return axios.post(`${TEST_API_URL}/plans/${id}/stop`)
}

// 获取测试结果
export const getTestResults = (id: number) => {
  return axios.get<TestResult[]>(`${TEST_API_URL}/plans/${id}/results`)
}

// 获取测试摘要
export const getTestSummary = (id: number) => {
  return axios.get(`${TEST_API_URL}/plans/${id}/summary`)
}

// 获取系统状态
export const getSystemStatus = () => {
  return axios.get(`${TEST_API_URL}/status`)
}

// 风险评估相关API
// 创建风险评估
export const createRiskAssessment = (riskAssessment: RiskAssessment) => {
  return axios.post<RiskAssessment>(`${TEST_API_URL}/risk-assessments`, riskAssessment)
}

// 获取测试计划的所有风险评估
export const getRiskAssessmentsByTestPlanId = (testPlanId: number) => {
  return axios.get<RiskAssessment[]>(`${TEST_API_URL}/plans/${testPlanId}/risk-assessments`)
}

// 更新风险评估
export const updateRiskAssessment = (id: number, riskAssessment: RiskAssessment) => {
  return axios.put<RiskAssessment>(`${TEST_API_URL}/risk-assessments/${id}`, riskAssessment)
}

// 删除风险评估
export const deleteRiskAssessment = (id: number) => {
  return axios.delete(`${TEST_API_URL}/risk-assessments/${id}`)
}

// 风险应对方案相关API
// 创建风险应对方案
export const createRiskResponse = (riskResponse: RiskResponse) => {
  return axios.post<RiskResponse>(`${TEST_API_URL}/risk-responses`, riskResponse)
}

// 获取风险评估的所有应对方案
export const getRiskResponsesByRiskAssessmentId = (riskAssessmentId: number) => {
  return axios.get<RiskResponse[]>(`${TEST_API_URL}/risk-assessments/${riskAssessmentId}/risk-responses`)
}

// 更新风险应对方案
export const updateRiskResponse = (id: number, riskResponse: RiskResponse) => {
  return axios.put<RiskResponse>(`${TEST_API_URL}/risk-responses/${id}`, riskResponse)
}

// 删除风险应对方案
export const deleteRiskResponse = (id: number) => {
  return axios.delete(`${TEST_API_URL}/risk-responses/${id}`)
}

// 回滚方案相关API
// 创建回滚方案
export const createRollbackPlan = (rollbackPlan: RollbackPlan) => {
  return axios.post<RollbackPlan>(`${TEST_API_URL}/rollback-plans`, rollbackPlan)
}

// 获取测试计划的回滚方案
export const getRollbackPlanByTestPlanId = (testPlanId: number) => {
  return axios.get<RollbackPlan>(`${TEST_API_URL}/plans/${testPlanId}/rollback-plan`)
}

// 更新回滚方案
export const updateRollbackPlan = (id: number, rollbackPlan: RollbackPlan) => {
  return axios.put<RollbackPlan>(`${TEST_API_URL}/rollback-plans/${id}`, rollbackPlan)
}

// 删除回滚方案
export const deleteRollbackPlan = (id: number) => {
  return axios.delete(`${TEST_API_URL}/rollback-plans/${id}`)
}

// 审批流程相关API
// 创建审批流程
export const createApprovalProcess = (approvalProcess: ApprovalProcess) => {
  return axios.post<ApprovalProcess>('/api/approval/processes', approvalProcess)
}

// 获取测试计划的所有审批流程
export const getApprovalProcessesByTestPlanId = (testPlanId: number) => {
  return axios.get<ApprovalProcess[]>(`/api/approval/processes/test-plan/${testPlanId}`)
}

// 更新审批流程
export const updateApprovalProcess = (id: number, approvalProcess: ApprovalProcess) => {
  return axios.put<ApprovalProcess>(`/api/approval/processes/${id}`, approvalProcess)
}

// 删除审批流程
export const deleteApprovalProcess = (id: number) => {
  return axios.delete(`/api/approval/processes/${id}`)
}

// 审批节点相关API
// 创建审批节点
export const createApprovalStep = (approvalStep: ApprovalStep) => {
  return axios.post<ApprovalStep>(`/api/approval/steps`, approvalStep)
}

// 获取审批流程的所有节点
export const getApprovalStepsByProcessId = (processId: number) => {
  return axios.get<ApprovalStep[]>(`/api/approval/steps/process/${processId}`)
}

// 更新审批节点
export const updateApprovalStep = (id: number, approvalStep: ApprovalStep) => {
  return axios.put<ApprovalStep>(`/api/approval/steps/${id}`, approvalStep)
}

// 删除审批节点
export const deleteApprovalStep = (id: number) => {
  return axios.delete(`/api/approval/steps/${id}`)
}

// 获取待处理的审批节点
export const getPendingApprovals = (approver: string) => {
  return axios.get<ApprovalStep[]>(`/api/approval/steps/pending/${approver}`)
}

// 审批节点
export const approveStep = (id: number, approver: string, approved: boolean, comment?: string) => {
  return axios.post<ApprovalStep>(`/api/approval/steps/${id}/approve`, null, {
    params: {
      approver,
      approved,
      comment
    }
  })
}

// 项目相关API
// 获取所有项目
export const getAllProjects = () => {
  return axios.get<Project[]>('/api/projects')
}

// 测试场景相关API
// 获取所有测试场景
export const getAllTestScenarios = () => {
  return axios.get<TestScenario[]>('/api/test-scenarios')
}

// 场景配置相关API
// 获取所有场景配置
export const getAllScenarioConfigs = () => {
  return axios.get<ScenarioConfig[]>('/api/scenario-configs')
}