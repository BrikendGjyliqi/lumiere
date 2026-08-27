import http from "./http.js"

export async function fetchInventorySummary() {
  const { data } = await http.get("/inventory/summary")
  return data
}

export async function fetchLowStockProducts() {
  const { data } = await http.get("/inventory/low-stock")
  return data
}

export async function fetchMovements({ productId, type, page = 0, size = 20 } = {}) {
  const { data } = await http.get("/inventory/movements", {
    params: { productId, type, page, size },
  })
  return data
}

export async function fetchProductMovements(productId, { page = 0, size = 20 } = {}) {
  const { data } = await http.get(`/inventory/products/${productId}/movements`, {
    params: { page, size },
  })
  return data
}

export async function adjustStock({ productId, quantityChange, type, reason, allowNegative }) {
  const { data } = await http.post("/inventory/adjust", {
    productId,
    quantityChange,
    type,
    reason,
    allowNegative,
  })
  return data
}

export const MOVEMENT_TYPES = [
  "PURCHASE",
  "SALE",
  "CUSTOMER_RETURN",
  "SUPPLIER_RETURN",
  "DAMAGE",
  "LOST",
  "MANUAL_ADJUSTMENT",
]
