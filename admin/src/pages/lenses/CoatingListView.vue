<template>
  <div class="space-y-5">
    <div class="flex flex-wrap items-center gap-3 justify-between">
      <div class="flex items-center gap-3">
        <RouterLink :to="{ name: 'lenses' }" class="chip !py-2">Lenses</RouterLink>
        <RouterLink :to="{ name: 'lens-coatings' }" class="chip !py-2 chip-active">Coatings</RouterLink>
      </div>
      <button type="button" class="btn-primary flex items-center gap-2 whitespace-nowrap" @click="openNew">
        <i class="fas fa-plus"></i> New Coating
      </button>
    </div>

    <div class="glass-panel overflow-hidden">
      <table class="admin-table">
        <thead>
          <tr>
            <th>Name</th>
            <th>Extra Price</th>
            <th class="text-right">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="3" class="text-center py-10 text-white/40"><i class="fas fa-circle-notch fa-spin mr-2"></i>Loading coatings…</td>
          </tr>
          <tr v-else-if="coatings.length === 0">
            <td colspan="3" class="text-center py-14 text-white/40">No coatings yet.</td>
          </tr>
          <tr v-for="c in coatings" :key="c.id">
            <td class="text-white">{{ c.name }}</td>
            <td class="tabular-nums">€{{ Number(c.extraPrice).toFixed(2) }}</td>
            <td class="text-right">
              <div class="flex justify-end gap-2">
                <button class="w-8 h-8 rounded-lg flex items-center justify-center text-white/60 hover:text-white hover:bg-white/5 transition" title="Edit" @click="openEdit(c)">
                  <i class="fas fa-pen text-xs"></i>
                </button>
                <button class="w-8 h-8 rounded-lg flex items-center justify-center text-white/60 hover:text-red-300 hover:bg-red-400/10 transition" title="Delete" @click="confirmDelete = c">
                  <i class="fas fa-trash text-xs"></i>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- FORM MODAL -->
    <div v-if="formOpen" class="fixed inset-0 z-40 flex items-center justify-center bg-ink-950/70 backdrop-blur-sm px-6">
      <div class="glass-panel p-6 max-w-sm w-full">
        <h3 class="text-lg font-semibold text-white mb-4">{{ editing ? "Edit Coating" : "New Coating" }}</h3>
        <form class="space-y-4" @submit.prevent="onSubmit">
          <div>
            <label class="label-sm">Name *</label>
            <input v-model="form.name" type="text" required class="input-glass" placeholder="Anti-reflective" />
          </div>
          <div>
            <label class="label-sm">Extra Price *</label>
            <input v-model.number="form.extraPrice" type="number" step="0.01" min="0" required class="input-glass" />
          </div>
          <div class="flex justify-end gap-3 pt-2">
            <button type="button" class="btn-ghost" @click="formOpen = false">Cancel</button>
            <button type="submit" class="btn-primary" :disabled="saving">{{ saving ? "Saving…" : "Save" }}</button>
          </div>
        </form>
      </div>
    </div>

    <!-- DELETE CONFIRM -->
    <div v-if="confirmDelete" class="fixed inset-0 z-40 flex items-center justify-center bg-ink-950/70 backdrop-blur-sm px-6">
      <div class="glass-panel p-6 max-w-sm w-full">
        <h3 class="text-lg font-semibold text-white mb-2">Delete coating?</h3>
        <p class="text-sm text-white/60 mb-6">
          <span class="text-white">{{ confirmDelete.name }}</span> will no longer be selectable for new optical orders.
        </p>
        <div class="flex justify-end gap-3">
          <button class="btn-ghost" @click="confirmDelete = null">Cancel</button>
          <button class="btn-danger" :disabled="deleting" @click="onDelete">{{ deleting ? "Deleting…" : "Delete" }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { RouterLink } from "vue-router"
import { fetchLensCoatings, createLensCoating, updateLensCoating, deleteLensCoating } from "../../api/lenses.js"
import { useToastStore } from "../../stores/toast.js"

const toast = useToastStore()

const coatings = ref([])
const loading = ref(false)
const formOpen = ref(false)
const editing = ref(null)
const saving = ref(false)
const confirmDelete = ref(null)
const deleting = ref(false)

const form = ref({ name: "", extraPrice: null })

async function load() {
  loading.value = true
  try {
    coatings.value = await fetchLensCoatings()
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to load coatings.")
  } finally {
    loading.value = false
  }
}

function openNew() {
  editing.value = null
  form.value = { name: "", extraPrice: null }
  formOpen.value = true
}

function openEdit(coating) {
  editing.value = coating
  form.value = { name: coating.name, extraPrice: coating.extraPrice }
  formOpen.value = true
}

async function onSubmit() {
  saving.value = true
  try {
    if (editing.value) {
      await updateLensCoating(editing.value.id, form.value)
      toast.success("Coating updated.")
    } else {
      await createLensCoating(form.value)
      toast.success("Coating created.")
    }
    formOpen.value = false
    await load()
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to save coating.")
  } finally {
    saving.value = false
  }
}

async function onDelete() {
  if (!confirmDelete.value) return
  deleting.value = true
  try {
    await deleteLensCoating(confirmDelete.value.id)
    toast.success("Coating deleted.")
    confirmDelete.value = null
    await load()
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to delete coating.")
  } finally {
    deleting.value = false
  }
}

onMounted(load)
</script>
