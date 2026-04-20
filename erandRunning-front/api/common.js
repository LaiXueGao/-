import config from '@/utils/config.js'
import request from '@/utils/request.js'

const commonApi = {
	// 获取首页数据（公告、Banner等）
	getHomeData() {
		// 后端接口暂时不可用，先返回 Mock 数据以免报错
		return Promise.resolve({
			userNotice: "欢迎使用校园跑腿系统！",
			deliveryNotice: "请各位骑手注意配送安全。",
			banners: []
		})
		// return request.get('/api/common/home')
	},

	// 统一上传文件
	upload(filePath) {
		return new Promise((resolve, reject) => {
			const token = uni.getStorageSync('token') || ''
			
			uni.uploadFile({
				url: config.uploadUrl, // 在 config.js 中配置完整路径
				filePath: filePath,
				name: 'file',
				header: {
					'Authorization': token ? `Bearer ${token}` : ''
				},
				success: (uploadFileRes) => {
					try {
						// 适配后端返回结构
						const data = JSON.parse(uploadFileRes.data);
						if (data.code === 200 || data.code === 0 || !data.code) { // 增强兼容性
							let url = '';
							if (data.data && typeof data.data === 'object') {
								url = data.data.url || data.data.path || '';
							} else if (typeof data.data === 'string') {
								url = data.data;
							} else if (data.url) {
								url = data.url;
                                                        }
							
                                                        // 如果还是没获取到 URL，但是 data 又是字符串，可能 data 自己就是 URL (有些后端直接返回 JSON 字符串或纯文本)
                                                        if (!url && typeof data === 'string') {
                                                            url = data;
                                                        }

                                                        // 如果后端返回了完整的 localhost 地址，则去掉它，统一由前端配置的 baseUrl 拼接，避免端口不一致
                                                        if (url && typeof url === 'string' && url.startsWith('http://localhost:')) {
                                                            url = url.replace(/^http:\/\/localhost:\d+/, '');
                                                        }
							resolve(url || '');
						} else {
							uni.showToast({
								title: data.msg || '上传失败',
								icon: 'none'
							});
							reject(data);
						}
					} catch (e) {
						uni.showToast({
							title: '上传失败',
							icon: 'none'
						});
						reject(e);
					}
				},
				fail: (err) => {
					uni.showToast({
						title: '网络错误',
						icon: 'none'
					});
					reject(err);
				}
			});
		})
	},
	
	// 获取系统配置 (如隐私协议等)
	getSystemConfigs() {
		// return request.get('/api/common/configs')
	}
}

export default commonApi
