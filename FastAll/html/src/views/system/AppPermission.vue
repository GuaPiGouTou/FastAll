<template>
  <div class="app-permission-container">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Monitor /></el-icon>
        应用
      </h2>
      <p class="page-desc">多租户应用管理</p>
    </div>

    <el-card class="toolbar-card">
      <div class="toolbar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索应用名称"
          clearable
          style="width: 240px"
          @clear="loadAppList"
          @keyup.enter="loadAppList"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="currentAppId" placeholder="请选择应用" @change="handleAppChange" class="app-select" filterable>
          <el-option
            v-for="app in appList"
            :key="app.id"
            :label="app.appName"
            :value="app.id"
          >
            <div class="app-option">
              <span>{{ app.appName }}</span>
              <el-tag :type="app.status === 1 ? 'success' : 'info'" size="small">
                {{ app.status === 1 ? '运行中' : '已停用' }}
              </el-tag>
            </div>
          </el-option>
        </el-select>
        <el-button type="primary" @click="handleOpenAppDialog">
          <el-icon><Plus /></el-icon>
          新建应用
        </el-button>
        <el-button @click="loadAppList">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </el-card>

    <div v-if="!currentAppId" class="empty-state">
      <el-empty description="请选择或创建一个应用" :image-size="160" />
    </div>

    <template v-else>
      <el-card class="detail-card" v-loading="detailLoading">
        <template #header>
          <div class="detail-header">
            <span class="detail-title">{{ currentApp.appName }}</span>
            <el-tag :type="currentApp.status === 1 ? 'success' : 'danger'" effect="dark">
              {{ currentApp.status === 1 ? '运行中' : '已停用' }}
            </el-tag>
          </div>
        </template>
        <el-descriptions :column="2" border size="default">
          <el-descriptions-item label="AppKey" :span="2">
            <code class="code-text">{{ currentApp.appKey }}</code>
            <el-button type="primary" link size="small" @click="copyText(currentApp.appKey)">复制</el-button>
          </el-descriptions-item>
          <el-descriptions-item label="应用描述" :span="2">
            {{ currentApp.description || '无描述' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ currentApp.createdTime || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">
            {{ currentApp.updatedTime || '-' }}
          </el-descriptions-item>
        </el-descriptions>
        <div class="detail-actions">
          <el-button
            :type="currentApp.status === 1 ? 'warning' : 'success'"
            :loading="togglingStatus"
            @click="handleToggleStatus"
          >
            {{ currentApp.status === 1 ? '停用' : '启用' }}
          </el-button>
          <el-button type="primary" plain @click="handleEditAppDialog">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button
            type="danger"
            plain
            :disabled="currentApp.status === 1"
            @click="handleDeleteApp"
          >
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </div>
      </el-card>

      <el-card class="tabs-card">
        <el-tabs v-model="activeTab" class="permission-tabs">
          <el-tab-pane name="user-center">
            <template #label>
              <el-icon><UserFilled /></el-icon>
              <span>用户中心</span>
            </template>
            <div class="tab-placeholder">
              <el-result icon="info" title="用户中心" sub-title="功能开发中，敬请期待">
                <template #extra>
                  <p class="tab-hint">管理应用内的用户账号、角色分配与权限控制</p>
                </template>
              </el-result>
            </div>
          </el-tab-pane>
          <el-tab-pane name="auth-center">
            <template #label>
              <el-icon><Lock /></el-icon>
              <span>认证中心</span>
            </template>
            <div class="tab-placeholder">
              <el-result icon="info" title="认证中心" sub-title="功能开发中，敬请期待">
                <template #extra>
                  <p class="tab-hint">管理应用登录方式、Token策略与安全认证配置</p>
                </template>
              </el-result>
            </div>
          </el-tab-pane>
          <el-tab-pane name="log-center">
            <template #label>
              <el-icon><Document /></el-icon>
              <span>日志审计中心</span>
            </template>
            <div class="tab-placeholder">
              <el-result icon="info" title="日志审计中心" sub-title="功能开发中，敬请期待">
                <template #extra>
                  <p class="tab-hint">查看应用操作日志、登录记录与安全审计</p>
                </template>
              </el-result>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </template>

    <el-dialog v-model="showAppDialog" :title="editingApp ? '编辑应用' : '新建应用'" width="540px" destroy-on-close>
      <el-form :model="appForm" :rules="appRules" ref="appFormRef" label-width="100px">
        <el-form-item label="应用名称" prop="appName">
          <el-input v-model="appForm.appName" placeholder="请输入应用名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="应用描述" prop="description">
          <el-input v-model="appForm.description" type="textarea" :rows="4" placeholder="请输入应用描述" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item v-if="!editingApp" label="绑定数据表组" prop="groupIds">
          <el-select v-model="appForm.groupIds" multiple placeholder="请选择数据表组（可多选）" style="width: 100%">
            <el-option
              v-for="group in tableGroups"
              :key="group.id"
              :label="group.groupName"
              :value="group.id"
            >
              <span>{{ group.groupName }}</span>
              <span v-if="group.groupCode" class="group-code">{{ group.groupCode }}</span>
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAppDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveApp" :loading="savingApp">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showCredentialDialog" title="应用创建成功" width="520px" :close-on-click-modal="false" :close-on-press-escape="false">
      <el-alert
        title="以下凭证仅显示一次，请立即复制保存！"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 20px"
      />
      <el-descriptions :column="1" border size="large">
        <el-descriptions-item label="AppKey">
          <span class="credential-value">{{ credential.appKey }}</span>
          <el-button type="primary" link size="small" @click="copyText(credential.appKey)">复制</el-button>
        </el-descriptions-item>
        <el-descriptions-item label="AppSecret">
          <span class="credential-value">{{ credential.appSecret }}</span>
          <el-button type="primary" link size="small" @click="copyText(credential.appSecret)">复制</el-button>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="showCredentialDialog = false">我已保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Monitor, Plus, Edit, Delete, UserFilled, Lock, Document, Search, Refresh } from '@element-plus/icons-vue'
import { getAppList, getAppDetail, createApp, updateApp, deleteApp } from '@/api/appPermission'
import { getTableGroups } from '@/api/dataCenter'

const appList = ref([])
const currentAppId = ref(null)
const currentApp = ref({})
const detailLoading = ref(false)
const togglingStatus = ref(false)
const searchKeyword = ref('')
const activeTab = ref('user-center')
const showAppDialog = ref(false)
const editingApp = ref(null)
const savingApp = ref(false)
const appFormRef = ref(null)
const tableGroups = ref([])

const appForm = reactive({
  appName: '',
  description: '',
  groupIds: []
})

const appRules = {
  appName: [{ required: true, message: '请输入应用名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入应用描述', trigger: 'blur' }],
  groupIds: [{ required: true, message: '请至少选择一个数据表组', trigger: 'change' }]
}

const showCredentialDialog = ref(false)
const credential = reactive({
  appKey: '',
  appSecret: ''
})

const loadAppList = async () => {
  try {
    const params = {}
    if (searchKeyword.value) params.keyword = searchKeyword.value
    const res = await getAppList(params)
    if (res.code === 0 || res.code === 200) {
      const data = res.data
      appList.value = data?.records || data?.list || data || []
    }
  } catch (error) {
    console.error('加载应用列表失败:', error)
  }
}

const loadAppDetail = async (id) => {
  detailLoading.value = true
  try {
    const res = await getAppDetail(id)
    if (res.code === 0 || res.code === 200) {
      currentApp.value = res.data || {}
    }
  } catch (error) {
    console.error('加载应用详情失败:', error)
  } finally {
    detailLoading.value = false
  }
}

const loadTableGroups = async () => {
  try {
    const res = await getTableGroups()
    if (res.code === 0 || res.code === 200) {
      tableGroups.value = res.data || []
    }
  } catch (error) {
    console.error('加载数据表组失败:', error)
  }
}

const handleAppChange = (val) => {
  activeTab.value = 'user-center'
  if (val) {
    loadAppDetail(val)
  }
}

const handleToggleStatus = async () => {
  const newStatus = currentApp.value.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '停用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}应用「${currentApp.value.appName}」吗？`, `${action}应用`, {
      confirmButtonText: `确定${action}`,
      cancelButtonText: '取消',
      type: 'warning'
    })
    togglingStatus.value = true
    await updateApp({
      id: currentApp.value.id,
      status: newStatus
    })
    ElMessage.success(`${action}成功`)
    await loadAppDetail(currentApp.value.id)
    await loadAppList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${action}失败:`, error)
      ElMessage.error(`${action}失败`)
    }
  } finally {
    togglingStatus.value = false
  }
}

const handleOpenAppDialog = () => {
  editingApp.value = null
  appForm.appName = ''
  appForm.description = ''
  appForm.groupIds = []
  showAppDialog.value = true
}

const handleEditAppDialog = () => {
  editingApp.value = currentApp.value
  appForm.appName = currentApp.value.appName
  appForm.description = currentApp.value.description || ''
  appForm.groupIds = []
  showAppDialog.value = true
}

const handleDeleteApp = () => {
  if (currentApp.value.status === 1) {
    ElMessage.warning('请先停用应用再删除')
    return
  }
  ElMessageBox.confirm(`确定要删除应用「${currentApp.value.appName}」吗？此操作不可恢复。`, '删除应用', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteApp(currentApp.value.id)
      ElMessage.success('删除成功')
      currentAppId.value = null
      currentApp.value = {}
      loadAppList()
    } catch (error) {
      console.error('删除应用失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleSaveApp = async () => {
  if (!appFormRef.value) return
  appFormRef.value.validate(async (valid) => {
    if (!valid) return
    savingApp.value = true
    try {
      if (editingApp.value) {
        await updateApp({
          id: editingApp.value.id,
          appName: appForm.appName,
          description: appForm.description
        })
        ElMessage.success('更新成功')
        showAppDialog.value = false
        await loadAppDetail(editingApp.value.id)
      } else {
        const res = await createApp({
          appName: appForm.appName,
          description: appForm.description,
          groupIds: appForm.groupIds
        })
        showAppDialog.value = false
        if (res.code === 0 || res.code === 200) {
          const vo = res.data
          credential.appKey = vo.appKey
          credential.appSecret = vo.appSecret
          showCredentialDialog.value = true
        } else {
          ElMessage.success('创建成功')
        }
      }
      await loadAppList()
    } catch (error) {
      console.error('保存应用失败:', error)
      ElMessage.error('保存失败')
    } finally {
      savingApp.value = false
    }
  })
}

const copyText = async (text) => {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制到剪贴板')
  } catch {
    ElMessage.warning('复制失败，请手动复制')
  }
}

onMounted(() => {
  loadAppList()
  loadTableGroups()
})
</script>

<style scoped>
.app-permission-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100%;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 8px;
}

.page-title .el-icon {
  font-size: 28px;
  color: #667eea;
}

.page-desc {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

.toolbar-card {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
}

.app-select {
  width: 260px;
}

.app-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.empty-state {
  padding: 80px 0;
}

.detail-card {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.code-text {
  font-family: 'Courier New', Consolas, monospace;
  background: #f1f5f9;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 13px;
}

.detail-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}

.tabs-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.permission-tabs {
  margin-top: 8px;
}

.tab-placeholder {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.tab-hint {
  color: #94a3b8;
  font-size: 13px;
  margin-top: 8px;
}

.group-code {
  font-size: 12px;
  color: #94a3b8;
  margin-left: 8px;
}

.credential-value {
  font-family: 'Courier New', Consolas, monospace;
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}
</style>