import request from '@/utils/request'

export function getMerchantProfile() {
  return request({
    url: '/merchant/profile',
    method: 'get'
  })
}

export function getMerchantDashboard(shopId) {
  return request({
    url: '/merchant/dashboard',
    method: 'get',
    params: { shopId }
  })
}

export function getMerchantGoodsList(params) {
  return request({
    url: '/merchant/goods/list',
    method: 'get',
    params
  })
}

export function getMerchantOrderList(params) {
  return request({
    url: '/merchant/order/list',
    method: 'get',
    params
  })
}

export function getMerchantRefundList(params) {
  return request({
    url: '/merchant/refund/list',
    method: 'get',
    params
  })
}

export function getMerchantAccount(shopId) {
  return request({
    url: '/merchant/account',
    method: 'get',
    params: { shopId }
  })
}

export function getMerchantAccountFlow(params) {
  return request({
    url: '/merchant/account/flow',
    method: 'get',
    params
  })
}

export function applyMerchantWithdraw(data) {
  return request({
    url: '/merchant/withdraw/apply',
    method: 'post',
    data
  })
}

export function getAdminWithdrawList(params) {
  return request({
    url: '/merchant/admin/withdraw/list',
    method: 'get',
    params
  })
}

export function auditMerchantWithdraw(data) {
  return request({
    url: '/merchant/admin/withdraw/audit',
    method: 'post',
    data
  })
}

export function confirmMerchantWithdrawPaid(data) {
  return request({
    url: '/merchant/admin/withdraw/paid',
    method: 'post',
    data
  })
}

export function markMerchantWithdrawFailed(data) {
  return request({
    url: '/merchant/admin/withdraw/failed',
    method: 'post',
    data
  })
}
