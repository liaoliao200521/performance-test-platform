export interface TestPlan {
  id?: number
  name: string
  description?: string
  projectId?: number
  testPurpose?: string
  // 添加计划开始时间和结束时间字段
  plannedStartTime?: string
  plannedEndTime?: string
  machineCount?: number
  machineModel?: string
  executor?: string
  serviceIds?: string
  scenarioId?: number
  scenarioConfigId?: number
  // 添加压测需求ID字段
  requirementId?: number
  department?: string
  participants?: string
  notificationContent?: string
  notificationMethod?: NotificationMethod
  status?: TestStatus
  createdAt?: string
  updatedAt?: string
  // 监控URL字段
  monitorUrl?: string
  // 风险评估相关字段
  riskAssessments?: RiskAssessment[]
  // 回滚方案相关字段（改为非可选）
  rollbackPlan: RollbackPlan
  // 审批流程相关字段
  approvalProcesses?: ApprovalProcess[]
}

// 风险评估接口
export interface RiskAssessment {
  id?: number
  riskName: string
  description?: string
  riskLevel: RiskLevel
  probability?: number
  impactLevel?: number
  riskValue?: number
  testPlanId?: number
  createdAt?: string
  updatedAt?: string
}

// 风险应对方案接口
export interface RiskResponse {
  id?: number
  responseName: string
  description?: string
  responseType: ResponseType
  responsiblePerson: string
  actionSteps?: string
  estimatedCompletionTime?: string
  actualCompletionTime?: string
  status?: ResponseStatus
  riskAssessmentId?: number
  createdAt?: string
  updatedAt?: string
}

// 回滚方案接口
export interface RollbackPlan {
  id?: number
  planName: string
  description?: string
  triggerConditions?: string
  rollbackSteps?: string
  responsiblePerson: string
  estimatedRollbackTime?: number
  status?: PlanStatus
  testPlanId?: number
  createdAt?: string
  updatedAt?: string
}

// 审批流程接口
export interface ApprovalProcess {
  id?: number
  processName: string
  approvalType: ApprovalType
  testPlanId?: number
  currentStep?: number
  totalSteps?: number
  status?: ProcessStatus
  applicant: string
  applicationTime?: string
  completionTime?: string
  approvalComment?: string
  createdAt?: string
  updatedAt?: string
  approvalSteps?: ApprovalStep[]
}

// 审批节点接口
export interface ApprovalStep {
  id?: number
  stepName: string
  stepOrder: number
  approver: string
  approverRole?: string
  approvalComment?: string
  status?: StepStatus
  approvalProcessId?: number
  approvalTime?: string
  // 添加审批条件字段
  condition?: string
  createdAt?: string
  updatedAt?: string
}

// 风险等级枚举
export enum RiskLevel {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL'
}

// 风险应对策略类型枚举
export enum ResponseType {
  AVOID = 'AVOID',
  MITIGATE = 'MITIGATE',
  TRANSFER = 'TRANSFER',
  ACCEPT = 'ACCEPT'
}

// 风险应对状态枚举
export enum ResponseStatus {
  PENDING = 'PENDING',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED'
}

// 回滚方案状态枚举
export enum PlanStatus {
  DRAFT = 'DRAFT',
  APPROVED = 'APPROVED',
  ACTIVE = 'ACTIVE',
  ARCHIVED = 'ARCHIVED'
}

// 审批类型枚举
export enum ApprovalType {
  TEST_PLAN = 'TEST_PLAN',
  RISK_ASSESSMENT = 'RISK_ASSESSMENT',
  ROLLBACK_PLAN = 'ROLLBACK_PLAN'
}

// 审批流程状态枚举
export enum ProcessStatus {
  PENDING = 'PENDING',
  APPROVING = 'APPROVING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  CANCELLED = 'CANCELLED'
}

// 审批节点状态枚举
export enum StepStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED'
}

export interface TestResult {
  id?: number
  testPlanId: number
  requestUrl: string
  httpMethod: string
  responseTime: number
  statusCode: number
  errorMessage?: string
  timestamp: number
  createdAt?: string
}

export enum TestStatus {
  CREATED = 'CREATED',
  RUNNING = 'RUNNING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
  STOPPED = 'STOPPED'
}

export enum NotificationMethod {
  NONE = 'NONE',
  EMAIL = 'EMAIL',
  SMS = 'SMS',
  WECHAT = 'WECHAT'
}