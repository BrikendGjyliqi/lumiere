<template>
  <div 
    v-if="open"
    class="fixed inset-0 bg-black/80 backdrop-blur-md z-[99999] flex justify-center items-start pt-40 px-6">

    <div class="max-w-3xl w-full relative">

      <!-- Close button -->
      <button 
        @click="close()"
        class="absolute right-2 -top-12 text-white text-4xl hover:text-yellow-400 transition">
        ×
      </button>

      <!-- Input -->
      <input 
        type="text"
        v-model="query"
        @input="show = true"
        placeholder="Search products..."
        class="w-full px-6 py-4 bg-[#111] border border-yellow-500 text-white 
               rounded-2xl shadow-lg outline-none text-xl"
      />

      <!-- Results -->
      <div 
        v-if="show && filtered.length > 0"
        class="mt-4 bg-[#0f0f0f] border border-slate-700 rounded-2xl p-4 shadow-xl">

        <div 
          v-for="p in filtered.slice(0,6)" 
          :key="p.id"
          class="flex items-center gap-4 p-3 rounded-xl hover:bg-[#1a1a1a] cursor-pointer transition"
          @click="goTo(p.id)"
        >
          <img :src="p.image" class="w-16 h-16 object-cover rounded-lg" />

          <div>
            <p class="text-white font-semibold">{{ p.name }}</p>
            <p class="text-yellow-400">€{{ p.price }}</p>
          </div>
        </div>

      </div>

    </div>

  </div>
</template>

<script setup>
import { ref, computed } from "vue"
import { useRouter } from "vue-router"
import { useSearchProducts } from "../stores/searchProducts"  // we'll create this

const router = useRouter()

const open = ref(false)
const query = ref("")
const show = ref(false)

// get all products from a global store
const productStore = useSearchProducts()

const filtered = computed(() => {
  if (!query.value) return []
  return productStore.all.filter(p =>
    p.name.toLowerCase().includes(query.value.toLowerCase())
  )
})

function openModal() {
  open.value = true
}
function close() {
  open.value = false
  query.value = ""
  show.value = false
}
function goTo(id) {
  router.push("/product/" + id)
  close()
}

defineExpose({ openModal })
</script>
