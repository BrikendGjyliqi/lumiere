<template>
  <router-link :to="'/product/' + product.id" class="glass-panel-hover group relative block overflow-hidden rounded-3xl p-4">
    <div class="relative aspect-[4/5] rounded-2xl overflow-hidden bg-ink-900">
      <img
        v-if="product.image"
        :src="product.image"
        :alt="product.name"
        loading="lazy"
        decoding="async"
        class="absolute inset-0 w-full h-full object-cover transition duration-500 group-hover:scale-105"
      />
      <div v-else class="absolute inset-0 flex items-center justify-center text-white/15">
        <i class="fas fa-glasses text-3xl" aria-hidden="true"></i>
      </div>

      <span
        v-if="!product.inStock"
        class="absolute top-3 left-3 px-2.5 py-1 rounded-full bg-ink-950/80 border border-white/15 text-white/70 text-[10px] font-bold uppercase tracking-wide"
      >
        Out of stock
      </span>

      <button
        type="button"
        class="absolute top-3 right-3 w-11 h-11 sm:w-9 sm:h-9 rounded-full glass-panel flex items-center justify-center transition-all"
        :class="inWishlist ? 'text-gold-300 border-gold-300/50' : 'text-white/70 hover:text-white'"
        :aria-pressed="inWishlist"
        aria-label="Toggle wishlist"
        @click.stop.prevent="toggleWishlist"
      >
        <i :class="inWishlist ? 'fas fa-heart' : 'far fa-heart'"></i>
      </button>
    </div>

    <p v-if="product.categoryName" class="text-white/50 text-xs uppercase tracking-widest mt-4">{{ product.categoryName }}</p>
    <p class="text-white font-medium text-base line-clamp-1 mt-1">{{ product.name }}</p>

    <div class="flex items-center justify-between mt-2">
      <span v-if="product.brand" class="text-xs text-white/40">{{ product.brand }}</span>
      <span v-else></span>
      <span class="text-gold-300 font-semibold tabular-nums">€{{ product.sellingPrice.toFixed(2) }}</span>
    </div>
  </router-link>
</template>

<script setup>
import { computed } from "vue"
import { useWishlistStore } from "../../stores/wishlist.js"
import { useToastStore } from "../../stores/toast.js"

const props = defineProps({
  product: { type: Object, required: true },
})

const wishlist = useWishlistStore()
const toast = useToastStore()
const inWishlist = computed(() => wishlist.isInWishlist(props.product.id))

function toggleWishlist() {
  wishlist.toggle(props.product.id)
  const nowIn = wishlist.isInWishlist(props.product.id)
  toast.show({
    type: nowIn ? "success" : "info",
    message: nowIn ? "Added to wishlist." : "Removed from wishlist.",
  })
}
</script>
