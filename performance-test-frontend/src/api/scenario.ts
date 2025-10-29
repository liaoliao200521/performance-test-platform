import axios from 'axios'
import { ScenarioConfig, TestScenario, ScenarioStep, ScenarioVariable, PageResponse } from '@/types/scenario'

const SCENARIO_CONFIG_API_URL = '/api/scenario-configs'
const SCENARIO_STEP_API_URL = '/api/scenario-steps'
const SCENARIO_VARIABLE_API_URL = '/api/scenario-variables'
const TEST_SCENARIO_API_URL = '/api/test-scenarios'
const TEST_PLAN_API_URL = '/api/tests/plans'
const LOAD_TEST_TASK_API_URL = '/api/tasks'

// 场景配置相关API
// 创建场景配置
export const createScenarioConfig = (scenarioConfig: ScenarioConfig) => {
  return axios.post<ScenarioConfig>(SCENARIO_CONFIG_API_URL, scenarioConfig)
}

// 根据ID获取场景配置
export const getScenarioConfigById = (id: number) => {
  return axios.get<ScenarioConfig>(`${SCENARIO_CONFIG_API_URL}/${id}`)
}

// 根据配置编号获取场景配置
export const getScenarioConfigByCode = (configCode: string) => {
  return axios.get<ScenarioConfig>(`${SCENARIO_CONFIG_API_URL}/code/${configCode}`)
}

// 分页获取场景配置
export const getScenarioConfigs = (page: number = 0, size: number = 10, sortBy: string = 'id', sortDirection: string = 'desc') => {
  return axios.get(`${SCENARIO_CONFIG_API_URL}?page=${page}&size=${size}&sortBy=${sortBy}&sortDirection=${sortDirection}`)
}

// 根据项目ID获取场景配置
export const getScenarioConfigsByProject = (projectId: number, page: number = 0, size: number = 1000) => {
  // 修改：使用较大的分页大小以获取所有配置，避免分页问题
  return axios.get(`${SCENARIO_CONFIG_API_URL}/project/${projectId}?page=${page}&size=${size}`)
}

// 根据创建人获取场景配置
export const getScenarioConfigsByCreator = (creator: string) => {
  return axios.get<ScenarioConfig[]>(`${SCENARIO_CONFIG_API_URL}/creator/${creator}`)
}

// 根据状态获取场景配置
export const getScenarioConfigsByStatus = (status: string) => {
  return axios.get<ScenarioConfig[]>(`${SCENARIO_CONFIG_API_URL}/status/${status}`)
}

// 获取模板配置
export const getTemplateConfigs = () => {
  return axios.get<ScenarioConfig[]>(`${SCENARIO_CONFIG_API_URL}/templates`)
}

// 搜索场景配置
export const searchConfigs = (
  name?: string,
  projectId?: number,
  creator?: string,
  status?: string,
  type?: string,
  targetEnvironment?: string,
  page: number = 0,
  size: number = 10
) => {
  const params = new URLSearchParams()
  if (name) params.append('name', name)
  if (projectId) params.append('projectId', projectId.toString())
  if (creator) params.append('creator', creator)
  if (status) params.append('status', status)
  if (type) params.append('type', type)
  if (targetEnvironment) params.append('targetEnvironment', targetEnvironment)
  params.append('page', page.toString())
  params.append('size', size.toString())
  
  return axios.get(`${SCENARIO_CONFIG_API_URL}/search?${params.toString()}`)
}

// 根据测试场景ID获取场景配置
export const getScenarioConfigsByScenarioId = (scenarioId: number) => {
  return axios.get<ScenarioConfig[]>(`${SCENARIO_CONFIG_API_URL}/scenario/${scenarioId}`)
}

// 更新场景配置
export const updateScenarioConfig = (id: number, scenarioConfig: ScenarioConfig) => {
  return axios.put<ScenarioConfig>(`${SCENARIO_CONFIG_API_URL}/${id}`, scenarioConfig)
}

// 更新配置状态
export const updateConfigStatus = (id: number, status: string) => {
  return axios.put<ScenarioConfig>(`${SCENARIO_CONFIG_API_URL}/${id}/status?status=${status}`)
}

// 复制配置
export const copyConfig = (id: number, newName: string, newCreator: string) => {
  return axios.post<ScenarioConfig>(`${SCENARIO_CONFIG_API_URL}/${id}/copy?newName=${newName}&newCreator=${newCreator}`)
}

// 创建模板配置
export const createTemplate = (id: number, templateName: string) => {
  return axios.post<ScenarioConfig>(`${SCENARIO_CONFIG_API_URL}/${id}/template?templateName=${templateName}`)
}

// 从模板创建配置
export const createFromTemplate = (templateId: number, configName: string, creator: string) => {
  return axios.post<ScenarioConfig>(`${SCENARIO_CONFIG_API_URL}/template/${templateId}/create?configName=${configName}&creator=${creator}`)
}

// 验证配置
export const validateConfig = (id: number) => {
  return axios.post(`${SCENARIO_CONFIG_API_URL}/${id}/validate`)
}

// 删除场景配置
export const deleteScenarioConfig = (id: number) => {
  return axios.delete(`${SCENARIO_CONFIG_API_URL}/${id}`)
}

// 批量删除场景配置
export const deleteScenarioConfigs = (ids: number[]) => {
  return axios.delete(SCENARIO_CONFIG_API_URL, { data: ids })
}

// 根据场景配置ID获取关联的测试计划
export const getTestPlansByScenarioConfigId = (scenarioConfigId: number) => {
  return axios.get(`${TEST_PLAN_API_URL}/scenario-config/${scenarioConfigId}`)
}

// 根据场景配置ID获取关联的压测任务
export const getLoadTestTasksByScenarioConfigId = (scenarioConfigId: number) => {
  return axios.get(`${LOAD_TEST_TASK_API_URL}/scenario-config/${scenarioConfigId}`)
}

// 场景步骤相关API
// 创建场景步骤
export const createScenarioStep = (scenarioStep: ScenarioStep) => {
  return axios.post<ScenarioStep>(SCENARIO_STEP_API_URL, scenarioStep)
}

// 根据ID获取场景步骤
export const getScenarioStepById = (id: number) => {
  return axios.get<ScenarioStep>(`${SCENARIO_STEP_API_URL}/${id}`)
}

// 根据场景配置ID获取所有步骤
export const getStepsByScenarioConfigId = (scenarioConfigId: number, activeOnly: boolean = false) => {
  // 修复：确保正确处理响应数据结构
  return axios.get<ScenarioStep[] | PageResponse<ScenarioStep>>(`${SCENARIO_STEP_API_URL}/scenario-config/${scenarioConfigId}?activeOnly=${activeOnly}`)
}

// 更新场景步骤
export const updateScenarioStep = (id: number, scenarioStep: ScenarioStep) => {
  return axios.put<ScenarioStep>(`${SCENARIO_STEP_API_URL}/${id}`, scenarioStep)
}

// 更新步骤状态
export const updateStepStatus = (id: number, status: string) => {
  return axios.put<ScenarioStep>(`${SCENARIO_STEP_API_URL}/${id}/status?status=${status}`)
}

// 调整步骤顺序
export const reorderSteps = (stepId: number, scenarioConfigId: number, newOrder: number) => {
  return axios.put(`${SCENARIO_STEP_API_URL}/${stepId}/reorder?scenarioConfigId=${scenarioConfigId}&newOrder=${newOrder}`)
}

// 向上移动步骤
export const moveStepUp = (stepId: number) => {
  return axios.put(`${SCENARIO_STEP_API_URL}/${stepId}/move-up`)
}

// 向下移动步骤
export const moveStepDown = (stepId: number) => {
  return axios.put(`${SCENARIO_STEP_API_URL}/${stepId}/move-down`)
}

// 复制步骤
export const copyStep = (stepId: number, newName: string) => {
  return axios.post<ScenarioStep>(`${SCENARIO_STEP_API_URL}/${stepId}/copy?newName=${newName}`)
}

// 删除场景步骤
export const deleteScenarioStep = (id: number) => {
  return axios.delete(`${SCENARIO_STEP_API_URL}/${id}`)
}

// 批量删除步骤
export const deleteStepsByScenarioConfigId = (scenarioConfigId: number) => {
  return axios.delete(`${SCENARIO_STEP_API_URL}/scenario-config/${scenarioConfigId}`)
}

// 场景变量相关API
// 创建场景变量
export const createScenarioVariable = (scenarioVariable: ScenarioVariable) => {
  return axios.post<ScenarioVariable>(SCENARIO_VARIABLE_API_URL, scenarioVariable)
}

// 根据ID获取场景变量
export const getScenarioVariableById = (id: number) => {
  return axios.get<ScenarioVariable>(`${SCENARIO_VARIABLE_API_URL}/${id}`)
}

// 根据场景配置ID获取所有变量
export const getVariablesByScenarioConfigId = (
  scenarioConfigId: number, 
  requiredOnly: boolean = false, 
  encryptedOnly: boolean = false,
  page: number = 0,
  size: number = 10
) => {
  return axios.get<ScenarioVariable[] | PageResponse<ScenarioVariable>>(
    `${SCENARIO_VARIABLE_API_URL}/scenario-config/${scenarioConfigId}?requiredOnly=${requiredOnly}&encryptedOnly=${encryptedOnly}&page=${page}&size=${size}`
  )
}

// 根据场景配置ID和变量名称获取变量
export const getVariableByName = (scenarioConfigId: number, name: string) => {
  return axios.get<ScenarioVariable>(`${SCENARIO_VARIABLE_API_URL}/scenario-config/${scenarioConfigId}/name/${name}`)
}

// 更新场景变量
export const updateScenarioVariable = (id: number, scenarioVariable: ScenarioVariable) => {
  return axios.put<ScenarioVariable>(`${SCENARIO_VARIABLE_API_URL}/${id}`, scenarioVariable)
}

// 更新变量当前值
export const updateVariableCurrentValue = (scenarioConfigId: number, name: string, currentValue: string) => {
  return axios.put(`${SCENARIO_VARIABLE_API_URL}/scenario-config/${scenarioConfigId}/name/${name}/current-value?currentValue=${currentValue}`)
}

// 清空所有变量的当前值
export const clearAllCurrentValues = (scenarioConfigId: number) => {
  return axios.put(`${SCENARIO_VARIABLE_API_URL}/scenario-config/${scenarioConfigId}/clear-current-values`)
}

// 生成随机值
export const generateRandomValue = (id: number) => {
  return axios.post(`${SCENARIO_VARIABLE_API_URL}/${id}/generate-value`)
}

// 验证变量值
export const validateVariableValue = (id: number, value: string) => {
  return axios.post(`${SCENARIO_VARIABLE_API_URL}/${id}/validate-value?value=${value}`)
}

// 复制变量
export const copyVariable = (variableId: number, newName: string) => {
  return axios.post<ScenarioVariable>(`${SCENARIO_VARIABLE_API_URL}/${variableId}/copy?newName=${newName}`)
}

// 删除场景变量
export const deleteScenarioVariable = (id: number) => {
  return axios.delete(`${SCENARIO_VARIABLE_API_URL}/${id}`)
}

// 批量删除变量
export const deleteVariablesByScenarioConfigId = (scenarioConfigId: number) => {
  return axios.delete(`${SCENARIO_VARIABLE_API_URL}/scenario-config/${scenarioConfigId}`)
}

// 测试场景相关API
// 创建测试场景
export const createTestScenario = (testScenario: TestScenario) => {
  return axios.post<TestScenario>(TEST_SCENARIO_API_URL, testScenario)
}

// 根据ID获取测试场景
export const getTestScenarioById = (id: number) => {
  return axios.get<TestScenario>(`${TEST_SCENARIO_API_URL}/${id}`)
}

// 获取所有测试场景
export const getAllTestScenarios = () => {
  return axios.get<TestScenario[]>(TEST_SCENARIO_API_URL)
}

// 分页获取测试场景
export const getTestScenarios = (page: number = 0, size: number = 10, sortBy: string = 'id', direction: string = 'ASC') => {
  return axios.get(`${TEST_SCENARIO_API_URL}/page?page=${page}&size=${size}&sortBy=${sortBy}&direction=${direction}`)
}

// 更新测试场景
export const updateTestScenario = (id: number, testScenario: TestScenario) => {
  return axios.put<TestScenario>(`${TEST_SCENARIO_API_URL}/${id}`, testScenario)
}

// 删除测试场景
export const deleteTestScenario = (id: number) => {
  return axios.delete(`${TEST_SCENARIO_API_URL}/${id}`)
}

// 根据场景名称查找测试场景
export const getTestScenariosByName = (name: string) => {
  return axios.get<TestScenario[]>(`${TEST_SCENARIO_API_URL}/search/name?name=${name}`)
}

// 根据项目ID查找测试场景
export const getTestScenariosByProjectId = (projectId: number) => {
  return axios.get<TestScenario[]>(`${TEST_SCENARIO_API_URL}/project/${projectId}`)
}

// 根据分类查找测试场景
export const getTestScenariosByCategory = (category: string) => {
  return axios.get<TestScenario[]>(`${TEST_SCENARIO_API_URL}/category/${category}`)
}

// 根据风险等级查找测试场景
export const getTestScenariosByRiskLevel = (riskLevel: string) => {
  return axios.get<TestScenario[]>(`${TEST_SCENARIO_API_URL}/risk-level/${riskLevel}`)
}

// 根据优先级查找测试场景
export const getTestScenariosByPriority = (priority: number) => {
  return axios.get<TestScenario[]>(`${TEST_SCENARIO_API_URL}/priority/${priority}`)
}

// 获取启用的测试场景
export const getEnabledTestScenarios = () => {
  return axios.get<TestScenario[]>(`${TEST_SCENARIO_API_URL}/enabled`)
}

// 搜索测试场景
export const searchTestScenarios = (
  name?: string,
  projectId?: number,
  category?: string,
  riskLevel?: string,
  enabled?: boolean,
  page: number = 0,
  size: number = 10
) => {
  const params = new URLSearchParams()
  if (name) params.append('name', name)
  if (projectId !== undefined) params.append('projectId', projectId.toString())
  if (category) params.append('category', category)
  if (riskLevel) params.append('riskLevel', riskLevel)
  if (enabled !== undefined) params.append('enabled', enabled.toString())
  params.append('page', page.toString())
  params.append('size', size.toString())
  
  return axios.get(`${TEST_SCENARIO_API_URL}/search?${params.toString()}`)
}

// 复制测试场景
export const copyTestScenario = (id: number, newName: string, creator: string) => {
  return axios.post<TestScenario>(`${TEST_SCENARIO_API_URL}/${id}/copy?newName=${newName}&creator=${creator}`)
}

// 获取测试场景统计数据
export const getTestScenarioStatistics = () => {
  return axios.get(`${TEST_SCENARIO_API_URL}/statistics`)
}