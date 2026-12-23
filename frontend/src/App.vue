<script setup lang="ts">
import { RouterLink, RouterView, useRouter } from 'vue-router'
import Button from 'primevue/button'
import ConfirmDialog from 'primevue/confirmdialog'
import Toast from 'primevue/toast'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.logout()
  router.push({ name: 'login' })
}
</script>

<template>
  <Toast />
  <ConfirmDialog />
  <header class="app-header">
    <RouterLink to="/" class="brand">
      <i class="pi pi-shopping-cart" aria-hidden="true"></i>
      <h1>AComprar</h1>
    </RouterLink>
    <template v-if="auth.isAuthenticated">
      <nav class="app-nav">
        <RouterLink to="/lists">Mis listas</RouterLink>
        <RouterLink to="/products">Productos</RouterLink>
      </nav>
      <div class="user">
        <span class="email" data-test="user-email">{{ auth.email }}</span>
        <Button label="Salir" icon="pi pi-sign-out" text size="small" @click="logout" />
      </div>
    </template>
  </header>
  <main class="app-main">
    <RouterView />
  </main>
</template>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  gap: 2rem;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid var(--p-content-border-color);
}

.brand {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  color: inherit;
  text-decoration: none;
}

.brand h1 {
  margin: 0;
  font-size: 1.5rem;
}

.app-nav {
  display: flex;
  gap: 1.25rem;
  flex: 1;
}

.app-nav a {
  color: var(--p-text-muted-color);
  text-decoration: none;
  font-weight: 500;
}

.app-nav a.router-link-active {
  color: var(--p-primary-color);
}

.user {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.email {
  color: var(--p-text-muted-color);
  font-size: 0.875rem;
}

.app-main {
  max-width: 1040px;
  margin: 2rem auto;
  padding: 0 1rem;
}

@media (max-width: 640px) {
  .app-header {
    flex-wrap: wrap;
    gap: 0.75rem;
  }

  .email {
    display: none;
  }
}
</style>
