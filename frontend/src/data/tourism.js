const decimals = new Intl.NumberFormat('zh-CN', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
})

export function formatNumber(value) {
  return decimals.format(value)
}

export function formatMonth(month) {
  const [year, number] = month.split('-')
  return year + ' 年 ' + Number(number) + ' 月'
}

// 北海附件用百分之一万人天做整数运算，缺失客源地不按 0 补齐。
export function beihaiSeries(source, fixedOnly) {
  const groups = Object.entries(source).sort(([a], [b]) => a.localeCompare(b))
  return groups.map(([month, group]) => {
    const origins = Object.entries(group)
      .filter(([name]) => !fixedOnly || groups.every(([, row]) => Object.hasOwn(row, name)))
      .sort((a, b) => b[1] - a[1])
    const total = origins.reduce((sum, [, amount]) => sum + amount, 0)
    return {
      month,
      visits: total / 100,
      origins: origins.map(([name, amount]) => ({
        name,
        visits: amount / 100,
        share: total > 0 ? amount / total * 100 : 0,
      })),
    }
  })
}

export function sumVisits(rows) {
  const total = rows.reduce((sum, row) => sum + Math.round(row.visits * 100), 0)
  return total / 100
}

export function rankCities(records, year, metric) {
  return records
    .filter((record) => record.year === year)
    .sort((a, b) => b[metric] - a[metric])
}
