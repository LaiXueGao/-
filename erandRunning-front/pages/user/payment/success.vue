<template>
	<view class="container">
		<view class="success-box">
			<icon type="success" size="80" color="#07C160" />
			<text class="status-title">支付成功</text>
			<text class="status-desc">您的订单已成功锁定，正在通知骑手</text>
		</view>

		<view class="btn-group">
			<button class="primary-btn" @click="goToDetail">查看订单</button>
			<button class="outline-btn" @click="goHome">返回首页</button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				orderId: ''
			}
		},
		onLoad(options) {
			this.orderId = options.orderId;
		},
		methods: {
			goToDetail() {
				uni.redirectTo({
					url: '/pages/user/order/detail?id=' + this.orderId
				});
			},
			goHome() {
				uni.switchTab({
					url: '/pages/index/index'
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 100rpx 40rpx;
		background: #FFF;
		min-height: 100vh;
	}
	.success-box {
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 80rpx;
	}
	.status-title {
		font-size: 44rpx;
		font-weight: 600;
		color: #333;
		margin-top: 40rpx;
	}
	.status-desc {
		font-size: 28rpx;
		color: #999;
		margin-top: 20rpx;
	}
	.btn-group {
		width: 100%;
	}
	.primary-btn {
		width: 100%;
		height: 90rpx;
		line-height: 90rpx;
		background: #FF6B35;
		color: #FFF;
		border-radius: 45rpx;
		font-size: 32rpx;
		margin-bottom: 30rpx;
		border: none;
	}
	.outline-btn {
		width: 100%;
		height: 90rpx;
		line-height: 90rpx;
		background: #FFF;
		color: #666;
		border-radius: 45rpx;
		font-size: 32rpx;
		border: 1px solid #DDD;
	}
</style>