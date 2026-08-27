// Product catalog data layer — normalizes responses from the real LUMIÈRE API
// into the flat shape ShopView/ProductView/ProductCard consume. No client-side
// cache: prices and stock come from a live, admin-managed catalog now, so a
// stale snapshot would be actively wrong (Phase 3/4 need live stock).

import {
  fetchProducts as apiFetchProducts,
  fetchProductById as apiFetchProductById,
  fetchCategories as apiFetchCategories,
  fetchBrands as apiFetchBrands,
} from "../services/productsApi.js"

const SORT_MAP = {
  "price-asc": "price_asc",
  "price-desc": "price_desc",
  newest: "newest",
}

function coverImage(item) {
  return item.imageUrl || (item.imageUrls && item.imageUrls[0]) || null
}

function mapListItem(item) {
  return {
    id: item.id,
    name: item.name,
    sku: item.sku,
    brand: item.brand?.name || null,
    categoryName: item.category?.name || null,
    categorySlug: item.category?.slug || null,
    sellingPrice: Number(item.sellingPrice),
    gender: item.gender ? item.gender.toLowerCase() : null,
    stockQuantity: item.stockQuantity,
    inStock: item.stockQuantity > 0,
    active: item.active,
    image: coverImage(item),
  }
}

function mapDetail(item) {
  const image = coverImage(item)
  const gallery = item.imageUrls && item.imageUrls.length ? item.imageUrls : image ? [image] : []

  return {
    ...mapListItem(item),
    description: item.description || "",
    purchasePrice: item.purchasePrice != null ? Number(item.purchasePrice) : null,
    vatRate: item.vatRate != null ? Number(item.vatRate) : null,
    minStock: item.minStock,
    gallery,
    frameDetails: item.frameDetails || null,
  }
}

/**
 * filters: { category (slug), brand (id), gender ('men'|'women'|'unisex'),
 * q, minPrice, maxPrice, sort ('price-asc'|'price-desc'|'newest'), page, size }
 */
export async function fetchProducts(filters = {}) {
  const data = await apiFetchProducts({
    category: filters.category || undefined,
    brand: filters.brand || undefined,
    gender: filters.gender ? filters.gender.toUpperCase() : undefined,
    q: filters.q || undefined,
    minPrice: filters.minPrice ?? undefined,
    maxPrice: filters.maxPrice ?? undefined,
    sort: SORT_MAP[filters.sort] || undefined,
    page: filters.page ?? 0,
    size: filters.size ?? 12,
  })

  return {
    items: data.items.map(mapListItem),
    page: data.page,
    size: data.size,
    totalItems: data.totalItems,
    totalPages: data.totalPages,
  }
}

export async function fetchProductById(id) {
  const data = await apiFetchProductById(id)
  return mapDetail(data)
}

export async function fetchCategories() {
  const categories = await apiFetchCategories()
  return categories.map((c) => ({ id: c.id, name: c.name, slug: c.slug }))
}

export async function fetchBrands() {
  const brands = await apiFetchBrands()
  return brands.map((b) => ({ id: b.id, name: b.name }))
}
