import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import * as api from '@/api/auth'

const STORAGE_KEY = 'acomprar.session'

interface Session {
  token: string
  email: string
  expiresAt: string
}

function readSession(): Session | null {
  try {
    const session = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? 'null') as Session | null
    return session && new Date(session.expiresAt) > new Date() ? session : null
  } catch {
    return null
  }
}

/** Sesión del usuario. Se guarda en localStorage para no tener que entrar cada vez que se recarga la página. */
export const useAuthStore = defineStore('auth', () => {
  const session = ref<Session | null>(readSession())

  const isAuthenticated = computed(() => session.value !== null)
  const email = computed(() => session.value?.email ?? null)
  const token = computed(() => session.value?.token ?? null)

  function start(response: api.AuthResponse) {
    session.value = { token: response.token, email: response.email, expiresAt: response.expiresAt }
    localStorage.setItem(STORAGE_KEY, JSON.stringify(session.value))
  }

  async function login(emailValue: string, password: string) {
    start(await api.login(emailValue.trim(), password))
  }

  async function register(emailValue: string, password: string) {
    start(await api.register(emailValue.trim(), password))
  }

  function logout() {
    session.value = null
    localStorage.removeItem(STORAGE_KEY)
  }

  return { isAuthenticated, email, token, login, register, logout }
})
