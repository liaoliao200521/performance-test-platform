<template>
  <div class="task-form">
    <div class="form-header">
      <h2>{{ isEdit ? '编辑压测任务' : '创建压测任务' }}</h2>
      <el-button @click="handleCancel">返回</el-button>
    </div>
    
    <el-form
      ref="formRef"
      :model="taskForm"
      :rules="formRules"
      label-width="120px"
      v-loading="loading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="任务名称" prop="name">
            <el-input v-model="taskForm.name" placeholder="请输入任务名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="关联需求" prop="requirementId">
            <el-select v-model="taskForm.requirementId" placeholder="请选择关联需求" style="width: 100%;">
              <el-option
                v-for="item in requirements"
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
          <el-form-item label="任务类型" prop="type">
            <el-select v-model="taskForm.type" placeholder="请选择任务类型" style="width: 100%;">
              <el-option label="性能测试" value="PERFORMANCE_TEST" />
              <el-option label="负载测试" value="LOAD_TEST" />
              <el-option label="压力测试" value="STRESS_TEST" />
              <el-option label="稳定性测试" value="STABILITY_TEST" />
              <el-option label="容量测试" value="CAPACITY_TEST" />
              <el-option label="基准测试" value="BASELINE_TEST" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="优先级" prop="priority">
            <el-rate v-model="taskForm.priority" :max="5" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="执行人" prop="executor">
            <el-input v-model="taskForm.executor" placeholder="请输入执行人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分配人" prop="assignee">
            <el-input v-model="taskForm.assignee" placeholder="请输入分配人" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="计划开始时间" prop="plannedStartTime">
            <el-date-picker
              v-model="taskForm.plannedStartTime"
              type="datetime"
              placeholder="请选择计划开始时间"
              style="width: 100%;"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="计划结束时间" prop="plannedEndTime">
            <el-date-picker
              v-model="taskForm.plannedEndTime"
              type="datetime"
              placeholder="请选择计划结束时间"
              style="width: 100%;"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="并发用户数" prop="concurrentUsers">
            <el-input-number v-model="taskForm.concurrentUsers" :min="1" controls-position="right" style="width: 100%;" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="测试持续时间(分钟)" prop="testDuration">
            <el-input-number v-model="taskForm.testDuration" :min="1" controls-position="right" style="width: 100%;" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="加压时间(分钟)" prop="rampUpTime">
            <el-input-number v-model="taskForm.rampUpTime" :min="0" controls-position="right" style="width: 100%;" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="压测引擎" prop="loadTestEngine">
            <el-select v-model="taskForm.loadTestEngine" placeholder="请选择压测引擎" style="width: 100%;">
              <el-option label="JMeter" value="JMETER" />
              <el-option label="Gatling" value="GATLING" />
              <el-option label="K6" value="K6" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="测试环境" prop="testEnvironment">
        <el-input v-model="taskForm.testEnvironment" placeholder="请输入测试环境" />
      </el-form-item>
      
      <el-form-item label="描述" prop="description">
        <el-input
          v-model="taskForm.description"
          type="textarea"
          :rows="3"
          placeholder="请输入任务描述"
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
import { LoadTestTask, TaskType, LoadTestEngine, TaskStatus } from '@/types/task'
import * as taskApi from '@/api/task'
import * as requirementApi from '@/api/requirement'

const route = useRoute()
const router = useRouter()

// 表单引用
const formRef = ref<FormInstance>()

// 是否为编辑模式
const isEdit = ref(false)
const taskId = ref<number | null>(null)

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 表单数据
const taskForm = reactive<LoadTestTask>({
  name: '',
  requirementId: 0,
  type: TaskType.PERFORMANCE_TEST,
  priority: 3,
  executor: '',
  assignee: '',
  plannedStartTime: '',
  plannedEndTime: '',
  concurrentUsers: 10,
  testDuration: 5,
  rampUpTime: 1,
  loadTestEngine: LoadTestEngine.JMETER,
  testEnvironment: '',
  description: '',
  status: TaskStatus.PENDING
})

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  requirementId: [{ required: true, message: '请选择关联需求', trigger: 'change' }],
  type: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  executor: [{ required: true, message: '请输入执行人', trigger: 'blur' }],
  plannedStartTime: [{ required: true, message: '请选择计划开始时间', trigger: 'change' }],
  plannedEndTime: [{ required: true, message: '请选择计划结束时间', trigger: 'change' }]
})

// 需求列表
const requirements = ref<any[]>([])

// 获取需求列表
const fetchRequirements = async () => {
  try {
    const response = await requirementApi.getAllRequirements(0, 100)
    requirements.value = response.data.content || []
  } catch (error) {
    ElMessage.error('获取需求列表失败')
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

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value && taskId.value) {
          await taskApi.updateTask(taskId.value, taskForm)
          ElMessage.success('任务更新成功')
        } else {
          await taskApi.createTask(taskForm)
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

// 取消操作
const handleCancel = () => {
  router.push('/tasks')
}

// 组件挂载时初始化数据
onMounted(() => {
  // 获取需求列表
  fetchRequirements()
  
  // 检查是否为编辑模式
  if (route.params.id) {
    isEdit.value = true
    taskId.value = Number(route.params.id)
    fetchTaskDetail(taskId.value)
  }
})
</script>

<style scoped>
.task-form {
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