import request from '@/utils/request'

export function getCertificationList(params) {
  return request({
    url: '/cert/apply/list',
    method: 'get',
    params
  })
}

export function getCertificationDetail(id) {
  return request({
    url: '/cert/apply/detail',
    method: 'get',
    params: { id }
  })
}

export function assignCertification(id, data) {
  return request({
    url: '/cert/apply/assign',
    method: 'put',
    params: { id },
    data
  })
}

export function auditCertification(id, data) {
  return request({
    url: '/cert/apply/audit',
    method: 'put',
    params: { id },
    data
  })
}

export function getInspectionReportDetail(applyId) {
  return request({
    url: '/cert/report/detail',
    method: 'get',
    params: { applyId }
  })
}
