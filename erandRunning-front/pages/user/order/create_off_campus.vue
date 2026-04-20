<template>
	<view class="container">
		<!-- 自定义导航 -->
		<view class="custom-nav" :style="{paddingTop: statusBarHeight + 'px'}">
			<view class="nav-back" @click="goBack">
				<text class="back-icon">✕</text>
			</view>
			<text class="nav-title">校外代购服务</text>
			<view class="nav-placeholder"></view>
		</view>
		<view class="form-content">

			<!-- 顶层：收货信息卡片 -->
			<view class="section-card address-box animate-fade-up" style="margin-top: 20rpx;">
				<view class="address-row" style="padding: 10rpx 0;">
					<view class="dot green"></view>
					<view class="addr-info">
						<text class="addr-label">收货信息 (必填)</text>
						<view class="contact-inputs">
							<input class="addr-input name" placeholder="联系人" v-model="contactName" />
							<input class="addr-input phone" placeholder="联系电话" v-model="contactPhone" type="number" />
						</view>
					</view>
					<text class="select-btn-sm" @click="openAddressPopup">从地址簿选 ＞</text>
				</view>
			</view>

			<!-- 1. 类目选择 -->
			<view class="section-card animate-fade-up">
				<view class="section-header">
					<text class="section-title">我想买什么？</text>
				</view>
				<view class="category-grid">
					<view 
						v-for="(item, index) in categories" 
						:key="index"
						class="category-tag"
						:class="{'active': activeCategory === index}"
						@click="selectCategory(index)"
					>
						<text class="cat-emoji">{{ item.emoji }}</text>
						<text class="cat-label">{{ item.name }}</text>
					</view>
				</view>
				<!-- 件数选择 -->
				<view class="qty-section" style="margin-top: 32rpx; border-top: 2rpx solid #F1F5F9; padding-top: 32rpx; display: flex; justify-content: space-between; align-items: center;">
					<view class="qty-label" style="font-size: 28rpx; font-weight: 700; color: #1E293B;">购买件数</view>
					<view class="qty-input-box" style="display: flex; align-items: center; background: #F8FAFC; border-radius: 40rpx; padding: 4rpx 20rpx;">
						<text @click="decreaseQty" style="padding: 10rpx 20rpx; color: #4F46E5; font-size: 36rpx; font-weight: bold;">-</text>
						<input type="number" v-model="qty" @input="calculateFee" style="width: 80rpx; text-align: center; font-size: 28rpx; color: #1E293B; font-weight: bold;" />
						<text @click="increaseQty" style="padding: 10rpx 20rpx; color: #4F46E5; font-size: 36rpx; font-weight: bold;">+</text>
					</view>
				</view>
			</view>

			<!-- 2. 需求描述 -->
			<view class="section-card animate-fade-up" style="animation-delay: 0.1s">
				<view class="section-header">
					<text class="section-title">具体要求</text>
					<text class="section-sub">越详细越好</text>
				</view>
				<textarea 
					class="demand-textarea" 
					placeholder="详细说明代购需求，如：奶茶、零食等"
					v-model="orderInfo.remark"
					placeholder-class="placeholder-style"
				></textarea>
				<!-- 图片上传 -->
				<view class="image-uploader">
					<view class="upload-box" @click="chooseImage" v-if="uploadedImages.length < 3">
						<text class="upload-icon">+</text>
						<text class="upload-hint">添加图片</text>
					</view>
					<view v-for="(img, idx) in uploadedImages" :key="idx" class="img-preview">
						<image :src="getImageUrl(img)" mode="aspectFill" @click="previewImage(idx)"></image>
						<view class="del-btn" @click.stop="deleteImage(idx)">✕</view>
					</view>
				</view>
			</view>

			<!-- 3. 地点设置 -->
			<view class="section-card address-box animate-fade-up" style="animation-delay: 0.2s">
				<view class="address-row">
					<view class="dot orange"></view>
					<view class="addr-info">
						<text class="addr-label">购买地点</text>
						<input class="addr-input" placeholder="输入店名(选填)" v-model="pickupAddress" placeholder-class="placeholder-style" />
					</view>
				</view>
				<view class="addr-divider"></view>
				<view class="address-row">
					<view class="dot blue"></view>
					<view class="addr-info">
						<text class="addr-label">送达地址 (必填)</text>
						<input class="addr-input" placeholder="输入详细地址" v-model="deliveryAddress" placeholder-class="placeholder-style" />
					</view>
				</view>
			</view>

			<!-- 4. 附加项 -->
			<view class="section-card animate-fade-up" style="animation-delay: 0.3s">
				<view class="setting-row">
					<view class="setting-label">
						<text class="s-icon">⏱️</text>
						<text>期望时间</text>
					</view>
					<picker mode="time" @change="onTimeChange">
						<view class="setting-value">{{ deliveryTime || '尽快送达' }} <text class="arrow">＞</text></view>
					</picker>
				</view>
			</view>

			<view class="tip-box animate-fade-up" style="animation-delay: 0.4s">
				💡 服务说明：校外代购服务费包含基础配送费（¥5起）。商品本身的金额将在到货后通过“线下支付”或“订单补差价”给骑手，请知悉。
			</view>
		</view>

		<!-- 底部结算栏 -->
		<view class="bottom-bar">
			<view class="price-side">
				<view class="price-row">
					<text class="currency">¥</text>
					<text class="price">{{ finalPrice.toFixed(2) }}</text>
				</view>
				<text class="price-desc">预估配送服务费</text>
			</view>
			<button class="submit-btn" @click="submitOrder" :loading="isSubmitting">提交代购需求</button>
		</view>
	</view>
</template>

<script>
	import orderApi from '@/api/order.js'
	import commonApi from '@/api/common.js'
	import couponApi from '@/api/coupon.js'
	import addressApi from '@/api/address.js'
	import config from '@/utils/config.js'

	export default {
		data() {
			return {
				statusBarHeight: 20,
				activeCategory: 0,
				categories: [
					{ name: '快餐宵夜', emoji: '🍱' },
					{ name: '急用药品', emoji: '💊' },
					{ name: '超市代买', emoji: '🛒' },
					{ name: '万能需求', emoji: '✨' }
				],
				orderInfo: {
					remark: ''
				},
				uploadedImages: [],
				pickupAddress: '',
				deliveryAddress: '',
				deliveryTime: '',
				qty: 1,
				fee: 5,
				finalPrice: 5,
				couponList: [],
				selectedCoupon: null,
				showCouponPopup: false,
				contactName: '',
				contactPhone: '',
				addressList: [],
				isSubmitting: false
			}
		},
		computed: {
			couponText() {
				return this.selectedCoupon ? `已减${this.selectedCoupon.amount}元` : '暂无可用';
			}
		},
		onLoad() {
			this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight || 20;
			this.loadCoupons();
			this.fetchAddresses();
		},
		onShow() {
			uni.$once('selectAddress', (addr) => {
				this.selectAddress(addr);
			});
			this.calculateFee();
		},
		methods: {
			goBack() { uni.navigateBack(); },
			getImageUrl(url) { return url.startsWith('http') ? url : config.baseUrl + url; },
			selectCategory(index) { this.activeCategory = index; },
			
			chooseImage() {
				uni.chooseImage({
					count: 3 - this.uploadedImages.length,
					sizeType: ['compressed'],
					success: (res) => {
						uni.showLoading({ title: '加速中...' });
						const uploads = res.tempFilePaths.map(path => commonApi.upload(path));
						Promise.all(uploads).then(urls => {
							this.uploadedImages = [...this.uploadedImages, ...urls];
							uni.hideLoading();
						}).catch(() => uni.hideLoading());
					}
				});
			},
			previewImage(idx) {
				uni.previewImage({ urls: this.uploadedImages.map(img => this.getImageUrl(img)), current: idx });
			},
			deleteImage(idx) { this.uploadedImages.splice(idx, 1); },
			onTimeChange(e) { this.deliveryTime = e.detail.value; },
			increaseQty() { this.qty++; this.calculateFee(); },
			decreaseQty() { if(this.qty > 1) { this.qty--; this.calculateFee(); } },
			
			calculateFee() {
				orderApi.estimate({
					serviceType: 3,
					qty: parseInt(this.qty) || 1
				}).then(res => {
					this.fee = res.total_fee;
					this.finalPrice = this.selectedCoupon ? Math.max(0, this.fee - this.selectedCoupon.amount) : this.fee;
				});
			},
			
			fetchAddresses() {
				addressApi.getList().then(res => {
					this.addressList = res || [];
					if (this.addressList.length > 0) {
						this.selectAddress(this.addressList[0]);
					}
				}).catch(err => {
					console.error('Fetch address error:', err);
				});
			},
			openAddressPopup() {
				uni.navigateTo({
					url: '/pages/user/profile/address?select=true'
				});
			},
			selectAddress(addr) {
				this.contactName = addr.name || addr.contactName;
				this.contactPhone = addr.phone || addr.contactPhone;
				this.deliveryAddress = (addr.fullRegion || addr.addressName || '') + (addr.detail || addr.detailAddress || '');
			},
			
			loadCoupons() {
				couponApi.getMyCoupons().then(res => {
					this.couponList = res || [];
				});
			},
			
			submitOrder() {
				if (!this.orderInfo.remark) return uni.showToast({ title: '输入点内容吧', icon: 'none' });
				if (!this.deliveryAddress) return uni.showToast({ title: '还没填送到哪呢', icon: 'none' });

				this.isSubmitting = true;
				const data = {
					serviceType: 3,
					pickupAddressJson: JSON.stringify({ 
						addressName: this.pickupAddress || '由骑手根据需求寻找',
						detailAddress: ''
					}),
					deliveryAddressJson: JSON.stringify({ 
						addressName: this.deliveryAddress,
						detailAddress: ''
					}),
					remark: `【联系人: ${this.contactName} 电话: ${this.contactPhone}】` + `【${this.categories[this.activeCategory].name}】${this.orderInfo.remark}`,
					totalAmount: this.finalPrice,
					qty: parseInt(this.qty) || 1,
					weight: 1.0,
					images: JSON.stringify(this.uploadedImages),
					couponId: this.selectedCoupon ? this.selectedCoupon.id : null,
					startTime: this.deliveryTime ? `${new Date().toISOString().split('T')[0]}T${this.deliveryTime}:00` : null
				};
				
				orderApi.create(data).then(res => {
					this.isSubmitting = false;
					uni.showToast({ title: '需求已发布', icon: 'success' });
					setTimeout(() => {
						const orderId = res.orderId || res.id || res.data?.id || res;
						uni.redirectTo({ url: `/pages/user/payment/pay?id=${orderId}` });
					}, 1500);
				}).catch(() => {
					this.isSubmitting = false;
				});
			}
		}
	}
</script>

<style lang="scss" scoped>
.container {
	min-height: 100vh;
	background-color: #F8FAFC;
	padding-bottom: 150rpx;
}

.custom-nav {
	background-color: #FFF;
	display: flex;
	align-items: center;
	padding: 0 32rpx 20rpx;
	position: sticky;
	top: 0;
	z-index: 100;
	
	.nav-back {
		width: 64rpx;
		height: 64rpx;
		background: #F1F5F9;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 28rpx;
		color: #475569;
	}
	
	.nav-title {
		flex: 1;
		text-align: center;
		font-size: 32rpx;
		font-weight: 800;
		color: #1E293B;
	}
	.nav-placeholder { width: 64rpx; }
}

.section-card {
	margin: 0 32rpx 32rpx;
	background: #FFF;
	border-radius: 28rpx;
	padding: 36rpx;
	box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.02);
}

.section-header {
	display: flex;
	align-items: baseline;
	margin-bottom: 32rpx;
	.section-title { font-size: 32rpx; font-weight: 700; color: #1E293B; }
	.section-sub { font-size: 24rpx; color: #94A3B8; margin-left: 12rpx; }
}

.category-grid {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;
}

.category-tag {
	padding: 16rpx 28rpx;
	background: #F1F5F9;
	border-radius: 40rpx;
	display: flex;
	align-items: center;
	border: 2rpx solid transparent;
	transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
	
	.cat-emoji { font-size: 32rpx; margin-right: 8rpx; }
	.cat-label { font-size: 26rpx; color: #475569; }
	
	&.active {
		background: #E0E7FF;
		border-color: #4F46E5;
		.cat-label { color: #4338CA; font-weight: 700; }
	}
}

.demand-textarea {
	width: 100%;
	height: 220rpx;
	background: #F8FAFC;
	border-radius: 20rpx;
	padding: 24rpx;
	box-sizing: border-box;
	font-size: 28rpx;
	color: #1E293B;
}

.placeholder-style { color: #CBD5E1; }

.image-uploader {
	display: flex;
	gap: 20rpx;
	margin-top: 32rpx;
	
	.upload-box {
		width: 150rpx;
		height: 150rpx;
		background: #F8FAFC;
		border: 2rpx dashed #E2E8F0;
		border-radius: 16rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		.upload-icon { font-size: 44rpx; color: #94A3B8; margin-bottom: 4rpx; }
		.upload-hint { font-size: 20rpx; color: #94A3B8; }
	}
	
	.img-preview {
		width: 150rpx;
		height: 150rpx;
		position: relative;
		image { width: 100%; height: 100%; border-radius: 16rpx; }
		.del-btn {
			position: absolute;
			top: -12rpx;
			right: -12rpx;
			width: 36rpx;
			height: 36rpx;
			background: #EF4444;
			color: #FFF;
			border-radius: 50%;
			font-size: 20rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			border: 4rpx solid #FFF;
		}
	}
}

.address-box {
	.address-row {
		display: flex;
		align-items: center;
		padding: 12rpx 0;
		.dot {
			width: 14rpx;
			height: 14rpx;
			border-radius: 50%;
			margin-right: 32rpx;
			&.orange { background: #F59E0B; box-shadow: 0 0 10rpx rgba(245,158,11,0.4); }
			&.green { background: #10B981; box-shadow: 0 0 10rpx rgba(16,185,129,0.4); }
			&.blue { background: #3B82F6; box-shadow: 0 0 10rpx rgba(59,130,246,0.4); }
		}
		
		.addr-info {
			flex: 1;
			.addr-label { font-size: 22rpx; color: #94A3B8; display: block; margin-bottom: 6rpx; }
			.addr-input { font-size: 28rpx; color: #1E293B; height: 44rpx; }
		}
	}
	.addr-divider {
		height: 2rpx;
		background: #F1F5F9;
		margin: 12rpx 0 12rpx 46rpx;
	}
}

.select-btn-sm { font-size: 22rpx; color: #4F46E5; font-weight: 500; }
.contact-inputs { 
	margin-top: 8rpx; 
	display: flex;
	gap: 16rpx;
}

.setting-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 24rpx 0;
	.setting-label {
		display: flex;
		align-items: center;
		font-size: 28rpx;
		color: #475569;
		.s-icon { font-size: 34rpx; margin-right: 16rpx; }
	}
	.setting-value {
		font-size: 26rpx; color: #94A3B8;
		.arrow { margin-left: 8rpx; }
	}
}

.tip-box {
	padding: 0 40rpx;
	font-size: 22rpx;
	color: #94A3B8;
	line-height: 1.6;
}

.bottom-bar {
	position: fixed;
	bottom: 0; left: 0; right: 0;
	background: #FFF;
	padding: 32rpx 40rpx calc(32rpx + env(safe-area-inset-bottom));
	display: flex;
	align-items: center;
	box-shadow: 0 -10rpx 40rpx rgba(0,0,0,0.04);
	z-index: 1000;
	
	.price-side {
		flex: 1;
		.price-row {
			display: flex;
			align-items: baseline;
			.currency { font-size: 28rpx; color: #EF4444; font-weight: 700; }
			.price { font-size: 52rpx; color: #EF4444; font-weight: 900; line-height: 1; margin: 0 4rpx; }
		}
		.price-desc { font-size: 20rpx; color: #94A3B8; margin-top: 8rpx; display: block; }
	}
	
	.submit-btn {
		width: 340rpx;
		height: 100rpx;
		line-height: 100rpx;
		background: linear-gradient(135deg, #4F46E5 0%, #3B82F6 100%);
		color: #FFF;
		border-radius: 50rpx;
		font-size: 30rpx;
		font-weight: 700;
		border: none;
		box-shadow: 0 12rpx 24rpx rgba(79, 70, 229, 0.25);
	}
}

.animate-fade-up {
	animation: fade-up 0.4s ease-out forwards;
}
@keyframes fade-up {
	from { opacity: 0; transform: translateY(20rpx); }
	to { opacity: 1; transform: translateY(0); }
}
</style>