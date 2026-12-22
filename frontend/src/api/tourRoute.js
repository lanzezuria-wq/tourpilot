class TourQueryError extends Error {}

export function queryFailureReason(error) {
  if (error?.name === 'TimeoutError') {
    return '请求超时，请稍后重试。'
  }
  if (error instanceof TourQueryError) {
    return error.message
  }
  if (error instanceof SyntaxError) {
    return '接口没有返回有效的 JSON。'
  }
  return '无法连接旅行社服务，请检查本机后端。'
}

async function readList(url, signal, isValid) {
  const timeout = AbortSignal.timeout(10000)
  const response = await fetch(url, {
    signal: signal ? AbortSignal.any([signal, timeout]) : timeout,
  })
  if (!response.ok) {
    if (response.status >= 500) {
      throw new TourQueryError('后端服务暂不可用（HTTP ' + response.status + '）。')
    }
    throw new TourQueryError('请求未成功（HTTP ' + response.status + '）。')
  }

  const items = await response.json()
  if (!Array.isArray(items) || !items.every(isValid)) {
    throw new TourQueryError('返回数据与接口约定不符，请核对字段及线路编号。')
  }
  return items
}

function positiveInteger(value) {
  return Number.isSafeInteger(value) && value > 0
}

function isDate(value) {
  if (typeof value !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(value)) {
    return false
  }
  const timestamp = Date.parse(value)
  return Number.isFinite(timestamp) && new Date(timestamp).toISOString().startsWith(value)
}

export async function getTourRoutes(signal) {
  return readList('/api/tour-routes', signal, (route) => {
    return positiveInteger(route?.id)
      && typeof route.name === 'string' && route.name.trim().length > 0
      && typeof route.destination === 'string' && route.destination.trim().length > 0
      && positiveInteger(route.days)
  })
}

export async function getBookableDepartures(routeId, signal) {
  if (!positiveInteger(routeId)) {
    throw new TourQueryError('线路编号无效。')
  }
  const url = `/api/tour-routes/${routeId}/departures/bookable`
  return readList(url, signal, (item) => {
    return positiveInteger(item?.id)
      && item.routeId === routeId
      && isDate(item.startDate)
      && isDate(item.endDate)
      && item.startDate <= item.endDate
      && Number.isFinite(item.price) && item.price >= 0
      && positiveInteger(item.capacity)
      && item.status === 'published'
  })
}
