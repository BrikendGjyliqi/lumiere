import http from "./http.js"

export async function fetchLenses() {
  const { data } = await http.get("/admin/lenses")
  return data
}

export async function fetchLensById(id) {
  const { data } = await http.get(`/admin/lenses/${id}`)
  return data
}

export async function createLens(payload) {
  const { data } = await http.post("/admin/lenses", payload)
  return data
}

export async function updateLens(id, payload) {
  const { data } = await http.put(`/admin/lenses/${id}`, payload)
  return data
}

export async function deleteLens(id) {
  await http.delete(`/admin/lenses/${id}`)
}

export async function uploadLensImages(id, files) {
  const formData = new FormData()
  for (const file of files) {
    formData.append("files", file)
  }
  const { data } = await http.post(`/admin/lenses/${id}/images`, formData, {
    headers: { "Content-Type": "multipart/form-data" },
  })
  return data
}

export async function deleteLensImage(lensId, imageId) {
  await http.delete(`/admin/lenses/${lensId}/images/${imageId}`)
}

export async function fetchLensCoatings() {
  const { data } = await http.get("/admin/lens-coatings")
  return data
}

export async function createLensCoating(payload) {
  const { data } = await http.post("/admin/lens-coatings", payload)
  return data
}

export async function updateLensCoating(id, payload) {
  const { data } = await http.put(`/admin/lens-coatings/${id}`, payload)
  return data
}

export async function deleteLensCoating(id) {
  await http.delete(`/admin/lens-coatings/${id}`)
}

export const LENS_TYPES = [
  { value: "SINGLE_VISION", label: "Single Vision" },
  { value: "PROGRESSIVE", label: "Progressive" },
  { value: "BIFOCAL", label: "Bifocal" },
  { value: "OFFICE", label: "Office" },
  { value: "READING", label: "Reading" },
  { value: "COMPUTER", label: "Computer" },
]

export const LENS_MATERIALS = ["1.50", "1.56", "1.60", "1.67", "1.74", "POLYCARBONATE"]
