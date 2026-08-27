<template>
  <footer class="relative mt-20 pt-20 pb-10 px-6 border-t border-white/5 overflow-hidden">
    <span
      class="absolute bottom-0 left-1/2 -translate-x-1/2 font-display text-[16rem] font-bold text-white/[0.02] leading-none pointer-events-none select-none whitespace-nowrap"
      aria-hidden="true"
    >
      LUMIÈRE
    </span>

    <div class="relative max-w-7xl mx-auto grid md:grid-cols-4 gap-10">
      <!-- COL 1 -->
      <div>
        <router-link to="/" class="flex items-center gap-2 mb-4 w-fit">
          <svg width="26" height="20" viewBox="0 0 32 20" fill="none" xmlns="http://www.w3.org/2000/svg" class="text-gold-300 shrink-0" aria-hidden="true">
            <circle cx="8" cy="10" r="7" stroke="currentColor" stroke-width="1.8" />
            <circle cx="24" cy="10" r="7" stroke="currentColor" stroke-width="1.8" />
            <path d="M15 8.5c0-1.4 1-2.3 1.9-2.3.9 0 1.9.9 1.9 2.3" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
            <path d="M1 7.5L0 5.5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
            <path d="M31 7.5l1-2" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
          </svg>
          <span class="font-display text-xl font-bold tracking-tight text-white">
            Lumi<span class="text-gradient-gold">è</span>re
          </span>
        </router-link>

        <p class="text-white/60 text-sm max-w-xs mb-6">
          Premium eyewear crafted with care.
        </p>

        <div class="flex items-center gap-3">
          <a
            v-for="social in socials"
            :key="social.icon"
            :href="social.href"
            :aria-label="social.label"
            class="flex items-center justify-center w-10 h-10 rounded-full glass-panel text-white/70 hover:text-white hover:border-gold-300/50 transition-all"
          >
            <i :class="social.icon" aria-hidden="true"></i>
          </a>
        </div>
      </div>

      <!-- COL 2: SHOP -->
      <div>
        <p class="text-white font-semibold mb-4">Shop</p>
        <ul class="space-y-3 text-sm">
          <li v-for="item in shopLinks" :key="item.label">
            <router-link
              :to="{ path: '/shop', query: { category: item.category } }"
              class="text-white/60 hover:text-white transition"
            >
              {{ item.label }}
            </router-link>
          </li>
        </ul>
      </div>

      <!-- COL 3: COMPANY -->
      <div>
        <p class="text-white font-semibold mb-4">Company</p>
        <ul class="space-y-3 text-sm">
          <li><router-link to="/" class="text-white/60 hover:text-white transition">Home</router-link></li>
          <li><router-link to="/#about" class="text-white/60 hover:text-white transition">About</router-link></li>
          <li><router-link to="/#services" class="text-white/60 hover:text-white transition">Services</router-link></li>
          <li><router-link to="/#contact" class="text-white/60 hover:text-white transition">Contact</router-link></li>
          <li><router-link to="/shop" class="text-white/60 hover:text-white transition">Shop</router-link></li>
          <li>
            <router-link
              :to="{ path: '/profile', query: { open: 'appointments' } }"
              class="text-white/60 hover:text-white transition"
            >
              Book Eye Exam
            </router-link>
          </li>
          <li><span class="text-white/30 cursor-not-allowed">Careers</span></li>
        </ul>
      </div>

      <!-- COL 4: NEWSLETTER -->
      <div>
        <p class="text-white font-semibold mb-4">Newsletter</p>
        <p class="text-white/60 text-sm mb-4">Get 10% off your first order.</p>
        <form class="flex flex-col gap-3" @submit.prevent="submitNewsletter">
          <input v-model="newsletterEmail" type="email" placeholder="you@email.com" aria-label="Email address" class="input-glass py-2.5 text-sm" />
          <button type="submit" class="btn-primary text-sm py-2.5">Subscribe</button>
        </form>
      </div>
    </div>

    <div class="relative max-w-7xl mx-auto border-t border-white/5 mt-12 pt-6 flex flex-col md:flex-row items-center justify-between gap-4 text-white/50 text-sm">
      <p>© 2026 GlassesStore. All rights reserved.</p>
      <div class="flex items-center gap-4">
        <a href="#" class="hover:text-white transition">Privacy</a>
        <span>·</span>
        <a href="#" class="hover:text-white transition">Terms</a>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { ref } from "vue"

const socials = [
  { icon: "fab fa-facebook-f", href: "#", label: "Facebook" },
  { icon: "fab fa-instagram", href: "#", label: "Instagram" },
  { icon: "fab fa-tiktok", href: "#", label: "TikTok" },
]

const shopLinks = [
  { label: "Sunglasses", category: "sunglasses" },
  { label: "Optical", category: "optical" },
  { label: "Blue-Light", category: "bluelight" },
  { label: "Men", category: "men" },
  { label: "Women", category: "women" },
]

const newsletterEmail = ref("")

function submitNewsletter() {
  alert("Thanks for subscribing!")
  newsletterEmail.value = ""
}
</script>
