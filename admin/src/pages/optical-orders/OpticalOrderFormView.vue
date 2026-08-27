<template>
  <div class="max-w-6xl">
    <div class="flex items-center gap-3 mb-6">
      <RouterLink :to="{ name: 'optical-orders' }" class="w-9 h-9 rounded-xl flex items-center justify-center text-white/50 hover:text-white hover:bg-white/5 transition">
        <i class="fas fa-arrow-left"></i>
      </RouterLink>
      <h3 class="text-lg font-semibold text-white">New Optical Order</h3>
    </div>

    <div class="grid gap-6 lg:grid-cols-[1fr_320px]">
      <div class="space-y-6">
        <!-- STEP 1: CUSTOMER -->
        <section class="glass-panel p-6">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">1. Customer</h4>
          <div v-if="selectedCustomer" class="flex items-center justify-between bg-white/[0.03] rounded-xl px-4 py-3">
            <div>
              <p class="text-white font-medium">{{ selectedCustomer.firstName }} {{ selectedCustomer.lastName }}</p>
              <p class="text-white/50 text-sm">{{ selectedCustomer.email }}</p>
            </div>
            <button type="button" class="btn-ghost !py-1.5 !px-3 text-xs" @click="changeCustomer">Change</button>
          </div>
          <div v-else>
            <div class="relative mb-3">
              <i class="fas fa-magnifying-glass absolute left-3.5 top-1/2 -translate-y-1/2 text-white/30 text-xs"></i>
              <input v-model="customerQuery" type="text" placeholder="Search customers by name or email…" class="input-glass !py-2 pl-9 text-sm" />
            </div>
            <ul class="max-h-56 overflow-y-auto no-scrollbar space-y-1">
              <li v-for="c in filteredCustomers" :key="c.id">
                <button type="button" class="w-full text-left px-3 py-2.5 rounded-xl text-white/70 hover:bg-white/[0.04] transition" @click="selectCustomer(c)">
                  <p class="text-sm font-medium text-white">{{ c.firstName }} {{ c.lastName }}</p>
                  <p class="text-xs text-white/40">{{ c.email }}</p>
                </button>
              </li>
              <li v-if="filteredCustomers.length === 0" class="text-center text-white/40 text-sm py-4">No customers found.</li>
            </ul>
          </div>
        </section>

        <!-- STEP 2: FRAME -->
        <section class="glass-panel p-6" :class="{ 'opacity-40 pointer-events-none': !selectedCustomer }">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">2. Frame</h4>
          <div v-if="selectedFrame" class="flex items-center gap-4 bg-white/[0.03] rounded-xl px-4 py-3">
            <img v-if="selectedFrame.imageUrl" :src="selectedFrame.imageUrl" :alt="selectedFrame.name" class="w-12 h-12 rounded-lg object-cover border border-white/10" />
            <div class="flex-1">
              <p class="text-white font-medium">{{ selectedFrame.name }}</p>
              <p class="text-white/40 text-xs">{{ selectedFrame.stockQuantity }} in stock · €{{ Number(selectedFrame.sellingPrice).toFixed(2) }}</p>
            </div>
            <button type="button" class="btn-ghost !py-1.5 !px-3 text-xs" @click="selectedFrame = null">Change</button>
          </div>
          <div v-else>
            <div class="relative mb-3">
              <i class="fas fa-magnifying-glass absolute left-3.5 top-1/2 -translate-y-1/2 text-white/30 text-xs"></i>
              <input v-model="frameQuery" type="text" placeholder="Search frames or sunglasses…" class="input-glass !py-2 pl-9 text-sm" @input="onFrameSearch" />
            </div>
            <div v-if="frameLoading" class="text-center text-white/40 text-sm py-4"><i class="fas fa-circle-notch fa-spin mr-2"></i>Searching…</div>
            <ul v-else class="max-h-56 overflow-y-auto no-scrollbar space-y-1">
              <li v-for="f in frameResults" :key="f.id">
                <button
                  type="button"
                  class="w-full text-left flex items-center gap-3 px-3 py-2 rounded-xl hover:bg-white/[0.04] transition"
                  :disabled="f.stockQuantity <= 0"
                  :class="{ 'opacity-40 cursor-not-allowed': f.stockQuantity <= 0 }"
                  @click="selectedFrame = f"
                >
                  <img v-if="f.imageUrl" :src="f.imageUrl" :alt="f.name" class="w-9 h-9 rounded-lg object-cover border border-white/10" />
                  <div class="flex-1 min-w-0">
                    <p class="text-sm text-white truncate">{{ f.name }}</p>
                    <p class="text-xs text-white/40">{{ f.stockQuantity }} in stock · €{{ Number(f.sellingPrice).toFixed(2) }}</p>
                  </div>
                </button>
              </li>
              <li v-if="!frameLoading && frameResults.length === 0" class="text-center text-white/40 text-sm py-4">
                {{ frameQuery ? "No frames found." : "Search for a frame or sunglasses by name." }}
              </li>
            </ul>
          </div>
        </section>

        <!-- STEP 3: PRESCRIPTION -->
        <section class="glass-panel p-6" :class="{ 'opacity-40 pointer-events-none': !selectedCustomer }">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">3. Prescription</h4>
          <div v-if="prescriptionsLoading" class="text-center text-white/40 text-sm py-4"><i class="fas fa-circle-notch fa-spin mr-2"></i>Loading…</div>
          <div v-else-if="prescriptions.length === 0" class="text-sm text-white/50 bg-white/[0.03] rounded-xl px-4 py-3">
            No prescription on file for this customer.
            <RouterLink v-if="selectedCustomer" :to="{ name: 'prescriptions' }" class="text-gold-300 hover:text-gold-200 ml-1">Add one →</RouterLink>
          </div>
          <div v-else class="space-y-2">
            <select v-model="prescriptionId" class="select-glass text-sm">
              <option :value="null">No prescription for this order</option>
              <option v-for="p in prescriptions" :key="p.id" :value="p.id">
                {{ formatDate(p.issuedAt) }} — {{ p.doctorName || "Unknown doctor" }}
              </option>
            </select>
            <div v-if="selectedPrescription" class="grid grid-cols-2 gap-4 text-xs bg-white/[0.03] rounded-xl px-4 py-3">
              <div>
                <p class="text-white/40 uppercase tracking-wide mb-1">OD</p>
                <p class="text-white/70">SPH {{ selectedPrescription.odSph ?? "—" }} · CYL {{ selectedPrescription.odCyl ?? "—" }} · Axis {{ selectedPrescription.odAxis ?? "—" }}</p>
              </div>
              <div>
                <p class="text-white/40 uppercase tracking-wide mb-1">OS</p>
                <p class="text-white/70">SPH {{ selectedPrescription.osSph ?? "—" }} · CYL {{ selectedPrescription.osCyl ?? "—" }} · Axis {{ selectedPrescription.osAxis ?? "—" }}</p>
              </div>
            </div>
          </div>
        </section>

        <!-- STEP 4: LENSES & COATINGS -->
        <section class="glass-panel p-6" :class="{ 'opacity-40 pointer-events-none': !selectedFrame }">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">4. Lenses &amp; Coatings</h4>

          <label class="flex items-center gap-2 text-sm text-white/70 mb-4">
            <input v-model="sameForBothEyes" type="checkbox" class="accent-gold-300" />
            Same lens for both eyes
          </label>

          <div class="grid sm:grid-cols-2 gap-4 mb-5">
            <div>
              <label class="label-sm">Right Lens (OD) *</label>
              <select v-model="rightLensId" class="select-glass text-sm" @change="onRightLensChange">
                <option :value="null" disabled>Select a lens</option>
                <option v-for="l in activeLenses" :key="l.id" :value="l.id">
                  {{ l.brand }} — {{ lensTypeLabel(l.lensType) }} ({{ l.material || "—" }}) · €{{ Number(l.sellingPrice).toFixed(2) }}
                </option>
              </select>
            </div>
            <div>
              <label class="label-sm">Left Lens (OS) *</label>
              <select v-model="leftLensId" :disabled="sameForBothEyes" class="select-glass text-sm">
                <option :value="null" disabled>Select a lens</option>
                <option v-for="l in activeLenses" :key="l.id" :value="l.id">
                  {{ l.brand }} — {{ lensTypeLabel(l.lensType) }} ({{ l.material || "—" }}) · €{{ Number(l.sellingPrice).toFixed(2) }}
                </option>
              </select>
            </div>
          </div>

          <label class="label-sm mb-2 block">Coatings</label>
          <div class="grid sm:grid-cols-2 gap-2">
            <label v-for="c in coatings" :key="c.id" class="flex items-center justify-between gap-2 text-sm text-white/70 bg-white/[0.03] rounded-xl px-3 py-2 cursor-pointer">
              <span class="flex items-center gap-2">
                <input type="checkbox" :value="c.id" v-model="coatingIds" class="accent-gold-300" />
                {{ c.name }}
              </span>
              <span class="tabular-nums text-white/50">+€{{ Number(c.extraPrice).toFixed(2) }}</span>
            </label>
          </div>
        </section>

        <section class="glass-panel p-6">
          <label class="label-sm">Notes</label>
          <textarea v-model="notes" rows="2" class="input-glass resize-none" placeholder="Optional notes…"></textarea>
        </section>
      </div>

      <!-- LIVE TOTAL SIDEBAR -->
      <aside class="space-y-6 lg:sticky lg:top-6 h-fit">
        <section class="glass-panel p-5">
          <h4 class="text-sm font-semibold text-white/80 uppercase tracking-wide mb-4">Order Summary</h4>
          <div class="space-y-2 text-sm mb-4">
            <div class="flex justify-between text-white/60"><span>Frame</span><span class="tabular-nums">{{ selectedFrame ? "€" + Number(selectedFrame.sellingPrice).toFixed(2) : "—" }}</span></div>
            <div class="flex justify-between text-white/60"><span>Right Lens</span><span class="tabular-nums">{{ rightLens ? "€" + Number(rightLens.sellingPrice).toFixed(2) : "—" }}</span></div>
            <div class="flex justify-between text-white/60"><span>Left Lens</span><span class="tabular-nums">{{ leftLens ? "€" + Number(leftLens.sellingPrice).toFixed(2) : "—" }}</span></div>
            <div v-for="c in selectedCoatings" :key="c.id" class="flex justify-between text-white/60">
              <span>{{ c.name }}</span><span class="tabular-nums">€{{ Number(c.extraPrice).toFixed(2) }}</span>
            </div>
            <div class="flex justify-between text-white font-semibold text-base pt-2 border-t border-white/10">
              <span>Total</span><span class="tabular-nums text-gold-300">€{{ total.toFixed(2) }}</span>
            </div>
          </div>

          <div class="mb-4">
            <label class="label-sm">Deposit Paid</label>
            <input v-model.number="depositPaid" type="number" step="0.01" min="0" :max="total" class="input-glass !py-2 text-sm" />
          </div>
          <div class="flex justify-between text-sm text-white/60 mb-5">
            <span>Remaining</span>
            <span class="tabular-nums" :class="remaining > 0 ? 'text-amber-300' : 'text-emerald-300'">€{{ remaining.toFixed(2) }}</span>
          </div>

          <button type="button" class="btn-primary w-full" :disabled="!canSubmit || saving" @click="submit">
            {{ saving ? "Creating…" : "Create Optical Order" }}
          </button>
          <p v-if="!canSubmit" class="text-xs text-white/40 mt-2">Select a customer, frame, and both lenses to continue.</p>
        </section>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from "vue"
import { RouterLink, useRouter } from "vue-router"
import { fetchCustomers } from "../../api/customers.js"
import { fetchProducts } from "../../api/catalog.js"
import { fetchPrescriptionHistory } from "../../api/prescriptions.js"
import { fetchLenses, fetchLensCoatings, LENS_TYPES } from "../../api/lenses.js"
import { createOpticalOrder } from "../../api/opticalOrders.js"
import { useToastStore } from "../../stores/toast.js"

const router = useRouter()
const toast = useToastStore()

// STEP 1: customer
const customers = ref([])
const customerQuery = ref("")
const selectedCustomer = ref(null)
const filteredCustomers = computed(() => {
  const term = customerQuery.value.trim().toLowerCase()
  if (!term) return customers.value
  return customers.value.filter(
    (c) => `${c.firstName} ${c.lastName}`.toLowerCase().includes(term) || c.email.toLowerCase().includes(term)
  )
})
function selectCustomer(c) {
  selectedCustomer.value = c
}
function changeCustomer() {
  selectedCustomer.value = null
  selectedFrame.value = null
  prescriptions.value = []
  prescriptionId.value = null
}

// STEP 2: frame — filtered to Optical Frames / Sunglasses categories only
const FRAME_CATEGORY_SLUGS = new Set(["optical-frames", "sunglasses"])
const frameQuery = ref("")
const frameResults = ref([])
const frameLoading = ref(false)
const selectedFrame = ref(null)
let frameSearchTimeout = null

function onFrameSearch() {
  clearTimeout(frameSearchTimeout)
  frameSearchTimeout = setTimeout(searchFrames, 300)
}
async function searchFrames() {
  frameLoading.value = true
  try {
    const data = await fetchProducts({ q: frameQuery.value || undefined, size: 50 })
    frameResults.value = data.items.filter((p) => FRAME_CATEGORY_SLUGS.has(p.category?.slug))
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to search frames.")
  } finally {
    frameLoading.value = false
  }
}

// STEP 3: prescription
const prescriptions = ref([])
const prescriptionsLoading = ref(false)
const prescriptionId = ref(null)
const selectedPrescription = computed(() => prescriptions.value.find((p) => p.id === prescriptionId.value) || null)

watch(selectedCustomer, async (customer) => {
  prescriptions.value = []
  prescriptionId.value = null
  if (!customer) return
  prescriptionsLoading.value = true
  try {
    prescriptions.value = await fetchPrescriptionHistory(customer.id)
    if (prescriptions.value.length > 0) prescriptionId.value = prescriptions.value[0].id
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to load prescriptions.")
  } finally {
    prescriptionsLoading.value = false
  }
})

// STEP 4: lenses & coatings
const activeLenses = ref([])
const coatings = ref([])
const sameForBothEyes = ref(true)
const rightLensId = ref(null)
const leftLensId = ref(null)
const coatingIds = ref([])

const rightLens = computed(() => activeLenses.value.find((l) => l.id === rightLensId.value) || null)
const leftLens = computed(() => activeLenses.value.find((l) => l.id === leftLensId.value) || null)
const selectedCoatings = computed(() => coatings.value.filter((c) => coatingIds.value.includes(c.id)))

function onRightLensChange() {
  if (sameForBothEyes.value) leftLensId.value = rightLensId.value
}
watch(sameForBothEyes, (same) => {
  if (same) leftLensId.value = rightLensId.value
})

function lensTypeLabel(type) {
  return LENS_TYPES.find((t) => t.value === type)?.label || type
}

const notes = ref("")
const depositPaid = ref(0)
const saving = ref(false)

const total = computed(() => {
  let sum = 0
  if (selectedFrame.value) sum += Number(selectedFrame.value.sellingPrice)
  if (rightLens.value) sum += Number(rightLens.value.sellingPrice)
  if (leftLens.value) sum += Number(leftLens.value.sellingPrice)
  for (const c of selectedCoatings.value) sum += Number(c.extraPrice)
  return sum
})
const remaining = computed(() => Math.max(0, total.value - (Number(depositPaid.value) || 0)))

const canSubmit = computed(() => selectedCustomer.value && selectedFrame.value && rightLensId.value && leftLensId.value)

async function submit() {
  if (!canSubmit.value) return
  saving.value = true
  try {
    const order = await createOpticalOrder({
      customerId: selectedCustomer.value.id,
      frameProductId: selectedFrame.value.id,
      prescriptionId: prescriptionId.value,
      rightLensId: rightLensId.value,
      leftLensId: leftLensId.value,
      coatingIds: coatingIds.value,
      depositPaid: depositPaid.value || 0,
      notes: notes.value || undefined,
    })
    toast.success(`Optical order ${order.orderNumber} created.`)
    router.push({ name: "optical-order-detail", params: { id: order.id } })
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to create optical order.")
  } finally {
    saving.value = false
  }
}

function formatDate(dateStr) {
  return new Date(dateStr + "T00:00:00").toLocaleDateString(undefined, { month: "short", day: "numeric", year: "numeric" })
}

onMounted(async () => {
  const [customersData, lensesData, coatingsData] = await Promise.all([
    fetchCustomers().catch(() => []),
    fetchLenses().catch(() => []),
    fetchLensCoatings().catch(() => []),
  ])
  customers.value = customersData
  activeLenses.value = lensesData.filter((l) => l.active)
  coatings.value = coatingsData
})
</script>
