import http from "./http.js"

export async function fetchAppointments({ status, type, from, to, page = 0, size = 100 } = {}) {
  const { data } = await http.get("/admin/appointments", { params: { status, type, from, to, page, size } })
  return data
}

export async function updateAppointmentStatus(id, status) {
  const { data } = await http.patch(`/admin/appointments/${id}/status`, { status })
  return data
}

export async function cancelAppointment(id) {
  const { data } = await http.delete(`/admin/appointments/${id}`)
  return data
}

export const APPOINTMENT_TYPES = [
  { value: "EYE_EXAMINATION", label: "Eye Examination" },
  { value: "CONSULTATION", label: "Consultation" },
  { value: "FRAME_FITTING", label: "Frame Fitting" },
  { value: "COLLECTION", label: "Collection" },
  { value: "REPAIR", label: "Repair" },
  { value: "OTHER", label: "Other" },
]

export const APPOINTMENT_STATUSES = ["PENDING", "CONFIRMED", "COMPLETED", "CANCELLED", "NO_SHOW"]
