Í‚<template>
	<view class="container">
		<!-- å¤‡æ³¨è¾“å…¥ -->
		<view class="input-section">
			<view class="input-wrapper">
				<text class="input-icon">ğŸ“</text>
				<input 
					type="text" 
					class="note-input" 
					placeholder="è¯·è¾“å…¥å–ä»¶å¤‡æ³¨ä¿¡æ¯ï¼ˆå¦‚å¿«é€’æŸœå·ã€ä½ç½®æè¿°ç­‰ï¼‰" 
					v-model="orderInfo.remark"
					placeholder-class="input-placeholder"
				/>
			</view>
		</view>

		<!-- å›¾ç‰‡ä¸Šä¼ åŒºåŸŸ -->
		<view class="upload-section card-style">
			<view class="section-title">
				<text class="title-icon">ğŸ“·</text>
				<text class="title-text">ä¸Šä¼ å›¾ç‰‡</text>
				<text class="title-badge">{{ uploadedImages.length }}/9</text>
			</view>
			<view class="image-uploader">
				<view class="upload-btn" @click="chooseImage" v-if="uploadedImages.length < 9">
					<text class="plus-icon">+</text>
					<text class="upload-text">æ·»åŠ å›¾ç‰‡</text>
				</view>
				<view 
					v-for="(image, index) in uploadedImages" 
					:key="index" 
					class="uploaded-image"
					@longpress="deleteImage(index)"
				>
					<image :src="getImageUrl(image)" mode="aspectFill"></image>
					<view class="image-delete-mask">
						<text class="delete-icon">ğŸ—‘ï¸</text>
					</view>
				</view>
			</view>
			<text class="upload-tip">ğŸ’¡ é•¿æŒ‰å›¾ç‰‡å¯åˆ é™¤ï¼Œæœ€å¤šä¸Šä¼ 9å¼ </text>
		</view>

		<!-- åœ°å€é€‰æ‹© (æ‰‹åŠ¨å¡«å†™ç‰ˆ) -->
		<view class="address-section card-style">
			<!-- å–ä»¶ä¿¡æ¯ -->
			<view class="address-form-item">
				<view class="address-header">
					<view class="address-tag-wrapper">
						<text class="address-tag pickup">å–</text>
						<text class="address-title">å–ä»¶ä¿¡æ¯</text>
						<text class="required-tag">*å¿…å¡«</text>
					</view>
				</view>
				<view class="form-content">
					<view class="form-row">
						<input class="custom-input" type="text" v-model="pickupAddress" placeholder="è¯·è¾“å…¥å–ä»¶åœ°å€ï¼ˆå¦‚ï¼šå°åŒº/å­¦æ ¡/å¤§å¦ï¼‰" placeholder-class="input-placeholder"/>
					</view>
					<view class="form-row">
						<input class="custom-input" type="text" v-model="pickupAddressDetail" placeholder="è¯¦ç»†åœ°å€ï¼ˆå¦‚ï¼š1å·æ¥¼101å®¤ï¼‰" placeholder-class="input-placeholder"/>
					</view>
					<view class="form-row split-row">
						<input class="custom-input name-input" type="text" v-model="pickupContact" placeholder="è”ç³»äºº" placeholder-class="input-placeholder"/>
						<input class="custom-input phone-input" type="number" v-model="pickupPhone" placeholder="è”ç³»ç”µè¯" placeholder-class="input-placeholder"/>
					</view>
				</view>
			</view>

			<view class="address-divider"></view>

			<!-- é€è´§ä¿¡æ¯ -->
			<view class="address-form-item">
				<view class="address-header">
					<view class="address-tag-wrapper">
						<text class="address-tag delivery">é€</text>
						<text class="address-title">é€è¾¾ä¿¡æ¯</text>
						<text class="required-tag">*å¿…å¡«</text>
					</view>
				</view>
				<view class="form-content">
					<view class="form-row">
						<input class="custom-input" type="text" v-model="deliveryAddress" placeholder="è¯·è¾“å…¥é€è¾¾åœ°å€ï¼ˆå¦‚ï¼šå°åŒº/å­¦æ ¡/å¤§å¦ï¼‰" placeholder-class="input-placeholder"/>
					</view>
					<view class="form-row">
						<input class="custom-input" type="text" v-model="deliveryAddressDetail" placeholder="è¯¦ç»†åœ°å€ï¼ˆå¦‚ï¼š1å·æ¥¼101å®¤ï¼‰" placeholder-class="input-placeholder"/>
					</view>
					<view class="form-row split-row">
						<input class="custom-input name-input" type="text" v-model="deliveryContact" placeholder="è”ç³»äºº" placeholder-class="input-placeholder"/>
						<input class="custom-input phone-input" type="number" v-model="deliveryPhone" placeholder="è”ç³»ç”µè¯" placeholder-class="input-placeholder"/>
					</view>
				</view>
			</view>
		</view>

		<!-- å…¶ä»–è®¾ç½®é¡¹ -->
		<view class="setting-section card-style">
			<!-- å‡ºå‘æ—¶é—´ -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">â°</text>
					<text class="setting-label">å‡ºå‘æ—¶é—´</text>
				</view>
				<picker mode="multiSelector" :value="timePickerValue" :range="timePickerRange" @change="onTimeChange">
					<view class="setting-value">
						<text :class="{'placeholder': !startTime}">{{ startTime || 'è¯·é€‰æ‹©' }}</text>
						<text class="setting-arrow">ï¼</text>
					</view>
				</picker>
			</view>

			<!-- ç‰©å“é‡é‡ -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">âš–ï¸</text>
					<text class="setting-label">ç‰©å“é‡é‡</text>
				</view>
				<view class="setting-value weight-input-wrapper">
					<input 
						class="weight-input" 
						type="digit" 
						placeholder="è¯·è¾“å…¥" 
						v-model="weight"
						@input="onWeightInput"
						placeholder-class="weight-placeholder"
					/>
					<text class="weight-unit">kg</text>
				</view>
			</view>

			<!-- æŠ¢å•é™åˆ¶ -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">ğŸ‘¥</text>
					<text class="setting-label">æŠ¢å•é™åˆ¶</text>
				</view>
				<picker mode="selector" :value="genderIndex" :range="genderOptions" @change="onGenderChange">
					<view class="setting-value">
						<text>{{ genderLimit || 'è¯·é€‰æ‹©' }}</text>
						<text class="setting-arrow">ï¼</text>
					</view>
				</picker>
			</view>

			<!-- è®¢å•è‡ªåŠ¨å–æ¶ˆ -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">â±ï¸</text>
					<text class="setting-label">è‡ªåŠ¨å–æ¶ˆ</text>
				</view>
				<picker mode="selector" :value="autoCancelIndex" :range="autoCancelOptions" @change="onAutoCancelChange">
					<view class="setting-value">
						<text>{{ autoCancelText }}</text>
						<text class="setting-arrow">ï¼</text>
					</view>
				</picker>
			</view>

			<!-- ä¼˜æƒ åˆ¸ -->
			<view class="setting-item" @click="showCouponPicker">
				<view class="setting-left">
					<text class="setting-icon">ğŸ«</text>
					<text class="setting-label">ä¼˜æƒ åˆ¸</text>
				</view>
				<view class="setting-value">
					<text :class="{'has-coupon': selectedCoupon}">{{ couponText }}</text>
					<text class="setting-arrow">ï¼</text>
				</view>
			</view>

			<!-- è´¹ç”¨ -->
			<view class="setting-item">
				<view class="setting-left">
					<text class="setting-icon">ğŸ’°</text>
					<text class="setting-label">é…é€è´¹ç”¨</text>
				</view>
				<view class="setting-value">
					<text class="fee-text">Â¥{{ fee !== undefined ? fee.toFixed(2) : 'è®¡ç®—ä¸­' }}</text>
				</view>
			</view>
		</view>

		<!-- åº•éƒ¨æ”¯ä»˜æ  -->
		<view class="bottom-bar">
			<view class="price-info">
				<text class="price-label">å®ä»˜æ¬¾</text>
				<text class="price-value">Â¥{{ finalPrice.toFixed(2) }}</text>
			</view>
			<button class="pay-button" @click="submitOrder">
				<text class="button-text">ç«‹å³ä¸‹å•</text>
			</button>
		</view>

		<!-- ä¼˜æƒ åˆ¸é€‰æ‹©å¼¹çª— -->
		<view v-if="showCouponPopup" class="coupon-popup-mask" @click="closeCouponPicker">
			<view class="coupon-popup-content" @click.stop>
				<view class="coupon-header">
					<text class="coupon-title">é€‰æ‹©ä¼˜æƒ åˆ¸</text>
					<text class="coupon-close" @click="closeCouponPicker">âœ•</text>
				</view>
				<scroll-view class="coupon-list" scroll-y>
					<view 
						v-for="(item, index) in couponList" 
						:key="index"
						class="coupon-item"
						:class="{'selected': selectedCouponIndex === index, 'disabled': !item.available}"
						@click="selectCouponItem(index)"
					>
						<view class="coupon-left">
							<view class="coupon-amount">
								<text class="amount-symbol">Â¥</text>
								<text class="amount-value">{{ item.amount }}</text>
							</view>
							<text class="coupon-condition">{{ item.condition }}</text>
						</view>
						<view class="coupon-right">
							<text class="coupon-name">{{ item.name }}</text>
							<text class="coupon-expire">{{ item.expire }}</text>
						</view>
						<view v-if="selectedCouponIndex === index" class="coupon-check">âœ“</view>
					</view>
					
					<!-- ä¸ä½¿ç”¨ä¼˜æƒ åˆ¸é€‰é¡¹ -->
					<view 
						class="coupon-item no-coupon"
						:class="{'selected': selectedCouponIndex === -1}"
						@click="selectCouponItem(-1)"
					>
						<text class="no-coupon-text">ä¸ä½¿ç”¨ä¼˜æƒ åˆ¸</text>
						<view v-if="selectedCouponIndex === -1" class="coupon-check">âœ“</view>
					</view>
				</scroll-view>
				<view class="coupon-confirm">
					<button class="confirm-coupon-btn" @click="confirmCouponSelection">ç¡®å®š</button>
				</view>
			</view>
		</view>


	</view>
</template>

<script>
	// import request from '@/utils/request.js' // ä¸å†ç›´æ¥ä½¿ç”¨
	import orderApi from '@/api/order.js'
	import commonApi from '@/api/common.js'
	import couponApi from '@/api/coupon.js'

	import config from '@/utils/config.js'

	export default {
		data() {
			return {

				// è®¢å•ä¿¡æ¯
				orderInfo: {
					remark: '',
					serviceType: 1
				},
				
				// å›¾ç‰‡ä¸Šä¼ ç›¸å…³
				uploadedImages: [],
				
				// åœ°å€ä¿¡æ¯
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
				

				
				// æ—¶é—´é€‰æ‹©å™¨
				startTime: '',
				timePickerValue: [0, 0, 0],
				timePickerRange: [[], [], []],
				
				// ç‰©å“é‡é‡ï¼ˆç”¨æˆ·è¾“å…¥ï¼Œå•ä½kgï¼‰
				weight: '',
				
				// æŠ¢å•é™åˆ¶é€‰æ‹©å™¨
				genderLimit: '',
				genderIndex: 0,
				genderOptions: ['ä¸é™æ€§åˆ«', 'ä»…é™ç”·ç”Ÿ', 'ä»…é™å¥³ç”Ÿ'],
				
				// è‡ªåŠ¨å–æ¶ˆé€‰æ‹©å™¨
				autoCancelTime: 1,
				autoCancelIndex: 0,
				autoCancelOptions: ['å‡ºå‘å‰30åˆ†é’Ÿæœªæ¥å•', 'å‡ºå‘å‰1å°æ—¶æœªæ¥å•', 'å‡ºå‘å‰2å°æ—¶æœªæ¥å•', 'å‡ºå‘å‰3å°æ—¶æœªæ¥å•'],
				
				// ä¼˜æƒ åˆ¸
				showCouponPopup: false,
				selectedCoupon: null,
				selectedCouponIndex: -1,
				tempCouponIndex: -1,
				couponList: [],
				
				// è´¹ç”¨ä¿¡æ¯
				fee: 0,
				finalPrice: 0
			}
		},
		
		computed: {

			
			// ä¼˜æƒ åˆ¸æ˜¾ç¤ºæ–‡æœ¬
			couponText() {
				if (this.selectedCoupon) {
					return `${this.selectedCoupon.name} -Â¥${this.selectedCoupon.amount}`;
				}
				return 'è¯·é€‰æ‹©';
			},
			
			// è‡ªåŠ¨å–æ¶ˆæ–‡æœ¬
			autoCancelText() {
				return this.autoCancelOptions[this.autoCancelIndex] || 'è¯·é€‰æ‹©';
			}
		},
		
		onLoad() {
			// åˆå§‹åŒ–æ—¶é—´é€‰æ‹©å™¨
			this.initTimePickerRange();
			// è®¾ç½®é»˜è®¤å€¼
			this.genderLimit = this.genderOptions[0];
			this.loadCoupons();
		},
		
		methods: {
			getImageUrl(url) {
                if (!url) return '';
                if (url.startsWith('http')) return url;
                return config.baseUrl + url;
            },



			// åˆå§‹åŒ–æ—¶é—´é€‰æ‹©å™¨èŒƒå›´
			initTimePickerRange() {
				const now = new Date();
				const months = [];
				const days = [];
				const hours = [];
				const minutes = [];
				
				// æœˆä»½ï¼šå½“å‰æœˆåˆ°12æœˆ
				for (let i = now.getMonth() + 1; i <= 12; i++) {
					months.push(i + 'æœˆ');
				}
				
				// æ—¥æœŸï¼š1-31
				for (let i = 1; i <= 31; i++) {
					days.push(i + 'æ—¥');
				}
				
				// å°æ—¶ï¼š0-23
				for (let i = 0; i < 24; i++) {
					hours.push(i.toString().padStart(2, '0') + 'æ—¶');
				}
				
				// åˆ†é’Ÿï¼š0-59ï¼Œæ¯5åˆ†é’Ÿä¸€æ¡£
				for (let i = 0; i < 60; i += 5) {
					minutes.push(i.toString().padStart(2, '0') + 'åˆ†');
				}
				
				this.timePickerRange = [months, days, hours, minutes];
				
				// è®¾ç½®é»˜è®¤å€¼ä¸ºå½“å‰æ—¶é—´çš„ä¸‹ä¸€ä¸ªå°æ—¶
				const currentMonth = now.getMonth();
				const currentDay = now.getDate() - 1;
				const nextHour = (now.getHours() + 1) % 24;
				const currentMinute = Math.ceil(now.getMinutes() / 5);
				
				this.timePickerValue = [0, currentDay, nextHour, currentMinute];
			},
			
			// æ—¶é—´é€‰æ‹©å˜åŒ–
			onTimeChange(e) {
				const val = e.detail.value;
				this.timePickerValue = val;
				const month = this.timePickerRange[0][val[0]];
				const day = this.timePickerRange[1][val[1]];
				const hour = this.timePickerRange[2][val[2]];
				const minute = this.timePickerRange[3][val[3]];
				this.startTime = `${month}${day} ${hour}:${minute.replace('åˆ†', '')}`;
			},
			
			// ç‰©å“é‡é‡è¾“å…¥
			onWeightInput(e) {
				let value = e.detail.value;
				// åªå…è®¸è¾“å…¥æ•°å­—å’Œå°æ•°ç‚¹
				value = value.replace(/[^\d.]/g, '');
				// åªä¿ç•™ä¸€ä¸ªå°æ•°ç‚¹
				const parts = value.split('.');
				if (parts.length > 2) {
					value = parts[0] + '.' + parts.slice(1).join('');
				}
				// é™åˆ¶æœ€å¤š2ä½å°æ•°
				if (parts.length === 2 && parts[1].length > 2) {
					value = parts[0] + '.' + parts[1].substring(0, 2);
				}
				// é™åˆ¶æœ€å¤§å€¼100kg
				if (parseFloat(value) > 100) {
					value = '100';
				}
				this.weight = value;
				// è‡ªåŠ¨è®¡ç®—è´¹ç”¨
				this.calculateFee();
			},
			
			// æ€§åˆ«é™åˆ¶å˜åŒ–
			onGenderChange(e) {
				this.genderIndex = e.detail.value;
				this.genderLimit = this.genderOptions[this.genderIndex];
			},
			
			// è‡ªåŠ¨å–æ¶ˆæ—¶é—´å˜åŒ–
			onAutoCancelChange(e) {
				this.autoCancelIndex = e.detail.value;
				// ä»é€‰é¡¹æ–‡æœ¬ä¸­æå–å°æ—¶æ•°
				const option = this.autoCancelOptions[this.autoCancelIndex];
				if (option.includes('30åˆ†é’Ÿ')) {
					this.autoCancelTime = 0.5;
				} else if (option.includes('1å°æ—¶')) {
					this.autoCancelTime = 1;
				} else if (option.includes('2å°æ—¶')) {
					this.autoCancelTime = 2;
				} else if (option.includes('3å°æ—¶')) {
					this.autoCancelTime = 3;
				}
			},
			
			// æ˜¾ç¤ºä¼˜æƒ åˆ¸é€‰æ‹©å™¨
			showCouponPicker() {
				this.tempCouponIndex = this.selectedCouponIndex;
				this.showCouponPopup = true;
			},
			
			// å…³é—­ä¼˜æƒ åˆ¸é€‰æ‹©å™¨
			closeCouponPicker() {
				this.showCouponPopup = false;
			},
			
			// é€‰æ‹©ä¼˜æƒ åˆ¸é¡¹
			selectCouponItem(index) {
				// æ£€æŸ¥æ˜¯å¦å¯ç”¨
				if (index >= 0 && !this.couponList[index].available) {
					uni.showToast({
						title: 'è¯¥ä¼˜æƒ åˆ¸ä¸å¯ç”¨',
						icon: 'none'
					});
					return;
				}
				this.tempCouponIndex = index;
			},
			
			// ç¡®è®¤ä¼˜æƒ åˆ¸é€‰æ‹©
			confirmCouponSelection() {
				this.selectedCouponIndex = this.tempCouponIndex;
				if (this.selectedCouponIndex >= 0) {
					this.selectedCoupon = this.couponList[this.selectedCouponIndex];
				} else {
					this.selectedCoupon = null;
				}
				this.closeCouponPicker();
				this.calculateFinalPrice();
			},
			
			loadCoupons() {
				couponApi.getMyCoupons(0).then(res => {
					if (Array.isArray(res)) {
						this.couponList = res.map(c => ({
							id: c.id,
							name: c.name,
							amount: c.amount,
							condition: `æ»¡${c.minPoint || c.min_spend}å…ƒå¯ç”¨`,
							expire: c.endTime || c.end_time,
							available: true 
						}));
					}
				}).catch(err => {
					console.error('Failed to load coupons', err);
				});
			},
			// è·å–é»˜è®¤æ—¶é—´ï¼ˆå½“å‰æ—¶é—´ï¼‰
			getDefaultTime() {
				const now = new Date();
				const month = (now.getMonth() + 1).toString().padStart(2, '0');
				const day = now.getDate().toString().padStart(2, '0');
				const hour = now.getHours().toString().padStart(2, '0');
				const minute = now.getMinutes().toString().padStart(2, '0');
				return `${month}-${day}, ${hour}:${minute}`;
			},
			
			chooseImage() {
				uni.chooseImage({
					count: 9 - this.uploadedImages.length,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						uni.showLoading({ title: 'ä¸Šä¼ ä¸­...' });
						let promiseArr = res.tempFilePaths.map(path => {
							// ä½¿ç”¨ commonApi.upload æ›¿ä»£æ‰‹åŠ¨ uploadFile
							return commonApi.upload(path);
						});
						
						Promise.all(promiseArr).then(urls => {
							uni.hideLoading();
							this.uploadedImages = [...this.uploadedImages, ...urls];
						}).catch(err => {
							uni.hideLoading();
							// commonApi å·²ç»å¤„ç†äº† toastï¼Œè¿™é‡Œå¯ä»¥ä¸ç”¨å†å¼¹
						});
					}
				});
			},
			
			// åˆ é™¤å›¾ç‰‡
			deleteImage(index) {
				uni.showModal({
					title: 'æç¤º',
					content: 'ç¡®å®šè¦åˆ é™¤è¿™å¼ å›¾ç‰‡å—ï¼Ÿ',
					success: (res) => {
						if (res.confirm) {
							this.uploadedImages.splice(index, 1);
						}
					}
				});
			},
			

			
			
			// è®¡ç®—è´¹ç”¨
			calculateFee() {
				// æ‰‹åŠ¨å¡«å†™åœ°å€æ— æ³•è®¡ç®—è·ç¦»ï¼Œä½¿ç”¨é»˜è®¤åŸºç¡€è¿è´¹æˆ–ç”±åç«¯é‡ç®—
				this.fee = 8; 
				// å¦‚æœæœ‰é‡é‡åŠ æˆï¼Œå¯ä»¥ç®€å•çš„åŠ ä¸Š
				if (this.weight > 5) {
					this.fee += (this.weight - 5) * 1; // å‡è®¾è¶…è¿‡5kgæ¯kgåŠ 1å…ƒ
				}
				this.calculateFinalPrice();
			},
			
			// è®¡ç®—æœ€ç»ˆä»·æ ¼
			calculateFinalPrice() {
				let price = this.fee || 0;
				
				// å¦‚æœæœ‰ä¼˜æƒ åˆ¸ï¼Œå‡å»ä¼˜æƒ é‡‘é¢
				if (this.selectedCoupon && this.selectedCoupon.available) {
					// æ£€æŸ¥ä½¿ç”¨æ¡ä»¶
					price = Math.max(0, price - this.selectedCoupon.amount);
				}
				
				this.finalPrice = price;
			},
			
			// æäº¤è®¢å•
			submitOrder() {
				// éªŒè¯å¿…å¡«é¡¹
				if (!this.pickupAddress) {
					uni.showToast({ title: 'è¯·å¡«å†™å–ä»¶åœ°å€', icon: 'none' });
					return;
				}
				if (!this.pickupContact) {
					uni.showToast({ title: 'è¯·å¡«å†™å–ä»¶äººå§“å', icon: 'none' });
					return;
				}
				if (!this.pickupPhone) {
					uni.showToast({ title: 'è¯·å¡«å†™å–ä»¶äººç”µè¯', icon: 'none' });
					return;
				}
				
				if (!this.deliveryAddress) {
					uni.showToast({ title: 'è¯·å¡«å†™é€è´§åœ°å€', icon: 'none' });
					return;
				}
				if (!this.deliveryContact) {
					uni.showToast({ title: 'è¯·å¡«å†™æ”¶è´§äººå§“å', icon: 'none' });
					return;
				}
				if (!this.deliveryPhone) {
					uni.showToast({ title: 'è¯·å¡«å†™æ”¶è´§äººç”µè¯', icon: 'none' });
					return;
				}
				
				uni.showLoading({ title: 'æäº¤ä¸­...' });
				
                // Format Start Time
                let formattedStartTime = '';
                if (this.startTime) {
                    // Extract parts from "12æœˆ27æ—¥ 14:30"
                    const match = this.startTime.match(/(\d+)æœˆ(\d+)æ—¥\s+(\d+):(\d+)/);
                    if (match) {
                        const now = new Date();
                        const month = parseInt(match[1]);
                        const day = parseInt(match[2]);
                        const hour = parseInt(match[3]);
                        const minute = parseInt(match[4]);
                        
                        let year = now.getFullYear();
                        // If selected month is notably less than current month, assume next year (simple logic)
                        if (month < now.getMonth() + 1) {
                            year += 1;
                        }
                        
                        const d = new Date(year, month - 1, day, hour, minute, 0);
                        const y = d.getFullYear();
                        const m = (d.getMonth() + 1).toString().padStart(2, '0');
                        const dd = d.getDate().toString().padStart(2, '0');
                        const hh = d.getHours().toString().padStart(2, '0');
                        const mm = d.getMinutes().toString().padStart(2, '0');
                        const ss = '00';
                        formattedStartTime = `${y}-${m}-${dd}T${hh}:${mm}:${ss}`;
                    } else {
                        // Fallback or handle error
                         formattedStartTime = this.getDefaultTimeFormatted();
                    }
                } else {
                     formattedStartTime = this.getDefaultTimeFormatted();
                }

				const orderData = {
					serviceType: this.orderInfo.serviceType,
					pickupAddressJson: JSON.stringify({
						addressName: this.pickupAddress,
						detailAddress: this.pickupAddressDetail,
						// lat/lng not strictly in MD but useful to include
						latitude: this.pickupLatitude,
						longitude: this.pickupLongitude,
                        contactName: this.pickupContact, 
                        contactPhone: this.pickupPhone
					}),
					deliveryAddressJson: JSON.stringify({
						addressName: this.deliveryAddress,
						detailAddress: this.deliveryAddressDetail,
						latitude: this.deliveryLatitude,
						longitude: this.deliveryLongitude,
                        contactName: this.deliveryContact, 
                        contactPhone: this.deliveryPhone 
					}),
					remark: this.orderInfo.remark,
					weight: parseFloat(this.weight) || 0,
					startTime: formattedStartTime, 
					genderLimit: this.genderIndex, 
					couponId: this.selectedCoupon ? this.selectedCoupon.id : null,
					images: JSON.stringify(this.uploadedImages), // Also stringify images if backend expects string
					totalAmount: this.finalPrice // Use totalAmount as per backend entity usually
				};
				
				orderApi.create(orderData).then(res => {
					uni.hideLoading();
					uni.showToast({ title: 'è®¢å•æäº¤æˆåŠŸ', icon: 'success' });
					
					// Payment logic usually follows here (res.payParams)
					// For now, redirect to detail
					setTimeout(() => {
                        const orderId = res.orderId || res.id || res.data || (typeof res === 'number' ? res : null);
						uni.redirectTo({
							url: `/pages/user/order/detail?id=${orderId}`
						});
					}, 1500);
				}).catch(err => {
					uni.hideLoading();
					// Error handled by request interceptor usually
				});
			},
            getDefaultTimeFormatted() {
                const now = new Date();
                const y = now.getFullYear();
                const m = (now.getMonth() + 1).toString().padStart(2, '0');
                const d = now.getDate().toString().padStart(2, '0');
                const h = now.getHours().toString().padStart(2, '0');
                const min = now.getMinutes().toString().padStart(2, '0');
                return `${y}-${m}-${d}T${h}:${min}:00`;
            },
		}
	}
</script>

<style scoped>
	/* æ•´ä½“å®¹å™¨ */
	.container {
		padding: 16px;
		background: linear-gradient(180deg, #FFF5F0 0%, #F5F5F5 100%);
		min-height: 100vh;
		padding-bottom: 100px;
	}

	/* === è¾“å…¥åŒºåŸŸæ ·å¼ === */
	.input-section {
		margin-bottom: 16px;
	}

	.input-wrapper {
		display: flex;
		align-items: center;
		background: #FFFFFF;
		border-radius: 12px;
		padding: 14px 16px;
		box-shadow: 0 2px 12px rgba(255, 107, 53, 0.08);
		transition: all 0.3s ease;
	}

	.input-wrapper:focus-within {
		box-shadow: 0 4px 20px rgba(255, 107, 53, 0.15);
		transform: translateY(-2px);
	}

	.input-icon {
		font-size: 20px;
		margin-right: 12px;
	}

	.note-input {
		flex: 1;
		font-size: 15px;
		color: #333333;
		border: none;
		background: transparent;
	}

	.input-placeholder {
		color: #BBBBBB;
	}

	/* === å¡ç‰‡é€šç”¨æ ·å¼ === */
	.card-style {
		background: #FFFFFF;
		border-radius: 16px;
		padding: 18px;
		margin-bottom: 16px;
		box-shadow: 0 2px 12px rgba(255, 107, 53, 0.06);
	}

	/* === å›¾ç‰‡ä¸Šä¼ åŒºåŸŸ === */
	.upload-section {
		position: relative;
	}

	.section-title {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 16px;
	}

	.title-icon {
		font-size: 20px;
		margin-right: 8px;
	}

	.title-text {
		flex: 1;
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	.title-badge {
		font-size: 13px;
		color: #FF6B35;
		background: linear-gradient(135deg, #FFF5F0 0%, #FFE8DC 100%);
		padding: 4px 10px;
		border-radius: 12px;
		font-weight: 500;
	}

	.image-uploader {
		display: flex;
		flex-wrap: wrap;
		gap: 12px;
		margin-bottom: 12px;
	}

	.upload-btn {
		width: 90px;
		height: 90px;
		background: linear-gradient(135deg, #FFF5F0 0%, #FFE8DC 100%);
		border-radius: 12px;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		border: 2px dashed rgba(255, 107, 53, 0.3);
		transition: all 0.3s ease;
	}

	.upload-btn:active {
		transform: scale(0.95);
		background: linear-gradient(135deg, #FFE8DC 0%, #FFF5F0 100%);
	}

	.plus-icon {
		font-size: 32px;
		color: #FF6B35;
		font-weight: 300;
		line-height: 1;
		margin-bottom: 6px;
	}

	.upload-text {
		font-size: 12px;
		color: #FF6B35;
	}

	.uploaded-image {
		position: relative;
		width: 90px;
		height: 90px;
		border-radius: 12px;
		overflow: hidden;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
	}

	.uploaded-image image {
		width: 100%;
		height: 100%;
	}



	.image-delete-mask {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.6);
		display: flex;
		align-items: center;
		justify-content: center;
		opacity: 0;
		transition: opacity 0.3s;
	}

	.uploaded-image:active .image-delete-mask {
		opacity: 1;
	}

	.delete-icon {
		font-size: 24px;
	}

	.upload-tip {
		font-size: 12px;
		color: #999999;
		display: block;
	}

	/* === åœ°å€é€‰æ‹©åŒºåŸŸ === */
	.address-section {
		overflow: hidden;
	}

	.address-item {
		padding: 16px 0;
		transition: all 0.3s;
	}

	.address-item:active {
		background: rgba(255, 107, 53, 0.03);
	}

	.address-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 12px;
	}

	.address-tag-wrapper {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.address-tag {
		width: 28px;
		height: 28px;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 50%;
		font-size: 13px;
		font-weight: 600;
		color: #FFFFFF;
		margin-right: 10px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
	}

	.address-tag.pickup {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
	}

	.address-tag.delivery {
		background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
	}

	.address-title {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
		margin-right: 8px;
	}

	.required-tag {
		font-size: 11px;
		color: #FF6B35;
	}
	
	/* Manual Input Styles */
	.address-form-item {
		padding: 8px 0;
	}
	
	.form-content {
		padding-left: 38px;
	}
	
	.form-row {
		margin-bottom: 12px;
	}
	
	.form-row:last-child {
		margin-bottom: 0;
	}
	
	.custom-input {
		background: #F9F9F9;
		border-radius: 8px;
		padding: 10px 12px;
		font-size: 14px;
		color: #333;
		height: 44px;
	}
	
	.split-row {
		display: flex;
		gap: 10px;
	}
	
	.name-input {
		flex: 1;
	}
	
	.phone-input {
		flex: 1.5;
	}
	
	.address-divider {
		height: 1px;
		background: #F0F0F0;
		margin: 16px 0;
	}

	.address-arrow {
		font-size: 18px;
		color: #CCCCCC;
	}

	.address-content {
		padding-left: 38px;
	}

	.address-text {
		font-size: 15px;
		color: #333333;
		display: block;
		margin-bottom: 6px;
		font-weight: 500;
	}

	.address-text.placeholder {
		color: #BBBBBB;
		font-weight: 400;
	}

	.address-detail {
		font-size: 13px;
		color: #999999;
		display: block;
		line-height: 1.5;
	}

	.address-divider {
		height: 1px;
		background: linear-gradient(90deg, transparent 0%, #F0F0F0 20%, #F0F0F0 80%, transparent 100%);
		margin: 0 -18px;
	}
	
	.contact-row {
		display: flex;
		align-items: center;
		margin-top: 12px;
		background: #FAFAFA;
		border-radius: 8px;
		padding: 8px 12px;
	}
	
	.contact-input {
		flex: 1;
		font-size: 14px;
		color: #333;
	}
	
	.vertical-divider {
		width: 1px;
		height: 16px;
		background: #E0E0E0;
		margin: 0 12px;
	}

	/* === è®¾ç½®é¡¹åŒºåŸŸ === */
	.setting-section {
		overflow: hidden;
	}

	.setting-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 16px 0;
		border-bottom: 1px solid #F5F5F5;
		transition: all 0.3s;
	}

	.setting-item:last-child {
		border-bottom: none;
	}

	.setting-item:active {
		background: rgba(255, 107, 53, 0.03);
	}

	.setting-left {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.setting-icon {
		font-size: 20px;
		margin-right: 12px;
	}

	.setting-label {
		font-size: 15px;
		color: #333333;
		font-weight: 500;
	}

	.setting-value {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.setting-value text {
		font-size: 14px;
		color: #666666;
	}

	.setting-value .placeholder {
		color: #BBBBBB;
	}

	.setting-value .has-coupon {
		color: #FF6B35;
		font-weight: 600;
	}

	.setting-value .fee-text {
		color: #FF6B35;
		font-weight: 600;
		font-size: 16px;
	}

	.setting-arrow {
		font-size: 16px;
		color: #CCCCCC;
	}

	/* ç‰©å“é‡é‡è¾“å…¥æ¡† */
	.weight-input-wrapper {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.weight-input {
		flex: 1;
		text-align: right;
		font-size: 14px;
		color: #333333;
		min-width: 60px;
	}

	.weight-placeholder {
		color: #BBBBBB;
	}

	.weight-unit {
		font-size: 14px;
		color: #666666;
		min-width: 20px;
	}

	/* === åº•éƒ¨æ”¯ä»˜æ  === */
	.bottom-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		display: flex;
		justify-content: flex-end;
		align-items: center;
		padding: 16px 16px 16px 20px;
		padding-bottom: calc(16px + env(safe-area-inset-bottom));
		background: rgba(255, 255, 255, 0.98);
		backdrop-filter: blur(10px);
		border-top: 1px solid rgba(240, 240, 240, 0.8);
		box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.05);
		z-index: 100;
	}

	.price-info {
		display: flex;
		align-items: baseline;
		gap: 6px;
		margin-right: auto;
		padding-left: 0;
	}

	.price-label {
		font-size: 14px;
		color: #666666;
	}

	.price-value {
		font-size: 26px;
		font-weight: 700;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		-webkit-background-clip: text;
		-webkit-text-fill-color: transparent;
		background-clip: text;
	}

	.pay-button {
		width: 140px;
		height: 46px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border: none;
		border-radius: 23px;
		box-shadow: 0 4px 16px rgba(255, 107, 53, 0.3);
		transition: all 0.3s ease;
		margin-left: 12px;
		margin-right: 0;
	}

	.pay-button:active {
		transform: scale(0.95);
		box-shadow: 0 2px 8px rgba(255, 107, 53, 0.4);
	}

	.button-text {
		font-size: 16px;
		font-weight: 600;
		color: #FFFFFF;
	}

	/* === ä¼˜æƒ åˆ¸å¼¹çª— === */
	.coupon-popup-mask {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.5);
		backdrop-filter: blur(4px);
		z-index: 999;
		display: flex;
		align-items: flex-end;
		animation: fadeIn 0.3s ease;
	}

	.coupon-popup-content {
		width: 100%;
		max-height: 80vh;
		background: #FFFFFF;
		border-top-left-radius: 24px;
		border-top-right-radius: 24px;
		overflow: hidden;
		display: flex;
		flex-direction: column;
		animation: slideUp 0.3s ease forwards;
		padding-bottom: env(safe-area-inset-bottom);
	}

	.coupon-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 20px;
		border-bottom: 1px solid #F0F0F0;
		flex-shrink: 0;
	}

	.coupon-title {
		font-size: 17px;
		font-weight: 600;
		color: #333333;
	}

	.coupon-close {
		font-size: 28px;
		color: #999999;
		font-weight: 300;
		line-height: 1;
		padding: 4px;
	}

	.coupon-list {
		flex: 1;
		padding: 16px;
		height: 400px; /* Fixed height for scroll */
		padding-bottom: 20px;
		overflow-y: auto;
	}

	.coupon-item {
		position: relative;
		display: flex;
		background: linear-gradient(135deg, #FFF5F0 0%, #FFFFFF 100%);
		border: 2px solid #FFE8DC;
		border-radius: 12px;
		padding: 16px;
		margin-bottom: 12px;
		transition: all 0.3s;
	}

	.coupon-item:active {
		transform: scale(0.98);
	}

	.coupon-item.selected {
		border-color: #FF6B35;
		box-shadow: 0 4px 16px rgba(255, 107, 53, 0.2);
	}

	.coupon-item.disabled {
		opacity: 0.5;
		background: #F5F5F5;
		border-color: #E0E0E0;
	}

	.coupon-left {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding-right: 16px;
		border-right: 2px dashed #FFD4B8;
		margin-right: 16px;
		min-width: 80px;
	}

	.coupon-amount {
		display: flex;
		align-items: baseline;
		margin-bottom: 4px;
	}

	.amount-symbol {
		font-size: 16px;
		font-weight: 600;
		color: #FF6B35;
	}

	.amount-value {
		font-size: 32px;
		font-weight: 700;
		color: #FF6B35;
		line-height: 1;
	}

	.coupon-condition {
		font-size: 12px;
		color: #999999;
	}

	.coupon-right {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.coupon-name {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 6px;
	}

	.coupon-expire {
		font-size: 12px;
		color: #999999;
	}

	.coupon-check {
		position: absolute;
		right: 12px;
		top: 50%;
		transform: translateY(-50%);
		width: 24px;
		height: 24px;
		border-radius: 50%;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 14px;
		font-weight: 600;
	}

	.coupon-item.no-coupon {
		background: #FFFFFF;
		border-color: #E0E0E0;
		justify-content: center;
	}

	.no-coupon-text {
		font-size: 15px;
		color: #666666;
	}

	.coupon-confirm {
		padding: 16px;
		border-top: 1px solid #F0F0F0;
		flex-shrink: 0;
		background: #FFFFFF;
	}

	.confirm-coupon-btn {
		width: 100%;
		height: 48px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		border: none;
		border-radius: 24px;
		font-size: 16px;
		font-weight: 600;
		box-shadow: 0 4px 16px rgba(255, 107, 53, 0.3);
	}

	.confirm-coupon-btn:active {
		opacity: 0.9;
	}


</style>¬ *cascade08¬¸*cascade08¸½ *cascade08½¾*cascade08¾Ä
 *cascade08Ä
Ö
*cascade08Ö
” *cascade08”š*cascade08š· *cascade08·¼*cascade08¼ç *cascade08çí*cascade08í¶ *cascade08¶Á*cascade08ÁÃ *cascade08ÃÅ*cascade08ÅÆ *cascade08ÆÇ*cascade08ÇÏ *cascade08ÏÑ*cascade08ÑÒ *cascade08ÒÓ*cascade08ÓÔ *cascade08ÔÕ*cascade08ÕÖ *cascade08Ö×*cascade08×Ù *cascade08ÙÚ*cascade08ÚÛ *cascade08ÛÜ*cascade08Üğ *cascade08ğò*cascade08òó *cascade08óô*cascade08ôõ *cascade08õö*cascade08ö÷ *cascade08÷ø*cascade08øû *cascade08ûü*cascade08ü‚ *cascade08‚†*cascade08† *cascade08‘*cascade08‘’ *cascade08’•*cascade08•– *cascade08–£*cascade08£© *cascade08©´*cascade08´µ *cascade08µ½*cascade08½À *cascade08ÀÁ*cascade08ÁÌ *cascade08Ì„*cascade08„† *cascade08†ˆ*cascade08ˆ‰ *cascade08‰›*cascade08›œ *cascade08œ*cascade08Ÿ *cascade08Ÿ¦*cascade08¦§ *cascade08§¨*cascade08¨© *cascade08©¶*cascade08¶· *cascade08·È*cascade08ÈÊ *cascade08ÊÔ*cascade08Ôİ *cascade08İã*cascade08ãä *cascade08ä*cascade08› *cascade08›¢*cascade08¢£ *cascade08£¶*cascade08¶¼ *cascade08¼Ö*cascade08Ö× *cascade08×ş*cascade08ş† *cascade08†”*cascade08”• *cascade08•«*cascade08«¬ *cascade08¬±*cascade08±¸ *cascade08¸¹*cascade08¹º *cascade08ºæ*cascade08æê *cascade08êë*cascade08ëî *cascade08îó*cascade08óû *cascade08ûŒ*cascade08Œ *cascade08*cascade08 *cascade08 *cascade08 ¡ *cascade08¡«*cascade08«­ *cascade08­³*cascade08³´ *cascade08´·*cascade08·¸ *cascade08¸¼*cascade08¼½ *cascade08½À*cascade08ÀÁ *cascade08ÁĞ*cascade08ĞØ *cascade08Øı*cascade08ış *cascade08ş*cascade08‚ *cascade08‚„*cascade08„‡ *cascade08‡ˆ*cascade08ˆ *cascade08*cascade08Ÿ *cascade08Ÿ *cascade08 ¡ *cascade08¡µ*cascade08µ¶ *cascade08¶À*cascade08ÀÂ *cascade08ÂÈ*cascade08ÈÉ *cascade08ÉÌ*cascade08ÌÍ *cascade08ÍÑ*cascade08ÑÒ *cascade08ÒÖ*cascade08ÖÙ *cascade08ÙÚ*cascade08Úé *cascade08éë *cascade08ëğ*cascade08ğõ *cascade08õ¶ *cascade08¶¼*cascade08¼Ù *cascade08ÙŞ*cascade08Ş‹ *cascade08‹‘*cascade08‘Ú *cascade08Úå*cascade08åç *cascade08çé*cascade08éê *cascade08êë*cascade08ëó *cascade08óõ*cascade08õö *cascade08ö÷*cascade08÷ø *cascade08øù*cascade08ùú *cascade08úû*cascade08ûı *cascade08ış*cascade08şÿ *cascade08ÿ€*cascade08€” *cascade08”–*cascade08–— *cascade08—˜*cascade08˜™ *cascade08™š*cascade08š› *cascade08›œ*cascade08œ¤ *cascade08¤¥*cascade08¥¦ *cascade08¦ª*cascade08ª³ *cascade08³µ*cascade08µ¶ *cascade08¶¹*cascade08¹º *cascade08ºÇ*cascade08ÇÍ *cascade08ÍØ*cascade08ØÙ *cascade08Ùã*cascade08ãæ *cascade08æç*cascade08çò *cascade08òª*cascade08ª« *cascade08«³*cascade08³µ *cascade08µ¸*cascade08¸¹ *cascade08¹¾*cascade08¾¿ *cascade08¿È*cascade08ÈÉ *cascade08ÉÌ*cascade08ÌÍ *cascade08ÍÎ*cascade08ÎÏ *cascade08ÏÜ*cascade08Üİ *cascade08İî*cascade08îğ *cascade08ğú*cascade08úƒ *cascade08ƒª*cascade08ª« *cascade08«´*cascade08´Ã *cascade08ÃÊ*cascade08ÊË *cascade08ËŞ*cascade08Şä *cascade08äş*cascade08şÿ *cascade08ÿ¦*cascade08¦® *cascade08®°*cascade08°± *cascade08±Ó*cascade08ÓÔ *cascade08ÔÙ*cascade08ÙÛ *cascade08ÛÜ*cascade08Üâ *cascade08â*cascade08’ *cascade08’“*cascade08“– *cascade08–›*cascade08›¥ *cascade08¥¶*cascade08¶· *cascade08·¸*cascade08¸¹ *cascade08¹Ê*cascade08ÊË *cascade08ËÕ*cascade08Õ× *cascade08×İ*cascade08İŞ *cascade08Şá*cascade08áâ *cascade08âæ*cascade08æç *cascade08çê*cascade08êë *cascade08ëú*cascade08ú‚ *cascade08‚„*cascade08„… *cascade08…ˆ*cascade08ˆ‰ *cascade08‰“*cascade08“” *cascade08”•*cascade08•– *cascade08–š*cascade08šœ *cascade08œ³*cascade08³» *cascade08»Ê*cascade08ÊË *cascade08ËÌ*cascade08ÌÍ *cascade08Íá*cascade08áâ *cascade08âì*cascade08ìî *cascade08îô*cascade08ôõ *cascade08õø*cascade08øù *cascade08ùı*cascade08ış *cascade08ş‚*cascade08‚ƒ *cascade08ƒ… *cascade08…†*cascade08†— *cascade08—œ*cascade08œ± *cascade08±±*cascade08±Ä *cascade08Ä° *cascade08° Ì  *cascade08Ì Í *cascade08Í ¨! *cascade08¨!©!*cascade08©!Ğ! *cascade08Ğ!Ñ!*cascade08Ñ!à! *cascade08à!î!*cascade08î!Ã# *cascade08Ã#Ä#*cascade08Ä#Æ# *cascade08Æ#Ç#*cascade08Ç#È# *cascade08È#Í#*cascade08Í#Ò# *cascade08Ò#×#*cascade08×#Ü# *cascade08Ü#İ#*cascade08İ#ã# *cascade08ã#å#*cascade08å#æ# *cascade08æ#ï#*cascade08ï#ğ# *cascade08ğ#ñ#*cascade08ñ#ò# *cascade08ò#ÿ#*cascade08ÿ#€$ *cascade08€$‰$*cascade08‰$Š$ *cascade08Š$Œ$*cascade08Œ$”$ *cascade08”$—$*cascade08—$˜$ *cascade08˜$™$*cascade08™$š$ *cascade08š$¬$¬$­$ *cascade08­$®$*cascade08®$°$ *cascade08°$º$*cascade08º$»$ *cascade08»$¼$*cascade08¼$½$ *cascade08½$À$*cascade08À$Á$ *cascade08Á$ó$*cascade08ó$ı$ *cascade08ı$ş$*cascade08ş$ÿ$ *cascade08ÿ$‚%*cascade08‚%‰% *cascade08‰%%*cascade08%% *cascade08%–%*cascade08–%% *cascade08%%*cascade08%¡% *cascade08¡%£%*cascade08£%¤% *cascade08¤%¦%*cascade08¦%§% *cascade08§%«%*cascade08«%¬% *cascade08¬%­%*cascade08­%®% *cascade08®%¯%*cascade08¯%±% *cascade08±%²%*cascade08²%¹% *cascade08¹%º%*cascade08º%Ë% *cascade08Ë%Ì%*cascade08Ì%Ï% *cascade08Ï%Ñ%*cascade08Ñ%Ò% *cascade08Ò%Ö%*cascade08Ö%Ø% *cascade08Ø%Ú%*cascade08Ú%ì% *cascade08ì%ñ% *cascade08ñ%Ä' *cascade08Ä'§(*cascade08§(È( *cascade08È(É(*cascade08É(â( *cascade08â(ë(*cascade08ë(÷( *cascade08÷(ø(*cascade08ø(¨) *cascade08¨)©)*cascade08©)´) *cascade08´)Â)*cascade08Â)+ *cascade08+Œ,*cascade08Œ,¨, *cascade08¨,©,*cascade08©,Ã, *cascade08Ã,Å,*cascade08Å,Ğ, *cascade08Ğ,Ñ,*cascade08Ñ,- *cascade08-‚-*cascade08‚-- *cascade08-›-*cascade08›-á- *cascade08á-ä-*cascade08ä-ê- *cascade08ê-ğ-*cascade08ğ-À/ *cascade08À/Ä/*cascade08Ä/Å/ *cascade08Å/É/*cascade08É/Ú/ *cascade08Ú/Ş/*cascade08Ş/İ0 *cascade08İ0İ0*cascade08İ0Å2 *cascade08Å2Ğ2*cascade08Ğ2»4 *cascade08»4Æ4*cascade08Æ4´5 *cascade08´5º5*cascade08º5Í5 *cascade08Í5ĞB*cascade08ĞBşB *cascade08şBC*cascade08C¥C *cascade08¥C‹D*cascade08‹DšD *cascade08šD¹D *cascade08¹DºD *cascade08ºDºD*cascade08ºDÄD *cascade08ÄDäD *cascade08äDŒE *cascade08ŒEE *cascade08EE*cascade08E”E *cascade08”EâG *cascade08âGïG *cascade08ïGúG *cascade08úGÖH*cascade08ÖHİH *cascade08İHŞH *cascade08ŞHŞH*cascade08ŞHğH *cascade08ğHùH*cascade08ùH‰I *cascade08‰I‹I*cascade08‹I’I *cascade08’I—I*cascade08—I˜I *cascade08˜I™I*cascade08™IšI *cascade08šII*cascade08II *cascade08I²I*cascade08²IµI *cascade08µIÀI*cascade08ÀIÂI *cascade08ÂIÎI*cascade08ÎIâI *cascade08âIèI *cascade08èIJ*cascade08J‚J *cascade08‚J…J*cascade08…J“J *cascade08“J”J *cascade08”J·J *cascade08·JÊJ *cascade08ÊJöJ*cascade08öJ„K *cascade08„K¥K*cascade08¥K²K *cascade08²KÇK*cascade08ÇKÌK *cascade08ÌKÓK*cascade08ÓKÔK *cascade08ÔKæK*cascade08æKçK *cascade08çKüK*cascade08üKıK *cascade08ıK†L*cascade08†L‡L *cascade08‡L‰L*cascade08‰L‹L *cascade08‹LŒL*cascade08ŒLL *cascade08LÉL*cascade08ÉLËL *cascade08ËLM*cascade08M‚M *cascade08‚MƒM*cascade08ƒM‰M *cascade08‰M°M*cascade08°M±M *cascade08±M´M*cascade08´MµM *cascade08µM¼M*cascade08¼M½M *cascade08½MÉM*cascade08ÉMËM *cascade08ËMÌM*cascade08ÌMÍM *cascade08ÍMäM*cascade08äMçM *cascade08çM’N*cascade08’N“N *cascade08“N˜N *cascade08˜N½N *cascade08½N¾N*cascade08¾NĞN *cascade08ĞNÑN*cascade08ÑNÛN *cascade08ÛNíN *cascade08íNîN *cascade08îNîN*cascade08îN®Q *cascade08®QÓQ *cascade08ÓQR*cascade08R”R *cascade08”RÃR *cascade08ÃRÄR *cascade08ÄRÈR *cascade08ÈRñR *cascade08ñR¡T*cascade08¡T¢T *cascade08¢T¢T*cascade08¢T²T *cascade08²T¸T *cascade08¸TÇT*cascade08ÇTËT *cascade08ËTŒU*cascade08ŒUU *cascade08UÌU*cascade08ÌUÍU *cascade08ÍUÑU*cascade08ÑUÒU *cascade08ÒU”V*cascade08”V•V *cascade08•V¿V*cascade08¿VÀV *cascade08ÀV•X*cascade08•X™X *cascade08™XûX*cascade08ûXüX *cascade08üXŠY*cascade08ŠY‹Y *cascade08‹YáY*cascade08áYåY *cascade08åYéY*cascade08éYëY *cascade08ëYüY*cascade08üYıY *cascade08ıYZ*cascade08Z‚Z *cascade08‚ZŞZ*cascade08ŞZáZ *cascade08áZûZ*cascade08ûZıZ *cascade08ıZ‡[*cascade08‡[ˆ[ *cascade08ˆ[è_ *cascade08è_î_*cascade08î_ô_ *cascade08ô_ú_*cascade08ú_†` *cascade08†`‡`*cascade08‡`ˆ` *cascade08ˆ`‹`*cascade08‹`•` *cascade08•`–`*cascade08–`˜` *cascade08˜``*cascade08`µ` *cascade08µ`±a*cascade08±a²a *cascade08²aÌa*cascade08ÌaÍa *cascade08ÍaÔa*cascade08ÔaÖa *cascade08Öa×a*cascade08×aØa *cascade08ØaÙa*cascade08ÙaÚa *cascade08ÚaÛa*cascade08ÛaÜa *cascade08Üaôaôaõa *cascade08õaÈb*cascade08ÈbÉb *cascade08ÉbÏb*cascade08ÏbÑb *cascade08ÑbÓb*cascade08ÓbÕb *cascade08Õb×b*cascade08×bØb *cascade08Øbàb*cascade08àbâb *cascade08âbåb*cascade08åbæb *cascade08æbçb*cascade08çbèb *cascade08èbéb*cascade08ébêb *cascade08êbëb*cascade08ëbìb *cascade08ìb„c„c…c *cascade08…c’c*cascade08’c“c *cascade08“cŸc*cascade08Ÿc c *cascade08 c¡c*cascade08¡c£c *cascade08£cÙc*cascade08ÙcÚc *cascade08Úcd*cascade08dšd *cascade08šd¡d*cascade08¡d¢d *cascade08¢dÕd*cascade08ÕdÓg *cascade08ÓgÔg *cascade08Ôgÿg*cascade08ÿgh *cascade08hˆh*cascade08ˆh‰h *cascade08‰h¦h*cascade08¦h§h *cascade08§hÖh*cascade08ÖhÚh *cascade08Úhîh*cascade08îhïh *cascade08ïhˆi*cascade08ˆi‰i *cascade08‰i©i*cascade08©i«i *cascade08«iıi*cascade08ıi„j *cascade08„j…j*cascade08…jˆj *cascade08ˆjÈj*cascade08ÈjÉj *cascade08ÉjÓj*cascade08ÓjÔj *cascade08ÔjØj*cascade08ØjÚj *cascade08Újæj*cascade08æjçj *cascade08çjíj*cascade08íjîj *cascade08îjùj*cascade08ùjúj *cascade08új¬m*cascade08¬m®m *cascade08®mÚn*cascade08ÚnÛn *cascade08Ûnïp *cascade08ïpŸt*cascade08Ÿt§t *cascade08§tĞw *cascade08ĞwĞw*cascade08Ğwğx *cascade08ğxày *cascade08àyây*cascade08âyãy *cascade08ãyéy*cascade08éyêy *cascade08êyëy*cascade08ëyíy *cascade08íyîy*cascade08îyğy *cascade08ğyòy*cascade08òyûy *cascade08ûyˆz*cascade08ˆzz *cascade08zz*cascade08z£z *cascade08£z¥z*cascade08¥z§z *cascade08§zªz*cascade08ªz²z *cascade08²z³z*cascade08³z’{ *cascade08’{Ê{ *cascade08Ê{Ë{*cascade08Ë{Ì{ *cascade08Ì{Í{*cascade08Í{Î{ *cascade08Î{Ù{*cascade08Ù{Ú{ *cascade08Ú{Ü{*cascade08Ü{İ{ *cascade08İ{à{*cascade08à{á{ *cascade08á{ò{*cascade08ò{ó{ *cascade08ó{÷{*cascade08÷{ø{ *cascade08ø{ú{*cascade08ú{û{ *cascade08û{Š| *cascade08Š|Œ|*cascade08Œ|| *cascade08|‘|*cascade08‘|“| *cascade08“|–|*cascade08–|—| *cascade08—|Ç|*cascade08Ç|Ğ| *cascade08Ğ|ó~ *cascade08ó~û~ *cascade08û~ÿ~ÿ~‚ *cascade08‚’ *cascade08’””– *cascade08–˜˜š *cascade08š£ *cascade08£§ *cascade08§ª *cascade08ªÎ*cascade08Îİ *cascade08İé*cascade08éì *cascade08ìø*cascade08øû *cascade08ûş *cascade08
şÿ ÿ€€ *cascade08€€‚€ *cascade08‚€„€*cascade08„€…€ *cascade08…€†€*cascade08†€‰€ *cascade08‰€Š€*cascade08Š€‹€ *cascade08‹€Œ€*cascade08Œ€€ €€ *cascade08€€ *cascade08€“€ *cascade08“€–€ *cascade08–€Ã€*cascade08Ã€É€ *cascade08É€Ê€*cascade08Ê€Ñ€ *cascade08Ñ€Ò€*cascade08Ò€×€ *cascade08×€Ù€*cascade08Ù€Ú€ *cascade08Ú€Û€*cascade08Û€å€ *cascade08å€æ€*cascade08æ€é€ *cascade08é€ê€*cascade08ê€ì€ *cascade08ì€ï€*cascade08ï€ü€ *cascade08ü€€*cascade08€‚ *cascade08‚ƒ*cascade08ƒ† *cascade08†‡ *cascade08‡‰*cascade08‰Š *cascade08Š¥*cascade08¥ª *cascade08ª«*cascade08«¬ *cascade08¬É *cascade08ÉÏ *cascade08Ï¨‚ *cascade08
¨‚­‚­‚ê‚ *cascade08
ê‚î‚î‚ï‚ *cascade08
ï‚ó‚ó‚ù‚ *cascade08
ù‚û‚û‚ü‚ *cascade08
ü‚™ƒ™ƒ¢ƒ *cascade08
¢ƒ½ƒ½ƒÙƒ *cascade08
Ùƒóƒóƒûƒ *cascade08
ûƒ€„€„˜… *cascade08˜…™…*cascade08™…¤… *cascade08¤…ª…*cascade08ª…¸… *cascade08¸…¹…*cascade08¹…Å… *cascade08Å…Æ…*cascade08Æ…á… *cascade08á…Õ‡*cascade08Õ‡‹ˆ *cascade08‹ˆŒˆ*cascade08Œˆ—ˆ *cascade08—ˆˆ*cascade08ˆ©ˆ *cascade08©ˆ¡Š*cascade08¡Š£Š *cascade08£Š´Š*cascade08´ŠºŠ *cascade08ºŠÂŠ*cascade08ÂŠÃŠ *cascade08ÃŠÓŠ*cascade08ÓŠÔŠ *cascade08ÔŠÚŠ*cascade08ÚŠÛŠ *cascade08ÛŠŞŠ*cascade08ŞŠßŠ *cascade08ßŠèŠ*cascade08èŠëŠ *cascade08ëŠ‚‹ *cascade08‚‹Â– *cascade08Â–Ã–*cascade08Ã–‚™ *cascade08‚™ˆ™ *cascade08ˆ™‰™ *cascade08‰™Œ™*cascade08Œ™™ *cascade08™¦™ *cascade08¦™§™*cascade08§™·™ *cascade08·™¸™ *cascade08¸™¼™*cascade08¼™½™ *cascade08½™Ç™*cascade08Ç™Í™ *cascade08Í™Ó™ *cascade08Ó™Ô™*cascade08Ô™Ú™ *cascade08Ú™Û™*cascade08Û™à™ *cascade08à™ï™*cascade08ï™ğ™ *cascade08ğ™ö™ *cascade08ö™÷™ *cascade08÷™ÿ™*cascade08ÿ™’š *cascade08’š”š *cascade08”š š*cascade08 š¡š *cascade08¡š¤š *cascade08¤š«š*cascade08«š¶š *cascade08¶š·š *cascade08·š»š*cascade08»š¼š *cascade08¼šÍš *cascade08Íš‡›*cascade08‡›®› *cascade08®›¯› *cascade08¯›Ë›*cascade08Ë›ò› *cascade08ò›„œ *cascade08„œ­œ *cascade08­œ½œ *cascade08½œ¾œ *cascade08¾œ¿œ*cascade08¿œÄœ *cascade08ÄœÅœ*cascade08ÅœÆœ *cascade08ÆœÇœ *cascade08ÇœÈœ*cascade08ÈœÌœ *cascade08ÌœÔœ *cascade08ÔœÕœ*cascade08ÕœÛœ *cascade08ÛœÜœ*cascade08Üœáœ *cascade08áœğœ*cascade08ğœñœ *cascade08ñœòœ *cascade08òœôœ*cascade08ôœøœ *cascade08øœ€*cascade08€‡ *cascade08‡ˆ *cascade08ˆ§ *cascade08§®*cascade08®¯ *cascade08¯µ *cascade08µ¸*cascade08¸¹ *cascade08¹Ç*cascade08ÇÈ *cascade08ÈÉ*cascade08ÉÊ *cascade08Êç*cascade08çè *cascade08èì*cascade08ìí *cascade08í*cascade08‚ *cascade08‚ƒ*cascade08ƒ„ *cascade08„š *cascade08šÁ *cascade08ÁÂ*cascade08ÂÃ *cascade08ÃÈ*cascade08ÈÉ *cascade08ÉÌ*cascade08ÌÍ *cascade08ÍÏ*cascade08ÏĞ *cascade08ĞÔ*cascade08ÔÕ *cascade08ÕÖ *cascade08Öş *cascade08şŸ *cascade08Ÿ‘Ÿ *cascade08‘Ÿ˜Ÿ *cascade08˜Ÿ™Ÿ*cascade08™ŸšŸ *cascade08šŸŸŸ *cascade08ŸŸ¾Ÿ*cascade08¾ŸÃŸ *cascade08ÃŸÌŸ *cascade08ÌŸ×Ÿ*cascade08×ŸâŸ *cascade08âŸèŸ*cascade08èŸéŸ *cascade08éŸîŸ *cascade08îŸôŸ *cascade08ôŸõŸ*cascade08õŸúŸ *cascade08úŸÿŸ*cascade08ÿŸ€  *cascade08€ „ *cascade08„   *cascade08 “  *cascade08“ ”  *cascade08” – *cascade08– —  *cascade08— ˜ *cascade08˜ ™  *cascade08™ œ *cascade08œ   *cascade08   *cascade08 Ÿ  *cascade08Ÿ ¢ *cascade08¢ £  *cascade08£ ¦  *cascade08¦ ¨ *cascade08¨ ©  *cascade08© ª *cascade08ª «  *cascade08« ¯ *cascade08¯ °  *cascade08° ± *cascade08± ²  *cascade08² ³ *cascade08³ ¹  *cascade08¹ ¾ *cascade08¾ ¿  *cascade08¿ À *cascade08À Á  *cascade08Á È  *cascade08È É *cascade08É Ê  *cascade08Ê Ë *cascade08Ë Ì  *cascade08Ì Ï *cascade08Ï Ğ  *cascade08Ğ Ô *cascade08Ô ×  *cascade08× Ø *cascade08Ø Ù  *cascade08Ù ß *cascade08ß â  *cascade08â ç *cascade08ç è  *cascade08è é *cascade08é ì  *cascade08ì í *cascade08í ğ  *cascade08ğ ñ *cascade08ñ ò  *cascade08ò ó *cascade08ó ô  *cascade08ô ÷ *cascade08÷ ı  *cascade08ı …¡ *cascade08…¡”¡*cascade08”¡•¡ *cascade08•¡›¡*cascade08›¡œ¡ *cascade08œ¡Ÿ¡*cascade08Ÿ¡ ¡ *cascade08 ¡§¡ *cascade08§¡¨¡*cascade08¨¡©¡ *cascade08©¡Ü¡*cascade08Ü¡â¡ *cascade08â¡å¡*cascade08å¡æ¡ *cascade08æ¡è¡*cascade08è¡é¡ *cascade08é¡ì¡ *cascade08ì¡í¡*cascade08í¡ï¡ *cascade08ï¡ó¡*cascade08ó¡ô¡ *cascade08ô¡ø¡*cascade08ø¡ù¡ *cascade08ù¡û¡*cascade08û¡ü¡ *cascade08ü¡ş¡ *cascade08ş¡ÿ¡ *cascade08ÿ¡¯¢*cascade08¯¢À¢ *cascade08À¢Ã¢ *cascade08Ã¢Ä¢ *cascade08Ä¢Å¢ *cascade08Å¢É¢*cascade08É¢Í¢ *cascade08Í¢Ï¢ *cascade08Ï¢Ğ¢*cascade08Ğ¢Ñ¢ *cascade08Ñ¢×¢*cascade08×¢Ø¢ *cascade08Ø¢ß¢*cascade08ß¢à¢ *cascade08à¢ã¢*cascade08ã¢•£ *cascade08•£–£*cascade08–£²£ *cascade08²£³£*cascade08³£Â£ *cascade08Â£Æ£*cascade08Æ£Ò£ *cascade08Ò£‡¤*cascade08‡¤¤ *cascade08¤«¤*cascade08«¤Ä¤ *cascade08Ä¤¹¥*cascade08¹¥Ü¥ *cascade08Ü¥İ¥*cascade08İ¥ù¥ *cascade08ù¥„¦ *cascade08„¦£¦ *cascade08£¦®¦*cascade08®¦¯¦ *cascade08¯¦†§*cascade08†§§ *cascade08§Óª *cascade08ÓªÔª*cascade08Ôªóª *cascade08óª–« *cascade08–«ª«*cascade08ª«Ã« *cascade08Ã«Ä«*cascade08Ä«Ô« *cascade08Ô«Ö«*cascade08Ö«×« *cascade08×«Û«*cascade08Û«Ü« *cascade08Ü«ù«*cascade08ù«¬ *cascade08¬‡¬*cascade08‡¬°¬ *cascade08°¬²¬*cascade08²¬¿¬ *cascade08¿¬Ã¬*cascade08Ã¬É¬ *cascade08É¬Ù¬*cascade08Ù¬­ *cascade08­‚­*cascade08‚­‘­ *cascade08‘­™­*cascade08™­­ *cascade08­Ÿ­*cascade08Ÿ­ ­ *cascade08 ­¥­*cascade08¥­§­ *cascade08§­«­*cascade08«­¯­ *cascade08¯­±­*cascade08±­³­ *cascade08³­¶­*cascade08¶­·­ *cascade08·­º­*cascade08º­¼­ *cascade08¼­î­*cascade08î­ı­ *cascade08ı­–®*cascade08–®˜® *cascade08˜®œ®*cascade08œ® ® *cascade08 ®¹®*cascade08¹®½® *cascade08½®Ó®*cascade08Ó®Ô® *cascade08Ô®ê®*cascade08ê®ë® *cascade08ë®í®*cascade08í®î® *cascade08î®ï®*cascade08ï®ğ® *cascade08ğ®÷®*cascade08÷®ø® *cascade08ø®„¯*cascade08„¯†¯ *cascade08†¯¶¯*cascade08¶¯¸¯ *cascade08¸¯¹¯*cascade08¹¯»¯ *cascade08»¯Ë¯*cascade08Ë¯Î¯ *cascade08Î¯Ñ¯*cascade08Ñ¯Ò¯ *cascade08Ò¯Û¯*cascade08Û¯Ü¯ *cascade08Ü¯ê¯*cascade08ê¯ë¯ *cascade08ë¯÷¯*cascade08÷¯ø¯ *cascade08ø¯û¯*cascade08û¯ş¯ *cascade08ş¯°*cascade08°ƒ° *cascade08ƒ°…°*cascade08…°Š° *cascade08Š°¨°*cascade08¨°µ° *cascade08µ°¶°*cascade08¶°¼° *cascade08¼°Î°*cascade08Î°İ° *cascade08İ°¤±*cascade08¤±«± *cascade08«±²±*cascade08²±µ± *cascade08µ±Å±*cascade08Å±Ë± *cascade08Ë±Ì±*cascade08Ì±Í± *cascade08Í±Î±*cascade08Î±Ò± *cascade08Ò±Õ±*cascade08Õ±€² *cascade08€²‚²*cascade08‚²’² *cascade08’²“²*cascade08“²©² *cascade08©²¼²*cascade08¼²½² *cascade08½²¿²*cascade08¿²Á² *cascade08Á²®³*cascade08®³È³ *cascade08È³‚µ*cascade08‚µºµ *cascade08ºµ½µ*cascade08½µ¾µ *cascade08¾µÆµ*cascade08ÆµÇµ *cascade08Çµæµ*cascade08æµçµ *cascade08çµøµ*cascade08øµùµ *cascade08ùµ¶*cascade08¶ƒ¶ *cascade08ƒ¶†¶*cascade08†¶‡¶ *cascade08‡¶Ê¶*cascade08Ê¶Ì¶ *cascade08Ì¶ä¶*cascade08ä¶å¶ *cascade08å¶ë¶*cascade08ë¶ï¶ *cascade08ï¶ñ¶*cascade08ñ¶¶· *cascade08¶···*cascade08··Ì· *cascade08Ì·Î·*cascade08Î·î· *cascade08î·ï·*cascade08ï·ş· *cascade08ş·ÿ·*cascade08ÿ·¸ *cascade08¸˜¸*cascade08˜¸™¸ *cascade08™¸š¸*cascade08š¸›¸ *cascade08›¸©¸*cascade08©¸¬¸ *cascade08¬¸®¸*cascade08®¸°¸ *cascade08°¸·¸*cascade08·¸¸¸ *cascade08¸¸Ã¸*cascade08Ã¸Ö¸ *cascade08Ö¸Ø¸*cascade08Ø¸ï¸ *cascade08ï¸‰¹*cascade08‰¹Ã¹ *cascade08Ã¹Ä¹*cascade08Ä¹Î¹ *cascade08Î¹Şº*cascade08Şºßº *cascade08ßºãº*cascade08ãºäº *cascade08äº÷º*cascade08÷ºÅ» *cascade08Å»¦¼*cascade08¦¼¾¼ *cascade08¾¼Ô¼*cascade08Ô¼Û¼ *cascade08Û¼Ü¼*cascade08Ü¼ë¼ *cascade08ë¼ì¼*cascade08ì¼‚½ *cascade08‚½„½*cascade08„½½ *cascade08½É½*cascade08É½ƒ¾ *cascade08ƒ¾ˆ¾ *cascade08ˆ¾Œ¾ *cascade08Œ¾ßÀ*cascade08ßÀ’Á *cascade08’Á¤Á*cascade08¤Á«Á *cascade08«Á¯Á*cascade08¯ÁÂÁ *cascade08ÂÁÆÁ*cascade08ÆÁ’Â *cascade08’Â“Â*cascade08“Â•Â *cascade08•Â—Â*cascade08—Â›Â *cascade08›ÂœÂ*cascade08œÂÂ *cascade08Â¡Â*cascade08¡Â¢Â *cascade08¢Â£Â*cascade08£Â¤Â *cascade08¤Â¥Â*cascade08¥Â§Â *cascade08§Â©Â*cascade08©Â¬Â *cascade08¬Â¯Â*cascade08¯ÂÆÂ *cascade08ÆÂÇÂ*cascade08ÇÂÈÂ *cascade08ÈÂÊÂ*cascade08ÊÂĞÂ *cascade08ĞÂÕÂ*cascade08ÕÂÖÂ *cascade08ÖÂØÂ*cascade08ØÂÙÂ *cascade08ÙÂÛÂ*cascade08ÛÂÜÂ *cascade08ÜÂİÂ*cascade08İÂŞÂ *cascade08ŞÂäÂ*cascade08äÂåÂ *cascade08åÂóÂ*cascade08óÂ¶Ã *cascade08¶ÃØÃ*cascade08ØÃçÃ *cascade08çÃéÃ*cascade08éÃşÃ *cascade08şÃÍÄ*cascade08ÍÄÚÄ *cascade08ÚÄÛÄ*cascade08ÛÄêÄ *cascade08êÄëÄ*cascade08ëÄÖÅ *cascade08ÖÅ×Å*cascade08×ÅİÅ *cascade08İÅñÅ*cascade08ñÅ‘Æ *cascade08‘Æ«Æ*cascade08«Æ®Æ *cascade08®ÆÁÆ*cascade08ÁÆêÆ *cascade08êÆìÆ*cascade08ìÆíÆ *cascade08íÆñÆ*cascade08ñÆòÆ *cascade08òÆƒÇ*cascade08ƒÇ‹Ç *cascade08‹ÇÇ*cascade08ÇÈÇ *cascade08ÈÇĞÇ*cascade08ĞÇÑÇ *cascade08ÑÇÒÇ*cascade08ÒÇÓÇ *cascade08ÓÇáÇ*cascade08áÇéÇ *cascade08éÇûÇ*cascade08ûÇ¡È *cascade08¡È¢È*cascade08¢È¨È *cascade08¨È¼È*cascade08¼ÈÎÈ *cascade08ÎÈøÈ*cascade08øÈıÈ *cascade08ıÈ€É*cascade08€ÉÉ *cascade08É›É *cascade08›É¹Í*cascade08¹ÍÅÍ *cascade08ÅÍÈÍ*cascade08ÈÍÉÍ *cascade08ÉÍÊÍ*cascade08ÊÍÏÍ *cascade08ÏÍÔÍ*cascade08ÔÍÕÍ *cascade08ÕÍÜÍ*cascade08ÜÍİÍ *cascade08İÍäÍ*cascade08äÍåÍ *cascade08åÍçÍ*cascade08çÍéÍ *cascade08éÍğÍ*cascade08ğÍóÍ *cascade08óÍöÍ*cascade08öÍ÷Í *cascade08÷ÍşÍ*cascade08şÍˆÎ *cascade08ˆÎŒÎ*cascade08ŒÎÎ *cascade08Î“Î*cascade08“Î”Î *cascade08”Î•Î*cascade08•Î–Î *cascade08–Î—Î*cascade08—Î˜Î *cascade08˜ÎªÎ*cascade08ªÎ«Î *cascade08«Î¯Î*cascade08¯Î°Î *cascade08°Î¹Î*cascade08¹ÎºÎ *cascade08ºÎÆÎ*cascade08ÆÎÊÎ *cascade08ÊÎáÎ*cascade08áÎâÎ *cascade08âÎæÎ*cascade08æÎçÎ *cascade08çÎòÎ*cascade08òÎõÎ *cascade08õÎøÎ*cascade08øÎùÎ *cascade08ùÎúÎ*cascade08úÎıÎ *cascade08ıÎ†Ï*cascade08†ÏˆÏ *cascade08ˆÏŠÏ*cascade08ŠÏ‹Ï *cascade08‹Ï”Ï*cascade08”Ï¤Ï *cascade08¤Ï©Ï*cascade08©ÏÁÏ *cascade08ÁÏÆÏ*cascade08ÆÏÌÏ *cascade08ÌÏÑÏ*cascade08ÑÏÒÏ *cascade08ÒÏÖÏ*cascade08ÖÏØÏ *cascade08ØÏÛÏ*cascade08ÛÏëÏ *cascade08ëÏîÏ*cascade08îÏïÏ *cascade08ïÏñÏ*cascade08ñÏ‚Ğ *cascade08‚ĞƒĞ*cascade08ƒĞ‘Ğ *cascade08‘Ğ—Ğ*cascade08—Ğ›Ğ *cascade08›Ğ Ğ*cascade08 Ğ¡Ğ *cascade08¡Ğ®Ğ*cascade08®Ğ°Ğ *cascade08°Ğ±Ğ*cascade08±Ğ²Ğ *cascade08²Ğ³Ğ*cascade08³Ğ´Ğ *cascade08´Ğ·Ğ*cascade08·Ğ»Ğ *cascade08»Ğ½Ğ*cascade08½ĞÄĞ *cascade08ÄĞÔĞ*cascade08ÔĞÕĞ *cascade08ÕĞÖĞ*cascade08ÖĞØĞ *cascade08ØĞÚĞ*cascade08ÚĞİĞ *cascade08İĞŞĞ*cascade08ŞĞßĞ *cascade08ßĞàĞ*cascade08àĞáĞ *cascade08áĞåĞ*cascade08åĞòĞ *cascade08òĞúĞ*cascade08úĞûĞ *cascade08ûĞüĞ*cascade08üĞıĞ *cascade08ıĞšÑ*cascade08šÑÑ *cascade08ÑÑ*cascade08ÑŸÑ *cascade08ŸÑ Ñ*cascade08 Ñ¡Ñ *cascade08¡Ñ©Ñ*cascade08©ÑªÑ *cascade08ªÑ«Ñ*cascade08«Ñ¬Ñ *cascade08¬Ñ­Ñ*cascade08­Ñ®Ñ *cascade08®ÑÆÑ*cascade08ÆÑÊÑ *cascade08ÊÑËÑ*cascade08ËÑÌÑ *cascade08ÌÑÎÑ*cascade08ÎÑÏÑ *cascade08ÏÑĞÑ*cascade08ĞÑÒÑ *cascade08ÒÑÖÑ*cascade08ÖÑ×Ñ *cascade08×ÑÔ*cascade08Ô”Ô *cascade08”ÔËÔ*cascade08ËÔÉÕ *cascade08ÉÕÊÕ*cascade08ÊÕÌÕ *cascade08ÌÕÎÕ*cascade08ÎÕíÕ *cascade08íÕîÕ*cascade08îÕïÕ *cascade08ïÕğÕ*cascade08ğÕñÕ *cascade08ñÕ†Ö*cascade08†Ö‡Ö *cascade08‡ÖŠÖ*cascade08ŠÖÑÖ *cascade08ÑÖ›Ø*cascade08›Ø±Ø *cascade08±Ø²Ø*cascade08²ØÆØ *cascade08ÆØÚØ*cascade08ÚØ›Ù *cascade08›Ù§Ù*cascade08§ÙçÙ *cascade08çÙêÙ*cascade08êÙëÙ *cascade08ëÙıÙ*cascade08ıÙşÙ *cascade08şÙ…Ú*cascade08…Ú†Ú *cascade08†Ú¥Ú*cascade08¥Ú§Ú *cascade08§Ú¨Ú*cascade08¨Ú©Ú *cascade08©ÚÃÚ*cascade08ÃÚÄÚ *cascade08ÄÚØÚ*cascade08ØÚŞÚ *cascade08ŞÚ’Û*cascade08’Û“Û *cascade08“Û¸Û*cascade08¸ÛÿÛ *cascade08ÿÛÓŞ*cascade08ÓŞ×Ş*cascade08×ŞæŞ *cascade08æŞêŞ*cascade08êŞØß *cascade08ØßÚß*cascade08ÚßÛß *cascade08ÛßÜß*cascade08Üßßß *cascade08ßßàß*cascade08àß…à *cascade08…à‰à *cascade08‰à“à*cascade08“à•à *cascade08•à›à *cascade08›à×à*cascade08×àáà *cascade08áà‚á*cascade08‚áƒá *cascade08ƒá†á*cascade08†á‡á *cascade08‡á‹á*cascade08‹áŒá *cascade08Œáá*cascade08á‘á *cascade08‘á›á*cascade08›áµá *cascade08µá¼á*cascade08¼á½á *cascade08½áÉá*cascade08ÉáÊá *cascade08Êá‹â*cascade08‹âËâ *cascade08Ëâ×â*cascade08×âëâ *cascade08
ëâşâşâ€ã *cascade08€ã±ã *cascade08±ã·ã*cascade08·ãÛã *cascade08ÛãÜã*cascade08Üãïã *cascade08ïãğã*cascade08ğãöã *cascade08öãøã*cascade08øãùã *cascade08ùãüã*cascade08üãıã *cascade08ıã‚ä*cascade08‚äƒä *cascade08ƒä‡ä*cascade08‡äˆä *cascade08ˆä™ä*cascade08™ä¡ä *cascade08¡ä³ä*cascade08³ä·ä *cascade08·äÀä*cascade08ÀäÁä *cascade08ÁäÃä*cascade08ÃäÄä *cascade08ÄäÇä*cascade08ÇäÈä *cascade08ÈäÉä*cascade08ÉäÊä *cascade08ÊäËä*cascade08ËäÌä *cascade08ÌäÑä*cascade08ÑäÒä *cascade08Òäåä*cascade08åäæä *cascade08æäñä*cascade08ñäòä *cascade08òäå*cascade08å‘å *cascade08‘å“å*cascade08“å”å *cascade08”å•å*cascade08•å´å *cascade08´åµå*cascade08µåÅå *cascade08ÅåÆå*cascade08ÆåÌå *cascade08ÌåØå*cascade08ØåÜå *cascade08ÜåŞå*cascade08Şåàå *cascade08àåæå*cascade08æåçå *cascade08çåƒæ*cascade08ƒæ„æ *cascade08„æ…æ*cascade08…æ†æ *cascade08†æ‰æ*cascade08‰ææ *cascade08æ‘æ*cascade08‘æ’æ *cascade08’æ“æ*cascade08“æ•æ *cascade08•æ—æ*cascade08—ææ *cascade08æŸæ*cascade08Ÿæ¡æ *cascade08¡æ£æ*cascade08£æ¤æ *cascade08¤æµæ*cascade08µæ¶æ *cascade08¶æ¼æ*cascade08¼æ½æ *cascade08½æ¾æ*cascade08¾æÀæ *cascade08ÀæÂæ*cascade08ÂæÃæ *cascade08ÃæÑæ*cascade08ÑæÒæ *cascade08ÒæÖæ*cascade08Öæ×æ *cascade08×æâæ*cascade08âæææ *cascade08ææîæ*cascade08îæïæ *cascade08ïæóæ*cascade08óæôæ *cascade08ôæúæ*cascade08úæûæ *cascade08ûæÿæ*cascade08ÿæç *cascade08ç‘ç *cascade08‘ç’ç*cascade08’ç”ç *cascade08
”ç§ç§ç©ç *cascade08©çªç *cascade08ªç­ç*cascade08­ç®ç *cascade08®ç³ç*cascade08³ç´ç *cascade08´ç·ç*cascade08·ç¸ç *cascade08¸çÆç*cascade08ÆçÇç *cascade08ÇçÌç*cascade08ÌçÍç *cascade08ÍçÎç*cascade08ÎçĞç *cascade08ĞçÔç*cascade08ÔçÕç *cascade08ÕçÛç*cascade08Ûçáç *cascade08áçâç*cascade08âçãç *cascade08ãçåç*cascade08åççç *cascade08ççéç*cascade08éçëç *cascade08ëçíç*cascade08íçğç *cascade08ğçŒè*cascade08Œèè *cascade08è¡è*cascade08¡èÄè *cascade08ÄèÅè*cascade08ÅèÊè *cascade08ÊèÙè *cascade08Ùè¨ë *cascade08¨ë©ë*cascade08©ëîì *cascade08îìí*cascade08í²î *cascade08²îÄî*cascade08Äîòï *cascade08òï‚ğ*cascade08‚ğ²ğ *cascade08²ğ´ğ *cascade08´ğãğ*cascade08ãğñ *cascade08ñûò *cascade08ûò°ó*cascade08°ó¹ÿ *cascade08¹ÿ¼ÿ*cascade08¼ÿ½ÿ *cascade08½ÿ¿ÿ*cascade08¿ÿÂÿ *cascade08ÂÿÃÿ*cascade08ÃÿÊÿ *cascade08ÊÿÚÿ*cascade08ÚÿÛÿ *cascade08ÛÿÜÿ*cascade08Üÿİÿ *cascade08İÿŞÿ*cascade08Şÿßÿ *cascade08ßÿáÿ*cascade08áÿäÿ *cascade08äÿèÿ*cascade08èÿíÿ *cascade08íÿòÿ*cascade08òÿóÿ *cascade08óÿõÿ*cascade08õÿüÿ *cascade08üÿÿÿ*cascade08ÿÿ¾‚ *cascade08¾‚Á‚ *cascade08Á‚Ä‚ *cascade08Ä‚Í‚ *cascade0829file:///d:/erandRunning-front/pages/user/order/create.vue