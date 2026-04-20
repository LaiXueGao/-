import config from './config.js'

// Token 存储键名
const TOKEN_KEY = 'token'

// 请求封装
const request = (options = {}) => {
	return new Promise((resolve, reject) => {
		// 获取token
		const token = uni.getStorageSync(TOKEN_KEY) || ''
		
		// 拼接url
		let url = options.url
		if (!url.startsWith('http')) {
			url = config.baseUrl + url
		}
		
		// 打印请求日志(开发环境)
		// console.log(`[Request] ${options.method || 'GET'} ${url}`, options.data);

		uni.request({
			url: url,
			method: options.method || 'GET',
			data: options.data || {},
			header: {
				'Content-Type': 'application/json',
				'Authorization': token ? `Bearer ${token}` : '',
				...options.header
			},
			success: (res) => {
				// 获取响应数据
				const { statusCode, data } = res;
				
				// HTTP状态码判断
				if (statusCode === 200) {
					// 业务状态码判断 (根据 JAVA_API_SPEC.md: code 200 为成功)
					if (data.code === 200) {
						resolve(data.data) // 直接返回业务数据
					} else {
						// 只要 code != 200 视为业务错误
						uni.showToast({
							title: data.msg || '操作失败',
							icon: 'none'
						})
						reject(data)
					}
				} else if (statusCode === 401) {
					// 401 未授权/Token过期
					uni.showToast({
						title: '登录已过期，请重新登录',
						icon: 'none'
					})
					// 清除本地 Token
					uni.removeStorageSync(TOKEN_KEY)
					// 延时跳转登录页
					setTimeout(() => {
						uni.reLaunch({
							url: '/pages/login/login'
						})
					}, 1500)
					reject(res)
				} else {
					// 其他 HTTP 错误 (404, 500 等)
					uni.showToast({
						title: `服务器请求错误: ${statusCode}`,
						icon: 'none'
					})
					reject(res)
				}
			},
			fail: (err) => {
				uni.showToast({
					title: '网络连接失败，请检查网络',
					icon: 'none'
				})
				reject(err)
			}
		})
	})
}

// 快捷方法
request.get = (url, data) => request({ url, method: 'GET', data })
request.post = (url, data) => request({ url, method: 'POST', data })
request.put = (url, data) => request({ url, method: 'PUT', data })
request.delete = (url, data) => request({ url, method: 'DELETE', data })

// 导出 Token 操作，方便外部使用
request.setToken = (token) => uni.setStorageSync(TOKEN_KEY, token)
request.getToken = () => uni.getStorageSync(TOKEN_KEY)
request.clearToken = () => uni.removeStorageSync(TOKEN_KEY)

export default request
