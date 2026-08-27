<template>
  <section class="py-24 px-6">
    <div class="max-w-7xl mx-auto">
      <!-- HEADER -->
      <div class="mb-10">
        <p v-reveal class="opacity-0 text-gold-300 text-xs tracking-widest uppercase mb-4">Shop</p>
        <h1 v-reveal:50 class="opacity-0 section-title text-white mb-3">
          The <span class="text-gradient-gold">Collection</span>
        </h1>
        <p v-reveal:100 class="opacity-0 text-white/60">Find your next pair.</p>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-[260px_1fr] gap-8">
        <!-- DESKTOP SIDEBAR -->
        <aside class="hidden lg:block">
          <div class="glass-panel p-5 sticky top-28">
            <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Category</p>
            <div class="space-y-1">
              <button
                v-for="c in categoryOptions"
                :key="c.value"
                type="button"
                class="chip w-full flex items-center justify-between gap-2 rounded-2xl px-4 py-2.5 text-left text-sm"
                :class="{ 'chip-active': category === c.value }"
                @click="category = c.value; onFilterChange()"
              >
                <span>{{ c.label }}</span>
              </button>
            </div>

            <div class="border-t border-white/5 my-4"></div>

            <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Gender</p>
            <div class="space-y-1">
              <button
                v-for="g in genderOptions"
                :key="g.value"
                type="button"
                class="chip w-full flex items-center justify-between gap-2 rounded-2xl px-4 py-2.5 text-left text-sm"
                :class="{ 'chip-active': gender === g.value }"
                @click="gender = g.value; onFilterChange()"
              >
                <span>{{ g.label }}</span>
              </button>
            </div>

            <div class="border-t border-white/5 my-4"></div>

            <p class="text-white/50 text-xs uppercase tracking-widest mb-2">Price Range</p>
            <div class="space-y-2">
              <input
                v-model="minPrice"
                type="number"
                min="0"
                placeholder="Min €"
                aria-label="Minimum price"
                class="input-glass w-full !py-2 text-sm"
                @change="onFilterChange"
              />
              <input
                v-model="maxPrice"
                type="number"
                min="0"
                placeholder="Max €"
                aria-label="Maximum price"
                class="input-glass w-full !py-2 text-sm"
                @change="onFilterChange"
              />
            </div>

            <button
              type="button"
              class="w-full text-center text-white/50 hover:text-white text-sm transition mt-5 pt-4 border-t border-white/5"
              @click="resetFilters"
            >
              Reset filters
            </button>
          </div>
        </aside>

        <!-- RIGHT COLUMN -->
        <div class="min-w-0">
          <!-- SEARCH -->
          <div v-reveal:150 class="opacity-0 relative max-w-xl mb-8">
            <input
              v-model="q"
              type="text"
              placeholder="Search products..."
              aria-label="Search products"
              class="input-glass pl-12"
              @input="onFilterChange"
            />
            <i class="fas fa-search absolute left-5 top-1/2 -translate-y-1/2 text-white/40" aria-hidden="true"></i>
          </div>

          <!-- MOBILE FILTER CHIPS -->
          <div v-reveal:200 class="opacity-0 lg:hidden flex flex-col gap-3 mb-8">
            <div class="flex items-center gap-2 overflow-x-auto no-scrollbar pb-1">
              <button
                v-for="c in categoryOptions"
                :key="c.value"
                type="button"
                class="chip shrink-0"
                :class="{ 'chip-active': category === c.value }"
                @click="category = c.value; onFilterChange()"
              >
                {{ c.label }}
              </button>
            </div>

            <div class="flex items-center gap-2 overflow-x-auto no-scrollbar pb-1">
              <button
                v-for="g in genderOptions"
                :key="g.value"
                type="button"
                class="chip shrink-0"
                :class="{ 'chip-active': gender === g.value }"
                @click="gender = g.value; onFilterChange()"
              >
                {{ g.label }}
              </button>
            </div>

            <div class="flex items-center gap-3">
              <input
                v-model="minPrice"
                type="number"
                min="0"
                placeholder="Min €"
                aria-label="Minimum price"
                class="input-glass w-24 !py-2 text-sm"
                @change="onFilterChange"
              />
              <span class="text-white/30">–</span>
              <input
                v-model="maxPrice"
                type="number"
                min="0"
                placeholder="Max €"
                aria-label="Maximum price"
                class="input-glass w-24 !py-2 text-sm"
                @change="onFilterChange"
              />
              <button type="button" class="text-white/50 hover:text-white text-sm transition shrink-0 ml-auto" @click="resetFilters">
                Reset
              </button>
            </div>
          </div>

          <!-- SORT + COUNT ROW -->
          <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4 mb-6">
            <div class="relative w-fit">
              <select
                v-model="sort"
                aria-label="Sort by"
                class="appearance-none bg-glass border border-white/10 rounded-full pl-4 pr-9 py-2 text-sm text-white outline-none focus:border-gold-300/50 transition cursor-pointer"
                @change="onFilterChange"
              >
                <option v-for="s in sortOptions" :key="s.value" :value="s.value" class="bg-ink-900 text-white">
                  {{ s.label }}
                </option>
              </select>
              <i class="fas fa-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-white/40 text-xs pointer-events-none" aria-hidden="true"></i>
            </div>

            <p v-if="!isLensCategory && !showSkeleton && !showError" class="text-white/50 text-sm">
              Showing {{ products.length }} of {{ totalItems }} product{{ totalItems === 1 ? "" : "s" }}
            </p>
          </div>

          <!-- OPTICAL LENSES: INFORMATIONAL PANEL -->
          <div v-if="isLensCategory" class="glass-panel max-w-2xl mx-auto p-10 text-center">
            <div class="w-14 h-14 rounded-full glass-panel flex items-center justify-center text-gold-300 text-xl mx-auto mb-5">
              <i class="fas fa-user-doctor" aria-hidden="true"></i>
            </div>
            <h3 class="font-display text-2xl font-semibold text-white mb-3">Lenses are fitted, not shopped.</h3>
            <p class="text-white/60 text-sm leading-relaxed mb-8 max-w-md mx-auto">
              Prescription lenses are matched to your eyes and your frame by our opticians in-store — not
              something you browse and add to a cart. It starts with a quick prescription check, then
              pairing the lens to your chosen frame, and picking the right lens type and coating for how
              you use your eyes every day.
            </p>
            <div class="flex flex-col sm:flex-row items-center justify-center gap-4">
              <RouterLink :to="{ path: '/profile', query: { open: 'appointments' } }" class="btn-primary">
                Book an Eye Exam
              </RouterLink>
              <button type="button" class="text-white/50 hover:text-white text-sm transition" @click="category = FRAME_CATEGORY_SLUG; onFilterChange()">
                Browse Frames Instead
              </button>
            </div>
          </div>

          <template v-else>
            <!-- SKELETON -->
            <div v-if="showSkeleton" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
              <div v-for="n in 8" :key="n" class="glass-panel rounded-3xl p-4">
                <Skeleton class="aspect-[4/5] rounded-2xl" />
                <Skeleton class="h-3 w-20 mt-4" />
                <Skeleton class="h-4 w-32 mt-2" />
                <Skeleton class="h-4 w-16 mt-2" />
              </div>
            </div>

            <!-- ERROR -->
            <div v-else-if="showError" class="glass-panel max-w-md mx-auto p-10 text-center">
              <div class="w-14 h-14 rounded-full glass-panel flex items-center justify-center text-red-300 text-xl mx-auto mb-4">
                <i class="fas fa-triangle-exclamation" aria-hidden="true"></i>
              </div>
              <p class="text-white font-medium mb-2">Couldn't load products</p>
              <p class="text-white/50 text-sm mb-6">{{ error }}</p>
              <button type="button" class="btn-glass" @click="load">Retry</button>
            </div>

            <template v-else>
              <!-- GRID -->
              <div v-if="products.length > 0" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
                <ProductCard v-for="product in products" :key="product.id" :product="product" />
              </div>

              <!-- EMPTY STATE -->
              <div v-else class="glass-panel max-w-md mx-auto p-10 text-center">
                <div class="w-14 h-14 rounded-full glass-panel flex items-center justify-center text-gold-300 text-xl mx-auto mb-4">
                  <i class="fas fa-glasses" aria-hidden="true"></i>
                </div>
                <p class="text-white font-medium mb-2">No products match your filters</p>
                <p class="text-white/50 text-sm mb-6">Try adjusting your search or filters.</p>
                <button type="button" class="btn-glass" @click="resetFilters">Clear filters</button>
              </div>

              <!-- PAGINATION -->
              <div v-if="totalPages > 1" class="flex items-center justify-center gap-4 mt-12">
                <button type="button" class="btn-ghost !px-4 !py-2 text-sm" :disabled="page === 0" @click="goToPage(page - 1)">
                  <i class="fas fa-chevron-left"></i>
                </button>
                <span class="text-white/50 text-sm tabular-nums">Page {{ page + 1 }} of {{ totalPages }}</span>
                <button
                  type="button"
                  class="btn-ghost !px-4 !py-2 text-sm"
                  :disabled="page + 1 >= totalPages"
                  @click="goToPage(page + 1)"
                >
                  <i class="fas fa-chevron-right"></i>
                </button>
              </div>
            </template>
          </template>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref, computed, watch, onMounted } from "vue"
import { useRouter, useRoute } from "vue-router"
import { fetchProducts, fetchCategories } from "../data/products.js"
import { useMeta } from "../composables/useMeta.js"
import ProductCard from "../components/shop/ProductCard.vue"
import Skeleton from "../components/ui/Skeleton.vue"

const router = useRouter()
const route = useRoute()

useMeta({
  title: "Shop All Eyewear — Frames, Sunglasses & More",
  description: "Browse the full Lumière eyewear collection: optical frames, sunglasses, lenses, and accessories.",
})

const PAGE_SIZE = 12
const LENS_CATEGORY_SLUG = "optical-lenses"
const FRAME_CATEGORY_SLUG = "optical-frames"

const products = ref([])
const totalItems = ref(0)
const totalPages = ref(0)
const loading = ref(false)
const error = ref(null)
const categories = ref([])

// INITIAL STATE FROM URL
const category = ref(route.query.category || "")
const gender = ref(route.query.gender || "")
const q = ref(route.query.q || "")
const sort = ref(route.query.sort || "featured")
const minPrice = ref(route.query.min || "")
const maxPrice = ref(route.query.max || "")
const page = ref(route.query.page ? Number(route.query.page) : 0)

const isLensCategory = computed(() => category.value === LENS_CATEGORY_SLUG)
const showSkeleton = computed(() => loading.value && products.value.length === 0 && !error.value)
const showError = computed(() => !!error.value && products.value.length === 0)

const categoryOptions = computed(() => [
  { label: "All", value: "" },
  ...categories.value.map((c) => ({ label: c.name, value: c.slug })),
])

const genderOptions = [
  { label: "All", value: "" },
  { label: "Men", value: "men" },
  { label: "Women", value: "women" },
  { label: "Unisex", value: "unisex" },
]

const sortOptions = [
  { label: "Featured", value: "featured" },
  { label: "Price ↑", value: "price-asc" },
  { label: "Price ↓", value: "price-desc" },
  { label: "Newest", value: "newest" },
]

async function load() {
  // Optical Lenses are fitted in-store, not browsed as products — never a real grid to fetch.
  if (isLensCategory.value) {
    products.value = []
    totalItems.value = 0
    totalPages.value = 0
    loading.value = false
    error.value = null
    return
  }

  loading.value = true
  error.value = null
  try {
    const data = await fetchProducts({
      category: category.value || undefined,
      gender: gender.value || undefined,
      q: q.value.trim() || undefined,
      minPrice: minPrice.value !== "" ? Number(minPrice.value) : undefined,
      maxPrice: maxPrice.value !== "" ? Number(maxPrice.value) : undefined,
      sort: sort.value !== "featured" ? sort.value : undefined,
      page: page.value,
      size: PAGE_SIZE,
    })
    products.value = data.items
    totalItems.value = data.totalItems
    totalPages.value = data.totalPages
  } catch (e) {
    error.value = e.message || "Failed to load products."
  } finally {
    loading.value = false
  }
}

function goToPage(next) {
  page.value = next
  syncAndLoad()
}

function resetFilters() {
  category.value = ""
  gender.value = ""
  q.value = ""
  sort.value = "featured"
  minPrice.value = ""
  maxPrice.value = ""
  page.value = 0
  syncAndLoad()
}

// SYNC FILTERS -> URL (debounced), then reload from page 0
let syncTimer = null
function onFilterChange() {
  page.value = 0
  clearTimeout(syncTimer)
  syncTimer = setTimeout(syncAndLoad, 250)
}

function buildQuery() {
  const query = {}
  if (category.value) query.category = category.value
  if (gender.value) query.gender = gender.value
  if (q.value.trim()) query.q = q.value.trim()
  if (sort.value !== "featured") query.sort = sort.value
  if (minPrice.value !== "") query.min = String(minPrice.value)
  if (maxPrice.value !== "") query.max = String(maxPrice.value)
  if (page.value > 0) query.page = String(page.value)
  return query
}

function syncAndLoad() {
  router.replace({ path: "/shop", query: buildQuery() })
  load()
}

// SYNC URL -> FILTERS (route reused across query-only navigations, e.g. footer/navbar links)
watch(
  () => route.query,
  (query) => {
    category.value = query.category || ""
    gender.value = query.gender || ""
    q.value = query.q || ""
    sort.value = query.sort || "featured"
    minPrice.value = query.min || ""
    maxPrice.value = query.max || ""
    page.value = query.page ? Number(query.page) : 0
  }
)

onMounted(async () => {
  categories.value = await fetchCategories().catch(() => [])
  load()
})
</script>
