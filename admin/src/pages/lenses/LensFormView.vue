<template>
  <div class="max-w-3xl">
    <div class="flex items-center gap-3 mb-6">
      <RouterLink :to="{ name: 'lenses' }" class="w-9 h-9 rounded-xl flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition">
        <i class="fas fa-arrow-left"></i>
      </RouterLink>
      <h3 class="text-lg font-semibold text-white">{{ isEdit ? "Edit Lens" : "New Lens" }}</h3>
    </div>

    <div v-if="loading" class="glass-panel p-10 text-center text-white/40">
      <i class="fas fa-circle-notch fa-spin mr-2"></i>Loading lens…
    </div>

    <form v-else class="glass-panel p-6 space-y-4" @submit.prevent="onSubmit">
      <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label class="label-sm">Manufacturer</label>
          <input v-model="form.manufacturer" type="text" class="input-glass" placeholder="Essilor" />
        </div>
        <div>
          <label class="label-sm">Brand / Line</label>
          <input v-model="form.brand" type="text" class="input-glass" placeholder="Varilux" />
        </div>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label class="label-sm">Lens Type *</label>
          <select v-model="form.lensType" required class="select-glass">
            <option v-for="t in LENS_TYPES" :key="t.value" :value="t.value">{{ t.label }}</option>
          </select>
        </div>
        <div>
          <label class="label-sm">Material</label>
          <select v-model="form.material" class="select-glass">
            <option value="">—</option>
            <option v-for="m in LENS_MATERIALS" :key="m" :value="m">{{ m }}</option>
          </select>
        </div>
      </div>

      <div>
        <label class="label-sm">Design</label>
        <input v-model="form.design" type="text" class="input-glass" placeholder="Standard, Premium, Ultra-thin…" />
      </div>

      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="label-sm">Diameter (mm)</label>
          <input v-model.number="form.diameter" type="number" step="0.1" class="input-glass" />
        </div>
        <div>
          <label class="label-sm">Base Curve</label>
          <input v-model.number="form.baseCurve" type="number" step="0.1" class="input-glass" />
        </div>
      </div>

      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="label-sm">Purchase Price</label>
          <input v-model.number="form.purchasePrice" type="number" step="0.01" min="0" class="input-glass" />
        </div>
        <div>
          <label class="label-sm">Selling Price *</label>
          <input v-model.number="form.sellingPrice" type="number" step="0.01" min="0" required class="input-glass" />
        </div>
      </div>

      <label v-if="isEdit" class="flex items-center gap-2 text-sm text-white/70">
        <input v-model="form.active" type="checkbox" class="accent-gold-300" />
        Active (selectable for new optical orders)
      </label>

      <div class="pt-2 space-y-3">
        <div class="flex items-center justify-between">
          <label class="label-sm !mb-0">Images</label>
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
      </div>

      <div class="flex justify-end gap-3 pt-2">
        <RouterLink :to="{ name: 'lenses' }" class="btn-ghost">Cancel</RouterLink>
        <button type="submit" class="btn-primary" :disabled="saving">{{ saving ? "Saving…" : "Save Lens" }}</button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue"
import { RouterLink, useRouter } from "vue-router"
import {
  fetchLensById,
  createLens,
  updateLens,
  uploadLensImages,
  deleteLensImage,
  LENS_TYPES,
  LENS_MATERIALS,
} from "../../api/lenses.js"
import { useToastStore } from "../../stores/toast.js"

const props = defineProps({ id: { type: String, default: null } })
const router = useRouter()
const toast = useToastStore()
const maxImages = 6

const isEdit = computed(() => !!props.id)
const loading = ref(false)
const saving = ref(false)

const dragging = ref(false)
const fileInput = ref(null)
const existingImages = ref([])
const stagedFiles = ref([])

const form = ref({
  manufacturer: "", brand: "", lensType: "SINGLE_VISION", material: "", design: "",
  diameter: null, baseCurve: null, purchasePrice: null, sellingPrice: null, active: true,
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
    await deleteLensImage(props.id, img.id)
    existingImages.value = existingImages.value.filter((i) => i.id !== img.id)
    toast.success("Image deleted.")
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to delete image.")
  }
}

async function onSubmit() {
  saving.value = true
  try {
    const lensId = isEdit.value
      ? (await updateLens(props.id, form.value)).id
      : (await createLens(form.value)).id

    if (stagedFiles.value.length > 0) {
      await uploadLensImages(lensId, stagedFiles.value.map((s) => s.file))
    }

    toast.success(isEdit.value ? "Lens updated." : "Lens created.")
    router.push({ name: "lenses" })
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to save lens.")
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  if (!isEdit.value) return
  loading.value = true
  try {
    const lens = await fetchLensById(props.id)
    form.value = {
      manufacturer: lens.manufacturer, brand: lens.brand, lensType: lens.lensType,
      material: lens.material || "", design: lens.design || "",
      diameter: lens.diameter, baseCurve: lens.baseCurve,
      purchasePrice: lens.purchasePrice, sellingPrice: lens.sellingPrice, active: lens.active,
    }
    existingImages.value = lens.images || []
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to load lens.")
  } finally {
    loading.value = false
  }
})
</script>
