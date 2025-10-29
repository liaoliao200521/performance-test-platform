<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import ScenarioStepForm from '@/components/scenario/ScenarioStepForm.vue'
import { ScenarioStep } from '@/types/scenario'
import * as scenarioApi from '@/api/scenario'

// 定义步骤类型和状态枚举（从scenario.ts中导入）
enum StepType {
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

enum StepStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  DEBUG = 'DEBUG',
  DEPRECATED = 'DEPRECATED'
}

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

// 判断是否为临时ID（负数）
const isTempId = (id: number): boolean => {
  return id < 0
}

// 获取步骤列表
const fetchSteps = async () => {
  if (!props.scenarioConfigId || isTempId(props.scenarioConfigId)) {
    steps.value = []
    return
  }
  
  loading.value = true
  try {
    console.log('Fetching steps for scenario config ID:', props.scenarioConfigId)
    const response = await scenarioApi.getStepsByScenarioConfigId(props.scenarioConfigId)
    console.log('API response:', response)
    
    // 修复：确保正确处理API响应数据
    let stepData: ScenarioStep[] = []
    if (response && response.data) {
      // 检查是否是分页响应
      if (typeof response.data === 'object' && response.data !== null && 'content' in response.data) {
        // 分页响应
        const pageResponse = response.data as any
        if (Array.isArray(pageResponse.content)) {
          stepData = pageResponse.content
        }
      } else if (Array.isArray(response.data)) {
        // 普通数组响应
        stepData = response.data
      } else {
        // 其他情况，可能是单个对象或其他格式
        stepData = []
      }
    }
    
    steps.value = stepData
    // 按步骤顺序排序
    steps.value.sort((a, b) => (a.stepOrder || 0) - (b.stepOrder || 0))
    
    console.log('Steps loaded:', steps.value)
  } catch (error) {
    console.error('获取步骤列表失败:', error)
    ElMessage.error('获取步骤列表失败: ' + (error instanceof Error ? error.message : '未知错误'))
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
    stepOrder: steps.value.length > 0 ? Math.max(...steps.value.map(s => s.stepOrder || 0)) + 1 : 1,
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
  if (!step.id || isTempId(step.id)) return
  
  try {
    await scenarioApi.moveStepUp(step.id)
    ElMessage.success('步骤上移成功')
    fetchSteps()
  } catch (error) {
    ElMessage.error('步骤上移失败: ' + (error instanceof Error ? error.message : '未知错误'))
  }
}

// 处理下移步骤
const handleMoveDown = async (step: ScenarioStep) => {
  if (!step.id || isTempId(step.id)) return
  
  try {
    await scenarioApi.moveStepDown(step.id)
    ElMessage.success('步骤下移成功')
    fetchSteps()
  } catch (error) {
    ElMessage.error('步骤下移失败: ' + (error instanceof Error ? error.message : '未知错误'))
  }
}

// 处理删除步骤
const handleDeleteStep = (step: ScenarioStep) => {
  if (!step.id || isTempId(step.id)) {
    // 如果是临时步骤，直接从列表中移除
    const index = steps.value.findIndex(s => s.id === step.id)
    if (index !== -1) {
      steps.value.splice(index, 1)
      ElMessage.success('步骤删除成功')
    }
    return
  }
  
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
      ElMessage.error('步骤删除失败: ' + (error instanceof Error ? error.message : '未知错误'))
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 监听场景配置ID变化
watch(() => props.scenarioConfigId, (newVal, oldVal) => {
  console.log('Scenario config ID changed:', newVal, oldVal)
  if (newVal && (newVal > 0 || isTempId(newVal))) {
    fetchSteps()
  }
}, { immediate: true })

// 组件挂载时获取数据
// onMounted(() => {
//   fetchSteps()
// })

// 暴露方法给父组件
defineExpose({
  fetchSteps
})
</script>