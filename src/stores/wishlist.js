import { defineStore } from "pinia"

const STORAGE_KEY = "gs_wishlist"

function loadInitial() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? JSON.parse(raw) : []
  } catch {
    return []
  }
}

function persist(items) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(items))
  } catch {
    // ignore storage quota / privacy-mode errors
  }
}

export const useWishlistStore = defineStore("wishlist", {
  state: () => ({
    items: loadInitial(),
  }),

  actions: {
    toggle(id) {
      const idx = this.items.indexOf(id)
      if (idx === -1) {
        this.items.push(id)
      } else {
        this.items.splice(idx, 1)
      }
      persist(this.items)
    },

    isInWishlist(id) {
      return this.items.includes(id)
    },

    clear() {
      this.items = []
      persist(this.items)
    },
  },
})
