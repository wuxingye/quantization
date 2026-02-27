import request from '@/utils/request'

export function getStrategyList() {
  return request({
    url: '/strategy/list',
    method: 'get'
  })
}

export function getStrategyPage(params) {
  return request({
    url: '/strategy/page',
    method: 'get',
    params
  })
}

export function getStrategyById(id) {
  return request({
    url: `/strategy/${id}`,
    method: 'get'
  })
}

export function createStrategy(data) {
  return request({
    url: '/strategy',
    method: 'post',
    data
  })
}

export function updateStrategy(data) {
  return request({
    url: '/strategy',
    method: 'put',
    data
  })
}

export function deleteStrategy(id) {
  return request({
    url: `/strategy/${id}`,
    method: 'delete'
  })
}
