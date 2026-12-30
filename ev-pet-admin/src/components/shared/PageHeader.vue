<template>
  <div class="page-header">
    <div class="page-title"><GardenIcon v-if="icon" :name="icon" /> {{ title }}</div>
    <div v-if="subtitle" class="page-sub">{{ subtitle }}</div>
  </div>
</template>

<script setup>
defineProps({
  icon: { type: String, default: '' },
  title: { type: String, required: true },
  subtitle: { type: String, default: '' }
})
</script>

<style scoped>
.page-header { margin-bottom: 20px; }
.page-title { display: flex; align-items: center; gap: 9px; font-size: 25px; font-weight: 750; color: var(--ev-text-primary); letter-spacing: -.5px; }
.page-title .garden-icon { color: var(--ev-primary); }
.page-sub { font-size: 13px; color: var(--ev-text-secondary); margin-top: 5px; }
</style>
