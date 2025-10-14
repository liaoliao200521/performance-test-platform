<template>
  <div class="requirement-filter">
    <el-form :model="filterForm" label-width="80px" inline>
      <el-form-item label="需求名称">
        <el-input v-model="filterForm.name" placeholder="请输入需求名称" />
      </el-form-item>
      <el-form-item label="需求状态">
        <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
          <el-option label="草稿" value="DRAFT" />
          <el-option label="已提交" value="SUBMITTED" />
          <el-option label="审核中" value="UNDER_REVIEW" />
          <el-option label="已批准" value="APPROVED" />
          <el-option label="已拒绝" value="REJECTED" />
          <el-option label="执行中" value="IN_PROGRESS" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
      </el-form-item>
      <el-form-item label="需求类型">
        <el-select v-model="filterForm.type" placeholder="请选择类型" clearable>
          <el-option label="性能测试" value="PERFORMANCE_TEST" />
          <el-option label="负载测试" value="LOAD_TEST" />
          <el-option label="压力测试" value="STRESS_TEST" />
          <el-option label="稳定性测试" value="STABILITY_TEST" />
          <el-option label="容量测试" value="CAPACITY_TEST" />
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
.requirement-filter {
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.el-form-item {
  margin-right: 20px;
}
</style>