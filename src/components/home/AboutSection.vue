<template>
  <section id="about" class="relative py-32 px-6">
    <div class="max-w-6xl mx-auto text-center">
      <p class="text-gold-300 text-xs tracking-widest uppercase mb-4">Our Story</p>

      <h2 v-reveal class="opacity-0 section-title text-white mb-6">
        Craft, clarity, and
        <br />
        <span class="text-gradient-gold">quiet confidence</span>.
      </h2>

      <p v-reveal class="opacity-0 text-white/70 max-w-2xl mx-auto leading-relaxed">
        Every frame starts as a block of Italian acetate and ends as something you'll reach
        for every morning. We work with small ateliers who still cut, polish and hand-finish
        each pair — because eyewear this close to your face deserves more than mass production.
      </p>

      <div class="grid md:grid-cols-3 gap-6 mt-16">
        <div v-for="card in cards" :key="card.title" class="glass-panel-hover p-8 text-left">
          <div class="w-14 h-14 rounded-full glass-panel flex items-center justify-center text-gold-300 text-xl mb-6">
            <i :class="card.icon" aria-hidden="true"></i>
          </div>
          <p class="text-lg font-semibold text-white mb-2">{{ card.title }}</p>
          <p class="text-white/60 text-sm leading-relaxed">{{ card.desc }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
const cards = [
  { icon: "fas fa-gem", title: "Italian Acetate", desc: "Sourced from renowned Italian mills, layered for depth and shine that lasts decades." },
  { icon: "fas fa-crosshairs", title: "Precision Lenses", desc: "Digitally surfaced optics calibrated to your exact prescription." },
  { icon: "fas fa-wrench", title: "Lifetime Adjustments", desc: "Free fittings and tune-ups for as long as you own the frame." },
]
</script>
