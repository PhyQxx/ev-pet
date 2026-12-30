<template>
  <div class="admin-page">
    <div class="page-title"><GardenIcon name="paw" /> 宠物管理</div>
    <div class="page-sub">查看、管理虚拟宠物 · 当前列表沿用示例数据</div>

    <!-- Filter Bar -->
    <div class="filter-bar">
      <input class="filter-input" placeholder="搜索宠物名 / 主人昵称 / 宠物ID..." />
      <select class="filter-select">
        <option selected>全部分类</option>
        <option>🐱 猫系</option>
        <option>🐶 犬系</option>
        <option>🐰 兔系</option>
        <option>🦊 狐系</option>
        <option>🐹 鼠系</option>
      </select>
      <select class="filter-select">
        <option selected>全部状态</option>
        <option>正常</option>
        <option>休眠</option>
        <option>变异</option>
      </select>
      <button class="btn btn-primary"><GardenIcon name="search" /> 搜索</button>
      <button class="btn btn-outline">导出</button>
    </div>

    <!-- Stats Cards -->
    <div class="stat-row">
      <div class="stat-card">
        <div class="stat-icon" style="background:#f4eadb;"><GardenIcon name="paw" /></div>
        <div class="stat-val">2,890</div>
        <div class="stat-label">宠物总数</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#e4f0df;"><GardenIcon name="paw" /></div>
        <div class="stat-val">1,204</div>
        <div class="stat-label">猫系宠物</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#f5e5c4;"><GardenIcon name="paw" /></div>
        <div class="stat-val">686</div>
        <div class="stat-label">狐系宠物</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#e6f0e5;"><GardenIcon name="star" /></div>
        <div class="stat-val">15</div>
        <div class="stat-label">变异宠物</div>
      </div>
    </div>

    <!-- Pet Table -->
    <div class="card">
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>宠物</th>
              <th>主人</th>
              <th>分类</th>
              <th>等级</th>
              <th>进化阶段</th>
              <th>状态</th>
              <th>最后活跃</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="pet in pets" :key="pet.id">
              <td>
                <div class="pet-cell">
                  <div class="pet-avatar" :style="{ background: pet.bg }">{{ pet.emoji }}</div>
                  <div>
                    <div class="pet-name">{{ pet.name }}</div>
                    <div class="pet-id">ID: {{ pet.id }}</div>
                  </div>
                </div>
              </td>
              <td>{{ pet.owner }}</td>
              <td>{{ pet.type }}</td>
              <td>LV.{{ pet.level }}</td>
              <td>{{ pet.evolution }}</td>
              <td><span :class="['badge', pet.statusClass]">{{ pet.status }}</span></td>
              <td>{{ pet.lastActive }}</td>
              <td>
                <span class="action-link">详情</span>
                <span class="action-link" style="color:#ac3d42;">休眠</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="pagination">
        <span>显示 1-5 条，共 5 条</span>
        <div class="page-btns">
          <button class="btn btn-sm" disabled>上一页</button>
          <button class="btn btn-sm" disabled>下一页</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const pets = ref([
  { id: 10001, name: '小福', emoji: '🦊', bg: '#f6e8d4', owner: '裴浩宇', type: '🦊 狐系', level: 12, evolution: '成长期', status: '正常', statusClass: 'badge-green', lastActive: '今天 18:00' },
  { id: 10002, name: '小布', emoji: '🐱', bg: '#367d62', owner: '阿雪', type: '🐱 猫系', level: 18, evolution: '完全体', status: '正常', statusClass: 'badge-green', lastActive: '今天 16:20' },
  { id: 10003, name: '旺财', emoji: '🐶', bg: '#f5e5c4', owner: '小林', type: '🐶 犬系', level: 7, evolution: '幼年期', status: '正常', statusClass: 'badge-green', lastActive: '昨天 22:30' },
  { id: 10004, name: '小绒', emoji: '🐹', bg: '#dce9e4', owner: '小华', type: '🐹 鼠系', level: 2, evolution: '幼年期', status: '休眠', statusClass: 'badge-yellow', lastActive: '3天前' },
  { id: 10005, name: '小火', emoji: '🦊', bg: '#f3dbd7', owner: '小玲', type: '🦊 狐系', level: 5, evolution: '成长期', status: '变异', statusClass: 'badge-purple', lastActive: '今天 10:00' },
])
</script>

<style scoped>
.filter-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 16px; }
.filter-input { flex: 1; padding: 8px 12px; border: 1px solid #dce5d6; border-radius: 8px; font-size: 13px; max-width: 280px; }
.filter-select { padding: 8px 12px; border: 1px solid #dce5d6; border-radius: 8px; background: #fff; font-size: 13px; }
.stat-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 16px; }
.stat-card { background: #fff; border-radius: 16px; padding: 18px; box-shadow: 0 2px 10px rgba(54,125,98,.05); border: 1px solid #e3e9db; }
.stat-icon { width: 36px; height: 36px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 16px; margin-bottom: 8px; }
.stat-val { font-size: 22px; font-weight: 700; }
.stat-label { font-size: 12px; color: #6b7b71; margin-top: 2px; }
.pet-cell { display: flex; align-items: center; gap: 8px; }
.pet-avatar { width: 32px; height: 32px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 16px; }
.pet-name { font-weight: 600; font-size: 13px; }
.pet-id { font-size: 11px; color: #6b7b71; }
.pagination { display: flex; justify-content: space-between; align-items: center; margin-top: 14px; font-size: 13px; color: #6b7b71; }
.page-btns { display: flex; gap: 6px; }
/* badge/action overrides specific to Pets page */
.badge { padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: 600; display: inline-block; }
.badge-green { background: #e4f0df; color: #27724e; }
.badge-yellow { background: #fbf1dc; color: #926020; }
.badge-purple { background: #e9e9f0; color: #76549c; }
.action-link { color: #367d62; cursor: pointer; font-size: 12px; margin-right: 6px; font-weight: 500; }
</style>
