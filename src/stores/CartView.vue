<template>
  <section class="py-28 px-6 bg-[#0b0b0b] min-h-screen text-white">

    <h1 class="text-center text-5xl font-extrabold mb-14">
      Your <span class="text-yellow-400">Cart</span>
    </h1>

    <div v-if="cart.items.length === 0" class="text-center text-slate-400 text-2xl">
      Your cart is empty 😔
    </div>

    <div v-else class="max-w-5xl mx-auto space-y-8">

      <!-- CART ITEM -->
      <div 
        v-for="item in cart.items" 
        :key="item.id"
        class="flex flex-col md:flex-row items-center bg-[#111] p-6 rounded-3xl 
               border border-slate-800 shadow-xl relative">

        <!-- GLOW -->
        <div class="absolute inset-0 bg-yellow-500/5 blur-3xl rounded-3xl"></div>

        <!-- CONTENT -->
        <div class="relative z-10 flex items-center gap-8 w-full">

          <!-- IMAGE -->
          <img 
            :src="item.image"
            class="w-40 h-32 object-cover rounded-xl shadow-lg"
          />

          <!-- NAME + PRICE -->
          <div class="flex-1">
            <h3 class="text-2xl font-bold">{{ item.name }}</h3>
            <p class="text-yellow-400 text-xl">€{{ item.price }}</p>
            <p class="text-slate-400">Quantity: {{ item.qty }}</p>
          </div>

          <!-- REMOVE BUTTON -->
          <button 
            @click="cart.removeItem(item.id)"
            class="px-5 py-2 bg-red-500 hover:bg-red-400 transition rounded-full font-bold">
            Remove
          </button>

        </div>
      </div>

      <!-- TOTAL PRICE -->
      <div class="text-center mt-10">
        <h2 class="text-3xl font-bold">
          Total: <span class="text-yellow-400">€{{ cart.total }}</span>
        </h2>

        <!-- CLEAR BTN -->
        <button 
          @click="cart.clearCart()"
          class="mt-6 px-10 py-3 border border-yellow-500 text-yellow-400 
                 rounded-full hover:bg-yellow-500 hover:text-black transition font-semibold">
          Clear Cart
        </button>
      </div>

    </div>
  </section>
</template>

<script setup>
import { useCartStore } from "../stores/cart.js"
const cart = useCartStore()
</script>
