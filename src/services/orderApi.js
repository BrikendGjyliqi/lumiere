import { apiFetch } from "./apiClient.js"

export function checkout(shippingAddressId, notes) {
  return apiFetch("/orders/checkout", { method: "POST", body: JSON.stringify({ shippingAddressId, notes }) })
}

export function fetchMyOrders(page = 0, size = 20) {
  return apiFetch(`/orders?page=${page}&size=${size}`)
}

export function fetchOrderById(id) {
  return apiFetch(`/orders/${id}`)
}
