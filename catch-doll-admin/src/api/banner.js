import request from '@/utils/request'

// 轮播列表
export function getBannerList() {
  return request({
    url: '/banner/list',
    method: 'get'
  })
}

// 添加轮播
export function addBanner(data) {
  return request({
    url: '/banner/add',
    method: 'post',
    data
  })
}

// 更新轮播
export function updateBanner(data) {
  return request({
    url: '/banner/update',
    method: 'put',
    data
  })
}

// 删除轮播
export function deleteBanner(id) {
  return request({
    url: '/banner/delete',
    method: 'delete',
    params: { id }
  })
}