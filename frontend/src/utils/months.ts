export interface YearMonth {
  year: number
  month: number
}

export function previousMonth({ year, month }: YearMonth): YearMonth {
  return month === 1 ? { year: year - 1, month: 12 } : { year, month: month - 1 }
}

export function nextMonth({ year, month }: YearMonth): YearMonth {
  return month === 12 ? { year: year + 1, month: 1 } : { year, month: month + 1 }
}

export function currentMonth(today = new Date()): YearMonth {
  return { year: today.getFullYear(), month: today.getMonth() + 1 }
}

/** Porcentaje del presupuesto gastado (0 si no hay presupuesto). */
export function budgetUsage(spent: number, budget: number | null): number {
  if (!budget) return 0
  return Math.round((spent / budget) * 100)
}
