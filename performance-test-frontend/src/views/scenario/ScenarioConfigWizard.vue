<template>
  <div class="scenario-config-wizard">
    <!-- 顶部场景信息 -->
    <div class="wizard-header">
      <div class="header-info">
        <h2>{{ isEdit ? '编辑场景配置' : '创建场景配置' }}</h2>
        <div class="scenario-basic-info" v-if="scenarioForm.name">
          <el-tag type="primary">{{ scenarioForm.type }}</el-tag>
          <span class="info-item">
            <i class="el-icon-user"></i>
            {{ scenarioForm.creator }}
          </span>
          <span class="info-item">
            <i class="el-icon-date"></i>
            {{ scenarioForm.targetEnvironment }}
          </span>
        </div>
      </div>
      <div class="header-actions">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="submitLoading">保存</el-button>
      </div>
    </div>

    <div class="wizard-content">
      <!-- 左侧步骤导航 -->
      <div class="wizard-nav">
        <el-steps direction="vertical" :active="currentStep" finish-status="success">
          <el-step 
            v-for="(step, index) in steps" 
            :key="index"
            :title="step.title"
            :description="step.description"
            @click="goToStep(index)"
            :class="{ 'step-active': currentStep === index }"
          />
        </el-steps>
      </div>

      <!-- 右侧配置详情 -->
      <div class="wizard-main">
        <el-form
          ref="formRef"
          :model="scenarioForm"
          :rules="formRules"
          label-width="120px"
          v-loading="loading"
        >
          <!-- 步骤1：基本信息 -->
          <div v-show="currentStep === 0" class="step-content">
            <h3>基本信息</h3>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="配置名称" prop="name">
                  <el-input v-model="scenarioForm.name" placeholder="请输入配置名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="所属项目" prop="projectId">
                  <el-select v-model="scenarioForm.projectId" placeholder="请选择项目" style="width: 100%;">
                    <el-option
                      v-for="item in projects"
                      :key="item.id"
                      :label="item.name"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="关联测试场景" prop="scenarioId">
                  <el-select v-model="scenarioForm.scenarioId" placeholder="请选择测试场景" style="width: 100%;">
                    <el-option
                      v-for="item in testScenarios"
                      :key="item.id"
                      :label="item.name"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="场景类型" prop="type">
                  <el-select v-model="scenarioForm.type" placeholder="请选择场景类型" style="width: 100%;">
                    <el-option label="负载测试" value="LOAD_TEST" />
                    <el-option label="压力测试" value="STRESS_TEST" />
                    <el-option label="峰值测试" value="SPIKE_TEST" />
                    <el-option label="容量测试" value="VOLUME_TEST" />
                    <el-option label="持久性测试" value="ENDURANCE_TEST" />
                    <el-option label="可扩展性测试" value="SCALABILITY_TEST" />
                    <el-option label="基准测试" value="BASELINE_TEST" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="优先级" prop="priority">
                  <el-rate v-model="scenarioForm.priority" :max="5" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="创建人" prop="creator">
                  <el-input v-model="scenarioForm.creator" placeholder="请输入创建人" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="维护人" prop="maintainer">
                  <el-input v-model="scenarioForm.maintainer" placeholder="请输入维护人" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="目标环境" prop="targetEnvironment">
                  <el-select v-model="scenarioForm.targetEnvironment" placeholder="请选择目标环境" style="width: 100%;">
                    <el-option label="开发环境" value="DEV" />
                    <el-option label="测试环境" value="TEST" />
                    <el-option label="预发布环境" value="STAGING" />
                    <el-option label="生产环境" value="PROD" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            
            <!-- 脚本类型选择 -->
            <el-form-item label="脚本类型" prop="testScriptType">
              <el-radio-group v-model="scenarioForm.testScriptType">
                <el-radio label="CONFIG">配置步骤</el-radio>
                <el-radio label="UPLOAD">上传脚本</el-radio>
                <el-radio label="NONE">暂不选择</el-radio>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item label="基础URL" prop="baseUrl">
              <el-input v-model="scenarioForm.baseUrl" placeholder="请输入基础URL" />
            </el-form-item>
            
            <el-form-item label="描述" prop="description">
              <el-input
                v-model="scenarioForm.description"
                type="textarea"
                :rows="3"
                placeholder="请输入配置描述"
              />
            </el-form-item>
          </div>

          <!-- 步骤2：压力参数 -->
          <div v-show="currentStep === 1" class="step-content">
            <h3>压力参数</h3>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="并发用户数" prop="concurrentUsers">
                  <el-input-number v-model="scenarioForm.concurrentUsers" :min="1" controls-position="right" style="width: 100%;" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="总压测时长" prop="durationMinutes">
                  <el-input-number v-model="scenarioForm.durationMinutes" :min="1" controls-position="right" style="width: 100%;" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="压力递增时长" prop="rampUpMinutes">
                  <el-input-number v-model="scenarioForm.rampUpMinutes" :min="0" controls-position="right" style="width: 100%;" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="稳定压测时长" prop="steadyStateMinutes">
                  <el-input-number v-model="scenarioForm.steadyStateMinutes" :min="0" controls-position="right" style="width: 100%;" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="压力递减时长" prop="rampDownMinutes">
                  <el-input-number v-model="scenarioForm.rampDownMinutes" :min="0" controls-position="right" style="width: 100%;" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="压测节点数量" prop="loadGeneratorCount">
                  <el-input-number v-model="scenarioForm.loadGeneratorCount" :min="1" controls-position="right" style="width: 100%;" />
                </el-form-item>
              </el-col>
            </el-row>
          </div>

          <!-- 步骤3：场景步骤（仅当testScriptType为CONFIG时显示） -->
          <div v-show="currentStep === 2 && scenarioForm.testScriptType === 'CONFIG'" class="step-content">
            <h3>场景步骤</h3>
            <div v-if="isEdit">
              <ScenarioStepList 
                ref="stepListRef"
                :scenario-config-id="scenarioId || 0"
              />
            </div>
            <div v-else>
              <el-alert title="提示" type="info" description="保存场景配置后，可以添加和管理场景步骤" show-icon />
              <div v-if="scenarioForm.steps && scenarioForm.steps.length > 0">
                <h4>已添加的步骤</h4>
                <el-table :data="scenarioForm.steps" style="width: 100%">
                  <el-table-column prop="stepOrder" label="顺序" width="60" />
                  <el-table-column prop="name" label="步骤名称" />
                  <el-table-column prop="type" label="类型" />
                  <el-table-column label="操作" width="150">
                    <template #default="scope">
                      <el-button size="small" @click="editTempStep(scope.$index)">编辑</el-button>
                      <el-button size="small" type="danger" @click="removeTempStep(scope.$index)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
              <el-button type="primary" @click="addTempStep" style="margin-top: 15px;">添加步骤</el-button>
              
              <!-- 步骤表单对话框 -->
              <el-dialog v-model="stepDialogVisible" title="添加/编辑步骤" width="60%" destroy-on-close>
                <ScenarioStepForm 
                  ref="tempStepFormRef"
                  :step="currentTempStep"
                  :scenario-config-id="scenarioId || 0"
                  @save-success="handleTempStepSaveEvent"
                  @cancel="stepDialogVisible = false"
                />
              </el-dialog>
            </div>
          </div>

          <!-- 步骤3：上传脚本（仅当testScriptType为UPLOAD时显示） -->
          <div v-show="currentStep === 2 && scenarioForm.testScriptType === 'UPLOAD'" class="step-content">
            <h3>上传脚本</h3>
            <el-alert title="提示" type="info" description="请选择并上传压测脚本文件" show-icon />
            <el-form-item label="选择脚本">
              <el-upload
                class="upload-demo"
                drag
                action="/api/scripts/upload"
                :auto-upload="false"
                :on-change="handleFileChange"
                :file-list="fileList"
              >
                <i class="el-icon-upload"></i>
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                <div class="el-upload__tip" slot="tip">
                  只能上传.jmx, .scala, .js, .py文件，且不超过10MB
                </div>
              </el-upload>
            </el-form-item>
            
            <el-form-item label="脚本名称">
              <el-input v-model="scriptName" placeholder="请输入脚本名称" />
            </el-form-item>
            
            <el-form-item label="脚本描述">
              <el-input
                v-model="scriptDescription"
                type="textarea"
                :rows="3"
                placeholder="请输入脚本描述"
              />
            </el-form-item>
          </div>

          <!-- 步骤4：场景变量（仅当testScriptType为CONFIG时显示） -->
          <div v-show="currentStep === 3 && scenarioForm.testScriptType === 'CONFIG'" class="step-content">
            <h3>场景变量</h3>
            <div v-if="isEdit">
              <ScenarioVariableList 
                ref="variableListRef"
                :scenario-config-id="scenarioId || 0"
              />
            </div>
            <div v-else>
              <el-alert title="提示" type="info" description="保存场景配置后，可以添加和管理场景变量" show-icon />
              <div v-if="scenarioForm.variables && scenarioForm.variables.length > 0">
                <h4>已添加的变量</h4>
                <el-table :data="scenarioForm.variables" style="width: 100%">
                  <el-table-column prop="name" label="变量名称" />
                  <el-table-column prop="type" label="类型" />
                  <el-table-column prop="scope" label="作用域" />
                  <el-table-column label="操作" width="150">
                    <template #default="scope">
                      <el-button size="small" @click="editTempVariable(scope.$index)">编辑</el-button>
                      <el-button size="small" type="danger" @click="removeTempVariable(scope.$index)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
              <el-button type="primary" @click="addTempVariable" style="margin-top: 15px;">添加变量</el-button>
              
              <!-- 变量表单对话框 -->
              <el-dialog v-model="variableDialogVisible" title="添加/编辑变量" width="60%" destroy-on-close>
                <ScenarioVariableForm 
                  ref="tempVariableFormRef"
                  :variable="currentTempVariable"
                  :scenario-config-id="scenarioId || 0"
                  @save-success="handleTempVariableSaveEvent"
                  @cancel="variableDialogVisible = false"
                />
              </el-dialog>
            </div>
          </div>
        </el-form>

        <!-- 底部导航按钮 -->
        <div class="wizard-footer">
          <el-button 
            v-if="currentStep > 0" 
            @click="prevStep"
          >
            上一步
          </el-button>
          <el-button 
            v-if="currentStep < steps.length - 1" 
            type="primary" 
            @click="nextStep"
          >
            下一步
          </el-button>
          <el-button 
            v-if="currentStep === steps.length - 1" 
            type="primary" 
            @click="handleSave"
            :loading="submitLoading"
          >
            保存配置
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { ScenarioConfig, ScenarioType, ConfigStatus, TestScenario } from '@/types/scenario'
import ScenarioStepList from './ScenarioStepList.vue'
import ScenarioVariableList from './ScenarioVariableList.vue'
import ScenarioStepForm from '@/components/scenario/ScenarioStepForm.vue'
import ScenarioVariableForm from '@/components/scenario/ScenarioVariableForm.vue'
import * as scenarioApi from '@/api/scenario'
import * as projectApi from '@/api/project'

const route = useRoute()
const router = useRouter()

// 表单引用
const formRef = ref<FormInstance>()
const stepListRef = ref<InstanceType<typeof ScenarioStepList> | null>(null)
const variableListRef = ref<InstanceType<typeof ScenarioVariableList> | null>(null)

// 当前步骤
const currentStep = ref(0)

// 步骤定义 - 根据选择的脚本类型动态调整步骤
const steps = computed(() => {
  const baseSteps = [
    { title: '基本信息', description: '配置场景的基本信息' },
    { title: '压力参数', description: '设置压测的压力参数' }
  ];
  
  // 根据testScriptType决定显示哪个步骤
  if (scenarioForm.testScriptType === 'CONFIG') {
    baseSteps.push(
      { title: '场景步骤', description: '定义场景执行步骤' },
      { title: '场景变量', description: '配置场景变量参数' }
    );
  } else if (scenarioForm.testScriptType === 'UPLOAD') {
    baseSteps.push(
      { title: '上传脚本', description: '上传压测脚本文件' }
    );
  }
  
  return baseSteps;
})

// 是否为编辑模式
const isEdit = ref(false)
const scenarioId = ref<number | null>(null)

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 表单数据
const scenarioForm = reactive<ScenarioConfig>({
  name: '',
  creator: '',
  targetEnvironment: '',
  concurrentUsers: 1,
  durationMinutes: 5,
  priority: 3,
  status: ConfigStatus.DRAFT,
  type: ScenarioType.LOAD_TEST,
  rampUpMinutes: 1,
  steps: [],
  variables: [],
  testScriptType: 'NONE' // 默认不选择任何脚本类型
})

// 添加临时ID映射表，用于关联临时步骤和变量与场景配置
const tempIdMap = ref<Map<number, number>>(new Map()) // Map<临时ID, 实际ID>

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  scenarioId: [{ required: true, message: '请选择测试场景', trigger: 'change' }],
  type: [{ required: true, message: '请选择场景类型', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  creator: [{ required: true, message: '请输入创建人', trigger: 'blur' }],
  targetEnvironment: [{ required: true, message: '请选择目标环境', trigger: 'change' }],
  concurrentUsers: [{ required: true, message: '请输入并发用户数', trigger: 'change' }],
  durationMinutes: [{ required: true, message: '请输入测试持续时间', trigger: 'change' }]
})

// 项目列表
const projects = ref<any[]>([])

// 测试场景列表
const testScenarios = ref<TestScenario[]>([])

// 临时步骤和变量相关状态
const stepDialogVisible = ref(false)
const variableDialogVisible = ref(false)
const currentTempStep = ref<any>(null)
const currentTempVariable = ref<any>(null)
const tempStepFormRef = ref<any>(null)
const tempVariableFormRef = ref<any>(null)

// 添加上传脚本相关的状态
const fileList = ref<any[]>([])
const scriptName = ref('')
const scriptDescription = ref('')

// 跳转到指定步骤
const goToStep = (index: number) => {
  if (!formRef.value) return
  
  // 验证当前步骤的表单
  if (index > currentStep.value) {
    formRef.value.validate(async (valid) => {
      if (valid) {
        currentStep.value = index
      }
    })
  } else {
    currentStep.value = index
  }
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
  
  // 验证当前步骤的表单
  const isValid = await formRef.value.validate().catch(() => false)
  if (!isValid) {
    return
  }
  
  if (currentStep.value < steps.value.length - 1) {
    currentStep.value++
  }
}

// 获取项目列表
const fetchProjects = async () => {
  try {
    const response = await projectApi.getAllProjects()
    projects.value = response.data || []
  } catch (error) {
    ElMessage.error('获取项目列表失败')
  }
}

// 获取测试场景列表
const fetchTestScenarios = async () => {
  try {
    const response = await scenarioApi.getAllTestScenarios()
    testScenarios.value = response.data || []
  } catch (error) {
    ElMessage.error('获取测试场景列表失败')
  }
}

// 获取场景配置详情（编辑模式）
const fetchScenarioDetail = async (id: number) => {
  loading.value = true
  try {
    const response = await scenarioApi.getScenarioConfigById(id)
    Object.assign(scenarioForm, response.data)
  } catch (error) {
    ElMessage.error('获取场景配置详情失败')
  } finally {
    loading.value = false
  }
}

// 生成临时ID（负数以区分数据库ID）
const generateTempId = (): number => {
  return -(Date.now() + Math.floor(Math.random() * 10000))
}

// 添加临时步骤
const addTempStep = () => {
  const tempId = generateTempId()
  
  currentTempStep.value = {
    id: tempId, // 添加临时ID
    scenarioConfigId: scenarioId.value || generateTempId(), // 使用临时ID或生成新的临时ID
    name: '',
    stepOrder: scenarioForm.steps?.length ? scenarioForm.steps.length + 1 : 1,
    type: 'HTTP_REQUEST',
    status: 'ACTIVE',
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
  stepDialogVisible.value = true
}

// 编辑临时步骤
const editTempStep = (index: number) => {
  currentTempStep.value = { ...scenarioForm.steps![index] }
  currentTempStep.value.tempIndex = index // 保存索引用于更新
  stepDialogVisible.value = true
}

// 保存临时步骤
const handleTempStepSave = (step: any) => {
  console.log("buzhou999999");
  if (!scenarioForm.steps) {
    scenarioForm.steps = []
  }
  
  // 确保步骤有ID
  if (!step.id) {
    step.id = generateTempId()
  }
  
  if (step.tempIndex !== undefined) {
    // 更新现有步骤
    scenarioForm.steps[step.tempIndex] = step
  } else {
    // 添加新步骤
    scenarioForm.steps.push(step)
  }
  
  stepDialogVisible.value = false
}

// 保存临时步骤（无参数版本，用于事件处理）
const handleTempStepSaveEvent = () => {
  console.log("buzhou999999");
  handleTempStepSave(currentTempStep.value)
}

// 删除临时步骤
const removeTempStep = (index: number) => {
  if (scenarioForm.steps) {
    scenarioForm.steps.splice(index, 1)
    // 重新排序
    scenarioForm.steps.forEach((step, i) => {
      step.stepOrder = i + 1
    })
  }
}

// 添加临时变量
const addTempVariable = () => {
  const tempId = generateTempId()
  
  currentTempVariable.value = {
    id: tempId, // 添加临时ID
    scenarioConfigId: scenarioId.value || generateTempId(), // 使用临时ID或生成新的临时ID
    name: '',
    type: 'CONSTANT',
    dataType: 'STRING',
    scope: 'GLOBAL',
    isRequired: false,
    isEncrypted: false,
    sharingMode: 'UNIQUE',
    updateStrategy: 'ONCE',
    defaultValue: '',
    description: ''
  }
  variableDialogVisible.value = true
}

// 编辑临时变量
const editTempVariable = (index: number) => {
  currentTempVariable.value = { ...scenarioForm.variables![index] }
  currentTempVariable.value.tempIndex = index // 保存索引用于更新
  variableDialogVisible.value = true
}

// 保存临时变量
const handleTempVariableSave = (variable: any) => {
  if (!scenarioForm.variables) {
    scenarioForm.variables = []
  }
  
  // 确保变量有ID
  if (!variable.id) {
    variable.id = generateTempId()
  }
  
  if (variable.tempIndex !== undefined) {
    // 更新现有变量
    scenarioForm.variables[variable.tempIndex] = variable
  } else {
    // 添加新变量
    scenarioForm.variables.push(variable)
  }
  
  variableDialogVisible.value = false
}

// 保存临时变量（无参数版本，用于事件处理）
const handleTempVariableSaveEvent = () => {
  handleTempVariableSave(currentTempVariable.value)
}

// 删除临时变量
const removeTempVariable = (index: number) => {
  if (scenarioForm.variables) {
    scenarioForm.variables.splice(index, 1)
  }
}

// 保存配置
const handleSave = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        console.log("保存场景配置开始");       // 创建场景配置时的处理
        if (!isEdit.value || !scenarioId.value) {
          // 保存场景配置
          const response = await scenarioApi.createScenarioConfig(scenarioForm)
          
          // 更新场景配置ID，以便后续步骤可以使用
          if (response.data && response.data.id) {
            const newScenarioId = response.data.id
            scenarioId.value = newScenarioId
            isEdit.value = true
            
            // 如果是配置步骤类型，处理步骤和变量
            if (scenarioForm.testScriptType === 'CONFIG' && scenarioForm.steps && scenarioForm.steps.length > 0) {
              scenarioForm.steps.forEach(step => {
                step.scenarioConfigId = newScenarioId
              })
              
              // 保存临时步骤到数据库
              for (const step of scenarioForm.steps) {
                try {
                  const stepResponse = await scenarioApi.createScenarioStep(step)
                  // 记录临时ID到实际ID的映射
                  if (step.id && stepResponse.data && stepResponse.data.id) {
                    tempIdMap.value.set(step.id, stepResponse.data.id)
                  }
                } catch (error) {
                  console.error('保存步骤失败:', error)
                }
              }
            }
            
            // 如果是配置步骤类型，处理变量
            if (scenarioForm.testScriptType === 'CONFIG' && scenarioForm.variables && scenarioForm.variables.length > 0) {
              scenarioForm.variables.forEach(variable => {
                variable.scenarioConfigId = newScenarioId
              })
              
              // 保存临时变量到数据库
              for (const variable of scenarioForm.variables) {
                try {
                  const variableResponse = await scenarioApi.createScenarioVariable(variable)
                  // 记录临时ID到实际ID的映射
                  if (variable.id && variableResponse.data && variableResponse.data.id) {
                    tempIdMap.value.set(variable.id, variableResponse.data.id)
                  }
                } catch (error) {
                  console.error('保存变量失败:', error)
                }
              }
            }
          }
          ElMessage.success('配置创建成功')
        } else {
          // 更新场景配置
          await scenarioApi.updateScenarioConfig(scenarioId.value, scenarioForm)
          ElMessage.success('配置更新成功')
        }
        router.push('/scenarios')
      } catch (error) {
        ElMessage.error(isEdit.value ? '配置更新失败' : '配置创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 取消操作
const handleCancel = () => {
  router.push('/scenarios')
}

// 文件上传处理
const handleFileChange = (file: any, fileList: any[]) => {
  console.log('文件已选择:', file)
  // 这里可以添加文件验证逻辑
}

// 组件挂载时初始化数据
onMounted(() => {
  // 获取项目列表和测试场景列表
  fetchProjects()
  fetchTestScenarios()
  
  // 检查是否为编辑模式
  if (route.params.id) {
    isEdit.value = true
    scenarioId.value = Number(route.params.id)
    fetchScenarioDetail(scenarioId.value)
  }
})
</script>

<style scoped>
.scenario-config-wizard {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.wizard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  background-color: #fff;
}

.header-info h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #333;
}

.scenario-basic-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.scenario-basic-info .info-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #666;
}

.wizard-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.wizard-nav {
  width: 250px;
  padding: 20px;
  border-right: 1px solid #ebeef5;
  background-color: #fafafa;
  overflow-y: auto;
}

.wizard-nav :deep(.el-step) {
  cursor: pointer;
}

.wizard-nav :deep(.el-step.step-active) .el-step__head {
  color: #409eff;
}

.wizard-nav :deep(.el-step__title) {
  font-size: 14px;
}

.wizard-nav :deep(.el-step__description) {
  font-size: 12px;
}

.wizard-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.step-content {
  flex: 1;
}

.step-content h3 {
  margin: 0 0 20px 0;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
  color: #333;
}

.wizard-footer {
  display: flex;
  justify-content: center;
  gap: 20px;
  padding: 20px 0;
  border-top: 1px solid #ebeef5;
  margin-top: 20px;
}
</style>