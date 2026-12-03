const numbers = new Intl.NumberFormat('zh-CN')
export const integer = value => value == null ? '—' : numbers.format(value)

export function minutes(value) {
  if (value == null) return '—'
  const hours = Math.floor(value / 60)
  const remainder = value % 60
  return hours ? `${integer(hours)} 小时${remainder ? ` ${remainder} 分钟` : ''}` : `${integer(remainder)} 分钟`
}

export const dateTime = value => value ? value.replace('T', ' ').slice(0, 16) : '—'
export const percent = value => new Intl.NumberFormat('zh-CN', { maximumFractionDigits: 2 }).format(value ?? 0)
export const positiveInt = value => Number.isInteger(value) && value > 0 && value <= 2147483647
export const percentBar = value => Math.min(100, Math.max(0, Number(value) || 0))
