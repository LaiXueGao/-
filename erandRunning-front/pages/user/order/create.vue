<template>
	<view class="container">

		<!-- 收件信息 (置于首位) -->
		<view class="address-box-wrap card-style">
			<!-- 收件信息行 -->
			<view class="addr2-row" style="padding: 4rpx 0;">
				<view class="dot2 green"></view>
				<view class="addr2-info">
					<text class="addr2-label">收货信息 (必填)</text>
					<view class="ci-flex">
						<input class="addr2-input" placeholder="联系人" v-model="deliveryContact" />
						<input class="addr2-input" placeholder="联系电话" v-model="deliveryPhone" type="number" />
					</view>
				</view>
				<text class="addr2-btn" @click="openDeliveryAddressPopup">从地址簿选 ＞</text>
			</view>
		</view>

		

		<!-- 备注输入 -->
		<view class="input-section">
			<view class="input-wrapper">
				<text class="input-icon">📝</text>
				<input 
					type="text" 
					class="note-input" 
					placeholder="请输入取件备注信息" 
					v-model="orderInfo.remark"
					placeholder-class="input-placeholder"
				/>
			</view>
		</view>

		<!-- 图片上传区域 -->
		<view class="upload-section card-style">
			<view class="section-title">
				<text class="title-icon">📷</text>
				<text class="title-text">上传图片</text>
				<text class="title-badge">{{ uploadedImages.length }}/9</text>
			</view>
			<view class="image-uploader">
				<view class="upload-btn" @tap="chooseImage" v-if="uploadedImages.length < 9">
					<text class="plus-icon">+</text>
					<text class="upload-text">添加图片</text>
				</view>
				<view 
					v-for="(image, index) in uploadedImages" 
					:key="index" 
					class="uploaded-image"
					@longpress="deleteImage(index)"
				>
					<image :src="getImageUrl(image)" mode="aspectFill" @tap="previewImage(index)"></image>
					<view class="image-delete-mask" @tap.stop="deleteImage(index)">
						<text class="delete-icon">🗑️</text>
					</view>
				</view>
			</view>
			<text class="upload-tip">💡 长按图片可删除，最多上传9张</text>
		</view>

		<!-- 实际取送地址 -->
		<view class="address-box-wrap card-style">
			<!-- 取件地址行 -->
			<view class="addr2-row">
				<view class="dot2 orange"></view>
				<view class="addr2-info">
					<text class="addr2-label">取件地址 (必填)</text>
					<input class="addr2-input full" placeholder="请输入取件地址" v-model="pickupAddress" />
					<view class="ci-flex" style="margin-top: 10rpx;">
						<input class="addr2-input" placeholder="取件联系人" v-model="pickupContact" />
						<input class="addr2-input" placeholder="取件电话" v-model="pickupPhone" type="number" />
					</view>
				</view>
			</view>

			<view class="addr2-divider"></view>

			<!-- 送达地址行 -->
			<view class="addr2-row">
				<view class="dot2 blue"></view>
				<view class="addr2-info">
					<text class="addr2-label">送达地址 (必填)</text>
					<input class="addr2-input full" placeholder="请输入送达详细地址" v-model="deliveryAddress" />
				</view>
			</view>
		</view>

		<!-- 其他设置项 -->
		<view class="setting-section card-style">
			<!-- 出发时间 -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">⏰</text>
					<text class="setting-label">送达时间</text>
				</view>
				<picker mode="multiSelector" :value="timePickerValue" :range="timePickerRange" @change="onTimeChange">
					<view class="setting-value">
						<text :class="{'placeholder': !startTime}">{{ startTime || '请选择' }}</text>
						<text class="setting-arrow">＞</text>
					</view>
				</picker>
			</view>

			<!-- 物品重量 -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">⚖️</text>
					<text class="setting-label">物品重量</text>
				</view>
				<view class="setting-value">
					<input 
						class="weight-input" 
						type="digit" 
						placeholder="请输入" 
						v-model="weight"
						@input="onWeightInput"
						placeholder-class="placeholder"
					/>
					<text class="weight-unit">kg</text>
				</view>
			</view>

			<!-- 物品件数 -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">📦</text>
					<text class="setting-label">物品件数</text>
				</view>
				<view class="setting-value">
					<input 
						class="weight-input" 
						type="number" 
						placeholder="请输入" 
						v-model="qty"
						@input="calculateFee"
						placeholder-class="placeholder"
					/>
					<text class="weight-unit">件</text>
				</view>
			</view>



			<!-- 订单自动取消 -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">⏱️</text>
					<text class="setting-label">自动取消</text>
				</view>
				<picker mode="selector" :value="autoCancelIndex" :range="autoCancelOptions" @change="onAutoCancelChange">
					<view class="setting-value">
						<text>{{ autoCancelText }}</text>
						<text class="setting-arrow">＞</text>
					</view>
				</picker>
			</view>



			<!-- 费用 -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">💰</text>
					<text class="setting-label">配送费用</text>
				</view>
				<view class="setting-value">
					<text class="fee-text">¥{{ fee !== undefined ? fee.toFixed(2) : '计算中' }}</text>
				</view>
			</view>
		</view>

		<!-- 底部支付栏 -->
		<view class="bottom-bar">
			<view class="price-info">
				<text class="price-label">实付款</text>
				<text class="price-value">¥{{ finalPrice.toFixed(2) }}</text>
			</view>
			<button class="pay-button" @click="submitOrder">
				<text class="button-text">立即下单</text>
			</button>
		</view>



	</view>
</template>

<script>
	import orderApi from '@/api/order.js'
	import commonApi from '@/api/common.js'
	import addressApi from '@/api/address.js'
	import config from '@/utils/config.js'

	export default {
		data() {
			return {
				orderInfo: {
					remark: '',
					serviceType: 1
				},
				uploadedImages: [],
				pickupAddress: '',
				deliveryAddress: '',
				pickupAddressDetail: '',
				deliveryAddressDetail: '',
				pickupLatitude: 0,
				pickupLongitude: 0,
				deliveryLatitude: 0,
				deliveryLongitude: 0,
				pickupContact: '',
				pickupPhone: '',
				deliveryContact: '',
				deliveryPhone: '',
				startTime: '',
				timePickerValue: [0, 0, 0],
				timePickerRange: [[], [], []],
				weight: '1',
				qty: 1,
				genderLimit: '',
				genderIndex: 0,
				genderOptions: ['不限性别', '仅限男生', '仅限女生'],
				autoCancelTime: 1,
				autoCancelIndex: 0,
				autoCancelOptions: ['出发前30分钟未接单', '出发前1小时未接单', '出发前2小时未接单', '出发前3小时未接单'],
				fee: 0,
				finalPrice: 0,
				addressList: []
			}
		},
		computed: {
			autoCancelText() {
				return this.autoCancelOptions[this.autoCancelIndex] || '请选择';
			}
		},
		onLoad(options) {
			this.initTimePickerRange();
			this.genderLimit = this.genderOptions[0];
			this.fetchAddresses();

			if (options && options.type) {
				const typeMap = { 'pickup': 1, 'delivery': 2, 'express': 6, 'general': 1 };
				this.orderInfo.serviceType = typeMap[options.type] || 1;
				const titleMap = { 'pickup': '帮忙取服务', 'delivery': '帮忙送服务', 'express': '驿站代取' };
				if (titleMap[options.type]) {
					uni.setNavigationBarTitle({ title: titleMap[options.type] });
				}
			}
            if (options.pickup) this.pickupAddress = decodeURIComponent(options.pickup);
            if (options.delivery) this.deliveryAddress = decodeURIComponent(options.delivery);
            if (options.phone) {
                this.pickupPhone = decodeURIComponent(options.phone); 
                this.deliveryPhone = decodeURIComponent(options.phone);
            }
            if (options.name) {
                this.pickupContact = decodeURIComponent(options.name);
                this.deliveryContact = decodeURIComponent(options.name);
            }
            if (options.remark) this.orderInfo.remark = decodeURIComponent(options.remark);
		},
		onShow() {
			uni.$once('selectAddress', (addr) => {
				this.pickDeliveryAddr(addr);
			});
		},
		methods: {
			getImageUrl(url) {
                if (!url) return '';
                if (url.startsWith('http')) return url;
                return config.baseUrl + url;
            },
			fetchAddresses() {
				addressApi.getList().then(res => { this.addressList = res || []; });
			},
			openDeliveryAddressPopup() {
				uni.navigateTo({
					url: '/pages/user/profile/address?select=true'
				});
			},
			pickDeliveryAddr(addr) {
				this.deliveryContact = addr.name || addr.contactName;
				this.deliveryPhone = addr.phone || addr.contactPhone;
				this.deliveryAddress = (addr.fullRegion || addr.addressName || '') + (addr.detail || addr.detailAddress || '');
				uni.showToast({ title: '已导入联系信息', icon: 'none' });
			},
			initTimePickerRange() {
				const now = new Date();
				const months = []; const days = []; const hours = []; const minutes = [];
				for (let i = now.getMonth() + 1; i <= 12; i++) months.push(i + '月');
				for (let i = 1; i <= 31; i++) days.push(i + '日');
				for (let i = 0; i < 24; i++) hours.push(i.toString().padStart(2, '0'));
				for (let i = 0; i < 60; i += 5) minutes.push(i.toString().padStart(2, '0') + '分');
				this.timePickerRange = [months, days, hours, minutes];
				const currentDay = now.getDate() - 1;
				const nextHour = (now.getHours() + 1) % 24;
				const currentMinute = Math.ceil(now.getMinutes() / 5);
				this.timePickerValue = [0, currentDay, nextHour, currentMinute];
				
				// 给时间赋默认初始值，避免显示空白的“请选择”
				if (!this.startTime) {
					this.startTime = '立即配送';
				}
			},
			onTimeChange(e) {
				const val = e.detail.value; this.timePickerValue = val;
				const month = this.timePickerRange[0][val[0]];
				const day = this.timePickerRange[1][val[1]];
				const hour = this.timePickerRange[2][val[2]];
				const minute = this.timePickerRange[3][val[3]];
				this.startTime = `${month}${day} ${hour}:${minute.replace('分', '')}`;
			},
			onWeightInput(e) {
				let value = e.detail.value.replace(/[^\d.]/g, '');
				const parts = value.split('.');
				if (parts.length > 2) value = parts[0] + '.' + parts.slice(1).join('');
				if (parts.length === 2 && parts[1].length > 2) value = parts[0] + '.' + parts[1].substring(0, 2);
				if (parseFloat(value) > 100) value = '100';
				this.weight = value; this.calculateFee();
			},
			onGenderChange(e) {
				this.genderIndex = e.detail.value;
				this.genderLimit = this.genderOptions[this.genderIndex];
			},
			onAutoCancelChange(e) {
				this.autoCancelIndex = e.detail.value;
				const option = this.autoCancelOptions[this.autoCancelIndex];
				if (option.includes('30分钟')) this.autoCancelTime = 0.5;
				else if (option.includes('1小时')) this.autoCancelTime = 1;
				else if (option.includes('2小时')) this.autoCancelTime = 2;
				else if (option.includes('3小时')) this.autoCancelTime = 3;
			},

			chooseImage() {
				uni.chooseImage({
					count: 9 - this.uploadedImages.length,
					sizeType: ['compressed'], sourceType: ['album', 'camera'],
					success: (res) => {
						uni.showLoading({ title: '上传中...' });
						let promiseArr = res.tempFilePaths.map(path => commonApi.upload(path));
						Promise.all(promiseArr).then(urls => {
							uni.hideLoading(); this.uploadedImages = [...this.uploadedImages, ...urls];
						}).catch(() => uni.hideLoading());
					}
				});
			},
			deleteImage(index) {
				uni.showModal({
					title: '提示', content: '确定要删除这张图片吗？',
					success: (res) => { if (res.confirm) this.uploadedImages.splice(index, 1); }
				});
			},
			previewImage(index) {
				const urls = this.uploadedImages.map(img => this.getImageUrl(img));
				uni.previewImage({ current: index, urls });
			},
			calculateFee() {
				if (!this.weight && !this.qty) return;
				orderApi.estimate({
					serviceType: this.orderInfo.serviceType,
					weight: parseFloat(this.weight) || 0,
					qty: parseInt(this.qty) || 1
				}).then(res => {
					this.fee = res.total_fee;
					this.calculateFinalPrice();
				});
			},
			calculateFinalPrice() {
				let price = this.fee || 0;
				if (this.selectedCoupon && this.selectedCoupon.available) price = Math.max(0, price - this.selectedCoupon.amount);
				this.finalPrice = price;
			},
			submitOrder() {
				// 既然 UI 已增加输入框，恢复完整的必填校验
				if (!this.pickupAddress || !this.pickupContact || !this.pickupPhone || !this.deliveryAddress || !this.deliveryContact || !this.deliveryPhone) {
					uni.showToast({ title: '请填写完整取送地址和联系信息', icon: 'none' }); return;
				}
				uni.showLoading({ title: '提交中...' });
				const orderData = {
					serviceType: this.orderInfo.serviceType,
					pickupAddressJson: JSON.stringify({ addressName: this.pickupAddress, detailAddress: this.pickupAddressDetail, contactName: this.pickupContact, contactPhone: this.pickupPhone }),
					deliveryAddressJson: JSON.stringify({ addressName: this.deliveryAddress, detailAddress: this.deliveryAddressDetail, contactName: this.deliveryContact, contactPhone: this.deliveryPhone }),
					remark: this.orderInfo.remark, 
					weight: parseFloat(this.weight) || 0,
					qty: parseInt(this.qty) || 1,
					startTime: this.startTime ? this.formatStartTime(this.startTime) : this.getDefaultTimeFormatted(),
					genderLimit: this.genderIndex,
					images: JSON.stringify(this.uploadedImages), 
					totalAmount: this.finalPrice
				};
				orderApi.create(orderData).then(res => {
					uni.hideLoading(); uni.showToast({ title: '订单提交成功', icon: 'success' });
					setTimeout(() => {
						const orderId = res.orderId || (res.data && res.data.orderId) || res.id || (res.data && res.data.id) || res;
						uni.redirectTo({
							url: `/pages/user/payment/pay?id=${orderId}`
						});
					}, 1500);
				}).catch(() => uni.hideLoading());
			},
            formatStartTime(timeStr) {
                const match = timeStr.match(/(\d+)月(\d+)日\s+(\d+):(\d+)/);
                if (!match) return this.getDefaultTimeFormatted();
                const now = new Date(); let year = now.getFullYear();
                if (parseInt(match[1]) < now.getMonth() + 1) year++;
                return `${year}-${match[1].padStart(2,'0')}-${match[2].padStart(2,'0')}T${match[3]}:${match[4]}:00`;
            },
            getDefaultTimeFormatted() {
                const now = new Date();
                return `${now.getFullYear()}-${(now.getMonth()+1).toString().padStart(2,'0')}-${now.getDate().toString().padStart(2,'0')}T${now.getHours().toString().padStart(2,'0')}:${now.getMinutes().toString().padStart(2,'0')}:00`;
            }
		}
	}
</script>

<style scoped>
	.container { padding: 16px; background: linear-gradient(180deg, #FFF5F0 0%, #F5F5F5 100%); min-height: 100vh; padding-bottom: 100px; }
	.input-section { margin-bottom: 16px; }
	.input-wrapper { display: flex; align-items: center; background: #FFFFFF; border-radius: 12px; padding: 14px 16px; box-shadow: 0 2px 12px rgba(255, 107, 53, 0.08); }
	.input-icon { font-size: 20px; margin-right: 12px; }
	.note-input { flex: 1; font-size: 15px; color: #333333; }
	.card-style { background: #FFFFFF; border-radius: 16px; padding: 18px; margin-bottom: 16px; box-shadow: 0 2px 12px rgba(255, 107, 53, 0.06); }
	.section-title { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
	.title-text { flex: 1; font-size: 16px; font-weight: 600; color: #333333; }
	.title-badge { font-size: 13px; color: #FF6B35; background: #FFF5F0; padding: 4px 10px; border-radius: 12px; }
	.image-uploader { display: flex; flex-wrap: wrap; gap: 12px; }
	.upload-btn { width: 90px; height: 90px; background: #FFF5F0; border-radius: 12px; display: flex; flex-direction: column; align-items: center; justify-content: center; border: 2px dashed rgba(255, 107, 53, 0.3); }
	.plus-icon { font-size: 32px; color: #FF6B35; }
	.upload-text { font-size: 12px; color: #FF6B35; }
	.uploaded-image { position: relative; width: 90px; height: 90px; border-radius: 12px; overflow: hidden; }
	.uploaded-image image { width: 100%; height: 100%; }
	.image-delete-mask { position: absolute; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0, 0, 0, 0.6); display: flex; align-items: center; justify-content: center; opacity: 0; transition: opacity 0.3s; }
	.uploaded-image:active .image-delete-mask { opacity: 1; }
	.address-box-wrap .addr2-row { display: flex; align-items: center; padding: 10rpx 0; }
	.dot2 { width: 14rpx; height: 14rpx; border-radius: 50%; margin-right: 20rpx; flex-shrink: 0; }
	.dot2.green { background: #10B981; }
	.dot2.blue { background: #3B82F6; }
	.dot2.orange { background: #F59E0B; }
	.addr2-info { flex: 1; }
	.addr2-label { font-size: 22rpx; color: #94A3B8; display: block; margin-bottom: 4rpx; }
	.ci-flex { display: flex; gap: 16rpx; }
	.addr2-input { font-size: 28rpx; color: #333; height: 48rpx; flex: 1; }
	.addr2-btn { font-size: 22rpx; color: #4F46E5; }
	.addr2-divider { height: 1px; background: #F1F5F9; margin: 12rpx 0 12rpx 34rpx; }
	.setting-item { display: flex; justify-content: space-between; align-items: center; padding: 16px 0; border-bottom: 1px solid #F5F5F5; }
	.setting-left { display: flex; align-items: center; }
	.setting-icon { font-size: 20px; margin-right: 8px; }
	.setting-label { font-size: 15px; color: #333333; font-weight: 500; }
	.setting-value { flex: 1; display: flex; justify-content: flex-end; align-items: center; text-align: right; font-size: 15px; color: #333; }
	.weight-input { text-align: right; font-size: 15px; margin-right: 8rpx; width: 140rpx; color: #333; }
	.weight-unit { font-size: 15px; color: #333; }
	.placeholder { color: #BBB; font-size: 15px; }
	.setting-arrow { font-size: 15px; color: #CCCCCC; margin-left: 8rpx; }
	.fee-text { color: #FF6B35; font-weight: 600; font-size: 16px; }
	.bottom-bar { position: fixed; bottom: 0; left: 0; right: 0; display: flex; align-items: center; padding: 16px 20px; background: #FFFFFF; border-top: 1px solid #F0F0F0; box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.05); z-index: 100; }
	.price-value { font-size: 26px; font-weight: 700; color: #FF6B35; }
	.pay-button { width: 140px; height: 46px; background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%); border-radius: 23px; color: #FFFFFF; font-weight: 600; margin-left: auto; }
	.popup-addr-list { background-color: #FFF; border-radius: 40rpx 40rpx 0 0; padding: 40rpx; max-height: 50vh; }
	.addr-scroll { max-height: 40vh; }
    .coupon-popup-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); z-index: 999; display: flex; align-items: flex-end; }
    .coupon-popup-content { width: 100%; background: #fff; border-radius: 24rpx 24rpx 0 0; padding: 20px; }
    .coupon-item { display: flex; padding: 16px; border: 1px solid #f0f0f0; border-radius: 8px; margin-bottom: 10px; }
    .coupon-item.selected { border-color: #FF6B35; }
    .amount-value { font-size: 24px; color: #FF6B35; font-weight: bold; }
</style>
