import request from '@/utils/request.js'

const campusApi = {
	// 根据经纬度匹配服务校区
	matchCampus(latitude, longitude) {
		return request.get('/api/system/campus/match', { latitude, longitude })
	},
	
	// 获取所有已开通的校区列表
	getCampusList() {
		return request.get('/api/system/campus/list')
	}
}

export default campusApi
