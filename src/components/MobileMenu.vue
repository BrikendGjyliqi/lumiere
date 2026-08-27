<template>
  <Transition name="mobile-menu">
    <div
      v-if="open"
      ref="panelRef"
      role="dialog"
      aria-modal="true"
      aria-label="Mobile navigation"
      class="fixed inset-0 z-40 bg-ink-950/95 backdrop-blur-xl flex flex-col"
    >
      <button
        type="button"
        class="absolute top-6 right-6 flex items-center justify-center w-11 h-11 rounded-full glass-panel text-white/80 hover:text-white hover:border-gold-300/50 transition-all"
        aria-label="Close menu"
        @click="$emit('close')"
      >
        <i class="fas fa-times" aria-hidden="true"></i>
      </button>

      <div class="flex-1 flex flex-col items-center justify-center gap-8 px-6">
        <router-link
          v-for="link in navLinks"
          :key="link.to"
          :to="link.to"
          class="group flex items-center gap-4 font-display text-4xl font-semibold text-white/90 hover:text-white transition"
          @click="$emit('close')"
        >
          <span>{{ link.label }}</span>
          <i
            class="fas fa-arrow-right text-xl text-gold-300 opacity-0 -translate-x-2 transition-all duration-300 group-hover:opacity-100 group-hover:translate-x-0"
            aria-hidden="true"
          ></i>
        </router-link>

        <router-link
          to="/shop"
          class="group glass-panel border border-gold-300/30 rounded-full px-8 py-3 flex items-center gap-4 font-display text-3xl font-semibold text-white hover:border-gold-300/60 transition"
          @click="$emit('close')"
        >
          <span>Shop</span>
          <i
            class="fas fa-arrow-right text-lg text-gold-300 opacity-0 -translate-x-2 transition-all duration-300 group-hover:opacity-100 group-hover:translate-x-0"
            aria-hidden="true"
          ></i>
        </router-link>

        <router-link
          to="/profile?open=appointments"
          class="btn-primary mt-6"
          @click="$emit('close')"
        >
          Book Eye Exam
        </router-link>

        <!-- SECONDARY ANCHORS -->
        <div class="flex flex-col items-center gap-3 mt-2">
          <router-link
            v-for="anchor in anchorLinks"
            :key="anchor.to"
            :to="anchor.to"
            class="text-white/50 hover:text-white text-sm transition"
            @click="$emit('close')"
          >
            {{ anchor.label }}
          </router-link>
        </div>
      </div>
    </div>
  </Transition>
</template>

<script setup>
import { ref, watch } from "vue"
import { useFocusTrap } from "../composables/useFocusTrap.js"

const props = defineProps({
  open: Boolean,
})
const emit = defineEmits(["close"])

const navLinks = [
  { label: "Home", to: "/" },
  { label: "About", to: "/#about" },
  { label: "Contact", to: "/#contact" },
]

const anchorLinks = [
  { label: "Services", to: "/#services" },
  { label: "Our Brands", to: "/#brands" },
]

const panelRef = ref(null)
const { activate, deactivate } = useFocusTrap(panelRef, { onEscape: () => emit("close") })

watch(
  () => props.open,
  (isOpen) => {
    document.body.style.overflow = isOpen ? "hidden" : ""
    if (isOpen) activate()
    else deactivate()
  }
)
</script>

<style scoped>
.mobile-menu-enter-active,
.mobile-menu-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.mobile-menu-enter-from,
.mobile-menu-leave-to {
  opacity: 0;
  transform: scale(0.97);
}
.mobile-menu-enter-to,
.mobile-menu-leave-from {
  opacity: 1;
  transform: scale(1);
}
</style>
