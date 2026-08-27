<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="font-display text-2xl font-bold text-white">Optical Orders</h2>
      <span class="text-white/50 text-sm">{{ orders.length }} total</span>
    </div>

    <!-- STATUS TABS -->
    <div class="flex items-center gap-2 overflow-x-auto no-scrollbar mb-6">
      <button
        v-for="tab in statusTabs"
        :key="tab.value"
        type="button"
        class="chip shrink-0"
        :class="{ 'chip-active': activeStatus === tab.value }"
        @click="activeStatus = tab.value"
      >
        {{ tab.label }}
      </button>
    </div>

    <!-- LOADING -->
    <div v-if="loading" class="text-center text-white/40 py-10">
      <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading your optical orders…
    </div>

    <!-- ERROR -->
    <div v-else-if="error" class="glass-panel p-8 rounded-3xl text-center">
      <p class="text-white/70 text-sm mb-4">{{ error }}</p>
      <button type="button" class="btn-glass" @click="loadOrders">Retry</button>
    </div>

    <!-- EMPTY -->
    <div v-else-if="filteredOrders.length === 0" class="glass-panel p-10 rounded-3xl text-center">
      <i class="fas fa-glasses text-2xl text-white/20 mb-3 block"></i>
      <p class="text-white/50 text-sm">
        {{ orders.length === 0 ? "No optical orders yet — your optician will create one when you order frames and lenses." : "No optical orders in this status." }}
      </p>
    </div>

    <!-- LIST -->
    <div v-else class="space-y-4">
      <div
        v-for="order in filteredOrders"
        :key="order.id"
        role="button"
        tabindex="0"
        :aria-expanded="expanded === order.id"
        :aria-label="`Optical order ${order.orderNumber}, ${order.status}, toggle details`"
        class="glass-panel p-5 rounded-3xl cursor-pointer"
        @click="toggleExpand(order.id)"
        @keydown.enter="toggleExpand(order.id)"
        @keydown.space.prevent="toggleExpand(order.id)"
      >
        <div class="flex flex-wrap items-center justify-between gap-3">
          <div class="flex items-center gap-3">
            <p class="text-white font-semibold">#{{ order.orderNumber }}</p>
            <span class="text-white/40 text-sm">{{ formatDate(order.createdAt) }}</span>
          </div>
          <span class="px-3 py-1 rounded-full text-xs font-medium" :class="statusClasses(order.status)">
            {{ statusLabel(order.status) }}
          </span>
        </div>

        <div class="flex items-center justify-between mt-4">
          <div>
            <p class="text-white/80 text-sm">{{ order.frame?.name || "Frame" }}</p>
            <p class="text-gradient-gold font-semibold tabular-nums">€{{ Number(order.total).toFixed(2) }}</p>
          </div>
          <button type="button" class="text-white/50 hover:text-white text-sm transition" @click.stop="toggleExpand(order.id)">
            {{ expanded === order.id ? "Hide details" : "View details" }}
          </button>
        </div>

        <!-- EXPANDED -->
        <Transition name="expand">
          <div v-if="expanded === order.id" class="mt-6 pt-6 border-t border-white/10" @click.stop>
            <div class="space-y-3 mb-6 text-sm">
              <div v-if="order.frame" class="flex items-center justify-between">
                <span class="text-white/80">Frame — {{ order.frame.name }}</span>
                <span class="text-white/60 tabular-nums">€{{ Number(order.frame.sellingPrice).toFixed(2) }}</span>
              </div>
              <div v-if="order.rightLens" class="flex items-center justify-between">
                <span class="text-white/80">Right Lens (OD) — {{ order.rightLens.brand }}</span>
                <span class="text-white/60 tabular-nums">€{{ Number(order.rightLens.sellingPrice).toFixed(2) }}</span>
              </div>
              <div v-if="order.leftLens" class="flex items-center justify-between">
                <span class="text-white/80">Left Lens (OS) — {{ order.leftLens.brand }}</span>
                <span class="text-white/60 tabular-nums">€{{ Number(order.leftLens.sellingPrice).toFixed(2) }}</span>
              </div>
              <div v-for="c in order.coatings" :key="c.id" class="flex items-center justify-between">
                <span class="text-white/80">{{ c.name }}</span>
                <span class="text-white/60 tabular-nums">€{{ Number(c.extraPrice).toFixed(2) }}</span>
              </div>
              <div class="flex items-center justify-between border-t border-white/5 pt-3 text-white/50">
                <span>Paid / Remaining</span>
                <span class="tabular-nums">€{{ Number(order.totalPaid).toFixed(2) }} / €{{ Number(order.remaining).toFixed(2) }}</span>
              </div>
            </div>

            <p v-if="order.status === 'CANCELLED'" class="text-red-300 text-sm">This optical order was cancelled.</p>
            <div v-else class="flex items-center">
              <template v-for="(step, idx) in timelineSteps" :key="step">
                <div class="flex flex-col items-center gap-2 flex-1">
                  <div
                    class="w-3 h-3 rounded-full"
                    :class="idx <= timelineIndex(order.status) ? 'bg-gradient-to-r from-gold-300 to-gold-400' : 'bg-white/15'"
                  ></div>
                  <span class="text-[11px]" :class="idx <= timelineIndex(order.status) ? 'text-white/80' : 'text-white/30'">
                    {{ step }}
                  </span>
                </div>
                <div
                  v-if="idx < timelineSteps.length - 1"
                  class="h-px flex-1 -mt-5"
                  :class="idx < timelineIndex(order.status) ? 'bg-gold-300/60' : 'bg-white/15'"
                ></div>
              </template>
            </div>
          </div>
        </Transition>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue"
import { fetchMyOpticalOrders } from "../../services/opticalOrderApi.js"

const orders = ref([])
const loading = ref(false)
const error = ref("")

const statusTabs = [
  { label: "All", value: "ALL" },
  { label: "Pending", value: "PENDING" },
  { label: "Ordered", value: "ORDERED" },
  { label: "In Production", value: "IN_PRODUCTION" },
  { label: "Ready", value: "READY" },
  { label: "Collected", value: "COLLECTED" },
  { label: "Cancelled", value: "CANCELLED" },
]
const activeStatus = ref("ALL")

const filteredOrders = computed(() =>
  activeStatus.value === "ALL" ? orders.value : orders.value.filter((o) => o.status === activeStatus.value)
)

async function loadOrders() {
  loading.value = true
  error.value = ""
  try {
    orders.value = await fetchMyOpticalOrders()
  } catch (err) {
    error.value = err.message || "Failed to load your optical orders."
  } finally {
    loading.value = false
  }
}

onMounted(loadOrders)

const expanded = ref(null)
function toggleExpand(id) {
  expanded.value = expanded.value === id ? null : id
}

function formatDate(iso) {
  return new Date(iso).toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" })
}

function statusLabel(status) {
  const tab = statusTabs.find((t) => t.value === status)
  return tab ? tab.label : status
}

function statusClasses(status) {
  switch (status) {
    case "PENDING":
      return "bg-white/10 text-white/70 border border-white/20"
    case "ORDERED":
      return "bg-teal-400/15 text-teal-200 border border-teal-400/30"
    case "IN_PRODUCTION":
      return "bg-gold-300/15 text-gold-200 border border-gold-300/30"
    case "READY":
      return "bg-teal-400/15 text-teal-200 border border-teal-400/30"
    case "COLLECTED":
      return "bg-emerald-400/15 text-emerald-300 border border-emerald-400/30"
    case "CANCELLED":
      return "bg-red-400/15 text-red-300 border border-red-400/30"
    default:
      return "bg-white/10 text-white/70 border border-white/20"
  }
}

const timelineSteps = ["Placed", "Ordered", "In Production", "Ready", "Collected"]
function timelineIndex(status) {
  switch (status) {
    case "PENDING":
      return 0
    case "ORDERED":
      return 1
    case "IN_PRODUCTION":
      return 2
    case "READY":
      return 3
    case "COLLECTED":
      return 4
    default:
      return -1
  }
}
</script>

<style scoped>
.expand-enter-active,
.expand-leave-active {
  transition: opacity 0.25s ease;
}
.expand-enter-from,
.expand-leave-to {
  opacity: 0;
}
</style>
