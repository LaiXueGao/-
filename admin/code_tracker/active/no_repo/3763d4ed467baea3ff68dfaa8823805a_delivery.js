�import request from '@/utils/request.js'

export default {
	// 获取骑手个人信息及统计
	getProfile() {
		return request.get('/api/delivery/profile')
	},

	// 获取收入概览
	getIncomeOverview() {
		return request.get('/api/delivery/income/overview')
	},

	// --- 工作台 ---
	// 获取工作台数据
	getWorkbenchData() {
		return request.get('/api/delivery/workbench')
	},

	// 切换工作状态
	toggleWorkStatus(working) {
		return request.post('/api/delivery/work-status', { working })
	},

	// 获取收入明细列表
	getIncomeList(params) {
		return request.get('/api/delivery/income/list', params)
	},
	
	// 获取提现记录
	getWithdrawList(params) {
		return request.get('/api/delivery/withdraw/list', params)
	},
	
	// 申请提现
	applyWithdraw(data) {
		return request.post('/api/delivery/withdraw/apply', data)
	},

	// --- 订单相关 ---
	// 获取订单列表
	getOrderList(params) {
		return request.get('/api/delivery/orders', params)
	},
	
	// 获取订单详情
	getOrderDetail(id) {
		return request.get('/api/delivery/order/detail', { id })
	},
	
	// 接单
	acceptOrder(id) {
		return request.post('/api/delivery/order/accept', { id })
	},
	
	// 拒绝订单
	rejectOrder(id) {
		return request.post('/api/delivery/order/reject', { id })
	},
	
	// 确认取货
	pickupOrder(id) {
		return request.post('/api/delivery/order/pickup', { id })
	},
	
	// 确认送达
	completeOrder(id) {
		return request.post('/api/delivery/order/complete', { id })
	},

	// --- 身份认证相关 ---
	// 获取认证信息
	getIdentityInfo() {
		return request.get('/api/delivery/identity')
	},
	
	// 提交认证信息
	submitIdentity(data) {
		return request.post('/api/delivery/identity/submit', data)
	},

	// --- 评价相关 ---
	// 获取评价列表
	getReviews(params) {
		return request.get('/api/delivery/reviews', params)
	},
	
	// 回复评价
	replyReview(data) {
		return request.post('/api/delivery/review/reply', data)
	},

	// --- 违规管理相关 ---
	// 获取违规统计
	getViolationStats() {
		return request.get('/api/delivery/violation/stats')
	},

	// 获取违规列表
	getViolationList(params) {
		return request.get('/api/delivery/violations', params)
	},

	// 获取违规详情
	getViolationDetail(id) {
		return request.get('/api/delivery/violation/detail', { id })
	},

	// 提交申诉
	appealViolation(data) {
		return request.post('/api/delivery/violation/appeal', data)
	},

	// --- 银行卡管理 ---
	// 获取银行卡列表
	getBankCardList() {
		return request.get('/api/delivery/bank-card/list')
	},

	// 添加银行卡
	addBankCard(data) {
		return request.post('/api/delivery/bank-card/add', data)
	},

	// 删除银行卡
	deleteBankCard(id) {
		return request.post('/api/delivery/bank-card/delete', { id })
	},

	// 设为默认银行卡
	setDefaultBankCard(id) {
		return request.post('/api/delivery/bank-card/set-default', { id })
	},

	// --- 通知公告 ---
	// 获取通知列表
	getNoticeList(params) {
		return request.get('/api/delivery/notices', params)
	},

	// 获取通知详情
	getNoticeDetail(id) {
		return request.get('/api/delivery/notice/detail', { id })
	}
}
� *cascade08��*cascade08�� *cascade08��*cascade08��*cascade08��*cascade08��*cascade08�� *cascade082-file:///d:/erandRunning-front/api/delivery.js