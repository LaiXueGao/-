<template>
	<view class="container">
		<!-- 订单信息 -->
		<view class="order-info" v-if="orderInfo">
			<view class="order-header">
				<text class="order-title">订单信息</text>
				<text class="order-status">{{orderInfo.statusText}}</text>
			</view>
			<view class="order-content">
				<view class="order-row">
					<text class="order-label">订单号：</text>
					<text class="order-value">{{orderInfo.orderNo}}</text>
				</view>
				<view class="order-row">
					<text class="order-label">订单金额：</text>
					<text class="order-value price">¥{{orderInfo.amount}}</text>
				</view>
				<view class="order-row">
					<text class="order-label">下单时间：</text>
					<text class="order-value">{{orderInfo.createTime}}</text>
				</view>
			</view>
		</view>

		<!-- 退款原因选择 -->
		<view class="refund-reason">
			<view class="section-title">
				<text class="required">*</text>
				<text>退款原因</text>
			</view>
			<view class="reason-list">
				<view 
					class="reason-item" 
					v-for="(reason, index) in reasonList" 
					:key="index"
					:class="{'selected': selectedReason === reason.value}"
					@click="selectReason(reason.value)"
				>
					<view class="reason-radio">
						<view class="radio-dot" v-if="selectedReason === reason.value"></view>
					</view>
					<text class="reason-text">{{reason.label}}</text>
				</view>
			</view>
			<view class="custom-reason" v-if="selectedReason === 'other'">
				<textarea 
					class="reason-input" 
					v-model="customReason" 
					placeholder="请输入退款原因"
					maxlength="200"
				></textarea>
				<text class="char-count">{{customReason.length}}/200</text>
			</view>
		</view>

		<!-- 退款金额 -->
		<view class="refund-amount">
			<view class="section-title">
				<text class="required">*</text>
				<text>退款金额</text>
			</view>
			<view class="amount-input-wrapper">
				<text class="currency">¥</text>
				<input 
					class="amount-input" 
					type="digit" 
					v-model="refundAmount" 
					placeholder="请输入退款金额"
					@input="validateAmount"
				/>
			</view>
			<view class="amount-tips">
				<text>可退金额：¥{{orderInfo ? orderInfo.amount : '0.00'}}</text>
			</view>
		</view>

		<!-- 退款说明 -->
		<view class="refund-desc">
			<view class="section-title">
				<text>退款说明</text>
			</view>
			<textarea 
				class="desc-input" 
				v-model="refundDesc" 
				placeholder="请输入退款说明（选填）"
				maxlength="500"
			></textarea>
			<text class="char-count">{{refundDesc.length}}/500</text>
		</view>

		<!-- 上传凭证 -->
		<view class="refund-evidence">
			<view class="section-title">
				<text>上传凭证</text>
			</view>
			<view class="evidence-list">
				<view 
					class="evidence-item" 
					v-for="(img, index) in evidenceImages" 
					:key="index"
				>
					<image class="evidence-img" :src="img" mode="aspectFill"></image>
					<view class="evidence-delete" @click="deleteImage(index)">
						<text class="delete-icon">×</text>
					</view>
				</view>
				<view class="evidence-add" @click="chooseImage" v-if="evidenceImages.length < 5">
					<text class="add-icon">+</text>
					<text class="add-text">添加图片</text>
				</view>
			</view>
			<text class="evidence-tips">最多上传5张图片，支持jpg、png格式</text>
		</view>

		<!-- 退款须知 -->
		<view class="refund-notice">
			<view class="notice-title">退款须知</view>
			<view class="notice-content">
				<view class="notice-item">1. 退款申请提交后，将在1-3个工作日内处理</view>
				<view class="notice-item">2. 退款金额将在审核通过后原路返回</view>
				<view class="notice-item">3. 如有疑问，请联系客服：400-888-8888</view>
			</view>
		</view>

		<!-- 提交按钮 -->
		<view class="submit-btn-wrapper">
			<button class="submit-btn" @click="submitRefund" :disabled="!canSubmit">
				提交申请
			</button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				orderNo: '',
				orderInfo: null,
				selectedReason: '',
				customReason: '',
				refundAmount: '',
				refundDesc: '',
				evidenceImages: [],
				reasonList: [
					{ label: '配送员未接单', value: 'not_accepted' },
					{ label: '配送员未取件', value: 'not_picked' },
					{ label: '配送员未送达', value: 'not_delivered' },
					{ label: '物品损坏', value: 'damaged' },
					{ label: '物品丢失', value: 'lost' },
					{ label: '配送时间过长', value: 'too_long' },
					{ label: '其他原因', value: 'other' }
				]
			}
		},
		computed: {
			canSubmit() {
				if (!this.selectedReason) return false;
				if (!this.refundAmount || parseFloat(this.refundAmount) <= 0) return false;
				if (this.selectedReason === 'other' && !this.customReason.trim()) return false;
				return true;
			}
		},
		onLoad(options) {
			if (options.orderNo) {
				this.orderNo = options.orderNo;
				this.loadOrderInfo();
			}
		},
		methods: {
			loadOrderInfo() {
				// 模拟获取订单信息
				// 实际项目中应该从服务器获取
				this.orderInfo = {
					orderNo: 'ER202305200001',
					amount: '25.00',
					status: 'completed',
					statusText: '已完成',
					createTime: '2023-05-20 14:35:22'
				};
			},
			selectReason(value) {
				this.selectedReason = value;
				if (value !== 'other') {
					this.customReason = '';
				}
			},
			validateAmount(e) {
				const value = e.detail.value;
				// 只允许输入数字和小数点，且最多两位小数
				const regex = /^\d+(\.\d{0,2})?$/;
				if (!regex.test(value) && value !== '') {
					const formattedValue = value.replace(/[^\d.]/g, '');
					const parts = formattedValue.split('.');
					if (parts.length > 2) {
						this.refundAmount = parts[0] + '.' + parts[1];
					} else if (parts[1] && parts[1].length > 2) {
						this.refundAmount = parts[0] + '.' + parts[1].substring(0, 2);
					} else {
						this.refundAmount = formattedValue;
					}
				}
			},
			chooseImage() {
				uni.chooseImage({
					count: 5 - this.evidenceImages.length,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						this.evidenceImages = [...this.evidenceImages, ...res.tempFilePaths];
					}
				});
			},
			deleteImage(index) {
				this.evidenceImages.splice(index, 1);
			},
			submitRefund() {
				if (!this.canSubmit) return;
				
				// 验证退款金额
				if (this.orderInfo && parseFloat(this.refundAmount) > parseFloat(this.orderInfo.amount)) {
					uni.showToast({
						title: '退款金额不能超过订单金额',
						icon: 'none'
					});
					return;
				}
				
				// 构建退款申请数据
				const refundData = {
					orderNo: this.orderNo,
					reason: this.selectedReason,
					customReason: this.customReason,
					amount: this.refundAmount,
					description: this.refundDesc,
					evidence: this.evidenceImages
				};
				
				// 显示加载状态
				uni.showLoading({
					title: '提交中...'
				});
				
				// 模拟提交退款申请
				setTimeout(() => {
					uni.hideLoading();
					uni.showToast({
						title: '提交成功',
						icon: 'success'
					});
					
					// 跳转到退款详情页面
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/user/payment/refund-detail?id=refund001'
						});
					}, 1500);
				}, 1500);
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

	/* 订单信息 */
	.order-info {
		background-color: #FFFFFF;
		margin-bottom: 10px;
		padding: 15px;
	}

	.order-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 15px;
	}

	.order-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	.order-status {
		font-size: 14px;
		color: #FF6B35;
	}

	.order-content {
		background-color: #F8F8F8;
		border-radius: 8px;
		padding: 12px;
	}

	.order-row {
		display: flex;
		margin-bottom: 8px;
	}

	.order-row:last-child {
		margin-bottom: 0;
	}

	.order-label {
		font-size: 14px;
		color: #666666;
		width: 80px;
	}

	.order-value {
		font-size: 14px;
		color: #333333;
		flex: 1;
	}

	.order-value.price {
		color: #FF6B35;
		font-weight: 600;
	}

	/* 退款原因 */
	.refund-reason {
		background-color: #FFFFFF;
		margin-bottom: 10px;
		padding: 15px;
	}

	.section-title {
		display: flex;
		align-items: center;
		margin-bottom: 15px;
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	.required {
		color: #FF3B30;
		margin-right: 4px;
	}

	.reason-list {
		margin-bottom: 15px;
	}

	.reason-item {
		display: flex;
		align-items: center;
		padding: 12px 0;
		border-bottom: 1px solid #F0F0F0;
	}

	.reason-item:last-child {
		border-bottom: none;
	}

	.reason-radio {
		width: 18px;
		height: 18px;
		border: 1px solid #CCCCCC;
		border-radius: 50%;
		margin-right: 12px;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.reason-item.selected .reason-radio {
		border-color: #FF6B35;
	}

	.radio-dot {
		width: 10px;
		height: 10px;
		background-color: #FF6B35;
		border-radius: 50%;
	}

	.reason-text {
		font-size: 14px;
		color: #333333;
	}

	.custom-reason {
		position: relative;
	}

	.reason-input {
		width: 100%;
		min-height: 80px;
		padding: 12px;
		border: 1px solid #E0E0E0;
		border-radius: 8px;
		font-size: 14px;
		color: #333333;
	}

	.char-count {
		position: absolute;
		right: 12px;
		bottom: 12px;
		font-size: 12px;
		color: #999999;
	}

	/* 退款金额 */
	.refund-amount {
		background-color: #FFFFFF;
		margin-bottom: 10px;
		padding: 15px;
	}

	.amount-input-wrapper {
		display: flex;
		align-items: center;
		border: 1px solid #E0E0E0;
		border-radius: 8px;
		padding: 0 12px;
		margin-bottom: 8px;
	}

	.currency {
		font-size: 16px;
		color: #333333;
		margin-right: 5px;
	}

	.amount-input {
		flex: 1;
		height: 44px;
		font-size: 16px;
		color: #333333;
	}

	.amount-tips {
		font-size: 12px;
		color: #999999;
	}

	/* 退款说明 */
	.refund-desc {
		background-color: #FFFFFF;
		margin-bottom: 10px;
		padding: 15px;
	}

	.desc-input {
		width: 100%;
		min-height: 100px;
		padding: 12px;
		border: 1px solid #E0E0E0;
		border-radius: 8px;
		font-size: 14px;
		color: #333333;
	}

	/* 上传凭证 */
	.refund-evidence {
		background-color: #FFFFFF;
		margin-bottom: 10px;
		padding: 15px;
	}

	.evidence-list {
		display: flex;
		flex-wrap: wrap;
		margin-bottom: 8px;
	}

	.evidence-item {
		width: calc(33.33% - 10px);
		height: 100px;
		margin-right: 15px;
		margin-bottom: 15px;
		position: relative;
	}

	.evidence-item:nth-child(3n) {
		margin-right: 0;
	}

	.evidence-img {
		width: 100%;
		height: 100%;
		border-radius: 8px;
		object-fit: cover;
	}

	.evidence-delete {
		position: absolute;
		top: -8px;
		right: -8px;
		width: 20px;
		height: 20px;
		background-color: #FF3B30;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.delete-icon {
		color: #FFFFFF;
		font-size: 14px;
		line-height: 1;
	}

	.evidence-add {
		width: calc(33.33% - 10px);
		height: 100px;
		border: 1px dashed #CCCCCC;
		border-radius: 8px;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		margin-right: 15px;
		margin-bottom: 15px;
	}

	.evidence-add:nth-child(3n) {
		margin-right: 0;
	}

	.add-icon {
		font-size: 24px;
		color: #CCCCCC;
		margin-bottom: 5px;
	}

	.add-text {
		font-size: 12px;
		color: #CCCCCC;
	}

	.evidence-tips {
		font-size: 12px;
		color: #999999;
	}

	/* 退款须知 */
	.refund-notice {
		background-color: #FFFFFF;
		margin-bottom: 10px;
		padding: 15px;
	}

	.notice-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 10px;
	}

	.notice-content {
		background-color: #F8F8F8;
		border-radius: 8px;
		padding: 12px;
	}

	.notice-item {
		font-size: 13px;
		color: #666666;
		line-height: 1.6;
		margin-bottom: 5px;
	}

	.notice-item:last-child {
		margin-bottom: 0;
	}

	/* 提交按钮 */
	.submit-btn-wrapper {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: #FFFFFF;
		padding: 15px;
		box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
	}

	.submit-btn {
		width: 100%;
		height: 44px;
		line-height: 44px;
		text-align: center;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 16px;
		border-radius: 22px;
		border: none;
	}

	.submit-btn[disabled] {
		background: #CCCCCC;
		color: #FFFFFF;
	}
</style>