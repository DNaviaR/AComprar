<script setup lang="ts">
import { RouterView } from 'vue-router'
</script>

<template>
  <header class="app-header">
    <i class="pi pi-shopping-cart" aria-hidden="true"></i>
    <h1>AComprar</h1>
  </header>
  <main class="app-main">
    <RouterView />
  </main>
</template>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid var(--p-content-border-color);
}

.app-header h1 {
  margin: 0;
  font-size: 1.5rem;
}

.app-main {
  max-width: 960px;
  margin: 2rem auto;
  padding: 0 1rem;
}
</style>
