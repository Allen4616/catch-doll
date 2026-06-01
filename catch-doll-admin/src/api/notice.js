import request from '@/utils/request'

// 公告列表
export function getNoticeList() {
  return request({
    url: '/notice/list',
    method: 'get'
  })
}

// 公告详情
export function getNoticeDetail(id) {
  return request({
    url: '/notice/detail',
    method: 'get',
    params: { id }
  })
}

// 添加公告
export function addNotice(data) {
  return request({
    url: '/notice/add',
    method: 'post',
    data
  })
}

// 更新公告
export function updateNotice(data) {
  return request({
    url: '/notice/update',
    method: 'put',
    data
  })
}

// 删除公告
export function deleteNotice(id) {
  return request({
    url: '/notice/delete',
    method: 'delete',
    params: { id }
  })
}