import request from '@/utils/request.js'

export default {
	// 登录 (支持微信或手机号)
	login(data) {
		return request.post('/api/auth/login', data)
	},
	
	// 注册 (预留，如果需要单独注册接口)
	register(data) {
		return request.post('/api/auth/register', data)
	},
	
	// 退出登录
	logout() {
		return request.post('/api/auth/logout')
	}
}
