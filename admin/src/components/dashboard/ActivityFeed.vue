<template>
  <div class="glass-panel p-5">
    <div class="flex items-center justify-between mb-4">
      <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide">Recent Activity</h4>
      <span class="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" title="Live, refreshes every 30s"></span>
    </div>

    <div v-if="loading && items.length === 0" class="text-center text-white/40 py-8 text-sm">
      <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading…
    </div>
    <p v-else-if="items.length === 0" class="text-white/40 text-sm text-center py-8">No activity yet.</p>
    <ul v-else class="space-y-4 max-h-[420px] overflow-y-auto no-scrollbar">
      <li v-for="(item, idx) in items" :key="idx" class="flex items-start gap-3">
        <div class="w-8 h-8 rounded-full flex items-center justify-center shrink-0" :class="iconWrapClass(item.type)">
          <i :class="icon(item.type)" class="text-xs"></i>
        </div>
        <div class="min-w-0">
          <p class="text-sm text-white/80 leading-snug">{{ item.message }}</p>
          <p class="text-xs text-white/30 mt-0.5">{{ relativeTime(item.timestamp) }}</p>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from "vue"
import { fetchRecentActivity } from "../../api/reports.js"

const items = ref([])
const loading = ref(false)
let timer = null

async function load() {
  loading.value = true
  try {
    items.value = await fetchRecentActivity(20)
  } finally {
    loading.value = false
  }
}

function icon(type) {
  switch (type) {
    case "ORDER_CREATED":
      return "fas fa-bag-shopping text-gold-300"
    case "STOCK_UPDATED":
      return "fas fa-boxes-stacked text-teal-200"
    case "ORDER_STATUS_CHANGED":
      return "fas fa-truck-fast text-emerald-300"
    default:
      return "fas fa-circle-info text-white/50"
  }
}

function iconWrapClass(type) {
  switch (type) {
    case "ORDER_CREATED":
      return "bg-gold-300/10 border border-gold-300/20"
    case "STOCK_UPDATED":
      return "bg-teal-400/10 border border-teal-400/20"
    case "ORDER_STATUS_CHANGED":
      return "bg-emerald-400/10 border border-emerald-400/20"
    default:
      return "bg-white/5 border border-white/10"
  }
}

function relativeTime(iso) {
  const diffMs = Date.now() - new Date(iso).getTime()
  const mins = Math.floor(diffMs / 60000)
  if (mins < 1) return "just now"
  if (mins < 60) return `${mins}m ago`
  const hours = Math.floor(mins / 60)
  if (hours < 24) return `${hours}h ago`
  const days = Math.floor(hours / 24)
  return `${days}d ago`
}

onMounted(() => {
  load()
  timer = setInterval(load, 30000)
})
onUnmounted(() => clearInterval(timer))
</script>
