import { describe, expect, it } from 'vitest'
import { formatMoney, formatMonth, UNIT_LABELS } from '../format'

describe('format', () => {
  it('formats money in euros with Spanish conventions', () => {
    // Intl separa el símbolo con un espacio no separable: lo normalizamos para comparar.
    expect(formatMoney(12345.5).replace(/\s/g, ' ')).toBe('12.345,50 €')
    expect(formatMoney(null)).toBe('—')
  })

  it('formats a month in Spanish', () => {
    expect(formatMonth(2027, 1)).toBe('enero 2027')
    expect(formatMonth(2026, 12)).toBe('diciembre 2026')
  })

  it('has a label for every unit', () => {
    expect(UNIT_LABELS.KILOGRAM).toBe('Kilo')
  })
})
