<template>
  <div class="space-y-5">
    <!-- DATE NAV -->
    <div class="flex flex-wrap items-center justify-between gap-3">
      <div class="flex items-center gap-2">
        <button type="button" class="btn-ghost !px-4 !py-2 text-sm" @click="shiftDay(-1)">
          <i class="fas fa-chevron-left"></i>
        </button>
        <input v-model="dateStr" type="date" class="input-glass !py-2 text-sm w-44" @change="load" />
        <button type="button" class="btn-ghost !px-4 !py-2 text-sm" @click="shiftDay(1)">
          <i class="fas fa-chevron-right"></i>
        </button>
        <button type="button" class="chip !py-2" @click="goToday">Today</button>
      </div>
      <p class="text-white/50 text-sm">{{ dayLabel }}</p>
    </div>

    <!-- GRID -->
    <div class="glass-panel p-4 overflow-hidden">
      <div v-if="loading" class="text-center text-white/40 py-16">
        <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading appointments…
      </div>
      <div v-else class="divide-y divide-white/5">
        <div v-for="slot in timeSlots" :key="slot.iso" class="flex items-stretch min-h-[56px]">
          <div class="w-20 shrink-0 py-3 text-xs text-white/40 tabular-nums">{{ slot.label }}</div>
          <div class="flex-1 py-2 flex flex-wrap gap-2 items-start">
            <button
              v-for="appt in slot.appointments"
              :key="appt.id"
              type="button"
              class="glass-panel px-3 py-2 rounded-xl text-left transition hover:border-gold-300/40"
              :class="statusBorderClass(appt.status)"
              @click="openDetail(appt)"
            >
              <p class="text-sm text-white font-medium" :class="{ 'line-through opacity-60': appt.status === 'CANCELLED' }">
                {{ appt.customerName || "Unknown" }}
              </p>
              <div class="flex items-center gap-1.5 mt-0.5">
                <span class="text-xs text-white/50">{{ typeLabel(appt.type) }}</span>
                <span class="text-[10px] px-1.5 py-0.5 rounded-full border" :class="statusBadgeClass(appt.status)">
                  {{ statusLabel(appt.status) }}
                </span>
              </div>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- DETAIL MODAL -->
    <div v-if="selected" class="fixed inset-0 z-40 flex items-center justify-center bg-ink-950/70 backdrop-blur-sm px-6" @mousedown.self="selected = null">
      <div class="glass-panel p-6 max-w-md w-full">
        <div class="flex items-start justify-between mb-5">
          <div>
            <h3 class="text-lg font-semibold text-white">{{ selected.customerName }}</h3>
            <p class="text-sm text-white/50">{{ selected.customerEmail }}</p>
          </div>
          <button type="button" class="w-8 h-8 rounded-lg flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition" @click="selected = null">
            <i class="fas fa-xmark"></i>
          </button>
        </div>

        <div class="space-y-2 text-sm mb-5">
          <div class="flex justify-between"><span class="text-white/50">Type</span><span class="text-white">{{ typeLabel(selected.type) }}</span></div>
          <div class="flex justify-between"><span class="text-white/50">When</span><span class="text-white">{{ formatDateTime(selected.scheduledAt) }}</span></div>
          <div class="flex justify-between"><span class="text-white/50">Duration</span><span class="text-white">{{ selected.durationMinutes }} min</span></div>
          <div class="flex justify-between items-center"><span class="text-white/50">Status</span><span class="text-[10px] px-2 py-0.5 rounded-full border" :class="statusBadgeClass(selected.status)">{{ statusLabel(selected.status) }}</span></div>
        </div>
        <p v-if="selected.notes" class="text-sm text-white/60 bg-white/[0.03] rounded-xl px-4 py-3 mb-5">{{ selected.notes }}</p>

        <div class="space-y-2">
          <label class="label-sm">Change status</label>
          <div class="flex flex-wrap gap-2">
            <button
              v-for="s in APPOINTMENT_STATUSES"
              :key="s"
              type="button"
              class="chip !py-1.5 !px-3 text-xs"
              :class="{ 'chip-active': selected.status === s }"
              :disabled="updating"
              @click="setStatus(s)"
            >
              {{ statusLabel(s) }}
            </button>
          </div>
        </div>

        <button
          v-if="selected.status !== 'CANCELLED'"
          type="button"
          class="btn-danger w-full mt-5"
          :disabled="updating"
          @click="doCancel"
        >
          Cancel Appointment
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue"
import { fetchAppointments, updateAppointmentStatus, cancelAppointment, APPOINTMENT_TYPES, APPOINTMENT_STATUSES } from "../../api/appointments.js"
import { useToastStore } from "../../stores/toast.js"

const toast = useToastStore()

function toDateInput(d) {
  // Build from local date components, not toISOString(): converting to UTC can roll the
  // date back a day for any viewer in a positive UTC-offset zone (e.g. just after local
  // midnight), which would silently point "today" at the wrong day.
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, "0")
  const day = String(d.getDate()).padStart(2, "0")
  return `${y}-${m}-${day}`
}

const dateStr = ref(toDateInput(new Date()))
const appointments = ref([])
const loading = ref(false)
const selected = ref(null)
const updating = ref(false)

const dayLabel = computed(() =>
  new Date(dateStr.value + "T00:00:00").toLocaleDateString(undefined, { weekday: "long", month: "long", day: "numeric", year: "numeric" })
)

const START_HOUR = 9
const END_HOUR = 19
const SLOT_MINUTES = 30

const timeSlots = computed(() => {
  const slots = []
  const base = new Date(dateStr.value + "T00:00:00")
  for (let mins = START_HOUR * 60; mins < END_HOUR * 60; mins += SLOT_MINUTES) {
    const slotStart = new Date(base.getTime() + mins * 60000)
    const slotEnd = new Date(slotStart.getTime() + SLOT_MINUTES * 60000)
    const label = slotStart.toLocaleTimeString(undefined, { hour: "numeric", minute: "2-digit" })
    const inSlot = appointments.value.filter((a) => {
      const t = new Date(a.scheduledAt)
      return t >= slotStart && t < slotEnd
    })
    slots.push({ iso: slotStart.toISOString(), label, appointments: inSlot })
  }
  return slots
})

async function load() {
  loading.value = true
  try {
    const from = new Date(dateStr.value + "T00:00:00").toISOString()
    const to = new Date(new Date(dateStr.value + "T00:00:00").getTime() + 24 * 3600 * 1000).toISOString()
    const data = await fetchAppointments({ from, to, size: 200 })
    appointments.value = data.items
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to load appointments.")
  } finally {
    loading.value = false
  }
}

function shiftDay(delta) {
  const d = new Date(dateStr.value + "T00:00:00")
  d.setDate(d.getDate() + delta)
  dateStr.value = toDateInput(d)
  load()
}

function goToday() {
  dateStr.value = toDateInput(new Date())
  load()
}

function openDetail(appt) {
  selected.value = appt
}

async function setStatus(status) {
  if (!selected.value || selected.value.status === status) return
  updating.value = true
  try {
    const updated = await updateAppointmentStatus(selected.value.id, status)
    selected.value = updated
    const idx = appointments.value.findIndex((a) => a.id === updated.id)
    if (idx !== -1) appointments.value[idx] = updated
    toast.success(`Status updated to ${statusLabel(status)}.`)
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to update status.")
  } finally {
    updating.value = false
  }
}

async function doCancel() {
  if (!selected.value) return
  updating.value = true
  try {
    const updated = await cancelAppointment(selected.value.id)
    selected.value = updated
    const idx = appointments.value.findIndex((a) => a.id === updated.id)
    if (idx !== -1) appointments.value[idx] = updated
    toast.success("Appointment cancelled.")
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to cancel appointment.")
  } finally {
    updating.value = false
  }
}

function typeLabel(type) {
  return APPOINTMENT_TYPES.find((t) => t.value === type)?.label || type
}
function statusLabel(status) {
  return status.charAt(0) + status.slice(1).toLowerCase().replace("_", " ")
}
function statusBorderClass(status) {
  switch (status) {
    case "CONFIRMED": return "!border-teal-400/40"
    case "COMPLETED": return "!border-emerald-400/40"
    case "CANCELLED": return "!border-red-400/30 opacity-60"
    case "NO_SHOW": return "!border-red-400/40"
    default: return "!border-white/15"
  }
}
function statusBadgeClass(status) {
  switch (status) {
    case "CONFIRMED": return "text-teal-200 border-teal-400/30"
    case "COMPLETED": return "text-emerald-300 border-emerald-400/30"
    case "CANCELLED": return "text-red-300 border-red-400/30"
    case "NO_SHOW": return "text-red-300 border-red-400/30"
    default: return "text-white/60 border-white/20"
  }
}
function formatDateTime(iso) {
  return new Date(iso).toLocaleString(undefined, { month: "short", day: "numeric", year: "numeric", hour: "numeric", minute: "2-digit" })
}

onMounted(load)
</script>
