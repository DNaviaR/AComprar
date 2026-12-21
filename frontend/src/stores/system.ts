import { ref } from 'vue'
import { defineStore } from 'pinia'
import { fetchApiStatus, type ApiStatus } from '@/api/system'

export const useSystemStore = defineStore('system', () => {
  const apiStatus = ref<ApiStatus | 'UNKNOWN'>('UNKNOWN')

  async function checkApi() {
    apiStatus.value = await fetchApiStatus()
  }

  return { apiStatus, checkApi }
})
