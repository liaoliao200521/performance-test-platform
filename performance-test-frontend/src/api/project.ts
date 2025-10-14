import axios from 'axios'
import { Project } from '@/types/project'

// 由于后端没有提供Project的API，这里我们创建一个模拟的API
// 在实际项目中，您需要根据后端API进行调整

const API_BASE_URL = '/api/projects'

// 创建项目
export const createProject = (project: Project) => {
  return axios.post<Project>(API_BASE_URL, project)
}

// 更新项目
export const updateProject = (id: number, project: Project) => {
  return axios.put<Project>(`${API_BASE_URL}/${id}`, project)
}

// 删除项目
export const deleteProject = (id: number) => {
  return axios.delete(`${API_BASE_URL}/${id}`)
}

// 查询项目
export const getProjectById = (id: number) => {
  return axios.get<Project>(`${API_BASE_URL}/${id}`)
}

// 获取所有项目
export const getAllProjects = () => {
  return axios.get<Project[]>(API_BASE_URL)
}

// 根据名称搜索项目
export const searchProjects = (name: string) => {
  return axios.get<Project[]>(`${API_BASE_URL}/search?name=${name}`)
}