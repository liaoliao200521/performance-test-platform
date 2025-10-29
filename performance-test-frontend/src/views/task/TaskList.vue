<template>
  <div class="task-list">
    <div class="task-list-header">
      <h2>压测任务列表</h2>
      <div class="header-actions">
        <!-- 修改了创建任务按钮，直接跳转到向导页面 -->
        <el-button type="primary" @click="handleCreateTask">
          创建任务
        </el-button>
      </div>
    </div>
    
    <div class="task-list-filters">
      <TaskFilter @filter-change="handleFilterChange" />
    </div>
    
    <div class="task-list-content">
      <el-table :data="tasks" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="任务名称" />
        <el-table-column prop="taskCode" label="任务编号" />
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
        <el-table-column prop="executor" label="执行人" />
        <el-table-column prop="plannedStartTime" label="计划开始时间" />
        <el-table-column prop="progressPercentage" label="进度">
          <template #default="scope">
            <el-progress :percentage="scope.row.progressPercentage || 0" :status="getProgressStatus(scope.row.status)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button 
              size="small" 
              type="primary" 
              @click="handleStart(scope.row)" 
              :disabled="!['PENDING', 'READY'].includes(scope.row.status)"
            >
              开始
            </el-button>
            <el-button 
              size="small" 
              type="warning" 
              @click="handlePause(scope.row)" 
              :disabled="scope.row.status !== 'RUNNING'"
            >
              暂停
            </el-button>
            <el-button 
              size="small" 
              type="success" 
              @click="handleResume(scope.row)" 
              :disabled="scope.row.status !== 'PAUSED'"
            >
              恢复
            </el-button>
            <el-button 
              size="small" 
              type="danger" 
              @click="handleStop(scope.row)" 
              :disabled="!['RUNNING', 'READY'].includes(scope.row.status)"
            >
              停止
            </el-button>
            <el-button size="small" @click="handleDelete(scope.row)">删除</el-button>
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
import TaskFilter from '@/components/task/TaskFilter.vue'
import { LoadTestTask } from '@/types/task'
import * as taskApi from '@/api/task'

const router = useRouter()

// 数据状态
const tasks = ref<LoadTestTask[]>([])
const loading = ref(false)

// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 获取任务列表
const fetchTasks = async () => {
  loading.value = true
  try {
    const response = await taskApi.getAllTasks(
      pagination.value.currentPage - 1,
      pagination.value.pageSize
    )
    // 模拟分页数据
    tasks.value = response.data.content || []
    pagination.value.total = response.data.totalElements || 0
  } catch (error) {
    ElMessage.error('获取任务列表失败')
  } finally {
    loading.value = false
  }
}

// 状态标签类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'COMPLETED': return 'success'
    case 'RUNNING': return 'primary'
    case 'PENDING': return 'info'
    case 'READY': return 'warning'
    case 'PAUSED': return 'warning'
    case 'FAILED': return 'danger'
    case 'CANCELLED': return 'info'
    default: return 'info'
  }
}

// 优先级标签类型
const getPriorityType = (priority: number) => {
  if (priority >= 4) return 'danger'
  if (priority >= 3) return 'warning'
  return 'success'
}

// 进度条状态
const getProgressStatus = (status: string) => {
  switch (status) {
    case 'COMPLETED': return 'success'
    case 'FAILED': return 'exception'
    default: return ''
  }
}

// 处理创建任务按钮点击
const handleCreateTask = () => {
  router.push('/tasks/wizard')
}

// 处理查看任务详情
const handleView = (task: LoadTestTask) => {
  router.push(`/tasks/detail/${task.id}`)
}

// 处理编辑任务
const handleEdit = (task: LoadTestTask) => {
  router.push(`/tasks/edit/${task.id}`)
}

// 处理开始任务
const handleStart = (task: LoadTestTask) => {
  ElMessageBox.confirm(`确定要开始执行任务 "${task.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await taskApi.startTask(task.id!, '当前用户')
      ElMessage.success('任务开始成功')
      fetchTasks()
    } catch (error) {
      ElMessage.error('任务开始失败')
    }
  })
}

// 处理暂停任务
const handlePause = (task: LoadTestTask) => {
  ElMessageBox.confirm(`确定要暂停任务 "${task.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await taskApi.pauseTask(task.id!)
      ElMessage.success('任务已暂停')
      fetchTasks()
    } catch (error) {
      ElMessage.error('任务暂停失败')
    }
  })
}

// 处理恢复任务
const handleResume = (task: LoadTestTask) => {
  ElMessageBox.confirm(`确定要恢复任务 "${task.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await taskApi.resumeTask(task.id!)
      ElMessage.success('任务已恢复')
      fetchTasks()
    } catch (error) {
      ElMessage.error('任务恢复失败')
    }
  })
}

// 处理停止任务
const handleStop = (task: LoadTestTask) => {
  ElMessageBox.prompt(`请输入停止任务 "${task.name}" 的原因`, '停止任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async ({ value }) => {
    try {
      await taskApi.stopTask(task.id!, value)
      ElMessage.success('任务已停止')
      fetchTasks()
    } catch (error) {
      ElMessage.error('任务停止失败')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 处理删除任务
const handleDelete = (task: LoadTestTask) => {
  ElMessageBox.confirm(`确定要删除任务 "${task.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await taskApi.deleteTask(task.id!)
      ElMessage.success('任务删除成功')
      fetchTasks()
    } catch (error) {
      ElMessage.error('任务删除失败')
    }
  })
}

// 处理过滤条件变化
const handleFilterChange = (filters: any) => {
  // 实现过滤逻辑
  console.log('过滤条件:', filters)
  fetchTasks()
}

// 处理分页大小变化
const handleSizeChange = (val: number) => {
  pagination.value.pageSize = val
  fetchTasks()
}

// 处理当前页变化
const handleCurrentChange = (val: number) => {
  pagination.value.currentPage = val
  fetchTasks()
}

// 组件挂载时获取数据
onMounted(() => {
  fetchTasks()
})
</script>

<style scoped>
.task-list {
  padding: 20px;
}

.task-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.task-list-header h2 {
  font-size: 24px;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.task-list-filters {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>