<template>
  <div class="project-list">
    <div class="project-list-header">
      <h2>项目列表</h2>
      <el-button type="primary" @click="handleCreate">创建项目</el-button>
    </div>
    
    <div class="project-list-filters">
      <ProjectFilter @filter-change="handleFilterChange" />
    </div>
    
    <div class="project-list-content">
      <el-table :data="projects" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="项目名称" />
        <el-table-column prop="code" label="项目代码" />
        <el-table-column prop="owner" label="负责人" />
        <el-table-column prop="team" label="团队" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="primary" @click="handleView(scope.row)">查看</el-button>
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
import ProjectFilter from '@/components/project/ProjectFilter.vue'
import { Project } from '@/types/project'
import * as projectApi from '@/api/project'
import { formatDateTime } from '@/utils/dateUtils'

const router = useRouter()

// 数据状态
const projects = ref<Project[]>([])
const loading = ref(false)

// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 获取项目列表
const fetchProjects = async () => {
  loading.value = true
  try {
    const response = await projectApi.getAllProjects()
    // 模拟分页数据
    projects.value = response.data || []
    pagination.value.total = projects.value.length
  } catch (error) {
    ElMessage.error('获取项目列表失败')
  } finally {
    loading.value = false
  }
}

// 状态标签类型
const getStatusType = (status: string = 'ACTIVE') => {
  switch (status) {
    case 'ACTIVE': return 'success'
    case 'INACTIVE': return 'warning'
    case 'ARCHIVED': return 'info'
    default: return 'info'
  }
}

// 处理创建项目
const handleCreate = () => {
  router.push('/projects/create')
}

// 处理编辑项目
const handleEdit = (project: Project) => {
  router.push(`/projects/edit/${project.id}`)
}

// 处理查看项目
const handleView = (project: Project) => {
  // 可以跳转到项目详情页
  ElMessage.info(`查看项目: ${project.name}`)
}

// 处理删除项目
const handleDelete = (project: Project) => {
  ElMessageBox.confirm(`确定要删除项目 "${project.name}" 含？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await projectApi.deleteProject(project.id!)
      ElMessage.success('项目删除成功')
      fetchProjects()
    } catch (error) {
      ElMessage.error('项目删除失败')
    }
  })
}

// 处理过滤条件变化
const handleFilterChange = (filters: any) => {
  // 实现过滤逻辑
  console.log('过滤条件:', filters)
  fetchProjects()
}

// 处理分页大小变化
const handleSizeChange = (val: number) => {
  pagination.value.pageSize = val
  fetchProjects()
}

// 处理当前页变化
const handleCurrentChange = (val: number) => {
  pagination.value.currentPage = val
  fetchProjects()
}

// 组件挂载时获取数据
onMounted(() => {
  fetchProjects()
})
</script>

<style scoped>
.project-list {
  padding: 20px;
}

.project-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.project-list-header h2 {
  font-size: 24px;
  color: #333;
}

.project-list-filters {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>