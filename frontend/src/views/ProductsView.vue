<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import Button from 'primevue/button'
import Column from 'primevue/column'
import DataTable, { type DataTablePageEvent } from 'primevue/datatable'
import IconField from 'primevue/iconfield'
import InputIcon from 'primevue/inputicon'
import InputText from 'primevue/inputtext'
import Select from 'primevue/select'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import ProductFormDialog from '@/components/ProductFormDialog.vue'
import { createProduct, deleteProduct, fetchProducts, updateProduct } from '@/api/products'
import { toApiProblem } from '@/api/errors'
import type { Product, ProductRequest } from '@/api/types'
import { useCategoriesStore } from '@/stores/categories'
import { formatMoney, UNIT_LABELS } from '@/utils/format'

const PAGE_SIZE = 10

const categoriesStore = useCategoriesStore()
const toast = useToast()
const confirm = useConfirm()

const products = ref<Product[]>([])
const total = ref(0)
const page = ref(0)
const loading = ref(false)
const search = ref('')
const categoryId = ref<number | null>(null)

const dialogVisible = ref(false)
const editing = ref<Product | null>(null)

async function load() {
  loading.value = true
  try {
    const result = await fetchProducts({
      search: search.value,
      categoryId: categoryId.value,
      page: page.value,
      size: PAGE_SIZE,
    })
    products.value = result.content
    total.value = result.totalElements
  } finally {
    loading.value = false
  }
}

let searchTimer: ReturnType<typeof setTimeout> | undefined
watch(search, () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    page.value = 0
    load()
  }, 300)
})

watch(categoryId, () => {
  page.value = 0
  load()
})

function onPage(event: DataTablePageEvent) {
  page.value = event.page
  load()
}

function openNew() {
  editing.value = null
  dialogVisible.value = true
}

function openEdit(product: Product) {
  editing.value = product
  dialogVisible.value = true
}

async function save(request: ProductRequest) {
  if (editing.value) {
    await updateProduct(editing.value.id, request)
    toast.add({ severity: 'success', summary: 'Producto actualizado', life: 3000 })
  } else {
    await createProduct(request)
    toast.add({ severity: 'success', summary: 'Producto creado', life: 3000 })
  }
  await load()
}

function confirmDelete(product: Product) {
  confirm.require({
    header: 'Borrar producto',
    message: `¿Seguro que quieres borrar "${product.name}"?`,
    icon: 'pi pi-exclamation-triangle',
    rejectProps: { label: 'Cancelar', severity: 'secondary', text: true },
    acceptProps: { label: 'Borrar', severity: 'danger' },
    accept: async () => {
      try {
        await deleteProduct(product.id)
        toast.add({ severity: 'success', summary: 'Producto borrado', life: 3000 })
        await load()
      } catch (error) {
        toast.add({
          severity: 'error',
          summary: 'No se ha podido borrar',
          detail: toApiProblem(error).detail,
          life: 5000,
        })
      }
    },
  })
}

onMounted(async () => {
  await Promise.all([categoriesStore.load(), load()])
})
</script>

<template>
  <section>
    <div class="toolbar">
      <h2>Productos</h2>
      <Button label="Nuevo producto" icon="pi pi-plus" @click="openNew" />
    </div>

    <div class="filters">
      <IconField>
        <InputIcon class="pi pi-search" />
        <InputText
          v-model="search"
          placeholder="Buscar por nombre"
          aria-label="Buscar por nombre"
        />
      </IconField>
      <Select
        v-model="categoryId"
        :options="categoriesStore.categories"
        option-label="name"
        option-value="id"
        placeholder="Todas las categorías"
        show-clear
        aria-label="Filtrar por categoría"
      />
    </div>

    <DataTable
      :value="products"
      :loading="loading"
      lazy
      paginator
      :rows="PAGE_SIZE"
      :total-records="total"
      :first="page * PAGE_SIZE"
      data-key="id"
      @page="onPage"
    >
      <template #empty>Todavía no hay productos. Crea el primero con "Nuevo producto".</template>
      <Column field="name" header="Nombre" />
      <Column header="Categoría">
        <template #body="{ data }">{{ data.category.name }}</template>
      </Column>
      <Column header="Unidad">
        <template #body="{ data }">{{ UNIT_LABELS[data.unit as Product['unit']] }}</template>
      </Column>
      <Column header="Precio habitual">
        <template #body="{ data }">{{ formatMoney(data.defaultPrice) }}</template>
      </Column>
      <Column header="" class="row-actions">
        <template #body="{ data }">
          <Button icon="pi pi-pencil" text rounded aria-label="Editar" @click="openEdit(data)" />
          <Button
            icon="pi pi-trash"
            text
            rounded
            severity="danger"
            aria-label="Borrar"
            @click="confirmDelete(data)"
          />
        </template>
      </Column>
    </DataTable>

    <ProductFormDialog
      v-model:visible="dialogVisible"
      :product="editing"
      :categories="categoriesStore.categories"
      :save="save"
    />
  </section>
</template>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
  margin-bottom: 1rem;
}

:deep(.row-actions) {
  text-align: right;
  white-space: nowrap;
}
</style>
