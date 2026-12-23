import './assets/main.css'
import 'primeicons/primeicons.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import PrimeVue from 'primevue/config'
import ConfirmationService from 'primevue/confirmationservice'
import ToastService from 'primevue/toastservice'
import Aura from '@primeuix/themes/aura'

import App from './App.vue'
import router from './router'
import { primeVueLocaleEs } from './utils/primevue-locale-es'
import { setAuthHandlers } from './api/http'
import { useAuthStore } from './stores/auth'

const app = createApp(App)

app.use(createPinia())

const auth = useAuthStore()
setAuthHandlers({
  getToken: () => auth.token,
  onUnauthorized: () => {
    auth.logout()
    router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
  },
})

app.use(router)
app.use(PrimeVue, { theme: { preset: Aura }, locale: primeVueLocaleEs })
app.use(ToastService)
app.use(ConfirmationService)

app.mount('#app')
