import request from '@/utils/request.js'

export default {
	getHistory(orderId) {
		return request.get('/api/chat/history', { orderId })
	},
	send(data) {
		return request.post('/api/chat/send', data)
	},
	getSessions(userId, role) {
		const params = { userId };
		if (role) params.role = role;
		return request.get('/api/chat/sessions', params)
	},
	read(orderId, userId) {
		return request.post('/api/chat/read?orderId=' + orderId + '&userId=' + userId)
	},
	getUnreadCount(userId) {
		return request.get('/api/chat/unread/count', { userId })
	},
	deleteSession(orderId) {
		return request.delete('/api/chat/session/' + orderId)
	}
}
