import request from '@/utils/request'

export function getFreightTemplateList(params) {
  return request({
    url: '/freight/template/list',
    method: 'get',
    params
  })
}

export function getFreightTemplateDetail(id) {
  return request({
    url: '/freight/template/detail',
    method: 'get',
    params: { id }
  })
}

export function getFreightTemplateRules(templateId) {
  return request({
    url: '/freight/template/rules',
    method: 'get',
    params: { templateId }
  })
}

export function createFreightTemplate(data) {
  return request({
    url: '/freight/template/create',
    method: 'post',
    data
  })
}

export function updateFreightTemplate(data) {
  return request({
    url: '/freight/template/update',
    method: 'put',
    data
  })
}

export function deleteFreightTemplate(id) {
  return request({
    url: '/freight/template/delete',
    method: 'delete',
    params: { id }
  })
}
