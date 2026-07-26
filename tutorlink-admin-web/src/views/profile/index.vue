<template>
  <div class="profile-page">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item>首页</el-breadcrumb-item>
      <el-breadcrumb-item>个人中心</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="profile-grid">
      <!-- 左侧：账号信息卡 -->
      <div class="panel-card info-card" v-loading="loading">
        <el-avatar :size="72" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
        <div class="info-name">{{ info.name || '—' }}</div>
        <el-tag size="small" effect="plain">{{ info.role || '—' }}</el-tag>
        <ul class="info-list">
          <li class="info-item">
            <span class="info-label">登录账号</span>
            <span class="info-value">{{ info.username || '—' }}</span>
          </li>
          <li class="info-item">
            <span class="info-label">手机号</span>
            <span class="info-value">{{ info.phone || '未填写' }}</span>
          </li>
          <li class="info-item">
            <span class="info-label">角色编码</span>
            <span class="info-value">{{ info.roleCode || '—' }}</span>
          </li>
          <li class="info-item">
            <span class="info-label">最后登录</span>
            <span class="info-value">{{ info.lastLogin || '—' }}</span>
          </li>
        </ul>
      </div>

      <!-- 右侧：资料编辑 / 修改密码 -->
      <div class="panel-card">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本资料" name="basic">
            <el-form :model="basicForm" label-width="90px" class="profile-form">
              <el-form-item label="姓名" required>
                <el-input v-model="basicForm.name" maxlength="20" placeholder="请输入姓名" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="basicForm.phone" maxlength="11" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="登录账号">
                <el-input :model-value="info.username" disabled />
              </el-form-item>
              <el-form-item label="所属角色">
                <el-input :model-value="info.role" disabled />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="basicSaving" @click="saveBasic">保存资料</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="修改密码" name="password">
            <el-form :model="pwdForm" label-width="90px" class="profile-form">
              <el-form-item label="原密码" required>
                <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
              </el-form-item>
              <el-form-item label="新密码" required>
                <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="6-20 位新密码" />
              </el-form-item>
              <el-form-item label="确认新密码" required>
                <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="pwdSaving" @click="savePassword">确认修改</el-button>
                <span class="pwd-tip">修改成功后需要重新登录</span>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'
import { getToken, getAdmin, setAuth, clearAuth } from '@/api/request'

const route = useRoute()
const router = useRouter()

const activeTab = ref(route.query.tab === 'password' ? 'password' : 'basic')

const loading = ref(false)
const info = ref<Record<string, any>>({})
const basicForm = ref({ name: '', phone: '' })

const loadInfo = async () => {
  loading.value = true
  try {
    info.value = await authApi.info()
    basicForm.value = { name: info.value.name || '', phone: info.value.phone || '' }
  } finally {
    loading.value = false
  }
}

onMounted(loadInfo)

// ==================== 基本资料 ====================
const basicSaving = ref(false)

const saveBasic = async () => {
  if (!basicForm.value.name.trim()) {
    ElMessage.warning('请输入姓名')
    return
  }
  // 手机号未变更（可能是脱敏值）时跳过格式校验
  const phoneChanged = basicForm.value.phone !== (info.value.phone || '')
  if (phoneChanged && basicForm.value.phone && !/^1\d{10}$/.test(basicForm.value.phone)) {
    ElMessage.warning('手机号格式不正确')
    return
  }
  basicSaving.value = true
  try {
    const updated = await authApi.updateProfile({
      name: basicForm.value.name.trim(),
      phone: basicForm.value.phone
    })
    info.value = updated
    // 同步本地登录态中的管理员信息（顶栏姓名等）
    const admin = getAdmin()
    if (admin) {
      setAuth(getToken(), { ...admin, name: updated.name })
    }
    ElMessage.success('资料已保存')
  } finally {
    basicSaving.value = false
  }
}

// ==================== 修改密码 ====================
const pwdSaving = ref(false)
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const savePassword = async () => {
  const { oldPassword, newPassword, confirmPassword } = pwdForm.value
  if (!oldPassword || !newPassword || !confirmPassword) {
    ElMessage.warning('请填写完整密码信息')
    return
  }
  if (newPassword.length < 6 || newPassword.length > 20) {
    ElMessage.warning('新密码长度需为 6-20 位')
    return
  }
  if (newPassword !== confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  pwdSaving.value = true
  try {
    await authApi.updatePassword({ oldPassword, newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    clearAuth()
    router.push('/login')
  } finally {
    pwdSaving.value = false
  }
}
</script>

<style scoped>
.breadcrumb {
  margin-bottom: 16px;
}

.profile-grid {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 16px;
  align-items: start;
}

.panel-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(21, 34, 66, 0.06);
}

.info-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.info-name {
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
}

.info-list {
  width: 100%;
  margin-top: 14px;
  border-top: 1px solid #f0f2f5;
}

.info-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #f7f8fa;
}

.info-label {
  font-size: 13px;
  color: #909399;
}

.info-value {
  font-size: 13px;
  color: #303133;
}

.profile-form {
  max-width: 460px;
  margin-top: 8px;
}

.pwd-tip {
  margin-left: 12px;
  font-size: 12px;
  color: #909399;
}

@media (max-width: 1024px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}
</style>
