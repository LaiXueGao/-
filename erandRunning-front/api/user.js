import request from '@/utils/request.js'

export default {
	// 获取个人信息
	getProfile() {
		return request.get('/api/user/profile').catch(err => {
			console.error('Backend profile API failed, using mock data:', err);
			return {
				nickname: '测试用户',
				avatar: '/static/default-avatar.png',
				phone: '138****8000',
				memberLevel: '普通会员',
				points: 0,
				reviewCount: 0,
				complaintCount: 0,
				aftersaleCount: 0
			};
		})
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
