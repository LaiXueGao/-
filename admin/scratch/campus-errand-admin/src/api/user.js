import request from '@/utils/request'

export function getUserList(params) {
  return request({
    url: '/users/list',
    method: 'get',
    params
  })
}

export function getAuditList(params) {
  return request({
    url: '/runners/audit/list',
    method: 'get',
    params
  })
}

export function passAudit(id) {
  return request({
    url: `/runners/audit/${id}/pass`,
    method: 'put'
  })
}

export function rejectAudit(id, params) {
  return request({
    url: `/runners/audit/${id}/reject`,
    method: 'put',
    data: params
  })
}

export function getBlacklist(params) {
  return request({
    url: '/users/blacklist',
    method: 'get',
    params
  })
}

export function blockUser(id) {
  return request({
    url: `/users/${id}/block`,
    method: 'put'
  })
}

export function unblockUser(id) {
  return request({
    url: `/users/${id}/unblock`,
    method: 'put'
  })
}
