import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useShoppingListStore } from '../shoppingList'
import * as api from '@/api/lists'
import type { ListItem, ShoppingList } from '@/api/types'

vi.mock('@/api/lists')

function item(overrides: Partial<ListItem> = {}): ListItem {
  return {
    id: 10,
    productId: 1,
    productName: 'Pan',
    categoryName: 'Despensa',
    unit: 'UNIT',
    quantity: 2,
    estimatedUnitPrice: 1.2,
    estimatedTotal: 2.4,
    paidAmount: null,
    purchased: false,
    ...overrides,
  }
}

function list(items: ListItem[], overrides: Partial<ShoppingList> = {}): ShoppingList {
  return {
    id: 1,
    year: 2027,
    month: 1,
    budget: 100,
    estimatedTotal: 2.4,
    spentTotal: 0,
    itemCount: items.length,
    purchasedCount: items.filter((i) => i.purchased).length,
    items,
    ...overrides,
  }
}

describe('shoppingList store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.resetAllMocks()
  })

  it('loads a list and splits pending and purchased items', async () => {
    vi.mocked(api.fetchList).mockResolvedValue(
      list([item({ id: 1 }), item({ id: 2, purchased: true })], { spentTotal: 25 }),
    )
    const store = useShoppingListStore()

    await store.load(1)

    expect(store.pending.map((i) => i.id)).toEqual([1])
    expect(store.done.map((i) => i.id)).toEqual([2])
    expect(store.usage).toBe(25)
  })

  it('uses the estimated total as the paid amount when marking an item as purchased', async () => {
    const bread = item()
    vi.mocked(api.fetchList).mockResolvedValue(list([bread]))
    vi.mocked(api.updateItem).mockResolvedValue(
      list([{ ...bread, purchased: true, paidAmount: 2.4 }]),
    )
    const store = useShoppingListStore()
    await store.load(1)

    await store.togglePurchased(bread)

    expect(api.updateItem).toHaveBeenCalledWith(1, 10, {
      quantity: 2,
      estimatedUnitPrice: 1.2,
      paidAmount: 2.4,
      purchased: true,
    })
    expect(store.done).toHaveLength(1)
  })

  it('keeps the paid amount the user typed when marking as purchased', async () => {
    const bread = item({ paidAmount: 3 })
    vi.mocked(api.fetchList).mockResolvedValue(list([bread]))
    vi.mocked(api.updateItem).mockResolvedValue(list([bread]))
    const store = useShoppingListStore()
    await store.load(1)

    await store.togglePurchased(bread)

    expect(api.updateItem).toHaveBeenCalledWith(
      1,
      10,
      expect.objectContaining({ paidAmount: 3, purchased: true }),
    )
  })
})
