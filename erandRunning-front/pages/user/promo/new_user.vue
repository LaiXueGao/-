<template>
	<view class="promo-container">
		<!-- 导航栏 -->
		<view class="nav-bar" :style="{paddingTop: statusBarHeight + 'px'}">
			<view class="nav-left" @click="goBack">
				<view class="back-icon"></view>
			</view>
			<view class="nav-title">新人专享礼包</view>
			<view class="nav-right"></view>
		</view>

		<scroll-view class="content-scroll" scroll-y>
			<view class="header-section">
				<view class="title-group">
					<text class="main-title">新人专享 首单立减</text>
					<text class="sub-title">新注册用户可获得5元无门槛抵扣券</text>
				</view>
				
				<!-- 浮动的装饰元素 -->
				<view class="decoration dec-1">🎈</view>
				<view class="decoration dec-2">🎉</view>
				<view class="decoration dec-3">✨</view>
			</view>

			<!-- 核心卡券区域 -->
			<view class="coupon-wrapper">
				<view class="coupon-card">
					<view class="coupon-left">
						<text class="currency">¥</text>
						<text class="amount">5</text>
					</view>
					<view class="coupon-right">
						<view class="c-title">新人无门槛代金券</view>
						<view class="c-desc">适用于所有校园跑腿服务</view>
						<view class="c-time">有效期至: 2026-12-31</view>
					</view>
					
					<!-- 锯齿边缘 -->
					<view class="coupon-edge left-edge"></view>
					<view class="coupon-edge right-edge"></view>
				</view>
			</view>

			<!-- 详情说明区 -->
			<view class="rules-section">
				<view class="section-title">
					<text class="line"></text>
					<text class="txt">活动规则</text>
					<text class="line"></text>
				</view>
				<view class="rule-list">
					<view class="rule-item">1. 本次活动仅限未在平台下过单的新用户参与；</view>
					<view class="rule-item">2. 优惠券领取后自动发放至账户，下单时自动抵扣；</view>
					<view class="rule-item">3. 优惠券不可折现、不找零，每人限领一次；</view>
					<view class="rule-item">4. 若发现违规刷单行为，平台有权收回发放的优惠奖励。</view>
				</view>
			</view>
		</scroll-view>

		<!-- 底部领取按钮 -->
		<view class="bottom-action">
			<button class="claim-btn" :class="{claimed: isClaimed}" :disabled="isClaimed" @click="handleClaim">
				{{ isClaimed ? '已领取' : '立即领取' }}
			</button>
		</view>
	</view>
</template>

<script>
	import couponApi from '@/api/coupon.js'
	
	export default {
		data() {
			return {
				statusBarHeight: 20,
				isClaimed: false,
				couponId: 1 // 默认新人券 ID 为 1，可根据实际数据库调整
			};
		},
		onLoad() {
			this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight;
			// 检查是否已经领取过 (优先从后端同步)
			this.checkClaimStatus();
		},
		methods: {
			goBack() {
				uni.navigateBack();
			},
			async checkClaimStatus() {
				// 1. 快速检查本地缓存
				if (uni.getStorageSync('promo_new_user_claimed')) {
					this.isClaimed = true;
				}
				
				// 2. 请求后端获取最准结果
				try {
					console.log('正在同步优惠券领取状态，目标 couponId:', this.couponId);
					const res = await couponApi.getMyCoupons();
					console.log('后端返回的优惠券列表:', res);
					
					if (res && Array.isArray(res)) {
						// 使用宽松相等的 String 强制转换进行比对
						const hasCoupon = res.some(c => {
							const itemCouponId = c.couponId || c.id; // 兼容不同可能的字段名
							return String(itemCouponId) === String(this.couponId);
						});
						
						console.log('比对结果:', hasCoupon ? '已领过' : '未领过');
						
						if (hasCoupon) {
							this.isClaimed = true;
							uni.setStorageSync('promo_new_user_claimed', true);
						} else {
							// 若后端确定没领过，同步重置状态
							this.isClaimed = false;
							uni.setStorageSync('promo_new_user_claimed', false);
						}
					}
				} catch (e) {
					console.error('获取领取状态失败:', e);
				}
			},
			async handleClaim() {
				if (this.isClaimed) return;
				
				uni.showLoading({ title: '领取中...' });
				try {
					const res = await couponApi.claimCoupon(this.couponId);
					uni.hideLoading();
					
					// 成功标志：res 为业务数据，若 reject 会进入 catch
					this.isClaimed = true;
					uni.setStorageSync('promo_new_user_claimed', true);
					
					uni.showToast({
						title: '领取成功，已发放到账户',
						icon: 'success',
						duration: 2000
					});
				} catch (e) {
					uni.hideLoading();
					// e 已经是业务错误对象（因为 request.js 做了拦截）
					console.error('领取接口报错详情:', e);
					
					// 特殊处理：如果是已领取错误，强制更新前端状态
					if (e.msg && e.msg.includes('已领取')) {
						this.isClaimed = true;
						uni.setStorageSync('promo_new_user_claimed', true);
					}
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
.promo-container {
	min-height: 100vh;
	background: linear-gradient(135deg, #FFE4E1 0%, #FFF0F5 50%, #FFFFFF 100%);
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
	padding-bottom: 140rpx;
}

.header-section {
	padding: 40px 20px;
	text-align: center;
	position: relative;
	overflow: hidden;
	
	.title-group {
		position: relative;
		z-index: 10;
		animation: slideDown 0.8s ease-out;
	}
	
	.main-title {
		display: block;
		font-size: 32px;
		font-weight: 900;
		color: #FF3B30;
		margin-bottom: 12px;
		text-shadow: 0 2px 10px rgba(255, 59, 48, 0.2);
	}
	
	.sub-title {
		display: block;
		font-size: 16px;
		color: #FF6B6B;
		font-weight: 500;
	}
}

.decoration {
	position: absolute;
	font-size: 32px;
	opacity: 0.8;
	z-index: 1;
	animation: float 3s ease-in-out infinite alternate;
	
	&.dec-1 { top: 20px; left: 10%; animation-delay: 0s; }
	&.dec-2 { top: 60px; right: 15%; font-size: 40px; animation-delay: 1s; }
	&.dec-3 { bottom: 10px; left: 30%; font-size: 24px; animation-delay: 0.5s; }
}

@keyframes float {
	0% { transform: translateY(0) rotate(0); }
	100% { transform: translateY(-20px) rotate(10deg); }
}

@keyframes slideDown {
	0% { transform: translateY(-30px); opacity: 0; }
	100% { transform: translateY(0); opacity: 1; }
}

.coupon-wrapper {
	padding: 0 20px;
	margin-top: 10px;
	animation: popUp 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

@keyframes popUp {
	0% { transform: scale(0.8); opacity: 0; }
	100% { transform: scale(1); opacity: 1; }
}

.coupon-card {
	background: linear-gradient(90deg, #FF416C 0%, #FF4B2B 100%);
	border-radius: 16px;
	display: flex;
	height: 120px;
	position: relative;
	box-shadow: 0 10px 25px rgba(255, 75, 43, 0.3);
}

.coupon-left {
	width: 120px;
	border-right: 2px dashed rgba(255,255,255,0.4);
	display: flex;
	align-items: baseline;
	justify-content: center;
	padding-top: 36px;
	
	.currency {
		color: #FFFFFF;
		font-size: 24px;
		font-weight: bold;
	}
	.amount {
		color: #FFFFFF;
		font-size: 56px;
		font-weight: 900;
		line-height: 1;
		margin-left: 2px;
	}
}

.coupon-right {
	flex: 1;
	padding: 24px 20px;
	
	.c-title {
		color: #FFFFFF;
		font-size: 18px;
		font-weight: bold;
		margin-bottom: 8px;
	}
	
	.c-desc {
		color: rgba(255,255,255,0.9);
		font-size: 13px;
		margin-bottom: 12px;
	}
	
	.c-time {
		color: rgba(255,255,255,0.7);
		font-size: 11px;
	}
}

.coupon-edge {
	position: absolute;
	width: 20px;
	height: 20px;
	background-color: #FFF0F5;
	border-radius: 50%;
	top: 50%;
	transform: translateY(-50%);
	
	&.left-edge { left: -10px; }
	&.right-edge { right: -10px; }
}

.rules-section {
	margin: 40px 20px 20px;
	background-color: rgba(255,255,255,0.7);
	border-radius: 20px;
	padding: 24px;
	backdrop-filter: blur(10px);
	box-shadow: 0 4px 15px rgba(0,0,0,0.02);
	
	.section-title {
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 20px;
		
		.line {
			width: 40px;
			height: 1px;
			background-color: #FFB6C1;
		}
		
		.txt {
			font-size: 16px;
			font-weight: bold;
			color: #333;
			margin: 0 16px;
		}
	}
	
	.rule-list {
		.rule-item {
			font-size: 13px;
			color: #666;
			line-height: 1.8;
			margin-bottom: 8px;
		}
	}
}

.bottom-action {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	padding: 16px 24px;
	padding-bottom: calc(16px + env(safe-area-inset-bottom));
	background: linear-gradient(to top, #FFFFFF, rgba(255,255,255,0.9));
	z-index: 100;
	
	.claim-btn {
		width: 100%;
		height: 52px;
		line-height: 52px;
		background: linear-gradient(135deg, #FF3B30 0%, #FF6B6B 100%);
		color: #FFFFFF;
		font-size: 18px;
		font-weight: bold;
		border-radius: 26px;
		box-shadow: 0 8px 20px rgba(255, 59, 48, 0.4);
		transition: all 0.3s;
		border: none;
		margin: 0;
		animation: pulse 2s infinite;
		
		&.claimed {
			background: #cccccc;
			box-shadow: none;
			animation: none;
			color: #888888;
		}
		
		&[disabled] {
			opacity: 0.8;
			pointer-events: none;
		}
	}
}

@keyframes pulse {
	0% { box-shadow: 0 0 0 0 rgba(255, 59, 48, 0.6); }
	70% { box-shadow: 0 0 0 15px rgba(255, 59, 48, 0); }
	100% { box-shadow: 0 0 0 0 rgba(255, 59, 48, 0); }
}
</style>
