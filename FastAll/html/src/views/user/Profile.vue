<template>
  <div class="profile-container">
    <div class="profile-card">
      <div class="card-header">
        <div class="avatar-section">
          <el-avatar :size="120" src="/logo.jpg" class="profile-avatar" />
          <el-button type="primary" size="small" class="upload-btn">
            <el-icon><Camera /></el-icon>
            更换头像
          </el-button>
        </div>
        <div class="user-info">
          <h2 class="user-name">{{ userInfo.username }}</h2>
          <p class="user-role">{{ userInfo.roleName || '普通用户' }}</p>
          <p class="user-email">{{ userInfo.email || '未绑定邮箱' }}</p>
        </div>
      </div>

      <div class="card-body">
        <el-tabs v-model="activeTab" class="profile-tabs">
          <el-tab-pane name="basic">
            <template #label>
              <el-icon><User /></el-icon>
              <span>基本信息</span>
            </template>
            <el-form :model="basicForm" label-width="100px" class="info-form">
              <el-form-item label="用户名">
                <el-input v-model="basicForm.username" disabled />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="basicForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="basicForm.email" type="email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="basicForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="性别">
                <el-select v-model="basicForm.gender">
                  <el-option label="男" value="male" />
                  <el-option label="女" value="female" />
                  <el-option label="保密" value="secret" />
                </el-select>
              </el-form-item>
              <el-form-item label="个人简介">
                <el-input v-model="basicForm.bio" type="textarea" :rows="3" placeholder="简单介绍一下自己" />
              </el-form-item>
              <el-form-item class="form-actions">
                <el-button type="primary" @click="saveBasicInfo" :loading="saving">
                  <el-icon><DocumentChecked /></el-icon>
                  保存信息
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <el-tab-pane name="security">
            <template #label>
              <el-icon><Lock /></el-icon>
              <span>安全设置</span>
            </template>
            <div class="security-options">
              <div class="security-item">
                <div class="item-left">
                  <el-icon class="item-icon"><Key /></el-icon>
                  <div class="item-info">
                    <h4 class="item-title">修改密码</h4>
                    <p class="item-desc">定期更换密码可以提高账户安全性</p>
                  </div>
                </div>
                <el-button type="primary" text @click="goToChangePassword">
                  <span>修改</span>
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>

              <div class="security-item">
                <div class="item-left">
                  <el-icon class="item-icon"><Message /></el-icon>
                  <div class="item-info">
                    <h4 class="item-title">绑定邮箱</h4>
                    <p class="item-desc">{{ userInfo.email ? '已绑定: ' + userInfo.email : '未绑定邮箱' }}</p>
                  </div>
                </div>
                <el-button type="primary" text>
                  <span>{{ userInfo.email ? '更换' : '绑定' }}</span>
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>

              <div class="security-item">
                <div class="item-left">
                  <el-icon class="item-icon"><Phone /></el-icon>
                  <div class="item-info">
                    <h4 class="item-title">绑定手机</h4>
                    <p class="item-desc">{{ userInfo.phone ? '已绑定: ' + userInfo.phone : '未绑定手机' }}</p>
                  </div>
                </div>
                <el-button type="primary" text>
                  <span>{{ userInfo.phone ? '更换' : '绑定' }}</span>
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>

              <div class="security-item">
                <div class="item-left">
                  <el-icon class="item-icon"><Lock /></el-icon>
                  <div class="item-info">
                    <h4 class="item-title">双因素认证</h4>
                    <p class="item-desc">开启后登录需要额外验证</p>
                  </div>
                </div>
                <el-switch v-model="securitySettings.twoFactorEnabled" />
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane name="activity">
            <template #label>
              <el-icon><Clock /></el-icon>
              <span>登录记录</span>
            </template>
            <el-table :data="loginHistory" style="width: 100%" border size="small">
              <el-table-column prop="loginTime" label="登录时间" width="180" />
              <el-table-column prop="ipAddress" label="登录IP" width="150" />
              <el-table-column prop="location" label="登录地点" width="150" />
              <el-table-column prop="device" label="设备信息" />
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'success' ? 'success' : 'danger'">
                    {{ scope.row.status === 'success' ? '成功' : '失败' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Camera, User, Lock, Key, Message, Phone, 
  Clock, ArrowRight, DocumentChecked 
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('basic')
const saving = ref(false)

const userInfo = computed(() => userStore.userInfo)

const basicForm = reactive({
  username: userInfo.value.username || '',
  nickname: userInfo.value.nickname || '',
  email: userInfo.value.email || '',
  phone: userInfo.value.phone || '',
  gender: userInfo.value.gender || 'secret',
  bio: userInfo.value.bio || ''
})

const securitySettings = reactive({
  twoFactorEnabled: false
})

const loginHistory = ref([
  {
    id: 1,
    loginTime: '2026-05-02 15:30:00',
    ipAddress: '192.168.1.100',
    location: '北京市',
    device: 'Chrome 120.0.0.0 (Windows 10)',
    status: 'success'
  },
  {
    id: 2,
    loginTime: '2026-05-01 09:15:00',
    ipAddress: '192.168.1.101',
    location: '北京市',
    device: 'Safari 17.0 (Mac OS)',
    status: 'success'
  },
  {
    id: 3,
    loginTime: '2026-04-30 14:22:00',
    ipAddress: '10.0.0.50',
    location: '上海市',
    device: 'Edge 120.0.0.0 (Windows 11)',
    status: 'success'
  },
  {
    id: 4,
    loginTime: '2026-04-29 18:45:00',
    ipAddress: '192.168.1.99',
    location: '北京市',
    device: 'Chrome 119.0.0.0 (Windows 10)',
    status: 'failure'
  },
  {
    id: 5,
    loginTime: '2026-04-28 10:00:00',
    ipAddress: '192.168.1.100',
    location: '北京市',
    device: 'Chrome 120.0.0.0 (Windows 10)',
    status: 'success'
  }
])

const saveBasicInfo = () => {
  saving.value = true
  setTimeout(() => {
    ElMessage.success('信息保存成功')
    saving.value = false
  }, 1000)
}

const goToChangePassword = () => {
  router.push('/user/change-password')
}
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 30px;
}

.profile-card {
  max-width: 800px;
  margin: 0 auto;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 30px;
  padding: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.avatar-section {
  position: relative;
}

.profile-avatar {
  border: 4px solid rgba(255, 255, 255, 0.5);
}

.upload-btn {
  position: absolute;
  bottom: -5px;
  right: -5px;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px;
}

.user-role {
  font-size: 14px;
  opacity: 0.9;
  margin: 0 0 4px;
}

.user-email {
  font-size: 13px;
  opacity: 0.7;
  margin: 0;
}

.card-body {
  padding: 30px;
}

.profile-tabs {
  --el-tabs-header-text-color: #64748b;
  --el-tabs-header-active-text-color: #667eea;
  --el-tabs-header-active-border-color: #667eea;
}

.info-form {
  max-width: 500px;
}

.form-actions {
  padding-left: 100px;
}

.security-options {
  max-width: 500px;
}

.security-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  margin-bottom: 12px;
}

.security-item:last-child {
  margin-bottom: 0;
}

.item-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.item-icon {
  font-size: 24px;
  color: #667eea;
}

.item-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 4px;
}

.item-desc {
  font-size: 13px;
  color: #64748b;
  margin: 0;
}
</style>
