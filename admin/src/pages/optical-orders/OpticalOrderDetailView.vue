<template>
  <div class="max-w-5xl">
    <div class="flex items-center gap-3 mb-6">
      <RouterLink :to="{ name: 'optical-orders' }" class="w-9 h-9 rounded-xl flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition">
        <i class="fas fa-arrow-left"></i>
      </RouterLink>
      <h3 class="text-lg font-semibold text-white">Optical Order Detail</h3>
    </div>

    <div v-if="loading" class="glass-panel p-10 text-center text-white/40">
      <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading optical order…
    </div>

    <div v-else-if="order" class="grid gap-6 lg:grid-cols-[1fr_320px]">
      <div class="space-y-6">
        <!-- HEADER -->
        <section class="glass-panel p-6">
          <div class="flex flex-wrap items-center justify-between gap-3 mb-4">
            <div>
              <h4 class="text-xl font-bold text-white">{{ order.orderNumber }}</h4>
              <p class="text-white/40 text-sm mt-1">{{ formatDateTime(order.createdAt) }}</p>
            </div>
            <OpticalOrderStatusBadge :status="order.status" />
          </div>
          <div class="text-sm text-white/70">
            <p class="text-white font-medium">{{ order.customerName }}</p>
            <p class="text-white/50">{{ order.customerEmail }}</p>
          </div>
          <p v-if="order.notes" class="text-sm text-white/60 bg-white/[0.03] rounded-xl px-4 py-3 mt-4">{{ order.notes }}</p>
        </section>

        <!-- FRAME -->
        <section class="glass-panel p-6">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">Frame</h4>
          <div v-if="order.frame" class="flex items-center gap-4">
            <img v-if="order.frame.imageUrl" :src="order.frame.imageUrl" :alt="order.frame.name" class="w-14 h-14 rounded-xl object-cover border border-white/10" />
            <div v-else class="w-14 h-14 rounded-xl bg-white/5 border border-white/10 flex items-center justify-center text-white/20"><i class="fas fa-glasses"></i></div>
            <div class="flex-1">
              <p class="text-white font-medium">{{ order.frame.name }}</p>
              <p class="text-white/40 text-xs">{{ order.frame.sku || "—" }} · {{ order.frame.stockQuantity }} in stock</p>
            </div>
            <p class="tabular-nums text-white">€{{ Number(order.frame.sellingPrice).toFixed(2) }}</p>
          </div>
          <p v-else class="text-white/40 text-sm">No frame on this order.</p>
        </section>

        <!-- PRESCRIPTION -->
        <section class="glass-panel p-6">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">Prescription</h4>
          <div v-if="order.prescription" class="grid grid-cols-2 gap-6 text-sm">
            <table class="w-full">
              <thead><tr class="text-white/40 text-xs"><th class="text-left font-normal pb-1">OD</th><th class="text-right font-normal pb-1"></th></tr></thead>
              <tbody class="text-white/80">
                <tr><td class="text-white/50">SPH</td><td class="text-right tabular-nums">{{ order.prescription.odSph ?? "—" }}</td></tr>
                <tr><td class="text-white/50">CYL</td><td class="text-right tabular-nums">{{ order.prescription.odCyl ?? "—" }}</td></tr>
                <tr><td class="text-white/50">Axis</td><td class="text-right tabular-nums">{{ order.prescription.odAxis ?? "—" }}</td></tr>
              </tbody>
            </table>
            <table class="w-full">
              <thead><tr class="text-white/40 text-xs"><th class="text-left font-normal pb-1">OS</th><th class="text-right font-normal pb-1"></th></tr></thead>
              <tbody class="text-white/80">
                <tr><td class="text-white/50">SPH</td><td class="text-right tabular-nums">{{ order.prescription.osSph ?? "—" }}</td></tr>
                <tr><td class="text-white/50">CYL</td><td class="text-right tabular-nums">{{ order.prescription.osCyl ?? "—" }}</td></tr>
                <tr><td class="text-white/50">Axis</td><td class="text-right tabular-nums">{{ order.prescription.osAxis ?? "—" }}</td></tr>
              </tbody>
            </table>
          </div>
          <p v-else class="text-white/40 text-sm">No prescription on file for this order.</p>
        </section>

        <!-- LENSES & COATINGS -->
        <section class="glass-panel overflow-hidden">
          <table class="admin-table">
            <thead>
              <tr>
                <th>Item</th>
                <th>Detail</th>
                <th class="text-right">Price</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="order.rightLens">
                <td class="text-white">Right Lens (OD)</td>
                <td class="text-white/60">{{ order.rightLens.brand }} · {{ lensTypeLabel(order.rightLens.lensType) }} · {{ order.rightLens.material || "—" }}</td>
                <td class="tabular-nums text-right text-white">€{{ Number(order.rightLens.sellingPrice).toFixed(2) }}</td>
              </tr>
              <tr v-if="order.leftLens">
                <td class="text-white">Left Lens (OS)</td>
                <td class="text-white/60">{{ order.leftLens.brand }} · {{ lensTypeLabel(order.leftLens.lensType) }} · {{ order.leftLens.material || "—" }}</td>
                <td class="tabular-nums text-right text-white">€{{ Number(order.leftLens.sellingPrice).toFixed(2) }}</td>
              </tr>
              <tr v-for="c in order.coatings" :key="c.id">
                <td class="text-white">Coating</td>
                <td class="text-white/60">{{ c.name }}</td>
                <td class="tabular-nums text-right text-white">€{{ Number(c.extraPrice).toFixed(2) }}</td>
              </tr>
            </tbody>
          </table>
          <div class="p-5 space-y-2 text-sm border-t border-white/10">
            <div class="flex justify-between text-white font-semibold text-base">
              <span>Total</span><span class="tabular-nums text-gold-300">€{{ Number(order.total).toFixed(2) }}</span>
            </div>
          </div>
        </section>

        <!-- STATUS TIMELINE -->
        <section class="glass-panel p-6">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">Status Timeline</h4>
          <ul class="space-y-4">
            <li v-for="(h, idx) in order.statusHistory" :key="idx" class="flex items-start gap-3">
              <div class="w-2 h-2 rounded-full bg-gold-300 mt-1.5 shrink-0"></div>
              <div class="min-w-0">
                <div class="flex items-center gap-2">
                  <OpticalOrderStatusBadge :status="h.status" />
                  <span class="text-white/40 text-xs">{{ formatDateTime(h.changedAt) }}</span>
                </div>
                <p class="text-white/50 text-xs mt-1">{{ h.changedByEmail || "System" }}</p>
                <p v-if="h.note" class="text-white/60 text-sm mt-1">{{ h.note }}</p>
              </div>
            </li>
          </ul>

          <div v-if="nextStatuses.length" class="mt-6 pt-6 border-t border-white/10">
            <label class="label-sm">Advance status</label>
            <textarea v-model="statusNote" rows="2" class="input-glass resize-none mb-3" placeholder="Optional note…"></textarea>
            <div class="flex flex-wrap gap-2">
              <button
                v-for="s in nextStatuses"
                :key="s"
                type="button"
                class="btn-ghost !py-2 text-sm"
                :class="s === 'CANCELLED' ? '!border-red-400/30 !text-red-300' : ''"
                :disabled="updatingStatus"
                @click="advanceStatus(s)"
              >
                {{ s === "CANCELLED" ? "Cancel Order" : `Mark as ${formatStatus(s)}` }}
              </button>
            </div>
          </div>
        </section>
      </div>

      <!-- SIDEBAR -->
      <aside class="space-y-6">
        <section class="glass-panel p-5">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-3">Payments</h4>

          <div class="space-y-2 mb-4">
            <div class="flex justify-between text-sm text-white/60"><span>Total</span><span class="tabular-nums">€{{ Number(order.total).toFixed(2) }}</span></div>
            <div class="flex justify-between text-sm text-white/60"><span>Paid</span><span class="tabular-nums text-emerald-300">€{{ Number(order.totalPaid).toFixed(2) }}</span></div>
            <div class="flex justify-between text-sm font-medium border-t border-white/10 pt-2">
              <span class="text-white">Remaining</span>
              <span class="tabular-nums" :class="Number(order.remaining) > 0 ? 'text-amber-300' : 'text-emerald-300'">
                €{{ Number(order.remaining).toFixed(2) }}
              </span>
            </div>
          </div>

          <ul v-if="order.payments.length" class="space-y-2 mb-4 max-h-40 overflow-y-auto no-scrollbar">
            <li v-for="p in order.payments" :key="p.id" class="text-xs text-white/50 flex justify-between border-b border-white/5 pb-2">
              <span>{{ formatDate(p.paidAt) }} · {{ p.method }}</span>
              <span class="tabular-nums text-white/70">€{{ Number(p.amount).toFixed(2) }}</span>
            </li>
          </ul>

          <form class="space-y-3 pt-3 border-t border-white/10" @submit.prevent="submitPayment">
            <div class="grid grid-cols-2 gap-2">
              <input v-model.number="paymentForm.amount" type="number" step="0.01" min="0.01" placeholder="Amount" class="input-glass !py-2 text-sm" />
              <select v-model="paymentForm.method" class="select-glass !py-2 text-sm">
                <option value="CASH">Cash</option>
                <option value="CARD">Card</option>
                <option value="BANK">Bank</option>
              </select>
            </div>
            <input v-model="paymentForm.notes" type="text" placeholder="Notes (optional)" class="input-glass !py-2 text-sm" />
            <button type="submit" class="btn-primary w-full !py-2 text-sm" :disabled="addingPayment">
              {{ addingPayment ? "Adding…" : "Add Payment" }}
            </button>
          </form>
        </section>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue"
import { RouterLink } from "vue-router"
import { fetchOpticalOrderDetail, updateOpticalOrderStatus, addOpticalOrderPayment, NEXT_OPTICAL_STATUS } from "../../api/opticalOrders.js"
import { LENS_TYPES } from "../../api/lenses.js"
import OpticalOrderStatusBadge from "../../components/orders/OpticalOrderStatusBadge.vue"
import { useToastStore } from "../../stores/toast.js"

const props = defineProps({ id: { type: String, required: true } })
const toast = useToastStore()

const order = ref(null)
const loading = ref(false)
const updatingStatus = ref(false)
const statusNote = ref("")
const addingPayment = ref(false)

const paymentForm = ref({ amount: null, method: "CASH", notes: "" })

const nextStatuses = computed(() => (order.value ? NEXT_OPTICAL_STATUS[order.value.status] || [] : []))

async function load() {
  loading.value = true
  try {
    order.value = await fetchOpticalOrderDetail(props.id)
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to load optical order.")
  } finally {
    loading.value = false
  }
}

async function advanceStatus(status) {
  updatingStatus.value = true
  try {
    order.value = await updateOpticalOrderStatus(props.id, status, statusNote.value || undefined)
    statusNote.value = ""
    toast.success(`Optical order marked as ${formatStatus(status).toLowerCase()}.`)
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to update status.")
  } finally {
    updatingStatus.value = false
  }
}

async function submitPayment() {
  if (!paymentForm.value.amount || paymentForm.value.amount <= 0) return
  addingPayment.value = true
  try {
    order.value = await addOpticalOrderPayment(props.id, paymentForm.value)
    toast.success("Payment recorded.")
    paymentForm.value = { amount: null, method: "CASH", notes: "" }
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to add payment.")
  } finally {
    addingPayment.value = false
  }
}

function lensTypeLabel(type) {
  return LENS_TYPES.find((t) => t.value === type)?.label || type
}
function formatStatus(s) {
  return s === "IN_PRODUCTION" ? "In Production" : s.charAt(0) + s.slice(1).toLowerCase()
}
function formatDate(iso) {
  return new Date(iso).toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" })
}
function formatDateTime(iso) {
  return new Date(iso).toLocaleString(undefined, { year: "numeric", month: "short", day: "numeric", hour: "2-digit", minute: "2-digit" })
}

onMounted(load)
</script>
