import http from "./http.js"

export async function createPrescription(payload) {
  const { data } = await http.post("/admin/prescriptions", payload)
  return data
}

export async function fetchPrescriptionHistory(customerId) {
  const { data } = await http.get(`/admin/prescriptions/customer/${customerId}`)
  return data
}
