// Authenticated fetch wrapper — attaches the bearer token, and on a 401 does a single
// silent refresh-and-retry before giving up. Kept dependency-free (native fetch) to match
// the existing services/productsApi.js pattern rather than introducing axios.

import { useAuthStore } from "../stores/auth.js"

export const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080/api"

let refreshPromise = null

async function parseBody(res) {
  const text = await res.text()
  if (!text) return null
  try {
    return JSON.parse(text)
  } catch {
    return null
  }
}

export async function apiFetch(path, options = {}) {
  const authStore = useAuthStore()

  const doFetch = () => {
    const headers = { "Content-Type": "application/json", ...(options.headers || {}) }
    if (authStore.accessToken) {
      headers.Authorization = `Bearer ${authStore.accessToken}`
    }
    return fetch(`${API_BASE}${path}`, { ...options, headers })
  }

  let res = await doFetch()

  if (res.status === 401 && authStore.refreshToken && !path.startsWith("/auth/")) {
    try {
      if (!refreshPromise) {
        refreshPromise = authStore.refreshSession().finally(() => {
          refreshPromise = null
        })
      }
      await refreshPromise
      res = await doFetch()
    } catch {
      authStore.clear()
    }
  }

  const data = await parseBody(res)
  if (!res.ok) {
    const error = new Error(data?.message || `Request failed (${res.status})`)
    error.status = res.status
    error.code = data?.code
    throw error
  }
  return data
}
