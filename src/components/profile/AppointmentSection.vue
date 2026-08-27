<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="font-display text-2xl font-bold text-white">Eye Examinations</h2>
      <button type="button" class="btn-primary py-2.5 px-5 text-sm" @click="openModal">
        <i class="fas fa-plus mr-1.5" aria-hidden="true"></i> New Appointment
      </button>
    </div>

    <div class="grid lg:grid-cols-[minmax(0,360px)_1fr] gap-6">
      <!-- CALENDAR -->
      <div class="glass-panel p-6 rounded-3xl h-fit">
        <div class="flex items-center justify-between mb-4">
          <button
            type="button"
            class="w-11 h-11 sm:w-9 sm:h-9 rounded-full glass-panel flex items-center justify-center text-white/70 hover:text-white transition-all"
            aria-label="Previous month"
            @click="prevMonth"
          >
            <i class="fas fa-chevron-left text-xs" aria-hidden="true"></i>
          </button>
          <p class="text-white font-medium">{{ monthLabel }}</p>
          <button
            type="button"
            class="w-11 h-11 sm:w-9 sm:h-9 rounded-full glass-panel flex items-center justify-center text-white/70 hover:text-white transition-all"
            aria-label="Next month"
            @click="nextMonth"
          >
            <i class="fas fa-chevron-right text-xs" aria-hidden="true"></i>
          </button>
        </div>

        <div class="grid grid-cols-7 gap-1 text-center text-white/40 text-xs mb-2">
          <span v-for="d in weekdayLabels" :key="d">{{ d }}</span>
        </div>

        <div class="grid grid-cols-7 gap-1">
          <div v-for="(day, idx) in calendarDays" :key="idx" class="aspect-square">
            <button
              v-if="day"
              type="button"
              class="relative w-full h-full rounded-xl flex flex-col items-center justify-center text-sm transition"
              :class="[
                isSelected(day)
                  ? 'bg-gradient-to-r from-gold-300/20 to-gold-400/10 text-white border border-gold-300/50'
                  : 'text-white/70 hover:bg-white/[0.04]',
                isToday(day) && !isSelected(day) ? 'ring-1 ring-white/20' : '',
              ]"
              :aria-pressed="isSelected(day)"
              :aria-label="dayAriaLabel(day)"
              @click="selectDay(day)"
            >
              {{ day.getDate() }}
              <span v-if="hasAppointment(day)" class="absolute bottom-1.5 w-1 h-1 rounded-full bg-gold-300" aria-hidden="true"></span>
            </button>
          </div>
        </div>
      </div>

      <!-- LIST -->
      <div class="space-y-3">
        <div v-if="loading" class="text-center text-white/40 py-10 text-sm">
          <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading appointments…
        </div>

        <template v-else>
          <p v-if="selectedDay" class="text-white/50 text-xs uppercase tracking-widest mb-1">
            {{ filteredAppointments.length ? "Appointments on " + formatDate(selectedDay) : "" }}
          </p>

          <p v-if="filteredAppointments.length === 0" class="text-white/50 text-sm">
            {{ selectedDay ? "No appointments on this day." : "You don't have any appointments yet." }}
          </p>

          <div
            v-for="appt in filteredAppointments"
            :key="appt.id"
            class="glass-panel p-4 rounded-2xl flex items-start gap-4"
            :class="{ 'opacity-50': appt.status === 'CANCELLED' }"
          >
            <div class="w-10 h-10 rounded-full glass-panel flex items-center justify-center text-gold-300 shrink-0">
              <i :class="typeIcon(appt.type)" aria-hidden="true"></i>
            </div>
            <div class="flex-1 min-w-0">
              <p class="text-white font-medium" :class="{ 'line-through': appt.status === 'CANCELLED' }">
                {{ formatDateTime(appt.scheduledAt) }}
              </p>
              <div class="flex items-center gap-2 mt-1">
                <span class="text-white/50 text-sm">{{ typeLabel(appt.type) }}</span>
                <span class="text-[10px] px-2 py-0.5 rounded-full border" :class="statusClasses(appt.status)">
                  {{ statusLabel(appt.status) }}
                </span>
              </div>
              <p v-if="appt.notes" class="text-white/40 text-xs mt-1">{{ appt.notes }}</p>
            </div>
            <button
              v-if="appt.status === 'PENDING' || appt.status === 'CONFIRMED'"
              type="button"
              class="text-red-300 hover:text-red-200 text-xs shrink-0"
              @click="onCancel(appt.id)"
            >
              Cancel
            </button>
          </div>
        </template>
      </div>
    </div>

    <!-- NEW APPOINTMENT MODAL -->
    <Transition name="modal-fade">
      <div
        v-if="modalOpen"
        class="fixed inset-0 z-50 bg-ink-950/80 backdrop-blur-md flex items-center justify-center p-4"
        @mousedown.self="modalOpen = false"
      >
        <div
          ref="panelRef"
          role="dialog"
          aria-modal="true"
          aria-labelledby="appointment-modal-title"
          class="glass-panel max-w-md w-full rounded-[2rem] p-8 relative max-h-[90vh] overflow-y-auto"
        >
          <button
            type="button"
            class="absolute top-6 right-6 w-10 h-10 rounded-full glass-panel flex items-center justify-center text-white/70 hover:text-white transition-all"
            aria-label="Close"
            @click="modalOpen = false"
          >
            <i class="fas fa-times" aria-hidden="true"></i>
          </button>

          <h2 id="appointment-modal-title" class="font-display text-2xl font-bold text-white mb-6">New Appointment</h2>

          <form class="space-y-4" @submit.prevent="saveAppointment">
            <select v-model="form.type" aria-label="Appointment type" class="input-glass">
              <option v-for="t in APPOINTMENT_TYPES" :key="t.value" :value="t.value">{{ t.label }}</option>
            </select>

            <input v-model="form.date" type="date" :min="minDate" aria-label="Appointment date" class="input-glass" @change="onDateChange" />

            <div v-if="loadingSlots" class="text-center text-white/40 py-4 text-sm">
              <i class="fas fa-circle-notch fa-spin mr-2"></i>Checking availability…
            </div>
            <p v-else-if="form.date && slots.length === 0" class="text-sm text-white/50 bg-white/[0.03] rounded-xl px-4 py-3">
              No open slots on this day. Please pick another date.
            </p>
            <div v-else-if="slots.length > 0" class="grid grid-cols-3 gap-2 max-h-40 overflow-y-auto no-scrollbar">
              <button
                v-for="slot in slots"
                :key="slot"
                type="button"
                class="chip !px-2 !py-2 text-xs justify-center"
                :class="{ 'chip-active': form.scheduledAt === slot }"
                @click="form.scheduledAt = slot"
              >
                {{ formatTime(slot) }}
              </button>
            </div>

            <textarea v-model="form.notes" rows="3" placeholder="Notes (optional)" class="input-glass resize-none"></textarea>

            <p v-if="error" class="text-sm text-red-300 bg-red-400/10 border border-red-400/20 rounded-2xl px-4 py-2.5">{{ error }}</p>

            <div class="flex items-center gap-3 pt-2">
              <button type="submit" class="btn-primary flex-1" :disabled="!form.scheduledAt || saving">
                {{ saving ? "Booking…" : "Save" }}
              </button>
              <button type="button" class="btn-ghost flex-1" @click="modalOpen = false">Cancel</button>
            </div>
          </form>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from "vue"
import { useToastStore } from "../../stores/toast.js"
import { useFocusTrap } from "../../composables/useFocusTrap.js"
import {
  fetchAvailableSlots,
  bookAppointment,
  fetchMyAppointments,
  cancelAppointment,
  APPOINTMENT_TYPES,
} from "../../services/appointmentApi.js"

const toast = useToastStore()

const appointments = ref([])
const loading = ref(false)

async function loadAppointments() {
  loading.value = true
  try {
    appointments.value = await fetchMyAppointments()
  } catch (err) {
    toast.show({ type: "error", message: err.message || "Failed to load appointments." })
  } finally {
    loading.value = false
  }
}

onMounted(loadAppointments)

function pad(n) {
  return String(n).padStart(2, "0")
}
function toKey(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}
function apptDateKey(appt) {
  const d = new Date(appt.scheduledAt)
  return toKey(d)
}

// CALENDAR
const today = new Date()
const currentMonth = ref(new Date(today.getFullYear(), today.getMonth(), 1))
const selectedDay = ref(null)

const weekdayLabels = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"]

const monthLabel = computed(() =>
  currentMonth.value.toLocaleDateString("en-US", { month: "long", year: "numeric" })
)

const calendarDays = computed(() => {
  const year = currentMonth.value.getFullYear()
  const month = currentMonth.value.getMonth()
  const firstDay = new Date(year, month, 1)
  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const leadingBlanks = firstDay.getDay()

  const cells = []
  for (let i = 0; i < leadingBlanks; i++) cells.push(null)
  for (let d = 1; d <= daysInMonth; d++) cells.push(new Date(year, month, d))
  return cells
})

function prevMonth() {
  currentMonth.value = new Date(currentMonth.value.getFullYear(), currentMonth.value.getMonth() - 1, 1)
}
function nextMonth() {
  currentMonth.value = new Date(currentMonth.value.getFullYear(), currentMonth.value.getMonth() + 1, 1)
}

function hasAppointment(day) {
  return appointments.value.some((a) => a.status !== "CANCELLED" && apptDateKey(a) === toKey(day))
}
function isSelected(day) {
  return selectedDay.value === toKey(day)
}
function isToday(day) {
  return toKey(day) === toKey(today)
}
function selectDay(day) {
  const key = toKey(day)
  selectedDay.value = selectedDay.value === key ? null : key
}
function dayAriaLabel(day) {
  const label = day.toLocaleDateString("en-US", { month: "long", day: "numeric", year: "numeric" })
  return hasAppointment(day) ? `${label} (has appointment)` : label
}

const filteredAppointments = computed(() => {
  const list = selectedDay.value
    ? appointments.value.filter((a) => apptDateKey(a) === selectedDay.value)
    : appointments.value
  return [...list].sort((a, b) => new Date(a.scheduledAt) - new Date(b.scheduledAt))
})

function formatDate(dateKey) {
  return new Date(dateKey + "T00:00:00").toLocaleDateString("en-US", { month: "short", day: "numeric", year: "numeric" })
}
function formatDateTime(iso) {
  return new Date(iso).toLocaleString("en-US", { month: "short", day: "numeric", year: "numeric", hour: "numeric", minute: "2-digit" })
}
function formatTime(iso) {
  return new Date(iso).toLocaleTimeString("en-US", { hour: "numeric", minute: "2-digit" })
}

const TYPE_ICONS = {
  EYE_EXAMINATION: "fas fa-eye",
  CONSULTATION: "fas fa-comments",
  FRAME_FITTING: "fas fa-glasses",
  COLLECTION: "fas fa-box",
  REPAIR: "fas fa-screwdriver-wrench",
  OTHER: "fas fa-calendar-check",
}
function typeIcon(type) {
  return TYPE_ICONS[type] || "fas fa-calendar-check"
}
function typeLabel(type) {
  return APPOINTMENT_TYPES.find((t) => t.value === type)?.label || type
}

function statusLabel(status) {
  return status.charAt(0) + status.slice(1).toLowerCase().replace("_", " ")
}
function statusClasses(status) {
  switch (status) {
    case "PENDING":
      return "text-white/60 border-white/20"
    case "CONFIRMED":
      return "text-teal-200 border-teal-400/30"
    case "COMPLETED":
      return "text-emerald-300 border-emerald-400/30"
    case "CANCELLED":
      return "text-red-300 border-red-400/30"
    case "NO_SHOW":
      return "text-red-300 border-red-400/30"
    default:
      return "text-white/50 border-white/20"
  }
}

async function onCancel(id) {
  try {
    await cancelAppointment(id)
    toast.show({ type: "info", message: "Appointment cancelled." })
    await loadAppointments()
  } catch (err) {
    toast.show({ type: "error", message: err.message || "Failed to cancel appointment." })
  }
}

// MODAL / FORM
const modalOpen = ref(false)
const panelRef = ref(null)
const { activate, deactivate } = useFocusTrap(panelRef, { onEscape: () => (modalOpen.value = false) })

watch(modalOpen, (isOpen) => {
  if (isOpen) activate()
  else deactivate()
})

const minDate = toKey(new Date())

const form = reactive({
  type: "EYE_EXAMINATION",
  date: "",
  scheduledAt: "",
  notes: "",
})

const slots = ref([])
const loadingSlots = ref(false)
const saving = ref(false)
const error = ref("")

async function onDateChange() {
  form.scheduledAt = ""
  slots.value = []
  if (!form.date) return
  loadingSlots.value = true
  try {
    slots.value = await fetchAvailableSlots(form.date)
  } catch (err) {
    toast.show({ type: "error", message: err.message || "Failed to load available slots." })
  } finally {
    loadingSlots.value = false
  }
}

function resetForm() {
  form.type = "EYE_EXAMINATION"
  form.date = ""
  form.scheduledAt = ""
  form.notes = ""
  slots.value = []
  error.value = ""
}

function openModal() {
  resetForm()
  modalOpen.value = true
}

async function saveAppointment() {
  if (!form.scheduledAt) return
  error.value = ""
  saving.value = true
  try {
    await bookAppointment({ type: form.type, scheduledAt: form.scheduledAt, notes: form.notes || undefined })
    modalOpen.value = false
    toast.show({ type: "success", message: "Appointment booked." })
    resetForm()
    await loadAppointments()
  } catch (err) {
    // A 409 here means someone else took the slot between fetching it and submitting —
    // refresh the options so the customer can immediately pick another one.
    error.value = err.message || "Failed to book appointment."
    if (err.status === 409) {
      await onDateChange()
    }
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: opacity 0.25s ease;
}
.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
}
</style>
