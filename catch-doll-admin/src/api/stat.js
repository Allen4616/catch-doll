import request from '@/utils/request'

export function getDashboardOverview() {
  return request({
    url: '/admin/dashboard/overview',
    method: 'get'
  })
}

export function getDashboardTodo() {
  return request({
    url: '/admin/dashboard/todo',
    method: 'get'
  })
}

export function getDashboardTrend() {
  return request({
    url: '/admin/dashboard/trend',
    method: 'get'
  })
}
