<template>
	<view class="container">
		<!-- 订单信息卡片 -->
		<view class="order-info-card">
			<view class="card-header">
				<text class="card-title">订单信息</text>
			</view>
			<view class="order-content">
				<view class="order-item">
					<text class="item-label">订单编号</text>
					<text class="item-value">{{orderInfo.orderNo}}</text>
				</view>
				<view class="order-item">
					<text class="item-label">服务类型</text>
					<text class="item-value">{{orderInfo.serviceType}}</text>
				</view>
				<view class="order-item">
					<text class="item-label">物品信息</text>
					<text class="item-value">{{orderInfo.itemInfo}}</text>
				</view>
				<view class="order-item">
					<text class="item-label">取件地址</text>
					<text class="item-value">{{orderInfo.pickupAddress}}</text>
				</view>
				<view class="order-item">
					<text class="item-label">收货地址</text>
					<text class="item-value">{{orderInfo.deliveryAddress}}</text>
				</view>
			</view>
		</view>

		<!-- 费用明细 -->
		<view class="fee-detail-card">
			<view class="card-header">
				<text class="card-title">费用明细</text>
			</view>
			<view class="fee-content">
				<view class="fee-item">
					<text class="item-label">基础费用</text>
					<text class="item-value">¥{{feeDetail.baseFee}}</text>
				</view>
				<view class="fee-item">
					<text class="item-label">重量费用</text>
					<text class="item-value">¥{{feeDetail.weightFee}}</text>
				</view>
				<view class="fee-item" v-if="feeDetail.nightFee > 0">
					<text class="item-label">夜间加价</text>
					<text class="item-value">¥{{feeDetail.nightFee}}</text>
				</view>
				<view class="fee-item" v-if="feeDetail.urgentFee > 0">
					<text class="item-label">加急费用</text>
					<text class="item-value">¥{{feeDetail.urgentFee}}</text>
				</view>
				<view class="fee-item" v-if="discountAmount > 0">
					<text class="item-label discount">优惠减免</text>
					<text class="item-value discount">-¥{{discountAmount}}</text>
				</view>
				<view class="fee-item total">
					<text class="item-label">合计</text>
					<text class="item-value">¥{{totalAmount}}</text>
				</view>
			</view>
		</view>

		<!-- 优惠选择 -->
		<view class="discount-card">
			<view class="card-header" @click="toggleDiscountSection">
				<text class="card-title">优惠券/积分</text>
				<text class="toggle-icon">{{showDiscountSection ? '▲' : '▼'}}</text>
			</view>
			<view class="discount-content" v-if="showDiscountSection">
				<view class="discount-item" @click="selectCoupon" v-if="selectedCoupon">
					<view class="discount-left">
						<text class="discount-icon">🎫</text>
						<view class="discount-info">
							<text class="discount-name">{{selectedCoupon.name}}</text>
							<text class="discount-desc">{{selectedCoupon.desc}}</text>
						</view>
					</view>
					<view class="discount-right">
						<text class="discount-value">-¥{{selectedCoupon.value}}</text>
						<text class="change-text">更换</text>
					</view>
				</view>
				<view class="discount-item" @click="selectCoupon" v-else>
					<view class="discount-left">
						<text class="discount-icon">🎫</text>
						<text class="select-text">选择优惠券</text>
					</view>
					<view class="arrow-container"></view>
				</view>
				
				<view class="discount-item" @click="togglePointsSection">
					<view class="discount-left">
						<text class="discount-icon">💰</text>
						<text class="select-text">使用积分抵扣</text>
					</view>
					<view class="discount-right">
						<text class="points-text">{{userPoints}}积分可用</text>
						<text class="toggle-icon">{{showPointsSection ? '▲' : '▼'}}</text>
					</view>
				</view>
				
				<view class="points-input-section" v-if="showPointsSection">
					<view class="points-info">
						<text class="points-desc">100积分=1元，最多可抵扣{{maxPointsDeduction}}元</text>
					</view>
					<view class="points-input-wrapper">
						<input 
							class="points-input" 
							type="number" 
							v-model="pointsToUse" 
							placeholder="输入使用积分数量"
							@input="calculatePointsDeduction"
						/>
						<text class="points-deduction">抵扣¥{{pointsDeduction}}</text>
					</view>
					<view class="points-actions">
						<button class="points-btn" @click="useMaxPoints">使用最大积分</button>
					</view>
				</view>
			</view>
		</view>

		<!-- 支付方式 -->
		<view class="payment-method-card">
			<view class="card-header">
				<text class="card-title">支付方式</text>
			</view>
			<view class="payment-methods">
				<view 
					class="payment-item" 
					v-for="method in paymentMethods" 
					:key="method.id"
					:class="{'selected': selectedPayment === method.id}"
					@click="selectPaymentMethod(method.id)"
				>
					<view class="payment-left">
						<text class="payment-icon">{{method.icon}}</text>
						<text class="payment-name">{{method.name}}</text>
					</view>
					<view class="payment-right">
						<view class="radio-circle" :class="{'selected': selectedPayment === method.id}">
							<view class="radio-dot" v-if="selectedPayment === method.id"></view>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 支付按钮 -->
		<view class="payment-footer">
			<view class="payment-info">
				<text class="payment-label">实付金额</text>
				<text class="payment-amount">¥{{finalAmount}}</text>
			</view>
			<button class="payment-btn" @click="processPayment" :disabled="!selectedPayment">
				立即支付
			</button>
		</view>

		<!-- 仿微信支付弹窗 -->
		<view class="mock-pay-mask" v-if="showMockPay" @click="closeMockPay">
			<view class="mock-pay-box" @click.stop>
				<view class="pay-header">
					<text class="close-btn" @click="closeMockPay">✕</text>
					<text class="pay-title">确认支付</text>
					<text class="help-btn">?</text>
				</view>
				<view class="pay-amount-box">
					<text class="currency">¥</text>
					<text class="amount">{{finalAmount}}</text>
				</view>
				<view class="pay-info-list">
					<view class="info-item">
						<text class="label">订单信息</text>
						<text class="value">{{orderInfo.serviceType}}服务</text>
					</view>
					<view class="info-item">
						<text class="label">付款方式</text>
						<view class="value-with-arrow">
							<text class="value">{{selectedPayment === 'wechat' ? '微信支付' : '余额支付'}}</text>
							<view class="inner-arrow"></view>
						</view>
					</view>
				</view>
				<button class="confirm-pay-btn" @click="confirmMockPay">
					{{payStatusText}}
				</button>
				<view class="secure-tip">
					<text class="secure-icon">🛡️</text>
					<text>微信支付安全保障中</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import orderApi from '@/api/order.js'
	import pointsApi from '@/api/points.js'

	export default {
		data() {
			return {
				orderId: '',
				orderInfo: {},
				feeDetail: {},
				selectedCoupon: null,
				userPoints: 0,
				pointsToUse: '',
				pointsDeduction: '0.00',
				maxPointsLimit: 500, // 最高允许抵扣500分(5元)
				showDiscountSection: false,
				showPointsSection: false,
				paymentMethods: [
					{
						id: 'wechat',
						name: '微信支付',
						icon: '💚'
					},
					{
						id: 'balance',
						name: '余额支付',
						icon: '💰'
					}
				],
				selectedPayment: 'wechat',
				showMockPay: false,
				payStatusText: '立即付款',
				isConfirming: false
			}
		},
		computed: {
			discountAmount() {
				let amount = 0;
				if (this.selectedCoupon) {
					amount += parseFloat(this.selectedCoupon.value);
				}
				amount += parseFloat(this.pointsDeduction);
				return amount.toFixed(2);
			},
			totalAmount() {
				const total = 
					parseFloat(this.feeDetail.baseFee || 0) + 
					parseFloat(this.feeDetail.weightFee || 0) + 
					parseFloat(this.feeDetail.nightFee || 0) + 
					parseFloat(this.feeDetail.urgentFee || 0);
				return total.toFixed(2);
			},
			finalAmount() {
				const final = Math.max(0, parseFloat(this.totalAmount) - parseFloat(this.discountAmount));
				return final.toFixed(2);
			}
		},
		onLoad(options) {
			this.orderId = options.id;
			this.loadOrderInfo();
			this.loadUserPoints();
		},
		methods: {
			loadOrderInfo() {
				orderApi.getDetail(this.orderId).then(res => {
					// 修改地址解析逻辑，支持 JSON 格式
					const parseAddr = (jsonStr, fallback) => {
						try {
							if (!jsonStr) return fallback;
							const obj = typeof jsonStr === 'string' ? JSON.parse(jsonStr) : jsonStr;
							return obj.addressName || obj.detailAddress || fallback;
						} catch (e) { return fallback; }
					};

					this.orderInfo = {
						orderNo: 'DD' + res.id,
						serviceType: this.getServiceTypeName(res.serviceType),
						itemInfo: res.remark || '无备注',
						pickupAddress: parseAddr(res.pickupAddressJson || res.pickupAddress, '由骑手寻找'),
						deliveryAddress: parseAddr(res.deliveryAddressJson || res.deliveryAddress, '指定收货点')
					};
					
					this.feeDetail = {
						baseFee: res.totalAmount || '0.00',
						distanceFee: '0.00',
						weightFee: '0.00',
						nightFee: '0.00',
						urgentFee: '0.00'
					};
				});
			},
			loadUserPoints() {
				pointsApi.getAccount().then(res => {
					this.userPoints = res.points || 0;
				}).catch(err => {
					console.error('Fetch points failed:', err);
					this.userPoints = 0;
				});
			},
			getServiceTypeName(type) {
				const types = { 
					1: '帮忙取', 
					2: '帮忙送', 
					3: '校外服务', 
					4: '打印服务', 
					5: '行李代搬', 
					6: '驿站代取' 
				};
				return types[type] || '跑腿服务';
			},
			toggleDiscountSection() {
				this.showDiscountSection = !this.showDiscountSection;
			},
			togglePointsSection() {
				this.showPointsSection = !this.showPointsSection;
			},
			selectCoupon() {
				// 跳转到优惠券选择页面，并带上当前订单总额进行校验
				uni.navigateTo({
					url: '/pages/user/payment/coupons?orderId=' + this.orderId + '&totalAmount=' + this.totalAmount
				});
			},
			calculatePointsDeduction() {
				const points = parseInt(this.pointsToUse) || 0;
				// 核心逻辑：抵扣积分不能超过：1. 用户余额 2. 系统上限 3. 订单总额(换算成积分)
				const orderPointsLimit = Math.floor(parseFloat(this.totalAmount) * 100);
				const maxPoints = Math.min(points, this.userPoints, this.maxPointsLimit, orderPointsLimit);
				
				this.pointsDeduction = (maxPoints / 100).toFixed(2);
			},
			useMaxPoints() {
				// 自动填入当前能用的最限额
				const orderPointsLimit = Math.floor(parseFloat(this.totalAmount) * 100);
				const finalMax = Math.min(this.userPoints, this.maxPointsLimit, orderPointsLimit);
				this.pointsToUse = finalMax.toString();
				this.calculatePointsDeduction();
			},
			selectPaymentMethod(methodId) {
				this.selectedPayment = methodId;
			},
			processPayment() {
				if (!this.selectedPayment) {
					uni.showToast({ title: '请选择支付方式', icon: 'none' });
					return;
				}
				// 唤起模拟支付弹窗
				this.showMockPay = true;
				this.payStatusText = '立即付款';
				this.isConfirming = false;
			},
			closeMockPay() {
				if (this.isConfirming) return;
				this.showMockPay = false;
			},
			confirmMockPay() {
				if (this.isConfirming) return;
				this.isConfirming = true;
				this.payStatusText = '正在安全支付...';
				
				// 模拟调用三方接口
				orderApi.pay(this.orderId).then(() => {
					setTimeout(() => {
						this.showMockPay = false;
						this.paymentSuccess();
					}, 2000);
				}).catch(err => {
					this.isConfirming = false;
					this.payStatusText = '立即付款';
					uni.showToast({ title: '支付系统异常', icon: 'none' });
				});
			},
			paymentSuccess() {
				uni.showToast({
					title: '支付成功',
					icon: 'success'
				});
				
				// 关键修复：延迟 100ms 执行跳转，防止微信小程序底层渲染树冲突报错
				setTimeout(() => {
					uni.redirectTo({
						url: '/pages/user/payment/success?orderId=' + this.orderId
					});
				}, 100);
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F5F5F5;
		min-height: 100vh;
		padding-bottom: 80px;
	}

	/* 卡片通用样式 */
	.order-info-card, .fee-detail-card, .discount-card, .payment-method-card {
		background-color: #FFFFFF;
		margin: 10px 15px;
		border-radius: 12px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
	}

	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 15px;
		border-bottom: 1px solid #F0F0F0;
	}

	.card-title {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
	}

	.toggle-icon {
		font-size: 12px;
		color: #999999;
	}

	/* 订单信息 */
	.order-content, .fee-content {
		padding: 15px;
	}

	.order-item, .fee-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12px;
	}

	.order-item:last-child, .fee-item:last-child {
		margin-bottom: 0;
	}

	.item-label {
		font-size: 14px;
		color: #666666;
	}

	.item-value {
		font-size: 14px;
		color: #333333;
		max-width: 60%;
		text-align: right;
	}

	.fee-item.total {
		padding-top: 12px;
		border-top: 1px solid #F0F0F0;
		margin-top: 12px;
	}

	.fee-item.total .item-label {
		font-weight: 600;
		color: #333333;
	}

	.fee-item.total .item-value {
		font-size: 16px;
		font-weight: 600;
		color: #FF6B35;
	}

	.fee-item.discount .item-label {
		color: #34C759;
	}

	.fee-item.discount .item-value {
		color: #34C759;
	}

	/* 优惠选择 */
	.discount-content {
		padding: 0 15px 15px;
	}

	.discount-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 12px 0;
		border-bottom: 1px solid #F0F0F0;
	}

	.discount-item:last-child {
		border-bottom: none;
	}

	.discount-left {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.discount-icon {
		font-size: 20px;
		margin-right: 10px;
	}

	.discount-info {
		flex: 1;
	}

	.discount-name {
		display: block;
		font-size: 14px;
		color: #333333;
		margin-bottom: 4px;
	}

	.discount-desc {
		display: block;
		font-size: 12px;
		color: #999999;
	}

	.select-text {
		font-size: 14px;
		color: #333333;
	}

	.discount-right {
		display: flex;
		align-items: center;
	}

	.discount-value {
		font-size: 14px;
		color: #FF6B35;
		margin-right: 10px;
	}

	.change-text {
		font-size: 12px;
		color: #007AFF;
	}

	.arrow-icon {
		font-size: 16px;
		color: #CCCCCC;
	}

	.points-text {
		font-size: 12px;
		color: #999999;
		margin-right: 10px;
	}

	/* 积分输入区域 */
	.points-input-section {
		margin-top: 10px;
		padding: 10px;
		background-color: #F9F9F9;
		border-radius: 8px;
	}

	.points-info {
		margin-bottom: 10px;
	}

	.points-desc {
		font-size: 12px;
		color: #999999;
	}

	.points-input-wrapper {
		display: flex;
		align-items: center;
		margin-bottom: 10px;
	}

	.points-input {
		flex: 1;
		height: 36px;
		background-color: #FFFFFF;
		border: 1px solid #E5E5E5;
		border-radius: 4px;
		padding: 0 10px;
		font-size: 14px;
		color: #333333;
	}

	.points-deduction {
		margin-left: 10px;
		font-size: 14px;
		color: #FF6B35;
	}

	.points-actions {
		display: flex;
		justify-content: flex-end;
	}

	.points-btn {
		padding: 6px 12px;
		font-size: 12px;
		color: #007AFF;
		background-color: #FFFFFF;
		border: 1px solid #007AFF;
		border-radius: 4px;
	}

	/* 支付方式 */
	.payment-methods {
		padding: 0 15px;
	}

	.payment-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 15px 0;
		border-bottom: 1px solid #F0F0F0;
	}

	.payment-item:last-child {
		border-bottom: none;
	}

	.payment-item.selected {
		background-color: #FFF9F5;
	}

	.payment-left {
		display: flex;
		align-items: center;
	}

	.payment-icon {
		font-size: 20px;
		margin-right: 10px;
	}

	.payment-name {
		font-size: 15px;
		color: #333333;
	}

	.payment-right {
		display: flex;
		align-items: center;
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

	/* 支付底部 */
	.payment-footer {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		display: flex;
		align-items: center;
		padding: 15px;
		background-color: #FFFFFF;
		box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
	}

	.payment-info {
		flex: 1;
	}

	.payment-label {
		font-size: 12px;
		color: #999999;
	}

	.payment-amount {
		font-size: 18px;
		font-weight: 600;
		color: #FF6B35;
	}

	.payment-btn {
		width: 120px;
		height: 40px;
		line-height: 40px;
		text-align: center;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 15px;
		border-radius: 20px;
		border: none;
	}

	.payment-btn[disabled] {
		opacity: 0.5;
	}
	.arrow-container {
		width: 16rpx;
		height: 16rpx;
		border-top: 4rpx solid #CCC;
		border-right: 4rpx solid #CCC;
		transform: rotate(45deg);
		margin-left: 20rpx;
	}

	/* 模拟支付弹窗样式 */
	.mock-pay-mask {
		position: fixed; top: 0; left: 0; right: 0; bottom: 0;
		background: rgba(0,0,0,0.6); z-index: 2000;
		display: flex; align-items: flex-end;
	}
	.mock-pay-box {
		width: 100%; background: #FFF; border-radius: 20rpx 20rpx 0 0;
		padding: 30rpx 40rpx calc(40rpx + env(safe-area-inset-bottom));
		animation: slide-up 0.3s ease-out;
	}
	.pay-header {
		display: flex; justify-content: space-between; align-items: center; margin-bottom: 50rpx;
	}
	.pay-header .close-btn { font-size: 36rpx; color: #333; width: 40rpx; }
	.pay-header .pay-title { font-size: 32rpx; font-weight: 600; }
	.pay-header .help-btn { font-size: 36rpx; color: #576b95; width: 40rpx; text-align: right; }
	
	.pay-amount-box {
		text-align: center; margin-bottom: 60rpx;
	}
	.pay-amount-box .currency { font-size: 40rpx; font-weight: 700; margin-right: 4rpx; }
	.pay-amount-box .amount { font-size: 80rpx; font-weight: 700; }
	
	.pay-info-list {
		margin-bottom: 60rpx;
	}
	.pay-info-list .info-item {
		display: flex; justify-content: space-between; align-items: center; padding: 24rpx 0; border-bottom: 1px solid #F0F0F0;
	}
	.value-with-arrow {
		display: flex; align-items: center;
	}
	.inner-arrow {
		width: 12rpx; height: 12rpx; border-top: 3rpx solid #999; border-right: 3rpx solid #999;
		transform: rotate(45deg); margin-left: 10rpx;
	}
	.pay-info-list .info-item .label { color: #999; font-size: 28rpx; }
	.pay-info-list .info-item .value { color: #333; font-size: 28rpx; font-weight: 500; }
	
	.confirm-pay-btn {
		width: 100%; height: 90rpx; line-height: 90rpx; background: #07C160;
		color: #FFF; border-radius: 12rpx; font-size: 32rpx; font-weight: 600; border: none;
	}
	.confirm-pay-btn:active { opacity: 0.8; }
	
	.secure-tip {
		display: flex; align-items: center; justify-content: center; margin-top: 30rpx;
		font-size: 22rpx; color: #9FDCAF;
	}
	.secure-tip .secure-icon { margin-right: 8rpx; }

	@keyframes slide-up {
		from { transform: translateY(100%); }
		to { transform: translateY(0); }
	}
</style>