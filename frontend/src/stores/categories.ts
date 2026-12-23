import { ref } from 'vue'
import { defineStore } from 'pinia'
import { fetchCategories } from '@/api/categories'
import type { Category } from '@/api/types'

/** Las categorías casi nunca cambian: se cargan una vez y se reutilizan. */
export const useCategoriesStore = defineStore('categories', () => {
  const categories = ref<Category[]>([])
  let loaded = false

  async function load() {
    if (loaded) return
    categories.value = await fetchCategories()
    loaded = true
  }

  return { categories, load }
})
