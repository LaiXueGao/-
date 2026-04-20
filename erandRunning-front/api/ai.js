import request from '@/utils/request.js'

export default {
	// 创建会话
	createSession(data) {
		return request.post('/api/ai/session', data)
	},

	// 发送消息
	sendMessage(data) {
		// data: { sessionId, content, type, orderId(optional) }
		return request.post('/api/ai/chat', data)
	},

	// 获取历史记录
	getHistory(sessionId, params) {
		return request.get(`/api/ai/session/${sessionId}/messages`, params)
	},

	// 获取会话列表
	getSessions(params) {
		return request.get('/api/ai/sessions', params)
	},
	
	// 生成订单草稿
	createOrderDraft(data) {
		return request.post('/api/ai/order/draft', data)
	},
	
	// 确认草稿，正式创建订单
	confirmOrder(data) {
		// data: { draftId }
		return request.post('/api/ai/order/confirm', data)
	}
}
