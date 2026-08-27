<template>
  <div class="space-y-5">
    <div class="glass-panel overflow-hidden">
      <div class="overflow-x-auto">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Customer</th>
              <th>Email</th>
              <th>Phone</th>
              <th>Joined</th>
              <th>Orders</th>
              <th class="text-right">Total Spent</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading">
              <td colspan="6" class="text-center py-10 text-white/40"><i class="fas fa-circle-notch fa-spin mr-2"></i>Loading customers…</td>
            </tr>
            <tr v-else-if="customers.length === 0">
              <td colspan="6" class="text-center py-14 text-white/40">No customers yet.</td>
            </tr>
            <tr v-for="c in customers" :key="c.id">
              <td class="font-medium text-white">{{ c.firstName }} {{ c.lastName }}</td>
              <td class="text-white/60">{{ c.email }}</td>
              <td class="text-white/60">{{ c.phone || "—" }}</td>
              <td class="text-white/50 whitespace-nowrap">{{ formatDate(c.createdAt) }}</td>
              <td class="tabular-nums text-white/70">{{ c.orderCount }}</td>
              <td class="tabular-nums text-right text-gold-300 font-medium">€{{ Number(c.totalSpent).toFixed(2) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { fetchCustomers } from "../../api/customers.js"

const customers = ref([])
const loading = ref(false)

function formatDate(iso) {
  return new Date(iso).toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" })
}

onMounted(async () => {
  loading.value = true
  try {
    customers.value = await fetchCustomers()
  } finally {
    loading.value = false
  }
})
</script>
