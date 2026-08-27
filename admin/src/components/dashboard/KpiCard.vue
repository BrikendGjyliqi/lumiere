<template>
  <div class="glass-panel p-5">
    <p class="text-xs uppercase tracking-wide text-white/40">{{ label }}</p>
    <p class="text-2xl font-bold mt-2 tabular-nums" :class="valueClass">{{ formattedValue }}</p>
    <p v-if="trend !== null" class="text-xs mt-1.5 flex items-center gap-1" :class="trendClass">
      <i :class="trendIcon"></i>
      {{ trendLabel }}
      <span class="text-white/30">vs prev. period</span>
    </p>
  </div>
</template>

<script setup>
import { computed } from "vue"

const props = defineProps({
  label: { type: String, required: true },
  value: { type: [Number, String], required: true },
  previous: { type: [Number, String, null], default: undefined },
  format: { type: String, default: "number" }, // 'currency' | 'number'
  accent: { type: String, default: "white" }, // 'gold' | 'emerald' | 'amber' | 'red' | 'teal' | 'white'
})

const ACCENTS = {
  gold: "text-gold-300",
  emerald: "text-emerald-300",
  amber: "text-amber-300",
  red: "text-red-300",
  teal: "text-teal-200",
  white: "text-white",
}

const valueClass = computed(() => ACCENTS[props.accent] || ACCENTS.white)

const formattedValue = computed(() => {
  const n = Number(props.value)
  if (props.format === "currency") return `€${n.toFixed(2)}`
  return n.toLocaleString()
})

const trend = computed(() => {
  if (props.previous === undefined || props.previous === null) return null
  const prev = Number(props.previous)
  const curr = Number(props.value)
  if (prev === 0) return curr === 0 ? 0 : null
  return ((curr - prev) / prev) * 100
})

const trendLabel = computed(() => {
  if (trend.value === null) return "New"
  return `${Math.abs(trend.value).toFixed(1)}%`
})

const trendClass = computed(() => {
  if (trend.value === null || trend.value === 0) return "text-white/40"
  return trend.value > 0 ? "text-emerald-300" : "text-red-300"
})

const trendIcon = computed(() => {
  if (trend.value === null || trend.value === 0) return "fas fa-minus"
  return trend.value > 0 ? "fas fa-arrow-trend-up" : "fas fa-arrow-trend-down"
})
</script>
