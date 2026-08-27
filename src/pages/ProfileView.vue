<!-- src/pages/ProfileView.vue -->
<template>
  <section class="py-16 px-6">
    <div class="max-w-7xl mx-auto">
      <!-- HEADER -->
      <div v-reveal class="opacity-0 mb-10">
        <p class="text-gold-300 text-xs tracking-widest uppercase mb-4">My Account</p>
        <h1 class="section-title text-white mb-2">
          Welcome back, <span class="text-gradient-gold">{{ firstName }}</span>.
        </h1>
      </div>

      <div class="grid lg:grid-cols-[280px_1fr] gap-8">
        <!-- SIDEBAR -->
        <aside class="glass-panel p-4 rounded-3xl h-fit lg:sticky lg:top-32">
          <div class="flex items-center gap-3 px-2 pt-2 pb-4">
            <div class="w-12 h-12 rounded-full bg-gradient-to-br from-gold-300 to-gold-400 flex items-center justify-center text-ink-950 font-bold shrink-0">
              {{ initials }}
            </div>
            <div class="min-w-0">
              <p class="text-white font-medium truncate">{{ fullName }}</p>
              <p class="text-white/50 text-xs truncate">{{ authStore.user?.email }}</p>
            </div>
          </div>

          <button type="button" class="text-gold-300 text-xs hover:text-gold-200 transition px-2 mb-4" @click="selectSection('info')">
            Edit
          </button>

          <nav class="flex items-center gap-2 overflow-x-auto no-scrollbar pb-1 lg:flex-col lg:items-stretch lg:gap-1 lg:overflow-visible lg:pb-0">
            <button
              v-for="item in navItems"
              :key="item.key"
              type="button"
              class="shrink-0 flex items-center gap-2 px-4 py-2.5 rounded-full whitespace-nowrap transition text-left lg:w-full lg:gap-3 lg:px-4 lg:py-3 lg:rounded-2xl"
              :class="section === item.key
                ? 'bg-gradient-to-r from-gold-300/15 to-gold-400/5 text-white lg:border-l-2 lg:border-gold-300'
                : 'text-white/70 hover:bg-white/[0.04] lg:border-l-2 lg:border-transparent'"
              @click="selectSection(item.key)"
            >
              <i :class="item.icon" class="w-4 text-center" aria-hidden="true"></i>
              <span class="text-sm">{{ item.label }}</span>
            </button>
          </nav>

          <button type="button" class="btn-ghost w-full mt-6" @click="onSignOut">
            <i class="fas fa-arrow-right-from-bracket mr-2" aria-hidden="true"></i> Sign out
          </button>
        </aside>

        <!-- MAIN -->
        <main class="glass-panel p-8 rounded-[2rem]">
          <component :is="currentComponent" />
        </main>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref, computed, watch } from "vue"
import { useRoute, useRouter } from "vue-router"
import { useAuthStore } from "../stores/auth.js"
import { useCartStore } from "../stores/cart.js"
import { useMeta } from "../composables/useMeta.js"

import ProfileInfoSection from "../components/profile/ProfileInfo.vue"
import OrdersSection from "../components/profile/OrdersSection.vue"
import OpticalOrdersSection from "../components/profile/OpticalOrdersSection.vue"
import WishlistSection from "../components/profile/WishlistSection.vue"
import AppointmentSection from "../components/profile/AppointmentSection.vue"
import PrescriptionsSection from "../components/profile/PrescriptionsSection.vue"
import AddressSection from "../components/profile/AddressSection.vue"
import SettingsSection from "../components/profile/SettingsSection.vue"

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()

useMeta({
  title: "My Account — Lumière",
  description: "Manage your Lumière profile, orders, wishlist, and appointments.",
})

const navItems = [
  { key: "info", label: "Profile Info", icon: "fas fa-user" },
  { key: "orders", label: "Orders", icon: "fas fa-box" },
  { key: "optical-orders", label: "Optical Orders", icon: "fas fa-glasses" },
  { key: "wishlist", label: "Wishlist", icon: "fas fa-heart" },
  { key: "appointments", label: "Appointments", icon: "fas fa-calendar-alt" },
  { key: "prescriptions", label: "Prescriptions", icon: "fas fa-file-waveform" },
  { key: "address", label: "Address Book", icon: "fas fa-map-marker-alt" },
  { key: "settings", label: "Settings", icon: "fas fa-cog" },
]

const validKeys = navItems.map((n) => n.key)

const section = ref(validKeys.includes(route.query.open) ? route.query.open : "info")

function selectSection(key) {
  section.value = key
  router.replace({ path: "/profile", query: { open: key } })
}

// keep in sync when navigated here externally while already mounted (e.g. navbar wishlist icon)
watch(
  () => route.query.open,
  (val) => {
    if (validKeys.includes(val)) section.value = val
  }
)

const fullName = computed(() => {
  const u = authStore.user
  return u ? `${u.firstName} ${u.lastName}`.trim() : ""
})
const firstName = computed(() => authStore.user?.firstName || "")
const initials = computed(() => {
  const u = authStore.user
  if (!u) return ""
  return `${u.firstName?.[0] || ""}${u.lastName?.[0] || ""}`.toUpperCase()
})

async function onSignOut() {
  await authStore.logout()
  cartStore.resetToGuest()
  router.push({ name: "home" })
}

const currentComponent = computed(() => {
  switch (section.value) {
    case "orders":
      return OrdersSection
    case "optical-orders":
      return OpticalOrdersSection
    case "wishlist":
      return WishlistSection
    case "appointments":
      return AppointmentSection
    case "prescriptions":
      return PrescriptionsSection
    case "address":
      return AddressSection
    case "settings":
      return SettingsSection
    default:
      return ProfileInfoSection
  }
})
</script>
