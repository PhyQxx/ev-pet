<template>
  <span :class="['status-badge', `status-${type}`]">{{ label }}</span>
</template>

<script setup>
defineProps({
  type: {
    type: String,
    default: 'default',
    validator: (v) => ['success', 'danger', 'warning', 'info', 'purple', 'default'].includes(v)
  },
  label: { type: String, required: true }
})
</script>

<style scoped>
.status-badge {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  line-height: 20px;
  white-space: nowrap;
}

.status-success {
  background: rgba(39, 174, 96, 0.12);
  color: #27724e;
}

.status-danger {
  background: rgba(231, 76, 60, 0.12);
  color: #a6373f;
}

.status-warning {
  background: rgba(243, 156, 18, 0.12);
  color: #986022;
}

.status-info {
  background: rgba(52, 152, 219, 0.12);
  color: #356e8d;
}

.status-purple {
  background: rgba(142, 68, 173, 0.12);
  color: #75549b;
}

.status-default {
  background: rgba(149, 165, 166, 0.12);
  color: #586b61;
}
</style>
