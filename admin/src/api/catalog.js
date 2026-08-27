import http from "./http.js"

export async function fetchProducts({ category, brand, gender, q, page = 0, size = 20 } = {}) {
  const { data } = await http.get("/products", {
    params: { category, brand, gender, q, page, size },
  })
  return data
}

export async function fetchProductById(id) {
  const { data } = await http.get(`/products/${id}`)
  return data
}

export async function createProduct(payload) {
  const { data } = await http.post("/products", payload)
  return data
}

export async function updateProduct(id, payload) {
  const { data } = await http.put(`/products/${id}`, payload)
  return data
}

export async function deleteProduct(id) {
  await http.delete(`/products/${id}`)
}

export async function uploadProductImages(id, files) {
  const formData = new FormData()
  for (const file of files) {
    formData.append("files", file)
  }
  const { data } = await http.post(`/products/${id}/images`, formData, {
    headers: { "Content-Type": "multipart/form-data" },
  })
  return data
}

export async function deleteProductImage(productId, imageId) {
  await http.delete(`/products/${productId}/images/${imageId}`)
}

export async function fetchCategories() {
  const { data } = await http.get("/categories")
  return data
}

export async function fetchBrands() {
  const { data } = await http.get("/brands")
  return data
}

export async function createBrand(name) {
  const { data } = await http.post("/brands", { name })
  return data
}

// Maps a full ProductResponse back into the shape PUT /api/products/{id} expects, so
// partial updates (e.g. toggling `active` from the list view) don't drop other fields.
export function productResponseToUpdatePayload(product, overrides = {}) {
  return {
    sku: product.sku,
    barcode: product.barcode,
    name: product.name,
    description: product.description,
    brandId: product.brand?.id ?? null,
    categoryId: product.category.id,
    purchasePrice: product.purchasePrice,
    sellingPrice: product.sellingPrice,
    vatRate: product.vatRate,
    gender: product.gender,
    stockQuantity: product.stockQuantity,
    minStock: product.minStock,
    active: product.active,
    frameDetails: product.frameDetails ? { ...product.frameDetails } : null,
    ...overrides,
  }
}
