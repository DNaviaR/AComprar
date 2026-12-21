import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useSystemStore } from '../system'
import { fetchApiStatus } from '@/api/system'

vi.mock('@/api/system', () => ({ fetchApiStatus: vi.fn<typeof fetchApiStatus>() }))

describe('system store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('starts with an unknown status', () => {
    expect(useSystemStore().apiStatus).toBe('UNKNOWN')
  })

  it('stores the status returned by the API', async () => {
    vi.mocked(fetchApiStatus).mockResolvedValue('UP')
    const store = useSystemStore()

    await store.checkApi()

    expect(store.apiStatus).toBe('UP')
  })
})
