<template>
  <div class="test-scenario-filter">
    <el-form :model="filterForm" label-width="80px" inline>
      <el-form-item label="场景名称">
        <el-input v-model="filterForm.name" placeholder="请输入场景名称" />
      </el-form-item>
      <el-form-item label="归属项目">
        <el-select v-model="filterForm.projectId" placeholder="请选择项目" clearable>
          <el-option
            v-for="project in projects || []"
            :key="project?.id || ''"
            :label="project?.name || ''"
            :value="project?.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="分类">
        <el-input v-model="filterForm.category" placeholder="请输入分类" />
      </el-form-item>
      <el-form-item label="风险等级">
        <el-select v-model="filterForm.riskLevel" placeholder="请选择风险等级" clearable>
          <el-option label="低" value="LOW" />
          <el-option label="中" value="MEDIUM" />
          <el-option label="高" value="HIGH" />
          <el-option label="严重" value="CRITICAL" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filterForm.enabled" placeholder="请选择状态" clearable>
          <el-option label="启用" :value="true" />
          <el-option label="禁用" :value="false" />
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
import { reactive, watch } from 'vue'

const props = defineProps<{
  projects: any[]
  filters: {
    name: string
    projectId: number | undefined
    category: string
    riskLevel: string
    enabled: boolean | undefined
  }
}>()

const filterForm = reactive({
  name: '',
  projectId: undefined as number | undefined,
  category: '',
  riskLevel: '',
  enabled: undefined as boolean | undefined
})

// 监听props变化，更新表单
watch(
  () => props.filters,
  (newFilters) => {
    if (newFilters) {
      filterForm.name = newFilters.name || ''
      filterForm.projectId = newFilters.projectId
      filterForm.category = newFilters.category || ''
      filterForm.riskLevel = newFilters.riskLevel || ''
      filterForm.enabled = newFilters.enabled
    }
  },
  { immediate: true }
)

const emit = defineEmits<{
  (e: 'search'): void
  (e: 'reset'): void
}>()

const handleSearch = () => {
  emit('search')
}

const handleReset = () => {
  filterForm.name = ''
  filterForm.projectId = undefined
  filterForm.category = ''
  filterForm.riskLevel = ''
  filterForm.enabled = undefined
  emit('reset')
}
</script>

<style scoped>
.test-scenario-filter {
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
  margin-bottom: 20px;
}

.el-form-item {
  margin-right: 20px;
}
</style>