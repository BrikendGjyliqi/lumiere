import { defineStore } from "pinia";
import { useAuthStore } from "./auth.js";
import { useToastStore } from "./toast.js";
import * as cartApi from "../services/cartApi.js";

const STORAGE_KEY = "gs_cart";

function loadLocal() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : [];
  } catch {
    return [];
  }
}

function persistLocal(items) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(items));
  } catch {
    // ignore storage quota / privacy-mode errors
  }
}

// Server cart items arrive shaped differently than local ones — normalize to the same
// { id, name, image, sellingPrice, qty, ... } shape the UI already renders everywhere.
function mapServerItem(item) {
  return {
    id: item.productId,
    name: item.productName,
    image: item.imageUrl,
    sellingPrice: item.sellingPrice,
    qty: item.quantity,
    availableStock: item.availableStock,
    active: item.active,
  };
}

export const useCartStore = defineStore("cartStore", {
  state: () => ({
    items: loadLocal(),
    loading: false,
  }),

  actions: {
    async addToCart(product, qty = 1) {
      const auth = useAuthStore();
      if (auth.isAuthenticated) {
        try {
          const data = await cartApi.addItem(product.id, qty);
          this.items = data.items.map(mapServerItem);
        } catch (err) {
          useToastStore().show({ type: "error", message: err.message || "Couldn't add to cart." });
        }
        return;
      }
      const existing = this.items.find((p) => p.id === product.id);
      if (existing) {
        existing.qty += qty;
      } else {
        this.items.push({ ...product, qty });
      }
      persistLocal(this.items);
    },

    async removeItem(id) {
      const auth = useAuthStore();
      if (auth.isAuthenticated) {
        try {
          const data = await cartApi.removeItem(id);
          this.items = data.items.map(mapServerItem);
        } catch (err) {
          useToastStore().show({ type: "error", message: err.message || "Couldn't remove item." });
        }
        return;
      }
      this.items = this.items.filter((p) => p.id !== id);
      persistLocal(this.items);
    },

    async incrementQty(id) {
      const item = this.items.find((p) => p.id === id);
      if (!item) return;
      await this.setQty(id, item.qty + 1);
    },

    async decrementQty(id) {
      const item = this.items.find((p) => p.id === id);
      if (!item) return;
      await this.setQty(id, item.qty - 1);
    },

    async setQty(id, qty) {
      if (qty <= 0) {
        return this.removeItem(id);
      }
      const auth = useAuthStore();
      if (auth.isAuthenticated) {
        try {
          const data = await cartApi.updateQuantity(id, qty);
          this.items = data.items.map(mapServerItem);
        } catch (err) {
          useToastStore().show({ type: "error", message: err.message || "Couldn't update quantity." });
        }
        return;
      }
      const item = this.items.find((p) => p.id === id);
      if (item) item.qty = qty;
      persistLocal(this.items);
    },

    async clearCart() {
      const auth = useAuthStore();
      if (auth.isAuthenticated) {
        await cartApi.clearCart();
      }
      this.items = [];
      persistLocal(this.items);
    },

    // Pulls the authoritative server cart — called on app boot when already signed in.
    async fetchServerCart() {
      const auth = useAuthStore();
      if (!auth.isAuthenticated) return;
      this.loading = true;
      try {
        const data = await cartApi.getCart();
        this.items = data.items.map(mapServerItem);
      } finally {
        this.loading = false;
      }
    },

    // Called right after login/register: pushes whatever was added as a guest into the
    // real server cart, then switches over to server-backed state for the rest of the session.
    async mergeLocalIntoServer() {
      const localItems = loadLocal();
      persistLocal([]);
      this.loading = true;
      try {
        for (const item of localItems) {
          try {
            await cartApi.addItem(item.id, item.qty);
          } catch {
            // best-effort — e.g. an item that's since gone out of stock or inactive
          }
        }
        const data = await cartApi.getCart();
        this.items = data.items.map(mapServerItem);
      } finally {
        this.loading = false;
      }
    },

    // Called on logout: drop server-backed state and fall back to whatever's in local storage.
    resetToGuest() {
      this.items = loadLocal();
    },
  },

  getters: {
    count: (state) => state.items.reduce((sum, p) => sum + p.qty, 0),
    subtotal: (state) => state.items.reduce((sum, p) => sum + (p.sellingPrice * p.qty), 0),
    shipping() {
      return this.subtotal >= 50 ? 0 : 4.99
    },
    total() {
      return this.subtotal + this.shipping
    }
  },
});
