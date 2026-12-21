import { http } from './http'

export type ApiStatus = 'UP' | 'DOWN'

export async function fetchApiStatus(): Promise<ApiStatus> {
  try {
    const { data } = await http.get<{ status: string }>('/actuator/health')
    return data.status === 'UP' ? 'UP' : 'DOWN'
  } catch {
    return 'DOWN'
  }
}
