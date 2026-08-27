import http from "./http.js"

export async function fetchOrders({ status, q, page = 0, size = 20 } = {}) {
  const { data } = await http.get("/admin/orders", { params: { status, q, page, size } })
  return data
}

export async function fetchOrderDetail(id) {
  const { data } = await http.get(`/admin/orders/${id}`)
  return data
}

export async function updateOrderStatus(id, status, note) {
  const { data } = await http.patch(`/admin/orders/${id}/status`, { status, note })
  return data
}

export async function addPayment(id, { amount, method, notes }) {
  const { data } = await http.post(`/admin/orders/${id}/payments`, { amount, method, notes })
  return data
}

export const ORDER_STATUSES = ["PENDING", "CONFIRMED", "PROCESSING", "READY", "COMPLETED", "CANCELLED"]

export const NEXT_STATUS = {
  PENDING: ["CONFIRMED", "CANCELLED"],
  CONFIRMED: ["PROCESSING", "CANCELLED"],
  PROCESSING: ["READY"],
  READY: ["COMPLETED"],
  COMPLETED: [],
  CANCELLED: [],
}
