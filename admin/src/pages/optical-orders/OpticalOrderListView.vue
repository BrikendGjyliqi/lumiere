<template>
  <div class="space-y-5">
    <div class="flex flex-wrap items-center gap-3 justify-between">
      <div class="flex flex-wrap items-center gap-3 flex-1 min-w-[240px]">
        <div class="relative w-full max-w-xs">
          <i class="fas fa-magnifying-glass absolute left-4 top-1/2 -translate-y-1/2 text-white/30 text-sm"></i>
          <input v-model="q" type="text" placeholder="Order # or customer email…" class="input-glass pl-10" @input="onSearchInput" />
        </div>

        <select v-model="status" class="select-glass w-48" @change="reload">
          <option value="">All statuses</option>
          <option v-for="s in OPTICAL_ORDER_STATUSES" :key="s" :value="s">{{ formatStatus(s) }}</option>
        </select>
      </div>

      <RouterLink :to="{ name: 'optical-order-new' }" class="btn-primary flex items-center gap-2 whitespace-nowrap">
        <i class="fas fa-plus"></i> New Optical Order
      </RouterLink>
    </div>

    <div class="glass-panel overflow-hidden">
      <div class="overflow-x-auto">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Order #</th>
              <th>Customer</th>
              <th>Frame</th>
              <th>Date</th>
              <th>Total</th>
              <th>Payment</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading">
              <td colspan="8" class="text-center py-10 text-white/40"><i class="fas fa-circle-notch fa-spin mr-2"></i>Loading optical orders…</td>
            </tr>
            <tr v-else-if="orders.length === 0">
              <td colspan="8" class="text-center py-14 text-white/40">No optical orders yet.</td>
            </tr>
            <tr
              v-for="o in orders"
              :key="o.id"
              class="cursor-pointer"
              @click="$router.push({ name: 'optical-order-detail', params: { id: o.id } })"
            >
              <td class="font-medium text-white">{{ o.orderNumber }}</td>
              <td class="text-white/70">
                <div>{{ o.customerName || "—" }}</div>
                <div class="text-xs text-white/40">{{ o.customerEmail }}</div>
              </td>
              <td class="text-white/60">{{ o.frameName || "—" }}</td>
              <td class="text-white/60 whitespace-nowrap">{{ formatDate(o.createdAt) }}</td>
              <td class="tabular-nums">€{{ Number(o.total).toFixed(2) }}</td>
              <td><span :class="paymentClass(o)">{{ paymentLabel(o) }}</span></td>
              <td><OpticalOrderStatusBadge :status="o.status" /></td>
              <td class="text-right text-white/30"><i class="fas fa-chevron-right text-xs"></i></td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-if="totalPages > 1" class="flex items-center justify-between px-4 py-3 border-t border-white/10">
        <p class="text-xs text-white/40">Page {{ page + 1 }} of {{ totalPages }} · {{ totalItems }} optical orders</p>
        <div class="flex gap-2">
          <button class="btn-ghost !px-4 !py-1.5 text-sm" :disabled="page === 0" @click="goToPage(page - 1)">
            <i class="fas fa-chevron-left"></i>
          </button>
          <button class="btn-ghost !px-4 !py-1.5 text-sm" :disabled="page + 1 >= totalPages" @click="goToPage(page + 1)">
            <i class="fas fa-chevron-right"></i>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { RouterLink } from "vue-router"
import { fetchOpticalOrders, OPTICAL_ORDER_STATUSES } from "../../api/opticalOrders.js"
import OpticalOrderStatusBadge from "../../components/orders/OpticalOrderStatusBadge.vue"

const orders = ref([])
const loading = ref(false)
const q = ref("")
const status = ref("")
const page = ref(0)
const totalPages = ref(0)
const totalItems = ref(0)

let searchTimeout = null

async function load() {
  loading.value = true
  try {
    const data = await fetchOpticalOrders({ status: status.value || undefined, q: q.value || undefined, page: page.value, size: 20 })
    orders.value = data.items
    totalPages.value = data.totalPages
    totalItems.value = data.totalItems
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 0
  load()
}

function onSearchInput() {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(reload, 300)
}

function goToPage(p) {
  page.value = p
  load()
}

function formatStatus(s) {
  return s === "IN_PRODUCTION" ? "In Production" : s.charAt(0) + s.slice(1).toLowerCase()
}

function formatDate(iso) {
  return new Date(iso).toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" })
}

function paymentLabel(o) {
  const paid = Number(o.totalPaid || 0)
  const total = Number(o.total || 0)
  if (paid <= 0) return "Unpaid"
  if (paid >= total) return "Paid"
  return "Partial"
}

function paymentClass(o) {
  const label = paymentLabel(o)
  if (label === "Paid") return "text-emerald-300 text-xs"
  if (label === "Partial") return "text-amber-300 text-xs"
  return "text-white/40 text-xs"
}

onMounted(load)
</script>
