<template>
	<view class="container">

		<!-- 筛选栏 (仅在历史记录模式下显示) -->
		<view class="filter-bar" v-if="filteredTabs.length > 0">
			<view class="tab-fixed-row">
				<view 
					v-for="(tab, index) in filteredTabs" 
					:key="index"
					class="tab-item-fixed"
					:class="{'active': currentTab === index}"
					@click="switchTab(index)"
				>
					<text class="tab-text">{{ tab.name }}</text>
					<view class="tab-indicator" v-if="currentTab === index"></view>
				</view>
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
						<view class="header-left">
							<view class="order-type" :class="'type-' + mapTypeSlug(order.serviceType)">
								{{ getTypeText(order.serviceType) }}
							</view>
							<text class="order-no">{{ order.orderNo }}</text>
						</view>
						<view class="order-status" :class="'status-' + order.status">
							{{ getStatusText(order.status) }}
						</view>
					</view>

					<!-- 路线信息 -->
					<view class="route-info">
						<view class="route-item">
							<view class="route-dot pickup"></view>
							<view class="route-detail">
								<text class="route-name">{{ order.pickupName }}</text>
								<text class="route-address">{{ order.pickupAddress }}</text>
								<text class="route-phone" v-if="order.pickupPhone && order.pickupPhone !== '无电话'">{{ order.pickupPhone }}</text>
							</view>
						</view>
						<view class="route-line"></view>
						<view class="route-item">
							<view class="route-dot delivery"></view>
							<view class="route-detail">
								<text class="route-name">{{ order.deliveryName }}</text>
								<text class="route-address">{{ order.deliveryAddress }}</text>
								<text class="route-phone" v-if="order.deliveryPhone && order.deliveryPhone !== '无电话'">{{ order.deliveryPhone }}</text>
							</view>
						</view>
					</view>

					<!-- 订单信息 -->
					<view class="order-info">
						<view class="info-item">
							<text class="info-icon">🕙</text>
							<text class="info-text">需在 {{ order.deliveryTime }} 前送达</text>
						</view>
						<view class="info-item">
							<text class="info-icon">💰</text>
							<text class="info-price">¥{{ order.income }}</text>
						</view>
					</view>

					<!-- 操作按钮 -->
					<view class="order-actions" v-if="showActions(order)">
						<view 
							v-if="order.status === 'pending'" 
							class="slider-container"
						>
							<view class="slider-progress" :style="{ width: (order.slideX + 44) + 'px' }"></view>
							<view class="slider-text" :style="{ color: order.slideX > 120 ? '#FFFFFF' : '#999999' }">右滑接单</view>
							<view 
								class="slider-handle" 
								:style="{ transform: 'translateX(' + order.slideX + 'px)' }"
								@touchstart.stop.prevent="onSlideStart($event, order)"
								@touchmove.stop.prevent="onSlideMove($event, order)"
								@touchend.stop.prevent="onSlideEnd($event, order)"
							>
								<text class="slider-icon">➜</text>
							</view>
						</view>
						
						<view class="accepted-actions-wrapper" v-if="order.status === 'accepted'">
							<button 
								class="btn btn-outline" 
								style="flex: 1; border-color: #ff4d4f; color: #ff4d4f; margin-right: 10px;"
								@click.stop="rejectOrder(order)"
							>
								取消接单
							</button>
							<button 
								class="btn btn-primary"
								style="flex: 2;"
								@click.stop="startPickup(order)"
							>
								确认取货
							</button>
						</view>
						
						<button 
							v-if="order.status === 'delivering'" 
							class="btn btn-primary btn-full"
							@click.stop="finishDelivery(order)"
						>
							确认送达
						</button>

						<!-- 历史订单增加删除功能 -->
						<button 
							v-if="['completed', 'cancelled'].includes(order.status)" 
							class="btn btn-outline btn-full"
							style="margin-top: 10px; border-color: #ff4d4f; color: #ff4d4f;"
							@click.stop="removeOrder(order)"
						>
							删除记录
						</button>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view v-else class="empty-state">
				<text class="empty-icon">📦</text>
				<text class="empty-text">暂无订单</text>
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
	import deliveryApi from '../../api/delivery.js'

	export default {
		props: {
			status: {
				type: String,
				default: null
			}
		},
		data() {
			return {
				currentTab: 0,
				tabs: [
					{ name: '全部', status: '', count: 0 },
					{ name: '待取货', status: '2', count: 0 },
					{ name: '配送中', status: '3', count: 0 },
					{ name: '待接单', status: '1', count: 0 },
					{ name: '已完成', status: '4', count: 0 },
					{ name: '已取消', status: '5', count: 0 }
				],
				orderList: [],
				page: 1,
				pageSize: 10,
				hasMore: true,
				loading: false,
				statusBarHeight: 0
			}
		},
		
		watch: {
			// 监听 status prop 的变化，实现父组件切换状态时子组件自动刷新
			status: {
				handler(newVal) {
					console.log('--- status prop changed ---', newVal);
					this.currentTab = 0; // 切换模式时重置选中项
					this.refreshList();
				},
				immediate: false
			}
		},

		computed: {
			// 动态过滤选项卡：
			// 如果父组件传了 status，说明是特定列表（待取货/配送中），隐藏筛选栏
			// 如果没传 status（底栏进入），则显示“全部”、“已完成”和“已取消”
			filteredTabs() {
				if (this.status && this.status !== '') return [];
				return this.tabs.filter(tab => ['', '4', '5'].includes(tab.status));
			}
		},
		
		created() {
			// 在组件级别加载状态栏高度
			try {
				this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight || 0;
			} catch (e) {}
		},
		
		onLoad(options) {
			console.log('--- 列表组件 onLoad ---', options);
			if (options.status) {
				const statusIndex = this.tabs.findIndex(tab => tab.status === options.status);
				if (statusIndex !== -1) {
					this.currentTab = statusIndex;
				}
			}
			// 确保在状态设置完成后立即刷新
			this.refreshList();
		},

		mounted() {
			// 移除这里的自动加载，统一由页面的 onLoad/onShow 控制，防止状态还没设置好就加载了默认数据
		},

		methods: {
			// 供外部调用刷新
			onShow() {
				this.refreshList();
			},
			// 切换标签
			switchTab(index) {
				this.currentTab = index;
				this.refreshList();
			},
			
			// 加载订单列表
			loadOrderList() {
				if (this.loading) return;
				this.loading = true;
				uni.showLoading({ title: '加载中...' });
				
				// 关键修复：显式判断查询状态
				let currentRequestStatus = '';
				if (this.status && this.status !== '') {
					currentRequestStatus = this.status;
				} else {
					// 历史中心模式：取当前选中的历史标签状态
					const activeTab = this.filteredTabs[this.currentTab];
					currentRequestStatus = activeTab ? activeTab.status : '4'; 
				}

				const params = {
					page: this.page,
					pageSize: this.pageSize,
					status: currentRequestStatus
				};

				deliveryApi.getOrderList(params).then(res => {
					// 关键修复：nowStatus 必须和 currentRequestStatus 的计算逻辑完全一致
					let nowStatus = '';
					if (this.status && this.status !== '') {
						nowStatus = this.status;
					} else {
						const activeTab = this.filteredTabs[this.currentTab];
						nowStatus = activeTab ? activeTab.status : '4';
					}

					if (currentRequestStatus !== nowStatus) {
						console.log('--- 丢弃过期请求数据 ---');
						// 虽然丢弃，但也要结束 loading
						this.loading = false;
						uni.hideLoading();
						return;
					}

					uni.hideLoading();
					this.loading = false;
					
					const list = (res && (res.list || res.records)) || (Array.isArray(res) ? res : []);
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
					uni.showToast({ title: '加载失败', icon: 'none' });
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
					serviceType: item.serviceType || item.service_type,
					status: this.mapStatus(item.status),
					pickupName: pickup.contactName || pickup.contact_name || pickup.name || pickup.userName || item.pickupName || '客户',
					pickupAddress: ((pickup.addressName || pickup.address_name || pickup.address || '') + ' ' + (pickup.detailAddress || pickup.detail_address || '')).trim() || item.pickupAddress || '地址信息缺失',
					pickupPhone: pickup.contactPhone || pickup.contact_phone || pickup.phone || item.pickupPhone || '',
					deliveryName: delivery.contactName || delivery.contact_name || delivery.name || delivery.userName || item.deliveryName || '客户',
					deliveryAddress: ((delivery.addressName || delivery.address_name || delivery.address || '') + ' ' + (delivery.detailAddress || delivery.detail_address || '')).trim() || item.deliveryAddress || '地址信息缺失',
					deliveryPhone: delivery.contactPhone || delivery.contact_phone || delivery.phone || item.deliveryPhone || '',
					createTime: item.createTime || '刚刚',
					deliveryTime: item.deliveryTime || '尽快',
					distance: item.distance || '0',
					income: item.income && item.income != 0 ? item.income : '15',
					// 滑动相关
					slideX: 0,
					startX: 0
				};
			},

			mapTypeSlug(type) {
				const slugs = { 1: 'pickup', 2: 'delivery', 3: 'other', 4: 'other', 5: 'delivery', 6: 'pickup' };
				return slugs[type] || 'other';
			},

			mapStatus(status) {
				const map = { 
					0: 'unpaid',
					1: 'pending', 
					2: 'accepted', 
					3: 'delivering',
					4: 'completed',
					5: 'cancelled'
				};
				return map[status] || status;
			},
			
			// 加载更多
			loadMore() {
				if (!this.hasMore || this.loading) return;
				this.page++;
				this.loadOrderList();
			},
			
			// 显示操作按钮
			showActions(order) {
				return ['pending', 'accepted', 'delivering', 'completed', 'cancelled'].includes(order.status);
			},
			
			// 取消订单：允许骑手在取货前放弃，退回大厅
			rejectOrder(order) {
				uni.showModal({
					title: '放弃确认',
					content: '确定要放弃此订单吗？操作后订单将被退回大厅。',
					confirmColor: '#ff4d4f',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: '处理中...' });
							deliveryApi.rejectOrder(order.id).then(() => {
								uni.hideLoading();
								uni.showToast({ title: '已取消接单', icon: 'success' });
								this.refreshList();
							}).catch(() => uni.hideLoading());
						}
					}
				});
			},
			
			// 滑动开始
			onSlideStart(e, order) {
				if (order.status !== 'pending') return;
				order.startX = e.touches[0].clientX;
				order.startSlideX = order.slideX || 0;
			},
			
			onSlideMove(e, order) {
				if (order.status !== 'pending') return;
				const deltaX = e.touches[0].clientX - order.startX;
				let newX = (order.startSlideX || 0) + deltaX;
				
				// 限制滑动范围
				const maxSlide = 240; 
				if (newX < 0) newX = 0;
				if (newX > maxSlide) newX = maxSlide;
				
				// 使用 $set 确保 Vue 能够侦测到深层对象的属性变化
				this.$set(order, 'slideX', newX);
			},
			
			// 滑动结束
			onSlideEnd(e, order) {
				if (order.status !== 'pending') return;
				const threshold = 180; // 触发阈值
				
				if (order.slideX >= threshold) {
					// 达到阈值，接单
					order.slideX = 240; // 锁定在末端
					this.acceptOrder(order);
				} else {
					// 未达到阈值，回弹
					// 可以加一个简单的动画效果，这里直接重置
					// 为更平滑体验，可以使用 nextTick 或 setTimeout
					this.$nextTick(() => {
						order.slideX = 0;
					});
				}
			},
			
			// 接受订单
			acceptOrder(order) {
				// 直接调用接口，不需要再次弹窗，因为滑动本身就是确认行为
				uni.showLoading({ title: '处理中...' });
				deliveryApi.acceptOrder(order.id).then(() => {
					uni.hideLoading();
					uni.showToast({ title: '接单成功', icon: 'success' });
					this.refreshList();
				}).catch(() => {
					uni.hideLoading();
					// 失败重置滑块
					order.slideX = 0;
				});
			},
			
			refreshList() {
				this.page = 1;
				this.orderList = [];
				this.loadOrderList();
			},
			
			// 开始取货
			startPickup(order) {
				uni.showModal({
					title: '确认取货',
					content: '确定已拿到客户物品了吗？',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: '处理中...' });
							deliveryApi.pickupOrder(order.id).then(() => {
								uni.hideLoading();
								uni.showToast({ title: '取货成功', icon: 'success' });
								this.refreshList();
							}).catch(() => uni.hideLoading());
						}
					}
				});
			},
			
			// 确认送达
			finishDelivery(order) {
				uni.showModal({
					title: '确认送达',
					content: '确定已将物品送达目的地了吗？',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: '处理中...' });
							deliveryApi.completeOrder(order.id).then(() => {
								uni.hideLoading();
								uni.showToast({ title: '送达成功', icon: 'success' });
								this.refreshList();
							}).catch(() => uni.hideLoading());
						}
					}
				});
			},
			
			// 查看详情
			goToDetail(order) {
				uni.navigateTo({
					url: `/pages/delivery/orders/detail?id=${order.id}`
				});
			},

			// 删除记录
			removeOrder(order) {
				uni.showModal({
					title: '删除确认',
					content: '确定要永久删除这条订单记录吗？',
					confirmColor: '#ff4d4f',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: '删除中...' });
							deliveryApi.deleteOrder(order.id).then(() => {
								uni.hideLoading();
								uni.showToast({ title: '删除成功' });
								this.refreshList();
							}).catch(() => {
								uni.hideLoading();
							});
						}
					}
				});
			},
			
			// 获取类型文本
			getTypeText(type) {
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
			
			// 获取状态文本
			getStatusText(status) {
				const map = {
					'unpaid': '待支付',
					'pending': '待接单',
					'accepted': '待取货',
					'delivering': '配送中',
					'completed': '已完成',
					'cancelled': '已取消'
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

	/* 筛选栏 */
	.filter-bar {
		background: #FFFFFF;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
		position: sticky;
		top: 0;
		z-index: 10;
	}

	.tab-fixed-row {
		display: flex;
		flex-direction: row;
		justify-content: space-around;
		align-items: center;
		width: 100%;
	}

	.tab-item-fixed {
		flex: 1;
		text-align: center;
		padding: 16px 0;
		position: relative;
		transition: all 0.3s;
	}

	.tab-item-fixed .tab-text {
		font-size: 15px;
		color: #666666;
		font-weight: 500;
	}

	.tab-item-fixed.active .tab-text {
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
		transition: all 0.3s;
	}

	.order-card:active {
		transform: scale(0.98);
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

	/* 路线信息 */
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

	/* 订单信息 */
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

	/* 操作按钮 */
	.order-actions {
		display: flex;
		justify-content: flex-end;
		gap: 10px;
		padding-top: 12px;
		border-top: 1px solid #F5F5F5;
	}

	.accepted-actions-wrapper {
		display: flex;
		width: 100%;
		justify-content: space-between;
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

	/* 滑动接单样式 */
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
		z-index: 3;
		pointer-events: none; 
		transition: color 0.2s;
	}

	.slider-progress {
		position: absolute;
		left: 0;
		top: 0;
		height: 100%;
		background: linear-gradient(90deg, #FF6B35 0%, #FF8C5A 100%);
		z-index: 1;
		border-radius: 24px;
		transition: none; /* 滑动时不需要过渡，要实时跟随 */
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
		/* 添加过渡效果会更平滑，但拖动时需要禁用过渡 */
	}

	.slider-icon {
		color: #FFFFFF;
		font-size: 16px;
		font-weight: bold;
	}

	/* 空状态 */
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