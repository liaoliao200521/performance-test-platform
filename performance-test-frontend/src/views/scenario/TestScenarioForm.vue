<template>
  <div class="test-scenario-form">
    <div class="form-header">
      <h2>{{ isEdit ? '编辑测试场景' : '创建测试场景' }}</h2>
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
              <el-form-item label="场景名称" prop="name">
                <el-input v-model="scenarioForm.name" placeholder="请输入场景名称" />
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
              <el-form-item label="场景分类" prop="category">
                <el-input v-model="scenarioForm.category" placeholder="请输入场景分类" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="风险等级" prop="riskLevel">
                <el-select v-model="scenarioForm.riskLevel" placeholder="请选择风险等级" style="width: 100%;">
                  <el-option label="低" value="LOW" />
                  <el-option label="中" value="MEDIUM" />
                  <el-option label="高" value="HIGH" />
                  <el-option label="严重" value="CRITICAL" />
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
              <el-form-item label="是否启用" prop="enabled">
                <el-switch v-model="scenarioForm.enabled" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="创建人" prop="creator">
            <el-input v-model="scenarioForm.creator" placeholder="请输入创建人" />
          </el-form-item>
          
          <el-form-item label="场景描述" prop="description">
            <el-input
              v-model="scenarioForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入场景描述"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="业务信息" name="business">
          <el-form-item label="业务流程" prop="businessFlow">
            <el-input
              v-model="scenarioForm.businessFlow"
              type="textarea"
              :rows="4"
              placeholder="请输入业务流程"
            />
          </el-form-item>
          
          <el-form-item label="前置条件" prop="preconditions">
            <el-input
              v-model="scenarioForm.preconditions"
              type="textarea"
              :rows="3"
              placeholder="请输入前置条件"
            />
          </el-form-item>
          
          <el-form-item label="测试步骤" prop="testSteps">
            <el-input
              v-model="scenarioForm.testSteps"
              type="textarea"
              :rows="4"
              placeholder="请输入测试步骤"
            />
          </el-form-item>
          
          <el-form-item label="预期结果" prop="expectedResults">
            <el-input
              v-model="scenarioForm.expectedResults"
              type="textarea"
              :rows="3"
              placeholder="请输入预期结果"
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
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { TestScenario } from '@/types/scenario'
import * as scenarioApi from '@/api/scenario'
import * as projectApi from '@/api/project'

const route = useRoute()
const router = useRouter()

// 表单引用
const formRef = ref<FormInstance>()

// 活动标签页
const activeTab = ref('basic')

// 是否为编辑模式
const isEdit = ref(false)
const scenarioId = ref<number | null>(null)

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 表单数据
const scenarioForm = reactive<TestScenario>({
  name: '',
  description: '',
  category: '',
  businessFlow: '',
  preconditions: '',
  testSteps: '',
  expectedResults: '',
  riskLevel: 'MEDIUM',
  priority: 1,
  enabled: true,
  creator: ''
})

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入场景名称', trigger: 'blur' }],
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }]
})

// 项目列表
const projects = ref<any[]>([])

// 获取项目列表
const fetchProjects = async () => {
  try {
    const response = await projectApi.getAllProjects()
    projects.value = response.data || []
  } catch (error) {
    ElMessage.error('获取项目列表失败')
  }
}

// 获取测试场景详情（编辑模式）
const fetchScenarioDetail = async (id: number) => {
  loading.value = true
  try {
    const response = await scenarioApi.getTestScenarioById(id)
    Object.assign(scenarioForm, response.data)
  } catch (error) {
    ElMessage.error('获取测试场景详情失败')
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
          await scenarioApi.updateTestScenario(scenarioId.value, scenarioForm)
          ElMessage.success('测试场景更新成功')
        } else {
          await scenarioApi.createTestScenario(scenarioForm)
          ElMessage.success('测试场景创建成功')
        }
        router.push('/test-scenarios')
      } catch (error) {
        ElMessage.error(isEdit.value ? '测试场景更新失败' : '测试场景创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 取消操作
const handleCancel = () => {
  router.push('/test-scenarios')
}

// 组件挂载时初始化数据
onMounted(() => {
  // 获取项目列表
  fetchProjects()
  
  // 检查是否为编辑模式
  if (route.params.id) {
    isEdit.value = true
    scenarioId.value = Number(route.params.id)
    fetchScenarioDetail(scenarioId.value)
  }
})
</script>

<style scoped>
.test-scenario-form {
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