<template>
  <div class="scenario-step-form">
    <el-form
      ref="formRef"
      :model="stepForm"
      :rules="formRules"
      label-width="120px"
      v-loading="loading"
    >
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="步骤名称" prop="name">
                <el-input v-model="stepForm.name" placeholder="请输入步骤名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="步骤类型" prop="type">
                <el-select v-model="stepForm.type" placeholder="请选择步骤类型" style="width: 100%;">
                  <el-option v-for="item in stepTypes" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="步骤状态" prop="status">
                <el-select v-model="stepForm.status" placeholder="请选择步骤状态" style="width: 100%;">
                  <el-option v-for="item in stepStatuses" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="执行顺序" prop="stepOrder">
                <el-input-number v-model="stepForm.stepOrder" :min="1" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="步骤描述" prop="description">
            <el-input
              v-model="stepForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入步骤描述"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="HTTP配置" name="http" v-if="showHttpConfig">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="请求URL" prop="requestUrl">
                <el-input v-model="stepForm.requestUrl" placeholder="请输入请求URL" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="HTTP方法" prop="httpMethod">
                <el-select v-model="stepForm.httpMethod" placeholder="请选择HTTP方法" style="width: 100%;">
                  <el-option label="GET" value="GET" />
                  <el-option label="POST" value="POST" />
                  <el-option label="PUT" value="PUT" />
                  <el-option label="DELETE" value="DELETE" />
                  <el-option label="PATCH" value="PATCH" />
                  <el-option label="HEAD" value="HEAD" />
                  <el-option label="OPTIONS" value="OPTIONS" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="请求头" prop="requestHeaders">
            <el-input
              v-model="stepForm.requestHeaders"
              type="textarea"
              :rows="3"
              placeholder="请输入请求头（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="请求体" prop="requestBody">
            <el-input
              v-model="stepForm.requestBody"
              type="textarea"
              :rows="5"
              placeholder="请输入请求体内容"
            />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="内容类型" prop="contentType">
                <el-input v-model="stepForm.contentType" placeholder="请输入内容类型" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="期望状态码" prop="expectedStatusCode">
                <el-input-number v-model="stepForm.expectedStatusCode" :min="100" :max="599" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-tab-pane>
        
        <el-tab-pane label="参数配置" name="parameters" v-if="showHttpConfig">
          <el-form-item label="查询参数" prop="queryParameters">
            <el-input
              v-model="stepForm.queryParameters"
              type="textarea"
              :rows="3"
              placeholder="请输入查询参数（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="路径参数" prop="pathParameters">
            <el-input
              v-model="stepForm.pathParameters"
              type="textarea"
              :rows="3"
              placeholder="请输入路径参数（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="表单参数" prop="formParameters">
            <el-input
              v-model="stepForm.formParameters"
              type="textarea"
              :rows="3"
              placeholder="请输入表单参数（JSON格式）"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="验证配置" name="validation" v-if="showHttpConfig">
          <el-form-item label="响应断言" prop="responseAssertions">
            <el-input
              v-model="stepForm.responseAssertions"
              type="textarea"
              :rows="5"
              placeholder="请输入响应断言（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="响应提取器" prop="responseExtractors">
            <el-input
              v-model="stepForm.responseExtractors"
              type="textarea"
              :rows="5"
              placeholder="请输入响应提取器（JSON格式）"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="时间配置" name="timing">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="超时时间(秒)" prop="timeoutSeconds">
                <el-input-number v-model="stepForm.timeoutSeconds" :min="1" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="思考时间(秒)" prop="thinkTimeSeconds">
                <el-input-number v-model="stepForm.thinkTimeSeconds" :min="0" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="执行前延迟(秒)" prop="delayBeforeSeconds">
                <el-input-number v-model="stepForm.delayBeforeSeconds" :min="0" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="执行后延迟(秒)" prop="delayAfterSeconds">
                <el-input-number v-model="stepForm.delayAfterSeconds" :min="0" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-tab-pane>
        
        <el-tab-pane label="重试配置" name="retry">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="重试次数" prop="retryCount">
                <el-input-number v-model="stepForm.retryCount" :min="0" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="重试间隔(秒)" prop="retryIntervalSeconds">
                <el-input-number v-model="stepForm.retryIntervalSeconds" :min="0" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="重试条件" prop="retryCondition">
            <el-input v-model="stepForm.retryCondition" placeholder="请输入重试条件" />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="执行控制" name="execution">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="失败时跳过" prop="skipOnFailure">
                <el-switch v-model="stepForm.skipOnFailure" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="失败时停止" prop="stopOnFailure">
                <el-switch v-model="stepForm.stopOnFailure" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="权重" prop="weight">
                <el-input-number v-model="stepForm.weight" :min="1" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="执行比例(%)" prop="executionPercentage">
                <el-input-number v-model="stepForm.executionPercentage" :min="0" :max="100" :step="0.1" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="执行条件" prop="executionCondition">
            <el-input v-model="stepForm.executionCondition" placeholder="请输入执行条件（表达式）" />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="数据驱动" name="data">
          <el-form-item label="数据源" prop="dataSource">
            <el-input v-model="stepForm.dataSource" placeholder="请输入数据源" />
          </el-form-item>
          
          <el-form-item label="数据参数" prop="dataParameters">
            <el-input
              v-model="stepForm.dataParameters"
              type="textarea"
              :rows="3"
              placeholder="请输入数据参数（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="参数化配置" prop="parameterization">
            <el-input
              v-model="stepForm.parameterization"
              type="textarea"
              :rows="3"
              placeholder="请输入参数化配置（JSON格式）"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="脚本配置" name="script">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="脚本语言" prop="scriptLanguage">
                <el-select v-model="stepForm.scriptLanguage" placeholder="请选择脚本语言" style="width: 100%;">
                  <el-option label="JavaScript" value="JavaScript" />
                  <el-option label="Python" value="Python" />
                  <el-option label="Groovy" value="Groovy" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="前置脚本" prop="preScript">
            <el-input
              v-model="stepForm.preScript"
              type="textarea"
              :rows="5"
              placeholder="请输入前置脚本"
            />
          </el-form-item>
          
          <el-form-item label="后置脚本" prop="postScript">
            <el-input
              v-model="stepForm.postScript"
              type="textarea"
              :rows="5"
              placeholder="请输入后置脚本"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="监控配置" name="monitoring">
          <el-form-item label="启用监控" prop="enableMonitoring">
            <el-switch v-model="stepForm.enableMonitoring" />
          </el-form-item>
          
          <el-form-item label="自定义指标" prop="customMetrics">
            <el-input
              v-model="stepForm.customMetrics"
              type="textarea"
              :rows="3"
              placeholder="请输入自定义指标（JSON格式）"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="扩展属性" name="extension">
          <el-form-item label="自定义属性" prop="customProperties">
            <el-input
              v-model="stepForm.customProperties"
              type="textarea"
              :rows="3"
              placeholder="请输入自定义属性（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="标签" prop="tags">
            <el-input v-model="stepForm.tags" placeholder="请输入标签（逗号分隔）" />
          </el-form-item>
          
          <el-form-item label="备注" prop="notes">
            <el-input
              v-model="stepForm.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入备注"
            />
          </el-form-item>
        </el-tab-pane>
      </el-tabs>
      
      <el-form-item>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">保存</el-button>
        <el-button @click="handleCancel">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { ScenarioStep, StepType, StepStatus } from '@/types/scenario'
import * as scenarioApi from '@/api/scenario'

const props = defineProps<{
  step?: ScenarioStep | null
  scenarioConfigId: number
}>()

const emit = defineEmits<{
  (e: 'save-success'): void
  (e: 'cancel'): void
}>()

// 表单引用
const formRef = ref<FormInstance>()

// 活动标签页
const activeTab = ref('basic')

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 表单数据
const stepForm = reactive<ScenarioStep>({
  scenarioConfigId: 0,
  name: '',
  stepOrder: 1,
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
})

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入步骤名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择步骤类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择步骤状态', trigger: 'change' }],
  stepOrder: [{ required: true, message: '请输入执行顺序', trigger: 'change' }]
})

// 步骤类型选项
const stepTypes = [
  { value: StepType.HTTP_REQUEST, label: 'HTTP请求' },
  { value: StepType.API_CALL, label: 'API调用' },
  { value: StepType.DATABASE_QUERY, label: '数据库查询' },
  { value: StepType.FILE_UPLOAD, label: '文件上传' },
  { value: StepType.FILE_DOWNLOAD, label: '文件下载' },
  { value: StepType.SOAP_REQUEST, label: 'SOAP请求' },
  { value: StepType.TCP_REQUEST, label: 'TCP请求' },
  { value: StepType.UDP_REQUEST, label: 'UDP请求' },
  { value: StepType.WEBSOCKET, label: 'WebSocket' },
  { value: StepType.SCRIPT_EXECUTION, label: '脚本执行' },
  { value: StepType.WAIT, label: '等待' },
  { value: StepType.LOOP_START, label: '循环开始' },
  { value: StepType.LOOP_END, label: '循环结束' },
  { value: StepType.CONDITION, label: '条件判断' },
  { value: StepType.TRANSACTION_START, label: '事务开始' },
  { value: StepType.TRANSACTION_END, label: '事务结束' },
  { value: StepType.ASSERTION, label: '断言' },
  { value: StepType.EXTRACTION, label: '数据提取' },
  { value: StepType.CUSTOM, label: '自定义' }
]

// 步骤状态选项
const stepStatuses = [
  { value: StepStatus.ACTIVE, label: '激活' },
  { value: StepStatus.INACTIVE, label: '禁用' },
  { value: StepStatus.DEBUG, label: '调试' },
  { value: StepStatus.DEPRECATED, label: '已弃用' }
]

// 计算属性
const showHttpConfig = computed(() => {
  return [
    StepType.HTTP_REQUEST,
    StepType.API_CALL,
    StepType.SOAP_REQUEST
  ].includes(stepForm.type)
})

// 判断是否为临时ID（负数）
const isTempId = (id: number): boolean => {
  return id < 0
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  console.log("stepForm");
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        // 确保场景配置ID被正确设置
        stepForm.scenarioConfigId = props.scenarioConfigId
        
        // 判断场景配置ID是否为临时ID
        if (isTempId(props.scenarioConfigId)) {
          // 如果是临时ID，不立即保存到数据库，而是通过事件传递给父组件处理
          ElMessage.info('场景配置尚未保存，步骤将暂存于内存中')
          emit('save-success')
          return
        }
        
        if (stepForm.id && stepForm.id > 0) {
          // 更新现有步骤
          await scenarioApi.updateScenarioStep(stepForm.id, stepForm)
          ElMessage.success('步骤更新成功')
        } else {
          // 创建新步骤
          await scenarioApi.createScenarioStep(stepForm)
          ElMessage.success('步骤创建成功')
        }
        emit('save-success')
      } catch (error) {
        ElMessage.error(stepForm.id && stepForm.id > 0 ? '步骤更新失败' : '步骤创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 取消操作
const handleCancel = () => {
  emit('cancel')
}

// 监听props变化
watch(() => props.step, (newStep) => {
  if (newStep) {
    Object.assign(stepForm, newStep)
  } else {
    // 重置表单
    Object.assign(stepForm, {
      scenarioConfigId: props.scenarioConfigId,
      name: '',
      stepOrder: 1,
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
    })
  }
})

// 组件挂载时初始化数据
onMounted(() => {
  if (props.step) {
    Object.assign(stepForm, props.step)
  }
  stepForm.scenarioConfigId = props.scenarioConfigId
})
</script>

<style scoped>
.scenario-step-form {
  padding: 20px;
}
</style>