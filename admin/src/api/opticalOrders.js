import http from "./http.js"

export async function fetchOpticalOrders({ status, q, page = 0, size = 20 } = {}) {
  const { data } = await http.get("/admin/optical-orders", { params: { status, q, page, size } })
  return data
}

export async function fetchOpticalOrderDetail(id) {
  const { data } = await http.get(`/admin/optical-orders/${id}`)
  return data
}

export async function createOpticalOrder(payload) {
  const { data } = await http.post("/admin/optical-orders", payload)
  return data
}

export async function updateOpticalOrderStatus(id, status, note) {
  const { data } = await http.patch(`/admin/optical-orders/${id}/status`, { status, note })
  return data
}

export async function addOpticalOrderPayment(id, { amount, method, notes }) {
  const { data } = await http.post(`/admin/optical-orders/${id}/payments`, { amount, method, notes })
  return data
}

export const OPTICAL_ORDER_STATUSES = ["PENDING", "ORDERED", "IN_PRODUCTION", "READY", "COLLECTED", "CANCELLED"]

export const NEXT_OPTICAL_STATUS = {
  PENDING: ["ORDERED", "CANCELLED"],
  ORDERED: ["IN_PRODUCTION", "CANCELLED"],
  IN_PRODUCTION: ["READY", "CANCELLED"],
  READY: ["COLLECTED"],
  COLLECTED: [],
  CANCELLED: [],
}
