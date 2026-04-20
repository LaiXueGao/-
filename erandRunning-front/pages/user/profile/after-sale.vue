<template>
	<view class="container">
		<!-- 订单选择区域 -->
		<view class="order-section">
			<view class="section-title">选择订单</view>
			<view class="order-card" @click="selectOrder">
				<view class="order-info" v-if="selectedOrder">
					<view class="order-header">
						<text class="order-type">{{selectedOrder.type || '跑腿订单'}}</text>
						<text class="order-status">{{selectedOrder.status || '已完成'}}</text>
					</view>
					<view class="order-detail">
						<text class="order-id">订单号：{{selectedOrder.id}}</text>
						<text class="order-time">{{selectedOrder.time}}</text>
					</view>
					<view class="order-price">
						<text class="price-label">订单金额：</text>
						<text class="price-value">¥{{selectedOrder.price}}</text>
					</view>
				</view>
				<view class="order-empty" v-else>
					<text class="empty-text">请选择需要售后的订单</text>
				</view>
				<uni-icons type="right" size="16" color="#999"></uni-icons>
			</view>
		</view>

		<!-- 售后类型选择 -->
		<view class="type-section">
			<view class="section-title">售后类型 (已更新)</view>
			<view class="type-options">
				<view 
					class="type-option" 
					:class="{'active': afterSaleType === 'refund'}" 
					@click="selectType('refund')"
				>
					<text class="type-emoji">💰</text>
					<text class="type-name">退款申请</text>
				</view>
				<view 
					class="type-option" 
					:class="{'active': afterSaleType === 'compensate'}" 
					@click="selectType('compensate')"
				>
					<text class="type-emoji">🎁</text>
					<text class="type-name">补偿申请</text>
				</view>
			</view>
		</view>

		<!-- 问题描述 -->
		<view class="problem-section">
			<view class="section-title">问题描述</view>
			<view class="problem-form">
				<view class="form-item">
					<view class="form-label-row">
						<text class="form-label">问题类型</text>
					</view>
					<view class="form-picker" @click="showProblemPicker">
						<text class="picker-text" :class="{'placeholder': !problemTypeText}">{{problemTypeText || '请选择问题类型'}}</text>
						<uni-icons type="right" size="16" color="#ccc"></uni-icons>
					</view>
				</view>
				
				<view class="form-item">
					<view class="form-label-row">
						<text class="form-label">详细描述</text>
						<text class="char-count">{{problemDescription.length}}/200</text>
					</view>
					<textarea 
						class="form-textarea" 
						v-model="problemDescription" 
						placeholder="请详细描述您遇到的问题..."
						maxlength="200"
					></textarea>
				</view>
				
				<view class="form-item">
					<text class="form-label">上传凭证</text>
					<view class="upload-area">
						<view class="upload-images">
							<view class="upload-image" v-for="(image, index) in uploadImages" :key="index">
								<image class="image" :src="image" mode="aspectFill" @click="previewImage(index)"></image>
								<view class="delete-btn" @click.stop="deleteImage(index)">
									<uni-icons type="closeempty" size="12" color="#fff"></uni-icons>
								</view>
							</view>
							<view class="upload-btn" @click="chooseImage" v-if="uploadImages.length < 5">
								<uni-icons type="camera-filled" size="28" color="#999"></uni-icons>
								<text class="upload-text">上传凭证</text>
							</view>
						</view>
						<text class="upload-tip">最多上传5张图片</text>
					</view>
				</view>
			</view>
		</view>



		<!-- 底部占位 -->
		<view style="height: 100rpx;"></view>

		<!-- 提交按钮 -->
		<view class="submit-section">
			<button class="submit-btn" :class="{'btn-disabled': !canSubmit}" @click="submitAfterSale">提交申请</button>
		</view>

		<!-- 问题类型选择弹窗 -->
		<uni-popup ref="problemPopup" type="bottom">
			<view class="popup-content">
				<view class="popup-header">
					<text class="popup-title">选择问题类型</text>
					<uni-icons type="closeempty" size="20" color="#999" @click="hideProblemPicker"></uni-icons>
				</view>
				<scroll-view scroll-y="true" class="popup-body">
					<view 
						class="type-item" 
						v-for="(item, index) in problemTypes" 
						:key="index"
						@click="selectProblemType(item)"
					>
						<text class="type-text" :class="{'active': problemTypeText === item}">{{item}}</text>
						<uni-icons type="checkmarkempty" size="18" color="#FF6B35" v-if="problemTypeText === item"></uni-icons>
					</view>
				</scroll-view>
			</view>
		</uni-popup>
	</view>
</template>

<script>
	import orderApi from '@/api/order.js'
	import commonApi from '@/api/common.js'
	import complaintApi from '@/api/complaint.js'

	export default {
		data() {
			return {
				selectedOrder: null,
				afterSaleType: 'refund', // refund, exchange, compensate
				problemType: '',
				problemTypeText: '',
				problemDescription: '',
				uploadImages: [],

				problemTypes: [
					'物品损坏',
					'物品丢失',
					'配送超时',
					'服务态度差',
					'费用争议',
					'其他问题'
				]
			}
		},
		computed: {
			canSubmit() {
				return this.selectedOrder && 
				       this.afterSaleType && 
				       this.problemTypeText && 
				       this.problemDescription.trim().length >= 5;
			}
		},
		onLoad(options) {
			if (options.orderId) {
				this.loadOrderInfo(options.orderId);
			}
		},
		onShow() {
			uni.$once('selectOrder', (order) => {
				this.selectedOrder = {
					id: order.id,
					type: order.typeName,
					status: order.statusText,
					time: order.createTime,
					price: order.fee
				};
			});
		},
		methods: {
			loadOrderInfo(orderId) {
				orderApi.getDetail(orderId).then(res => {
					this.selectedOrder = {
						id: res.id,
						type: this.getTypeName(res.serviceType),
						status: '已完成',
						time: res.createTime,
						price: res.totalAmount || res.amount
					};
				});
			},
			getTypeName(type) {
				const names = { 
					1: '帮忙取', 
					2: '帮忙送', 
					3: '校外服务', 
					4: '打印服务', 
					5: '行李代搬', 
					6: '驿站代取'
				};
				return names[type] || '跑腿服务';
			},
			selectOrder() {
				uni.navigateTo({
					url: '/pages/user/order/history?mode=select'
				});
			},
			selectType(type) {
				this.afterSaleType = type;
			},
			showProblemPicker() {
				this.$refs.problemPopup.open();
			},
			hideProblemPicker() {
				this.$refs.problemPopup.close();
			},
			selectProblemType(type) {
				this.problemType = type;
				this.problemTypeText = type;
				this.hideProblemPicker();
			},
			chooseImage() {
				uni.chooseImage({
					count: 5 - this.uploadImages.length,
					sizeType: ['compressed'],
					success: (res) => {
						uni.showLoading({ title: '上传中' });
						const uploads = res.tempFilePaths.map(path => commonApi.upload(path));
						Promise.all(uploads).then(urls => {
							this.uploadImages = [...this.uploadImages, ...urls];
							uni.hideLoading();
						}).catch(() => uni.hideLoading());
					}
				});
			},
			previewImage(index) {
				uni.previewImage({
					current: index,
					urls: this.uploadImages
				});
			},
			deleteImage(index) {
				this.uploadImages.splice(index, 1);
			},
			submitAfterSale() {
				if (!this.canSubmit) return;
				
				uni.showLoading({ title: '正在提交' });
				
				const data = {
					orderId: this.selectedOrder.id,
					type: this.afterSaleType === 'refund' ? 0 : 2, // 0:退款, 2:补偿
					problemType: this.problemTypeText,
					content: this.problemDescription,
					images: this.uploadImages.join(',') // 后端可能期望逗号分隔的字符串
				};
				
				complaintApi.create(data).then(() => {
					uni.hideLoading();
					uni.showToast({ title: '提交成功', icon: 'success' });
					setTimeout(() => {
						uni.navigateBack();
					}, 1500);
				}).catch(err => {
					uni.hideLoading();
					uni.showToast({ title: err.message || '提交失败', icon: 'none' });
				});
			}
		}
	}
</script>

<style lang="scss" scoped>
	.container {
		background-color: #F8F9FA;
		min-height: 100vh;
		padding-bottom: 120rpx;
	}

	.section-title {
		font-size: 30rpx;
		font-weight: bold;
		color: #333;
		padding: 30rpx 30rpx 20rpx;
	}

	.order-section {
		background-color: #fff;
		margin-bottom: 20rpx;
	}

	.order-card {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
	}

	.order-info {
		flex: 1;
		
		.order-header {
			display: flex;
			justify-content: space-between;
			margin-bottom: 15rpx;
			
			.order-type {
				font-size: 28rpx;
				font-weight: 600;
				color: #333;
			}
			
			.order-status {
				font-size: 24rpx;
				color: #FF6B35;
			}
		}
		
		.order-detail {
			margin-bottom: 10rpx;
			.order-id, .order-time {
				font-size: 24rpx;
				color: #999;
				margin-right: 20rpx;
			}
		}
		
		.order-price {
			.price-label { font-size: 24rpx; color: #666; }
			.price-value { font-size: 28rpx; color: #FF6B35; font-weight: bold; }
		}
	}

	.empty-text {
		font-size: 28rpx;
		color: #999;
	}

	.type-section {
		background-color: #fff;
		padding-bottom: 30rpx;
		margin-bottom: 20rpx;
	}

	.type-options {
		display: flex;
		padding: 0 30rpx;
		gap: 20rpx;
	}

	.type-option {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 30rpx 0;
		background-color: #F8F9FA;
		border-radius: 12rpx;
		border: 2rpx solid transparent;
		transition: all 0.2s;
		
		&.active {
			background-color: #FFF5F0;
			border-color: #FF6B35;
			
			.type-name { color: #FF6B35; font-weight: bold; }
		}
		
		.type-emoji {
			font-size: 50rpx;
			margin-bottom: 10rpx;
		}
		
		.type-name {
			font-size: 24rpx;
			color: #666;
		}
	}

	.problem-section {
		background-color: #fff;
		padding-bottom: 30rpx;
		margin-bottom: 20rpx;
	}

	.problem-form {
		padding: 0 30rpx;
	}

	.form-item {
		margin-bottom: 30rpx;
		
		.form-label-row {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 15rpx;
		}
		
		.form-label {
			font-size: 28rpx;
			color: #333;
			font-weight: 500;
		}
		
		.char-count {
			font-size: 24rpx;
			color: #ccc;
		}
	}

	.form-picker {
		height: 88rpx;
		background-color: #F8F9FA;
		border-radius: 8rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 0 20rpx;
		
		.picker-text {
			font-size: 28rpx;
			color: #333;
			
			&.placeholder { color: #ccc; }
		}
	}

	.form-textarea {
		width: calc(100% - 40rpx);
		height: 200rpx;
		background-color: #F8F9FA;
		border-radius: 8rpx;
		padding: 20rpx;
		font-size: 28rpx;
		line-height: 1.6;
	}

	.upload-images {
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
		margin-top: 15rpx;
	}

	.upload-image {
		width: 130rpx;
		height: 130rpx;
		position: relative;
		
		.image {
			width: 100%;
			height: 100%;
			border-radius: 8rpx;
		}
		
		.delete-btn {
			position: absolute;
			top: -10rpx;
			right: -10rpx;
			width: 36rpx;
			height: 36rpx;
			background-color: rgba(0,0,0,0.5);
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
		}
	}

	.upload-btn {
		width: 130rpx;
		height: 130rpx;
		background-color: #F8F9FA;
		border: 2rpx dashed #ddd;
		border-radius: 8rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		
		.upload-text {
			font-size: 20rpx;
			color: #999;
			margin-top: 5rpx;
		}
	}

	.upload-tip {
		font-size: 22rpx;
		color: #999;
		margin-top: 15rpx;
		display: block;
	}



	.submit-section {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		padding: 20rpx 30rpx;
		background-color: #fff;
		box-shadow: 0 -4rpx 16rpx rgba(0,0,0,0.05);
		z-index: 99;
	}

	.submit-btn {
		height: 88rpx;
		line-height: 88rpx;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #fff;
		border-radius: 44rpx;
		font-size: 30rpx;
		border: none;
		
		&.btn-disabled {
			background: #eee;
			color: #bbb;
		}
	}

	/* Popup Styles */
	.popup-content {
		background-color: #fff;
		border-radius: 24rpx 24rpx 0 0;
		overflow: hidden;
		
		.popup-header {
			padding: 30rpx;
			display: flex;
			justify-content: space-between;
			align-items: center;
			border-bottom: 2rpx solid #F8F9FA;
			
			.popup-title { font-size: 32rpx; font-weight: bold; color: #333; }
		}
		
		.popup-body {
			max-height: 600rpx;
			padding: 0 30rpx;
			
			.type-item {
				padding: 30rpx 0;
				display: flex;
				justify-content: space-between;
				align-items: center;
				border-bottom: 2rpx solid #F8F9FA;
				
				&:last-child { border-bottom: none; }
				
				.type-text {
					font-size: 28rpx;
					color: #666;
					&.active { color: #FF6B35; font-weight: bold; }
				}
			}
		}
	}
</style>