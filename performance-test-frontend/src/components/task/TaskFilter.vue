<template>
  <div class="task-filter">
    <el-form :model="filterForm" label-width="80px" inline>
      <el-form-item label="任务名称">
        <el-input v-model="filterForm.name" placeholder="请输入任务名称" />
      </el-form-item>
      <el-form-item label="任务状态">
        <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
          <el-option label="待执行" value="PENDING" />
          <el-option label="就绪" value="READY" />
          <el-option label="执行中" value="RUNNING" />
          <el-option label="已暂停" value="PAUSED" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="执行失败" value="FAILED" />
          <el-option label="已取消" value="CANCELLED" />
          <el-option label="执行超时" value="TIMEOUT" />
        </el-select>
      </el-form-item>
      <el-form-item label="任务类型">
        <el-select v-model="filterForm.type" placeholder="请选择类型" clearable>
          <el-option label="性能测试" value="PERFORMANCE_TEST" />
          <el-option label="负载测试" value="LOAD_TEST" />
          <el-option label="压力测试" value="STRESS_TEST" />
          <el-option label="稳定性测试" value="STABILITY_TEST" />
          <el-option label="容量测试" value="CAPACITY_TEST" />
          <el-option label="基准测试" value="BASELINE_TEST" />
        </el-select>
      </el-form-item>
      <el-form-item label="优先级">
        <el-select v-model="filterForm.priority" placeholder="请选择优先级" clearable>
          <el-option label="高(4-5)" value="high" />
          <el-option label="中(3)" value="medium" />
          <el-option label="低(1-2)" value="low" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'

const filterForm = reactive({
  name: '',
  status: '',
  type: '',
  priority: ''
})

const emit = defineEmits<{
  (e: 'filterChange', filters: any): void
}>()

const handleSearch = () => {
  emit('filterChange', { ...filterForm })
}

const handleReset = () => {
  filterForm.name = ''
  filterForm.status = ''
  filterForm.type = ''
  filterForm.priority = ''
  emit('filterChange', { ...filterForm })
}
</script>

<style scoped>
.task-filter {
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.el-form-item {
  margin-right: 20px;
}
</style>