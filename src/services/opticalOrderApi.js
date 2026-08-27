import { apiFetch } from "./apiClient.js"

export function fetchMyOpticalOrders() {
  return apiFetch("/optical-orders/mine")
}

export function fetchOpticalOrderById(id) {
  return apiFetch(`/optical-orders/mine/${id}`)
}
