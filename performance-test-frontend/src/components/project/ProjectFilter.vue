<template>
  <div class="project-filter">
    <el-form :model="filterForm" label-width="80px" inline>
      <el-form-item label="项目名称">
        <el-input v-model="filterForm.name" placeholder="请输入项目名称" />
      </el-form-item>
      <el-form-item label="项目状态">
        <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
          <el-option label="活跃" value="ACTIVE" />
          <el-option label="非活跃" value="INACTIVE" />
          <el-option label="已归档" value="ARCHIVED" />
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
  status: ''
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
  emit('filterChange', { ...filterForm })
}
</script>

<style scoped>
.project-filter {
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.el-form-item {
  margin-right: 20px;
}
</style>