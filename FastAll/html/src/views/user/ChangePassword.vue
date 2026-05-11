<template>
  <div class="password-container">
    <div class="password-card">
      <div class="card-header">
        <el-icon class="header-icon"><Key /></el-icon>
        <h2 class="card-title">修改密码</h2>
        <p class="card-desc">请输入当前密码和新密码来完成修改</p>
      </div>

      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef" 
        label-width="120px" 
        class="password-form"
      >
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input 
            v-model="form.oldPassword" 
            type="password" 
            placeholder="请输入当前密码"
            show-password
          />
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="form.newPassword" 
            type="password" 
            placeholder="请输入新密码（至少8位，包含字母和数字）"
            show-password
          />
        </el-form-item>

        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>

        <el-form-item class="form-actions">
          <el-button @click="resetForm" class="cancel-btn">取消</el-button>
          <el-button 
            type="primary" 
            @click="submitForm" 
            :loading="loading"
            class="submit-btn"
          >
            <el-icon><Refresh /></el-icon>
            修改密码
          </el-button>
        </el-form-item>
      </el-form>

      <div class="password-tips">
        <h4 class="tips-title">密码安全建议</h4>
        <ul class="tips-list">
          <li><el-icon><CircleCheck /></el-icon>密码长度至少8个字符</li>
          <li><el-icon><CircleCheck /></el-icon>建议包含大小写字母和数字</li>
          <li><el-icon><CircleCheck /></el-icon>不要使用常见的单词或生日</li>
          <li><el-icon><CircleCheck /></el-icon>定期更换密码以保证安全</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Key, Refresh, CircleCheck } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api/user'

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const rules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为6位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, message: '密码长度至少为8位', trigger: 'blur' },
    { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,}$/, message: '密码需包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (value !== form.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ]
}

const resetForm = () => {
  formRef.value.resetFields()
}

const submitForm = async () => {
  if (!formRef.value) return
  
  formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const res = await changePassword({
        oldPassword: form.oldPassword,
        newPassword: form.newPassword,
        confirmPassword: form.confirmPassword
      })

      if (res.code === 0 || res.code === 200) {
        ElMessage.success('密码修改成功，请重新登录')
        localStorage.removeItem('token')
        setTimeout(() => {
          window.location.href = '/login'
        }, 1500)
      } else {
        ElMessage.error(res.msg || '密码修改失败')
      }
    } catch (error) {
      console.error('修改密码失败:', error)
      ElMessage.error('密码修改失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.password-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.password-card {
  width: 100%;
  max-width: 480px;
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
}

.header-icon {
  font-size: 48px;
  color: #667eea;
  margin-bottom: 16px;
}

.card-title {
  font-size: 24px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 8px;
}

.card-desc {
  font-size: 14px;
  color: #888;
  margin: 0;
}

.password-form {
  margin-bottom: 24px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

.cancel-btn {
  padding: 0 24px;
}

.submit-btn {
  padding: 0 32px;
}

.password-tips {
  background: #f8fafc;
  border-radius: 12px;
  padding: 20px;
  margin-top: 16px;
}

.tips-title {
  font-size: 14px;
  font-weight: 600;
  color: #334155;
  margin: 0 0 12px;
}

.tips-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.tips-list li {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #64748b;
  padding: 6px 0;
}

.tips-list li .el-icon {
  color: #10b981;
  font-size: 14px;
}
</style>
