import { defineStore } from 'pinia'
import { http } from '../api/http'

export const useCartStore = defineStore('cart', {
  state: () => ({
    items: [] as any[],
    totalAmount: 0
  }),
  actions: {
    async fetchCart() {
      const data = await http.get<any, { items: any[]; totalAmount: number }>('/cart')
      this.items = data.items
      this.totalAmount = data.totalAmount
    },
    async add(productId: number, quantity = 1) {
      const data = await http.post<any, { items: any[]; totalAmount: number }>('/cart', { productId, quantity })
      this.items = data.items
      this.totalAmount = data.totalAmount
    },
    async update(productId: number, quantity: number) {
      const data = await http.put<any, { items: any[]; totalAmount: number }>('/cart', { productId, quantity })
      this.items = data.items
      this.totalAmount = data.totalAmount
    },
    async remove(productId: number) {
      const data = await http.delete<any, { items: any[]; totalAmount: number }>('/cart', { params: { productId } })
      this.items = data.items
      this.totalAmount = data.totalAmount
    },
    async clear() {
      await http.delete('/cart/clear')
      this.items = []
      this.totalAmount = 0
    }
  }
})
