import { apiFetch } from "./apiClient.js"

export function fetchMyPrescriptions() {
  return apiFetch("/prescriptions/mine")
}
