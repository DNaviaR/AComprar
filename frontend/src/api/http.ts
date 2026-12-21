import axios from 'axios'

/** Cliente HTTP compartido por todos los módulos de la API. */
export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '',
  headers: { 'Content-Type': 'application/json' },
  timeout: 10_000,
})
