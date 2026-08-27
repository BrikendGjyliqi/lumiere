import { apiFetch } from "./apiClient.js"

export function fetchAddresses() {
  return apiFetch("/addresses")
}

export function createAddress(payload) {
  return apiFetch("/addresses", { method: "POST", body: JSON.stringify(payload) })
}

export function updateAddress(id, payload) {
  return apiFetch(`/addresses/${id}`, { method: "PUT", body: JSON.stringify(payload) })
}

export function deleteAddress(id) {
  return apiFetch(`/addresses/${id}`, { method: "DELETE" })
}
