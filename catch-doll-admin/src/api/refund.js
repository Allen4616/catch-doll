import request from '@/utils/request'

export function handleMerchantRefund(data) {
  return request({
    url: '/refund/merchant/handle',
    method: 'post',
    data
  })
}

export function getAdminRefundList(params) {
  return request({
    url: '/refund/admin/list',
    method: 'get',
    params
  })
}

export function arbitrateRefund(data) {
  return request({
    url: '/refund/admin/arbitrate',
    method: 'post',
    data
  })
}
