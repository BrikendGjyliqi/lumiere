<template>
  <div>
    <div class="flex items-center justify-between mb-8">
      <h2 class="font-display text-2xl font-bold text-white">Address Book</h2>
      <button type="button" class="btn-primary py-2.5 px-5 text-sm" @click="openAdd">
        <i class="fas fa-plus mr-1.5" aria-hidden="true"></i> Add Address
      </button>
    </div>

    <!-- LOADING -->
    <div v-if="loading" class="text-center text-white/40 py-10">
      <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading addresses…
    </div>

    <!-- EMPTY -->
    <div v-else-if="addresses.length === 0" class="glass-panel p-16 rounded-[2rem] text-center max-w-lg mx-auto">
      <div class="w-14 h-14 rounded-full glass-panel flex items-center justify-center text-gold-300 text-xl mx-auto mb-4">
        <i class="fas fa-location-dot" aria-hidden="true"></i>
      </div>
      <p class="text-white font-medium mb-2">No addresses saved yet.</p>
      <p class="text-white/50 text-sm mb-6">Add an address to speed up checkout.</p>
      <button type="button" class="btn-primary" @click="openAdd">Add Address</button>
    </div>

    <!-- GRID -->
    <div v-else class="grid sm:grid-cols-2 gap-5">
      <div v-for="addr in addresses" :key="addr.id" class="glass-panel p-5 rounded-2xl">
        <div class="flex items-start justify-between mb-3">
          <span class="text-xs px-3 py-1 rounded-full bg-white/[0.04] border border-white/10 text-white/70">
            {{ addr.label || "Address" }}
          </span>
          <span
            v-if="addr.isDefault"
            class="text-[10px] font-bold uppercase tracking-wide text-ink-950 bg-gradient-to-r from-gold-300 to-gold-400 px-2 py-1 rounded-full"
          >
            Default
          </span>
        </div>

        <p class="text-white font-medium">{{ addr.fullName }}</p>
        <p class="text-white/70 text-sm mt-1">{{ addr.street }}</p>
        <p class="text-white/70 text-sm">{{ addr.city }} {{ addr.postalCode }}</p>
        <p class="text-white/70 text-sm">{{ addr.country }}</p>
        <p class="text-white/50 text-xs mt-1">{{ addr.phone }}</p>

        <div class="flex items-center gap-4 mt-4 pt-4 border-t border-white/5">
          <button type="button" class="text-white/60 hover:text-white text-xs transition" @click="startEdit(addr)">Edit</button>
          <button type="button" class="text-red-300 hover:text-red-200 text-xs transition" @click="removeAddress(addr.id)">
            Delete
          </button>
        </div>
      </div>
    </div>

    <!-- ADD/EDIT MODAL -->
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
          aria-labelledby="address-modal-title"
          class="glass-panel max-w-lg w-full rounded-[2rem] p-8 relative max-h-[90vh] overflow-y-auto"
        >
          <button
            type="button"
            class="absolute top-6 right-6 w-10 h-10 rounded-full glass-panel flex items-center justify-center text-white/70 hover:text-white transition-all"
            aria-label="Close"
            @click="modalOpen = false"
          >
            <i class="fas fa-times" aria-hidden="true"></i>
          </button>

          <h2 id="address-modal-title" class="font-display text-2xl font-bold text-white mb-6">
            {{ editMode ? "Edit Address" : "Add Address" }}
          </h2>

          <form class="space-y-4" @submit.prevent="saveAddress">
            <select v-model="form.label" aria-label="Address label" class="input-glass">
              <option value="Home">Home</option>
              <option value="Work">Work</option>
              <option value="Other">Other</option>
            </select>
            <input v-model="form.fullName" type="text" placeholder="Full name" required class="input-glass" />
            <input v-model="form.street" type="text" placeholder="Street address" required class="input-glass" />
            <div class="grid grid-cols-2 gap-4">
              <input v-model="form.city" type="text" placeholder="City" required class="input-glass" />
              <input v-model="form.postalCode" type="text" placeholder="Postal code" class="input-glass" />
            </div>
            <input v-model="form.country" type="text" placeholder="Country" required class="input-glass" />
            <input v-model="form.phone" type="tel" placeholder="Phone" required class="input-glass" />
            <label class="flex items-center gap-3 text-white/70 text-sm px-1">
              <input v-model="form.isDefault" type="checkbox" class="w-4 h-4 accent-gold-300" />
              Set as default address
            </label>

            <p v-if="formError" class="text-sm text-red-300">{{ formError }}</p>

            <div class="flex items-center gap-3 pt-2">
              <button type="submit" class="btn-primary flex-1" :disabled="saving">{{ saving ? "Saving…" : "Save" }}</button>
              <button type="button" class="btn-ghost flex-1" @click="modalOpen = false">Cancel</button>
            </div>
          </form>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from "vue"
import { useToastStore } from "../../stores/toast.js"
import { useFocusTrap } from "../../composables/useFocusTrap.js"
import { fetchAddresses, createAddress, updateAddress, deleteAddress } from "../../services/addressApi.js"

const toast = useToastStore()

const addresses = ref([])
const loading = ref(false)

async function loadAddresses() {
  loading.value = true
  try {
    addresses.value = await fetchAddresses()
  } catch (err) {
    toast.show({ type: "error", message: err.message || "Failed to load addresses." })
  } finally {
    loading.value = false
  }
}

onMounted(loadAddresses)

const modalOpen = ref(false)
const editMode = ref(false)
const saving = ref(false)
const formError = ref("")
const panelRef = ref(null)
const { activate, deactivate } = useFocusTrap(panelRef, { onEscape: () => (modalOpen.value = false) })

watch(modalOpen, (isOpen) => {
  if (isOpen) activate()
  else deactivate()
})

const form = reactive({
  id: null,
  label: "Home",
  fullName: "",
  street: "",
  city: "",
  postalCode: "",
  country: "",
  phone: "",
  isDefault: false,
})

function resetForm() {
  form.id = null
  form.label = "Home"
  form.fullName = ""
  form.street = ""
  form.city = ""
  form.postalCode = ""
  form.country = ""
  form.phone = ""
  form.isDefault = false
}

function openAdd() {
  editMode.value = false
  formError.value = ""
  resetForm()
  modalOpen.value = true
}

function startEdit(address) {
  editMode.value = true
  formError.value = ""
  Object.assign(form, address)
  modalOpen.value = true
}

async function removeAddress(id) {
  try {
    await deleteAddress(id)
    addresses.value = addresses.value.filter((a) => a.id !== id)
    toast.show({ type: "info", message: "Address removed." })
  } catch (err) {
    toast.show({ type: "error", message: err.message || "Failed to remove address." })
  }
}

async function saveAddress() {
  formError.value = ""
  saving.value = true
  try {
    const payload = {
      label: form.label,
      fullName: form.fullName,
      phone: form.phone,
      street: form.street,
      city: form.city,
      postalCode: form.postalCode,
      country: form.country,
      isDefault: form.isDefault,
    }
    if (editMode.value) {
      await updateAddress(form.id, payload)
    } else {
      await createAddress(payload)
    }
    await loadAddresses()
    modalOpen.value = false
    toast.show({ type: "success", message: editMode.value ? "Address updated." : "Address added." })
    resetForm()
  } catch (err) {
    formError.value = err.message || "Failed to save address."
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
