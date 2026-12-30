<template>
  <div class="login-page">
    <div class="login-decoration" aria-hidden="true"><div class="circle circle-1"></div><div class="circle circle-2"></div></div>
    
    <div class="login-container">
      <section class="login-landscape"><div class="login-kicker">COZY GARDEN · EV PET</div><h1>把每天的温柔，<br/>留给你的小伙伴。</h1><p>照料、成长、陪伴，开启属于你的小岛日记。</p><PetArt width="340px" /></section>
      <div class="login-card">
        <div class="login-header">
          <div class="pet-avatar"><img :src="brand" alt="EV Pet"/></div>
          <h1 class="app-title">EV Pet</h1>
          <p class="app-subtitle">AI虚拟宠物养成平台</p>
        </div>
        
        <div class="login-body">
          <p class="welcome-text">欢迎回家，小主人~</p>
          
          <button class="login-btn wechat" @click="wechatLogin">
            <span class="btn-icon"><EvIcon name="phone"/> </span>
            <span>微信登录</span>
          </button>
          
          <button class="login-btn phone" @click="showPhoneDialog = true">
            <span class="btn-icon"><EvIcon name="phone"/> </span>
            <span>手机号登录</span>
          </button>
          
          <button class="login-btn pnkx" @click="loginWithPnkx">
            <span>pnkx 账号登录</span>
          </button>
          <button class="login-btn guest" @click="guestLogin">
            <span class="btn-text">游客模式先看看</span>
          </button>
        </div>
        
        <div class="login-footer">
          <span>登录即表示同意</span>
          <a href="#">《用户协议》</a>
          <span>和</span>
          <a href="#">《隐私政策》</a>
        </div>
      </div>
    </div>
    
    <!-- 手机号登录弹窗 -->
    <el-dialog v-model="showPhoneDialog" title="手机号登录" width="400px" class="phone-dialog">
      <el-form @submit.prevent="phoneLogin">
        <el-form-item>
          <el-input v-model="phone" placeholder="请输入手机号" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="verifyCode" placeholder="验证码" size="large">
            <template #append>
              <el-button @click="sendCode" :disabled="countdown > 0">
                {{ countdown > 0 ? `${countdown}s` : '发送' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-button type="primary" size="large" class="submit-btn" @click="phoneLogin">
          确认登录
        </el-button>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import EvIcon from "../../components/EvIcon.vue"
import PetArt from "../../components/PetArt.vue"
import brand from "../../assets/cozy/brand.svg"
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { auth } from '../../api'
import { useUserStore } from '../../store'

const router = useRouter()
const userStore = useUserStore()

const showPhoneDialog = ref(false)
const phone = ref('')
const verifyCode = ref('')
const countdown = ref(0)

const getDeviceId = () => {
  let id = localStorage.getItem('device_id')
  if (!id) {
    id = 'web_' + crypto.randomUUID()
    localStorage.setItem('device_id', id)
  }
  return id
}

onMounted(() => {
  const err = new URLSearchParams(location.search).get('sso_error')
  if (err) ElMessage.error(err)
})

const wechatLogin = async () => {
  try {
    const data = await auth.login({ loginType: 1, code: getDeviceId() })
    userStore.setUser(data.user, data.pet, data.token)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (err) {
    ElMessage.error('登录失败')
  }
}

// 跳转后端发起 pnkx OIDC 授权码流程，完成后回跳 /sso/callback#payload=...
const loginWithPnkx = () => {
  window.location.href = '/api/auth/sso/login'
}

const guestLogin = async () => {
  try {
    const data = await auth.login({ loginType: 2, phone: getDeviceId() })
    userStore.setUser(data.user, data.pet, data.token)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (err) {
    ElMessage.error('登录失败')
  }
}

const sendCode = () => {
  if (!phone.value || phone.value.length !== 11) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) clearInterval(timer)
  }, 1000)
  ElMessage.success('验证码已发送')
}

const phoneLogin = async () => {
  if (!phone.value || !verifyCode.value) {
    ElMessage.warning('请填写完整')
    return
  }
  try {
    const data = await auth.login({ loginType: 2, phone: phone.value, verifyCode: verifyCode.value })
    userStore.setUser(data.user, data.pet, data.token)
    ElMessage.success('登录成功')
    showPhoneDialog.value = false
    router.push('/')
  } catch (err) {
    ElMessage.error('登录失败')
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #e4f0df 0%, #a1bfa2 50%, #a5d0d5 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.3;
}

.circle-1 {
  width: 400px;
  height: 400px;
  background: #367d62;
  top: -150px;
  right: -100px;
}

.circle-2 {
  width: 300px;
  height: 300px;
  background: #a1bfa2;
  bottom: -100px;
  left: -100px;
}

.circle-3 {
  width: 200px;
  height: 200px;
  background: #a5d0d5;
  bottom: 200px;
  right: 50px;
}

.login-container {
  position: relative;
  z-index: 1;
}

.login-card {
  background: white;
  border-radius: 40px;
  padding: 60px 50px;
  width: 440px;
  box-shadow: 0 40px 80px rgba(54, 125, 98, 0.4);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.pet-avatar {
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, #367d62 0%, #43886a 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  font-size: 60px;
  box-shadow: 0 20px 40px rgba(54, 125, 98, 0.4);
}

.app-title {
  font-size: 40px;
  font-weight: 700;
  background: linear-gradient(135deg, #367d62 0%, #43886a 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 8px;
}

.app-subtitle {
  color: var(--text-secondary);
  font-size: 16px;
}

.login-body {
  text-align: center;
}

.welcome-text {
  color: var(--text-secondary);
  margin-bottom: 30px;
}

.login-btn {
  width: 100%;
  height: 56px;
  border-radius: 28px;
  border: none;
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 16px;
}

.login-btn.wechat {
  background: #07C160;
  color: white;
}

.login-btn.wechat:hover {
  background: #06AD56;
}

.login-btn.phone {
  background: white;
  color: var(--text-primary);
  border: 2px solid var(--primary);
}

.login-btn.phone:hover {
  background: var(--primary-light);
}

.login-btn.guest {
  background: transparent;
  border: none;
  color: var(--text-placeholder);
  height: 40px;
  margin-top: 10px;
}

.login-footer {
  text-align: center;
  margin-top: 30px;
  font-size: 12px;
  color: var(--text-placeholder);
}

.login-footer a {
  color: var(--primary);
  text-decoration: none;
}

.submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 24px;
  background: linear-gradient(135deg, #367d62 0%, #43886a 100%);
  border: none;
  font-size: 16px;
}

.phone-dialog :deep(.el-dialog) {
  border-radius: 20px;
}

.login-page{background:#f7f3eb;padding:28px;min-height:100dvh}.login-container{display:grid;grid-template-columns:1fr minmax(340px,430px);width:min(100%,960px);border:1px solid #d9e5d0;border-radius:27px;overflow:hidden;background:#fffdfa;box-shadow:0 20px 55px #283e3417}.login-landscape{background:linear-gradient(#d9edce,#b8d6a6);padding:42px 34px;display:flex;flex-direction:column;justify-content:center;align-items:center;text-align:center;color:#254d3d}.login-landscape h1{font-family:"Songti SC",serif;font-size:32px;line-height:1.5;letter-spacing:1px;margin:12px 0}.login-landscape p{font-size:13px;color:#4c6e56}.login-kicker{font-size:11px;letter-spacing:1.5px;font-weight:750;color:#367d62}.login-card{width:auto;padding:36px 36px;border-radius:0;box-shadow:none}.login-header{margin-bottom:22px}.pet-avatar{width:76px;height:76px;border-radius:23px;background:none;box-shadow:none;margin:0 auto 12px}.pet-avatar img{width:76px;height:76px}.app-title{font-size:30px;background:none;-webkit-text-fill-color:var(--text);color:var(--text)}.login-btn{border-radius:11px;font-size:14px;height:46px;margin-bottom:10px}.login-btn.pnkx{background:var(--primary);color:white}.login-btn.phone{border:1px solid var(--border)}.login-btn.guest{margin-top:4px}.login-footer{margin-top:18px}.welcome-text{margin-bottom:18px}.circle{background:#d9edce!important}@media(max-width:700px){.login-page{padding:15px}.login-container{display:block;max-width:430px}.login-landscape{display:none}.login-card{padding:30px 24px}}
</style>
