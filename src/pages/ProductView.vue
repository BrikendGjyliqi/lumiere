<template>
  <section v-if="product || showSkeleton || showError" class="py-16 px-6">
    <div class="max-w-7xl mx-auto">
      <!-- BREADCRUMB -->
      <nav v-if="product" class="flex items-center flex-wrap gap-2 text-sm text-white/50 mb-8">
        <router-link to="/" class="hover:text-white transition">Home</router-link>
        <span>›</span>
        <router-link to="/shop" class="hover:text-white transition">Shop</router-link>
        <template v-if="product.categoryName">
          <span>›</span>
          <router-link
            :to="{ path: '/shop', query: { category: product.categorySlug } }"
            class="hover:text-white transition"
          >
            {{ product.categoryName }}
          </router-link>
        </template>
        <span>›</span>
        <span class="text-white/80">{{ product.name }}</span>
      </nav>

      <!-- SKELETON -->
      <div v-if="showSkeleton" class="grid lg:grid-cols-2 gap-16">
        <Skeleton class="aspect-square rounded-[2rem]" />
        <div class="space-y-4">
          <Skeleton class="h-3 w-24" />
          <Skeleton class="h-10 w-2/3" />
          <Skeleton class="h-6 w-32" />
          <Skeleton class="h-24 w-full" />
          <Skeleton class="h-12 w-full" />
        </div>
      </div>

      <!-- ERROR -->
      <div v-else-if="showError" class="glass-panel max-w-md mx-auto p-10 text-center">
        <div class="w-14 h-14 rounded-full glass-panel flex items-center justify-center text-red-300 text-xl mx-auto mb-4">
          <i class="fas fa-triangle-exclamation" aria-hidden="true"></i>
        </div>
        <p class="text-white font-medium mb-2">Couldn't load this product</p>
        <p class="text-white/50 text-sm mb-6">{{ error }}</p>
        <button type="button" class="btn-glass" @click="load">Retry</button>
      </div>

      <!-- MAIN GRID -->
      <div v-else-if="product" class="grid lg:grid-cols-2 gap-16">
        <!-- GALLERY -->
        <div>
          <div class="relative">
            <div class="absolute -inset-8 rounded-[3rem] bg-gold-300/15 blur-3xl -z-10"></div>
            <div
              class="glass-panel relative aspect-square rounded-[2rem] p-6 overflow-hidden cursor-zoom-in"
              @mousemove="onImageMouseMove"
              @mouseleave="resetZoom"
            >
              <img
                v-if="activeImage"
                :src="activeImage"
                :alt="product.name"
                class="w-full h-full object-contain transition-transform duration-300"
                :style="zoomStyle"
              />
              <div v-else class="w-full h-full flex items-center justify-center text-white/15">
                <i class="fas fa-glasses text-6xl" aria-hidden="true"></i>
              </div>
            </div>
          </div>

          <div v-if="product.gallery.length > 1" class="flex items-center gap-3 mt-4 overflow-x-auto no-scrollbar">
            <button
              v-for="(img, idx) in product.gallery"
              :key="img + idx"
              type="button"
              class="glass-panel w-20 h-20 rounded-2xl p-1.5 overflow-hidden shrink-0 transition-all"
              :class="activeImage === img ? 'border-gold-300/60' : ''"
              :aria-label="`View image ${idx + 1} of ${product.name}`"
              :aria-pressed="activeImage === img"
              @click="activeImage = img"
            >
              <img :src="img" alt="" aria-hidden="true" loading="lazy" decoding="async" class="w-full h-full object-cover rounded-xl" />
            </button>
          </div>
        </div>

        <!-- DETAILS -->
        <div v-reveal class="opacity-0">
          <p v-if="product.categoryName" class="text-white/50 text-xs uppercase tracking-widest">{{ product.categoryName }}</p>
          <h1 class="font-display text-4xl md:text-5xl font-bold leading-tight text-white mt-2">
            {{ product.name }}
          </h1>
          <p v-if="product.brand" class="text-white/50 text-sm mt-2">{{ product.brand }}</p>

          <div class="flex items-center gap-3 mt-6">
            <span class="text-3xl font-bold tabular-nums text-gradient-gold">€{{ product.sellingPrice.toFixed(2) }}</span>
            <span
              class="text-xs px-2.5 py-1 rounded-full border"
              :class="product.inStock ? 'text-emerald-300 border-emerald-400/30 bg-emerald-400/10' : 'text-red-300 border-red-400/30 bg-red-400/10'"
            >
              {{ product.inStock ? "In stock" : "Out of stock" }}
            </span>
          </div>

          <p v-if="product.description" class="text-white/70 leading-relaxed max-w-lg mt-6">{{ product.description }}</p>

          <div class="border-t border-white/5 my-8"></div>

          <!-- QUANTITY -->
          <div>
            <p class="text-white/70 text-sm mb-3">Quantity</p>
            <div class="inline-flex items-center glass-panel rounded-full px-2 py-2 gap-4">
              <button
                type="button"
                class="w-11 h-11 sm:w-8 sm:h-8 rounded-full flex items-center justify-center text-white/70 hover:text-white transition disabled:opacity-30 disabled:pointer-events-none"
                :disabled="qty <= 1"
                aria-label="Decrease quantity"
                @click="qty--"
              >
                −
              </button>
              <span class="w-6 text-center tabular-nums">{{ qty }}</span>
              <button
                type="button"
                class="w-11 h-11 sm:w-8 sm:h-8 rounded-full flex items-center justify-center text-white/70 hover:text-white transition disabled:opacity-30 disabled:pointer-events-none"
                :disabled="qty >= product.stockQuantity"
                aria-label="Increase quantity"
                @click="qty++"
              >
                +
              </button>
            </div>
          </div>

          <!-- ACTIONS -->
          <div class="flex flex-col sm:flex-row gap-4 mt-8">
            <button
              type="button"
              class="btn-primary py-4 w-full sm:w-auto flex-1 disabled:opacity-40 disabled:pointer-events-none"
              :disabled="!product.inStock"
              @click="handleAddToCart"
            >
              <i class="fas fa-bag-shopping mr-2"></i> {{ product.inStock ? "Add to Cart" : "Out of Stock" }}
            </button>
            <button type="button" class="btn-glass py-4" @click="handleToggleWishlist">
              <i :class="inWishlist ? 'fas fa-heart text-gold-300' : 'far fa-heart'" class="mr-2"></i>
              {{ inWishlist ? 'In Wishlist' : 'Add to Wishlist' }}
            </button>
          </div>

          <!-- TRUST ROWS -->
          <div class="mt-8 space-y-3">
            <div v-for="trust in trustItems" :key="trust.text" class="flex items-center gap-3 text-sm text-white/60">
              <i :class="trust.icon" class="text-gold-300 w-4"></i>
              <span>{{ trust.text }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- TABS -->
      <div v-if="product" class="mt-20">
        <div class="flex items-center gap-8 border-b border-white/10">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            type="button"
            class="relative pb-4 text-sm font-medium transition"
            :class="activeTab === tab.key ? 'text-white' : 'text-white/50 hover:text-white/80'"
            @click="activeTab = tab.key"
          >
            {{ tab.label }}
            <span
              v-if="activeTab === tab.key"
              class="absolute left-0 -bottom-px h-0.5 w-full bg-gradient-to-r from-gold-300 to-gold-400"
            ></span>
          </button>
        </div>

        <div class="glass-panel p-8 rounded-3xl mt-6">
          <p v-if="activeTab === 'description'" class="text-white/70 leading-relaxed max-w-2xl">
            {{ product.description || "No description available for this product yet." }}
          </p>

          <div v-else class="grid sm:grid-cols-2 gap-x-8 gap-y-4">
            <div
              v-for="spec in specs"
              :key="spec.label"
              class="flex items-center justify-between border-b border-white/5 pb-3"
            >
              <span class="text-white/50 text-sm">{{ spec.label }}</span>
              <span class="text-white text-sm font-medium">{{ spec.value }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- RELATED -->
      <div v-if="relatedProducts.length" class="mt-24">
        <h2 v-reveal class="opacity-0 section-title text-white mb-8">You may also like</h2>
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          <ProductCard v-for="rp in relatedProducts" :key="rp.id" :product="rp" />
        </div>
      </div>
    </div>
  </section>

  <section v-else class="py-16 px-6 min-h-[50vh]"></section>
</template>

<script setup>
import { ref, computed, watch, onMounted } from "vue"
import { useRoute, useRouter } from "vue-router"
import { fetchProductById, fetchProducts } from "../data/products.js"
import { useCartStore } from "../stores/cart.js"
import { useWishlistStore } from "../stores/wishlist.js"
import { useToastStore } from "../stores/toast.js"
import { useMeta } from "../composables/useMeta.js"
import ProductCard from "../components/shop/ProductCard.vue"
import Skeleton from "../components/ui/Skeleton.vue"

const route = useRoute()
const router = useRouter()
const cart = useCartStore()
const wishlist = useWishlistStore()
const toast = useToastStore()

const product = ref(null)
const relatedProducts = ref([])
const loading = ref(false)
const error = ref(null)

useMeta(() => ({
  title: product.value ? `${product.value.name} — Lumière` : "Lumière",
  description: product.value?.description || "",
}))

const showSkeleton = computed(() => loading.value && !product.value)
const showError = computed(() => !!error.value && !product.value)

const activeImage = ref("")
const qty = ref(1)
const activeTab = ref("description")

const tabs = [
  { key: "description", label: "Description" },
  { key: "specifications", label: "Specifications" },
]

const trustItems = [
  { icon: "fas fa-truck", text: "Free shipping over €50" },
  { icon: "fas fa-rotate-left", text: "30-day return" },
  { icon: "fas fa-wrench", text: "Lifetime adjustments" },
]

const specs = computed(() => {
  if (!product.value) return []
  const rows = []
  if (product.value.sku) rows.push({ label: "SKU", value: product.value.sku })
  if (product.value.brand) rows.push({ label: "Brand", value: product.value.brand })
  if (product.value.categoryName) rows.push({ label: "Category", value: product.value.categoryName })
  if (product.value.gender) rows.push({ label: "Gender", value: capitalize(product.value.gender) })

  const fd = product.value.frameDetails
  if (fd) {
    if (fd.color) rows.push({ label: "Color", value: fd.color })
    if (fd.size) rows.push({ label: "Size", value: fd.size })
    if (fd.shape) rows.push({ label: "Shape", value: fd.shape })
    if (fd.material) rows.push({ label: "Material", value: fd.material })
    if (fd.bridge) rows.push({ label: "Bridge", value: fd.bridge })
    if (fd.temple) rows.push({ label: "Temple", value: fd.temple })
  }
  return rows
})

function capitalize(s) {
  return s.charAt(0).toUpperCase() + s.slice(1)
}

async function load() {
  loading.value = true
  error.value = null
  product.value = null
  relatedProducts.value = []
  try {
    const data = await fetchProductById(route.params.id)
    product.value = data
    loadRelated(data)
  } catch (e) {
    if (e.status === 404) {
      router.replace("/shop")
      return
    }
    error.value = e.message || "Something went wrong loading this product."
  } finally {
    loading.value = false
  }
}

async function loadRelated(current) {
  if (!current.categorySlug) return
  try {
    const data = await fetchProducts({ category: current.categorySlug, size: 5 })
    relatedProducts.value = data.items.filter((p) => p.id !== current.id).slice(0, 4)
  } catch {
    relatedProducts.value = []
  }
}

onMounted(load)
watch(() => route.params.id, load)

watch(
  product,
  (newProduct) => {
    if (!newProduct) return
    activeImage.value = newProduct.gallery?.[0] || ""
    qty.value = 1
    activeTab.value = "description"
  },
  { immediate: true }
)

// ZOOM
const zoomOrigin = ref("center")
const zoomed = ref(false)

function onImageMouseMove(e) {
  const rect = e.currentTarget.getBoundingClientRect()
  const x = ((e.clientX - rect.left) / rect.width) * 100
  const y = ((e.clientY - rect.top) / rect.height) * 100
  zoomOrigin.value = `${x}% ${y}%`
  zoomed.value = true
}

function resetZoom() {
  zoomed.value = false
}

const zoomStyle = computed(() => ({
  transformOrigin: zoomOrigin.value,
  transform: zoomed.value ? "scale(1.4)" : "scale(1)",
}))

// ACTIONS
const inWishlist = computed(() => (product.value ? wishlist.isInWishlist(product.value.id) : false))

function handleAddToCart() {
  if (!product.value || !product.value.inStock) return
  cart.addToCart(product.value, qty.value)
  toast.show({ type: "success", message: `${product.value.name} added to cart.` })
}

function handleToggleWishlist() {
  if (!product.value) return
  wishlist.toggle(product.value.id)
  const nowIn = wishlist.isInWishlist(product.value.id)
  toast.show({
    type: nowIn ? "success" : "info",
    message: nowIn ? "Added to wishlist." : "Removed from wishlist.",
  })
}
</script>
