<template>
	<view class="container">

		<!-- 收入概览卡片 -->
		<view class="income-overview">
			<view class="overview-bg"></view>
			<view class="overview-content">
				<view class="total-section">
					<text class="total-label">累计收入（元）</text>
					<text class="total-amount">{{ totalIncome }}</text>
				</view>
				
				<view class="stats-grid">
					<view class="stat-item">
						<text class="stat-value">{{ todayIncome }}</text>
						<text class="stat-label">今日收入</text>
					</view>
					<view class="stat-divider"></view>
					<view class="stat-item">
						<text class="stat-value">{{ monthIncome }}</text>
						<text class="stat-label">本月收入</text>
					</view>
					<view class="stat-divider"></view>
					<view class="stat-item">
						<text class="stat-value">{{ availableBalance }}</text>
						<text class="stat-label">可提现</text>
					</view>
				</view>
			</view>
		</view>


		<!-- 收入明细 -->
		<view class="income-detail-section">
			<view class="section-header">
				<text class="section-title">收入明细</text>
				<view class="more-link" @click="goToDetail">
					<text class="more-text">查看全部</text>
					<text class="more-arrow">＞</text>
				</view>
			</view>

			<view class="detail-list">
				<view 
					v-for="(item, index) in incomeList" 
					:key="index"
					class="detail-item"
				>
					<view class="detail-left">
						<view class="detail-icon" :class="getIconClass(item.type)">
							<text>{{ getTypeIcon(item.type) }}</text>
						</view>
						<view class="detail-info">
							<text class="detail-title">{{ item.title }}</text>
							<text class="detail-time">{{ item.time }}</text>
						</view>
					</view>
					<view class="detail-right">
						<text class="detail-amount" :class="item.amount > 0 ? 'income' : 'expense'">
							{{ item.amount > 0 ? '+' : '' }}{{ item.amount }}
						</text>
					</view>
				</view>

				<!-- 空状态 -->
				<view v-if="incomeList.length === 0" class="empty-state">
					<text class="empty-icon">💰</text>
					<text class="empty-text">暂无收入记录</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				totalIncome: '0.00',
				todayIncome: '0.00',
				monthIncome: '0.00',
				availableBalance: '0.00',
				incomeList: []
			}
		},
		
		onLoad() {
			this.loadData();
		},
		
		methods: {
			loadData() {
				// 加载概览
				deliveryApi.getIncomeOverview().then(res => {
					this.totalIncome = res.totalIncome || '0.00';
					this.todayIncome = res.todayIncome || '0.00';
					this.monthIncome = res.monthIncome || '0.00';
					this.availableBalance = res.availableBalance || '0.00';
				}).catch(err => {
					console.error('Failed to load income overview:', err);
					this.totalIncome = '0.00';
					this.todayIncome = '0.00';
					this.monthIncome = '0.00';
					this.availableBalance = '0.00';
				});

				// 加载明细
				this.loadIncomeList();
			},

			// 加载收入数据
			loadIncomeList() {
				uni.showLoading({ title: '加载中' });
				deliveryApi.getIncomeList({ page: 1, pageSize: 20 }).then(res => {
					uni.hideLoading();
					this.incomeList = res.list || [];
				}).catch(err => {
					uni.hideLoading();
					console.error('Failed to load income list:', err);
					this.incomeList = [];
				});
			},
			
			// 获取类型图标
			getTypeIcon(type) {
				const icons = {
					'order': '📦',
					'withdraw': '💸',
					'bonus': '🎁'
				};
				return icons[type] || '💰';
			},
			
			// 获取图标样式类
			getIconClass(type) {
				return `icon-${type}`;
			},
			
			// 去提现页面
			goToWithdraw() {
				uni.navigateTo({
					url: '/pages/delivery/income/withdraw'
				});
			},
			
			// 去明细页面
			goToDetail() {
				uni.navigateTo({
					url: '/pages/delivery/income/income-detail'
				});
			},
			
			// 去提现记录
			goToRecord() {
				uni.navigateTo({
					url: '/pages/delivery/income/withdraw-record'
				});
			},
			
			// 返回上一页
			goBack() {
				uni.navigateBack();
			},
			
			// 去银行卡管理
			goToBankCard() {
				uni.navigateTo({
					url: '/pages/delivery/income/bank-card-list'
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: linear-gradient(180deg, #FFF5F0 0%, #F5F5F5 100%);
		padding-bottom: 20px;
	}

	/* 顶部导航 */

	/* 收入概览卡片 */
	.income-overview {
		position: relative;
		margin: 16px;
		border-radius: 20px;
		overflow: hidden;
		box-shadow: 0 4px 20px rgba(255, 107, 53, 0.15);
	}

	.overview-bg {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
	}

	.overview-content {
		position: relative;
		padding: 24px 20px;
		color: #FFFFFF;
	}

	.total-section {
		margin-bottom: 24px;
	}

	.total-label {
		font-size: 14px;
		color: rgba(255, 255, 255, 0.9);
		display: block;
		margin-bottom: 8px;
	}

	.total-amount {
		font-size: 40px;
		font-weight: 700;
		color: #FFFFFF;
		display: block;
		line-height: 1.2;
	}

	.stats-grid {
		display: flex;
		background: rgba(255, 255, 255, 0.15);
		backdrop-filter: blur(10px);
		border-radius: 16px;
		padding: 16px 0;
	}

	.stat-item {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.stat-value {
		font-size: 20px;
		font-weight: 600;
		color: #FFFFFF;
		margin-bottom: 6px;
	}

	.stat-label {
		font-size: 12px;
		color: rgba(255, 255, 255, 0.8);
	}

	.stat-divider {
		width: 1px;
		background: rgba(255, 255, 255, 0.2);
	}

	/* 快捷操作 */
	.quick-actions {
		display: flex;
		background: #FFFFFF;
		margin: 0 16px 16px;
		padding: 20px 0;
		border-radius: 16px;
		box-shadow: 0 2px 12px rgba(255, 107, 53, 0.06);
	}

	.action-btn {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 8px;
	}

	.action-icon {
		font-size: 32px;
	}

	.action-text {
		font-size: 13px;
		color: #333333;
		font-weight: 500;
	}

	/* 收入明细区域 */
	.income-detail-section {
		background: #FFFFFF;
		margin: 0 16px;
		border-radius: 16px;
		padding: 16px;
		box-shadow: 0 2px 12px rgba(255, 107, 53, 0.06);
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 16px;
	}

	.section-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	.more-link {
		display: flex;
		align-items: center;
		gap: 4px;
	}

	.more-text {
		font-size: 13px;
		color: #999999;
	}

	.more-arrow {
		font-size: 14px;
		color: #CCCCCC;
	}

	/* 明细列表 */
	.detail-list {
		min-height: 200px;
	}

	.detail-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 14px 0;
		border-bottom: 1px solid #F5F5F5;
	}

	.detail-item:last-child {
		border-bottom: none;
	}

	.detail-left {
		display: flex;
		align-items: center;
		gap: 12px;
		flex: 1;
	}

	.detail-icon {
		width: 44px;
		height: 44px;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 24px;
	}

	.detail-icon.icon-order {
		background: linear-gradient(135deg, #FFF5F0 0%, #FFE8DC 100%);
	}

	.detail-icon.icon-withdraw {
		background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
	}

	.detail-icon.icon-bonus {
		background: linear-gradient(135deg, #FFF9C4 0%, #FFF59D 100%);
	}

	.detail-info {
		display: flex;
		flex-direction: column;
		gap: 4px;
		flex: 1;
	}

	.detail-title {
		font-size: 15px;
		color: #333333;
		font-weight: 500;
	}

	.detail-time {
		font-size: 12px;
		color: #999999;
	}

	.detail-right {
		flex-shrink: 0;
	}

	.detail-amount {
		font-size: 18px;
		font-weight: 600;
	}

	.detail-amount.income {
		color: #4CAF50;
	}

	.detail-amount.expense {
		color: #999999;
	}

	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 60px 20px;
	}

	.empty-icon {
		font-size: 60px;
		margin-bottom: 16px;
	}

	.empty-text {
		font-size: 15px;
		color: #999999;
	}
</style>
