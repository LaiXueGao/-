�import request from '@/utils/request.js'

export default {
	// 获取投诉列表
	getList(params) {
		return request.get('/api/complaint/list', params)
	},
	
	// 获取投诉详情
	getDetail(id) {
		return request.get('/api/complaint/detail', { id })
	},
	
	// 创建投诉
	create(data) {
		return request.post('/api/complaint/create', data)
	},
	
	// 取消投诉
	cancel(id) {
		return request.post('/api/complaint/cancel', { id })
	},
	
	// 评价投诉处理
	evaluate(data) {
		return request.post('/api/complaint/evaluate', data)
	},
	
	// 获取统计数据
	getStats() {
		return request.get('/api/complaint/stats')
	}
}
�*cascade082.file:///d:/erandRunning-front/api/complaint.js