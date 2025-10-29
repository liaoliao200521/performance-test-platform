<template>
  <div class="test-plan-detail">
    <div class="detail-header">
      <h2>测试计划详情</h2>
      <div class="header-actions">
        <el-button @click="handleEdit">编辑</el-button>
        <el-button @click="handleCancel">返回</el-button>
      </div>
    </div>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="基本信息" name="basic">
        <el-card class="info-card">
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="info-item">
                <span class="label">计划名称:</span>
                <span class="value">{{ testPlan.name }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">状态:</span>
                <span class="value">
                  <el-tag :type="getStatusTagType(testPlan.status)">
                    {{ testPlan.status }}
                  </el-tag>
                </span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">创建时间:</span>
                <span class="value">{{ formatDateTime(testPlan.createdAt) }}</span>
              </div>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="info-item">
                <span class="label">监控URL:</span>
                <span class="value">{{ testPlan.monitorUrl }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">执行人:</span>
                <span class="value">{{ testPlan.executor }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">所属项目:</span>
                <span class="value">{{ getProjectName(testPlan.projectId) }}</span>
              </div>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="info-item">
                <span class="label">测试场景:</span>
                <span class="value">{{ getScenarioName(testPlan.scenarioId) }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">场景配置:</span>
                <span class="value">{{ getScenarioConfigName(testPlan.scenarioConfigId) }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">测试时间:</span>
                <span class="value">{{ formatDateTime(testPlan.testTime) }}</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
        
        <el-card class="description-card">
          <div slot="header" class="clearfix">
            <span>详细信息</span>
          </div>
          <div class="info-item">
            <span class="label">测试目的:</span>
            <span class="value">{{ testPlan.testPurpose }}</span>
          </div>
          <div class="info-item">
            <span class="label">描述:</span>
            <span class="value">{{ testPlan.description }}</span>
          </div>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="环境信息" name="environment">
        <el-card class="environment-card">
          <div slot="header" class="clearfix">
            <span>环境信息</span>
          </div>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="info-item">
                <span class="label">部门:</span>
                <span class="value">{{ testPlan.department }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">涉及服务:</span>
                <span class="value">{{ testPlan.serviceIds }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">参与人员:</span>
                <span class="value">{{ testPlan.participants }}</span>
              </div>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="info-item">
                <span class="label">机器数量:</span>
                <span class="value">{{ testPlan.machineCount }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">机器型号:</span>
                <span class="value">{{ testPlan.machineModel }}</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="通知配置" name="notification">
        <el-card class="notification-card">
          <div slot="header" class="clearfix">
            <span>通知配置</span>
          </div>
          <div class="info-item">
            <span class="label">通知方式:</span>
            <span class="value">{{ getNotificationMethodName(testPlan.notificationMethod) }}</span>
          </div>
          <div class="info-item">
            <span class="label">通知内容:</span>
            <span class="value">{{ testPlan.notificationContent }}</span>
          </div>
        </el-card>
      </el-tab-pane>
      
      <!-- 风险管理标签页 -->
      <el-tab-pane label="风险管理" name="riskManagement">
        <el-card class="risk-card">
          <div slot="header" class="clearfix">
            <span>风险评估</span>
          </div>
          <el-table :data="testPlan.riskAssessments" style="width: 100%">
            <el-table-column prop="riskName" label="风险名称" width="150"></el-table-column>
            <el-table-column prop="riskLevel" label="风险等级" width="100">
              <template #default="scope">
                <el-tag :type="getRiskLevelTagType(scope.row.riskLevel)">
                  {{ getRiskLevelName(scope.row.riskLevel) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="风险描述"></el-table-column>
          </el-table>
        </el-card>
        
        <el-card class="rollback-card" style="margin-top: 20px;">
          <div slot="header" class="clearfix">
            <span>回滚方案</span>
          </div>
          <div class="info-item">
            <span class="label">方案名称:</span>
            <span class="value">{{ testPlan.rollbackPlan?.planName }}</span>
          </div>
          <div class="info-item">
            <span class="label">负责人:</span>
            <span class="value">{{ testPlan.rollbackPlan?.responsiblePerson }}</span>
          </div>
          <div class="info-item">
            <span class="label">触发条件:</span>
            <span class="value">{{ testPlan.rollbackPlan?.triggerConditions }}</span>
          </div>
          <div class="info-item">
            <span class="label">回滚步骤:</span>
            <span class="value">{{ testPlan.rollbackPlan?.rollbackSteps }}</span>
          </div>
        </el-card>
      </el-tab-pane>
      
      <!-- 审批流程标签页 -->
      <el-tab-pane label="审批流程" name="approval">
        <el-card class="approval-card">
          <div slot="header" class="clearfix">
            <span>审批流程</span>
          </div>
          <div v-if="testPlan.approvalProcesses && testPlan.approvalProcesses.length > 0">
            <div class="info-item">
              <span class="label">流程名称:</span>
              <span class="value">{{ testPlan.approvalProcesses[0].processName }}</span>
            </div>
            <div class="info-item">
              <span class="label">申请人:</span>
              <span class="value">{{ testPlan.approvalProcesses[0].applicant }}</span>
            </div>
            <div class="info-item">
              <span class="label">审批类型:</span>
              <span class="value">{{ getApprovalTypeName(testPlan.approvalProcesses[0].approvalType) }}</span>
            </div>
            <div class="info-item">
              <span class="label">状态:</span>
              <span class="value">
                <el-tag :type="getProcessStatusTagType(testPlan.approvalProcesses[0].status)">
                  {{ testPlan.approvalProcesses[0].status }}
                </el-tag>
              </span>
            </div>
            
            <el-table :data="testPlan.approvalProcesses[0].approvalSteps" style="width: 100%; margin-top: 20px;">
              <el-table-column prop="stepName" label="步骤名称" width="150"></el-table-column>
              <el-table-column prop="approver" label="审批人" width="120"></el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStepStatusTagType(scope.row.status)">
                    {{ scope.row.status }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="approvalTime" label="审批时间" width="180">
                <template #default="scope">
                  {{ formatDateTime(scope.row.approvalTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="comments" label="审批意见"></el-table-column>
            </el-table>
          </div>
          <div v-else>
            <p>暂无审批流程信息</p>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { TestPlan } from '@/types/test'
import * as testApi from '@/api/test'
import * as projectApi from '@/api/project'
import * as scenarioApi from '@/api/scenario'
import { formatDateTime } from '@/utils/dateUtils'

const route = useRoute()
const router = useRouter()

const activeTab = ref('basic')

const testPlan = ref<TestPlan>({
  id: 0,
  name: '',
  status: 'CREATED'
})

// 映射数据
const projectMap = ref<Record<number, string>>({})
const scenarioMap = ref<Record<number, string>>({})
const scenarioConfigMap = ref<Record<number, string>>({})

const loading = ref(false)
const testPlanId = ref<number>(0)

// 状态标签类型
const getStatusTagType = (status: string | undefined) => {
  switch (status) {
    case 'CREATED': return 'info'
    case 'APPROVING': return 'warning'
    case 'APPROVED': return 'primary'
    case 'REJECTED': return 'danger'
    case 'EXECUTING': return 'warning'
    case 'COMPLETED': return 'success'
    case 'CANCELLED': return 'info'
    default: return 'info'
  }
}

// 获取测试计划详情
const fetchTestPlanDetail = async (id: number) => {
  loading.value = true
  try {
    const response = await testApi.getTestPlanById(id)
    testPlan.value = response.data
  } catch (error) {
    ElMessage.error('获取测试计划详情失败')
  } finally {
    loading.value = false
  }
}

// 获取项目列表
const fetchProjects = async () => {
  try {
    const response = await projectApi.getAllProjects()
    projectMap.value = response.data.reduce((map: Record<number, string>, project: any) => {
      map[project.id] = project.name
      return map
    }, {})
  } catch (error) {
    ElMessage.error('获取项目列表失败')
  }
}

// 获取测试场景列表
const fetchTestScenarios = async () => {
  try {
    const response = await scenarioApi.getAllTestScenarios()
    scenarioMap.value = response.data.reduce((map: Record<number, string>, scenario: any) => {
      map[scenario.id] = scenario.name
      return map
    }, {})
  } catch (error) {
    ElMessage.error('获取测试场景列表失败')
  }
}

// 获取场景配置列表
const fetchScenarioConfigs = async () => {
  try {
    const response = await scenarioApi.getScenarioConfigs(0, 1000) // 获取所有配置
    scenarioConfigMap.value = response.data.content.reduce((map: Record<number, string>, config: any) => {
      map[config.id] = config.name
      return map
    }, {})
  } catch (error) {
    ElMessage.error('获取场景配置列表失败')
  }
}

// 获取项目名称
const getProjectName = (projectId: number | undefined) => {
  if (!projectId) return '未指定'
  return projectMap.value[projectId] || `项目${projectId}`
}

// 获取测试场景名称
const getScenarioName = (scenarioId: number | undefined) => {
  if (!scenarioId) return '未指定'
  return scenarioMap.value[scenarioId] || `场景${scenarioId}`
}

// 获取场景配置名称
const getScenarioConfigName = (configId: number | undefined) => {
  if (!configId) return '未指定'
  return scenarioConfigMap.value[configId] || `配置${configId}`
}

// 风险等级标签类型
const getRiskLevelTagType = (riskLevel: string | undefined) => {
  switch (riskLevel) {
    case 'LOW': return 'success'
    case 'MEDIUM': return 'warning'
    case 'HIGH': return 'danger'
    case 'CRITICAL': return 'danger'
    default: return 'info'
  }
}

// 风险等级名称
const getRiskLevelName = (riskLevel: string | undefined) => {
  switch (riskLevel) {
    case 'LOW': return '低'
    case 'MEDIUM': return '中'
    case 'HIGH': return '高'
    case 'CRITICAL': return '严重'
    default: return '未指定'
  }
}

// 通知方式名称
const getNotificationMethodName = (method: string | undefined) => {
  switch (method) {
    case 'EMAIL': return '邮件'
    case 'SMS': return '短信'
    case 'DINGTALK': return '钉钉'
    case 'WECHAT': return '微信'
    default: return '未指定'
  }
}

// 审批类型名称
const getApprovalTypeName = (type: string | undefined) => {
  switch (type) {
    case 'TECHNICAL': return '技术审批'
    case 'BUSINESS': return '业务审批'
    case 'MANAGEMENT': return '管理审批'
    default: return '未指定'
  }
}

// 流程状态标签类型
const getProcessStatusTagType = (status: string | undefined) => {
  switch (status) {
    case 'PENDING': return 'info'
    case 'APPROVING': return 'warning'
    case 'APPROVED': return 'success'
    case 'REJECTED': return 'danger'
    default: return 'info'
  }
}

// 步骤状态标签类型
const getStepStatusTagType = (status: string | undefined) => {
  switch (status) {
    case 'PENDING': return 'info'
    case 'APPROVING': return 'warning'
    case 'APPROVED': return 'success'
    case 'REJECTED': return 'danger'
    default: return 'info'
  }
}

// 编辑测试计划
const handleEdit = () => {
  router.push(`/test-plans/edit/${testPlanId.value}`)
}

// 返回列表
const handleCancel = () => {
  router.push('/test-plans')
}

// 组件挂载时获取数据
onMounted(() => {
  const id = Number(route.params.id)
  if (id) {
    testPlanId.value = id
    fetchTestPlanDetail(id)
    fetchProjects()
    fetchTestScenarios()
    fetchScenarioConfigs()
  }
})
</script>

<style scoped>
.test-plan-detail {
  padding: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.detail-header h2 {
  font-size: 24px;
  color: #333;
}

.info-card, .description-card, .environment-card, .notification-card, .risk-card, .rollback-card, .approval-card {
  margin-bottom: 20px;
}

.info-item {
  margin-bottom: 15px;
  display: flex;
}

.label {
  font-weight: bold;
  width: 100px;
  color: #666;
}

.value {
  flex: 1;
  color: #333;
}
</style>