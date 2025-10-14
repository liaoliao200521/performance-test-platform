<template>
  <div class="scenario-step-list">
    <div class="step-list-header">
      <h3>场景步骤列表</h3>
      <el-button type="primary" @click="handleCreateStep">添加步骤</el-button>
    </div>
    
    <el-table :data="steps" style="width: 100%" v-loading="loading" row-key="id">
      <el-table-column prop="stepOrder" label="顺序" width="60" />
      <el-table-column prop="name" label="步骤名称" />
      <el-table-column prop="type" label="类型" width="120">
        <template #default="scope">
          {{ formatStepType(scope.row.type) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="scope">
          <el-tag :type="getStepStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="requestUrl" label="请求URL" />
      <el-table-column prop="httpMethod" label="HTTP方法" width="80" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="handleEditStep(scope.row)">编辑</el-button>
          <el-button size="small" @click="handleMoveUp(scope.row)" :disabled="scope.$index === 0">上移</el-button>
          <el-button size="small" @click="handleMoveDown(scope.row)" :disabled="scope.$index === steps.length - 1">下移</el-button>
          <el-button size="small" type="danger" @click="handleDeleteStep(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 步骤表单对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="60%" destroy-on-close>
      <ScenarioStepForm 
        ref="stepFormRef"
        :step="currentStep"
        :scenario-config-id="scenarioConfigId"
        @save-success="handleSaveSuccess"
        @cancel="dialogVisible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import ScenarioStepForm from '@/components/scenario/ScenarioStepForm.vue'
import { ScenarioStep, StepType, StepStatus } from '@/types/scenario'
import * as scenarioApi from '@/api/scenario'

const props = defineProps<{
  scenarioConfigId: number
}>()

// 数据状态
const steps = ref<ScenarioStep[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const currentStep = ref<ScenarioStep | null>(null)
const stepFormRef = ref<InstanceType<typeof ScenarioStepForm> | null>(null)

// 计算属性
const dialogTitle = computed(() => {
  return currentStep.value?.id ? '编辑步骤' : '添加步骤'
})

// 获取步骤列表
const fetchSteps = async () => {
  if (!props.scenarioConfigId) return
  
  loading.value = true
  try {
    const response = await scenarioApi.getStepsByScenarioConfigId(props.scenarioConfigId)
    steps.value = Array.isArray(response.data) ? response.data : []
    // 按步骤顺序排序
    steps.value.sort((a, b) => (a.stepOrder || 0) - (b.stepOrder || 0))
  } catch (error) {
    ElMessage.error('获取步骤列表失败')
    steps.value = []
  } finally {
    loading.value = false
  }
}

// 格式化步骤类型
const formatStepType = (type: StepType) => {
  const typeMap: Record<StepType, string> = {
    [StepType.HTTP_REQUEST]: 'HTTP请求',
    [StepType.API_CALL]: 'API调用',
    [StepType.DATABASE_QUERY]: '数据库查询',
    [StepType.FILE_UPLOAD]: '文件上传',
    [StepType.FILE_DOWNLOAD]: '文件下载',
    [StepType.SOAP_REQUEST]: 'SOAP请求',
    [StepType.TCP_REQUEST]: 'TCP请求',
    [StepType.UDP_REQUEST]: 'UDP请求',
    [StepType.WEBSOCKET]: 'WebSocket',
    [StepType.SCRIPT_EXECUTION]: '脚本执行',
    [StepType.WAIT]: '等待',
    [StepType.LOOP_START]: '循环开始',
    [StepType.LOOP_END]: '循环结束',
    [StepType.CONDITION]: '条件判断',
    [StepType.TRANSACTION_START]: '事务开始',
    [StepType.TRANSACTION_END]: '事务结束',
    [StepType.ASSERTION]: '断言',
    [StepType.EXTRACTION]: '数据提取',
    [StepType.CUSTOM]: '自定义'
  }
  return typeMap[type] || type
}

// 获取步骤状态类型
const getStepStatusType = (status: StepStatus) => {
  switch (status) {
    case StepStatus.ACTIVE: return 'success'
    case StepStatus.INACTIVE: return 'info'
    case StepStatus.DEBUG: return 'warning'
    case StepStatus.DEPRECATED: return 'danger'
    default: return 'info'
  }
}

// 处理创建步骤
const handleCreateStep = () => {
  currentStep.value = {
    scenarioConfigId: props.scenarioConfigId,
    name: '',
    stepOrder: steps.value.length + 1,
    type: StepType.HTTP_REQUEST,
    status: StepStatus.ACTIVE,
    httpMethod: 'GET',
    timeoutSeconds: 30,
    thinkTimeSeconds: 0,
    retryCount: 0,
    retryIntervalSeconds: 1,
    skipOnFailure: false,
    stopOnFailure: false,
    weight: 1,
    executionPercentage: 100.0,
    enableMonitoring: true,
    scriptLanguage: 'JavaScript'
  }
  dialogVisible.value = true
}

// 处理编辑步骤
const handleEditStep = (step: ScenarioStep) => {
  currentStep.value = { ...step }
  dialogVisible.value = true
}

// 处理保存成功
const handleSaveSuccess = () => {
  dialogVisible.value = false
  fetchSteps()
}

// 处理上移步骤
const handleMoveUp = async (step: ScenarioStep) => {
  if (!step.id) return
  
  try {
    await scenarioApi.moveStepUp(step.id)
    ElMessage.success('步骤上移成功')
    fetchSteps()
  } catch (error) {
    ElMessage.error('步骤上移失败')
  }
}

// 处理下移步骤
const handleMoveDown = async (step: ScenarioStep) => {
  if (!step.id) return
  
  try {
    await scenarioApi.moveStepDown(step.id)
    ElMessage.success('步骤下移成功')
    fetchSteps()
  } catch (error) {
    ElMessage.error('步骤下移失败')
  }
}

// 处理删除步骤
const handleDeleteStep = (step: ScenarioStep) => {
  if (!step.id) return
  
  ElMessageBox.confirm(`确定要删除步骤 "${step.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await scenarioApi.deleteScenarioStep(step.id!)
      ElMessage.success('步骤删除成功')
      fetchSteps()
    } catch (error) {
      ElMessage.error('步骤删除失败')
    }
  })
}

// 监听场景配置ID变化
watch(() => props.scenarioConfigId, () => {
  fetchSteps()
})

// 组件挂载时获取数据
onMounted(() => {
  fetchSteps()
})

// 暴露方法给父组件
defineExpose({
  fetchSteps
})
</script>

<style scoped>
.scenario-step-list {
  padding: 20px;
}

.step-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.step-list-header h3 {
  font-size: 18px;
  color: #333;
}
</style>