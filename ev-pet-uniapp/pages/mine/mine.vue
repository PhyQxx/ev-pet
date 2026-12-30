<template>
  <view class="mine-container">
    <!-- Profile Header -->
    <view class="profile-header">
      <view class="profile-bg"></view>
      <view class="profile-content">
        <view class="avatar-wrap">
          <view class="avatar">
            <text class="avatar-emoji">{{ avatarEmoji }}</text>
          </view>
          <view class="avatar-ring"></view>
        </view>
        <view class="profile-info">
          <view class="nickname-row">
            <text class="nickname">{{ userInfo?.nickname || '加载中...' }}</text>
            <view class="level-badge">
              <view class="level-icon"><image class="ev-icon" src="/static/ui/star.png" mode="aspectFit" /></view>
              <text class="level-text">Lv.{{ userInfo?.level || 1 }}</text>
            </view>
          </view>
          <text class="pet-stage">🌟 {{ petStageName }} · {{ petInfo?.name || '我的宠物' }}</text>
          <view class="exp-bar-wrap">
            <view class="exp-bar">
              <view class="exp-fill" :style="{ width: expPercent + '%' }"></view>
            </view>
            <text class="exp-label">{{ userInfo?.exp || 0 }} / {{ expNext }}</text>
          </view>
        </view>
        <view class="edit-btn" @click="editProfile">编辑</view>
      </view>
    </view>

    <!-- Stats Row -->
    <view class="stats-row">
      <view class="stat-item" @click="showToast('金币: ' + (userInfo?.gold || 0))">
        <text class="stat-val">{{ formatNum(userInfo?.gold || 0) }}</text>
        <text class="stat-label">金币</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item" @click="goTo('/pages/achievement/achievement')">
        <text class="stat-val">{{ achievementsCount }}</text>
        <text class="stat-label">成就</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-val">{{ consecutiveDays }}</text>
        <text class="stat-label">连续天数</text>
      </view>
    </view>

    <!-- Pet Info Card -->
    <view class="pet-card" @click="toPetDetail">
      <view class="pet-card-left">
        <view class="pet-emoji"><image class="ev-pet-art" src="/static/ui/fox.png" mode="aspectFit" /></view>
        <view class="pet-info">
          <text class="pet-name">{{ petInfo?.name || '小可爱' }}</text>
          <text class="pet-level-text">LV.{{ petInfo?.level || 1 }} · {{ petStageName }}</text>
          <view class="pet-status-row">
            <view class="status-dot" :class="petStatusColor"></view>
            <text class="pet-status-text">{{ statusText }}</text>
          </view>
        </view>
      </view>
      <view class="pet-card-right">
        <view class="attr-item">
          <view class="attr-icon"><image class="ev-icon" src="/static/ui/bolt.png" mode="aspectFit" /></view>
          <text class="attr-label">体力</text>
          <text class="attr-val">{{ petInfo?.health || 80 }}</text>
        </view>
        <view class="attr-item">
          <view class="attr-icon"><image class="ev-icon" src="/static/ui/feed.png" mode="aspectFit" /></view>
          <text class="attr-label">饱食</text>
          <text class="attr-val">{{ petInfo?.fullness || 65 }}</text>
        </view>
        <view class="attr-item">
          <view class="attr-icon"><image class="ev-icon" src="/static/ui/heart.png" mode="aspectFit" /></view>
          <text class="attr-label">心情</text>
          <text class="attr-val">{{ petInfo?.mood || 90 }}</text>
        </view>
      </view>
    </view>

    <!-- Menu Section -->
    <view class="menu-section">
      <view class="menu-item" @click="goTo('/pages/achievement/achievement')">
        <view class="menu-icon"><image class="ev-icon" src="/static/ui/award.png" mode="aspectFit" /></view>
        <text class="menu-text">成就中心</text>
        <text class="menu-tag">{{ achievementsCount }}个</text>
        <view class="menu-arrow"><image class="ev-icon" src="/static/ui/arrow.png" mode="aspectFit" /></view>
      </view>
      <view class="menu-item" @click="goTo('/pages/backpack/backpack')">
        <view class="menu-icon"><image class="ev-icon" src="/static/ui/shop.png" mode="aspectFit" /></view>
        <text class="menu-text">我的背包</text>
        <view class="menu-arrow"><image class="ev-icon" src="/static/ui/arrow.png" mode="aspectFit" /></view>
      </view>
      <view class="menu-item" @click="goTo('/pages/shop/shop')">
        <view class="menu-icon"><image class="ev-icon" src="/static/ui/shop.png" mode="aspectFit" /></view>
        <text class="menu-text">商店订单</text>
        <view class="menu-arrow"><image class="ev-icon" src="/static/ui/arrow.png" mode="aspectFit" /></view>
      </view>
    </view>

    <view class="menu-section">
      <view class="menu-item" @click="showToast('账号设置')">
        <view class="menu-icon"><image class="ev-icon" src="/static/ui/user.png" mode="aspectFit" /></view>
        <text class="menu-text">账号</text>
        <view class="menu-arrow"><image class="ev-icon" src="/static/ui/arrow.png" mode="aspectFit" /></view>
      </view>
      <view class="menu-item" @click="showToast('通知设置')">
        <view class="menu-icon"><image class="ev-icon" src="/static/ui/bell.png" mode="aspectFit" /></view>
        <text class="menu-text">通知</text>
        <view class="menu-arrow"><image class="ev-icon" src="/static/ui/arrow.png" mode="aspectFit" /></view>
      </view>
      <view class="menu-item" @click="showToast('隐私设置')">
        <view class="menu-icon"><image class="ev-icon" src="/static/ui/gear.png" mode="aspectFit" /></view>
        <text class="menu-text">隐私</text>
        <view class="menu-arrow"><image class="ev-icon" src="/static/ui/arrow.png" mode="aspectFit" /></view>
      </view>
      <view class="menu-item" @click="showToast('关于我们')">
        <view class="menu-icon"><image class="ev-icon" src="/static/ui/gear.png" mode="aspectFit" /></view>
        <text class="menu-text">关于我们</text>
        <view class="menu-arrow"><image class="ev-icon" src="/static/ui/arrow.png" mode="aspectFit" /></view>
      </view>
    </view>

    <!-- Logout -->
    <view class="logout-btn" @click="logout">退出登录</view>

    <!-- Version -->
    <text class="version">EV Pet v1.0.0</text>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getToken, removeToken } from '@/utils/api.js'
import { store } from '@/store/index.js'

const userInfo = computed(() => store.userInfo)
const petInfo = computed(() => store.petInfo)
const achievementsCount = ref(8)
const consecutiveDays = ref(7)

const avatarEmoji = computed(() => {
  const names = store.userInfo?.nickname || ''
  return names.charAt(0) || '我'
})

const petEmoji = computed(() => {
  return store.petEmoji
})

const petStageName = computed(() => {
  return store.stageName
})

const statusText = computed(() => {
  const status = store.petInfo?.status
  if (status === 'happy') return '心情很好~'
  if (status === 'hungry') return '肚子饿了'
  if (status === 'tired') return '有点累'
  if (status === 'angry') return '不开心'
  return '开心'
})

const petStatusColor = computed(() => {
  const status = store.petInfo?.status
  if (status === 'happy') return 'dot-happy'
  if (status === 'hungry') return 'dot-hungry'
  if (status === 'tired') return 'dot-tired'
  return 'dot-default'
})

const expPercent = computed(() => {
  const exp = store.userInfo?.exp || 0
  const level = store.userInfo?.level || 1
  const currentLevelExp = (level - 1) * 100
  const nextLevelExp = level * 100
  const progress = ((exp - currentLevelExp) / (nextLevelExp - currentLevelExp)) * 100
  return Math.min(100, Math.max(0, progress))
})

const expNext = computed(() => {
  return (store.userInfo?.level || 1) * 100
})

onMounted(() => {
  store.init()
})

function formatNum(n) {
  if (!n && n !== 0) return '0'
  if (n >= 10000) return (n / 10000).toFixed(1) + 'w'
  return String(n)
}

function goTo(url) {
  uni.showToast({ title: '功能开发中', icon: 'none' })
}

function editProfile() {
  uni.showToast({ title: '编辑功能开发中', icon: 'none' })
}

function toPetDetail() {
  uni.showToast({ title: '宠物详情开发中', icon: 'none' })
}

function showToast(title) {
  uni.showToast({ title, icon: 'none' })
}

function logout() {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        removeToken()
        uni.clearStorageSync()
        uni.reLaunch({ url: '/pages/login/login' })
      }
    }
  })
}
</script>

<style scoped>
.mine-container {
  min-height: 100vh;
  background: #f7f3eb;
  max-width: 430px;
  margin: 0 auto;
  padding-bottom: 40px;
}

/* Profile Header */
.profile-header {
  position: relative;
  padding: 16px 16px 0;
  overflow: hidden;
}
.profile-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 180px;
  background: linear-gradient(180deg, #e4f0df 0%, #f7f3eb 100%);
  border-radius: 0 0 40px 40px;
  z-index: 0;
}
.profile-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding-top: 12px;
}
.avatar-wrap {
  position: relative;
  flex-shrink: 0;
}
.avatar {
  width: 72px;
  height: 72px;
  background: #367d62;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 3px solid #fffdfa;
  box-shadow: 0 4px 12px rgba(54,125,98,0.35);
}
.avatar-emoji {
  font-size: 36px;
  color: #fffdfa;
}
.profile-info {
  flex: 1;
  padding-top: 4px;
}
.nickname-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}
.nickname {
  font-size: 20px;
  font-weight: 700;
  color: #283e34;
}
.level-badge {
  display: flex;
  align-items: center;
  gap: 3px;
  background: linear-gradient(135deg, #e6b35b, #367d62);
  padding: 3px 10px;
  border-radius: 16px;
}
.level-icon { font-size: 11px; }
.level-text { font-size: 11px; font-weight: 700; color: #283e34; }
.pet-stage {
  font-size: 12px;
  color: #6b7b71;
  display: block;
  margin-bottom: 6px;
}
.exp-bar-wrap { display: flex; align-items: center; gap: 8px; }
.exp-bar {
  flex: 1;
  height: 6px;
  background: #e4f0df;
  border-radius: 3px;
  overflow: hidden;
}
.exp-fill {
  height: 100%;
  background: #367d62;
  border-radius: 3px;
  transition: width 0.6s ease;
}
.exp-label { font-size: 10px; color: #68786d; white-space: nowrap; }
.edit-btn {
  background: rgba(255,255,255,0.9);
  color: #6b7b71;
  padding: 8px 16px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
  cursor: pointer;
}

/* Stats Row */
.stats-row {
  display: flex;
  align-items: center;
  background: #fffdfa;
  border-radius: 18px;
  margin: 12px 16px;
  padding: 14px 20px;
  box-shadow: 0 2px 12px rgba(40,62,52,0.08);
  border: 1px solid #e3e9db;
}
.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
}
.stat-val {
  font-size: 20px;
  font-weight: 700;
  color: #283e34;
  margin-bottom: 2px;
}
.stat-label {
  font-size: 11px;
  color: #6b7b71;
}
.stat-divider {
  width: 1px;
  height: 30px;
  background: #e3e9db;
}

/* Pet Card */
.pet-card {
  background: #fffdfa;
  border-radius: 16px;
  margin: 0 16px 14px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 2px 12px rgba(40,62,52,0.08);
  border: 1px solid #e3e9db;
  cursor: pointer;
}
.pet-card-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}
.pet-emoji { font-size: 48px; }
.pet-info { display: flex; flex-direction: column; }
.pet-name { font-size: 15px; font-weight: 700; color: #283e34; margin-bottom: 2px; }
.pet-level-text { font-size: 11px; color: #6b7b71; margin-bottom: 4px; }
.pet-status-row { display: flex; align-items: center; gap: 5px; }
.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #badbbe;
}
.status-dot.dot-happy { background: #badbbe; }
.status-dot.dot-hungry { background: #e3a19b; }
.status-dot.dot-tired { background: #73b3bf; }
.pet-status-text { font-size: 11px; color: #6b7b71; }
.pet-card-right {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.attr-item {
  display: flex;
  align-items: center;
  gap: 4px;
  background: #f7f3eb;
  padding: 5px 10px;
  border-radius: 10px;
}
.attr-icon { font-size: 12px; }
.attr-label { font-size: 10px; color: #68786d; }
.attr-val { font-size: 12px; font-weight: 700; color: #283e34; }

/* Menu Section */
.menu-section {
  background: #fffdfa;
  border-radius: 18px;
  margin: 0 16px 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(40,62,52,0.05);
  border: 1px solid #e3e9db;
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid #e3e9db;
  cursor: pointer;
  transition: background 0.15s;
}
.menu-item:last-child { border-bottom: none; }
.menu-item:active { background: #f5f7f1; }
.menu-icon { font-size: 18px; width: 28px; text-align: center; }
.menu-text {
  flex: 1;
  font-size: 14px;
  color: #283e34;
  margin-left: 10px;
}
.menu-tag {
  font-size: 11px;
  color: #367d62;
  background: #e3e9db;
  padding: 2px 8px;
  border-radius: 10px;
  margin-right: 8px;
}
.menu-arrow {
  color: #68786d;
  font-size: 18px;
  font-weight: 600;
}

/* Logout */
.logout-btn {
  margin: 8px 16px 0;
  text-align: center;
  background: #FFF0F0;
  color: #bf4745;
  padding: 14px;
  border-radius: 18px;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  border: 1px solid #FFE5E5;
}

/* Version */
.version {
  display: block;
  text-align: center;
  font-size: 11px;
  color: #68786d;
  margin-top: 16px;
}

/* 治愈小岛：统一功能图标尺寸、宠物插画和触控反馈。 */
.ev-icon { width: 22px; height: 22px; flex-shrink: 0; display: inline-block; vertical-align: middle; }
.ev-pet-art { width: 100%; height: 100%; display: block; }
.ev-brand-art { width: 146rpx; height: 146rpx; display: block; }
.pet-emoji { width:64px; height:58px; flex-shrink:0; } .menu-icon .ev-icon { height:22px;width:22px; } .profile-header { background:#367d62; } .profile-bg { background:#367d62; } .stat-val { color:#283e34; }

.profile-header { background:#d9edce; padding-bottom:14px; }
.profile-bg { background:#d9edce; }
.level-badge { background:#f4d89b; }
.level-icon .ev-icon { width:14px;height:14px; }
.nickname { color:#283e34; }
.exp-label,.pet-stage { color:#53695a; }
</style>
