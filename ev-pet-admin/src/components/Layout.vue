<template>
  <el-container class="ev-admin-layout">
    <!-- Sidebar -->
    <div v-if="menuOpen" class="ev-nav-backdrop" @click="menuOpen = false"></div>
    <el-aside width="224px" class="ev-sidebar" :class="{ open: menuOpen }">
      <!-- Logo -->
      <div class="ev-logo">
        <img class="ev-logo-icon" :src="brand" alt="EV Pet">
        <div><span class="ev-logo-text">EV Pet</span><span class="ev-logo-caption">小岛运营后台</span></div>
      </div>

      <!-- Nav -->
      <nav class="ev-nav">
        <div class="ev-nav-section">
          <div class="ev-nav-label">数据概览</div>
          <router-link
            v-for="item in overviewNav"
            :key="item.path"
            :to="item.path"
            class="ev-nav-item"
            :class="{ active: isActive(item.path) }"
            :aria-current="isActive(item.path) ? 'page' : undefined"
            @click="menuOpen = false"
          >
            <GardenIcon class="ev-nav-icon" :name="item.icon" />
            <span>{{ item.label }}</span>
          </router-link>
        </div>

        <div class="ev-nav-section">
          <div class="ev-nav-label">用户与内容</div>
          <router-link
            v-for="item in userNav"
            :key="item.path"
            :to="item.path"
            class="ev-nav-item"
            :class="{ active: isActive(item.path) }"
            :aria-current="isActive(item.path) ? 'page' : undefined"
            @click="menuOpen = false"
          >
            <GardenIcon class="ev-nav-icon" :name="item.icon" />
            <span>{{ item.label }}</span>
            <span v-if="item.count" class="ev-nav-count">{{ item.count }}</span>
            <span v-if="item.dot" class="ev-nav-dot"></span>
          </router-link>
        </div>

        <div class="ev-nav-section">
          <div class="ev-nav-label">商城与运营</div>
          <router-link
            v-for="item in shopNav"
            :key="item.path"
            :to="item.path"
            class="ev-nav-item"
            :class="{ active: isActive(item.path) }"
            :aria-current="isActive(item.path) ? 'page' : undefined"
            @click="menuOpen = false"
          >
            <GardenIcon class="ev-nav-icon" :name="item.icon" />
            <span>{{ item.label }}</span>
          </router-link>
        </div>

        <div class="ev-nav-section">
          <div class="ev-nav-label">系统</div>
          <router-link
            v-for="item in systemNav"
            :key="item.path"
            :to="item.path"
            class="ev-nav-item"
            :class="{ active: isActive(item.path) }"
            :aria-current="isActive(item.path) ? 'page' : undefined"
            @click="menuOpen = false"
          >
            <GardenIcon class="ev-nav-icon" :name="item.icon" />
            <span>{{ item.label }}</span>
            <span v-if="item.dot" class="ev-nav-dot"></span>
          </router-link>
        </div>
      </nav>
      <div class="ev-sidebar-footer"><GardenIcon name="grow" /> <span>治愈小岛 · 运营工作台</span></div>
    </el-aside>

    <el-container class="ev-inner-container">
      <!-- Topbar -->
      <div class="ev-topbar">
        <div class="ev-topbar-brand">
          <button class="ev-menu-toggle" type="button" aria-label="展开导航" :aria-expanded="menuOpen" @click="menuOpen = !menuOpen"><GardenIcon name="menu" /></button>
          <span class="ev-topbar-brand-text">运营工作台</span><span class="ev-breadcrumb">/ {{ pageTitle }}</span>
        </div>
        <div class="ev-topbar-right">
          <div class="ev-admin-info">
            <span>管理员：{{ adminName }}</span>
          </div>
          <div class="ev-admin-avatar"><GardenIcon name="user" /></div>
          <button class="ev-logout-btn" @click="handleLogout" title="退出登录"><GardenIcon name="logout" /> 退出</button>
          <span class="ev-topbar-badge">Beta</span>
        </div>
      </div>

      <!-- Main Content -->
      <el-main class="ev-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import brand from '../assets/brand.svg'
import { useRoute, useRouter } from 'vue-router'
import { useAdminStore } from '@/store/index.js'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()
const menuOpen = ref(false)

const handleLogout = () => {
  adminStore.logout()
  router.push('/login')
}

const adminName = computed(() => adminStore.username || '管理员')

const overviewNav = [
  { icon: '📊', label: '数据看板', path: '/dashboard' },
  { icon: '📈', label: '运营报表', path: '/report' },
]

const userNav = [
  { icon: '👥', label: '用户管理', path: '/users', count: 2 },
  { icon: '📝', label: '内容审核', path: '/content', dot: true },
  { icon: '🐾', label: '宠物管理', path: '/pets' },
]

const shopNav = [
  { icon: '🛒', label: '商品管理', path: '/items' },
  { icon: '📢', label: '公告管理', path: '/announcements' },
  { icon: '🎉', label: '活动管理', path: '/activities' },
  { icon: '🏆', label: '成就管理', path: '/achievements' },
]

const systemNav = [
  { icon: 'shield', label: '账号权限', path: '/permissions' },
  { icon: '🔧', label: '系统配置', path: '/settings', dot: true },
]

const pageTitle = computed(() => [...overviewNav, ...userNav, ...shopNav, ...systemNav].find(item => route.path === item.path)?.label || '数据看板')

const isActive = (path) => {
  if (path === '/dashboard') return route.path === '/' || route.path === '/dashboard'
  return route.path.startsWith(path)
}
</script>

<style scoped>
.ev-admin-layout { display: flex; height: 100dvh; min-height: 100vh; overflow: hidden; }
.ev-sidebar { flex: 0 0 224px; background: var(--ev-bg-card); border-right: 1px solid var(--ev-border); display: flex; flex-direction: column; overflow: auto; }
.ev-logo { display: flex; align-items: center; gap: 12px; padding: 25px 20px 23px; }
.ev-logo-icon { display: block; width: 42px; height: 42px; flex: none; }
.ev-logo-text { display: block; font-size: 20px; line-height: 1.2; font-weight: 780; color: var(--ev-text-primary); letter-spacing: -.4px; }
.ev-logo-caption { display: block; color: var(--ev-text-secondary); font-size: 11px; margin-top: 3px; }
.ev-nav { padding: 0 14px 18px; flex: 1; }
.ev-nav-section { margin-bottom: 18px; }
.ev-nav-label { font-size: 11px; font-weight: 650; color: var(--ev-text-muted); letter-spacing: .3px; padding: 0 10px; margin-bottom: 6px; }
.ev-nav-item { display: flex; align-items: center; gap: 10px; padding: 10px 12px; min-height: 40px; border-radius: 9px; font-size: 13px; font-weight: 520; color: var(--ev-text-secondary); transition: background .15s, color .15s; text-decoration: none; margin-bottom: 3px; }
.ev-nav-item:hover { background: var(--ev-bg-subtle); color: var(--ev-primary); }
.ev-nav-item.active { background: var(--ev-primary-light); color: var(--ev-primary); font-weight: 700; }
.ev-nav-icon { width: 19px; height: 19px; }
.ev-nav-count { margin-left: auto; font-size: 10px; background: #fbe8e6; color: #a93d40; padding: 2px 7px; border-radius: 12px; }
.ev-nav-dot { margin-left: auto; width: 7px; height: 7px; border-radius: 50%; background: #5b9a78; }
.ev-sidebar-footer { padding: 19px 20px; display: flex; align-items: center; gap: 7px; font-size: 11px; color: var(--ev-text-secondary); border-top: 1px solid var(--ev-border); }
.ev-sidebar-footer .garden-icon { color: var(--ev-primary); }
.ev-inner-container { flex: 1; display: flex; flex-direction: column; overflow: hidden; min-width: 0; }
.ev-topbar { flex: none; min-height: 64px; padding: 12px 28px; background: var(--ev-bg-card); border-bottom: 1px solid var(--ev-border); display: flex; align-items: center; justify-content: space-between; gap: 12px; z-index: 20; }
.ev-topbar-brand, .ev-topbar-right { display: flex; align-items: center; gap: 12px; }
.ev-topbar-brand-text { font-size: 15px; font-weight: 720; color: var(--ev-text-primary); }
.ev-breadcrumb { color: var(--ev-text-muted); font-size: 12px; }
.ev-admin-info { font-size: 12px; color: var(--ev-text-secondary); }
.ev-admin-avatar { width: 34px; height: 34px; background: var(--ev-primary-light); border-radius: 50%; display: grid; place-content: center; color: var(--ev-primary); font-size: 17px; }
.ev-topbar-badge { background: #f7e8cd; color: #85591f; font-size: 10px; padding: 3px 7px; border-radius: 6px; font-weight: 650; }
.ev-logout-btn { display: inline-flex; align-items: center; gap: 5px; color: var(--ev-text-secondary); background: var(--ev-bg-card); border: 1px solid var(--ev-border); padding: 7px 10px; border-radius: 7px; cursor: pointer; font-size: 12px; white-space: nowrap; }
.ev-logout-btn:hover { background: var(--ev-bg-subtle); color: var(--ev-primary); }
.ev-main { flex: 1; background: var(--ev-bg-page); padding: 26px 28px; overflow-y: auto; overflow-x: hidden; }
.ev-menu-toggle { display: none; border: 0; background: none; color: var(--ev-text-primary); font-size: 20px; cursor: pointer; }
.ev-nav-backdrop { display: none; }
@media(max-width: 1000px) { .ev-main { padding: 20px; } .ev-breadcrumb { display: none; } .ev-topbar { padding: 12px 20px; } }
@media(max-width: 760px) {
  .ev-sidebar { position: fixed; inset: 0 auto 0 0; z-index: 1001; width: 224px; transform: translateX(-100%); transition: transform .2s; }
  .ev-sidebar.open { transform: none; }
  .ev-nav-backdrop { display: block; position: fixed; inset: 0; background: #243b3380; z-index: 1000; }
  .ev-menu-toggle { display: inline-flex; }
  .ev-admin-info, .ev-topbar-badge { display: none; }
  .ev-main { padding: 16px; }
  .ev-topbar { min-height: 58px; padding: 8px 14px; }
}
@media (prefers-reduced-motion: reduce) { .ev-sidebar { transition: none; } }
</style>
