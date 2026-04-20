import request from '@/utils/request.js'

export default {
    /**
     * 获取积分账户概览 (积分总数, 本月获得, 本月使用)
     */
    getAccount() {
        return request.get('/api/points/account')
    },

    /**
     * 获取积分明细列表
     */
    getLogs() {
        return request.get('/api/points/logs')
    },

    /**
     * 积分兑换
     * @param {Object} data { couponId: 1, points: 500 }
     */
    exchange(data) {
        return request.post('/api/points/exchange', data)
    }
}
