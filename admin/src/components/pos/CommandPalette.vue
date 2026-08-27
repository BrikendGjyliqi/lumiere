<template>
  <div v-if="open" class="fixed inset-0 z-50 flex items-start justify-center bg-ink-950/80 backdrop-blur-sm px-6 pt-32" @click.self="$emit('close')">
    <div class="glass-panel w-full max-w-md overflow-hidden">
      <div class="flex items-center gap-3 px-4 py-3 border-b border-white/10">
        <i class="fas fa-magnifying-glass text-white/40"></i>
        <input
          ref="input"
          v-model="query"
          type="text"
          placeholder="Type a command…"
          class="flex-1 bg-transparent outline-none text-white placeholder:text-white/30"
          @keydown.down.prevent="move(1)"
          @keydown.up.prevent="move(-1)"
          @keydown.enter.prevent="run(filtered[active])"
        />
        <kbd class="text-[10px] text-white/30 border border-white/15 rounded px-1.5 py-0.5">Esc</kbd>
      </div>
      <div class="max-h-64 overflow-y-auto no-scrollbar py-1">
        <p v-if="filtered.length === 0" class="px-4 py-6 text-center text-sm text-white/30">No matching commands.</p>
        <button
          v-for="(cmd, idx) in filtered"
          :key="cmd.id"
          type="button"
          class="w-full text-left px-4 py-2.5 flex items-center gap-3 text-sm transition"
          :class="idx === active ? 'bg-gold-300/10 text-white' : 'text-white/70 hover:bg-white/5'"
          @mouseenter="active = idx"
          @click="run(cmd)"
        >
          <i :class="cmd.icon" class="w-4 text-center text-white/40"></i>
          {{ cmd.label }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from "vue"

const props = defineProps({ open: { type: Boolean, default: false } })
const emit = defineEmits(["close", "new-sale", "find-product", "held-sales"])

const commands = [
  { id: "new-sale", label: "New Sale", icon: "fas fa-plus", action: "new-sale" },
  { id: "find-product", label: "Find Product", icon: "fas fa-magnifying-glass", action: "find-product" },
  { id: "held-sales", label: "Held Sales", icon: "fas fa-pause-circle", action: "held-sales" },
]

const input = ref(null)
const query = ref("")
const active = ref(0)

const filtered = computed(() => {
  const term = query.value.trim().toLowerCase()
  if (!term) return commands
  return commands.filter((c) => c.label.toLowerCase().includes(term))
})

function move(delta) {
  if (filtered.value.length === 0) return
  active.value = (active.value + delta + filtered.value.length) % filtered.value.length
}

function run(cmd) {
  if (!cmd) return
  emit(cmd.action)
  emit("close")
}

watch(
  () => props.open,
  (isOpen) => {
    if (isOpen) {
      query.value = ""
      active.value = 0
      nextTick(() => input.value?.focus())
    }
  }
)
</script>
