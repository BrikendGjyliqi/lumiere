<template>
  <div class="space-y-6">
    <!-- KPI ROW -->
    <div class="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-5 gap-4">
      <KpiCard label="Today's Revenue" :value="summary?.todayRevenue ?? 0" :previous="summary?.todayRevenuePrevious" format="currency" accent="gold" />
      <KpiCard label="Monthly Revenue" :value="summary?.monthRevenue ?? 0" :previous="summary?.monthRevenuePrevious" format="currency" accent="gold" />
      <KpiCard label="Orders Today" :value="summary?.ordersToday ?? 0" :previous="summary?.ordersTodayPrevious" accent="white" />
      <KpiCard label="Pending Orders" :value="summary?.pendingOrders ?? 0" accent="amber" />
      <KpiCard label="Gross Profit (Month)" :value="summary?.grossProfitMonth ?? 0" :previous="summary?.grossProfitMonthPrevious" format="currency" accent="emerald" />
      <KpiCard label="Low Stock" :value="summary?.lowStockCount ?? 0" accent="amber" />
      <KpiCard label="Out of Stock" :value="summary?.outOfStockCount ?? 0" accent="red" />
      <KpiCard label="Customers" :value="summary?.customerCount ?? 0" :previous="summary?.customerCountPrevious" accent="teal" />
      <KpiCard label="Outstanding Payments" :value="summary?.outstandingPayments ?? 0" format="currency" accent="amber" />
    </div>

    <!-- DATE RANGE -->
    <div class="flex flex-wrap items-center justify-between gap-3">
      <div class="flex items-center gap-2 overflow-x-auto no-scrollbar">
        <button
          v-for="p in presets"
          :key="p.key"
          type="button"
          class="chip shrink-0"
          :class="{ 'chip-active': preset === p.key }"
          @click="selectPreset(p.key)"
        >
          {{ p.label }}
        </button>
        <div v-if="preset === 'custom'" class="flex items-center gap-2 ml-1">
          <input v-model="customFrom" type="date" class="input-glass !py-1.5 !px-3 text-sm w-36" @change="loadCharts" />
          <span class="text-white/30 text-sm">–</span>
          <input v-model="customTo" type="date" class="input-glass !py-1.5 !px-3 text-sm w-36" @change="loadCharts" />
        </div>
      </div>

      <div class="flex items-center gap-2">
        <button type="button" class="btn-ghost !py-2 text-sm" @click="exportOrders">
          <i class="fas fa-file-csv mr-1.5"></i> Export Orders
        </button>
        <button type="button" class="btn-ghost !py-2 text-sm" @click="exportInventory">
          <i class="fas fa-file-csv mr-1.5"></i> Export Inventory
        </button>
      </div>
    </div>

    <!-- CHARTS + ACTIVITY -->
    <div class="grid lg:grid-cols-[1fr_340px] gap-6">
      <div class="grid md:grid-cols-2 gap-6">
        <!-- REVENUE OVER TIME -->
        <section class="glass-panel p-5 md:col-span-2">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">Revenue Over Time</h4>
          <div class="h-64">
            <div v-if="loadingCharts" class="h-full flex items-center justify-center text-white/30 text-sm">
              <i class="fas fa-circle-notch fa-spin"></i>
            </div>
            <div v-else-if="revenueSeries.length === 0" class="h-full flex items-center justify-center text-white/30 text-sm">
              No revenue in this period.
            </div>
            <Line v-else :data="revenueChartData" :options="revenueChartOptions" />
          </div>
        </section>

        <!-- SALES BY CATEGORY -->
        <section class="glass-panel p-5">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">Sales by Category</h4>
          <p class="text-[11px] text-white/30 -mt-3 mb-4">Pre-VAT product revenue.</p>
          <div class="h-56">
            <div v-if="salesByCategory.length === 0" class="h-full flex items-center justify-center text-white/30 text-sm">No sales yet.</div>
            <Doughnut v-else :data="categoryChartData" :options="donutOptions" />
          </div>
        </section>

        <!-- SALES BY PAYMENT METHOD -->
        <section class="glass-panel p-5">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">Sales by Payment Method</h4>
          <div class="h-56">
            <div v-if="salesByPaymentMethod.length === 0" class="h-full flex items-center justify-center text-white/30 text-sm">No payments yet.</div>
            <Doughnut v-else :data="paymentMethodChartData" :options="donutOptions" />
          </div>
        </section>

        <!-- TOP PRODUCTS -->
        <section class="glass-panel p-5 md:col-span-2">
          <div class="flex items-center justify-between mb-4">
            <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide">Top Products</h4>
            <div class="flex gap-2">
              <button type="button" class="chip !py-1 !px-3 text-xs" :class="{ 'chip-active': topProductsBy === 'revenue' }" @click="setTopProductsBy('revenue')">
                By Revenue
              </button>
              <button type="button" class="chip !py-1 !px-3 text-xs" :class="{ 'chip-active': topProductsBy === 'quantity' }" @click="setTopProductsBy('quantity')">
                By Quantity
              </button>
            </div>
          </div>
          <div class="h-64">
            <div v-if="topProducts.length === 0" class="h-full flex items-center justify-center text-white/30 text-sm">No sales yet.</div>
            <Bar v-else :data="topProductsChartData" :options="topProductsChartOptions" />
          </div>
        </section>
      </div>

      <ActivityFeed />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from "vue"
import { Line, Doughnut, Bar } from "vue-chartjs"
import KpiCard from "../components/dashboard/KpiCard.vue"
import ActivityFeed from "../components/dashboard/ActivityFeed.vue"
import {
  fetchDashboardSummary,
  fetchRevenueSeries,
  fetchTopProducts,
  fetchSalesByCategory,
  fetchSalesByPaymentMethod,
  ordersExportUrl,
  inventoryExportUrl,
  downloadCsv,
} from "../api/reports.js"
import { COLORS, PALETTE, axisChartOptions, donutChartOptions, goldAreaGradient } from "../charts/theme.js"

const summary = ref(null)

const presets = [
  { key: "today", label: "Today" },
  { key: "7d", label: "7 Days" },
  { key: "30d", label: "30 Days" },
  { key: "month", label: "This Month" },
  { key: "custom", label: "Custom" },
]
const preset = ref("30d")
const customFrom = ref(toDateInput(daysAgo(29)))
const customTo = ref(toDateInput(new Date()))

function toDateInput(date) {
  return date.toISOString().slice(0, 10)
}
function daysAgo(n) {
  const d = new Date()
  d.setDate(d.getDate() - n)
  return d
}

const range = computed(() => {
  const today = toDateInput(new Date())
  switch (preset.value) {
    case "today":
      return { from: today, to: today }
    case "7d":
      return { from: toDateInput(daysAgo(6)), to: today }
    case "month": {
      const first = new Date()
      first.setDate(1)
      return { from: toDateInput(first), to: today }
    }
    case "custom":
      return { from: customFrom.value, to: customTo.value }
    case "30d":
    default:
      return { from: toDateInput(daysAgo(29)), to: today }
  }
})

function selectPreset(key) {
  preset.value = key
}

const loadingCharts = ref(false)
const revenueSeries = ref([])
const salesByCategory = ref([])
const salesByPaymentMethod = ref([])
const topProducts = ref([])
const topProductsBy = ref("revenue")

async function loadCharts() {
  loadingCharts.value = true
  try {
    const { from, to } = range.value
    const [revenue, categories, paymentMethods, products] = await Promise.all([
      fetchRevenueSeries(from, to, "day"),
      fetchSalesByCategory(from, to),
      fetchSalesByPaymentMethod(from, to),
      fetchTopProducts(from, to, 5, topProductsBy.value),
    ])
    revenueSeries.value = revenue
    salesByCategory.value = categories
    salesByPaymentMethod.value = paymentMethods
    topProducts.value = products
  } finally {
    loadingCharts.value = false
  }
}

async function setTopProductsBy(by) {
  topProductsBy.value = by
  const { from, to } = range.value
  topProducts.value = await fetchTopProducts(from, to, 5, by)
}

watch(range, loadCharts)

async function exportOrders() {
  const { from, to } = range.value
  await downloadCsv(ordersExportUrl(from, to), `orders-${from}-to-${to}.csv`)
}

async function exportInventory() {
  await downloadCsv(inventoryExportUrl(), "inventory.csv")
}

// --- Chart data/options ---

const revenueChartData = computed(() => ({
  labels: revenueSeries.value.map((p) => p.date),
  datasets: [
    {
      label: "Revenue",
      data: revenueSeries.value.map((p) => Number(p.revenue)),
      borderColor: COLORS.gold,
      backgroundColor: (context) => goldAreaGradient(context.chart.ctx, context.chart.height),
      fill: true,
      tension: 0.35,
      // A visible dot even with sparse data (as few as one day) — with radius 0 a single
      // point renders nothing at all, since there's no second point to draw a line to.
      pointRadius: revenueSeries.value.length > 14 ? 0 : 3,
      pointBackgroundColor: COLORS.gold,
      pointBorderColor: "#0a0d14",
      pointHoverRadius: 5,
      pointHoverBackgroundColor: COLORS.gold,
      borderWidth: 2,
    },
  ],
}))

const revenueChartOptions = axisChartOptions({
  plugins: {
    legend: { display: false },
    tooltip: {
      callbacks: { label: (ctx) => `€${Number(ctx.parsed.y).toFixed(2)}` },
    },
  },
})

const donutOptions = donutChartOptions()

const categoryChartData = computed(() => ({
  labels: salesByCategory.value.map((c) => c.name),
  datasets: [{ data: salesByCategory.value.map((c) => Number(c.revenue)), backgroundColor: PALETTE, borderWidth: 0 }],
}))

const paymentMethodChartData = computed(() => ({
  labels: salesByPaymentMethod.value.map((p) => formatMethod(p.name)),
  datasets: [{ data: salesByPaymentMethod.value.map((p) => Number(p.revenue)), backgroundColor: PALETTE, borderWidth: 0 }],
}))

function formatMethod(m) {
  if (!m) return "Unknown"
  return m.charAt(0) + m.slice(1).toLowerCase()
}

const topProductsChartData = computed(() => ({
  labels: topProducts.value.map((p) => p.productName),
  datasets: [
    {
      label: topProductsBy.value === "revenue" ? "Revenue (€)" : "Units sold",
      data: topProducts.value.map((p) => (topProductsBy.value === "revenue" ? Number(p.revenue) : Number(p.quantity))),
      backgroundColor: COLORS.gold,
      borderRadius: 6,
      maxBarThickness: 28,
    },
  ],
}))

const topProductsChartOptions = axisChartOptions({
  indexAxis: "y",
  plugins: {
    legend: { display: false },
    tooltip: {
      callbacks: {
        label: (ctx) => (topProductsBy.value === "revenue" ? `€${Number(ctx.parsed.x).toFixed(2)}` : `${ctx.parsed.x} units`),
      },
    },
  },
})

onMounted(async () => {
  summary.value = await fetchDashboardSummary()
  await loadCharts()
})
</script>
