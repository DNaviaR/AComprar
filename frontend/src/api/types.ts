/** Tipos que reflejan los DTOs de la API del backend. */

export type Unit = 'UNIT' | 'KILOGRAM' | 'GRAM' | 'LITER' | 'MILLILITER' | 'PACK'

export interface Category {
  id: number
  name: string
}

export interface Product {
  id: number
  name: string
  unit: Unit
  defaultPrice: number | null
  category: Category
}

export interface ProductRequest {
  name: string
  categoryId: number | null
  unit: Unit
  defaultPrice: number | null
}

export interface Page<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

/** Error en formato Problem Details (RFC 9457) que devuelve la API. */
export interface ApiProblem {
  status: number
  title: string
  detail: string
  errors?: Record<string, string>
}

export interface ListItem {
  id: number
  productId: number
  productName: string
  categoryName: string
  unit: Unit
  quantity: number
  estimatedUnitPrice: number | null
  estimatedTotal: number
  paidAmount: number | null
  purchased: boolean
}

export interface ShoppingListSummary {
  id: number
  year: number
  month: number
  budget: number | null
  estimatedTotal: number
  spentTotal: number
  itemCount: number
  purchasedCount: number
}

export interface ShoppingList extends ShoppingListSummary {
  items: ListItem[]
}

export interface UpdateItemRequest {
  quantity: number
  estimatedUnitPrice: number | null
  paidAmount: number | null
  purchased: boolean
}
