<template>
  <div class="test-plan-list">
    <div class="header">
      <h2>压测计划管理</h2>
      <el-button type="primary" @click="handleCreate">创建压测计划</el-button>
    </div>
    
    <el-table :data="testPlans" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="计划名称" width="150" />
      <el-table-column prop="projectName" label="所属项目" width="120">
        <template #default="scope">
          {{ getProjectName(scope.row.projectId) }}
        </template>
      </el-table-column>
      <el-table-column prop="monitorUrl" label="监控URL" width="150" />
      <el-table-column prop="executor" label="执行人" width="100" />
      <!-- 新增关联测试场景列 -->
      <el-table-column label="测试场景" width="120">
        <template #default="scope">
          {{ getScenarioName(scope.row.scenarioId) }}
        </template>
      </el-table-column>
      <!-- 新增关联场景配置列 -->
      <el-table-column label="场景配置" width="120">
        <template #default="scope">
          {{ getScenarioConfigName(scope.row.scenarioConfigId) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="handleView(scope.row)">查看</el-button>
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="primary" @click="handleStart(scope.row)" :disabled="scope.row.status === 'RUNNING'">启动</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { TestPlan, TestStatus } from '@/types/test'
import * as testApi from '@/api/test'
import * as scenarioApi from '@/api/scenario'

const router = useRouter()
const testPlans = ref<TestPlan[]>([])
const loading = ref(false)

// 关联信息映射
const scenarioMap = ref<Record<number, string>>({})
const scenarioConfigMap = ref<Record<number, string>>({})

// 获取测试计划列表
const fetchTestPlans = async () => {
  loading.value = true
  try {
    const response = await testApi.getAllTestPlans()
    // 确保返回的数据是数组类型
    testPlans.value = Array.isArray(response.data) ? response.data : []
  } catch (error) {
    ElMessage.error('获取测试计划列表失败')
    // 发生错误时确保是空数组
    testPlans.value = []
  } finally {
    loading.value = false
  }
}

// 获取所有测试场景
const fetchTestScenarios = async () => {
  try {
    const response = await scenarioApi.getAllTestScenarios()
    // 确保返回的数据是数组类型
    scenarioMap.value = Array.isArray(response.data) ? response.data.reduce((map: Record<number, string>, scenario: any) => {
      map[scenario.id] = scenario.name
      return map
    }, {}) : {}
  } catch (error) {
    ElMessage.error('获取测试场景列表失败')
    // 发生错误时确保是空对象
    scenarioMap.value = {}
  }
}

// 获取所有场景配置
const fetchScenarioConfigs = async () => {
  try {
    const response = await scenarioApi.getScenarioConfigs()
    // 确保返回的数据是数组类型
    scenarioConfigMap.value = Array.isArray(response.data.content) ? response.data.content.reduce((map: Record<number, string>, config: any) => {
      map[config.id] = config.name
      return map
    }, {}) : {}
  } catch (error) {
    ElMessage.error('获取场景配置列表失败')
    // 发生错误时确保是空对象
    scenarioConfigMap.value = {}
  }
}

// 获取项目名称
const getProjectName = (projectId: number | undefined) => {
  if (!projectId) return '未指定'
  // 这里应该从项目列表中获取项目名称
  const projects: Record<number, string> = {
    1: '项目A',
    2: '项目B'
  }
  return projects[projectId] || `项目${projectId}`
}

// 获取测试场景名称
const getScenarioName = (scenarioId: number | undefined) => {
  if (!scenarioId) return '未指定'
  return scenarioMap.value[scenarioId] || `场景${scenarioId}`
}

// 获取场景配置名称
const getScenarioConfigName = (scenarioConfigId: number | undefined) => {
  if (!scenarioConfigId) return '未指定'
  return scenarioConfigMap.value[scenarioConfigId] || `配置${scenarioConfigId}`
}

// 创建测试计划
const handleCreate = () => {
  router.push('/test-plans/create')
}

// 查看测试计划详情
const handleView = (testPlan: TestPlan) => {
  router.push(`/test-plans/detail/${testPlan.id}`)
}

// 编辑测试计划
const handleEdit = (testPlan: TestPlan) => {
  router.push(`/test-plans/edit/${testPlan.id}`)
}

// 启动测试计划
const handleStart = async (testPlan: TestPlan) => {
  try {
    await testApi.startTest(testPlan.id!)
    ElMessage.success('测试计划启动成功')
    await fetchTestPlans()
  } catch (error) {
    ElMessage.error('启动测试计划失败')
  }
}

// 删除测试计划
const handleDelete = (testPlan: TestPlan) => {
  ElMessageBox.confirm(
    `确定要删除测试计划 "${testPlan.name}" 吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await testApi.deleteTestPlan(testPlan.id!)
      ElMessage.success('删除成功')
      await fetchTestPlans()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 获取状态标签类型
const getStatusTagType = (status: TestStatus | undefined) => {
  switch (status) {
    case TestStatus.CREATED:
      return 'info'
    case TestStatus.RUNNING:
      return 'primary'
    case TestStatus.COMPLETED:
      return 'success'
    case TestStatus.FAILED:
      return 'danger'
    case TestStatus.STOPPED:
      return 'warning'
    default:
      return 'info'
  }
}

// 组件挂载时获取数据
onMounted(() => {
  fetchTestPlans()
  fetchTestScenarios()
  fetchScenarioConfigs()
})
</script>

<style scoped>
.test-plan-list {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  font-size: 24px;
  color: #333;
}
</style>