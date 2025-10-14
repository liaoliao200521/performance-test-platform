import axios from 'axios'
import { RiskAssessment, RiskResponse, RollbackPlan } from '@/types/test'

const RISK_API_URL = '/api/risk'

// 风险评估相关API
export const createRiskAssessment = (riskAssessment: RiskAssessment) => {
  return axios.post<RiskAssessment>(`${RISK_API_URL}/assessments`, riskAssessment)
}

export const updateRiskAssessment = (id: number, riskAssessment: RiskAssessment) => {
  return axios.put<RiskAssessment>(`${RISK_API_URL}/assessments/${id}`, riskAssessment)
}

export const getRiskAssessmentById = (id: number) => {
  return axios.get<RiskAssessment>(`${RISK_API_URL}/assessments/${id}`)
}

export const getRiskAssessmentsByTestPlanId = (testPlanId: number) => {
  return axios.get<RiskAssessment[]>(`${RISK_API_URL}/assessments/testplan/${testPlanId}`)
}

export const deleteRiskAssessment = (id: number) => {
  return axios.delete(`${RISK_API_URL}/assessments/${id}`)
}

// 风险应对方案相关API
export const createRiskResponse = (riskResponse: RiskResponse) => {
  return axios.post<RiskResponse>(`${RISK_API_URL}/responses`, riskResponse)
}

export const updateRiskResponse = (id: number, riskResponse: RiskResponse) => {
  return axios.put<RiskResponse>(`${RISK_API_URL}/responses/${id}`, riskResponse)
}

export const getRiskResponseById = (id: number) => {
  return axios.get<RiskResponse>(`${RISK_API_URL}/responses/${id}`)
}

export const getRiskResponsesByRiskAssessmentId = (riskAssessmentId: number) => {
  return axios.get<RiskResponse[]>(`${RISK_API_URL}/responses/riskassessment/${riskAssessmentId}`)
}

export const deleteRiskResponse = (id: number) => {
  return axios.delete(`${RISK_API_URL}/responses/${id}`)
}

// 回滚方案相关API
export const createRollbackPlan = (rollbackPlan: RollbackPlan) => {
  return axios.post<RollbackPlan>(`${RISK_API_URL}/rollback`, rollbackPlan)
}

export const updateRollbackPlan = (id: number, rollbackPlan: RollbackPlan) => {
  return axios.put<RollbackPlan>(`${RISK_API_URL}/rollback/${id}`, rollbackPlan)
}

export const getRollbackPlanById = (id: number) => {
  return axios.get<RollbackPlan>(`${RISK_API_URL}/rollback/${id}`)
}

export const getRollbackPlanByTestPlanId = (testPlanId: number) => {
  return axios.get<RollbackPlan>(`${RISK_API_URL}/rollback/testplan/${testPlanId}`)
}

export const deleteRollbackPlan = (id: number) => {
  return axios.delete(`${RISK_API_URL}/rollback/${id}`)
}