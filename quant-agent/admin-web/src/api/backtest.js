import request from '@/utils/request'

export function runBacktest(data) {
  return request({
    url: '/backtest/run',
    method: 'post',
    params: data
  })
}

export function getBacktestReportList() {
  return request({
    url: '/backtest/report/list',
    method: 'get'
  })
}

export function getBacktestReport(id) {
  return request({
    url: `/backtest/report/${id}`,
    method: 'get'
  })
}
