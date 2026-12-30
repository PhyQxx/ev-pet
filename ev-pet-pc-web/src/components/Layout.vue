<template>
  <div class="ev-layout" @keydown.esc="moreOpen = false">
    <header class="ev-header">
      <button class="ev-logo" @click="navigate('/')"><img :src="brand" alt="" /><span>EV Pet <small>小岛日记</small></span></button>
      <nav class="ev-nav" aria-label="主要导航">
        <button v-for="item in topNav" :key="item.path" class="ev-nav-item" :class="{ active: currentRoute === item.path }" :aria-current="currentRoute === item.path ? 'page' : undefined" @click="navigate(item.path)">
          <EvIcon :name="item.icon" /><span>{{ item.label }}</span>
        </button>
        <div class="menu-wrap">
          <button class="ev-nav-item more-trigger" :class="{ active: moreNav.some(item => item.path === currentRoute) }" :aria-expanded="moreOpen" @click="moreOpen = !moreOpen"><EvIcon name="gear" />更多</button>
          <div v-if="moreOpen" class="more-menu">
            <button v-for="item in [topNav[3],topNav[5]]" :key="item.path" class="ev-nav-item mobile-only" :class="{ active: currentRoute === item.path }" @click="navigate(item.path)"><EvIcon :name="item.icon" />{{ item.label }}</button>
            <button v-for="item in moreNav" :key="item.path" class="ev-nav-item" :class="{ active: currentRoute === item.path }" @click="navigate(item.path)"><EvIcon :name="item.icon" />{{ item.label }}</button>
          </div>
        </div>
      </nav>
      <div class="ev-header-right">
        <div class="ev-header-gold"><EvIcon name="coin" /><strong>{{ userStore.userInfo?.gold ?? 0 }}</strong><span>金币</span></div>
        <button class="ev-header-btn" title="提醒" aria-label="提醒"><EvIcon name="bell" /></button>
        <button class="ev-header-btn chat-btn" @click="newChat" title="新建对话"><EvIcon name="chat" /><span>新建对话</span></button>
        <button class="ev-user-avatar" @click="navigate('/settings')" :title="userStore.userInfo?.nickname || '设置'">{{ userAvatar }}</button>
      </div>
    </header>
    <button v-if="moreOpen" class="menu-backdrop" aria-label="关闭更多菜单" @click="moreOpen = false"></button>
    <main class="ev-content" :class="{ 'is-chat': currentRoute === '/chat' }">
      <router-view />
    </main>
    <nav class="mobile-nav" aria-label="移动导航">
      <button v-for="item in [topNav[0], topNav[2], topNav[1], topNav[4]]" :key="item.path" :class="{ active: currentRoute === item.path }" @click="navigate(item.path)"><EvIcon :name="item.icon" /><span>{{ item.label }}</span></button>
      <button :class="{ active: moreOpen }" :aria-expanded="moreOpen" @click="moreOpen = !moreOpen"><EvIcon name="gear" /><span>更多</span></button>
    </nav>
  </div>
</template>
<script setup>
import { computed, ref, watch } from 'vue'
import EvIcon from './EvIcon.vue'
import brand from '../assets/cozy/brand.svg'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../store'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const mainNav = [
  { icon: 'home', label: '仪表盘', path: '/' },
  { icon: 'chat', label: 'AI对话', path: '/chat' },
  { icon: 'grow', label: '养成中心', path: '/growth' },
  { icon: 'shirt', label: '装扮工作室', path: '/studio' },
  { icon: 'shop', label: '商店', path: '/shop' },
  { icon: 'paw', label: '宠物管理', path: '/pets' },
  { icon: 'calendar', label: '活动中心', path: '/activities' },
  { icon: 'work', label: '打工中心', path: '/work' },
  { icon: 'people', label: '社交中心', path: '/social' },
]

const myNav = [
  { icon: 'award', label: '成就', path: '/achievement' },
  { icon: 'gear', label: '设置', path: '/settings' },
  { icon: 'people', label: '运营后台', path: '/admin', adminOnly: true },
]

const currentRoute = computed(() => route.path)
const moreOpen = ref(false)
const topNav = mainNav.slice(0, 6)
const moreNav = [...mainNav.slice(6), ...myNav]
watch(currentRoute, () => { moreOpen.value = false })

const pageTitle = computed(() => {
  const titles = {
    '/': '仪表盘',
    '/chat': 'AI对话',
    '/growth': '养成中心',
    '/studio': '装扮工作室',
    '/shop': '商店',
    '/pets': '宠物管理',
    '/activities': '活动中心',
    '/work': '打工中心',
    '/social': '社交中心',
    '/achievement': '成就系统',
    '/settings': '设置',
  }
  return titles[route.path] || 'EV Pet'
})

const today = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日`
})

const userAvatar = computed(() => {
  return userStore.userInfo?.nickname?.charAt(0) || '我'
})

const navigate = (path) => {
  moreOpen.value = false
  if (path === '/admin') {
    window.open('http://localhost:5177', '_blank')
    return
  }
  router.push(path)
}

const newChat = () => {
  router.push('/chat')
}
</script>
<style scoped>
.ev-layout{min-height:100vh;background:var(--bg-page)}.ev-header{height:76px;position:sticky;top:0;z-index:100;display:flex;align-items:center;justify-content:space-between;gap:20px;padding:0 clamp(18px,3.4vw,48px);background:var(--surface);border-bottom:1px solid var(--border)}.ev-logo{display:flex;align-items:center;gap:12px;padding:0;white-space:nowrap;background:none;border:0;color:var(--text);font-size:20px;font-weight:800;cursor:pointer}.ev-logo img{width:43px;height:43px}.ev-logo small{font-size:12px;font-weight:500;color:var(--text-muted);margin-left:6px}.ev-nav{display:flex;align-items:center;gap:5px}.ev-nav-item{display:flex;align-items:center;gap:6px;color:var(--text-secondary);padding:10px 11px;border:0;border-radius:10px;background:none;white-space:nowrap;cursor:pointer;font-family:inherit;font-weight:600;font-size:12px;line-height:1.3}.ev-nav-item:hover,.ev-nav-item.active{background:var(--primary-light);color:var(--primary-dark)}.ev-nav-item.active{font-weight:700}.menu-wrap{position:relative}.more-menu{z-index:105;position:absolute;top:46px;right:0;min-width:160px;background:var(--surface);padding:8px;box-shadow:0 12px 35px #283e3426;border:1px solid var(--border);border-radius:13px}.more-menu button{width:100%;padding:12px}.menu-backdrop{position:fixed;inset:76px 0 0;background:transparent;border:0;z-index:90}.ev-header-right{display:flex;align-items:center;gap:10px;white-space:nowrap}.ev-header-gold{display:flex;align-items:center;gap:6px;font-size:13px;color:#9a631f;padding:7px 12px;border:1px solid var(--border);border-radius:30px}.ev-header-gold span{font-size:10px;color:var(--text-muted)}.ev-header-btn{background:none;border:0;display:flex;gap:6px;align-items:center;justify-content:center;cursor:pointer;color:var(--text-secondary);font-size:14px;padding:8px}.chat-btn{display:none}.ev-user-avatar{width:38px;height:38px;flex:none;border:0;border-radius:50%;background:var(--primary-light);color:var(--primary-dark);cursor:pointer;font-weight:700}.ev-content{width:100%;max-width:1600px;margin:auto;padding:28px clamp(18px,3.4vw,48px) 36px;min-width:0}.is-chat{height:calc(100vh - 76px);padding:14px 20px;max-width:1600px}.mobile-nav,.more-menu .mobile-only{display:none}
@media(max-width:1180px){.ev-header{gap:8px;padding:0 18px}.ev-logo small,.ev-header-gold span{display:none}.ev-nav-item{padding:10px 7px}.ev-header-right{gap:6px}.ev-logo img{width:37px;height:37px}}
@media(max-width:900px){.ev-header{height:64px}.ev-nav>.ev-nav-item{display:none}.ev-nav .more-trigger{display:none}.menu-wrap{position:static}.more-menu .mobile-only{display:flex}.more-menu{top:70px;right:12px;position:fixed;min-width:220px;max-height:calc(100dvh - 144px);overflow:auto}.menu-backdrop{inset:64px 0 0}.ev-content{padding:16px 14px 90px}.chat-btn{display:flex}.chat-btn span{display:none}.mobile-nav{position:fixed;bottom:0;left:0;right:0;z-index:110;display:flex;justify-content:space-around;background:var(--surface);border-top:1px solid var(--border);padding:8px 0 max(8px,env(safe-area-inset-bottom))}.mobile-nav button{border:0;background:none;color:var(--text-secondary);display:flex;flex-direction:column;align-items:center;gap:4px;font-size:11px;min-width:50px}.mobile-nav button.active{color:var(--primary-dark);font-weight:700}.mobile-nav .ev-icon{font-size:19px}.is-chat{height:calc(100dvh - 126px);padding:8px}.ev-header-gold{font-size:12px;padding:6px 9px}}
</style>
