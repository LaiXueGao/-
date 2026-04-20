ı‰<template>
	<view class="container">
		<!-- é¡¶éƒ¨ç­›é€‰æ  -->
		<view class="filter-bar">
			<scroll-view class="tab-scroll" scroll-x show-scrollbar="false">
				<view 
					v-for="(tab, index) in tabs" 
					:key="index"
					class="tab-item"
					:class="{'active': currentTab === index}"
					@click="switchTab(index)"
				>
					<text class="tab-text">{{ tab.name }}</text>
					<view v-if="tab.count > 0" class="tab-badge">{{ tab.count }}</view>
					<view v-if="currentTab === index" class="tab-indicator"></view>
				</view>
			</scroll-view>
		</view>

		<!-- è®¢å•åˆ—è¡¨ -->
		<scroll-view class="order-list" scroll-y @scrolltolower="loadMore">
			<view v-if="orderList.length > 0">
				<view 
					v-for="(order, index) in orderList" 
					:key="index"
					class="order-card"
					@click="goToDetail(order)"
				>
					<!-- è®¢å•å¤´éƒ¨ -->
					<view class="order-header">
						<view class="header-left">
							<view class="order-type" :class="'type-' + order.type">
								{{ getTypeText(order.type) }}
							</view>
							<text class="order-no">{{ order.orderNo }}</text>
						</view>
						<view class="order-status" :class="'status-' + order.status">
							{{ getStatusText(order.status) }}
						</view>
					</view>

					<!-- è·¯çº¿ä¿¡æ¯ -->
					<view class="route-info">
						<view class="route-item">
							<view class="route-dot pickup"></view>
							<view class="route-detail">
								<text class="route-name">{{ order.pickupName }}</text>
								<text class="route-address">{{ order.pickupAddress }}</text>
								<text class="route-phone">{{ order.pickupPhone }}</text>
							</view>
						</view>
						<view class="route-line"></view>
						<view class="route-item">
							<view class="route-dot delivery"></view>
							<view class="route-detail">
								<text class="route-name">{{ order.deliveryName }}</text>
								<text class="route-address">{{ order.deliveryAddress }}</text>
								<text class="route-phone">{{ order.deliveryPhone }}</text>
							</view>
						</view>
					</view>

					<!-- è®¢å•ä¿¡æ¯ -->
					<view class="order-info">
						<view class="info-item">
							<text class="info-icon">ğŸ•</text>
							<text class="info-text">{{ order.createTime }}</text>
						</view>
						<view class="info-item">
							<text class="info-icon">ğŸ“</text>
							<text class="info-text">{{ order.distance }}km</text>
						</view>
						<view class="info-item">
							<text class="info-icon">ğŸ’°</text>
							<text class="info-price">Â¥{{ order.income }}</text>
						</view>
					</view>

					<!-- æ“ä½œæŒ‰é’® -->
					<view class="order-actions" v-if="showActions(order)">
						<view 
							v-if="order.status === 'pending'" 
							class="slider-container"
						>
							<view class="slider-text">å³æ»‘æ¥å•</view>
							<view 
								class="slider-handle" 
								:style="{ transform: 'translateX(' + order.slideX + 'px)' }"
								@touchstart.stop.prevent="onSlideStart($event, order)"
								@touchmove.stop.prevent="onSlideMove($event, order)"
								@touchend.stop.prevent="onSlideEnd($event, order)"
							>
								<text class="slider-icon">âœ</text>
							</view>
						</view>
						
						<button 
							v-if="order.status === 'accepted'" 
							class="btn btn-primary btn-full"
							@click.stop="startPickup(order)"
						>
							å¼€å§‹å–è´§
						</button>
					</view>
				</view>
			</view>

			<!-- ç©ºçŠ¶æ€ -->
			<view v-else class="empty-state">
				<text class="empty-icon">ğŸ“¦</text>
				<text class="empty-text">æš‚æ— è®¢å•</text>
			</view>

			<!-- åŠ è½½æ›´å¤š -->
			<view v-if="hasMore && orderList.length > 0" class="loading-more">
				<text class="loading-text">åŠ è½½ä¸­...</text>
			</view>
			<view v-else-if="!hasMore && orderList.length > 0" class="no-more">
				<text class="no-more-text">æ²¡æœ‰æ›´å¤šäº†</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				currentTab: 0,
				tabs: [
					{ name: 'å¾…æ¥å•', status: 'pending', count: 0 },
					{ name: 'å¾…å–è´§', status: 'accepted', count: 0 },
					{ name: 'é…é€ä¸­', status: 'picking', count: 0 }, // Status 3 (Picked Up) -> Delivering
					{ name: 'å·²å®Œæˆ', status: 'delivering', count: 0 } // Status 4 (Delivered) -> Completed
				],
				orderList: [],
				page: 1,
				pageSize: 10,
				hasMore: true,
				loading: false
			}
		},
		
		onLoad(options) {
			if (options.status) {
				const statusIndex = this.tabs.findIndex(tab => tab.status === options.status);
				if (statusIndex !== -1) {
					this.currentTab = statusIndex;
				}
			}
		},

		onShow() {
			// æ¯æ¬¡æ˜¾ç¤ºé¡µé¢åˆ·æ–°åˆ—è¡¨
			this.page = 1;
			this.orderList = [];
			this.loadOrderList();
		},
		
		methods: {
			// åˆ‡æ¢æ ‡ç­¾
			switchTab(index) {
				this.currentTab = index;
				this.page = 1;
				this.orderList = [];
				this.hasMore = true;
				this.loadOrderList();
			},
			
			// åŠ è½½è®¢å•åˆ—è¡¨
			loadOrderList() {
				if (this.loading) return;
				this.loading = true;
				uni.showLoading({ title: 'åŠ è½½ä¸­...' });
				
				const statusMap = {
					'all': null,
					'pending': 1,
					'accepted': 2,
					'picking': 3,
					'delivering': 4
				};
				const currentStatusStr = this.tabs[this.currentTab].status;
				const status = statusMap[currentStatusStr];

				const params = {
					page: this.page,
					pageSize: this.pageSize,
					status: status
				};

				deliveryApi.getOrderList(params).then(res => {
					uni.hideLoading();
					this.loading = false;
					
					const list = res.list || res.records || [];
					const mappedList = list.map(item => this.mapOrder(item));
					
					if (this.page === 1) {
						this.orderList = mappedList;
					} else {
						this.orderList = [...this.orderList, ...mappedList];
					}
					
					this.hasMore = list.length >= this.pageSize;
				}).catch(err => {
					uni.hideLoading();
					this.loading = false;
					uni.showToast({ title: 'åŠ è½½å¤±è´¥', icon: 'none' });
				});
			},
			
			mapOrder(item) {
				let pickup = {};
				let delivery = {};
				
				const parseAddr = (jsonVal) => {
					if (!jsonVal) return {};
					if (typeof jsonVal === 'object') return jsonVal;
					try {
						return JSON.parse(jsonVal);
					} catch (e) {
						// If parsing fails, interpret string as the address itself
						return { detailAddress: jsonVal };
					}
				};

				pickup = parseAddr(item.pickupAddressJson || item.pickup_address_json);
				delivery = parseAddr(item.deliveryAddressJson || item.delivery_address_json);

				return {
					id: item.id,
					orderNo: item.orderNo || item.id,
					type: this.mapType(item.serviceType || item.service_type), 
					status: this.mapStatus(item.status),
					pickupName: pickup.contactName || pickup.contact_name || pickup.name || pickup.userName || item.pickupName || 'å®¢æˆ·',
					pickupAddress: ((pickup.addressName || pickup.address_name || pickup.address || '') + ' ' + (pickup.detailAddress || pickup.detail_address || '')).trim() || item.pickupAddress || 'åœ°å€ä¿¡æ¯ç¼ºå¤±',
					pickupPhone: pickup.contactPhone || pickup.contact_phone || pickup.phone || item.pickupPhone || 'æ— ç”µè¯',
					deliveryName: delivery.contactName || delivery.contact_name || delivery.name || delivery.userName || item.deliveryName || 'å®¢æˆ·',
					deliveryAddress: ((delivery.addressName || delivery.address_name || delivery.address || '') + ' ' + (delivery.detailAddress || delivery.detail_address || '')).trim() || item.deliveryAddress || 'åœ°å€ä¿¡æ¯ç¼ºå¤±',
					deliveryPhone: delivery.contactPhone || delivery.contact_phone || delivery.phone || item.deliveryPhone || 'æ— ç”µè¯',
					createTime: item.createTime || item.createdAt || item.created_at,
					distance: item.distance || '0',
					income: item.income || item.totalAmount || item.total_amount,
					// æ»‘åŠ¨ç›¸å…³
					slideX: 0,
					startX: 0
				};
			},

			mapType(type) {
				// DB: 1:å¸®æˆ‘ä¹° 2:å–å¿«é€’ 3:å…¶å®ƒ
				const map = { 1: 'purchase', 2: 'pickup', 3: 'other' };
				return map[type] || 'other';
			},

			mapStatus(status) {
				// DB: 1:å¾…æ¥å• 2:å·²æ¥å• 3:å·²å–ä»¶ 4:å·²é€è¾¾ 5:å·²å–æ¶ˆ
				const map = { 
					1: 'pending', 
					2: 'accepted', 
					3: 'delivering', // 3 is Picked Up, so Delivering
					4: 'completed',  // 4 is Delivered, so Completed
					5: 'cancelled'
				};
				return map[status] || 'pending';
			},
			
			// åŠ è½½æ›´å¤š
			loadMore() {
				if (!this.hasMore || this.loading) return;
				this.page++;
				this.loadOrderList();
			},
			
			// æ˜¾ç¤ºæ“ä½œæŒ‰é’®
			showActions(order) {
				return ['pending', 'accepted'].includes(order.status);
			},
			
			// æ‹’ç»è®¢å•é€»è¾‘å·²ç§»é™¤
			
			// æ»‘åŠ¨å¼€å§‹
			onSlideStart(e, order) {
				if (order.status !== 'pending') return;
				order.startX = e.touches[0].clientX;
				order.startSlideX = order.slideX || 0;
			},
			
			// æ»‘åŠ¨ä¸­
			onSlideMove(e, order) {
				if (order.status !== 'pending') return;
				const deltaX = e.touches[0].clientX - order.startX;
				let newX = order.startSlideX + deltaX;
				
				// é™åˆ¶æ»‘åŠ¨èŒƒå›´ (å‡è®¾æœ€å¤§æ»‘åŠ¨è·ç¦»240pxï¼Œé¢„ç•™ä¸€ç‚¹è¾¹è·)
				const maxSlide = 240; 
				if (newX < 0) newX = 0;
				if (newX > maxSlide) newX = maxSlide;
				
				order.slideX = newX;
			},
			
			// æ»‘åŠ¨ç»“æŸ
			onSlideEnd(e, order) {
				if (order.status !== 'pending') return;
				const threshold = 180; // è§¦å‘é˜ˆå€¼
				
				if (order.slideX >= threshold) {
					// è¾¾åˆ°é˜ˆå€¼ï¼Œæ¥å•
					order.slideX = 240; // é”å®šåœ¨æœ«ç«¯
					this.acceptOrder(order);
				} else {
					// æœªè¾¾åˆ°é˜ˆå€¼ï¼Œå›å¼¹
					// å¯ä»¥åŠ ä¸€ä¸ªç®€å•çš„åŠ¨ç”»æ•ˆæœï¼Œè¿™é‡Œç›´æ¥é‡ç½®
					// ä¸ºæ›´å¹³æ»‘ä½“éªŒï¼Œå¯ä»¥ä½¿ç”¨ nextTick æˆ– setTimeout
					this.$nextTick(() => {
						order.slideX = 0;
					});
				}
			},
			
			// æ¥å—è®¢å•
			acceptOrder(order) {
				// ç›´æ¥è°ƒç”¨æ¥å£ï¼Œä¸éœ€è¦å†æ¬¡å¼¹çª—ï¼Œå› ä¸ºæ»‘åŠ¨æœ¬èº«å°±æ˜¯ç¡®è®¤è¡Œä¸º
				uni.showLoading({ title: 'å¤„ç†ä¸­...' });
				deliveryApi.acceptOrder(order.id).then(() => {
					uni.hideLoading();
					uni.showToast({ title: 'æ¥å•æˆåŠŸ', icon: 'success' });
					this.refreshList();
				}).catch(() => {
					uni.hideLoading();
					// å¤±è´¥é‡ç½®æ»‘å—
					order.slideX = 0;
				});
			},
			
			refreshList() {
				this.page = 1;
				this.orderList = [];
				this.loadOrderList();
			},
			
			// å¼€å§‹å–è´§
			startPickup(order) {
				// è·³è½¬åˆ°è¯¦æƒ…é¡µå»æ“ä½œï¼Œæˆ–è€…å¼¹çª—ç¡®è®¤
				this.goToDetail(order);
			},
			
			// æŸ¥çœ‹è¯¦æƒ…
			goToDetail(order) {
				uni.navigateTo({
					url: `/pages/delivery/orders/detail?id=${order.id}`
				});
			},
			
			// è·å–ç±»å‹æ–‡æœ¬
			getTypeText(type) {
				const map = {
					'purchase': 'å¸®æˆ‘ä¹°',
					'pickup': 'å–å¿«é€’',
					'other': 'å…¶å®ƒ'
				};
				return map[type] || 'å…¶å®ƒ';
			},
			
			// è·å–çŠ¶æ€æ–‡æœ¬
			getStatusText(status) {
				const map = {
					'pending': 'å¾…æ¥å•',
					'accepted': 'å¾…å–è´§',
					'delivering': 'é…é€ä¸­',
					'completed': 'å·²å®Œæˆ',
					'cancelled': 'å·²å–æ¶ˆ'
				};
				return map[status] || status;
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: linear-gradient(180deg, #FFF5F0 0%, #F5F5F5 100%);
		display: flex;
		flex-direction: column;
	}

	/* ç­›é€‰æ  */
	.filter-bar {
		background: #FFFFFF;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
		position: sticky;
		top: 0;
		z-index: 10;
	}

	.tab-scroll {
		white-space: nowrap;
	}

	.tab-item {
		display: inline-block;
		padding: 16px 20px;
		position: relative;
		transition: all 0.3s;
	}

	.tab-text {
		font-size: 15px;
		color: #666666;
		font-weight: 500;
	}

	.tab-item.active .tab-text {
		color: #FF6B35;
		font-weight: 600;
	}

	.tab-badge {
		position: absolute;
		top: 10px;
		right: 10px;
		min-width: 18px;
		height: 18px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 9px;
		color: #FFFFFF;
		font-size: 11px;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 0 4px;
		font-weight: 600;
	}

	.tab-indicator {
		position: absolute;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 40px;
		height: 3px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 2px;
	}

	/* è®¢å•åˆ—è¡¨ */
	.order-list {
		flex: 1;
		padding: 16px;
	}

	.order-card {
		background: #FFFFFF;
		border-radius: 16px;
		padding: 16px;
		margin-bottom: 16px;
		box-shadow: 0 2px 12px rgba(255, 107, 53, 0.06);
		transition: all 0.3s;
	}

	.order-card:active {
		transform: scale(0.98);
	}

	/* è®¢å•å¤´éƒ¨ */
	.order-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding-bottom: 12px;
		border-bottom: 1px solid #F5F5F5;
		margin-bottom: 12px;
	}

	.header-left {
		display: flex;
		align-items: center;
		flex: 1;
		gap: 10px;
	}

	.order-type {
		padding: 4px 10px;
		border-radius: 12px;
		font-size: 12px;
		font-weight: 600;
	}

	.order-type.type-delivery {
		background: linear-gradient(135deg, #FFF5F0 0%, #FFE8DC 100%);
		color: #FF6B35;
	}

	.order-type.type-purchase {
		background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
		color: #2196F3;
	}

	.order-type.type-other {
		background: linear-gradient(135deg, #F3E5F5 0%, #E1BEE7 100%);
		color: #9C27B0;
	}

	.order-type.type-pickup {
		background: linear-gradient(135deg, #E0F2F1 0%, #B2DFDB 100%);
		color: #00796B;
	}

	.order-no {
		font-size: 13px;
		color: #999999;
		flex: 1;
	}

	.order-status {
		padding: 4px 12px;
		border-radius: 12px;
		font-size: 12px;
		font-weight: 600;
	}

	.order-status.status-pending {
		background: linear-gradient(135deg, #FFF9C4 0%, #FFF59D 100%);
		color: #F57C00;
	}

	.order-status.status-accepted {
		background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
		color: #1976D2;
	}

	.order-status.status-picking {
		background: linear-gradient(135deg, #E0F2F1 0%, #B2DFDB 100%);
		color: #00796B;
	}

	.order-status.status-delivering {
		background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 100%);
		color: #388E3C;
	}

	.order-status.status-completed {
		background: linear-gradient(135deg, #F5F5F5 0%, #E0E0E0 100%);
		color: #757575;
	}

	/* è·¯çº¿ä¿¡æ¯ */
	.route-info {
		margin-bottom: 12px;
	}

	.route-item {
		display: flex;
		align-items: flex-start;
		margin-bottom: 8px;
	}

	.route-dot {
		width: 24px;
		height: 24px;
		border-radius: 50%;
		margin-right: 12px;
		flex-shrink: 0;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 12px;
		color: #FFFFFF;
		font-weight: 600;
	}

	.route-dot.pickup {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
	}

	.route-dot.delivery {
		background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
	}

	.route-detail {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 4px;
	}

	.route-name {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
	}

	.route-address {
		font-size: 13px;
		color: #666666;
		line-height: 1.4;
	}

	.route-phone {
		font-size: 12px;
		color: #999999;
	}

	.route-line {
		width: 2px;
		height: 16px;
		background: linear-gradient(180deg, #FF6B35 0%, #4CAF50 100%);
		margin-left: 11px;
		margin-bottom: 4px;
	}

	/* è®¢å•ä¿¡æ¯ */
	.order-info {
		display: flex;
		justify-content: space-between;
		padding: 10px 12px;
		background: linear-gradient(135deg, #FFF9F5 0%, #FFFFFF 100%);
		border-radius: 8px;
		margin-bottom: 12px;
	}

	.info-item {
		display: flex;
		align-items: center;
		gap: 6px;
	}

	.info-icon {
		font-size: 14px;
	}

	.info-text {
		font-size: 13px;
		color: #666666;
	}

	.info-price {
		font-size: 16px;
		font-weight: 600;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		-webkit-background-clip: text;
		-webkit-text-fill-color: transparent;
		background-clip: text;
	}

	/* æ“ä½œæŒ‰é’® */
	.order-actions {
		display: flex;
		justify-content: flex-end;
		gap: 10px;
		padding-top: 12px;
		border-top: 1px solid #F5F5F5;
	}

	.btn {
		height: 32px;
		line-height: 32px;
		padding: 0 16px;
		border-radius: 16px;
		font-size: 13px;
		border: none;
	}

	.btn-outline {
		background: #FFFFFF;
		color: #FF6B35;
		border: 1px solid #FF6B35;
	}

	.btn-primary {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
	}

	.btn-full {
		flex: 1;
	}

	/* æ»‘åŠ¨æ¥å•æ ·å¼ */
	.slider-container {
		position: relative;
		width: 100%;
		height: 48px;
		background: #F5F5F5;
		border-radius: 24px;
		overflow: hidden;
		display: flex;
		align-items: center;
		margin-top: 10px;
	}

	.slider-text {
		position: absolute;
		width: 100%;
		text-align: center;
		font-size: 14px;
		color: #999999;
		z-index: 1;
		pointer-events: none; /* è®©ç‚¹å‡»ç©¿é€æ–‡æœ¬ */
	}

	.slider-handle {
		position: absolute;
		left: 2px;
		top: 2px;
		width: 44px;
		height: 44px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 2;
		box-shadow: 0 2px 6px rgba(255, 107, 53, 0.3);
		/* æ·»åŠ è¿‡æ¸¡æ•ˆæœä¼šæ›´å¹³æ»‘ï¼Œä½†æ‹–åŠ¨æ—¶éœ€è¦ç¦ç”¨è¿‡æ¸¡ */
	}

	.slider-icon {
		color: #FFFFFF;
		font-size: 16px;
		font-weight: bold;
	}

	/* ç©ºçŠ¶æ€ */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 100px 20px;
	}

	.empty-icon {
		font-size: 60px;
		margin-bottom: 16px;
	}

	.empty-text {
		font-size: 15px;
		color: #999999;
	}

	/* åŠ è½½çŠ¶æ€ */
	.loading-more,
	.no-more {
		text-align: center;
		padding: 20px;
	}

	.loading-text,
	.no-more-text {
		font-size: 13px;
		color: #999999;
	}
</style>Ş *cascade08Şâ*cascade08âœ *cascade08œ¢*cascade08¢£ *cascade08£¤*cascade08¤¥ *cascade08¥¦*cascade08¦§ *cascade08§¨*cascade08¨« *cascade08«¬*cascade08¬­ *cascade08­µ*cascade08µ½ *cascade08½Ã*cascade08ÃÅ *cascade08ÅÆ*cascade08ÆÇ *cascade08ÇÈ*cascade08ÈÊ *cascade08ÊÍ*cascade08ÍĞ *cascade08ĞÒ*cascade08ÒÓ *cascade08ÓÕ*cascade08ÕÖ *cascade08Öê*cascade08êñ *cascade08ñø*cascade08ø€ *cascade08€—*cascade08—  *cascade08 ¢*cascade08¢£ *cascade08£ª*cascade08ª« *cascade08«°*cascade08°± *cascade08±¹*cascade08¹º *cascade08ºÂ*cascade08ÂÃ *cascade08ÃÜ*cascade08Üä *cascade08äù*cascade08ùú *cascade08úı*cascade08ı€ *cascade08€„*cascade08„† *cascade08†‡*cascade08‡‰ *cascade08‰Š*cascade08Š‹ *cascade08‹*cascade08‘ *cascade08‘–*cascade08–— *cascade08—š*cascade08š£ *cascade08£¨*cascade08¨© *cascade08©¯*cascade08¯± *cascade08±¹*cascade08¹» *cascade08»¾*cascade08¾¿ *cascade08¿Á*cascade08ÁÂ *cascade08ÂÒ*cascade08ÒÓ *cascade08Ó×*cascade08×à *cascade08àá*cascade08áâ *cascade08âå*cascade08åæ *cascade08æê*cascade08êï *cascade08ïğ*cascade08ğò *cascade08òş*cascade08ş€ *cascade08€ƒ*cascade08ƒ„ *cascade08„Œ*cascade08Œ” *cascade08”•*cascade08•¤ *cascade08¤¿ *cascade08¿Â*cascade08ÂÉ *cascade08ÉĞ *cascade08ĞÑ*cascade08ÑÓ *cascade08Ó×*cascade08×Ø *cascade08Øí*cascade08íÀ *cascade08Àî*cascade08îÃ *cascade08Ãé *cascade08éê*cascade08êü *cascade08ü… *cascade08… £  *cascade08£ ¤ *cascade08¤ ¶  *cascade08¶ ¼ *cascade08¼ Ü  *cascade08Ü İ *cascade08İ à  *cascade08à †!*cascade08†!•! *cascade08•!!*cascade08!¾! *cascade08¾!¿!*cascade08¿!Á! *cascade08Á!æ!*cascade08æ!±" *cascade08±"Å"*cascade08Å"×" *cascade08×"ª$*cascade08ª$¬$*cascade08¬$­$ *cascade08­$®$*cascade08®$¶$ *cascade08¶$…%*cascade08…%‘' *cascade08‘'È'*cascade08È'ı' *cascade08ı'€(*cascade08€(‚( *cascade08‚(( *cascade08(“) *cascade08“)œ) *cascade08œ))*cascade08)Ÿ) *cascade08Ÿ) )*cascade08 )¥) *cascade08¥)§)*cascade08§)©) *cascade08©)±)*cascade08±)³) *cascade08³)·)*cascade08·)Â)Â)Ã) *cascade08Ã)Å)*cascade08Å)Æ) *cascade08Æ)Ç)*cascade08Ç)È) *cascade08È)É)*cascade08É)Ê) *cascade08Ê)Ë)*cascade08Ë)Ì) *cascade08Ì)Í) *cascade08Í)Ğ) *cascade08Ğ)Ñ)*cascade08Ñ)Ò) *cascade08Ò)Ö)*cascade08Ö)×) *cascade08×)Ù)*cascade08Ù)Û) *cascade08Û)İ) *cascade08İ)Ş)*cascade08Ş)ã)*cascade08ã)ç)*cascade08ç)è) *cascade08è)é)*cascade08é)î) *cascade08î)ñ)*cascade08ñ)ò) *cascade08ò)õ)*cascade08õ)÷) *cascade08÷)ú)*cascade08ú)ı) *cascade08ı)‡**cascade08‡*ˆ* *cascade08ˆ***cascade08** *cascade08*’**cascade08’*“* *cascade08“*œ**cascade08œ** *cascade08*£**cascade08£*±* *cascade08±*Ì**cascade08Ì*Í* *cascade08Í*+*cascade08++ *cascade08+«+*cascade08«+¬+ *cascade08¬+³+*cascade08³+Æ+ *cascade08Æ+È+*cascade08È+É+ *cascade08É+Ê+*cascade08Ê+Í+ *cascade08Í+Î+*cascade08Î+Ï+ *cascade08Ï+Ñ+*cascade08Ñ+Ó+ *cascade08Ó+Ø+*cascade08Ø+Ú+ *cascade08Ú+Û+*cascade08Û+Ü+ *cascade08Ü+Ş+*cascade08Ş+ß+ *cascade08ß+à+*cascade08à+â+ *cascade08â+é+*cascade08é+ì+ *cascade08ì+í+*cascade08í+÷+ *cascade08÷+ø+*cascade08ø+ù+ *cascade08ù+û+*cascade08û+ü+ *cascade08ü+ÿ+*cascade08ÿ+€, *cascade08€,,*cascade08,„, *cascade08„,…,*cascade08…,†, *cascade08†,Š,*cascade08Š,Œ, *cascade08Œ,,*cascade08,, *cascade08,‘,*cascade08‘,’, *cascade08’,”,*cascade08”,•, *cascade08•,—,*cascade08—,˜, *cascade08˜,š,*cascade08š,›, *cascade08›,œ,*cascade08œ,, *cascade08, ,*cascade08 ,¡, *cascade08¡,¤,*cascade08¤,¦, *cascade08¦,©,*cascade08©,¯, *cascade08¯,¸,*cascade08¸,¹, *cascade08¹,º,*cascade08º,¿, *cascade08¿,À,*cascade08À,Á, *cascade08Á,Ó,*cascade08Ó,Ø, *cascade08Ø,Ù,*cascade08Ù,Ú, *cascade08Ú,Û,*cascade08Û,Ü, *cascade08Ü,ß,*cascade08ß,á, *cascade08á,å,*cascade08å,æ, *cascade08æ,ì,*cascade08ì,í, *cascade08í,î,*cascade08î,ô, *cascade08ô,ı,*cascade08ı,‚- *cascade08‚-‡-*cascade08‡-ˆ- *cascade08ˆ-‰-*cascade08‰-- *cascade08--*cascade08-‘- *cascade08‘-’-*cascade08’-–- *cascade08–-¶-*cascade08¶-½- *cascade08½-Ô-*cascade08Ô-Ö- *cascade08Ö-×-*cascade08×-Ø- *cascade08Ø-ß-*cascade08ß-á- *cascade08á-ã-*cascade08ã-ä- *cascade08ä-å-*cascade08å-æ- *cascade08æ-ç-*cascade08ç-ü- *cascade08ü-ÿ-*cascade08ÿ-‚. *cascade08‚.ƒ.*cascade08ƒ.…. *cascade08….†.*cascade08†.‡. *cascade08‡.ˆ.*cascade08ˆ.‰. *cascade08‰.‹.*cascade08‹.Œ. *cascade08Œ.–.*cascade08–.—. *cascade08—.š.*cascade08š.›. *cascade08›. .*cascade08 .¢. *cascade08¢.£.*cascade08£.¬. *cascade08¬.®.*cascade08®.¯. *cascade08¯.².*cascade08².³. *cascade08³.µ.*cascade08µ.¶. *cascade08¶.·.*cascade08·.º. *cascade08º.».*cascade08».½. *cascade08½.À.*cascade08À.Ç. *cascade08Ç.Ê.*cascade08Ê.Í. *cascade08Í.Ï.*cascade08Ï.Ñ. *cascade08Ñ.Ò.*cascade08Ò.Ô. *cascade08Ô.Õ.*cascade08Õ.×. *cascade08×.Ø.*cascade08Ø.Û. *cascade08Û.ğ.*cascade08ğ.ñ. *cascade08ñ.û.*cascade08û.ü. *cascade08ü.ı.*cascade08ı.‚/ *cascade08‚/„/*cascade08„/‰/ *cascade08‰/‹/*cascade08‹// *cascade08//*cascade08/’/ *cascade08’/—/*cascade08—/œ/ *cascade08œ/¢/*cascade08¢/¨/ *cascade08¨/Ù/ *cascade08Ù/Ú/*cascade08Ú/Û/ *cascade08Û/İ/*cascade08İ/ß/ *cascade08ß/à/*cascade08à/á/ *cascade08á/â/*cascade08â/ä/ *cascade08ä/æ/*cascade08æ/ç/ *cascade08ç/è/*cascade08è/é/ *cascade08é/í/*cascade08í/î/ *cascade08î/ï/*cascade08ï/ğ/ *cascade08ğ/ñ/*cascade08ñ/ò/ *cascade08ò/ô/*cascade08ô/õ/ *cascade08õ/÷/*cascade08÷/ø/ *cascade08ø/„0*cascade08„0†0 *cascade08†0Œ0*cascade08Œ00 *cascade080’0*cascade08’0“0 *cascade08“0—0*cascade08—00 *cascade080¡0*cascade08¡0¢0 *cascade08¢0§0*cascade08§0¨0 *cascade08¨0©0*cascade08©0¬0 *cascade08¬0¯0*cascade08¯0±0 *cascade08±0³0*cascade08³0´0 *cascade08´0º0*cascade08º0»0 *cascade08»0¿0*cascade08¿0À0 *cascade08À0Á0*cascade08Á0Ã0 *cascade08Ã0Æ0*cascade08Æ0É0 *cascade08É0Ó0*cascade08Ó0Ô0 *cascade08Ô0à0*cascade08à0á0 *cascade08á0â0*cascade08â0ã0 *cascade08ã0ë0*cascade08ë0î0 *cascade08î0ï0*cascade08ï0ğ0 *cascade08ğ0ñ0*cascade08ñ0õ0 *cascade08õ0ù0*cascade08ù0€1 *cascade08€1‚1*cascade08‚1ƒ1 *cascade08ƒ1„1*cascade08„1…1 *cascade08…1‡1*cascade08‡1ˆ1 *cascade08ˆ11*cascade0811 *cascade081Ÿ1*cascade08Ÿ1 1 *cascade08 1¡1*cascade08¡1¢1 *cascade08¢1¨1*cascade08¨1ª1 *cascade08ª1«1*cascade08«1­1 *cascade08­1°1*cascade08°1±1 *cascade08±1¶1*cascade08¶1·1 *cascade08·1¿1*cascade08¿1À1 *cascade08À1Â1*cascade08Â1Ë1 *cascade08Ë1Ì1*cascade08Ì1Î1 *cascade08Î1×1*cascade08×1Ø1 *cascade08Ø1Ú1*cascade08Ú1Û1 *cascade08Û1â1*cascade08â1ã1 *cascade08ã1æ1*cascade08æ1ì1 *cascade08ì1î1*cascade08î1ò1 *cascade08ò1÷1*cascade08÷1ş1 *cascade08ş1ÿ1*cascade08ÿ1„2 *cascade08„2‹2*cascade08‹2–2 *cascade08–2˜2*cascade08˜2™2 *cascade08™22*cascade082Ÿ2 *cascade08Ÿ2 2*cascade08 2¢2 *cascade08¢2¤2*cascade08¤2¥2 *cascade08¥2±2*cascade08±2¶2 *cascade08¶2¸2*cascade08¸2º2 *cascade08º2½2*cascade08½2¿2 *cascade08¿2Å2*cascade08Å2Æ2 *cascade08Æ2È2*cascade08È2Ê2 *cascade08Ê2Ë2*cascade08Ë2Ì2 *cascade08Ì2Î2*cascade08Î2ã2 *cascade08ã2æ2*cascade08æ2è2 *cascade08è2é2*cascade08é2ê2 *cascade08ê2ë2*cascade08ë2ì2 *cascade08ì2í2*cascade08í2î2 *cascade08î2ñ2*cascade08ñ2ò2 *cascade08ò2ó2*cascade08ó2ô2 *cascade08ô2û2*cascade08û2ı2 *cascade08ı23*cascade083†3 *cascade08†3ˆ3*cascade08ˆ3‰3 *cascade08‰3Š3*cascade08Š3‹3 *cascade08‹33*cascade083‘3 *cascade08‘3“3*cascade08“3•3 *cascade08•3—3*cascade08—3˜3 *cascade08˜3š3*cascade08š3›3 *cascade08›3 3*cascade08 3¢3 *cascade08¢3£3*cascade08£3«3 *cascade08«3·3*cascade08·3½3 *cascade08½3¾3*cascade08¾3À3 *cascade08À3Á3*cascade08Á3Ã3 *cascade08Ã3Ä3*cascade08Ä3Ô3 *cascade08Ô3Õ3*cascade08Õ3×3 *cascade08×3Ø3*cascade08Ø3Ú3 *cascade08Ú3à3*cascade08à3ë3*cascade08ë3ù3 *cascade08ù34*cascade084„4 *cascade08„4•4 *cascade08•4ª4*cascade08ª4«4 *cascade08«4¬4 *cascade08¬4­4*cascade08­4»4 *cascade08»4¾4*cascade08¾4¿4 *cascade08¿4Ä4*cascade08Ä4É4 *cascade08É4Ö4*cascade08Ö4é4 *cascade08é4–5*cascade08–5¸5*cascade08¸5¹5*cascade08¹5º5 *cascade08º5¼5*cascade08¼5½5 *cascade08½5Ä5*cascade08Ä5Æ5 *cascade08Æ5Ç5*cascade08Ç5È5 *cascade08È5Ê5*cascade08Ê5Ë5 *cascade08Ë5Ó5*cascade08Ó5é5 *cascade08é5ë5*cascade08ë5ò5 *cascade08ò5ó5 *cascade08ó5ù5 *cascade08ù5ı5*cascade08ı5ˆ6 *cascade08ˆ66 *cascade086”6*cascade08”6˜6 *cascade08˜6¦6 *cascade08¦6ª6 *cascade08ª6·6*cascade08·6¾6 *cascade08¾6Á6*cascade08Á6Â6 *cascade08Â6Å6*cascade08Å6Ë6 *cascade08Ë6Ö6 *cascade08Ö6İ6*cascade08İ6ä6 *cascade08ä6ó6*cascade08ó6÷6 *cascade08÷6‰7*cascade08‰77 *cascade087 7*cascade08 7¡7 *cascade08¡7µ7 *cascade08µ7ä7*cascade08ä7ô7*cascade08ô7„8*cascade08„8‰8 *cascade08‰8’8*cascade08’8“8 *cascade08“8¨8 *cascade08¨8Ù8*cascade08Ù8ÿ8*cascade08ÿ8€9*cascade08€99 *cascade089ƒ9*cascade08ƒ9„9 *cascade08„9†9*cascade08†9‡9 *cascade08‡9Š9*cascade08Š9‹9 *cascade08‹99*cascade0899 *cascade0899*cascade089‘9 *cascade08‘9“9*cascade08“9”9 *cascade08”9œ9*cascade08œ9´9 *cascade08´9¶9*cascade08¶9¿9 *cascade08¿9À9 *cascade08À9Æ9 *cascade08Æ9Ê9*cascade08Ê9×9 *cascade08×9Ş9 *cascade08Ş9ã9*cascade08ã9ç9 *cascade08ç9÷9 *cascade08÷9û9 *cascade08û9ˆ:*cascade08ˆ:‘: *cascade08‘:”:*cascade08”:•: *cascade08•:˜:*cascade08˜:: *cascade08:«: *cascade08«:²:*cascade08²:¹: *cascade08¹:È:*cascade08È:Ì: *cascade08Ì:à:*cascade08à:å: *cascade08å:÷:*cascade08÷:ø: *cascade08ø:; *cascade08;Á;*cascade08Á;Ó;*cascade08Ó;å;*cascade08å;ê; *cascade08ê;ó;*cascade08ó;ô; *cascade08ô;‡< *cascade08‡<–<*cascade08–<»<*cascade08»<Ì< *cascade08Ì<Õ<*cascade08Õ<Ö< *cascade08Ö<ğ<*cascade08ğ<ñ< *cascade08ñ<‚=*cascade08‚=ƒ= *cascade08ƒ=†=*cascade08†=‡= *cascade08‡=Œ=*cascade08Œ== *cascade08== *cascade08=‘=*cascade08‘=“= *cascade08“=”=*cascade08”=•= *cascade08•=›=*cascade08›=œ= *cascade08œ=Ÿ=*cascade08Ÿ= = *cascade08 =£=*cascade08£=Ø=*cascade08Ø=ñ= *cascade08ñ=ò= *cascade08ò=ö=*cascade08ö=ø= *cascade08ø=ş= *cascade08ş=> *cascade08>…>*cascade08…>“> *cascade08“>œ>*cascade08œ>Ÿ> *cascade08Ÿ>¥>*cascade08¥>ª> *cascade08ª>·> *cascade08·>¹> *cascade08¹>º>*cascade08º>»> *cascade08»>¼> *cascade08¼>¾>*cascade08¾>¿> *cascade08¿>Ä>*cascade08Ä>Æ> *cascade08Æ>Ç> *cascade08Ç>Ë> *cascade08Ë>Ì>*cascade08Ì>Í> *cascade08Í>Ñ>*cascade08Ñ>Ø> *cascade08Ø>İ>*cascade08İ>û> *cascade08û>ü> *cascade08ü>ş>*cascade08ş>ÿ> *cascade08ÿ>‡?*cascade08‡?‰? *cascade08‰?Š?*cascade08Š?? *cascade08?¡?*cascade08¡?¤? *cascade08¤?¨? *cascade08¨?©?*cascade08©?®? *cascade08®?·?*cascade08·?º? *cascade08º?Ã?*cascade08Ã?Æ? *cascade08Æ?Ï?*cascade08Ï?Ò? *cascade08Ò?Û?*cascade08Û?Ş? *cascade08Ş?ç?*cascade08ç?”@ *cascade08”@•@ *cascade08•@­@ *cascade08­@°@*cascade08°@±@ *cascade08±@´@*cascade08´@º@ *cascade08º@¼@*cascade08¼@½@ *cascade08½@Ç@*cascade08Ç@È@ *cascade08È@Ñ@*cascade08Ñ@Ú@ *cascade08Ú@à@ *cascade08à@á@*cascade08á@ï@ *cascade08ï@A*cascade08A•A *cascade08•A–A *cascade08–A—A*cascade08—A¤A *cascade08¤A©A *cascade08©A«A*cascade08«A·A *cascade08·AÊA*cascade08ÊAËA *cascade08ËAÏA*cascade08ÏA“B *cascade08“B£B*cascade08£BêC *cascade08êCùC*cascade08ùCıC *cascade08ıCšD*cascade08šD›D *cascade08›DœD*cascade08œDD *cascade08DD*cascade08DŸD *cascade08ŸD¡D*cascade08¡D¢D *cascade08¢D¤D*cascade08¤D²D *cascade08²DµD*cascade08µD¶D *cascade08¶D·D*cascade08·D¸D *cascade08¸D½D*cascade08½D¿D *cascade08¿DÅD*cascade08ÅDÇD *cascade08ÇDÎD*cascade08ÎDÏD *cascade08ÏDØD*cascade08ØDŞD *cascade08ŞDîD*cascade08îDïD *cascade08ïDüD*cascade08üDÿD *cascade08ÿDE*cascade08E†E *cascade08†EŒE*cascade08ŒEE *cascade08E•E*cascade08•E–E *cascade08–E—E*cascade08—E˜E *cascade08˜E›E*cascade08›EœE *cascade08œEE*cascade08EE *cascade08E E*cascade08 E¡E *cascade08¡E¦E*cascade08¦E§E *cascade08§E©E*cascade08©EªE *cascade08ªE¬E*cascade08¬E°E *cascade08°E³E*cascade08³E¶E *cascade08¶EÎE*cascade08ÎEÏE *cascade08ÏEÕE*cascade08ÕE×E *cascade08×EÙE*cascade08ÙEÚE *cascade08ÚEİE*cascade08İEçE *cascade08çEïE*cascade08ïEñE *cascade08ñEòE*cascade08òEóE *cascade08óEÿE*cascade08ÿEƒF*cascade08ƒF…F*cascade08…F†F *cascade08†F‡F*cascade08‡FˆF *cascade08ˆFŒF*cascade08ŒF’F *cascade08’F˜F*cascade08˜FšF *cascade08šF›F *cascade08›F¡F*cascade08¡F¢F *cascade08¢F£F *cascade08£F¨F*cascade08¨F©F *cascade08©F®F*cascade08®F¯F *cascade08¯F³F*cascade08³F´F *cascade08´F¹F*cascade08¹F½F *cascade08½FÕF*cascade08ÕFÛF *cascade08ÛFâF*cascade08âFäF *cascade08äFåF *cascade08åFæF*cascade08æFçF *cascade08çFèF*cascade08èFéF *cascade08éFğF*cascade08ğFõF *cascade08õFöF*cascade08öFúF *cascade08úFËG*cascade08ËGÌG *cascade08ÌGÔG*cascade08ÔGÖG *cascade08ÖG×G *cascade08×GİG*cascade08İGŞG *cascade08ŞGßG*cascade08ßGäG *cascade08äGüG*cascade08üGÿG *cascade08ÿG€H *cascade08€H„H*cascade08„H…H *cascade08…H†H*cascade08†H‡H *cascade08‡HˆH*cascade08ˆH‰H *cascade08‰HH*cascade08HH *cascade08H’H*cascade08’H“H *cascade08“H”H*cascade08”H•H *cascade08•H—H *cascade08—H™H*cascade08™HšH *cascade08šH¤H*cascade08¤H¥H*cascade08¥HªH *cascade08ªH«H*cascade08«H¯H *cascade08¯H°H*cascade08°H±H *cascade08±H²H*cascade08²H³H *cascade08³H´H *cascade08´HµH*cascade08µH¶H *cascade08¶H·H*cascade08·H¸H *cascade08¸HÂH*cascade08ÂHÇH *cascade08ÇHÊH*cascade08ÊHÌH *cascade08ÌHÎH*cascade08ÎHĞH *cascade08ĞHîH*cascade08îHïH *cascade08ïH÷H*cascade08÷HÿH *cascade08ÿH€I *cascade08€I…I*cascade08…I‡I *cascade08‡I‹I*cascade08‹IŒI *cascade08ŒI˜I*cascade08˜IœI *cascade08œII*cascade08II *cascade08I¥I*cascade08¥I«I *cascade08«IÀI*cascade08ÀIÁI *cascade08ÁIÑI*cascade08ÑIÛI *cascade08ÛIûI*cascade08ûIJ *cascade08J™J*cascade08™JŸJ *cascade08ŸJ³J*cascade08³J¶J *cascade08¶JÅJ*cascade08ÅJÉJ *cascade08ÉJĞJ*cascade08ĞJâJ *cascade08âJãJ*cascade08ãJèJ *cascade08èJìJ*cascade08ìJíJ *cascade08íJïJ*cascade08ïJöJ *cascade08öJøJ*cascade08øJùJ *cascade08ùJ¬K*cascade08¬K¯K *cascade08¯KÓK*cascade08ÓKÙK *cascade08ÙKşK*cascade08şKÿK *cascade08ÿKL*cascade08L‚L *cascade08‚LŒL*cascade08ŒLL *cascade08L”L*cascade08”L›L *cascade08›LL*cascade08LŸL *cascade08ŸL§L*cascade08§L¨L *cascade08¨L©L*cascade08©LªL *cascade08ªL«L*cascade08«L¸L *cascade08¸L¹L*cascade08¹LºL *cascade08ºL»L*cascade08»L¼L *cascade08¼L¾L*cascade08¾L¿L *cascade08¿LúL*cascade08úLûL *cascade08ûL…M*cascade08…M†M *cascade08†M‰M*cascade08‰M’M *cascade08’MçM*cascade08çMêM *cascade08êMëM*cascade08ëMóM *cascade08óMôM*cascade08ôMöM *cascade08öMúM*cascade08úM…N *cascade08…N‘N*cascade08‘N›N *cascade08›N©N*cascade08©NªN *cascade08ªN¬N*cascade08¬N­N *cascade08­N¯N*cascade08¯N±N *cascade08±N³N*cascade08³N»N *cascade08»N½N*cascade08½N¾N *cascade08¾N¿N*cascade08¿NÀN *cascade08ÀNÄN*cascade08ÄNÈN *cascade08ÈNÑN *cascade08ÑNÓN *cascade08ÓNÔN*cascade08ÔNÖN *cascade08ÖNØN*cascade08ØNÙN *cascade08ÙNÚN*cascade08ÚNÜN *cascade08ÜNßN*cascade08ßNçN *cascade08çNéN *cascade08éNêN *cascade08êNöN*cascade08öN÷N *cascade08÷NO*cascade08OO *cascade08O‘O*cascade08‘O’O *cascade08’O™O*cascade08™OšO *cascade08šOO*cascade08OO *cascade08OŸO*cascade08ŸO O *cascade08 O¡O*cascade08¡O®O *cascade08®O¯O*cascade08¯O°O *cascade08°O³O*cascade08³O·O *cascade08·OÁO *cascade08ÁOÂO *cascade08ÂOÃO*cascade08ÃOÅO *cascade08ÅOÊO*cascade08ÊOÌO *cascade08ÌOÍO*cascade08ÍOÎO *cascade08ÎOßO *cascade08ßOáO *cascade08áOæO*cascade08æOíO *cascade08íO‚P*cascade08‚PˆP *cascade08ˆP™P*cascade08™P¯P *cascade08¯P¼P*cascade08¼P½P *cascade08½P¾P*cascade08¾PÂP *cascade08ÂPÃP*cascade08ÃPÄP *cascade08ÄPÉP*cascade08ÉPÊP *cascade08ÊPÖP*cascade08ÖP×P *cascade08×PØP*cascade08ØPÙP *cascade08ÙPÛP*cascade08ÛPàP *cascade08àPäP*cascade08äPåP *cascade08åPêP*cascade08êPïP *cascade08ïPñP*cascade08ñPòP *cascade08òPóP*cascade08óPôP *cascade08ôPöP*cascade08öP÷P *cascade08÷PşP*cascade08şPÿP *cascade08ÿP€Q*cascade08€Q‚Q *cascade08‚QŠQ*cascade08ŠQQ *cascade08QQ*cascade08Q‘Q *cascade08‘Q”Q*cascade08”Q•Q *cascade08•Q§Q*cascade08§Q©Q *cascade08©Q«Q*cascade08«Q°Q *cascade08°Q±Q*cascade08±Q¶Q *cascade08¶QñQ*cascade08ñQöQ *cascade08öQ‹R*cascade08‹RöS *cascade08öSÿS*cascade08ÿS‚T *cascade08‚T•T *cascade08•T›T*cascade08›TT *cascade08T°T *cascade08°T³T*cascade08³TÕT *cascade08ÕTØT *cascade08ØTÛT*cascade08ÛTİU *cascade08İUàU*cascade08àU¦V *cascade08¦VÅV*cascade08ÅVçV *cascade08çVíV*cascade08íV‹h *cascade08‹hıh*cascade08ıhÎ *cascade08Î½†*cascade08½†ı‰ *cascade082<file:///d:/erandRunning-front/pages/delivery/orders/list.vue