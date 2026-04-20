<template>
	<view class="container">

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
						<text class="info-item">订单号：{{order.id}}</text>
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
					<view class="order-actions" v-if="!isSelectMode">
						<button 
							class="action-btn" 
							v-if="order.status === 4" 
							@click.stop="evaluateOrder(order.id)"
						>
							评价订单
						</button>
						<button 
							class="action-btn" 
							@click.stop="viewTracking(order.id)"
						>
							查看轨迹
						</button>
					</view>
				</view>
			</view>
			
			<!-- 加载状态 -->
			<view class="empty-state" v-if="loading && orderList.length === 0">
				<text class="empty-icon loading">⏳</text>
				<text class="empty-text">正在查询订单...</text>
			</view>

			<!-- 空状态 -->
			<view class="empty-state" v-if="!loading && orderList.length === 0">
				<text class="empty-icon">📦</text>
				<text class="empty-text">{{ isSelectMode ? '暂无已完成的订单' : '暂无订单记录' }}</text>
				<text class="empty-tip" v-if="!isSelectMode">试试调整筛选条件</text>
				<text class="empty-tip" v-else>只有已完成的订单才能申请售后哦</text>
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
	import orderApi from '@/api/order.js'
	
	export default {
		data() {
			return {
				orderList: [],
				page: 1,
				pageSize: 10,
				loading: false,
				noMoreData: false,
				isSelectMode: false
			}
		},
		onLoad(options) {
			if (options && options.mode === 'select') {
				this.isSelectMode = true;
				// 动态修改标题
				uni.setNavigationBarTitle({
					title: '选择售后订单'
				});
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
			loadOrderList(refresh = false) {
				if (this.loading) return;
				
				this.loading = true;
				
                // Construct API params
                const params = {
                    page: this.page,
                    pageSize: this.pageSize,
                    status: this.isSelectMode ? 4 : undefined // 选择模式下只查询已完成(4)
                };

				orderApi.getList(params).then(res => {
					this.loading = false;
					if (refresh) {
						uni.stopPullDownRefresh();
						this.orderList = [];
					}

					let list = [];
					if (res.list) list = res.list;
					else if (res.records) list = res.records;
					else if (Array.isArray(res)) list = res;

					if (!list || list.length < this.pageSize) {
						this.noMoreData = true;
					}

					if (list && list.length > 0) {
						const mappedList = list.map(item => this.mapOrder(item));
						this.orderList = [...this.orderList, ...mappedList];
					} else if (this.page === 1) {
						this.orderList = [];
					}
				}).catch(err => {
					this.loading = false;
					if (refresh) uni.stopPullDownRefresh();
					uni.showToast({ title: '加载失败', icon: 'none' });
				});
			},
            mapOrder(order) {
                let pickup = {};
                let delivery = {};
                try {
                    const pJson = order.pickupAddressJson || order.pickup_address_json;
                    const dJson = order.deliveryAddressJson || order.delivery_address_json;
                    pickup = pJson ? (typeof pJson === 'string' ? JSON.parse(pJson) : pJson) : {};
                    delivery = dJson ? (typeof dJson === 'string' ? JSON.parse(dJson) : dJson) : {};
                } catch (e) { console.error(e); }

                const pickupAddr = pickup.detailAddress || pickup.addressName || pickup.address || order.pickupAddress || '查看详情';
                const deliveryAddr = delivery.detailAddress || delivery.addressName || delivery.address || order.deliveryAddress || '查看详情';

                return {
                    id: order.id,
                    typeIcon: this.getTypeIcon(order.serviceType),
                    typeName: this.getTypeName(order.serviceType),
                    itemName: order.remark || this.getTypeName(order.serviceType),
                    pickupAddress: pickupAddr,
                    deliveryAddress: deliveryAddr,
                    fee: order.totalAmount || order.amount,
                    status: order.status,
                    statusText: this.getStatusText(order.status),
                    statusClass: this.getStatusClass(order.status),
                    createTime: order.createTime || order.created_at
                };
            },

            getTypeIcon(type) {
                const icons = { 
                    1: '📥', 
                    2: '📤', 
                    3: '🏙️', 
                    4: '🖨️', 
                    5: '🧳', 
                    6: '🏘️' 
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
                const map = { 0: 'status-unpaid', 1: 'status-pending', 2: 'status-accepted', 3: 'status-delivering', 4: 'status-completed', 5: 'status-cancelled' };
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
			viewTracking(orderId) {
				uni.navigateTo({
					url: '/pages/user/order/tracking?id=' + orderId
				});
			},
			evaluateOrder(orderId) {
				uni.navigateTo({
					url: '/pages/user/profile/evaluation?orderId=' + orderId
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

	.empty-icon.loading {
		display: inline-block;
		animation: rotate 2s linear infinite;
		opacity: 0.8;
		color: #FF6B35;
	}

	@keyframes rotate {
		from { transform: rotate(0deg); }
		to { transform: rotate(360deg); }
	}

	.empty-text {
		font-size: 14px;
		color: #999999;
		margin-bottom: 5px;
	}

	.empty-tip {
		font-size: 12px;
		color: #CCCCCC;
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