<template>
  <div class="test-plan-form">
    <div class="form-header">
      <h2>{{ isEdit ? '编辑压测计划' : '创建压测计划' }}</h2>
      <el-button @click="handleCancel">返回</el-button>
    </div>
    
    <el-form
      ref="formRef"
      :model="testPlanForm"
      :rules="formRules"
      label-width="120px"
      v-loading="loading"
    >
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="计划名称" prop="name">
                <el-input v-model="testPlanForm.name" placeholder="请输入计划名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="所属项目" prop="projectId">
                <el-select v-model="testPlanForm.projectId" placeholder="请选择项目" style="width: 100%;" @change="handleProjectChange">
                  <el-option 
                    v-for="project in projects" 
                    :key="project.id" 
                    :label="project.name" 
                    :value="project.id" 
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="监控URL" prop="monitorUrl">
                <el-input v-model="testPlanForm.monitorUrl" placeholder="请输入监控URL" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="测试场景" prop="scenarioId">
                <el-select v-model="testPlanForm.scenarioId" placeholder="请选择测试场景" style="width: 100%;" @change="handleScenarioChange">
                  <el-option 
                    v-for="scenario in filteredTestScenarios" 
                    :key="scenario.id" 
                    :label="scenario.name" 
                    :value="scenario.id" 
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="场景配置" prop="scenarioConfigId">
                <el-select v-model="testPlanForm.scenarioConfigId" placeholder="请选择场景配置" style="width: 100%;">
                  <el-option 
                    v-for="config in filteredScenarioConfigs" 
                    :key="config.id" 
                    :label="config.name" 
                    :value="config.id" 
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="执行人" prop="executor">
                <el-input v-model="testPlanForm.executor" placeholder="请输入执行人" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="测试目的" prop="testPurpose">
            <el-input
              v-model="testPlanForm.testPurpose"
              type="textarea"
              :rows="3"
              placeholder="请输入测试目的"
            />
          </el-form-item>
          
          <el-form-item label="描述" prop="description">
            <el-input
              v-model="testPlanForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入描述"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="环境信息" name="environment">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="部门" prop="department">
                <el-input v-model="testPlanForm.department" placeholder="请输入部门" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="涉及服务" prop="serviceIds">
                <el-input
                  v-model="testPlanForm.serviceIds"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入涉及的服务ID，多个用逗号分隔"
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="机器数量" prop="machineCount">
                <el-input-number v-model="testPlanForm.machineCount" :min="1" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="机器型号" prop="machineModel">
                <el-input v-model="testPlanForm.machineModel" placeholder="请输入机器型号" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="测试时间" prop="testTime">
            <el-date-picker
              v-model="testPlanForm.testTime"
              type="datetime"
              placeholder="请选择测试时间"
              style="width: 100%;"
            />
          </el-form-item>
          
          <el-form-item label="参与人员" prop="participants">
            <el-input
              v-model="testPlanForm.participants"
              type="textarea"
              :rows="3"
              placeholder="请输入参与人员，多个用逗号分隔"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="通知配置" name="notification">
          <el-form-item label="通知方式" prop="notificationMethod">
            <el-select v-model="testPlanForm.notificationMethod" placeholder="请选择通知方式" style="width: 100%;">
              <el-option label="无" value="NONE" />
              <el-option label="邮件" value="EMAIL" />
              <el-option label="短信" value="SMS" />
              <el-option label="微信" value="WECHAT" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="通知内容" prop="notificationContent">
            <el-input
              v-model="testPlanForm.notificationContent"
              type="textarea"
              :rows="4"
              placeholder="请输入通知内容"
            />
          </el-form-item>
        </el-tab-pane>
        
        <!-- 风险管理标签页 -->
        <el-tab-pane label="风险管理" name="riskManagement">
          <el-card class="risk-card">
            <div slot="header" class="clearfix">
              <span>风险评估</span>
              <el-button style="float: right; padding: 3px 0" type="text" @click="addRiskAssessment">添加风险评估</el-button>
            </div>
            <div v-for="(risk, index) in testPlanForm.riskAssessments" :key="index" class="risk-item">
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="风险名称" :prop="`riskAssessments.${index}.riskName`" :rules="{ required: true, message: '请输入风险名称', trigger: 'blur' }">
                    <el-input v-model="risk.riskName" placeholder="请输入风险名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="风险等级" :prop="`riskAssessments.${index}.riskLevel`" :rules="{ required: true, message: '请选择风险等级', trigger: 'change' }">
                    <el-select v-model="risk.riskLevel" placeholder="请选择风险等级" style="width: 100%;">
                      <el-option label="低" value="LOW" />
                      <el-option label="中" value="MEDIUM" />
                      <el-option label="高" value="HIGH" />
                      <el-option label="严重" value="CRITICAL" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item>
                    <el-button type="danger" @click="removeRiskAssessment(index)">删除</el-button>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="24">
                  <el-form-item label="风险描述" :prop="`riskAssessments.${index}.description`">
                    <el-input v-model="risk.description" type="textarea" :rows="2" placeholder="请输入风险描述" />
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
          </el-card>
          
          <el-card class="rollback-card" style="margin-top: 20px;">
            <div slot="header" class="clearfix">
              <span>回滚方案</span>
            </div>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="方案名称" prop="rollbackPlan.planName">
                  <el-input v-model="(testPlanForm.rollbackPlan as RollbackPlan).planName" placeholder="请输入方案名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="负责人" prop="rollbackPlan.responsiblePerson">
                  <el-input v-model="(testPlanForm.rollbackPlan as RollbackPlan).responsiblePerson" placeholder="请输入负责人" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="触发条件" prop="rollbackPlan.triggerConditions">
              <el-input v-model="(testPlanForm.rollbackPlan as RollbackPlan).triggerConditions" type="textarea" :rows="2" placeholder="请输入触发条件" />
            </el-form-item>
            <el-form-item label="回滚步骤" prop="rollbackPlan.rollbackSteps">
              <el-input v-model="(testPlanForm.rollbackPlan as RollbackPlan).rollbackSteps" type="textarea" :rows="3" placeholder="请输入回滚步骤" />
            </el-form-item>
          </el-card>
        </el-tab-pane>
        
        <!-- 审批流程标签页 -->
        <el-tab-pane label="审批流程" name="approval">
          <el-card class="approval-card">
            <div slot="header" class="clearfix">
              <span>审批流程</span>
              <el-button style="float: right; padding: 3px 0" type="text" @click="addApprovalStep">添加审批节点</el-button>
            </div>
            <div v-for="(step, index) in testPlanForm.approvalProcesses && testPlanForm.approvalProcesses.length > 0 ? testPlanForm.approvalProcesses[0].approvalSteps || [] : []" :key="index" class="approval-step">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-form-item :label="`节点${index+1}名称`" :prop="`approvalProcesses.0.approvalSteps.${index}.stepName`" :rules="{ required: true, message: '请输入节点名称', trigger: 'blur' }">
                    <el-input v-model="step.stepName" placeholder="请输入节点名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="审批人" :prop="`approvalProcesses.0.approvalSteps.${index}.approver`" :rules="{ required: true, message: '请输入审批人', trigger: 'blur' }">
                    <el-input v-model="step.approver" placeholder="请输入审批人" />
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="审批角色" :prop="`approvalProcesses.0.approvalSteps.${index}.approverRole`">
                    <el-input v-model="step.approverRole" placeholder="请输入审批角色" />
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item>
                    <el-button type="danger" @click="removeApprovalStep(index)">删除</el-button>
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
          </el-card>
        </el-tab-pane>
      </el-tabs>
      
      <el-form-item>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">保存</el-button>
        <el-button @click="handleCancel">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { TestPlan, TestStatus, NotificationMethod, RiskAssessment, RollbackPlan, ApprovalProcess, ApprovalStep, RiskLevel, ApprovalType } from '@/types/test'
import * as testApi from '@/api/test'
import * as projectApi from '@/api/project'
import * as scenarioApi from '@/api/scenario'

const route = useRoute()
const router = useRouter()

// 表单引用
const formRef = ref<FormInstance>()

// 活动标签页
const activeTab = ref('basic')

// 是否为编辑模式
const isEdit = ref(false)
const testPlanId = ref<number | null>(null)

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 下拉选项数据
const projects = ref<{id: number, name: string}[]>([])
const testScenarios = ref<{id: number, name: string}[]>([])
const scenarioConfigs = ref<{id: number, name: string, scenarioId?: number}[]>([])

// 过滤后的测试场景（根据选择的项目过滤）
const filteredTestScenarios = computed(() => {
  if (!testPlanForm.projectId) {
    return testScenarios.value
  }
  // 这里假设测试场景与项目关联，需要根据实际情况调整过滤逻辑
  return testScenarios.value
})

// 过滤后的场景配置（根据选择的测试场景过滤）
const filteredScenarioConfigs = computed(() => {
  if (!testPlanForm.scenarioId) {
    // 如果没有选择测试场景，但是选择了项目，则根据项目过滤场景配置
    if (testPlanForm.projectId) {
      // 这里假设场景配置与项目关联，需要根据实际情况调整过滤逻辑
      return scenarioConfigs.value
    }
    return scenarioConfigs.value
  }
  return scenarioConfigs.value.filter(config => config.scenarioId === testPlanForm.scenarioId)
})

// 表单数据
const testPlanForm = reactive<TestPlan>({
  name: '',
  monitorUrl: '',
  testPurpose: '',
  executor: '',
  description: '',
  machineCount: 1,
  machineModel: '',
  department: '',
  participants: '',
  notificationContent: '',
  notificationMethod: NotificationMethod.NONE,
  status: TestStatus.CREATED,
  riskAssessments: [],
  rollbackPlan: {
    planName: '',
    responsiblePerson: '',
    triggerConditions: '',
    rollbackSteps: ''
  },
  approvalProcesses: [{
    processName: '压测计划审批',
    approvalType: ApprovalType.TEST_PLAN,
    applicant: '',
    approvalSteps: []
  }]
})

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  monitorUrl: [{ required: true, message: '请输入监控URL', trigger: 'blur' }]
})

// 处理项目变化
const handleProjectChange = (projectId: number) => {
  // 当项目变化时，清空已选择的测试场景和场景配置
  testPlanForm.scenarioId = undefined
  testPlanForm.scenarioConfigId = undefined
  // 使用projectId参数来执行过滤逻辑
  console.log('Project changed to:', projectId)
}

// 处理测试场景变化
const handleScenarioChange = (scenarioId: number) => {
  // 当测试场景变化时，清空已选择的场景配置
  testPlanForm.scenarioConfigId = undefined
  // 使用scenarioId参数来执行过滤逻辑
  console.log('Scenario changed to:', scenarioId)
}

// 获取项目列表
const fetchProjects = async () => {
  try {
    const response = await projectApi.getAllProjects()
    projects.value = response.data.map((project: any) => ({
      id: project.id,
      name: project.name
    }))
  } catch (error) {
    ElMessage.error('获取项目列表失败')
  }
}

// 获取测试场景列表
const fetchTestScenarios = async () => {
  try {
    const response = await scenarioApi.getAllTestScenarios()
    testScenarios.value = response.data.map((scenario: any) => ({
      id: scenario.id,
      name: scenario.name
    }))
  } catch (error) {
    ElMessage.error('获取测试场景列表失败')
  }
}

// 获取场景配置列表
const fetchScenarioConfigs = async () => {
  try {
    const response = await scenarioApi.getScenarioConfigs()
    scenarioConfigs.value = response.data.content.map((config: any) => ({
      id: config.id,
      name: config.name,
      scenarioId: config.scenarioId
    }))
  } catch (error) {
    ElMessage.error('获取场景配置列表失败')
  }
}

// 添加风险评估
const addRiskAssessment = () => {
  if (!testPlanForm.riskAssessments) {
    testPlanForm.riskAssessments = []
  }
  testPlanForm.riskAssessments.push({
    riskName: '',
    riskLevel: RiskLevel.MEDIUM
  } as RiskAssessment)
}

// 删除风险评估
const removeRiskAssessment = (index: number) => {
  if (testPlanForm.riskAssessments) {
    testPlanForm.riskAssessments.splice(index, 1)
  }
}

// 添加审批节点
const addApprovalStep = () => {
  // 确保approvalProcesses存在且为数组
  if (!testPlanForm.approvalProcesses) {
    testPlanForm.approvalProcesses = []
  }
  
  // 确保至少有一个审批流程对象
  if (testPlanForm.approvalProcesses.length === 0) {
    testPlanForm.approvalProcesses.push({
      processName: '压测计划审批',
      approvalType: ApprovalType.TEST_PLAN,
      applicant: '',
      approvalSteps: []
    } as ApprovalProcess)
  }
  
  // 确保approvalSteps存在且为数组
  const approvalProcess = testPlanForm.approvalProcesses[0];
  if (!approvalProcess.approvalSteps) {
    approvalProcess.approvalSteps = []
  }
  
  approvalProcess.approvalSteps.push({
    stepName: '',
    approver: '',
    stepOrder: (approvalProcess.approvalSteps.length + 1)
  } as ApprovalStep)
}

// 删除审批节点
const removeApprovalStep = (index: number) => {
  // 确保数据结构存在
  if (testPlanForm.approvalProcesses && testPlanForm.approvalProcesses.length > 0) {
    const approvalProcess = testPlanForm.approvalProcesses[0];
    if (approvalProcess.approvalSteps && Array.isArray(approvalProcess.approvalSteps)) {
      approvalProcess.approvalSteps.splice(index, 1)
      // 重新排序
      approvalProcess.approvalSteps.forEach((step, i) => {
        step.stepOrder = i + 1
      })
    }
  }
}

// 获取测试计划详情（编辑模式）
const fetchTestPlanDetail = async (id: number) => {
  loading.value = true
  try {
    const response = await testApi.getTestPlanById(id)
    Object.assign(testPlanForm, response.data)
    
    // 确保必要的嵌套对象存在
    if (!testPlanForm.riskAssessments) {
      testPlanForm.riskAssessments = []
    }
    
    if (!testPlanForm.rollbackPlan) {
      testPlanForm.rollbackPlan = {
        planName: '',
        responsiblePerson: '',
        triggerConditions: '',
        rollbackSteps: ''
      } as RollbackPlan
    }
    
    if (!testPlanForm.approvalProcesses || testPlanForm.approvalProcesses.length === 0) {
      testPlanForm.approvalProcesses = [{
        processName: '压测计划审批',
        approvalType: ApprovalType.TEST_PLAN,
        applicant: '',
        approvalSteps: []
      } as ApprovalProcess]
    }
  } catch (error) {
    ElMessage.error('获取测试计划详情失败')
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value && testPlanId.value) {
          await testApi.updateTestPlan(testPlanId.value, testPlanForm)
          ElMessage.success('测试计划更新成功')
        } else {
          await testApi.createTestPlan(testPlanForm)
          ElMessage.success('测试计划创建成功')
        }
        router.push('/test-plans')
      } catch (error) {
        ElMessage.error(isEdit.value ? '测试计划更新失败' : '测试计划创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 取消操作
const handleCancel = () => {
  router.push('/test-plans')
}

// 组件挂载时初始化数据
onMounted(() => {
  // 获取下拉选项数据
  fetchProjects()
  fetchTestScenarios()
  fetchScenarioConfigs()
  
  // 检查是否为编辑模式
  if (route.params.id) {
    isEdit.value = true
    testPlanId.value = Number(route.params.id)
    fetchTestPlanDetail(testPlanId.value)
  }
})
</script>

<style scoped>
.test-plan-form {
  padding: 20px;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.form-header h2 {
  font-size: 24px;
  color: #333;
}

.risk-item, .approval-step {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 15px;
  margin-bottom: 15px;
}

.risk-card, .rollback-card, .approval-card {
  margin-bottom: 20px;
}
</style>