<template>
	<view class="container">
		<!-- 订单状态 -->
		<view class="status-section">
			<view class="status-icon">
				<text class="status-emoji">{{getStatusEmoji()}}</text>
			</view>
			<view class="status-info">
				<text class="status-text">{{getStatusText()}}</text>
				<text class="status-desc">{{getStatusDesc()}}</text>
			</view>
		</view>

		<!-- 配送实时地图 (仅在配送中/已接单展示) -->
		<view class="map-section" v-if="orderStatus >= 2 && orderStatus <= 3">
			<view class="section-title">实时配送轨迹</view>
			<map 
				id="riderMap"
				class="rider-map"
				:latitude="mapLatitude" 
				:longitude="mapLongitude" 
				:markers="markers"
				:polyline="polyline"
				:include-points="includePoints"
				scale="14"
			></map>
		</view>

		<!-- 配送进度 -->
		<view class="progress-section">
			<view class="section-title">配送进度</view>
			<view class="progress-steps">
				<view 
					class="step-item" 
					:class="{'active': step.status === 'completed', 'current': step.status === 'current'}"
					v-for="(step, index) in progressSteps" 
					:key="index"
				>
					<view class="step-icon">
						<text v-if="step.status === 'completed'">✓</text>
						<text v-else>{{index + 1}}</text>
					</view>
					<view class="step-content">
						<text class="step-title">{{step.title}}</text>
						<text class="step-time" v-if="step.time">{{step.time}}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 订单信息 -->
		<view class="info-section">
			<view class="section-title">订单信息</view>
			<view class="info-item">
				<text class="info-label">订单编号</text>
				<text class="info-value">{{ orderInfo.orderNo }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">服务类型</text>
				<text class="info-value">{{ orderInfo.serviceType }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">下单时间</text>
				<text class="info-value">{{ orderInfo.createTime }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">物品名称</text>
				<text class="info-value">{{ orderInfo.goodsName }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">物品描述</text>
				<text class="info-value">{{ orderInfo.remark }}</text>
			</view>
			<view class="info-item" v-if="orderInfo.pickupCode">
				<text class="info-label">取件码</text>
				<text class="info-value">{{ orderInfo.pickupCode }}</text>
			</view>
		</view>

		<!-- 取件信息 -->
		<view class="info-section">
			<view class="section-title">取件信息</view>
			<view class="info-item">
				<text class="info-label">取件地址</text>
				<text class="info-value">{{ orderInfo.pickupAddr }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">联系人</text>
				<text class="info-value">{{ orderInfo.pickupContact }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">联系电话</text>
				<text class="info-value">{{ orderInfo.pickupPhone }}</text>
			</view>
		</view>

		<!-- 收货信息 -->
		<view class="info-section">
			<view class="section-title">收货信息</view>
			<view class="info-item">
				<text class="info-label">收货地址</text>
				<text class="info-value">{{ orderInfo.deliveryAddr }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">收货人</text>
				<text class="info-value">{{ orderInfo.deliveryContact }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">联系电话</text>
				<text class="info-value">{{ orderInfo.deliveryPhone }}</text>
			</view>
		</view>

		<!-- 配送员信息 -->
		<view class="info-section" v-if="orderStatus >= 2">
			<view class="section-title">配送员信息</view>
			<view class="delivery-info">
				<view class="delivery-avatar">
					<image src="/static/logo.png" mode="aspectFill"></image>
				</view>
				<view class="delivery-detail">
					<text class="delivery-name">{{ orderInfo.riderName }}</text>
					<text class="delivery-phone">联系电话：{{ orderInfo.riderPhone }}</text>
					<view class="delivery-rating">
						<text class="rating-stars">⭐⭐⭐⭐⭐</text>
						<text class="rating-text">5.0分</text>
					</view>
				</view>
				<view class="delivery-actions">
					<button class="action-btn" @click="callDelivery">电话联系</button>
					<button class="action-btn" @click="chatDelivery">在线沟通</button>
				</view>
			</view>
		</view>

		<!-- 费用信息 -->
		<view class="info-section">
			<view class="section-title">费用信息</view>
			<view class="info-item">
				<text class="info-label">基础费用</text>
				<text class="info-value">¥{{ orderInfo.baseFee || '0.00' }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">小费</text>
				<text class="info-value">¥{{ orderInfo.tip || '0.00' }}</text>
			</view>
			<view class="info-item total">
				<text class="info-label">合计</text>
				<text class="info-value">¥{{ orderInfo.amount }}</text>
			</view>
		</view>

		<!-- 操作按钮 -->
		<view class="action-section">
			<button class="action-btn cancel" v-if="orderStatus === 1" @click="cancelOrder">取消订单</button>
			<button class="action-btn primary" v-if="orderStatus === 4" @click="evaluateOrder">评价订单</button>
			<button class="action-btn primary" v-if="orderStatus >= 2 && orderStatus <= 3" @click="contactDelivery">联系配送员</button>
			<button class="action-btn secondary" v-if="orderStatus !== 1" @click="goToComplaint">投诉/售后</button>
			<button class="action-btn secondary" @click="viewMap">查看地图</button>
		</view>
	</view>
</template>

<script>
	// import request from '@/utils/request.js'
	import orderApi from '@/api/order.js'
	
	export default {
		data() {
			return {
				orderId: '',
				orderStatus: 1, // 默认为待接单
				orderInfo: {}, // 完整订单信息
				progressSteps: [],
				// 地图相关
				mapLatitude: 39.9088,
				mapLongitude: 116.3975,
				destLatitude: null,
				destLongitude: null,
				markers: [],
				polyline: [],
				includePoints: [],
				routeLoaded: false, // 是否已加载过真实路径
				riderLocationTimer: null
			}
		},
		onLoad(options) {
			if (options.id) {
				this.orderId = options.id;
				this.loadOrderDetail();
			}
		},
		onUnload() {
			this.stopRiderLocationPoll();
		},
		methods: {
			loadOrderDetail() {
				uni.showLoading({ title: '加载中...' });
				
				orderApi.getDetail(this.orderId).then(res => {
					uni.hideLoading();
					
                    // Parse addresses
                    let pickup = {}, delivery = {};
                    try {
                        const pJson = res.pickupAddress || res.pickup_address_json || res.pickupAddressJson; 
                        // Note: backend 'detail' might behave differently than 'list'. 
                        // If backend returns keys like 'pickupAddress' with JSON string, or just string.
                        // Based on user snippet: data.put("pickupAddress", order.getPickupAddressJson());
                        // So res.pickupAddress IS likely the JSON string or object.
                        
                        pickup = pJson ? (typeof pJson === 'string' ? JSON.parse(pJson) : pJson) : {};
                        
                        const dJson = res.deliveryAddress || res.delivery_address_json || res.deliveryAddressJson;
                        delivery = dJson ? (typeof dJson === 'string' ? JSON.parse(dJson) : dJson) : {};
                    } catch(e) {
                        console.error("Address Parse Error", e);
                    }

					this.orderInfo = {
						...res,
						// Map addresses with fallback
						pickupAddr: ((pickup.addressName || pickup.address || '') + ' ' + (pickup.detailAddress || '')).trim() || '查看详情',
                        pickupContact: pickup.contactName || pickup.name || pickup.userName || '联系人',
                        pickupPhone: pickup.contactPhone || pickup.phone || '电话',
                        
                        deliveryAddr: ((delivery.addressName || delivery.address || '') + ' ' + (delivery.detailAddress || '')).trim() || '查看详情',
                        deliveryContact: delivery.contactName || delivery.name || delivery.userName || '联系人',
                        deliveryPhone: delivery.contactPhone || delivery.phone || '电话',
                        
                        orderNo: res.id, // Using ID as OrderNo if not explicitly provided
                        createTime: res.createTime || res.created_at,
                        serviceType: this.getTypeName(res.serviceType),
                        remark: res.remark || '无',
                        goodsName: res.remark || this.getTypeName(res.serviceType), // Fallback
						riderName: res.riderName || '未分配',
						riderPhone: res.riderPhone || '',
                        amount: res.amount || res.totalAmount
					};
					this.orderStatus = res.status; 
					
					// 处理进度条
					if (res.logs && res.logs.length > 0) {
						this.progressSteps = res.logs.map(log => ({
							title: log.description || log.content, 
							time: log.createTime || log.created_at, 
							status: 'completed' // Logs are history, so usually completed
						}));
                        // If no logs, synthetically create "Created" step
                        this.progressSteps = [
                            { title: '订单已提交', time: this.orderInfo.createTime, status: 'completed' }
                        ];
					}
					
					// 存储终点坐标用于地图展示
					const rawLat = delivery.latitude || delivery.lat;
					const rawLng = delivery.longitude || delivery.lng || delivery.lon;
					
					if (rawLat && rawLng && Math.abs(parseFloat(rawLat)) <= 90) {
						this.destLatitude = parseFloat(rawLat);
						this.destLongitude = parseFloat(rawLng);
					} else {
						// 模拟一个合法的校内终点：北京大学燕园 (39.9919, 116.3045)
						// 严禁使用 0,0 或反向坐标
						this.destLatitude = 39.991957;
						this.destLongitude = 116.304507;
					}
					
					console.log('解析终点坐标:', this.destLatitude, this.destLongitude);
					
					// 开启实时位置轮询
					if (this.orderStatus === 2 || this.orderStatus === 3) {
						this.startRiderLocationPoll();
					} else {
						this.stopRiderLocationPoll();
					}
				}).catch(err => {
					uni.hideLoading();
					uni.showToast({ title: '加载失败', icon: 'none' });
				});
			},
            getTypeName(type) {
                const names = { 
                    1: '帮忙取', 
                    2: '帮忙送', 
                    3: '校外服务', 
                    4: '打印服务', 
                    5: '行李代搬', 
                    6: '驿站代取'
                };
                return names[type] || '跑腿服务';
            },
			getStatusEmoji() {
				const statusEmojis = {
					0: '💳', // 待支付
					1: '⏰', // 待接单
					2: '🛵', // 已接单
					3: '🚚', // 配送中
					4: '✅', // 已完成
					5: '❌'  // 已取消
				};
				return statusEmojis[this.orderStatus] || '📦';
			},
			getStatusText() {
				const statusTexts = {
					0: '待支付',
					1: '待接单',
					2: '已接单',
					3: '配送中',
					4: '已完成',
					5: '已取消'
				};
				return statusTexts[this.orderStatus] || '未知状态';
			},
			getStatusDesc() {
				const statusDescs = {
					0: '订单已创建，请尽快完成支付',
					1: '您的订单正在等待配送员接单',
					2: '配送员已接单，正在前往取件',
					3: '配送员已取件，正在配送中',
					4: '订单已完成，感谢您的使用',
					5: '订单已取消'
				};
				return statusDescs[this.orderStatus] || '';
			},
			cancelOrder() {
				uni.showModal({
					title: '提示',
					content: '确定要取消该订单吗？',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: '取消中...' });
							
							orderApi.cancel(this.orderId, '用户主动取消').then(() => {
								uni.hideLoading();
								this.orderStatus = 5; // Cancelled
								uni.showToast({ title: '订单已取消', icon: 'success' });
								this.loadOrderDetail(); // Reload to refresh logs
							}).catch(err => {
								uni.hideLoading();
								// Error handled by request
							});
						}
					}
				});
			},
			evaluateOrder() {
				uni.navigateTo({
					url: '/pages/user/profile/evaluation?orderId=' + this.orderId
				});
			},
			contactDelivery() {
				uni.navigateTo({
					url: '/pages/user/order/contact?orderId=' + this.orderId
				});
			},
			callDelivery() {
				// Should use real phone from orderInfo
				const phone = this.orderInfo.riderPhone || '13712344321';
				uni.makePhoneCall({
					phoneNumber: phone
				});
			},
			chatDelivery() {
				uni.navigateTo({
					url: `/pages/user/order/contact?orderId=${this.orderId}`
				});
			},
			viewMap() {
				// 以后可以跳转到全屏地图
				uni.showToast({ title: '已开启实时轨迹', icon: 'none' });
			},
			// --- 实时轨迹轮询 ---
			startRiderLocationPoll() {
				if (this.riderLocationTimer) return;
				this.fetchRiderPos();
				this.riderLocationTimer = setInterval(() => {
					this.fetchRiderPos();
				}, 30000); // 30秒拉取一次
			},
			stopRiderLocationPoll() {
				if (this.riderLocationTimer) {
					clearInterval(this.riderLocationTimer);
					this.riderLocationTimer = null;
				}
			},
			// 腾讯地图坐标解码函数
			decodePolyline(coors) {
				const points = [];
				for (let i = 2; i < coors.length; i++) {
					coors[i] = coors[i - 2] + coors[i] / 1000000;
				}
				for (let i = 0; i < coors.length; i += 2) {
					points.push({ latitude: coors[i], longitude: coors[i + 1] });
				}
				return points;
			},
			// 轨迹渲染备选方案
			useBackupPolyline(backendPoints, riderLat, riderLng) {
				console.log('正在加载轨迹备选方案...', backendPoints);
				if (backendPoints && backendPoints.length > 0) {
					this.polyline = [{
						points: backendPoints.map(p => ({
							latitude: parseFloat(p.latitude),
							longitude: parseFloat(p.longitude)
						})),
						color: '#FF6B35',
						width: 6,
						arrowLine: true,
						borderColor: '#FFFFFF',
						borderWidth: 1
					}];
				} else {
					// 只有两点的直线保底
					this.polyline = [{
						points: [
							{ latitude: riderLat, longitude: riderLng },
							{ latitude: this.destLatitude, longitude: this.destLongitude }
						],
						color: '#FF6B35',
						width: 4,
						dottedLine: true,
						arrowLine: true
					}];
				}
			},
			fetchRiderPos() {
				orderApi.getRiderLocation(this.orderId).then(res => {
					if (res && res.latitude && res.longitude) {
						const riderLat = parseFloat(res.latitude);
						const riderLng = parseFloat(res.longitude);
						
						if (Math.abs(riderLat) > 90 || riderLat === 0 || riderLng === 0) {
							return;
						}
						
						this.mapLatitude = riderLat;
						this.mapLongitude = riderLng;

						// --- 1. 立即渲染保底路径（后端路径或直线），确保秒出 ---
						this.useBackupPolyline(res.polyline, riderLat, riderLng);

						// --- 2. 异步尝试获取更高精度的腾讯地图路网规划 ---
						if (!this.routeLoaded) {
							console.log('正在发起腾讯地图路线规划...', {
								from: `${riderLat},${riderLng}`,
								to: `${this.destLatitude},${this.destLongitude}`
							});
							uni.request({
								url: 'https://apis.map.qq.com/ws/direction/v1/ebicycling',
								data: {
									from: `${riderLat},${riderLng}`,
									to: `${this.destLatitude},${this.destLongitude}`,
									key: '6LMBZ-S4QLQ-4YF5H-22XJC-OY5Z6-HHFVJ'
								},
								success: (routeRes) => {
									console.log('腾讯地图 API 原始返回:', routeRes.data);
									if (routeRes.data.status === 0 && routeRes.data.result.routes && routeRes.data.result.routes[0]) {
										const route = routeRes.data.result.routes[0];
										const polylinePoints = this.decodePolyline(route.polyline);
										
										this.polyline = [{
											points: polylinePoints,
											color: '#FF6B35',
											width: 6,
											arrowLine: true,
											borderColor: '#FFFFFF',
											borderWidth: 1
										}];
										this.routeLoaded = true;
										console.log('✅ 腾讯路网规划加载成功！');
									} else {
										console.error('❌ 腾讯地图返回错误:', routeRes.data.status, routeRes.data.message);
									}
								},
								fail: (err) => {
									console.error('❌ 网络请求失败(可能未配置合法域名):', err);
								}
							});
						}

						// 更新标记点
						this.markers = [
							{
								id: 1,
								latitude: riderLat,
								longitude: riderLng,
								iconPath: '/static/map/rider.png',
								width: 40,
								height: 40,
								anchor: { x: 0.5, y: 0.5 },
								label: {
									content: '正在向您赶来',
									color: '#FFFFFF',
									bgColor: '#FF6B35',
									padding: 4,
									borderRadius: 20,
									anchorY: -60
								}
							},
							{
								id: 2,
								latitude: this.destLatitude,
								longitude: this.destLongitude,
								iconPath: '/static/map/home.png',
								width: 36,
								height: 36,
								anchor: { x: 0.5, y: 0.5 }
							}
						];
						
						this.updateMapVision(riderLat, riderLng);
					}
				}).catch(err => {
					console.error('获取位置接口调用失败:', err);
				});
			},
			updateMapVision(riderLat, riderLng) {
				const points = [
					{ latitude: riderLat, longitude: riderLng },
					{ latitude: this.destLatitude, longitude: this.destLongitude }
				];
				this.includePoints = points;
				
				const mapCtx = uni.createMapContext('riderMap', this);
				mapCtx.includePoints({
					points: points,
					padding: [80, 80, 80, 80]
				});
			},
			goToComplaint() {
				uni.navigateTo({
					url: `/pages/user/profile/complaint-submit?orderId=${this.orderId}`
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		padding: 15px;
		background-color: #F5F5F5;
		min-height: 100vh;
	}

	/* 订单状态 */
	.status-section {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 12px;
		padding: 20px;
		display: flex;
		align-items: center;
		margin-bottom: 15px;
		color: #FFFFFF;
	}

	.status-icon {
		width: 60px;
		height: 60px;
		border-radius: 50%;
		background-color: rgba(255, 255, 255, 0.2);
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 15px;
	}

	.status-emoji {
		font-size: 30px;
	}

	.status-info {
		flex: 1;
	}

	.status-text {
		font-size: 18px;
		font-weight: 600;
		margin-bottom: 5px;
		display: block;
	}

	.status-desc {
		font-size: 14px;
		opacity: 0.9;
	}

	/* 配送进度 */
	.progress-section {
		background-color: #FFFFFF;
		border-radius: 12px;
		padding: 15px;
		margin-bottom: 15px;
	}

	.section-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 15px;
		padding-left: 8px;
		border-left: 4px solid #FF6B35;
	}

	.progress-steps {
		position: relative;
	}

	.step-item {
		display: flex;
		align-items: flex-start;
		margin-bottom: 20px;
		position: relative;
	}

	.step-item:last-child {
		margin-bottom: 0;
	}

	.step-item:not(:last-child)::after {
		content: '';
		position: absolute;
		left: 19px;
		top: 40px;
		width: 2px;
		height: calc(100% + 10px);
		background-color: #EEEEEE;
		z-index: 1;
	}

	.step-item.completed:not(:last-child)::after {
		background-color: #FF6B35;
	}

	.step-icon {
		width: 40px;
		height: 40px;
		border-radius: 50%;
		background-color: #F5F5F5;
		color: #999999;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 14px;
		font-weight: 600;
		margin-right: 15px;
		z-index: 2;
		position: relative;
	}

	.step-item.active .step-icon {
		background-color: #FF6B35;
		color: #FFFFFF;
	}

	.step-item.completed .step-icon {
		background-color: #FF6B35;
		color: #FFFFFF;
	}

	.step-content {
		flex: 1;
		padding-top: 5px;
	}

	.step-title {
		font-size: 14px;
		color: #333333;
		margin-bottom: 5px;
		display: block;
	}

	.step-time {
		font-size: 12px;
		color: #999999;
		display: block;
	}

	/* 信息区域 */
	.info-section {
		background-color: #FFFFFF;
		border-radius: 12px;
		padding: 15px;
		margin-bottom: 15px;
	}

	.info-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 12px 0;
		border-bottom: 1px solid #F5F5F5;
	}

	.info-item:last-child {
		border-bottom: none;
	}

	.info-item.total {
		padding-top: 15px;
		border-top: 1px solid #F5F5F5;
		margin-top: 5px;
	}

	.info-label {
		font-size: 14px;
		color: #666666;
	}

	.info-value {
		font-size: 14px;
		color: #333333;
		font-weight: 500;
	}

	.info-item.total .info-value {
		color: #FF6B35;
		font-weight: 600;
		font-size: 16px;
	}

	/* 配送员信息 */
	.delivery-info {
		display: flex;
		align-items: center;
	}

	.delivery-avatar {
		width: 60px;
		height: 60px;
		border-radius: 50%;
		overflow: hidden;
		margin-right: 15px;
	}

	.delivery-avatar image {
		width: 100%;
		height: 100%;
	}

	.delivery-detail {
		flex: 1;
	}

	.delivery-name {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 5px;
		display: block;
	}

	.delivery-phone {
		font-size: 14px;
		color: #666666;
		margin-bottom: 5px;
		display: block;
	}

	.delivery-rating {
		display: flex;
		align-items: center;
	}

	.rating-stars {
		font-size: 12px;
		margin-right: 5px;
	}

	.rating-text {
		font-size: 12px;
		color: #666666;
	}

	.delivery-actions {
		display: flex;
		flex-direction: column;
		gap: 8px;
	}

	/* 操作按钮区域 */
	.action-section {
		display: flex;
		justify-content: space-between;
		gap: 10px;
		margin-top: 20px;
		padding: 0 5px;
	}

	.action-btn {
		flex: 1;
		height: 44px;
		line-height: 44px;
		text-align: center;
		border-radius: 22px;
		font-size: 14px;
		font-weight: 500;
		border: none;
	}

	.action-btn.primary {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
	}

	.action-btn.secondary {
		background-color: #F5F5F5;
		color: #333333;
	}

	.action-btn.cancel {
		color: #666666;
		border: 1px solid #EEEEEE;
	}

	/* 地图样式 */
	.map-section {
		background-color: #FFFFFF;
		border-radius: 12px;
		padding: 15px;
		margin-bottom: 15px;
	}

	.rider-map {
		width: 100%;
		height: 200px;
		border-radius: 8px;
		margin-top: 10px;
	}
</style>