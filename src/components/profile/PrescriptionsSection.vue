<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="font-display text-2xl font-bold text-white">Prescriptions</h2>
      <span class="text-white/50 text-sm">{{ prescriptions.length }} on file</span>
    </div>

    <div v-if="loading" class="text-center text-white/40 py-10 text-sm">
      <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading prescriptions…
    </div>

    <div v-else-if="prescriptions.length === 0" class="glass-panel p-16 rounded-[2rem] text-center max-w-lg mx-auto">
      <div class="w-14 h-14 rounded-full glass-panel flex items-center justify-center text-gold-300 text-xl mx-auto mb-4">
        <i class="fas fa-file-waveform" aria-hidden="true"></i>
      </div>
      <p class="text-white font-medium mb-2">No prescriptions on file yet.</p>
      <p class="text-white/50 text-sm">Your optician will add one after your next eye exam.</p>
    </div>

    <div v-else class="space-y-5">
      <div v-for="rx in prescriptions" :key="rx.id" class="glass-panel p-6 rounded-3xl">
        <div class="flex flex-wrap items-center justify-between gap-2 mb-5">
          <div>
            <p class="text-white font-semibold">{{ formatDate(rx.issuedAt) }}</p>
            <p v-if="rx.doctorName" class="text-white/50 text-sm">{{ rx.doctorName }}</p>
          </div>
          <span v-if="rx === prescriptions[0]" class="text-[10px] font-bold uppercase tracking-wide text-ink-950 bg-gradient-to-r from-gold-300 to-gold-400 px-2.5 py-1 rounded-full">
            Most Recent
          </span>
        </div>

        <div class="grid grid-cols-2 gap-4">
          <div>
            <p class="text-white/40 text-xs uppercase tracking-widest mb-2">OD (Right Eye)</p>
            <dl class="space-y-1.5 text-sm">
              <div class="flex justify-between"><dt class="text-white/50">SPH</dt><dd class="text-white tabular-nums">{{ fmt(rx.odSph) }}</dd></div>
              <div class="flex justify-between"><dt class="text-white/50">CYL</dt><dd class="text-white tabular-nums">{{ fmt(rx.odCyl) }}</dd></div>
              <div class="flex justify-between"><dt class="text-white/50">AXIS</dt><dd class="text-white tabular-nums">{{ fmt(rx.odAxis, "°") }}</dd></div>
              <div class="flex justify-between"><dt class="text-white/50">ADD</dt><dd class="text-white tabular-nums">{{ fmt(rx.odAdd) }}</dd></div>
              <div class="flex justify-between"><dt class="text-white/50">PD</dt><dd class="text-white tabular-nums">{{ fmt(rx.odPd) }}</dd></div>
            </dl>
          </div>
          <div>
            <p class="text-white/40 text-xs uppercase tracking-widest mb-2">OS (Left Eye)</p>
            <dl class="space-y-1.5 text-sm">
              <div class="flex justify-between"><dt class="text-white/50">SPH</dt><dd class="text-white tabular-nums">{{ fmt(rx.osSph) }}</dd></div>
              <div class="flex justify-between"><dt class="text-white/50">CYL</dt><dd class="text-white tabular-nums">{{ fmt(rx.osCyl) }}</dd></div>
              <div class="flex justify-between"><dt class="text-white/50">AXIS</dt><dd class="text-white tabular-nums">{{ fmt(rx.osAxis, "°") }}</dd></div>
              <div class="flex justify-between"><dt class="text-white/50">ADD</dt><dd class="text-white tabular-nums">{{ fmt(rx.osAdd) }}</dd></div>
              <div class="flex justify-between"><dt class="text-white/50">PD</dt><dd class="text-white tabular-nums">{{ fmt(rx.osPd) }}</dd></div>
            </dl>
          </div>
        </div>

        <div v-if="rx.binocularPd || rx.nearPd" class="flex flex-wrap gap-x-6 gap-y-1 mt-4 pt-4 border-t border-white/5 text-sm">
          <span v-if="rx.binocularPd" class="text-white/50">Binocular PD <span class="text-white">{{ rx.binocularPd }}</span></span>
          <span v-if="rx.nearPd" class="text-white/50">Near PD <span class="text-white">{{ rx.nearPd }}</span></span>
        </div>

        <p v-if="rx.notes" class="text-white/60 text-sm mt-4 pt-4 border-t border-white/5">{{ rx.notes }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { useToastStore } from "../../stores/toast.js"
import { fetchMyPrescriptions } from "../../services/prescriptionApi.js"

const toast = useToastStore()
const prescriptions = ref([])
const loading = ref(false)

function fmt(value, suffix = "") {
  if (value === null || value === undefined) return "—"
  return `${value}${suffix}`
}

function formatDate(dateStr) {
  return new Date(dateStr + "T00:00:00").toLocaleDateString("en-US", { month: "long", day: "numeric", year: "numeric" })
}

onMounted(async () => {
  loading.value = true
  try {
    prescriptions.value = await fetchMyPrescriptions()
  } catch (err) {
    toast.show({ type: "error", message: err.message || "Failed to load prescriptions." })
  } finally {
    loading.value = false
  }
})
</script>
