import request from '@/utils/request.js'

export default {
	// 创建订单
	create(data) {
		return request.post('/api/order/create', data)
	},
	
	// 获取订单列表
	getList(params) {
		return request.get('/api/order/list', params)
	},
	
	// 获取订单详情
	getDetail(id) {
		return request.get('/api/order/detail', { id })
	},
	
	// 取消订单
	cancel(id, reason) {
		return request.post('/api/order/cancel', { id, reason })
	},
	
	// 预估价格
	estimate(data) {
		return request.post('/api/order/estimate', data)
	},
	
	// 评价订单
	evaluate(data) {
		return request.post('/api/order/evaluate', data)
	},

	// 获取配送员实时位置
	getRiderLocation(orderId) {
		return request.get('/api/order/rider-location', { orderId })
	},

	// 支付订单
	pay(id) {
		return request.post('/api/order/pay', { id })
	},

	// 获取当前活跃订单（首页监控用）
	getActive() {
		return request.get('/api/order/active')
	}
}
