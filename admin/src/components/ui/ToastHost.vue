<template>
  <div class="fixed bottom-6 right-6 z-50 flex flex-col gap-2 w-[calc(100%-3rem)] max-w-sm pointer-events-none">
    <TransitionGroup name="toast">
      <div
        v-for="t in toastStore.toasts"
        :key="t.id"
        class="glass-panel px-5 py-3 rounded-2xl flex items-center gap-3 border-l-4 pointer-events-auto"
        :class="borderClass(t.type)"
      >
        <i :class="iconClass(t.type)"></i>
        <p class="text-sm text-white/90">{{ t.message }}</p>
      </div>
    </TransitionGroup>
  </div>
</template>

<script setup>
import { useToastStore } from "../../stores/toast.js"

const toastStore = useToastStore()

function borderClass(type) {
  if (type === "success") return "border-l-emerald-400"
  if (type === "error") return "border-l-red-400"
  return "border-l-gold-300"
}

function iconClass(type) {
  if (type === "success") return "fas fa-check text-emerald-400"
  if (type === "error") return "fas fa-xmark text-red-400"
  return "fas fa-circle-info text-gold-300"
}
</script>

<style scoped>
.toast-enter-active,
.toast-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translateX(24px);
}
.toast-move {
  transition: transform 0.3s ease;
}
</style>
