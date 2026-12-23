import process from 'node:process'
import { defineConfig, devices } from '@playwright/test'

/**
 * Tests de extremo a extremo: abren un navegador real contra la aplicación completa (frontend + API + base de datos).
 *
 * - En local: arranca la base de datos y el backend, y Playwright levanta `npm run dev` (puerto 5173).
 * - En la CI: se arranca todo con Docker Compose y se pasa E2E_BASE_URL=http://localhost:8081.
 */
const externalBaseUrl = process.env.E2E_BASE_URL

export default defineConfig({
  testDir: './e2e',
  timeout: 30_000,
  expect: { timeout: 5_000 },
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  workers: 1,
  reporter: process.env.CI ? [['github'], ['html', { open: 'never' }]] : 'list',
  use: {
    baseURL: externalBaseUrl ?? 'http://localhost:5173',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    locale: 'es-ES',
    // Los componentes marcan los elementos de test con data-test="..."
    testIdAttribute: 'data-test',
  },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
  webServer: externalBaseUrl
    ? undefined
    : { command: 'npm run dev', port: 5173, reuseExistingServer: true },
})
