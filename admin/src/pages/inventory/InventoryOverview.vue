<template>
  <div class="space-y-6">
    <!-- KPI ROW -->
    <div class="grid grid-cols-2 lg:grid-cols-5 gap-4">
      <div class="glass-panel p-5">
        <p class="text-xs uppercase tracking-wide text-white/40">Total Products</p>
        <p class="text-2xl font-bold text-white mt-2 tabular-nums">{{ summary?.totalProducts ?? "—" }}</p>
      </div>
      <div class="glass-panel p-5">
        <p class="text-xs uppercase tracking-wide text-white/40">In Stock</p>
        <p class="text-2xl font-bold text-emerald-300 mt-2 tabular-nums">{{ summary?.inStock ?? "—" }}</p>
      </div>
      <div class="glass-panel p-5">
        <p class="text-xs uppercase tracking-wide text-white/40">Low Stock</p>
        <p class="text-2xl font-bold text-amber-300 mt-2 tabular-nums">{{ summary?.lowStock ?? "—" }}</p>
      </div>
      <div class="glass-panel p-5">
        <p class="text-xs uppercase tracking-wide text-white/40">Out of Stock</p>
        <p class="text-2xl font-bold text-red-300 mt-2 tabular-nums">{{ summary?.outOfStock ?? "—" }}</p>
      </div>
      <div class="glass-panel p-5 col-span-2 lg:col-span-1">
        <p class="text-xs uppercase tracking-wide text-white/40">Inventory Value</p>
        <p class="text-2xl font-bold text-gold-300 mt-2 tabular-nums">
          €{{ Number(summary?.inventoryValue ?? 0).toFixed(2) }}
        </p>
      </div>
    </div>

    <!-- TABS -->
    <div class="flex items-center gap-6 border-b border-white/10">
      <button
        v-for="t in tabs"
        :key="t.key"
        type="button"
        class="relative pb-3 text-sm font-medium transition"
        :class="activeTab === t.key ? 'text-white' : 'text-white/50 hover:text-white/80'"
        @click="activeTab = t.key"
      >
        {{ t.label }}
        <span v-if="activeTab === t.key" class="absolute left-0 -bottom-px h-0.5 w-full bg-gradient-to-r from-gold-300 to-gold-400"></span>
      </button>
    </div>

    <!-- LOW STOCK TAB -->
    <div v-if="activeTab === 'low-stock'" class="glass-panel overflow-hidden">
      <div class="overflow-x-auto">
        <table class="admin-table">
          <thead>
            <tr>
              <th></th>
              <th>Product</th>
              <th>Category</th>
              <th>Stock</th>
              <th>Min Stock</th>
              <th class="text-right">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loadingLowStock">
              <td colspan="6" class="text-center py-10 text-white/40"><i class="fas fa-circle-notch fa-spin mr-2"></i>Loading…</td>
            </tr>
            <tr v-else-if="lowStockProducts.length === 0">
              <td colspan="6" class="text-center py-14 text-white/40">
                <i class="fas fa-circle-check text-2xl mb-3 block text-emerald-300/60"></i>
                Nothing is low on stock right now.
              </td>
            </tr>
            <tr v-for="p in lowStockProducts" :key="p.id">
              <td class="w-14">
                <img v-if="p.imageUrl" :src="p.imageUrl" class="w-10 h-10 rounded-lg object-cover border border-white/10" />
                <div v-else class="w-10 h-10 rounded-lg bg-white/5 border border-white/10 flex items-center justify-center">
                  <i class="fas fa-image text-white/20 text-xs"></i>
                </div>
              </td>
              <td class="font-medium text-white">{{ p.name }}</td>
              <td class="text-white/60">{{ p.categoryName || "—" }}</td>
              <td>
                <span :class="p.stockQuantity === 0 ? 'text-red-300' : 'text-amber-300'">{{ p.stockQuantity }}</span>
              </td>
              <td class="text-white/50">{{ p.minStock }}</td>
              <td class="text-right">
                <button class="btn-ghost !px-4 !py-1.5 text-sm" @click="openAdjustModal(p)">
                  <i class="fas fa-boxes-stacked mr-1.5"></i> Adjust Stock
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- ALL MOVEMENTS TAB -->
    <div v-else class="glass-panel overflow-hidden">
      <div class="overflow-x-auto">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Date</th>
              <th>Product</th>
              <th>Type</th>
              <th>Change</th>
              <th>Reason</th>
              <th>Performed By</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loadingMovements">
              <td colspan="6" class="text-center py-10 text-white/40"><i class="fas fa-circle-notch fa-spin mr-2"></i>Loading…</td>
            </tr>
            <tr v-else-if="movements.length === 0">
              <td colspan="6" class="text-center py-14 text-white/40">No stock movements yet.</td>
            </tr>
            <tr v-for="m in movements" :key="m.id">
              <td class="text-white/60 whitespace-nowrap">{{ formatDate(m.createdAt) }}</td>
              <td class="text-white">{{ m.productName }}</td>
              <td><MovementTypeBadge :type="m.type" /></td>
              <td>
                <span :class="m.quantityChange >= 0 ? 'text-emerald-300' : 'text-red-300'" class="tabular-nums font-medium">
                  {{ m.quantityChange >= 0 ? "+" : "" }}{{ m.quantityChange }}
                </span>
              </td>
              <td class="text-white/60 max-w-xs truncate">{{ m.reason || "—" }}</td>
              <td class="text-white/50">{{ m.performedByEmail || "—" }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-if="movementsTotalPages > 1" class="flex items-center justify-between px-4 py-3 border-t border-white/10">
        <p class="text-xs text-white/40">Page {{ movementsPage + 1 }} of {{ movementsTotalPages }}</p>
        <div class="flex gap-2">
          <button class="btn-ghost !px-4 !py-1.5 text-sm" :disabled="movementsPage === 0" @click="goToMovementsPage(movementsPage - 1)">
            <i class="fas fa-chevron-left"></i>
          </button>
          <button
            class="btn-ghost !px-4 !py-1.5 text-sm"
            :disabled="movementsPage + 1 >= movementsTotalPages"
            @click="goToMovementsPage(movementsPage + 1)"
          >
            <i class="fas fa-chevron-right"></i>
          </button>
        </div>
      </div>
    </div>

    <StockAdjustModal :open="adjustModalOpen" :product="adjustTarget" @close="adjustModalOpen = false" @adjusted="onAdjusted" />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from "vue"
import { fetchInventorySummary, fetchLowStockProducts, fetchMovements } from "../../api/inventory.js"
import StockAdjustModal from "../../components/inventory/StockAdjustModal.vue"
import MovementTypeBadge from "../../components/inventory/MovementTypeBadge.vue"

const tabs = [
  { key: "low-stock", label: "Low Stock" },
  { key: "movements", label: "All Movements" },
]
const activeTab = ref("low-stock")

const summary = ref(null)
const lowStockProducts = ref([])
const loadingLowStock = ref(false)

const movements = ref([])
const loadingMovements = ref(false)
const movementsPage = ref(0)
const movementsTotalPages = ref(0)

const adjustModalOpen = ref(false)
const adjustTarget = ref(null)

async function loadSummary() {
  summary.value = await fetchInventorySummary().catch(() => null)
}

async function loadLowStock() {
  loadingLowStock.value = true
  try {
    lowStockProducts.value = await fetchLowStockProducts()
  } finally {
    loadingLowStock.value = false
  }
}

async function loadMovements() {
  loadingMovements.value = true
  try {
    const data = await fetchMovements({ page: movementsPage.value, size: 20 })
    movements.value = data.items
    movementsTotalPages.value = data.totalPages
  } finally {
    loadingMovements.value = false
  }
}

function goToMovementsPage(page) {
  movementsPage.value = page
  loadMovements()
}

function openAdjustModal(product) {
  adjustTarget.value = product
  adjustModalOpen.value = true
}

async function onAdjusted() {
  adjustModalOpen.value = false
  await Promise.all([loadSummary(), loadLowStock(), loadMovements()])
}

function formatDate(iso) {
  return new Date(iso).toLocaleString(undefined, {
    year: "numeric",
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  })
}

watch(activeTab, (tab) => {
  if (tab === "movements" && movements.value.length === 0) {
    loadMovements()
  }
})

onMounted(() => {
  loadSummary()
  loadLowStock()
})
</script>
