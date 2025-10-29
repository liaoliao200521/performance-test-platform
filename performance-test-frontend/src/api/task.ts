import axios from 'axios'
import { LoadTestTask, TaskExecution } from '@/types/task'

const API_BASE_URL = '/api/tasks'

// 创建压测任务
export const createTask = (task: LoadTestTask) => {
  return axios.post<LoadTestTask>(API_BASE_URL, task)
}

// 更新压测任务
export const updateTask = (id: number, task: LoadTestTask) => {
  return axios.put<LoadTestTask>(`${API_BASE_URL}/${id}`, task)
}

// 删除压测任务
export const deleteTask = (id: number) => {
  return axios.delete(`${API_BASE_URL}/${id}`)
}

// 查询压测任务
export const getTaskById = (id: number) => {
  return axios.get<LoadTestTask>(`${API_BASE_URL}/${id}`)
}

// 分页查询所有压测任务
export const getAllTasks = (page: number = 0, size: number = 10) => {
  return axios.get(`${API_BASE_URL}?page=${page}&size=${size}`)
}

// 根据需求ID查询任务
export const getTasksByRequirement = (requirementId: number) => {
  return axios.get<LoadTestTask[]>(`${API_BASE_URL}/requirement/${requirementId}`)
}

// 根据状态查询任务
export const getTasksByStatus = (status: string) => {
  return axios.get<LoadTestTask[]>(`${API_BASE_URL}/status/${status}`)
}

// 开始执行任务
export const startTask = (id: number, executor: string) => {
  // 使用encodeURIComponent正确处理特殊字符
  const encodedExecutor = encodeURIComponent(executor)
  return axios.post<LoadTestTask>(`${API_BASE_URL}/${id}/start?executor=${encodedExecutor}`)
}

// 暂停任务
export const pauseTask = (id: number) => {
  return axios.post<LoadTestTask>(`${API_BASE_URL}/${id}/pause`)
}

// 恢复任务
export const resumeTask = (id: number) => {
  return axios.post<LoadTestTask>(`${API_BASE_URL}/${id}/resume`)
}

// 停止任务
export const stopTask = (id: number, reason: string) => {
  // 使用encodeURIComponent正确处理特殊字符
  const encodedReason = encodeURIComponent(reason)
  return axios.post<LoadTestTask>(`${API_BASE_URL}/${id}/stop?reason=${encodedReason}`)
}

// 完成任务
export const completeTask = (id: number, result?: any) => {
  return axios.post<LoadTestTask>(`${API_BASE_URL}/${id}/complete`, result)
}

// 取消任务
export const cancelTask = (id: number, reason: string) => {
  // 使用encodeURIComponent正确处理特殊字符
  const encodedReason = encodeURIComponent(reason)
  return axios.post<LoadTestTask>(`${API_BASE_URL}/${id}/cancel?reason=${encodedReason}`)
}

// 获取任务统计信息
export const getTaskStatistics = () => {
  return axios.get(`${API_BASE_URL}/statistics`)
}

// 获取任务执行历史
export const getTaskExecutionHistory = (id: number) => {
  return axios.get<TaskExecution[]>(`${API_BASE_URL}/${id}/executions`)
}

// 重新执行任务
export const reExecuteTask = (id: number, executor: string) => {
  // 使用encodeURIComponent正确处理特殊字符
  const encodedExecutor = encodeURIComponent(executor)
  return axios.post<LoadTestTask>(`${API_BASE_URL}/${id}/re-execute?executor=${encodedExecutor}`)
}

// 克隆任务
export const cloneTask = (id: number, newName: string) => {
  // 使用encodeURIComponent正确处理特殊字符
  const encodedNewName = encodeURIComponent(newName)
  return axios.post<LoadTestTask>(`${API_BASE_URL}/${id}/clone?newName=${encodedNewName}`)
}