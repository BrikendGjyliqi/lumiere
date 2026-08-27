<template>
  <div v-if="receipt" class="fixed inset-0 z-50 flex items-center justify-center bg-ink-950/80 backdrop-blur-sm px-6 py-8">
    <div class="glass-panel w-full max-w-md flex flex-col max-h-full">
      <div class="flex items-center justify-between p-5 border-b border-white/10 shrink-0">
        <h3 class="text-lg font-semibold text-white flex items-center gap-2">
          <i class="fas fa-circle-check text-emerald-300"></i> Sale Complete
        </h3>
        <button type="button" class="w-8 h-8 rounded-lg flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition" @click="$emit('new-sale')">
          <i class="fas fa-xmark"></i>
        </button>
      </div>

      <div class="overflow-y-auto no-scrollbar p-6">
        <div id="receipt-print" class="receipt-print bg-white text-black rounded-xl p-5 text-sm mx-auto" style="max-width: 320px">
          <p class="text-center font-bold text-base tracking-wide">{{ receipt.storeName }}</p>
          <p class="text-center text-xs text-black/60 mb-3">{{ receipt.storeAddress }}</p>
          <div class="border-t border-dashed border-black/30 my-2"></div>
          <div class="flex justify-between text-xs"><span>Sale #</span><span class="font-semibold">{{ receipt.saleNumber }}</span></div>
          <div class="flex justify-between text-xs"><span>Date</span><span>{{ formatDateTime(receipt.createdAt) }}</span></div>
          <div class="flex justify-between text-xs"><span>Cashier</span><span>{{ receipt.cashierName || "—" }}</span></div>
          <div v-if="receipt.customerName" class="flex justify-between text-xs"><span>Customer</span><span>{{ receipt.customerName }}</span></div>
          <div class="border-t border-dashed border-black/30 my-2"></div>

          <div v-for="item in receipt.items" :key="item.id" class="mb-1.5">
            <p class="font-medium">{{ item.productName }}</p>
            <div class="flex justify-between text-xs text-black/70">
              <span>{{ item.quantity }} x €{{ Number(item.unitPrice).toFixed(2) }}</span>
              <span class="tabular-nums">€{{ Number(item.lineTotal).toFixed(2) }}</span>
            </div>
          </div>

          <div class="border-t border-dashed border-black/30 my-2"></div>
          <div class="flex justify-between text-xs"><span>Subtotal</span><span class="tabular-nums">€{{ Number(receipt.subtotal).toFixed(2) }}</span></div>
          <div v-if="Number(receipt.discount) > 0" class="flex justify-between text-xs"><span>Discount</span><span class="tabular-nums">-€{{ Number(receipt.discount).toFixed(2) }}</span></div>
          <div class="flex justify-between text-xs"><span>VAT</span><span class="tabular-nums">€{{ Number(receipt.vatTotal).toFixed(2) }}</span></div>
          <div class="flex justify-between font-bold text-sm pt-1"><span>TOTAL</span><span class="tabular-nums">€{{ Number(receipt.total).toFixed(2) }}</span></div>

          <div class="border-t border-dashed border-black/30 my-2"></div>
          <div v-for="(p, idx) in receipt.payments" :key="idx" class="flex justify-between text-xs">
            <span>{{ paymentLabel(p.method) }}</span><span class="tabular-nums">€{{ Number(p.amount).toFixed(2) }}</span>
          </div>
          <div v-if="Number(receipt.changeDue) > 0" class="flex justify-between text-xs font-semibold"><span>Change</span><span class="tabular-nums">€{{ Number(receipt.changeDue).toFixed(2) }}</span></div>

          <p class="text-center text-xs text-black/50 mt-4">Thank you for shopping with us!</p>
        </div>
      </div>

      <div class="p-5 border-t border-white/10 shrink-0 grid grid-cols-3 gap-2">
        <button type="button" class="btn-ghost !py-2.5 justify-center flex items-center gap-2 text-sm" @click="print">
          <i class="fas fa-print"></i> Print
        </button>
        <button type="button" class="btn-ghost !py-2.5 justify-center flex items-center gap-2 text-sm" :disabled="downloading" @click="download">
          <i class="fas fa-circle-notch fa-spin" v-if="downloading"></i>
          <i class="fas fa-download" v-else></i> PDF
        </button>
        <button type="button" class="btn-primary !py-2.5 text-sm" @click="$emit('new-sale')">New Sale</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue"
import { downloadReceiptPdf } from "../../api/pos.js"
import { useToastStore } from "../../stores/toast.js"

const props = defineProps({
  receipt: { type: Object, default: null },
})
defineEmits(["new-sale"])

const toast = useToastStore()
const downloading = ref(false)

function print() {
  window.print()
}

async function download() {
  downloading.value = true
  try {
    await downloadReceiptPdf(props.receipt.saleId, props.receipt.saleNumber)
  } catch {
    toast.error("Failed to download receipt PDF.")
  } finally {
    downloading.value = false
  }
}

function paymentLabel(method) {
  return { CASH: "Cash", CARD: "Card", BANK: "Bank" }[method] || method
}

function formatDateTime(iso) {
  return new Date(iso).toLocaleString(undefined, { year: "numeric", month: "short", day: "numeric", hour: "2-digit", minute: "2-digit" })
}
</script>

<style>
@media print {
  body * {
    visibility: hidden;
  }
  #receipt-print,
  #receipt-print * {
    visibility: visible;
  }
  #receipt-print {
    position: fixed;
    inset: 0;
    top: 0;
    left: 0;
    width: 80mm;
    max-width: 80mm;
    margin: 0;
    box-shadow: none;
    border-radius: 0;
  }
  @page {
    size: 80mm auto;
    margin: 4mm;
  }
}
</style>
