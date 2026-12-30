<template>
  <div class="login-page">
    <div class="login-box">
      <div class="login-header">
        <img class="logo" :src="brand" alt="EV Pet">
        <div class="login-eyebrow">COZY GARDEN · ADMIN</div>
        <h1>小岛运营后台</h1>
        <p>欢迎回来，请登录管理你的宠物乐园。</p>
      </div>
      <el-form @submit.prevent="handleLogin">
        <el-form-item>
          <el-input v-model="username" placeholder="用户名" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="password" type="password" placeholder="密码" size="large" prefix-icon="Lock" @keyup.enter="handleLogin" />
        </el-form-item>
        <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import brand from '../../assets/brand.svg'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminAuth } from '@/api/index.js'
import { useAdminStore } from '@/store/index.js'

const router = useRouter()
const adminStore = useAdminStore()
const username = ref('')
const password = ref('')
const loading = ref(false)

const handleLogin = async () => {
  if (!username.value || !password.value) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await adminAuth.login({ username: username.value, password: password.value })
    if (res && res.code === 200 && res.data) {
      adminStore.setLogin(res.data)
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } else {
      ElMessage.error(res?.message || '登录失败')
    }
  } catch (err) {
    ElMessage.error('登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page { min-height: 100dvh; display:flex; align-items:center; justify-content:center; padding: 24px; background: radial-gradient(ellipse at 30% 17%, #e5efdc 0, transparent 52%), radial-gradient(ellipse at 85% 90%, #dce8d3 0, transparent 46%), var(--ev-bg-page); }
.login-box { background: var(--ev-bg-card); padding: 42px 38px; border: 1px solid var(--ev-border); border-radius: 22px; width: min(420px, 100%); box-shadow: 0 18px 58px #294b3520; }
.login-header { text-align: center; margin-bottom: 28px; }
.logo { width: 74px; height: 74px; display: block; margin: 0 auto 15px; }
.login-eyebrow { font-size: 10px; font-weight: 700; color: var(--ev-primary); letter-spacing: 1.8px; margin-bottom: 7px; }
.login-header h1 { font-size: 26px; color: var(--ev-text-primary); letter-spacing: -.5px; }
.login-header p { font-size: 12px; color: var(--ev-text-secondary); margin-top: 6px; }
.login-btn { width: 100%; height: 46px; border-radius: 9px; font-size: 15px; font-weight: 650; background: var(--ev-primary); border-color: var(--ev-primary); }
.login-btn:hover { background: var(--ev-primary-dark); border-color: var(--ev-primary-dark); }
@media (max-width: 480px) { .login-box { padding: 32px 24px; } }
</style>
