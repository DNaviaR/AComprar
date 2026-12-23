import { http } from './http'

export interface AuthResponse {
  token: string
  expiresAt: string
  email: string
}

export async function register(email: string, password: string): Promise<AuthResponse> {
  const { data } = await http.post<AuthResponse>('/api/v1/auth/register', { email, password })
  return data
}

export async function login(email: string, password: string): Promise<AuthResponse> {
  const { data } = await http.post<AuthResponse>('/api/v1/auth/login', { email, password })
  return data
}
