import request from '@/utils/request'

export function getDashboardData() {
  return request({
    url: '/data/dashboard',
    method: 'get'
  })
}

export function getTrendData(params) {
  return request({
    url: '/data/trend',
    method: 'get',
    params
  })
}

export function getRevenueData(params) {
  return request({
    url: '/data/revenue',
    method: 'get',
    params
  })
}
