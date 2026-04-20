�h<template>
	<view class="container">
		<!-- 顶部筛选栏 -->
		<view class="filter-bar">
			<view 
				v-for="(tab, index) in tabs" 
				:key="index"
				class="tab-item"
				:class="{'active': currentTab === index}"
				@click="switchTab(index)"
			>
				<text class="tab-text">{{ tab.name }}</text>
				<view v-if="currentTab === index" class="tab-indicator"></view>
			</view>
		</view>

		<!-- 订单列表 -->
		<scroll-view class="order-list" scroll-y @scrolltolower="loadMore">
			<view v-if="orderList.length > 0">
				<view 
					v-for="(order, index) in orderList" 
					:key="index"
					class="order-card"
					@click="goToDetail(order)"
				>
					<!-- 订单头部 -->
					<view class="order-header">
						<view class="order-number">
							<text class="label">订单号：</text>
							<text class="value">{{ order.orderNo }}</text>
						</view>
						<view class="order-status" :class="getStatusClass(order.status)">
							{{ order.statusText }}
						</view>
					</view>

					<!-- 订单内容 -->
					<view class="order-content">
						<view class="route-info">
							<view class="location-item">
								<view class="location-tag pickup">取</view>
								<text class="location-text">{{ order.pickupAddress }}</text>
							</view>
							<view class="route-line"></view>
							<view class="location-item">
								<view class="location-tag delivery">送</view>
								<text class="location-text">{{ order.deliveryAddress }}</text>
							</view>
						</view>

						<!-- 订单信息 -->
						<view class="order-info">
							<view class="info-item">
								<text class="info-icon">⏰</text>
								<text class="info-text">{{ order.createTime }}</text>
							</view>
							<view class="info-item">
								<text class="info-icon">💰</text>
								<text class="info-price">¥{{ order.amount }}</text>
							</view>
						</view>
					</view>

					<!-- 订单底部 -->
					<view class="order-footer">
						<text class="remark" v-if="order.remark">备注：{{ order.remark }}</text>
						<view class="action-btns">
							<button 
								v-if="order.canContact" 
								class="btn btn-outline"
								@click.stop="contactUser(order)"
							>
								联系用户
							</button>
							<button 
								v-if="order.canViewDetail" 
								class="btn btn-primary"
								@click.stop="goToDetail(order)"
							>
								查看详情
							</button>
						</view>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view v-else class="empty-state">
				<text class="empty-icon">📦</text>
				<text class="empty-text">暂无服务记录</text>
			</view>

			<!-- 加载更多 -->
			<view v-if="hasMore && orderList.length > 0" class="loading-more">
				<text class="loading-text">加载中...</text>
			</view>
			<view v-else-if="!hasMore && orderList.length > 0" class="no-more">
				<text class="no-more-text">没有更多了</text>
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
					{ name: '全部', status: 'all' },
					{ name: '已完成', status: 'completed' },
					{ name: '已取消', status: 'cancelled' }
				],
				orderList: [],
				page: 1,
				pageSize: 10,
				hasMore: true,
                loading: false
			}
		},
		
		onLoad() {
			this.loadOrderList();
		},
		
		methods: {
			// 切换标签
			switchTab(index) {
				this.currentTab = index;
				this.page = 1;
				this.orderList = [];
				this.hasMore = true;
                this.loading = false;
				this.loadOrderList();
			},
			
			// 加载订单列表
			loadOrderList() {
                if (this.loading) return;
                this.loading = true;
				uni.showLoading({ title: '加载中...' });
				
                const status = this.tabs[this.currentTab].status === 'all' ? null : this.tabs[this.currentTab].status;
                
                // 1: pending, 2: accepted, 3: picking, 4: delivering, 5: completed, 6: cancelled
                let apiStatus = null;
                if (status === 'completed') apiStatus = 5;
                if (status === 'cancelled') apiStatus = 6;
				
				const params = {
					page: this.page,
					pageSize: this.pageSize,
					status: apiStatus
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
					// uni.showToast({ title: '加载失败', icon: 'none' });
				});
			},

            mapOrder(item) {
                let pickup = {};
                let delivery = {};
                try {
                    const pJson = item.pickupAddressJson || item.pickup_address_json;
                    const dJson = item.deliveryAddressJson || item.delivery_address_json;
                    pickup = pJson ? (typeof pJson === 'string' ? JSON.parse(pJson) : pJson) : {};
                    delivery = dJson ? (typeof dJson === 'string' ? JSON.parse(dJson) : dJson) : {};
                } catch (e) {
                    console.error('JSON Parse Error', e);
                }

                // Determine permissions
                const status = item.status || 0;
                const canViewDetail = true; 
                const canContact = status !== 6; 

                return {
                    id: item.id,
                    orderNo: item.orderNo || item.order_no || item.id,
                    pickupAddress: pickup.detailAddress || pickup.detail_address || pickup.addressName || pickup.address_name || pickup.address || item.pickupAddress || '',
                    deliveryAddress: delivery.detailAddress || delivery.detail_address || delivery.addressName || delivery.address_name || delivery.address || item.deliveryAddress || '',
                    createTime: item.createTime || item.createdAt || item.created_at,
                    amount: item.income || item.totalAmount || item.total_amount,
                    status: this.mapStatus(status),
                    statusText: this.getStatusText(status),
                    remark: item.remark,
                    canContact: canContact,
                    canViewDetail: canViewDetail,
                    pickupPhone: pickup.contactPhone || pickup.contact_phone || pickup.phone || item.pickupPhone || '',
                    deliveryPhone: delivery.contactPhone || delivery.contact_phone || delivery.phone || item.deliveryPhone || ''
                };
            },

            mapStatus(status) {
                const map = { 
                    1: 'pending', 
                    2: 'accepted', 
                    3: 'picking', 
                    4: 'delivering', 
                    5: 'completed',
                    6: 'cancelled'
                };
                return map[status] || 'pending';
            },

            getStatusText(status) {
                const map = { 
                    1: '待接单', 
                    2: '已接单', 
                    3: '取货中', 
                    4: '配送中', 
                    5: '已完成',
                    6: '已取消'
                };
                return map[status] || '';
            },
			
			// 加载更多
			loadMore() {
				if (!this.hasMore) return;
				this.page++;
				this.loadOrderList();
			},
			
			// 获取状态样式类
			getStatusClass(status) {
				const classMap = {
					'completed': 'status-success',
					'cancelled': 'status-cancel'
				};
				return classMap[status] || '';
			},
			
			// 联系用户
			contactUser(order) {
                const phone = order.pickupPhone || order.deliveryPhone;
                if (phone) {
                    uni.makePhoneCall({
                        phoneNumber: phone
                    });
                } else {
                    uni.showToast({ title: '无联系方式', icon: 'none' });
                }
			},
			
			// 查看详情
			goToDetail(order) {
				uni.navigateTo({
					url: `/pages/delivery/orders/detail?id=${order.id}`
				});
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

	/* 筛选栏 */
	.filter-bar {
		background: #FFFFFF;
		display: flex;
		padding: 0 20px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
	}

	.tab-item {
		flex: 1;
		text-align: center;
		padding: 16px 0;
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

	/* 订单列表 */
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
	}

	/* 订单头部 */
	.order-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding-bottom: 12px;
		border-bottom: 1px solid #F5F5F5;
		margin-bottom: 12px;
	}

	.order-number {
		flex: 1;
	}

	.order-number .label {
		font-size: 13px;
		color: #999999;
	}

	.order-number .value {
		font-size: 13px;
		color: #333333;
		font-weight: 500;
	}

	.order-status {
		padding: 4px 12px;
		border-radius: 12px;
		font-size: 12px;
		font-weight: 600;
	}

	.status-success {
		background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 100%);
		color: #4CAF50;
	}

	.status-cancel {
		background: linear-gradient(135deg, #FFEBEE 0%, #FFCDD2 100%);
		color: #F44336;
	}

	/* 订单内容 */
	.order-content {
		margin-bottom: 12px;
	}

	.route-info {
		margin-bottom: 12px;
	}

	.location-item {
		display: flex;
		align-items: center;
		margin-bottom: 8px;
	}

	.location-tag {
		width: 24px;
		height: 24px;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 12px;
		font-weight: 600;
		color: #FFFFFF;
		margin-right: 10px;
		flex-shrink: 0;
	}

	.location-tag.pickup {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
	}

	.location-tag.delivery {
		background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
	}

	.location-text {
		font-size: 14px;
		color: #333333;
		flex: 1;
	}

	.route-line {
		width: 2px;
		height: 12px;
		background: linear-gradient(180deg, #FF6B35 0%, #4CAF50 100%);
		margin-left: 11px;
		margin-bottom: 4px;
	}

	/* 订单信息 */
	.order-info {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 10px 12px;
		background: linear-gradient(135deg, #FFF9F5 0%, #FFFFFF 100%);
		border-radius: 8px;
	}

	.info-item {
		display: flex;
		align-items: center;
		gap: 6px;
	}

	.info-icon {
		font-size: 16px;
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

	/* 订单底部 */
	.order-footer {
		padding-top: 12px;
		border-top: 1px solid #F5F5F5;
		margin-top: 12px;
	}

	.remark {
		display: block;
		font-size: 13px;
		color: #999999;
		margin-bottom: 12px;
		padding: 8px;
		background: #F8F8F8;
		border-radius: 6px;
	}

	.action-btns {
		display: flex;
		justify-content: flex-end;
		gap: 10px;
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

	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 80px 20px;
	}

	.empty-icon {
		font-size: 60px;
		margin-bottom: 16px;
	}

	.empty-text {
		font-size: 15px;
		color: #999999;
	}

	/* 加载状态 */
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
</style>
�$ *cascade08�$�$*cascade08�$�0 *cascade08�0�0*cascade08�0�0 *cascade08�0�0*cascade08�0�1 *cascade08�1�2*cascade08�2�2 *cascade08�2�2*cascade08�2�6 *cascade08�6�6*cascade08�6�6 *cascade08�6�6*cascade08�6�7 *cascade08�7�7*cascade08�7�7 *cascade08�7�7*cascade08�7�h *cascade082?file:///d:/erandRunning-front/pages/delivery/orders/history.vue