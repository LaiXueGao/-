import request from '@/utils/request'

export function getFeeRules(params) {
  return request({
    url: '/fee-rules/list',
    method: 'get',
    params
  })
}

export function addFeeRule(data) {
  return request({
    url: '/fee-rules',
    method: 'post',
    data
  })
}

export function getPickupPoints(params) {
  return request({
    url: '/config/pickup-points',
    method: 'get',
    params
  })
}

export function issueCoupons(data) {
  return request({
    url: '/coupons/issue',
    method: 'post',
    data
  })
}

export function issueCouponsBatch(data) {
  return request({
    url: '/coupons/issue-batch',
    method: 'post',
    data
  })
}
