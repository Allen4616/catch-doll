import request from '@/utils/request'

export function getCategoryList() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

export function getGoodsList(params) {
  return request({
    url: '/goods/list',
    method: 'get',
    params
  })
}

export function getGoodsDetail(id) {
  return request({
    url: '/goods/detail',
    method: 'get',
    params: { id }
  })
}

export function addGoods(data) {
  return request({
    url: '/goods/add',
    method: 'post',
    data
  })
}

export function updateGoods(data) {
  return request({
    url: '/goods/update',
    method: 'put',
    data
  })
}

export function deleteGoods(id) {
  return request({
    url: '/goods/delete',
    method: 'delete',
    params: { id }
  })
}

export function updateGoodsStatus(data) {
  return request({
    url: '/goods/status',
    method: 'put',
    data
  })
}

export function getRecommendGoods(limit) {
  return request({
    url: '/goods/recommend',
    method: 'get',
    params: { limit }
  })
}
