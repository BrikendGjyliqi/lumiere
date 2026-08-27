<template>
  <section id="optical-section" class="relative py-32 px-6">
    <div class="max-w-7xl mx-auto grid md:grid-cols-2 gap-16 items-center">
      <!-- TEXT LEFT -->
      <div class="order-2 md:order-1">
        <p class="text-gold-300 text-xs tracking-widest uppercase mb-4">Collection 02</p>
        <h2 v-reveal class="opacity-0 section-title text-white mb-6">
          Optical frames built for <span class="text-gradient-gold">daily wear</span>.
        </h2>
        <p v-reveal class="opacity-0 text-white/70 max-w-lg leading-relaxed mb-10">
          Lightweight, adjustable, and quietly refined — frames designed to disappear into
          your day and stand out in every photo.
        </p>

        <div class="space-y-6 mb-10">
          <div v-for="feature in features" :key="feature.title" class="flex items-start gap-4">
            <div class="w-10 h-10 shrink-0 rounded-full glass-panel flex items-center justify-center text-gold-300">
              <i :class="feature.icon" aria-hidden="true"></i>
            </div>
            <div>
              <p class="text-white font-medium">{{ feature.title }}</p>
              <p class="text-white/60 text-sm">{{ feature.desc }}</p>
            </div>
          </div>
        </div>

        <router-link :to="{ path: '/shop', query: { category: 'optical' } }" class="btn-glass">
          Browse Optical
        </router-link>
      </div>

      <!-- IMAGE RIGHT -->
      <div class="relative order-1 md:order-2">
        <div class="absolute -inset-6 bg-teal-300/20 blur-3xl -z-10"></div>
        <div class="glass-panel rounded-3xl p-4">
          <img
            src="/src/assets/img/optical-glasses.jpg"
            alt="Optical frames collection"
            loading="lazy"
            decoding="async"
            class="w-full aspect-[4/5] object-cover rounded-2xl transition duration-500 hover:rotate-1 hover:scale-[1.02]"
          />
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
const features = [
  { icon: "fas fa-glasses", title: "Everyday Frames", desc: "Classic silhouettes tuned for all-day comfort." },
  { icon: "fas fa-gear", title: "Adjustable Fit", desc: "Spring hinges and custom nose pads for a precise fit." },
  { icon: "fas fa-leaf", title: "Eco-Acetate", desc: "Plant-based acetate, kind to your skin and the planet." },
]
</script>
