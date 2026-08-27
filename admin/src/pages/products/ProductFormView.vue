<template>
  <div :class="isEdit ? 'max-w-6xl' : 'max-w-4xl'">
    <div class="flex items-center gap-3 mb-6">
      <RouterLink :to="{ name: 'products' }" class="w-9 h-9 rounded-xl flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition">
        <i class="fas fa-arrow-left"></i>
      </RouterLink>
      <h3 class="text-lg font-semibold text-white">{{ isEdit ? "Edit Product" : "New Product" }}</h3>
    </div>

    <div v-if="loading" class="glass-panel p-10 text-center text-white/40">
      <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading product…
    </div>

    <div v-else class="grid gap-6" :class="isEdit ? 'lg:grid-cols-[1fr_300px]' : ''">
    <form class="space-y-6" @submit.prevent="onSubmit">
      <!-- Basic info -->
      <section class="glass-panel p-6 space-y-4">
        <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide">Basic Info</h4>

        <div>
          <label class="label-sm">Name *</label>
          <input v-model="form.name" type="text" required class="input-glass" placeholder="Aviator Classic" />
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label class="label-sm">SKU</label>
            <input v-model="form.sku" type="text" class="input-glass" placeholder="AV-001" />
          </div>
          <div>
            <label class="label-sm">Barcode</label>
            <input v-model="form.barcode" type="text" class="input-glass" placeholder="8901234567890" />
          </div>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label class="label-sm">Category *</label>
            <select v-model="form.categoryId" required class="select-glass">
              <option value="" disabled>Select category</option>
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>

          <div>
            <label class="label-sm">Brand</label>
            <div v-if="!showNewBrand" class="flex gap-2">
              <select v-model="form.brandId" class="select-glass flex-1">
                <option value="">No brand</option>
                <option v-for="b in brands" :key="b.id" :value="b.id">{{ b.name }}</option>
              </select>
              <button type="button" class="btn-ghost !px-3" title="Add new brand" @click="showNewBrand = true">
                <i class="fas fa-plus text-xs"></i>
              </button>
            </div>
            <div v-else class="flex gap-2">
              <input v-model="newBrandName" type="text" class="input-glass flex-1" placeholder="New brand name" />
              <button type="button" class="btn-ghost !px-3" :disabled="creatingBrand" @click="onCreateBrand">
                <i class="fas fa-check text-xs"></i>
              </button>
              <button type="button" class="btn-ghost !px-3" @click="showNewBrand = false; newBrandName = ''">
                <i class="fas fa-xmark text-xs"></i>
              </button>
            </div>
          </div>
        </div>

        <div>
          <label class="label-sm">Description</label>
          <textarea v-model="form.description" rows="3" class="input-glass resize-none" placeholder="Product description…"></textarea>
        </div>
      </section>

      <!-- Pricing & stock -->
      <section class="glass-panel p-6 space-y-4">
        <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide">Pricing &amp; Stock</h4>

        <div class="grid grid-cols-2 sm:grid-cols-4 gap-4">
          <div>
            <label class="label-sm">Purchase Price</label>
            <input v-model.number="form.purchasePrice" type="number" step="0.01" min="0" class="input-glass" />
          </div>
          <div>
            <label class="label-sm">Selling Price *</label>
            <input v-model.number="form.sellingPrice" type="number" step="0.01" min="0" required class="input-glass" />
          </div>
          <div>
            <label class="label-sm">VAT Rate (%)</label>
            <input v-model.number="form.vatRate" type="number" step="0.01" min="0" class="input-glass" />
          </div>
          <div>
            <label class="label-sm">Gender</label>
            <select v-model="form.gender" class="select-glass">
              <option value="">—</option>
              <option value="UNISEX">Unisex</option>
              <option value="MEN">Men</option>
              <option value="WOMEN">Women</option>
            </select>
          </div>
        </div>

        <div class="grid grid-cols-2 sm:grid-cols-3 gap-4">
          <div v-if="!isEdit">
            <label class="label-sm">Initial Stock</label>
            <input v-model.number="form.stockQuantity" type="number" min="0" class="input-glass" />
            <p class="text-xs text-white/30 mt-1">Recorded as an auditable PURCHASE movement.</p>
          </div>
          <div>
            <label class="label-sm">Min Stock</label>
            <input v-model.number="form.minStock" type="number" min="0" class="input-glass" />
          </div>
          <div class="flex items-end pb-2">
            <label class="flex items-center gap-2 cursor-pointer">
              <button
                type="button"
                class="relative w-11 h-6 rounded-full transition-colors"
                :class="form.active ? 'bg-gold-400' : 'bg-white/15'"
                @click="form.active = !form.active"
              >
                <span
                  class="absolute top-0.5 left-0.5 w-5 h-5 rounded-full bg-white transition-transform"
                  :class="form.active ? 'translate-x-5' : 'translate-x-0'"
                ></span>
              </button>
              <span class="text-sm text-white/70">Active</span>
            </label>
          </div>
        </div>
      </section>

      <!-- Frame details -->
      <section v-if="needsFrameDetails" class="glass-panel p-6 space-y-4">
        <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide">Frame Details</h4>
        <div class="grid grid-cols-2 sm:grid-cols-3 gap-4">
          <div>
            <label class="label-sm">Color</label>
            <input v-model="form.frameDetails.color" type="text" class="input-glass" placeholder="Gold" />
          </div>
          <div>
            <label class="label-sm">Size</label>
            <input v-model="form.frameDetails.size" type="text" class="input-glass" placeholder="58mm" />
          </div>
          <div>
            <label class="label-sm">Shape</label>
            <input v-model="form.frameDetails.shape" type="text" class="input-glass" placeholder="Aviator" />
          </div>
          <div>
            <label class="label-sm">Bridge</label>
            <input v-model="form.frameDetails.bridge" type="text" class="input-glass" placeholder="14" />
          </div>
          <div>
            <label class="label-sm">Temple</label>
            <input v-model="form.frameDetails.temple" type="text" class="input-glass" placeholder="140" />
          </div>
          <div>
            <label class="label-sm">Material</label>
            <input v-model="form.frameDetails.material" type="text" class="input-glass" placeholder="Titanium" />
          </div>
        </div>
      </section>

      <!-- Images -->
      <section class="glass-panel p-6 space-y-4">
        <div class="flex items-center justify-between">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide">Images</h4>
          <span class="text-xs text-white/40">{{ totalImageCount }} / {{ maxImages }}</span>
        </div>

        <div
          class="border-2 border-dashed rounded-2xl p-8 text-center transition cursor-pointer"
          :class="dragging ? 'border-gold-300/60 bg-gold-300/5' : 'border-white/15 hover:border-white/25'"
          @dragover.prevent="dragging = true"
          @dragleave.prevent="dragging = false"
          @drop.prevent="onDrop"
          @click="fileInput.click()"
        >
          <input ref="fileInput" type="file" accept="image/jpeg,image/png,image/webp" multiple class="hidden" @change="onFileSelect" />
          <i class="fas fa-cloud-arrow-up text-2xl text-white/30 mb-3"></i>
          <p class="text-sm text-white/60">Drag &amp; drop images, or click to browse</p>
          <p class="text-xs text-white/30 mt-1">JPG, PNG, or WEBP · up to {{ maxImages }} images</p>
        </div>

        <div v-if="totalImageCount > 0" class="grid grid-cols-3 sm:grid-cols-6 gap-3">
          <div v-for="img in existingImages" :key="img.id" class="relative group aspect-square">
            <img :src="img.url" class="w-full h-full object-cover rounded-xl border border-white/10" />
            <button
              type="button"
              class="absolute -top-2 -right-2 w-6 h-6 rounded-full bg-red-500 text-white text-xs flex items-center justify-center opacity-0 group-hover:opacity-100 transition"
              @click="onDeleteExistingImage(img)"
            >
              <i class="fas fa-xmark"></i>
            </button>
          </div>
          <div v-for="(staged, idx) in stagedFiles" :key="staged.previewUrl" class="relative group aspect-square">
            <img :src="staged.previewUrl" class="w-full h-full object-cover rounded-xl border border-gold-300/30" />
            <span class="absolute bottom-1 left-1 text-[10px] bg-ink-950/80 text-gold-300 px-1.5 py-0.5 rounded">new</span>
            <button
              type="button"
              class="absolute -top-2 -right-2 w-6 h-6 rounded-full bg-red-500 text-white text-xs flex items-center justify-center opacity-0 group-hover:opacity-100 transition"
              @click="removeStagedFile(idx)"
            >
              <i class="fas fa-xmark"></i>
            </button>
          </div>
        </div>
      </section>

      <p v-if="error" class="text-sm text-red-300 bg-red-400/10 border border-red-400/20 rounded-xl px-4 py-2.5">{{ error }}</p>

      <div class="flex justify-end gap-3">
        <RouterLink :to="{ name: 'products' }" class="btn-ghost">Cancel</RouterLink>
        <button type="submit" class="btn-primary flex items-center gap-2" :disabled="saving">
          <i v-if="saving" class="fas fa-circle-notch fa-spin"></i>
          {{ saving ? "Saving…" : isEdit ? "Save Changes" : "Create Product" }}
        </button>
      </div>
    </form>

    <!-- STOCK SIDEBAR (edit mode only) -->
    <aside v-if="isEdit" class="space-y-4">
      <div class="glass-panel p-5">
        <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-3">Stock</h4>
        <p class="text-3xl font-bold tabular-nums text-white">{{ currentStock }}</p>
        <p class="text-xs text-white/40 mt-1">Min stock: {{ form.minStock }}</p>

        <div class="flex flex-col gap-2 mt-4">
          <button type="button" class="btn-primary !py-2 text-sm flex items-center justify-center gap-2" @click="adjustModalOpen = true">
            <i class="fas fa-boxes-stacked"></i> Adjust Stock
          </button>
          <button type="button" class="btn-ghost !py-2 text-sm flex items-center justify-center gap-2" @click="toggleHistory">
            <i class="fas fa-clock-rotate-left"></i> {{ showHistory ? "Hide History" : "History" }}
          </button>
        </div>
      </div>

      <div v-if="showHistory" class="glass-panel p-5">
        <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-3">Movement History</h4>
        <div v-if="loadingHistory" class="text-center text-white/40 py-6 text-sm">
          <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading…
        </div>
        <p v-else-if="history.length === 0" class="text-sm text-white/40 py-4 text-center">No movements yet.</p>
        <ul v-else class="space-y-3 max-h-96 overflow-y-auto no-scrollbar">
          <li v-for="m in history" :key="m.id" class="text-sm border-b border-white/5 pb-3 last:border-0">
            <div class="flex items-center justify-between">
              <MovementTypeBadge :type="m.type" />
              <span :class="m.quantityChange >= 0 ? 'text-emerald-300' : 'text-red-300'" class="tabular-nums font-medium">
                {{ m.quantityChange >= 0 ? "+" : "" }}{{ m.quantityChange }}
              </span>
            </div>
            <p class="text-white/40 text-xs mt-1">{{ formatDate(m.createdAt) }} · {{ m.performedByEmail || "—" }}</p>
            <p v-if="m.reason" class="text-white/60 text-xs mt-1">{{ m.reason }}</p>
          </li>
        </ul>
      </div>
    </aside>
    </div>

    <StockAdjustModal
      v-if="isEdit"
      :open="adjustModalOpen"
      :product="{ id: props.id, name: form.name, stockQuantity: currentStock }"
      @close="adjustModalOpen = false"
      @adjusted="onAdjusted"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { RouterLink, useRouter } from "vue-router"
import {
  fetchCategories,
  fetchBrands,
  fetchProductById,
  createProduct,
  updateProduct,
  createBrand,
  uploadProductImages,
  deleteProductImage,
} from "../../api/catalog.js"
import { fetchProductMovements } from "../../api/inventory.js"
import { useToastStore } from "../../stores/toast.js"
import StockAdjustModal from "../../components/inventory/StockAdjustModal.vue"
import MovementTypeBadge from "../../components/inventory/MovementTypeBadge.vue"

const props = defineProps({ id: { type: String, default: null } })
const isEdit = computed(() => Boolean(props.id))
const maxImages = 6

const router = useRouter()
const toast = useToastStore()

const loading = ref(false)
const saving = ref(false)
const error = ref("")
const categories = ref([])
const brands = ref([])
const showNewBrand = ref(false)
const newBrandName = ref("")
const creatingBrand = ref(false)

const dragging = ref(false)
const fileInput = ref(null)
const existingImages = ref([])
const stagedFiles = ref([])

const currentStock = ref(0)
const adjustModalOpen = ref(false)
const showHistory = ref(false)
const loadingHistory = ref(false)
const history = ref([])

const FRAME_CATEGORY_SLUGS = ["optical-frames", "sunglasses"]

const form = reactive({
  name: "",
  sku: "",
  barcode: "",
  categoryId: "",
  brandId: "",
  description: "",
  purchasePrice: null,
  sellingPrice: null,
  vatRate: 18,
  gender: "",
  stockQuantity: 0,
  minStock: 3,
  active: true,
  frameDetails: { color: "", size: "", bridge: "", temple: "", material: "", shape: "" },
})

const needsFrameDetails = computed(() => {
  const category = categories.value.find((c) => c.id === form.categoryId)
  return category ? FRAME_CATEGORY_SLUGS.includes(category.slug) : false
})

const totalImageCount = computed(() => existingImages.value.length + stagedFiles.value.length)

function handleFiles(fileList) {
  const remaining = maxImages - totalImageCount.value
  if (remaining <= 0) {
    toast.error(`You can only have up to ${maxImages} images.`)
    return
  }
  const files = Array.from(fileList).slice(0, remaining)
  for (const file of files) {
    if (!["image/jpeg", "image/png", "image/webp"].includes(file.type)) {
      toast.error(`${file.name} is not a supported image type.`)
      continue
    }
    stagedFiles.value.push({ file, previewUrl: URL.createObjectURL(file) })
  }
}

function onDrop(event) {
  dragging.value = false
  handleFiles(event.dataTransfer.files)
}

function onFileSelect(event) {
  handleFiles(event.target.files)
  event.target.value = ""
}

function removeStagedFile(idx) {
  URL.revokeObjectURL(stagedFiles.value[idx].previewUrl)
  stagedFiles.value.splice(idx, 1)
}

async function onDeleteExistingImage(img) {
  try {
    await deleteProductImage(props.id, img.id)
    existingImages.value = existingImages.value.filter((i) => i.id !== img.id)
    toast.success("Image deleted.")
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to delete image.")
  }
}

async function onCreateBrand() {
  if (!newBrandName.value.trim()) return
  creatingBrand.value = true
  try {
    const brand = await createBrand(newBrandName.value.trim())
    if (!brands.value.some((b) => b.id === brand.id)) {
      brands.value.push(brand)
    }
    form.brandId = brand.id
    showNewBrand.value = false
    newBrandName.value = ""
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to create brand.")
  } finally {
    creatingBrand.value = false
  }
}

function buildPayload() {
  // Stock is never part of a create/update payload directly for edits — PUT no longer
  // accepts it (every change goes through the audited /inventory/adjust endpoint instead).
  // It's only included on create, to seed the initial auditable PURCHASE movement.
  const base = {
    sku: form.sku || null,
    barcode: form.barcode || null,
    name: form.name,
    description: form.description || null,
    brandId: form.brandId || null,
    categoryId: form.categoryId,
    purchasePrice: form.purchasePrice,
    sellingPrice: form.sellingPrice,
    vatRate: form.vatRate,
    gender: form.gender || null,
    minStock: form.minStock,
    active: form.active,
    frameDetails: needsFrameDetails.value ? { ...form.frameDetails } : null,
  }
  return isEdit.value ? base : { ...base, stockQuantity: form.stockQuantity }
}

async function loadHistory() {
  loadingHistory.value = true
  try {
    const data = await fetchProductMovements(props.id, { size: 50 })
    history.value = data.items
  } finally {
    loadingHistory.value = false
  }
}

function toggleHistory() {
  showHistory.value = !showHistory.value
  if (showHistory.value) {
    loadHistory()
  }
}

function onAdjusted(result) {
  currentStock.value = result.newStockQuantity
  adjustModalOpen.value = false
  if (showHistory.value) {
    loadHistory()
  }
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

async function onSubmit() {
  error.value = ""
  saving.value = true
  try {
    const payload = buildPayload()
    const productId = isEdit.value
      ? (await updateProduct(props.id, payload)).id
      : (await createProduct(payload)).id

    if (stagedFiles.value.length > 0) {
      await uploadProductImages(productId, stagedFiles.value.map((s) => s.file))
    }

    toast.success(isEdit.value ? "Product updated." : "Product created.")
    router.push({ name: "products" })
  } catch (err) {
    error.value = err.response?.data?.message || "Failed to save product."
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  const [cats, brandList] = await Promise.all([fetchCategories(), fetchBrands()])
  categories.value = cats
  brands.value = brandList

  if (isEdit.value) {
    loading.value = true
    try {
      const product = await fetchProductById(props.id)
      form.name = product.name
      form.sku = product.sku || ""
      form.barcode = product.barcode || ""
      form.categoryId = product.category?.id || ""
      form.brandId = product.brand?.id || ""
      form.description = product.description || ""
      form.purchasePrice = product.purchasePrice
      form.sellingPrice = product.sellingPrice
      form.vatRate = product.vatRate
      form.gender = product.gender || ""
      form.stockQuantity = product.stockQuantity
      form.minStock = product.minStock
      form.active = product.active
      currentStock.value = product.stockQuantity
      if (product.frameDetails) {
        Object.assign(form.frameDetails, product.frameDetails)
      }
      existingImages.value = product.images || []
    } catch (err) {
      error.value = "Failed to load product."
    } finally {
      loading.value = false
    }
  }
})
</script>
