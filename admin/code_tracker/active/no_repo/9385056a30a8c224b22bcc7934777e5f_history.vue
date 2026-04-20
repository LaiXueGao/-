��<template>
	<view class="container">
		<!-- 搜索和筛选区域 -->
		<view class="search-filter-container">
			<view class="search-box">
				<input 
					class="search-input" 
					placeholder="搜索订单号、物品名称" 
					v-model="searchKeyword"
					@confirm="searchOrders"
				/>
				<view class="search-btn" @click="searchOrders">
					<text class="search-icon">🔍</text>
				</view>
			</view>
			
			<view class="filter-row">
				<view class="filter-item" @click="showDatePicker">
					<text class="filter-label">时间</text>
					<text class="filter-value">{{timeFilterText}}</text>
					<text class="filter-arrow">▼</text>
				</view>
				
				<view class="filter-item" @click="showStatusPicker">
					<text class="filter-label">状态</text>
					<text class="filter-value">{{statusFilterText}}</text>
					<text class="filter-arrow">▼</text>
				</view>
				
				<view class="filter-item" @click="showTypePicker">
					<text class="filter-label">类型</text>
					<text class="filter-value">{{typeFilterText}}</text>
					<text class="filter-arrow">▼</text>
				</view>
			</view>
		</view>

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
					<view class="order-actions">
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
			
			<!-- 空状态 -->
			<view class="empty-state" v-if="orderList.length === 0 && !loading">
				<text class="empty-icon">📦</text>
				<text class="empty-text">暂无订单记录</text>
				<text class="empty-tip">试试调整筛选条件</text>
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

		<!-- 时间选择器 -->
		<picker 
			mode="date" 
			:value="timeFilter" 
			@change="onTimeChange"
		>
			<view></view>
		</picker>
		
		<!-- 状态选择器 -->
		<picker 
			mode="selector" 
			:range="statusOptions" 
			:value="statusFilterIndex"
			:range-key="'label'"
			@change="onStatusChange"
		>
			<view></view>
		</picker>
		
		<!-- 类型选择器 -->
		<picker 
			mode="selector" 
			:range="typeOptions" 
			:value="typeFilterIndex"
			:range-key="'label'"
			@change="onTypeChange"
		>
			<view></view>
		</picker>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				searchKeyword: '',
				timeFilter: '',
				statusFilter: '',
				typeFilter: '',
				timeFilterText: '全部',
				statusFilterText: '全部',
				typeFilterText: '全部',
				statusFilterIndex: 0,
				typeFilterIndex: 0,
				statusOptions: [
					{ label: '全部', value: '' },
					{ label: '待接单', value: '1' },
					{ label: '已接单', value: '2' },
					{ label: '配送中', value: '3' },
					{ label: '已完成', value: '4' },
					{ label: '已取消', value: '5' }
				],
				typeOptions: [
					{ label: '全部', value: '' },
					{ label: '代拿快递', value: 'delivery' },
					{ label: '跑腿取餐', value: 'takeaway' },
					{ label: '取送物品', value: 'pickup' },
					{ label: '寝室搬家', value: 'moving' }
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
			searchOrders() {
				this.page = 1;
				this.noMoreData = false;
				this.loadOrderList();
			},
			showDatePicker() {
				// 触发时间选择器
				// 由于uni-app的picker组件需要直接绑定到元素上，这里使用一个隐藏的picker
				const picker = document.querySelector('picker[mode="date"]');
				if (picker) {
					picker.click();
				}
			},
			showStatusPicker() {
				// 触发状态选择器
				const picker = document.querySelectorAll('picker[mode="selector"]')[0];
				if (picker) {
					picker.click();
				}
			},
			showTypePicker() {
				// 触发类型选择器
				const picker = document.querySelectorAll('picker[mode="selector"]')[1];
				if (picker) {
					picker.click();
				}
			},
			onTimeChange(e) {
				this.timeFilter = e.detail.value;
				this.timeFilterText = e.detail.value || '全部';
				this.page = 1;
				this.noMoreData = false;
				this.loadOrderList();
			},
			onStatusChange(e) {
				this.statusFilterIndex = e.detail.value;
				const selectedStatus = this.statusOptions[e.detail.value];
				this.statusFilter = selectedStatus.value;
				this.statusFilterText = selectedStatus.label;
				this.page = 1;
				this.noMoreData = false;
				this.loadOrderList();
			},
			onTypeChange(e) {
				this.typeFilterIndex = e.detail.value;
				const selectedType = this.typeOptions[e.detail.value];
				this.typeFilter = selectedType.value;
				this.typeFilterText = selectedType.label;
				this.page = 1;
				this.noMoreData = false;
				this.loadOrderList();
			},
			loadOrderList(refresh = false) {
				if (this.loading) return;
				
				this.loading = true;
				
                // Construct API params
                const params = {
                    page: this.page,
                    pageSize: this.pageSize,
                    // Map filters to API params
                    keyword: this.searchKeyword || undefined,
                    status: this.statusFilter || undefined,
                    serviceType: this.typeFilter ? this.getTypeId(this.typeFilter) : undefined,
                    startTime: this.timeFilter ? this.timeFilter + ' 00:00:00' : undefined,
                    endTime: this.timeFilter ? this.timeFilter + ' 23:59:59' : undefined
                };

				import('@/api/order.js').then(module => {
                    const orderApi = module.default;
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
            getTypeId(typeValue) {
                const map = { 'delivery': 1, 'takeaway': 2, 'pickup': 3, 'moving': 4 };
                return map[typeValue];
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
                const map = { 1: 'status-pending', 2: 'status-accepted', 3: 'status-delivering', 4: 'status-completed', 5: 'status-cancelled' };
                return map[status] || '';
            },
			getMockData() {
				// 模拟历史订单数据
				const allOrders = [
					{
						id: '123456789',
						typeIcon: '📦',
						typeName: '代拿快递',
						typeValue: 'delivery',
						itemName: '中通快递',
						pickupAddress: 'XX大学快递驿站',
						deliveryAddress: 'XX大学学生宿舍5栋201',
						fee: '7.00',
						status: 4, // 1-待接单 2-已接单 3-配送中 4-已完成 5-已取消
						statusText: '已完成',
						statusClass: 'status-completed',
						createTime: '2023-05-20 14:30:25'
					},
					{
						id: '123456790',
						typeIcon: '🍟',
						typeName: '跑腿取餐',
						typeValue: 'takeaway',
						itemName: '麦当劳套餐',
						pickupAddress: 'XX大学北门麦当劳',
						deliveryAddress: 'XX大学学生宿舍3栋502',
						fee: '8.00',
						status: 4,
						statusText: '已完成',
						statusClass: 'status-completed',
						createTime: '2023-05-19 12:15:30'
					},
					{
						id: '123456791',
						typeIcon: '🎁',
						typeName: '取送物品',
						typeValue: 'pickup',
						itemName: '文件资料',
						pickupAddress: 'XX大学行政楼A座302',
						deliveryAddress: 'XX大学图书馆B区',
						fee: '5.00',
						status: 4,
						statusText: '已完成',
						statusClass: 'status-completed',
						createTime: '2023-05-18 10:45:12'
					},
					{
						id: '123456792',
						typeIcon: '📦',
						typeName: '代拿快递',
						typeValue: 'delivery',
						itemName: '顺丰快递',
						pickupAddress: 'XX大学快递驿站',
						deliveryAddress: 'XX大学学生宿舍7栋405',
						fee: '6.00',
						status: 5,
						statusText: '已取消',
						statusClass: 'status-cancelled',
						createTime: '2023-05-17 16:20:18'
					},
					{
						id: '123456793',
						typeIcon: '🚚',
						typeName: '寝室搬家',
						typeValue: 'moving',
						itemName: '行李物品',
						pickupAddress: 'XX大学学生宿舍2栋301',
						deliveryAddress: 'XX大学学生宿舍8栋602',
						fee: '20.00',
						status: 4,
						statusText: '已完成',
						statusClass: 'status-completed',
						createTime: '2023-05-16 09:30:45'
					},
					{
						id: '123456794',
						typeIcon: '📦',
						typeName: '代拿快递',
						typeValue: 'delivery',
						itemName: '圆通快递',
						pickupAddress: 'XX大学快递驿站',
						deliveryAddress: 'XX大学学生宿舍4栋303',
						fee: '7.00',
						status: 4,
						statusText: '已完成',
						statusClass: 'status-completed',
						createTime: '2023-05-15 14:20:33'
					},
					{
						id: '123456795',
						typeIcon: '🍔',
						typeName: '跑腿取餐',
						typeValue: 'takeaway',
						itemName: '肯德基套餐',
						pickupAddress: 'XX大学南门肯德基',
						deliveryAddress: 'XX大学学生宿舍6栋501',
						fee: '8.00',
						status: 4,
						statusText: '已完成',
						statusClass: 'status-completed',
						createTime: '2023-05-14 18:45:22'
					},
					{
						id: '123456796',
						typeIcon: '🎁',
						typeName: '取送物品',
						typeValue: 'pickup',
						itemName: '书籍资料',
						pickupAddress: 'XX大学图书馆A区',
						deliveryAddress: 'XX大学学生宿舍1栋402',
						fee: '5.00',
						status: 4,
						statusText: '已完成',
						statusClass: 'status-completed',
						createTime: '2023-05-13 11:30:15'
					}
				];
				
				// 根据筛选条件过滤数据
				let filteredOrders = allOrders;
				
				// 按关键词搜索
				if (this.searchKeyword) {
					filteredOrders = filteredOrders.filter(order => 
						order.id.includes(this.searchKeyword) || 
						order.itemName.includes(this.searchKeyword)
					);
				}
				
				// 按状态筛选
				if (this.statusFilter) {
					filteredOrders = filteredOrders.filter(order => order.status.toString() === this.statusFilter);
				}
				
				// 按类型筛选
				if (this.typeFilter) {
					filteredOrders = filteredOrders.filter(order => order.typeValue === this.typeFilter);
				}
				
				// 按时间筛选
				if (this.timeFilter) {
					filteredOrders = filteredOrders.filter(order => 
						order.createTime.startsWith(this.timeFilter)
					);
				}
				
				// 模拟分页，每次返回部分数据
				const start = (this.page - 1) * this.pageSize;
				const end = start + this.pageSize;
				return filteredOrders.slice(start, end);
			},
			viewOrderDetail(orderId) {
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

	/* 搜索和筛选区域 */
	.search-filter-container {
		background-color: #FFFFFF;
		padding: 15px;
	}

	.search-box {
		display: flex;
		align-items: center;
		background-color: #F5F5F5;
		border-radius: 20px;
		padding: 0 15px;
		margin-bottom: 15px;
	}

	.search-input {
		flex: 1;
		height: 36px;
		font-size: 14px;
		color: #333333;
	}

	.search-btn {
		width: 24px;
		height: 24px;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.search-icon {
		font-size: 16px;
		color: #999999;
	}

	.filter-row {
		display: flex;
		justify-content: space-between;
	}

	.filter-item {
		flex: 1;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 8px 0;
		border-radius: 4px;
		background-color: #F5F5F5;
		margin: 0 5px;
	}

	.filter-item:first-child {
		margin-left: 0;
	}

	.filter-item:last-child {
		margin-right: 0;
	}

	.filter-label {
		font-size: 13px;
		color: #666666;
		margin-right: 5px;
	}

	.filter-value {
		font-size: 13px;
		color: #333333;
		margin-right: 5px;
	}

	.filter-arrow {
		font-size: 10px;
		color: #999999;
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
</style>��*cascade082:file:///d:/erandRunning-front/pages/user/order/history.vue