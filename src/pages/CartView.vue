<template>
  <section class="py-16 px-6">
    <div class="max-w-7xl mx-auto">
      <div class="mb-10">
        <p class="text-gold-300 text-xs tracking-widest uppercase mb-4">Cart</p>
        <h1 class="section-title text-white">Your <span class="text-gradient-gold">Bag</span></h1>
      </div>

      <!-- EMPTY STATE -->
      <div v-if="cart.items.length === 0" v-reveal class="opacity-0 glass-panel p-16 rounded-[2rem] max-w-lg mx-auto text-center">
        <svg width="120" height="120" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg" class="text-gold-300 mx-auto mb-6" aria-hidden="true">
          <path d="M16 22h32l-2 30a4 4 0 0 1-4 4H22a4 4 0 0 1-4-4l-2-30Z" stroke="currentColor" stroke-width="2" stroke-linejoin="round" />
          <path d="M24 22v-4a8 8 0 0 1 16 0v4" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
        </svg>
        <p class="text-white text-lg font-medium mb-6">Your bag is empty.</p>
        <router-link to="/shop" class="btn-primary">Continue Shopping</router-link>
      </div>

      <!-- CART CONTENT -->
      <div v-else class="grid lg:grid-cols-[1fr_360px] gap-8">
        <!-- ITEMS -->
        <div class="space-y-4">
          <div
            v-for="item in cart.items"
            :key="item.id"
            class="glass-panel p-4 rounded-3xl flex flex-col sm:flex-row gap-4 sm:items-center"
          >
            <div class="w-24 h-24 shrink-0 rounded-2xl glass-panel p-1.5 overflow-hidden">
              <img :src="item.image" :alt="item.name" loading="lazy" decoding="async" class="w-full h-full object-cover rounded-xl" />
            </div>

            <div class="flex-1 min-w-0">
              <p class="text-white font-semibold line-clamp-1">{{ item.name }}</p>
              <p class="text-white/50 text-xs mt-1 capitalize">{{ item.categoryName }} · {{ item.gender }}</p>
              <p class="text-white/70 text-sm mt-1 tabular-nums">€{{ item.sellingPrice.toFixed(2) }} each</p>
            </div>

            <div class="flex items-center justify-between sm:justify-end gap-4 sm:gap-6">
              <div class="inline-flex items-center glass-panel rounded-full px-1.5 py-1.5 gap-3">
                <button
                  type="button"
                  class="w-11 h-11 sm:w-7 sm:h-7 rounded-full flex items-center justify-center text-white/70 hover:text-white transition"
                  aria-label="Decrease quantity"
                  @click="cart.decrementQty(item.id)"
                >
                  −
                </button>
                <span class="w-5 text-center text-sm tabular-nums">{{ item.qty }}</span>
                <button
                  type="button"
                  class="w-11 h-11 sm:w-7 sm:h-7 rounded-full flex items-center justify-center text-white/70 hover:text-white transition"
                  aria-label="Increase quantity"
                  @click="cart.incrementQty(item.id)"
                >
                  +
                </button>
              </div>

              <p class="text-gradient-gold font-semibold tabular-nums w-16 text-right">
                €{{ (item.sellingPrice * item.qty).toFixed(2) }}
              </p>

              <button
                type="button"
                class="w-11 h-11 sm:w-9 sm:h-9 rounded-full glass-panel flex items-center justify-center text-white/60 hover:text-red-400 hover:border-red-400/40 transition-all"
                aria-label="Remove item"
                @click="cart.removeItem(item.id)"
              >
                <i class="fas fa-trash text-sm"></i>
              </button>
            </div>
          </div>
        </div>

        <!-- ORDER SUMMARY -->
        <div class="lg:sticky lg:top-32 h-fit glass-panel p-6 rounded-3xl">
          <h2 class="text-lg font-semibold text-white mb-6">Order summary</h2>

          <div class="space-y-3 text-sm">
            <div class="flex items-center justify-between text-white/70">
              <span>Subtotal</span>
              <span class="tabular-nums">€{{ cart.subtotal.toFixed(2) }}</span>
            </div>
            <div class="flex items-center justify-between text-white/70">
              <span>Shipping</span>
              <span class="tabular-nums" :class="cart.shipping === 0 ? 'text-gold-300 font-medium' : ''">
                {{ cart.shipping === 0 ? "FREE" : "€" + cart.shipping.toFixed(2) }}
              </span>
            </div>
          </div>

          <div v-if="cart.shipping > 0" class="mt-4">
            <p class="text-white/50 text-xs mb-2">
              Add €{{ (50 - cart.subtotal).toFixed(2) }} more for free shipping
            </p>
            <div class="h-2 rounded-full bg-white/10 overflow-hidden">
              <div
                class="h-full bg-gradient-to-r from-gold-300 to-gold-400 rounded-full transition-all duration-500"
                :style="{ width: freeShippingProgress + '%' }"
              ></div>
            </div>
          </div>

          <div class="border-t border-white/10 mt-5 pt-5 flex items-center justify-between">
            <span class="text-white font-medium">Total</span>
            <span class="text-gradient-gold text-2xl font-bold tabular-nums">€{{ cart.total.toFixed(2) }}</span>
          </div>

          <div class="flex items-center gap-2 mt-6">
            <input type="text" placeholder="Promo code" aria-label="Promo code" class="input-glass py-2.5 text-sm" />
            <button type="button" class="btn-glass py-2.5 px-5 text-sm shrink-0">Apply</button>
          </div>

          <button type="button" class="btn-primary w-full mt-6" @click="checkoutOpen = true">
            Checkout
          </button>

          <button type="button" class="btn-ghost w-full mt-3" @click="handleClearCart">
            {{ clearConfirm ? "Sure?" : "Clear cart" }}
          </button>
        </div>
      </div>
    </div>

    <CheckoutModal :open="checkoutOpen" @close="checkoutOpen = false" @complete="checkoutOpen = false" />
  </section>
</template>

<script setup>
import { ref, computed, onUnmounted } from "vue"
import { useCartStore } from "../stores/cart.js"
import { useToastStore } from "../stores/toast.js"
import { useMeta } from "../composables/useMeta.js"
import CheckoutModal from "../components/checkout/CheckoutModal.vue"

const cart = useCartStore()
const toast = useToastStore()

useMeta({
  title: "Your Bag — Lumière",
  description: "Review the items in your bag and check out securely.",
})

const freeShippingProgress = computed(() => Math.min(100, (cart.subtotal / 50) * 100))

const clearConfirm = ref(false)
let clearTimer = null

function handleClearCart() {
  if (!clearConfirm.value) {
    clearConfirm.value = true
    clearTimer = setTimeout(() => {
      clearConfirm.value = false
    }, 3000)
    return
  }
  clearTimeout(clearTimer)
  clearConfirm.value = false
  cart.clearCart()
  toast.show({ type: "success", message: "Cart cleared." })
}

onUnmounted(() => clearTimeout(clearTimer))

const checkoutOpen = ref(false)
</script>
