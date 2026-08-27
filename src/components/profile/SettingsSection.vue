<template>
  <div class="space-y-6">
    <h2 class="font-display text-2xl font-bold text-white mb-2">Settings</h2>

    <!-- NOTIFICATIONS -->
    <div class="glass-panel p-6 rounded-3xl">
      <p class="text-white font-semibold mb-5">Notifications</p>
      <div class="space-y-4">
        <div v-for="row in notificationRows" :key="row.key" class="flex items-center justify-between">
          <span class="text-white/70 text-sm">{{ row.label }}</span>
          <button
            type="button"
            role="switch"
            :aria-checked="settings.notifications[row.key]"
            class="relative w-11 h-6 rounded-full transition-colors shrink-0"
            :class="settings.notifications[row.key] ? 'bg-gradient-to-r from-gold-300 to-gold-400' : 'bg-white/10'"
            @click="settings.notifications[row.key] = !settings.notifications[row.key]"
          >
            <span
              class="absolute top-0.5 left-0.5 w-5 h-5 rounded-full bg-white transition-transform"
              :class="settings.notifications[row.key] ? 'translate-x-5' : 'translate-x-0'"
            ></span>
          </button>
        </div>
      </div>
    </div>

    <!-- PREFERENCES -->
    <div class="glass-panel p-6 rounded-3xl">
      <p class="text-white font-semibold mb-5">Preferences</p>

      <div class="grid sm:grid-cols-2 gap-5">
        <div>
          <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Language</p>
          <select v-model="settings.language" class="input-glass py-2.5 text-sm">
            <option value="English">English</option>
            <option value="Shqip">Shqip</option>
          </select>
        </div>
        <div>
          <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Currency</p>
          <select v-model="settings.currency" class="input-glass py-2.5 text-sm">
            <option value="EUR">EUR</option>
            <option value="USD">USD</option>
          </select>
        </div>
      </div>

      <div class="mt-5">
        <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Theme</p>
        <div class="flex items-center gap-3">
          <button type="button" class="chip chip-active">Dark</button>
          <button type="button" class="chip opacity-50 cursor-not-allowed flex items-center gap-2" disabled>
            Light
            <span class="text-[9px] px-1.5 py-0.5 rounded-full bg-white/10 text-white/50">Soon</span>
          </button>
        </div>
      </div>
    </div>

    <!-- SECURITY -->
    <div class="glass-panel p-6 rounded-3xl">
      <p class="text-white font-semibold mb-5">Security</p>
      <button type="button" class="btn-glass py-2.5 px-5 text-sm" @click="passwordOpen = true">
        <i class="fas fa-lock mr-1.5" aria-hidden="true"></i> Change password
      </button>
    </div>

    <!-- DATA -->
    <div class="glass-panel p-6 rounded-3xl">
      <p class="text-white font-semibold mb-5">Data</p>
      <div class="flex flex-col items-start gap-3">
        <button type="button" class="text-white/60 hover:text-white text-sm transition" @click="downloadData">
          Download my data
        </button>
        <button type="button" class="text-red-300 hover:text-red-200 text-sm transition" @click="deleteOpen = true">
          Delete account
        </button>
      </div>
    </div>

    <!-- CHANGE PASSWORD MODAL -->
    <Transition name="modal-fade">
      <div
        v-if="passwordOpen"
        class="fixed inset-0 z-50 bg-ink-950/80 backdrop-blur-md flex items-center justify-center p-4"
        @mousedown.self="closePasswordModal"
      >
        <div
          ref="passwordPanelRef"
          role="dialog"
          aria-modal="true"
          aria-labelledby="password-modal-title"
          class="glass-panel max-w-md w-full rounded-[2rem] p-8 relative"
        >
          <button
            type="button"
            class="absolute top-6 right-6 w-10 h-10 rounded-full glass-panel flex items-center justify-center text-white/70 hover:text-white transition-all"
            aria-label="Close"
            @click="closePasswordModal"
          >
            <i class="fas fa-times" aria-hidden="true"></i>
          </button>

          <h2 id="password-modal-title" class="font-display text-2xl font-bold text-white mb-6">Change Password</h2>

          <form class="space-y-4" @submit.prevent="savePassword">
            <input v-model="passwordForm.current" type="password" placeholder="Current password" class="input-glass" />
            <input v-model="passwordForm.next" type="password" placeholder="New password" class="input-glass" />
            <input v-model="passwordForm.confirm" type="password" placeholder="Confirm new password" class="input-glass" />
            <p v-if="passwordError" class="text-red-300 text-xs">{{ passwordError }}</p>

            <div class="flex items-center gap-3 pt-2">
              <button type="submit" class="btn-primary flex-1">Save</button>
              <button type="button" class="btn-ghost flex-1" @click="closePasswordModal">Cancel</button>
            </div>
          </form>
        </div>
      </div>
    </Transition>

    <!-- DELETE ACCOUNT CONFIRM MODAL -->
    <Transition name="modal-fade">
      <div
        v-if="deleteOpen"
        class="fixed inset-0 z-50 bg-ink-950/80 backdrop-blur-md flex items-center justify-center p-4"
        @mousedown.self="deleteOpen = false"
      >
        <div
          ref="deletePanelRef"
          role="dialog"
          aria-modal="true"
          aria-labelledby="delete-modal-title"
          class="glass-panel max-w-md w-full rounded-[2rem] p-8 relative text-center"
        >
          <div class="w-14 h-14 rounded-full glass-panel flex items-center justify-center text-red-300 text-xl mx-auto mb-5">
            <i class="fas fa-triangle-exclamation" aria-hidden="true"></i>
          </div>
          <h2 id="delete-modal-title" class="font-display text-xl font-bold text-white mb-3">Delete your account?</h2>
          <p class="text-white/60 text-sm mb-8">
            This will permanently remove your profile, orders, and saved data. This action cannot be undone.
          </p>

          <div class="flex items-center gap-3">
            <button type="button" class="btn-ghost flex-1" @click="deleteOpen = false">Cancel</button>
            <button
              type="button"
              class="flex-1 py-3.5 rounded-full bg-red-500/90 hover:bg-red-500 text-white font-semibold transition-all"
              @click="confirmDelete"
            >
              Delete
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { reactive, ref, watch } from "vue"
import { useToastStore } from "../../stores/toast.js"
import { useFocusTrap } from "../../composables/useFocusTrap.js"

const toast = useToastStore()

const STORAGE_KEY = "gs_settings"

const DEFAULT_SETTINGS = {
  notifications: {
    emailOffers: true,
    orderUpdates: true,
    appointmentReminders: false,
  },
  language: "English",
  currency: "EUR",
}

function loadInitial() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return structuredCloneSettings(DEFAULT_SETTINGS)
    const parsed = JSON.parse(raw)
    return {
      ...structuredCloneSettings(DEFAULT_SETTINGS),
      ...parsed,
      notifications: { ...DEFAULT_SETTINGS.notifications, ...(parsed.notifications || {}) },
    }
  } catch {
    return structuredCloneSettings(DEFAULT_SETTINGS)
  }
}

function structuredCloneSettings(obj) {
  return JSON.parse(JSON.stringify(obj))
}

function persist(value) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(value))
  } catch {
    // ignore storage errors
  }
}

const settings = reactive(loadInitial())

watch(
  settings,
  () => {
    persist(settings)
  },
  { deep: true }
)

const notificationRows = [
  { key: "emailOffers", label: "Email offers" },
  { key: "orderUpdates", label: "Order updates" },
  { key: "appointmentReminders", label: "Appointment reminders" },
]

function downloadData() {
  toast.show({ type: "info", message: "We'll email your data export shortly." })
}

// PASSWORD
const passwordOpen = ref(false)
const passwordError = ref("")
const passwordForm = reactive({ current: "", next: "", confirm: "" })
const passwordPanelRef = ref(null)
const passwordTrap = useFocusTrap(passwordPanelRef, { onEscape: () => closePasswordModal() })

watch(passwordOpen, (isOpen) => {
  if (isOpen) passwordTrap.activate()
  else passwordTrap.deactivate()
})

function closePasswordModal() {
  passwordOpen.value = false
  passwordError.value = ""
  passwordForm.current = ""
  passwordForm.next = ""
  passwordForm.confirm = ""
}

function savePassword() {
  if (!passwordForm.current || !passwordForm.next) {
    passwordError.value = "Please fill in all fields."
    return
  }
  if (passwordForm.next !== passwordForm.confirm) {
    passwordError.value = "New passwords don't match."
    return
  }
  closePasswordModal()
  toast.show({ type: "success", message: "Password updated." })
}

// DELETE ACCOUNT
const deleteOpen = ref(false)
const deletePanelRef = ref(null)
const deleteTrap = useFocusTrap(deletePanelRef, { onEscape: () => (deleteOpen.value = false) })

watch(deleteOpen, (isOpen) => {
  if (isOpen) deleteTrap.activate()
  else deleteTrap.deactivate()
})

function confirmDelete() {
  deleteOpen.value = false
  toast.show({ type: "info", message: "Account deletion isn't available in this demo." })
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
