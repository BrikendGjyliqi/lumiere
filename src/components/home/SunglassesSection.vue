<template>
  <section id="sunglasses-section" class="relative py-32 px-6">
    <div class="max-w-7xl mx-auto grid md:grid-cols-2 gap-16 items-center">
      <!-- IMAGE LEFT -->
      <div class="relative">
        <div class="absolute -inset-6 bg-gold-300/20 blur-3xl -z-10"></div>
        <div class="glass-panel rounded-3xl p-4">
          <img
            src="/src/assets/img/photo1.jpg"
            alt="Sunglasses collection"
            loading="lazy"
            decoding="async"
            class="w-full aspect-[4/5] object-cover rounded-2xl transition duration-500 hover:rotate-1 hover:scale-[1.02]"
          />
        </div>
      </div>

      <!-- TEXT RIGHT -->
      <div>
        <p class="text-gold-300 text-xs tracking-widest uppercase mb-4">Collection 01</p>
        <h2 v-reveal class="opacity-0 section-title text-white mb-6">
          Sunglasses that <span class="text-gradient-gold">define summer</span>.
        </h2>
        <p v-reveal class="opacity-0 text-white/70 max-w-lg leading-relaxed mb-10">
          Bold silhouettes and precision-tinted lenses, built to handle sun, salt water and
          everything summer throws at them.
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

        <router-link :to="{ path: '/shop', query: { category: 'sunglasses' } }" class="btn-primary">
          View Sunglasses
        </router-link>
      </div>
    </div>
  </section>
</template>

<script setup>
const features = [
  { icon: "fas fa-shield-halved", title: "100% UV Protection", desc: "Full-spectrum UV400 lenses on every pair." },
  { icon: "fas fa-feather", title: "Feather-Light Build", desc: "Nylon and acetate frames you barely feel." },
  { icon: "fas fa-eye", title: "Polarized Clarity", desc: "Reduced glare for sharper, truer color." },
]
</script>
