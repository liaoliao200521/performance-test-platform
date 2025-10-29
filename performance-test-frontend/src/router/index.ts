import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import Dashboard from '@/views/dashboard/Dashboard.vue'
import TaskList from '@/views/task/TaskList.vue'
// 删除了 TaskForm 导入
import TaskWizard from '@/views/task/TaskWizard.vue'
import TaskDetail from '@/views/task/TaskDetail.vue'
import RequirementList from '@/views/requirement/RequirementList.vue'
import RequirementForm from '@/views/requirement/RequirementForm.vue'
import ScenarioList from '@/views/scenario/ScenarioList.vue'
// 删除了 ScenarioForm 导入
import ScenarioDetail from '@/views/scenario/ScenarioDetail.vue'
import ScenarioConfigWizard from '@/views/scenario/ScenarioConfigWizard.vue'
import ProjectList from '@/views/project/ProjectList.vue'
import ProjectForm from '@/views/project/ProjectForm.vue'
import Test from '@/views/Test.vue'
import TestPlanList from '@/views/test/TestPlanList.vue'
import TestPlanForm from '@/views/test/TestPlanForm.vue'
import TestPlanDetail from '@/views/test/TestPlanDetail.vue'
// 只保留新的测试场景组件
import TestScenarioList from '@/views/scenario/TestScenarioList.vue'
import TestScenarioForm from '@/views/scenario/TestScenarioForm.vue'
import TestScenarioDetail from '@/views/scenario/TestScenarioDetail.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'Dashboard',
    component: Dashboard
  },
  {
    path: '/test',
    name: 'Test',
    component: Test
  },
  {
    path: '/tasks',
    name: 'TaskList',
    component: TaskList
  },
  // 删除了 /tasks/create 路由
  {
    path: '/tasks/wizard',
    name: 'TaskWizard',
    component: TaskWizard
  },
  // 修改了 /tasks/edit/:id 路由，使用 TaskWizard 代替 TaskForm
  {
    path: '/tasks/edit/:id',
    name: 'TaskEdit',
    component: TaskWizard,
    props: true
  },
  {
    path: '/tasks/detail/:id',
    name: 'TaskDetail',
    component: TaskDetail,
    props: true
  },
  {
    path: '/requirements',
    name: 'RequirementList',
    component: RequirementList
  },
  {
    path: '/requirements/create',
    name: 'RequirementCreate',
    component: RequirementForm
  },
  {
    path: '/requirements/edit/:id',
    name: 'RequirementEdit',
    component: RequirementForm,
    props: true
  },
  {
    path: '/scenarios',
    name: 'ScenarioList',
    component: ScenarioList
  },
  // 删除了 /scenarios/create 路由
  {
    path: '/scenarios/edit/:id',
    name: 'ScenarioEdit',
    // 修改了 /scenarios/edit/:id 路由，使用 ScenarioConfigWizard 代替 ScenarioForm
    component: ScenarioConfigWizard,
    props: true
  },
  {
    path: '/scenarios/detail/:id',
    name: 'ScenarioDetail',
    component: ScenarioDetail,
    props: true
  },
  {
    path: '/scenarios/wizard',
    name: 'ScenarioConfigWizard',
    component: ScenarioConfigWizard
  },
  {
    path: '/scenarios/wizard/:id',
    name: 'ScenarioConfigWizardEdit',
    component: ScenarioConfigWizard,
    props: true
  },
  {
    path: '/projects',
    name: 'ProjectList',
    component: ProjectList
  },
  {
    path: '/projects/create',
    name: 'ProjectCreate',
    component: ProjectForm
  },
  {
    path: '/projects/edit/:id',
    name: 'ProjectEdit',
    component: ProjectForm,
    props: true
  },
  {
    path: '/test-plans',
    name: 'TestPlanList',
    component: TestPlanList
  },
  {
    path: '/test-plans/create',
    name: 'TestPlanCreate',
    component: TestPlanForm
  },
  {
    path: '/test-plans/edit/:id',
    name: 'TestPlanEdit',
    component: TestPlanForm,
    props: true
  },
  {
    path: '/test-plans/detail/:id',
    name: 'TestPlanDetail',
    component: TestPlanDetail,
    props: true
  },
  // 只保留新的测试场景路由
  {
    path: '/test-scenarios',
    name: 'TestScenarioList',
    component: TestScenarioList
  },
  {
    path: '/test-scenarios/create',
    name: 'TestScenarioCreate',
    component: TestScenarioForm
  },
  {
    path: '/test-scenarios/edit/:id',
    name: 'TestScenarioEdit',
    component: TestScenarioForm,
    props: true
  },
  {
    path: '/test-scenarios/detail/:id',
    name: 'TestScenarioDetail',
    component: TestScenarioDetail,
    props: true
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router