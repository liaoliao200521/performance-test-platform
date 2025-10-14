<template>
  <div class="sidebar">
    <el-menu
      :default-active="activeIndex"
      class="el-menu-vertical"
      @select="handleSelect"
      router
    >
      <el-menu-item index="/">
        <el-icon><House /></el-icon>
        <span>仪表板</span>
      </el-menu-item>
      <el-menu-item index="/requirements">
        <el-icon><Document /></el-icon>
        <span>压测需求</span>
      </el-menu-item>
      <el-menu-item index="/tasks">
        <el-icon><List /></el-icon>
        <span>压测任务</span>
      </el-menu-item>
      <el-menu-item index="/scenarios">
        <el-icon><Setting /></el-icon>
        <span>场景配置</span>
      </el-menu-item>
      <!-- 只保留一个测试场景菜单项 -->
      <el-menu-item index="/test-scenarios">
        <el-icon><Collection /></el-icon>
        <span>测试场景</span>
      </el-menu-item>
      <el-menu-item index="/test-plans">
        <el-icon><DataAnalysis /></el-icon>
        <span>压测计划</span>
      </el-menu-item>
      <el-menu-item index="/projects">
        <el-icon><Folder /></el-icon>
        <span>项目管理</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import { House, Document, List, Setting, Folder, DataAnalysis, Collection } from '@element-plus/icons-vue'

const route = useRoute()
const activeIndex = ref(route.path)

const handleSelect = (key: string) => {
  activeIndex.value = key
}
</script>

<style scoped>
.sidebar {
  height: 100%;
}

.el-menu-vertical {
  height: 100%;
  border-right: none;
}

.el-menu-item {
  height: 50px;
  line-height: 50px;
}

.el-menu-item.is-active {
  background-color: #ecf5ff;
  color: #409eff;
}
</style>