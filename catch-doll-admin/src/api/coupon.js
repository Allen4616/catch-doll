import request from '@/utils/request'

export function getCouponList(params) {
  return request({
    url: '/coupon/list',
    method: 'get',
    params
  })
}

export function getCouponDetail(id) {
  return request({
    url: '/coupon/detail',
    method: 'get',
    params: { id }
  })
}

export function addCoupon(data) {
  return request({
    url: '/coupon/add',
    method: 'post',
    data
  })
}

export function updateCoupon(data) {
  return request({
    url: '/coupon/update',
    method: 'put',
    data
  })
}

export function deleteCoupon(id) {
  return request({
    url: '/coupon/delete',
    method: 'delete',
    params: { id }
  })
}

export function updateCouponStatus(data) {
  return request({
    url: '/coupon/status',
    method: 'put',
    data
  })
}
