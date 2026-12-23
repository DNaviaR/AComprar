import { http } from './http'
import type { ShoppingList, ShoppingListSummary, UpdateItemRequest } from './types'

const BASE = '/api/v1/lists'

export async function fetchLists(year: number): Promise<ShoppingListSummary[]> {
  const { data } = await http.get<ShoppingListSummary[]>(BASE, { params: { year } })
  return data
}

export async function fetchList(id: number): Promise<ShoppingList> {
  const { data } = await http.get<ShoppingList>(`${BASE}/${id}`)
  return data
}

export async function createList(
  year: number,
  month: number,
  budget: number | null,
): Promise<ShoppingList> {
  const { data } = await http.post<ShoppingList>(BASE, { year, month, budget })
  return data
}

export async function copyList(id: number, year: number, month: number): Promise<ShoppingList> {
  const { data } = await http.post<ShoppingList>(`${BASE}/${id}/copy`, { year, month })
  return data
}

export async function updateBudget(id: number, budget: number | null): Promise<ShoppingList> {
  const { data } = await http.patch<ShoppingList>(`${BASE}/${id}`, { budget })
  return data
}

export async function deleteList(id: number): Promise<void> {
  await http.delete(`${BASE}/${id}`)
}

export async function addItem(
  listId: number,
  productId: number,
  quantity: number,
): Promise<ShoppingList> {
  const { data } = await http.post<ShoppingList>(`${BASE}/${listId}/items`, { productId, quantity })
  return data
}

export async function updateItem(
  listId: number,
  itemId: number,
  request: UpdateItemRequest,
): Promise<ShoppingList> {
  const { data } = await http.put<ShoppingList>(`${BASE}/${listId}/items/${itemId}`, request)
  return data
}

export async function removeItem(listId: number, itemId: number): Promise<ShoppingList> {
  const { data } = await http.delete<ShoppingList>(`${BASE}/${listId}/items/${itemId}`)
  return data
}
