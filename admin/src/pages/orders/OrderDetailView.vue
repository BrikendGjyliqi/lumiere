<template>
  <div class="max-w-5xl">
    <div class="flex items-center gap-3 mb-6">
      <RouterLink :to="{ name: 'orders' }" class="w-9 h-9 rounded-xl flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition">
        <i class="fas fa-arrow-left"></i>
      </RouterLink>
      <h3 class="text-lg font-semibold text-white">Order Detail</h3>
    </div>

    <div v-if="loading" class="glass-panel p-10 text-center text-white/40">
      <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading order…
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
            <OrderStatusBadge :status="order.status" />
          </div>
          <div class="text-sm text-white/70">
            <p class="text-white font-medium">{{ order.customerName }}</p>
            <p class="text-white/50">{{ order.customerEmail }}</p>
          </div>
        </section>

        <!-- ITEMS -->
        <section class="glass-panel overflow-hidden">
          <table class="admin-table">
            <thead>
              <tr>
                <th>Product</th>
                <th>Unit Price</th>
                <th>Qty</th>
                <th class="text-right">Line Total</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in order.items" :key="item.productId || item.productName">
                <td class="text-white">
                  <div class="flex items-center gap-3">
                    <img v-if="item.imageUrl" :src="item.imageUrl" :alt="item.productName" class="w-10 h-10 rounded-lg object-cover border border-white/10 shrink-0" />
                    <div v-else class="w-10 h-10 rounded-lg bg-white/5 border border-white/10 flex items-center justify-center text-white/20 shrink-0"><i class="fas fa-glasses text-xs"></i></div>
                    <span>{{ item.productName }}</span>
                  </div>
                </td>
                <td class="tabular-nums text-white/60">€{{ Number(item.unitPrice).toFixed(2) }}</td>
                <td class="tabular-nums text-white/60">{{ item.quantity }}</td>
                <td class="tabular-nums text-right text-white">€{{ Number(item.lineTotal).toFixed(2) }}</td>
              </tr>
            </tbody>
          </table>
          <div class="p-5 space-y-2 text-sm border-t border-white/10">
            <div class="flex justify-between text-white/60"><span>Subtotal</span><span class="tabular-nums">€{{ Number(order.subtotal).toFixed(2) }}</span></div>
            <div class="flex justify-between text-white/60"><span>VAT</span><span class="tabular-nums">€{{ Number(order.vatTotal).toFixed(2) }}</span></div>
            <div class="flex justify-between text-white/60"><span>Shipping</span><span class="tabular-nums">€{{ Number(order.shippingFee).toFixed(2) }}</span></div>
            <div v-if="Number(order.discount) > 0" class="flex justify-between text-white/60"><span>Discount</span><span class="tabular-nums">-€{{ Number(order.discount).toFixed(2) }}</span></div>
            <div class="flex justify-between text-white font-semibold text-base pt-2 border-t border-white/10">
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
                  <OrderStatusBadge :status="h.status" />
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
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-3">Shipping Address</h4>
          <div v-if="order.shippingAddress" class="text-sm text-white/70 space-y-0.5">
            <p class="text-white">{{ order.shippingAddress.fullName }}</p>
            <p>{{ order.shippingAddress.street }}</p>
            <p>{{ order.shippingAddress.city }} {{ order.shippingAddress.postalCode }}</p>
            <p>{{ order.shippingAddress.country }}</p>
            <p class="text-white/40 mt-1">{{ order.shippingAddress.phone }}</p>
          </div>
          <p v-else class="text-white/40 text-sm">No address on file.</p>
          <div v-if="order.notes" class="mt-4 pt-4 border-t border-white/10">
            <p class="text-xs text-white/40 uppercase tracking-wide mb-1">Notes</p>
            <p class="text-sm text-white/60">{{ order.notes }}</p>
          </div>
        </section>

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
import { fetchOrderDetail, updateOrderStatus, addPayment, NEXT_STATUS } from "../../api/orders.js"
import OrderStatusBadge from "../../components/orders/OrderStatusBadge.vue"
import { useToastStore } from "../../stores/toast.js"

const props = defineProps({ id: { type: String, required: true } })
const toast = useToastStore()

const order = ref(null)
const loading = ref(false)
const updatingStatus = ref(false)
const statusNote = ref("")
const addingPayment = ref(false)

const paymentForm = ref({ amount: null, method: "CASH", notes: "" })

const nextStatuses = computed(() => (order.value ? NEXT_STATUS[order.value.status] || [] : []))

async function load() {
  loading.value = true
  try {
    order.value = await fetchOrderDetail(props.id)
  } catch (err) {
    toast.show({ type: "error", message: err.response?.data?.message || "Failed to load order." })
  } finally {
    loading.value = false
  }
}

async function advanceStatus(status) {
  updatingStatus.value = true
  try {
    order.value = await updateOrderStatus(props.id, status, statusNote.value || undefined)
    statusNote.value = ""
    toast.success(`Order marked as ${status.toLowerCase()}.`)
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
    order.value = await addPayment(props.id, paymentForm.value)
    toast.success("Payment recorded.")
    paymentForm.value = { amount: null, method: "CASH", notes: "" }
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to add payment.")
  } finally {
    addingPayment.value = false
  }
}

function formatStatus(s) {
  return s.charAt(0) + s.slice(1).toLowerCase()
}
function formatDate(iso) {
  return new Date(iso).toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" })
}
function formatDateTime(iso) {
  return new Date(iso).toLocaleString(undefined, { year: "numeric", month: "short", day: "numeric", hour: "2-digit", minute: "2-digit" })
}

onMounted(load)
</script>
