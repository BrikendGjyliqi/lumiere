import { defineStore } from "pinia"
import { apiFetch } from "../services/apiClient.js"

const STORAGE_KEY = "gs_auth"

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
  },

  actions: {
    async register({ email, password, firstName, lastName, phone }) {
      const data = await apiFetch("/auth/register", {
        method: "POST",
        body: JSON.stringify({ email, password, firstName, lastName, phone }),
      })
      this.setSession(data)
      return data
    },

    async login(email, password) {
      const data = await apiFetch("/auth/login", {
        method: "POST",
        body: JSON.stringify({ email, password }),
      })
      this.setSession(data)
      return data
    },

    async refreshSession() {
      if (!this.refreshToken) {
        throw new Error("No refresh token available.")
      }
      const data = await apiFetch("/auth/refresh", {
        method: "POST",
        body: JSON.stringify({ refreshToken: this.refreshToken }),
      })
      this.setSession(data)
      return data
    },

    async logout() {
      const token = this.refreshToken
      this.clear()
      if (token) {
        try {
          await apiFetch("/auth/logout", {
            method: "POST",
            body: JSON.stringify({ refreshToken: token }),
          })
        } catch {
          // best-effort — session is already cleared client-side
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
