import { defineStore } from "pinia"

// Holds the in-progress sale client-side. Nothing is persisted to the backend until
// "Complete Sale" or "Hold Sale" is pressed — see PosService.startSale in the backend,
// which deliberately has no draft-row-per-keystroke concept.
export const usePosStore = defineStore("pos", {
  state: () => ({
    items: [], // { productId, name, sku, barcode, imageUrl, unitPrice, vatRate, stockQuantity, quantity, discount }
    customer: null, // { id, name } | null (walk-in)
    heldSaleId: null, // set when the current ticket was loaded from a held sale
  }),

  getters: {
    isEmpty: (state) => state.items.length === 0,

    subtotal: (state) => state.items.reduce((sum, i) => sum + i.unitPrice * i.quantity, 0),

    discountTotal: (state) => state.items.reduce((sum, i) => sum + (Number(i.discount) || 0), 0),

    vatTotal: (state) =>
      state.items.reduce((sum, i) => {
        const lineTotal = Math.max(0, i.unitPrice * i.quantity - (Number(i.discount) || 0))
        return sum + (lineTotal * (Number(i.vatRate) || 0)) / 100
      }, 0),

    total() {
      return this.subtotal - this.discountTotal + this.vatTotal
    },
  },

  actions: {
    addProduct(product, quantity = 1) {
      const existing = this.items.find((i) => i.productId === product.id)
      if (existing) {
        existing.quantity += quantity
        return
      }
      this.items.push({
        productId: product.id,
        name: product.name,
        sku: product.sku,
        barcode: product.barcode,
        imageUrl: product.imageUrl,
        unitPrice: Number(product.sellingPrice),
        vatRate: Number(product.vatRate),
        stockQuantity: product.stockQuantity,
        quantity,
        discount: 0,
      })
    },

    setQuantity(productId, quantity) {
      const item = this.items.find((i) => i.productId === productId)
      if (!item) return
      if (quantity <= 0) {
        this.removeItem(productId)
        return
      }
      item.quantity = quantity
    },

    incrementQuantity(productId, delta) {
      const item = this.items.find((i) => i.productId === productId)
      if (!item) return
      this.setQuantity(productId, item.quantity + delta)
    },

    setDiscount(productId, discount) {
      const item = this.items.find((i) => i.productId === productId)
      if (!item) return
      item.discount = Math.max(0, Number(discount) || 0)
    },

    removeItem(productId) {
      this.items = this.items.filter((i) => i.productId !== productId)
    },

    setCustomer(customer) {
      this.customer = customer
    },

    loadFromHeldSale(heldSaleId, cartItems, customer) {
      this.heldSaleId = heldSaleId
      this.items = cartItems
      this.customer = customer
    },

    toSaleItemsPayload() {
      return this.items.map((i) => ({
        productId: i.productId,
        quantity: i.quantity,
        discount: i.discount || 0,
      }))
    },

    reset() {
      this.items = []
      this.customer = null
      this.heldSaleId = null
    },
  },
})
