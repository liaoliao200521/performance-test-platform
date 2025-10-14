<template>
  <div class="project-form">
    <div class="form-header">
      <h2>{{ isEdit ? '编辑项目' : '创建项目' }}</h2>
      <el-button @click="handleCancel">返回</el-button>
    </div>
    
    <el-form
      ref="formRef"
      :model="projectForm"
      :rules="formRules"
      label-width="120px"
      v-loading="loading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="项目名称" prop="name">
            <el-input v-model="projectForm.name" placeholder="请输入项目名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="项目代码" prop="code">
            <el-input v-model="projectForm.code" placeholder="请输入项目代码" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="负责人" prop="owner">
            <el-input v-model="projectForm.owner" placeholder="请输入负责人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="团队" prop="team">
            <el-input v-model="projectForm.team" placeholder="请输入团队" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="状态" prop="status">
        <el-select v-model="projectForm.status" placeholder="请选择状态" style="width: 100%;">
          <el-option label="活跃" value="ACTIVE" />
          <el-option label="非活跃" value="INACTIVE" />
          <el-option label="已归档" value="ARCHIVED" />
        </el-select>
      </el-form-item>
      
      <el-form-item label="版本" prop="version">
        <el-input v-model="projectForm.version" placeholder="请输入版本" />
      </el-form-item>
      
      <el-form-item label="代码仓库" prop="repository">
        <el-input v-model="projectForm.repository" placeholder="请输入代码仓库地址" />
      </el-form-item>
      
      <el-form-item label="项目文档" prop="documentation">
        <el-input v-model="projectForm.documentation" placeholder="请输入项目文档地址" />
      </el-form-item>
      
      <el-form-item label="描述" prop="description">
        <el-input
          v-model="projectForm.description"
          type="textarea"
          :rows="3"
          placeholder="请输入项目描述"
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
import { Project } from '@/types/project'
import * as projectApi from '@/api/project'

const route = useRoute()
const router = useRouter()

// 表单引用
const formRef = ref<FormInstance>()

// 是否为编辑模式
const isEdit = ref(false)
const projectId = ref<number | null>(null)

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 表单数据
const projectForm = reactive<Project>({
  name: '',
  code: '',
  owner: '',
  team: '',
  status: 'ACTIVE',
  version: '',
  repository: '',
  documentation: '',
  description: ''
})

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入项目代码', trigger: 'blur' }],
  owner: [{ required: true, message: '请输入负责人', trigger: 'blur' }]
})

// 获取项目详情（编辑模式）
const fetchProjectDetail = async (id: number) => {
  loading.value = true
  try {
    const response = await projectApi.getProjectById(id)
    Object.assign(projectForm, response.data)
  } catch (error) {
    ElMessage.error('获取项目详情失败')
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
        if (isEdit.value && projectId.value) {
          await projectApi.updateProject(projectId.value, projectForm)
          ElMessage.success('项目更新成功')
        } else {
          await projectApi.createProject(projectForm)
          ElMessage.success('项目创建成功')
        }
        router.push('/projects')
      } catch (error) {
        ElMessage.error(isEdit.value ? '项目更新失败' : '项目创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 取消操作
const handleCancel = () => {
  router.push('/projects')
}

// 组件挂载时初始化数据
onMounted(() => {
  // 检查是否为编辑模式
  if (route.params.id) {
    isEdit.value = true
    projectId.value = Number(route.params.id)
    fetchProjectDetail(projectId.value)
  }
})
</script>

<style scoped>
.project-form {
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