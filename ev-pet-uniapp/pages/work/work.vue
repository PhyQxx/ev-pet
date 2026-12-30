<template>
  <view class="page">
    <!-- Top Bar -->
    <view class="top-bar">
      <view class="top-bar-row">
        <view class="top-bar-left">
          <view class="top-bar-title">打工系统</view>
          <view class="top-bar-sub">宠物外出工作，赚取金币奖励</view>
        </view>
        <view class="energy-wrap">
          <view class="energy-icon"><image class="ev-icon" src="/static/ui/bolt.png" mode="aspectFit" /></view>
          <view class="energy-track">
            <view class="energy-fill" :style="{ width: energy + '%' }"></view>
          </view>
          <text class="energy-text">{{ energy }}</text>
        </view>
      </view>
    </view>

    <!-- Tab Bar -->
    <view class="tab-bar">
      <view class="tab-btn" :class="{ active: currentTab === 'work' }" @click="switchTab('work')">打工</view>
      <view class="tab-btn" :class="{ active: currentTab === 'earnings' }" @click="switchTab('earnings')">收益</view>
      <view class="tab-btn" :class="{ active: currentTab === 'history' }" @click="switchTab('history')">记录</view>
    </view>

    <!-- Content -->
    <view class="content">
      <!-- Work Tab -->
      <view v-if="currentTab === 'work'">
        <!-- Working Banner -->
        <view class="working-banner" v-if="workStatus === 'working'">
          <view class="working-pet-emoji"><image class="ev-pet-art" src="/static/ui/fox.png" mode="aspectFit" /></view>
          <view class="working-title">{{ petInfo?.name || '宠物' }}正在努力打工中...</view>
          <view class="working-job">{{ currentWorkJob?.name }} · 收益 +{{ currentWorkJob?.reward }} 🪙</view>
          <view class="working-timer">{{ timerDisplay }}</view>
          <view class="progress-track">
            <view class="progress-fill" :style="{ width: progressPercent + '%' }"></view>
          </view>
          <view class="time-left">剩余 {{ timeLeftText }} 完成</view>
          <button class="cancel-btn" @click="cancelWork">取消打工</button>
        </view>

        <!-- Complete Banner -->
        <view class="complete-banner" v-if="workStatus === 'completed'">
          <text class="complete-emoji">🎉</text>
          <view class="complete-title">打工完成！</view>
          <view class="complete-job">{{ petInfo?.name || '宠物' }}完成了「{{ completedJob?.name }}」</view>
          <view class="complete-reward">+ {{ completedJob?.reward }} 🪙</view>
          <view class="complete-exp">+ {{ completedJob?.exp }} 经验</view>
          <button class="confirm-btn" @click="confirmComplete">确定</button>
        </view>

        <!-- Idle Pet Card -->
        <view class="status-card" v-if="workStatus === 'idle'">
          <view class="status-inner">
            <view class="status-avatar"><image class="ev-pet-art" src="/static/ui/fox.png" mode="aspectFit" /></view>
            <view class="status-info">
              <view class="status-name">{{ petInfo?.name || '加载中...' }}</view>
              <view class="status-type">LV.{{ petInfo?.level || 1 }} {{ stageName }}</view>
              <view class="status-stats">
                <text>⚡ {{ energy }}</text>
                <text>😊 {{ petMood }}</text>
              </view>
            </view>
            <view class="status-right">
              <button class="work-main-btn" @click="openQuickWork">🚀 开始打工</button>
              <text class="work-hint">消耗 ⚡{{ currentWorkJob?.energyCost || 0 }}</text>
            </view>
          </view>
        </view>

        <!-- Quick Jobs -->
        <view class="section" v-if="workStatus === 'idle'">
          <view class="section-header">
            <view class="section-title">快速打工</view>
          </view>
          <view class="quick-grid">
            <view class="quick-card" v-for="job in quickJobs" :key="job.id" :class="{ locked: !job.unlocked }" @click="openJobModal(job)">
              <text class="quick-icon">{{ job.emoji }}</text>
              <view class="quick-name">{{ job.name }}</view>
              <view class="quick-reward">+{{ job.reward }} 🪙</view>
              <view class="quick-time">⏱ {{ job.duration }}分钟</view>
              <button class="quick-btn" :disabled="!job.unlocked || energy < job.energyCost">{{ job.unlocked ? '开始' : '🔒' }}</button>
            </view>
          </view>
        </view>

        <!-- All Jobs -->
        <view class="section" v-if="workStatus === 'idle'">
          <view class="section-header">
            <view class="section-title">全部工作</view>
          </view>
          <view class="job-card" v-for="job in allJobs" :key="job.id" :class="{ locked: !job.unlocked }" @click="openJobModal(job)">
            <view class="job-icon" :style="{ background: job.bgColor }">{{ job.emoji }}</view>
            <view class="job-info">
              <view class="job-name">{{ job.name }}</view>
              <view class="job-desc">{{ job.sub }}</view>
              <view class="job-tags">
                <text class="job-tag">⏱ {{ job.duration }}分钟</text>
                <text class="job-tag hard" v-if="job.energyCost >= 25">⚡ {{ job.energyCost }}</text>
              </view>
            </view>
            <view class="job-reward-side" v-if="job.unlocked">
              <view class="job-gold">🪙 +{{ job.reward }}</view>
              <view class="job-time">LV.{{ job.minLevel }}</view>
            </view>
            <view class="lock-side" v-else>
              <text style="font-size:20px;">🔒</text>
              <view class="job-gold">🪙 +{{ job.reward }}</view>
              <view class="job-time">LV.{{ job.minLevel }}</view>
            </view>
          </view>
        </view>
      </view>

      <!-- Earnings Tab -->
      <view v-if="currentTab === 'earnings'">
        <view class="earnings-card">
          <view class="earnings-header">
            <view class="earnings-title">今日收益</view>
            <view class="earnings-more">{{ todayStr }}</view>
          </view>
          <view class="earnings-total">
            <view class="earnings-total-label">今日累计收入</view>
            <view class="earnings-total-value">🪙 {{ todayTotal }}</view>
          </view>
          <view class="earnings-list">
            <view class="earnings-item" v-for="item in todayRecords" :key="item.id">
              <text class="earnings-icon">{{ item.emoji }}</text>
              <view class="earnings-info">
                <view class="earnings-job">{{ item.workName }}</view>
                <view class="earnings-date">{{ item.dateStr }}</view>
              </view>
              <view class="earnings-amount">+{{ item.reward }}</view>
            </view>
            <view v-if="todayRecords.length === 0" class="empty-tip">今日暂无收益记录</view>
          </view>
        </view>
      </view>

      <!-- History Tab -->
      <view v-if="currentTab === 'history'">
        <view class="section">
          <view class="section-header">
            <view class="section-title">打工履历</view>
          </view>
          <view class="history-card" v-for="record in allRecords" :key="record.id">
            <view class="history-icon" :style="{ background: record.bgColor }">{{ record.emoji }}</view>
            <view class="history-info">
              <view class="history-name">{{ record.workName }} ✓</view>
              <view class="history-desc">{{ record.dateStr }}</view>
            </view>
            <text style="font-size:22px;">🎉</text>
          </view>
          <view v-if="allRecords.length === 0" class="empty-tip">暂无打工记录</view>
        </view>
      </view>
    </view>

    <view style="height:36px;"></view>

    <!-- Job Modal -->
    <view class="modal-overlay" :class="{ show: modalVisible }" @click="closeModal">
      <view class="modal" @click.stop>
        <view class="modal-handle"></view>
        <text class="modal-emoji">{{ selectedJob?.emoji }}</text>
        <view class="modal-title">{{ selectedJob?.name }}</view>
        <view class="modal-sub">{{ selectedJob?.sub }}</view>
        <view class="modal-stats">
          <view class="modal-stat">
            <view class="modal-stat-icon"><image class="ev-icon" src="/static/ui/coin.png" mode="aspectFit" /></view>
            <view class="modal-stat-val">+{{ selectedJob?.reward }}</view>
            <view class="modal-stat-label">收益</view>
          </view>
          <view class="modal-stat">
            <text class="modal-stat-icon">⏱</text>
            <view class="modal-stat-val">{{ selectedJob?.duration }}分钟</view>
            <view class="modal-stat-label">时长</view>
          </view>
          <view class="modal-stat">
            <view class="modal-stat-icon"><image class="ev-icon" src="/static/ui/bolt.png" mode="aspectFit" /></view>
            <view class="modal-stat-val">-{{ selectedJob?.energyCost }}</view>
            <view class="modal-stat-label">消耗体力</view>
          </view>
          <view class="modal-stat">
            <view class="modal-stat-icon"><image class="ev-icon" src="/static/ui/star.png" mode="aspectFit" /></view>
            <view class="modal-stat-val">+{{ selectedJob?.exp }}</view>
            <view class="modal-stat-label">经验</view>
          </view>
        </view>
        <view class="modal-desc">{{ selectedJob?.desc }}</view>
        <button class="modal-start-btn" :disabled="!selectedJob?.unlocked || energy < selectedJob?.energyCost" @click="confirmStartWork">🐾 开始打工</button>
        <view class="modal-cancel" @click="closeModal">取消</view>
      </view>
    </view>
  </view>
</template>

<script>
import { work as workApi } from '@/utils/api.js'
import { store } from '@/store/index.js'

export default {
  data() {
    return {
      store,
      currentTab: 'work',
      energy: 70,
      petMood: 92,
      workStatus: 'idle',
      workTimer: null,
      workSeconds: 0,
      timerDisplay: '00:00',
      timeLeftText: '0分0秒',
      progressPercent: 0,
      currentWorkJob: null,
      completedJob: null,
      quickJobs: [],
      allJobs: [],
      todayRecords: [],
      allRecords: [],
      modalVisible: false,
      selectedJob: null,
      todayTotal: 0,
      todayStr: '',
      stageName: '幼年期'
    }
  },
  computed: {
    petInfo() { return this.store.petInfo },
    petEmoji() {
      return this.store.petEmoji
    },
    stageName() { return this.store.stageName }
  },
  onLoad() {
    const now = new Date()
    this.todayStr = `${now.getMonth() + 1}月${now.getDate()}日`
  },
  onShow() {
    this.loadData()
  },
  onUnload() {
    if (this.workTimer) clearInterval(this.workTimer)
  },
  methods: {
    switchTab(tab) { this.currentTab = tab },
    loadData() {
      this.store.loadPetInfo().then(data => {
        if (data) {
          this.energy = data.energy || data.health || 70
          this.petMood = data.mood || 90
        }
      }).catch(() => {})

      workApi.getInfo().then(data => {
        if (data.jobs) this.buildJobs(data.jobs)
        if (data.working) this.startWorking(data.working.job, data.working.endTime, false)
        if (data.todayRecords) {
          this.todayRecords = data.todayRecords
          this.todayTotal = data.todayTotal || data.todayRecords.reduce((s, r) => s + (r.reward || 0), 0)
        }
        if (data.records) this.allRecords = data.records
      }).catch(() => {
        this.loadMockData()
      })
    },
    buildJobs(jobs) {
      const bgColors = { '做作业': '#FFF0F5', '打扫房间': '#F0FFF5', '便利店兼职': '#FFF4C2', '外卖派送员': '#FFF0F5', '家教老师': '#F0FFF5', '咖啡馆服务员': '#F5F0FF', '插画师': '#F5F0FF', '主播助理': '#FFFBEF' }
      this.quickJobs = jobs.slice(0, 4).map(j => ({ ...j, bgColor: bgColors[j.name] || '#F9F5FF', energyCost: j.energyCost || 15, exp: j.exp || 10 }))
      this.allJobs = jobs.map(j => ({ ...j, bgColor: bgColors[j.name] || '#F9F5FF', energyCost: j.energyCost || 15, exp: j.exp || 10 }))
      if (this.quickJobs.length > 0 && !this.currentWorkJob) this.currentWorkJob = this.quickJobs[0]
    },
    loadMockData() {
      const mockJobs = [
        { id: 1, emoji: '📚', name: '做作业', sub: '温故知新', reward: 20, duration: 5, energyCost: 10, exp: 5, desc: '认真完成作业~', minLevel: 1, unlocked: true, bgColor: '#FFF0F5' },
        { id: 2, emoji: '🧹', name: '打扫房间', sub: '简单家务', reward: 35, duration: 10, energyCost: 15, exp: 10, desc: '打扫得干干净净！', minLevel: 1, unlocked: true, bgColor: '#F0FFF5' },
        { id: 3, emoji: '🏪', name: '便利店兼职', sub: '城市打工', reward: 60, duration: 20, energyCost: 20, exp: 20, desc: '在便利店帮忙~', minLevel: 5, unlocked: true, bgColor: '#FFF4C2' },
        { id: 4, emoji: '🛵', name: '外卖派送员', sub: '风里来雨里去', reward: 80, duration: 30, energyCost: 25, exp: 30, desc: '穿梭城市送外卖~', minLevel: 5, unlocked: true, bgColor: '#FFF0F5' },
        { id: 5, emoji: '👩‍🏫', name: '家教老师', sub: '知识就是金币', reward: 150, duration: 45, energyCost: 35, exp: 50, desc: '耐心地帮助学习~', minLevel: 10, unlocked: true, bgColor: '#F0FFF5' },
        { id: 6, emoji: '🎨', name: '插画师', sub: '艺术创作', reward: 250, duration: 60, energyCost: 40, exp: 80, desc: '绘制可爱插画~', minLevel: 20, unlocked: false, bgColor: '#F5F0FF' },
        { id: 7, emoji: '🎙️', name: '主播助理', sub: '直播行业', reward: 400, duration: 90, energyCost: 50, exp: 120, desc: '协助直播准备~', minLevel: 30, unlocked: false, bgColor: '#FFFBEF' },
      ]
      this.quickJobs = mockJobs.slice(0, 4)
      this.allJobs = mockJobs
      this.currentWorkJob = mockJobs[0]
      this.todayRecords = [
        { id: 1, workName: '打扫房间', emoji: '🧹', reward: 35, duration: 10, dateStr: '今天 14:20', bgColor: '#F0FFF5', exp: 10 },
        { id: 2, workName: '便利店兼职', emoji: '🏪', reward: 60, duration: 20, dateStr: '今天 11:30', bgColor: '#FFF4C2', exp: 20 },
        { id: 3, workName: '做作业', emoji: '📚', reward: 20, duration: 5, dateStr: '今天 09:15', bgColor: '#FFF0F5', exp: 5 },
      ]
      this.todayTotal = 115
      this.allRecords = [
        { id: 1, workName: '打扫房间', emoji: '🧹', reward: 35, duration: 10, dateStr: '2026-04-15', bgColor: '#F0FFF5', exp: 10 },
        { id: 2, workName: '便利店兼职', emoji: '🏪', reward: 60, duration: 20, dateStr: '2026-04-15', bgColor: '#FFF4C2', exp: 20 },
        { id: 3, workName: '做作业', emoji: '📚', reward: 20, duration: 5, dateStr: '2026-04-15', bgColor: '#FFF0F5', exp: 5 },
        { id: 4, workName: '外卖派送员', emoji: '🛵', reward: 80, duration: 30, dateStr: '2026-04-14', bgColor: '#FFF0F5', exp: 30 },
      ]
    },
    openJobModal(job) {
      if (!job.unlocked) { uni.showToast({ title: `需要 LV.${job.minLevel}`, icon: 'none' }); return }
      this.selectedJob = job
      this.modalVisible = true
    },
    closeModal() { this.modalVisible = false },
    openQuickWork() {
      const available = this.quickJobs.find(j => j.unlocked && this.energy >= j.energyCost)
      if (available) this.openJobModal(available)
      else uni.showToast({ title: '体力不足', icon: 'none' })
    },
    confirmStartWork() {
      if (!this.selectedJob) return
      if (this.energy < this.selectedJob.energyCost) { uni.showToast({ title: '体力不足！', icon: 'none' }); return }
      this.closeModal()
      const endTime = Date.now() + this.selectedJob.duration * 60000
      this.startWorking(this.selectedJob, endTime, true)
    },
    startWorking(job, endTime, fromApi) {
      this.currentWorkJob = job
      this.workStatus = 'working'
      this.workSeconds = Math.max(0, Math.floor((endTime - Date.now()) / 1000))
      this.updateTimer()
      this.workTimer = setInterval(() => {
        this.workSeconds--
        if (this.workSeconds <= 0) { clearInterval(this.workTimer); this.workStatus = 'completed'; this.completedJob = job }
        else this.updateTimer()
      }, 1000)
    },
    updateTimer() {
      const m = Math.floor(this.workSeconds / 60)
      const s = this.workSeconds % 60
      this.timerDisplay = `${String(m).padStart(2,'0')}:${String(s).padStart(2,'0')}`
      this.timeLeftText = `${m}分${s}秒`
      const total = this.currentWorkJob.duration * 60
      this.progressPercent = Math.round(((total - this.workSeconds) / total) * 100)
    },
    cancelWork() {
      if (this.workTimer) { clearInterval(this.workTimer); this.workTimer = null }
      this.workStatus = 'idle'
      this.workSeconds = 0
      uni.showToast({ title: '已取消打工', icon: 'none' })
    },
    confirmComplete() {
      this.workStatus = 'idle'
      this.completedJob = null
      petApi.getInfo().then(data => { this.energy = data.energy || data.health || 70 }).catch(() => {})
    }
  }
}
</script>

<style scoped>
page {
  --primary: #367d62; --primary-dark: #28664e; --primary-light: #e4f0df;
  --secondary: #73b3bf; --yellow: #f4d89b; --yellow-dark: #e6b35b;
  --purple: #367d62; --purple-light: #e4f0df;
  --green: #badbbe; --coral: #e3a19b; --red: #bf4745;
  --bg: #f7f3eb; --bg-page: #f7f3eb;
  --text: #283e34; --text-secondary: #6b7b71; --text-muted: #68786d;
  --radius: 20px; --radius-sm: 12px; --radius-full: 999px;
  --shadow: 0 4px 16px rgba(40,62,52, 0.08); --shadow-lg: 0 8px 32px rgba(40,62,52, 0.14);
}
.page { min-height: 100vh; background: #f7f3eb; padding-bottom: 36px; }
.top-bar { background: #367d62; padding: 16px 16px 14px; position: sticky; top: 0; z-index: 50; }
.top-bar-row { display: flex; align-items: flex-start; justify-content: space-between; }
.top-bar-title { font-size: 18px; font-weight: 700; color: #fffdfa; margin-bottom: 4px; }
.top-bar-sub { font-size: 12px; color: rgba(255,255,255,0.8); }
.energy-wrap { display: flex; align-items: center; gap: 6px; background: rgba(255,255,255,0.2); border-radius: 16px; padding: 6px 12px; }
.energy-icon { font-size: 14px; }
.energy-track { width: 50px; height: 8px; background: rgba(255,255,255,0.3); border-radius: 8px; overflow: hidden; }
.energy-fill { height: 100%; background: #f4d89b; border-radius: 8px; transition: width 0.5s; }
.energy-text { font-size: 12px; color: #fffdfa; font-weight: 600; }
.tab-bar { display: flex; gap: 8px; padding: 12px 16px 0; background: #f7f3eb; position: sticky; top: 88px; z-index: 40; }
.tab-btn { flex: 1; padding: 9px; text-align: center; border-radius: 12px; font-size: 13px; font-weight: 600; border: 1px solid #e4f0df; background: #fffdfa; color: #6b7b71; transition: all 0.2s; }
.tab-btn.active { background: #367d62; color: #fffdfa; border-color: #367d62; }
.content { padding: 16px; }
.working-banner { background: #f7f3eb; border: 2px solid #e4f0df; border-radius: 16px; padding: 20px; margin-bottom: 16px; text-align: center; }
.working-pet-emoji { font-size: 56px; display: block; margin-bottom: 8px; animation: pulse 2s infinite; }
@keyframes pulse { 0%,100%{transform:scale(1)} 50%{transform:scale(1.08)} }
.working-title { font-size: 15px; font-weight: 700; margin-bottom: 4px; }
.working-job { font-size: 13px; color: #6b7b71; margin-bottom: 10px; }
.working-timer { font-size: 28px; font-weight: 700; color: #367d62; margin-bottom: 10px; }
.progress-track { height: 10px; background: #e3e9db; border-radius: 10px; overflow: hidden; margin-bottom: 6px; }
.progress-fill { height: 100%; background: #367d62; border-radius: 10px; transition: width 1s linear; }
.time-left { font-size: 12px; color: #6b7b71; margin-bottom: 12px; }
.cancel-btn { margin-top: 12px; background: #FFF0F0; color: #bf4745; border: 1px solid #FFE5E5; padding: 8px 20px; border-radius: 12px; font-size: 13px; font-weight: 600; }
.complete-banner { background: #f7f3eb; border: 2px solid #e4f0df; border-radius: 16px; padding: 20px; margin-bottom: 16px; text-align: center; }
.complete-emoji { font-size: 56px; display: block; margin-bottom: 8px; }
.complete-title { font-size: 15px; font-weight: 700; margin-bottom: 4px; }
.complete-job { font-size: 13px; color: #6b7b71; margin-bottom: 10px; }
.complete-reward { font-size: 28px; font-weight: 700; color: #87601d; margin-bottom: 8px; }
.complete-exp { font-size: 13px; color: #6b7b71; margin-bottom: 16px; }
.confirm-btn { background: #e4f0df; color: #367d62; border: 1px solid #badbbe; padding: 8px 20px; border-radius: 12px; font-size: 13px; font-weight: 600; }
.status-card { background: #367d62; border-radius: 16px; padding: 20px; margin-bottom: 16px; position: relative; overflow: hidden; }
.status-card::before { content: ''; position: absolute; right: -20px; top: -20px; width: 100px; height: 100px; background: rgba(255,255,255,0.1); border-radius: 50%; }
.status-inner { display: flex; align-items: center; gap: 14px; position: relative; z-index: 1; }
.status-avatar { width: 64px; height: 64px; background: rgba(255,255,255,0.25); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 34px; border: 2px solid rgba(255,255,255,0.5); flex-shrink: 0; }
.status-info { flex: 1; color: #fffdfa; }
.status-name { font-size: 17px; font-weight: 700; margin-bottom: 2px; }
.status-type { font-size: 12px; opacity: 0.85; }
.status-stats { font-size: 12px; opacity: 0.9; margin-top: 6px; display: flex; gap: 12px; }
.status-right { display: flex; flex-direction: column; gap: 8px; align-items: center; }
.work-main-btn { background: #fffdfa; color: #367d62; padding: 10px 18px; border-radius: 14px; font-size: 13px; font-weight: 700; border: none; white-space: nowrap; }
.work-hint { font-size: 11px; opacity: 0.8; color: #fffdfa; }
.section { margin-bottom: 20px; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.section-title { font-size: 15px; font-weight: 700; display: flex; align-items: center; gap: 6px; color: #283e34; }
.section-title::before { content: ''; width: 3px; height: 14px; background: linear-gradient(180deg, #367d62, #367d62); border-radius: 2px; }
.section-more { font-size: 12px; color: #367d62; }
.quick-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
.quick-card { background: #fffdfa; border-radius: 16px; padding: 16px; text-align: center; border: 1px solid #e3e9db; cursor: pointer; transition: all 0.2s; }
.quick-card:active { transform: scale(0.97); }
.quick-card.locked { opacity: 0.55; }
.quick-icon { font-size: 36px; display: block; margin-bottom: 8px; }
.quick-name { font-size: 13px; font-weight: 700; margin-bottom: 4px; }
.quick-reward { font-size: 12px; color: #87601d; font-weight: 600; margin-bottom: 6px; }
.quick-time { font-size: 11px; color: #6b7b71; margin-bottom: 8px; }
.quick-btn { width: 100%; padding: 7px; border-radius: 10px; background: #367d62; color: #fffdfa; font-size: 12px; font-weight: 700; border: none; }
.quick-btn:disabled { opacity: 0.5; }
.job-card { background: #fffdfa; border-radius: 18px; padding: 16px; margin-bottom: 12px; border: 1px solid #e3e9db; display: flex; align-items: center; gap: 14px; transition: all 0.2s; cursor: pointer; }
.job-card:hover { transform: translateY(-2px); box-shadow: 0 6px 18px rgba(40,62,52,0.13); border-color: #367d62; }
.job-card.locked { opacity: 0.55; cursor: not-allowed; }
.job-icon { width: 50px; height: 50px; border-radius: 14px; display: flex; align-items: center; justify-content: center; font-size: 26px; flex-shrink: 0; }
.job-info { flex: 1; }
.job-name { font-size: 14px; font-weight: 700; margin-bottom: 2px; }
.job-desc { font-size: 11px; color: #6b7b71; margin-bottom: 6px; }
.job-tags { display: flex; gap: 4px; flex-wrap: wrap; }
.job-tag { padding: 2px 8px; background: #f5f7f1; border-radius: 8px; font-size: 10px; color: #367d62; border: 1px solid #e4f0df; }
.job-tag.hard { background: #fbefce; color: #8B6914; border-color: #e6b35b; }
.job-reward-side { text-align: right; flex-shrink: 0; }
.job-gold { font-size: 15px; font-weight: 700; display: flex; align-items: center; gap: 3px; justify-content: flex-end; }
.job-time { font-size: 11px; color: #6b7b71; margin-top: 2px; }
.lock-side { text-align: center; flex-shrink: 0; }
.earnings-card { background: #fffdfa; border-radius: 18px; padding: 18px; margin-bottom: 12px; border: 1px solid #e3e9db; }
.earnings-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.earnings-title { font-size: 14px; font-weight: 700; }
.earnings-more { font-size: 12px; color: #367d62; }
.earnings-total { text-align: center; padding: 16px 0; border-top: 1px solid #e3e9db; border-bottom: 1px solid #e3e9db; margin-bottom: 12px; }
.earnings-total-label { font-size: 12px; color: #6b7b71; margin-bottom: 4px; }
.earnings-total-value { font-size: 32px; font-weight: 700; color: #87601d; display: flex; align-items: center; justify-content: center; gap: 6px; }
.earnings-list { display: flex; flex-direction: column; gap: 10px; }
.earnings-item { display: flex; align-items: center; gap: 10px; padding: 10px 0; border-top: 1px solid #e3e9db; }
.earnings-icon { font-size: 20px; }
.earnings-info { flex: 1; }
.earnings-job { font-size: 13px; font-weight: 600; }
.earnings-date { font-size: 11px; color: #68786d; }
.earnings-amount { font-size: 14px; font-weight: 700; color: #87601d; }
.history-card { background: #fffdfa; border-radius: 18px; padding: 16px; margin-bottom: 12px; border: 1px solid #e3e9db; display: flex; align-items: center; gap: 14px; }
.history-icon { width: 50px; height: 50px; border-radius: 14px; display: flex; align-items: center; justify-content: center; font-size: 26px; flex-shrink: 0; }
.history-info { flex: 1; }
.history-name { font-size: 14px; font-weight: 700; margin-bottom: 2px; }
.history-desc { font-size: 11px; color: #6b7b71; }
.empty-tip { text-align: center; font-size: 13px; color: #68786d; padding: 30px 0; }
.modal-overlay { position: fixed; inset: 0; background: rgba(40,62,52,0.4); backdrop-filter: blur(4px); display: flex; align-items: flex-end; justify-content: center; z-index: 200; opacity: 0; pointer-events: none; transition: opacity 0.3s; }
.modal-overlay.show { opacity: 1; pointer-events: all; }
.modal { background: #fffdfa; border-radius: 24px 24px 0 0; width: 100%; max-height: 85vh; overflow-y: auto; padding: 28px 24px 40px; transform: translateY(40px); transition: transform 0.3s; }
.modal-overlay.show .modal { transform: translateY(0); }
.modal-handle { width: 40px; height: 4px; background: #e3e9db; border-radius: 2px; margin: 0 auto 20px; }
.modal-emoji { font-size: 64px; text-align: center; margin-bottom: 12px; display: block; }
.modal-title { font-size: 20px; font-weight: 700; text-align: center; margin-bottom: 6px; }
.modal-sub { font-size: 13px; color: #6b7b71; text-align: center; margin-bottom: 20px; }
.modal-stats { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-bottom: 20px; }
.modal-stat { background: #f5f7f1; border-radius: 14px; padding: 14px; text-align: center; }
.modal-stat-icon { font-size: 22px; display: block; margin-bottom: 4px; }
.modal-stat-val { font-size: 18px; font-weight: 700; }
.modal-stat-label { font-size: 11px; color: #6b7b71; }
.modal-desc { font-size: 13px; color: #6b7b71; line-height: 1.6; margin-bottom: 20px; }
.modal-start-btn { width: 100%; padding: 14px; border-radius: 16px; background: #367d62; color: #fffdfa; font-size: 15px; font-weight: 700; border: none; }
.modal-start-btn:disabled { opacity: 0.5; }
.modal-cancel { text-align: center; font-size: 12px; color: #68786d; margin-top: 10px; }

/* 治愈小岛：统一功能图标尺寸、宠物插画和触控反馈。 */
.ev-icon { width: 22px; height: 22px; flex-shrink: 0; display: inline-block; vertical-align: middle; }
.ev-pet-art { width: 100%; height: 100%; display: block; }
.ev-brand-art { width: 146rpx; height: 146rpx; display: block; }
.working-pet-emoji { width:110px;height:86px;margin:0 auto 10px; } .status-avatar { overflow:hidden; } .modal-stat-icon .ev-icon { width:22px;height:22px; }
</style>
