export interface MonitorConfig {
  id?: number
  configName: string
  description?: string
  monitorType: MonitorType
  collectionInterval?: number
  enabled?: boolean
  targets?: string
  thresholds?: string
  alertRules?: string
  retentionDays?: number
  createdBy?: string
  createdAt?: string
  updatedAt?: string
  monitorRules?: MonitorRule[]
}

export interface MonitorRule {
  id?: number
  ruleName: string
  description?: string
  ruleType: RuleType
  metricName: string
  operator: ComparisonOperator
  thresholdValue: number
  durationSeconds?: number
  alertLevel: AlertLevel
  alertMessage?: string
  enabled?: boolean
  silenceMinutes?: number
  monitorConfigId?: number
  createdAt?: string
  updatedAt?: string
}

export enum MonitorType {
  SYSTEM_RESOURCE = 'SYSTEM_RESOURCE',
  APPLICATION_PERFORMANCE = 'APPLICATION_PERFORMANCE',
  BUSINESS_METRIC = 'BUSINESS_METRIC',
  NETWORK_MONITORING = 'NETWORK_MONITORING',
  DATABASE_MONITORING = 'DATABASE_MONITORING',
  CUSTOM = 'CUSTOM'
}

export enum RuleType {
  THRESHOLD = 'THRESHOLD',
  TREND = 'TREND',
  ANOMALY = 'ANOMALY',
  BASELINE = 'BASELINE',
  COMPOSITE = 'COMPOSITE'
}

export enum ComparisonOperator {
  GREATER_THAN = 'GREATER_THAN',
  GREATER_THAN_OR_EQUAL = 'GREATER_THAN_OR_EQUAL',
  LESS_THAN = 'LESS_THAN',
  LESS_THAN_OR_EQUAL = 'LESS_THAN_OR_EQUAL',
  EQUAL = 'EQUAL',
  NOT_EQUAL = 'NOT_EQUAL'
}

export enum AlertLevel {
  INFO = 'INFO',
  WARNING = 'WARNING',
  ERROR = 'ERROR',
  CRITICAL = 'CRITICAL'
}