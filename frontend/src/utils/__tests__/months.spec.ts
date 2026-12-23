import { describe, expect, it } from 'vitest'
import { budgetUsage, currentMonth, nextMonth, previousMonth } from '../months'

describe('months', () => {
  it('goes back to December of the previous year from January', () => {
    expect(previousMonth({ year: 2027, month: 1 })).toEqual({ year: 2026, month: 12 })
    expect(previousMonth({ year: 2027, month: 5 })).toEqual({ year: 2027, month: 4 })
  })

  it('goes forward to January of the next year from December', () => {
    expect(nextMonth({ year: 2026, month: 12 })).toEqual({ year: 2027, month: 1 })
  })

  it('reads the current month from a date', () => {
    expect(currentMonth(new Date(2026, 11, 23))).toEqual({ year: 2026, month: 12 })
  })

  it('calculates how much of the budget has been spent', () => {
    expect(budgetUsage(75, 300)).toBe(25)
    expect(budgetUsage(330, 300)).toBe(110)
    expect(budgetUsage(50, null)).toBe(0)
  })
})
