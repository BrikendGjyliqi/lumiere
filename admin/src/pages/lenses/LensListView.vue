<template>
  <div class="space-y-5">
    <div class="flex flex-wrap items-center gap-3 justify-between">
      <div class="flex items-center gap-3">
        <RouterLink :to="{ name: 'lenses' }" class="chip !py-2" :class="{ 'chip-active': true }">Lenses</RouterLink>
        <RouterLink :to="{ name: 'lens-coatings' }" class="chip !py-2">Coatings</RouterLink>
      </div>
      <RouterLink :to="{ name: 'lens-new' }" class="btn-primary flex items-center gap-2 whitespace-nowrap">
        <i class="fas fa-plus"></i> New Lens
      </RouterLink>
    </div>

    <div class="glass-panel overflow-hidden">
      <div class="overflow-x-auto">
        <table class="admin-table">
          <thead>
            <tr>
              <th></th>
              <th>Type</th>
              <th>Manufacturer / Brand</th>
              <th>Material</th>
              <th>Design</th>
              <th>Price</th>
              <th>Active</th>
              <th class="text-right">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading">
              <td colspan="8" class="text-center py-10 text-white/40"><i class="fas fa-circle-notch fa-spin mr-2"></i>Loading lenses…</td>
            </tr>
            <tr v-else-if="lenses.length === 0">
              <td colspan="8" class="text-center py-14 text-white/40">No lenses yet. Create your first one.</td>
            </tr>
            <tr v-for="l in lenses" :key="l.id" :class="{ 'opacity-50': !l.active }">
              <td>
                <img
                  v-if="l.images?.[0]?.url"
                  :src="l.images[0].url"
                  class="w-10 h-10 rounded-lg object-cover border border-white/10"
                />
                <div v-else class="w-10 h-10 rounded-lg bg-white/5 flex items-center justify-center">
                  <i class="fas fa-circle-dot text-white/20 text-xs"></i>
                </div>
              </td>
              <td class="text-white">{{ typeLabel(l.lensType) }}</td>
              <td class="text-white/70">
                <div>{{ l.manufacturer || "—" }}</div>
                <div class="text-xs text-white/40">{{ l.brand }}</div>
              </td>
              <td class="text-white/60">{{ l.material || "—" }}</td>
              <td class="text-white/60">{{ l.design || "—" }}</td>
              <td class="tabular-nums">€{{ Number(l.sellingPrice).toFixed(2) }}</td>
              <td>
                <span class="text-xs" :class="l.active ? 'text-emerald-300' : 'text-white/40'">{{ l.active ? "Active" : "Inactive" }}</span>
              </td>
              <td class="text-right">
                <div class="flex justify-end gap-2">
                  <RouterLink
                    :to="{ name: 'lens-edit', params: { id: l.id } }"
                    class="w-8 h-8 rounded-lg flex items-center justify-center text-white/60 hover:text-white hover:bg-white/5 transition"
                    title="Edit"
                  >
                    <i class="fas fa-pen text-xs"></i>
                  </RouterLink>
                  <button
                    class="w-8 h-8 rounded-lg flex items-center justify-center text-white/60 hover:text-red-300 hover:bg-red-400/10 transition"
                    title="Deactivate"
                    :disabled="!l.active"
                    @click="confirmDelete = l"
                  >
                    <i class="fas fa-trash text-xs"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="confirmDelete" class="fixed inset-0 z-40 flex items-center justify-center bg-ink-950/70 backdrop-blur-sm px-6">
      <div class="glass-panel p-6 max-w-sm w-full">
        <h3 class="text-lg font-semibold text-white mb-2">Deactivate lens?</h3>
        <p class="text-sm text-white/60 mb-6">
          <span class="text-white">{{ typeLabel(confirmDelete.lensType) }} — {{ confirmDelete.brand }}</span>
          will no longer be selectable for new optical orders. Past orders referencing it are unaffected.
        </p>
        <div class="flex justify-end gap-3">
          <button class="btn-ghost" @click="confirmDelete = null">Cancel</button>
          <button class="btn-danger" :disabled="deleting" @click="onDelete">
            {{ deleting ? "Deactivating…" : "Deactivate" }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { RouterLink } from "vue-router"
import { fetchLenses, deleteLens, LENS_TYPES } from "../../api/lenses.js"
import { useToastStore } from "../../stores/toast.js"

const toast = useToastStore()

const lenses = ref([])
const loading = ref(false)
const confirmDelete = ref(null)
const deleting = ref(false)

function typeLabel(type) {
  return LENS_TYPES.find((t) => t.value === type)?.label || type
}

async function load() {
  loading.value = true
  try {
    lenses.value = await fetchLenses()
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to load lenses.")
  } finally {
    loading.value = false
  }
}

async function onDelete() {
  if (!confirmDelete.value) return
  deleting.value = true
  try {
    await deleteLens(confirmDelete.value.id)
    toast.success("Lens deactivated.")
    confirmDelete.value = null
    await load()
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to deactivate lens.")
  } finally {
    deleting.value = false
  }
}

onMounted(load)
</script>
