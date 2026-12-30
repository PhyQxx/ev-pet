<template>
  <span class="ev-icon" aria-hidden="true" v-html="markup"></span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ name: { type: String, required: true } })
// 仅允许从编译期静态图标表选择，用户输入不能成为 SVG HTML。
const icons = import.meta.glob('../assets/cozy/icons/*.svg', { eager: true, query: '?raw', import: 'default' })
const markup = computed(() => icons[`../assets/cozy/icons/${props.name}.svg`] || icons['../assets/cozy/icons/paw.svg'])
</script>

<style scoped>
.ev-icon { display: inline-flex; width: 1.25em; height: 1.25em; flex: none; align-items: center; justify-content: center; vertical-align: middle; }
.ev-icon :deep(svg) { width: 100%; height: 100%; }
</style>
