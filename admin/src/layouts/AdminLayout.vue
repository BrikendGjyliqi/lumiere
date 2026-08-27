<template>
  <div class="min-h-screen flex">
    <aside class="w-64 shrink-0 border-r border-white/10 bg-ink-900/60 backdrop-blur-xl flex flex-col p-5">
      <div class="px-2 mb-6">
        <p class="font-display text-sm tracking-[0.3em] text-gold-300 uppercase">Lumière</p>
        <p class="text-xs text-white/40 mt-0.5">Admin Panel</p>
      </div>

      <RouterLink
        :to="{ name: 'pos' }"
        class="mb-6 flex items-center justify-center gap-2 px-4 py-3 rounded-xl bg-gradient-to-r from-gold-300 to-gold-500 text-ink-950 font-semibold shadow-glow hover:-translate-y-0.5 hover:shadow-glow-lg transition-all"
      >
        <i class="fas fa-cash-register"></i> Open POS
      </RouterLink>

      <nav class="flex-1 space-y-1">
        <RouterLink
          v-for="link in navLinks"
          :key="link.name"
          :to="link.disabled ? '' : { name: link.name }"
          class="nav-link"
          :class="[
            link.disabled ? 'opacity-50 cursor-not-allowed pointer-events-none' : '',
            !link.disabled && isActive(link.name) ? 'nav-link-active' : '',
          ]"
        >
          <i :class="link.icon" class="w-4 text-center"></i>
          <span class="flex-1">{{ link.label }}</span>
          <span v-if="link.phase" class="badge-phase">Phase {{ link.phase }}</span>
        </RouterLink>
      </nav>

      <div class="pt-4 mt-4 border-t border-white/10 px-2">
        <p class="text-xs text-white/30">LUMIÈRE Admin · Phase 8</p>
      </div>
    </aside>

    <div class="flex-1 flex flex-col min-w-0">
      <header class="relative z-30 h-16 shrink-0 border-b border-white/10 bg-ink-900/40 backdrop-blur-xl flex items-center justify-between px-6">
        <h2 class="font-display text-lg font-semibold text-white">{{ pageTitle }}</h2>

        <div class="relative">
          <button class="flex items-center gap-2 px-3 py-1.5 rounded-xl hover:bg-white/5 transition" @click="menuOpen = !menuOpen">
            <span class="w-8 h-8 rounded-full bg-gradient-to-br from-gold-300 to-gold-500 flex items-center justify-center text-ink-950 text-sm font-semibold">
              {{ initials }}
            </span>
            <span class="text-sm text-white/80">{{ authStore.user?.firstName }}</span>
            <i class="fas fa-chevron-down text-xs text-white/40"></i>
          </button>

          <div
            v-if="menuOpen"
            class="absolute right-0 mt-2 w-48 glass-panel bg-ink-900 py-2 z-20"
          >
            <div class="px-4 py-2 border-b border-white/10">
              <p class="text-sm text-white truncate">{{ authStore.user?.email }}</p>
              <p class="text-xs text-white/40">{{ authStore.user?.role }}</p>
            </div>
            <button class="w-full text-left px-4 py-2 text-sm text-red-300 hover:bg-white/5 transition flex items-center gap-2" @click="onLogout">
              <i class="fas fa-arrow-right-from-bracket"></i>
              Log out
            </button>
          </div>
        </div>
      </header>

      <main class="flex-1 p-6 overflow-y-auto">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from "vue"
import { RouterLink, RouterView, useRoute, useRouter } from "vue-router"
import { useAuthStore } from "../stores/auth.js"

const navLinks = [
  { name: "dashboard", label: "Dashboard", icon: "fas fa-gauge" },
  { name: "products", label: "Products", icon: "fas fa-glasses" },
  { name: "inventory", label: "Inventory", icon: "fas fa-boxes-stacked" },
  { name: "orders", label: "Orders", icon: "fas fa-receipt" },
  { name: "customers", label: "Customers", icon: "fas fa-users" },
  { name: "appointments", label: "Appointments", icon: "fas fa-calendar-check" },
  { name: "prescriptions", label: "Prescriptions", icon: "fas fa-file-waveform" },
  { name: "optical-orders", label: "Optical Orders", icon: "fas fa-glasses" },
  { name: "lenses", label: "Lenses", icon: "fas fa-circle-dot" },
]

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const menuOpen = ref(false)

const initials = computed(() => {
  const first = authStore.user?.firstName?.[0] || ""
  const last = authStore.user?.lastName?.[0] || ""
  return (first + last).toUpperCase() || "A"
})

const pageTitle = computed(() => {
  const match = navLinks.find((l) => l.name === route.name || route.matched.some((r) => r.name === l.name))
  if (route.name === "product-new") return "New Product"
  if (route.name === "product-edit") return "Edit Product"
  if (route.name === "order-detail") return "Order Detail"
  if (route.name === "lens-new") return "New Lens"
  if (route.name === "lens-edit") return "Edit Lens"
  if (route.name === "lens-coatings") return "Lens Coatings"
  if (route.name === "optical-order-new") return "New Optical Order"
  if (route.name === "optical-order-detail") return "Optical Order Detail"
  return match?.label || "Admin"
})

function isActive(name) {
  return route.matched.some((r) => r.name === name)
}

async function onLogout() {
  menuOpen.value = false
  await authStore.logout()
  router.replace({ name: "login" })
}

function closeMenu(event) {
  if (!event.target.closest?.(".relative")) {
    menuOpen.value = false
  }
}

onMounted(() => document.addEventListener("click", closeMenu))
onBeforeUnmount(() => document.removeEventListener("click", closeMenu))
</script>
