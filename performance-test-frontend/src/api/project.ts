import axios from 'axios'
import { Project } from '@/types/project'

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