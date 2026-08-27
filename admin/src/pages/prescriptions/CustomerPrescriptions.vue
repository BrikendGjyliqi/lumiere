<template>
  <div class="grid lg:grid-cols-[300px_1fr] gap-6">
    <!-- CUSTOMER SEARCH -->
    <aside class="glass-panel p-4 h-fit lg:sticky lg:top-6">
      <div class="relative mb-3">
        <i class="fas fa-magnifying-glass absolute left-3.5 top-1/2 -translate-y-1/2 text-white/30 text-xs"></i>
        <input v-model="q" type="text" placeholder="Search customers…" class="input-glass !py-2 pl-9 text-sm" />
      </div>
      <div v-if="loadingCustomers" class="text-center text-white/40 py-6 text-sm">
        <i class="fas fa-circle-notch fa-spin"></i>
      </div>
      <ul v-else class="space-y-1 max-h-[70vh] overflow-y-auto no-scrollbar">
        <li v-for="c in filteredCustomers" :key="c.id">
          <button
            type="button"
            class="w-full text-left px-3 py-2.5 rounded-xl transition"
            :class="selectedCustomer?.id === c.id ? 'bg-gradient-to-r from-gold-300/15 to-gold-400/5 border border-gold-300/30 text-white' : 'text-white/70 hover:bg-white/[0.04]'"
            @click="selectCustomer(c)"
          >
            <p class="text-sm font-medium">{{ c.firstName }} {{ c.lastName }}</p>
            <p class="text-xs text-white/40">{{ c.email }}</p>
          </button>
        </li>
        <li v-if="filteredCustomers.length === 0" class="text-center text-white/40 text-sm py-6">No customers found.</li>
      </ul>
    </aside>

    <!-- MAIN -->
    <div v-if="!selectedCustomer" class="glass-panel p-10 text-center text-white/40">
      <i class="fas fa-user-doctor text-2xl mb-3 block"></i>
      Select a customer to view or add a prescription.
    </div>

    <div v-else class="space-y-6">
      <div class="flex items-center justify-between">
        <div>
          <h3 class="text-lg font-semibold text-white">{{ selectedCustomer.firstName }} {{ selectedCustomer.lastName }}</h3>
          <p class="text-sm text-white/50">{{ selectedCustomer.email }}</p>
        </div>
        <button type="button" class="btn-primary flex items-center gap-2" @click="formOpen = !formOpen">
          <i class="fas fa-plus"></i> New Prescription
        </button>
      </div>

      <!-- NEW PRESCRIPTION FORM -->
      <section v-if="formOpen" class="glass-panel p-6 space-y-5">
        <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide">New Prescription</h4>

        <div class="grid sm:grid-cols-2 gap-4">
          <div>
            <label class="label-sm">Doctor Name</label>
            <input v-model="form.doctorName" type="text" class="input-glass" placeholder="Dr. Jane Smith" />
          </div>
          <div>
            <label class="label-sm">Issued Date *</label>
            <input v-model="form.issuedAt" type="date" required class="input-glass" />
          </div>
        </div>

        <div class="grid sm:grid-cols-2 gap-6">
          <!-- OD -->
          <div class="space-y-3">
            <p class="text-xs font-semibold uppercase tracking-wide text-gold-300">OD (Right Eye)</p>
            <div class="grid grid-cols-2 gap-3">
              <div><label class="label-sm">SPH</label><input v-model.number="form.odSph" type="number" step="0.25" class="input-glass" /></div>
              <div><label class="label-sm">CYL</label><input v-model.number="form.odCyl" type="number" step="0.25" class="input-glass" /></div>
              <div><label class="label-sm">Axis</label><input v-model.number="form.odAxis" type="number" min="0" max="180" class="input-glass" /></div>
              <div><label class="label-sm">Add</label><input v-model.number="form.odAdd" type="number" step="0.25" class="input-glass" /></div>
              <div><label class="label-sm">PD</label><input v-model.number="form.odPd" type="number" step="0.5" class="input-glass" /></div>
              <div><label class="label-sm">Prism</label><input v-model.number="form.odPrism" type="number" step="0.25" class="input-glass" /></div>
            </div>
            <div><label class="label-sm">Base</label><input v-model="form.odBase" type="text" class="input-glass" placeholder="e.g. IN, OUT" /></div>
          </div>

          <!-- OS -->
          <div class="space-y-3">
            <p class="text-xs font-semibold uppercase tracking-wide text-teal-200">OS (Left Eye)</p>
            <div class="grid grid-cols-2 gap-3">
              <div><label class="label-sm">SPH</label><input v-model.number="form.osSph" type="number" step="0.25" class="input-glass" /></div>
              <div><label class="label-sm">CYL</label><input v-model.number="form.osCyl" type="number" step="0.25" class="input-glass" /></div>
              <div><label class="label-sm">Axis</label><input v-model.number="form.osAxis" type="number" min="0" max="180" class="input-glass" /></div>
              <div><label class="label-sm">Add</label><input v-model.number="form.osAdd" type="number" step="0.25" class="input-glass" /></div>
              <div><label class="label-sm">PD</label><input v-model.number="form.osPd" type="number" step="0.5" class="input-glass" /></div>
              <div><label class="label-sm">Prism</label><input v-model.number="form.osPrism" type="number" step="0.25" class="input-glass" /></div>
            </div>
            <div><label class="label-sm">Base</label><input v-model="form.osBase" type="text" class="input-glass" placeholder="e.g. IN, OUT" /></div>
          </div>
        </div>

        <div class="grid sm:grid-cols-3 gap-4 pt-2 border-t border-white/10">
          <div><label class="label-sm">Binocular PD</label><input v-model.number="form.binocularPd" type="number" step="0.5" class="input-glass" /></div>
          <div><label class="label-sm">Near PD</label><input v-model.number="form.nearPd" type="number" step="0.5" class="input-glass" /></div>
          <div><label class="label-sm">Segment Height</label><input v-model.number="form.segmentHeight" type="number" step="0.5" class="input-glass" /></div>
          <div><label class="label-sm">Vertex Distance</label><input v-model.number="form.vertexDistance" type="number" step="0.5" class="input-glass" /></div>
          <div><label class="label-sm">Pantoscopic Angle</label><input v-model.number="form.pantoscopicAngle" type="number" step="0.5" class="input-glass" /></div>
          <div><label class="label-sm">Face Form Angle</label><input v-model.number="form.faceFormAngle" type="number" step="0.5" class="input-glass" /></div>
        </div>

        <div>
          <label class="label-sm">Notes</label>
          <textarea v-model="form.notes" rows="2" class="input-glass resize-none"></textarea>
        </div>

        <div class="flex justify-end gap-3">
          <button type="button" class="btn-ghost" @click="formOpen = false">Cancel</button>
          <button type="button" class="btn-primary" :disabled="saving || !form.issuedAt" @click="submitPrescription">
            {{ saving ? "Saving…" : "Save Prescription" }}
          </button>
        </div>
      </section>

      <!-- HISTORY -->
      <section>
        <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-3">History</h4>
        <div v-if="loadingHistory" class="text-center text-white/40 py-8 text-sm"><i class="fas fa-circle-notch fa-spin mr-2"></i>Loading…</div>
        <p v-else-if="history.length === 0" class="text-white/40 text-sm">No prescriptions on file yet.</p>
        <div v-else class="space-y-4">
          <div v-for="(rx, idx) in history" :key="rx.id" class="glass-panel p-5">
            <div class="flex items-center justify-between mb-4">
              <div>
                <p class="text-white font-medium">{{ formatDate(rx.issuedAt) }}</p>
                <p v-if="rx.doctorName" class="text-white/50 text-sm">{{ rx.doctorName }}</p>
              </div>
              <span v-if="idx === 0" class="text-[10px] font-bold uppercase tracking-wide text-ink-950 bg-gradient-to-r from-gold-300 to-gold-400 px-2.5 py-1 rounded-full">Most Recent</span>
            </div>
            <div class="grid grid-cols-2 gap-6 text-sm">
              <table class="w-full">
                <thead><tr class="text-white/40 text-xs"><th class="text-left font-normal pb-1">OD</th><th class="text-right font-normal pb-1">Right Eye</th></tr></thead>
                <tbody class="text-white/80">
                  <tr><td class="text-white/50">SPH</td><td class="text-right tabular-nums">{{ rx.odSph ?? "—" }}</td></tr>
                  <tr><td class="text-white/50">CYL</td><td class="text-right tabular-nums">{{ rx.odCyl ?? "—" }}</td></tr>
                  <tr><td class="text-white/50">Axis</td><td class="text-right tabular-nums">{{ rx.odAxis ?? "—" }}</td></tr>
                  <tr><td class="text-white/50">PD</td><td class="text-right tabular-nums">{{ rx.odPd ?? "—" }}</td></tr>
                </tbody>
              </table>
              <table class="w-full">
                <thead><tr class="text-white/40 text-xs"><th class="text-left font-normal pb-1">OS</th><th class="text-right font-normal pb-1">Left Eye</th></tr></thead>
                <tbody class="text-white/80">
                  <tr><td class="text-white/50">SPH</td><td class="text-right tabular-nums">{{ rx.osSph ?? "—" }}</td></tr>
                  <tr><td class="text-white/50">CYL</td><td class="text-right tabular-nums">{{ rx.osCyl ?? "—" }}</td></tr>
                  <tr><td class="text-white/50">Axis</td><td class="text-right tabular-nums">{{ rx.osAxis ?? "—" }}</td></tr>
                  <tr><td class="text-white/50">PD</td><td class="text-right tabular-nums">{{ rx.osPd ?? "—" }}</td></tr>
                </tbody>
              </table>
            </div>
            <p v-if="rx.notes" class="text-white/60 text-sm mt-4 pt-3 border-t border-white/5">{{ rx.notes }}</p>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue"
import { fetchCustomers } from "../../api/customers.js"
import { createPrescription, fetchPrescriptionHistory } from "../../api/prescriptions.js"
import { useToastStore } from "../../stores/toast.js"

const toast = useToastStore()

const customers = ref([])
const loadingCustomers = ref(false)
const q = ref("")

const filteredCustomers = computed(() => {
  const term = q.value.trim().toLowerCase()
  if (!term) return customers.value
  return customers.value.filter(
    (c) => `${c.firstName} ${c.lastName}`.toLowerCase().includes(term) || c.email.toLowerCase().includes(term)
  )
})

const selectedCustomer = ref(null)
const history = ref([])
const loadingHistory = ref(false)
const formOpen = ref(false)
const saving = ref(false)

function todayLocal() {
  // Local date components, not toISOString(): toISOString() converts to UTC first, which
  // rolls the date back a day for anyone in a positive UTC-offset zone near local midnight.
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`
}

function emptyForm() {
  return {
    doctorName: "", issuedAt: todayLocal(),
    odSph: null, odCyl: null, odAxis: null, odAdd: null, odPd: null, odPrism: null, odBase: "",
    osSph: null, osCyl: null, osAxis: null, osAdd: null, osPd: null, osPrism: null, osBase: "",
    binocularPd: null, nearPd: null, segmentHeight: null, vertexDistance: null,
    pantoscopicAngle: null, faceFormAngle: null, notes: "",
  }
}
const form = ref(emptyForm())

async function selectCustomer(c) {
  selectedCustomer.value = c
  formOpen.value = false
  form.value = emptyForm()
  await loadHistory()
}

async function loadHistory() {
  if (!selectedCustomer.value) return
  loadingHistory.value = true
  try {
    history.value = await fetchPrescriptionHistory(selectedCustomer.value.id)
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to load prescription history.")
  } finally {
    loadingHistory.value = false
  }
}

async function submitPrescription() {
  if (!selectedCustomer.value || !form.value.issuedAt) return
  saving.value = true
  try {
    await createPrescription({ customerId: selectedCustomer.value.id, ...form.value })
    toast.success("Prescription saved.")
    formOpen.value = false
    form.value = emptyForm()
    await loadHistory()
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to save prescription.")
  } finally {
    saving.value = false
  }
}

function formatDate(dateStr) {
  return new Date(dateStr + "T00:00:00").toLocaleDateString(undefined, { month: "long", day: "numeric", year: "numeric" })
}

onMounted(async () => {
  loadingCustomers.value = true
  try {
    customers.value = await fetchCustomers()
  } finally {
    loadingCustomers.value = false
  }
})
</script>
