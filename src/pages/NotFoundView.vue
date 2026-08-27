<template>
  <section class="min-h-[80vh] flex items-center justify-center px-6">
    <div class="glass-panel p-16 rounded-[2rem] text-center max-w-lg">
      <svg
        width="72"
        height="44"
        viewBox="0 0 32 20"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        class="text-gold-300 mx-auto mb-6 animate-float"
        aria-hidden="true"
      >
        <circle cx="8" cy="10" r="7" stroke="currentColor" stroke-width="1.8" />
        <circle cx="24" cy="10" r="7" stroke="currentColor" stroke-width="1.8" />
        <path d="M15 8.5c0-1.4 1-2.3 1.9-2.3.9 0 1.9.9 1.9 2.3" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
        <path d="M1 7.5L0 5.5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
        <path d="M31 7.5l1-2" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
      </svg>

      <p class="font-display text-[10rem] leading-none font-bold text-gradient-gold opacity-90">404</p>

      <h1 class="font-display text-2xl font-bold text-white mt-6">This page doesn't exist</h1>
      <p class="text-white/60 mt-2 mb-10">Maybe the frames slipped.</p>

      <div class="flex flex-col sm:flex-row items-center justify-center gap-4">
        <router-link to="/" class="btn-primary w-full sm:w-auto">Back Home</router-link>
        <router-link to="/shop" class="btn-glass w-full sm:w-auto">Browse Collection</router-link>
      </div>
    </div>
  </section>
</template>

<script setup>
import { useMeta } from "../composables/useMeta.js"

useMeta({
  title: "Page Not Found — Lumière",
  description: "The page you're looking for doesn't exist.",
})
</script>
