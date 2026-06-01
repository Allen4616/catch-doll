import request from '@/utils/request'

export function getPublicTransferList(params) {
  return request({
    url: '/order/public-transfer/list',
    method: 'get',
    params
  })
}

export function auditPublicTransfer(recordId, approved, remark) {
  return request({
    url: '/order/public-transfer/audit',
    method: 'put',
    params: { recordId, approved, remark }
  })
}
