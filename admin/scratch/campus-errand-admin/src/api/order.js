import request from '@/utils/request'

export function getOrderList(params) {
  return request({
    url: '/orders/list',
    method: 'get',
    params
  })
}

export function getOrderStats() {
  return request({
    url: '/orders/stats',
    method: 'get'
  })
}

export function getOrderDetail(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get'
  })
}

export function cancelOrder(id) {
  return request({
    url: `/orders/${id}/cancel`,
    method: 'put'
  })
}

export function getComplaintList(params) {
  return request({
    url: '/complaints/list',
    method: 'get',
    params
  })
}

export function processComplaint(id, params) {
  return request({
    url: `/complaints/${id}/process`,
    method: 'put',
    data: params
  })
}
