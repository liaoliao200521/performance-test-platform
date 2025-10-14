<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h2>仪表板</h2>
    </div>
    
    <div class="dashboard-content">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #409eff;">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ statistics.requirementsCount || 24 }}</div>
                <div class="stat-label">压测需求</div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #67c23a;">
                <el-icon><List /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ statistics.tasksCount || 18 }}</div>
                <div class="stat-label">压测任务</div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #e6a23c;">
                <el-icon><Setting /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ statistics.scenarioConfigsCount || 12 }}</div>
                <div class="stat-label">场景配置</div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #f56c6c;">
                <el-icon><Folder /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ statistics.projectsCount || 5 }}</div>
                <div class="stat-label">项目</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="16">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>最近任务</span>
              </div>
            </template>
            <el-table :data="recentTasks" style="width: 100%">
              <el-table-column prop="name" label="任务名称" />
              <el-table-column prop="status" label="状态">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="executor" label="执行人" />
              <el-table-column prop="plannedStartTime" label="计划开始时间" />
              <el-table-column prop="progressPercentage" label="进度">
                <template #default="scope">
                  <el-progress :percentage="scope.row.progressPercentage" :status="getProgressStatus(scope.row.status)" />
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>测试场景统计</span>
              </div>
            </template>
            <div class="chart-container">
              <div v-if="statistics.testScenariosCount !== undefined" class="scenario-stats">
                <div class="stat-item">
                  <div class="stat-value">{{ statistics.testScenariosCount }}</div>
                  <div class="stat-label">测试场景总数</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ statistics.enabledTestScenariosCount }}</div>
                  <div class="stat-label">启用场景数</div>
                </div>
              </div>
              <div v-else class="chart-placeholder">
                <p>暂无测试场景数据</p>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Document, List, Setting, Folder } from '@element-plus/icons-vue'
import * as scenarioApi from '@/api/scenario'

// 统计数据
const statistics = ref({
  requirementsCount: 24,
  tasksCount: 18,
  scenarioConfigsCount: 12,
  projectsCount: 5,
  testScenariosCount: undefined as number | undefined,
  enabledTestScenariosCount: undefined as number | undefined
})

// 模拟数据
const recentTasks = ref([
  {
    id: 1,
    name: '用户登录接口压测',
    status: 'COMPLETED',
    executor: '张三',
    plannedStartTime: '2025-10-01 09:00',
    progressPercentage: 100
  },
  {
    id: 2,
    name: '订单支付接口压测',
    status: 'RUNNING',
    executor: '李四',
    plannedStartTime: '2025-10-05 14:00',
    progressPercentage: 65
  },
  {
    id: 3,
    name: '商品查询接口压测',
    status: 'PENDING',
    executor: '王五',
    plannedStartTime: '2025-10-10 10:00',
    progressPercentage: 0
  },
  {
    id: 4,
    name: '购物车接口压测',
    status: 'FAILED',
    executor: '赵六',
    plannedStartTime: '2025-09-28 11:00',
    progressPercentage: 30
  }
])

// 获取统计数据
const fetchStatistics = async () => {
  try {
    console.log('开始获取测试场景统计数据...')
    const response = await scenarioApi.getTestScenarioStatistics()
    console.log('测试场景统计数据响应:', response)
    if (response && response.data) {
      const data = response.data as any
      statistics.value.testScenariosCount = data.totalScenarios !== undefined ? data.totalScenarios : 0
      statistics.value.enabledTestScenariosCount = data.enabledScenarios !== undefined ? data.enabledScenarios : 0
      console.log('更新后的统计数据:', statistics.value)
    } else {
      console.warn('未获取到有效的测试场景统计数据')
      // 设置默认值
      statistics.value.testScenariosCount = 0
      statistics.value.enabledTestScenariosCount = 0
    }
  } catch (error: any) {
    console.error('获取统计信息失败:', error)
    // 设置默认值
    statistics.value.testScenariosCount = 0
    statistics.value.enabledTestScenariosCount = 0
  }
}

const getStatusType = (status: string) => {
  switch (status) {
    case 'COMPLETED': return 'success'
    case 'RUNNING': return 'primary'
    case 'PENDING': return 'info'
    case 'FAILED': return 'danger'
    default: return 'info'
  }
}

const getProgressStatus = (status: string) => {
  switch (status) {
    case 'COMPLETED': return 'success'
    case 'FAILED': return 'exception'
    default: return ''
  }
}

// 组件挂载时获取数据
onMounted(() => {
  fetchStatistics()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.dashboard-header {
  margin-bottom: 20px;
}

.dashboard-header h2 {
  font-size: 24px;
  color: #333;
}

.stat-card {
  height: 120px;
}

.stat-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-icon .el-icon {
  font-size: 30px;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.chart-container {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-placeholder {
  text-align: center;
  color: #999;
}

.scenario-stats {
  display: flex;
  justify-content: space-around;
  width: 100%;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>