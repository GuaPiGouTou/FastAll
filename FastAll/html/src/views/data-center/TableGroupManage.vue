<template>
  <div class="group-manage-container">
    <div class="view-header">
      <div class="header-left">
        <div class="table-info">
          <div class="icon-wrapper" style="background-color: #f59e0b20">
            <el-icon style="color: #f59e0b"><FolderOpened /></el-icon>
          </div>
          <div class="info-text">
            <span class="table-name">分组管理</span>
            <span class="db-name">Group Management</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-button type="primary" :icon="Plus" @click="showAddDialog">
          新增分组
        </el-button>
      </div>
    </div>

    <div class="main-content">
      <div class="tree-section">
        <div class="section-label">
          <el-icon><Folder /></el-icon> 分组目录
        </div>
        <el-tree
          class="group-tree"
          :data="groupTreeData"
          :props="{ label: 'groupName', children: 'children' }"
          node-key="id"
          :current-node-key="selectedGroupId"
          @node-click="handleGroupClick"
          highlight-current
          default-expand-all
          :expand-on-click-node="false"
        >
          <template #default="{ node, data }">
            <div class="tree-node">
              <div class="node-info">
                <el-icon class="folder-icon"><FolderOpened /></el-icon>
                <span class="node-name">{{ data.groupName }}</span>
                <el-tag size="small" type="info" class="node-count">
                  {{ getTableCountByGroup(data.id) }} 表
                </el-tag>
              </div>
              <div class="node-actions" @click.stop>
                <el-dropdown trigger="click">
                  <el-button type="primary" link size="small">
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item @click="showEditDialog(data)">
                        <el-icon><Edit /></el-icon> 编辑分组
                      </el-dropdown-item>
                      <el-dropdown-item @click="showMoveTableDialog(data)" v-if="getTableCountByGroup(data.id) > 0">
                        <el-icon><Sort /></el-icon> 移动表
                      </el-dropdown-item>
                      <el-dropdown-item divided @click="handleDeleteGroup(data)" :disabled="getTableCountByGroup(data.id) > 0">
                        <el-icon><Delete /></el-icon> 删除分组
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </template>
        </el-tree>
      </div>

      <div class="table-section">
        <div class="section-header">
          <div class="section-title">
            <el-icon><Grid /></el-icon>
            {{ selectedGroup ? selectedGroup.groupName : '请选择分组' }} - 数据表
          </div>
          <div class="table-toolbar">
            <el-input
              v-model="searchText"
              placeholder="搜索表名..."
              :prefix-icon="Search"
              clearable
              style="width: 240px"
            />
            <el-button @click="showBatchMoveDialog" :disabled="selectedTables.length === 0">
              <el-icon><Sort /></el-icon> 批量移动 ({{ selectedTables.length }})
            </el-button>
          </div>
        </div>

        <el-table
          :data="filteredTables"
          style="width: 100%"
          v-loading="loading"
          @selection-change="handleTableSelection"
          stripe
        >
          <el-table-column type="selection" width="50" />
          <el-table-column prop="tableName" label="表名" min-width="150">
            <template #default="{ row }">
              <div class="table-name-cell">
                <el-icon class="table-icon"><Grid /></el-icon>
                <span>{{ row.tableName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
          <el-table-column prop="recordCount" label="记录数" width="100" align="center">
            <template #default="{ row }">
              <el-tag type="info" size="small">{{ row.recordCount || 0 }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="columnCount" label="字段数" width="100" align="center">
            <template #default="{ row }">
              <el-tag type="success" size="small">{{ row.columnCount || 0 }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="moveSingleTable(row)">
                <el-icon><Sort /></el-icon> 移动
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="!selectedGroup" description="请选择一个分组查看数据表" :image-size="80" />
        <el-empty v-else-if="currentGroupTables.length === 0" description="该分组下暂无数据表" :image-size="80" />
      </div>
    </div>

    <!-- 新增/编辑分组弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分组' : '新增分组'" width="500px">
      <el-form :model="groupForm" label-width="100px">
        <el-form-item label="分组名称" required>
          <el-input v-model="groupForm.groupName" placeholder="请输入分组名称" />
        </el-form-item>
        <el-form-item label="分组编码">
          <el-input v-model="groupForm.groupCode" placeholder="请输入分组编码（可选）" />
        </el-form-item>
        <el-form-item label="父级分组">
          <el-tree-select
            v-model="groupForm.parentId"
            :data="groupTreeData"
            :props="{ label: 'groupName', children: 'children' }"
            clearable
            check-strictly
            placeholder="选择父级分组（可选）"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="groupForm.sortOrder" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="groupForm.description" type="textarea" :rows="3" placeholder="请输入描述（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 移动数据表弹窗 -->
    <el-dialog v-model="moveDialogVisible" title="移动数据表" width="550px">
      <div class="move-dialog-content">
        <div class="move-info">
          <span class="move-label">将移动以下表：</span>
          <div class="move-tags">
            <el-tag v-for="t in tablesToMove" :key="t.tableName" closable @close="removeTableToMove(t)" style="margin: 4px">
              {{ t.tableName }}
            </el-tag>
            <el-empty v-if="tablesToMove.length === 0" description="暂未选择要移动的表" :image-size="40" />
          </div>
        </div>
        <el-divider />
        <div class="target-group">
          <span class="move-label">目标分组：</span>
          <el-tree-select
            v-model="targetGroupId"
            :data="groupTreeData"
            :props="{ label: 'groupName', children: 'children' }"
            clearable
            check-strictly
            placeholder="请选择目标分组（不选为未分组）"
            style="width: 100%; margin-top: 12px"
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="moveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleMoveTables" :loading="moving" :disabled="tablesToMove.length === 0">
          确定移动
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Folder, FolderOpened, Plus, Edit, Delete, MoreFilled, Sort, Grid, Search } from '@element-plus/icons-vue'
import {
  getTableGroups,
  getTableGroupTree,
  createTableGroup,
  updateTableGroup,
  deleteTableGroup,
  updateTableGroupForTable,
  getTableList
} from '@/api/dataCenter'

const loading = ref(false)
const groups = ref([])
const allTables = ref([])
const selectedGroupId = ref(null)
const selectedGroup = ref(null)
const selectedTables = ref([])
const tablesToMove = ref([])
const targetGroupId = ref(null)
const searchText = ref('')

const dialogVisible = ref(false)
const moveDialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const moving = ref(false)

const groupForm = ref({
  id: null,
  groupName: '',
  groupCode: '',
  parentId: null,
  sortOrder: 0,
  description: ''
})

const groupTreeData = computed(() => {
  const map = {}
  const roots = []
  
  groups.value.forEach(g => {
    map[g.id] = { ...g, children: [] }
  })
  
  groups.value.forEach(g => {
    const node = map[g.id]
    if (g.parentId && map[g.parentId]) {
      map[g.parentId].children.push(node)
    } else {
      roots.push(node)
    }
  })
  
  return roots
})

const currentGroupTables = computed(() => {
  if (!selectedGroupId.value) return []
  return allTables.value.filter(t => t.groupId === selectedGroupId.value)
})

const filteredTables = computed(() => {
  if (!searchText.value) return currentGroupTables.value
  const search = searchText.value.toLowerCase()
  return currentGroupTables.value.filter(t => 
    t.tableName.toLowerCase().includes(search) || 
    (t.description && t.description.toLowerCase().includes(search))
  )
})

const getTableCountByGroup = (groupId) => {
  return allTables.value.filter(t => t.groupId === groupId).length
}

const loadData = async () => {
  loading.value = true
  try {
    const [groupsRes, tablesRes] = await Promise.all([
      getTableGroups(),
      getTableList()
    ])
    
    if (groupsRes.code === 200 || groupsRes.code === 0) {
      groups.value = groupsRes.data || []
    }
    if (tablesRes.code === 200 || tablesRes.code === 0) {
      allTables.value = tablesRes.data || []
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleGroupClick = (data) => {
  selectedGroupId.value = data.id
  selectedGroup.value = data
  selectedTables.value = []
}

const showAddDialog = () => {
  isEdit.value = false
  groupForm.value = {
    id: null,
    groupName: '',
    groupCode: '',
    parentId: null,
    sortOrder: 0,
    description: ''
  }
  dialogVisible.value = true
}

const showEditDialog = (data) => {
  isEdit.value = true
  groupForm.value = {
    id: data.id,
    groupName: data.groupName,
    groupCode: data.groupCode || '',
    parentId: data.parentId || null,
    sortOrder: data.sortOrder || 0,
    description: data.description || ''
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!groupForm.value.groupName || !groupForm.value.groupName.trim()) {
    ElMessage.warning('请输入分组名称')
    return
  }
  
  saving.value = true
  try {
    const data = {
      groupName: groupForm.value.groupName,
      groupCode: groupForm.value.groupCode,
      parentId: groupForm.value.parentId,
      sortOrder: groupForm.value.sortOrder,
      description: groupForm.value.description
    }
    
    let res
    if (isEdit.value) {
      res = await updateTableGroup(groupForm.value.id, data)
    } else {
      res = await createTableGroup(data)
    }
    
    if (res.code === 200 || res.code === 0) {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      await loadData()
    }
  } catch (error) {
    console.error('保存分组失败:', error)
  } finally {
    saving.value = false
  }
}

const handleDeleteGroup = async (data) => {
  const tableCount = getTableCountByGroup(data.id)
  if (tableCount > 0) {
    ElMessage.warning(`该分组下有 ${tableCount} 个数据表，请先移动这些表`)
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要删除分组「${data.groupName}」吗？`,
      '删除确认',
      { type: 'warning' }
    )
    
    const res = await deleteTableGroup(data.id)
    if (res.code === 200 || res.code === 0) {
      ElMessage.success('删除成功')
      if (selectedGroupId.value === data.id) {
        selectedGroupId.value = null
        selectedGroup.value = null
      }
      await loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除分组失败:', error)
    }
  }
}

const handleTableSelection = (selection) => {
  selectedTables.value = selection
}

const showMoveTableDialog = (group) => {
  tablesToMove.value = allTables.value.filter(t => t.groupId === group.id)
  targetGroupId.value = null
  moveDialogVisible.value = true
}

const showBatchMoveDialog = () => {
  tablesToMove.value = [...selectedTables.value]
  targetGroupId.value = null
  moveDialogVisible.value = true
}

const moveSingleTable = (table) => {
  tablesToMove.value = [table]
  targetGroupId.value = null
  moveDialogVisible.value = true
}

const removeTableToMove = (table) => {
  tablesToMove.value = tablesToMove.value.filter(t => t.tableName !== table.tableName)
}

const handleMoveTables = async () => {
  if (tablesToMove.value.length === 0) {
    ElMessage.warning('请选择要移动的表')
    return
  }
  
  moving.value = true
  try {
    for (const table of tablesToMove.value) {
      await updateTableGroupForTable(table.tableName, {
        groupId: targetGroupId.value,
        groupName: groups.value.find(g => g.id === targetGroupId.value)?.groupName || null
      })
    }
    
    ElMessage.success(`成功移动 ${tablesToMove.value.length} 个表`)
    moveDialogVisible.value = false
    selectedTables.value = []
    await loadData()
  } catch (error) {
    console.error('移动表失败:', error)
    ElMessage.error('移动失败')
  } finally {
    moving.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.group-manage-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.view-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: white;
  border-bottom: 1px solid #e4e7ed;
}

.header-left {
  display: flex;
  align-items: center;
}

.table-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.info-text {
  display: flex;
  flex-direction: column;
}

.table-name {
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.db-name {
  font-size: 13px;
  color: #9ca3af;
  margin-top: 2px;
}

.header-right {
  display: flex;
  gap: 12px;
}

.main-content {
  flex: 1;
  display: flex;
  gap: 20px;
  padding: 20px;
  overflow: hidden;
}

.tree-section {
  width: 320px;
  background: white;
  border-radius: 12px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.section-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  padding: 8px 12px;
  background: #f9fafb;
  border-radius: 8px;
  margin-bottom: 12px;
}

.group-tree {
  flex: 1;
  overflow-y: auto;
  padding: 4px;
}

.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 6px 8px;
  border-radius: 6px;
}

.tree-node:hover {
  background: #f3f4f6;
}

.node-info {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.folder-icon {
  color: #f59e0b;
  flex-shrink: 0;
}

.node-name {
  font-size: 14px;
  color: #374151;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.node-count {
  flex-shrink: 0;
  margin-left: 4px;
}

.node-actions {
  flex-shrink: 0;
}

.table-section {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.table-toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.table-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.table-icon {
  color: #3b82f6;
}

.move-dialog-content {
  padding: 8px 0;
}

.move-info,
.target-group {
  padding: 8px 0;
}

.move-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 8px;
}

.move-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  min-height: 40px;
}

:deep(.el-tree-node__content) {
  height: 36px;
  border-radius: 6px;
  padding: 0 8px;
}

:deep(.el-tree-node__content:hover) {
  background-color: #f3f4f6;
}

:deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: #eef2ff;
}
</style>
