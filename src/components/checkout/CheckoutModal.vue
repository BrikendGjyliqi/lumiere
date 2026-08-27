<template>
  <Transition name="modal-fade">
    <div
      v-if="open"
      class="fixed inset-0 z-50 bg-ink-950/80 backdrop-blur-md flex items-center justify-center p-4"
      @mousedown.self="close"
    >
      <div
        ref="panelRef"
        role="dialog"
        aria-modal="true"
        aria-labelledby="checkout-modal-title"
        class="glass-panel max-w-2xl w-full rounded-[2rem] p-8 relative max-h-[90vh] overflow-y-auto"
      >
        <button
          type="button"
          class="absolute top-6 right-6 w-10 h-10 rounded-full glass-panel flex items-center justify-center text-white/70 hover:text-white transition-all"
          aria-label="Close checkout"
          @click="close"
        >
          <i class="fas fa-times" aria-hidden="true"></i>
        </button>

        <!-- NOT SIGNED IN -->
        <div v-if="!authStore.isAuthenticated" class="text-center py-6">
          <div class="w-14 h-14 rounded-full glass-panel flex items-center justify-center text-gold-300 text-xl mx-auto mb-5">
            <i class="fas fa-user-lock" aria-hidden="true"></i>
          </div>
          <h2 id="checkout-modal-title" class="font-display text-2xl font-bold text-white mb-3">Sign in to check out</h2>
          <p class="text-white/60 text-sm mb-8 max-w-sm mx-auto">
            Please sign in or create an account to continue. Your cart will be waiting for you.
          </p>
          <div class="flex items-center justify-center gap-3">
            <button type="button" class="btn-primary" @click="goTo('login')">Sign In</button>
            <button type="button" class="btn-glass" @click="goTo('register')">Create Account</button>
          </div>
        </div>

        <template v-else>
          <!-- STEP INDICATOR -->
          <div class="flex items-center justify-center gap-3 mb-10 pt-2" aria-hidden="true">
            <template v-for="(label, idx) in steps" :key="label">
              <div
                class="w-3 h-3 rounded-full transition-all"
                :class="idx <= step ? 'bg-gradient-to-r from-gold-300 to-gold-400' : 'bg-white/15'"
              ></div>
              <div
                v-if="idx < steps.length - 1"
                class="w-10 h-px"
                :class="idx < step ? 'bg-gold-300/60' : 'bg-white/15'"
              ></div>
            </template>
          </div>

          <!-- STEP 1: SHIPPING ADDRESS -->
          <div v-if="step === 0">
            <h2 id="checkout-modal-title" class="font-display text-2xl font-bold text-white mb-6">Shipping details</h2>

            <div v-if="loadingAddresses" class="text-center text-white/40 py-6 text-sm">
              <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading your addresses…
            </div>

            <template v-else>
              <div v-if="addresses.length > 0" class="space-y-3 mb-5">
                <label
                  v-for="addr in addresses"
                  :key="addr.id"
                  class="flex items-start gap-3 glass-panel p-4 rounded-2xl cursor-pointer transition"
                  :class="selectedAddressId === addr.id ? 'border-gold-300/50' : ''"
                >
                  <input v-model="selectedAddressId" type="radio" :value="addr.id" class="mt-1 accent-gold-300" />
                  <div class="min-w-0">
                    <p class="text-white text-sm font-medium">{{ addr.label || "Address" }} — {{ addr.fullName }}</p>
                    <p class="text-white/60 text-xs mt-0.5">{{ addr.street }}, {{ addr.city }} {{ addr.postalCode }}, {{ addr.country }}</p>
                    <p class="text-white/40 text-xs">{{ addr.phone }}</p>
                  </div>
                </label>
              </div>
              <p v-else class="text-white/50 text-sm mb-5">You don't have any saved addresses yet.</p>

              <button
                v-if="!showNewAddress"
                type="button"
                class="text-gold-300 hover:text-gold-200 text-sm transition"
                @click="showNewAddress = true"
              >
                <i class="fas fa-plus mr-1.5"></i> Add a new address
              </button>

              <div v-else class="glass-panel p-5 rounded-2xl space-y-3 mt-2">
                <input v-model="newAddress.fullName" type="text" placeholder="Full name" class="input-glass" />
                <input v-model="newAddress.phone" type="tel" placeholder="Phone" class="input-glass" />
                <input v-model="newAddress.street" type="text" placeholder="Street address" class="input-glass" />
                <div class="grid grid-cols-2 gap-3">
                  <input v-model="newAddress.city" type="text" placeholder="City" class="input-glass" />
                  <input v-model="newAddress.postalCode" type="text" placeholder="Postal code" class="input-glass" />
                </div>
                <input v-model="newAddress.country" type="text" placeholder="Country" class="input-glass" />
                <div class="flex items-center gap-3">
                  <button type="button" class="btn-primary flex-1 !py-2.5 text-sm" :disabled="savingAddress" @click="saveNewAddress">
                    {{ savingAddress ? "Saving…" : "Save address" }}
                  </button>
                  <button type="button" class="btn-ghost flex-1 !py-2.5 text-sm" @click="showNewAddress = false">Cancel</button>
                </div>
              </div>

              <div class="mt-6">
                <label class="text-white/50 text-xs uppercase tracking-widest mb-2 block">Order notes (optional)</label>
                <textarea v-model="notes" rows="2" class="input-glass resize-none" placeholder="Delivery instructions…"></textarea>
              </div>
            </template>
          </div>

          <!-- STEP 2: REVIEW -->
          <div v-else>
            <h2 id="checkout-modal-title" class="font-display text-2xl font-bold text-white mb-6">Review your order</h2>

            <div class="space-y-3 mb-6 max-h-48 overflow-y-auto no-scrollbar">
              <div v-for="item in cart.items" :key="item.id" class="flex items-center justify-between text-sm">
                <span class="text-white/80">{{ item.name }} × {{ item.qty }}</span>
                <span class="text-white/60 tabular-nums">€{{ (item.sellingPrice * item.qty).toFixed(2) }}</span>
              </div>
            </div>

            <div class="space-y-3 text-sm border-t border-white/10 pt-4">
              <div class="flex items-center justify-between text-white/70">
                <span>Subtotal</span>
                <span class="tabular-nums">€{{ cart.subtotal.toFixed(2) }}</span>
              </div>
              <div class="flex items-center justify-between text-white/70">
                <span>Shipping</span>
                <span class="tabular-nums">{{ cart.shipping === 0 ? "FREE" : "€" + cart.shipping.toFixed(2) }}</span>
              </div>
              <p class="text-white/30 text-xs">Final total (including VAT) is confirmed when your order is placed.</p>
            </div>

            <div class="mt-6">
              <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Ship to</p>
              <p class="text-white text-sm">{{ selectedAddress?.fullName }}</p>
              <p class="text-white/70 text-sm">{{ selectedAddress?.street }}, {{ selectedAddress?.city }} {{ selectedAddress?.postalCode }}</p>
              <p class="text-white/70 text-sm">{{ selectedAddress?.country }}</p>
            </div>

            <p v-if="checkoutError" class="text-sm text-red-300 bg-red-400/10 border border-red-400/20 rounded-2xl px-4 py-3 mt-6">
              {{ checkoutError }}
            </p>
          </div>

          <!-- ACTIONS -->
          <div class="flex items-center justify-between gap-4 mt-10">
            <button v-if="step > 0" type="button" class="btn-ghost" @click="step--">Back</button>
            <span v-else></span>

            <button
              v-if="step === 0"
              type="button"
              class="btn-primary"
              :class="{ 'opacity-40 pointer-events-none': !selectedAddressId }"
              :disabled="!selectedAddressId"
              @click="step++"
            >
              Next
            </button>
            <button v-else type="button" class="btn-primary flex items-center gap-2" :disabled="placing" @click="placeOrder">
              <i v-if="placing" class="fas fa-circle-notch fa-spin"></i>
              {{ placing ? "Placing order…" : "Place order" }}
            </button>
          </div>
        </template>
      </div>
    </div>
  </Transition>
</template>

<script setup>
import { ref, reactive, computed, watch } from "vue"
import { useRouter } from "vue-router"
import { useCartStore } from "../../stores/cart.js"
import { useAuthStore } from "../../stores/auth.js"
import { useToastStore } from "../../stores/toast.js"
import { useFocusTrap } from "../../composables/useFocusTrap.js"
import { fetchAddresses, createAddress } from "../../services/addressApi.js"
import { checkout } from "../../services/orderApi.js"

const props = defineProps({
  open: Boolean,
})
const emit = defineEmits(["close", "complete"])

const router = useRouter()
const cart = useCartStore()
const authStore = useAuthStore()
const toast = useToastStore()

const panelRef = ref(null)
const { activate, deactivate } = useFocusTrap(panelRef, { onEscape: () => close() })

const steps = ["Shipping", "Review"]
const step = ref(0)

const addresses = ref([])
const loadingAddresses = ref(false)
const selectedAddressId = ref(null)
const showNewAddress = ref(false)
const savingAddress = ref(false)
const notes = ref("")
const placing = ref(false)
const checkoutError = ref("")

const newAddress = reactive({
  fullName: "",
  phone: "",
  street: "",
  city: "",
  postalCode: "",
  country: "",
})

const selectedAddress = computed(() => addresses.value.find((a) => a.id === selectedAddressId.value))

function close() {
  emit("close")
}

function goTo(routeName) {
  emit("close")
  router.push({ name: routeName, query: { redirect: "/cart" } })
}

async function loadAddresses() {
  loadingAddresses.value = true
  try {
    addresses.value = await fetchAddresses()
    const preferred = addresses.value.find((a) => a.isDefault) || addresses.value[0]
    selectedAddressId.value = preferred?.id || null
  } catch (err) {
    toast.show({ type: "error", message: err.message || "Failed to load addresses." })
  } finally {
    loadingAddresses.value = false
  }
}

async function saveNewAddress() {
  savingAddress.value = true
  try {
    const created = await createAddress({ ...newAddress, label: "Home", isDefault: addresses.value.length === 0 })
    addresses.value.push(created)
    selectedAddressId.value = created.id
    showNewAddress.value = false
    Object.assign(newAddress, { fullName: "", phone: "", street: "", city: "", postalCode: "", country: "" })
  } catch (err) {
    toast.show({ type: "error", message: err.message || "Failed to save address." })
  } finally {
    savingAddress.value = false
  }
}

watch(
  () => props.open,
  (isOpen) => {
    document.body.style.overflow = isOpen ? "hidden" : ""
    if (isOpen) {
      step.value = 0
      checkoutError.value = ""
      activate()
      if (authStore.isAuthenticated) {
        loadAddresses()
      }
    } else {
      deactivate()
    }
  }
)

async function placeOrder() {
  checkoutError.value = ""
  placing.value = true
  try {
    const order = await checkout(selectedAddressId.value, notes.value || undefined)
    cart.items = []
    emit("close")
    toast.show({ type: "success", message: `Order ${order.orderNumber} placed! Total: €${Number(order.total).toFixed(2)}.` })
    emit("complete")
    router.push({ path: "/profile", query: { open: "orders" } })
  } catch (err) {
    checkoutError.value = err.message || "Something went wrong placing your order."
  } finally {
    placing.value = false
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
