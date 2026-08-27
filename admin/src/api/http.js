import axios from "axios"
import { useAuthStore } from "../stores/auth.js"

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080/api"

const http = axios.create({
  baseURL: API_BASE,
})

let refreshPromise = null

http.interceptors.request.use((config) => {
  const authStore = useAuthStore()
  if (authStore.accessToken) {
    config.headers.Authorization = `Bearer ${authStore.accessToken}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    const status = error.response?.status
    const isAuthEndpoint = originalRequest?.url?.startsWith("/auth/")

    if (status !== 401 || isAuthEndpoint || originalRequest._retried) {
      return Promise.reject(error)
    }

    originalRequest._retried = true
    const authStore = useAuthStore()

    try {
      if (!refreshPromise) {
        refreshPromise = authStore.refreshSession().finally(() => {
          refreshPromise = null
        })
      }
      await refreshPromise
      originalRequest.headers.Authorization = `Bearer ${authStore.accessToken}`
      return http(originalRequest)
    } catch (refreshError) {
      authStore.clear()
      if (window.location.pathname !== "/login") {
        window.location.href = "/login"
      }
      return Promise.reject(refreshError)
    }
  }
)

export default http
export { API_BASE }
