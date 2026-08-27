<template>
  <div class="min-h-screen flex items-center justify-center px-6 relative overflow-hidden">
    <div class="absolute -top-40 -left-40 w-96 h-96 rounded-full bg-gold-400/10 blur-3xl"></div>
    <div class="absolute -bottom-40 -right-40 w-96 h-96 rounded-full bg-teal-400/10 blur-3xl"></div>

    <div class="glass-panel w-full max-w-md p-8 sm:p-10 relative z-10">
      <div class="text-center mb-8">
        <p class="font-display text-sm tracking-[0.3em] text-gold-300 uppercase mb-2">Lumière</p>
        <h1 class="text-2xl font-bold text-white">Admin Sign In</h1>
        <p class="text-sm text-white/50 mt-2">Manage products, brands, and categories.</p>
      </div>

      <form class="space-y-4" @submit.prevent="onSubmit">
        <div>
          <label class="label-sm" for="email">Email</label>
          <input
            id="email"
            v-model="email"
            type="email"
            autocomplete="username"
            required
            class="input-glass"
            placeholder="admin@lumiere.test"
          />
        </div>

        <div>
          <label class="label-sm" for="password">Password</label>
          <input
            id="password"
            v-model="password"
            type="password"
            autocomplete="current-password"
            required
            class="input-glass"
            placeholder="••••••••"
          />
        </div>

        <p v-if="error" class="text-sm text-red-300 bg-red-400/10 border border-red-400/20 rounded-xl px-4 py-2.5">
          {{ error }}
        </p>

        <button type="submit" class="btn-primary w-full justify-center flex items-center gap-2" :disabled="loading">
          <i v-if="loading" class="fas fa-circle-notch fa-spin"></i>
          <span>{{ loading ? "Signing in…" : "Sign in" }}</span>
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue"
import { useRouter, useRoute } from "vue-router"
import { useAuthStore } from "../stores/auth.js"

const email = ref("")
const password = ref("")
const loading = ref(false)
const error = ref("")

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

async function onSubmit() {
  error.value = ""
  loading.value = true
  try {
    await authStore.login(email.value, password.value)
    if (!authStore.isAdmin) {
      authStore.clear()
      error.value = "This account does not have admin access."
      return
    }
    const redirect = typeof route.query.redirect === "string" ? route.query.redirect : "/dashboard"
    router.replace(redirect)
  } catch (err) {
    error.value = err.response?.data?.message || "Invalid email or password."
  } finally {
    loading.value = false
  }
}
</script>
