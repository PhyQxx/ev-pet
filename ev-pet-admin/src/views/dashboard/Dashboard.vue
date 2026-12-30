<template>
  <div class="dashboard">
    <PageHeader icon="📊" title="数据看板" :subtitle="'运营数据概览 · 部分增长率、趋势和动态为示例 · ' + new Date().toLocaleDateString('zh-CN') + ' 更新'" />

    <!-- Stat Cards Row -->
    <div class="stat-row">
      <StatCard icon="👥" color="#f4eadb" :value="statsData.dau || '—'" label="今日活跃用户 (DAU)" :change="8.3" />
      <StatCard icon="📅" color="#e4f0df" :value="statsData.mau || '—'" label="本月活跃用户 (MAU)" :change="12.6" />
      <StatCard icon="💰" color="#f5e5c4" :value="statsData.revenue || '—'" label="今日收入" :change="5.1" format="currency" />
      <StatCard icon="💳" color="#f8edda" :value="statsData.payingUsers || '—'" label="今日付费人数" :change="3.2" />
      <StatCard icon="📊" color="#e6f0e5" :value="statsData.arpu || '—'" label="ARPU" :change="2.1" format="decimal" />
    </div>

    <!-- Dashboard Grid: Chart + Activity -->
    <div class="dashboard-grid">
      <!-- Left Column -->
      <div class="dashboard-left">
        <!-- DAU Chart Card -->
        <div class="card">
          <div class="card-title">
            <GardenIcon name="report" /> 近7日 DAU 趋势（示例）
            <span class="more">查看全部 →</span>
          </div>
          <div class="chart-placeholder">
            <div class="chart-bars">
              <div class="chart-bar" style="height:63%;background:#719d85;" data-label="周一"><div class="bar-tooltip">9,240</div></div>
              <div class="chart-bar" style="height:70%;background:#719d85;" data-label="周二"><div class="bar-tooltip">10,120</div></div>
              <div class="chart-bar" style="height:80%;background:#578a70;" data-label="周三"><div class="bar-tooltip">11,580</div></div>
              <div class="chart-bar" style="height:75%;background:#578a70;" data-label="周四"><div class="bar-tooltip">10,890</div></div>
              <div class="chart-bar" style="height:91%;background:#84aa94;" data-label="周五"><div class="bar-tooltip">13,200</div></div>
              <div class="chart-bar" style="height:100%;background:#84aa94;" data-label="周六"><div class="bar-tooltip">14,560</div></div>
              <div class="chart-bar" style="height:88%;background:#367d62;" data-label="周日"><div class="bar-tooltip">12,840</div></div>
            </div>
          </div>
          <div class="chart-summary">
            <span>↑ 周峰值 14,560（周六）</span>
            <span>平均 11,762</span>
            <span class="up">留存率 62.3%</span>
          </div>
        </div>

        <!-- Recent Users Table Card -->
        <div class="card">
          <div class="card-title">
            <GardenIcon name="people" /> 最新注册用户
            <span class="more">查看全部 →</span>
          </div>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>用户</th>
                  <th>宠物</th>
                  <th>注册时间</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="user in recentUsers" :key="user.id">
                  <td><div class="td-user"><div class="td-avatar" :style="{ background: user.bg }">{{ user.avatar }}</div><div><div class="td-name">{{ user.nickname }}</div><div class="td-id">ID: {{ user.id }}</div></div></div></td>
                  <td>{{ user.pet }} {{ user.petEmoji }} LV.{{ user.level }}</td>
                  <td>{{ user.time }}</td>
                  <td><StatusBadge :type="user.status === '禁用' ? 'danger' : user.status === '待验证' ? 'warning' : 'success'" :label="user.status" /></td>
                  <td><span class="action-link">详情</span><span class="action-link" style="color:#ac3d42;">禁用</span></td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- Right Column -->
      <div class="dashboard-right">
        <!-- User List Card -->
        <div class="card">
          <div class="card-title">
            <GardenIcon name="award" /> 活跃用户
            <span class="more">查看全部 →</span>
          </div>
          <div class="user-list">
            <div v-for="(user, index) in activeUsers" :key="index" class="user-item">
              <div class="user-item-avatar" :style="{ background: user.bg }">{{ user.avatar }}</div>
              <div class="user-item-info">
                <div class="user-item-name">{{ user.name }}</div>
                <div class="user-item-meta">{{ user.meta }}</div>
              </div>
              <div class="user-item-badge" :class="user.badgeClass">{{ user.badge }}</div>
            </div>
          </div>
        </div>

        <!-- Activity Feed Card -->
        <div class="card">
          <div class="card-title"><GardenIcon name="bell" /> 动态示例</div>
          <div class="activity-feed">
            <div v-for="(item, index) in activities" :key="index" class="activity-item">
              <div class="activity-dot" :style="{ background: item.dot }"></div>
              <div class="activity-icon"><GardenIcon :name="item.icon" /></div>
              <div class="activity-text" v-html="item.text"></div>
              <div class="activity-time">{{ item.time }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { stats, userAdmin } from '@/api/index.js'
import { PageHeader, StatCard, StatusBadge } from '@/components/shared'

// Dashboard stats data
const statsData = ref({
  dau: 0,
  mau: 0,
  revenue: 0,
  payingUsers: 0,
  arpu: 0,
  todayChange: 0
})

// Recent users table data
const recentUsers = ref([])

// Active users list
const activeUsers = ref([])

// Activity feed data
const activities = ref([])

// Chart data - DAU for last 7 days
const chartData = ref([])

const loadOverview = async () => {
  try {
    const res = await stats.getOverview()
    if (res.code === 200 && res.data) {
      const d = res.data
      statsData.value = {
        dau: d.todayActive || 0,
        mau: d.monthActive || 0,
        revenue: d.todayRevenue || 0,
        payingUsers: d.todayPayingUsers || 0,
        arpu: d.arpu || 0,
        todayChange: 8.3
      }
    }
  } catch (e) {
    console.error('加载统计概览失败', e)
  }
}

const loadDauTrend = async () => {
  try {
    const res = await stats.getDauTrend({ days: 7 })
    if (res.code === 200 && res.data) {
      const maxVal = Math.max(...res.data.map(d => d.value))
      chartData.value = res.data.map(d => ({
        label: d.label,
        value: d.value,
        height: Math.round((d.value / maxVal) * 100),
        color: '#85b89c'
      }))
    }
  } catch (e) {
    console.error('加载DAU趋势失败', e)
  }
}

const loadRecentUsers = async () => {
  try {
    const res = await userAdmin.list({ page: 1, pageSize: 5 })
    if (res.code === 200 && res.data?.list) {
      recentUsers.value = res.data.list.map(u => ({
        id: u.id,
        nickname: u.nickname || '未知',
        avatar: '🐱',
        bg: '#f6e8d4',
        pet: '小布',
        petEmoji: '🐱',
        level: u.level || 1,
        time: u.createTime ? new Date(u.createTime).toLocaleString('zh-CN', { hour: '2-digit', minute: '2-digit', month: '2-digit', day: '2-digit' }).replace(/\//g, '-') : '',
        status: u.status === 0 ? '禁用' : '正常'
      }))
    }
  } catch (e) {
    console.error('加载用户列表失败', e)
  }
}

const loadActiveUsers = async () => {
  try {
    const res = await userAdmin.list({ page: 1, pageSize: 5 })
    if (res.code === 200 && res.data?.list) {
      activeUsers.value = res.data.list.slice(0, 5).map(u => ({
        name: u.nickname || '未知',
        avatar: '🐱',
        bg: '#f6e8d4',
        meta: `LV.${u.level || 1}`,
        badge: '正常',
        badgeClass: 'badge-green'
      }))
    }
  } catch (e) {
    console.error('加载活跃用户失败', e)
  }
}

onMounted(() => {
  loadOverview()
  loadDauTrend()
  loadRecentUsers()
  loadActiveUsers()
  // 活动动态使用模拟数据
  activities.value = [
    { dot: '#d4e9d3', icon: '👤', text: '用户 <b>阿雪</b> 完成了宠物进化，获得「小火狐」', time: '1分钟前' },
    { dot: '#f5e5c4', icon: '🛒', text: '用户 <b>小玲</b> 购买了「月卡·急速成长」', time: '3分钟前' },
    { dot: '#f6e8d4', icon: '🐾', text: '新用户 <b>小华</b> 刚刚领取了第一只宠物「小布」', time: '5分钟前' },
    { dot: '#dce9e4', icon: '🏆', text: '用户 <b>小明</b> 达成了「连续登录7天」成就', time: '8分钟前' },
    { dot: '#f3dbd7', icon: '🚨', text: '内容审核：发现 1 条违规宠物昵称，已标记', time: '12分钟前' }
  ]
})
</script>

<style scoped>
/* Dashboard-specific overrides (not in global.css) */

/* Stat card hover */
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(54, 125, 98, .08);
}

/* Bar tooltip */
.chart-bar .bar-tooltip {
  position: absolute;
  top: -28px;
  left: 50%;
  transform: translateX(-50%);
  background: #283e34;
  color: #fff;
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 6px;
  white-space: nowrap;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.2s;
}

.chart-bar:hover .bar-tooltip {
  opacity: 1;
}


/* Dashboard table overrides — transparent background, lighter borders */
table thead th {
  background: transparent;
  border-bottom: 2px solid #e3e9db;
}

table tbody tr {
  border-bottom: 1px solid rgba(227,233,219,.7);
}

table tbody tr:hover {
  background: #f4f7ef;
}

table tbody td {
  background: transparent;
  border-bottom: none;
  padding: 11px 12px;
}

/* Dashboard-specific user list */
.user-list {
  gap: 10px;
}

.user-item {
  padding: 10px;
  border-radius: 10px;
  cursor: pointer;
}

.user-item:hover {
  background: #f4f7ef;
}

.user-item-badge {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 20px;
}

/* Activity feed — transparent items on dashboard */
.activity-feed {
  gap: 0;
}

.activity-item {
  padding: 10px 0;
  border-bottom: 1px solid rgba(227,233,219,.7);
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-feed .activity-dot {
  margin-top: 5px;
}

.activity-feed .activity-icon {
  font-size: 14px;
}

.activity-feed .activity-text {
  color: #6b7b71;
}

.activity-feed .activity-time {
  font-size: 11px;
  color: #6b7b71;
}
</style>
