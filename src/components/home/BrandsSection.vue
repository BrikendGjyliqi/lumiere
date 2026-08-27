<template>
  <section id="brands" class="relative py-24 px-6">
    <div class="max-w-6xl mx-auto text-center">
      <div v-reveal class="opacity-0 flex items-center justify-center gap-4 mb-4">
        <span class="h-px w-24 bg-gradient-to-r from-transparent via-white/20 to-transparent" aria-hidden="true"></span>
        <p class="text-gold-300 text-xs tracking-widest uppercase">Trusted Designers</p>
        <span class="h-px w-24 bg-gradient-to-r from-transparent via-white/20 to-transparent" aria-hidden="true"></span>
      </div>

      <h2 v-reveal class="opacity-0 text-3xl md:text-4xl font-display font-bold text-white mt-2">
        The world's finest eyewear, <span class="text-gradient-gold">curated for you</span>.
      </h2>

      <p v-reveal class="opacity-0 text-white/50 text-sm max-w-xl mx-auto mt-3">
        We carry authentic frames from the brands that define the industry.
      </p>

      <div class="flex flex-wrap justify-center items-center gap-3 md:gap-4 mt-12">
        <span
          v-for="(brand, index) in brands"
          :key="brand"
          v-reveal
          class="opacity-0 glass-panel px-6 py-3 rounded-full border-white/10 text-white/70 font-display text-lg tracking-wide hover:border-gold-300/40 hover:text-white transition-all cursor-default"
          :style="{ animationDelay: index * 40 + 'ms' }"
        >
          {{ brand }}
        </span>
      </div>

      <p class="text-white/40 text-xs italic mt-10">Authenticity guaranteed on every frame.</p>
    </div>
  </section>
</template>

<script setup>
const brands = [
  "Ray-Ban",
  "Oakley",
  "Persol",
  "Prada",
  "Gucci",
  "Tom Ford",
  "Dior",
  "Versace",
  "Vogue",
  "Police",
  "Carrera",
  "Michael Kors",
]
</script>
