<template>
  <div>
    <HeroSection />
    <SunglassesSection />
    <OpticalSection />
    <ServicesSection />
    <BrandsSection />
    <AboutSection />
    <ContactSection />
    <FooterSection />
  </div>
</template>

<script setup>
import HeroSection from "../components/home/HeroSection.vue"
import SunglassesSection from "../components/home/SunglassesSection.vue"
import OpticalSection from "../components/home/OpticalSection.vue"
import ServicesSection from "../components/home/ServicesSection.vue"
import BrandsSection from "../components/home/BrandsSection.vue"
import AboutSection from "../components/home/AboutSection.vue"
import ContactSection from "../components/home/ContactSection.vue"
import FooterSection from "../components/home/FooterSection.vue"
import { useMeta } from "../composables/useMeta.js"

useMeta({
  title: "Lumière — Premium Eyewear Crafted for Clarity",
  description: "Handcrafted frames engineered for comfort, protection, and quiet confidence — from everyday optical to statement sunglasses.",
})
</script>
