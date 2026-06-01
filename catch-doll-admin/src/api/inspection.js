import request from '@/utils/request'

export function getInspectionTaskList(params) {
  return request({
    url: '/inspection/task/list',
    method: 'get',
    params
  })
}

export function getInspectionTaskDetail(id) {
  return request({
    url: '/inspection/task/detail',
    method: 'get',
    params: { id }
  })
}

export function acceptInspectionTask(id) {
  return request({
    url: '/inspection/task/accept',
    method: 'put',
    params: { id }
  })
}

export function scheduleInspectionTask(id, planTime) {
  return request({
    url: '/inspection/task/schedule',
    method: 'put',
    params: { id, planTime }
  })
}

export function startInspectionTask(id) {
  return request({
    url: '/inspection/task/start',
    method: 'put',
    params: { id }
  })
}

export function createInspectionReport(data) {
  return request({
    url: '/inspection/report/create',
    method: 'post',
    data
  })
}
