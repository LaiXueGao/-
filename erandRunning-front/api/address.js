import request from '@/utils/request.js'

export default {
	// 获取地址列表
	getList() {
		return request.get('/api/address/list')
	},
	
	// 获取地址详情
	getDetail(id) {
		return request.get('/api/address/detail', { id })
	},
	
	// 创建地址
	create(data) {
		return request.post('/api/address/create', data)
	},
	
	// 更新地址
	update(data) {
		return request.put('/api/address/update', data)
	},
	
	// 删除地址
	delete(id) {
		return request.delete('/api/address/delete', { id })
	}
}
