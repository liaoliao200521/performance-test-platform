// 分页响应接口
export interface PageResponse<T> {
  content: T[]
  pageable: {
    pageNumber: number
    pageSize: number
    sort: {
      sorted: boolean
      unsorted: boolean
      empty: boolean
    }
    offset: number
    paged: boolean
    unpaged: boolean
  }
  totalPages: number
  totalElements: number
  last: boolean
  size: number
  number: number
  sort: {
    sorted: boolean
    unsorted: boolean
    empty: boolean
  }
  first: boolean
  numberOfElements: number
  empty: boolean
}

export interface ScenarioConfig {
  id?: number
  name: string
  configCode?: string
  description?: string
  projectId?: number
  scenarioId?: number
  creator: string
  maintainer?: string
  status: ConfigStatus
  type: ScenarioType
  category?: string
  tags?: string
  priority: number
  isTemplate?: boolean
  parentConfigId?: number
  concurrentUsers: number
  durationMinutes: number
  rampUpMinutes?: number
  steadyStateMinutes?: number
  rampDownMinutes?: number
  loadGeneratorCount?: number
  loadGeneratorType?: string
  resourceRequirements?: string
  targetEnvironment: string
  baseUrl?: string
  environmentVariables?: string
  networkConfig?: string
  testDataConfig?: string
  dataIsolation?: boolean
  dataCleanup?: boolean
  enableMonitoring?: boolean
  monitoringConfig?: string
  alertRules?: string
  customParams?: string
  advancedSettings?: string
  testScriptId?: number // 关联的测试脚本ID
  testScriptType?: 'NONE' | 'UPLOAD' | 'CONFIG' // 测试脚本类型
  executionCount?: number
  lastExecutionTime?: string
  lastExecutionResult?: string
  validationStatus?: string
  validationMessage?: string
  createdAt?: string
  updatedAt?: string
  // 添加性能指标配置字段
  targetThroughput?: number // 目标吞吐量（TPS）
  maxResponseTime?: number // 最大响应时间（毫秒）
  targetSuccessRate?: number // 目标成功率（%）
  maxErrorRate?: number // 最大错误率（%）
  steps?: ScenarioStep[] // 场景步骤
  variables?: ScenarioVariable[] // 场景变量
}

export enum ConfigStatus {
  DRAFT = 'DRAFT',
  VALIDATING = 'VALIDATING',
  VALID = 'VALID',
  INVALID = 'INVALID',
  PUBLISHED = 'PUBLISHED',
  DEPRECATED = 'DEPRECATED',
  ARCHIVED = 'ARCHIVED'
}

export enum ScenarioType {
  LOAD_TEST = 'LOAD_TEST',
  STRESS_TEST = 'STRESS_TEST',
  SPIKE_TEST = 'SPIKE_TEST',
  VOLUME_TEST = 'VOLUME_TEST',
  ENDURANCE_TEST = 'ENDURANCE_TEST',
  SCALABILITY_TEST = 'SCALABILITY_TEST',
  BASELINE_TEST = 'BASELINE_TEST'
}

export interface TestScenario {
  id?: number
  name: string
  description?: string
  category?: string
  businessFlow?: string
  preconditions?: string
  testSteps?: string
  expectedResults?: string
  riskLevel?: string
  priority?: number
  enabled?: boolean
  creator?: string
  projectId?: number
  createdAt?: string
  updatedAt?: string
}

// 场景步骤接口
export interface ScenarioStep {
  id?: number
  scenarioConfigId?: number
  scenarioConfig?: {
    id: number
  }
  name: string
  description?: string
  stepOrder: number
  type: StepType
  status: StepStatus
  requestUrl?: string
  httpMethod?: string
  requestHeaders?: string
  requestBody?: string
  contentType?: string
  queryParameters?: string
  pathParameters?: string
  formParameters?: string
  expectedStatusCode?: number
  responseAssertions?: string
  responseExtractors?: string
  timeoutSeconds?: number
  thinkTimeSeconds?: number
  delayBeforeSeconds?: number
  delayAfterSeconds?: number
  retryCount?: number
  retryIntervalSeconds?: number
  retryCondition?: string
  executionCondition?: string
  skipOnFailure?: boolean
  stopOnFailure?: boolean
  weight?: number
  executionPercentage?: number
  dataSource?: string
  dataParameters?: string
  parameterization?: string
  preScript?: string
  postScript?: string
  scriptLanguage?: string
  enableMonitoring?: boolean
  customMetrics?: string
  customProperties?: string
  tags?: string
  notes?: string
  createdAt?: string
  updatedAt?: string
}

// 步骤类型枚举
export enum StepType {
  HTTP_REQUEST = 'HTTP_REQUEST',
  API_CALL = 'API_CALL',
  DATABASE_QUERY = 'DATABASE_QUERY',
  FILE_UPLOAD = 'FILE_UPLOAD',
  FILE_DOWNLOAD = 'FILE_DOWNLOAD',
  SOAP_REQUEST = 'SOAP_REQUEST',
  TCP_REQUEST = 'TCP_REQUEST',
  UDP_REQUEST = 'UDP_REQUEST',
  WEBSOCKET = 'WEBSOCKET',
  SCRIPT_EXECUTION = 'SCRIPT_EXECUTION',
  WAIT = 'WAIT',
  LOOP_START = 'LOOP_START',
  LOOP_END = 'LOOP_END',
  CONDITION = 'CONDITION',
  TRANSACTION_START = 'TRANSACTION_START',
  TRANSACTION_END = 'TRANSACTION_END',
  ASSERTION = 'ASSERTION',
  EXTRACTION = 'EXTRACTION',
  CUSTOM = 'CUSTOM'
}

// 步骤状态枚举
export enum StepStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  DEBUG = 'DEBUG',
  DEPRECATED = 'DEPRECATED'
}

// 场景变量接口
export interface ScenarioVariable {
  id?: number
  scenarioConfigId?: number
  name: string
  description?: string
  type: VariableType
  dataType: DataType
  scope: VariableScope
  defaultValue?: string
  currentValue?: string
  isRequired?: boolean
  isEncrypted?: boolean
  dataSourceType?: DataSourceType
  dataSourceConfig?: string
  dataFilePath?: string
  sqlQuery?: string
  csvColumnName?: string
  sharingMode?: string
  generationRule?: string
  minValue?: string
  maxValue?: string
  pattern?: string
  format?: string
  prefix?: string
  suffix?: string
  stringLength?: number
  decimalPlaces?: number
  updateStrategy?: UpdateStrategy
  updateFrequency?: number
  updateCondition?: string
  validationRules?: string
  allowedValues?: string
  forbiddenValues?: string
  dependentVariables?: string
  dependencyExpression?: string
  customProperties?: string
  tags?: string
  notes?: string
  createdAt?: string
  updatedAt?: string
}

// 变量类型枚举
export enum VariableType {
  CONSTANT = 'CONSTANT',
  PARAMETER = 'PARAMETER',
  ENVIRONMENT = 'ENVIRONMENT',
  RANDOM = 'RANDOM',
  COUNTER = 'COUNTER',
  UUID = 'UUID',
  TIMESTAMP = 'TIMESTAMP',
  FILE_DATA = 'FILE_DATA',
  DATABASE_DATA = 'DATABASE_DATA',
  CALCULATED = 'CALCULATED',
  EXTRACTED = 'EXTRACTED',
  USER_DEFINED = 'USER_DEFINED',
  SYSTEM = 'SYSTEM'
}

// 数据类型枚举
export enum DataType {
  STRING = 'STRING',
  INTEGER = 'INTEGER',
  LONG = 'LONG',
  DOUBLE = 'DOUBLE',
  BOOLEAN = 'BOOLEAN',
  DATE = 'DATE',
  DATETIME = 'DATETIME',
  TIME = 'TIME',
  JSON = 'JSON',
  XML = 'XML',
  BINARY = 'BINARY',
  EMAIL = 'EMAIL',
  PHONE = 'PHONE',
  URL = 'URL',
  IP = 'IP',
  UUID = 'UUID'
}

// 变量作用域枚举
export enum VariableScope {
  GLOBAL = 'GLOBAL',
  SCENARIO = 'SCENARIO',
  THREAD = 'THREAD',
  ITERATION = 'ITERATION',
  STEP = 'STEP'
}

// 数据源类型枚举
export enum DataSourceType {
  STATIC = 'STATIC',
  CSV_FILE = 'CSV_FILE',
  EXCEL_FILE = 'EXCEL_FILE',
  JSON_FILE = 'JSON_FILE',
  XML_FILE = 'XML_FILE',
  DATABASE = 'DATABASE',
  API_ENDPOINT = 'API_ENDPOINT',
  RANDOM_GENERATOR = 'RANDOM_GENERATOR',
  CUSTOM_FUNCTION = 'CUSTOM_FUNCTION',
  ENVIRONMENT_VAR = 'ENVIRONMENT_VAR'
}

// 更新策略枚举
export enum UpdateStrategy {
  ONCE = 'ONCE',
  EACH_ITERATION = 'EACH_ITERATION',
  EACH_REQUEST = 'EACH_REQUEST',
  EACH_THREAD = 'EACH_THREAD',
  EACH_USER = 'EACH_USER',
  CUSTOM_FREQUENCY = 'CUSTOM_FREQUENCY',
  CONDITION_BASED = 'CONDITION_BASED'
}