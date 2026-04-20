<template>
	<view class="container">
		<!-- 顶部导航栏占位 -->
		<view class="status-bar" :style="{ height: statusBarHeight + 'px' }"></view>
		<view class="nav-header">
			<view class="back-btn-box" @click="goBack">
				<view class="back-icon-arrow"></view>
			</view>
			<text class="nav-title">积分中心</text>
		</view>

		<view class="scroll-content">
			<!-- 积分概览卡片 -->
			<view class="points-overview-card">
				<view class="overview-header">
					<text class="overview-title">我的积分</text>
				</view>
				<view class="overview-content">
					<view class="points-display">
						<text class="points-value">{{userPoints}}</text>
						<text class="points-unit">积分</text>
					</view>
					<view class="points-info">
						<view class="info-item">
							<text class="info-label">本月获得</text>
							<text class="info-value">+{{monthlyEarned}}</text>
						</view>
						<view class="info-item">
							<text class="info-label">本月使用</text>
							<text class="info-value">-{{monthlyUsed}}</text>
						</view>
					</view>
				</view>
				<view class="overview-actions">
					<button class="action-btn primary" @click="goToPointsDetail">积分明细</button>
				</view>
			</view>

			<!-- 积分规则 -->
			<view class="rules-card">
				<view class="card-header">
					<text class="card-title">积分规则</text>
				</view>
				<view class="rules-content">
					<view class="rule-item" v-for="(rule, index) in pointsRules" :key="index">
						<view class="rule-left">
							<text class="rule-icon">{{rule.icon}}</text>
							<text class="rule-title">{{rule.title}}</text>
						</view>
						<text class="rule-points">+{{rule.points}}积分</text>
					</view>
				</view>
			</view>

			<!-- 积分兑换 (如不需兑换也可以按需删除) -->
			<view class="exchange-card">
				<view class="card-header">
					<text class="card-title">积分兑换</text>
				</view>
				<view class="exchange-list">
					<view 
						class="exchange-item" 
						v-for="(item, index) in couponExchangeItems" 
						:key="index"
						@click="exchangeItem(item)"
					>
						<view class="exchange-left">
							<text class="exchange-icon">{{item.icon}}</text>
							<view class="exchange-info">
								<text class="exchange-name">{{item.name}}</text>
								<text class="exchange-desc">{{item.desc}}</text>
							</view>
						</view>
						<view class="exchange-right">
							<text class="exchange-points">{{item.points}}积分</text>
							<text class="exchange-btn">兑换</text>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import pointsApi from '@/api/points.js'

	export default {
		data() {
			return {
				statusBarHeight: 20,
				userPoints: 0,
				monthlyEarned: 0,
				monthlyUsed: 0,
				pointsRules: [
					{
						icon: '🛒',
						title: '下单支付',
						points: '订单金额的10%'
					},
					{
						icon: '⭐',
						title: '评价订单',
						points: '5'
					},
					{
						icon: '📱',
						title: '每日签到',
						points: '2'
					},
					{
						icon: '👥',
						title: '邀请好友',
						points: '50'
					}
				],
				couponExchangeItems: [
					{
						id: 1,
						icon: '🎫',
						name: '5元优惠券',
						desc: '满20元可用',
						points: 500
					},
					{
						id: 2,
						icon: '🎫',
						name: '10元优惠券',
						desc: '满30元可用',
						points: 1000
					},
					{
						id: 3,
						icon: '🎫',
						name: '15元优惠券',
						desc: '满40元可用',
						points: 1500
					}
				]
			}
		},
		onLoad() {
			const systemInfo = uni.getSystemInfoSync();
			this.statusBarHeight = systemInfo.statusBarHeight || 20;
			this.fetchPointsData();
		},
		onShow() {
			this.fetchPointsData();
		},
		methods: {
			async fetchPointsData() {
				try {
					const data = await pointsApi.getAccount();
					this.userPoints = data.points || 0;
					this.monthlyEarned = data.monthlyEarned || 0;
					this.monthlyUsed = data.monthlyUsed || 0;
				} catch (e) {
					console.error('获取积分数据失败', e);
				}
			},
			goBack() {
				uni.navigateBack();
			},
			goToPointsDetail() {
				uni.navigateTo({
					url: '/pages/user/payment/points-detail'
				});
			},
			viewMoreExchange() {
				uni.showToast({
					title: '查看更多兑换商品',
					icon: 'none'
				});
			},
			exchangeItem(item) {
				if (this.userPoints < item.points) {
					uni.showToast({
						title: '积分不足',
						icon: 'none'
					});
					return;
				}
				uni.showModal({
					title: '确认兑换',
					content: `确定使用${item.points}积分兑换${item.name}吗？`,
					success: async (res) => {
						if (res.confirm) {
							uni.showLoading({ title: '兑换中...' });
							try {
								const exchangeRes = await pointsApi.exchange({
									couponId: item.id,
									points: item.points
								});
								uni.hideLoading();
								if (exchangeRes.code === 200) {
									uni.showToast({ title: '兑换成功', icon: 'success' });
									this.fetchPointsData(); // 刷新积分
									setTimeout(() => {
										uni.navigateTo({ url: '/pages/user/payment/coupons' });
									}, 1500);
								} else {
									uni.showToast({ title: exchangeRes.message || '兑换失败', icon: 'none' });
								}
							} catch (e) {
								uni.hideLoading();
								uni.showToast({ title: '网络错误，请重试', icon: 'none' });
							}
						}
					}
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F8F9FA;
		min-height: 100vh;
		display: flex;
		flex-direction: column;
	}

	.status-bar {
		width: 100%;
		background-color: #FF6B35;
	}

	.nav-header {
		width: 100%;
		height: 44px;
		background-color: #FF6B35;
		display: flex;
		align-items: center;
		position: relative;
	}

	.back-btn-box {
		position: absolute;
		left: 0;
		top: 0;
		width: 100rpx;
		height: 44px;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 10;
	}

	.back-icon-arrow {
		width: 20rpx;
		height: 20rpx;
		border-left: 4rpx solid #FFFFFF;
		border-bottom: 4rpx solid #FFFFFF;
		transform: rotate(45deg);
	}

	.nav-title {
		flex: 1;
		text-align: center;
		color: #FFFFFF;
		font-size: 32rpx;
		font-weight: bold;
	}

	.scroll-content {
		flex: 1;
		padding: 20rpx;
	}

	/* 积分展示卡片 */
	.points-overview-card {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 24rpx;
		padding: 40rpx;
		color: #FFFFFF;
		margin-bottom: 30rpx;
		box-shadow: 0 10rpx 30rpx rgba(255, 107, 53, 0.2);
	}

	.overview-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 30rpx;
	}

	.overview-title {
		font-size: 30rpx;
		opacity: 0.9;
	}

	.overview-desc {
		font-size: 24rpx;
		opacity: 0.7;
	}

	.overview-content {
		display: flex;
		align-items: center;
		margin-bottom: 40rpx;
	}

	.points-display {
		flex: 1;
	}

	.points-value {
		font-size: 72rpx;
		font-weight: bold;
		line-height: 1;
		margin-right: 10rpx;
	}

	.points-unit {
		font-size: 26rpx;
		opacity: 0.8;
	}

	.points-info {
		padding-left: 40rpx;
		border-left: 1px solid rgba(255, 255, 255, 0.2);
	}

	.info-item {
		display: flex;
		flex-direction: column;
		margin-bottom: 10rpx;
	}

	.info-item:last-child {
		margin-bottom: 0;
	}

	.info-label {
		font-size: 22rpx;
		opacity: 0.8;
	}

	.info-value {
		font-size: 28rpx;
		font-weight: 500;
	}

	.action-btn {
		width: 100%;
		height: 80rpx;
		line-height: 80rpx;
		border-radius: 40rpx;
		font-size: 28rpx;
		margin: 0;
	}

	.action-btn.primary {
		background-color: #FFFFFF;
		color: #FF6B35;
		font-weight: bold;
	}

	.rules-card, .exchange-card {
		background-color: #FFFFFF;
		border-radius: 24rpx;
		margin-bottom: 30rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
	}

	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 30rpx;
		padding-bottom: 20rpx;
		border-bottom: 1px solid #F8F9FA;
	}

	.card-title {
		font-size: 30rpx;
		font-weight: bold;
		color: #333333;
	}

	.more-btn {
		font-size: 24rpx;
		color: #999999;
	}

	/* 规则条目 */
	.rule-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 30rpx;
	}

	.rule-item:last-child {
		margin-bottom: 0;
	}

	.rule-left {
		display: flex;
		align-items: center;
	}

	.rule-icon {
		font-size: 36rpx;
		margin-right: 20rpx;
	}

	.rule-title {
		font-size: 28rpx;
		color: #333333;
	}

	.rule-points {
		font-size: 28rpx;
		color: #FF6B35;
		font-weight: 500;
	}

	/* 兑换条目 */
	.exchange-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 40rpx;
	}

	.exchange-item:last-child {
		margin-bottom: 0;
	}

	.exchange-left {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.exchange-icon {
		font-size: 48rpx;
		margin-right: 20rpx;
	}

	.exchange-name {
		font-size: 28rpx;
		color: #333333;
		font-weight: 500;
		margin-bottom: 4rpx;
	}

	.exchange-desc {
		font-size: 22rpx;
		color: #999999;
	}

	.exchange-right {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
	}

	.exchange-points {
		font-size: 26rpx;
		color: #FF6B35;
		margin-bottom: 10rpx;
	}

	.exchange-btn {
		padding: 4rpx 20rpx;
		font-size: 22rpx;
		color: #FFFFFF;
		background-color: #FF6B35;
		border-radius: 20rpx;
	}
</style>