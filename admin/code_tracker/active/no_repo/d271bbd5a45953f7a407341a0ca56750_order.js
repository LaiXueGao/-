“import request from '@/utils/request.js'

export default {
	// åˆ›å»ºè®¢å•
	create(data) {
		return request.post('/api/order/create', data)
	},
	
	// è·å–è®¢å•åˆ—è¡¨
	getList(params) {
		return request.get('/api/order/list', params)
	},
	
	// è·å–è®¢å•è¯¦æƒ…
	getDetail(id) {
		return request.get('/api/order/detail', { id })
	},
	
	// å–æ¶ˆè®¢å•
	cancel(id, reason) {
		return request.post('/api/order/cancel', { id, reason })
	},
	
	// é¢„ä¼°ä»·æ ¼
	estimate(data) {
		return request.post('/api/order/estimate', data)
	},
	
	// è¯„ä»·è®¢å•
	evaluate(data) {
		return request.post('/api/order/evaluate', data)
	}
}
¿ *cascade08¿À*cascade08ÀÑ *cascade08ÑÔ*cascade08ÔÕ *cascade08ÕÖ*cascade08ÖØ *cascade08ØÙ*cascade08Ù­ *cascade08­*cascade08“ *cascade082*file:///d:/erandRunning-front/api/order.js