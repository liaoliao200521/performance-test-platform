<template>
  <div class="scenario-detail">
    <div class="detail-header">
      <h2>场景配置详情</h2>
      <div class="header-actions">
        <!-- 修改了编辑按钮，直接跳转到向导编辑页面 -->
        <el-button @click="handleEditScenario">
          编辑
        </el-button>
        <el-button type="primary" @click="handleCopy">复制</el-button>
        <el-button type="success" @click="handleValidate">验证</el-button>
        <el-button @click="handleBack">返回</el-button>
      </div>
    </div>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="基本信息" name="basic">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>配置信息</span>
            </div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="配置名称">{{ scenarioDetail.name }}</el-descriptions-item>
            <el-descriptions-item label="配置编号">{{ scenarioDetail.configCode }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(scenarioDetail.status)">{{ scenarioDetail.status }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="类型">{{ formatScenarioType(scenarioDetail.type) }}</el-descriptions-item>
            <el-descriptions-item label="优先级">
              <el-rate v-model="scenarioDetail.priority" disabled />
            </el-descriptions-item>
            <el-descriptions-item label="创建人">{{ scenarioDetail.creator }}</el-descriptions-item>
            <el-descriptions-item label="维护人">{{ scenarioDetail.maintainer }}</el-descriptions-item>
            <el-descriptions-item label="归属项目">{{ getProjectName(scenarioDetail.projectId) }}</el-descriptions-item>
            <el-descriptions-item label="测试场景">{{ getScenarioName(scenarioDetail.scenarioId) }}</el-descriptions-item>
            <el-descriptions-item label="目标环境">{{ scenarioDetail.targetEnvironment }}</el-descriptions-item>
            <el-descriptions-item label="基础URL">{{ scenarioDetail.baseUrl }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatDateTime(scenarioDetail.createdAt) }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatDateTime(scenarioDetail.updatedAt) }}</el-descriptions-item>
            <el-descriptions-item label="描述" :span="2">{{ scenarioDetail.description }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
        
        <el-card class="info-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>负载配置</span>
            </div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="并发用户数">{{ scenarioDetail.concurrentUsers }}</el-descriptions-item>
            <el-descriptions-item label="测试持续时间(分钟)">{{ scenarioDetail.durationMinutes }}</el-descriptions-item>
            <el-descriptions-item label="加压时间(分钟)">{{ scenarioDetail.rampUpMinutes }}</el-descriptions-item>
            <el-descriptions-item label="稳定运行时间(分钟)">{{ scenarioDetail.steadyStateMinutes }}</el-descriptions-item>
            <el-descriptions-item label="降压时间(分钟)">{{ scenarioDetail.rampDownMinutes }}</el-descriptions-item>
            <el-descriptions-item label="负载生成器数量">{{ scenarioDetail.loadGeneratorCount }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
        
        <el-card class="info-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>性能指标</span>
            </div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="目标吞吐量(TPS)">{{ scenarioDetail.targetThroughput || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="最大响应时间(毫秒)">{{ scenarioDetail.maxResponseTime || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="目标成功率(%)">{{ scenarioDetail.targetSuccessRate || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="最大错误率(%)">{{ scenarioDetail.maxErrorRate || '未设置' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="场景步骤" name="steps">
        <ScenarioStepList 
          ref="stepListRef"
          :scenario-config-id="scenarioId"
        />
      </el-tab-pane>
      
      <el-tab-pane label="场景变量" name="variables">
        <ScenarioVariableList 
          ref="variableListRef"
          :scenario-config-id="scenarioId"
        />
      </el-tab-pane>
      
      <el-tab-pane label="关联信息" name="related">
        <el-card class="related-card">
          <template #header>
            <div class="card-header">
              <span>关联的测试计划</span>
            </div>
          </template>
          <el-table :data="testPlans" style="width: 100%" v-loading="testPlansLoading">
            <el-table-column prop="name" label="计划名称" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="getPlanStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="creator" label="创建人" />
            <el-table-column prop="createdAt" label="创建时间">
              <template #default="scope">
                {{ formatDateTime(scope.row.createdAt) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button size="small" @click="viewTestPlan(scope.row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
        
        <el-card class="related-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>关联的压测任务</span>
            </div>
          </template>
          <el-table :data="loadTestTasks" style="width: 100%" v-loading="loadTestTasksLoading">
            <el-table-column prop="name" label="任务名称" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="getTaskStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间">
              <template #default="scope">
                {{ formatDateTime(scope.row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="endTime" label="结束时间">
              <template #default="scope">
                {{ formatDateTime(scope.row.endTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button size="small" @click="viewLoadTestTask(scope.row)">查看</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import ScenarioStepList from './ScenarioStepList.vue'
import ScenarioVariableList from './ScenarioVariableList.vue'
import { ScenarioConfig, ScenarioType, ConfigStatus } from '@/types/scenario'
import * as scenarioApi from '@/api/scenario'
import * as projectApi from '@/api/project'
import { formatDateTime } from '@/utils/dateUtils'

const route = useRoute()
const router = useRouter()

// 活动标签页
const activeTab = ref('basic')

// 场景配置ID
const scenarioId = ref<number>(0)

// 场景配置详情
const scenarioDetail = ref<ScenarioConfig>({
  name: '',
  creator: '',
  targetEnvironment: '',
  concurrentUsers: 0,
  durationMinutes: 0,
  priority: 3,
  status: ConfigStatus.DRAFT,
  type: ScenarioType.LOAD_TEST
})

// 关联的测试计划
const testPlans = ref<any[]>([])
const testPlansLoading = ref(false)

// 关联的压测任务
const loadTestTasks = ref<any[]>([])
const loadTestTasksLoading = ref(false)

// 测试场景映射
const scenarioMap = ref<Record<number, string>>({})

// 项目映射
const projectMap = ref<Record<number, string>>({})

// 组件引用
const stepListRef = ref<InstanceType<typeof ScenarioStepList> | null>(null)
const variableListRef = ref<InstanceType<typeof ScenarioVariableList> | null>(null)

// 获取场景配置详情
const fetchScenarioDetail = async (id: number) => {
  try {
    const response = await scenarioApi.getScenarioConfigById(id)
    scenarioDetail.value = response.data
  } catch (error) {
    ElMessage.error('获取场景配置详情失败')
  }
}

// 获取关联的测试计划
const fetchTestPlans = async (scenarioConfigId: number) => {
  testPlansLoading.value = true
  try {
    // 使用scenarioConfigId参数来获取关联的测试计划
    const response = await scenarioApi.getTestPlansByScenarioConfigId(scenarioConfigId)
    testPlans.value = response.data
  } catch (error) {
    ElMessage.error('获取测试计划列表失败')
  } finally {
    testPlansLoading.value = false
  }
}

// 获取关联的压测任务
const fetchLoadTestTasks = async (scenarioConfigId: number) => {
  loadTestTasksLoading.value = true
  try {
    // 使用scenarioConfigId参数来获取关联的压测任务
    const response = await scenarioApi.getLoadTestTasksByScenarioConfigId(scenarioConfigId)
    loadTestTasks.value = response.data
  } catch (error) {
    ElMessage.error('获取压测任务列表失败')
  } finally {
    loadTestTasksLoading.value = false
  }
}

// 状态标签类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'VALID': return 'success'
    case 'PUBLISHED': return 'primary'
    case 'DRAFT': return 'info'
    case 'INVALID': return 'danger'
    case 'DEPRECATED': return 'warning'
    default: return 'info'
  }
}

// 格式化场景类型
const formatScenarioType = (type: ScenarioType) => {
  const typeMap: Record<ScenarioType, string> = {
    [ScenarioType.LOAD_TEST]: '负载测试',
    [ScenarioType.STRESS_TEST]: '压力测试',
    [ScenarioType.SPIKE_TEST]: '峰值测试',
    [ScenarioType.VOLUME_TEST]: '容量测试',
    [ScenarioType.ENDURANCE_TEST]: '持久性测试',
    [ScenarioType.SCALABILITY_TEST]: '可扩展性测试',
    [ScenarioType.BASELINE_TEST]: '基准测试'
  }
  return typeMap[type] || type
}

// 测试计划状态标签类型
const getPlanStatusType = (status: string) => {
  switch (status) {
    case 'DRAFT': return 'info'
    case 'APPROVED': return 'primary'
    case 'EXECUTING': return 'warning'
    case 'COMPLETED': return 'success'
    case 'CANCELLED': return 'danger'
    default: return 'info'
  }
}

// 压测任务状态标签类型
const getTaskStatusType = (status: string) => {
  switch (status) {
    case 'PENDING': return 'info'
    case 'RUNNING': return 'warning'
    case 'COMPLETED': return 'success'
    case 'FAILED': return 'danger'
    case 'CANCELLED': return 'danger'
    default: return 'info'
  }
}

// 获取测试场景名称
const getScenarioName = (scenarioId: number | undefined) => {
  if (!scenarioId) return '未指定'
  return scenarioMap.value[scenarioId] || `场景${scenarioId}`
}

// 获取项目名称
const getProjectName = (projectId: number | undefined) => {
  if (!projectId) return '未指定'
  return projectMap.value[projectId] || `项目${projectId}`
}

// 获取所有测试场景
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

// 处理编辑场景配置按钮点击
const handleEditScenario = () => {
  router.push(`/scenarios/wizard/${scenarioId.value}`)
}

// 处理复制
const handleCopy = () => {
  ElMessageBox.prompt('请输入新配置名称', '复制配置', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /^.{1,100}$/,
    inputErrorMessage: '配置名称长度应在1-100个字符之间'
  }).then(async ({ value }) => {
    try {
      await scenarioApi.copyConfig(scenarioId.value, value, '当前用户')
      ElMessage.success('配置复制成功')
      router.push('/scenarios')
    } catch (error) {
      ElMessage.error('配置复制失败')
    }
  })
}

// 处理验证
const handleValidate = async () => {
  try {
    await scenarioApi.validateConfig(scenarioId.value)
    ElMessage.success('配置验证成功')
    fetchScenarioDetail(scenarioId.value)
  } catch (error) {
    ElMessage.error('配置验证失败')
  }
}

// 处理返回
const handleBack = () => {
  router.push('/scenarios')
}

// 查看测试计划
const viewTestPlan = (plan: any) => {
  // 实现查看测试计划逻辑
  console.log('查看测试计划:', plan)
  ElMessage.info(`查看测试计划: ${plan.name}`)
}

// 查看压测任务
const viewLoadTestTask = (task: any) => {
  // 实现查看压测任务逻辑
  console.log('查看压测任务:', task)
  ElMessage.info(`查看压测任务: ${task.name}`)
}

// 组件挂载时获取数据
onMounted(() => {
  const id = Number(route.params.id)
  if (id) {
    scenarioId.value = id
    fetchScenarioDetail(id)
    fetchTestPlans(id)
    fetchLoadTestTasks(id)
    // 获取测试场景和项目数据
    fetchTestScenarios()
    fetchProjects()
  }
})
</script>

<style scoped>
.scenario-detail {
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

.info-card, .related-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>