<template>
  <div class="task-detail">
    <div class="detail-header">
      <h2>压测任务详情</h2>
      <div class="header-actions">
        <el-button @click="handleBack">返回</el-button>
      </div>
    </div>
    
    <!-- 任务基本信息 -->
    <el-card class="task-info-card" v-if="task">
      <div class="task-header">
        <div class="task-title">
          <h3>{{ task.name }}</h3>
          <el-tag :type="getStatusType(task.status)">{{ task.status }}</el-tag>
        </div>
        <div class="task-actions">
          <!-- 根据任务状态显示不同的操作按钮 -->
          <el-button 
            v-if="task.status === 'PENDING'" 
            type="primary" 
            @click="handleStart"
            :loading="actionLoading"
          >
            开始执行
          </el-button>
          <el-button 
            v-else-if="task.status === 'RUNNING'" 
            type="warning" 
            @click="handlePause"
            :loading="actionLoading"
          >
            暂停
          </el-button>
          <el-button 
            v-else-if="task.status === 'PAUSED'" 
            type="primary" 
            @click="handleResume"
            :loading="actionLoading"
          >
            恢复
          </el-button>
          <el-button 
            v-else-if="task.status === 'READY'" 
            type="primary" 
            @click="handleStart"
            :loading="actionLoading"
          >
            开始执行
          </el-button>
          <el-button 
            v-if="['RUNNING', 'PAUSED', 'READY'].includes(task.status)" 
            type="danger" 
            @click="handleStop"
            :loading="actionLoading"
          >
            停止
          </el-button>
          <el-button 
            v-if="['COMPLETED', 'FAILED', 'CANCELLED'].includes(task.status)" 
            @click="handleReExecute"
            :loading="actionLoading"
          >
            重新执行
          </el-button>
          <el-button @click="handleEdit">编辑</el-button>
        </div>
      </div>
      
      <el-divider />
      
      <!-- 根据任务状态显示不同视图 -->
      <div class="task-view">
        <!-- 创建/编辑视图 -->
        <div v-if="['PENDING', 'READY'].includes(task.status)">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="任务编号">{{ task.taskCode }}</el-descriptions-item>
            <el-descriptions-item label="任务类型">{{ getTaskTypeLabel(task.type) }}</el-descriptions-item>
            <el-descriptions-item label="优先级">
              <el-rate v-model="task.priority" disabled />
            </el-descriptions-item>
            <el-descriptions-item label="压测引擎">{{ getEngineLabel(task.loadTestEngine || '') }}</el-descriptions-item>
            <el-descriptions-item label="执行人">{{ task.executor }}</el-descriptions-item>
            <el-descriptions-item label="分配人">{{ task.assignee }}</el-descriptions-item>
            <el-descriptions-item label="计划开始时间">{{ formatDateTime(task.plannedStartTime) }}</el-descriptions-item>
            <el-descriptions-item label="计划结束时间">{{ formatDateTime(task.plannedEndTime) }}</el-descriptions-item>
            <el-descriptions-item label="测试环境">{{ task.testEnvironment }}</el-descriptions-item>
            <el-descriptions-item label="并发模式">{{ task.concurrentMode === 'VU' ? '虚拟用户数' : 'QPS模式' }}</el-descriptions-item>
            <el-descriptions-item label="并发数">{{ task.concurrentUsers }}</el-descriptions-item>
            <el-descriptions-item label="测试持续时间">{{ task.testDuration }}分钟</el-descriptions-item>
            <el-descriptions-item label="加压策略">{{ task.rampUpStrategy === 'fixed' ? '固定值' : '阶梯加压' }}</el-descriptions-item>
            <el-descriptions-item v-if="task.rampUpStrategy === 'fixed'" label="加压时间">{{ task.rampUpTime }}分钟</el-descriptions-item>
            <el-descriptions-item v-else label="初始值">{{ task.initialValue }}</el-descriptions-item>
            <el-descriptions-item v-if="task.rampUpStrategy === 'step'" label="每间隔">{{ task.stepInterval }}分钟</el-descriptions-item>
            <el-descriptions-item v-if="task.rampUpStrategy === 'step'" label="每次增加">{{ task.stepIncrement }}</el-descriptions-item>
            <el-descriptions-item v-if="task.rampUpStrategy === 'step'" label="上限值">{{ task.maxValue }}</el-descriptions-item>
            <el-descriptions-item label="启动时间">{{ task.startTimeType === 'immediate' ? '立即执行' : '定时执行' }}</el-descriptions-item>
            <el-descriptions-item label="压测源">{{ Array.isArray(task.pressureSources) ? task.pressureSources.join(', ') : task.pressureSources }}</el-descriptions-item>
            <el-descriptions-item label="最大带宽">{{ task.maxBandwidth }} Mbps</el-descriptions-item>
            <el-descriptions-item label="超时时间">{{ task.timeout }} 秒</el-descriptions-item>
            <el-descriptions-item label="描述" :span="2">{{ task.description }}</el-descriptions-item>
          </el-descriptions>
          
          <el-divider />
          
          <h4>关联信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="场景配置">{{ getScenarioConfigName(task.scenarioConfigId) }}</el-descriptions-item>
            <el-descriptions-item label="压测计划">{{ getTestPlanName(task.testPlanId) }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 运行中监控视图 -->
        <div v-else-if="task.status === 'RUNNING' || task.status === 'PAUSED'">
          <el-row :gutter="20">
            <el-col :span="16">
              <el-card class="monitor-card">
                <template #header>
                  <div class="card-header">
                    <span>实时监控</span>
                  </div>
                </template>
                <div class="monitor-content">
                  <el-row :gutter="20">
                    <el-col :span="8">
                      <div class="metric-item">
                        <div class="metric-label">当前吞吐量</div>
                        <div class="metric-value">{{ task.throughput || 0 }} TPS</div>
                      </div>
                    </el-col>
                    <el-col :span="8">
                      <div class="metric-item">
                        <div class="metric-label">平均响应时间</div>
                        <div class="metric-value">{{ task.averageResponseTime || 0 }} ms</div>
                      </div>
                    </el-col>
                    <el-col :span="8">
                      <div class="metric-item">
                        <div class="metric-label">错误率</div>
                        <div class="metric-value">{{ task.errorRate || 0 }}%</div>
                      </div>
                    </el-col>
                  </el-row>
                  
                  <el-progress 
                    :percentage="task.progressPercentage || 0" 
                    :status="getProgressStatus(task.status)" 
                    style="margin-top: 20px;"
                  />
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="info-card">
                <template #header>
                  <div class="card-header">
                    <span>任务信息</span>
                  </div>
                </template>
                <el-descriptions :column="1" size="small">
                  <el-descriptions-item label="实际开始时间">{{ formatDateTime(task.actualStartTime) }}</el-descriptions-item>
                  <el-descriptions-item label="执行人">{{ task.executor }}</el-descriptions-item>
                  <el-descriptions-item label="压测引擎">{{ getEngineLabel(task.loadTestEngine || '') }}</el-descriptions-item>
                  <el-descriptions-item label="并发模式">{{ task.concurrentMode === 'VU' ? '虚拟用户数' : 'QPS模式' }}</el-descriptions-item>
                  <el-descriptions-item label="并发数">{{ task.concurrentUsers }}</el-descriptions-item>
                  <el-descriptions-item label="压测源">{{ Array.isArray(task.pressureSources) ? task.pressureSources.join(', ') : task.pressureSources }}</el-descriptions-item>
                </el-descriptions>
              </el-card>
            </el-col>
          </el-row>
        </div>
        
        <!-- 历史结果视图 -->
        <div v-else-if="['COMPLETED', 'FAILED', 'CANCELLED'].includes(task.status)">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="执行结果" name="result">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="实际开始时间">{{ formatDateTime(task.actualStartTime) }}</el-descriptions-item>
                <el-descriptions-item label="实际结束时间">{{ formatDateTime(task.actualEndTime) }}</el-descriptions-item>
                <el-descriptions-item label="执行人">{{ task.executor }}</el-descriptions-item>
                <el-descriptions-item label="压测引擎">{{ getEngineLabel(task.loadTestEngine || '') }}</el-descriptions-item>
                <el-descriptions-item label="成功率">{{ task.successRate }}%</el-descriptions-item>
                <el-descriptions-item label="平均响应时间">{{ task.averageResponseTime }} ms</el-descriptions-item>
                <el-descriptions-item label="最大响应时间">{{ task.maxActualResponseTime }} ms</el-descriptions-item>
                <el-descriptions-item label="实际吞吐量">{{ task.throughput }} TPS</el-descriptions-item>
                <el-descriptions-item label="错误率">{{ task.errorRate }}%</el-descriptions-item>
                <el-descriptions-item label="进度">{{ task.progressPercentage }}%</el-descriptions-item>
              </el-descriptions>
            </el-tab-pane>
            <el-tab-pane label="执行历史" name="history">
              <el-table :data="executionHistory" style="width: 100%">
                <el-table-column prop="executionId" label="执行ID" />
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
                <el-table-column prop="status" label="状态">
                  <template #default="scope">
                    <el-tag :type="getExecutionStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="durationSeconds" label="持续时间(秒)" />
                <el-table-column label="操作">
                  <template #default="scope">
                    <el-button size="small" @click="viewExecutionDetail(scope.row)">查看详情</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="测试报告" name="report">
              <div v-if="task.reportPath">
                <p>测试报告路径: {{ task.reportPath }}</p>
                <el-button type="primary">下载报告</el-button>
              </div>
              <div v-else>
                <p>暂无测试报告</p>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { LoadTestTask, TaskExecution } from '@/types/task'
import * as taskApi from '@/api/task'
import * as scenarioApi from '@/api/scenario'
import * as testApi from '@/api/test'
import { formatDateTime } from '@/utils/dateUtils'

const route = useRoute()
const router = useRouter()

const task = ref<LoadTestTask | null>(null)
const executionHistory = ref<TaskExecution[]>([])
const activeTab = ref('result')
const loading = ref(false)
const actionLoading = ref(false)

// 场景配置映射
const scenarioConfigMap = ref<Record<number, string>>({})

// 压测计划映射
const testPlanMap = ref<Record<number, string>>({})

// 获取任务详情
const fetchTaskDetail = async (id: number) => {
  loading.value = true
  try {
    const response = await taskApi.getTaskById(id)
    task.value = response.data
    
    // 获取执行历史
    await fetchExecutionHistory(id)
    
    // 获取关联信息
    await fetchRelatedData()
  } catch (error) {
    ElMessage.error('获取任务详情失败')
  } finally {
    loading.value = false
  }
}

// 获取执行历史
const fetchExecutionHistory = async (taskId: number) => {
  try {
    const response = await taskApi.getTaskExecutionHistory(taskId)
    executionHistory.value = response.data || []
  } catch (error) {
    ElMessage.error('获取执行历史失败')
  }
}

// 获取所有场景配置
const fetchScenarioConfigs = async () => {
  try {
    const response = await scenarioApi.getScenarioConfigs(0, 1000)
    scenarioConfigMap.value = response.data.content.reduce((map: Record<number, string>, config: any) => {
      map[config.id] = config.name
      return map
    }, {})
  } catch (error) {
    ElMessage.error('获取场景配置列表失败')
  }
}

// 获取所有压测计划
const fetchTestPlans = async () => {
  try {
    const response = await testApi.getAllTestPlans()
    testPlanMap.value = Array.isArray(response.data) ? response.data.reduce((map: Record<number, string>, plan: any) => {
      map[plan.id] = plan.name
      return map
    }, {}) : {}
  } catch (error) {
    ElMessage.error('获取压测计划列表失败')
  }
}

// 获取关联数据
const fetchRelatedData = async () => {
  await Promise.all([
    fetchScenarioConfigs(),
    fetchTestPlans()
  ])
}

// 获取场景配置名称
const getScenarioConfigName = (scenarioConfigId: number | undefined) => {
  if (!scenarioConfigId) return '未指定'
  return scenarioConfigMap.value[scenarioConfigId] || `配置${scenarioConfigId}`
}

// 获取压测计划名称
const getTestPlanName = (testPlanId: number | undefined) => {
  if (!testPlanId) return '未指定'
  return testPlanMap.value[testPlanId] || `计划${testPlanId}`
}

// 状态标签类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'PENDING': return 'info'
    case 'READY': return 'warning'
    case 'RUNNING': return 'primary'
    case 'PAUSED': return 'warning'
    case 'COMPLETED': return 'success'
    case 'FAILED': return 'danger'
    case 'CANCELLED': return 'info'
    default: return 'info'
  }
}

// 执行状态标签类型
const getExecutionStatusType = (status: string) => {
  switch (status) {
    case 'COMPLETED': return 'success'
    case 'RUNNING': return 'primary'
    case 'FAILED': return 'danger'
    case 'CANCELLED': return 'info'
    default: return 'info'
  }
}

// 任务类型标签
const getTaskTypeLabel = (type: string) => {
  const typeMap: Record<string, string> = {
    'PERFORMANCE_TEST': '性能测试',
    'LOAD_TEST': '负载测试',
    'STRESS_TEST': '压力测试',
    'STABILITY_TEST': '稳定性测试',
    'CAPACITY_TEST': '容量测试',
    'BASELINE_TEST': '基准测试'
  }
  return typeMap[type] || type
}

// 压测引擎标签
const getEngineLabel = (engine: string) => {
  const engineMap: Record<string, string> = {
    'JMETER': 'JMeter',
    'GATLING': 'Gatling',
    'K6': 'K6'
  }
  return engineMap[engine] || engine
}

// 进度条状态
const getProgressStatus = (status: string) => {
  switch (status) {
    case 'COMPLETED': return 'success'
    case 'FAILED': return 'exception'
    default: return ''
  }
}

// 开始执行任务
const handleStart = () => {
  if (!task.value) return
  
  ElMessageBox.confirm('确定要开始执行该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    actionLoading.value = true
    try {
      await taskApi.startTask(task.value!.id!, '当前用户')
      ElMessage.success('任务开始执行')
      await fetchTaskDetail(task.value!.id!)
    } catch (error) {
      ElMessage.error('任务开始执行失败')
    } finally {
      actionLoading.value = false
    }
  })
}

// 暂停任务
const handlePause = () => {
  if (!task.value) return
  
  ElMessageBox.confirm('确定要暂停该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    actionLoading.value = true
    try {
      await taskApi.pauseTask(task.value!.id!)
      ElMessage.success('任务已暂停')
      await fetchTaskDetail(task.value!.id!)
    } catch (error) {
      ElMessage.error('任务暂停失败')
    } finally {
      actionLoading.value = false
    }
  })
}

// 恢复任务
const handleResume = () => {
  if (!task.value) return
  
  ElMessageBox.confirm('确定要恢复该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    actionLoading.value = true
    try {
      await taskApi.resumeTask(task.value!.id!)
      ElMessage.success('任务已恢复')
      await fetchTaskDetail(task.value!.id!)
    } catch (error) {
      ElMessage.error('任务恢复失败')
    } finally {
      actionLoading.value = false
    }
  })
}

// 停止任务
const handleStop = () => {
  if (!task.value) return
  
  ElMessageBox.prompt('请输入停止原因', '停止任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async ({ value }) => {
    actionLoading.value = true
    try {
      await taskApi.stopTask(task.value!.id!, value)
      ElMessage.success('任务已停止')
      await fetchTaskDetail(task.value!.id!)
    } catch (error) {
      ElMessage.error('任务停止失败')
    } finally {
      actionLoading.value = false
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 重新执行任务
const handleReExecute = () => {
  if (!task.value) return
  
  ElMessageBox.confirm('确定要重新执行该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    actionLoading.value = true
    try {
      await taskApi.reExecuteTask(task.value!.id!, '当前用户')
      ElMessage.success('任务重新执行')
      await fetchTaskDetail(task.value!.id!)
    } catch (error) {
      ElMessage.error('任务重新执行失败')
    } finally {
      actionLoading.value = false
    }
  })
}

// 编辑任务
const handleEdit = () => {
  if (task.value) {
    router.push(`/tasks/edit/${task.value.id}`)
  }
}

// 查看执行详情
const viewExecutionDetail = (execution: TaskExecution) => {
  ElMessage.info('查看执行详情功能暂未实现')
}

// 返回
const handleBack = () => {
  router.push('/tasks')
}

// 组件挂载时获取数据
onMounted(() => {
  const taskId = Number(route.params.id)
  if (taskId) {
    fetchTaskDetail(taskId)
  }
})
</script>

<style scoped>
.task-detail {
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

.task-info-card {
  margin-bottom: 20px;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.task-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.task-title h3 {
  margin: 0;
}

.task-actions {
  display: flex;
  gap: 10px;
}

.monitor-card {
  height: 100%;
}

.monitor-content {
  padding: 20px 0;
}

.metric-item {
  text-align: center;
}

.metric-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.metric-value {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.info-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>