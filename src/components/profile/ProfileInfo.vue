<template>
  <div>
    <div class="flex items-center justify-between mb-8">
      <h2 class="font-display text-2xl font-bold text-white">Profile Information</h2>
      <button type="button" class="btn-glass py-2 px-4 text-xs" @click="openEdit">
        <i class="fas fa-pen mr-1.5" aria-hidden="true"></i> Edit
      </button>
    </div>

    <!-- AVATAR -->
    <div class="flex flex-col items-center mb-10">
      <div class="w-28 h-28 rounded-full glass-panel ring-2 ring-gold-300/30 flex items-center justify-center">
        <span class="font-display text-3xl font-bold text-gold-300">{{ initials }}</span>
      </div>
      <button type="button" class="text-white/50 hover:text-white text-xs mt-3 transition" @click="changePhoto">
        Change photo
      </button>
    </div>

    <!-- FIELDS -->
    <div class="grid sm:grid-cols-2 gap-6">
      <div class="glass-panel p-5 rounded-2xl">
        <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Full Name</p>
        <p class="text-white text-lg font-medium">{{ user.name }}</p>
      </div>
      <div class="glass-panel p-5 rounded-2xl">
        <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Email</p>
        <p class="text-white text-lg font-medium">{{ user.email }}</p>
      </div>
      <div class="glass-panel p-5 rounded-2xl">
        <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Phone</p>
        <p class="text-white text-lg font-medium">{{ user.phone }}</p>
      </div>
      <div class="glass-panel p-5 rounded-2xl">
        <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Date of Birth</p>
        <p class="text-white text-lg font-medium">{{ user.dob || "Not set" }}</p>
      </div>
      <div class="glass-panel p-5 rounded-2xl">
        <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Preferred Store</p>
        <p class="text-white text-lg font-medium">{{ user.preferredStore }}</p>
      </div>
      <div class="glass-panel p-5 rounded-2xl">
        <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Newsletter</p>
        <p class="text-white text-lg font-medium">{{ user.newsletter ? "Yes" : "No" }}</p>
      </div>
    </div>

    <!-- EDIT MODAL -->
    <Transition name="modal-fade">
      <div
        v-if="editOpen"
        class="fixed inset-0 z-50 bg-ink-950/80 backdrop-blur-md flex items-center justify-center p-4"
        @mousedown.self="editOpen = false"
      >
        <div
          ref="panelRef"
          role="dialog"
          aria-modal="true"
          aria-labelledby="profile-edit-title"
          class="glass-panel max-w-lg w-full rounded-[2rem] p-8 relative max-h-[90vh] overflow-y-auto"
        >
          <button
            type="button"
            class="absolute top-6 right-6 w-10 h-10 rounded-full glass-panel flex items-center justify-center text-white/70 hover:text-white transition-all"
            aria-label="Close"
            @click="editOpen = false"
          >
            <i class="fas fa-times" aria-hidden="true"></i>
          </button>

          <h2 id="profile-edit-title" class="font-display text-2xl font-bold text-white mb-6">Edit Profile</h2>

          <form class="space-y-4" @submit.prevent="saveProfile">
            <input v-model="form.name" type="text" placeholder="Full Name" class="input-glass" />
            <input v-model="form.email" type="email" placeholder="Email" class="input-glass" />
            <input v-model="form.phone" type="tel" placeholder="Phone" class="input-glass" />
            <input v-model="form.dob" type="date" class="input-glass" />
            <select v-model="form.preferredStore" class="input-glass">
              <option value="Prishtinë">Prishtinë</option>
              <option value="Prizren">Prizren</option>
              <option value="Pejë">Pejë</option>
            </select>
            <label class="flex items-center gap-3 text-white/70 text-sm px-1">
              <input v-model="form.newsletter" type="checkbox" class="w-4 h-4 accent-gold-300" />
              Subscribe to newsletter
            </label>

            <div class="flex items-center gap-3 pt-2">
              <button type="submit" class="btn-primary flex-1">Save</button>
              <button type="button" class="btn-ghost flex-1" @click="editOpen = false">Cancel</button>
            </div>
          </form>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { reactive, ref, computed, watch } from "vue"
import { useUserStore } from "../../stores/user.js"
import { useToastStore } from "../../stores/toast.js"
import { useFocusTrap } from "../../composables/useFocusTrap.js"

const user = useUserStore()
const toast = useToastStore()

const initials = computed(() =>
  user.name
    .trim()
    .split(/\s+/)
    .map((p) => p[0])
    .slice(0, 2)
    .join("")
    .toUpperCase()
)

const editOpen = ref(false)
const panelRef = ref(null)
const { activate, deactivate } = useFocusTrap(panelRef, { onEscape: () => (editOpen.value = false) })

watch(editOpen, (isOpen) => {
  if (isOpen) activate()
  else deactivate()
})

const form = reactive({
  name: "",
  email: "",
  phone: "",
  dob: "",
  preferredStore: "",
  newsletter: true,
})

function openEdit() {
  Object.assign(form, {
    name: user.name,
    email: user.email,
    phone: user.phone,
    dob: user.dob,
    preferredStore: user.preferredStore,
    newsletter: user.newsletter,
  })
  editOpen.value = true
}

function saveProfile() {
  user.update({ ...form })
  editOpen.value = false
  toast.show({ type: "success", message: "Profile updated." })
}

function changePhoto() {
  toast.show({ type: "info", message: "Photo upload coming soon." })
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
