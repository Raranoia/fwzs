import request from './request'

export function createOrder(houseId, orderType) {
  return request({
    url: '/orders',
    method: 'post',
    params: { houseId, orderType },
  })
}

export function listMyOrders(params) {
  return request({
    url: '/orders/my',
    method: 'get',
    params,
  })
}

export function getOrderDetail(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get',
  })
}

