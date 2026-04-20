�import request from '@/utils/request.js'

export default {
	// 获取个人信息
	getProfile() {
		return request.get('/api/user/profile')
	},
	
	// 更新个人信息
	updateProfile(data) {
		return request.put('/api/user/profile', data)
	},
	
	// 绑定微信
	bindWechat(code) {
		return request.post('/api/user/bind-wechat', { code })
	},
	
	// 解绑微信
	unbindWechat() {
		return request.post('/api/user/unbind-wechat')
	},

	// 获取我的评价列表
	getReviews(params) {
		return request.get('/api/user/reviews', params)
	}
}
�*cascade082)file:///d:/erandRunning-front/api/user.js