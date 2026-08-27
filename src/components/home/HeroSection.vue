<template>
  <section class="relative min-h-[92vh] flex items-center px-6 md:px-12">
    <div class="max-w-7xl mx-auto w-full grid md:grid-cols-2 gap-16 items-center">
      <!-- LEFT -->
      <div>
        <div class="glass-panel-hover inline-flex w-fit items-center gap-2 px-4 py-1.5 rounded-full text-xs tracking-widest uppercase text-white/70 mb-8">
          <span class="w-1.5 h-1.5 rounded-full bg-gold-300"></span>
          Premium Eyewear
        </div>

        <h1 v-reveal class="opacity-0 font-display text-5xl md:text-7xl font-bold leading-[1.05] tracking-tight text-white mb-6">
          See the world in
          <br />
          <span class="text-gradient-gold">perfect clarity</span>.
        </h1>

        <p v-reveal class="opacity-0 text-white/70 text-lg max-w-md leading-relaxed mb-10">
          Handcrafted frames engineered for comfort, protection, and quiet confidence —
          from everyday optical to statement sunglasses.
        </p>

        <div class="flex flex-wrap items-center gap-4 mb-12">
          <router-link to="/shop" class="btn-primary">Shop Collection</router-link>
          <button type="button" class="btn-glass" @click="scrollToOptical">Explore Optical</button>
        </div>

        <div class="flex items-center gap-6 text-sm">
          <div class="flex flex-col">
            <span class="font-display text-xl font-bold text-white">10K+</span>
            <span class="text-white/50">Customers</span>
          </div>
          <div class="w-px h-8 bg-white/10"></div>
          <div class="flex flex-col">
            <span class="font-display text-xl font-bold text-white">5-Yr</span>
            <span class="text-white/50">Warranty</span>
          </div>
          <div class="w-px h-8 bg-white/10"></div>
          <div class="flex flex-col">
            <span class="font-display text-xl font-bold text-white">Free</span>
            <span class="text-white/50">Shipping</span>
          </div>
        </div>
      </div>

      <!-- RIGHT VISUAL -->
      <div class="relative max-w-md w-full mx-auto aspect-[4/5] animate-float">
        <div class="absolute -inset-8 rounded-[3rem] bg-gold-300/25 blur-3xl -z-10"></div>

        <div class="relative glass-panel rounded-[2rem] p-4 h-full">
          <img
            src="/src/assets/img/photo2.jpg"
            alt="Signature eyewear"
            class="w-full h-full rounded-[1.5rem] object-cover"
          />

          <div class="absolute bottom-6 left-6 glass-panel px-4 py-3 rounded-2xl flex items-center gap-3">
            <i class="fas fa-glasses text-gold-300" aria-hidden="true"></i>
            <span class="text-sm text-white/90 font-medium">Signature Series</span>
          </div>

          <div class="absolute top-6 right-6 glass-panel px-4 py-2 rounded-2xl border border-gold-300/40">
            <span class="text-sm text-gold-200 font-semibold">From €89</span>
          </div>
        </div>
      </div>
    </div>

    <button
      type="button"
      class="scroll-indicator absolute bottom-8 left-1/2 w-11 h-11 rounded-full glass-panel flex items-center justify-center text-white/70 hover:text-white hover:border-gold-300/50 transition-all"
      aria-label="Scroll down"
      @click="scrollToSunglasses"
    >
      <i class="fas fa-chevron-down" aria-hidden="true"></i>
    </button>
  </section>
</template>

<script setup>
function scrollToSunglasses() {
  const el = document.getElementById("sunglasses-section")
  if (el) el.scrollIntoView({ behavior: "smooth", block: "start" })
}

function scrollToOptical() {
  const el = document.getElementById("optical-section")
  if (el) el.scrollIntoView({ behavior: "smooth", block: "start" })
}
</script>

<style scoped>
.scroll-indicator {
  animation: chevronBounce 2s ease-in-out infinite;
}

@keyframes chevronBounce {
  0%,
  100% {
    transform: translate(-50%, 0);
  }
  50% {
    transform: translate(-50%, 6px);
  }
}
</style>
