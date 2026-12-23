import type { Unit } from '@/api/types'

const currency = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' })

export function formatMoney(value: number | null | undefined): string {
  return value == null ? '—' : currency.format(value)
}

export const UNIT_LABELS: Record<Unit, string> = {
  UNIT: 'Unidad',
  KILOGRAM: 'Kilo',
  GRAM: 'Gramo',
  LITER: 'Litro',
  MILLILITER: 'Mililitro',
  PACK: 'Paquete',
}

export const UNIT_OPTIONS = (Object.keys(UNIT_LABELS) as Unit[]).map((value) => ({
  value,
  label: UNIT_LABELS[value],
}))

const MONTHS = [
  'enero',
  'febrero',
  'marzo',
  'abril',
  'mayo',
  'junio',
  'julio',
  'agosto',
  'septiembre',
  'octubre',
  'noviembre',
  'diciembre',
]

/** "enero 2027" */
export function formatMonth(year: number, month: number): string {
  return `${MONTHS[month - 1]} ${year}`
}
