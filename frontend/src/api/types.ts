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
