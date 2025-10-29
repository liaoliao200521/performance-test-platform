<template>
  <div class="scenario-list">
    <div class="scenario-list-header">
      <h2>场景配置列表</h2>
      <!-- 修改了创建配置按钮，直接跳转到向导页面 -->
      <el-button type="primary" @click="handleCreateScenario">
        创建配置
      </el-button>
    </div>
    
    <div class="scenario-list-filters">
      <ScenarioFilter @filter-change="handleFilterChange" />
    </div>
    
    <div class="scenario-list-content">
      <el-table :data="scenarios" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="配置名称" />
        <el-table-column prop="configCode" label="配置编号" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" />
        <el-table-column prop="priority" label="优先级">
          <template #default="scope">
            <el-tag :type="getPriorityType(scope.row.priority)">{{ scope.row.priority }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creator" label="创建人" />
        <el-table-column prop="concurrentUsers" label="并发用户数" />
        <el-table-column prop="durationMinutes" label="持续时间(分钟)" />
        <!-- 新增创建时间列 -->
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <!-- 新增关联测试场景列 -->
        <el-table-column label="关联测试场景">
          <template #default="scope">
            {{ getScenarioName(scope.row.scenarioId) }}
          </template>
        </el-table-column>
        <!-- 新增归属项目列 -->
        <el-table-column label="归属项目">
          <template #default="scope">
            {{ getProjectName(scope.row.projectId) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="scope">
            <el-button size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="primary" @click="handleCopy(scope.row)">复制</el-button>
            <el-button size="small" type="success" @click="handleValidate(scope.row)">验证</el-button>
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
import ScenarioFilter from '@/components/scenario/ScenarioFilter.vue'
import { ScenarioConfig } from '@/types/scenario'
import * as scenarioApi from '@/api/scenario'
import * as projectApi from '@/api/project'
import { formatDateTime } from '@/utils/dateUtils'

const router = useRouter()

// 数据状态
const scenarios = ref<ScenarioConfig[]>([])
const loading = ref(false)

// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 测试场景映射
const scenarioMap = ref<Record<number, string>>({})

// 项目映射
const projectMap = ref<Record<number, string>>({})

// 获取场景配置列表
const fetchScenarios = async () => {
  loading.value = true
  try {
    const response = await scenarioApi.getScenarioConfigs(
      pagination.value.currentPage - 1,
      pagination.value.pageSize
    )
    // 确保返回的数据是数组类型
    scenarios.value = Array.isArray(response.data.content) ? response.data.content : []
    pagination.value.total = response.data.totalElements || 0
    
    // 获取所有关联的测试场景和项目信息
    await fetchRelatedData()
  } catch (error) {
    ElMessage.error('获取场景配置列表失败')
    // 发生错误时确保是空数组
    scenarios.value = []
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

// 获取所有项目
const fetchProjects = async () => {
  try {
    const response = await projectApi.getAllProjects()
    // 确保返回的数据是数组类型
    projectMap.value = Array.isArray(response.data) ? response.data.reduce((map: Record<number, string>, project: any) => {
      map[project.id] = project.name
      return map
    }, {}) : {}
  } catch (error) {
    ElMessage.error('获取项目列表失败')
    // 发生错误时确保是空对象
    projectMap.value = {}
  }
}

// 获取关联数据（测试场景和项目）
const fetchRelatedData = async () => {
  // 并行获取测试场景和项目数据
  await Promise.all([
    fetchTestScenarios(),
    fetchProjects()
  ])
}

// 获取测试场景名称
const getScenarioName = (scenarioId: number | undefined) => {
  if (!scenarioId) return '未指定'
  return scenarioMap.value[scenarioId] || `场景${scenarioId}`
}

// 获取项目名称
const getProjectName = (projectId: number | undefined) => {
  if (!projectId) return '未指定'
  return projectMap.value[projectId] || `项目${projectId}`
}

// 状态标签类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'VALID': return 'success'
    case 'PUBLISHED': return 'primary'
    case 'DRAFT': return 'info'
    case 'INVALID': return 'danger'
    case 'DEPRECATED': return 'warning'
    default: return 'info'
  }
}

// 优先级标签类型
const getPriorityType = (priority: number) => {
  if (priority >= 4) return 'danger'
  if (priority >= 3) return 'warning'
  return 'success'
}

// 处理创建配置按钮点击
const handleCreateScenario = () => {
  router.push('/scenarios/wizard')
}

// 处理查看配置
const handleView = (scenario: ScenarioConfig) => {
  router.push(`/scenarios/detail/${scenario.id}`)
}

// 处理编辑配置
const handleEdit = (scenario: ScenarioConfig) => {
  router.push(`/scenarios/wizard/${scenario.id}`)
}

// 处理复制配置
const handleCopy = (scenario: ScenarioConfig) => {
  ElMessageBox.prompt('请输入新配置名称', '复制配置', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /^.{1,100}$/,
    inputErrorMessage: '配置名称长度应在1-100个字符之间'
  }).then(async ({ value }) => {
    try {
      await scenarioApi.copyConfig(scenario.id!, value, '当前用户')
      ElMessage.success('配置复制成功')
      fetchScenarios()
    } catch (error) {
      ElMessage.error('配置复制失败')
    }
  })
}

// 处理验证配置
const handleValidate = async (scenario: ScenarioConfig) => {
  try {
    await scenarioApi.validateConfig(scenario.id!)
    ElMessage.success('配置验证成功')
    fetchScenarios()
  } catch (error) {
    ElMessage.error('配置验证失败')
  }
}

// 处理删除配置
const handleDelete = (scenario: ScenarioConfig) => {
  ElMessageBox.confirm(`确定要删除配置 "${scenario.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await scenarioApi.deleteScenarioConfig(scenario.id!)
      ElMessage.success('配置删除成功')
      fetchScenarios()
    } catch (error) {
      ElMessage.error('配置删除失败')
    }
  })
}

// 处理过滤条件变化
const handleFilterChange = (filters: any) => {
  // 实现过滤逻辑
  console.log('过滤条件:', filters)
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
  fetchScenarios()
})
</script>

<style scoped>
.scenario-list {
  padding: 20px;
}

.scenario-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.scenario-list-header h2 {
  font-size: 24px;
  color: #333;
}

.scenario-list-filters {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>