import { defineStore } from "pinia"

let uid = 0

export const useToastStore = defineStore("toast", {
  state: () => ({
    toasts: [],
  }),

  actions: {
    show({ type = "info", message, duration = 3000 }) {
      const id = ++uid
      this.toasts.push({ id, type, message })
      setTimeout(() => {
        this.remove(id)
      }, duration)
      return id
    },

    success(message) {
      return this.show({ type: "success", message })
    },

    error(message) {
      return this.show({ type: "error", message })
    },

    remove(id) {
      this.toasts = this.toasts.filter((t) => t.id !== id)
    },
  },
})
