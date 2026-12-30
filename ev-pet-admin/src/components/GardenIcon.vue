<template>
  <!-- SVG sources are bundled static assets, never user-supplied markup. -->
  <span v-if="markup" class="garden-icon" aria-hidden="true" v-html="markup" />
  <span v-else class="garden-icon garden-icon-fallback" aria-hidden="true">{{ name }}</span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ name: { type: String, default: '' } })
const modules = import.meta.glob('../assets/icons/*.svg', { eager: true, query: '?raw', import: 'default' })
const aliases = {
  "📊": "dashboard",
  "📈": "report",
  "👥": "people",
  "📝": "document",
  "🐾": "paw",
  "🛒": "shop",
  "📢": "announce",
  "🎉": "spark",
  "⚙️": "gear",
  "🔧": "gear",
  "👤": "user",
  "👨‍💻": "user",
  "🏆": "award",
  "⭐": "star",
  "🌟": "star",
  "📅": "calendar",
  "💰": "coin",
  "💳": "card",
  "👑": "award",
  "🔔": "bell",
  "📋": "document",
  "🔐": "shield",
  "🤖": "spark",
  "🔍": "search",
  "📤": "export",
  "💾": "save",
  "✅": "check",
  "❌": "close",
  "🚨": "warn",
  "⏳": "clock",
  "🔒": "lock",
  "📦": "box",
  "👗": "shirt",
  "💎": "star",
  "💼": "work",
  "⬆️": "grow",
  "👋": "user",
  "🎁": "box",
  "🦊": "paw",
  "🐱": "paw"
}
const markup = computed(() => modules[`../assets/icons/${aliases[props.name] || props.name}.svg`] || '')
</script>

<style>
.garden-icon { display: inline-flex; align-items: center; justify-content: center; width: 1.2em; height: 1.2em; flex: 0 0 auto; line-height: 1; vertical-align: -.18em; color: inherit; }
.garden-icon svg { display: block; width: 100%; height: 100%; }
.garden-icon-fallback { font-size: inherit; }
</style>
