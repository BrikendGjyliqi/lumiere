<template>
  <div v-if="open" class="fixed inset-0 z-50 flex items-center justify-center bg-ink-950/80 backdrop-blur-sm px-6">
    <div class="glass-panel w-full max-w-lg max-h-[80vh] flex flex-col">
      <div class="flex items-center justify-between p-5 border-b border-white/10 shrink-0">
        <h3 class="text-lg font-semibold text-white">Held Sales</h3>
        <button type="button" class="w-8 h-8 rounded-lg flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition" @click="$emit('close')">
          <i class="fas fa-xmark"></i>
        </button>
      </div>

      <div class="overflow-y-auto no-scrollbar p-5 space-y-2">
        <div v-if="loading" class="text-center py-10 text-white/40"><i class="fas fa-circle-notch fa-spin mr-2"></i>Loading…</div>
        <div v-else-if="sales.length === 0" class="text-center py-14 text-white/40">
          <i class="fas fa-pause-circle text-2xl mb-2 block"></i>
          No held sales.
        </div>
        <div v-for="s in sales" :key="s.id" class="glass-panel !bg-white/[0.03] p-4 flex items-center justify-between gap-3">
          <div class="min-w-0">
            <p class="text-sm font-medium text-white">{{ s.saleNumber }}</p>
            <p class="text-xs text-white/40">{{ s.customerName || "Walk-in" }} · {{ s.items.length }} item{{ s.items.length === 1 ? "" : "s" }} · {{ formatTime(s.createdAt) }}</p>
          </div>
          <div class="flex items-center gap-3 shrink-0">
            <span class="text-sm font-semibold text-gold-300 tabular-nums">€{{ Number(s.total).toFixed(2) }}</span>
            <button type="button" class="btn-ghost !py-1.5 !px-4 text-xs" :disabled="resumingId === s.id" @click="resume(s)">
              {{ resumingId === s.id ? "Resuming…" : "Resume" }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from "vue"
import { fetchHeldSales, resumeSale as resumeSaleApi } from "../../api/pos.js"
import { fetchProductById } from "../../api/catalog.js"
import { usePosStore } from "../../stores/pos.js"
import { useToastStore } from "../../stores/toast.js"

const props = defineProps({ open: { type: Boolean, default: false } })
const emit = defineEmits(["close"])

const store = usePosStore()
const toast = useToastStore()

const sales = ref([])
const loading = ref(false)
const resumingId = ref(null)

async function load() {
  loading.value = true
  try {
    sales.value = await fetchHeldSales()
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to load held sales.")
  } finally {
    loading.value = false
  }
}

async function resume(sale) {
  resumingId.value = sale.id
  try {
    const full = await resumeSaleApi(sale.id)
    // Rebuild the cart from current product data — completing re-prices from the live
    // product record too, so the ticket should reflect current price/stock, not the snapshot.
    const cartItems = await Promise.all(
      full.items.map(async (item) => {
        const product = await fetchProductById(item.productId)
        return {
          productId: product.id,
          name: product.name,
          sku: product.sku,
          barcode: product.barcode,
          imageUrl: product.imageUrls?.[0] || null,
          unitPrice: Number(product.sellingPrice),
          vatRate: Number(product.vatRate),
          stockQuantity: product.stockQuantity,
          quantity: item.quantity,
          discount: Number(item.discount) || 0,
        }
      })
    )
    const customer = full.customerId ? { id: full.customerId, name: full.customerName } : null
    store.loadFromHeldSale(full.id, cartItems, customer)
    toast.success(`Resumed ${full.saleNumber}.`)
    emit("close")
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to resume sale.")
  } finally {
    resumingId.value = null
  }
}

function formatTime(iso) {
  return new Date(iso).toLocaleTimeString(undefined, { hour: "2-digit", minute: "2-digit" })
}

watch(
  () => props.open,
  (isOpen) => {
    if (isOpen) load()
  }
)
</script>
