¾Y<template>
	<view class="container">
		<!-- è®¢å•çŠ¶æ€ç­›é€‰ -->
		<view class="filter-tabs">
			<view 
				class="tab-item" 
				:class="{'active': currentTab === item.value}"
				v-for="item in tabs" 
				:key="item.value"
				@click="switchTab(item.value)"
			>
				{{item.label}}
			</view>
		</view>

		<!-- è®¢å•åˆ—è¡¨ -->
		<view class="order-list">
			<view 
				class="order-item" 
				v-for="order in orderList" 
				:key="order.id"
				@click="viewOrderDetail(order.id)"
			>
				<view class="order-header">
					<view class="order-type">
						<text class="type-icon">{{order.typeIcon}}</text>
						<text class="type-name">{{order.typeName}}</text>
					</view>
					<view class="order-status" :class="order.statusClass">
						{{order.statusText}}
					</view>
				</view>
				
				<view class="order-content">
					<view class="order-info">
						<text class="info-item">ç‰©å“ï¼š{{order.itemName}}</text>
						<text class="info-item">å–ä»¶åœ°å€ï¼š{{order.pickupAddress}}</text>
						<text class="info-item">æ”¶è´§åœ°å€ï¼š{{order.deliveryAddress}}</text>
					</view>
					<view class="order-fee">
						<text class="fee-text">Â¥{{order.fee}}</text>
					</view>
				</view>
				
				<view class="order-footer">
					<text class="order-time">{{order.createTime}}</text>
					<view class="order-actions">
						<button 
							class="action-btn" 
							v-if="order.status === 1" 
							@click.stop="cancelOrder(order.id)"
						>
							å–æ¶ˆè®¢å•
						</button>
						<button 
							class="action-btn primary" 
							v-if="order.status === 4" 
							@click.stop="evaluateOrder(order.id)"
						>
							è¯„ä»·è®¢å•
						</button>
						<button 
							class="action-btn" 
							v-if="order.status >= 2 && order.status <= 3" 
							@click.stop="contactDelivery(order.id)"
						>
							è”ç³»é…é€å‘˜
						</button>
					</view>
				</view>
			</view>
			
			<!-- ç©ºçŠ¶æ€ -->
			<view class="empty-state" v-if="orderList.length === 0">
				<text class="empty-icon">ğŸ“¦</text>
				<text class="empty-text">æš‚æ— è®¢å•</text>
			</view>
		</view>
		
		<!-- åŠ è½½æ›´å¤š -->
		<view class="load-more" v-if="orderList.length > 0 && !noMoreData">
			<text class="load-text">åŠ è½½ä¸­...</text>
		</view>
		
		<!-- æ²¡æœ‰æ›´å¤šæ•°æ® -->
		<view class="no-more" v-if="orderList.length > 0 && noMoreData">
			<text class="no-more-text">æ²¡æœ‰æ›´å¤šæ•°æ®äº†</text>
		</view>
	</view>
</template>

<script>
	import orderApi from '@/api/order.js'

	export default {
		data() {
			return {
				currentTab: 0, // 0-All, 1-Pending, 2-Process, 3-Done, 4-Cancel
				tabs: [
					{ label: 'å…¨éƒ¨', value: 0 },
					{ label: 'å¾…æ¥å•', value: 1 },
					{ label: 'å·²æ¥å•', value: 2 },
					{ label: 'é…é€ä¸­', value: 3 },
					{ label: 'å·²å®Œæˆ', value: 4 },
					{ label: 'å·²å–æ¶ˆ', value: 5 }
				],
				orderList: [],
				page: 1,
				pageSize: 10,
				noMoreData: false,
				loading: false
			}
		},
		onLoad() {
			this.loadOrderList();
		},
		onPullDownRefresh() {
			this.page = 1;
			this.noMoreData = false;
			this.loadOrderList(true);
		},
		onReachBottom() {
			if (!this.noMoreData && !this.loading) {
				this.page++;
				this.loadOrderList();
			}
		},
		methods: {
			switchTab(value) {
				this.currentTab = value;
				this.page = 1;
				this.noMoreData = false;
				this.orderList = []; // Clear list on tab switch
				this.loadOrderList();
			},
			loadOrderList(refresh = false) {
				if (this.loading) return;
				this.loading = true;
				
				const params = {
					page: this.page,
					pageSize: this.pageSize, // Corrected parameter name from size to pageSize
					status: this.currentTab === 0 ? null : this.currentTab
				};
				
				orderApi.getList(params).then(res => {
					this.loading = false;
					if (refresh) {
						uni.stopPullDownRefresh();
						this.orderList = [];
					}
					
					// é€‚é…åç«¯è¿”å›ç»“æ„
					let list = [];
					if (res.list) {
						list = res.list;
					} else if (res.records) {
						list = res.records;
					} else if (Array.isArray(res)) {
						list = res;
					}
					
					if (!list || list.length < this.pageSize) {
						this.noMoreData = true;
					}
					
					if (list && list.length > 0) {
						const mappedList = list.map(item => this.mapOrder(item));
						this.orderList = [...this.orderList, ...mappedList];
					} else if (this.page === 1) {
                         // Fix for correctly showing empty state if first page is empty
                         this.orderList = [];
                    }
					
				}).catch(err => {
					this.loading = false;
					if (refresh) uni.stopPullDownRefresh();
					uni.showToast({
						title: 'åŠ è½½å¤±è´¥',
						icon: 'none'
					});
				});
			},
			mapOrder(order) {
                let pickup = {};
                let delivery = {};
                try {
                    // Try to parse JSON addresses if they exist
                    const pJson = order.pickupAddressJson || order.pickup_address_json;
                    const dJson = order.deliveryAddressJson || order.delivery_address_json;
                    pickup = pJson ? (typeof pJson === 'string' ? JSON.parse(pJson) : pJson) : {};
                    delivery = dJson ? (typeof dJson === 'string' ? JSON.parse(dJson) : dJson) : {};
                } catch (e) {
                    console.error('JSON Parse Error', e);
                }

                // Extract address strings
                const pName = pickup.addressName || pickup.address || '';
                const pDetail = pickup.detailAddress || '';
                const pickupAddr = (pName + (pName && pDetail ? ' ' : '') + pDetail) || order.pickupAddress || 'æŸ¥çœ‹è¯¦æƒ…';
                
                const dName = delivery.addressName || delivery.address || '';
                const dDetail = delivery.detailAddress || '';
                const deliveryAddr = (dName + (dName && dDetail ? ' ' : '') + dDetail) || order.deliveryAddress || 'æŸ¥çœ‹è¯¦æƒ…';

				// Map backend fields to UI model
				return {
					id: order.id,
					typeIcon: this.getTypeIcon(order.serviceType || order.service_type),
					typeName: this.getTypeName(order.serviceType || order.service_type),
					itemName: order.remark || this.getTypeName(order.serviceType || order.service_type), // Use remark or type name as item name
					pickupAddress: pickupAddr,
					deliveryAddress: deliveryAddr,
					fee: order.totalAmount || order.total_amount || order.amount,
					status: order.status,
					statusText: this.getStatusText(order.status),
					statusClass: this.getStatusClass(order.status),
					createTime: order.createTime || order.created_at || order.createdAt
				};
			},
			getTypeIcon(type) {
				const icons = { 1: 'ğŸ“¦', 2: 'ğŸŸ', 3: 'â˜•', 4: 'ğŸ›’' };
				return icons[type] || 'ğŸ“¦';
			},
			getTypeName(type) {
				const names = { 1: 'ä»£æ‹¿å¿«é€’', 2: 'ä»£ä¹°åˆé¤', 3: 'ä»£ä¹°å’–å•¡', 4: 'è¶…å¸‚ä»£è´­' };
				return names[type] || 'è·‘è…¿æœåŠ¡';
			},
			getStatusText(status) {
				const map = { 1: 'å¾…æ¥å•', 2: 'å·²æ¥å•', 3: 'é…é€ä¸­', 4: 'å·²å®Œæˆ', 5: 'å·²å–æ¶ˆ' };
				return map[status] || 'æœªçŸ¥';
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
			viewOrderDetail(orderId) {
				uni.navigateTo({
					url: '/pages/user/order/detail?id=' + orderId
				});
			},
			cancelOrder(orderId) {
				uni.showModal({
					title: 'æç¤º',
					content: 'ç¡®å®šè¦å–æ¶ˆè¯¥è®¢å•å—ï¼Ÿ',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: 'å–æ¶ˆä¸­...' });
							orderApi.cancel(orderId).then(() => {
								uni.hideLoading();
								uni.showToast({ title: 'è®¢å•å·²å–æ¶ˆ', icon: 'success' });
								// Refresh list
								this.page = 1;
								this.noMoreData = false;
								this.orderList = [];
								this.loadOrderList();
							}).catch(err => {
								uni.hideLoading();
							});
						}
					}
				});
			},
			evaluateOrder(orderId) {
				uni.navigateTo({
					url: '/pages/user/order/evaluate?orderId=' + orderId
				});
			},
			contactDelivery(orderId) {
				uni.navigateTo({
					url: '/pages/user/assistant/chat?type=delivery&orderId=' + orderId
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F5F5F5;
		min-height: 100vh;
	}

	/* ç­›é€‰æ ‡ç­¾ */
	.filter-tabs {
		display: flex;
		background-color: #FFFFFF;
		padding: 15px;
		position: sticky;
		top: 0;
		z-index: 10;
	}

	.tab-item {
		flex: 1;
		text-align: center;
		font-size: 14px;
		color: #666666;
		padding: 8px 0;
		position: relative;
		transition: color 0.3s;
	}

	.tab-item.active {
		color: #FF6B35;
		font-weight: 600;
	}

	.tab-item.active::after {
		content: '';
		position: absolute;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 20px;
		height: 3px;
		background-color: #FF6B35;
		border-radius: 3px;
	}

	/* è®¢å•åˆ—è¡¨ */
	.order-list {
		padding: 10px 15px;
	}

	.order-item {
		background-color: #FFFFFF;
		border-radius: 12px;
		padding: 15px;
		margin-bottom: 10px;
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
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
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
		justify-content: space-between;
		align-items: center;
	}

	.order-time {
		font-size: 12px;
		color: #999999;
	}

	.order-actions {
		display: flex;
		gap: 8px;
	}

	.action-btn {
		padding: 6px 12px;
		font-size: 12px;
		border-radius: 4px;
		background-color: #F5F5F5;
		color: #333333;
		border: none;
	}

	.action-btn.primary {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
	}

	/* ç©ºçŠ¶æ€ */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 60px 0;
	}

	.empty-icon {
		font-size: 48px;
		margin-bottom: 15px;
		opacity: 0.5;
	}

	.empty-text {
		font-size: 14px;
		color: #999999;
	}

	/* åŠ è½½æ›´å¤š */
	.load-more {
		display: flex;
		justify-content: center;
		padding: 15px 0;
	}

	.load-text {
		font-size: 14px;
		color: #999999;
	}

	/* æ²¡æœ‰æ›´å¤šæ•°æ® */
	.no-more {
		display: flex;
		justify-content: center;
		padding: 15px 0;
	}

	.no-more-text {
		font-size: 14px;
		color: #999999;
	}
</style>ƒ *cascade08ƒ°°½ *cascade08½¾*cascade08¾ä *cascade08äå*cascade08å‹ *cascade08‹Œ*cascade08ŒÙ *cascade08ÙŞ*cascade08Şõ *cascade08õö*cascade08öø *cascade08øû*cascade08ûŠ *cascade08Š‹*cascade08‹‘ *cascade08‘’*cascade08’• *cascade08•–*cascade08– *cascade08*cascade08Ÿ *cascade08Ÿ *cascade08 ¡ *cascade08¡¢*cascade08¢¨ *cascade08¨©*cascade08©¯ *cascade08¯°*cascade08°¶ *cascade08¶·*cascade08·½ *cascade08½¾*cascade08¾Á *cascade08ÁÃ*cascade08ÃÅ *cascade08ÅÆ*cascade08ÆÎ *cascade08ÎÏ*cascade08ÏÑ *cascade08ÑÒ*cascade08ÒÔ *cascade08ÔÕ*cascade08Õä *cascade08äæ*cascade08æ” *cascade08”¯ *cascade08¯¯*cascade08¯Ó *cascade08ÓÕ *cascade08ÕÖ*cascade08Ö× *cascade08×ß*cascade08ßê *cascade08ê„*cascade08„‹ *cascade08‹Œ*cascade08Œ *cascade08›*cascade08›Ÿ *cascade08Ÿ§*cascade08§¨ *cascade08¨¯*cascade08¯° *cascade08°´*cascade08´µ *cascade08µ·*cascade08·¸ *cascade08¸º*cascade08º» *cascade08»À*cascade08ÀÁ *cascade08ÁÄ*cascade08ÄÆ *cascade08ÆÌ*cascade08ÌÍ *cascade08Í×*cascade08×Ø *cascade08ØÛ*cascade08Ûß *cascade08ßí*cascade08í÷ *cascade08÷€ *cascade08€ Ï  *cascade08Ï ô *cascade08ô ®! *cascade08®!¯!*cascade08¯!î! *cascade08î!ï! *cascade08ï!¨#*cascade08¨#®# *cascade08®#Š$ *cascade08Š$Ø$*cascade08Ø$ş$ *cascade08ş$Â* *cascade08Â*Ê**cascade08Ê*Ï* *cascade08Ï*Ñ**cascade08Ñ*Ô* *cascade08Ô*Û**cascade08Û*Ü* *cascade08Ü*Ş**cascade08Ş*ñ* *cascade08ñ*•+*cascade08•+œ+ *cascade08œ+Ÿ+*cascade08Ÿ+ + *cascade08 +£+*cascade08£+­+ *cascade08­+Ç+*cascade08Ç+Í+ *cascade08Í+Î+*cascade08Î+Ñ+ *cascade08Ñ+Ù+*cascade08Ù+Ú+ *cascade08Ú+…,*cascade08…,À, *cascade08À,Ñ,*cascade08Ñ,Ø, *cascade08Ø,à,*cascade08à,ç, *cascade08ç,é,*cascade08é,ì, *cascade08ì,ó,*cascade08ó,ô, *cascade08ô,ö,*cascade08ö,‹- *cascade08‹-¯-*cascade08¯-¸- *cascade08¸-»-*cascade08»-¼- *cascade08¼-¿-*cascade08¿-É- *cascade08É-ã-*cascade08ã-ë- *cascade08ë-ş-*cascade08ş-ÿ- *cascade08ÿ-….*cascade08….†. *cascade08†.›.*cascade08›.œ. *cascade08œ..*cascade08.. *cascade08.£.*cascade08£.Ñ. *cascade08Ñ.È/ *cascade08È/Ş/*cascade08Ş/’0 *cascade08’0¨0*cascade08¨0À0 *cascade08À0Ì0*cascade08Ì0Í0 *cascade08Í0Ñ0*cascade08Ñ0Ò0 *cascade08Ò0Õ0*cascade08Õ0Ú0 *cascade08Ú0ì0*cascade08ì0ğ0 *cascade08ğ0ƒ1*cascade08ƒ1ˆ1 *cascade08ˆ1Š1*cascade08Š1Œ1 *cascade08Œ11*cascade0811 *cascade081’1*cascade08’1—1 *cascade08—1™1*cascade08™1š1 *cascade08š1œ1*cascade08œ1¡1 *cascade08¡1¢1*cascade08¢1¥1 *cascade08¥1§1*cascade08§1¨1 *cascade08¨1«1*cascade08«1ï1 *cascade08ï1÷1*cascade08÷1ù1 *cascade08ù1ú1*cascade08ú12 *cascade082…2*cascade08…2‡2 *cascade08‡2Œ2*cascade08Œ2›2 *cascade08›22*cascade082ë3 *cascade08ë3ş3*cascade08ş3Ò? *cascade08Ò?Ô?*cascade08Ô?Õ? *cascade08Õ?Ö?*cascade08Ö?Ş? *cascade08Ş?ß?*cascade08ß?¾Y *cascade0827file:///d:/erandRunning-front/pages/user/order/list.vue