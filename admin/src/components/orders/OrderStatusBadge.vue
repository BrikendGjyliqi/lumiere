<template>
  <span class="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium border" :class="classes">
    {{ label }}
  </span>
</template>

<script setup>
import { computed } from "vue"

const props = defineProps({
  status: { type: String, required: true },
})

const STYLES = {
  PENDING: "bg-white/5 text-white/70 border-white/15",
  CONFIRMED: "bg-teal-400/10 text-teal-200 border-teal-400/30",
  PROCESSING: "bg-gold-300/10 text-gold-300 border-gold-300/30",
  READY: "bg-teal-400/10 text-teal-200 border-teal-400/30",
  COMPLETED: "bg-emerald-400/10 text-emerald-300 border-emerald-400/30",
  CANCELLED: "bg-red-400/10 text-red-300 border-red-400/30",
}

const classes = computed(() => STYLES[props.status] || "bg-white/5 text-white/70 border-white/15")
const label = computed(() => props.status.charAt(0) + props.status.slice(1).toLowerCase())
</script>
