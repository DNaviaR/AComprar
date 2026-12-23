import { http } from './http'
import type { Category } from './types'

export async function fetchCategories(): Promise<Category[]> {
  const { data } = await http.get<Category[]>('/api/v1/categories')
  return data
}
