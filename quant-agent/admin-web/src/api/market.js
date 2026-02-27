import request from '@/utils/request'

export function getStockList(params) {
  return request({
    url: '/market/stock/list',
    method: 'get',
    params
  })
}

export function getDailyKline(params) {
  return request({
    url: '/market/daily',
    method: 'get',
    params
  })
}

export function syncStockList(market) {
  return request({
    url: '/market/sync/stock',
    method: 'post',
    params: { market }
  })
}

export function syncDailyKline(stockCode, startDate, endDate) {
  return request({
    url: '/market/sync/daily',
    method: 'post',
    params: { stockCode, startDate, endDate }
  })
}
