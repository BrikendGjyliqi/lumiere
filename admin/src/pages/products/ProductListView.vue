<template>
  <div class="space-y-5">
    <div class="flex flex-wrap items-center gap-3 justify-between">
      <div class="flex flex-wrap items-center gap-3 flex-1 min-w-[240px]">
        <div class="relative w-full max-w-xs">
          <i class="fas fa-magnifying-glass absolute left-4 top-1/2 -translate-y-1/2 text-white/30 text-sm"></i>
          <input
            v-model="q"
            type="text"
            placeholder="Search products…"
            class="input-glass pl-10"
            @input="onSearchInput"
          />
        </div>

        <select v-model="categorySlug" class="select-glass w-48" @change="reload">
          <option value="">All categories</option>
          <option v-for="c in categories" :key="c.id" :value="c.slug">{{ c.name }}</option>
        </select>
      </div>

      <RouterLink :to="{ name: 'product-new' }" class="btn-primary flex items-center gap-2 whitespace-nowrap">
        <i class="fas fa-plus"></i>
        New Product
      </RouterLink>
    </div>

    <div class="glass-panel overflow-hidden">
      <div class="overflow-x-auto">
        <table class="admin-table">
          <thead>
            <tr>
              <th></th>
              <th>Name</th>
              <th>Category</th>
              <th>Brand</th>
              <th>Price</th>
              <th>Stock</th>
              <th>Active</th>
              <th class="text-right">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading">
              <td colspan="8" class="text-center py-10 text-white/40">
                <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading products…
              </td>
            </tr>
            <tr v-else-if="error">
              <td colspan="8" class="text-center py-10 text-red-300">{{ error }}</td>
            </tr>
            <tr v-else-if="products.length === 0">
              <td colspan="8" class="text-center py-14 text-white/40">
                <i class="fas fa-box-open text-2xl mb-3 block"></i>
                No products yet. Create your first one.
              </td>
            </tr>
            <tr v-for="p in products" :key="p.id" :class="{ 'opacity-50': !p.active }">
              <td class="w-14">
                <img
                  v-if="p.imageUrl"
                  :src="p.imageUrl"
                  :alt="p.name"
                  class="w-10 h-10 rounded-lg object-cover border border-white/10"
                />
                <div v-else class="w-10 h-10 rounded-lg bg-white/5 border border-white/10 flex items-center justify-center">
                  <i class="fas fa-image text-white/20 text-xs"></i>
                </div>
              </td>
              <td class="font-medium text-white">{{ p.name }}</td>
              <td class="text-white/60">{{ p.category?.name || "—" }}</td>
              <td class="text-white/60">{{ p.brand?.name || "—" }}</td>
              <td>€{{ Number(p.sellingPrice).toFixed(2) }}</td>
              <td>
                <span :class="p.stockQuantity <= 0 ? 'text-red-300' : 'text-white/80'">{{ p.stockQuantity }}</span>
              </td>
              <td>
                <button
                  class="relative w-11 h-6 rounded-full transition-colors"
                  :class="p.active ? 'bg-gold-400' : 'bg-white/15'"
                  :disabled="togglingId === p.id"
                  @click="toggleActive(p)"
                >
                  <span
                    class="absolute top-0.5 left-0.5 w-5 h-5 rounded-full bg-white transition-transform"
                    :class="p.active ? 'translate-x-5' : 'translate-x-0'"
                  ></span>
                </button>
              </td>
              <td class="text-right">
                <div class="flex justify-end gap-2">
                  <RouterLink
                    :to="{ name: 'product-edit', params: { id: p.id } }"
                    class="w-8 h-8 rounded-lg flex items-center justify-center text-white/60 hover:text-white hover:bg-white/5 transition"
                    title="Edit"
                  >
                    <i class="fas fa-pen text-xs"></i>
                  </RouterLink>
                  <button
                    class="w-8 h-8 rounded-lg flex items-center justify-center text-white/60 hover:text-red-300 hover:bg-red-400/10 transition"
                    title="Delete"
                    @click="confirmDelete = p"
                  >
                    <i class="fas fa-trash text-xs"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-if="totalPages > 1" class="flex items-center justify-between px-4 py-3 border-t border-white/10">
        <p class="text-xs text-white/40">
          Page {{ page + 1 }} of {{ totalPages }} · {{ totalItems }} product{{ totalItems === 1 ? "" : "s" }}
        </p>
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

    <!-- Delete confirmation -->
    <div v-if="confirmDelete" class="fixed inset-0 z-40 flex items-center justify-center bg-ink-950/70 backdrop-blur-sm px-6">
      <div class="glass-panel p-6 max-w-sm w-full">
        <h3 class="text-lg font-semibold text-white mb-2">Delete product?</h3>
        <p class="text-sm text-white/60 mb-6">
          This permanently deletes <span class="text-white">{{ confirmDelete.name }}</span> and its images. This cannot be undone.
        </p>
        <div class="flex justify-end gap-3">
          <button class="btn-ghost" @click="confirmDelete = null">Cancel</button>
          <button class="btn-danger" :disabled="deleting" @click="onDelete">
            {{ deleting ? "Deleting…" : "Delete" }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { RouterLink } from "vue-router"
import {
  fetchProducts,
  fetchCategories,
  deleteProduct,
  fetchProductById,
  updateProduct,
  productResponseToUpdatePayload,
} from "../../api/catalog.js"
import { useToastStore } from "../../stores/toast.js"

const toast = useToastStore()

const products = ref([])
const categories = ref([])
const loading = ref(false)
const error = ref("")
const q = ref("")
const categorySlug = ref("")
const page = ref(0)
const size = ref(20)
const totalPages = ref(0)
const totalItems = ref(0)
const togglingId = ref(null)
const confirmDelete = ref(null)
const deleting = ref(false)

let searchTimeout = null

async function load() {
  loading.value = true
  error.value = ""
  try {
    const data = await fetchProducts({
      category: categorySlug.value || undefined,
      q: q.value || undefined,
      page: page.value,
      size: size.value,
    })
    products.value = data.items
    totalPages.value = data.totalPages
    totalItems.value = data.totalItems
  } catch (err) {
    error.value = err.response?.data?.message || "Failed to load products."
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

function goToPage(next) {
  page.value = next
  load()
}

async function toggleActive(item) {
  togglingId.value = item.id
  try {
    const full = await fetchProductById(item.id)
    await updateProduct(item.id, productResponseToUpdatePayload(full, { active: !full.active }))
    item.active = !item.active
    toast.success(`${item.name} is now ${item.active ? "active" : "inactive"}.`)
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to update product.")
  } finally {
    togglingId.value = null
  }
}

async function onDelete() {
  if (!confirmDelete.value) return
  deleting.value = true
  try {
    await deleteProduct(confirmDelete.value.id)
    toast.success(`${confirmDelete.value.name} deleted.`)
    confirmDelete.value = null
    await load()
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to delete product.")
  } finally {
    deleting.value = false
  }
}

onMounted(async () => {
  categories.value = await fetchCategories().catch(() => [])
  await load()
})
</script>
