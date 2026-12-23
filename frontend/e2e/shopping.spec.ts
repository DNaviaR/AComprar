import { expect, test, type Page } from '@playwright/test'

const PASSWORD = 'contraseña-e2e'

/** Cada test usa un usuario nuevo para no depender de datos previos. */
function uniqueEmail() {
  return `e2e-${Date.now()}-${Math.floor(Math.random() * 1000)}@example.com`
}

async function registerUser(page: Page, email: string) {
  await page.goto('/register')
  await page.getByLabel('Email').fill(email)
  await page.getByLabel('Contraseña', { exact: true }).fill(PASSWORD)
  await page.getByRole('button', { name: 'Crear cuenta' }).click()
  await expect(page).toHaveURL(/\/lists$/)
}

async function createProduct(page: Page, name: string, category: string, price: string) {
  await page.getByRole('button', { name: 'Nuevo producto' }).click()
  const dialog = page.getByRole('dialog', { name: 'Nuevo producto' })
  await dialog.getByLabel('Nombre').fill(name)
  await dialog.getByRole('combobox', { name: 'Categoría' }).click()
  await page.getByRole('option', { name: category }).click()
  await dialog.getByLabel('Precio habitual (opcional)').fill(price)
  await dialog.getByRole('button', { name: 'Guardar' }).click()
  await expect(dialog).toBeHidden()
  await expect(page.getByRole('cell', { name, exact: true })).toBeVisible()
}

test('redirects to the login page without a session', async ({ page }) => {
  await page.goto('/lists')
  await expect(page).toHaveURL(/\/login\?redirect=/)
  await expect(page.getByText('Accede a tus listas de la compra')).toBeVisible()
})

test('plans and does the monthly shopping', async ({ page }) => {
  const email = uniqueEmail()

  // 1. Crear cuenta
  await registerUser(page, email)
  await expect(page.getByTestId('user-email')).toHaveText(email)

  // 2. Crear productos en el catálogo
  await page.getByRole('link', { name: 'Productos' }).click()
  await createProduct(page, 'Leche', 'Lácteos y huevos', '0,95')
  await createProduct(page, 'Pan', 'Despensa', '1,20')

  // 3. Crear la lista del mes actual
  await page.getByRole('link', { name: 'Mis listas' }).click()
  const month = new Date().getMonth() + 1
  await page.getByTestId(`month-${month}`).getByRole('button', { name: 'Crear' }).click()
  await expect(page).toHaveURL(/\/lists\/\d+$/)

  // 4. Añadir productos
  for (const [name, quantity] of [
    ['Leche', '6'],
    ['Pan', '2'],
  ] as const) {
    await page.getByLabel('Producto').fill(name.slice(0, 3))
    await page.getByRole('option', { name: new RegExp(name) }).click()
    await page.getByLabel('Cantidad', { exact: true }).fill(quantity)
    await page.getByRole('button', { name: 'Añadir' }).click()
    await expect(page.getByRole('cell', { name: new RegExp(`^${name}`) })).toBeVisible()
  }
  // 6 x 0,95 + 2 x 1,20 = 8,10
  await expect(page.getByTestId('estimated-total')).toHaveText(/8,10/)

  // Cambiar una cantidad recalcula el total: 6 x 0,95 + 3 x 1,20 = 9,30
  const breadQuantity = page.getByLabel('Cantidad de Pan')
  await breadQuantity.fill('3')
  await breadQuantity.blur()
  await expect(page.getByTestId('estimated-total')).toHaveText(/9,30/)
  await expect(page.getByTestId('spent-total')).toHaveText(/0,00/)

  // 5. Marcar como comprado: se suma lo previsto como gastado
  await page.getByRole('checkbox', { name: 'Comprado: Leche' }).check()
  await expect(page.getByTestId('spent-total')).toHaveText(/5,70/)
  await expect(page.getByText('1 de 2 comprados')).toBeVisible()

  // 6. Volver a Mis listas: la tarjeta del mes muestra el progreso
  await page.getByRole('button', { name: 'Mis listas' }).click()
  await expect(page.getByTestId(`month-${month}`)).toContainText('1 de 2 comprados')
})

test('logs out and logs back in', async ({ page }) => {
  const email = uniqueEmail()
  await registerUser(page, email)

  await page.getByRole('button', { name: 'Salir' }).click()
  await expect(page).toHaveURL(/\/login$/)

  await page.getByLabel('Email').fill(email)
  await page.getByLabel('Contraseña', { exact: true }).fill('incorrecta')
  await page.getByRole('button', { name: 'Entrar' }).click()
  await expect(page.getByTestId('auth-error')).toHaveText('Email o contraseña incorrectos')

  await page.getByLabel('Contraseña', { exact: true }).fill(PASSWORD)
  await page.getByRole('button', { name: 'Entrar' }).click()
  await expect(page).toHaveURL(/\/lists$/)
})
