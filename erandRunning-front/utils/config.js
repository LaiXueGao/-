// 全局配置
export default {
	// API接口地址 (改为 8082 以避免 8081 端口冲突)
	// 本地调试建议使用局域网IP，例如 http://192.168.1.x:8082，方便真机调试
	// H5 调试可以使用 localhost
	baseUrl: 'http://localhost:8082',
	
	// 上传图片接口
	uploadUrl: 'http://localhost:8082/api/common/upload'
}
