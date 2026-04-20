�
import config from '@/utils/config.js'
import request from '@/utils/request.js'

export default {
	// 获取首页数据（公告、Banner等）
	getHomeData() {
		return request.get('/api/common/home')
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
						if (data.code === 200) {
							resolve(data.data.url);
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
( *cascade08(R*cascade08Rd *cascade08d�*cascade08��
 *cascade082+file:///d:/erandRunning-front/api/common.js