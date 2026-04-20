<template>
	<view class="container">
		<!-- 订单状态筛选 -->
		<scroll-view class="filter-tabs" scroll-x="true" :show-scrollbar="false">
			<view class="tabs-inner">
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
		</scroll-view>

		<!-- 订单列表 -->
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
						<text class="info-item">物品：{{order.itemName}}</text>
						<text class="info-item">取件地址：{{order.pickupAddress}}</text>
						<text class="info-item">收货地址：{{order.deliveryAddress}}</text>
					</view>
					<view class="order-fee">
						<text class="fee-text">¥{{order.fee}}</text>
					</view>
				</view>
				
				<view class="order-footer">
					<text class="order-time">{{order.createTime}}</text>
					<view class="order-actions">
						<button 
							class="action-btn" 
							v-if="order.status === 0 || order.status === 1" 
							@click.stop="cancelOrder(order.id)"
						>
							取消订单
						</button>
						<button 
							class="action-btn primary" 
							v-if="order.status === 0" 
							@click.stop="goToPay(order.id)"
						>
							立即支付
						</button>
						<button 
							class="action-btn" 
							:class="{ 'primary': !order.isEvaluated, 'disabled': order.isEvaluated }"
							v-if="order.status === 4" 
							@click.stop="!order.isEvaluated && evaluateOrder(order.id)"
						>
							{{ order.isEvaluated ? '已评价' : '评价订单' }}
						</button>
						<button 
							class="action-btn" 
							v-if="order.status >= 2 && order.status <= 3" 
							@click.stop="contactDelivery(order.id)"
						>
							联系配送员
						</button>
					</view>
				</view>
			</view>
			
			<!-- 空状态 -->
			<view class="empty-state" v-if="orderList.length === 0">
				<text class="empty-icon">📦</text>
				<text class="empty-text">暂无订单</text>
			</view>
		</view>
		
		<!-- 加载更多 -->
		<view class="load-more" v-if="orderList.length > 0 && !noMoreData">
			<text class="load-text">加载中...</text>
		</view>
		
		<!-- 没有更多数据 -->
		<view class="no-more" v-if="orderList.length > 0 && noMoreData">
			<text class="no-more-text">没有更多数据了</text>
		</view>
	</view>
</template>

<script>
	import orderApi from '../../api/order.js'

	export default {
	name: 'user-order-list',
		data() {
			return {
				currentTab: -1, // -1:All, 0:Unpaid, 1:Pending, 2:Accepted, 3:Delivering, 4:Completed, 5:Cancelled
				tabs: [
					{ label: '全部', value: -1 },
					{ label: '待支付', value: 0 },
					{ label: '待接单', value: 1 },
					{ label: '已接单', value: 2 },
					{ label: '配送中', value: 3 },
					{ label: '已完成', value: 4 },
					{ label: '已取消', value: 5 }
				],
				orderList: [],
				page: 1,
				pageSize: 10,
				noMoreData: false,
				loading: false,
				isSelectMode: false
			}
		},
		onLoad(options) {
			if (options && options.mode === 'select') {
				this.isSelectMode = true;
			}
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
					status: this.currentTab === -1 ? null : this.currentTab
				};
				
				orderApi.getList(params).then(res => {
					this.loading = false;
					if (refresh) {
						uni.stopPullDownRefresh();
						this.orderList = [];
					}
					
					// 适配后端返回结构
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
						title: '加载失败',
						icon: 'none'
					});
				});
			},
			mapOrder(order) {
				let pickup = {};
				let delivery = {};
				try {
					// 兼容性获取 JSON 字段 (MyBatis-Plus 可能会返回下划线或驼峰)
					const pJson = order.pickupAddressJson || order.pickup_address_json || order.pickupAddress;
					const dJson = order.deliveryAddressJson || order.delivery_address_json || order.deliveryAddress;
					
					pickup = pJson ? (typeof pJson === 'string' && pJson.startsWith('{') ? JSON.parse(pJson) : pJson) : {};
					delivery = dJson ? (typeof dJson === 'string' && dJson.startsWith('{') ? JSON.parse(dJson) : dJson) : {};
				} catch (e) {
					console.error('JSON Parse Error', e);
				}

				// 提取地址字符串：优先尝试 addressName(地点名) + detailAddress(详细门牌)
				const pName = pickup.addressName || pickup.address || pickup.name || '';
				const pDetail = pickup.detailAddress || pickup.addressDetail || '';
				const pickupAddr = (pName + (pName && pDetail ? ' - ' : '') + pDetail) || (typeof order.pickupAddress === 'string' ? order.pickupAddress : '') || '查看详情';
				
				const dName = delivery.addressName || delivery.address || delivery.name || '';
				const dDetail = delivery.detailAddress || delivery.addressDetail || '';
				const deliveryAddr = (dName + (dName && dDetail ? ' - ' : '') + dDetail) || (typeof order.deliveryAddress === 'string' ? order.deliveryAddress : '') || '查看详情';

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
					isEvaluated: !!order.isEvaluated,
					createTime: order.createTime || order.created_at || order.createdAt
				};
			},
			getTypeIcon(type) {
				const icons = { 
					1: '📥', // 帮忙取
					2: '📤', // 帮忙送
					3: '🏙️', // 校外服务
					4: '🖨️', // 打印服务
					5: '🧳', // 行李代搬
					6: '🏘️'  // 驿站代取
				};
				return icons[type] || '✨';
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
			getStatusText(status) {
				const map = { 0: '待支付', 1: '待接单', 2: '已接单', 3: '配送中', 4: '已完成', 5: '已取消' };
				return map[status] || '未知';
			},
			getStatusClass(status) {
				const map = { 
					0: 'status-unpaid',
					1: 'status-pending', 
					2: 'status-accepted', 
					3: 'status-delivering', 
					4: 'status-completed', 
					5: 'status-cancelled' 
				};
				return map[status] || '';
			},
			viewOrderDetail(orderId) {
				if (this.isSelectMode) {
					const order = this.orderList.find(item => item.id === orderId);
					if (order) {
						uni.$emit('selectOrder', order);
						uni.navigateBack();
					}
					return;
				}
				uni.navigateTo({
					url: '/pages/user/order/detail?id=' + orderId
				});
			},
			goToPay(orderId) {
				uni.navigateTo({
					url: '/pages/user/payment/pay?id=' + orderId
				});
			},
			cancelOrder(orderId) {
				uni.showModal({
					title: '提示',
					content: '确定要取消该订单吗？',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: '取消中...' });
							orderApi.cancel(orderId).then(() => {
								uni.hideLoading();
								uni.showToast({ title: '订单已取消', icon: 'success' });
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

	/* 筛选标签 */
	.filter-tabs {
		background-color: #FFFFFF;
		padding: 15px 0;
		position: sticky;
		top: 0;
		z-index: 10;
		white-space: nowrap;
	}

	.tabs-inner {
		display: flex;
		padding: 0 15px;
	}

	.tab-item {
		flex-shrink: 0;
		min-width: 60px;
		text-align: center;
		font-size: 14px;
		color: #666666;
		padding: 8px 10px;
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

	/* 订单列表 */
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

	.status-unpaid {
		color: #5856D6;
		background-color: #EBEBFA;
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

	.action-btn.disabled {
		background: #E5E5E5;
		color: #999999;
		cursor: not-allowed;
	}

	/* 空状态 */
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

	/* 加载更多 */
	.load-more {
		display: flex;
		justify-content: center;
		padding: 15px 0;
	}

	.load-text {
		font-size: 14px;
		color: #999999;
	}

	/* 没有更多数据 */
	.no-more {
		display: flex;
		justify-content: center;
		padding: 15px 0;
	}

	.no-more-text {
		font-size: 14px;
		color: #999999;
	}
</style>