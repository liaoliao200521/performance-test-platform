<template>
  <div class="requirement-form">
    <div class="form-header">
      <h2>{{ isEdit ? '编辑压测需求' : '创建压测需求' }}</h2>
      <el-button @click="handleCancel">返回</el-button>
    </div>
    
    <el-form
      ref="formRef"
      :model="requirementForm"
      :rules="formRules"
      label-width="120px"
      v-loading="loading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="需求名称" prop="name">
            <el-input v-model="requirementForm.name" placeholder="请输入需求名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属项目" prop="projectId">
            <el-select v-model="requirementForm.projectId" placeholder="请选择项目" style="width: 100%;">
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
          <el-form-item label="需求类型" prop="type">
            <el-select v-model="requirementForm.type" placeholder="请选择需求类型" style="width: 100%;">
              <el-option label="性能测试" value="PERFORMANCE_TEST" />
              <el-option label="负载测试" value="LOAD_TEST" />
              <el-option label="压力测试" value="STRESS_TEST" />
              <el-option label="稳定性测试" value="STABILITY_TEST" />
              <el-option label="容量测试" value="CAPACITY_TEST" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="优先级" prop="priority">
            <el-rate v-model="requirementForm.priority" :max="5" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="需求提出人" prop="requester">
            <el-input v-model="requirementForm.requester" placeholder="请输入需求提出人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="部门" prop="department">
            <el-input v-model="requirementForm.department" placeholder="请输入部门" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="期望开始时间" prop="expectedStartTime">
            <el-date-picker
              v-model="requirementForm.expectedStartTime"
              type="datetime"
              placeholder="请选择期望开始时间"
              style="width: 100%;"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="期望完成时间" prop="expectedEndTime">
            <el-date-picker
              v-model="requirementForm.expectedEndTime"
              type="datetime"
              placeholder="请选择期望完成时间"
              style="width: 100%;"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="目标系统" prop="targetSystem">
        <el-input v-model="requirementForm.targetSystem" placeholder="请输入目标系统" />
      </el-form-item>
      
      <el-form-item label="测试目标" prop="testObjectives">
        <el-input
          v-model="requirementForm.testObjectives"
          type="textarea"
          :rows="3"
          placeholder="请输入测试目标"
        />
      </el-form-item>
      
      <el-form-item label="验收标准" prop="acceptanceCriteria">
        <el-input
          v-model="requirementForm.acceptanceCriteria"
          type="textarea"
          :rows="3"
          placeholder="请输入验收标准"
        />
      </el-form-item>
      
      <el-form-item label="技术要求" prop="technicalRequirements">
        <el-input
          v-model="requirementForm.technicalRequirements"
          type="textarea"
          :rows="3"
          placeholder="请输入技术要求"
        />
      </el-form-item>
      
      <el-form-item label="环境要求" prop="environmentRequirements">
        <el-input
          v-model="requirementForm.environmentRequirements"
          type="textarea"
          :rows="3"
          placeholder="请输入环境要求"
        />
      </el-form-item>
      
      <el-form-item label="描述" prop="description">
        <el-input
          v-model="requirementForm.description"
          type="textarea"
          :rows="3"
          placeholder="请输入需求描述"
        />
      </el-form-item>
      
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
import { LoadTestRequirement, RequirementType, RequirementStatus } from '@/types/requirement'
import * as requirementApi from '@/api/requirement'
import * as projectApi from '@/api/project'

const route = useRoute()
const router = useRouter()

// 表单引用
const formRef = ref<FormInstance>()

// 是否为编辑模式
const isEdit = ref(false)
const requirementId = ref<number | null>(null)

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 表单数据
const requirementForm = reactive<LoadTestRequirement>({
  name: '',
  projectId: 0,
  type: RequirementType.PERFORMANCE_TEST,
  priority: 3,
  requester: '',
  department: '',
  expectedStartTime: '',
  expectedEndTime: '',
  targetSystem: '',
  testObjectives: '',
  acceptanceCriteria: '',
  technicalRequirements: '',
  environmentRequirements: '',
  description: '',
  status: RequirementStatus.DRAFT
})

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入需求名称', trigger: 'blur' }],
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  type: [{ required: true, message: '请选择需求类型', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  requester: [{ required: true, message: '请输入需求提出人', trigger: 'blur' }],
  expectedStartTime: [{ required: true, message: '请选择期望开始时间', trigger: 'change' }],
  expectedEndTime: [{ required: true, message: '请选择期望完成时间', trigger: 'change' }]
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

// 获取需求详情（编辑模式）
const fetchRequirementDetail = async (id: number) => {
  loading.value = true
  try {
    const response = await requirementApi.getRequirementById(id)
    Object.assign(requirementForm, response.data)
  } catch (error) {
    ElMessage.error('获取需求详情失败')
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
        if (isEdit.value && requirementId.value) {
          await requirementApi.updateRequirement(requirementId.value, requirementForm)
          ElMessage.success('需求更新成功')
        } else {
          await requirementApi.createRequirement(requirementForm)
          ElMessage.success('需求创建成功')
        }
        router.push('/requirements')
      } catch (error) {
        ElMessage.error(isEdit.value ? '需求更新失败' : '需求创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 取消操作
const handleCancel = () => {
  router.push('/requirements')
}

// 组件挂载时初始化数据
onMounted(() => {
  // 获取项目列表
  fetchProjects()
  
  // 检查是否为编辑模式
  if (route.params.id) {
    isEdit.value = true
    requirementId.value = Number(route.params.id)
    fetchRequirementDetail(requirementId.value)
  }
})
</script>

<style scoped>
.requirement-form {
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