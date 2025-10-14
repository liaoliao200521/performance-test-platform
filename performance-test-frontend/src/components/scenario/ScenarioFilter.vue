<template>
  <div class="scenario-filter">
    <el-form :model="filterForm" label-width="80px" inline>
      <el-form-item label="配置名称">
        <el-input v-model="filterForm.name" placeholder="请输入配置名称" />
      </el-form-item>
      <el-form-item label="配置状态">
        <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
          <el-option label="草稿" value="DRAFT" />
          <el-option label="验证中" value="VALIDATING" />
          <el-option label="验证通过" value="VALID" />
          <el-option label="验证失败" value="INVALID" />
          <el-option label="已发布" value="PUBLISHED" />
          <el-option label="已废弃" value="DEPRECATED" />
          <el-option label="已归档" value="ARCHIVED" />
        </el-select>
      </el-form-item>
      <el-form-item label="场景类型">
        <el-select v-model="filterForm.type" placeholder="请选择类型" clearable>
          <el-option label="负载测试" value="LOAD_TEST" />
          <el-option label="压力测试" value="STRESS_TEST" />
          <el-option label="峰值测试" value="SPIKE_TEST" />
          <el-option label="容量测试" value="VOLUME_TEST" />
          <el-option label="持久性测试" value="ENDURANCE_TEST" />
          <el-option label="可扩展性测试" value="SCALABILITY_TEST" />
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
.scenario-filter {
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.el-form-item {
  margin-right: 20px;
}
</style>