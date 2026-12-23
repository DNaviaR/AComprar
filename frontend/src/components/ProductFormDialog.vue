<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import InputNumber from 'primevue/inputnumber'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Select from 'primevue/select'
import type { Category, Product, ProductRequest } from '@/api/types'
import { toApiProblem } from '@/api/errors'
import { UNIT_OPTIONS } from '@/utils/format'

const props = defineProps<{
  product: Product | null
  categories: Category[]
  save: (request: ProductRequest) => Promise<void>
}>()

const visible = defineModel<boolean>('visible', { required: true })

const form = reactive<ProductRequest>({
  name: '',
  categoryId: null,
  unit: 'UNIT',
  defaultPrice: null,
})
const errors = ref<Record<string, string>>({})
const generalError = ref('')
const saving = ref(false)

watch(visible, (open) => {
  if (!open) return
  errors.value = {}
  generalError.value = ''
  Object.assign(form, {
    name: props.product?.name ?? '',
    categoryId: props.product?.category.id ?? null,
    unit: props.product?.unit ?? 'UNIT',
    defaultPrice: props.product?.defaultPrice ?? null,
  })
})

async function submit() {
  saving.value = true
  errors.value = {}
  generalError.value = ''
  try {
    await props.save({ ...form })
    visible.value = false
  } catch (error) {
    const problem = toApiProblem(error)
    errors.value = problem.errors ?? {}
    if (!problem.errors) generalError.value = problem.detail
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Dialog
    v-model:visible="visible"
    :header="product ? 'Editar producto' : 'Nuevo producto'"
    modal
    :style="{ width: '28rem' }"
  >
    <form class="form" @submit.prevent="submit">
      <Message v-if="generalError" severity="error" :closable="false">{{ generalError }}</Message>

      <label for="product-name">Nombre</label>
      <InputText id="product-name" v-model="form.name" :invalid="!!errors.name" autofocus />
      <small v-if="errors.name" class="error">{{ errors.name }}</small>

      <label for="product-category">Categoría</label>
      <Select
        input-id="product-category"
        v-model="form.categoryId"
        :options="categories"
        option-label="name"
        option-value="id"
        placeholder="Elige una categoría"
        :invalid="!!errors.categoryId"
      />
      <small v-if="errors.categoryId" class="error">{{ errors.categoryId }}</small>

      <label for="product-unit">Unidad</label>
      <Select
        input-id="product-unit"
        v-model="form.unit"
        :options="UNIT_OPTIONS"
        option-label="label"
        option-value="value"
      />

      <label for="product-price">Precio habitual (opcional)</label>
      <InputNumber
        input-id="product-price"
        v-model="form.defaultPrice"
        mode="currency"
        currency="EUR"
        locale="es-ES"
        :min="0"
        :invalid="!!errors.defaultPrice"
      />
      <small v-if="errors.defaultPrice" class="error">{{ errors.defaultPrice }}</small>

      <div class="actions">
        <Button type="button" label="Cancelar" severity="secondary" text @click="visible = false" />
        <Button type="submit" label="Guardar" :loading="saving" />
      </div>
    </form>
  </Dialog>
</template>

<style scoped>
.form {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form label {
  margin-top: 0.5rem;
  font-weight: 600;
}

.error {
  color: var(--p-red-500);
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  margin-top: 1rem;
}
</style>
