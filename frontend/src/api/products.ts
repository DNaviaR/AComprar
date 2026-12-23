import { http } from './http'
import type { Page, Product, ProductRequest } from './types'

export interface ProductQuery {
  search?: string
  categoryId?: number | null
  page?: number
  size?: number
}

export async function fetchProducts(query: ProductQuery = {}): Promise<Page<Product>> {
  const { data } = await http.get<Page<Product>>('/api/v1/products', {
    params: {
      search: query.search || undefined,
      categoryId: query.categoryId ?? undefined,
      page: query.page ?? 0,
      size: query.size ?? 20,
    },
  })
  return data
}

export async function createProduct(request: ProductRequest): Promise<Product> {
  const { data } = await http.post<Product>('/api/v1/products', request)
  return data
}

export async function updateProduct(id: number, request: ProductRequest): Promise<Product> {
  const { data } = await http.put<Product>(`/api/v1/products/${id}`, request)
  return data
}

export async function deleteProduct(id: number): Promise<void> {
  await http.delete(`/api/v1/products/${id}`)
}
