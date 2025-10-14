<template>
  <div class="scenario-form">
    <div class="form-header">
      <h2>{{ isEdit ? '编辑场景配置' : '创建场景配置' }}</h2>
      <el-button @click="handleCancel">返回</el-button>
    </div>
    
    <el-form
      ref="formRef"
      :model="scenarioForm"
      :rules="formRules"
      label-width="120px"
      v-loading="loading"
    >
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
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
        </el-tab-pane>
        
        <el-tab-pane label="压力参数" name="load">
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
        </el-tab-pane>
        
        <el-tab-pane label="场景步骤" name="steps" v-if="isEdit">
          <ScenarioStepList 
            ref="stepListRef"
            :scenario-config-id="scenarioId || 0"
          />
        </el-tab-pane>
        
        <el-tab-pane label="场景变量" name="variables" v-if="isEdit">
          <ScenarioVariableList 
            ref="variableListRef"
            :scenario-config-id="scenarioId || 0"
          />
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
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { ScenarioConfig, ScenarioType, ConfigStatus, TestScenario } from '@/types/scenario'
import ScenarioStepList from './ScenarioStepList.vue'
import ScenarioVariableList from './ScenarioVariableList.vue'
import * as scenarioApi from '@/api/scenario'
import * as projectApi from '@/api/project'

const route = useRoute()
const router = useRouter()

// 表单引用
const formRef = ref<FormInstance>()
const stepListRef = ref<InstanceType<typeof ScenarioStepList> | null>(null)
const variableListRef = ref<InstanceType<typeof ScenarioVariableList> | null>(null)

// 活动标签页
const activeTab = ref('basic')

// 是否为编辑模式
const isEdit = ref(false)
const scenarioId = ref<number | null>(null)

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 表单数据
const scenarioForm = reactive<ScenarioConfig>({
  name: '',
  projectId: 0,
  scenarioId: 0,
  type: ScenarioType.LOAD_TEST,
  priority: 3,
  creator: '',
  targetEnvironment: 'TEST',
  concurrentUsers: 10,
  durationMinutes: 5,
  rampUpMinutes: 1,
  steadyStateMinutes: 0,
  rampDownMinutes: 0,
  loadGeneratorCount: 1,
  status: ConfigStatus.DRAFT
})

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

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value && scenarioId.value) {
          await scenarioApi.updateScenarioConfig(scenarioId.value, scenarioForm)
          ElMessage.success('配置更新成功')
        } else {
          await scenarioApi.createScenarioConfig(scenarioForm)
          ElMessage.success('配置创建成功')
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
.scenario-form {
  padding: 20px;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.form-header h2 {
  font-size: 24px;
  color: #333;
}
</style>