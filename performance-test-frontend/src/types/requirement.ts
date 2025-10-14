export interface LoadTestRequirement {
  id?: number
  name: string
  requirementCode?: string
  description?: string
  projectId: number
  requester: string
  department?: string
  expectedStartTime: string
  expectedEndTime: string
  priority: number
  status: RequirementStatus
  type: RequirementType
  targetSystem?: string
  testObjectives?: string
  acceptanceCriteria?: string
  technicalRequirements?: string
  environmentRequirements?: string
  dataRequirements?: string
  riskAssessment?: string
  assignee?: string
  reviewer?: string
  reviewedAt?: string
  reviewComments?: string
  approvedAt?: string
  approver?: string
  approvalComments?: string
  createdAt?: string
  updatedAt?: string
}

export enum RequirementStatus {
  DRAFT = 'DRAFT',
  SUBMITTED = 'SUBMITTED',
  UNDER_REVIEW = 'UNDER_REVIEW',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED'
}

export enum RequirementType {
  PERFORMANCE_TEST = 'PERFORMANCE_TEST',
  LOAD_TEST = 'LOAD_TEST',
  STRESS_TEST = 'STRESS_TEST',
  STABILITY_TEST = 'STABILITY_TEST',
  CAPACITY_TEST = 'CAPACITY_TEST'
}