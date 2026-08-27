<template>
  <span class="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium border" :class="classes">
    {{ label }}
  </span>
</template>

<script setup>
import { computed } from "vue"

const props = defineProps({
  type: { type: String, required: true },
})

const STYLES = {
  PURCHASE: "bg-emerald-400/10 text-emerald-300 border-emerald-400/30",
  CUSTOMER_RETURN: "bg-teal-400/10 text-teal-200 border-teal-400/30",
  SALE: "bg-white/5 text-white/70 border-white/15",
  SUPPLIER_RETURN: "bg-amber-400/10 text-amber-300 border-amber-400/30",
  DAMAGE: "bg-red-400/10 text-red-300 border-red-400/30",
  LOST: "bg-red-400/10 text-red-300 border-red-400/30",
  MANUAL_ADJUSTMENT: "bg-gold-300/10 text-gold-300 border-gold-300/30",
}

const classes = computed(() => STYLES[props.type] || "bg-white/5 text-white/70 border-white/15")

const label = computed(() =>
  props.type
    .toLowerCase()
    .split("_")
    .map((w) => w[0].toUpperCase() + w.slice(1))
    .join(" ")
)
</script>
