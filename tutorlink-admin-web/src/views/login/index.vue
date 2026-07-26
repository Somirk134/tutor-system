<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-brand">
        <div class="brand-logo">
          <el-icon :size="26" color="#fff"><School /></el-icon>
        </div>
        <div class="brand-name">TutorLink</div>
        <div class="brand-sub">家教平台管理系统</div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="onLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button class="login-btn" type="primary" :loading="loading" @click="onLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-tip">默认账号 admin / admin123</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { authApi } from '@/api'
import { setAuth } from '@/api/request'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({ username: '', password: '' })

const rules: FormRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const onLogin = async () => {
  await formRef.value?.validate().catch(() => Promise.reject())
  loading.value = true
  try {
    const data = await authApi.login({ username: form.username, password: form.password })
    const { token, ...admin } = data
    setAuth(token, admin)
    ElMessage.success(`欢迎回来，${admin.name || admin.username}！`)
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #141d38 0%, #1c2f66 55%, #3b6ef5 100%);
}

.login-card {
  width: 380px;
  background: #fff;
  border-radius: 12px;
  padding: 40px 36px 28px;
  box-shadow: 0 12px 40px rgba(9, 17, 40, 0.35);
}

.login-brand {
  text-align: center;
  margin-bottom: 30px;
}

.brand-logo {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: #3b6ef5;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 12px;
}

.brand-name {
  font-size: 22px;
  font-weight: 700;
  color: #1f2d3d;
}

.brand-sub {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.login-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  letter-spacing: 4px;
  background: #141d38;
  border: none;
}

.login-btn:hover {
  background: #1c2747;
}

.login-tip {
  text-align: center;
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 6px;
}
</style>
