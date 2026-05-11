<template>
  <div class="task-list">
    <div class="page-header">
      <div class="header-content">
        <h2 class="page-title">
          <el-icon><Timer /></el-icon> 任务管理
        </h2>
        <p class="page-subtitle">批量入库任务管理 · 任务状态监控 · 详细信息查看</p>
      </div>
      <el-button type="primary" class="action-btn" round @click="handleCreateTask">
        <template #icon>
          <el-icon><Plus /></el-icon>
        </template>
        新建任务
      </el-button>
    </div>

    <el-card class="main-card">
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索任务名称或文件名称"
          :prefix-icon="Search"
          style="width: 300px; margin-right: 12px"
        />
        <el-select
          v-model="statusFilter"
          placeholder="筛选状态"
          style="width: 150px; margin-right: 12px"
        >
          <el-option label="全部" value="" />
          <el-option label="等待" value="waiting" />
          <el-option label="执行中" value="running" />
          <el-option label="完成" value="completed" />
          <el-option label="错误" value="error" />
          <el-option label="暂停" value="paused" />
          <el-option label="停止" value="stopped" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon> 搜索
        </el-button>
      </div>

      <el-table
        :data="filteredTasks"
        style="width: 100%"
        class="task-table"
        border
        stripe
        v-loading="loading"
        element-loading-text="加载任务列表中..."
      >
        <el-table-column prop="id" label="任务ID" width="120" />
        <el-table-column prop="name" label="任务名称" min-width="200">
          <template #default="scope">
            <span class="task-name">{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="发起时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small" effect="light">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="150">
          <template #default="scope">
            <el-progress
              :percentage="scope.row.progress"
              :status="scope.row.status === 'completed' ? 'success' : ''"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="280" align="center">
          <template #default="scope">
            <el-button
              type="primary"
              link
              @click="viewTaskDetail(scope.row)"
              size="small"
              :disabled="scope.row.status === 'running'"
            >
              <el-icon><View /></el-icon> 详情
            </el-button>
            
            <!-- 重新开始 -->
            <el-button
              v-if="['completed', 'error', 'stopped'].includes(scope.row.status)"
              type="success"
              link
              @click="handleRestartTask(scope.row.id)"
              size="small"
            >
              <el-icon><Refresh /></el-icon> 重新开始
            </el-button>
            
            <!-- 继续 -->
            <el-button
              v-if="scope.row.status === 'paused'"
              type="primary"
              link
              @click="handleResumeTask(scope.row.id)"
              size="small"
            >
              <el-icon><Plus /></el-icon> 继续
            </el-button>
            
            <!-- 暂停 -->
            <el-button
              v-if="scope.row.status === 'running'"
              type="warning"
              link
              @click="handlePauseTask(scope.row.id)"
              size="small"
            >
              <el-icon><Delete /></el-icon> 暂停
            </el-button>
            
            <!-- 强制停止 -->
            <el-button
              v-if="['running', 'paused'].includes(scope.row.status)"
              type="danger"
              link
              @click="handleStopTask(scope.row.id)"
              size="small"
            >
              <el-icon><Delete /></el-icon> 停止
            </el-button>
            
            <!-- 删除 -->
            <el-button
              type="danger"
              link
              @click="deleteTask(scope.row.id)"
              size="small"
              :disabled="scope.row.status === 'running'"
            >
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 任务详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="selectedTask ? '任务详情' : ''"
      width="800px"
    >
      <div v-if="selectedTask" class="task-detail">
        <el-descriptions title="任务基本信息" :column="1" border>
          <el-descriptions-item label="任务ID">{{ selectedTask.id }}</el-descriptions-item>
          <el-descriptions-item label="任务名称">{{ selectedTask.name }}</el-descriptions-item>
          <el-descriptions-item label="发起时间">{{ formatDate(selectedTask.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(selectedTask.status)">{{ getStatusText(selectedTask.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="进度">{{ selectedTask.progress }}%</el-descriptions-item>
          <el-descriptions-item label="完成时间">
            {{ selectedTask.completedAt ? formatDate(selectedTask.completedAt) : '未完成' }}
          </el-descriptions-item>
          <el-descriptions-item label="总数量">{{ selectedTask.totalCount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="成功数量">
            <span style="color: #67c23a">{{ selectedTask.successCount || 0 }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="失败数量">
            <span style="color: #f56c6c">{{ selectedTask.failCount || 0 }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="错误信息" v-if="selectedTask.errorMessage">
            <span style="color: #f56c6c">{{ selectedTask.errorMessage }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="重试次数">{{ selectedTask.retryCount || 0 }}</el-descriptions-item>
        </el-descriptions>

        <h4 class="detail-section-title">导入配置</h4>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="文件路径">{{ selectedTask.importConfig?.filePath || '-' }}</el-descriptions-item>
          <el-descriptions-item label="目标数据表">{{ selectedTask.importConfig?.tableName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="导入数量">{{ selectedTask.importConfig?.count || 0 }} 行</el-descriptions-item>
        </el-descriptions>

        <h4 class="detail-section-title">字段映射 ({{ selectedTask.fieldMappings?.length || 0 }} 个)</h4>
        <el-table :data="selectedTask.fieldMappings" style="width: 100%" border size="small" max-height="250">
          <el-table-column prop="excelField" label="Excel表头" width="180" />
          <el-table-column prop="tableField" label="数据表字段" width="180" />
          <el-table-column label="关联表" width="180">
            <template #default="scope">
              {{ scope.row.isRelation ? scope.row.relationTable : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="关联字段">
            <template #default="scope">
              {{ scope.row.isRelation ? scope.row.relationField : '-' }}
            </template>
          </el-table-column>
        </el-table>

        <h4 class="detail-section-title">执行日志</h4>
        <el-scrollbar height="200px" class="log-scrollbar">
          <div v-if="selectedTask.logs && selectedTask.logs.length > 0" class="task-log">
            <div v-for="(log, index) in selectedTask.logs" :key="index" class="log-item">
              <span class="log-time">{{ formatDate(log.timestamp) }}</span>
              <span class="log-content">{{ log.content }}</span>
            </div>
          </div>
          <el-empty v-else description="暂无执行日志" :image-size="60" />
        </el-scrollbar>

        <div class="task-actions" v-if="selectedTask">
          <el-button
            v-if="['completed', 'error', 'stopped'].includes(selectedTask.status?.toLowerCase())"
            type="success"
            @click="handleRestartTask(selectedTask.id)"
            size="small"
          >
            <el-icon><Refresh /></el-icon> 重新开始
          </el-button>
          <el-button
            v-if="selectedTask.status?.toLowerCase() === 'paused'"
            type="primary"
            @click="handleResumeTask(selectedTask.id)"
            size="small"
          >
            <el-icon><Plus /></el-icon> 继续
          </el-button>
          <el-button
            v-if="selectedTask.status?.toLowerCase() === 'running'"
            type="warning"
            @click="handlePauseTask(selectedTask.id)"
            size="small"
          >
            <el-icon><Delete /></el-icon> 暂停
          </el-button>
          <el-button
            v-if="['running', 'paused'].includes(selectedTask.status?.toLowerCase())"
            type="danger"
            @click="handleStopTask(selectedTask.id)"
            size="small"
          >
            <el-icon><Delete /></el-icon> 停止
          </el-button>
          <el-button
            v-if="selectedTask.status?.toLowerCase() !== 'running'"
            type="danger"
            link
            @click="handleDeleteTask(selectedTask.id)"
            size="small"
          >
            <el-icon><Delete /></el-icon> 删除
          </el-button>
        </div>
      </div>
      <div v-else-if="loadingDetail" class="loading-detail">
        <el-icon class="loading-icon"><Loading /></el-icon>
        <span>加载任务详情中...</span>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Timer, Plus, Search, View, Delete, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTaskList, getTaskDetail, restartTask, resumeTask, pauseTask, stopTask, deleteTask as apiDeleteTask } from '@/api/task'

const router = useRouter()

// 搜索和筛选
const searchQuery = ref('')
const statusFilter = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 任务详情对话框
const dialogVisible = ref(false)
const selectedTask = ref(null)

// 数据和加载状态
const tasks = ref([])
const loading = ref(false)
const loadingDetail = ref(false)

// 新建任务
const handleCreateTask = () => {
  router.push('/file/import')
}

// 加载任务列表
const loadTasks = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      status: statusFilter.value ? statusFilter.value.toUpperCase() : undefined,
      keyword: searchQuery.value || undefined
    }
    const res = await getTaskList(params)
    if (res.code === 0 || res.code === 200) {
      tasks.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    } else {
      ElMessage.error('获取任务列表失败: ' + (res.msg || '未知错误'))
      tasks.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('获取任务列表失败:', error)
    ElMessage.error('获取任务列表失败')
    tasks.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 加载任务详情
const loadTaskDetail = async (taskId) => {
  loadingDetail.value = true
  try {
    const res = await getTaskDetail(taskId)
    if (res.code === 0 || res.code === 200) {
      selectedTask.value = res.data
      dialogVisible.value = true
    } else {
      ElMessage.error('获取任务详情失败: ' + (res.msg || '未知错误'))
    }
  } catch (error) {
    console.error('获取任务详情失败:', error)
    ElMessage.error('获取任务详情失败')
  } finally {
    loadingDetail.value = false
  }
}

// 组件挂载时加载任务列表
onMounted(() => {
  loadTasks()
})

// 任务列表（直接使用API返回的数据）
const filteredTasks = computed(() => {
  return tasks.value
})

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 获取状态类型
const getStatusType = (status) => {
  const statusLower = status ? status.toLowerCase() : ''
  switch (statusLower) {
    case 'waiting': return 'info'
    case 'running': return 'warning'
    case 'completed': return 'success'
    case 'error': return 'danger'
    case 'paused': return 'info'
    case 'stopped': return 'danger'
    default: return ''
  }
}

// 获取状态文本
const getStatusText = (status) => {
  const statusLower = status ? status.toLowerCase() : ''
  switch (statusLower) {
    case 'waiting': return '等待'
    case 'running': return '执行中'
    case 'completed': return '完成'
    case 'error': return '错误'
    case 'paused': return '暂停'
    case 'stopped': return '停止'
    default: return status
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadTasks()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadTasks()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadTasks()
}

// 查看任务详情
const viewTaskDetail = (task) => {
  loadTaskDetail(task.id)
}

// 重新开始任务
const handleRestartTask = (taskId) => {
  ElMessageBox.confirm('确定要重新开始该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'primary'
  }).then(async () => {
    try {
      const res = await restartTask(taskId)
      if (res.code === 0 || res.code === 200) {
        ElMessage.success('任务已重新开始')
        loadTasks()
      } else {
        ElMessage.error('重新开始任务失败: ' + (res.msg || '未知错误'))
      }
    } catch (error) {
      console.error('重新开始任务失败:', error)
      ElMessage.error('重新开始任务失败')
    }
  }).catch(() => {})
}

// 继续任务
const handleResumeTask = async (taskId) => {
  try {
    const res = await resumeTask(taskId)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('任务已继续')
      loadTasks()
    } else {
      ElMessage.error('继续任务失败: ' + (res.msg || '未知错误'))
    }
  } catch (error) {
    console.error('继续任务失败:', error)
    ElMessage.error('继续任务失败')
  }
}

// 暂停任务
const handlePauseTask = (taskId) => {
  ElMessageBox.confirm('确定要暂停该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await pauseTask(taskId)
      if (res.code === 0 || res.code === 200) {
        ElMessage.success('任务已暂停')
        loadTasks()
      } else {
        ElMessage.error('暂停任务失败: ' + (res.msg || '未知错误'))
      }
    } catch (error) {
      console.error('暂停任务失败:', error)
      ElMessage.error('暂停任务失败')
    }
  }).catch(() => {})
}

// 停止任务
const handleStopTask = (taskId) => {
  ElMessageBox.confirm('确定要强制停止该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(async () => {
    try {
      const res = await stopTask(taskId)
      if (res.code === 0 || res.code === 200) {
        ElMessage.success('任务已停止')
        loadTasks()
      } else {
        ElMessage.error('停止任务失败: ' + (res.msg || '未知错误'))
      }
    } catch (error) {
      console.error('停止任务失败:', error)
      ElMessage.error('停止任务失败')
    }
  }).catch(() => {})
}

// 删除任务
const deleteTask = (taskId) => {
  ElMessageBox.confirm('确定要删除该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await apiDeleteTask(taskId)
      if (res.code === 0 || res.code === 200) {
        ElMessage.success('任务已删除')
        loadTasks()
      } else {
        ElMessage.error('删除任务失败: ' + (res.msg || '未知错误'))
      }
    } catch (error) {
      console.error('删除任务失败:', error)
      ElMessage.error('删除任务失败')
    }
  }).catch(() => {})
}
</script>

<style scoped>
.task-list {
  max-width: 1200px;
  margin: 0 auto;
  animation: fadeIn 0.4s ease;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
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

.action-btn {
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
  transition: all 0.3s;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(99, 102, 241, 0.4);
}

.main-card {
  border: none;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  box-shadow: 0 10px 30px -5px rgba(0, 0, 0, 0.05);
}

.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f8fafc;
  border-radius: 12px;
}

.task-table {
  border-radius: 8px;
  overflow: hidden;
}

.task-name {
  font-weight: 500;
  color: #334155;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.task-detail {
  padding: 10px 0;
}

.detail-section-title {
  margin: 20px 0 10px 0;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.log-scrollbar {
  margin-top: 10px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.task-log {
  padding: 10px;
}

.log-item {
  margin-bottom: 8px;
  font-size: 14px;
}

.log-time {
  color: #64748b;
  margin-right: 10px;
  font-size: 12px;
}

.log-content {
  color: #334155;
}

.task-actions {
  margin-top: 20px;
  display: flex;
  gap: 10px;
  justify-content: flex-start;
  padding-top: 20px;
  border-top: 1px solid #e2e8f0;
}

.task-actions .el-button {
  margin-right: 0;
}

.loading-detail {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #64748b;
}

.loading-detail .loading-icon {
  font-size: 32px;
  margin-bottom: 16px;
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
