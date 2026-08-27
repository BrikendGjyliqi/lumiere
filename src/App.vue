<template>
  <div class="min-h-screen bg-ink-950 text-white/90 font-sans relative overflow-x-hidden">
    <a href="#main" class="sr-only-focusable">Skip to main content</a>

    <AmbientBackground />
    <ToastHost />

    <!-- Navbar -->
    <Navbar />

    <!-- Routed pages -->
    <div id="main" tabindex="-1" class="pt-24 md:pt-28 outline-none">
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from "vue"
import Navbar from "./components/Navbar.vue"
import AmbientBackground from "./components/ui/AmbientBackground.vue"
import ToastHost from "./components/ui/ToastHost.vue"
import { useAuthStore } from "./stores/auth.js"
import { useCartStore } from "./stores/cart.js"

const authStore = useAuthStore()
const cartStore = useCartStore()

// A persisted session survives a page refresh — pull the authoritative server cart
// rather than trusting whatever's left in localStorage from a prior guest session.
onMounted(() => {
  if (authStore.isAuthenticated) {
    cartStore.fetchServerCart()
  }
})
</script>

<style scoped>
.page-enter-active,
.page-leave-active {
  transition: opacity 0.35s ease, transform 0.35s ease;
}
.page-enter-from,
.page-leave-to {
  opacity: 0;
  transform: translateY(8px);
}
</style>
