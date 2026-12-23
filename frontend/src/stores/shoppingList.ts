import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import * as api from '@/api/lists'
import type { ListItem, ShoppingList, UpdateItemRequest } from '@/api/types'
import { budgetUsage } from '@/utils/months'

/**
 * Estado de la lista que se está viendo. Cada operación de la API devuelve la lista completa con los totales ya
 * calculados por el backend, así que el store solo la sustituye: no duplica la lógica de negocio.
 */
export const useShoppingListStore = defineStore('shoppingList', () => {
  const list = ref<ShoppingList | null>(null)
  const loading = ref(false)

  const usage = computed(() =>
    list.value ? budgetUsage(list.value.spentTotal, list.value.budget) : 0,
  )
  const pending = computed(() => list.value?.items.filter((i) => !i.purchased) ?? [])
  const done = computed(() => list.value?.items.filter((i) => i.purchased) ?? [])

  function requireList(): ShoppingList {
    if (!list.value) throw new Error('No hay ninguna lista cargada')
    return list.value
  }

  async function load(id: number) {
    loading.value = true
    try {
      list.value = await api.fetchList(id)
    } finally {
      loading.value = false
    }
  }

  async function addItem(productId: number, quantity: number) {
    list.value = await api.addItem(requireList().id, productId, quantity)
  }

  async function updateItem(item: ListItem, changes: Partial<UpdateItemRequest>) {
    const request: UpdateItemRequest = {
      quantity: item.quantity,
      estimatedUnitPrice: item.estimatedUnitPrice,
      paidAmount: item.paidAmount,
      purchased: item.purchased,
      ...changes,
    }
    list.value = await api.updateItem(requireList().id, item.id, request)
  }

  /** Marca o desmarca como comprado. Al marcar, si no hay importe pagado se usa el previsto. */
  async function togglePurchased(item: ListItem) {
    const purchased = !item.purchased
    const paidAmount =
      purchased && item.paidAmount == null ? item.estimatedTotal || null : item.paidAmount
    await updateItem(item, { purchased, paidAmount })
  }

  async function removeItem(item: ListItem) {
    list.value = await api.removeItem(requireList().id, item.id)
  }

  async function setBudget(budget: number | null) {
    list.value = await api.updateBudget(requireList().id, budget)
  }

  return {
    list,
    loading,
    usage,
    pending,
    done,
    load,
    addItem,
    updateItem,
    togglePurchased,
    removeItem,
    setBudget,
  }
})
