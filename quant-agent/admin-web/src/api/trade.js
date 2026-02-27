import request from '@/utils/request'

export function getAccountList() {
  return request({
    url: '/trade/account/list',
    method: 'get'
  })
}

export function createAccount(data) {
  return request({
    url: '/trade/account',
    method: 'post',
    params: data
  })
}

export function placeOrder(data) {
  return request({
    url: '/trade/order',
    method: 'post',
    params: data
  })
}

export function getOrderList(accountId) {
  return request({
    url: '/trade/order/list',
    method: 'get',
    params: { accountId }
  })
}

export function getPositionList(accountId) {
  return request({
    url: '/trade/position/list',
    method: 'get',
    params: { accountId }
  })
}

export function cancelOrder(orderId) {
  return request({
    url: `/trade/order/cancel/${orderId}`,
    method: 'post'
  })
}
