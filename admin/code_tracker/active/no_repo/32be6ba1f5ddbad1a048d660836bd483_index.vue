„Å<template>
	<view class="container">
		<!-- éª‘æ‰‹ç«¯è§†å›¾ (å…¨æ–°è®¾è®¡) -->
		<view v-if="currentRole === 'delivery'" class="delivery-view">
			<!-- é¡¶éƒ¨æ•°æ®å¡ç‰‡ -->
			<view class="top-card" :style="{marginTop: (statusBarHeight + 10) + 'px'}">
			  <view class="status-section" @click="toggleWorkStatus">
				<view class="status-header">
					<text class="status-dot" :class="{ 'active': isWorking }"></text>
					<text class="status-title">{{ isWorking ? 'ä»Šæ—¥æ¥å•ä¸­' : 'ä¼‘æ¯ä¸­' }}</text>
					<text class="separator">â€¢</text>
					<text class="status-subtitle">å·²å®Œæˆ<text style="font-weight:bold;margin:0 4px;color:#333">{{ todayStats.completedCount }}</text>å•</text>
				</view>
				<view class="income-info">
					<text class="income-label">ä»Šæ—¥æ”¶å…¥</text>
					<text class="income-value">Â¥{{ todayStats.income }}</text>
				</view>
			  </view>
			  <image class="top-illustration" src="/static/delivery-scooter.png" mode="aspectFit"></image>
			  
			  <!-- è§’è‰²åˆ‡æ¢æŒ‰é’® -->
			  <view class="role-switch-absolute" @click="toggleRole">
				<text class="role-switch-text">åˆ‡æ¢ç”¨æˆ·ç‰ˆ â‡„</text>
			  </view>
			</view>

			<!-- å¿«æ·åŠŸèƒ½åŒº (2x2 Grid in White Card) -->
			<view class="white-card">
				<view class="menu-grid">
					<view class="menu-item-wrapper" @click="navigateTo('/pages/delivery/orders/list')">
						<view class="menu-card">
							<view class="menu-icon-bg bg-orange-soft">
								<text style="font-size:20px">ğŸ“‹</text>
							</view>
							<text class="menu-text">è®¢å•å¤§å…</text>
							<text class="arrow-icon">â€º</text>
						</view>
					</view>
					<view class="menu-item-wrapper" @click="navigateTo('/pages/delivery/income/index')">
						<view class="menu-card">
							<view class="menu-icon-bg bg-yellow-soft">
								<text style="font-size:20px">ğŸ’°</text>
							</view>
							<text class="menu-text">æ”¶å…¥ä¸­å¿ƒ</text>
							<text class="arrow-icon">â€º</text>
						</view>
					</view>
					<view class="menu-item-wrapper" @click="navigateTo('/pages/delivery/income/withdraw')">
						<view class="menu-card">
							<view class="menu-icon-bg bg-green-soft">
								<text style="font-size:20px">ğŸ’¸</text>
							</view>
							<text class="menu-text">æç°ç®¡ç†</text>
							<text class="arrow-icon">â€º</text>
						</view>
					</view>
					<view class="menu-item-wrapper" @click="navigateTo('/pages/delivery/orders/list?filter=today')"> 
						<view class="menu-card">
							<view class="menu-icon-bg bg-orange-soft">
								<text style="font-size:20px">ğŸ“…</text>
							</view>
							<text class="menu-text">ä»Šæ—¥è®¢å•</text>
							<text class="arrow-icon">â€º</text>
						</view>
					</view>
				</view>
			</view>

			<!-- æœåŠ¡ç®¡ç† (1x4) -->
			<view class="white-card">
				<view class="section-header">æœåŠ¡ç®¡ç†</view>
				<view class="service-grid-row">
					<view class="service-item-col" @click="navigateTo('/pages/delivery/profile/identity')">
						<view class="service-icon-box purple-bg">
							<text class="icon-text">ID</text>
						</view>
						<text class="service-name">èº«ä»½è®¤è¯</text>
					</view>
					<view class="service-item-col" @click="navigateTo('/pages/delivery/profile/index')">
						 <view class="service-icon-box yellow-bg">
							<text style="font-size:20px">â­</text>
						</view>
						<text class="service-name">æœåŠ¡è¯„çº§</text>
					</view>
					<view class="service-item-col" @click="navigateTo('/pages/user/profile/reviews')">
						 <view class="service-icon-box grey-bg">
							<text style="font-size:20px">ğŸ’¬</text>
						</view>
						<text class="service-name">æˆ‘çš„è¯„ä»·</text>
					</view>
					 <view class="service-item-col" @click="showToast('åŠŸèƒ½å¼€å‘ä¸­')">
						 <view class="service-icon-box orange-bg">
							<text style="font-size:20px">âš ï¸</text>
						</view>
						<text class="service-name">è¿è§„å¤„ç†</text>
					</view>
				</view>
			</view>

			<!-- ä»Šæ—¥è®¢å•ç»Ÿè®¡è¡Œ -->
			<view class="white-card">
				<view class="section-header">ä»Šæ—¥è®¢å•</view>
				<view class="today-orders-row">
					<view class="today-order-card pill-orange" @click="navigateTo('/pages/delivery/orders/list?status=1')">
						<text class="card-label">å¾…æ¥å•</text>
						<text class="card-count text-orange">{{ pendingOrderCount || 0 }}</text>
						<text style="color:#FF8800;opacity:0.6;font-size:12px">></text>
					</view>
					 <view class="today-order-card pill-green" @click="navigateTo('/pages/delivery/orders/list?status=2')">
						<text class="card-label">è¿›è¡Œä¸­</text>
						<text class="card-count text-green">{{ processingOrderCount || 0 }}</text>
						 <text style="color:#34C759;opacity:0.6;font-size:12px">></text>
					</view>
					 <view class="today-order-card pill-blue" @click="navigateTo('/pages/delivery/orders/history')">
						<text class="card-label">å·²å®Œæˆ</text>
						<text class="card-count text-blue">{{ todayStats.completedCount || 0 }}</text>
						 <text style="color:#007AFF;opacity:0.6;font-size:12px">></text>
					</view>
				</view>
			</view>
		</view>

		<!-- ç”¨æˆ·ç«¯è§†å›¾ (å…¨æ–°è®¾è®¡) -->
		<view v-else class="user-view">
			<!-- é¡¶éƒ¨å¯¼èˆªä¿¡æ¯åŒºåŸŸ (æ›¿ä»£åŸæœç´¢æ ) -->
			<view class="header-section" :style="{paddingTop: (statusBarHeight + 50) + 'px'}">
				<view class="nav-header">
					<view class="location-box">
						<text class="location-icon">ğŸ“</text>
						<text class="location-text">æ¸…åå¤§å­¦(ä¸œé—¨)</text>
						<text class="location-arrow">â–¼</text>
					</view>
					<view class="header-right">
						<view class="weather-box">
							<text class="weather-text">26Â°C æ™´</text>
						</view>
						<view class="role-switch-btn" @click="toggleRole">
							<text class="switch-icon">â‡„</text>
							<text class="switch-text">èº«ä»½åˆ‡æ¢</text>
						</view>
					</view>
				</view>
			</view>

			<view class="scroll-content">
				<!-- ä¼˜æƒ æ´»åŠ¨å¡ç‰‡ (ä¿æŒä¸å˜) -->
				<scroll-view class="promo-scroll" scroll-x="true" show-scrollbar="false">
					<view class="promo-container">
						<!-- å¡ç‰‡1: æ–°äººä¸“äº« -->
						<view class="promo-card card-orange">
							<view class="promo-text">
								<text class="promo-title">æ–°äººä¸“äº«</text>
								<text class="promo-sub">é¦–å•ç«‹å‡5å…ƒ</text>
							</view>
							<view class="promo-img-box">
								<text class="promo-emoji">ğŸ§§</text>
							</view>
							<view class="promo-btn">å»é¢†å–</view>
						</view>
						<!-- å¡ç‰‡2: ä¸Šé—¨æœåŠ¡ -->
						<view class="promo-card card-yellow">
							<view class="promo-text">
								<text class="promo-title">ä¸Šé—¨æœåŠ¡</text>
								<text class="promo-sub">å¤œé—´é…é€ç‰¹æƒ </text>
							</view>
							<view class="promo-img-box">
								<text class="promo-emoji">ğŸ›µ</text>
							</view>
							<view class="promo-btn">ç«‹å³ä¸‹å•</view>
						</view>
						<!-- å¡ç‰‡3: é™æ—¶å‡å… -->
						<view class="promo-card card-purple">
							<view class="promo-text">
								<text class="promo-title">é™æ—¶å‡å…</text>
								<text class="promo-sub">é…é€è´¹1å…ƒèµ·</text>
							</view>
							<view class="promo-img-box">
								<text class="promo-emoji">âš¡</text>
							</view>
							<view class="promo-btn btn-purple">æŸ¥çœ‹è¯¦æƒ…</view>
						</view>
					</view>
				</scroll-view>

				<!-- æ ¸å¿ƒæ“ä½œåŒº (ä¿ç•™ä¸‹å•å…¥å£) -->
				<view class="action-section">
					<view class="action-card pickup" @click="goToCreateOrder('pickup')">
						<view class="text-group">
							<text class="action-main-text">å¸®å¿™å–</text>
							<text class="action-sub-text">å¿«é€’/é¤é£Ÿ/æ–‡ä»¶</text>
						</view>
						<view class="action-icon-big orange">
							<text class="action-emoji">ğŸ“¦</text>
						</view>
					</view>
					<view class="action-card delivery" @click="goToCreateOrder('delivery')">
						<view class="text-group">
							<text class="action-main-text">å¸®å¿™é€</text>
							<text class="action-sub-text">é²œèŠ±/ç¤¼ç‰©/é’¥åŒ™</text>
						</view>
						<view class="action-icon-big blue">
							<text class="action-emoji">ğŸš€</text>
						</view>
					</view>
				</view>

				<!-- æ ¡å›­ç”Ÿæ´»æœåŠ¡ (éä¸‹å•ç±») -->
				<view class="core-services-section">
					<view class="section-header">
						<text class="section-title">æ ¡å›­ç”Ÿæ´»</text>
						<text class="section-more">æ›´å¤š ></text>
					</view>
					<view class="core-services">
						<view class="core-service-item" v-for="(item, index) in coreServiceList" :key="index" @click="handleServiceClick(item)">
							<view class="core-icon-box" :class="item.colorClass">
								<text class="core-emoji">{{item.icon}}</text>
							</view>
							<text class="core-name">{{item.name}}</text>
						</view>
					</view>
				</view>

				<!-- è¿›è¡Œä¸­çš„è®¢å•å¡ç‰‡ -->
				<view class="active-order-card" v-if="activeOrder" @click="goToOrderDetail">
					<view class="order-card-header">
						<view class="order-status-row">
							<text class="status-icon">ğŸ“¦</text>
							<text class="status-title">é…é€ä¸­ - {{activeOrder.orderNo}}</text>
						</view>
						<text class="history-link">è®°å½•</text>
					</view>
					
					<view class="driver-info-row">
						<view class="driver-profile">
							<view class="driver-avatar"></view>
							<view class="driver-meta">
								<text class="driver-name">æ ¡å›­é£æ¯›è…¿ âš¡</text>
								<text class="driver-dist">è·æ‚¨ 2.1km</text>
							</view>
						</view>
						<button class="rush-btn">ä¸€é”®å‚¬å•</button>
					</view>
					
					<view class="order-footer">
						<text class="order-time">{{activeOrder.time}}</text>
						<view class="detail-link">
							<text>æ›´å¤šè¯¦æƒ…</text>
							<text class="link-arrow">></text>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import commonApi from '@/api/common.js'
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				statusBarHeight: 0,
				currentRole: 'user', // 'user' æˆ– 'delivery'
				userNotice: 'ä¸çŸ¥é“åŒ…è£¹å¤§å°å¯ä»¥ä¸‹ä¸€å…ƒçš„è®¢å• éª‘æ‰‹å–',
				deliveryNotice: 'ä»Šæ—¥è®¢å•è¾ƒå¤šï¼Œè¯·åŠæ—¶æ¥å•',
				// æ ¡å›­ç”Ÿæ´»æœåŠ¡åˆ—è¡¨ (å·®å¼‚åŒ–å…¥å£)
				coreServiceList: [
					{ id: 1, name: 'äºŒæ‰‹å¸‚åœº', icon: 'â™»ï¸', colorClass: 'bg-green', url: '/pages/market/index' },
					{ id: 2, name: 'æ‰“å°æœåŠ¡', icon: 'ğŸ–¨ï¸', colorClass: 'bg-blue', url: '/pages/service/print' },
					{ id: 3, name: 'å…¼èŒå¹¿åœº', icon: 'ğŸ’¼', colorClass: 'bg-orange', url: '/pages/community/jobs' },
					{ id: 4, name: 'å¤±ç‰©æ‹›é¢†', icon: 'ğŸ“¢', colorClass: 'bg-purple', url: '/pages/community/lost' }
				],
				// æ¨¡æ‹Ÿè¿›è¡Œä¸­çš„è®¢å•
				activeOrder: {
					id: 'DD9527',
					orderNo: 'DD9...',
					status: 'delivering',
					time: '2036-12-21 20:40:56'
				},
				// Delivery Workbench Data
				isWorking: true,
				todayStats: {
					orderCount: 12,
					completedCount: 8,
					income: '86.50',
					rating: '5.0'
				},
				pendingOrderCount: 3,
				processingOrderCount: 1
			}
		},
		onLoad() {
			// è·å–çŠ¶æ€æ é«˜åº¦
			const systemInfo = uni.getSystemInfoSync();
			this.statusBarHeight = systemInfo.statusBarHeight || 0;
			
			this.loadHomeData();
			// Check storage for persisted role
			const savedRole = uni.getStorageSync('currentRole');
			if (savedRole === 'delivery') {
				this.currentRole = 'delivery';
				this.loadWorkbenchData();
			}
		},
		onShow() {
			this.loadHomeData(); 
			if (this.currentRole === 'delivery') {
				this.loadWorkbenchData();
			}
		},
		methods: {
			loadHomeData() {
				commonApi.getHomeData().then(res => {
					// ä»…æ›´æ–°é€šçŸ¥ï¼Œä¸è¦†ç›–æ–°çš„UIæ•°æ®
					if (res.userNotice) this.userNotice = res.userNotice;
					if (res.deliveryNotice) this.deliveryNotice = res.deliveryNotice;
				});
			},
			// Delivery Data Loader
			loadWorkbenchData() {
				deliveryApi.getWorkbenchData().then(res => {
					this.isWorking = res.isWorking;
					this.todayStats = res.todayStats || this.todayStats;
					this.pendingOrderCount = res.pendingOrderCount || 0;
					this.processingOrderCount = res.processingOrderCount || 0;
				}).catch(err => {
					console.error('Failed to load workbench data:', err);
				});
			},
			toggleRole() {
				this.currentRole = this.currentRole === 'user' ? 'delivery' : 'user';
				uni.setStorageSync('currentRole', this.currentRole);
				uni.showToast({
					title: `å·²åˆ‡æ¢è‡³${this.currentRole === 'user' ? 'ç”¨æˆ·' : 'éª‘æ‰‹'}æ¨¡å¼`,
					icon: 'none'
				});
				if (this.currentRole === 'delivery') {
					// Load delivery data immediately
					this.loadWorkbenchData();
				}
			},
			// Toggle work status (simplified without custom popup component, using system modal)
			toggleWorkStatus() {
				const action = this.isWorking ? 'ä¼‘æ¯' : 'æ¥å•';
				uni.showModal({
					title: 'çŠ¶æ€åˆ‡æ¢',
					content: this.isWorking ? 'åˆ‡æ¢ä¸ºä¼‘æ¯çŠ¶æ€åå°†åœæ­¢æ¥å•ï¼Œç¡®å®šä¼‘æ¯å—ï¼Ÿ' : 'åˆ‡æ¢ä¸ºæ¥å•çŠ¶æ€åå°†å¼€å§‹æ¥æ”¶è®¢å•ï¼Œç¡®å®šå¼€å·¥å—ï¼Ÿ',
					success: (res) => {
						if (res.confirm) {
							const newStatus = !this.isWorking;
							deliveryApi.toggleWorkStatus(newStatus).then(() => {
								this.isWorking = newStatus;
								uni.showToast({
									title: this.isWorking ? 'å·²å¼€å·¥' : 'å·²ä¼‘æ¯',
									icon: 'success'
								});
								this.loadWorkbenchData();
							}).catch(() => {
								uni.showToast({ title: 'æ“ä½œå¤±è´¥', icon: 'none' });
							});
						}
					}
				});
			},
			handleServiceClick(item) {
				if (item.url) {
					this.navigateTo(item.url);
				}
			},
			navigateTo(url) {
				uni.navigateTo({
					url: url,
					fail: () => {
						// Fallback for switchTab pages if navigateTo fails (common simple fix)
						uni.switchTab({
							url: url,
							fail: () => {
								uni.showToast({ title: 'åŠŸèƒ½å¼€å‘ä¸­', icon: 'none' });
							}
						});
					}
				});
			},
			goToCreateOrder(type) {
				uni.navigateTo({
					url: '/pages/user/order/create?type=' + (type || 'general')
				});
			},
			goToOrderDetail() {
				if(this.activeOrder) {
					// Mock ID for demo
					uni.navigateTo({
						url: '/pages/user/order/detail?id=1'
					});
				}
			},
			showToast(title) {
				uni.showToast({ title, icon: 'none' });
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #F8F8F8;
	}

	/* --- ç”¨æˆ·ç«¯è§†å›¾æ ·å¼ --- */
	.header-section {
		background-color: #FFFFFF;
		padding: 10px 20px 10px;
		position: sticky;
		top: 0;
		z-index: 100;
	}

	.nav-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		height: 44px;
	}

	.location-box {
		display: flex;
		align-items: center;
		background-color: #F5F5F5;
		padding: 6px 12px;
		border-radius: 20px;
	}

	.location-icon {
		font-size: 16px;
		margin-right: 4px;
	}

	.location-text {
		font-size: 14px;
		font-weight: 600;
		color: #333;
		max-width: 140px;
		overflow: hidden;
		white-space: nowrap;
		text-overflow: ellipsis;
	}

	.location-arrow {
		font-size: 10px;
		margin-left: 6px;
		color: #999;
	}

	.header-right {
		display: flex;
		align-items: center;
		gap: 12px;
	}

	.weather-box {
		font-size: 12px;
		color: #666;
	}

	.role-switch-btn {
		display: flex;
		align-items: center;
		gap: 4px;
		background-color: #FFF0EB;
		padding: 6px 12px;
		border-radius: 18px;
	}

	.switch-icon {
		font-size: 14px;
		color: #FF6B35;
		font-weight: bold;
	}

	.switch-text {
		font-size: 12px;
		color: #FF6B35;
		font-weight: 500;
	}

	.scroll-content {
		padding: 15px;
	}

	/* æ´»åŠ¨å¡ç‰‡ */
	.promo-scroll {
		width: 100%;
		white-space: nowrap;
		margin-bottom: 20px;
	}

	.promo-container {
		display: flex;
		padding-right: 15px;
	}

	.promo-card {
		width: 140px;
		height: 140px; /* è°ƒæ•´é«˜åº¦ä»¥åŒ¹é…å›¾ç‰‡ */
		border-radius: 16px;
		margin-right: 12px;
		display: inline-flex;
		flex-direction: column;
		justify-content: space-between;
		padding: 15px;
		box-sizing: border-box;
		position: relative;
		overflow: hidden;
	}

	.card-orange {
		background: linear-gradient(135deg, #FF9A9E 0%, #FECFEF 100%);
	}

	.card-yellow {
		background: linear-gradient(135deg, #F6D365 0%, #FDA085 100%);
	}

	.card-purple {
		background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
	}

	.promo-title {
		font-size: 16px;
		font-weight: bold;
		color: #FFFFFF;
		display: block;
		margin-bottom: 4px;
	}

	.promo-sub {
		font-size: 11px;
		color: rgba(255,255,255,0.9);
	}

	.promo-img-box {
		position: absolute;
		right: 10px;
		top: 40px;
		opacity: 0.8;
	}

	.promo-emoji {
		font-size: 40px;
	}

	.promo-btn {
		background-color: #FFFFFF;
		color: #FF6B35;
		font-size: 11px;
		padding: 4px 12px;
		border-radius: 12px;
		align-self: flex-start;
		font-weight: 500;
	}
	
	.promo-btn.btn-purple {
		color: #9F44D3;
	}

	/* æ“ä½œåŒºåŸŸ - æ ·å¼å¢å¼º */
	.action-section {
		display: flex;
		justify-content: space-between;
		margin-bottom: 24px;
	}

	.action-card {
		width: 48%;
		height: 90px;
		background-color: #FFFFFF;
		padding: 15px;
		border-radius: 16px;
		display: flex;
		align-items: center;
		justify-content: space-between;
		box-shadow: 0 4px 16px rgba(0,0,0,0.04);
		position: relative;
		overflow: hidden;
	}
	
	.action-card.pickup {
		background: linear-gradient(135deg, #FFFFFF 0%, #FFF7F2 100%);
		border: 1px solid rgba(255, 237, 230, 0.5);
	}
	
	.action-card.delivery {
		background: linear-gradient(135deg, #FFFFFF 0%, #F0F9FF 100%);
		border: 1px solid rgba(230, 247, 255, 0.5);
	}

	.text-group {
		z-index: 2;
	}

	.action-main-text {
		display: block;
		font-size: 18px;
		font-weight: bold;
		color: #333;
		margin-bottom: 4px;
	}

	.action-sub-text {
		font-size: 12px;
		color: #999;
	}

	.action-icon-big {
		width: 44px;
		height: 44px;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 2;
	}

	.action-icon-big.orange {
		background-color: #FFF0EB;
	}

	.action-icon-big.blue {
		background-color: #E6F7FF;
	}

	.action-emoji {
		font-size: 24px;
	}

	/* æ ¡å›­ç”Ÿæ´»æœåŠ¡ */
	.core-services-section {
		background-color: #FFFFFF;
		border-radius: 16px;
		padding: 20px;
		margin-bottom: 20px;
		box-shadow: 0 2px 10px rgba(0,0,0,0.02);
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 15px;
	}

	.section-title {
		font-size: 16px;
		font-weight: bold;
		color: #333;
	}

	.section-more {
		font-size: 12px;
		color: #999;
	}

	.core-services {
		display: flex;
		justify-content: space-between;
	}

	.core-service-item {
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.core-icon-box {
		width: 48px;
		height: 48px;
		border-radius: 14px;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 8px;
		transition: transform 0.2s;
	}

	/* ä¸åŒé¢œè‰²çš„æœåŠ¡å›¾æ ‡èƒŒæ™¯ */
	.bg-green { background-color: #F6FFED; }
	.bg-blue { background-color: #E6F7FF; }
	.bg-orange { background-color: #FFF7E6; }
	.bg-purple { background-color: #F9F0FF; }

	.core-emoji {
		font-size: 24px;
	}

	.core-name {
		font-size: 12px;
		color: #666;
		font-weight: 500;
	}

	/* è®¢å•å¡ç‰‡ */
	.active-order-card {
		background-color: #FFFFFF;
		border-radius: 16px;
		padding: 20px;
		box-shadow: 0 4px 16px rgba(0,0,0,0.05);
	}

	.order-card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 15px;
	}

	.order-status-row {
		display: flex;
		align-items: center;
	}

	.status-icon {
		margin-right: 8px;
		font-size: 18px;
	}

	.status-title {
		font-size: 15px;
		font-weight: 600;
		color: #333;
	}

	.history-link {
		font-size: 12px;
		color: #999;
	}

	.driver-info-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 15px;
		background-color: #F9F9F9;
		padding: 12px;
		border-radius: 12px;
	}

	.driver-profile {
		display: flex;
		align-items: center;
	}

	.driver-avatar {
		width: 36px;
		height: 36px;
		border-radius: 50%;
		background: linear-gradient(135deg, #FF9A9E 0%, #FECFEF 100%);
		margin-right: 10px;
	}

	.driver-meta {
		display: flex;
		flex-direction: column;
	}

	.driver-name {
		font-size: 14px;
		font-weight: 600;
		color: #333;
	}

	.driver-dist {
		font-size: 11px;
		color: #999;
		margin-top: 2px;
	}

	.rush-btn {
		background: linear-gradient(90deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 12px;
		padding: 0 16px;
		height: 30px;
		line-height: 30px;
		border-radius: 15px;
		margin: 0;
	}

	.order-footer {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding-top: 5px;
	}

	.order-time {
		font-size: 12px;
		color: #999;
	}

	.detail-link {
		font-size: 12px;
		color: #666;
		display: flex;
		align-items: center;
	}

	.link-arrow {
		margin-left: 2px;
		color: #999;
	}

	/* --- éª‘æ‰‹ç«¯æ ·å¼ (å…¨æ–°è®¾è®¡) --- */
	.delivery-view {
		min-height: 100vh;
		background-color: #F6F6F6;
		padding-bottom: 20px;
	}
	
	.arrow-icon {
		color: #CCC;
		font-size: 24px;
		margin-left: auto;
		line-height: 1;
		font-family: Arial, sans-serif;
	}
	
	.emoji-icon {
		font-size: 20px;
		line-height: 1;
		display: block;
	}
	
	/* é€šç”¨ç™½å¡ç‰‡å®¹å™¨ */
	.white-card {
		background-color: #FFFFFF;
		border-radius: 16px;
		margin: 0 12px 12px;
		padding: 16px;
		box-sizing: border-box;
		box-shadow: 0 1px 2px rgba(0,0,0,0.02);
	}
	
	/* é¡¶éƒ¨æ•°æ®å¡ç‰‡ */
	.top-card {
		background: linear-gradient(135deg, #FFF6F0 0%, #FFFBF5 100%);
		border-radius: 16px;
		padding: 24px 20px;
		margin: 12px 12px 12px;
		position: relative;
		height: 140px;
		box-sizing: border-box;
	}

	.status-header {
		display: flex;
		align-items: center;
		margin-bottom: 12px;
	}

	.status-dot {
		width: 8px;
		height: 8px;
		background-color: #999;
		border-radius: 50%;
		margin-right: 8px;
	}
	
	.status-dot.active {
		background-color: #00C853;
		box-shadow: 0 0 4px #00C853;
	}

	.status-title {
		font-size: 18px;
		font-weight: 600;
		color: #333;
		margin-right: 6px;
	}

	.separator {
		margin: 0 6px;
		color: #999;
		font-size: 14px;
	}

	.status-subtitle {
		font-size: 15px;
		color: #555;
	}

	.income-info {
		display: flex;
		flex-direction: column;
		margin-top: 10px;
	}

	.income-label {
		font-size: 13px;
		color: #666;
		margin-bottom: 2px;
	}

	.income-value {
		font-size: 32px;
		font-weight: 700;
		color: #FF6B35;
		font-family: DIN, sans-serif;
		line-height: 1.2;
	}

	.top-illustration {
		position: absolute;
		right: 12px;
		bottom: 1px;
		width: 130px;
		height: 90px;
		z-index: 1;
	}
	
	.role-switch-absolute {
		position: absolute;
		right: 12px;
		top: 12px;
		background-color: rgba(255, 255, 255, 0.9);
		padding: 4px 10px;
		border-radius: 12px;
		z-index: 2;
	}
	
	.role-switch-text {
		font-size: 10px;
		color: #007AFF;
		font-weight: 500;
	}

	/* èœå•ç½‘æ ¼ (2x2) */
	.menu-grid {
		display: flex;
		flex-wrap: wrap;
		gap: 12px;
	}

	.menu-item-wrapper {
		width: calc(50% - 6px); /* Perfect half width minus gap */
		margin-bottom: 0;
	}
	
	.menu-card {
		background-color: #F8F8F8;
		border-radius: 12px;
		padding: 12px;
		display: flex;
		align-items: center;
		height: 70px;
		box-sizing: border-box;
		width: 100%;
	}

	.menu-icon-bg {
		width: 40px;
		height: 40px;
		border-radius: 10px;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 10px;
		flex-shrink: 0;
	}
	
	.bg-orange-soft { background-color: #FFF0E0; }
	.bg-yellow-soft { background-color: #FFF8E1; }
	.bg-green-soft { background-color: #E8F5E9; }

	.menu-text {
		font-size: 15px;
		font-weight: 500;
		color: #333;
		flex: 1;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}
	
	.arrow {
		margin-left: 4px;
	}

	/* Section Headers */
	.section-header {
		font-size: 14px;
		font-weight: 500;
		color: #333;
		margin-bottom: 16px;
	}

	/* Service Grid */
	.service-grid-row {
		display: flex;
		justify-content: space-between;
		padding: 0 10px;
	}

	.service-item-col {
		display: flex;
		flex-direction: column;
		align-items: center;
		width: 20%;
	}

	.service-icon-box {
		width: 48px;
		height: 48px;
		border-radius: 14px;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 8px;
	}
	
	.purple-bg { background-color: #F3E5F5; }
	.yellow-bg { background-color: #FFF8E1; }
	.grey-bg { background-color: #F5F5F5; }
	.orange-bg { background-color: #FFF3E0; }

	.icon-text {
		font-size: 16px;
		font-weight: 700;
		color: #AB47BC; /* Purple */
	}

	.service-name {
		font-size: 12px;
		color: #333;
	}

	/* Today Orders Row */
	.today-orders-row {
		display: flex;
		gap: 12px;
	}

	.today-order-card {
		flex: 1;
		height: 50px;
		border-radius: 8px;
		padding: 0 16px;
		display: flex;
		align-items: center;
		justify-content: space-between;
	}
	
	.pill-orange { background-color: #FFF5EC; }
	.pill-green { background-color: #F0F9EB; }
	.pill-blue { background-color: #F0F7FF; }

	.card-label {
		font-size: 14px;
		color: #333;
	}

	.card-count {
		font-size: 18px;
		font-weight: 600;
		margin-left: auto;
		margin-right: 8px;
	}

	.text-orange { color: #FF6B35; }
	.text-green { color: #52C41A; }
	.text-blue { color: #1890FF; }
	.mini-arrow { opacity: 0.3; }
</style>
, *cascade08,= *cascade08=I*cascade08IJ *cascade08JW *cascade08W” *cascade08”³*cascade08³¸ *cascade08¸Á *cascade08ÁÂ*cascade08ÂÃ *cascade08ÃÄ*cascade08ÄÆ *cascade08ÆÇ*cascade08ÇÒ *cascade08ÒÓ*cascade08ÓÔ *cascade08ÔÖ*cascade08Öİ *cascade08İŞ*cascade08Şğ *cascade08ğö*cascade08ö *cascade08ƒ*cascade08ƒ *cascade08’*cascade08’“ *cascade08“–*cascade08–— *cascade08—™*cascade08™š *cascade08šœ*cascade08œ *cascade08¨*cascade08¨© *cascade08©­*cascade08­® *cascade08®µ*cascade08µ¶ *cascade08¶¸*cascade08¸¾ *cascade08¾¿*cascade08¿Ì *cascade08ÌÎ*cascade08ÎÏ *cascade08ÏÕ*cascade08ÕÖ *cascade08ÖØ*cascade08ØÙ *cascade08Ùô*cascade08ôõ *cascade08õü*cascade08üı *cascade08ıŠ*cascade08Š‹ *cascade08‹™*cascade08™› *cascade08›¢*cascade08¢£ *cascade08£µ *cascade08µ·*cascade08·¸ *cascade08¸»*cascade08»Á *cascade08ÁÅ*cascade08ÅÆ *cascade08Æ‰*cascade08‰Š *cascade08Š¯*cascade08¯° *cascade08°À*cascade08ÀÂ *cascade08ÂÄ*cascade08ÄÇ *cascade08ÇĞ *cascade08ĞÕ*cascade08ÕÖ *cascade08Ö‡*cascade08‡¦ *cascade08¦­*cascade08­° *cascade08°Ä *cascade08ÄÕ *cascade08ÕÖ*cascade08Ö× *cascade08×ğ*cascade08ğñ *cascade08ñş*cascade08şÿ *cascade08ÿ¤*cascade08¤¥ *cascade08¥¯*cascade08¯° *cascade08°Ç*cascade08ÇÈ *cascade08ÈÒ*cascade08ÒÓ *cascade08ÓÖ*cascade08ÖÜ *cascade08Üä*cascade08äå *cascade08åæ*cascade08æé*cascade08éê *cascade08êë*cascade08ëï *cascade08ïü*cascade08ü„ *cascade08„*cascade08 *cascade08’*cascade08’“ *cascade08“¥*cascade08¥¦ *cascade08¦¨*cascade08¨© *cascade08©«*cascade08«¬ *cascade08¬±*cascade08±² *cascade08²¸*cascade08¸¹ *cascade08¹»*cascade08»½ *cascade08½Ì*cascade08ÌÍ *cascade08Íö *cascade08öö*cascade08ö€ *cascade08€ *cascade08‚*cascade08‚ƒ *cascade08ƒŒ*cascade08Œ *cascade08 *cascade08 · *cascade08·¼ *cascade08¼È *cascade08ÈÍ *cascade08ÍÓ*cascade08ÓÚ *cascade08Úæ*cascade08æé *cascade08éí*cascade08íõ *cascade08õö*cascade08öø *cascade08ø‚	*cascade08‚	…	 *cascade08…		*cascade08	’	 *cascade08’	ª	 *cascade08ª	½	*cascade08½	Ó	 *cascade08Ó	×	*cascade08×	Ù	 *cascade08Ù	Û	*cascade08Û	ç	 *cascade08ç	è	 *cascade08è	é	*cascade08é	ê	 *cascade08ê	ñ	 *cascade08ñ	ö	*cascade08ö	÷	*cascade08÷	ø	 *cascade08ø	ú	*cascade08ú	‰
 *cascade08‰
Š
 *cascade08Š

*cascade08
‘
 *cascade08‘
“
*cascade08“
”
 *cascade08”
›
*cascade08›
œ
 *cascade08œ
Ÿ
*cascade08Ÿ
 
*cascade08 
®
*cascade08®
¯
 *cascade08¯
ß
*cascade08ß
à
 *cascade08à
í
*cascade08í
î
 *cascade08î
*cascade08’ *cascade08’“ *cascade08“•*cascade08•– *cascade08–™*cascade08™  *cascade08 £*cascade08£¤ *cascade08¤¦ *cascade08¦§ *cascade08§¨*cascade08¨° *cascade08°µ*cascade08µ¸ *cascade08¸¹*cascade08¹¼ *cascade08¼¿*cascade08¿À *cascade08ÀÁ*cascade08ÁÅ *cascade08ÅÆ*cascade08ÆÇ *cascade08ÇÈ*cascade08ÈÊ*cascade08ÊÌ *cascade08ÌĞ*cascade08ĞÒ *cascade08ÒÖ*cascade08ÖŞ *cascade08Şß*cascade08ßç *cascade08çè*cascade08è’ *cascade08’˜ *cascade08˜š *cascade08š›*cascade08›  *cascade08 ¡*cascade08¡¢ *cascade08¢¤ *cascade08¤¥*cascade08¥§ *cascade08§¨*cascade08¨© *cascade08©¬*cascade08¬® *cascade08®¯*cascade08¯° *cascade08°± *cascade08±´*cascade08´µ *cascade08µ·*cascade08·¸ *cascade08¸º *cascade08º½*cascade08½¿ *cascade08¿Ã*cascade08ÃÊ *cascade08ÊË*cascade08ËÌ *cascade08ÌÑ *cascade08ÑÓ *cascade08ÓÙ *cascade08Ùæ*cascade08æò *cascade08òõ*cascade08õö *cascade08ö÷ *cascade08÷ş*cascade08şÿ *cascade08ÿ‚*cascade08‚ *cascade08Ÿ *cascade08Ÿ¥*cascade08¥§ *cascade08§Ñ*cascade08ÑÒ *cascade08Òò*cascade08ò÷ *cascade08÷ù*cascade08ùú *cascade08úû*cascade08ûü *cascade08üÿ*cascade08ÿ€ *cascade08€ƒ*cascade08ƒ„ *cascade08„ˆ*cascade08ˆ‹ *cascade08‹Œ*cascade08Œ” *cascade08”˜*cascade08˜™ *cascade08™š*cascade08šœ *cascade08œ*cascade08  *cascade08 £*cascade08£¤ *cascade08¤¥*cascade08¥© *cascade08©ª*cascade08ª« *cascade08«¬*cascade08¬®*cascade08®° *cascade08°´*cascade08´¶ *cascade08¶º*cascade08ºÂ *cascade08ÂÃ*cascade08ÃÅ *cascade08ÅË *cascade08ËÌ*cascade08ÌÍ*cascade08ÍÑ *cascade08ÑÓ *cascade08Ó÷*cascade08÷ø *cascade08ø„ *cascade08„…*cascade08…ˆ *cascade08ˆ‰*cascade08‰‹ *cascade08‹Œ*cascade08Œ *cascade08*cascade08’ *cascade08’“*cascade08“” *cascade08”• *cascade08•˜*cascade08˜™ *cascade08™›*cascade08›œ *cascade08œ *cascade08*cascade08¡*cascade08¡£ *cascade08£§*cascade08§­ *cascade08­®*cascade08®¯*cascade08¯· *cascade08·¸*cascade08¸¹*cascade08¹Ä *cascade08ÄÅ*cascade08ÅÈ *cascade08ÈÛ *cascade08ÛÜ *cascade08Üİ*cascade08İß *cascade08ßà *cascade08àâ*cascade08âã *cascade08ãæ*cascade08æì *cascade08ìî *cascade08îñ*cascade08ñò *cascade08ò÷*cascade08÷ù *cascade08ù*cascade08 *cascade08–*cascade08–— *cascade08—*cascade08¡ *cascade08¡¢*cascade08¢¦ *cascade08¦§*cascade08§´ *cascade08´¶*cascade08¶· *cascade08·¹*cascade08¹Ù*cascade08ÙÛ *cascade08ÛŞ *cascade08Şà*cascade08àá *cascade08áä*cascade08äé *cascade08éê *cascade08êî*cascade08îñ *cascade08ñò*cascade08òú *cascade08úş*cascade08şÿ *cascade08ÿ€*cascade08€‚ *cascade08‚ƒ*cascade08ƒ† *cascade08†‰*cascade08‰Š *cascade08Š‹*cascade08‹ *cascade08*cascade08‘ *cascade08‘’*cascade08’”*cascade08”– *cascade08–š*cascade08šœ *cascade08œ *cascade08 ¡ *cascade08¡¢ *cascade08¢£*cascade08£²*cascade08²µ *cascade08µ· *cascade08·¸*cascade08¸Å *cascade08ÅÇ*cascade08ÇÈ *cascade08Èê *cascade08êë*cascade08ëì *cascade08ìí *cascade08íî *cascade08îï*cascade08ïñ *cascade08ñò*cascade08òó *cascade08óö*cascade08öø *cascade08øù*cascade08ùú *cascade08úû *cascade08ûş*cascade08şÿ *cascade08ÿ*cascade08‚ *cascade08‚„ *cascade08„‡*cascade08‡‰ *cascade08‰*cascade08 *cascade08”*cascade08”¢*cascade08¢¤ *cascade08¤´ *cascade08´´*cascade08´Á *cascade08ÁÈ*cascade08ÈÉ *cascade08ÉÌ*cascade08Ìİ *cascade08İß *cascade08ßı*cascade08ış *cascade08ş*cascade08 *cascade08*cascade08‘ *cascade08‘’*cascade08’”*cascade08”˜ *cascade08˜š*cascade08š› *cascade08›œ*cascade08œ *cascade08¤ *cascade08¤¦*cascade08¦§ *cascade08§© *cascade08©É*cascade08ÉË *cascade08ËÌ *cascade08ÌÎ *cascade08ÎĞ*cascade08ĞÑ *cascade08ÑÔ*cascade08ÔÛ *cascade08Ûß*cascade08ßâ *cascade08âã*cascade08ãë *cascade08ëğ*cascade08ğñ *cascade08ñò *cascade08òó *cascade08óô*cascade08ô÷ *cascade08÷ù*cascade08ùú *cascade08úü*cascade08üı *cascade08ış *cascade08ş€ *cascade08€*cascade08‚ *cascade08‚ƒ*cascade08ƒ…*cascade08…‡ *cascade08‡‹*cascade08‹ *cascade08‘*cascade08‘“ *cascade08“”*cascade08” *cascade08Ÿ *cascade08Ÿ¨ *cascade08¨©*cascade08©º *cascade08º» *cascade08»Á *cascade08ÁÛ *cascade08ÛÜ*cascade08ÜŞ *cascade08Şß *cascade08ßà*cascade08àâ *cascade08âã*cascade08ãä *cascade08äç*cascade08çé *cascade08éê*cascade08êë *cascade08ëì *cascade08ìï*cascade08ïğ *cascade08ğò*cascade08òó *cascade08óô *cascade08ôõ*cascade08õø*cascade08øú *cascade08úş*cascade08şŒ*cascade08Œ— *cascade08—˜ *cascade08˜ª*cascade08ª¬ *cascade08¬®*cascade08®¯ *cascade08¯Ê*cascade08ÊË *cascade08Ëâ *cascade08âæ*cascade08æç *cascade08çë *cascade08ëì*cascade08ìí *cascade08íï *cascade08ïô *cascade08ô*cascade08¥ *cascade08¥µ *cascade08µ¶*cascade08¶¸ *cascade08¸Á*cascade08ÁÅ*cascade08ÅÈ *cascade08ÈÉ*cascade08ÉÓ *cascade08Ó¤*cascade08¤«*cascade08«±*cascade08±¸ *cascade08¸Á *cascade08ÁÎ*cascade08ÎÏ *cascade08ÏÒ*cascade08ÒÓ *cascade08ÓÔ*cascade08ÔÛ *cascade08Ûç*cascade08çê *cascade08êî*cascade08îğ *cascade08ğ—*cascade08—˜ *cascade08˜£*cascade08£¤ *cascade08¤§*cascade08§¨ *cascade08¨¼*cascade08¼¾ *cascade08¾Ø*cascade08ØÙ *cascade08Ùä*cascade08äå *cascade08åú*cascade08úû *cascade08û*cascade08’ *cascade08’” *cascade08”• *cascade08•½*cascade08½Ã *cascade08Ãá *cascade08áæ*cascade08æè *cascade08èé *cascade08éê*cascade08êí *cascade08íğ*cascade08ğò *cascade08òö *cascade08ö÷*cascade08÷ù *cascade08ùû*cascade08ûı *cascade08ı€*cascade08€‚ *cascade08‚†*cascade08†‡ *cascade08‡ *cascade08’*cascade08’“ *cascade08“§*cascade08§© *cascade08©­*cascade08­® *cascade08®±*cascade08±² *cascade08²Æ*cascade08ÆÈ *cascade08ÈÊ*cascade08ÊÎ *cascade08ÎØ*cascade08ØÛ *cascade08Ûü*cascade08ü„ *cascade08„’*cascade08’“ *cascade08“¡*cascade08¡£ *cascade08£Å*cascade08ÅË *cascade08Ëç *cascade08çë*cascade08ëì *cascade08ìí*cascade08íï *cascade08ïğ*cascade08ğó *cascade08óö*cascade08ö÷ *cascade08÷ø*cascade08øù *cascade08ùú *cascade08úü *cascade08üı*cascade08ıÿ *cascade08ÿ*cascade08ƒ *cascade08ƒ‡*cascade08‡‰ *cascade08‰*cascade08˜ *cascade08˜™ *cascade08™¤*cascade08¤¥ *cascade08¥¦ *cascade08¦º*cascade08º» *cascade08»¼*cascade08¼½ *cascade08½Ñ*cascade08Ñ×*cascade08×İ*cascade08İß *cascade08ßà*cascade08àä *cascade08äå*cascade08åò *cascade08òô*cascade08ôõ *cascade08õ÷*cascade08÷û *cascade08ûÿ*cascade08ÿ *cascade08¨*cascade08¨« *cascade08«¬*cascade08¬± *cascade08±²*cascade08²³ *cascade08³µ*cascade08µ¶ *cascade08¶·*cascade08·¿ *cascade08¿Á*cascade08ÁÂ *cascade08ÂÄ*cascade08ÄÇ *cascade08ÇÕ*cascade08ÕÖ *cascade08ÖÙ*cascade08ÙÛ *cascade08Ûä *cascade08äè*cascade08èé *cascade08éê*cascade08êë *cascade08ëì *cascade08ìí*cascade08íî *cascade08îò *cascade08òô*cascade08ôõ *cascade08õù *cascade08ùú*cascade08úü *cascade08üş*cascade08ş€ *cascade08€†*cascade08†ˆ *cascade08ˆŒ*cascade08Œ¤*cascade08¤¥ *cascade08¥§*cascade08§¨ *cascade08¨­*cascade08­® *cascade08®¯*cascade08¯² *cascade08²½ *cascade08½É*cascade08Éí *cascade08íš*cascade08š¨ *cascade08¨¬*cascade08¬­ *cascade08­¯ *cascade08¯± *cascade08±²*cascade08²É *cascade08ÉÊ *cascade08ÊË*cascade08ËÌ *cascade08ÌÍ*cascade08ÍÎ *cascade08ÎÒ*cascade08ÒÔ *cascade08Ôä*cascade08äæ*cascade08æô*cascade08ôõ *cascade08õ„ *cascade08„ …  *cascade08… † *cascade08† ‡ *cascade08‡ ‹ *cascade08‹ ”  *cascade08”   *cascade08  ¡  *cascade08¡ © *cascade08© ª  *cascade08ª ±  *cascade08± µ *cascade08µ ¼  *cascade08¼ ½ *cascade08½ ¾  *cascade08¾ ú *cascade08ú !*cascade08!‡!*cascade08‡!! *cascade08!•!*cascade08•!–! *cascade08–!¥!*cascade08¥!¦! *cascade08¦!¨!*cascade08¨!©! *cascade08©!º!*cascade08º!»! *cascade08»!À!*cascade08À!Á! *cascade08Á!Ã!*cascade08Ã!Ä! *cascade08Ä!Ê!*cascade08Ê!Ë! *cascade08Ë!Í!*cascade08Í!Î! *cascade08Î!İ!*cascade08İ!Ş! *cascade08Ş!ô!*cascade08ô!ö! *cascade08ö!ù!*cascade08ù!€" *cascade08€"" *cascade08"ƒ" *cascade08ƒ"„"*cascade08„"…" *cascade08…"‡" *cascade08‡"Š"*cascade08Š"‹" *cascade08‹"’" *cascade08’"“"*cascade08“"š" *cascade08š""*cascade08"" *cascade08"Ÿ"*cascade08Ÿ" " *cascade08 "©"*cascade08©"ª" *cascade08ª"«"*cascade08«"¬" *cascade08¬"µ"*cascade08µ"¶" *cascade08¶"·"*cascade08·"º" *cascade08º"¾"*cascade08¾"É" *cascade08É"Ê" *cascade08Ê"Ò"*cascade08Ò"Ó" *cascade08Ó"Õ"*cascade08Õ"Ö" *cascade08Ö"ğ"*cascade08ğ"ñ" *cascade08ñ"õ"*cascade08õ"û" *cascade08û"‹#*cascade08‹#Œ# *cascade08Œ##*cascade08## *cascade08#™#*cascade08™## *cascade08#Ÿ# *cascade08Ÿ# # *cascade08 #¤#*cascade08¤#¦# *cascade08¦#©#*cascade08©#ª# *cascade08ª#­#*cascade08­#®# *cascade08®#¯# *cascade08¯#·#*cascade08·#¸# *cascade08¸#Å#*cascade08Å#Æ# *cascade08Æ#é#*cascade08é#ğ# *cascade08ğ#ò#*cascade08ò#ó# *cascade08ó#û#*cascade08û#ı# *cascade08ı#$*cascade08$Ÿ$ *cascade08Ÿ$ $ *cascade08 $£$*cascade08£$¥$ *cascade08¥$·$*cascade08·$¸$ *cascade08¸$º$*cascade08º$Á$ *cascade08Á$Å$ *cascade08Å$Æ$*cascade08Æ$É$ *cascade08É$Ì$*cascade08Ì$Ô$ *cascade08Ô$Õ$*cascade08Õ$Ü$ *cascade08Ü$ß$*cascade08ß$à$ *cascade08à$á$*cascade08á$â$ *cascade08â$ë$*cascade08ë$ì$ *cascade08ì$í$*cascade08í$î$ *cascade08î$÷$*cascade08÷$ø$ *cascade08ø$ù$*cascade08ù$ü$ *cascade08ü$€%*cascade08€% % *cascade08 %¢% *cascade08¢%¥%*cascade08¥%¦% *cascade08¦%ª%*cascade08ª%«% *cascade08«%³% *cascade08³%·%*cascade08·%¹% *cascade08¹%º% *cascade08º%»%*cascade08»%¼% *cascade08¼%¿% *cascade08¿%Ä% *cascade08Ä%Ğ%*cascade08Ğ%Ñ% *cascade08Ñ%Ü%*cascade08Ü%İ% *cascade08İ%å%*cascade08å%æ% *cascade08æ%ñ%*cascade08ñ%ò% *cascade08ò%ó% *cascade08ó%ô%*cascade08ô%õ% *cascade08õ%ö%*cascade08ö%û% *cascade08û%£&*cascade08£&¤& *cascade08¤&«&*cascade08«&¬&*cascade08¬&­& *cascade08­&®& *cascade08®&À&*cascade08À&Á& *cascade08Á&Ô&*cascade08Ô&Õ& *cascade08Õ&Ş&*cascade08Ş&ß& *cascade08ß&á&*cascade08á&â& *cascade08â&ğ&*cascade08ğ&ò& *cascade08ò&ù&*cascade08ù&ÿ& *cascade08ÿ&'*cascade08'‚' *cascade08‚'ƒ' *cascade08ƒ'„' *cascade08„'…'*cascade08…'†' *cascade08†'ˆ' *cascade08ˆ'‹'*cascade08‹'“' *cascade08“'”'*cascade08”'›' *cascade08›''*cascade08'Ÿ' *cascade08Ÿ' '*cascade08 '¡' *cascade08¡'ª'*cascade08ª'«' *cascade08«'¬'*cascade08¬'­' *cascade08­'¶'*cascade08¶'·' *cascade08·'¸'*cascade08¸'»' *cascade08»'¿'*cascade08¿'Ì' *cascade08Ì'¥( *cascade08¥(¦( *cascade08¦(§(*cascade08§(©( *cascade08©(®(*cascade08®(¯( *cascade08¯(°(*cascade08°(´( *cascade08´(Ã(*cascade08Ã(Ä( *cascade08Ä(Ê( *cascade08Ê(ç(*cascade08ç(ğ( *cascade08ğ(ñ(*cascade08ñ(ò( *cascade08ò(•)*cascade08•)—) *cascade08—)«) *cascade08«)¬)*cascade08¬)») *cascade08»)¾) *cascade08¾)¿)*cascade08¿)À) *cascade08À)Á) *cascade08Á)Ã) *cascade08Ã)Å) *cascade08Å)Ç)*cascade08Ç)É) *cascade08É)İ) *cascade08İ)Ş)*cascade08Ş)ß) *cascade08ß)á)*cascade08á)â) *cascade08â)ã)*cascade08ã)ä) *cascade08ä)å)*cascade08å)ï) *cascade08ï)ğ) *cascade08ğ)ò)*cascade08ò)ó) *cascade08ó)ü) *cascade08ü)ÿ)*cascade08ÿ)€* *cascade08€*„**cascade08„*†* *cascade08†*ˆ**cascade08ˆ*‰* *cascade08‰*‹* *cascade08‹*Œ**cascade08Œ** *cascade08*¡**cascade08¡*¢* *cascade08¢*¦**cascade08¦*ª* *cascade08ª*«* *cascade08«*­* *cascade08­*±**cascade08±*À* *cascade08À*Ã**cascade08Ã*Ì* *cascade08Ì*Ï**cascade08Ï*Ğ**cascade08Ğ*Ñ**cascade08Ñ*Ò* *cascade08Ò*Ó**cascade08Ó*Ô* *cascade08Ô*Ø**cascade08Ø*Ù* *cascade08Ù*Ú* *cascade08Ú*‚+*cascade08‚+ƒ+ *cascade08ƒ+„+*cascade08„+…+ *cascade08…+†+ *cascade08†+Œ+*cascade08Œ++ *cascade08++*cascade08+‘+ *cascade08‘+•+*cascade08•+–+ *cascade08–+˜+*cascade08˜+™+ *cascade08™++*cascade08+Ÿ+ *cascade08Ÿ+¼+*cascade08¼+½+ *cascade08½+Ã+*cascade08Ã+Ä+ *cascade08Ä+Ç+*cascade08Ç+È+ *cascade08È+Ì+*cascade08Ì+Í+ *cascade08Í+â+*cascade08â+ã+ *cascade08ã+è+*cascade08è+é+ *cascade08é+î+*cascade08î+ï+ *cascade08ï+ı+*cascade08ı+ş+ *cascade08ş+€,*cascade08€,, *cascade08,‚, *cascade08‚,ƒ, *cascade08ƒ,†,*cascade08†,ˆ, *cascade08ˆ,‰,*cascade08‰,Œ, *cascade08Œ,,*cascade08,, *cascade08,, *cascade08,‘,*cascade08‘,’, *cascade08’,”,*cascade08”,•, *cascade08•,›,*cascade08›,œ, *cascade08œ, ,*cascade08 ,¡, *cascade08¡,³,*cascade08³,È, *cascade08È,Ì,*cascade08Ì,Í, *cascade08Í,Ï,*cascade08Ï,Ğ, *cascade08Ğ,Ñ,*cascade08Ñ,Ò, *cascade08Ò,Ö,*cascade08Ö,á, *cascade08á,â, *cascade08â,ç,*cascade08ç,ë, *cascade08ë,ú,*cascade08ú,û, *cascade08û,€-*cascade08€-- *cascade08-‚-*cascade08‚-„-*cascade08„-…- *cascade08…-ˆ-*cascade08ˆ-•- *cascade08•-–- *cascade08–-™-*cascade08™-¡-*cascade08¡-¢- *cascade08¢-¦-*cascade08¦-§- *cascade08§-Á-*cascade08Á-Ç- *cascade08Ç-Í-*cascade08Í-Õ- *cascade08Õ-×- *cascade08×-Ù-*cascade08Ù-Ú- *cascade08Ú-Û-*cascade08Û-İ- *cascade08İ-Ş-*cascade08Ş-ï- *cascade08ï-†.*cascade08†.’. *cascade08’.›.*cascade08›.œ. *cascade08œ..*cascade08.Ÿ. *cascade08Ÿ.À. *cascade08À.Ì.*cascade08Ì.à. *cascade08à.á. *cascade08á.ë.*cascade08ë.ì. *cascade08ì.ï.*cascade08ï.ğ. *cascade08ğ.ò.*cascade08ò.ó. *cascade08ó.§/*cascade08§/¨/ *cascade08¨/»/*cascade08»/¼/ *cascade08¼/Á/*cascade08Á/É/ *cascade08É/ï/*cascade08ï/ü/ *cascade08ü/ƒ0*cascade08ƒ0„0 *cascade08„0Š0*cascade08Š0‹0 *cascade08‹00*cascade080›0 *cascade08›0¾0*cascade08¾0Ë0 *cascade08Ë0‰1*cascade08‰1Š1 *cascade08Š1Â1*cascade08Â1Ã1 *cascade08Ã1Ï1*cascade08Ï1Ğ1 *cascade08Ğ1á1*cascade08á1â1 *cascade08â1ñ1*cascade08ñ1ò1 *cascade08ò1ÿ1*cascade08ÿ1ƒ2 *cascade08ƒ2±2*cascade08±2³2 *cascade08³2ƒ3*cascade08ƒ3„3 *cascade08„3‹3*cascade08‹3Œ3 *cascade08Œ3’3*cascade08’3“3 *cascade08“3›3*cascade08›3œ3 *cascade08œ33*cascade083Ÿ3 *cascade08Ÿ3­3*cascade08­3®3 *cascade08®3¯3*cascade08¯3°3 *cascade08°3µ3*cascade08µ3¶3 *cascade08¶3Ñ3*cascade08Ñ3Ò3 *cascade08Ò3Õ3*cascade08Õ3Ö3 *cascade08Ö3ã3*cascade08ã3ä3 *cascade08ä3ò3*cascade08ò3ú3 *cascade08ú3ü3*cascade08ü34 *cascade084—4*cascade08—4˜4 *cascade08˜4Ò4*cascade08Ò4Ó4 *cascade08Ó4ß4*cascade08ß4á4 *cascade08á4ğ4*cascade08ğ4ñ4 *cascade08ñ4÷4*cascade08÷4ø4 *cascade08ø4ı4*cascade08ı4ş4 *cascade08ş4‡5*cascade08‡5‰5 *cascade08‰55*cascade085š5 *cascade08š5œ5*cascade08œ5¤5 *cascade08¤5¦5*cascade08¦5¸5 *cascade08¸5¹5*cascade08¹5º5 *cascade08º5–6*cascade08–6—6 *cascade08—6Ÿ6*cascade08Ÿ6 6 *cascade08 6¦6*cascade08¦6§6 *cascade08§6²6*cascade08²6¶6 *cascade08¶6·6*cascade08·6Ê6 *cascade08Ê6Ë6*cascade08Ë6Ì6 *cascade08Ì6Ï6*cascade08Ï6Ğ6 *cascade08Ğ6æ6*cascade08æ6è6 *cascade08è6î6*cascade08î6ï6 *cascade08ï6õ6*cascade08õ6ö6 *cascade08ö6ˆ7*cascade08ˆ7‰7 *cascade08‰7£7*cascade08£7¤7 *cascade08¤7«7*cascade08«7­7 *cascade08­7Ì7*cascade08Ì7Ú7 *cascade08Ú7€8*cascade08€88 *cascade0888*cascade0888 *cascade088’8*cascade08’8“8 *cascade08“8Ÿ8*cascade08Ÿ8£8 *cascade08£8Ü8*cascade08Ü8Ş8 *cascade08Ş8ê8*cascade08ê8ì8 *cascade08ì8î8*cascade08î8ï8 *cascade08ï8ş8*cascade08ş8“9 *cascade08“9š9*cascade08š9¤9 *cascade08¤9¥9*cascade08¥9ª9 *cascade08ª9»9 *cascade08»9Í9*cascade08Í9Î9 *cascade08Î9Ó9 *cascade08Ó9Ô9*cascade08Ô9ä9 *cascade08ä9é9*cascade08é9ê9 *cascade08ê9ğ9*cascade08ğ9ñ9 *cascade08ñ9‰:*cascade08‰:‹: *cascade08‹::*cascade08:: *cascade08:©:*cascade08©:ª: *cascade08ª:Ò: *cascade08Ò:ó:*cascade08ó:ú: *cascade08ú:ü:*cascade08ü:ş: *cascade08ş:ÿ: *cascade08ÿ:€;*cascade08€;; *cascade08;ƒ;*cascade08ƒ;„; *cascade08„;”;*cascade08”;–; *cascade08–;™;*cascade08™;ª; *cascade08ª;¬;*cascade08¬;°; *cascade08°;±; *cascade08±;¶;*cascade08¶;·; *cascade08·;¹;*cascade08¹;»; *cascade08»;Ï;*cascade08Ï;Û; *cascade08Û;ë;*cascade08ë;ì; *cascade08ì;î;*cascade08î;ï; *cascade08ï;ğ;*cascade08ğ;ø; *cascade08ø;ú;*cascade08ú;ü; *cascade08ü;ş;*cascade08ş;ÿ; *cascade08ÿ;<*cascade08<< *cascade08<—< *cascade08—<˜<*cascade08˜<< *cascade08<Ÿ< *cascade08Ÿ<¦<*cascade08¦<©<*cascade08©<ª< *cascade08ª<±<*cascade08±<³< *cascade08³<·<*cascade08·<º< *cascade08º<»< *cascade08»<¼<*cascade08¼<½< *cascade08½<Ä< *cascade08Ä<Ò<*cascade08Ò<ğ< *cascade08ğ<ñ< *cascade08ñ<ú<*cascade08ú<û< *cascade08û<ı<*cascade08ı<ş< *cascade08ş<=*cascade08=‚= *cascade08‚=ˆ=*cascade08ˆ=‰= *cascade08‰=š=*cascade08š=›= *cascade08›= =*cascade08 =¢= *cascade08¢=£=*cascade08£=¤= *cascade08¤=³=*cascade08³=´= *cascade08´=»= *cascade08»=Ü=*cascade08Ü=ã= *cascade08ã=å=*cascade08å=è= *cascade08è=ê=*cascade08ê=ë= *cascade08ë=ì=*cascade08ì=î= *cascade08î=ş=*cascade08ş=‡> *cascade08‡>‰> *cascade08‰>‹>*cascade08‹>Œ> *cascade08Œ>>*cascade08>> *cascade08>–>*cascade08–>—> *cascade08—>š>*cascade08š>Ÿ>*cascade08Ÿ> > *cascade08 >¢>*cascade08¢>¤> *cascade08¤>¸>*cascade08¸>º> *cascade08º>»> *cascade08»>É>*cascade08É>Ê> *cascade08Ê>Õ> *cascade08Õ>×>*cascade08×>Ø> *cascade08Ø>Ù>*cascade08Ù>Ú> *cascade08Ú>Û> *cascade08Û>è> *cascade08è>ô>*cascade08ô>õ> *cascade08õ>÷> *cascade08÷>ø> *cascade08ø>ù>*cascade08ù>ü> *cascade08ü>? *cascade08??*cascade08?‘? *cascade08‘?˜?*cascade08˜?š? *cascade08š??*cascade08?¤? *cascade08¤?²?*cascade08²?¹? *cascade08¹?Á? *cascade08Á?Ì?*cascade08Ì?Í? *cascade08Í?Í?*cascade08Í?Ï?*cascade08Ï?×? *cascade08×?ã?*cascade08ã?é? *cascade08é?ë? *cascade08ë?÷?*cascade08÷?ø? *cascade08ø?ı? *cascade08ı?ş?*cascade08ş?@ *cascade08@“@*cascade08“@š@ *cascade08š@›@*cascade08›@£@*cascade08£@¦@ *cascade08¦@§@*cascade08§@¸@ *cascade08¸@òA*cascade08òA÷A*cascade08÷AºB *cascade08ºB»B*cascade08»BŞB *cascade08ŞBßB*cascade08ßBäB *cascade08äBåB*cascade08åBóB *cascade08óBõB*cascade08õBûB *cascade08ûBÿB*cascade08ÿB€C *cascade08€C™C*cascade08™C›C *cascade08›CœC*cascade08œCC*cascade08C°C *cascade08°C²C*cascade08²CÖC *cascade08ÖC×C*cascade08×CØC*cascade08ØCàC *cascade08àCáC*cascade08áCâC*cascade08âCôC *cascade08ôCöC*cascade08öC’D *cascade08’D D*cascade08 D¦D *cascade08¦D§D*cascade08§D¯D *cascade08¯D°D*cascade08°D¼D *cascade08¼D½D*cascade08½DÅD *cascade08ÅDİD*cascade08İDâD *cascade08âDãD*cascade08ãDóD *cascade08óDúD*cascade08úDûD *cascade08ûDE*cascade08EE *cascade08E¬E*cascade08¬E­E *cascade08­EÅE*cascade08ÅEÆE *cascade08ÆEÏE*cascade08ÏEĞE *cascade08ĞEÔE*cascade08ÔEÖE *cascade08ÖEàE*cascade08àEâE *cascade08âEåE*cascade08åEæE *cascade08æEïE*cascade08ïEğE *cascade08ğEòE*cascade08òEóE *cascade08óEüE*cascade08üEƒF *cascade08ƒF†F*cascade08†FŒF *cascade08ŒF«F*cascade08«F¬F *cascade08¬F­F*cascade08­F²F *cascade08²F¹F*cascade08¹FÀF *cascade08ÀFÁF*cascade08ÁFÂF *cascade08ÂFÃF*cascade08ÃFÄF *cascade08ÄFÆF*cascade08ÆFÇF *cascade08ÇFÈF*cascade08ÈFÉF *cascade08ÉFËF*cascade08ËFÌF *cascade08ÌFØF*cascade08ØFÙF *cascade08ÙFßF*cascade08ßFàF *cascade08àFóF*cascade08óFõF *cascade08õFøF*cascade08øFùF *cascade08ùFúF*cascade08úFÿF *cascade08ÿFG*cascade08G‚G *cascade08‚G˜G*cascade08˜GšG *cascade08šG›G*cascade08›GœG *cascade08œGG*cascade08GG *cascade08G£G*cascade08£G¥G *cascade08¥G±G*cascade08±G³G *cascade08³GĞG*cascade08ĞGÑG *cascade08ÑGÓG*cascade08ÓGÕG *cascade08ÕGÜG*cascade08ÜGİG *cascade08İGßG*cascade08ßGàG *cascade08àGãG*cascade08ãGäG *cascade08äGåG*cascade08åGæG *cascade08æGöG*cascade08öG÷G *cascade08÷GøG*cascade08øGùG *cascade08ùGüG*cascade08üGıG *cascade08ıG„H*cascade08„H†H *cascade08†HH*cascade08HH *cascade08H¡H*cascade08¡H¢H *cascade08¢H¦H*cascade08¦H§H *cascade08§H©H*cascade08©H«H *cascade08«H¶H*cascade08¶H¹H *cascade08¹HÅH*cascade08ÅHÆH *cascade08ÆHÌH*cascade08ÌHÍH *cascade08ÍHêH*cascade08êHìH *cascade08ìHI*cascade08II *cascade08I˜I*cascade08˜I™I *cascade08™I¤I*cascade08¤I¦I *cascade08¦IªI*cascade08ªI«I *cascade08«I²I*cascade08²I¶I *cascade08¶IÌI*cascade08ÌIÍI *cascade08ÍIÚI*cascade08ÚIİI *cascade08İIéI*cascade08éIêI *cascade08êIÿI*cascade08ÿI€J *cascade08€J‰J*cascade08‰JŠJ *cascade08ŠJ‹J*cascade08‹JŒJ *cascade08ŒJ¢J*cascade08¢J¨J *cascade08¨J¬J*cascade08¬J­J *cascade08­JÆJ*cascade08ÆJÈJ *cascade08ÈJÊJ*cascade08ÊJÌJ *cascade08ÌJÔJ*cascade08ÔJÕJ *cascade08ÕJÖJ*cascade08ÖJÜJ *cascade08ÜJãJ*cascade08ãJåJ *cascade08åJñJ*cascade08ñJòJ *cascade08òJôJ*cascade08ôJõJ *cascade08õJøJ*cascade08øJùJ *cascade08ùJıJ*cascade08ıJşJ *cascade08şJK*cascade08KƒK *cascade08ƒK™K*cascade08™K›K *cascade08›KK*cascade08KŸK *cascade08ŸK¦K*cascade08¦K§K *cascade08§K¬K*cascade08¬K®K *cascade08®K¯K*cascade08¯K±K *cascade08±K²K*cascade08²K³K *cascade08³KµK*cascade08µK¹K *cascade08¹KÒK*cascade08ÒKÙK *cascade08ÙKÜK*cascade08ÜKŞK *cascade08ŞKêK*cascade08êKëK *cascade08ëKíK*cascade08íKîK *cascade08îKøK*cascade08øKùK *cascade08ùKüK*cascade08üKıK *cascade08ıKşK*cascade08şK‚L *cascade08‚LƒL*cascade08ƒL…L *cascade08…L‡L*cascade08‡LˆL *cascade08ˆL¢L*cascade08¢LM *cascade08M®M*cascade08®M­O *cascade08­O°O *cascade08°O¼O*cascade08¼OÈO *cascade08ÈOÉO*cascade08ÉOÊO *cascade08ÊOÙO*cascade08ÙOâO *cascade08âO‡P *cascade08‡P“P*cascade08“PP *cascade08P»P*cascade08»PËP *cascade08ËPÏP*cascade08ÏPĞP *cascade08ĞPÑP*cascade08ÑPÒP *cascade08ÒPÔP*cascade08ÔPÖP *cascade08ÖP×P*cascade08×PçP *cascade08çPèP*cascade08èPñP *cascade08ñPıP*cascade08ıP‡Q *cascade08‡Q¥Q*cascade08¥Q¸Q *cascade08¸Q»Q*cascade08»Q½Q *cascade08½Q¾Q*cascade08¾Q¿Q *cascade08¿QÁQ*cascade08ÁQÒQ *cascade08ÒQÓQ*cascade08ÓQÜQ *cascade08ÜQèQ*cascade08èQòQ *cascade08òQR*cascade08RŸR *cascade08ŸR£R*cascade08£R¤R *cascade08¤R¨R*cascade08¨R©R *cascade08©RªR*cascade08ªR«R *cascade08«R­R*cascade08­R½R *cascade08½R¾R*cascade08¾RÇR *cascade08ÇRÓR*cascade08ÓRİR *cascade08İRúR*cascade08úRŠS *cascade08ŠSS*cascade08SS *cascade08S“S*cascade08“S”S *cascade08”S•S*cascade08•S–S *cascade08–S—S*cascade08—S S *cascade08 S¡S*cascade08¡SªS *cascade08ªSÂS*cascade08ÂSÉS *cascade08ÉSÌS*cascade08ÌSÍS *cascade08ÍSÎS*cascade08ÎSÒS *cascade08ÒSÓS*cascade08ÓSÔS *cascade08ÔSÕS*cascade08ÕSàS *cascade08àSæS*cascade08æSóS *cascade08óSõS*cascade08õSøS *cascade08øSşS*cascade08şS†T *cascade08†TˆT*cascade08ˆT‰T *cascade08‰TŠT*cascade08ŠT‹T *cascade08‹TŒT*cascade08ŒTT *cascade08TT*cascade08T‘T *cascade08‘T”T*cascade08”T¡T *cascade08¡T¢T*cascade08¢T¨T *cascade08¨T²T*cascade08²T³T *cascade08³T¸T*cascade08¸T¹T *cascade08¹T»T*cascade08»TÁT *cascade08ÁTÂT*cascade08ÂTÈT *cascade08ÈTÌT*cascade08ÌTÓT *cascade08ÓTÙT*cascade08ÙTÚT *cascade08ÚTÛT*cascade08ÛTÜT *cascade08ÜTİT*cascade08İTŞT *cascade08ŞTâT*cascade08âTèT *cascade08èTêT*cascade08êTìT *cascade08ìTğT*cascade08ğTòT *cascade08òTõT*cascade08õTöT *cascade08öTıT*cascade08ıTÿT *cascade08ÿT…U*cascade08…U†U *cascade08†U‡U*cascade08‡UˆU *cascade08ˆU‰U*cascade08‰U”U *cascade08”U•U*cascade08•U–U *cascade08–U—U*cascade08—U˜U *cascade08˜UšU*cascade08šU›U *cascade08›UU*cascade08U¦U *cascade08¦U§U*cascade08§U¨U *cascade08¨U«U*cascade08«U­U *cascade08­U®U*cascade08®U¯U *cascade08¯U±U*cascade08±U²U *cascade08²U³U*cascade08³U´U *cascade08´UµU*cascade08µU¾U *cascade08¾UÀU*cascade08ÀUÅU *cascade08ÅUÇU*cascade08ÇUÈU *cascade08ÈUÉU*cascade08ÉUÊU *cascade08ÊUÌU *cascade08ÌUÕU*cascade08ÕU×U *cascade08×UØU*cascade08ØUÛU *cascade08ÛUŞU*cascade08ŞUßU *cascade08ßUåU*cascade08åUæU *cascade08æUëU*cascade08ëUíU *cascade08íUîU*cascade08îUğU *cascade08ğUõU*cascade08õU÷U *cascade08÷UøU*cascade08øUùU *cascade08ùUûU*cascade08ûUüU *cascade08üUıU*cascade08ıUşU *cascade08şUÿU*cascade08ÿU…V *cascade08…V‰V*cascade08‰VŠV *cascade08ŠVŒV*cascade08ŒVV *cascade08VV*cascade08V”V *cascade08”V•V*cascade08•V–V *cascade08–V—V*cascade08—V™V *cascade08™VšV*cascade08šV›V *cascade08›VœV*cascade08œV V *cascade08 V¢V*cascade08¢V¤V *cascade08¤V¥V*cascade08¥V¦V *cascade08¦VªV*cascade08ªV«V *cascade08«V­V*cascade08­V®V *cascade08®V±V*cascade08±V²V *cascade08²V¹V*cascade08¹VºV *cascade08ºVÓV*cascade08ÓVÖV *cascade08ÖVØV*cascade08ØVÙV *cascade08ÙVåV*cascade08åVçV *cascade08çVêV*cascade08êVìV *cascade08ìVïV*cascade08ïVğV *cascade08ğVñV*cascade08ñVòV *cascade08òVøV*cascade08øVúV *cascade08úVşV*cascade08şV‚W *cascade08‚W„W*cascade08„W…W *cascade08…WW*cascade08WW *cascade08W‘W*cascade08‘W“W *cascade08“W–W*cascade08–W—W *cascade08—W˜W*cascade08˜WšW *cascade08šWW*cascade08WW *cascade08W¡W*cascade08¡W£W *cascade08£W«W*cascade08«W¬W *cascade08¬W¯W*cascade08¯W°W *cascade08°W²W*cascade08²W³W *cascade08³W¶W*cascade08¶W·W *cascade08·W¹W*cascade08¹W¼W *cascade08¼W¾W*cascade08¾WÁW *cascade08ÁWÃW*cascade08ÃWÄW *cascade08ÄWÇW*cascade08ÇWÊW *cascade08ÊWËW*cascade08ËWÎW *cascade08ÎWĞW*cascade08ĞWÒW *cascade08ÒWÕW*cascade08ÕWÙW *cascade08ÙWÛW*cascade08ÛWÜW *cascade08ÜWŞW*cascade08ŞWßW *cascade08ßWáW*cascade08áWâW *cascade08âWäW*cascade08äWéW *cascade08éWëW*cascade08ëWíW *cascade08íWïW*cascade08ïWõW *cascade08õW÷W*cascade08÷WøW *cascade08øWüW*cascade08üWƒX *cascade08ƒX…X*cascade08…X†X *cascade08†X‡X*cascade08‡XˆX *cascade08ˆX‰X*cascade08‰X‹X *cascade08‹XŒX*cascade08ŒXX *cascade08X’X*cascade08’X“X *cascade08“X”X*cascade08”X•X *cascade08•X˜X*cascade08˜X™X *cascade08™XšX*cascade08šXœX *cascade08œXŸX*cascade08ŸX X *cascade08 X¨X*cascade08¨X«X *cascade08«X¬X*cascade08¬X­X *cascade08­X´X*cascade08´X¹X *cascade08¹XºX*cascade08ºX»X *cascade08»X½X*cascade08½X¾X *cascade08¾X¿X*cascade08¿XÁX *cascade08ÁXÂX*cascade08ÂXÄX *cascade08ÄXÅX *cascade08ÅXÆX *cascade08ÆXÈX*cascade08ÈXÉX*cascade08ÉXÊX *cascade08ÊXÌX*cascade08ÌXÍX *cascade08ÍXÎX*cascade08ÎXĞX*cascade08ĞXÑX *cascade08ÑX×X*cascade08×XÜX *cascade08ÜXŞX *cascade08ŞXßX *cascade08ßXæX*cascade08æXçX *cascade08çXëX*cascade08ëXíX *cascade08íXîX *cascade08îXùX *cascade08ùXúX*cascade08úXÿX *cascade08ÿXY*cascade08Y‚Y *cascade08‚Y„Y*cascade08„Y…Y *cascade08…Y†Y*cascade08†YˆY *cascade08ˆYŠY*cascade08ŠY‹Y *cascade08‹YY*cascade08YY *cascade08Y“Y*cascade08“Y•Y *cascade08•Y˜Y*cascade08˜Y§Y *cascade08§Y©Y*cascade08©YªY *cascade08ªY«Y*cascade08«Y³Y *cascade08³Y¶Y*cascade08¶Y·Y *cascade08·Y»Y*cascade08»Y¼Y *cascade08¼YÁY*cascade08ÁYÂY *cascade08ÂYÃY *cascade08ÃYÄY *cascade08ÄYÇY*cascade08ÇYÈY *cascade08ÈYÌY *cascade08ÌYĞY*cascade08ĞYÕY *cascade08ÕYÖY*cascade08ÖY×Y *cascade08×YØY*cascade08ØYÚY *cascade08ÚYÛY*cascade08ÛYÜY *cascade08ÜYàY*cascade08àYâY *cascade08âYäY*cascade08äYåY *cascade08åYíY*cascade08íYîY *cascade08îY÷Y*cascade08÷YøY *cascade08øYıY*cascade08ıYÿY *cascade08ÿY‚Z*cascade08‚ZƒZ *cascade08ƒZ…Z*cascade08…Z†Z *cascade08†ZˆZ*cascade08ˆZ‰Z *cascade08‰Z‹Z*cascade08‹ZŒZ *cascade08ŒZZ*cascade08ZZ *cascade08Z•Z *cascade08•ZæZ *cascade08æZ˜[*cascade08˜[˜\ *cascade08˜\µ_*cascade08µ_È_ *cascade08È_¡` *cascade08¡`Ú`*cascade08Ú`áa *cascade08áaˆb*cascade08ˆb‰b *cascade08‰b‹b*cascade08‹bb *cascade08b“b*cascade08“b”b *cascade08”b–b*cascade08–b˜b *cascade08˜b›b*cascade08›bb *cascade08b¤b*cascade08¤b¥b *cascade08¥b§b*cascade08§b¨b *cascade08¨b­b*cascade08­b®b *cascade08®b·b*cascade08·b¸b *cascade08¸bÅb*cascade08ÅbÆb *cascade08Æbëb*cascade08ëbìb *cascade08ìbôb*cascade08ôbõb *cascade08õbc*cascade08cƒc *cascade08ƒcªc*cascade08ªc¬c *cascade08¬cÈc*cascade08ÈcĞc *cascade08ĞcÙc*cascade08ÙcÚc *cascade08ÚcŞc*cascade08Şcßc *cascade08ßc–d*cascade08–d—d *cascade08—dŸd*cascade08Ÿd¡d *cascade08¡d¢d*cascade08¢d£d *cascade08£dÇd*cascade08ÇdÈd *cascade08Èdáe*cascade08áeâe *cascade08âeêe*cascade08êeëe *cascade08ëe‰f*cascade08‰f’f *cascade08’f¡f*cascade08¡f¢f *cascade08¢f³f*cascade08³f´f *cascade08´fÈf*cascade08ÈfÊf *cascade08ÊfÛf*cascade08ÛfÜf *cascade08Üfàf*cascade08àfáf *cascade08áf†g*cascade08†g‡g *cascade08‡gˆg*cascade08ˆg‰g *cascade08‰g‘g*cascade08‘g“g *cascade08“g§g*cascade08§g©g *cascade08©g¬g*cascade08¬gµg *cascade08µg»g*cascade08»g¼g *cascade08¼g½g*cascade08½gÀg *cascade08ÀgÃg*cascade08ÃgÄg *cascade08ÄgÈg*cascade08ÈgÉg *cascade08Égég*cascade08égñg *cascade08ñgôg*cascade08ôgõg *cascade08õgøg*cascade08øgúg *cascade08úgÂh*cascade08ÂhÊh *cascade08ÊhËh*cascade08Ëhêh *cascade08êhöh*cascade08öhi *cascade08i›i*cascade08›iœi *cascade08œi£i *cascade08£i©i*cascade08©i¯i *cascade08¯i²i*cascade08²i³i *cascade08³iÖi*cascade08Öi×i *cascade08×iÚi*cascade08ÚiÛi *cascade08Ûißi*cascade08ßiài *cascade08àiìi*cascade08ìiíi *cascade08íiõi*cascade08õiöi *cascade08öi¢j*cascade08¢j­j *cascade08­jµj*cascade08µj¿j *cascade08¿jÉj*cascade08ÉjÊj *cascade08ÊjĞj*cascade08ĞjÔj *cascade08ÔjÚj*cascade08ÚjÛj *cascade08Ûjôj*cascade08ôjöj *cascade08öjÿj*cascade08ÿj€k *cascade08€k…k*cascade08…k‡k *cascade08‡k™k*cascade08™kšk *cascade08šk£k*cascade08£k¤k *cascade08¤kÏk*cascade08Ïk×k *cascade08×k˜l*cascade08˜l¤l *cascade08¤l¨l*cascade08¨l©l *cascade08©l³l*cascade08³l¼l *cascade08¼l½l*cascade08½lÂl *cascade08ÂlÊl*cascade08ÊlÏl *cascade08Ïlên *cascade08ên²o*cascade08²o‚q *cascade08‚q„q*cascade08„qÁq *cascade08ÁqÂq*cascade08ÂqÃq *cascade08ÃqÄq*cascade08ÄqÅq *cascade08ÅqÇq*cascade08ÇqÈq *cascade08ÈqÉq*cascade08ÉqĞq *cascade08ĞqÑq*cascade08ÑqÒq *cascade08ÒqÓq*cascade08ÓqÔq *cascade08Ôq×q*cascade08×qÙq *cascade08ÙqÜq*cascade08Üqáq *cascade08áqãq*cascade08ãqäq *cascade08äqíq*cascade08íqîq *cascade08îqôq*cascade08ôqöq *cascade08öq÷q*cascade08÷qùq *cascade08ùqƒr*cascade08ƒr„r *cascade08„r•r*cascade08•r–r *cascade08–r—r*cascade08—r©r *cascade08©rær*cascade08ærûr *cascade08ûrür*cascade08ürır *cascade08ırşr*cascade08şrÿr *cascade08ÿr€s*cascade08€s„s *cascade08„s†s*cascade08†s‡s *cascade08‡s‹s*cascade08‹ss *cascade08ss*cascade08s‘s *cascade08‘s•s*cascade08•s©s *cascade08©sªs*cascade08ªs¯s *cascade08¯s²s*cascade08²s³s *cascade08³s´s*cascade08´sµs *cascade08µs·s*cascade08·s¸s *cascade08¸sÁs*cascade08ÁsÂs *cascade08ÂsÆs*cascade08ÆsÇs *cascade08ÇsÎs*cascade08ÎsÏs *cascade08ÏsÔs*cascade08ÔsÙs *cascade08ÙsÚs*cascade08ÚsÛs *cascade08ÛsÜs*cascade08Üsİs *cascade08İsŞs*cascade08Şsàs *cascade08àsás*cascade08ásâs *cascade08âsäs*cascade08äsçs *cascade08çsôs*cascade08ôsõs *cascade08õsüs*cascade08üsıs *cascade08ıs†t*cascade08†tˆt *cascade08ˆtŒt*cascade08Œtt *cascade08t“t*cascade08“t—t *cascade08—tt*cascade08t t *cascade08 t¢t*cascade08¢t¤t *cascade08¤t¦t*cascade08¦t§t *cascade08§tÄt*cascade08ÄtÆt *cascade08ÆtÈt*cascade08ÈtÏt *cascade08ÏtÔt*cascade08ÔtØt *cascade08Øtît*cascade08îtït *cascade08ïtôt*cascade08ôtõt *cascade08õtût*cascade08ûtüt *cascade08üt‡u*cascade08‡uˆu *cascade08ˆuŒu*cascade08Œuu *cascade08uu*cascade08u˜u *cascade08˜ušu*cascade08šu›u *cascade08›uu*cascade08u u *cascade08 u¦u*cascade08¦u·u *cascade08·u¸u*cascade08¸uÅu *cascade08ÅuÈu*cascade08ÈuËu *cascade08ËuÌu*cascade08Ìuåu *cascade08åuæu*cascade08æuèu *cascade08èuêu*cascade08êuìu *cascade08ìuíu*cascade08íuîu *cascade08îuğu*cascade08ğuöu *cascade08öuÿu*cascade08ÿuƒv *cascade08ƒv¡v*cascade08¡v¤v *cascade08¤v§v*cascade08§vªv *cascade08ªv¾v*cascade08¾vËv *cascade08ËvÌv*cascade08ÌvÚv *cascade08Úvİv*cascade08İvåv *cascade08åvêv*cascade08êvëv *cascade08ëvîv*cascade08îvïv *cascade08ïvşv*cascade08şvÿv *cascade08ÿvw*cascade08w‘w *cascade08‘w—w*cascade08—w˜w *cascade08˜w³w*cascade08³w´w *cascade08´wµw*cascade08µw¶w *cascade08¶w¾w*cascade08¾w¿w *cascade08¿wÇw*cascade08ÇwÓw *cascade08ÓwÙw*cascade08ÙwŞw *cascade08Şwów*cascade08ówõw *cascade08õw÷w*cascade08÷wúw *cascade08úwüw*cascade08üwıw *cascade08ıw€x*cascade08€x–x *cascade08–x—x*cascade08—x¥x *cascade08¥x§x*cascade08§x¨x *cascade08¨x«x*cascade08«xÀx *cascade08Àxy*cascade08yµƒ *cascade08µƒÄƒ*cascade08ÄƒŸ„ *cascade08Ÿ„ „*cascade08 „Æ„ *cascade08Æ„Ö„*cascade08Ö„õ… *cascade08õ…ö…*cascade08ö…ú… *cascade08ú…û…*cascade08û…Œ† *cascade08Œ††*cascade08†‘† *cascade08‘†»†*cascade08»†â† *cascade08â†ä†*cascade08ä†å† *cascade08å†é†*cascade08é†ê† *cascade08ê†‡‡*cascade08‡‡‡ *cascade08‡Ã‡*cascade08Ã‡ï‡ *cascade08ï‡÷‡*cascade08÷‡ø‡ *cascade08ø‡ù‡*cascade08ù‡ú‡ *cascade08ú‡”ˆ*cascade08”ˆœˆ *cascade08œˆñˆ*cascade08ñˆ€‰ *cascade08€‰‚‰*cascade08‚‰ƒ‰ *cascade08ƒ‰š‰*cascade08š‰›‰ *cascade08›‰¡‰*cascade08¡‰£‰ *cascade08£‰¤‰*cascade08¤‰¥‰ *cascade08¥‰À‰*cascade08À‰Â‰ *cascade08Â‰è‰*cascade08è‰é‰ *cascade08é‰ºŠ*cascade08ºŠÆŠ *cascade08ÆŠÈŠ*cascade08ÈŠÖŠ *cascade08ÖŠØŠ*cascade08ØŠíŠ *cascade08íŠğŠ*cascade08ğŠ·‹ *cascade08·‹¸‹*cascade08¸‹º‹ *cascade08º‹¾‹*cascade08¾‹À‹ *cascade08À‹Á‹*cascade08Á‹Ö‹ *cascade08Ö‹Ø‹*cascade08Ø‹ö‹ *cascade08ö‹ú‹*cascade08ú‹û‹ *cascade08û‹ı‹*cascade08ı‹’Œ *cascade08’Œ”Œ*cascade08”Œ°Œ *cascade08°Œ·Œ*cascade08·ŒÛŒ *cascade08ÛŒÜŒ*cascade08ÜŒéŒ *cascade08éŒõŒ*cascade08õŒ *cascade08–*cascade08–à *cascade08à¹*cascade08¹ì *cascade08ìƒ*cascade08ƒ’ *cascade08’”*cascade08”™ *cascade08™œ*cascade08œ *cascade08£*cascade08£¤ *cascade08¤¾*cascade08¾¿ *cascade08¿Ç*cascade08ÇÈ *cascade08ÈÌ*cascade08ÌÍ *cascade08ÍÓ*cascade08ÓÔ *cascade08ÔÙ*cascade08ÙÚ *cascade08Úİ*cascade08İß *cascade08ß†*cascade08†‡ *cascade08‡ˆ*cascade08ˆ‹ *cascade08‹•*cascade08•– *cascade08–·*cascade08·¸ *cascade08¸À*cascade08ÀÁ *cascade08ÁÕ*cascade08ÕÖ *cascade08ÖÜ*cascade08Üİ *cascade08İã*cascade08ãø‘ *cascade08ø‘€’*cascade08€’’ *cascade08’‚’*cascade08‚’ƒ’ *cascade08ƒ’…’*cascade08…’‡’ *cascade08‡’‰’*cascade08‰’’ *cascade08’ ’*cascade08 ’´’ *cascade08´’·’*cascade08·’Ï’ *cascade08Ï’à’*cascade08à’á’ *cascade08á’ƒ“*cascade08ƒ“…“ *cascade08…“ˆ“*cascade08ˆ“Œ“ *cascade08Œ“¾“*cascade08¾“Ò“ *cascade08Ò“Ó“*cascade08Ó“Õ“ *cascade08Õ“×“*cascade08×“Ù“ *cascade08Ù“İ“*cascade08İ“Ş“ *cascade08Ş“ì“*cascade08ì“í“ *cascade08í“ğ“*cascade08ğ“ñ“ *cascade08ñ“ö“*cascade08ö“÷“ *cascade08÷“ˆ”*cascade08ˆ”‰” *cascade08‰”Š”*cascade08Š”Œ” *cascade08Œ”™”*cascade08™”š” *cascade08š”¢”*cascade08¢”¤” *cascade08¤”«”*cascade08«”­” *cascade08­”®”*cascade08®”°” *cascade08°”Ø”*cascade08Ø”÷” *cascade08÷”ù”*cascade08ù”¯• *cascade08¯•Ã•*cascade08Ã•ù¢ *cascade08ù¢…£*cascade08…£¶£ *cascade08¶£Ë£ *cascade08Ë£ğ£ *cascade08ğ£ñ£ *cascade08ñ£ğ¤*cascade08ğ¤º¥ *cascade08º¥û¥ *cascade08û¥ı¥ *cascade08ı¥€¦*cascade08€¦ƒ¦ *cascade08ƒ¦†§*cascade08†§‹§ *cascade08‹§¥§*cascade08¥§¨§ *cascade08¨§©§*cascade08©§ª§ *cascade08ª§«§*cascade08«§­§ *cascade08­§®§*cascade08®§½§ *cascade08½§¿§*cascade08¿§À§ *cascade08À§Ä§*cascade08Ä§Å§ *cascade08Å§Ö§*cascade08Ö§Û§ *cascade08Û§Ü§*cascade08Ü§İ§ *cascade08İ§ä§*cascade08ä§æ§ *cascade08æ§‡¨*cascade08‡¨’¨ *cascade08’¨•¨ *cascade08•¨š¨*cascade08š¨ª¨ *cascade08ª¨µ¨*cascade08µ¨¼¨ *cascade08¼¨½¨ *cascade08½¨¿¨*cascade08¿¨À¨ *cascade08À¨É¨*cascade08É¨Ê¨ *cascade08Ê¨×¨*cascade08×¨Ú¨ *cascade08Ú¨Û¨ *cascade08Û¨Ü¨*cascade08Ü¨Ş¨ *cascade08Ş¨ó¨ *cascade08ó¨õ¨ *cascade08õ¨ö¨*cascade08ö¨÷¨ *cascade08÷¨©*cascade08©‚© *cascade08‚©ƒ©*cascade08ƒ©„© *cascade08„©©*cascade08©£© *cascade08£©¥©*cascade08¥©¦© *cascade08¦©¨©*cascade08¨©©© *cascade08©©°©*cascade08°©±© *cascade08±©²©*cascade08²©µ© *cascade08µ©¿©*cascade08¿©À© *cascade08À©Ä©*cascade08Ä©Å© *cascade08Å©Ç©*cascade08Ç©É© *cascade08É©Ê© *cascade08Ê©Ë©*cascade08Ë©Õ© *cascade08Õ©Ö© *cascade08Ö©×©*cascade08×©Ø© *cascade08Ø©Û©*cascade08Û©Ü© *cascade08Ü©Ş©*cascade08Ş©ß© *cascade08ß©ä©*cascade08ä©å© *cascade08å©ë© *cascade08ë©ì©*cascade08ì©ó© *cascade08ó©ô© *cascade08ô©ú© *cascade08ú©û©*cascade08û©‰ª *cascade08‰ªŠª *cascade08Šª—ª*cascade08—ª›ª *cascade08›ª£ª*cascade08£ª¤ª *cascade08¤ª¥ª*cascade08¥ª¦ª *cascade08¦ª´ª*cascade08´ªµª *cascade08µª¶ª*cascade08¶ª¸ª *cascade08¸ª¹ª*cascade08¹ªºª *cascade08ºª¼ª*cascade08¼ª¿ª *cascade08¿ªÀª*cascade08Àª×ª *cascade08×ªØª *cascade08ØªÛª*cascade08ÛªÜª *cascade08Üªéª*cascade08éªêª *cascade08êªğª*cascade08ğªñª *cascade08ñªôª *cascade08ôªöª*cascade08öª÷ª *cascade08÷ªøª*cascade08øªùª *cascade08ùªúª*cascade08úªşª *cascade08şª„«*cascade08„«†« *cascade08†«ˆ«*cascade08ˆ«« *cascade08««*cascade08«‘« *cascade08‘«“« *cascade08“«•«*cascade08•«–« *cascade08–«—«*cascade08—«˜« *cascade08˜«™«*cascade08™«¡« *cascade08¡«£«*cascade08£«¤« *cascade08¤«§«*cascade08§«Å« *cascade08Å«Ù«*cascade08Ù«ç« *cascade08ç«ü«*cascade08ü«™¬ *cascade08™¬š¬*cascade08š¬®¬ *cascade08®¬´¬ *cascade08´¬·¬*cascade08·¬¸¬ *cascade08¸¬»¬ *cascade08»¬¼¬*cascade08¼¬Ñ¬ *cascade08Ñ¬Ó¬ *cascade08Ó¬ã¬*cascade08ã¬å¬ *cascade08å¬æ¬ *cascade08æ¬ç¬*cascade08ç¬î¬ *cascade08î¬ğ¬ *cascade08ğ¬õ¬ *cascade08õ¬ø¬*cascade08ø¬€­ *cascade08€­­*cascade08­‚­ *cascade08‚­†­*cascade08†­ˆ­ *cascade08ˆ­‹­*cascade08‹­¡­ *cascade08¡­¢­*cascade08¢­£­ *cascade08£­¥­*cascade08¥­¦­ *cascade08¦­§­*cascade08§­¨­ *cascade08¨­©­*cascade08©­ª­ *cascade08ª­¯­*cascade08¯­²­ *cascade08²­¹­ *cascade08¹­Ç­ *cascade08Ç­É­*cascade08É­Í­ *cascade08Í­Ø­ *cascade08Ø­Ù­ *cascade08Ù­æ­*cascade08æ­è­ *cascade08è­ì­*cascade08ì­í­ *cascade08í­ğ­ *cascade08ğ­ñ­*cascade08ñ­û­ *cascade08û­ü­ *cascade08ü­ÿ­ *cascade08ÿ­‚®*cascade08‚®†® *cascade08†®‰®*cascade08‰®Š® *cascade08Š®“®*cascade08“®•® *cascade08•®–®*cascade08–® ® *cascade08 ®£®*cascade08£®¤® *cascade08¤®¥®*cascade08¥®§® *cascade08§®¨®*cascade08¨®©® *cascade08©®«®*cascade08«®±® *cascade08±®³®*cascade08³®´® *cascade08´®º®*cascade08º®¼® *cascade08¼®½®*cascade08½®Ä® *cascade08Ä®Å®*cascade08Å®Æ® *cascade08Æ®È®*cascade08È®É® *cascade08É®Ë®*cascade08Ë®Ì® *cascade08Ì®Ï®*cascade08Ï®Ñ® *cascade08Ñ®Ò®*cascade08Ò®Ó® *cascade08Ó®Ô®*cascade08Ô®à® *cascade08à®å®*cascade08å®è® *cascade08è®ˆ¯*cascade08ˆ¯œ¯*cascade08œ¯¯ *cascade08¯ ¯*cascade08 ¯¡¯ *cascade08¡¯¦¯*cascade08¦¯§¯ *cascade08§¯ª¯*cascade08ª¯«¯ *cascade08«¯­¯*cascade08­¯®¯ *cascade08®¯²¯*cascade08²¯³¯ *cascade08³¯´¯*cascade08´¯·¯ *cascade08·¯º¯*cascade08º¯¼¯ *cascade08¼¯¿¯*cascade08¿¯Á¯ *cascade08Á¯Ç¯*cascade08Ç¯Í¯ *cascade08Í¯Ï¯*cascade08Ï¯Ğ¯ *cascade08Ğ¯Ò¯*cascade08Ò¯Ô¯ *cascade08Ô¯Õ¯ *cascade08Õ¯Ö¯*cascade08Ö¯Ş¯ *cascade08Ş¯â¯*cascade08â¯ä¯ *cascade08ä¯å¯*cascade08å¯ç¯ *cascade08ç¯ì¯*cascade08ì¯î¯ *cascade08î¯ñ¯*cascade08ñ¯ò¯ *cascade08ò¯ó¯ *cascade08ó¯ô¯*cascade08ô¯õ¯ *cascade08õ¯ü¯*cascade08ü¯ı¯ *cascade08ı¯ƒ° *cascade08ƒ°„°*cascade08„°…° *cascade08…°‡°*cascade08‡°Š° *cascade08Š°–°*cascade08–°˜° *cascade08˜°™°*cascade08™°›° *cascade08›°° *cascade08°£° *cascade08£°«°*cascade08«°¬° *cascade08¬°Á°*cascade08Á°Â° *cascade08Â°Å°*cascade08Å°Æ° *cascade08Æ°È°*cascade08È°É° *cascade08É°Í°*cascade08Í°Î° *cascade08Î°Ó°*cascade08Ó°Ô° *cascade08Ô°Õ° *cascade08Õ°Ö°*cascade08Ö°â° *cascade08â°ã°*cascade08ã°æ° *cascade08æ°û° *cascade08û°‘± *cascade08‘±’±*cascade08’±¨± *cascade08¨±´± *cascade08´±¹±*cascade08¹±¼± *cascade08¼±¿±*cascade08¿±Ã± *cascade08Ã±Ç±*cascade08Ç±É± *cascade08É±Ê± *cascade08Ê±Ë±*cascade08Ë±Ì± *cascade08Ì±Í±*cascade08Í±Ò± *cascade08Ò±Ó±*cascade08Ó±Û± *cascade08Û±á±*cascade08á±÷± *cascade08÷±ø±*cascade08ø±ş± *cascade08ş±†² *cascade08†²Š²*cascade08Š²² *cascade08²¥² *cascade08¥²¦²*cascade08¦²§² *cascade08§²¿²*cascade08¿²Â² *cascade08Â²Ã²*cascade08Ã²Ä² *cascade08Ä²Æ²*cascade08Æ²Ç² *cascade08Ç²Ê²*cascade08Ê²Ë² *cascade08Ë²Ğ² *cascade08Ğ²è²*cascade08è²é² *cascade08é²í²*cascade08í²î² *cascade08î²ô² *cascade08ô²÷²*cascade08÷²ù² *cascade08ù²û²*cascade08û²ü² *cascade08ü²ı²*cascade08ı²†³ *cascade08†³‡³ *cascade08‡³‰³*cascade08‰³Š³ *cascade08Š³•³*cascade08•³–³*cascade08–³›³ *cascade08›³œ³*cascade08œ³³ *cascade08³ ³*cascade08 ³¢³ *cascade08¢³©³*cascade08©³ª³ *cascade08ª³±³*cascade08±³¶³ *cascade08¶³½³*cascade08½³¾³ *cascade08¾³À³*cascade08À³Á³ *cascade08Á³Â³*cascade08Â³Å³ *cascade08Å³Æ³*cascade08Æ³É³ *cascade08É³Ï³*cascade08Ï³Ò³ *cascade08Ò³Ó³ *cascade08Ó³Õ³*cascade08Õ³Ø³ *cascade08Ø³İ³*cascade08İ³ß³ *cascade08ß³â³*cascade08â³ã³ *cascade08ã³å³*cascade08å³ç³ *cascade08ç³è³*cascade08è³í³ *cascade08í³î³*cascade08î³ñ³ *cascade08ñ³ò³*cascade08ò³ó³ *cascade08ó³õ³*cascade08õ³ö³ *cascade08ö³÷³*cascade08÷³ù³ *cascade08ù³ú³*cascade08ú³ÿ³ *cascade08ÿ³ƒ´*cascade08ƒ´„´ *cascade08„´‰´*cascade08‰´´*cascade08´‘´ *cascade08‘´“´ *cascade08“´”´*cascade08”´•´ *cascade08•´–´*cascade08–´—´ *cascade08—´˜´*cascade08˜´«´ *cascade08«´¯´*cascade08¯´³´ *cascade08³´´´*cascade08´´µ´ *cascade08µ´¹´*cascade08¹´¼´ *cascade08¼´½´ *cascade08½´¾´*cascade08¾´À´ *cascade08À´Ã´ *cascade08Ã´Ò´*cascade08Ò´Ô´ *cascade08Ô´Õ´*cascade08Õ´Ö´ *cascade08Ö´×´*cascade08×´Ø´ *cascade08Ø´Ù´*cascade08Ù´Û´ *cascade08Û´Ü´*cascade08Ü´Ş´ *cascade08Ş´ä´*cascade08ä´æ´ *cascade08æ´é´*cascade08é´ì´ *cascade08ì´í´ *cascade08í´ò´*cascade08ò´ô´ *cascade08ô´õ´*cascade08õ´ø´ *cascade08ø´ş´*cascade08ş´ÿ´ *cascade08ÿ´‡µ*cascade08‡µˆµ *cascade08ˆµŠµ*cascade08Šµ‹µ *cascade08‹µµ*cascade08µµ *cascade08µ’µ*cascade08’µ”µ *cascade08”µ£µ*cascade08£µ©µ *cascade08©µ«µ*cascade08«µ¬µ *cascade08¬µ®µ*cascade08®µ°µ *cascade08°µ²µ*cascade08²µ³µ *cascade08³µµµ*cascade08µµºµ *cascade08ºµ¼µ*cascade08¼µ½µ *cascade08½µ¿µ*cascade08¿µÁµ *cascade08ÁµÃµ*cascade08ÃµÑµ *cascade08ÑµÓµ*cascade08ÓµÕµ *cascade08Õµèµ *cascade08èµêµ*cascade08êµ˜¶ *cascade08˜¶³¶*cascade08³¶º¶ *cascade08º¶¾¶*cascade08¾¶Á¶ *cascade08Á¶Â¶*cascade08Â¶Ã¶*cascade08Ã¶Ç¶ *cascade08Ç¶Ù¶*cascade08Ù¶Ü¶ *cascade08Ü¶İ¶*cascade08İ¶à¶ *cascade08à¶ã¶*cascade08ã¶æ¶*cascade08æ¶ç¶ *cascade08ç¶ê¶ *cascade08ê¶í¶*cascade08í¶÷¶ *cascade08÷¶ø¶ *cascade08ø¶‰· *cascade08‰·Š·*cascade08Š·· *cascade08·‘·*cascade08‘·’· *cascade08’·•·*cascade08•·–· *cascade08–·™·*cascade08™·š· *cascade08š··*cascade08·£· *cascade08£·¤· *cascade08¤·À· *cascade08À·Ã·*cascade08Ã·Æ· *cascade08Æ·Ç· *cascade08Ç·É· *cascade08É·Í·*cascade08Í·ô· *cascade08ô·Š¸ *cascade08Š¸‹¸*cascade08‹¸‘¸ *cascade08‘¸¥¸*cascade08¥¸­¸ *cascade08­¸°¸*cascade08°¸³¸ *cascade08³¸´¸ *cascade08´¸µ¸*cascade08µ¸·¸ *cascade08·¸¸¸*cascade08¸¸º¸ *cascade08º¸»¸*cascade08»¸¾¸ *cascade08¾¸„¹*cascade08„¹†¹ *cascade08†¹©¹*cascade08©¹«¹ *cascade08«¹¶¹ *cascade08¶¹·¹*cascade08·¹¸¹ *cascade08¸¹¹¹ *cascade08¹¹º¹ *cascade08º¹¼¹*cascade08¼¹¾¹ *cascade08¾¹À¹*cascade08À¹Á¹ *cascade08Á¹Â¹ *cascade08Â¹È¹*cascade08È¹É¹ *cascade08É¹Î¹*cascade08Î¹Ñ¹ *cascade08Ñ¹Ú¹*cascade08Ú¹Ü¹ *cascade08Ü¹ß¹*cascade08ß¹â¹ *cascade08â¹ã¹*cascade08ã¹é¹ *cascade08é¹ö¹ *cascade08ö¹÷¹*cascade08÷¹…º *cascade08…ºˆº*cascade08ˆºŒº *cascade08Œº›º *cascade08›ºœº *cascade08œºº*cascade08º¤º *cascade08¤º¸º*cascade08¸º¹º*cascade08¹ººº*cascade08ººßº *cascade08ßº»*cascade08»”»*cascade08”»—» *cascade08—»¦» *cascade08¦»ª»*cascade08ª»¬» *cascade08¬»­» *cascade08­»ï» *cascade08ï»ù» *cascade08ù»ú»*cascade08ú»ı» *cascade08ı»€¼ *cascade08€¼¼ *cascade08¼“¼*cascade08“¼Ÿ¼ *cascade08Ÿ¼ ¼ *cascade08 ¼¡¼*cascade08¡¼¯¼ *cascade08¯¼°¼ *cascade08°¼±¼*cascade08±¼¸¼ *cascade08¸¼Ç¼ *cascade08Ç¼È¼*cascade08È¼Ü¼ *cascade08Ü¼ß¼*cascade08ß¼ó¼ *cascade08ó¼ö¼*cascade08ö¼ ½ *cascade08 ½¡½*cascade08¡½¬½ *cascade08¬½±½*cascade08±½²½ *cascade08²½½½*cascade08½½¾½ *cascade08¾½ª¾ *cascade08ª¾«¾*cascade08«¾µ¾ *cascade08µ¾¿¾*cascade08¿¾Á¾ *cascade08Á¾È¾*cascade08È¾É¾ *cascade08É¾Ñ¾*cascade08Ñ¾Ò¾ *cascade08Ò¾Ó¾*cascade08Ó¾×¾ *cascade08×¾Ù¾ *cascade08Ù¾İ¾*cascade08İ¾Ş¾ *cascade08Ş¾é¾*cascade08é¾ê¾ *cascade08ê¾í¾*cascade08í¾î¾ *cascade08î¾ñ¾ *cascade08ñ¾ò¾*cascade08ò¾¿ *cascade08¿¿ *cascade08¿”¿ *cascade08”¿—¿*cascade08—¿™¿ *cascade08™¿š¿*cascade08š¿›¿ *cascade08›¿¨¿*cascade08¨¿³¿ *cascade08³¿´¿ *cascade08´¿»¿*cascade08»¿½¿ *cascade08½¿À¿*cascade08À¿Ë¿ *cascade08Ë¿Ì¿*cascade08Ì¿Ğ¿ *cascade08Ğ¿Ù¿*cascade08Ù¿Ú¿ *cascade08Ú¿Û¿ *cascade08Û¿Ş¿*cascade08Ş¿á¿ *cascade08á¿â¿ *cascade08â¿û¿*cascade08û¿ş¿ *cascade08ş¿‰À*cascade08‰ÀŠÀ *cascade08ŠÀÀ*cascade08ÀŸÀ *cascade08ŸÀªÀ *cascade08ªÀ«À*cascade08«À¼À *cascade08¼À½À *cascade08½ÀÁÀ*cascade08ÁÀÂÀ *cascade08ÂÀÌÀ*cascade08ÌÀÍÀ *cascade08ÍÀİÀ *cascade08İÀßÀ*cascade08ßÀëÀ *cascade08ëÀìÀ *cascade08ìÀôÀ *cascade08ôÀõÀ*cascade08õÀ€Á *cascade08€ÁÁ *cascade08Á‡Á *cascade08‡ÁˆÁ*cascade08ˆÁ“Á *cascade08“Á”Á *cascade08”Á¨Á*cascade08¨Á©Á *cascade08©Á­Á*cascade08­Á®Á *cascade08®ÁİÁ *cascade08İÁáÁ*cascade08áÁèÁ *cascade08èÁëÁ *cascade08ëÁ‚Â *cascade08‚Â„Â*cascade08„ÂŠÂ *cascade08ŠÂÂ*cascade08Â«Â *cascade08«Â­Â*cascade08­Â®Â *cascade08®Â°Â*cascade08°Â¶Â *cascade08¶ÂºÂ*cascade08ºÂÖÂ *cascade08ÖÂ×Â*cascade08×ÂØÂ *cascade08ØÂÛÂ*cascade08ÛÂñÂ *cascade08ñÂıÂ *cascade08ıÂşÂ*cascade08şÂÃ *cascade08ÃŒÃ *cascade08ŒÃÃ*cascade08Ã²Ã *cascade08²Ã³Ã*cascade08³ÃÓÃ *cascade08ÓÃØÃ*cascade08ØÃÚÃ *cascade08ÚÃñÃ*cascade08ñÃˆÄ *cascade08ˆÄ‘Ä *cascade08‘Ä•Ä*cascade08•Ä–Ä *cascade08–Ä²Ä*cascade08²ÄµÄ*cascade08µÄ¶Ä *cascade08¶Ä¸Ä*cascade08¸Ä½Ä *cascade08½ÄÒÄ *cascade08ÒÄÕÄ*cascade08ÕÄöÄ *cascade08öÄ÷Ä*cascade08÷ÄƒÅ *cascade08ƒÅ„Å *cascade0823file:///d:/erandRunning-front/pages/index/index.vue