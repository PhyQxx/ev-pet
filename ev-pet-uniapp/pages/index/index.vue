<template>
  <view class="page">
    <!-- Header -->
    <view class="header">
      <view class="header-left">
        <view class="pet-avatar"><image class="ev-brand-art" src="/static/ui/brand.png" mode="aspectFit" /></view>
        <view class="pet-header-info">
          <text class="pet-name">EV Pet</text>
          <text class="pet-level">治愈小岛</text>
        </view>
      </view>
      <view class="header-right">
        <button class="icon-btn" @click="toAchievement">
          <image class="ev-icon" src="/static/ui/bell.png" mode="aspectFit" />
        </button>
        <view class="icon-btn coin-btn">
          <image class="ev-icon" src="/static/ui/coin.png" mode="aspectFit" />
          <text class="coin-num">{{ petInfo?.gold || userInfo?.gold || 0 }}</text>
        </view>
      </view>
    </view>

    <!-- 宠物小岛：真实等级、阶段与心情，不写入演示数值。 -->
    <view class="hero-intro">
      <text class="hero-eyebrow">MY LITTLE ISLAND</text>
      <text class="hero-title">{{ petInfo?.name || '小可爱' }}的今天</text>
      <text class="hero-subtitle">把日常照料变成温柔的陪伴</text>
    </view>
    <view class="pet-stage">
      <view class="pet-bg"></view>
      <view class="garden-sun"></view>
      <view class="garden-hill hill-back"></view>
      <view class="garden-hill hill-front"></view>
      <view class="pet-container">
        <view class="pet-stage-info">
          <text class="stage-name">{{ petInfo?.name || '小可爱' }}</text>
          <text class="stage-level">Lv.{{ petInfo?.level || 1 }} · {{ stageName }}</text>
          <text class="stage-mood">{{ moodText }}</text>
        </view>
        <view class="pet-sprite" :class="petStatusClass"><image class="ev-pet-art" src="/static/ui/fox.png" mode="aspectFit" /></view>
      </view>
      <view class="pet-stage-footer">
        <view class="pet-stage-dot"></view>
        <text class="pet-mood-text">主人~ 我现在 {{ moodText }} 哦~</text>
      </view>
    </view>

    <!-- Status Bars -->
    <view class="status-section">
      <view class="status-row">
        <view class="status-heading">宠物状态</view>
        <view class="status-item">
          <view class="status-label">
            <view class="status-icon"><image class="ev-icon" src="/static/ui/bolt.png" mode="aspectFit" /></view>
            <text>体力</text>
          </view>
          <view class="status-bar-wrap">
            <view class="status-bar">
              <view class="status-bar-fill health" :class="{ low: health < 20 }" :style="{ width: health + '%' }"></view>
            </view>
            <text class="status-value">{{ health }}</text>
          </view>
        </view>
        <view class="status-item">
          <view class="status-label">
            <view class="status-icon"><image class="ev-icon" src="/static/ui/feed.png" mode="aspectFit" /></view>
            <text>饱食</text>
          </view>
          <view class="status-bar-wrap">
            <view class="status-bar">
              <view class="status-bar-fill fullness" :class="{ low: fullness < 20 }" :style="{ width: fullness + '%' }"></view>
            </view>
            <text class="status-value">{{ fullness }}</text>
          </view>
        </view>
        <view class="status-item">
          <view class="status-label">
            <view class="status-icon"><image class="ev-icon" src="/static/ui/heart.png" mode="aspectFit" /></view>
            <text>心情</text>
          </view>
          <view class="status-bar-wrap">
            <view class="status-bar">
              <view class="status-bar-fill mood" :class="{ low: petMood < 20 }" :style="{ width: petMood + '%' }"></view>
            </view>
            <text class="status-value">{{ petMood }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- Quick Actions -->
    <view class="action-section">
      <view class="section-title">日常照料</view>
      <view class="action-grid">
        <button class="action-btn" @click="doAction('feed')">
          <view class="action-icon" style="background:rgba(255,224,160,0.3);"><image class="ev-icon" src="/static/ui/feed.png" mode="aspectFit" /></view>
          <text class="action-label">喂食</text>
          <text class="action-count">饱食 +20</text>
        </button>
        <button class="action-btn" @click="doAction('bath')">
          <view class="action-icon" style="background:rgba(168,216,234,0.3);"><image class="ev-icon" src="/static/ui/bath.png" mode="aspectFit" /></view>
          <text class="action-label">清洁</text>
          <text class="action-count">体力 +20</text>
        </button>
        <button class="action-btn" @click="doAction('play')">
          <view class="action-icon" style="background:rgba(54,125,98,0.3);"><image class="ev-icon" src="/static/ui/play.png" mode="aspectFit" /></view>
          <text class="action-label">陪玩</text>
          <text class="action-count">心情 +20</text>
        </button>
        <button class="action-btn" @click="toWork">
          <view class="action-icon" style="background:rgba(184,241,204,0.3);"><image class="ev-icon" src="/static/ui/work.png" mode="aspectFit" /></view>
          <text class="action-label">打工</text>
          <text class="action-count">查看可用工作</text>
        </button>
      </view>
    </view>

    <!-- Friends -->
    <view class="friends-section">
      <view class="section-title">宠物好友（示例）</view>
      <scroll-view class="friends-scroll" scroll-x>
        <view class="friend-chip" v-for="f in mockFriends" :key="f.name">
          <view class="friend-avatar">{{ f.emoji }}</view>
          <text class="friend-name">{{ f.name }}</text>
        </view>
      </scroll-view>
    </view>

    <!-- Daily Quests -->
    <view class="quest-section">
      <view class="section-title">今日任务（示例）</view>
      <view class="quest-card">
        <view class="quest-header">
          <view class="quest-title">每日活跃</view>
          <view class="quest-progress">{{ completedCount }}/{{ quests.length }} 完成</view>
        </view>
        <view class="quest-list">
          <view class="quest-item" v-for="q in quests" :key="q.text">
            <text class="quest-icon">{{ q.icon }}</text>
            <text class="quest-text">{{ q.text }}</text>
            <text class="quest-reward">💰+{{ q.reward }}</text>
            <view class="quest-check" :style="q.done ? 'background:#badbbe;' : 'background:rgba(0,0,0,0.1);'">
              <text v-if="q.done" style="color:white;font-size:10px;">✓</text>
              <text v-else style="font-size:10px;color:#888;">0</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- AI Chat CTA -->
    <view class="chat-cta-section">
      <view class="chat-cta-card" @click="toChat">
        <view class="chat-cta-left">
          <view class="chat-cta-emoji"><image class="ev-icon" src="/static/ui/chat.png" mode="aspectFit" /></view>
          <view class="chat-cta-info">
            <text class="chat-cta-title">和 AI 小福聊天</text>
            <text class="chat-cta-desc">聊聊心事、问问建议~</text>
          </view>
        </view>
        <view class="chat-cta-arrow"><image class="ev-icon" src="/static/ui/arrow.png" mode="aspectFit" /></view>
      </view>
    </view>

    <!-- Action Overlay -->
    <view class="action-overlay" :class="{ show: actionVisible }">
      <view class="action-modal">
        <view class="action-pet-big"><image class="ev-pet-art" src="/static/ui/fox.png" mode="aspectFit" /></view>
        <view class="action-title">{{ actionTitle }}</view>
        <view class="action-desc">{{ actionDesc }}</view>
        <view class="action-progress">
          <view class="action-progress-fill" :style="{ width: actionProgress + '%' }"></view>
        </view>
        <view class="action-complete" :class="{ show: actionDone }">{{ actionComplete }}</view>
      </view>
    </view>
  </view>
</template>

<script>
import { pet as petApi } from '@/utils/api.js'
import { store } from '@/store/index.js'

export default {
  data() {
    return {
      store,
      timer: null,
      actionVisible: false,
      actionTitle: '',
      actionDesc: '',
      actionComplete: '',
      actionProgress: 0,
      actionDone: false,
      stageName: '幼年期',
      mockFriends: [
        { emoji: '🐰', name: '兔小白' },
        { emoji: '🐱', name: '喵呜' },
        { emoji: '🐻', name: '小熊' },
        { emoji: '🦄', name: '独角兽' },
        { emoji: '🐨', name: '考拉' }
      ],
      quests: [
        { icon: '🍖', text: '喂食宠物 3 次', reward: 20, done: true },
        { icon: '💬', text: '和宠物聊天 5 次', reward: 30, done: true },
        { icon: '🎾', text: '陪玩 1 次', reward: 50, done: false },
        { icon: '⭐', text: '分享宠物到社交平台', reward: 100, done: false }
      ]
    }
  },
  computed: {
    petInfo() { return this.store.petInfo },
    userInfo() { return this.store.userInfo },
    stageName() { return this.store.stageName },
    completedCount() {
      return this.quests.filter(q => q.done).length
    },
    petEmoji() {
      const stage = this.store.petInfo?.stage || 1
      const status = this.store.petInfo?.status || 'happy'
      if (status === 'hungry') return '🥺'
      if (status === 'tired') return '😴'
      if (status === 'angry') return '😠'
      if (status === 'sleeping') return '💤'
      if (stage === 1) return '🐣'
      if (stage === 2) return '🐥'
      if (stage === 3) return '🦊'
      return '🦊'
    },
    petStatusClass() {
      const status = this.store.petInfo?.status || 'happy'
      return 'status-' + status
    },
    moodText() {
      const m = this.petMood
      if (m >= 80) return '很开心'
      if (m >= 50) return '还不错'
      if (m >= 20) return '有点低落'
      return '不太开心'
    },
    health() {
      return this.store.health
    },
    fullness() {
      return this.store.fullness
    },
    petMood() {
      return this.store.mood
    }
  },
  onShow() {
    this.store.init()
    this.timer = setInterval(() => this.store.loadPetInfo(), 30000)
  },
  onHide() {
    if (this.timer) clearInterval(this.timer)
  },
  onUnload() {
    if (this.timer) {
      clearInterval(this.timer)
      this.timer = null
    }
  },
  methods: {
    loadPetInfo() {
      this.store.loadPetInfo()
    },
    doAction(type) {
      const configs = {
        feed: { title: '喂食中...', desc: '小福正在享用美食~ 🍖', complete: '✨ 完成！饱食 +20', api: 'feed' },
        bath: { title: '洗澡中...', desc: '小福正在洗香香~ 🚿', complete: '✨ 完成！体力 +20', api: 'bath' },
        play: { title: '玩耍中...', desc: '小福玩得好开心~ 🎾', complete: '✨ 完成！心情 +20', api: 'play' }
      }
      const cfg = configs[type]
      if (!cfg) return

      this.actionTitle = cfg.title
      this.actionDesc = cfg.desc
      this.actionComplete = cfg.complete
      this.actionProgress = 0
      this.actionDone = false
      this.actionVisible = true

      petApi[cfg.api]().then(data => {
        this.petInfo = data
      }).catch(() => {})

      let progress = 0
      const interval = setInterval(() => {
        progress += 5
        this.actionProgress = Math.min(progress, 100)
        if (progress >= 100) {
          clearInterval(interval)
          this.actionDone = true
          this.actionTitle = this.actionComplete
          this.actionDesc = '🎉'
          setTimeout(() => {
            this.actionVisible = false
          }, 1200)
        }
      }, 100)
    },
    toWork() {
      uni.navigateTo({ url: '/pages/work/work' })
    },
    toChat() {
      uni.switchTab({ url: '/pages/chat/chat' })
    },
    toAchievement() {
      uni.navigateTo({ url: '/pages/achievement/achievement' })
    }
  }
}
</script>

<style scoped>
/* CSS Variables */
page {
  --primary: #367d62;
  --primary-dark: #28664e;
  --primary-light: #e4f0df;
  --secondary: #73b3bf;
  --secondary-dark: #5a9dac;
  --secondary-light: #e5f0f3;
  --yellow: #f4d89b;
  --yellow-dark: #e6b35b;
  --yellow-light: #fbefce;
  --purple: #367d62;
  --purple-light: #e4f0df;
  --green: #badbbe;
  --coral: #e3a19b;
  --red: #bf4745;
  --bg: #f7f3eb;
  --bg-page: #f7f3eb;
  --text: #283e34;
  --text-secondary: #6b7b71;
  --text-muted: #68786d;
  --radius: 20px;
  --radius-sm: 12px;
  --radius-full: 999px;
  --shadow: 0 4px 16px rgba(40,62,52, 0.08);
  --shadow-lg: 0 8px 32px rgba(40,62,52, 0.14);
}

.page {
  min-height: 100vh;
  background: #f7f3eb;
  padding-bottom: 140rpx;
}

/* Header */
.header {
  padding: 10px 16px 6px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: sticky;
  top: 0;
  z-index: 10;
  background: linear-gradient(to bottom, #f7f3eb, transparent);
}
.header-left { display: flex; align-items: center; gap: 10px; }
.pet-avatar {
  width: 36px; height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #e4f0df, #e4f0df);
  border: 2px solid white;
  display: flex; align-items: center; justify-content: center;
  font-size: 20px;
  box-shadow: 0 4px 16px rgba(40,62,52, 0.08);
}
.pet-header-info { display: flex; flex-direction: column; }
.pet-name {
  font-size: 17px;
  font-weight: 700;
  color: #283e34;
  letter-spacing: 0.5px;
}
.pet-level {
  font-size: 11px;
  color: #367d62;
  font-weight: 600;
}
.header-right { display: flex; gap: 10px; align-items: center; }
.icon-btn {
  width: 36px; height: 36px;
  border-radius: 12px;
  border: none;
  background: rgba(255,255,255,0.8);

  color: #6b7b71;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
  transition: all 150ms;
  box-shadow: 0 4px 16px rgba(40,62,52, 0.08);
  padding: 0;
}
.icon-btn:active { transform: scale(0.92); background: #e4f0df; }
.icon-btn svg { width: 18px; height: 18px; }
.coin-btn {
  width: auto;
  padding: 0 12px;
  gap: 4px;
  font-size: 12px;
  flex-direction: row;
}
.coin-num { font-size: 12px; font-weight: 700; color: #283e34; margin-left: 2px; }

/* Pet Stage */
.pet-stage {
  position: relative;
  padding: 20px 16px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.pet-bg {
  position: absolute;
  top: 0; left: 0; right: 0;
  height: 240px;
  background: linear-gradient(180deg, #e4f0df 0%, #f7f3eb 100%);
  border-radius: 0 0 40px 40px;
  z-index: 0;
}
.pet-container {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.pet-sprite {
  font-size: 120px;
  line-height: 1;
  animation: petBreathe 2s ease-in-out infinite;
  filter: drop-shadow(0 8px 16px rgba(54,125,98,0.35));
  user-select: none;
  margin-bottom: 8px;
}
@keyframes petBreathe {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-6px) scale(1.02); }
}
.pet-mood-text {
  font-size: 13px;
  color: #6b7b71;
  background: rgba(255,255,255,0.85);

  padding: 4px 14px;
  border-radius: 999px;
  box-shadow: 0 4px 16px rgba(40,62,52, 0.08);
  margin-bottom: 12px;
}
.mood-highlight { font-weight: 600; color: #28664e; }

/* Status Bars */
.status-section {
  padding: 0 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.status-row {
  display: flex;
  gap: 10px;
  background: rgba(255,255,255,0.85);

  border-radius: 16px;
  padding: 12px 14px;
  box-shadow: 0 4px 16px rgba(40,62,52, 0.08);
}
.status-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.status-label {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #68786d;
  font-weight: 600;
}
.status-icon { font-size: 13px; }
.status-bar-wrap { display: flex; align-items: center; gap: 6px; }
.status-bar {
  flex: 1;
  height: 8px;
  border-radius: 4px;
  background: rgba(0,0,0,0.07);
  overflow: hidden;
}
.status-bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 600ms ease;
}
.status-bar-fill.health { background: linear-gradient(90deg, #73b3bf, #5a9dac); }
.status-bar-fill.fullness { background: linear-gradient(90deg, #f4d89b, #e6b35b); }
.status-bar-fill.mood { background: linear-gradient(90deg, #e4f0df, #367d62); }
.status-bar-fill.low { background: linear-gradient(90deg, #e3a19b, #bf4745); animation: pulseBar 1s ease-in-out infinite; }
@keyframes pulseBar {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.65; }
}
.status-value {
  font-size: 12px;
  font-weight: 700;
  color: #283e34;
  min-width: 28px;
  text-align: right;
}

/* Quick Actions */
.action-section {
  padding: 16px 16px 8px;
}
.section-title {
  font-size: 15px;
  font-weight: 700;
  color: #283e34;
  margin-bottom: 12px;
}
.action-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}
.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 14px 4px;
  border-radius: 16px;
  border: none;
  background: rgba(255,255,255,0.9);

  box-shadow: 0 4px 16px rgba(40,62,52, 0.08);
  cursor: pointer;
  transition: all 200ms;
  font-family: inherit;
}
.action-btn:active { transform: scale(0.93); box-shadow: 0 8px 32px rgba(40,62,52, 0.14); }
.action-icon {
  width: 48px; height: 48px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 24px;
  margin-bottom: 2px;
}
.action-label { font-size: 12px; font-weight: 600; color: #6b7b71; }
.action-count {
  font-size: 10px;
  color: #68786d;
  background: #f7f3eb;
  padding: 2px 6px;
  border-radius: 999px;
}

/* Friends */
.friends-section {
  padding: 16px 16px 8px;
}
.friends-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
}
.friends-scroll::-webkit-scrollbar { display: none; }
.friend-chip {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}
.friend-avatar {
  width: 52px; height: 52px;
  border-radius: 50%;
  background: linear-gradient(135deg, #e4f0df, #e4f0df);
  border: 2px solid white;
  display: flex; align-items: center; justify-content: center;
  font-size: 28px;
  box-shadow: 0 4px 16px rgba(40,62,52, 0.08);
}
.friend-name { font-size: 10px; color: #6b7b71; }

/* Daily Quests */
.quest-section {
  padding: 16px 16px 8px;
}
.quest-card {
  background: linear-gradient(135deg, #e4f0df, #e4f0df);
  border-radius: 16px;
  padding: 14px 16px;
  box-shadow: 0 4px 16px rgba(40,62,52, 0.08);
}
.quest-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.quest-title { font-size: 14px; font-weight: 700; color: #283e34; }
.quest-progress { font-size: 11px; color: #28664e; font-weight: 600; }
.quest-list { display: flex; flex-direction: column; gap: 8px; }
.quest-item {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(255,255,255,0.7);

  border-radius: 12px;
  padding: 10px 12px;
}
.quest-icon { font-size: 18px; }
.quest-text { flex: 1; font-size: 12px; color: #6b7b71; }
.quest-reward { font-size: 11px; color: #87601d; font-weight: 700; display: flex; align-items: center; gap: 2px; }
.quest-check {
  width: 20px; height: 20px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}

/* Chat CTA */
.chat-cta-section {
  padding: 16px 16px 8px;
}
.chat-cta-card {
  background: linear-gradient(135deg, #e4f0df, #e4f0df);
  border-radius: 16px;
  padding: 14px 16px;
  box-shadow: 0 4px 16px rgba(40,62,52, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.chat-cta-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.chat-cta-emoji {
  font-size: 32px;
}
.chat-cta-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.chat-cta-title { font-size: 14px; font-weight: 700; color: #283e34; }
.chat-cta-desc { font-size: 12px; color: #6b7b71; }
.chat-cta-arrow { font-size: 20px; color: #367d62; }

/* Action Overlay */
.action-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.4);
  display: flex; align-items: center; justify-content: center;
  z-index: 999; opacity: 0; pointer-events: none; transition: opacity 250ms;
}
.action-overlay.show { opacity: 1; pointer-events: all; }
.action-modal {
  background: #fffdfa;
  border-radius: 16px;
  padding: 24px;
  width: 280px;
  text-align: center;
  box-shadow: 0 8px 40px rgba(40,62,52, 0.2);
  animation: modalIn 300ms cubic-bezier(0.34, 1.56, 0.64, 1);
}
@keyframes modalIn {
  from { opacity: 0; transform: scale(0.8) translateY(20px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}
.action-pet-big { font-size: 80px; margin-bottom: 12px; }
.action-title { font-size: 16px; font-weight: 700; color: #283e34; margin-bottom: 4px; }
.action-desc { font-size: 13px; color: #6b7b71; margin-bottom: 16px; }
.action-progress {
  height: 8px; border-radius: 4px;
  background: rgba(0,0,0,0.07);
  margin-bottom: 12px; overflow: hidden;
}
.action-progress-fill {
  height: 100%; border-radius: 4px;
  background: #367d62;
  transition: width 200ms ease;
}
.action-complete {
  font-size: 13px; font-weight: 700; color: #367d62;
  display: none;
}
.action-complete.show { display: block; }

/* 治愈小岛：统一功能图标尺寸、宠物插画和触控反馈。 */
.ev-icon { width: 22px; height: 22px; flex-shrink: 0; display: inline-block; vertical-align: middle; }
.ev-pet-art { width: 100%; height: 100%; display: block; }
.ev-brand-art { width: 146rpx; height: 146rpx; display: block; }

/* 岛屿首页：使用参考稿的暖白卡片、层叠圆丘和原创小福。 */
.page { background: #f7f3eb; color: #283e34; padding-bottom: 24px; max-width: 580px; margin: 0 auto; }
.header { padding: 12px 16px; background: #f7f3eb; }
.pet-avatar { width: 38px; height: 38px; background: none; border: none; box-shadow: none; border-radius: 12px; }
.pet-avatar .ev-brand-art { width:38px; height:38px; }
.pet-name { font-size: 18px; letter-spacing: -0.4px; }
.pet-level { font-size: 11px; color: #6b7b71; }
.icon-btn { background: #fffdfa; border: 1px solid #e3e9db; box-shadow:none; min-width:36px; height:38px; }
.icon-btn .ev-icon { width: 18px; height:18px; }
.coin-num { color:#87601d; }
.hero-intro { padding: 12px 16px 10px; display:flex; flex-direction:column; gap:2px; }
.hero-eyebrow { font-size: 10px; letter-spacing: 1.4px; color:#367d62; font-weight:700; }
.hero-title { font-size: 27px; font-weight:750; color:#283e34; }
.hero-subtitle { font-size:12px; color:#6b7b71; }
.pet-stage { display:block; margin:0 16px 14px; padding:0; background:#d9edce; border:1px solid #e3e9db; border-radius:20px; overflow:hidden; }
.pet-bg { position:absolute; inset:0; height:auto; background:#d9edce; border-radius:0; }
.garden-sun { position:absolute; right:38px; top:15px; width:44px; height:44px; background:#fff0b3; border-radius:50%; }
.garden-hill { position:absolute; border-radius:50% 50% 0 0; background:#abcba4; height:84px; width:85%; bottom:20px; }
.hill-back { left:-20%; transform:rotate(9deg); }
.hill-front { right:-22%; background:#bed9ad; }
.pet-container { min-height:175px; position:relative; display:flex; flex-direction:row; align-items:center; justify-content:space-between; padding:10px 12px 0 15px; }
.pet-stage-info { position:relative; z-index:2; display:flex; flex-direction:column; flex:1; min-width:0; gap:6px; align-items:flex-start; }
.stage-name { color:#283e34; font-size:24px; font-weight:750; line-height:1.15; overflow-wrap: anywhere; }
.stage-level { font-size:10px; padding:4px 7px; border-radius:8px; background:#367d62; color:#fffdfa; }
.stage-mood { font-size:11px; color:#367d62; font-weight:600; }
.pet-sprite { width:54%; max-width:200px; height:160px; margin:0; filter:none; animation:none; }
.pet-stage-footer { position:relative; display:flex; align-items:center; gap:6px; padding:9px 14px; background:rgba(255,253,250,.8); }
.pet-stage-dot { width:7px; height:7px; background:#367d62; border-radius:50%; flex-shrink:0; }
.pet-mood-text { padding:0; margin:0; font-size:11px; color:#283e34; background:transparent; box-shadow:none; }
.status-row { flex-direction:column; gap:12px; background:#fffdfa; border:1px solid #e3e9db; border-radius:16px; padding:14px; box-shadow:none; }
.status-heading { font-size:15px; font-weight:700; color:#283e34; }
.status-item { flex-direction:row; align-items:center; }
.status-label { min-width:58px; font-size:12px; color:#283e34; font-weight:500; }
.status-label .ev-icon { width:16px; height:16px; }
.status-bar-wrap { flex:1; min-width:0; }
.status-bar { height:7px; background:#e3e9db; }
.status-bar-fill.health { background:#73b3bf; }
.status-bar-fill.fullness { background:#e6b35b; }
.status-bar-fill.mood { background:#e3a19b; }
.action-section { margin:14px 16px 0; padding:14px 12px; border:1px solid #e3e9db; border-radius:16px; background:#fffdfa; }
.action-grid { gap:6px; }
.action-btn { background:#f7f3eb; border:1px solid #e3e9db; border-radius:12px; box-shadow:none; padding:10px 3px; gap:4px; min-width:0; margin:0; }
.action-btn::after,.icon-btn::after { border:0; }
.action-icon { width:34px; height:34px; border-radius:10px; background:#e4f0df !important; }
.action-icon .ev-icon { width:21px; height:21px; }
.action-label { color:#283e34; font-size:12px; font-weight:650; }
.action-count { font-size:9px; color:#6b7b71; padding:0; background:transparent; white-space:normal; text-align:center; }
.quest-card,.chat-cta-card { border:1px solid #e3e9db; background:#fffdfa; box-shadow:none; }
.quest-item { background:#f7f3eb; }
.chat-cta-emoji .ev-icon { width:30px; height:30px; }
.friends-scroll { white-space:nowrap; }
.friend-chip { display:inline-flex; margin-right:12px; }
.action-pet-big { width:130px; height:100px; margin:0 auto 12px; }
@media (max-width: 340px) {
 .pet-container { min-height:150px; } .pet-sprite { height:132px; } .stage-name { font-size:20px; } .action-grid { gap:4px; } .action-count { font-size:8px; }
}
</style>
