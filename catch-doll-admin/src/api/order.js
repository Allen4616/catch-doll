import request from '@/utils/request'

export function getOrderList(params) {
  return request({
    url: '/order/list',
    method: 'get',
    params
  })
}

export function getOrderDetail(id) {
  return request({
    url: '/order/detail',
    method: 'get',
    params: { id }
  })
}

export function shipOrder(id, data) {
  return request({
    url: `/order/merchant/${id}/ship`,
    method: 'put',
    data
  })
}

export function confirmFreight(orderId, data) {
  return request({
    url: '/order/freight/confirm',
    method: 'put',
    params: { orderId },
    data
  })
}
