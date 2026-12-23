<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Button from 'primevue/button'
import Card from 'primevue/card'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Password from 'primevue/password'
import { toApiProblem } from '@/api/errors'
import { useAuthStore } from '@/stores/auth'

/** Una sola pantalla para entrar y para crear cuenta: cambia según la ruta. */
const props = defineProps<{ mode: 'login' | 'register' }>()

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const email = ref('')
const password = ref('')
const errors = ref<Record<string, string>>({})
const generalError = ref('')
const submitting = ref(false)

const isLogin = computed(() => props.mode === 'login')

async function submit() {
  submitting.value = true
  errors.value = {}
  generalError.value = ''
  try {
    if (isLogin.value) {
      await auth.login(email.value, password.value)
    } else {
      await auth.register(email.value, password.value)
    }
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/lists'
    await router.push(redirect)
  } catch (error) {
    const problem = toApiProblem(error)
    errors.value = problem.errors ?? {}
    if (!problem.errors) generalError.value = problem.detail
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <Card class="auth-card">
    <template #title>{{ isLogin ? 'Entrar' : 'Crear cuenta' }}</template>
    <template #subtitle>
      {{ isLogin ? 'Accede a tus listas de la compra' : 'Empieza a planificar tu compra mensual' }}
    </template>
    <template #content>
      <form class="form" @submit.prevent="submit">
        <Message v-if="generalError" severity="error" :closable="false" data-test="auth-error">
          {{ generalError }}
        </Message>

        <label for="email">Email</label>
        <InputText
          id="email"
          v-model="email"
          type="email"
          autocomplete="email"
          :invalid="!!errors.email"
        />
        <small v-if="errors.email" class="error">{{ errors.email }}</small>

        <label for="password">Contraseña</label>
        <Password
          v-model="password"
          input-id="password"
          :feedback="!isLogin"
          toggle-mask
          :autocomplete="isLogin ? 'current-password' : 'new-password'"
          :invalid="!!errors.password"
          prompt-label="Mínimo 8 caracteres"
          weak-label="Débil"
          medium-label="Media"
          strong-label="Fuerte"
          fluid
        />
        <small v-if="errors.password" class="error">{{ errors.password }}</small>

        <Button
          type="submit"
          :label="isLogin ? 'Entrar' : 'Crear cuenta'"
          :loading="submitting"
          class="submit"
        />
      </form>

      <p class="switch">
        <template v-if="isLogin">
          ¿No tienes cuenta? <RouterLink to="/register">Crea una</RouterLink>
        </template>
        <template v-else> ¿Ya tienes cuenta? <RouterLink to="/login">Entra</RouterLink> </template>
      </p>
    </template>
  </Card>
</template>

<style scoped>
.auth-card {
  max-width: 24rem;
  margin: 3rem auto;
}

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

.submit {
  margin-top: 1rem;
}

.switch {
  margin-top: 1.5rem;
  text-align: center;
}
</style>
