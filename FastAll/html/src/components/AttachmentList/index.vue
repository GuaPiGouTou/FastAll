<template>
  <div class="attachment-list">
    <!-- 只读模式显示 -->
    <div v-if="disabled" class="attachment-display">
      <div v-if="isSingleMode && value" class="single-attachment">
        <div class="file-item" @click="previewFile(value)">
          <div class="file-icon">
            <img v-if="isImage(value)" :src="value" class="file-preview" />
            <el-icon v-else size="24" color="#909399"><Document /></el-icon>
          </div>
          <div class="file-info">
            <div class="file-name">{{ getFileName(value) }}</div>
          </div>
        </div>
      </div>
      <div v-else-if="!isSingleMode && Array.isArray(value) && value.length > 0" class="multiple-attachments">
        <div v-for="(file, index) in value" :key="index" class="file-item" @click="previewFile(file)">
          <div class="file-icon">
            <img v-if="isImage(file)" :src="file" class="file-preview" />
            <el-icon v-else size="20" color="#909399"><Document /></el-icon>
          </div>
          <div class="file-info">
            <div class="file-name">{{ getFileName(file) }}</div>
          </div>
        </div>
      </div>
      <div v-else class="no-attachment">
        <el-icon size="24" color="#c0c4cc"><Paperclip /></el-icon>
        <span>{{ placeholder || '无附件' }}</span>
      </div>
    </div>

    <!-- 可编辑模式 -->
    <div v-else class="attachment-editor" @click="openAttachmentDialog">
      <div v-if="isSingleMode && value" class="single-attachment">
        <div class="file-item">
          <div class="file-icon">
            <img v-if="isImage(value)" :src="value" class="file-preview" />
            <el-icon v-else size="24" color="#909399"><Document /></el-icon>
          </div>
          <div class="file-info">
            <div class="file-name">{{ getFileName(value) }}</div>
            <div class="file-action">点击更换文件</div>
          </div>
          <div class="file-actions">
            <el-button size="small" type="text" @click.stop="removeFile">
              <el-icon color="#f56c6c"><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
      <div v-else-if="!isSingleMode && Array.isArray(value) && value.length > 0" class="multiple-attachments">
        <div v-for="(file, index) in value" :key="index" class="file-item">
          <div class="file-icon">
            <img v-if="isImage(file)" :src="file" class="file-preview" />
            <el-icon v-else size="20" color="#909399"><Document /></el-icon>
          </div>
          <div class="file-info">
            <div class="file-name">{{ getFileName(file) }}</div>
          </div>
          <div class="file-actions">
            <el-button size="small" type="text" @click.stop="removeFile(index)">
              <el-icon color="#f56c6c"><Delete /></el-icon>
            </el-button>
          </div>
        </div>
        <div class="add-more" @click.stop="openAttachmentDialog">
          <el-icon size="20" color="#409eff"><Plus /></el-icon>
          <span>添加更多文件</span>
        </div>
      </div>
      <div v-else class="add-attachment" @click.stop="openAttachmentDialog">
        <el-icon size="32" color="#c0c4cc"><UploadFilled /></el-icon>
        <div class="add-text">{{ placeholder || '点击添加附件' }}</div>
      </div>
    </div>

    <!-- 附件管理弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isSingleMode ? '管理附件' : '管理附件（多文件）'"
      width="500px"
    >
      <div class="dialog-content">
        <!-- 附件列表 -->
        <div class="attachment-list-in-dialog">
          <div v-if="isSingleMode && dialogValue" class="file-item-in-dialog">
            <div class="file-icon">
              <img v-if="isImage(dialogValue)" :src="dialogValue" class="file-preview" />
              <el-icon v-else size="24" color="#909399"><Document /></el-icon>
            </div>
            <div class="file-info">
              <div class="file-name">{{ getFileName(dialogValue) }}</div>
            </div>
            <div class="file-actions">
              <el-button size="small" type="text" @click="removeDialogFile">
                <el-icon color="#f56c6c"><Delete /></el-icon>
              </el-button>
            </div>
          </div>
          <div v-else-if="!isSingleMode && Array.isArray(dialogValue) && dialogValue.length > 0" class="file-list-in-dialog">
            <div v-for="(file, index) in dialogValue" :key="index" class="file-item-in-dialog">
              <div class="file-icon">
                <img v-if="isImage(file)" :src="file" class="file-preview" />
                <el-icon v-else size="20" color="#909399"><Document /></el-icon>
              </div>
              <div class="file-info">
                <div class="file-name">{{ getFileName(file) }}</div>
              </div>
              <div class="file-actions">
                <el-button size="small" type="text" @click="removeDialogFile(index)">
                  <el-icon color="#f56c6c"><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
          <div v-else class="no-attachment-in-dialog">
            <el-icon size="32" color="#c0c4cc"><Paperclip /></el-icon>
            <span>暂无附件</span>
          </div>
        </div>

        <!-- 上传区域 -->
        <div class="upload-section">
          <el-upload
            class="uploader"
            :action="uploadAction"
            :multiple="!isSingleMode"
            :limit="isSingleMode ? 1 : 10"
            :on-success="handleUpload"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :accept="accept"
            :headers="uploadHeaders"
            :with-credentials="true"
          >
            <el-button type="primary" size="small">
              <el-icon><Upload /></el-icon>
              {{ isSingleMode ? '选择文件' : '添加文件' }}
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                {{ accept ? `支持的文件类型: ${accept}` : '支持所有文件类型' }}
                {{ maxSize ? `，最大文件大小: ${maxSize}MB` : '' }}
              </div>
            </template>
          </el-upload>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmDialog">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document,
  Paperclip,
  UploadFilled,
  Plus,
  Delete,
  Upload
} from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: [String, Array],
    default: ''
  },
  type: {
    type: String,
    default: 'single',
    validator: (value) => ['single', 'multiple'].includes(value)
  },
  accept: {
    type: String,
    default: ''
  },
  maxSize: {
    type: Number,
    default: 100
  },
  disabled: {
    type: Boolean,
    default: false
  },
  placeholder: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const dialogVisible = ref(false)
const dialogValue = ref([])
const uploadAction = ref('/api/file/upload')

const uploadHeaders = ref({
  'satoken': localStorage.getItem('token') || '',
  'Authorization': 'Bearer ' + (localStorage.getItem('token') || '')
})

const isSingleMode = computed(() => props.type === 'single')

const value = computed({
  get: () => props.modelValue,
  set: (newValue) => emit('update:modelValue', newValue)
})

// 监听值变化，同步到弹窗数据
watch(
  () => props.modelValue,
  (newVal) => {
    if (isSingleMode.value) {
      dialogValue.value = newVal || ''
    } else {
      if (Array.isArray(newVal)) {
        dialogValue.value = [...newVal]
      } else if (typeof newVal === 'string' && newVal) {
        dialogValue.value = newVal.split(',').filter(item => item.trim())
      } else {
        dialogValue.value = []
      }
    }
  },
  { immediate: true }
)

const openAttachmentDialog = () => {
  dialogVisible.value = true
}

const handleUpload = (res) => {
  if (res.code === 200 || res.code === 0) {
    if (isSingleMode.value) {
      dialogValue.value = res.data
    } else {
      if (!Array.isArray(dialogValue.value)) {
        dialogValue.value = []
      }
      dialogValue.value.push(res.data)
    }
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const handleUploadError = (error) => {
  console.error('Upload error:', error)
  ElMessage.error('文件上传失败，请检查网络连接')
}

const beforeUpload = (file) => {
  const maxSizeBytes = props.maxSize * 1024 * 1024
  if (file.size > maxSizeBytes) {
    ElMessage.error(`文件大小不能超过 ${props.maxSize}MB`)
    return false
  }
  return true
}

const removeFile = (index) => {
  if (isSingleMode.value) {
    value.value = ''
  } else {
    if (Array.isArray(value.value)) {
      const newValue = [...value.value]
      newValue.splice(index, 1)
      value.value = newValue
    }
  }
}

const removeDialogFile = (index) => {
  if (isSingleMode.value) {
    dialogValue.value = ''
  } else {
    if (Array.isArray(dialogValue.value)) {
      dialogValue.value.splice(index, 1)
    }
  }
}

const confirmDialog = () => {
  if (isSingleMode.value) {
    value.value = dialogValue.value
  } else {
    value.value = dialogValue.value
  }
  dialogVisible.value = false
}

const previewFile = (fileUrl) => {
  if (isImage(fileUrl)) {
    // 这里可以集成图片预览组件
    window.open(fileUrl, '_blank')
  } else if (isVideo(fileUrl)) {
    // 视频文件也在新窗口打开预览
    window.open(fileUrl, '_blank')
  } else {
    // 下载文件
    window.open(fileUrl, '_blank')
  }
}

const isImage = (fileName) => {
  if (!fileName) return false
  return /\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(fileName)
}

const isVideo = (fileName) => {
  if (!fileName) return false
  return /\.(mp4|avi|mov|wmv|flv|mkv)$/i.test(fileName)
}

const getFileName = (fileUrl) => {
  if (!fileUrl) return ''
  return fileUrl.split('/').pop()
}
</script>

<style scoped>
.attachment-list {
  width: 100%;
}

/* 只读模式 */
.attachment-display {
  width: 100%;
}

.single-attachment {
  width: 100%;
}

.multiple-attachments {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  width: 100%;
}

.file-item {
  display: flex;
  align-items: center;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
  cursor: pointer;
  transition: all 0.3s;
}

.file-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}

.file-icon {
  margin-right: 12px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9f9f9;
  border-radius: 4px;
  overflow: hidden;
}

.file-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.file-info {
  flex: 1;
  min-width: 0;
}

.file-name {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-action {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.file-actions {
  margin-left: 8px;
}

.no-attachment {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  color: #c0c4cc;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  justify-content: center;
}

/* 可编辑模式 */
.attachment-editor {
  width: 100%;
  cursor: pointer;
}

.add-attachment {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  color: #909399;
  transition: border-color 0.3s;
}

.add-attachment:hover {
  border-color: #409eff;
  color: #409eff;
}

.add-text {
  margin-top: 8px;
  font-size: 14px;
}

.add-more {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  color: #409eff;
  cursor: pointer;
  transition: all 0.3s;
  margin-top: 8px;
}

.add-more:hover {
  border-color: #409eff;
  background: #ecf5ff;
}

/* 弹窗样式 */
.dialog-content {
  padding: 0 20px;
}

.attachment-list-in-dialog {
  margin-bottom: 20px;
  max-height: 300px;
  overflow-y: auto;
}

.file-item-in-dialog {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
  margin-bottom: 10px;
}

.file-list-in-dialog {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.no-attachment-in-dialog {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
  color: #c0c4cc;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  justify-content: center;
}

.upload-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.uploader {
  width: 100%;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>