<template>
  <div class="requirement-list">
    <div class="requirement-list-header">
      <h2>压测需求列表</h2>
      <el-button type="primary" @click="handleCreate">创建需求</el-button>
    </div>
    
    <div class="requirement-list-filters">
      <RequirementFilter @filter-change="handleFilterChange" />
    </div>
    
    <div class="requirement-list-content">
      <el-table :data="requirements" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="需求名称" />
        <el-table-column prop="requirementCode" label="需求编号" />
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
        <el-table-column prop="requester" label="提出人" />
        <el-table-column prop="expectedStartTime" label="期望开始时间" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="primary" @click="handleSubmit(scope.row)" :disabled="scope.row.status !== 'DRAFT'">提交</el-button>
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
import RequirementFilter from '@/components/requirement/RequirementFilter.vue'
import { LoadTestRequirement } from '@/types/requirement'
import * as requirementApi from '@/api/requirement'

const router = useRouter()

// 数据状态
const requirements = ref<LoadTestRequirement[]>([])
const loading = ref(false)

// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 获取需求列表
const fetchRequirements = async () => {
  loading.value = true
  try {
    const response = await requirementApi.getAllRequirements(
      pagination.value.currentPage - 1,
      pagination.value.pageSize
    )
    // 模拟分页数据
    requirements.value = response.data.content || []
    pagination.value.total = response.data.totalElements || 0
  } catch (error) {
    ElMessage.error('获取需求列表失败')
  } finally {
    loading.value = false
  }
}

// 状态标签类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'APPROVED': return 'success'
    case 'UNDER_REVIEW': return 'primary'
    case 'DRAFT': return 'info'
    case 'REJECTED': return 'danger'
    case 'CANCELLED': return 'warning'
    default: return 'info'
  }
}

// 优先级标签类型
const getPriorityType = (priority: number) => {
  if (priority >= 4) return 'danger'
  if (priority >= 3) return 'warning'
  return 'success'
}

// 处理创建需求
const handleCreate = () => {
  router.push('/requirements/create')
}

// 处理编辑需求
const handleEdit = (requirement: LoadTestRequirement) => {
  router.push(`/requirements/edit/${requirement.id}`)
}

// 处理提交需求
const handleSubmit = (requirement: LoadTestRequirement) => {
  ElMessageBox.confirm(`确定要提交需求 "${requirement.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await requirementApi.submitRequirement(requirement.id!, '当前用户')
      ElMessage.success('需求提交成功')
      fetchRequirements()
    } catch (error) {
      ElMessage.error('需求提交失败')
    }
  })
}

// 处理删除需求
const handleDelete = (requirement: LoadTestRequirement) => {
  ElMessageBox.confirm(`确定要删除需求 "${requirement.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await requirementApi.deleteRequirement(requirement.id!)
      ElMessage.success('需求删除成功')
      fetchRequirements()
    } catch (error) {
      ElMessage.error('需求删除失败')
    }
  })
}

// 处理过滤条件变化
const handleFilterChange = (filters: any) => {
  // 实现过滤逻辑
  console.log('过滤条件:', filters)
  fetchRequirements()
}

// 处理分页大小变化
const handleSizeChange = (val: number) => {
  pagination.value.pageSize = val
  fetchRequirements()
}

// 处理当前页变化
const handleCurrentChange = (val: number) => {
  pagination.value.currentPage = val
  fetchRequirements()
}

// 组件挂载时获取数据
onMounted(() => {
  fetchRequirements()
})
</script>

<style scoped>
.requirement-list {
  padding: 20px;
}

.requirement-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.requirement-list-header h2 {
  font-size: 24px;
  color: #333;
}

.requirement-list-filters {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>