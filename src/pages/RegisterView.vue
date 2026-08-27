<template>
  <section class="py-16 px-6 min-h-[70vh] flex items-center justify-center">
    <div class="glass-panel w-full max-w-md p-8 sm:p-10">
      <div class="text-center mb-8">
        <p class="text-gold-300 text-xs tracking-widest uppercase mb-3">Join Lumière</p>
        <h1 class="font-display text-3xl font-bold text-white">Create Account</h1>
      </div>

      <form class="space-y-4" @submit.prevent="onSubmit">
        <div class="grid grid-cols-2 gap-4">
          <input v-model="firstName" type="text" required placeholder="First name" class="input-glass" />
          <input v-model="lastName" type="text" required placeholder="Last name" class="input-glass" />
        </div>
        <input v-model="email" type="email" autocomplete="username" required placeholder="Email" class="input-glass" />
        <input v-model="phone" type="tel" placeholder="Phone (optional)" class="input-glass" />
        <input
          v-model="password"
          type="password"
          autocomplete="new-password"
          required
          minlength="8"
          placeholder="Password (min. 8 characters)"
          class="input-glass"
        />

        <p v-if="error" class="text-sm text-red-300 bg-red-400/10 border border-red-400/20 rounded-2xl px-4 py-2.5">
          {{ error }}
        </p>

        <button type="submit" class="btn-primary w-full flex items-center justify-center gap-2" :disabled="loading">
          <i v-if="loading" class="fas fa-circle-notch fa-spin"></i>
          {{ loading ? "Creating account…" : "Create Account" }}
        </button>
      </form>

      <p class="text-center text-white/50 text-sm mt-6">
        Already have an account?
        <router-link :to="{ name: 'login', query: route.query }" class="text-gold-300 hover:text-gold-200 transition">
          Sign in
        </router-link>
      </p>
    </div>
  </section>
</template>

<script setup>
import { ref } from "vue"
import { useRoute, useRouter } from "vue-router"
import { useAuthStore } from "../stores/auth.js"
import { useCartStore } from "../stores/cart.js"
import { useMeta } from "../composables/useMeta.js"

useMeta({ title: "Create Account — Lumière", description: "Create a Lumière account to check out and track orders." })

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()

const firstName = ref("")
const lastName = ref("")
const email = ref("")
const phone = ref("")
const password = ref("")
const loading = ref(false)
const error = ref("")

async function onSubmit() {
  error.value = ""
  loading.value = true
  try {
    await authStore.register({
      email: email.value,
      password: password.value,
      firstName: firstName.value,
      lastName: lastName.value,
      phone: phone.value || undefined,
    })
    await cartStore.mergeLocalIntoServer()
    const redirect = typeof route.query.redirect === "string" ? route.query.redirect : "/"
    router.replace(redirect)
  } catch (err) {
    error.value = err.message || "Could not create your account."
  } finally {
    loading.value = false
  }
}
</script>
