import { defineStore } from "pinia"
import http from "../api/http.js"

const STORAGE_KEY = "lumiere_admin_auth"

function loadPersisted() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export const useAuthStore = defineStore("auth", {
  state: () => {
    const persisted = loadPersisted()
    return {
      user: persisted?.user ?? null,
      accessToken: persisted?.accessToken ?? null,
      refreshToken: persisted?.refreshToken ?? null,
    }
  },

  getters: {
    isAuthenticated: (state) => Boolean(state.accessToken && state.user),
    isAdmin: (state) => state.user?.role === "ADMIN",
  },

  actions: {
    async login(email, password) {
      const { data } = await http.post("/auth/login", { email, password })
      this.setSession(data)
      return data
    },

    async refreshSession() {
      if (!this.refreshToken) {
        throw new Error("No refresh token available.")
      }
      const { data } = await http.post("/auth/refresh", { refreshToken: this.refreshToken })
      this.setSession(data)
      return data
    },

    async logout() {
      const token = this.refreshToken
      this.clear()
      if (token) {
        // Best-effort — the session is already cleared client-side either way.
        try {
          await http.post("/auth/logout", { refreshToken: token })
        } catch {
          // ignore
        }
      }
    },

    setSession(data) {
      this.accessToken = data.accessToken
      this.refreshToken = data.refreshToken
      this.user = data.user
      this.persist()
    },

    clear() {
      this.user = null
      this.accessToken = null
      this.refreshToken = null
      localStorage.removeItem(STORAGE_KEY)
    },

    persist() {
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({ user: this.user, accessToken: this.accessToken, refreshToken: this.refreshToken })
      )
    },
  },
})
