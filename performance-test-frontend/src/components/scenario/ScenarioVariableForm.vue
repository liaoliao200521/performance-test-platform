<template>
  <div class="scenario-variable-form">
    <el-form
      ref="formRef"
      :model="variableForm"
      :rules="formRules"
      label-width="120px"
      v-loading="loading"
    >
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="变量名称" prop="name">
                <el-input v-model="variableForm.name" placeholder="请输入变量名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="变量类型" prop="type">
                <el-select v-model="variableForm.type" placeholder="请选择变量类型" style="width: 100%;">
                  <el-option v-for="item in variableTypes" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="数据类型" prop="dataType">
                <el-select v-model="variableForm.dataType" placeholder="请选择数据类型" style="width: 100%;">
                  <el-option v-for="item in dataTypes" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="作用域" prop="scope">
                <el-select v-model="variableForm.scope" placeholder="请选择作用域" style="width: 100%;">
                  <el-option v-for="item in variableScopes" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="必填" prop="isRequired">
                <el-switch v-model="variableForm.isRequired" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="加密存储" prop="isEncrypted">
                <el-switch v-model="variableForm.isEncrypted" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="变量描述" prop="description">
            <el-input
              v-model="variableForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入变量描述"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="默认值" name="default">
          <el-form-item label="默认值" prop="defaultValue">
            <el-input
              v-model="variableForm.defaultValue"
              type="textarea"
              :rows="5"
              placeholder="请输入默认值"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="数据源配置" name="datasource">
          <el-form-item label="数据源类型" prop="dataSourceType">
            <el-select v-model="variableForm.dataSourceType" placeholder="请选择数据源类型" style="width: 100%;">
              <el-option v-for="item in dataSourceTypes" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="数据源配置" prop="dataSourceConfig">
            <el-input
              v-model="variableForm.dataSourceConfig"
              type="textarea"
              :rows="3"
              placeholder="请输入数据源配置（JSON格式）"
            />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="数据文件路径" prop="dataFilePath">
                <el-input v-model="variableForm.dataFilePath" placeholder="请输入数据文件路径" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="CSV列名" prop="csvColumnName">
                <el-input v-model="variableForm.csvColumnName" placeholder="请输入CSV列名" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="SQL查询语句" prop="sqlQuery">
            <el-input
              v-model="variableForm.sqlQuery"
              type="textarea"
              :rows="3"
              placeholder="请输入SQL查询语句"
            />
          </el-form-item>
          
          <el-form-item label="数据共享模式" prop="sharingMode">
            <el-select v-model="variableForm.sharingMode" placeholder="请选择数据共享模式" style="width: 100%;">
              <el-option label="唯一" value="UNIQUE" />
              <el-option label="共享" value="SHARED" />
              <el-option label="随机" value="RANDOM" />
            </el-select>
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="生成规则" name="generation">
          <el-form-item label="生成规则" prop="generationRule">
            <el-input
              v-model="variableForm.generationRule"
              type="textarea"
              :rows="3"
              placeholder="请输入生成规则（JSON格式）"
            />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="最小值" prop="minValue">
                <el-input v-model="variableForm.minValue" placeholder="请输入最小值" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="最大值" prop="maxValue">
                <el-input v-model="variableForm.maxValue" placeholder="请输入最大值" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="正则表达式" prop="pattern">
            <el-input v-model="variableForm.pattern" placeholder="请输入正则表达式模式" />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="格式化规则" prop="format">
                <el-input v-model="variableForm.format" placeholder="请输入格式化规则" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="字符串长度" prop="stringLength">
                <el-input-number v-model="variableForm.stringLength" :min="0" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="前缀" prop="prefix">
                <el-input v-model="variableForm.prefix" placeholder="请输入前缀" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="后缀" prop="suffix">
                <el-input v-model="variableForm.suffix" placeholder="请输入后缀" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="小数位数" prop="decimalPlaces">
            <el-input-number v-model="variableForm.decimalPlaces" :min="0" controls-position="right" style="width: 100%;" />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="更新策略" name="update">
          <el-form-item label="更新策略" prop="updateStrategy">
            <el-select v-model="variableForm.updateStrategy" placeholder="请选择更新策略" style="width: 100%;">
              <el-option v-for="item in updateStrategies" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="更新频率" prop="updateFrequency">
                <el-input-number v-model="variableForm.updateFrequency" :min="0" controls-position="right" style="width: 100%;" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="更新条件" prop="updateCondition">
            <el-input v-model="variableForm.updateCondition" placeholder="请输入更新条件" />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="验证配置" name="validation">
          <el-form-item label="验证规则" prop="validationRules">
            <el-input
              v-model="variableForm.validationRules"
              type="textarea"
              :rows="3"
              placeholder="请输入验证规则（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="允许的值" prop="allowedValues">
            <el-input
              v-model="variableForm.allowedValues"
              type="textarea"
              :rows="3"
              placeholder="请输入允许的值列表（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="禁止的值" prop="forbiddenValues">
            <el-input
              v-model="variableForm.forbiddenValues"
              type="textarea"
              :rows="3"
              placeholder="请输入禁止的值列表（JSON格式）"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="依赖关系" name="dependency">
          <el-form-item label="依赖变量" prop="dependentVariables">
            <el-input
              v-model="variableForm.dependentVariables"
              type="textarea"
              :rows="3"
              placeholder="请输入依赖变量（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="依赖表达式" prop="dependencyExpression">
            <el-input
              v-model="variableForm.dependencyExpression"
              type="textarea"
              :rows="3"
              placeholder="请输入依赖表达式"
            />
          </el-form-item>
        </el-tab-pane>
        
        <el-tab-pane label="扩展属性" name="extension">
          <el-form-item label="自定义属性" prop="customProperties">
            <el-input
              v-model="variableForm.customProperties"
              type="textarea"
              :rows="3"
              placeholder="请输入自定义属性（JSON格式）"
            />
          </el-form-item>
          
          <el-form-item label="标签" prop="tags">
            <el-input v-model="variableForm.tags" placeholder="请输入标签（逗号分隔）" />
          </el-form-item>
          
          <el-form-item label="备注" prop="notes">
            <el-input
              v-model="variableForm.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入备注"
            />
          </el-form-item>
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
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { ScenarioVariable, VariableType, DataType, VariableScope, DataSourceType, UpdateStrategy } from '@/types/scenario'
import * as scenarioApi from '@/api/scenario'

const props = defineProps<{
  variable?: ScenarioVariable | null
  scenarioConfigId: number
}>()

const emit = defineEmits<{
  (e: 'save-success'): void
  (e: 'cancel'): void
}>()

// 表单引用
const formRef = ref<FormInstance>()

// 活动标签页
const activeTab = ref('basic')

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 表单数据
const variableForm = reactive<ScenarioVariable>({
  scenarioConfigId: 0,
  name: '',
  type: VariableType.CONSTANT,
  dataType: DataType.STRING,
  scope: VariableScope.GLOBAL,
  isRequired: false,
  isEncrypted: false,
  sharingMode: 'UNIQUE',
  updateStrategy: UpdateStrategy.ONCE
})

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入变量名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择变量类型', trigger: 'change' }],
  dataType: [{ required: true, message: '请选择数据类型', trigger: 'change' }],
  scope: [{ required: true, message: '请选择作用域', trigger: 'change' }]
})

// 变量类型选项
const variableTypes = [
  { value: VariableType.CONSTANT, label: '常量' },
  { value: VariableType.PARAMETER, label: '参数' },
  { value: VariableType.ENVIRONMENT, label: '环境变量' },
  { value: VariableType.RANDOM, label: '随机值' },
  { value: VariableType.COUNTER, label: '计数器' },
  { value: VariableType.UUID, label: 'UUID' },
  { value: VariableType.TIMESTAMP, label: '时间戳' },
  { value: VariableType.FILE_DATA, label: '文件数据' },
  { value: VariableType.DATABASE_DATA, label: '数据库数据' },
  { value: VariableType.CALCULATED, label: '计算值' },
  { value: VariableType.EXTRACTED, label: '提取值' },
  { value: VariableType.USER_DEFINED, label: '用户定义' },
  { value: VariableType.SYSTEM, label: '系统变量' }
]

// 数据类型选项
const dataTypes = [
  { value: DataType.STRING, label: '字符串' },
  { value: DataType.INTEGER, label: '整数' },
  { value: DataType.LONG, label: '长整数' },
  { value: DataType.DOUBLE, label: '浮点数' },
  { value: DataType.BOOLEAN, label: '布尔值' },
  { value: DataType.DATE, label: '日期' },
  { value: DataType.DATETIME, label: '日期时间' },
  { value: DataType.TIME, label: '时间' },
  { value: DataType.JSON, label: 'JSON对象' },
  { value: DataType.XML, label: 'XML' },
  { value: DataType.BINARY, label: '二进制' },
  { value: DataType.EMAIL, label: '邮箱' },
  { value: DataType.PHONE, label: '电话号码' },
  { value: DataType.URL, label: 'URL地址' },
  { value: DataType.IP, label: 'IP地址' },
  { value: DataType.UUID, label: 'UUID' }
]

// 变量作用域选项
const variableScopes = [
  { value: VariableScope.GLOBAL, label: '全局' },
  { value: VariableScope.SCENARIO, label: '场景' },
  { value: VariableScope.THREAD, label: '线程' },
  { value: VariableScope.ITERATION, label: '迭代' },
  { value: VariableScope.STEP, label: '步骤' }
]

// 数据源类型选项
const dataSourceTypes = [
  { value: DataSourceType.STATIC, label: '静态值' },
  { value: DataSourceType.CSV_FILE, label: 'CSV文件' },
  { value: DataSourceType.EXCEL_FILE, label: 'Excel文件' },
  { value: DataSourceType.JSON_FILE, label: 'JSON文件' },
  { value: DataSourceType.XML_FILE, label: 'XML文件' },
  { value: DataSourceType.DATABASE, label: '数据库' },
  { value: DataSourceType.API_ENDPOINT, label: 'API接口' },
  { value: DataSourceType.RANDOM_GENERATOR, label: '随机生成器' },
  { value: DataSourceType.CUSTOM_FUNCTION, label: '自定义函数' },
  { value: DataSourceType.ENVIRONMENT_VAR, label: '环境变量' }
]

// 更新策略选项
const updateStrategies = [
  { value: UpdateStrategy.ONCE, label: '执行一次' },
  { value: UpdateStrategy.EACH_ITERATION, label: '每次迭代' },
  { value: UpdateStrategy.EACH_REQUEST, label: '每次请求' },
  { value: UpdateStrategy.EACH_THREAD, label: '每个线程' },
  { value: UpdateStrategy.EACH_USER, label: '每个用户' },
  { value: UpdateStrategy.CUSTOM_FREQUENCY, label: '自定义频率' },
  { value: UpdateStrategy.CONDITION_BASED, label: '基于条件' }
]

// 判断是否为临时ID（负数）
const isTempId = (id: number): boolean => {
  return id < 0
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        // 确保场景配置ID被正确设置
        variableForm.scenarioConfigId = props.scenarioConfigId
        
        // 判断场景配置ID是否为临时ID
        if (isTempId(props.scenarioConfigId)) {
          // 如果是临时ID，不立即保存到数据库，而是通过事件传递给父组件处理
          ElMessage.info('场景配置尚未保存，变量将暂存于内存中')
          emit('save-success')
          return
        }
        
        if (variableForm.id && variableForm.id > 0) {
          // 更新现有变量
          await scenarioApi.updateScenarioVariable(variableForm.id, variableForm)
          ElMessage.success('变量更新成功')
        } else {
          // 创建新变量
          await scenarioApi.createScenarioVariable(variableForm)
          ElMessage.success('变量创建成功')
        }
        emit('save-success')
      } catch (error) {
        ElMessage.error(variableForm.id && variableForm.id > 0 ? '变量更新失败' : '变量创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 取消操作
const handleCancel = () => {
  emit('cancel')
}

// 监听props变化
watch(() => props.variable, (newVariable) => {
  if (newVariable) {
    Object.assign(variableForm, newVariable)
  } else {
    // 重置表单
    Object.assign(variableForm, {
      scenarioConfigId: props.scenarioConfigId,
      name: '',
      type: VariableType.CONSTANT,
      dataType: DataType.STRING,
      scope: VariableScope.GLOBAL,
      isRequired: false,
      isEncrypted: false,
      sharingMode: 'UNIQUE',
      updateStrategy: UpdateStrategy.ONCE
    })
  }
})

// 组件挂载时初始化数据
onMounted(() => {
  if (props.variable) {
    Object.assign(variableForm, props.variable)
  }
  variableForm.scenarioConfigId = props.scenarioConfigId
})
</script>

<style scoped>
.scenario-variable-form {
  padding: 20px;
}
</style>