import { apiFetch } from "./apiClient.js"

export function getCart() {
  return apiFetch("/cart")
}

export function addItem(productId, quantity = 1) {
  return apiFetch("/cart/items", { method: "POST", body: JSON.stringify({ productId, quantity }) })
}

export function updateQuantity(productId, quantity) {
  return apiFetch(`/cart/items/${productId}`, { method: "PUT", body: JSON.stringify({ quantity }) })
}

export function removeItem(productId) {
  return apiFetch(`/cart/items/${productId}`, { method: "DELETE" })
}

export function clearCart() {
  return apiFetch("/cart", { method: "DELETE" })
}
