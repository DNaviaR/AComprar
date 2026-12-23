import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useAuthStore } from '../auth'
import * as api from '@/api/auth'

vi.mock('@/api/auth')

const future = new Date(Date.now() + 60 * 60 * 1000).toISOString()

describe('auth store', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.resetAllMocks()
    setActivePinia(createPinia())
  })

  it('starts logged out', () => {
    expect(useAuthStore().isAuthenticated).toBe(false)
  })

  it('logs in, trims the email and keeps the session in localStorage', async () => {
    vi.mocked(api.login).mockResolvedValue({
      token: 'abc',
      email: 'ana@example.com',
      expiresAt: future,
    })
    const store = useAuthStore()

    await store.login('  ana@example.com ', 'secreto123')

    expect(api.login).toHaveBeenCalledWith('ana@example.com', 'secreto123')
    expect(store.isAuthenticated).toBe(true)
    expect(store.token).toBe('abc')
    expect(JSON.parse(localStorage.getItem('acomprar.session')!).email).toBe('ana@example.com')
  })

  it('restores a saved session after a reload', () => {
    localStorage.setItem(
      'acomprar.session',
      JSON.stringify({ token: 't', email: 'a@b.c', expiresAt: future }),
    )

    expect(useAuthStore().email).toBe('a@b.c')
  })

  it('ignores an expired session', () => {
    const past = new Date(Date.now() - 1000).toISOString()
    localStorage.setItem(
      'acomprar.session',
      JSON.stringify({ token: 't', email: 'a@b.c', expiresAt: past }),
    )

    expect(useAuthStore().isAuthenticated).toBe(false)
  })

  it('logs out', async () => {
    vi.mocked(api.register).mockResolvedValue({
      token: 'abc',
      email: 'ana@example.com',
      expiresAt: future,
    })
    const store = useAuthStore()
    await store.register('ana@example.com', 'secreto123')

    store.logout()

    expect(store.isAuthenticated).toBe(false)
    expect(localStorage.getItem('acomprar.session')).toBeNull()
  })
})
