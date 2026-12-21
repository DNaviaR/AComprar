import { describe, expect, it, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createTestingPinia } from '@pinia/testing'
import PrimeVue from 'primevue/config'
import HomeView from '../HomeView.vue'
import { useSystemStore } from '@/stores/system'

function mountHome(apiStatus: 'UP' | 'DOWN' | 'UNKNOWN') {
  const wrapper = mount(HomeView, {
    global: {
      plugins: [
        PrimeVue,
        createTestingPinia({ createSpy: vi.fn, initialState: { system: { apiStatus } } }),
      ],
    },
  })
  return { wrapper, store: useSystemStore() }
}

describe('HomeView', () => {
  it('checks the API when it is shown', () => {
    const { store } = mountHome('UNKNOWN')
    expect(store.checkApi).toHaveBeenCalledOnce()
  })

  it('shows that the API is connected', () => {
    const { wrapper } = mountHome('UP')
    expect(wrapper.get('[data-test="api-status"]').text()).toBe('API conectada')
  })

  it('shows that the API is down', () => {
    const { wrapper } = mountHome('DOWN')
    expect(wrapper.get('[data-test="api-status"]').text()).toBe('API no disponible')
  })
})
