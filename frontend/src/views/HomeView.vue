<script setup lang="ts">
import { computed, onMounted } from 'vue'
import Card from 'primevue/card'
import Tag from 'primevue/tag'
import { useSystemStore } from '@/stores/system'

const system = useSystemStore()

const statusLabel = computed(() => {
  switch (system.apiStatus) {
    case 'UP':
      return { text: 'API conectada', severity: 'success' }
    case 'DOWN':
      return { text: 'API no disponible', severity: 'danger' }
    default:
      return { text: 'Comprobando API…', severity: 'secondary' }
  }
})

onMounted(() => system.checkApi())
</script>

<template>
  <Card>
    <template #title>Tu lista de la compra mensual</template>
    <template #content>
      <p>Aquí podrás planificar la compra de cada mes y controlar lo que gastas.</p>
      <Tag :value="statusLabel.text" :severity="statusLabel.severity" data-test="api-status" />
    </template>
  </Card>
</template>
