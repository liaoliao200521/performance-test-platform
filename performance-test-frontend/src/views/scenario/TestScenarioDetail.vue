<template>
  <div class="test-scenario-detail" v-loading="loading">
    <div class="header">
      <h2>测试场景详情</h2>
      <div>
        <el-button @click="handleEdit">编辑</el-button>
        <el-button @click="handleCancel">返回</el-button>
      </div>
    </div>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="基本信息" name="basic">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>基本信息</span>
            </div>
          </template>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="info-item">
                <span class="label">场景名称:</span>
                <span class="value">{{ testScenario.name }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">所属项目:</span>
                <span class="value">{{ getProjectName(testScenario.projectId) }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">场景分类:</span>
                <span class="value">{{ testScenario.category }}</span>
              </div>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="info-item">
                <span class="label">风险等级:</span>
                <span class="value">
                  <el-tag :type="getRiskLevelType(testScenario.riskLevel)">
                    {{ getRiskLevelName(testScenario.riskLevel) }}
                  </el-tag>
                </span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">优先级:</span>
                <span class="value">
                  <el-rate v-model="testScenario.priority" :max="5" disabled />
                </span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">状态:</span>
                <span class="value">
                  <el-tag :type="testScenario.enabled ? 'success' : 'info'">
                    {{ testScenario.enabled ? '启用' : '禁用' }}
                  </el-tag>
                </span>
              </div>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="info-item">
                <span class="label">创建人:</span>
                <span class="value">{{ testScenario.creator }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">创建时间:</span>
                <span class="value">{{ formatDate(testScenario.createdAt) }}</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-item">
                <span class="label">更新时间:</span>
                <span class="value">{{ formatDate(testScenario.updatedAt) }}</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
        
        <el-card class="description-card">
          <template #header>
            <div class="card-header">
              <span>场景描述</span>
            </div>
          </template>
          <div class="info-item">
            <span class="value">{{ testScenario.description }}</span>
          </div>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="业务信息" name="business">
        <el-card class="business-card">
          <template #header>
            <div class="card-header">
              <span>业务信息</span>
            </div>
          </template>
          <div class="info-item">
            <span class="label">业务流程:</span>
            <span class="value">{{ testScenario.businessFlow }}</span>
          </div>
          <div class="info-item">
            <span class="label">前置条件:</span>
            <span class="value">{{ testScenario.preconditions }}</span>
          </div>
          <div class="info-item">
            <span class="label">测试步骤:</span>
            <span class="value">{{ testScenario.testSteps }}</span>
          </div>
          <div class="info-item">
            <span class="label">预期结果:</span>
            <span class="value">{{ testScenario.expectedResults }}</span>
          </div>
        </el-card>
      </el-tab-pane>
      
      <!-- 关联信息标签页 -->
      <el-tab-pane label="关联信息" name="related">
        <el-card class="related-card">
          <template #header>
            <div class="card-header">
              <span>关联的场景配置</span>
            </div>
          </template>
          <el-table :data="scenarioConfigs" style="width: 100%">
            <el-table-column prop="name" label="配置名称" width="200" />
            <el-table-column prop="configCode" label="配置编号" width="150" />
            <el-table-column prop="type" label="场景类型" width="120">
              <template #default="scope">
                {{ getScenarioTypeName(scope.row.type) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getConfigStatusType(scope.row.status)">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="priority" label="优先级" width="80">
              <template #default="scope">
                <el-rate v-model="scope.row.priority" :max="5" disabled />
              </template>
            </el-table-column>
            <el-table-column prop="concurrentUsers" label="并发用户" width="100" />
            <el-table-column prop="durationMinutes" label="持续时间(分钟)" width="120" />
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button size="small" @click="viewScenarioConfig(scope.row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
        
        <el-card class="related-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>关联的测试计划</span>
            </div>
          </template>
          <el-table :data="testPlans" style="width: 100%">
            <el-table-column prop="name" label="计划名称" width="200" />
            <el-table-column prop="projectName" label="所属项目" width="150">
              <template #default="scope">
                {{ getProjectName(scope.row.projectId) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getTestPlanStatusType(scope.row.status)">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="executor" label="执行人" width="120" />
            <el-table-column prop="createdAt" label="创建时间" width="180" />
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button size="small" @click="viewTestPlan(scope.row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { TestScenario, ScenarioConfig } from '@/types/scenario'
import { TestPlan } from '@/types/test'
import * as scenarioApi from '@/api/scenario'
import * as projectApi from '@/api/project'
import * as testApi from '@/api/test'

const route = useRoute()
const router = useRouter()

const activeTab = ref('basic')

const testScenario = ref<TestScenario>({
  id: 0,
  name: '',
  priority: 1,
  enabled: true
})

// 关联信息
const projectMap = ref<Record<number, string>>({})
const scenarioConfigs = ref<ScenarioConfig[]>([])
const testPlans = ref<TestPlan[]>([])

const loading = ref(false)
const testScenarioId = ref<number>(0)

// 格式化日期
const formatDate = (dateString: string | undefined) => {
  if (!dateString) return '未指定'
  return new Date(dateString).toLocaleString('zh-CN')
}

// 获取测试场景详情
const fetchTestScenarioDetail = async (id: number) => {
  loading.value = true
  try {
    const response = await scenarioApi.getTestScenarioById(id)
    testScenario.value = response.data
  } catch (error) {
    ElMessage.error('获取测试场景详情失败')
  } finally {
    loading.value = false
  }
}

// 获取关联的场景配置
const fetchScenarioConfigs = async (scenarioId: number) => {
  try {
    const response = await scenarioApi.getScenarioConfigsByScenarioId(scenarioId)
    // 确保返回的数据是数组类型
    scenarioConfigs.value = Array.isArray(response.data) ? response.data : []
  } catch (error) {
    ElMessage.error('获取关联的场景配置失败')
    // 发生错误时确保是空数组
    scenarioConfigs.value = []
  }
}

// 获取关联的测试计划
const fetchTestPlans = async (scenarioId: number) => {
  try {
    const response = await testApi.getTestPlansByScenarioId(scenarioId)
    // 确保返回的数据是数组类型
    testPlans.value = Array.isArray(response.data) ? response.data : []
  } catch (error) {
    ElMessage.error('获取关联的测试计划失败')
    // 发生错误时确保是空数组
    testPlans.value = []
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

// 获取项目名称
const getProjectName = (projectId: number | undefined) => {
  if (!projectId) return '未指定'
  return projectMap.value[projectId] || `项目${projectId}`
}

// 风险等级标签类型
const getRiskLevelType = (riskLevel: string | undefined) => {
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

// 场景类型名称
const getScenarioTypeName = (type: string | undefined) => {
  switch (type) {
    case 'LOAD_TEST': return '负载测试'
    case 'STRESS_TEST': return '压力测试'
    case 'SPIKE_TEST': return '峰值测试'
    case 'VOLUME_TEST': return '容量测试'
    case 'ENDURANCE_TEST': return '持久性测试'
    case 'SCALABILITY_TEST': return '可扩展性测试'
    case 'BASELINE_TEST': return '基准测试'
    default: return '未指定'
  }
}

// 配置状态标签类型
const getConfigStatusType = (status: string | undefined) => {
  switch (status) {
    case 'DRAFT': return 'info'
    case 'VALIDATING': return 'warning'
    case 'VALID': return 'success'
    case 'INVALID': return 'danger'
    case 'PUBLISHED': return 'primary'
    case 'DEPRECATED': return 'warning'
    case 'ARCHIVED': return 'info'
    default: return 'info'
  }
}

// 测试计划状态标签类型
const getTestPlanStatusType = (status: string | undefined) => {
  switch (status) {
    case 'CREATED': return 'info'
    case 'RUNNING': return 'primary'
    case 'COMPLETED': return 'success'
    case 'FAILED': return 'danger'
    case 'STOPPED': return 'warning'
    default: return 'info'
  }
}

// 查看场景配置详情
const viewScenarioConfig = (config: ScenarioConfig) => {
  router.push(`/scenarios/edit/${config.id}`)
}

// 查看测试计划详情
const viewTestPlan = (plan: TestPlan) => {
  router.push(`/test-plans/edit/${plan.id}`)
}

// 编辑测试场景
const handleEdit = () => {
  router.push(`/test-scenarios/edit/${testScenarioId.value}`)
}

// 返回列表
const handleCancel = () => {
  router.push('/test-scenarios')
}

// 组件挂载时获取数据
onMounted(() => {
  if (route.params.id) {
    testScenarioId.value = Number(route.params.id)
    fetchTestScenarioDetail(testScenarioId.value)
    fetchScenarioConfigs(testScenarioId.value)
    fetchTestPlans(testScenarioId.value)
    fetchProjects()
  }
})
</script>

<style scoped>
.test-scenario-detail {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  font-size: 24px;
  color: #333;
}

.card-header {
  font-weight: bold;
}

.info-card, .description-card, .business-card, .related-card {
  margin-bottom: 20px;
}

.info-item {
  margin-bottom: 15px;
  display: flex;
}

.label {
  font-weight: bold;
  width: 120px;
  flex-shrink: 0;
}

.value {
  flex: 1;
}
</style>