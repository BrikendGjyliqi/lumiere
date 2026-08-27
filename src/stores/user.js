import { defineStore } from "pinia"

const STORAGE_KEY = "gs_user"

const DEFAULT_USER = {
  name: "John Doe",
  email: "john@example.com",
  phone: "+383 49 123 456",
  dob: "",
  preferredStore: "Prishtinë",
  newsletter: true,
  memberSince: 2024,
}

function loadInitial() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? { ...DEFAULT_USER, ...JSON.parse(raw) } : { ...DEFAULT_USER }
  } catch {
    return { ...DEFAULT_USER }
  }
}

function persist(user) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(user))
  } catch {
    // ignore storage errors
  }
}

export const useUserStore = defineStore("user", {
  state: () => loadInitial(),

  actions: {
    update(fields) {
      Object.assign(this, fields)
      persist({ ...this.$state })
    },
  },
})
