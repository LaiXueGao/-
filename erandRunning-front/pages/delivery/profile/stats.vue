<template>
	<view class="container">
		<!-- 使用原生导航栏，不再需要自定义 nav-header -->
		
		<!-- 时间维度切换 (1:1 还原主页选项卡样式) -->
		<view class="tab-scroll-box">
			<view class="tab-fixed-row">
				<view 
					class="tab-item-fixed" 
					:class="{active: currentTab === 'today'}" 
					@click="switchTab('today')"
				>
					<text class="tab-text">今日订单</text>
					<view class="tab-indicator" v-if="currentTab === 'today'"></view>
				</view>
				<view 
					class="tab-item-fixed" 
					:class="{active: currentTab === 'month'}" 
					@click="switchTab('month')"
				>
					<text class="tab-text">月订单</text>
					<view class="tab-indicator" v-if="currentTab === 'month'"></view>
				</view>
			</view>
		</view>

		<view class="content-body">
			<!-- 统计展示卡片 -->
			<view class="stats-card">
				<view class="card-main">
					<view class="data-item">
						<view class="data-value-row">
							<text class="data-value">{{ statsData.completed || 0 }}</text>
							<text class="unit">单</text>
						</view>
						<text class="data-label">完成订单</text>
					</view>
					<view class="data-item">
						<view class="data-value-row">
							<text class="data-value">{{ statsData.income || '0.00' }}</text>
							<text class="unit">元</text>
						</view>
						<text class="data-label">预估收益</text>
					</view>
				</view>
				<view class="card-footer" @click="navigateTo('/pages/delivery/income/index')">
					<text class="footer-note">收入相关信息请前往“我的账户”查看</text>
					<uni-icons type="right" size="14" color="rgba(255,255,255,0.8)" class="help-icon"></uni-icons>
				</view>
			</view>

			<!-- 历史记录列表 (完全对标主订单卡片样式) -->
			<view class="history-list">
				<view 
					class="order-card" 
					v-for="(order, index) in historyList" 
					:key="index"
					@click="goToDetail(order)"
				>
					<view class="order-header">
						<view class="header-left">
							<view class="order-type" :class="'type-' + order.typeSlug">
								{{ order.typeName }}
							</view>
							<text class="order-no">{{ order.orderNo }}</text>
						</view>
						<view 
							class="order-status" 
							:class="'status-' + order.status"
						>
							{{ order.statusText }}
						</view>
					</view>

					<view class="route-info">
						<view class="route-item">
							<view class="route-dot pickup">取</view>
							<view class="route-detail">
								<text class="route-full">{{ order.pickupAddress }}</text>
							</view>
						</view>
						<view class="route-line"></view>
						<view class="route-item">
							<view class="route-dot delivery">送</view>
							<view class="route-detail">
								<text class="route-full">{{ order.deliveryAddress }}</text>
							</view>
						</view>
					</view>

					<view class="order-info-footer">
						<view class="info-item">
							<text class="info-icon">🕙</text>
							<text class="info-text">{{ order.time }} 送达</text>
						</view>
						<view class="info-item">
							<text class="info-icon">💰</text>
							<text class="info-price">收益 ¥{{ order.amount }}</text>
						</view>
					</view>
				</view>

				<view v-if="historyList.length === 0" class="empty-holder">
					<text class="empty-icon">📦</text>
					<text class="empty-text">暂无相关历史记录</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js';

	export default {
		data() {
			return {
				currentTab: 'today',
				statsData: {
					completed: 0,
					cancelled: 0,
					income: '0.00'
				},
				historyList: []
			}
		},
		onLoad() {
			this.refreshData();
		},
		methods: {
			refreshData() {
				this.loadStats();
				this.loadHistory();
			},
			loadStats() {
				deliveryApi.getStats().then(res => {
					if (this.currentTab === 'today') {
						this.statsData = {
							completed: res.todayCompleted,
							cancelled: res.todayCancelled,
							income: res.todayIncome
						};
					} else {
						this.statsData = {
							completed: res.monthCompleted,
							cancelled: res.monthCancelled,
							income: res.monthIncome
						};
					}
				});
			},
			loadHistory() {
				// 参数设为空字符串，触发后端的 else 分支（返回所有 4,5 历史单）
				const params = { page: 1, pageSize: 50, status: '' };
				deliveryApi.getOrderList(params).then(res => {
					let list = res.list || res.records || [];
					
					// 前端基于当前 Tab 进行日期过滤
					const now = new Date();
					const y = now.getFullYear();
					const m = String(now.getMonth() + 1).padStart(2, '0');
					const d = String(now.getDate()).padStart(2, '0');
					const todayStr = `${y}-${m}-${d}`;
					const monthStr = `${y}-${m}`;
					
					list = list.filter(o => {
						const rawTime = o.time || o.completedAt || o.createTime;
						if (!rawTime) return false;
						if (this.currentTab === 'today') {
							return rawTime.startsWith(todayStr);
						} else if (this.currentTab === 'month') {
							return rawTime.startsWith(monthStr);
						}
						return true;
					});
					
					// 直接映射后端已解析好的字段，避免前端重复 JSON 解析报错
					this.historyList = list.map(o => {
						const typeNames = { 1: '帮忙取', 2: '帮忙送', 3: '校外服务', 4: '打印服务', 5: '行李代搬', 6: '驿站代取' };
						const slugs = { 1: 'pickup', 2: 'delivery', 3: 'other', 4: 'delivery', 5: 'other', 6: 'pickup' };
						const statusTexts = { 4: '已完成', 5: '已取消' };

						// 安全地截取时间
						let displayTime = '刚刚';
						try {
							const rawTime = o.time || o.completedAt || o.createTime;
							if (rawTime) {
								if (rawTime.includes(' ')) {
									// 格式: 2024-03-16 11:38:00 -> 03-16 11:38
									displayTime = rawTime.substring(5, 16);
								} else if (rawTime.includes('T')) {
									// 格式: 2024-03-16T11:38:00 -> 03-16 11:38
									displayTime = rawTime.substring(5, 10) + ' ' + rawTime.substring(11, 16);
								}
							}
						} catch (e) {
							console.error('Time Format Error', e);
						}

						return {
							id: o.id,
							orderNo: o.orderNo || ('DD' + o.id),
							time: displayTime,
							pickupAddress: o.pickupAddress || '点击查看详情',
							pickupName: o.pickupName || '客户',
							deliveryAddress: o.deliveryAddress || '点击查看详情',
							deliveryName: o.deliveryName || '收货人',
							amount: o.income || o.totalAmount || '0.00',
							status: o.status,
							statusText: statusTexts[o.status] || '已结算',
							typeName: typeNames[o.serviceType] || '代办',
							typeSlug: slugs[o.serviceType] || 'delivery'
						};
					});
				}).catch(err => {
					console.error('Fetch History Failed', err);
				});
			},
			switchTab(tab) {
				this.currentTab = tab;
				this.refreshData();
			},
			navigateTo(url) {
				uni.navigateTo({ url });
			},
			goToDetail(order) {
				uni.navigateTo({ url: `/pages/delivery/orders/detail?id=${order.id}` });
			},
			goBack() {
				// 虽然有了原生返回，但保留此方法以防万一
				uni.navigateBack();
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #f8f8f8;
	}

	/* 选项卡样式 - 完全对标 delivery-order-list.vue */
	.tab-scroll-box {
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
	}

	.tab-text {
		font-size: 15px;
		color: #666666;
		font-weight: 500;
	}

	.tab-item-fixed.active .tab-text {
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

	.content-body {
		padding: 16px;
	}

	/* 统计卡片样式 */
	.stats-card {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 16px;
		padding: 24px 16px 12px;
		margin-bottom: 24px;
		box-shadow: 0 8px 16px rgba(255, 107, 53, 0.15);
	}

	.card-main {
		display: flex;
		justify-content: space-between;
		margin-bottom: 20px;
	}

	.data-item {
		flex: 1;
		text-align: center;
	}

	.data-value {
		font-size: 28px;
		font-weight: bold;
		color: #ffffff;
	}

	.unit {
		font-size: 12px;
		color: #ffffff;
		margin-left: 2px;
	}

	.data-label {
		display: block;
		font-size: 13px;
		color: rgba(255, 255, 255, 0.8);
		margin-top: 4px;
	}

	.card-footer {
		border-top: 0.5px solid rgba(255, 255, 255, 0.2);
		padding-top: 10px;
		text-align: center;
	}

	.footer-note {
		font-size: 12px;
		color: rgba(255, 255, 255, 0.9);
	}

	/* 历史单据卡片 - 严格遵循主列表样式 */
	.order-card {
		background: #ffffff;
		border-radius: 16px;
		padding: 16px;
		margin-bottom: 16px;
		box-shadow: 0 2px 12px rgba(255, 107, 53, 0.06);
	}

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
		gap: 10px;
		flex: 1;
	}

	.order-type {
		padding: 4px 10px;
		border-radius: 12px;
		font-size: 12px;
		font-weight: 600;
	}

	.type-pickup { background: linear-gradient(135deg, #E0F2F1 0%, #B2DFDB 100%); color: #00796B; }
	.type-delivery { background: linear-gradient(135deg, #FFF5F0 0%, #FFE8DC 100%); color: #FF6B35; }
	.type-other { background: linear-gradient(135deg, #F3E5F5 0%, #E1BEE7 100%); color: #9C27B0; }

	.order-no {
		font-size: 13px;
		color: #999999;
	}

	.order-status {
		padding: 4px 12px;
		border-radius: 12px;
		font-size: 12px;
		font-weight: 600;
	}

	.status-4 { background: linear-gradient(135deg, #F5F5F5 0%, #E0E0E0 100%); color: #757575; }
	.status-5 { background: linear-gradient(135deg, #FFEBEE 0%, #FFCDD2 100%); color: #F44336; }

	.route-info {
		margin-bottom: 12px;
	}

	.route-item {
		display: flex;
		align-items: flex-start;
	}

	.route-dot {
		width: 24px;
		height: 24px;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 12px;
		color: #ffffff;
		font-weight: 600;
		margin-right: 12px;
		flex-shrink: 0;
	}

	.route-dot.pickup { background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%); }
	.route-dot.delivery { background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%); }

	.route-detail {
		flex: 1;
		display: flex;
		align-items: center;
		min-height: 24px;
	}

	.route-full {
		font-size: 14px;
		color: #333333;
		line-height: 1.4;
	}

	.route-line {
		width: 2px;
		height: 12px;
		background: linear-gradient(180deg, #FF6B35 0%, #4CAF50 100%);
		margin-left: 11px;
	}

	.order-info-footer {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding-top: 12px;
		border-top: 1px solid #F5F5F5;
	}

	.info-item {
		display: flex;
		align-items: center;
		gap: 6px;
	}

	.info-text {
		font-size: 12px;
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

	.empty-holder {
		text-align: center;
		padding: 100px 0;
	}

	.empty-icon {
		font-size: 50px;
		display: block;
		margin-bottom: 10px;
	}

	.empty-text {
		color: #999;
		font-size: 14px;
	}
</style>
