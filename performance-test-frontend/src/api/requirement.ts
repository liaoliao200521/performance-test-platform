import axios from 'axios'
import { LoadTestRequirement } from '@/types/requirement'

const API_BASE_URL = '/api/requirements'

// 创建压测需求
export const createRequirement = (requirement: LoadTestRequirement) => {
  return axios.post<LoadTestRequirement>(API_BASE_URL, requirement)
}

// 更新压测需求
export const updateRequirement = (id: number, requirement: LoadTestRequirement) => {
  return axios.put<LoadTestRequirement>(`${API_BASE_URL}/${id}`, requirement)
}

// 删除压测需求
export const deleteRequirement = (id: number) => {
  return axios.delete(`${API_BASE_URL}/${id}`)
}

// 根据ID查询压测需求
export const getRequirementById = (id: number) => {
  return axios.get<LoadTestRequirement>(`${API_BASE_URL}/${id}`)
}

// 根据需求编号查询压测需求
export const getRequirementByCode = (requirementCode: string) => {
  return axios.get<LoadTestRequirement>(`${API_BASE_URL}/code/${requirementCode}`)
}

// 分页查询所有压测需求
export const getAllRequirements = (page: number = 0, size: number = 10) => {
  return axios.get(`${API_BASE_URL}?page=${page}&size=${size}`)
}

// 根据项目ID查询压测需求
export const getRequirementsByProject = (projectId: number) => {
  return axios.get<LoadTestRequirement[]>(`${API_BASE_URL}/project/${projectId}`)
}

// 根据状态查询压测需求
export const getRequirementsByStatus = (status: string) => {
  return axios.get<LoadTestRequirement[]>(`${API_BASE_URL}/status/${status}`)
}

// 根据需求提出人查询压测需求
export const getRequirementsByRequester = (requester: string) => {
  return axios.get<LoadTestRequirement[]>(`${API_BASE_URL}/requester/${requester}`)
}

// 根据分配人查询压测需求
export const getRequirementsByAssignee = (assignee: string) => {
  return axios.get<LoadTestRequirement[]>(`${API_BASE_URL}/assignee/${assignee}`)
}

// 根据部门查询压测需求
export const getRequirementsByDepartment = (department: string) => {
  return axios.get<LoadTestRequirement[]>(`${API_BASE_URL}/department/${department}`)
}

// 根据需求类型查询压测需求
export const getRequirementsByType = (type: string) => {
  return axios.get<LoadTestRequirement[]>(`${API_BASE_URL}/type/${type}`)
}

// 根据优先级查询压测需求
export const getRequirementsByPriority = (priority: number) => {
  return axios.get<LoadTestRequirement[]>(`${API_BASE_URL}/priority/${priority}`)
}

// 多条件查询压测需求
export const searchRequirements = (
  projectId?: number,
  status?: string,
  type?: string,
  requester?: string,
  assignee?: string,
  priority?: number,
  page: number = 0,
  size: number = 10
) => {
  const params = new URLSearchParams()
  if (projectId) params.append('projectId', projectId.toString())
  if (status) params.append('status', status)
  if (type) params.append('type', type)
  if (requester) params.append('requester', requester)
  if (assignee) params.append('assignee', assignee)
  if (priority) params.append('priority', priority.toString())
  params.append('page', page.toString())
  params.append('size', size.toString())
  
  return axios.get(`${API_BASE_URL}/search?${params.toString()}`)
}

// 关键词搜索压测需求
export const searchByKeyword = (keyword: string, page: number = 0, size: number = 10) => {
  return axios.get(`${API_BASE_URL}/search/keyword?keyword=${keyword}&page=${page}&size=${size}`)
}

// 提交压测需求
export const submitRequirement = (id: number, submitter: string) => {
  return axios.post<LoadTestRequirement>(`${API_BASE_URL}/${id}/submit?submitter=${submitter}`)
}

// 审核压测需求
export const reviewRequirement = (id: number, reviewer: string, approved: boolean, comments?: string) => {
  const params = new URLSearchParams()
  params.append('reviewer', reviewer)
  params.append('approved', approved.toString())
  if (comments) params.append('comments', comments)
  
  return axios.post<LoadTestRequirement>(`${API_BASE_URL}/${id}/review?${params.toString()}`)
}

// 批准压测需求
export const approveRequirement = (id: number, approver: string, comments?: string) => {
  const params = new URLSearchParams()
  params.append('approver', approver)
  if (comments) params.append('comments', comments)
  
  return axios.post<LoadTestRequirement>(`${API_BASE_URL}/${id}/approve?${params.toString()}`)
}

// 拒绝压测需求
export const rejectRequirement = (id: number, reviewer: string, comments: string) => {
  return axios.post<LoadTestRequirement>(`${API_BASE_URL}/${id}/reject?reviewer=${reviewer}&comments=${comments}`)
}

// 分配压测需求
export const assignRequirement = (id: number, assignee: string) => {
  return axios.post<LoadTestRequirement>(`${API_BASE_URL}/${id}/assign?assignee=${assignee}`)
}

// 开始执行压测需求
export const startRequirement = (id: number) => {
  return axios.post<LoadTestRequirement>(`${API_BASE_URL}/${id}/start`)
}

// 完成压测需求
export const completeRequirement = (id: number) => {
  return axios.post<LoadTestRequirement>(`${API_BASE_URL}/${id}/complete`)
}

// 取消压测需求
export const cancelRequirement = (id: number, reason: string) => {
  return axios.post<LoadTestRequirement>(`${API_BASE_URL}/${id}/cancel?reason=${reason}`)
}