<template>
  <div v-if="open" class="fixed inset-0 z-40 flex items-center justify-center bg-ink-950/70 backdrop-blur-sm px-6">
    <div class="glass-panel p-6 max-w-md w-full">
      <div class="flex items-start justify-between mb-5">
        <div>
          <h3 class="text-lg font-semibold text-white">Adjust Stock</h3>
          <p class="text-sm text-white/50 mt-1">{{ product?.name }}</p>
        </div>
        <button type="button" class="w-8 h-8 rounded-lg flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition" @click="close">
          <i class="fas fa-xmark"></i>
        </button>
      </div>

      <div class="glass-panel !bg-white/[0.03] px-4 py-3 mb-5 flex items-center justify-between">
        <span class="text-sm text-white/60">Current stock</span>
        <span class="text-xl font-semibold tabular-nums text-white">{{ product?.stockQuantity ?? 0 }}</span>
      </div>

      <form class="space-y-4" @submit.prevent="onSubmit">
        <div class="grid grid-cols-2 gap-3">
          <button
            type="button"
            class="chip justify-center"
            :class="{ 'chip-active': direction === 'add' }"
            @click="direction = 'add'"
          >
            <i class="fas fa-plus mr-1.5"></i> Add
          </button>
          <button
            type="button"
            class="chip justify-center"
            :class="{ 'chip-active': direction === 'remove' }"
            @click="direction = 'remove'"
          >
            <i class="fas fa-minus mr-1.5"></i> Remove
          </button>
        </div>

        <div>
          <label class="label-sm">Quantity</label>
          <input v-model.number="magnitude" type="number" min="1" required class="input-glass" />
        </div>

        <div>
          <label class="label-sm">Type</label>
          <select v-model="type" required class="select-glass">
            <option v-for="t in MOVEMENT_TYPES" :key="t" :value="t">{{ formatType(t) }}</option>
          </select>
        </div>

        <div>
          <label class="label-sm">Reason</label>
          <textarea v-model="reason" rows="2" class="input-glass resize-none" placeholder="Optional note…"></textarea>
        </div>

        <p class="text-sm text-white/50">
          Preview: <span :class="direction === 'add' ? 'text-emerald-300' : 'text-red-300'">
            {{ direction === 'add' ? '+' : '−' }}{{ magnitude || 0 }} units
          </span>
          — {{ formatType(type) }}
        </p>

        <p v-if="error" class="text-sm text-red-300 bg-red-400/10 border border-red-400/20 rounded-xl px-4 py-2.5">{{ error }}</p>

        <div class="flex justify-end gap-3 pt-2">
          <button type="button" class="btn-ghost" @click="close">Cancel</button>
          <button type="submit" class="btn-primary flex items-center gap-2" :disabled="saving">
            <i v-if="saving" class="fas fa-circle-notch fa-spin"></i>
            {{ saving ? "Saving…" : "Confirm" }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from "vue"
import { adjustStock, MOVEMENT_TYPES } from "../../api/inventory.js"
import { useToastStore } from "../../stores/toast.js"

const props = defineProps({
  open: { type: Boolean, default: false },
  product: { type: Object, default: null },
})
const emit = defineEmits(["close", "adjusted"])

const toast = useToastStore()

const direction = ref("add")
const magnitude = ref(1)
const type = ref("PURCHASE")
const reason = ref("")
const saving = ref(false)
const error = ref("")

watch(
  () => props.open,
  (isOpen) => {
    if (isOpen) {
      direction.value = "add"
      magnitude.value = 1
      type.value = "PURCHASE"
      reason.value = ""
      error.value = ""
    }
  }
)

function formatType(t) {
  return t
    .toLowerCase()
    .split("_")
    .map((w) => w[0].toUpperCase() + w.slice(1))
    .join(" ")
}

function close() {
  emit("close")
}

async function onSubmit() {
  if (!props.product || !magnitude.value || magnitude.value <= 0) return
  error.value = ""
  saving.value = true
  try {
    const quantityChange = direction.value === "add" ? magnitude.value : -magnitude.value
    const result = await adjustStock({
      productId: props.product.id,
      quantityChange,
      type: type.value,
      reason: reason.value || undefined,
    })
    toast.success(`Stock updated to ${result.newStockQuantity}.`)
    emit("adjusted", result)
  } catch (err) {
    error.value = err.response?.data?.message || "Failed to adjust stock."
  } finally {
    saving.value = false
  }
}
</script>
