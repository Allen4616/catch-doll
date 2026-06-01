import request from '@/utils/request'

// 商家列表
export function getShopList(params) {
  return request({
    url: '/shop/list',
    method: 'get',
    params
  })
}

// 商家详情
export function getShopDetail(id) {
  return request({
    url: '/shop/detail',
    method: 'get',
    params: { id }
  })
}

// 商家申请
export function applyShop(data) {
  return request({
    url: '/shop/apply',
    method: 'post',
    data
  })
}

// 商家审核
export function auditShop(data) {
  return request({
    url: '/shop/audit',
    method: 'put',
    data
  })
}

// 我的店铺
export function getMyShop(userId) {
  return request({
    url: '/shop/my',
    method: 'get',
    params: { userId }
  })
}