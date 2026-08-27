<template>
  <div>
    <div class="flex items-center justify-between mb-8">
      <h2 class="font-display text-2xl font-bold text-white">Wishlist</h2>
      <span class="text-white/50 text-sm">{{ products.length }} saved</span>
    </div>

    <!-- EMPTY -->
    <div v-if="products.length === 0" v-reveal class="opacity-0 glass-panel p-16 rounded-[2rem] text-center max-w-lg mx-auto">
      <svg width="64" height="64" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" class="text-gold-300 mx-auto mb-6" aria-hidden="true">
        <path
          d="M12 21s-7.5-4.6-10-9.2C.5 8.2 2.3 4.5 6 4c2-.3 3.7.7 6 3 2.3-2.3 4-3.3 6-3 3.7.5 5.5 4.2 4 7.8-2.5 4.6-10 9.2-10 9.2Z"
          stroke="currentColor"
          stroke-width="1.5"
          stroke-linejoin="round"
        />
      </svg>
      <p class="text-white font-medium mb-2">You haven't saved anything yet.</p>
      <p class="text-white/50 text-sm mb-6">Tap the heart on any product to save it here.</p>
      <router-link to="/shop" class="btn-primary">Browse Collection</router-link>
    </div>

    <!-- GRID -->
    <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
      <div
        v-for="(product, index) in products"
        :key="product.id"
        v-reveal
        class="opacity-0 glass-panel p-4 rounded-3xl"
        :style="{ animationDelay: index * 60 + 'ms' }"
      >
        <router-link :to="'/product/' + product.id" class="block">
          <div class="relative aspect-[4/5] rounded-2xl overflow-hidden bg-ink-900">
            <img :src="product.image" :alt="product.name" loading="lazy" decoding="async" class="w-full h-full object-cover" />
            <button
              type="button"
              class="absolute top-3 right-3 w-11 h-11 sm:w-8 sm:h-8 rounded-full glass-panel flex items-center justify-center text-gold-300"
              aria-label="Remove from wishlist"
              @click.stop.prevent="removeFromWishlist(product.id)"
            >
              <i class="fas fa-heart text-sm"></i>
            </button>
          </div>
          <p class="text-white/50 text-xs uppercase tracking-widest mt-3">{{ product.categoryName }}</p>
          <p class="text-white font-medium line-clamp-1">{{ product.name }}</p>
          <p class="text-gold-300 font-semibold tabular-nums mt-1">€{{ product.sellingPrice.toFixed(2) }}</p>
        </router-link>

        <button type="button" class="btn-glass w-full mt-4 py-2.5 text-sm" @click="moveToCart(product)">
          Move to cart
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from "vue"
import { useWishlistStore } from "../../stores/wishlist.js"
import { useCartStore } from "../../stores/cart.js"
import { useToastStore } from "../../stores/toast.js"
import { fetchProductById } from "../../data/products.js"

const wishlist = useWishlistStore()
const cart = useCartStore()
const toast = useToastStore()

const products = ref([])

// Wishlist only stores ids, so each saved product is fetched fresh — this also
// quietly drops ids for products an admin has since deleted or deactivated.
async function loadWishlistProducts() {
  const results = await Promise.all(
    wishlist.items.map((id) => fetchProductById(id).catch(() => null))
  )
  products.value = results.filter(Boolean)
}

watch(() => wishlist.items.slice(), loadWishlistProducts, { immediate: true })

function removeFromWishlist(id) {
  wishlist.toggle(id)
  toast.show({ type: "info", message: "Removed from wishlist." })
}

function moveToCart(product) {
  cart.addToCart(product, 1)
  wishlist.toggle(product.id)
  toast.show({ type: "success", message: `${product.name} moved to cart.` })
}
</script>
