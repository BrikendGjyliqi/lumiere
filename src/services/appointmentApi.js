import { apiFetch } from "./apiClient.js"

export function fetchAvailableSlots(date) {
  return apiFetch(`/appointments/available-slots?date=${date}`)
}

export function bookAppointment({ type, scheduledAt, notes }) {
  return apiFetch("/appointments", { method: "POST", body: JSON.stringify({ type, scheduledAt, notes }) })
}

export function fetchMyAppointments() {
  return apiFetch("/appointments")
}

export function cancelAppointment(id) {
  return apiFetch(`/appointments/${id}`, { method: "DELETE" })
}

export const APPOINTMENT_TYPES = [
  { value: "EYE_EXAMINATION", label: "Eye Examination" },
  { value: "CONSULTATION", label: "Consultation" },
  { value: "FRAME_FITTING", label: "Frame Fitting" },
  { value: "COLLECTION", label: "Collection" },
  { value: "REPAIR", label: "Repair" },
  { value: "OTHER", label: "Other" },
]
