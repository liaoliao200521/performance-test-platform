import axios from 'axios'
import { MonitorConfig, MonitorRule } from '@/types/monitor'

const MONITOR_API_URL = '/api/monitoring'

// 监控配置相关API
export const createMonitorConfig = (monitorConfig: MonitorConfig) => {
  return axios.post<MonitorConfig>(`${MONITOR_API_URL}/configs`, monitorConfig)
}

export const updateMonitorConfig = (id: number, monitorConfig: MonitorConfig) => {
  return axios.put<MonitorConfig>(`${MONITOR_API_URL}/configs/${id}`, monitorConfig)
}

export const getMonitorConfigById = (id: number) => {
  return axios.get<MonitorConfig>(`${MONITOR_API_URL}/configs/${id}`)
}

export const getAllMonitorConfigs = () => {
  return axios.get<MonitorConfig[]>(`${MONITOR_API_URL}/configs`)
}

export const deleteMonitorConfig = (id: number) => {
  return axios.delete(`${MONITOR_API_URL}/configs/${id}`)
}

export const enableMonitorConfig = (id: number) => {
  return axios.post(`${MONITOR_API_URL}/configs/${id}/enable`)
}

export const disableMonitorConfig = (id: number) => {
  return axios.post(`${MONITOR_API_URL}/configs/${id}/disable`)
}

export const createMonitorConfigForTestPlan = (testPlanId: number, monitorConfig: MonitorConfig) => {
  return axios.post<MonitorConfig>(`${MONITOR_API_URL}/configs/testplan/${testPlanId}`, monitorConfig)
}

// 监控规则相关API
export const createMonitorRule = (monitorRule: MonitorRule) => {
  return axios.post<MonitorRule>(`${MONITOR_API_URL}/rules`, monitorRule)
}

export const updateMonitorRule = (id: number, monitorRule: MonitorRule) => {
  return axios.put<MonitorRule>(`${MONITOR_API_URL}/rules/${id}`, monitorRule)
}

export const getMonitorRuleById = (id: number) => {
  return axios.get<MonitorRule>(`${MONITOR_API_URL}/rules/${id}`)
}

export const getMonitorRulesByConfigId = (configId: number) => {
  return axios.get<MonitorRule[]>(`${MONITOR_API_URL}/rules/config/${configId}`)
}

export const deleteMonitorRule = (id: number) => {
  return axios.delete(`${MONITOR_API_URL}/rules/${id}`)
}