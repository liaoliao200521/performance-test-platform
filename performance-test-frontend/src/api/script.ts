import axios from 'axios'
import { PageResponse } from '@/types/scenario'

const SCRIPT_API_URL = '/api/scripts'

// 测试脚本接口
export interface TestScript {
  id?: number
  name: string
  scriptCode?: string
  description?: string
  projectId?: number
  type?: ScriptType
  status?: ScriptStatus
  creator: string
  maintainer?: string
  category?: string
  tags?: string
  version?: string
  isTemplate?: boolean
  content?: string
  filePath?: string
  fileSize?: number
  fileHash?: string
  loadTestEngine?: LoadTestEngine
  parameters?: string
  variables?: string
  testData?: string
  executionCount?: number
  lastExecutionTime?: string
  lastExecutionResult?: string
  validationStatus?: string
  validationMessage?: string
  createdAt?: string
  updatedAt?: string
}

// 脚本类型枚举
export enum ScriptType {
  JMETER = 'JMETER',
  GATLING = 'GATLING',
  LOCUST = 'LOCUST',
  K6 = 'K6',
  ARTILLERY = 'ARTILLERY',
  CUSTOM = 'CUSTOM'
}

// 脚本状态枚举
export enum ScriptStatus {
  DRAFT = 'DRAFT',
  VALIDATING = 'VALIDATING',
  VALID = 'VALID',
  INVALID = 'INVALID',
  PUBLISHED = 'PUBLISHED',
  DEPRECATED = 'DEPRECATED',
  ARCHIVED = 'ARCHIVED'
}

// 压测引擎枚举
export enum LoadTestEngine {
  JMETER = 'JMETER',
  GATLING = 'GATLING',
  LOCUST = 'LOCUST',
  K6 = 'K6',
  ARTILLERY = 'ARTILLERY'
}

// 创建脚本
export const createScript = (script: TestScript) => {
  return axios.post<TestScript>(SCRIPT_API_URL, script)
}

// 上传脚本文件
export const uploadScript = (formData: FormData) => {
  return axios.post<TestScript>(`${SCRIPT_API_URL}/upload`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 根据ID获取脚本
export const getScriptById = (id: number) => {
  return axios.get<TestScript>(`${SCRIPT_API_URL}/${id}`)
}

// 分页获取所有脚本
export const getAllScripts = (page: number = 0, size: number = 10) => {
  return axios.get<PageResponse<TestScript>>(`${SCRIPT_API_URL}?page=${page}&size=${size}`)
}

// 根据项目ID获取脚本
export const getScriptsByProjectId = (projectId: number) => {
  return axios.get<TestScript[]>(`${SCRIPT_API_URL}/project/${projectId}`)
}

// 更新脚本
export const updateScript = (id: number, script: TestScript) => {
  return axios.put<TestScript>(`${SCRIPT_API_URL}/${id}`, script)
}

// 删除脚本
export const deleteScript = (id: number) => {
  return axios.delete(`${SCRIPT_API_URL}/${id}`)
}

// 验证脚本
export const validateScript = (id: number) => {
  return axios.post(`${SCRIPT_API_URL}/${id}/validate`)
}

// 发布脚本
export const publishScript = (id: number) => {
  return axios.post<TestScript>(`${SCRIPT_API_URL}/${id}/publish`)
}

// 废弃脚本
export const deprecateScript = (id: number, reason: string) => {
  return axios.post<TestScript>(`${SCRIPT_API_URL}/${id}/deprecate?reason=${reason}`)
}