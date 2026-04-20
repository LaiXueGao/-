<template>
	<view class="service-container">
		<!-- 顶部导航栏 -->
		<view class="nav-bar" :style="{paddingTop: statusBarHeight + 'px'}">
			<view class="nav-left" @click="goBack">
				<view class="back-icon"></view>
			</view>
			<view class="nav-title">打印服务</view>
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


			<!-- 上传文件 -->
			<view class="section">
				<view class="section-header">
					<view class="section-title-box">
						<view class="section-indicator blue"></view>
						<text class="section-title">上传文件</text>
					</view>
				</view>
				<!-- 文件列表区域 -->
				<view class="file-list-container" v-if="fileList.length > 0">
					<view class="file-card-item" v-for="(file, index) in fileList" :key="index">
						<view class="file-card-left">
							<view class="file-type-icon">DOC</view>
							<text class="file-name-text">{{ file.name }}</text>
						</view>
						<view class="file-card-right" @click.stop="removeFile(index)">
							<view class="delete-circle">
								<text class="delete-icon">✕</text>
							</view>
						</view>
					</view>
				</view>

				<!-- 上传动作区域 -->
				<view class="upload-action-area" @click="chooseFile">
					<view class="upload-trigger">
						<text class="upload-plus">+</text>
						<text class="upload-hint">{{ uploadingStatus || (fileList.length > 0 ? '继续添加文件' : '点击上传文件') }}</text>
					</view>
				</view>
				<view class="format-tip">支持 PDF, Word, Excel, PPT 等格式</view>
			</view>

			<!-- 地点信息 -->
			<view class="section address-box animate-fade-up">
				<!-- 取件地点 -->
				<view class="address-row">
					<view class="dot orange"></view>
					<view class="addr-info">
						<text class="addr-label">去哪取件 (选填)</text>
						<input class="addr-input" v-model="pickupAddress" placeholder="请输入取件地点，例如打印店名字" />
					</view>
				</view>

				<view class="addr-divider"></view>

				<!-- 送达地址 -->
				<view class="address-row">
					<view class="dot blue"></view>
					<view class="addr-info">
						<text class="addr-label">送达地址 (必填)</text>
						<input class="addr-input" placeholder="请输入送达地址" v-model="deliveryAddress" />
					</view>
				</view>
				<view class="form-item" style="margin-top: 20rpx; border-top: 1px solid #F5F5F5; padding-top: 20rpx; display: flex; justify-content: space-between; align-items: center;">
					<view class="label" style="font-size: 15px; color: #333; font-weight: 500;">合计页数</view>
					<view class="value-box" style="display: flex; align-items: center;">
						<input type="number" v-model="qty" @input="calculateFee" placeholder="请输入总页数" style="text-align: right; font-size: 15px; margin-right: 8px;" />
						<text style="font-size: 14px; color: #666;">页</text>
					</view>
				</view>
			</view>
			
			<!-- 打印时间 -->
			<view class="section">
				<view class="section-header">
					<view class="section-title-box">
						<view class="section-indicator blue"></view>
						<text class="section-title">期望送达时间</text>
					</view>
				</view>
				<view class="time-toggle">
					<view class="toggle-item" :class="{active: timeType === 'now'}" @click="timeType = 'now'">
						<text class="toggle-text">尽快送达</text>
					</view>
					<view class="toggle-item" :class="{active: timeType === 'book'}" @click="timeType = 'book'">
						<text class="toggle-text">预约送达</text>
					</view>
				</view>
				<view class="book-time-btn" v-if="timeType === 'book'">
					<picker mode="multiSelector" :range="timeRange" :value="timeIndex" @change="onTimeChange" @columnchange="onColumnChange">
						<view class="book-time-display">
							<text class="label">配送时间:</text>
							<text class="value">{{bookingTimeText || '点击选择预约时间'}}</text>
							<uni-icons type="right" size="14" color="#FF6B35"></uni-icons>
						</view>
					</picker>
				</view>
			</view>

			<!-- 打印规格 -->
			<view class="section">
				<view class="section-header">
					<view class="section-title-box">
						<view class="section-indicator yellow"></view>
						<text class="section-title">打印规格</text>
					</view>
				</view>
				<view class="spec-grid">
					<view class="spec-card" :class="{selected: printSpec === 'bw'}" @click="printSpec = 'bw'">
						<view class="spec-icon-box">
							<text class="spec-emoji">🖨️</text>
						</view>
						<view class="spec-info">
							<text class="spec-name">黑白</text>
						</view>
						<view class="check-box" v-if="printSpec === 'bw'">
							<uni-icons type="checkmarkempty" size="12" color="#FFF"></uni-icons>
						</view>
					</view>
					<view class="spec-card" :class="{selected: printSpec === 'color'}" @click="printSpec = 'color'">
						<view class="spec-icon-box bg-rainbow">
							<text class="spec-emoji">🎨</text>
						</view>
						<view class="spec-info">
							<text class="spec-name">彩色</text>
						</view>
						<view class="check-box" v-if="printSpec === 'color'">
							<uni-icons type="checkmarkempty" size="12" color="#FFF"></uni-icons>
						</view>
					</view>
				</view>
			</view>

			<!-- 订单备注 -->
			<view class="section">
				<view class="section-header">
					<view class="section-title-box">
						<view class="section-indicator orange"></view>
						<text class="section-title">订单备注</text>
						<text class="section-title-sub">(选填)</text>
					</view>
				</view>
				<view class="remark-box">
					<textarea class="remark-input" v-model="remark" placeholder="如: 双面打印、装订等" placeholder-style="color:#BBB"></textarea>
				</view>
			</view>
		</scroll-view>

		<!-- 底部结算栏 -->
		<view class="bottom-bar">
			<view class="price-box">
				<uni-icons type="cart" size="24" color="#FF6B35" style="margin-right:12px;"></uni-icons>
				<text class="currency">¥</text>
				<text class="price-val">{{ fee.toFixed(2) }}</text>
				<text class="dot">·</text>
				<text class="price-label">预计费用</text>
			</view>
			<button class="submit-btn" :loading="isSubmitting" @click="submitOrder">提交订单</button>
		</view>
	</view>
</template>


<script>
	import orderApi from '@/api/order.js'
	import commonApi from '@/api/common.js'
	import addressApi from '@/api/address.js'

	export default {
		data() {
			return {
				statusBarHeight: 0,
				printSpec: 'bw', // bw, color
				pickupAddress: '',
				deliveryAddress: '',
				contactName: '',
				contactPhone: '',
				remark: '',
				fileList: [], // {url, name}
				uploadingStatus: '',
				qty: 1,
				fee: 3.0,
				isSubmitting: false,
				addressList: [],
				showAddressPopup: false,
				timeType: 'now', // now, book
				bookingTime: '',
				bookingTimeText: '',
				timeRange: [[], [], []],
				timeIndex: [0, 0, 0]
			}
		},
		onLoad() {
			this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight;
			this.fetchAddresses();
			this.initTimePicker();
		},
		onShow() {
			uni.$once('selectAddress', (addr) => {
				this.selectAddress(addr);
			});
			this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight;
			this.calculateFee();
		},
		watch: {
			qty() { this.calculateFee(); },
			printSpec() { this.calculateFee(); }
		},
		methods: {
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
			chooseFile() {
				const _this = this;
				// #ifdef MP-WEIXIN
				uni.chooseMessageFile({
					count: 1,
					type: 'file',
					success(res) {
						_this.uploadFile(res.tempFiles[0].path, res.tempFiles[0].name);
					}
				});
				// #endif
				
				// #ifndef MP-WEIXIN
				uni.chooseFile({
					count: 1,
					type: 'all',
					success(res) {
						_this.uploadFile(res.tempFilePaths[0], res.tempFiles[0].name);
					}
				});
				// #endif
			},
			removeFile(index) {
				this.fileList.splice(index, 1);
				uni.showToast({ title: '已移除文件', icon: 'none' });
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
			uploadFile(path, name) {
				this.uploadingStatus = '正在上传...';
				commonApi.upload(path).then(url => {
					this.fileList.push({ url, name });
					this.uploadingStatus = '';
					uni.showToast({ title: '文件上传成功', icon: 'success' });
				}).catch(err => {
					this.uploadingStatus = '';
					uni.showToast({ title: '文件上传失败', icon: 'none' });
				});
			},
			calculateFee() {
				orderApi.estimate({
					serviceType: 4,
					serviceSubtype: this.printSpec === 'bw' ? '黑白' : '彩色',
					qty: parseInt(this.qty) || 1
				}).then(res => {
					this.fee = res.total_fee;
				});
			},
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
				const hours = Array.from({length: 24}, (_, i) => i.toString().padStart(2, '0'));
				const minutes = ['00分', '15分', '30分', '45分'];
				this.timeRange = [dateList, hours, minutes];
			},
			onColumnChange(e) {
				this.timeIndex[e.detail.column] = e.detail.value;
			},
			onTimeChange(e) {
				this.timeIndex = e.detail.value;
				const day = this.timeRange[0][this.timeIndex[0]];
				const hour = this.timeRange[1][this.timeIndex[1]];
				const minute = this.timeRange[2][this.timeIndex[2]].replace('分', '');
				
				const date = new Date();
				if (day.includes('明天')) date.setDate(date.getDate() + 1);
				else if (day.includes('后天')) date.setDate(date.getDate() + 2);
				else if (!day.includes('今天')) {
					const match = day.match(/(\d+)月(\d+)日/);
					if (match) {
						date.setMonth(parseInt(match[1]) - 1);
						date.setDate(parseInt(match[2]));
					}
				}
				
				const y = date.getFullYear();
				const m = (date.getMonth() + 1).toString().padStart(2, '0');
				const d = date.getDate().toString().padStart(2, '0');
				
				this.bookingTime = `${y}-${m}-${d}T${hour.padStart(2, '0')}:${minute.padStart(2, '0')}:00`;
				this.bookingTimeText = `${day} ${hour}:${minute}`;
			},

			submitOrder() {
				if (this.fileList.length === 0) {
					uni.showToast({ title: '请先上传文件', icon: 'none' });
					return;
				}
				if (!this.pickupAddress || !this.deliveryAddress) {
					uni.showToast({ title: '请填写配送地址', icon: 'none' });
					return;
				}

				this.isSubmitting = true;
				
				const now = new Date();
				const formattedTime = now.getFullYear() + '-' + 
									 (now.getMonth() + 1).toString().padStart(2, '0') + '-' + 
									 now.getDate().toString().padStart(2, '0') + 'T' + 
									 now.getHours().toString().padStart(2, '0') + ':' + 
									 now.getMinutes().toString().padStart(2, '0') + ':00';

				const orderData = {
					serviceType: 4,
					pickupAddressJson: JSON.stringify({ addressName: this.pickupAddress }),
					deliveryAddressJson: JSON.stringify({ addressName: this.deliveryAddress }),
					serviceSubtype: this.printSpec === 'bw' ? '黑白' : '彩色',
					remark: `【联系人: ${this.contactName} 电话: ${this.contactPhone}】` + this.remark,
					images: JSON.stringify(this.fileList.map(f => f.url)),
					totalAmount: this.fee,
					qty: parseInt(this.qty) || 1,
					weight: 0.1,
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
					uni.showToast({ title: '下单失败: ' + (err.msg || '服务器错误'), icon: 'none' });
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
	background: linear-gradient(135deg, #E6F0FF 0%, #FFFFFF 100%);
	border-radius: 20px;
	padding: 24px 20px;
	display: flex;
	justify-content: space-between;
	align-items: center;
	position: relative;
	overflow: hidden;
	box-shadow: 0 4px 12px rgba(0,0,0,0.03);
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
		color: #007AFF;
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
	width: 120px;
	height: 80px;
	position: absolute;
	right: 0px;
	bottom: 10px;
	z-index: 1;
}

.section {
	background-color: #FFFFFF;
	margin: 16px;
	padding: 20px;
	border-radius: 16px;
	box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}

.section-header {
	margin-bottom: 16px;
}

.section-title-box {
	display: flex;
	align-items: center;
}

.section-indicator {
	width: 4px;
	height: 16px;
	background-color: #007AFF;
	border-radius: 2px;
	margin-right: 8px;
	
	&.red { background-color: #FF3B30; }
	&.yellow { background-color: #FFCC00; }
	&.orange { background-color: #FF6200; }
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
	border-radius: 20px 20px 0 0;
	padding: 20px;
	max-height: 50vh;
	.popup-header {
		display: flex;
		justify-content: space-between;
		font-weight: bold;
		margin-bottom: 15px;
		.close { color: #999; }
	}
	.addr-scroll { height: 400rpx; }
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

.section-title {
	font-size: 16px;
	font-weight: 700;
	color: #333;
}

.section-title-sub {
	font-size: 13px;
	color: #999;
	margin-left: 4px;
}

.file-list-container {
	margin-bottom: 12px;
}

.file-card-item {
	display: flex;
	align-items: center;
	justify-content: space-between;
	background-color: #f8faff;
	padding: 12px 16px;
	border-radius: 12px;
	border: 1px solid #e1ecff;
	margin-bottom: 10px;
}

.file-card-left {
	display: flex;
	align-items: center;
	flex: 1;
	overflow: hidden;
}

.file-type-icon {
	background-color: #007aff;
	color: #fff;
	font-size: 10px;
	font-weight: bold;
	padding: 2px 6px;
	border-radius: 4px;
	margin-right: 10px;
}

.file-name-text {
	font-size: 14px;
	color: #333;
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}

.file-card-right {
	width: 30px;
	height: 30px;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-left: 10px;
}

.delete-circle {
	width: 20px;
	height: 20px;
	background-color: #ff3b30;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.delete-icon {
	color: #fff;
	font-size: 12px;
	font-weight: bold;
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

.upload-action-area {
	background-color: #fff;
	border: 1px dashed #007aff;
	height: 50px;
	border-radius: 10px;
	display: flex;
	align-items: center;
	justify-content: center;
}

.upload-trigger {
	display: flex;
	align-items: center;
}

.upload-plus {
	font-size: 24px;
	color: #007aff;
	margin-right: 8px;
}

.upload-hint {
	font-size: 14px;
	color: #007aff;
	font-weight: 500;
}

.format-tip {
	font-size: 12px;
	color: #999;
	text-align: center;
	margin-top: 8px;
}

.spec-grid {
	display: flex;
	gap: 16px;
}

.spec-card {
	flex: 1;
	background-color: #F8F9FA;
	border-radius: 12px;
	padding: 16px;
	display: flex;
	flex-direction: column;
	align-items: center;
	position: relative;
	border: 2px solid transparent;
	transition: all 0.2s;
	
	&.selected {
		background-color: #FFF;
		border-color: #FF6B35;
		box-shadow: 0 4px 12px rgba(255,107,53,0.1);
	}
}

.spec-icon-box {
	width: 48px;
	height: 48px;
	border-radius: 50%;
	background-color: #EEE;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 12px;
	font-size: 24px;
}

.spec-info {
	text-align: center;
}

.spec-name {
	display: block;
	font-size: 15px;
	font-weight: bold;
	color: #333;
	margin-bottom: 4px;
}

.spec-price {
	font-size: 12px;
	color: #666;
}

.check-box {
	position: absolute;
	top: -8px;
	right: -8px;
	width: 20px;
	height: 20px;
	background-color: #FF6B35;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	border: 2px solid #FFF;
}

.time-toggle {
	display: flex;
	background-color: #F8F9FA;
	border-radius: 20px;
	padding: 4px;
	margin-top: 12px;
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
	margin-top: 12px;
	background-color: #F0F7FF;
	border-radius: 12px;
	padding: 12px 16px;
	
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

.remark-box {
	background-color: #FAFAFA;
	border-radius: 12px;
	padding: 12px;
}

.remark-input {
	width: 100%;
	height: 80px;
	font-size: 14px;
	color: #333;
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

.price-box {
	display: flex;
	align-items: baseline;
	
	.currency {
		font-size: 14px;
		color: #FF3B30;
		font-weight: bold;
		margin-right: 2px;
	}
	
	.price-val {
		font-size: 24px;
		color: #FF3B30;
		font-weight: bold;
	}
	
	.dot {
		margin: 0 8px;
		color: #DDD;
	}
	
	.price-label {
		font-size: 12px;
		color: #999;
	}
}

.submit-btn {
	width: 240rpx;
	height: 80rpx;
	line-height: 80rpx;
	background: linear-gradient(135deg, #FF6B35 0%, #FF8C51 100%);
	color: #FFFFFF;
	font-size: 15px;
	font-weight: bold;
	border-radius: 40rpx;
	margin: 0;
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
		padding: 30rpx 0;
		border-bottom: 2rpx solid #F8FAFC;
		.addr-main {
			flex: 1;
			display: flex;
			flex-direction: column;
			.addr-name { font-size: 30rpx; color: #1E293B; font-weight: bold; margin-bottom: 8rpx; }
			.addr-user { font-size: 26rpx; color: #94A3B8; }
		}
	}
}
</style>
