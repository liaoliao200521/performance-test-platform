<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import ScenarioVariableForm from '@/components/scenario/ScenarioVariableForm.vue'
import { ScenarioVariable, VariableType, DataType, VariableScope, UpdateStrategy } from '@/types/scenario'
import * as scenarioApi from '@/api/scenario'

const props = defineProps<{
  scenarioConfigId: number
}>()

// 数据状态
const variables = ref<ScenarioVariable[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const currentVariable = ref<ScenarioVariable | null>(null)
const variableFormRef = ref<InstanceType<typeof ScenarioVariableForm> | null>(null)

// 计算属性
const dialogTitle = computed(() => {
  return currentVariable.value?.id ? '编辑变量' : '添加变量'
})

// 判断是否为临时ID（负数）
const isTempId = (id: number): boolean => {
  return id < 0
}

// 获取变量列表
const fetchVariables = async () => {
  if (!props.scenarioConfigId || isTempId(props.scenarioConfigId)) {
    variables.value = []
    return
  }
  
  loading.value = true
  try {
    // 修复：传递分页参数并正确处理响应数据
    const response = await scenarioApi.getVariablesByScenarioConfigId(props.scenarioConfigId, false, false, -1, 0)
    // 处理分页响应或数组响应
    if (response.data && typeof response.data === 'object' && 'content' in response.data) {
      // 分页响应格式
      variables.value = (response.data as any).content
    } else if (Array.isArray(response.data)) {
      // 数组响应格式
      variables.value = response.data
    } else {
      variables.value = []
    }
  } catch (error) {
    ElMessage.error('获取变量列表失败')
    variables.value = []
  } finally {
    loading.value = false
  }
}

// 格式化变量类型
const formatVariableType = (type: VariableType) => {
  const typeMap: Record<VariableType, string> = {
    [VariableType.CONSTANT]: '常量',
    [VariableType.PARAMETER]: '参数',
    [VariableType.ENVIRONMENT]: '环境变量',
    [VariableType.RANDOM]: '随机值',
    [VariableType.COUNTER]: '计数器',
    [VariableType.UUID]: 'UUID',
    [VariableType.TIMESTAMP]: '时间戳',
    [VariableType.FILE_DATA]: '文件数据',
    [VariableType.DATABASE_DATA]: '数据库数据',
    [VariableType.CALCULATED]: '计算值',
    [VariableType.EXTRACTED]: '提取值',
    [VariableType.USER_DEFINED]: '用户定义',
    [VariableType.SYSTEM]: '系统变量'
  }
  return typeMap[type] || type
}

// 格式化数据类型
const formatDataType = (dataType: DataType) => {
  const typeMap: Record<DataType, string> = {
    [DataType.STRING]: '字符串',
    [DataType.INTEGER]: '整数',
    [DataType.LONG]: '长整数',
    [DataType.DOUBLE]: '浮点数',
    [DataType.BOOLEAN]: '布尔值',
    [DataType.DATE]: '日期',
    [DataType.DATETIME]: '日期时间',
    [DataType.TIME]: '时间',
    [DataType.JSON]: 'JSON对象',
    [DataType.XML]: 'XML',
    [DataType.BINARY]: '二进制',
    [DataType.EMAIL]: '邮箱',
    [DataType.PHONE]: '电话号码',
    [DataType.URL]: 'URL地址',
    [DataType.IP]: 'IP地址',
    [DataType.UUID]: 'UUID'
  }
  return typeMap[dataType] || dataType
}

// 格式化变量作用域
const formatVariableScope = (scope: VariableScope) => {
  const scopeMap: Record<VariableScope, string> = {
    [VariableScope.GLOBAL]: '全局',
    [VariableScope.SCENARIO]: '场景',
    [VariableScope.THREAD]: '线程',
    [VariableScope.ITERATION]: '迭代',
    [VariableScope.STEP]: '步骤'
  }
  return scopeMap[scope] || scope
}

// 处理创建变量
const handleCreateVariable = () => {
  currentVariable.value = {
    scenarioConfigId: props.scenarioConfigId,
    name: '',
    type: VariableType.CONSTANT,
    dataType: DataType.STRING,
    scope: VariableScope.GLOBAL,
    isRequired: false,
    isEncrypted: false,
    sharingMode: 'UNIQUE',
    updateStrategy: UpdateStrategy.ONCE
  }
  dialogVisible.value = true
}

// 处理编辑变量
const handleEditVariable = (variable: ScenarioVariable) => {
  currentVariable.value = { ...variable }
  dialogVisible.value = true
}

// 处理生成随机值
const handleGenerateValue = async (variable: ScenarioVariable) => {
  if (!variable.id || isTempId(variable.id)) return
  
  try {
    await scenarioApi.generateRandomValue(variable.id)
    ElMessage.success('随机值生成成功')
  } catch (error) {
    ElMessage.error('随机值生成失败')
  }
}

// 处理保存成功
const handleSaveSuccess = () => {
  dialogVisible.value = false
  fetchVariables()
}

// 处理删除变量
const handleDeleteVariable = (variable: ScenarioVariable) => {
  if (!variable.id || isTempId(variable.id)) {
    // 如果是临时变量，直接从列表中移除
    const index = variables.value.findIndex(v => v.id === variable.id)
    if (index !== -1) {
      variables.value.splice(index, 1)
      ElMessage.success('变量删除成功')
    }
    return
  }
  
  ElMessageBox.confirm(`确定要删除变量 "${variable.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await scenarioApi.deleteScenarioVariable(variable.id!)
      ElMessage.success('变量删除成功')
      fetchVariables()
    } catch (error) {
      ElMessage.error('变量删除失败')
    }
  })
}

// 监听场景配置ID变化
watch(() => props.scenarioConfigId, () => {
  fetchVariables()
})

// 组件挂载时获取数据
onMounted(() => {
  fetchVariables()
})

// 暴露方法给父组件
defineExpose({
  fetchVariables
})
</script>