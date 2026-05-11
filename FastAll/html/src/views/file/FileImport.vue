<template>
  <div class="file-import">
    <div class="page-header">
      <div class="header-content">
        <h2 class="page-title">
          <el-icon><Upload /></el-icon> 文件导入
        </h2>
        <p class="page-subtitle">Excel文件导入 · 字段匹配 · 数据导入</p>
      </div>
    </div>

    <el-card class="main-card">
      <!-- 步骤条 -->
      <el-steps :active="currentStep" class="steps-bar" space="30">
        <el-step title="选择文件" />
        <el-step title="选择数据表" />
        <el-step title="字段匹配" />
        <el-step title="数据预览" />
        <el-step title="导入配置" />
        <el-step title="确认导入" />
      </el-steps>

      <!-- 步骤内容 -->
      <div class="step-content">
        <!-- 步骤1：选择文件 -->
        <div v-if="currentStep === 0" class="step-panel">
          <h3 class="step-title">选择要导入的文件</h3>
          <p class="step-desc">从服务器获取可操作的Excel文件列表，选择一个文件进行导入</p>
          
          <el-button 
            type="primary" 
            @click="loadFiles" 
            :loading="loading"
            class="load-btn"
          >
            <el-icon><Refresh /></el-icon> 加载文件列表
          </el-button>

          <el-table 
            v-if="files.length > 0" 
            :data="files" 
            style="width: 100%"
            class="file-table"
            @row-click="selectFile"
            :row-class-name="rowClassName"
          >
            <el-table-column label="文件路径" min-width="400">
              <template #default="scope">
                <div class="file-path">
                  <el-icon class="file-icon"><Document /></el-icon>
                  <span>{{ scope.row }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="文件名称" min-width="200">
              <template #default="scope">
                {{ getFileName(scope.row) }}
              </template>
            </el-table-column>
          </el-table>

          <el-empty v-else description="暂无可用文件" />
        </div>

        <!-- 步骤2：选择数据表 -->
        <div v-if="currentStep === 1" class="step-panel">
          <h3 class="step-title">选择目标数据表</h3>
          <p class="step-desc">选择要导入数据的目标数据表</p>
          
          <el-select 
            v-model="selectedTable" 
            placeholder="请选择数据表" 
            style="width: 100%"
            class="table-select"
          >
            <el-option 
              v-for="table in tables" 
              :key="table.value" 
              :label="table.label" 
              :value="table.value"
            />
          </el-select>

          <div class="selected-file-info" v-if="selectedFile">
            <el-descriptions title="已选择文件" :column="1">
              <el-descriptions-item label="文件路径">{{ selectedFile }}</el-descriptions-item>
              <el-descriptions-item label="文件名称">{{ getFileName(selectedFile) }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </div>

        <!-- 步骤3：字段匹配 -->
        <div v-if="currentStep === 2" class="step-panel">
          <h3 class="step-title">字段匹配</h3>
          <p class="step-desc">将Excel表头字段与数据表字段进行匹配，支持关联表配置</p>
          
          <div class="loading-overlay" v-if="loadingFields">
            <el-icon class="loading-icon"><Loading /></el-icon>
            <span>加载字段中...</span>
          </div>

          <div v-else class="field-mapping">
            <el-table :data="fieldMappings" style="width: 100%" class="mapping-table">
              <el-table-column label="Excel表头" min-width="150">
                <template #default="scope">
                  <el-select 
                    v-model="scope.row.excelField" 
                    placeholder="选择Excel字段"
                    style="width: 100%"
                  >
                    <el-option 
                      v-for="field in excelFields" 
                      :key="field" 
                      :label="field" 
                      :value="field"
                    />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="数据表字段" min-width="180">
                <template #default="scope">
                  <el-select 
                    v-model="scope.row.tableField" 
                    placeholder="选择数据表字段"
                    style="width: 100%"
                    @change="(val) => onTableFieldChange(scope.row, val)"
                  >
                    <el-option 
                      v-for="field in tableFields" 
                      :key="field.value" 
                      :label="field.label" 
                      :value="field.value"
                    />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="关联表" min-width="80" align="center">
                <template #default="scope">
                  <el-switch 
                    v-model="scope.row.isRelation" 
                    active-text=""
                    @change="(val) => onRelationChange(scope.row, val)"
                  />
                </template>
              </el-table-column>
              <el-table-column label="关联配置" min-width="280">
                <template #default="scope">
                  <div v-if="scope.row.isRelation" class="relation-config">
                    <el-select 
                      v-model="scope.row.relationTable" 
                      placeholder="选择关联表"
                      style="width: 48%"
                      size="small"
                      @change="(val) => onRelationTableChange(scope.row, val)"
                    >
                      <el-option 
                        v-for="table in tables" 
                        :key="table.value" 
                        :label="table.label" 
                        :value="table.value"
                      />
                    </el-select>
                    <el-select 
                      v-model="scope.row.relationField" 
                      placeholder="关联字段"
                      style="width: 48%"
                      size="small"
                      :loading="scope.row.loadingRelationFields"
                    >
                      <el-option 
                        v-for="field in scope.row.relationFields || []" 
                        :key="field.value" 
                        :label="field.label" 
                        :value="field.value"
                      />
                    </el-select>
                  </div>
                  <span v-else class="no-relation">-</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80" align="center">
                <template #default="scope">
                  <el-button 
                    type="danger" 
                    link 
                    @click="removeMapping(scope.$index)"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-button 
              type="primary" 
              @click="addMapping" 
              class="add-mapping-btn"
            >
              <el-icon><Plus /></el-icon> 添加映射
            </el-button>
            
            <el-alert
              title="关联表说明：当字段值需要从其他表中查找对应ID时（如小区名称→小区ID），请开启关联表开关并配置关联信息"
              type="info"
              :closable="false"
              class="relation-tip"
            />
          </div>
        </div>

        <!-- 步骤4：数据预览 -->
        <div v-if="currentStep === 3" class="step-panel">
          <h3 class="step-title">数据预览</h3>
          <p class="step-desc">预览字段匹配后的前10行数据，确认映射关系是否正确</p>
          
          <div class="loading-overlay" v-if="loadingPreview">
            <el-icon class="loading-icon"><Loading /></el-icon>
            <span>加载预览数据中...</span>
          </div>

          <div v-else class="preview-content">
            <el-alert
              title="仅显示前10行数据作为预览，展示的是字段匹配后的结果"
              type="info"
              :closable="false"
              class="preview-alert"
            />
            
            <el-table 
              :data="mappedPreviewData" 
              style="width: 100%"
              class="preview-table"
              max-height="400"
              border
            >
              <el-table-column 
                v-for="field in mappedFields" 
                :key="field.tableField"
                :prop="field.tableField"
                :label="field.tableFieldLabel"
                min-width="150"
                show-overflow-tooltip
              />
            </el-table>
            
            <div class="preview-info">
              <span>共 {{ mappedPreviewData.length }} 行数据（预览前10行），已匹配 {{ mappedFields.length }} 个字段</span>
            </div>
            
            <el-card class="mapping-summary">
              <template #header>
                <span>字段映射关系</span>
              </template>
              <el-descriptions :column="2" border>
                <el-descriptions-item 
                  v-for="field in mappedFields" 
                  :key="field.tableField"
                  :label="field.tableFieldLabel"
                >
                  {{ field.excelField }}
                </el-descriptions-item>
              </el-descriptions>
            </el-card>
          </div>
        </div>

        <!-- 步骤5：导入配置 -->
        <div v-if="currentStep === 4" class="step-panel">
          <h3 class="step-title">导入配置</h3>
          <p class="step-desc">配置导入任务的名称、行数和其他参数</p>
          
          <el-form :model="importConfig" label-width="120px" class="config-form">
            <el-form-item label="任务名称" required>
              <el-input 
                v-model="importConfig.taskName" 
                placeholder="请输入任务名称"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="导入行数">
              <el-radio-group v-model="importConfig.importType">
                <el-radio label="all">全部导入</el-radio>
                <el-radio label="custom">自定义行数</el-radio>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item label="自定义行数" v-if="importConfig.importType === 'custom'">
              <el-input-number 
                v-model="importConfig.rowCount" 
                :min="1" 
                :max="10000" 
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="是否覆盖现有数据">
              <el-switch v-model="importConfig.overwrite" />
            </el-form-item>
          </el-form>
        </div>

        <!-- 步骤6：确认导入 -->
        <div v-if="currentStep === 5" class="step-panel">
          <h3 class="step-title">确认导入</h3>
          <p class="step-desc">确认导入配置和字段映射</p>
          
          <el-card class="confirm-card">
            <el-descriptions title="导入配置" :column="1">
              <el-descriptions-item label="任务名称">{{ importConfig.taskName }}</el-descriptions-item>
              <el-descriptions-item label="文件路径">{{ selectedFile }}</el-descriptions-item>
              <el-descriptions-item label="目标数据表">{{ getTableLabel(selectedTable) }}</el-descriptions-item>
              <el-descriptions-item label="导入方式">
                {{ importConfig.importType === 'all' ? '全部导入' : `导入前 ${importConfig.rowCount} 行` }}
              </el-descriptions-item>
              <el-descriptions-item label="覆盖现有数据">{{ importConfig.overwrite ? '是' : '否' }}</el-descriptions-item>
            </el-descriptions>
            
            <h4 class="mapping-title">字段映射</h4>
            <el-table :data="fieldMappings" style="width: 100%" class="confirm-mapping-table">
              <el-table-column label="Excel表头" min-width="150" prop="excelField" />
              <el-table-column label="数据表字段" min-width="180">
                <template #default="scope">
                  {{ getFieldLabel(scope.row.tableField) }}
                </template>
              </el-table-column>
              <el-table-column label="关联表" min-width="200">
                <template #default="scope">
                  <el-tag v-if="scope.row.isRelation" type="warning" size="small">
                    {{ getTableLabel(scope.row.relationTable) }}
                  </el-tag>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column label="关联字段" min-width="150">
                <template #default="scope">
                  <span v-if="scope.row.isRelation">
                    {{ scope.row.relationField }}
                  </span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button 
          v-if="currentStep > 0" 
          @click="prevStep"
          plain
        >
          <el-icon><ArrowLeft /></el-icon> 上一步
        </el-button>
        
        <el-button 
          v-if="currentStep < 5" 
          type="primary" 
          @click="nextStep"
          :disabled="!canNext"
        >
          下一步 <el-icon><ArrowRight /></el-icon>
        </el-button>
        
        <el-button 
          v-if="currentStep === 5" 
          type="success" 
          @click="executeImport"
          :loading="importing"
        >
          <el-icon><Check /></el-icon> 确认导入
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Upload, Refresh, Document, Delete, Plus, ArrowLeft, ArrowRight, Check, Loading } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { getImportFiles, getFileHead, getFileData, executeImport as apiExecuteImport } from '@/api/autoImport'
import { installTask } from '@/api/task'
import { getTableColumns } from '@/api/dataCenter'

// 步骤控制
const currentStep = ref(0)
const loading = ref(false)
const loadingFields = ref(false)
const loadingPreview = ref(false)
const importing = ref(false)

// 数据
const files = ref([])
const selectedFile = ref('')
const tables = ref([])
const selectedTable = ref('')
const excelFields = ref([])
const tableFields = ref([])
const fieldMappings = ref([])
const previewData = ref([])

// 获取数据表列表
const loadTables = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/api/data-center/tables',
      method: 'get'
    })
    if (res.code === 0 || res.code === 200) {
      tables.value = res.data.map(table => ({
        value: table.tableName,
        label: table.description || table.tableName
      }))
    } else {
      ElMessage.error('获取数据表列表失败')
    }
  } catch (error) {
    console.error('获取数据表列表失败:', error)
    ElMessage.error('获取数据表列表失败')
  } finally {
    loading.value = false
  }
}

// 获取数据表字段列表
const loadTableFields = async (tableName) => {
  loadingFields.value = true
  try {
    const res = await getTableColumns(tableName)
    if (res.code === 0 || res.code === 200) {
      // 根据API返回的数据结构映射字段
      tableFields.value = res.data.map(column => ({
        value: column.columnName,
        label: column.remarks 
          ? `${column.columnName} (${column.remarks})` 
          : (column.columnComment || column.columnName)
      }))
    } else {
      ElMessage.error('获取表字段失败: ' + (res.msg || '未知错误'))
      tableFields.value = []
    }
  } catch (error) {
    console.error('获取表字段失败:', error)
    ElMessage.error('获取表字段失败')
    tableFields.value = []
  } finally {
    loadingFields.value = false
  }
}

// 导入配置
const importConfig = ref({
  taskName: '',
  importType: 'all', // all 或 custom
  rowCount: 100,
  overwrite: false
})

// 计算属性：是否可以进入下一步
const canNext = computed(() => {
  switch (currentStep.value) {
    case 0: return selectedFile.value !== ''
    case 1: return selectedTable.value !== ''
    case 2: return fieldMappings.value.length > 0 && fieldMappings.value.every(m => m.excelField && m.tableField)
    case 3: return previewData.value.length > 0
    case 4: return importConfig.value.taskName && importConfig.value.taskName.trim() !== ''
    default: return false
  }
})

// 计算属性：转换后的预览数据（根据字段映射）
const mappedPreviewData = computed(() => {
  if (!previewData.value.length || !fieldMappings.value.length) return []

  return previewData.value.map(row => {
    const mappedRow = {}
    fieldMappings.value.forEach(mapping => {
      if (mapping.excelField && mapping.tableField) {
        // 如果是关联字段，在值后面添加标记
        let value = row[mapping.excelField]
        if (mapping.isRelation && mapping.relationTable && mapping.relationField) {
          // 关联字段在预览中显示原始值，但会添加标记
          value = value
        }
        mappedRow[mapping.tableField] = value
      }
    })
    return mappedRow
  })
})

// 计算属性：已匹配的字段列表（用于表格列显示）
const mappedFields = computed(() => {
  return fieldMappings.value
    .filter(mapping => mapping.excelField && mapping.tableField)
    .map(mapping => ({
      excelField: mapping.excelField,
      tableField: mapping.tableField,
      tableFieldLabel: mapping.isRelation
        ? `${getFieldLabel(mapping.tableField)} [关联]`
        : getFieldLabel(mapping.tableField),
      isRelation: mapping.isRelation,
      relationTable: mapping.relationTable,
      relationField: mapping.relationField
    }))
})

// 加载文件列表
const loadFiles = async () => {
  loading.value = true
  try {
    const res = await getImportFiles()
    if (res.code === 0 || res.code === 200) {
      files.value = res.data || []
      ElMessage.success('文件列表加载成功')
    } else {
      ElMessage.error('文件列表加载失败')
    }
  } catch (error) {
    console.error('加载文件列表失败:', error)
    ElMessage.error('加载文件列表失败')
  } finally {
    loading.value = false
  }
}

// 选择文件
const selectFile = (row) => {
  selectedFile.value = row
}

// 获取文件名
const getFileName = (path) => {
  return path.split('\\').pop()
}

// 行样式
const rowClassName = ({ row }) => {
  return row === selectedFile.value ? 'selected-row' : ''
}

// 上一步
const prevStep = () => {
  currentStep.value--
}

// 加载预览数据
const loadPreviewData = async () => {
  loadingPreview.value = true
  try {
    const res = await getFileData(selectedFile.value)
    if (res.code === 0 || res.code === 200) {
      // 只取前10行数据
      previewData.value = (res.data || []).slice(0, 10)
    } else {
      ElMessage.error('加载预览数据失败: ' + (res.msg || '未知错误'))
      previewData.value = []
    }
  } catch (error) {
    console.error('加载预览数据失败:', error)
    ElMessage.error('加载预览数据失败')
    previewData.value = []
  } finally {
    loadingPreview.value = false
  }
}

// 下一步
const nextStep = async () => {
  if (currentStep.value === 0) {
    // 进入步骤2前加载数据表列表
    await loadTables()
  } else if (currentStep.value === 1) {
    // 进入步骤3前加载字段
    loadingFields.value = true
    try {
      // 获取Excel表头
      const headRes = await getFileHead(selectedFile.value)
      if (headRes.code === 0 || headRes.code === 200) {
        excelFields.value = headRes.data || []
      }
      
      // 获取表字段
      await loadTableFields(selectedTable.value)
      
      // 清空之前的映射
      fieldMappings.value = []
      
      // 自动添加映射行
      if (excelFields.value.length > 0) {
        excelFields.value.forEach(field => {
          fieldMappings.value.push({ excelField: field, tableField: '' })
        })
      }
    } catch (error) {
      console.error('加载字段失败:', error)
      ElMessage.error('加载字段失败')
      return
    } finally {
      loadingFields.value = false
    }
  } else if (currentStep.value === 2) {
    // 进入步骤4前加载预览数据
    await loadPreviewData()
  }
  
  currentStep.value++
}

// 添加映射
const addMapping = () => {
  fieldMappings.value.push({
    excelField: '',
    tableField: '',
    isRelation: false,
    relationTable: '',
    relationField: '',
    relationFields: [],
    loadingRelationFields: false
  })
}

// 删除映射
const removeMapping = (index) => {
  fieldMappings.value.splice(index, 1)
}

// 数据表字段变化处理
const onTableFieldChange = (row, val) => {
  // 可以在这里添加字段变化后的逻辑
  console.log('字段变化:', val)
}

// 关联表开关变化处理
const onRelationChange = (row, val) => {
  if (!val) {
    // 关闭关联表时清空关联配置
    row.relationTable = ''
    row.relationField = ''
    row.relationFields = []
  }
}

// 关联表选择变化处理
const onRelationTableChange = async (row, tableName) => {
  if (!tableName) return
  
  row.loadingRelationFields = true
  row.relationField = ''
  
  try {
    const res = await getTableColumns(tableName)
    if (res.code === 0 || res.code === 200) {
      row.relationFields = res.data.map(column => ({
        value: column.columnName,
        label: column.remarks
          ? `${column.columnName} (${column.remarks})`
          : (column.columnComment || column.columnName)
      }))
    } else {
      ElMessage.error('获取关联表字段失败')
      row.relationFields = []
    }
  } catch (error) {
    console.error('获取关联表字段失败:', error)
    ElMessage.error('获取关联表字段失败')
    row.relationFields = []
  } finally {
    row.loadingRelationFields = false
  }
}

// 获取表标签
const getTableLabel = (value) => {
  const table = tables.value.find(t => t.value === value)
  return table ? table.label : value
}

// 获取字段标签
const getFieldLabel = (value) => {
  const field = tableFields.value.find(f => f.value === value)
  return field ? field.label : value
}

// 执行导入
const executeImport = async () => {
  ElMessageBox.confirm('确定要执行导入吗？这将把数据导入到指定的数据表中。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    importing.value = true
    try {
      // 构建列映射关系：key=Excel表头名，value=数据库字段名
      const columnMapping = {}
      fieldMappings.value.forEach(mapping => {
        if (mapping.excelField && mapping.tableField) {
          columnMapping[mapping.excelField] = mapping.tableField
        }
      })
      
      // 构建提交数据
      const submitData = {
        taskName: importConfig.value.taskName,
        path: selectedFile.value,
        tableName: selectedTable.value,
        columnMapping: columnMapping,
        count: importConfig.value.importType === 'all' 
          ? previewData.value.length 
          : importConfig.value.rowCount
      }
      
      const res = await installTask(submitData)
      if (res.code === 0 || res.code === 200) {
        ElMessage.success('任务创建成功')
        // 重置表单
        resetForm()
      } else {
        ElMessage.error('任务创建失败: ' + (res.msg || '未知错误'))
      }
    } catch (error) {
      console.error('任务创建失败:', error)
      ElMessage.error('任务创建失败')
    } finally {
      importing.value = false
    }
  }).catch(() => {})
}

// 重置表单
const resetForm = () => {
  currentStep.value = 0
  selectedFile.value = ''
  selectedTable.value = ''
  fieldMappings.value = []
  previewData.value = []
  importConfig.value = {
    taskName: '',
    importType: 'all',
    rowCount: 100,
    overwrite: false
  }
}

// 初始化
onMounted(() => {
  loadFiles()
})
</script>

<style scoped>
.file-import {
  max-width: 1000px;
  margin: 0 auto;
  animation: fadeIn 0.4s ease;
}

.page-header {
  margin-bottom: 24px;
  padding: 0 10px;
}

.page-title {
  font-size: 28px;
  font-weight: 800;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(135deg, #0f172a, #6366f1);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.page-subtitle {
  color: #64748b;
  margin: 0;
  font-size: 14px;
}

.main-card {
  border: none;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  box-shadow: 0 10px 30px -5px rgba(0, 0, 0, 0.05);
  padding: 24px;
}

.steps-bar {
  margin-bottom: 32px;
}

.step-content {
  min-height: 400px;
  margin-bottom: 32px;
}

.step-panel {
  animation: slideIn 0.3s ease;
}

.step-title {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #1e293b;
}

.step-desc {
  color: #64748b;
  margin: 0 0 24px 0;
  font-size: 14px;
}

.load-btn {
  margin-bottom: 20px;
}

.file-table {
  border-radius: 8px;
  overflow: hidden;
}

.file-path {
  display: flex;
  align-items: center;
  gap: 10px;
}

.file-icon {
  color: #6366f1;
  font-size: 18px;
}

:deep(.selected-row) {
  background-color: #f0f4ff !important;
}

.table-select {
  margin-bottom: 24px;
}

.selected-file-info {
  margin-top: 24px;
}

.loading-overlay {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  gap: 16px;
}

.loading-icon {
  font-size: 48px;
  color: #6366f1;
  animation: spin 1s linear infinite;
}

.field-mapping {
  margin-top: 20px;
}

.mapping-table {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
}

.add-mapping-btn {
  margin-top: 10px;
}

.relation-tip {
  margin-top: 16px;
}

.relation-config {
  display: flex;
  gap: 8px;
  align-items: center;
}

.no-relation {
  color: #94a3b8;
  font-size: 14px;
}

.config-form {
  max-width: 600px;
}

.confirm-card {
  margin-top: 20px;
  border-radius: 12px;
}

.mapping-title {
  margin: 20px 0 10px 0;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.confirm-mapping-table {
  border-radius: 8px;
  overflow: hidden;
}

/* 数据预览样式 */
.preview-content {
  margin-top: 20px;
}

.preview-alert {
  margin-bottom: 16px;
}

.preview-table {
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 16px;
}

.preview-info {
  text-align: center;
  color: #64748b;
  font-size: 14px;
  padding: 12px;
  background-color: #f8fafc;
  border-radius: 8px;
  margin-bottom: 16px;
}

.mapping-summary {
  margin-top: 16px;
  border-radius: 8px;
}

.mapping-summary :deep(.el-card__header) {
  background-color: #f8fafc;
  font-weight: 600;
  color: #1e293b;
}

.action-buttons {
  display: flex;
  justify-content: space-between;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #e2e8f0;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slideIn {
  from { opacity: 0; transform: translateX(20px); }
  to { opacity: 1; transform: translateX(0); }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
