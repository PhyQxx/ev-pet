<template>
  <img class="pet-art" :src="fox" :alt="alt" :style="{ width }" />
</template>
<script setup>
import fox from '../assets/cozy/fox.svg'
defineProps({ alt: { type: String, default: 'EV Pet 小福形象' }, width: { type: String, default: '100%' } })
</script>
<style scoped>
.pet-art { display: block; max-width: 100%; height: auto; object-fit: contain; }
</style>
