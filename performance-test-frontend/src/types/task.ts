export interface LoadTestTask {
  id?: number
  name: string
  taskCode?: string
  description?: string
  requirementId: number
  projectId?: number
  scenarioConfigId?: number
  executor: string
  assignee?: string
  plannedStartTime: string
  plannedEndTime: string
  actualStartTime?: string
  actualEndTime?: string
  status: TaskStatus
  type: TaskType
  priority: number
  progressPercentage?: number
  testEnvironment?: string
  testData?: string
  testConfiguration?: string
  concurrentUsers?: number
  testDuration?: number
  rampUpTime?: number
  targetThroughput?: number
  maxResponseTime?: number
  loadTestEngine?: LoadTestEngine
  testScripts?: string
  testResult?: string
  executionLogs?: string
  errorMessages?: string
  successRate?: number
  averageResponseTime?: number
  maxActualResponseTime?: number
  throughput?: number
  errorRate?: number
  reportPath?: string
  createdAt?: string
  updatedAt?: string
}

export enum TaskStatus {
  PENDING = 'PENDING',
  READY = 'READY',
  RUNNING = 'RUNNING',
  PAUSED = 'PAUSED',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
  CANCELLED = 'CANCELLED',
  TIMEOUT = 'TIMEOUT'
}

export enum TaskType {
  PERFORMANCE_TEST = 'PERFORMANCE_TEST',
  LOAD_TEST = 'LOAD_TEST',
  STRESS_TEST = 'STRESS_TEST',
  STABILITY_TEST = 'STABILITY_TEST',
  CAPACITY_TEST = 'CAPACITY_TEST',
  BASELINE_TEST = 'BASELINE_TEST'
}

export enum LoadTestEngine {
  JMETER = 'JMETER',
  GATLING = 'GATLING',
  K6 = 'K6'
}

export interface TaskExecution {
  id?: number
  taskId: number
  executionTime?: string
  executor?: string
  status?: string
  result?: string
  log?: string
  startTime?: string
  endTime?: string
}