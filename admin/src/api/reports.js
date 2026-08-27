import http from "./http.js"

export async function fetchDashboardSummary() {
  const { data } = await http.get("/admin/reports/dashboard-summary")
  return data
}

export async function fetchRevenueSeries(from, to, granularity = "day") {
  const { data } = await http.get("/admin/reports/revenue-series", { params: { from, to, granularity } })
  return data
}

export async function fetchTopProducts(from, to, limit = 5, by = "revenue") {
  const { data } = await http.get("/admin/reports/top-products", { params: { from, to, limit, by } })
  return data
}

export async function fetchSalesByCategory(from, to) {
  const { data } = await http.get("/admin/reports/sales-by-category", { params: { from, to } })
  return data
}

export async function fetchSalesByPaymentMethod(from, to) {
  const { data } = await http.get("/admin/reports/sales-by-payment-method", { params: { from, to } })
  return data
}

export async function fetchRecentActivity(limit = 20) {
  const { data } = await http.get("/admin/reports/recent-activity", { params: { limit } })
  return data
}

export function ordersExportUrl(from, to) {
  const params = new URLSearchParams()
  if (from) params.set("from", from)
  if (to) params.set("to", to)
  return `/admin/reports/export/orders.csv?${params.toString()}`
}

export function inventoryExportUrl() {
  return "/admin/reports/export/inventory.csv"
}

// CSV endpoints require the bearer token, so a plain <a href> download won't carry auth —
// fetch as a blob through the authenticated client and trigger the save manually.
export async function downloadCsv(url, filename) {
  const response = await http.get(url, { responseType: "blob" })
  const blob = new Blob([response.data], { type: "text/csv" })
  const link = document.createElement("a")
  link.href = URL.createObjectURL(blob)
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(link.href)
}
