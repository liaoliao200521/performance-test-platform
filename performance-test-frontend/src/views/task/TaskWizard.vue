<template>
  <div class="task-wizard">
    <div class="wizard-header">
      <h2>{{ isEdit ? '编辑压测任务' : '创建压测任务' }}</h2>
      <el-button @click="handleCancel">返回</el-button>
    </div>
    
    <!-- 步骤条 -->
    <el-steps :active="currentStep" finish-status="success" simple>
      <el-step title="基础信息" />
      <el-step title="执行参数" />
      <el-step title="高级配置" />
    </el-steps>
    
    <el-form
      ref="formRef"
      :model="taskForm"
      :rules="formRules"
      label-width="120px"
      v-loading="loading"
    >
      <!-- 步骤1：基础信息 -->
      <div v-show="currentStep === 0" class="step-content">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="任务名称" prop="name">
              <el-input 
                v-model="taskForm.name" 
                placeholder="请输入任务名称（支持中文+英文，限制50字）" 
                maxlength="50"
                show-word-limit
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务编号" prop="taskCode">
              <el-input 
                v-model="taskForm.taskCode" 
                placeholder="请输入任务编号（选填）" 
                :disabled="isEdit"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="任务执行人" prop="executor">
              <el-input 
                v-model="taskForm.executor" 
                placeholder="请输入任务执行人" 
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="关联场景" prop="scenarioConfigId">
              <el-select 
                v-model="taskForm.scenarioConfigId" 
                placeholder="请选择场景配置" 
                style="width: 100%;"
                @change="handleScenarioChange"
              >
                <el-option
                  v-for="item in scenarioConfigs"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
              <el-button link type="primary" @click="handleCreateScenario" style="margin-top: 10px;">
                + 新建场景
              </el-button>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联计划" prop="testPlanId">
              <el-select 
                v-model="taskForm.testPlanId" 
                placeholder="请选择压测计划" 
                style="width: 100%;"
                @change="handleTestPlanChange"
              >
                <el-option
                  v-for="item in testPlans"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
              <el-button link type="primary" @click="handleQuickConfig" style="margin-top: 10px;">
                + 快速配置
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="taskForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入任务描述，如“双11活动前订单接口压测”"
          />
        </el-form-item>
      </div>
      
      <!-- 步骤2：执行参数 -->
      <div v-show="currentStep === 1" class="step-content">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="并发模式" prop="concurrentMode">
              <el-radio-group v-model="taskForm.concurrentMode">
                <el-radio label="VU">虚拟用户数(VU)</el-radio>
                <el-radio label="QPS">QPS模式</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item 
              :label="taskForm.concurrentMode === 'VU' ? '虚拟用户数' : '目标QPS'" 
              prop="concurrentUsers"
            >
              <el-input-number 
                v-model="taskForm.concurrentUsers" 
                :min="1" 
                controls-position="right" 
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="加压策略" prop="rampUpStrategy">
              <el-radio-group v-model="taskForm.rampUpStrategy">
                <el-radio label="fixed">固定值</el-radio>
                <el-radio label="step">阶梯加压</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <div v-if="taskForm.rampUpStrategy === 'fixed'">
              <el-form-item label="加压时间(分钟)" prop="rampUpTime">
                <el-input-number 
                  v-model="taskForm.rampUpTime" 
                  :min="0" 
                  controls-position="right" 
                  style="width: 100%;"
                />
              </el-form-item>
            </div>
            <div v-else>
              <el-form-item label="初始值" prop="initialValue">
                <el-input-number 
                  v-model="taskForm.initialValue" 
                  :min="1" 
                  controls-position="right" 
                  style="width: 100%;"
                />
              </el-form-item>
              <el-form-item label="每间隔(分钟)" prop="stepInterval">
                <el-input-number 
                  v-model="taskForm.stepInterval" 
                  :min="1" 
                  controls-position="right" 
                  style="width: 100%;"
                />
              </el-form-item>
              <el-form-item label="每次增加" prop="stepIncrement">
                <el-input-number 
                  v-model="taskForm.stepIncrement" 
                  :min="1" 
                  controls-position="right" 
                  style="width: 100%;"
                />
              </el-form-item>
              <el-form-item label="上限值" prop="maxValue">
                <el-input-number 
                  v-model="taskForm.maxValue" 
                  :min="taskForm.initialValue" 
                  controls-position="right" 
                  style="width: 100%;"
                />
              </el-form-item>
            </div>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="持续时间(分钟)" prop="testDuration">
              <el-input-number 
                v-model="taskForm.testDuration" 
                :min="1" 
                controls-position="right" 
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="启动时间" prop="startTimeType">
              <el-radio-group v-model="taskForm.startTimeType">
                <el-radio label="immediate">立即执行</el-radio>
                <el-radio label="scheduled">定时执行</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item v-if="taskForm.startTimeType === 'scheduled'" label="执行时间" prop="plannedStartTime">
          <el-date-picker
            v-model="taskForm.plannedStartTime"
            type="datetime"
            placeholder="请选择执行时间"
            style="width: 100%;"
          />
        </el-form-item>
        
        <el-form-item label="计划结束时间" prop="plannedEndTime">
          <el-date-picker
            v-model="taskForm.plannedEndTime"
            type="datetime"
            placeholder="请选择计划结束时间"
            style="width: 100%;"
          />
        </el-form-item>
        
        <el-form-item label="压测源" prop="pressureSources">
          <el-checkbox-group v-model="taskForm.pressureSources">
            <el-checkbox label="华东">华东</el-checkbox>
            <el-checkbox label="华北">华北</el-checkbox>
            <el-checkbox label="华南">华南</el-checkbox>
            <el-checkbox label="海外">海外</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最大带宽(Mbps)" prop="maxBandwidth">
              <el-input-number 
                v-model="taskForm.maxBandwidth" 
                :min="1" 
                controls-position="right" 
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="超时时间(秒)" prop="timeout">
              <el-input-number 
                v-model="taskForm.timeout" 
                :min="1" 
                :max="300" 
                controls-position="right" 
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </div>
      
      <!-- 步骤3：高级配置 -->
      <div v-show="currentStep === 2" class="step-content">
        <el-collapse v-model="activeCollapse">
          <el-collapse-item title="数据配置" name="dataConfig">
            <el-form-item label="参数化文件">
              <el-upload
                class="upload-demo"
                action="/api/upload"
                :on-preview="handleFilePreview"
                :on-remove="handleFileRemove"
                :before-remove="beforeFileRemove"
                :limit="3"
                :on-exceed="handleFileExceed"
              >
                <el-button size="small" type="primary">点击上传</el-button>
                <template #tip>
                  <div class="el-upload__tip">
                    支持CSV/JSON格式文件，文件大小不超过10MB
                  </div>
                </template>
              </el-upload>
            </el-form-item>
            
            <el-form-item label="数据循环方式">
              <el-radio-group v-model="taskForm.dataLoopMode">
                <el-radio label="sequential">顺序</el-radio>
                <el-radio label="random">随机</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-collapse-item>
          
          <el-collapse-item title="监控配置" name="monitorConfig">
            <el-checkbox-group v-model="taskForm.monitorMetrics">
              <el-checkbox label="cpu">CPU使用率</el-checkbox>
              <el-checkbox label="memory">内存使用率</el-checkbox>
              <el-checkbox label="responseTime">接口响应时间</el-checkbox>
              <el-checkbox label="errorRate">错误率</el-checkbox>
              <el-checkbox label="throughput">吞吐量</el-checkbox>
              <el-checkbox label="network">网络流量</el-checkbox>
            </el-checkbox-group>
          </el-collapse-item>
          
          <el-collapse-item title="通知配置" name="notificationConfig">
            <el-form-item label="通知方式">
              <el-checkbox-group v-model="taskForm.notificationMethods">
                <el-checkbox label="email">邮件</el-checkbox>
                <el-checkbox label="dingtalk">钉钉</el-checkbox>
                <el-checkbox label="wechat">企业微信</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item label="接收人">
              <el-input
                v-model="taskForm.notificationReceivers"
                type="textarea"
                :rows="3"
                placeholder="请输入接收人邮箱或手机号，多个用逗号分隔"
              />
            </el-form-item>
          </el-collapse-item>
        </el-collapse>
      </div>
    </el-form>
    
    <!-- 底部操作按钮 -->
    <div class="wizard-footer">
      <el-button 
        v-if="currentStep > 0" 
        @click="prevStep"
      >
        上一步
      </el-button>
      <el-button 
        v-if="currentStep < 2" 
        type="primary" 
        @click="nextStep"
      >
        下一步
      </el-button>
      <el-button 
        v-if="currentStep === 2" 
        @click="saveTask"
        :loading="submitLoading"
      >
        保存
      </el-button>
      <el-button 
        v-if="currentStep === 2" 
        type="primary" 
        @click="saveAndExecute"
        :loading="executeLoading"
      >
        保存并执行
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { LoadTestTask, TaskType, LoadTestEngine, TaskStatus } from '@/types/task'
import * as taskApi from '@/api/task'
import * as requirementApi from '@/api/requirement'
import * as scenarioApi from '@/api/scenario'
import * as testApi from '@/api/test'

const route = useRoute()
const router = useRouter()

// 表单引用
const formRef = ref<FormInstance>()

// 当前步骤
const currentStep = ref(0)
const activeCollapse = ref(['dataConfig', 'monitorConfig', 'notificationConfig'])

// 是否为编辑模式
const isEdit = ref(false)
const taskIdRef = ref<number | null>(null)

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)
const executeLoading = ref(false)

// 表单数据
const taskForm = reactive<LoadTestTask>({
  name: '',
  taskCode: '',
  description: '',
  scenarioConfigId: undefined,
  testPlanId: undefined,
  executor: '系统用户',
  assignee: '',
  plannedStartTime: null,
  plannedEndTime: null,
  actualStartTime: null,
  actualEndTime: null,
  status: TaskStatus.PENDING,
  type: TaskType.PERFORMANCE_TEST,
  priority: 3,
  progressPercentage: 0,
  testEnvironment: '',
  testData: '',
  testConfiguration: '',
  concurrentUsers: 10,
  testDuration: 5,
  rampUpTime: 1,
  targetThroughput: 0,
  maxResponseTime: 0,
  loadTestEngine: LoadTestEngine.JMETER,
  testScripts: '',
  testResult: '',
  executionLogs: '',
  errorMessages: '',
  successRate: 0,
  averageResponseTime: 0,
  maxActualResponseTime: 0,
  throughput: 0,
  errorRate: 0,
  reportPath: '',
  // 新增字段
  concurrentMode: 'VU',
  rampUpStrategy: 'fixed',
  initialValue: 100,
  stepInterval: 5,
  stepIncrement: 50,
  maxValue: 500,
  startTimeType: 'immediate',
  pressureSources: ['华东'],
  maxBandwidth: 100,
  timeout: 30,
  dataLoopMode: 'sequential',
  monitorMetrics: ['cpu', 'memory', 'responseTime'],
  notificationMethods: ['email'],
  notificationReceivers: ''
})

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [
    { required: true, message: '请输入任务名称', trigger: 'blur' },
    { max: 50, message: '任务名称不能超过50个字符', trigger: 'blur' }
  ],
  taskCode: [{ required: false, message: '请输入任务编号', trigger: 'blur' }], // 改为非必填
  // requirementId: [{ required: true, message: '请选择关联需求', trigger: 'change' }], // 根据规范移除关联需求字段
  scenarioConfigId: [{ required: true, message: '请选择场景配置', trigger: 'change' }],
  testPlanId: [{ required: false, message: '请选择压测计划', trigger: 'change' }],
  executor: [{ required: true, message: '请输入任务执行人', trigger: 'blur' }],
  concurrentUsers: [{ required: true, message: '请输入并发数', trigger: 'change' }],
  testDuration: [{ required: true, message: '请输入测试持续时间', trigger: 'change' }],
  plannedStartTime: [{ required: false, message: '请选择执行时间', trigger: 'change', validator: (rule: any, value: any, callback: any) => {
    if (taskForm.startTimeType === 'scheduled' && (!value || value === '')) {
      callback(new Error('请选择执行时间'))
    } else {
      callback()
    }
  } }],
  plannedEndTime: [{ required: true, message: '请输入计划结束时间', trigger: 'change' }]
})

// 场景配置列表
const scenarioConfigs = ref<any[]>([])

// 压测计划列表
const testPlans = ref<any[]>([])

// 获取场景配置列表
const fetchScenarioConfigs = async () => {
  try {
    const response = await scenarioApi.getScenarioConfigs(0, 1000)
    scenarioConfigs.value = response.data.content || []
  } catch (error) {
    ElMessage.error('获取场景配置列表失败')
    scenarioConfigs.value = []
  }
}

// 获取压测计划列表
const fetchTestPlans = async () => {
  try {
    const response = await testApi.getAllTestPlans()
    testPlans.value = Array.isArray(response.data) ? response.data : []
  } catch (error) {
    ElMessage.error('获取压测计划列表失败')
    testPlans.value = []
  }
}

// 获取任务详情（编辑模式）
const fetchTaskDetail = async (id: number) => {
  loading.value = true
  try {
    const response = await taskApi.getTaskById(id)
    Object.assign(taskForm, response.data)
  } catch (error) {
    ElMessage.error('获取任务详情失败')
  } finally {
    loading.value = false
  }
}

// 处理场景配置变化
const handleScenarioChange = (value: number) => {
  console.log('场景配置变化:', value)
}

// 处理压测计划变化
const handleTestPlanChange = (value: number) => {
  console.log('压测计划变化:', value)
}

// 新建场景
const handleCreateScenario = () => {
  ElMessage.info('跳转到新建场景页面')
  // router.push('/scenarios/create')
}

// 快速配置
const handleQuickConfig = () => {
  ElMessage.info('打开快速配置弹窗')
}

// 上一步
const prevStep = () => {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

// 下一步
const nextStep = async () => {
  if (!formRef.value) return
  
  // 根据当前步骤验证相应的字段
  let fieldsToValidate: string[] = []
  
  if (currentStep.value === 0) {
    // 第一步：基础信息
    fieldsToValidate = ['name', 'scenarioConfigId', 'executor']
  } else if (currentStep.value === 1) {
    // 第二步：执行参数
    fieldsToValidate = ['concurrentUsers', 'testDuration', 'plannedEndTime']
    // 只有在定时执行模式下才验证plannedStartTime
    if (taskForm.startTimeType === 'scheduled') {
      fieldsToValidate.push('plannedStartTime')
    }
  }
  
  // 验证当前步骤的表单
  const isValid = fieldsToValidate.length > 0 
    ? await formRef.value.validateField(fieldsToValidate).catch(() => false)
    : await formRef.value.validate().catch(() => false)
    
  if (!isValid) {
    return
  }
  
  if (currentStep.value < 2) {
    currentStep.value++
  }
}

// 保存任务
const saveTask = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        // 转换表单数据为API需要的格式
        const taskData: any = {
          ...taskForm
        }
        
        // 在立即执行模式下，如果plannedStartTime为空，则设置为null
        if (taskData.startTimeType === 'immediate' && !taskData.plannedStartTime) {
          taskData.plannedStartTime = null;
        }
        
        // 将数组字段转换为JSON字符串
        if (Array.isArray(taskData.pressureSources)) {
          taskData.pressureSources = JSON.stringify(taskData.pressureSources);
        }
        if (Array.isArray(taskData.monitorMetrics)) {
          taskData.monitorMetrics = JSON.stringify(taskData.monitorMetrics);
        }
        if (Array.isArray(taskData.notificationMethods)) {
          taskData.notificationMethods = JSON.stringify(taskData.notificationMethods);
        }
        
        // 只有当scenarioConfigId有效时才添加scenarioConfig对象
        if (taskForm.scenarioConfigId) {
          taskData.scenarioConfig = { id: taskForm.scenarioConfigId }
        }
        
        // 如果选择了压测计划，添加到数据中
        if (taskForm.testPlanId) {
          (taskData as any).testPlan = { id: taskForm.testPlanId }
        }
        
        if (isEdit.value && taskIdRef.value) {
          await taskApi.updateTask(taskIdRef.value, taskData)
          ElMessage.success('任务更新成功')
        } else {
          await taskApi.createTask(taskData)
          ElMessage.success('任务创建成功')
        }
        router.push('/tasks')
      } catch (error) {
        ElMessage.error(isEdit.value ? '任务更新失败' : '任务创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 保存并执行
const saveAndExecute = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      executeLoading.value = true
      try {
        // 先保存任务
        const taskData: any = {
          ...taskForm
        }
        
        // 在立即执行模式下，如果plannedStartTime为空，则设置为null
        if (taskData.startTimeType === 'immediate' && !taskData.plannedStartTime) {
          taskData.plannedStartTime = null;
        }
        
        // 将数组字段转换为JSON字符串
        if (Array.isArray(taskData.pressureSources)) {
          taskData.pressureSources = JSON.stringify(taskData.pressureSources);
        }
        if (Array.isArray(taskData.monitorMetrics)) {
          taskData.monitorMetrics = JSON.stringify(taskData.monitorMetrics);
        }
        if (Array.isArray(taskData.notificationMethods)) {
          taskData.notificationMethods = JSON.stringify(taskData.notificationMethods);
        }
        
        // 只有当scenarioConfigId有效时才添加scenarioConfig对象
        if (taskForm.scenarioConfigId) {
          taskData.scenarioConfig = { id: taskForm.scenarioConfigId }
        }
        
        if (taskForm.testPlanId) {
          (taskData as any).testPlan = { id: taskForm.testPlanId }
        }
        
        let taskId: number
        if (isEdit.value && taskIdRef.value) {
          const response = await taskApi.updateTask(taskIdRef.value, taskData)
          taskId = response.data.id!
          ElMessage.success('任务更新成功')
        } else {
          const response = await taskApi.createTask(taskData)
          taskId = response.data.id!
          ElMessage.success('任务创建成功')
        }
        
        // 然后执行任务，使用encodeURIComponent正确处理中文用户名
        await taskApi.startTask(taskId, '当前用户')
        ElMessage.success('任务开始执行')
        router.push('/tasks')
      } catch (error) {
        ElMessage.error('任务执行失败')
      } finally {
        executeLoading.value = false
      }
    }
  })
}

// 文件预览
const handleFilePreview = (file: any) => {
  console.log('文件预览:', file)
}

// 文件移除
const handleFileRemove = (file: any, fileList: any[]) => {
  console.log('文件移除:', file, fileList)
}

// 移除前确认
const beforeFileRemove = (file: any, fileList: any[]) => {
  return ElMessageBox.confirm(`确定移除 ${file.name}？`)
}

// 文件超出限制
const handleFileExceed = (files: any[], fileList: any[]) => {
  ElMessage.warning(`当前限制选择 3 个文件，本次选择了 ${files.length} 个文件，共选择了 ${files.length + fileList.length} 个文件`)
}

// 取消操作
const handleCancel = () => {
  router.push('/tasks')
}

// 组件挂载时初始化数据
onMounted(() => {
  // 获取场景配置列表
  fetchScenarioConfigs()
  
  // 获取压测计划列表
  fetchTestPlans()
  
  // 检查是否为编辑模式
  if (route.params.id) {
    isEdit.value = true
    taskIdRef.value = Number(route.params.id)
    fetchTaskDetail(taskIdRef.value)
  }
})
</script>

<style scoped>
.task-wizard {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.wizard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.wizard-header h2 {
  font-size: 24px;
  color: #333;
}

.step-content {
  margin: 30px 0;
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background-color: #fafafa;
}

.wizard-footer {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}

:deep(.el-collapse-item__header) {
  font-weight: bold;
}
</style>