import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])

  const addItem = (item) => {
    const existItem = items.value.find(i => i.dishId === item.dishId)
    if (existItem) {
      existItem.quantity += item.quantity
    } else {
      items.value.push(item)
    }
  }

  const removeItem = (dishId) => {
    items.value = items.value.filter(i => i.dishId !== dishId)
  }

  const updateQuantity = (dishId, quantity) => {
    const item = items.value.find(i => i.dishId === dishId)
    if (item) {
      item.quantity = quantity
    }
  }

  const clearCart = () => {
    items.value = []
  }

  const getTotalPrice = () => {
    return items.value.reduce((total, item) => total + (item.price * item.quantity), 0)
  }

  return {
    items,
    addItem,
    removeItem,
    updateQuantity,
    clearCart,
    getTotalPrice
  }
})
