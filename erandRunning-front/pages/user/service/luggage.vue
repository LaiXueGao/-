<template>
	<view class="service-container">
		<!-- 顶部导航栏 -->
		<view class="nav-bar" :style="{paddingTop: statusBarHeight + 'px'}">
			<view class="nav-left" @click="goBack">
				<view class="back-icon"></view>
			</view>
			<view class="nav-title">行李代搬</view>
			<view class="nav-right"></view>
		</view>

		<scroll-view class="scroll-body" scroll-y="true">
			<!-- 收件信息置顶 -->
			<view class="section address-box animate-fade-up">
				<view class="address-row" style="padding: 4rpx 0;">
					<view class="dot green"></view>
					<view class="addr-info">
						<text class="addr-label">收货信息 (必填)</text>
						<view class="contact-inputs">
							<input class="addr-input" placeholder="联系人" v-model="contactName" />
							<input class="addr-input" placeholder="联系电话" v-model="contactPhone" type="number" />
						</view>
					</view>
					<text class="select-btn-sm" @click="openAddressPopup">从地址簿选 ＞</text>
				</view>
			</view>


			<!-- 选择搬运类型 -->
			<view class="section no-padding-bottom">
				<view class="section-header">
					<view class="section-title-box">
						<view class="section-indicator orange"></view>
						<text class="section-title">选择搬运类型</text>
					</view>
				</view>
				<view class="type-grid">
					<view class="type-item" :class="{selected: moveType === 'small'}" @click="moveType = 'small'">
						<view class="type-icon-box">
							<text class="type-emoji">📦</text>
						</view>
						<text class="type-name">小件搬运</text>
						<view class="selected-dot" v-if="moveType === 'small'"></view>
					</view>
					<view class="type-item" :class="{selected: moveType === 'big'}" @click="moveType = 'big'">
						<view class="type-icon-box">
							<text class="type-emoji">🧳</text>
						</view>
						<text class="type-name">大件搬运</text>
						<view class="selected-dot" v-if="moveType === 'big'"></view>
					</view>
				</view>
				<view class="form-item" style="margin-top: 20rpx; border-top: 1px solid #F5F5F5; padding-top: 20rpx; display: flex; justify-content: space-between; align-items: center;">
					<view class="label" style="font-size: 15px; color: #333; font-weight: 500;">搬运件数</view>
					<view class="value-box" style="display: flex; align-items: center;">
						<input type="number" v-model="qty" @input="calculateFee" placeholder="请输入件数" style="text-align: right; font-size: 15px; margin-right: 8px;" />
						<text style="font-size: 14px; color: #666;">件</text>
					</view>
				</view>
			</view>

			<!-- 地点信息 -->
			<view class="section address-box animate-fade-up">
				<view class="address-row">
					<view class="dot orange"></view>
					<view class="addr-info">
						<text class="addr-label">取件地点 (必填)</text>
						<input class="addr-input" v-model="pickupAddress" placeholder="请输入取件地点" />
					</view>
				</view>
				<view class="addr-divider"></view>
				<view class="address-row">
					<view class="dot blue"></view>
					<view class="addr-info">
						<text class="addr-label">送达地点 (必填)</text>
						<input class="addr-input" placeholder="请输入送达地点" v-model="deliveryAddress" />
					</view>
				</view>
			</view>

			<!-- 取件时间等其他信息 -->
			<view class="section">
				<!-- 取件时间 -->
				<view class="section-title-box" style="margin-top: 24px; margin-bottom: 12px;">
					<view class="section-indicator blue" style="width: 4px; height: 16px; background-color: #007AFF; border-radius: 2px; margin-right: 8px;"></view>
					<text class="section-title" style="font-size: 16px; font-weight: 700; color: #333;">取件时间</text>
				</view>
				<view class="time-toggle">
					<view class="toggle-item" :class="{active: timeType === 'now'}" @click="timeType = 'now'">
						<text class="toggle-text">现在取件</text>
					</view>
					<view class="toggle-item" :class="{active: timeType === 'book'}" @click="timeType = 'book'">
						<text class="toggle-text">预约时间</text>
					</view>
				</view>
				<view class="book-time-btn" v-if="timeType === 'book'">
					<picker mode="multiSelector" :range="timeRange" :value="timeIndex" @change="onTimeChange" @columnchange="onColumnChange">
						<view class="book-time-display">
							<text class="label">选择时间:</text>
							<text class="value">{{bookingTimeText || '点击选择预约时间'}}</text>
							<uni-icons type="right" size="14" color="#FF6B35"></uni-icons>
						</view>
					</picker>
				</view>

				<view class="add-remark" @click="showRemarkPopup">
					<text class="plus-icon-small">+</text>
					<text class="remark-text">添加备注</text>
				</view>
			</view>
		</scroll-view>

		<!-- 底部结算栏 -->
		<view class="bottom-bar">
			<view class="price-box">
				<uni-icons type="cart" size="24" color="#FF6B35" style="margin-right:12px;"></uni-icons>
				<text class="currency">¥</text>
				<text class="price-val">{{ fee.toFixed(2) }}</text>
				<text class="price-suffix">预计</text>
				<text class="price-label">预计费用</text>
			</view>
			<button class="submit-btn" :loading="isSubmitting" @click="submitOrder">立即下单</button>
		</view>


	</view>
</template>

<script>
	import orderApi from '@/api/order.js'
	import addressApi from '@/api/address.js'

	export default {
		data() {
			return {
				statusBarHeight: 0,
				moveType: 'small',
				pickupAddress: '',
				deliveryAddress: '',
				contactName: '',
				contactPhone: '',
				timeType: 'now', // now, book
				bookingTime: '',
				bookingTimeText: '',
				timeRange: [[], [], []],
				timeIndex: [0, 0, 0],
				remark: '',
				qty: 1,
				fee: 0,
				isSubmitting: false,
				addressList: [],
				showAddressPopup: false
			}
		},
		onLoad() {
			this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight;
			this.initTimePicker();
			this.fetchAddresses();
		},
		onShow() {
			uni.$once('selectAddress', (addr) => {
				this.selectAddress(addr);
			});
			this.calculateFee();
		},
		methods: {
			initTimePicker() {
				const dateList = [];
				const weeks = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
				for (let i = 0; i < 7; i++) {
					const date = new Date();
					date.setDate(date.getDate() + i);
					const m = date.getMonth() + 1;
					const d = date.getDate();
					const w = weeks[date.getDay()];
					let label = `${m}月${d}日 ${w}`;
					if (i === 0) label = `今天 (${w})`;
					if (i === 1) label = `明天 (${w})`;
					if (i === 2) label = `后天 (${w})`;
					dateList.push(label);
				}
				const hours = Array.from({length: 24}, (_, i) => i.toString().padStart(2, '0') + '点');
				const minutes = ['00分', '15分', '30分', '45分'];
				this.timeRange = [dateList, hours, minutes];
			},
			onColumnChange(e) {
				this.timeIndex[e.detail.column] = e.detail.value;
			},
			onTimeChange(e) {
				this.timeIndex = e.detail.value;
				const dayLabel = this.timeRange[0][this.timeIndex[0]];
				const hour = this.timeRange[1][this.timeIndex[1]].replace('点', '');
				const minute = this.timeRange[2][this.timeIndex[2]].replace('分', '');
				
				// 计算实际日期
				const date = new Date();
				date.setDate(date.getDate() + this.timeIndex[0]);
				
				const y = date.getFullYear();
				const m = (date.getMonth() + 1).toString().padStart(2, '0');
				const d = date.getDate().toString().padStart(2, '0');
				
				this.bookingTime = `${y}-${m}-${d}T${hour.padStart(2, '0')}:${minute.padStart(2, '0')}:00`;
				this.bookingTimeText = `${dayLabel.split(' ')[0]} ${hour}:${minute}`;
			},
			calculateFee() {
				orderApi.estimate({
					serviceType: 5,
					serviceSubtype: this.moveType === 'small' ? '小件' : '大件',
					qty: parseInt(this.qty) || 1
				}).then(res => {
					this.fee = res.total_fee;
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
				uni.showToast({ title: '已导入联系信息', icon: 'none' });
			},
			goBack() {
				const pages = getCurrentPages();
				if (pages.length > 1) {
					uni.navigateBack();
				} else {
					uni.switchTab({
						url: '/pages/index/index'
					});
				}
			},
			submitOrder() {
				if (!this.pickupAddress || !this.deliveryAddress) {
					uni.showToast({ title: '请填写搬运地址', icon: 'none' });
					return;
				}
				if (this.timeType === 'book' && !this.bookingTime) {
					uni.showToast({ title: '请选择预约时间', icon: 'none' });
					return;
				}

				this.isSubmitting = true;
				
				const now = new Date();
				const formattedTime = now.getFullYear() + '-' + 
									 (now.getMonth() + 1).toString().padStart(2, '0') + '-' + 
									 now.getDate().toString().padStart(2, '0') + 'T' + 
									 now.getHours().toString().padStart(2, '0') + ':' + 
									 now.getMinutes().toString().padStart(2, '0') + ':00';

				const typeLabel = {
					'small': '小件搬运',
					'big': '大件搬运',
					'team': '团伙搬送',
					'now': '立即取件'
				}[this.moveType];

				const orderData = {
					serviceType: 5, // 行李代搬 (Luggage)
					pickupAddressJson: JSON.stringify({ addressName: this.pickupAddress }),
					deliveryAddressJson: JSON.stringify({ addressName: this.deliveryAddress }),
					remark: `【联系人: ${this.contactName} 电话: ${this.contactPhone}】` + `[${typeLabel}] ` + (this.remark || '无备注'),
					serviceSubtype: this.moveType === 'small' ? '小件' : '大件',
					images: JSON.stringify([]), // 暂无图片
					totalAmount: this.fee,
					qty: parseInt(this.qty) || 1,
					weight: 10,
					startTime: this.timeType === 'now' ? formattedTime : this.bookingTime,
					genderLimit: 0
				};

				orderApi.create(orderData).then(res => {
					this.isSubmitting = false;
					uni.showToast({ title: '下单成功', icon: 'success' });
					setTimeout(() => {
						const orderId = res.orderId || res.id || res.data?.id || res;
						uni.redirectTo({
							url: `/pages/user/payment/pay?id=${orderId}`
						});
					}, 1500);
				}).catch(err => {
					this.isSubmitting = false;
					console.error('Order Error:', err);
					uni.showToast({ title: '下单失败', icon: 'none' });
				});
			}
		}
	}
</script>

<style lang="scss" scoped>
.service-container {
	min-height: 100vh;
	background-color: #F8F9FA;
	padding-bottom: 120rpx;
}

.nav-bar {
	display: flex;
	align-items: center;
	height: 44px;
	padding: 0 16px;
	background-color: #FFFFFF;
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

.nav-left {
	justify-content: flex-start;
}

.nav-right {
	justify-content: flex-end;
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

.scroll-body {
	height: calc(100vh - 120rpx);
}

.hero-banner {
	margin: 16px;
	background: linear-gradient(135deg, #FFF8E1 0%, #FFFFFF 100%);
	border-radius: 20px;
	padding: 24px 20px;
	display: flex;
	justify-content: space-between;
	align-items: center;
	position: relative;
	overflow: hidden;
}

.hero-content {
	z-index: 2;
}

.hero-title {
	font-size: 20px;
	font-weight: 800;
	color: #333;
	margin-bottom: 8px;
	
	.highlight {
		color: #D84315;
	}
	.dot {
		margin: 0 4px;
	}
}

.hero-sub {
	font-size: 12px;
	color: #666;
}

.hero-img {
	width: 140px;
	height: 100px;
	position: absolute;
	right: -10px;
	bottom: 0px;
	z-index: 1;
}

.section {
	background-color: #FFFFFF;
	margin: 16px;
	padding: 20px;
	border-radius: 16px;
	box-shadow: 0 2px 8px rgba(0,0,0,0.02);
	
	&.no-padding-bottom {
		padding-bottom: 0px;
	}
}

.section-indicator {
	width: 4px;
	height: 16px;
	border-radius: 2px;
	margin-right: 8px;
	&.orange { background-color: #FF6200; }
	&.blue { background-color: #007AFF; }
}

.section-title-box {
	display: flex;
	align-items: center;
}

.section-title {
	font-size: 16px;
	font-weight: 700;
	color: #333;
}

.type-grid {
	display: flex;
	justify-content: space-between;
	padding: 16px 0 24px;
}

.type-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	flex: 1;
	position: relative;
	
	&.selected {
		.type-icon-box {
			background-color: #FFF;
			border: 2px solid #FF6B35;
			box-shadow: 0 4px 12px rgba(255,107,53,0.1);
		}
		.type-name {
			color: #333;
			font-weight: bold;
		}
	}
}

.type-icon-box {
	width: 60px;
	height: 60px;
	background-color: #F8F9FA;
	border-radius: 14px;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 8px;
	border: 2px solid transparent;
	transition: all 0.2s;
	
	&.yellow { background-color: #FFFDE7; }
	&.orange { background-color: #FFF3E0; }
}

.type-emoji {
	font-size: 28px;
}

.type-name {
	font-size: 13px;
	color: #666;
	margin-bottom: 2px;
}

.type-sub {
	font-size: 10px;
	color: #999;
	text-align: center;
}

.selected-dot {
	position: absolute;
	bottom: -12px;
	width: 4px;
	height: 4px;
	background-color: #FF6B35;
	border-radius: 50%;
}

.location-box {
	background-color: #FDFDFD;
	border-radius: 12px;
	padding: 8px 0;
}

.location-item {
	display: flex;
	align-items: center;
	padding: 12px 16px;
	
	.loc-point {
		width: 8px;
		height: 8px;
		border-radius: 50%;
		margin-right: 12px;
		&.orange { background-color: #FF6B35; }
		&.blue { background-color: #007AFF; }
	}
	
	.loc-label {
		font-size: 15px;
		color: #333;
		margin-right: 16px;
		min-width: 120rpx;
	}
	
	.loc-value {
		font-size: 15px;
		color: #333;
		font-weight: bold;
		flex: 1;
	}
}

.location-divider-box {
	padding-left: 19px;
	.divider-line {
		width: 1px;
		height: 12px;
		border-left: 1px dotted #CCC;
	}
}

.add-remark {
	display: flex;
	align-items: center;
	padding: 16px;
	margin-top: 8px;
}

.plus-icon-small {
	font-size: 20px;
	color: #FF6B35;
	margin-right: 8px;
}

.remark-text {
	font-size: 15px;
	color: #FF6B35;
	font-weight: 500;
}

.bottom-bar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	height: 120rpx;
	background-color: #FFFFFF;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 0 20px;
	padding-bottom: env(safe-area-inset-bottom);
	box-shadow: 0 -4px 16px rgba(0,0,0,0.05);
	z-index: 100;
}

.contact-inputs { 
	margin-top: 8rpx; 
	display: flex;
	align-items: center;
	gap: 16rpx;
}
.addr-input { font-size: 28rpx; color: #1E293B; height: 44rpx; flex: 1; }
.addr-info { flex: 1; }
.select-btn-sm { font-size: 22rpx; color: #4F46E5; flex-shrink: 0; margin-left: auto; }
.address-row { display: flex; align-items: center; }
.dot { width: 14rpx; height: 14rpx; border-radius: 50%; margin-right: 32rpx; flex-shrink: 0; }
.dot.green { background: #10B981; }
.dot.orange { background: #F59E0B; }
.dot.blue { background: #3B82F6; }
.addr-label { font-size: 22rpx; color: #94A3B8; display: block; margin-bottom: 6rpx; }
.addr-divider { height: 2rpx; background: #F1F5F9; margin: 24rpx 0 24rpx 46rpx; }


.price-box {
	display: flex;
	align-items: baseline;
	
	.currency {
		font-size: 15px;
		color: #FF6B35;
		font-weight: bold;
		margin-right: 2px;
	}
	
	.price-val {
		font-size: 26px;
		color: #FF6B35;
		font-weight: bold;
	}
	
	.price-suffix {
		font-size: 13px;
		color: #FF6B35;
		margin-left: 2px;
		margin-right: 12px;
	}
	
	.price-label {
		font-size: 12px;
		color: #999;
	}
}

.submit-btn {
	width: 280rpx;
	height: 84rpx;
	line-height: 84rpx;
	background: linear-gradient(135deg, #FF6B35 0%, #FF8C51 100%);
	color: #FFFFFF;
	font-size: 16px;
	font-weight: bold;
	border-radius: 42rpx;
	margin: 0;
}
.time-toggle {
	display: flex;
	background-color: #F8F9FA;
	border-radius: 20px;
	padding: 4px;
	margin-bottom: 12px;
}

.toggle-item {
	flex: 1;
	height: 36px;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 20px;
	transition: all 0.2s;
	
	&.active {
		background-color: #FFFFFF;
		box-shadow: 0 4px 10px rgba(0,0,0,0.05);
		.toggle-text {
			color: #FF6B35;
			font-weight: bold;
		}
	}
}

.toggle-text {
	font-size: 14px;
	color: #666;
}

.book-time-btn {
	background-color: #F0F7FF;
	border-radius: 12px;
	padding: 12px 16px;
	margin-bottom: 16px;
	
	.book-time-display {
		display: flex;
		align-items: center;
		
		.label {
			font-size: 14px;
			color: #666;
			margin-right: 12px;
		}
		
		.value {
			flex: 1;
			font-size: 15px;
			color: #FF6B35;
			font-weight: bold;
		}
	}
}
.address-box {
	.address-row {
		display: flex;
		align-items: center;
		padding: 10rpx 0;
		.dot {
			width: 14rpx;
			height: 14rpx;
			border-radius: 50%;
			margin-right: 24rpx;
			&.green { background: #10B981; }
			&.blue { background: #3B82F6; }
		}
		
		.addr-info {
			flex: 1;
			.addr-label { font-size: 24rpx; color: #94A3B8; display: block; margin-bottom: 4rpx; }
			.contact-inputs {
				display: flex;
				.addr-input { width: 45%; }
			}
			.addr-input { font-size: 30rpx; color: #333; height: 50rpx; }
		}
		.select-btn-sm { font-size: 24rpx; color: #4F46E5; }
	}
	.addr-divider {
		height: 1px;
		background: #F1F5F9;
		margin: 16rpx 0 16rpx 40rpx;
	}
}

.popup-addr-list {
	background-color: #FFF;
	border-radius: 40rpx 40rpx 0 0;
	padding: 40rpx;
	max-height: 50vh;
	.addr-scroll { max-height: 40vh; }
	.addr-item {
		display: flex;
		align-items: center;
		padding: 15px 0;
		border-bottom: 1px solid #F8FAFC;
		.addr-main {
			flex: 1;
			display: flex;
			flex-direction: column;
			.addr-name { font-size: 15px; color: #333; font-weight: bold; margin-bottom: 4px; }
			.addr-user { font-size: 13px; color: #999; }
		}
	}
}
</style>
