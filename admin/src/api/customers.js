import http from "./http.js"

export async function fetchCustomers() {
  const { data } = await http.get("/admin/customers")
  return data
}
