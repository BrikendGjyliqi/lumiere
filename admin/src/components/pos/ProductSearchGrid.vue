<template>
  <div class="flex flex-col h-full min-h-0">
    <div class="relative mb-4 shrink-0">
      <i class="fas fa-barcode absolute left-4 top-1/2 -translate-y-1/2 text-white/30"></i>
      <input
        ref="searchInput"
        v-model="query"
        type="text"
        placeholder="Scan barcode or search products by name… (F2)"
        class="input-glass pl-11 !py-3.5 text-base"
        @input="onInput"
        @keydown.enter.prevent="onEnter"
      />
      <i v-if="loading" class="fas fa-circle-notch fa-spin absolute right-4 top-1/2 -translate-y-1/2 text-white/40"></i>
    </div>

    <div class="flex-1 min-h-0 overflow-y-auto no-scrollbar">
      <div v-if="error" class="text-center py-10 text-red-300 text-sm">{{ error }}</div>

      <div v-else-if="!loading && results.length === 0 && query" class="text-center py-16 text-white/40">
        <i class="fas fa-magnifying-glass text-2xl mb-3 block"></i>
        No products match "{{ query }}".
      </div>

      <div v-else-if="!query" class="text-center py-16 text-white/30">
        <i class="fas fa-cash-register text-3xl mb-3 block"></i>
        Search or scan a product to start the sale.
      </div>

      <div v-else class="grid grid-cols-2 sm:grid-cols-3 xl:grid-cols-4 gap-3">
        <button
          v-for="p in results"
          :key="p.id"
          type="button"
          class="glass-panel-hover text-left p-3 flex flex-col gap-2"
          :disabled="p.stockQuantity <= 0"
          :class="{ 'opacity-40 cursor-not-allowed': p.stockQuantity <= 0 }"
          @click="emit('add', p)"
        >
          <div class="aspect-square rounded-xl bg-white/[0.04] border border-white/10 flex items-center justify-center overflow-hidden">
            <img v-if="p.imageUrl" :src="p.imageUrl" :alt="p.name" class="w-full h-full object-cover" />
            <i v-else class="fas fa-glasses text-white/20 text-2xl"></i>
          </div>
          <div class="min-w-0">
            <p class="text-sm font-medium text-white truncate">{{ p.name }}</p>
            <div class="flex items-center justify-between mt-1">
              <span class="text-gold-300 font-semibold tabular-nums">€{{ Number(p.sellingPrice).toFixed(2) }}</span>
              <span class="text-xs tabular-nums" :class="p.stockQuantity <= 0 ? 'text-red-300' : 'text-white/40'">
                {{ p.stockQuantity <= 0 ? "Out of stock" : `${p.stockQuantity} left` }}
              </span>
            </div>
          </div>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue"
import { searchPosProducts } from "../../api/pos.js"

const emit = defineEmits(["add"])

const searchInput = ref(null)
const query = ref("")
const results = ref([])
const loading = ref(false)
const error = ref("")
let debounceTimer = null

function focus() {
  searchInput.value?.focus()
}

async function runNameSearch(term) {
  loading.value = true
  error.value = ""
  try {
    results.value = await searchPosProducts({ q: term })
  } catch (err) {
    error.value = err.response?.data?.message || "Search failed."
  } finally {
    loading.value = false
  }
}

function onInput() {
  clearTimeout(debounceTimer)
  if (!query.value.trim()) {
    results.value = []
    return
  }
  debounceTimer = setTimeout(() => runNameSearch(query.value.trim()), 250)
}

async function onEnter() {
  const term = query.value.trim()
  if (!term) return
  clearTimeout(debounceTimer)
  loading.value = true
  error.value = ""
  try {
    const barcodeMatches = await searchPosProducts({ barcode: term })
    if (barcodeMatches.length === 1) {
      emit("add", barcodeMatches[0])
      query.value = ""
      results.value = []
      return
    }
    results.value = await searchPosProducts({ q: term })
  } catch (err) {
    error.value = err.response?.data?.message || "Search failed."
  } finally {
    loading.value = false
  }
}

defineExpose({ focus })
</script>
