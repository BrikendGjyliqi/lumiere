import { defineStore } from "pinia"

let uid = 0

export const useToastStore = defineStore("toast", {
  state: () => ({
    toasts: [],
  }),

  actions: {
    show({ type = "info", message, duration = 2500 }) {
      const id = ++uid
      this.toasts.push({ id, type, message })
      setTimeout(() => {
        this.remove(id)
      }, duration)
      return id
    },

    remove(id) {
      this.toasts = this.toasts.filter((t) => t.id !== id)
    },
  },
})
