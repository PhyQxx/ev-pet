<template>
  <div class="sso-callback">
    <p>{{ status }}</p>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../store'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const status = ref('正在完成登录...')

onMounted(() => {
  try {
    // 后端 SSO 登录成功后重定向到 /sso/callback#payload={token,user,pet}（URL 编码 JSON）
    const params = new URLSearchParams(window.location.hash.substring(1))
    const payloadRaw = params.get('payload')
    if (!payloadRaw) {
      throw new Error('登录凭据缺失')
    }
    const payload = JSON.parse(payloadRaw)
    userStore.setUser(payload.user, payload.pet, payload.token)
    ElMessage.success('登录成功')
    router.replace('/')
  } catch (e) {
    status.value = '登录失败，正在返回登录页...'
    setTimeout(() => router.replace({ path: '/login', query: { sso_error: 'SSO 回调数据无效' } }), 800)
  }
})
</script>

<style scoped>
.sso-callback {
  display: grid;
  place-items: center;
  min-height: 100vh;
  color: #909399;
  letter-spacing: 1px;
}
</style>
