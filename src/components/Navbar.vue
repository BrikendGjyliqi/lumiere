<template>
  <nav
    ref="navRootRef"
    class="fixed top-4 left-1/2 -translate-x-1/2 z-50 w-[min(1200px,calc(100%-2rem))]"
  >
    <div class="glass-panel rounded-full h-16 px-6 flex items-center justify-between gap-4">
      <!-- LOGO -->
      <router-link
        to="/"
        class="flex items-center gap-2 shrink-0"
        @click="closeAll"
      >
        <svg
          width="26"
          height="20"
          viewBox="0 0 32 20"
          fill="none"
          xmlns="http://www.w3.org/2000/svg"
          class="text-gold-300 shrink-0"
          aria-hidden="true"
        >
          <circle cx="8" cy="10" r="7" stroke="currentColor" stroke-width="1.8" />
          <circle cx="24" cy="10" r="7" stroke="currentColor" stroke-width="1.8" />
          <path d="M15 8.5c0-1.4 1-2.3 1.9-2.3.9 0 1.9.9 1.9 2.3" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
          <path d="M1 7.5L0 5.5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
          <path d="M31 7.5l1-2" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
        </svg>
        <span class="font-display text-xl font-bold tracking-tight text-white">
          Lumi<span class="text-gradient-gold">è</span>re
        </span>
      </router-link>

      <!-- CENTER: NAV LINKS -->
      <Transition name="links-fade">
        <div v-if="!searchOpen" class="hidden md:flex items-center gap-8">
          <router-link
            v-for="link in navLinks"
            :key="link.to"
            :to="link.to"
            class="nav-link"
            :class="[
              { 'nav-link-active': isActive(link) },
              link.cta
                ? 'bg-gold-300/10 border border-gold-300/30 rounded-full px-5 py-1.5 hover:bg-gold-300/20 hover:border-gold-300/60'
                : '',
            ]"
          >
            {{ link.label }}
          </router-link>
        </div>
      </Transition>

      <!-- CENTER: INLINE SEARCH -->
      <Transition name="search-slide">
        <div v-if="searchOpen" class="relative flex-1 min-w-0 mx-2 md:mx-6 flex items-center gap-2">
          <input
            ref="searchInputRef"
            v-model="searchQuery"
            type="text"
            placeholder="Search glasses..."
            aria-label="Search glasses"
            autocomplete="off"
            class="input-glass py-2.5"
            @keyup.enter="submitSearch"
          />
          <button
            type="button"
            class="flex items-center justify-center w-10 h-10 rounded-full glass-panel text-white/80 hover:text-white hover:border-gold-300/50 transition-all shrink-0"
            aria-label="Submit search"
            @click="submitSearch"
          >
            <i class="fas fa-search text-sm" aria-hidden="true"></i>
          </button>

          <!-- AUTOCOMPLETE DROPDOWN -->
          <div
            v-if="searchMatches.length"
            class="glass-panel absolute top-full left-0 w-full mt-2 z-50 rounded-2xl overflow-hidden p-2"
          >
            <button
              v-for="match in searchMatches"
              :key="match.id"
              type="button"
              class="w-full flex items-center gap-3 px-3 py-2 rounded-xl text-left hover:bg-white/[0.06] transition"
              @click="selectMatch(match)"
            >
              <img
                v-if="match.image"
                :src="match.image"
                alt=""
                aria-hidden="true"
                class="w-10 h-10 rounded-lg object-cover shrink-0"
              />
              <div v-else class="w-10 h-10 rounded-lg bg-white/5 flex items-center justify-center shrink-0">
                <i class="fas fa-glasses text-white/20 text-xs" aria-hidden="true"></i>
              </div>
              <span class="min-w-0 flex-1">
                <span class="block text-sm text-white line-clamp-1">{{ match.name }}</span>
                <span class="block text-xs text-white/50">{{ match.categoryName }}</span>
              </span>
              <span class="text-gold-300 text-sm font-medium tabular-nums shrink-0">€{{ match.sellingPrice.toFixed(2) }}</span>
            </button>
          </div>
        </div>
      </Transition>

      <!-- RIGHT CLUSTER -->
      <div class="flex items-center gap-3 shrink-0">
        <button
          type="button"
          class="flex items-center justify-center w-10 h-10 rounded-full glass-panel text-white/80 hover:text-white hover:border-gold-300/50 transition-all"
          :aria-expanded="searchOpen"
          aria-label="Toggle search"
          @click="toggleSearch"
        >
          <i class="fas" :class="searchOpen ? 'fa-times' : 'fa-search'" aria-hidden="true"></i>
        </button>

        <router-link
          :to="{ path: '/profile', query: { open: 'wishlist' } }"
          class="relative flex items-center justify-center w-10 h-10 rounded-full glass-panel text-white/80 hover:text-white hover:border-gold-300/50 transition-all"
          aria-label="Wishlist"
        >
          <i class="fas fa-heart" aria-hidden="true"></i>
          <span
            v-if="wishlistCount > 0"
            class="absolute -top-1 -right-1 min-w-[1.25rem] h-5 px-1 rounded-full bg-gradient-to-r from-gold-300 to-gold-400 text-ink-950 text-[11px] font-bold tabular-nums flex items-center justify-center"
          >
            {{ wishlistCount }}
          </span>
        </router-link>

        <router-link
          to="/profile"
          class="flex items-center justify-center w-10 h-10 rounded-full glass-panel text-white/80 hover:text-white hover:border-gold-300/50 transition-all"
          aria-label="Profile"
        >
          <i class="fas fa-user" aria-hidden="true"></i>
        </router-link>

        <router-link
          to="/cart"
          class="relative flex items-center justify-center w-10 h-10 rounded-full glass-panel text-white/80 hover:text-white hover:border-gold-300/50 transition-all"
          aria-label="Cart"
        >
          <i class="fas fa-shopping-cart" aria-hidden="true"></i>
          <span
            v-if="cartCount > 0"
            class="absolute -top-1 -right-1 min-w-[1.25rem] h-5 px-1 rounded-full bg-gradient-to-r from-gold-300 to-gold-400 text-ink-950 text-[11px] font-bold tabular-nums flex items-center justify-center"
            :class="{ 'animate-badge-pulse': cartPulse }"
          >
            {{ cartCount }}
          </span>
        </router-link>

        <!-- BURGER (mobile) -->
        <button
          type="button"
          class="flex items-center justify-center w-10 h-10 rounded-full glass-panel text-white/80 hover:text-white hover:border-gold-300/50 transition-all md:hidden"
          aria-label="Toggle menu"
          :aria-expanded="mobileOpen"
          @click="mobileOpen = !mobileOpen"
        >
          <span class="burger" :class="{ 'burger-open': mobileOpen }">
            <span></span>
            <span></span>
            <span></span>
          </span>
        </button>
      </div>
    </div>
  </nav>

  <MobileMenu :open="mobileOpen" @close="mobileOpen = false" />
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from "vue"
import { useRouter, useRoute } from "vue-router"
import { useCartStore } from "../stores/cart.js"
import { useWishlistStore } from "../stores/wishlist.js"
import { fetchProducts } from "../data/products.js"
import MobileMenu from "./MobileMenu.vue"

const router = useRouter()
const route = useRoute()
const cart = useCartStore()
const wishlist = useWishlistStore()

const navLinks = [
  { label: "Home", to: "/", match: (r) => r.path === "/" && !r.hash },
  { label: "About Us", to: "/#about", match: (r) => r.hash === "#about" },
  { label: "Contact", to: "/#contact", match: (r) => r.hash === "#contact" },
  { label: "Shop", to: "/shop", match: (r) => r.path.startsWith("/shop"), cta: true },
]

function isActive(link) {
  return link.match(route)
}

// SEARCH
const searchOpen = ref(false)
const searchQuery = ref("")
const searchInputRef = ref(null)
const navRootRef = ref(null)

function toggleSearch() {
  searchOpen.value = !searchOpen.value
  if (searchOpen.value) {
    nextTick(() => searchInputRef.value?.focus())
  } else {
    searchQuery.value = ""
  }
}

function closeSearch() {
  if (!searchOpen.value) return
  searchOpen.value = false
  searchQuery.value = ""
}

const searchMatches = ref([])
let searchDebounce = null

watch(searchQuery, (value) => {
  clearTimeout(searchDebounce)
  const q = value.trim()
  if (!q) {
    searchMatches.value = []
    return
  }
  searchDebounce = setTimeout(async () => {
    try {
      const data = await fetchProducts({ q, size: 5 })
      searchMatches.value = data.items
    } catch {
      searchMatches.value = []
    }
  }, 250)
})

function selectMatch(match) {
  router.push("/product/" + match.id)
  closeSearch()
}

function submitSearch() {
  const q = searchQuery.value.trim()
  if (q) {
    router.push({ path: "/shop", query: { q } })
  }
  closeSearch()
}

function onDocMouseDown(e) {
  if (searchOpen.value && navRootRef.value && !navRootRef.value.contains(e.target)) {
    closeSearch()
  }
}

function onDocKeydown(e) {
  if (e.key === "Escape" && searchOpen.value) {
    closeSearch()
  }
}

onMounted(() => {
  document.addEventListener("mousedown", onDocMouseDown)
  document.addEventListener("keydown", onDocKeydown)
})

onUnmounted(() => {
  document.removeEventListener("mousedown", onDocMouseDown)
  document.removeEventListener("keydown", onDocKeydown)
})

// MOBILE MENU
const mobileOpen = ref(false)

function closeAll() {
  closeSearch()
  mobileOpen.value = false
}

// WISHLIST
const wishlistCount = computed(() => wishlist.items.length)

// CART
const cartCount = computed(() => cart.count)

const cartPulse = ref(false)
let pulseTimer = null
watch(cartCount, (next, prev) => {
  if (next > prev) {
    cartPulse.value = true
    clearTimeout(pulseTimer)
    pulseTimer = setTimeout(() => {
      cartPulse.value = false
    }, 650)
  }
})
</script>

<style scoped>
.nav-link {
  position: relative;
  padding-bottom: 4px;
  color: rgba(255, 255, 255, 0.7);
  font-weight: 500;
  transition: color 0.2s ease;
}

.nav-link::after {
  content: "";
  position: absolute;
  left: 0;
  bottom: 0;
  height: 1px;
  width: 100%;
  background: linear-gradient(to right, #efd196, #dbb56b);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.25s ease;
}

.nav-link:hover {
  color: #fff;
}

.nav-link:hover::after {
  transform: scaleX(1);
}

.nav-link-active {
  color: #fff;
}

.nav-link-active::after {
  transform: scaleX(1);
}

/* nav links fade */
.links-fade-enter-active,
.links-fade-leave-active {
  transition: opacity 0.2s ease;
}
.links-fade-enter-from,
.links-fade-leave-to {
  opacity: 0;
}

/* search slide */
.search-slide-enter-active,
.search-slide-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
  transform-origin: right center;
}
.search-slide-enter-from,
.search-slide-leave-to {
  opacity: 0;
  transform: scaleX(0.85) translateX(8px);
}
.search-slide-enter-to,
.search-slide-leave-from {
  opacity: 1;
  transform: scaleX(1) translateX(0);
}

/* burger */
.burger {
  position: relative;
  display: inline-block;
  width: 18px;
  height: 14px;
}
.burger span {
  position: absolute;
  left: 0;
  width: 100%;
  height: 2px;
  border-radius: 2px;
  background: currentColor;
  transition: transform 0.3s ease, opacity 0.2s ease, top 0.3s ease;
}
.burger span:nth-child(1) {
  top: 0;
}
.burger span:nth-child(2) {
  top: 6px;
}
.burger span:nth-child(3) {
  top: 12px;
}
.burger-open span:nth-child(1) {
  top: 6px;
  transform: rotate(45deg);
}
.burger-open span:nth-child(2) {
  opacity: 0;
}
.burger-open span:nth-child(3) {
  top: 6px;
  transform: rotate(-45deg);
}

/* cart badge pulse */
.animate-badge-pulse {
  animation: badgePulse 0.6s ease;
}
@keyframes badgePulse {
  0% {
    transform: scale(1);
  }
  30% {
    transform: scale(1.35);
  }
  60% {
    transform: scale(0.95);
  }
  100% {
    transform: scale(1);
  }
}
</style>
