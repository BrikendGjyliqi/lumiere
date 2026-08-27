<template>
  <div class="h-screen flex flex-col bg-ink-950">
    <!-- HEADER -->
    <header class="h-16 shrink-0 border-b border-white/10 bg-ink-900/60 backdrop-blur-xl flex items-center justify-between px-6">
      <div class="flex items-center gap-3">
        <RouterLink :to="{ name: 'dashboard' }" class="w-9 h-9 rounded-xl flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition" title="Exit POS">
          <i class="fas fa-arrow-left"></i>
        </RouterLink>
        <div>
          <p class="font-display text-sm tracking-[0.25em] text-gold-300 uppercase leading-none">Lumière POS</p>
          <p class="text-xs text-white/40 mt-0.5">{{ authStore.user?.firstName }} {{ authStore.user?.lastName }}</p>
        </div>
      </div>

      <div class="flex items-center gap-3">
        <button type="button" class="btn-ghost !py-2 text-sm flex items-center gap-2" @click="paletteOpen = true">
          <i class="fas fa-terminal"></i> <span class="hidden sm:inline">Commands</span>
          <kbd class="text-[10px] text-white/40 border border-white/15 rounded px-1.5 py-0.5">Ctrl K</kbd>
        </button>
        <button type="button" class="btn-ghost !py-2 text-sm flex items-center gap-2" @click="heldOpen = true">
          <i class="fas fa-pause-circle"></i> Held ({{ heldCount }})
        </button>
      </div>
    </header>

    <!-- SHORTCUT HINTS -->
    <div v-if="showHints" class="shrink-0 bg-gold-300/10 border-b border-gold-300/20 px-6 py-2 flex items-center justify-between text-xs text-gold-100">
      <div class="flex flex-wrap items-center gap-4">
        <span><kbd class="hint-key">F2</kbd> Search</span>
        <span><kbd class="hint-key">F4</kbd> Payment</span>
        <span><kbd class="hint-key">F5</kbd> Hold Sale</span>
        <span><kbd class="hint-key">Esc</kbd> Close</span>
        <span><kbd class="hint-key">Ctrl K</kbd> Commands</span>
      </div>
      <button type="button" class="text-gold-100/60 hover:text-gold-100 transition" @click="dismissHints">
        <i class="fas fa-xmark"></i>
      </button>
    </div>

    <!-- BODY -->
    <main class="flex-1 min-h-0 grid grid-cols-1 lg:grid-cols-[1fr_400px] gap-4 p-4">
      <section class="min-h-0">
        <ProductSearchGrid ref="searchGrid" @add="addProduct" />
      </section>
      <aside class="min-h-0">
        <SaleTicket ref="saleTicket" @completed="onCompleted" @held="onHeld" />
      </aside>
    </main>

    <ReceiptModal :receipt="receipt" @new-sale="onNewSale" />
    <HeldSalesModal :open="heldOpen" @close="onHeldModalClose" />
    <CommandPalette
      :open="paletteOpen"
      @close="paletteOpen = false"
      @new-sale="onNewSale"
      @find-product="focusSearch"
      @held-sales="heldOpen = true"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from "vue"
import { RouterLink } from "vue-router"
import { useAuthStore } from "../../stores/auth.js"
import { usePosStore } from "../../stores/pos.js"
import { useToastStore } from "../../stores/toast.js"
import { fetchHeldSales, fetchReceipt } from "../../api/pos.js"
import ProductSearchGrid from "../../components/pos/ProductSearchGrid.vue"
import SaleTicket from "../../components/pos/SaleTicket.vue"
import ReceiptModal from "../../components/pos/ReceiptModal.vue"
import HeldSalesModal from "../../components/pos/HeldSalesModal.vue"
import CommandPalette from "../../components/pos/CommandPalette.vue"

const HINTS_DISMISSED_KEY = "lumiere_pos_hints_dismissed"

const authStore = useAuthStore()
const store = usePosStore()
const toast = useToastStore()

const searchGrid = ref(null)
const saleTicket = ref(null)
const receipt = ref(null)
const heldOpen = ref(false)
const paletteOpen = ref(false)
const heldCount = ref(0)
const showHints = ref(localStorage.getItem(HINTS_DISMISSED_KEY) !== "1")

function dismissHints() {
  showHints.value = false
  localStorage.setItem(HINTS_DISMISSED_KEY, "1")
}

function addProduct(product) {
  store.addProduct(product, 1)
}

function focusSearch() {
  searchGrid.value?.focus()
}

async function refreshHeldCount() {
  try {
    heldCount.value = (await fetchHeldSales()).length
  } catch {
    // non-critical
  }
}

async function onCompleted(sale) {
  toast.success(`Sale ${sale.saleNumber} completed.`)
  try {
    receipt.value = await fetchReceipt(sale.id)
  } catch {
    toast.error("Sale completed, but the receipt could not be loaded.")
  }
  refreshHeldCount()
}

function onHeld() {
  refreshHeldCount()
}

function onHeldModalClose() {
  heldOpen.value = false
  refreshHeldCount()
}

function onNewSale() {
  receipt.value = null
  store.reset()
  focusSearch()
}

function onKeydown(e) {
  if (e.key === "F2") {
    e.preventDefault()
    focusSearch()
  } else if (e.key === "F4") {
    e.preventDefault()
    saleTicket.value?.focusPayment()
  } else if (e.key === "F5") {
    e.preventDefault()
    saleTicket.value?.triggerHold()
  } else if (e.key === "Escape") {
    if (receipt.value) receipt.value = null
    else if (heldOpen.value) onHeldModalClose()
    else if (paletteOpen.value) paletteOpen.value = false
  } else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
    e.preventDefault()
    paletteOpen.value = true
  }
}

onMounted(() => {
  document.addEventListener("keydown", onKeydown)
  refreshHeldCount()
})
onBeforeUnmount(() => document.removeEventListener("keydown", onKeydown))
</script>

<style scoped>
.hint-key {
  @apply px-1.5 py-0.5 rounded bg-white/10 text-white/80 font-mono text-[10px];
}
</style>
