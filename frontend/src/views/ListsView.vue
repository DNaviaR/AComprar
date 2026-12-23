<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import Button from 'primevue/button'
import Card from 'primevue/card'
import ProgressBar from 'primevue/progressbar'
import { useToast } from 'primevue/usetoast'
import { copyList, createList, fetchLists } from '@/api/lists'
import { toApiProblem } from '@/api/errors'
import type { ShoppingListSummary } from '@/api/types'
import { formatMoney, formatMonth } from '@/utils/format'
import { budgetUsage, currentMonth, previousMonth } from '@/utils/months'

const router = useRouter()
const toast = useToast()

const today = currentMonth()
const year = ref(today.year)
const lists = ref<ShoppingListSummary[]>([])
const previousDecember = ref<ShoppingListSummary | null>(null)
const loading = ref(false)
const busyMonth = ref<number | null>(null)

const months = computed(() =>
  Array.from({ length: 12 }, (_, i) => {
    const month = i + 1
    return { month, list: lists.value.find((l) => l.month === month) ?? null }
  }),
)

async function load() {
  loading.value = true
  try {
    const [current, previous] = await Promise.all([
      fetchLists(year.value),
      fetchLists(year.value - 1),
    ])
    lists.value = current
    previousDecember.value = previous.find((l) => l.month === 12) ?? null
  } finally {
    loading.value = false
  }
}

/** La lista del mes anterior, si existe, para ofrecer copiarla. */
function sourceFor(month: number): ShoppingListSummary | null {
  const prev = previousMonth({ year: year.value, month })
  if (prev.year !== year.value) return previousDecember.value
  return lists.value.find((l) => l.month === prev.month) ?? null
}

async function create(month: number, copyFrom: ShoppingListSummary | null) {
  busyMonth.value = month
  try {
    const list = copyFrom
      ? await copyList(copyFrom.id, year.value, month)
      : await createList(year.value, month, null)
    await router.push({ name: 'list-detail', params: { id: list.id } })
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: 'No se ha podido crear la lista',
      detail: toApiProblem(error).detail,
      life: 5000,
    })
  } finally {
    busyMonth.value = null
  }
}

function isCurrent(month: number) {
  return year.value === today.year && month === today.month
}

watch(year, load)
onMounted(load)
</script>

<template>
  <section>
    <div class="toolbar">
      <h2>Mis listas</h2>
      <div class="year-picker">
        <Button icon="pi pi-chevron-left" text rounded aria-label="Año anterior" @click="year--" />
        <strong data-test="year">{{ year }}</strong>
        <Button
          icon="pi pi-chevron-right"
          text
          rounded
          aria-label="Año siguiente"
          @click="year++"
        />
      </div>
    </div>

    <div class="grid" :class="{ loading }">
      <Card
        v-for="{ month, list } in months"
        :key="month"
        class="month"
        :class="{ current: isCurrent(month), empty: !list }"
        :data-test="`month-${month}`"
      >
        <template #title>
          <span class="month-name">{{ formatMonth(year, month) }}</span>
        </template>
        <template #content>
          <template v-if="list">
            <p class="stat">{{ list.purchasedCount }} de {{ list.itemCount }} comprados</p>
            <p class="stat">
              Gastado <strong>{{ formatMoney(list.spentTotal) }}</strong>
              <span v-if="list.budget"> de {{ formatMoney(list.budget) }}</span>
            </p>
            <ProgressBar
              v-if="list.budget"
              :value="Math.min(budgetUsage(list.spentTotal, list.budget), 100)"
              :show-value="false"
              :class="{ over: list.spentTotal > list.budget }"
              style="height: 0.5rem"
            />
          </template>
          <p v-else class="stat muted">Sin lista</p>
        </template>
        <template #footer>
          <Button
            v-if="list"
            label="Abrir"
            icon="pi pi-arrow-right"
            icon-pos="right"
            size="small"
            @click="router.push({ name: 'list-detail', params: { id: list.id } })"
          />
          <div v-else class="create-actions">
            <Button
              label="Crear"
              icon="pi pi-plus"
              size="small"
              outlined
              :loading="busyMonth === month"
              @click="create(month, null)"
            />
            <Button
              v-if="sourceFor(month)"
              label="Copiar anterior"
              icon="pi pi-copy"
              size="small"
              text
              :disabled="busyMonth === month"
              @click="create(month, sourceFor(month))"
            />
          </div>
        </template>
      </Card>
    </div>
  </section>
</template>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.year-picker {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  font-size: 1.25rem;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1rem;
}

.grid.loading {
  opacity: 0.6;
}

.month.current {
  outline: 2px solid var(--p-primary-color);
}

.month.empty {
  background: var(--p-content-hover-background);
}

.month-name {
  text-transform: capitalize;
  font-size: 1.1rem;
}

.stat {
  margin: 0.25rem 0;
}

.muted {
  color: var(--p-text-muted-color);
}

.create-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.25rem;
}

:deep(.over .p-progressbar-value) {
  background: var(--p-red-500);
}
</style>
