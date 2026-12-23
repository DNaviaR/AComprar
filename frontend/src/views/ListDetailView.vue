<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import AutoComplete, { type AutoCompleteCompleteEvent } from 'primevue/autocomplete'
import Button from 'primevue/button'
import Checkbox from 'primevue/checkbox'
import Column from 'primevue/column'
import DataTable from 'primevue/datatable'
import InputNumber from 'primevue/inputnumber'
import ProgressBar from 'primevue/progressbar'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import { deleteList } from '@/api/lists'
import { fetchProducts } from '@/api/products'
import { toApiProblem } from '@/api/errors'
import type { ListItem, Product, UpdateItemRequest } from '@/api/types'
import { useShoppingListStore } from '@/stores/shoppingList'
import { formatMoney, formatMonth, UNIT_LABELS } from '@/utils/format'

const props = defineProps<{ id: string }>()

const store = useShoppingListStore()
const router = useRouter()
const toast = useToast()
const confirm = useConfirm()

const selectedProduct = ref<Product | null>(null)
const suggestions = ref<Product[]>([])
const quantity = ref(1)
const adding = ref(false)

const list = computed(() => store.list)
const title = computed(() => (list.value ? formatMonth(list.value.year, list.value.month) : ''))
const items = computed(() => [...store.pending, ...store.done])

function showError(summary: string, error: unknown) {
  toast.add({ severity: 'error', summary, detail: toApiProblem(error).detail, life: 5000 })
}

async function searchProducts(event: AutoCompleteCompleteEvent) {
  const page = await fetchProducts({ search: event.query, size: 10 })
  const inList = new Set(list.value?.items.map((i) => i.productId))
  suggestions.value = page.content.filter((p) => !inList.has(p.id))
}

async function add() {
  if (!selectedProduct.value || typeof selectedProduct.value === 'string') return
  adding.value = true
  try {
    await store.addItem(selectedProduct.value.id, quantity.value)
    selectedProduct.value = null
    quantity.value = 1
  } catch (error) {
    showError('No se ha podido añadir', error)
  } finally {
    adding.value = false
  }
}

async function change(item: ListItem, changes: Partial<UpdateItemRequest>) {
  // InputNumber emite el valor al perder el foco aunque no haya cambiado: evitamos llamadas inútiles.
  const changed = (Object.keys(changes) as (keyof UpdateItemRequest)[]).some(
    (k) => changes[k] !== item[k],
  )
  if (!changed) return
  try {
    await store.updateItem(item, changes)
  } catch (error) {
    showError('No se ha podido guardar', error)
  }
}

async function toggle(item: ListItem) {
  try {
    await store.togglePurchased(item)
  } catch (error) {
    showError('No se ha podido guardar', error)
  }
}

async function remove(item: ListItem) {
  try {
    await store.removeItem(item)
  } catch (error) {
    showError('No se ha podido quitar', error)
  }
}

async function changeBudget(value: number | null) {
  if (value === list.value?.budget) return
  try {
    await store.setBudget(value)
  } catch (error) {
    showError('No se ha podido guardar el presupuesto', error)
  }
}

function confirmDelete() {
  if (!list.value) return
  const id = list.value.id
  confirm.require({
    header: 'Borrar lista',
    message: `¿Seguro que quieres borrar la lista de ${title.value}?`,
    icon: 'pi pi-exclamation-triangle',
    rejectProps: { label: 'Cancelar', severity: 'secondary', text: true },
    acceptProps: { label: 'Borrar', severity: 'danger' },
    accept: async () => {
      try {
        await deleteList(id)
        toast.add({ severity: 'success', summary: 'Lista borrada', life: 3000 })
        await router.push({ name: 'lists' })
      } catch (error) {
        showError('No se ha podido borrar', error)
      }
    },
  })
}

onMounted(async () => {
  try {
    await store.load(Number(props.id))
  } catch (error) {
    showError('No se ha podido cargar la lista', error)
    await router.push({ name: 'lists' })
  }
})
</script>

<template>
  <section v-if="list">
    <div class="toolbar">
      <div>
        <Button
          icon="pi pi-arrow-left"
          label="Mis listas"
          text
          size="small"
          @click="router.push({ name: 'lists' })"
        />
        <h2 class="title">Lista de {{ title }}</h2>
      </div>
      <Button
        icon="pi pi-trash"
        label="Borrar lista"
        severity="danger"
        text
        size="small"
        @click="confirmDelete"
      />
    </div>

    <div class="summary">
      <div>
        <span class="label">Previsto</span>
        <strong data-test="estimated-total">{{ formatMoney(list.estimatedTotal) }}</strong>
      </div>
      <div>
        <span class="label">Gastado</span>
        <strong data-test="spent-total">{{ formatMoney(list.spentTotal) }}</strong>
      </div>
      <div>
        <label class="label" for="budget">Presupuesto</label>
        <InputNumber
          input-id="budget"
          :model-value="list.budget"
          mode="currency"
          currency="EUR"
          locale="es-ES"
          :min="0"
          placeholder="Sin presupuesto"
          fluid
          @update:model-value="changeBudget"
        />
      </div>
      <div class="usage">
        <span class="label">
          {{ list.purchasedCount }} de {{ list.itemCount }} comprados
          <template v-if="list.budget"> · {{ store.usage }} % del presupuesto</template>
        </span>
        <ProgressBar
          v-if="list.budget"
          :value="Math.min(store.usage, 100)"
          :show-value="false"
          :class="{ over: store.usage > 100 }"
          style="height: 0.6rem"
        />
      </div>
    </div>

    <form class="add" @submit.prevent="add">
      <AutoComplete
        v-model="selectedProduct"
        :suggestions="suggestions"
        option-label="name"
        placeholder="Añadir producto…"
        input-id="add-product"
        aria-label="Producto"
        force-selection
        dropdown
        @complete="searchProducts"
      >
        <template #option="{ option }">
          {{ option.name }} <small class="muted">· {{ option.category.name }}</small>
        </template>
        <template #empty>
          No hay productos. <RouterLink to="/products">Créalos en Productos</RouterLink>.
        </template>
      </AutoComplete>
      <InputNumber
        v-model="quantity"
        :min="0.001"
        :max-fraction-digits="3"
        show-buttons
        input-class="qty"
        aria-label="Cantidad"
      />
      <Button
        type="submit"
        label="Añadir"
        icon="pi pi-plus"
        :loading="adding"
        :disabled="!selectedProduct"
      />
    </form>

    <DataTable
      :value="items"
      data-key="id"
      scrollable
      :row-class="(i: ListItem) => (i.purchased ? 'purchased' : '')"
    >
      <template #empty>La lista está vacía. Añade productos arriba.</template>
      <Column header="" style="width: 3rem">
        <template #body="{ data }">
          <Checkbox
            :model-value="data.purchased"
            binary
            :aria-label="`Comprado: ${data.productName}`"
            @update:model-value="toggle(data)"
          />
        </template>
      </Column>
      <Column header="Producto">
        <template #body="{ data }">
          <div class="product">{{ data.productName }}</div>
          <small class="muted">{{ data.categoryName }}</small>
        </template>
      </Column>
      <Column header="Cantidad">
        <template #body="{ data }">
          <InputNumber
            :model-value="data.quantity"
            :min="0.001"
            :max-fraction-digits="3"
            input-class="qty"
            :aria-label="`Cantidad de ${data.productName}`"
            @update:model-value="(v: number | null) => v && change(data, { quantity: v })"
          />
          <small class="muted"> {{ UNIT_LABELS[data.unit as ListItem['unit']] }}</small>
        </template>
      </Column>
      <Column header="Precio previsto">
        <template #body="{ data }">
          <InputNumber
            :model-value="data.estimatedUnitPrice"
            mode="currency"
            currency="EUR"
            locale="es-ES"
            :min="0"
            input-class="money"
            :aria-label="`Precio previsto de ${data.productName}`"
            @update:model-value="(v: number | null) => change(data, { estimatedUnitPrice: v })"
          />
        </template>
      </Column>
      <Column header="Total previsto">
        <template #body="{ data }">{{ formatMoney(data.estimatedTotal) }}</template>
      </Column>
      <Column header="Pagado">
        <template #body="{ data }">
          <InputNumber
            :model-value="data.paidAmount"
            mode="currency"
            currency="EUR"
            locale="es-ES"
            :min="0"
            input-class="money"
            :aria-label="`Pagado por ${data.productName}`"
            @update:model-value="(v: number | null) => change(data, { paidAmount: v })"
          />
        </template>
      </Column>
      <Column header="" style="width: 3rem">
        <template #body="{ data }">
          <Button
            icon="pi pi-times"
            text
            rounded
            severity="secondary"
            :aria-label="`Quitar ${data.productName}`"
            @click="remove(data)"
          />
        </template>
      </Column>
    </DataTable>
  </section>
</template>

<style scoped>
.toolbar {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.title {
  margin: 0.25rem 0 1rem;
}

.summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 1rem;
  align-items: end;
  padding: 1rem;
  margin-bottom: 1.5rem;
  border: 1px solid var(--p-content-border-color);
  border-radius: 0.75rem;
}

.summary strong {
  display: block;
  font-size: 1.5rem;
}

.label {
  display: block;
  color: var(--p-text-muted-color);
  font-size: 0.875rem;
  margin-bottom: 0.25rem;
}

.add {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.add :deep(.p-autocomplete) {
  flex: 1;
  min-width: 220px;
}

.muted {
  color: var(--p-text-muted-color);
}

.product {
  font-weight: 500;
}

:deep(.qty) {
  width: 5rem;
}

:deep(.money) {
  width: 7rem;
}

:deep(tr.purchased .product) {
  text-decoration: line-through;
  color: var(--p-text-muted-color);
}

:deep(.over .p-progressbar-value) {
  background: var(--p-red-500);
}
</style>
