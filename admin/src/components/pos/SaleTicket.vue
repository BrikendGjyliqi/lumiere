<template>
  <div class="glass-panel flex flex-col h-full min-h-0 p-5">
    <!-- CUSTOMER -->
    <div class="shrink-0 mb-4">
      <label class="label-sm">Customer</label>
      <div v-if="store.customer" class="flex items-center justify-between input-glass !py-2">
        <span class="text-sm text-white truncate">{{ store.customer.name }}</span>
        <button type="button" class="text-white/40 hover:text-white text-xs" @click="store.setCustomer(null)">
          <i class="fas fa-xmark"></i>
        </button>
      </div>
      <div v-else class="relative">
        <input
          v-model="customerQuery"
          type="text"
          placeholder="Search customer or leave walk-in…"
          class="input-glass !py-2 text-sm"
          @focus="customerOpen = true"
        />
        <div
          v-if="customerOpen && filteredCustomers.length"
          class="absolute z-10 mt-1 w-full glass-panel max-h-48 overflow-y-auto no-scrollbar"
        >
          <button
            v-for="c in filteredCustomers"
            :key="c.id"
            type="button"
            class="w-full text-left px-4 py-2 text-sm text-white/80 hover:bg-white/5 transition"
            @click="selectCustomer(c)"
          >
            {{ c.firstName }} {{ c.lastName }}
            <span class="text-white/40 text-xs block">{{ c.email }}</span>
          </button>
        </div>
      </div>
    </div>

    <!-- LINE ITEMS -->
    <div class="flex-1 min-h-0 overflow-y-auto no-scrollbar -mx-1 px-1 space-y-2">
      <div v-if="store.isEmpty" class="text-center py-14 text-white/30 text-sm">
        <i class="fas fa-basket-shopping text-2xl mb-2 block"></i>
        Ticket is empty.
      </div>
      <div v-for="item in store.items" :key="item.productId" class="glass-panel !bg-white/[0.03] p-3">
        <div class="flex items-start justify-between gap-2">
          <div class="min-w-0">
            <p class="text-sm font-medium text-white truncate">{{ item.name }}</p>
            <p class="text-xs text-white/40">€{{ item.unitPrice.toFixed(2) }} each</p>
          </div>
          <button type="button" class="text-white/30 hover:text-red-300 transition" @click="store.removeItem(item.productId)">
            <i class="fas fa-trash text-xs"></i>
          </button>
        </div>
        <div class="flex items-center justify-between mt-2">
          <div class="flex items-center gap-1">
            <button type="button" class="stepper-btn" @click="store.incrementQuantity(item.productId, -1)">
              <i class="fas fa-minus text-[10px]"></i>
            </button>
            <span class="w-8 text-center tabular-nums text-sm text-white">{{ item.quantity }}</span>
            <button type="button" class="stepper-btn" @click="store.incrementQuantity(item.productId, 1)">
              <i class="fas fa-plus text-[10px]"></i>
            </button>
          </div>
          <span class="text-sm font-semibold tabular-nums text-white">
            €{{ Math.max(0, item.unitPrice * item.quantity - (item.discount || 0)).toFixed(2) }}
          </span>
        </div>
        <div class="flex items-center gap-2 mt-2">
          <span class="text-xs text-white/40">Discount</span>
          <input
            type="number"
            min="0"
            step="0.01"
            class="input-glass !py-1 !px-2 text-xs w-20"
            :value="item.discount || 0"
            @change="store.setDiscount(item.productId, $event.target.value)"
          />
        </div>
      </div>
    </div>

    <!-- TOTALS -->
    <div class="shrink-0 border-t border-white/10 mt-4 pt-4 space-y-1.5 text-sm">
      <div class="flex justify-between text-white/60"><span>Subtotal</span><span class="tabular-nums">€{{ store.subtotal.toFixed(2) }}</span></div>
      <div v-if="store.discountTotal > 0" class="flex justify-between text-white/60"><span>Discount</span><span class="tabular-nums">-€{{ store.discountTotal.toFixed(2) }}</span></div>
      <div class="flex justify-between text-white/60"><span>VAT</span><span class="tabular-nums">€{{ store.vatTotal.toFixed(2) }}</span></div>
      <div class="flex justify-between text-white font-semibold text-base pt-1.5 border-t border-white/10">
        <span>Total</span><span class="tabular-nums text-gold-300">€{{ store.total.toFixed(2) }}</span>
      </div>
    </div>

    <!-- PAYMENT -->
    <div ref="paymentSection" class="shrink-0 border-t border-white/10 mt-4 pt-4 space-y-3">
      <div class="grid grid-cols-4 gap-2">
        <button
          v-for="m in methods"
          :key="m.value"
          type="button"
          ref="methodButtons"
          class="chip justify-center !py-2 text-xs"
          :class="{ 'chip-active': paymentMethod === m.value }"
          @click="paymentMethod = m.value"
        >
          {{ m.label }}
        </button>
      </div>

      <div v-if="paymentMethod === 'CASH'" class="space-y-2">
        <label class="label-sm">Amount Tendered</label>
        <input
          :ref="bindFirstPaymentInput"
          v-model.number="cashTendered"
          type="number"
          min="0"
          step="0.01"
          class="input-glass"
          :placeholder="store.total.toFixed(2)"
        />
        <div class="flex justify-between text-sm px-1">
          <span class="text-white/50">Change due</span>
          <span class="tabular-nums font-semibold" :class="changeDue > 0 ? 'text-emerald-300' : 'text-white/40'">€{{ changeDue.toFixed(2) }}</span>
        </div>
      </div>

      <p v-else-if="paymentMethod === 'CARD' || paymentMethod === 'BANK'" class="text-sm text-white/50 px-1">
        Full amount of €{{ store.total.toFixed(2) }} will be charged to {{ paymentMethod === "CARD" ? "card" : "bank transfer" }}.
      </p>

      <div v-else class="space-y-2">
        <div v-for="(p, idx) in splitPayments" :key="idx" class="grid grid-cols-[1fr_1fr_auto] gap-2">
          <select v-model="p.method" class="select-glass !py-1.5 text-sm">
            <option v-for="m in methods" :key="m.value" :value="m.value">{{ m.label }}</option>
          </select>
          <input
            :ref="idx === 0 ? bindFirstPaymentInput : undefined"
            v-model.number="p.amount"
            type="number"
            min="0"
            step="0.01"
            class="input-glass !py-1.5 text-sm"
            placeholder="Amount"
          />
          <button type="button" class="stepper-btn" :disabled="splitPayments.length <= 1" @click="removeSplitRow(idx)">
            <i class="fas fa-xmark text-xs"></i>
          </button>
        </div>
        <button type="button" class="text-xs text-gold-300 hover:text-gold-200 transition" @click="addSplitRow">
          <i class="fas fa-plus mr-1"></i>Add payment
        </button>
        <div class="flex justify-between text-sm px-1 pt-1 border-t border-white/10">
          <span class="text-white/50">{{ splitRemaining >= 0 ? "Remaining" : "Change due" }}</span>
          <span class="tabular-nums font-semibold" :class="splitRemaining > 0 ? 'text-amber-300' : 'text-emerald-300'">
            €{{ Math.abs(splitRemaining).toFixed(2) }}
          </span>
        </div>
      </div>

      <p v-if="paymentError" class="text-sm text-red-300 bg-red-400/10 border border-red-400/20 rounded-xl px-4 py-2.5">{{ paymentError }}</p>

      <div class="grid grid-cols-2 gap-3 pt-1">
        <button type="button" class="btn-ghost !py-3 justify-center flex items-center gap-2" :disabled="store.isEmpty || holding" @click="onHold">
          <i v-if="holding" class="fas fa-circle-notch fa-spin"></i>
          {{ holding ? "Holding…" : "Hold Sale (F5)" }}
        </button>
        <button type="button" class="btn-primary !py-3 flex items-center justify-center gap-2" :disabled="store.isEmpty || completing" @click="onComplete">
          <i v-if="completing" class="fas fa-circle-notch fa-spin"></i>
          {{ completing ? "Processing…" : "Complete Sale" }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue"
import { usePosStore } from "../../stores/pos.js"
import { useToastStore } from "../../stores/toast.js"
import { completeSale, holdSale } from "../../api/pos.js"
import { fetchCustomers } from "../../api/customers.js"

const emit = defineEmits(["completed", "held"])

const store = usePosStore()
const toast = useToastStore()

const methods = [
  { value: "CASH", label: "Cash" },
  { value: "CARD", label: "Card" },
  { value: "BANK", label: "Bank" },
  { value: "SPLIT", label: "Split" },
]

// customer picker
const customers = ref([])
const customerQuery = ref("")
const customerOpen = ref(false)
const filteredCustomers = computed(() => {
  const term = customerQuery.value.trim().toLowerCase()
  if (!term) return customers.value.slice(0, 8)
  return customers.value
    .filter((c) => `${c.firstName} ${c.lastName} ${c.email}`.toLowerCase().includes(term))
    .slice(0, 8)
})

function selectCustomer(c) {
  store.setCustomer({ id: c.id, name: `${c.firstName} ${c.lastName}` })
  customerQuery.value = ""
  customerOpen.value = false
}

// payment
const paymentMethod = ref("CASH")
const cashTendered = ref(null)
const splitPayments = ref([
  { method: "CASH", amount: 0 },
  { method: "CARD", amount: 0 },
])
const paymentError = ref("")
const holding = ref(false)
const completing = ref(false)

const paymentSection = ref(null)
const firstPaymentInputEl = ref(null)
const methodButtons = ref([])

function bindFirstPaymentInput(el) {
  firstPaymentInputEl.value = el
}

const changeDue = computed(() => {
  const tendered = cashTendered.value == null || cashTendered.value === "" ? store.total : Number(cashTendered.value)
  return Math.max(0, tendered - store.total)
})

const splitRemaining = computed(() => {
  const paid = splitPayments.value.reduce((sum, p) => sum + (Number(p.amount) || 0), 0)
  return store.total - paid
})

function buildPayments() {
  if (paymentMethod.value === "CASH") {
    const amount = cashTendered.value == null || cashTendered.value === "" ? store.total : Number(cashTendered.value)
    return [{ amount, method: "CASH" }]
  }
  if (paymentMethod.value === "CARD" || paymentMethod.value === "BANK") {
    return [{ amount: store.total, method: paymentMethod.value }]
  }
  return splitPayments.value.filter((p) => Number(p.amount) > 0).map((p) => ({ amount: Number(p.amount), method: p.method }))
}

function resetPaymentState() {
  paymentMethod.value = "CASH"
  cashTendered.value = null
  splitPayments.value = [
    { method: "CASH", amount: 0 },
    { method: "CARD", amount: 0 },
  ]
  paymentError.value = ""
}

function addSplitRow() {
  splitPayments.value.push({ method: "CASH", amount: 0 })
}
function removeSplitRow(idx) {
  splitPayments.value.splice(idx, 1)
}

async function onHold() {
  paymentError.value = ""
  holding.value = true
  try {
    await holdSale({
      customerId: store.customer?.id ?? null,
      items: store.toSaleItemsPayload(),
    })
    toast.success("Sale held.")
    store.reset()
    resetPaymentState()
    emit("held")
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to hold sale.")
  } finally {
    holding.value = false
  }
}

async function onComplete() {
  paymentError.value = ""
  const payments = buildPayments()
  const totalPaid = payments.reduce((sum, p) => sum + p.amount, 0)
  if (totalPaid < store.total - 0.001) {
    paymentError.value = `Payment total (€${totalPaid.toFixed(2)}) is less than the sale total (€${store.total.toFixed(2)}).`
    return
  }
  completing.value = true
  try {
    const sale = await completeSale({
      customerId: store.customer?.id ?? null,
      heldSaleId: store.heldSaleId,
      items: store.toSaleItemsPayload(),
      payments,
    })
    store.reset()
    resetPaymentState()
    emit("completed", sale)
  } catch (err) {
    paymentError.value = err.response?.data?.message || "Failed to complete sale."
  } finally {
    completing.value = false
  }
}

function focusPayment() {
  paymentSection.value?.scrollIntoView({ behavior: "smooth", block: "nearest" })
  if (paymentMethod.value === "CASH" || paymentMethod.value === "SPLIT") {
    firstPaymentInputEl.value?.focus()
  } else {
    methodButtons.value?.[0]?.focus()
  }
}

function onDocumentClick(e) {
  if (!e.target.closest?.(".relative")) {
    customerOpen.value = false
  }
}

onMounted(async () => {
  customers.value = await fetchCustomers().catch(() => [])
  document.addEventListener("click", onDocumentClick)
})
onBeforeUnmount(() => document.removeEventListener("click", onDocumentClick))

defineExpose({ focusPayment, triggerHold: onHold })
</script>

<style scoped>
.stepper-btn {
  @apply w-6 h-6 rounded-lg bg-white/5 border border-white/10 text-white/60 flex items-center justify-center hover:bg-white/10 hover:text-white transition disabled:opacity-30;
}
</style>
