<template>
	<view class="container">
		<!-- 顶部标签 -->
		<view class="tabs">
			<view 
				class="tab-item" 
				:class="{'active': currentTab === 'available'}" 
				@click="switchTab('available')"
			>
				<text class="tab-text">可用优惠券</text>
				<view class="tab-badge" v-if="availableCoupons.length > 0">{{availableCoupons.length}}</view>
			</view>
			<view 
				class="tab-item" 
				:class="{'active': currentTab === 'used'}" 
				@click="switchTab('used')"
			>
				<text class="tab-text">已使用</text>
			</view>
			<view 
				class="tab-item" 
				:class="{'active': currentTab === 'expired'}" 
				@click="switchTab('expired')"
			>
				<text class="tab-text">已过期</text>
			</view>
		</view>

		<!-- 优惠券列表 -->
		<view class="coupon-list" v-if="currentTab === 'available' && availableCoupons.length > 0">
			<view 
				class="coupon-item" 
				v-for="(coupon, index) in availableCoupons" 
				:key="index"
				:class="{'disabled': isSelectMode && totalAmount < getMinSpend(coupon)}"
				:style="{opacity: (isSelectMode && totalAmount < getMinSpend(coupon)) ? 0.4 : 1, filter: (isSelectMode && totalAmount < getMinSpend(coupon)) ? 'grayscale(1)' : 'none'}"
				@click="selectCoupon(coupon)"
			>
				<view class="coupon-left">
					<view class="coupon-value">
						<text class="currency">¥</text>
						<text class="amount">{{coupon.value}}</text>
					</view>
					<view class="coupon-condition">{{coupon.condition}}</view>
				</view>
				<view class="coupon-divider"></view>
				<view class="coupon-right">
					<view class="coupon-name">{{coupon.name}}</view>
					<view class="coupon-desc">{{coupon.desc}}</view>
					<view class="coupon-expire">有效期至：{{coupon.expireDate}}</view>
				</view>
				<view class="select-icon" v-if="isSelectMode">
					<view class="radio-circle" :class="{'selected': selectedCouponId === coupon.id}">
						<view class="radio-dot" v-if="selectedCouponId === coupon.id"></view>
					</view>
					<text class="unusable-tip" v-if="totalAmount < (coupon.minSpend || 0)">金额不足</text>
				</view>
			</view>
		</view>

		<view class="coupon-list" v-if="currentTab === 'used' && usedCoupons.length > 0">
			<view 
				class="coupon-item disabled" 
				v-for="(coupon, index) in usedCoupons" 
				:key="index"
			>
				<view class="coupon-left">
					<view class="coupon-value">
						<text class="currency">¥</text>
						<text class="amount">{{coupon.value}}</text>
					</view>
					<view class="coupon-condition">{{coupon.condition}}</view>
				</view>
				<view class="coupon-divider"></view>
				<view class="coupon-right">
					<view class="coupon-name">{{coupon.name}}</view>
					<view class="coupon-desc">{{coupon.desc}}</view>
					<view class="coupon-used-time">使用时间：{{coupon.usedTime}}</view>
				</view>
				<view class="used-badge">已使用</view>
			</view>
		</view>

		<view class="coupon-list" v-if="currentTab === 'expired' && expiredCoupons.length > 0">
			<view 
				class="coupon-item disabled" 
				v-for="(coupon, index) in expiredCoupons" 
				:key="index"
			>
				<view class="coupon-left">
					<view class="coupon-value">
						<text class="currency">¥</text>
						<text class="amount">{{coupon.value}}</text>
					</view>
					<view class="coupon-condition">{{coupon.condition}}</view>
				</view>
				<view class="coupon-divider"></view>
				<view class="coupon-right">
					<view class="coupon-name">{{coupon.name}}</view>
					<view class="coupon-desc">{{coupon.desc}}</view>
					<view class="coupon-expired-time">过期时间：{{coupon.expireDate}}</view>
				</view>
				<view class="expired-badge">已过期</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view class="empty-state" v-if="currentTab === 'available' && availableCoupons.length === 0">
			<text class="empty-icon">🎫</text>
			<text class="empty-text">暂无可用优惠券</text>
		</view>

		<view class="empty-state" v-if="currentTab === 'used' && usedCoupons.length === 0">
			<text class="empty-icon">📋</text>
			<text class="empty-text">暂无已使用优惠券</text>
		</view>

		<view class="empty-state" v-if="currentTab === 'expired' && expiredCoupons.length === 0">
			<text class="empty-icon">⏰</text>
			<text class="empty-text">暂无已过期优惠券</text>
		</view>


	</view>
</template>

<script>
	import couponApi from '@/api/coupon.js'

	export default {
		data() {
			return {
				currentTab: 'available',
				isSelectMode: false, // 是否是选择模式（从支付页面进入）
				selectedCouponId: '',
				orderId: '',
				availableCoupons: [], // 可用优惠券
				usedCoupons: [],      // 已使用优惠券
				expiredCoupons: [],   // 已过期优惠券
				totalAmount: 0,      // 订单总额
				loading: false
			}
		},
		onLoad(options) {
			// 判断是否是从支付页面进入的选择模式
			if (options.orderId) {
				this.isSelectMode = true;
				this.orderId = options.orderId;
				this.totalAmount = parseFloat(options.totalAmount || 0);
			}
			this.loadCoupons();
		},
		methods: {
			switchTab(tab) {
				this.currentTab = tab;
				// 切换标签时重新加载对应数据
				this.loadCoupons();
			},
			loadCoupons() {
				this.loading = true;
				let status = 0;
				if (this.currentTab === 'available') {
					status = 0;
				} else if (this.currentTab === 'used') {
					status = 1;
				} else if (this.currentTab === 'expired') {
					status = 2;
				}

				uni.showLoading({
					title: '加载中...'
				});

				couponApi.getMyCoupons(status).then(res => {
					uni.hideLoading();
					this.loading = false;
					
					// 根据当前标签赋值
					// 假设后端返回的数据结构直接就是列表，或者有 list 字段
					// 这里假设 res 本身就是列表，或者根据实际接口调整
					// 如果后端返回的是分页结构 { list: [], total: 0 }，请相应调整
					// 目前 api/coupon.js 中 request.get 返回的是 data.data
					
					const list = Array.isArray(res) ? res : (res.list || []);
					
					if (status === 0) {
						this.availableCoupons = list;
						console.log('Available Coupons:', list);
						console.log('Current totalAmount:', this.totalAmount);
					} else if (status === 1) {
						this.usedCoupons = list;
					} else if (status === 2) {
						this.expiredCoupons = list;
					}
				}).catch(err => {
					uni.hideLoading();
					this.loading = false;
					console.error('获取优惠券失败', err);
					uni.showToast({
						title: '加载失败',
						icon: 'none'
					});
				});
			},
			getMinSpend(coupon) {
				if (coupon.minSpend !== undefined && coupon.minSpend !== null) return parseFloat(coupon.minSpend);
				// 兜底方案：从文字描述中提取数字（如“满8.00元可用”提取出8.00）
				if (coupon.condition && coupon.condition.includes('满')) {
					const match = coupon.condition.match(/(\d+(\.\d+)?)/);
					return match ? parseFloat(match[1]) : 0;
				}
				return 0;
			},
			selectCoupon(coupon) {
				if (!this.isSelectMode) {
					uni.showModal({
						title: '优惠券详情',
						content: `优惠券名称：${coupon.name}\n使用条件：${coupon.condition || '无门槛'}\n有效期至：${coupon.expireDate}`,
						showCancel: false
					});
					return;
				}
				
				// 暴力校验门槛
				const threshold = this.getMinSpend(coupon);
				console.log('Checking threshold:', threshold, 'against', this.totalAmount);
				
				if (this.totalAmount < threshold) {
					uni.showToast({
						title: '金额未达标，无法使用',
						icon: 'none'
					});
					return;
				}
				
				// 选择模式，选择优惠券并返回
				this.selectedCouponId = coupon.id;
				
				// 返回支付页面
				const pages = getCurrentPages();
				const prevPage = pages[pages.length - 2];
				if (prevPage && prevPage.$vm && prevPage.$vm.handleCouponSelect) {
					prevPage.$vm.handleCouponSelect(coupon);
				}
				
				setTimeout(() => {
					uni.navigateBack();
				}, 100);
			},
			goToGetCoupon() {
				uni.navigateTo({
					url: '/pages/user/payment/get-coupon'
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

	/* 标签页 */
	.tabs {
		display: flex;
		background-color: #FFFFFF;
		position: sticky;
		top: 0;
		z-index: 10;
	}

	.tab-item {
		flex: 1;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 15px 0;
		position: relative;
	}

	.tab-item.active {
		color: #FF6B35;
	}

	.tab-item.active::after {
		content: '';
		position: absolute;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 40px;
		height: 3px;
		background-color: #FF6B35;
		border-radius: 3px;
	}

	.tab-text {
		font-size: 14px;
		font-weight: 500;
	}

	.tab-badge {
		margin-left: 5px;
		padding: 2px 6px;
		background-color: #FF6B35;
		color: #FFFFFF;
		font-size: 10px;
		border-radius: 10px;
		min-width: 16px;
		text-align: center;
		line-height: 1.2;
	}

	/* 优惠券列表 */
	.coupon-list {
		padding: 15px;
	}

	.coupon-item {
		display: flex;
		background-color: #FFFFFF;
		border-radius: 12px;
		margin-bottom: 15px;
		position: relative;
		overflow: hidden;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
	}

	.coupon-item.disabled {
		opacity: 0.4;
		filter: grayscale(100%);
		pointer-events: none; /* 彻底禁止点击 */
	}

	/* 优惠券左侧 */
	.coupon-left {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 20px 15px;
		background-color: #FFF9F5;
		min-width: 100px;
	}

	.coupon-value {
		display: flex;
		align-items: baseline;
		margin-bottom: 5px;
	}

	.currency {
		font-size: 14px;
		color: #FF6B35;
		font-weight: 500;
	}

	.amount {
		font-size: 24px;
		color: #FF6B35;
		font-weight: 600;
	}

	.coupon-condition {
		font-size: 12px;
		color: #999999;
		text-align: center;
	}

	/* 分割线 */
	.coupon-divider {
		width: 1px;
		background: repeating-linear-gradient(
			to bottom,
			#E5E5E5,
			#E5E5E5 5px,
			transparent 5px,
			transparent 10px
		);
	}

	/* 优惠券右侧 */
	.coupon-right {
		flex: 1;
		padding: 15px;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.coupon-name {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 5px;
	}

	.coupon-desc {
		font-size: 13px;
		color: #666666;
		margin-bottom: 8px;
	}

	.coupon-expire, .coupon-used-time, .coupon-expired-time {
		font-size: 12px;
		color: #999999;
	}

	/* 选择图标 */
	.select-icon {
		position: absolute;
		right: 15px;
		top: 50%;
		transform: translateY(-50%);
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.unusable-tip {
		font-size: 10px;
		color: #FF3B30;
		margin-top: 4px;
	}

	/* 单选按钮 */
	.radio-circle {
		width: 18px;
		height: 18px;
		border-radius: 50%;
		border: 2px solid #CCCCCC;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.radio-circle.selected {
		border-color: #FF6B35;
	}

	.radio-dot {
		width: 8px;
		height: 8px;
		border-radius: 50%;
		background-color: #FF6B35;
	}

	/* 标签 */
	.used-badge, .expired-badge {
		position: absolute;
		right: 15px;
		top: 15px;
		padding: 3px 8px;
		border-radius: 4px;
		font-size: 11px;
		color: #FFFFFF;
	}

	.used-badge {
		background-color: #999999;
	}

	.expired-badge {
		background-color: #FF3B30;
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
	}

	.empty-text {
		font-size: 14px;
		color: #999999;
		margin-bottom: 20px;
	}

	.get-coupon-btn {
		padding: 8px 20px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 14px;
		border-radius: 20px;
		border: none;
	}

	/* 领券中心按钮 */
	.get-coupon-center {
		position: fixed;
		bottom: 20px;
		left: 50%;
		transform: translateX(-50%);
		z-index: 10;
	}

	.center-btn {
		display: flex;
		align-items: center;
		padding: 12px 24px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 15px;
		border-radius: 24px;
		border: none;
		box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
	}

	.center-icon {
		font-size: 18px;
		margin-right: 8px;
	}

	.center-text {
		font-weight: 500;
	}
</style>