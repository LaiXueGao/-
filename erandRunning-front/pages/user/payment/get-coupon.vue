<template>
	<view class="container">
		<!-- 轮播图 -->
		<swiper class="banner-swiper" indicator-dots="true" autoplay="true" interval="3000" duration="500">
			<swiper-item v-for="(banner, index) in banners" :key="index">
				<view class="banner-item" :style="{background: banner.bgColor}">
					<text class="banner-title">{{banner.title}}</text>
					<text class="banner-subtitle">{{banner.subtitle}}</text>
				</view>
			</swiper-item>
		</swiper>

		<!-- 限时秒杀 -->
		<view class="section flash-sale">
			<view class="section-header">
				<view class="section-left">
					<text class="section-title">限时秒杀</text>
					<view class="countdown">
						<text class="countdown-text">距结束</text>
						<view class="countdown-time">{{countdown}}</view>
					</view>
				</view>
				<text class="more-btn" @click="viewMore('flash')">更多 ></text>
			</view>
			<scroll-view class="coupon-scroll" scroll-x="true" show-scrollbar="false">
				<view class="coupon-scroll-content">
					<view 
						class="scroll-coupon-item" 
						v-for="(coupon, index) in flashCoupons" 
						:key="index"
						@click="getCoupon(coupon, 'flash')"
					>
						<view class="scroll-coupon-left">
							<text class="scroll-coupon-value">¥{{coupon.value}}</text>
							<text class="scroll-coupon-condition">{{coupon.condition}}</text>
						</view>
						<view class="scroll-coupon-right">
							<text class="scroll-coupon-name">{{coupon.name}}</text>
							<text class="scroll-coupon-limit">限量{{coupon.limit}}张</text>
							<view class="progress-wrapper">
								<view class="progress-bar">
									<view class="progress-fill" :style="{width: coupon.progress + '%'}"></view>
								</view>
								<text class="progress-text">已领{{coupon.progress}}%</text>
							</view>
						</view>
					</view>
				</view>
			</scroll-view>
		</view>

		<!-- 专享优惠 -->
		<view class="section exclusive">
			<view class="section-header">
				<text class="section-title">专享优惠</text>
				<text class="more-btn" @click="viewMore('exclusive')">更多 ></text>
			</view>
			<view class="coupon-grid">
				<view 
					class="grid-coupon-item" 
					v-for="(coupon, index) in exclusiveCoupons" 
					:key="index"
					@click="getCoupon(coupon, 'exclusive')"
				>
					<view class="grid-coupon-top">
						<text class="grid-coupon-value">¥{{coupon.value}}</text>
						<text class="grid-coupon-condition">{{coupon.condition}}</text>
					</view>
					<view class="grid-coupon-bottom">
						<text class="grid-coupon-name">{{coupon.name}}</text>
						<text class="grid-coupon-desc">{{coupon.desc}}</text>
						<text class="grid-coupon-time">有效期至：{{coupon.expireDate}}</text>
					</view>
					<view class="grid-coupon-btn" :class="{'claimed': coupon.claimed}">
						{{coupon.claimed ? '已领取' : '立即领取'}}
					</view>
				</view>
			</view>
		</view>

		<!-- 新人专享 -->
		<view class="section newbie">
			<view class="section-header">
				<text class="section-title">新人专享</text>
			</view>
			<view class="newbie-coupon">
				<view class="newbie-left">
					<text class="newbie-title">新人专享大礼包</text>
					<text class="newbie-desc">注册即送5张优惠券，最高立减20元</text>
				</view>
				<view class="newbie-right">
					<text class="newbie-btn" @click="getNewbiePackage">立即领取</text>
				</view>
			</view>
		</view>

		<!-- 邀请有礼 -->
		<view class="section invite">
			<view class="section-header">
				<text class="section-title">邀请有礼</text>
			</view>
			<view class="invite-card">
				<view class="invite-left">
					<text class="invite-title">邀请好友得优惠券</text>
					<text class="invite-desc">每邀请一位好友注册，双方各得5元优惠券</text>
				</view>
				<view class="invite-right">
					<text class="invite-btn" @click="inviteFriend">立即邀请</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				banners: [
					{
						title: '新用户专享',
						subtitle: '注册即送5元优惠券',
						bgColor: 'linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%)'
					},
					{
						title: '周末特惠',
						subtitle: '全场优惠券限时抢',
						bgColor: 'linear-gradient(135deg, #34C759 0%, #4CD964 100%)'
					}
				],
				countdown: '02:15:36',
				flashCoupons: [
					{
						id: 'flash001',
						name: '代拿快递券',
						value: '5',
						condition: '满10元可用',
						limit: '100',
						progress: 65,
						claimed: false
					},
					{
						id: 'flash002',
						name: '校外美食团',
						value: '8',
						condition: '满20元可用',
						limit: '50',
						progress: 80,
						claimed: false
					},
					{
						id: 'flash003',
						name: '万能跑腿',
						value: '3',
						condition: '无门槛',
						limit: '200',
						progress: 45,
						claimed: false
					}
				],
				exclusiveCoupons: [
					{
						id: 'exclusive001',
						name: '代拿快递券',
						desc: '仅限代拿快递服务使用',
						value: '3',
						condition: '满10元可用',
						expireDate: '2023-06-30',
						claimed: false
					},
					{
						id: 'exclusive002',
						name: '代购服务券',
						desc: '仅限代购服务使用',
						value: '5',
						condition: '满15元可用',
						expireDate: '2023-06-25',
						claimed: false
					},
					{
						id: 'exclusive003',
						name: '万能跑腿券',
						desc: '全平台通用',
						value: '2',
						condition: '无门槛',
						expireDate: '2023-06-20',
						claimed: true
					},
					{
						id: 'exclusive004',
						name: '校外美食团券',
						desc: '仅限校外美食团使用',
						value: '10',
						condition: '满30元可用',
						expireDate: '2023-07-15',
						claimed: false
					}
				]
			}
		},
		onLoad() {
			this.startCountdown();
		},
		methods: {
			startCountdown() {
				// 模拟倒计时
				setInterval(() => {
					const time = this.countdown.split(':');
					let hours = parseInt(time[0]);
					let minutes = parseInt(time[1]);
					let seconds = parseInt(time[2]);
					
					seconds--;
					if (seconds < 0) {
						seconds = 59;
						minutes--;
						if (minutes < 0) {
							minutes = 59;
							hours--;
							if (hours < 0) {
								hours = 23;
							}
						}
					}
					
					this.countdown = 
						(hours < 10 ? '0' + hours : hours) + ':' + 
						(minutes < 10 ? '0' + minutes : minutes) + ':' + 
						(seconds < 10 ? '0' + seconds : seconds);
				}, 1000);
			},
			viewMore(type) {
				uni.showToast({
					title: '查看更多' + (type === 'flash' ? '限时秒杀' : '专享优惠'),
					icon: 'none'
				});
			},
			getCoupon(coupon, type) {
				if (coupon.claimed) {
					uni.showToast({
						title: '您已领取过该优惠券',
						icon: 'none'
					});
					return;
				}
				
				uni.showLoading({
					title: '领取中...'
				});
				
				// 模拟领取过程
				setTimeout(() => {
					uni.hideLoading();
					coupon.claimed = true;
					
					uni.showToast({
						title: '领取成功',
						icon: 'success'
					});
					
					// 跳转到优惠券列表
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/user/payment/coupons'
						});
					}, 1500);
				}, 800);
			},
			getNewbiePackage() {
				uni.showLoading({
					title: '领取中...'
				});
				
				// 模拟领取过程
				setTimeout(() => {
					uni.hideLoading();
					
					uni.showToast({
						title: '领取成功',
						icon: 'success'
					});
					
					// 跳转到优惠券列表
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/user/payment/coupons'
						});
					}, 1500);
				}, 800);
			},
			inviteFriend() {
				uni.showActionSheet({
					itemList: ['分享给微信好友', '分享到朋友圈', '复制邀请链接'],
					success: (res) => {
						uni.showToast({
							title: '分享成功',
							icon: 'success'
						});
					}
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

	/* 轮播图 */
	.banner-swiper {
		height: 150px;
		width: 100%;
	}

	.banner-item {
		height: 150px;
		display: flex;
		flex-direction: column;
		justify-content: center;
		align-items: center;
		padding: 0 30px;
	}

	.banner-title {
		font-size: 22px;
		font-weight: 600;
		color: #FFFFFF;
		margin-bottom: 8px;
	}

	.banner-subtitle {
		font-size: 14px;
		color: rgba(255, 255, 255, 0.8);
	}

	/* 通用区块样式 */
	.section {
		background-color: #FFFFFF;
		margin-bottom: 15px;
		padding: 15px;
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 15px;
	}

	.section-left {
		display: flex;
		align-items: center;
	}

	.section-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	.more-btn {
		font-size: 13px;
		color: #999999;
	}

	/* 限时秒杀 */
	.countdown {
		display: flex;
		align-items: center;
		margin-left: 10px;
	}

	.countdown-text {
		font-size: 12px;
		color: #999999;
		margin-right: 5px;
	}

	.countdown-time {
		font-size: 12px;
		color: #FF3B30;
		font-weight: 500;
	}

	.coupon-scroll {
		width: 100%;
		white-space: nowrap;
	}

	.coupon-scroll-content {
		display: inline-flex;
	}

	.scroll-coupon-item {
		display: flex;
		width: 280px;
		height: 100px;
		background-color: #FFF9F5;
		border-radius: 8px;
		margin-right: 12px;
		overflow: hidden;
	}

	.scroll-coupon-left {
		width: 100px;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		background-color: #FFF9F5;
	}

	.scroll-coupon-value {
		font-size: 20px;
		font-weight: 600;
		color: #FF6B35;
		margin-bottom: 5px;
	}

	.scroll-coupon-condition {
		font-size: 11px;
		color: #999999;
	}

	.scroll-coupon-right {
		flex: 1;
		padding: 12px;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.scroll-coupon-name {
		font-size: 14px;
		font-weight: 500;
		color: #333333;
		margin-bottom: 5px;
	}

	.scroll-coupon-limit {
		font-size: 11px;
		color: #999999;
		margin-bottom: 8px;
	}

	.progress-wrapper {
		display: flex;
		align-items: center;
	}

	.progress-bar {
		flex: 1;
		height: 6px;
		background-color: #F0F0F0;
		border-radius: 3px;
		margin-right: 8px;
		overflow: hidden;
	}

	.progress-fill {
		height: 100%;
		background-color: #FF6B35;
	}

	.progress-text {
		font-size: 10px;
		color: #999999;
		white-space: nowrap;
	}

	/* 专享优惠 */
	.coupon-grid {
		display: flex;
		flex-wrap: wrap;
		gap: 10px;
	}

	.grid-coupon-item {
		width: calc(50% - 5px);
		background-color: #FFFFFF;
		border: 1px solid #F0F0F0;
		border-radius: 8px;
		overflow: hidden;
		position: relative;
	}

	.grid-coupon-top {
		padding: 15px;
		background-color: #FFF9F5;
		text-align: center;
	}

	.grid-coupon-value {
		font-size: 18px;
		font-weight: 600;
		color: #FF6B35;
		display: block;
		margin-bottom: 5px;
	}

	.grid-coupon-condition {
		font-size: 12px;
		color: #999999;
	}

	.grid-coupon-bottom {
		padding: 12px;
	}

	.grid-coupon-name {
		font-size: 14px;
		font-weight: 500;
		color: #333333;
		margin-bottom: 5px;
		display: block;
	}

	.grid-coupon-desc {
		font-size: 12px;
		color: #666666;
		margin-bottom: 8px;
		display: block;
	}

	.grid-coupon-time {
		font-size: 11px;
		color: #999999;
		display: block;
	}

	.grid-coupon-btn {
		position: absolute;
		bottom: 10px;
		right: 10px;
		padding: 5px 10px;
		background-color: #FF6B35;
		color: #FFFFFF;
		font-size: 12px;
		border-radius: 12px;
	}

	.grid-coupon-btn.claimed {
		background-color: #CCCCCC;
	}

	/* 新人专享 */
	.newbie-coupon {
		display: flex;
		align-items: center;
		padding: 15px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 8px;
	}

	.newbie-left {
		flex: 1;
	}

	.newbie-title {
		font-size: 16px;
		font-weight: 600;
		color: #FFFFFF;
		margin-bottom: 5px;
		display: block;
	}

	.newbie-desc {
		font-size: 13px;
		color: rgba(255, 255, 255, 0.8);
		display: block;
	}

	.newbie-btn {
		padding: 8px 16px;
		background-color: #FFFFFF;
		color: #FF6B35;
		font-size: 14px;
		font-weight: 500;
		border-radius: 16px;
	}

	/* 邀请有礼 */
	.invite-card {
		display: flex;
		align-items: center;
		padding: 15px;
		background: linear-gradient(135deg, #34C759 0%, #4CD964 100%);
		border-radius: 8px;
	}

	.invite-left {
		flex: 1;
	}

	.invite-title {
		font-size: 16px;
		font-weight: 600;
		color: #FFFFFF;
		margin-bottom: 5px;
		display: block;
	}

	.invite-desc {
		font-size: 13px;
		color: rgba(255, 255, 255, 0.8);
		display: block;
	}

	.invite-btn {
		padding: 8px 16px;
		background-color: #FFFFFF;
		color: #34C759;
		font-size: 14px;
		font-weight: 500;
		border-radius: 16px;
	}
</style>