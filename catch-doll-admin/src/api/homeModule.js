import request from '@/utils/request'

export function getActiveHomeModules() {
  return request({
    url: '/home/module/active',
    method: 'get'
  })
}

export function getHomeModuleList(params) {
  return request({
    url: '/home/module/list',
    method: 'get',
    params
  })
}

export function addHomeModule(data) {
  return request({
    url: '/home/module/add',
    method: 'post',
    data
  })
}

export function updateHomeModule(data) {
  return request({
    url: '/home/module/update',
    method: 'put',
    data
  })
}

export function updateHomeModuleStatus(data) {
  return request({
    url: '/home/module/status',
    method: 'put',
    data
  })
}

export function sortHomeModules(items) {
  return request({
    url: '/home/module/sort',
    method: 'put',
    data: { items }
  })
}

export function copyHomeModule(id) {
  return request({
    url: '/home/module/copy',
    method: 'post',
    params: { id }
  })
}

export function deleteHomeModule(id) {
  return request({
    url: '/home/module/delete',
    method: 'delete',
    params: { id }
  })
}
