import request from '@/utils/request'

export function getWalletLogs(params) {
  return request({
    url: '/finance/wallet-logs',
    method: 'get',
    params
  })
}

export function getWithdrawalList(params) {
  return request({
    url: '/withdrawals/list',
    method: 'get',
    params
  })
}

export function processWithdrawal(id, params) {
  return request({
    url: `/withdrawals/${id}/process`,
    method: 'put',
    data: params
  })
}
