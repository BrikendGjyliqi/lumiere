// Network layer for the product catalog — talks to the real LUMIÈRE backend.

export const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080/api"

export function buildUrl(path, params) {
  const url = new URL(`${API_BASE}${path}`)
  if (params) {
    for (const [key, value] of Object.entries(params)) {
      if (value !== undefined && value !== null && value !== "") {
        url.searchParams.set(key, value)
      }
    }
  }
  return url
}

export async function getJson(path, params) {
  const res = await fetch(buildUrl(path, params))
  if (!res.ok) {
    const error = new Error(`Failed to load data (${res.status})`)
    error.status = res.status
    throw error
  }
  return res.json()
}

// filters: { category, brand, gender, q, minPrice, maxPrice, sort, page, size }
export async function fetchProducts(filters = {}) {
  return getJson("/products", filters)
}

export async function fetchProductById(id) {
  return getJson(`/products/${id}`)
}

export async function fetchCategories() {
  return getJson("/categories")
}

export async function fetchBrands() {
  return getJson("/brands")
}
