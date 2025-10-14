<template>
  <div class="test-scenario-list">
    <div class="test-scenario-list-header">
      <h2>测试场景列表</h2>
      <el-button type="primary" @click="handleCreate">创建测试场景</el-button>
    </div>
    
    <div class="test-scenario-list-filters">
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item label="场景名称">
          <el-input v-model="filters.name" placeholder="请输入场景名称" clearable />
        </el-form-item>
        <el-form-item label="项目">
          <el-select v-model="filters.projectId" placeholder="请选择项目" clearable>
            <el-option
              v-for="project in projects"
              :key="project.id"
              :label="project.name"
              :value="project.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="filters.category" placeholder="请输入分类" clearable />
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="filters.riskLevel" placeholder="请选择风险等级" clearable>
            <el-option label="低" value="LOW" />
            <el-option label="中" value="MEDIUM" />
            <el-option label="高" value="HIGH" />
            <el-option label="严重" value="CRITICAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用状态">
          <el-select v-model="filters.enabled" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="true" />
            <el-option label="禁用" :value="false" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="test-scenario-list-content">
      <el-table :data="scenarios" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="场景名称" width="150" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="projectName" label="所属项目" width="120">
          <template #default="scope">
            {{ getProjectName(scope.row.projectId) }}
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="scope">
            <el-tag :type="getRiskLevelType(scope.row.riskLevel)">
              {{ getRiskLevelName(scope.row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="100">
          <template #default="scope">
            <el-rate v-model="scope.row.priority" :max="5" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="enabled" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.enabled ? 'success' : 'info'">
              {{ scope.row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creator" label="创建人" width="100" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="primary" @click="handleCopy(scope.row)">复制</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { TestScenario } from '@/types/scenario'
import * as scenarioApi from '@/api/scenario'
import * as projectApi from '@/api/project'

const router = useRouter()

// 数据状态
const scenarios = ref<TestScenario[]>([])
const loading = ref(false)

// 过滤条件
const filters = ref({
  name: '',
  projectId: undefined as number | undefined,
  category: '',
  riskLevel: '',
  enabled: undefined as boolean | undefined
})

// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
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

// 获取测试场景列表
const fetchScenarios = async () => {
  loading.value = true
  try {
    // 使用更新后的searchTestScenarios方法，支持name参数
    const response = await scenarioApi.searchTestScenarios(
      filters.value.name,
      filters.value.projectId,
      filters.value.category,
      filters.value.riskLevel,
      filters.value.enabled,
      pagination.value.currentPage - 1,
      pagination.value.pageSize
    )
    
    scenarios.value = response.data.content || []
    pagination.value.total = response.data.totalElements || 0
  } catch (error) {
    ElMessage.error('获取测试场景列表失败')
  } finally {
    loading.value = false
  }
}

// 获取项目名称
const getProjectName = (projectId: number | undefined) => {
  if (!projectId) return '未指定'
  const project = projects.value.find(p => p.id === projectId)
  return project ? project.name : `项目${projectId}`
}

// 风险等级标签类型
const getRiskLevelType = (riskLevel: string | undefined) => {
  switch (riskLevel) {
    case 'LOW': return 'success'
    case 'MEDIUM': return 'warning'
    case 'HIGH': return 'danger'
    case 'CRITICAL': return 'danger'
    default: return 'info'
  }
}

// 风险等级名称
const getRiskLevelName = (riskLevel: string | undefined) => {
  switch (riskLevel) {
    case 'LOW': return '低'
    case 'MEDIUM': return '中'
    case 'HIGH': return '高'
    case 'CRITICAL': return '严重'
    default: return '未指定'
  }
}

// 处理创建测试场景
const handleCreate = () => {
  router.push('/test-scenarios/create')
}

// 处理查看测试场景
const handleView = (scenario: TestScenario) => {
  router.push(`/test-scenarios/detail/${scenario.id}`)
}

// 处理编辑测试场景
const handleEdit = (scenario: TestScenario) => {
  router.push(`/test-scenarios/edit/${scenario.id}`)
}

// 处理复制测试场景
const handleCopy = (scenario: TestScenario) => {
  ElMessageBox.prompt('请输入新场景名称', '复制测试场景', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /^.{1,100}$/,
    inputErrorMessage: '场景名称长度应在1-100个字符之间'
  }).then(async ({ value }) => {
    try {
      await scenarioApi.copyTestScenario(scenario.id!, value, '当前用户')
      ElMessage.success('测试场景复制成功')
      fetchScenarios()
    } catch (error) {
      ElMessage.error('测试场景复制失败')
    }
  })
}

// 处理删除测试场景
const handleDelete = (scenario: TestScenario) => {
  ElMessageBox.confirm(`确定要删除测试场景 "${scenario.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await scenarioApi.deleteTestScenario(scenario.id!)
      ElMessage.success('测试场景删除成功')
      fetchScenarios()
    } catch (error) {
      ElMessage.error('测试场景删除失败')
    }
  })
}

// 处理搜索
const handleSearch = () => {
  pagination.value.currentPage = 1
  fetchScenarios()
}

// 处理重置
const handleReset = () => {
  filters.value = {
    name: '',
    projectId: undefined,
    category: '',
    riskLevel: '',
    enabled: undefined
  }
  pagination.value.currentPage = 1
  fetchScenarios()
}

// 处理分页大小变化
const handleSizeChange = (val: number) => {
  pagination.value.pageSize = val
  fetchScenarios()
}

// 处理当前页变化
const handleCurrentChange = (val: number) => {
  pagination.value.currentPage = val
  fetchScenarios()
}

// 组件挂载时获取数据
onMounted(() => {
  fetchProjects()
  fetchScenarios()
})
</script>

<style scoped>
.test-scenario-list {
  padding: 20px;
}

.test-scenario-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.test-scenario-list-header h2 {
  font-size: 24px;
  color: #333;
}

.test-scenario-list-filters {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.filter-form .el-form-item {
  margin-right: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>