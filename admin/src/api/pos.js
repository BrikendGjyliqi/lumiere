import http from "./http.js"

export async function searchPosProducts({ q, barcode } = {}) {
  const { data } = await http.get("/pos/products/search", { params: { q, barcode } })
  return data
}

export async function completeSale(payload) {
  const { data } = await http.post("/pos/sales", payload)
  return data
}

export async function holdSale(payload) {
  const { data } = await http.post("/pos/sales/hold", payload)
  return data
}

export async function fetchHeldSales() {
  const { data } = await http.get("/pos/sales/held")
  return data
}

export async function resumeSale(id) {
  const { data } = await http.post(`/pos/sales/${id}/resume`)
  return data
}

export async function voidSale(id, reason) {
  const { data } = await http.post(`/pos/sales/${id}/void`, reason ? { reason } : {})
  return data
}

export async function refundSale(id, { saleItemIds, reason }) {
  const { data } = await http.post(`/pos/sales/${id}/refund`, { saleItemIds, reason })
  return data
}

export async function fetchSale(id) {
  const { data } = await http.get(`/pos/sales/${id}`)
  return data
}

export async function fetchReceipt(id) {
  const { data } = await http.get(`/pos/sales/${id}/receipt`)
  return data
}

export async function downloadReceiptPdf(id, saleNumber) {
  const { data } = await http.get(`/pos/sales/${id}/receipt.pdf`, { responseType: "blob" })
  const url = window.URL.createObjectURL(new Blob([data], { type: "application/pdf" }))
  const link = document.createElement("a")
  link.href = url
  link.download = `${saleNumber || "receipt"}.pdf`
  document.body.appendChild(link)
  link.click()
  link.remove()
  window.URL.revokeObjectURL(url)
}

export const PAYMENT_METHODS = ["CASH", "CARD", "BANK"]
