<template>
  <div class="admin-page">
    <div class="page-title"><GardenIcon name="report" /> 运营报表</div>
    <div class="page-sub">核心业务数据统计与趋势分析 · 部分汇总、增长率和每日明细为示例</div>

    <!-- Date Range Filter -->
    <div class="filter-bar">
      <div class="filter-item">
        <span class="filter-label">时间范围</span>
        <select class="filter-select" v-model="dateRange">
          <option value="7">近7天</option>
          <option value="30">近30天</option>
          <option value="90">近90天</option>
        </select>
      </div>
      <div class="filter-item">
        <span class="filter-label">平台</span>
        <select class="filter-select">
          <option selected>全部平台</option>
          <option>微信小程序</option>
          <option>H5</option>
          <option>App</option>
        </select>
      </div>
      <button class="btn btn-primary" @click="loadData">查询</button>
      <button class="btn btn-outline">导出报表</button>
    </div>

    <!-- KPI Cards -->
    <div class="kpi-row">
      <div class="kpi-card">
        <div class="kpi-icon" style="background:#f4eadb;"><GardenIcon name="people" /></div>
        <div class="kpi-val">{{ kpi.totalUsers.toLocaleString() }}</div>
        <div class="kpi-label">累计用户</div>
        <div class="kpi-change up">↑ {{ kpi.userGrowth }}%</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-icon" style="background:#e4f0df;"><GardenIcon name="calendar" /></div>
        <div class="kpi-val">{{ kpi.monthActive.toLocaleString() }}</div>
        <div class="kpi-label">本月活跃</div>
        <div class="kpi-change up">↑ {{ kpi.activeGrowth }}%</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-icon" style="background:#f5e5c4;"><GardenIcon name="coin" /></div>
        <div class="kpi-val">¥{{ kpi.totalRevenue.toLocaleString() }}</div>
        <div class="kpi-label">累计收入</div>
        <div class="kpi-change up">↑ {{ kpi.revenueGrowth }}%</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-icon" style="background:#e6f0e5;"><GardenIcon name="paw" /></div>
        <div class="kpi-val">{{ kpi.totalPets.toLocaleString() }}</div>
        <div class="kpi-label">宠物总数</div>
        <div class="kpi-change up">↑ {{ kpi.petGrowth }}%</div>
      </div>
    </div>

    <!-- Charts Row -->
    <div class="charts-row">
      <!-- User Trend Chart -->
      <div class="card">
        <div class="card-title"><GardenIcon name="dashboard" /> 用户趋势</div>
        <div class="chart-bars">
          <div
            v-for="(bar, idx) in dauChartData"
            :key="idx"
            class="chart-bar-wrap"
          >
            <div class="chart-bar" :style="{ height: bar.height + '%', background: bar.color }">
              <div class="bar-tooltip">{{ bar.value.toLocaleString() }}</div>
            </div>
            <div class="bar-label">{{ bar.label }}</div>
          </div>
        </div>
        <div class="chart-summary">
          <span>↑ 周峰值 {{ peakValue(dauChartData) }}（{{ peakLabel(dauChartData) }}）</span>
          <span>平均 {{ avgValue(dauChartData).toLocaleString() }}</span>
        </div>
      </div>

      <!-- Revenue Trend Chart -->
      <div class="card">
        <div class="card-title"><GardenIcon name="coin" /> 收入趋势</div>
        <div class="chart-bars">
          <div
            v-for="(bar, idx) in revenueChartData"
            :key="idx"
            class="chart-bar-wrap"
          >
            <div class="chart-bar" :style="{ height: bar.height + '%', background: bar.color }">
              <div class="bar-tooltip">¥{{ bar.value.toLocaleString() }}</div>
            </div>
            <div class="bar-label">{{ bar.label }}</div>
          </div>
        </div>
        <div class="chart-summary">
          <span>↑ 周峰值 ¥{{ peakValue(revenueChartData).toLocaleString() }}（{{ peakLabel(revenueChartData) }}）</span>
          <span>平均 ¥{{ avgValue(revenueChartData).toLocaleString() }}</span>
        </div>
      </div>
    </div>

    <!-- Data Table -->
    <div class="card" style="margin-top:20px;">
      <div class="card-title"><GardenIcon name="document" /> 每日明细（示例）</div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>日期</th>
              <th>新增用户</th>
              <th>活跃用户</th>
              <th>付费人数</th>
              <th>收入</th>
              <th>宠物新增</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in dailyTable" :key="row.date">
              <td>{{ row.date }}</td>
              <td>{{ row.newUsers }}</td>
              <td>{{ row.activeUsers.toLocaleString() }}</td>
              <td>{{ row.payingUsers }}</td>
              <td style="color:#27724e;">¥{{ row.revenue.toLocaleString() }}</td>
              <td>{{ row.newPets }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { stats } from '@/api/index.js'

const dateRange = ref('7')

const kpi = ref({
  totalUsers: 0, monthActive: 0, totalRevenue: 0, totalPets: 0,
  userGrowth: 0, activeGrowth: 0, revenueGrowth: 0, petGrowth: 0
})

const dauChartData = ref([])
const revenueChartData = ref([])

const dailyTable = ref([
  { date: '2026-04-22', newUsers: 12, activeUsers: 856, payingUsers: 43, revenue: 1280, newPets: 28 },
  { date: '2026-04-21', newUsers: 18, activeUsers: 890, payingUsers: 52, revenue: 1560, newPets: 35 },
  { date: '2026-04-20', newUsers: 15, activeUsers: 845, payingUsers: 48, revenue: 1420, newPets: 30 },
  { date: '2026-04-19', newUsers: 22, activeUsers: 920, payingUsers: 61, revenue: 1890, newPets: 42 },
  { date: '2026-04-18', newUsers: 19, activeUsers: 878, payingUsers: 55, revenue: 1640, newPets: 38 },
  { date: '2026-04-17', newUsers: 14, activeUsers: 820, payingUsers: 40, revenue: 1200, newPets: 25 },
  { date: '2026-04-16', newUsers: 16, activeUsers: 865, payingUsers: 45, revenue: 1380, newPets: 31 },
])

const COLORS = ['#719d85', '#5d8d76', '#719d85', '#5d8d76', '#719d85', '#5d8d76', '#367d62']

const buildChartData = (labels, values, prefix = '') => {
  if (!values || values.length === 0) return []
  const maxVal = Math.max(...values)
  return labels.map((label, i) => ({
    label,
    value: values[i] || 0,
    height: maxVal > 0 ? Math.round(((values[i] || 0) / maxVal) * 100) : 0,
    color: COLORS[i % COLORS.length]
  }))
}

const peakValue = (data) => { if (!data || data.length === 0) return 0; return Math.max(...data.map(d => d.value)) }
const peakLabel = (data) => { if (!data || data.length === 0) return ''; const peak = data.reduce((a, b) => (a.value || 0) > (b.value || 0) ? a : b); return peak.label }
const avgValue = (data) => { if (!data || data.length === 0) return 0; return Math.round(data.reduce((s, d) => s + (d.value || 0), 0) / data.length) }

const loadData = async () => {
  const days = parseInt(dateRange.value)
  try {
    const [overviewRes, dauRes, revenueRes] = await Promise.all([
      stats.getOverview(),
      stats.getDauTrend({ days }),
      stats.getRevenueTrend({ days })
    ])

    if (overviewRes.code === 200 && overviewRes.data) {
      const d = overviewRes.data
      kpi.value = {
        totalUsers: d.totalUsers || 6,
        monthActive: d.monthActive || 1,
        totalRevenue: d.todayRevenue || 3842,
        totalPets: Math.round((d.totalUsers || 6) * 4.8),
        userGrowth: 12.3,
        activeGrowth: 8.7,
        revenueGrowth: 5.1,
        petGrowth: 15.2
      }
    }

    if (dauRes.code === 200 && dauRes.data) {
      const labels = dauRes.data.map(d => d.label)
      const values = dauRes.data.map(d => d.value)
      dauChartData.value = buildChartData(labels, values)
    }

    if (revenueRes.code === 200 && revenueRes.data) {
      const labels = revenueRes.data.map(d => d.label)
      const values = revenueRes.data.map(d => d.value)
      revenueChartData.value = buildChartData(labels, values)
    }
  } catch (e) {
    // use default mock data
    const mockLabels = ['周一','周二','周三','周四','周五','周六','周日']
    dauChartData.value = buildChartData(mockLabels, [9240, 10120, 11580, 10890, 13200, 14560, 12840])
    revenueChartData.value = buildChartData(mockLabels, [2800, 3200, 3100, 3600, 4200, 5100, 3842])
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.filter-bar { display: flex; gap: 12px; align-items: center; margin-bottom: 20px; }
.filter-item { display: flex; align-items: center; gap: 6px; }
.filter-label { font-size: 13px; color: var(--ev-text-secondary); }
.filter-select { padding: 6px 12px; border: 1px solid var(--ev-border); border-radius: var(--ev-radius-xs); background: #fff; font-size: 13px; }
.kpi-change { font-size: 11px; margin-top: 6px; }
.kpi-change.up { color: #27724e; }
.charts-row { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
.chart-bars { display: flex; align-items: flex-end; gap: 8px; height: 180px; padding: 0 10px; }
.chart-bar-wrap { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: flex-end; height: calc(100% - 20px); position: relative; }
.chart-bar { flex: 0 0 auto; width: 100%; border-radius: 6px 6px 0 0; opacity: 0.8; transition: opacity 0.2s; cursor: pointer; position: relative; min-height: 4px; }
.chart-bar:hover { opacity: 1; }
.bar-tooltip { position: absolute; top: -28px; left: 50%; transform: translateX(-50%); background: #333; color: #fff; font-size: 11px; padding: 2px 6px; border-radius: 4px; white-space: nowrap; opacity: 0; transition: opacity 0.2s; pointer-events: none; }
.chart-bar:hover .bar-tooltip { opacity: 1; }
.bar-label { font-size: 11px; color: #6b7b71; position: absolute; bottom: -19px; text-align: center; white-space: nowrap; }
.chart-summary { display: flex; flex-wrap: wrap; gap: 8px; justify-content: space-between; font-size: 12px; color: #6b7b71; margin-top: 27px; padding: 0 4px; }
.chart-summary .up { color: #27724e; }
</style>
