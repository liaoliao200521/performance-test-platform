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