import request from '@/utils/request.js'

export default {
	// 获取我的优惠券
	getMyCoupons(status) {
		// status: 0:未使用, 1:已使用, 2:已过期
		return request.get('/api/coupon/my', { status })
	},
	// 领取优惠券
	claimCoupon(couponId) {
		return request.post('/api/coupon/claim', { couponId })
	}
}
