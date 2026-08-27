<template>
  <section id="services" class="relative py-32 px-6">
    <div class="max-w-7xl mx-auto">
      <!-- HEADER -->
      <div v-reveal class="opacity-0 text-center">
        <p class="text-gold-300 text-xs tracking-widest uppercase mb-4">What We Do</p>
        <h2 class="section-title text-white mb-6">
          More than just <span class="text-gradient-gold">glasses</span>.
        </h2>
        <p class="text-white/60 max-w-2xl mx-auto">
          From professional eye examinations to precision lens fitting, every service is
          delivered by trained opticians who care about your vision.
        </p>
      </div>

      <!-- GRID -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6 mt-16">
        <div
          v-for="(service, index) in services"
          :key="service.title"
          v-reveal
          class="opacity-0 glass-panel-hover group relative overflow-hidden p-8 rounded-3xl"
          :style="{ animationDelay: index * 80 + 'ms' }"
        >
          <div
            class="absolute top-0 right-0 w-32 h-32 rounded-full bg-gold-300/20 blur-3xl opacity-0 group-hover:opacity-100 transition duration-500"
            aria-hidden="true"
          ></div>

          <div class="relative w-14 h-14 rounded-2xl glass-panel flex items-center justify-center text-gold-300 text-2xl">
            <i :class="service.icon" aria-hidden="true"></i>
          </div>

          <p class="relative font-display text-xl font-semibold text-white mt-6">{{ service.title }}</p>
          <p class="relative text-white/60 text-sm leading-relaxed mt-2">{{ service.desc }}</p>

          <router-link :to="service.to" class="relative inline-flex items-center gap-2 text-gold-300 text-sm font-medium mt-6 group/link">
            Learn more
            <i class="fas fa-arrow-right text-xs transition-transform duration-300 group-hover:translate-x-1" aria-hidden="true"></i>
          </router-link>
        </div>
      </div>

      <!-- CTA -->
      <div v-reveal class="opacity-0 flex flex-col sm:flex-row items-center justify-center gap-4 mt-16">
        <router-link :to="{ path: '/profile', query: { open: 'appointments' } }" class="btn-primary">
          Book Eye Examination
        </router-link>
        <router-link to="/#contact" class="btn-glass">Visit Our Store</router-link>
      </div>
    </div>
  </section>
</template>

<script setup>
const services = [
  {
    icon: "fas fa-eye",
    title: "Eye Examinations",
    desc: "Comprehensive digital eye tests by qualified optometrists. Book online, walk out with clarity.",
    to: { path: "/profile", query: { open: "appointments" } },
  },
  {
    icon: "fas fa-glasses",
    title: "Prescription Lenses",
    desc: "Single-vision, bifocal, progressive. Precision lens crafting for your exact prescription.",
    to: { path: "/shop", query: { category: "optical" } },
  },
  {
    icon: "fas fa-sun",
    title: "Sunglass Fitting",
    desc: "Designer sunglasses tailored to your face shape and lifestyle, with full UV protection.",
    to: { path: "/shop", query: { category: "sunglasses" } },
  },
  {
    icon: "fas fa-circle-notch",
    title: "Contact Lens Fitting",
    desc: "Daily, monthly, toric, multifocal — professional fitting and lens care guidance.",
    to: { path: "/profile", query: { open: "appointments" } },
  },
  {
    icon: "fas fa-shield-halved",
    title: "Blue-Light Protection",
    desc: "Digital-strain reduction for screen-heavy days. Filter up to 40% of harmful blue light.",
    to: { path: "/shop", query: { category: "bluelight" } },
  },
  {
    icon: "fas fa-screwdriver-wrench",
    title: "Repair & Adjustments",
    desc: "Free adjustments for life on any frame purchased with us. Same-day repair on most brands.",
    to: "/#contact",
  },
]
</script>
