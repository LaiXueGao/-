�x<template>
	<view class="container">
		<!-- 订单基本信息 -->
		<view class="order-info-card">
			<view class="order-header">
				<view class="order-type">
					<text class="type-icon">{{orderDetail.typeIcon}}</text>
					<text class="type-name">{{orderDetail.typeName}}</text>
				</view>
				<view class="order-status" :class="orderDetail.statusClass">
					{{orderDetail.statusText}}
				</view>
			</view>
			
			<view class="order-content">
				<view class="order-info">
					<text class="info-item">物品：{{orderDetail.itemName}}</text>
					<text class="info-item">取件地址：{{orderDetail.pickupAddress}}</text>
					<text class="info-item">收货地址：{{orderDetail.deliveryAddress}}</text>
				</view>
				<view class="order-fee">
					<text class="fee-text">¥{{orderDetail.fee}}</text>
				</view>
			</view>
			
			<view class="order-footer">
				<text class="order-time">下单时间：{{orderDetail.createTime}}</text>
			</view>
		</view>

		<!-- 地图区域 -->
		<view class="map-container">
			<map 
				class="map" 
				:latitude="latitude" 
				:longitude="longitude"
				:markers="markers"
				:polyline="polyline"
				:scale="scale"
			></map>
		</view>

		<!-- 配送员信息 -->
		<view class="delivery-info" v-if="orderDetail.status >= 2">
			<view class="delivery-header">
				<text class="delivery-title">配送员信息</text>
				<view class="contact-btn" @click="contactDelivery">
					<text class="contact-icon">📞</text>
					<text class="contact-text">联系配送员</text>
				</view>
			</view>
			<view class="delivery-content">
				<view class="delivery-avatar">
					<image class="avatar-img" :src="deliveryInfo.avatar" mode="aspectFill"></image>
				</view>
				<view class="delivery-detail">
					<text class="delivery-name">{{deliveryInfo.name}}</text>
					<text class="delivery-phone">{{deliveryInfo.phone}}</text>
					<view class="delivery-rating">
						<text class="rating-stars">{{deliveryInfo.rating}}</text>
						<text class="rating-count">（{{deliveryInfo.orderCount}}单）</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 订单状态时间线 -->
		<view class="status-timeline">
			<view class="timeline-title">订单状态</view>
			<view class="timeline-list">
				<view 
					class="timeline-item" 
					v-for="(item, index) in statusList" 
					:key="index"
					:class="{'active': item.completed, 'current': item.current}"
				>
					<view class="timeline-dot"></view>
					<view class="timeline-content">
						<text class="timeline-status">{{item.status}}</text>
						<text class="timeline-time">{{item.time}}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 操作按钮 -->
		<view class="action-buttons">
			<button 
				class="action-btn" 
				v-if="orderDetail.status === 1" 
				@click="cancelOrder"
			>
				取消订单
			</button>
			<button 
				class="action-btn primary" 
				v-if="orderDetail.status === 4" 
				@click="evaluateOrder"
			>
				评价订单
			</button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				orderId: '',
				orderDetail: {},
				deliveryInfo: {},
				statusList: [],
				latitude: 30.59284,
				longitude: 114.30555,
				scale: 14,
				markers: [],
				polyline: []
			}
		},
		onLoad(options) {
			this.orderId = options.id;
			this.loadOrderDetail();
		},
		methods: {
			loadOrderDetail() {
				uni.showLoading({ title: '加载中...' });
				
				import('@/api/order.js').then(module => {
					const orderApi = module.default;
					orderApi.getDetail(this.orderId).then(res => {
						uni.hideLoading();
						
                        // Parse addresses
                        let pickup = {}, delivery = {};
                        try {
                            const pJson = res.pickupAddress || res.pickup_address_json || res.pickupAddressJson; 
                            pickup = pJson ? (typeof pJson === 'string' ? JSON.parse(pJson) : pJson) : {};
                            
                            const dJson = res.deliveryAddress || res.delivery_address_json || res.deliveryAddressJson;
                            delivery = dJson ? (typeof dJson === 'string' ? JSON.parse(dJson) : dJson) : {};
                        } catch(e) { console.error(e); }

						this.orderDetail = {
							id: res.id,
							typeIcon: this.getTypeIcon(res.serviceType),
							typeName: this.getTypeName(res.serviceType),
							itemName: res.remark || this.getTypeName(res.serviceType),
							pickupAddress: pickup.detailAddress || pickup.address || '查看详情',
							deliveryAddress: delivery.detailAddress || delivery.address || '查看详情',
							fee: res.totalAmount || res.amount,
							status: res.status,
							statusText: this.getStatusText(res.status),
							statusClass: this.getStatusClass(res.status),
							createTime: res.createTime || res.created_at
						};
						
						// 配送员信息
						if (res.riderId) { // Check riderId field
                            this.deliveryInfo = {
                                id: res.riderId,
                                name: res.riderName || '配送员',
                                phone: res.riderPhone, // Might be masked
                                avatar: res.riderAvatar || '/static/default-delivery.png',
                                rating: res.riderRating || 5.0,
                                orderCount: res.riderOrderCount || 0
                            };
                        }
						
						// 订单状态时间线
						if (res.logs && res.logs.length > 0) {
                            this.statusList = res.logs.map(log => ({
                                status: log.description || log.content || '状态更新',
                                time: log.createTime || log.created_at,
                                completed: true, // History logs are completed
                                current: false 
                            }));
                            // Mark last log as current
                            if (this.statusList.length > 0) {
                                this.statusList[0].current = true;
                            }
                        } else {
                            this.statusList = this.getStatusTimeline(res.status);
                        }
						
						// 初始化地图
						this.initMap();
					}).catch(err => {
						uni.hideLoading();
						uni.showToast({ title: '加载失败', icon: 'none' });
					});
				});
			},
            getTypeIcon(type) {
				const icons = { 1: '📦', 2: '🍟', 3: '☕', 4: '🛒' };
				return icons[type] || '📦';
			},
			getTypeName(type) {
				const names = { 1: '代拿快递', 2: '代买午餐', 3: '代买咖啡', 4: '超市代购' };
				return names[type] || '跑腿服务';
			},
            getStatusText(status) {
				const map = { 1: '待接单', 2: '已接单', 3: '配送中', 4: '已完成', 5: '已取消' };
				return map[status] || '未知';
			},
            getStatusClass(status) {
				const map = { 
					1: 'status-pending', 
					2: 'status-accepted', 
					3: 'status-delivering', 
					4: 'status-completed', 
					5: 'status-cancelled' 
				};
				return map[status] || '';
			},
			getStatusTimeline(status) {
				const timeline = [
					{
						status: '订单已创建',
						time: '2023-05-20 14:30:25',
						completed: true
					},
					{
						status: '配送员已接单',
						time: '2023-05-20 14:35:12',
						completed: status >= 2,
						current: status === 2
					},
					{
						status: '已取件',
						time: status >= 3 ? '2023-05-20 14:45:30' : '预计14:45',
						completed: status >= 3,
						current: status === 3
					},
					{
						status: '配送中',
						time: status >= 3 ? '2023-05-20 14:50:15' : '预计14:50',
						completed: status >= 3,
						current: status === 3
					},
					{
						status: '已送达',
						time: status === 4 ? '2023-05-20 15:10:28' : '预计15:10',
						completed: status === 4,
						current: status === 4
					}
				];
				
				return timeline;
			},
			initMap() {
				// 模拟地图标记点
				this.markers = [
					{
						id: 1,
						latitude: 30.59284,
						longitude: 114.30555,
						iconPath: '/static/images/pickup-marker.png',
						width: 24,
						height: 24,
						callout: {
							content: '取件地址',
							color: '#333333',
							fontSize: 12,
							borderRadius: 4,
							bgColor: '#FFFFFF',
							padding: 4
						}
					},
					{
						id: 2,
						latitude: 30.59584,
						longitude: 114.30955,
						iconPath: '/static/images/delivery-marker.png',
						width: 24,
						height: 24,
						callout: {
							content: '收货地址',
							color: '#333333',
							fontSize: 12,
							borderRadius: 4,
							bgColor: '#FFFFFF',
							padding: 4
						}
					}
				];
				
				// 如果订单状态为配送中，添加配送员位置
				if (this.orderDetail.status === 3) {
					this.markers.push({
						id: 3,
						latitude: 30.59384,
						longitude: 114.30755,
						iconPath: '/static/images/delivery-person.png',
						width: 30,
						height: 30,
						callout: {
							content: '配送员位置',
							color: '#333333',
							fontSize: 12,
							borderRadius: 4,
							bgColor: '#FFFFFF',
							padding: 4
						}
					});
					
					// 添加配送路线
					this.polyline = [{
						points: [
							{latitude: 30.59284, longitude: 114.30555},
							{latitude: 30.59384, longitude: 114.30755},
							{latitude: 30.59584, longitude: 114.30955}
						],
						color: '#FF6B35',
						width: 4,
						dottedLine: false
					}];
				}
			},
			contactDelivery() {
				uni.showActionSheet({
					itemList: ['拨打电话', '发送消息'],
					success: (res) => {
						if (res.tapIndex === 0) {
							uni.makePhoneCall({
								phoneNumber: this.deliveryInfo.phone
							});
						} else if (res.tapIndex === 1) {
							uni.navigateTo({
								url: '/pages/user/assistant/chat?type=delivery&orderId=' + this.orderId
							});
						}
					}
				});
			},
			cancelOrder() {
				uni.showModal({
					title: '提示',
					content: '确定要取消该订单吗？',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({
								title: '取消中...'
							});
							
							setTimeout(() => {
								uni.hideLoading();
								uni.showToast({
									title: '订单已取消',
									icon: 'success'
								});
								// 重新加载订单详情
								this.loadOrderDetail();
							}, 1500);
						}
					}
				});
			},
			evaluateOrder() {
				uni.navigateTo({
					url: '/pages/user/profile/evaluation?orderId=' + this.orderId
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F5F5F5;
		min-height: 100vh;
		padding-bottom: 20px;
	}

	/* 订单信息卡片 */
	.order-info-card {
		background-color: #FFFFFF;
		margin: 10px 15px;
		border-radius: 12px;
		padding: 15px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
	}

	.order-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12px;
	}

	.order-type {
		display: flex;
		align-items: center;
	}

	.type-icon {
		font-size: 18px;
		margin-right: 5px;
	}

	.type-name {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
	}

	.order-status {
		font-size: 13px;
		padding: 4px 8px;
		border-radius: 4px;
	}

	.status-pending {
		color: #FF9500;
		background-color: #FFF4E6;
	}

	.status-accepted {
		color: #007AFF;
		background-color: #E6F2FF;
	}

	.status-delivering {
		color: #34C759;
		background-color: #E6F9F0;
	}

	.status-completed {
		color: #8E8E93;
		background-color: #F5F5F5;
	}

	.status-cancelled {
		color: #FF3B30;
		background-color: #FFECEB;
	}

	.order-content {
		display: flex;
		justify-content: space-between;
		margin-bottom: 12px;
	}

	.order-info {
		flex: 1;
	}

	.info-item {
		display: block;
		font-size: 13px;
		color: #666666;
		margin-bottom: 5px;
	}

	.order-fee {
		display: flex;
		align-items: center;
	}

	.fee-text {
		font-size: 16px;
		font-weight: 600;
		color: #FF6B35;
	}

	.order-footer {
		display: flex;
		justify-content: flex-start;
	}

	.order-time {
		font-size: 12px;
		color: #999999;
	}

	/* 地图区域 */
	.map-container {
		margin: 10px 15px;
		border-radius: 12px;
		overflow: hidden;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
	}

	.map {
		width: 100%;
		height: 250px;
	}

	/* 配送员信息 */
	.delivery-info {
		background-color: #FFFFFF;
		margin: 10px 15px;
		border-radius: 12px;
		padding: 15px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
	}

	.delivery-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12px;
	}

	.delivery-title {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
	}

	.contact-btn {
		display: flex;
		align-items: center;
		padding: 6px 12px;
		background-color: #F5F5F5;
		border-radius: 20px;
	}

	.contact-icon {
		font-size: 14px;
		margin-right: 4px;
	}

	.contact-text {
		font-size: 12px;
		color: #333333;
	}

	.delivery-content {
		display: flex;
		align-items: center;
	}

	.delivery-avatar {
		width: 50px;
		height: 50px;
		border-radius: 25px;
		overflow: hidden;
		margin-right: 12px;
	}

	.avatar-img {
		width: 100%;
		height: 100%;
	}

	.delivery-detail {
		flex: 1;
	}

	.delivery-name {
		display: block;
		font-size: 15px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 4px;
	}

	.delivery-phone {
		display: block;
		font-size: 13px;
		color: #666666;
		margin-bottom: 4px;
	}

	.delivery-rating {
		display: flex;
		align-items: center;
	}

	.rating-stars {
		font-size: 13px;
		color: #FF9500;
		margin-right: 4px;
	}

	.rating-count {
		font-size: 12px;
		color: #999999;
	}

	/* 订单状态时间线 */
	.status-timeline {
		background-color: #FFFFFF;
		margin: 10px 15px;
		border-radius: 12px;
		padding: 15px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
	}

	.timeline-title {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 15px;
	}

	.timeline-list {
		position: relative;
		padding-left: 20px;
	}

	.timeline-list::before {
		content: '';
		position: absolute;
		left: 8px;
		top: 0;
		bottom: 0;
		width: 2px;
		background-color: #E5E5E5;
	}

	.timeline-item {
		position: relative;
		padding-bottom: 20px;
	}

	.timeline-item:last-child {
		padding-bottom: 0;
	}

	.timeline-dot {
		position: absolute;
		left: -12px;
		top: 0;
		width: 16px;
		height: 16px;
		border-radius: 50%;
		background-color: #E5E5E5;
		border: 2px solid #FFFFFF;
	}

	.timeline-item.active .timeline-dot {
		background-color: #FF6B35;
	}

	.timeline-item.current .timeline-dot {
		background-color: #FF6B35;
		width: 20px;
		height: 20px;
		left: -14px;
		box-shadow: 0 0 0 4px rgba(255, 107, 53, 0.2);
	}

	.timeline-content {
		padding-left: 5px;
	}

	.timeline-status {
		display: block;
		font-size: 14px;
		color: #333333;
		margin-bottom: 4px;
	}

	.timeline-item.current .timeline-status {
		color: #FF6B35;
		font-weight: 600;
	}

	.timeline-time {
		font-size: 12px;
		color: #999999;
	}

	/* 操作按钮 */
	.action-buttons {
		display: flex;
		justify-content: center;
		margin: 20px 15px;
		gap: 15px;
	}

	.action-btn {
		flex: 1;
		padding: 12px 0;
		font-size: 15px;
		border-radius: 8px;
		background-color: #F5F5F5;
		color: #333333;
		border: none;
	}

	.action-btn.primary {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
	}
</style>�x*cascade082;file:///d:/erandRunning-front/pages/user/order/tracking.vue