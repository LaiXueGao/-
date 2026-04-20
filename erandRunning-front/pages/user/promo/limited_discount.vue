<template>
	<view class="promo-container">
		<!-- 导航栏 -->
		<view class="nav-bar" :style="{paddingTop: statusBarHeight + 'px'}">
			<view class="nav-left" @click="goBack">
				<view class="back-icon"></view>
			</view>
			<view class="nav-title">限时减免疯抢</view>
			<view class="nav-right"></view>
		</view>

		<scroll-view class="content-scroll" scroll-y>
			<view class="flash-header">
				<view class="thunder-icon">⚡</view>
				<view class="flash-title">全城闪送 1元起步</view>
				
				<view class="countdown-box">
					<text class="cd-txt">距离活动结束仅剩</text>
					<view class="cd-timer">
						<view class="time-block">12</view>
						<text class="colon">:</text>
						<view class="time-block">45</view>
						<text class="colon">:</text>
						<view class="time-block">23</view>
					</view>
				</view>
			</view>

			<view class="ticket-section">
				<view class="sale-ticket">
					<view class="ticket-left">
						<text class="price-val">1.0</text>
						<text class="price-unit">元</text>
						<text class="price-label">起步价</text>
					</view>
					<view class="ticket-right">
						<view class="t-top">
							<text class="t-title">基础配送费限时特惠</text>
							<text class="t-badge">限时</text>
						</view>
						<view class="t-desc">原价 ¥3.00，现在只要一元！</view>
						<view class="progress-bar">
							<view class="progress-inner" style="width: 75%;"></view>
						</view>
						<view class="progress-txt">每日限量 500 单，已抢 75%</view>
					</view>
				</view>
			</view>

			<view class="privilege-grid">
				<view class="grid-card">
					<view class="g-icon">🚀</view>
					<view class="g-title">优先派单</view>
					<view class="g-sub">抢单快人一步</view>
				</view>
				<view class="grid-card">
					<view class="g-icon">🛡️</view>
					<view class="g-title">安全保障</view>
					<view class="g-sub">全程实时追踪</view>
				</view>
				<view class="grid-card">
					<view class="g-icon">☔</view>
					<view class="g-title">风雨无阻</view>
					<view class="g-sub">恶劣天气必送</view>
				</view>
				<view class="grid-card">
					<view class="g-icon">🙌</view>
					<view class="g-title">好评如潮</view>
					<view class="g-sub">服务达标率 99%</view>
				</view>
			</view>
		</scroll-view>

		<view class="bottom-action">
			<button class="grab-btn" @click="goToOrder">立即抢单体验</button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				statusBarHeight: 20
			};
		},
		onLoad() {
			this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight;
		},
		methods: {
			goBack() {
				uni.navigateBack();
			},
			goToOrder() {
				uni.switchTab({
					url: '/pages/index/index'
				});
			}
		}
	}
</script>

<style lang="scss" scoped>
.promo-container {
	min-height: 100vh;
	background: linear-gradient(180deg, #E6E6FA 0%, #F5F5F5 100%);
	display: flex;
	flex-direction: column;
}

.nav-bar {
	display: flex;
	align-items: center;
	height: 44px;
	padding: 0 16px;
	background: transparent;
	position: sticky;
	top: 0;
	z-index: 100;
}

.nav-left, .nav-right {
	width: 120rpx;
	height: 100%;
	display: flex;
	align-items: center;
}

.nav-left:active {
	opacity: 0.5;
}

.back-icon {
	width: 12px;
	height: 12px;
	border-left: 2px solid #333;
	border-bottom: 2px solid #333;
	transform: rotate(45deg);
	margin-left: 4px;
}

.nav-title {
	flex: 1;
	text-align: center;
	font-size: 18px;
	font-weight: bold;
	color: #333;
}

.content-scroll {
	flex: 1;
	padding-bottom: 120rpx;
}

.flash-header {
	padding: 30px 20px;
	text-align: center;
	display: flex;
	flex-direction: column;
	align-items: center;
	
	.thunder-icon {
		font-size: 60px;
		margin-bottom: 10px;
		animation: shake 2s infinite;
		filter: drop-shadow(0 0 10px rgba(138, 43, 226, 0.4));
	}
	
	.flash-title {
		font-size: 32px;
		font-weight: 900;
		color: #4B0082;
		letter-spacing: 2px;
		margin-bottom: 24px;
		text-shadow: 2px 2px 0px rgba(255,255,255,0.8);
	}
}

@keyframes shake {
	0%, 100% { transform: rotate(0deg); }
	10%, 30%, 50%, 70%, 90% { transform: rotate(-10deg) scale(1.1); }
	20%, 40%, 60%, 80% { transform: rotate(10deg) scale(1.1); }
}

.countdown-box {
	background: #FFFFFF;
	border-radius: 30px;
	padding: 8px 24px;
	display: inline-flex;
	align-items: center;
	box-shadow: 0 4px 15px rgba(138, 43, 226, 0.15);
	
	.cd-txt {
		font-size: 14px;
		color: #666;
		margin-right: 12px;
	}
	
	.cd-timer {
		display: flex;
		align-items: center;
		
		.time-block {
			background: #4B0082;
			color: #FFF;
			font-size: 16px;
			font-weight: bold;
			padding: 4px 8px;
			border-radius: 6px;
			min-width: 24px;
			text-align: center;
		}
		
		.colon {
			font-size: 18px;
			color: #4B0082;
			font-weight: bold;
			margin: 0 4px;
			animation: blink 1s infinite;
		}
	}
}

@keyframes blink {
	0%, 100% { opacity: 1; }
	50% { opacity: 0; }
}

.ticket-section {
	padding: 20px;
}

.sale-ticket {
	background: #FFF;
	border-radius: 16px;
	display: flex;
	box-shadow: 0 10px 30px rgba(75, 0, 130, 0.1);
	overflow: hidden;
	position: relative;
	border: 1px solid rgba(138, 43, 226, 0.1);
}

.ticket-left {
	background: linear-gradient(135deg, #9370DB 0%, #8A2BE2 100%);
	padding: 24px 20px;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	color: #FFF;
	min-width: 100px;
	
	.price-val {
		font-size: 36px;
		font-weight: 900;
		line-height: 1;
	}
	
	.price-unit {
		font-size: 14px;
		font-weight: bold;
		margin-top: 4px;
	}
	
	.price-label {
		font-size: 12px;
		opacity: 0.8;
		margin-top: 8px;
	}
}

.ticket-right {
	padding: 20px;
	flex: 1;
	
	.t-top {
		display: flex;
		align-items: center;
		margin-bottom: 8px;
		
		.t-title {
			font-size: 16px;
			font-weight: bold;
			color: #333;
		}
		
		.t-badge {
			background: #FFE4E1;
			color: #FF1493;
			font-size: 10px;
			padding: 2px 6px;
			border-radius: 4px;
			margin-left: 8px;
			font-weight: bold;
		}
	}
	
	.t-desc {
		font-size: 13px;
		color: #999;
		text-decoration: line-through;
		margin-bottom: 16px;
	}
	
	.progress-bar {
		height: 8px;
		background: #F0F0F0;
		border-radius: 4px;
		overflow: hidden;
		margin-bottom: 6px;
		
		.progress-inner {
			height: 100%;
			background: linear-gradient(90deg, #BA55D3, #8A2BE2);
			border-radius: 4px;
		}
	}
	
	.progress-txt {
		font-size: 11px;
		color: #8A2BE2;
	}
}

.privilege-grid {
	display: flex;
	flex-wrap: wrap;
	padding: 10px 20px;
	gap: 12px;
}

.grid-card {
	background: #FFFFFF;
	flex: calc(50% - 6px);
	border-radius: 12px;
	padding: 16px;
	display: flex;
	flex-direction: column;
	align-items: flex-start;
	box-shadow: 0 2px 10px rgba(0,0,0,0.03);
	
	.g-icon {
		font-size: 24px;
		margin-bottom: 8px;
		background: #F5F0FF;
		width: 44px;
		height: 44px;
		border-radius: 12px;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.g-title {
		font-size: 15px;
		font-weight: bold;
		color: #333;
		margin-bottom: 4px;
	}
	
	.g-sub {
		font-size: 12px;
		color: #999;
	}
}

.bottom-action {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	padding: 16px 24px;
	padding-bottom: calc(16px + env(safe-area-inset-bottom));
	background: linear-gradient(to top, #FFFFFF, rgba(255,255,255,0.95));
	z-index: 100;
	
	.grab-btn {
		width: 100%;
		height: 52px;
		line-height: 52px;
		background: linear-gradient(90deg, #9370DB, #4B0082);
		color: #FFFFFF;
		font-size: 18px;
		font-weight: bold;
		border-radius: 26px;
		box-shadow: 0 8px 20px rgba(75, 0, 130, 0.4);
		margin: 0;
		border: none;
		
		&:active {
			transform: scale(0.96);
		}
	}
}
</style>
