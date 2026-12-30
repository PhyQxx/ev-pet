<template>
  <div class="stat-card">
    <div class="stat-icon" :style="{ background: color }"><GardenIcon :name="icon" /></div>
    <div class="stat-content">
      <div class="stat-val">{{ formattedValue }}</div>
      <div class="stat-label">{{ label }}</div>
      <div v-if="change !== null" :class="['stat-change', change >= 0 ? 'up' : 'down']">
        {{ change >= 0 ? '↑' : '↓' }} {{ Math.abs(change) }}%
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  icon: { type: String, required: true },
  color: { type: String, default: '#e4f0df' },
  value: { type: [Number, String], required: true },
  label: { type: String, required: true },
  change: { type: Number, default: null },
  format: { type: String, default: 'number' }
})

const formattedValue = computed(() => {
  if (typeof props.value === 'string') return props.value
  if (props.format === 'currency') return '¥' + props.value.toLocaleString()
  if (props.format === 'decimal') return props.value.toFixed(2)
  return props.value.toLocaleString()
})
</script>

<style scoped>
.stat-card { background: var(--ev-bg-card); border: 1px solid var(--ev-border); border-radius: 13px; padding: 15px 14px; display: flex; align-items: center; gap: 10px; box-shadow: var(--ev-shadow); min-width: 0; }
.stat-card:hover { border-color: #bdcfb7; }
.stat-icon { width: 39px; height: 39px; border-radius: 11px; display: grid; place-items: center; color: var(--ev-primary); font-size: 19px; flex-shrink: 0; margin: 0; }
.stat-content { flex: 1; min-width: 0; }
.stat-val { font-size: 22px; font-weight: 780; color: var(--ev-text-primary); line-height: 1.25; font-variant-numeric: tabular-nums; overflow-wrap: anywhere; }
.stat-label { font-size: 11px; color: var(--ev-text-secondary); margin-top: 4px; }
.stat-change { font-size: 11px; line-height: 1.4; font-weight: 600; margin-top: 4px; }
.stat-change.up { color: var(--ev-success); }
.stat-change.down { color: var(--ev-danger); }
</style>
