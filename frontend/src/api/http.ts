import axios from 'axios'

/** Cliente HTTP compartido por todos los módulos de la API. */
export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '',
  headers: { 'Content-Type': 'application/json' },
  timeout: 10_000,
})

interface AuthHandlers {
  getToken: () => string | null
  onUnauthorized: () => void
}

let handlers: AuthHandlers = { getToken: () => null, onUnauthorized: () => {} }

/**
 * Conecta el cliente HTTP con la sesión. Se hace desde main.ts para que este módulo no dependa del store
 * (y así evitar dependencias circulares).
 */
export function setAuthHandlers(value: AuthHandlers) {
  handlers = value
}

// Añade el token a cada petición.
http.interceptors.request.use((config) => {
  const token = handlers.getToken()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Si la API responde 401 con un token puesto, la sesión ha caducado.
http.interceptors.response.use(undefined, (error) => {
  if (
    axios.isAxiosError(error) &&
    error.response?.status === 401 &&
    error.config?.headers?.Authorization
  ) {
    handlers.onUnauthorized()
  }
  return Promise.reject(error)
})
