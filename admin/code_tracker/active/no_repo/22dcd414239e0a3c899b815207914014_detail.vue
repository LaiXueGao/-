ÿz<template>
	<view class="container">
		<!-- è®¢å•çŠ¶æ€ -->
		<view class="status-section">
			<view class="status-icon">
				<text class="status-emoji">{{getStatusEmoji()}}</text>
			</view>
			<view class="status-info">
				<text class="status-text">{{getStatusText()}}</text>
				<text class="status-desc">{{getStatusDesc()}}</text>
			</view>
		</view>

		<!-- é…é€è¿›åº¦ -->
		<view class="progress-section">
			<view class="section-title">é…é€è¿›åº¦</view>
			<view class="progress-steps">
				<view 
					class="step-item" 
					:class="{'active': step.status === 'completed', 'current': step.status === 'current'}"
					v-for="(step, index) in progressSteps" 
					:key="index"
				>
					<view class="step-icon">
						<text v-if="step.status === 'completed'">âœ“</text>
						<text v-else>{{index + 1}}</text>
					</view>
					<view class="step-content">
						<text class="step-title">{{step.title}}</text>
						<text class="step-time" v-if="step.time">{{step.time}}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- è®¢å•ä¿¡æ¯ -->
		<view class="info-section">
			<view class="section-title">è®¢å•ä¿¡æ¯</view>
			<view class="info-item">
				<text class="info-label">è®¢å•ç¼–å·</text>
				<text class="info-value">{{ orderInfo.orderNo }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">æœåŠ¡ç±»å‹</text>
				<text class="info-value">{{ orderInfo.serviceType }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">ä¸‹å•æ—¶é—´</text>
				<text class="info-value">{{ orderInfo.createTime }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">ç‰©å“åç§°</text>
				<text class="info-value">{{ orderInfo.goodsName }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">ç‰©å“æè¿°</text>
				<text class="info-value">{{ orderInfo.remark }}</text>
			</view>
			<view class="info-item" v-if="orderInfo.pickupCode">
				<text class="info-label">å–ä»¶ç </text>
				<text class="info-value">{{ orderInfo.pickupCode }}</text>
			</view>
		</view>

		<!-- å–ä»¶ä¿¡æ¯ -->
		<view class="info-section">
			<view class="section-title">å–ä»¶ä¿¡æ¯</view>
			<view class="info-item">
				<text class="info-label">å–ä»¶åœ°å€</text>
				<text class="info-value">{{ orderInfo.pickupAddr }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">è”ç³»äºº</text>
				<text class="info-value">{{ orderInfo.pickupContact }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">è”ç³»ç”µè¯</text>
				<text class="info-value">{{ orderInfo.pickupPhone }}</text>
			</view>
		</view>

		<!-- æ”¶è´§ä¿¡æ¯ -->
		<view class="info-section">
			<view class="section-title">æ”¶è´§ä¿¡æ¯</view>
			<view class="info-item">
				<text class="info-label">æ”¶è´§åœ°å€</text>
				<text class="info-value">{{ orderInfo.deliveryAddr }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">æ”¶è´§äºº</text>
				<text class="info-value">{{ orderInfo.deliveryContact }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">è”ç³»ç”µè¯</text>
				<text class="info-value">{{ orderInfo.deliveryPhone }}</text>
			</view>
		</view>

		<!-- é…é€å‘˜ä¿¡æ¯ -->
		<view class="info-section" v-if="orderStatus >= 2">
			<view class="section-title">é…é€å‘˜ä¿¡æ¯</view>
			<view class="delivery-info">
				<view class="delivery-avatar">
					<image src="/static/logo.png" mode="aspectFill"></image>
				</view>
				<view class="delivery-detail">
					<text class="delivery-name">{{ orderInfo.riderName }}</text>
					<text class="delivery-phone">è”ç³»ç”µè¯ï¼š{{ orderInfo.riderPhone }}</text>
					<view class="delivery-rating">
						<text class="rating-stars">â­â­â­â­â­</text>
						<text class="rating-text">5.0åˆ†</text>
					</view>
				</view>
				<view class="delivery-actions">
					<button class="action-btn" @click="callDelivery">ç”µè¯è”ç³»</button>
					<button class="action-btn" @click="chatDelivery">åœ¨çº¿æ²Ÿé€š</button>
				</view>
			</view>
		</view>

		<!-- è´¹ç”¨ä¿¡æ¯ -->
		<view class="info-section">
			<view class="section-title">è´¹ç”¨ä¿¡æ¯</view>
			<view class="info-item">
				<text class="info-label">åŸºç¡€è´¹ç”¨</text>
				<text class="info-value">Â¥{{ orderInfo.baseFee || '0.00' }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">å°è´¹</text>
				<text class="info-value">Â¥{{ orderInfo.tip || '0.00' }}</text>
			</view>
			<view class="info-item total">
				<text class="info-label">åˆè®¡</text>
				<text class="info-value">Â¥{{ orderInfo.amount }}</text>
			</view>
		</view>

		<!-- æ“ä½œæŒ‰é’® -->
		<view class="action-section">
			<button class="action-btn cancel" v-if="orderStatus === 1" @click="cancelOrder">å–æ¶ˆè®¢å•</button>
			<button class="action-btn primary" v-if="orderStatus === 4" @click="evaluateOrder">è¯„ä»·è®¢å•</button>
			<button class="action-btn primary" v-if="orderStatus >= 2 && orderStatus <= 3" @click="contactDelivery">è”ç³»é…é€å‘˜</button>
			<button class="action-btn secondary" v-if="orderStatus !== 1" @click="goToComplaint">æŠ•è¯‰/å”®å</button>
			<button class="action-btn secondary" @click="viewMap">æŸ¥çœ‹åœ°å›¾</button>
		</view>
	</view>
</template>

<script>
	// import request from '@/utils/request.js'
	import orderApi from '@/api/order.js'
	
	export default {
		data() {
			return {
				orderId: '',
				orderStatus: 1, // é»˜è®¤ä¸ºå¾…æ¥å•
				orderInfo: {}, // å®Œæ•´è®¢å•ä¿¡æ¯
				progressSteps: []
			}
		},
		onLoad(options) {
			if (options.id) {
				this.orderId = options.id;
				this.loadOrderDetail();
			}
		},
		methods: {
			loadOrderDetail() {
				uni.showLoading({ title: 'åŠ è½½ä¸­...' });
				
				orderApi.getDetail(this.orderId).then(res => {
					uni.hideLoading();
					
                    // Parse addresses
                    let pickup = {}, delivery = {};
                    try {
                        const pJson = res.pickupAddress || res.pickup_address_json || res.pickupAddressJson; 
                        // Note: backend 'detail' might behave differently than 'list'. 
                        // If backend returns keys like 'pickupAddress' with JSON string, or just string.
                        // Based on user snippet: data.put("pickupAddress", order.getPickupAddressJson());
                        // So res.pickupAddress IS likely the JSON string or object.
                        
                        pickup = pJson ? (typeof pJson === 'string' ? JSON.parse(pJson) : pJson) : {};
                        
                        const dJson = res.deliveryAddress || res.delivery_address_json || res.deliveryAddressJson;
                        delivery = dJson ? (typeof dJson === 'string' ? JSON.parse(dJson) : dJson) : {};
                    } catch(e) {
                        console.error("Address Parse Error", e);
                    }

					this.orderInfo = {
						...res,
						// Map addresses with fallback
						pickupAddr: ((pickup.addressName || pickup.address || '') + ' ' + (pickup.detailAddress || '')).trim() || 'æŸ¥çœ‹è¯¦æƒ…',
                        pickupContact: pickup.contactName || pickup.name || pickup.userName || 'è”ç³»äºº',
                        pickupPhone: pickup.contactPhone || pickup.phone || 'ç”µè¯',
                        
                        deliveryAddr: ((delivery.addressName || delivery.address || '') + ' ' + (delivery.detailAddress || '')).trim() || 'æŸ¥çœ‹è¯¦æƒ…',
                        deliveryContact: delivery.contactName || delivery.name || delivery.userName || 'è”ç³»äºº',
                        deliveryPhone: delivery.contactPhone || delivery.phone || 'ç”µè¯',
                        
                        orderNo: res.id, // Using ID as OrderNo if not explicitly provided
                        createTime: res.createTime || res.created_at,
                        serviceType: this.getTypeName(res.serviceType),
                        remark: res.remark || 'æ— ',
                        goodsName: res.remark || this.getTypeName(res.serviceType), // Fallback
						riderName: res.riderName || 'æœªåˆ†é…',
						riderPhone: res.riderPhone || '',
                        amount: res.amount || res.totalAmount
					};
					this.orderStatus = res.status; 
					
					// å¤„ç†è¿›åº¦æ¡
					if (res.logs && res.logs.length > 0) {
						this.progressSteps = res.logs.map(log => ({
							title: log.description || log.content, 
							time: log.createTime || log.created_at, 
							status: 'completed' // Logs are history, so usually completed
						}));
					} else {
                        // If no logs, synthetically create "Created" step
                        this.progressSteps = [
                            { title: 'è®¢å•å·²æäº¤', time: this.orderInfo.createTime, status: 'completed' }
                        ];
                    }
				}).catch(err => {
					uni.hideLoading();
					uni.showToast({ title: 'åŠ è½½å¤±è´¥', icon: 'none' });
				});
			},
            getTypeName(type) {
                const names = { 1: 'ä»£æ‹¿å¿«é€’', 2: 'ä»£ä¹°åˆé¤', 3: 'ä»£ä¹°å’–å•¡', 4: 'è¶…å¸‚ä»£è´­' };
                return names[type] || 'è·‘è…¿æœåŠ¡';
            },
			getStatusEmoji() {
				const statusEmojis = {
					1: 'â°', // å¾…æ¥å•
					2: 'ğŸ›µ', // å·²æ¥å•
					3: 'ğŸšš', // é…é€ä¸­
					4: 'âœ…', // å·²å®Œæˆ
					5: 'âŒ'  // å·²å–æ¶ˆ
				};
				return statusEmojis[this.orderStatus] || 'ğŸ“¦';
			},
			getStatusText() {
				const statusTexts = {
					1: 'å¾…æ¥å•',
					2: 'å·²æ¥å•',
					3: 'é…é€ä¸­',
					4: 'å·²å®Œæˆ',
					5: 'å·²å–æ¶ˆ'
				};
				return statusTexts[this.orderStatus] || 'æœªçŸ¥çŠ¶æ€';
			},
			getStatusDesc() {
				const statusDescs = {
					1: 'æ‚¨çš„è®¢å•æ­£åœ¨ç­‰å¾…é…é€å‘˜æ¥å•',
					2: 'é…é€å‘˜å·²æ¥å•ï¼Œæ­£åœ¨å‰å¾€å–ä»¶',
					3: 'é…é€å‘˜å·²å–ä»¶ï¼Œæ­£åœ¨é…é€ä¸­',
					4: 'è®¢å•å·²å®Œæˆï¼Œæ„Ÿè°¢æ‚¨çš„ä½¿ç”¨',
					5: 'è®¢å•å·²å–æ¶ˆ'
				};
				return statusDescs[this.orderStatus] || '';
			},
			cancelOrder() {
				uni.showModal({
					title: 'æç¤º',
					content: 'ç¡®å®šè¦å–æ¶ˆè¯¥è®¢å•å—ï¼Ÿ',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: 'å–æ¶ˆä¸­...' });
							
							orderApi.cancel(this.orderId, 'ç”¨æˆ·ä¸»åŠ¨å–æ¶ˆ').then(() => {
								uni.hideLoading();
								this.orderStatus = 5; // Cancelled
								uni.showToast({ title: 'è®¢å•å·²å–æ¶ˆ', icon: 'success' });
								this.loadOrderDetail(); // Reload to refresh logs
							}).catch(err => {
								uni.hideLoading();
								// Error handled by request
							});
						}
					}
				});
			},
			evaluateOrder() {
				uni.navigateTo({
					url: '/pages/user/profile/evaluation?orderId=' + this.orderId
				});
			},
			contactDelivery() {
				uni.navigateTo({
					url: '/pages/user/assistant/chat?type=delivery&orderId=' + this.orderId
				});
			},
			callDelivery() {
				// Should use real phone from orderInfo
				const phone = this.orderInfo.riderPhone || '13712344321';
				uni.makePhoneCall({
					phoneNumber: phone
				});
			},
			chatDelivery() {
				uni.navigateTo({
					url: '/pages/user/assistant/chat?type=delivery&orderId=' + this.orderId
				});
			},
			viewMap() {
				uni.showToast({
					title: 'åœ°å›¾åŠŸèƒ½å¼€å‘ä¸­',
					icon: 'none'
				});
			},
			goToComplaint() {
				uni.navigateTo({
					url: `/pages/user/profile/complaint-submit?orderId=${this.orderId}`
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		padding: 15px;
		background-color: #F5F5F5;
		min-height: 100vh;
	}

	/* è®¢å•çŠ¶æ€ */
	.status-section {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 12px;
		padding: 20px;
		display: flex;
		align-items: center;
		margin-bottom: 15px;
		color: #FFFFFF;
	}

	.status-icon {
		width: 60px;
		height: 60px;
		border-radius: 50%;
		background-color: rgba(255, 255, 255, 0.2);
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 15px;
	}

	.status-emoji {
		font-size: 30px;
	}

	.status-info {
		flex: 1;
	}

	.status-text {
		font-size: 18px;
		font-weight: 600;
		margin-bottom: 5px;
		display: block;
	}

	.status-desc {
		font-size: 14px;
		opacity: 0.9;
	}

	/* é…é€è¿›åº¦ */
	.progress-section {
		background-color: #FFFFFF;
		border-radius: 12px;
		padding: 15px;
		margin-bottom: 15px;
	}

	.section-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 15px;
		padding-left: 8px;
		border-left: 4px solid #FF6B35;
	}

	.progress-steps {
		position: relative;
	}

	.step-item {
		display: flex;
		align-items: flex-start;
		margin-bottom: 20px;
		position: relative;
	}

	.step-item:last-child {
		margin-bottom: 0;
	}

	.step-item:not(:last-child)::after {
		content: '';
		position: absolute;
		left: 19px;
		top: 40px;
		width: 2px;
		height: calc(100% + 10px);
		background-color: #EEEEEE;
		z-index: 1;
	}

	.step-item.completed:not(:last-child)::after {
		background-color: #FF6B35;
	}

	.step-icon {
		width: 40px;
		height: 40px;
		border-radius: 50%;
		background-color: #F5F5F5;
		color: #999999;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 14px;
		font-weight: 600;
		margin-right: 15px;
		z-index: 2;
		position: relative;
	}

	.step-item.active .step-icon {
		background-color: #FF6B35;
		color: #FFFFFF;
	}

	.step-item.completed .step-icon {
		background-color: #FF6B35;
		color: #FFFFFF;
	}

	.step-content {
		flex: 1;
		padding-top: 5px;
	}

	.step-title {
		font-size: 14px;
		color: #333333;
		margin-bottom: 5px;
		display: block;
	}

	.step-time {
		font-size: 12px;
		color: #999999;
		display: block;
	}

	/* ä¿¡æ¯åŒºåŸŸ */
	.info-section {
		background-color: #FFFFFF;
		border-radius: 12px;
		padding: 15px;
		margin-bottom: 15px;
	}

	.info-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 12px 0;
		border-bottom: 1px solid #F5F5F5;
	}

	.info-item:last-child {
		border-bottom: none;
	}

	.info-item.total {
		padding-top: 15px;
		border-top: 1px solid #F5F5F5;
		margin-top: 5px;
	}

	.info-label {
		font-size: 14px;
		color: #666666;
	}

	.info-value {
		font-size: 14px;
		color: #333333;
		font-weight: 500;
	}

	.info-item.total .info-value {
		color: #FF6B35;
		font-weight: 600;
		font-size: 16px;
	}

	/* é…é€å‘˜ä¿¡æ¯ */
	.delivery-info {
		display: flex;
		align-items: center;
	}

	.delivery-avatar {
		width: 60px;
		height: 60px;
		border-radius: 50%;
		overflow: hidden;
		margin-right: 15px;
	}

	.delivery-avatar image {
		width: 100%;
		height: 100%;
	}

	.delivery-detail {
		flex: 1;
	}

	.delivery-name {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 5px;
		display: block;
	}

	.delivery-phone {
		font-size: 14px;
		color: #666666;
		margin-bottom: 5px;
		display: block;
	}

	.delivery-rating {
		display: flex;
		align-items: center;
	}

	.rating-stars {
		font-size: 12px;
		margin-right: 5px;
	}

	.rating-text {
		font-size: 12px;
		color: #666666;
	}

	.delivery-actions {
		display: flex;
		flex-direction: column;
		gap: 8px;
	}

	/* æ“ä½œæŒ‰é’®åŒºåŸŸ */
	.action-section {
		display: flex;
		justify-content: space-between;
		gap: 10px;
		margin-top: 20px;
		padding: 0 5px;
	}

	.action-btn {
		flex: 1;
		height: 44px;
		line-height: 44px;
		text-align: center;
		border-radius: 22px;
		font-size: 14px;
		font-weight: 500;
		border: none;
	}

	.action-btn.primary {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
	}

	.action-btn.secondary {
		background-color: #F5F5F5;
		color: #333333;
	}

	.action-btn.cancel {
		background-color: #FFFFFF;
		color: #666666;
		border: 1px solid #EEEEEE;
	}
</style>â	 *cascade08â	ù	*cascade08ù	ö
 *cascade08ö
‘*cascade08‘ *cascade08¥*cascade08¥¦ *cascade08¦¨*cascade08¨¥ *cascade08¥¾*cascade08¾» *cascade08»Ñ*cascade08Ñş *cascade08şš*cascade08šç *cascade08ç*cascade08ò *cascade08òŒ*cascade08Œ† *cascade08†£*cascade08£  *cascade08 »*cascade08»¬ *cascade08¬È*cascade08ÈÂ *cascade08Âá*cascade08áŞ *cascade08Şû*cascade08ûñ *cascade08ñŠ*cascade08ŠÃ *cascade08Ãİ*cascade08İ»! *cascade08»!Õ!*cascade08Õ!Ø! *cascade08Ø!Ü!*cascade08Ü!Õ" *cascade08Õ"ë"*cascade08ë"î" *cascade08î"ò"*cascade08ò"ñ# *cascade08ñ#ı#*cascade08ı#ş# *cascade08ş#‡$*cascade08‡$Ş' *cascade08Ş'Í(Í() *cascade08)¡)*cascade08¡)É) *cascade08É)ò)*cascade08ò)ë, *cascade08ë,ì,*cascade08ì,í, *cascade08í,î,*cascade08î,ï, *cascade08ï,ó,*cascade08ó,÷, *cascade08÷,ø,*cascade08ø,ı, *cascade08ı,ş,*cascade08ş,·- *cascade08·-õ-*cascade08õ-ö- *cascade08ö-Ğ/*cascade08Ğ/Ñ/ *cascade08Ñ/í/*cascade08í/ï/ *cascade08ï/ñ/*cascade08ñ/ò/ *cascade08ò/ª1*cascade08ª1¯1 *cascade08¯1ù1*cascade08ù1ú1 *cascade08ú12*cascade082‘2 *cascade08‘2æ2*cascade08æ2ç2 *cascade08ç2ë2*cascade08ë2ì2 *cascade08ì2í2*cascade08í2î2 *cascade08î2ğ2*cascade08ğ2ò2 *cascade08ò2õ2*cascade08õ2ö2 *cascade08ö2†3*cascade08†3‡3 *cascade08‡3“3*cascade08“3”3 *cascade08”3œ3*cascade08œ33 *cascade083Œ6*cascade08Œ6›6 *cascade08›6²6 *cascade08²6¸6*cascade08¸6»6 *cascade08»6¼6*cascade08¼6½6 *cascade08½6¾6*cascade08¾6Æ6 *cascade08Æ6È6*cascade08È6É6 *cascade08É6Ê6*cascade08Ê6Ë6 *cascade08Ë6Î6*cascade08Î6Ï6 *cascade08Ï6Ö6*cascade08Ö6×6 *cascade08×6İ6*cascade08İ6é6 *cascade08é6ë6*cascade08ë6ù6 *cascade08ù6ı6*cascade08ı6“7 *cascade08“7 7*cascade08 7§7 *cascade08§7ª7*cascade08ª7«7 *cascade08«7®7*cascade08®7´7 *cascade08´7Ã7*cascade08Ã7ø7 *cascade08ø7ú7 *cascade08ú7û7*cascade08û7ü7 *cascade08ü7ª8*cascade08ª8¬8 *cascade08¬8²8*cascade08²8³8 *cascade08³8Ø9 *cascade08Ø9Ú9*cascade08Ú9ê9 *cascade08ê9î9*cascade08î9ï9 *cascade08ï9ş9*cascade08ş9: *cascade08:†: *cascade08†:“:*cascade08“:›: *cascade08›:œ: *cascade08œ:Ÿ:*cascade08Ÿ: : *cascade08 :£:*cascade08£:§: *cascade08§:¨: *cascade08¨:©: *cascade08©:¸:*cascade08¸:ï: *cascade08ï:ñ: *cascade08ñ:ò:*cascade08ò:ó: *cascade08ó:§;*cascade08§;©; *cascade08©;İ<*cascade08İ<á< *cascade08á<ø<*cascade08ø<ù< *cascade08ù<î=*cascade08î=ï= *cascade08ï=Œ>*cascade08Œ>> *cascade08>¦?*cascade08¦?§? *cascade08§?®?*cascade08®?²? *cascade08²?¼?*cascade08¼?½? *cascade08½?ğ?*cascade08ğ?ñ? *cascade08ñ?ú?*cascade08ú?û? *cascade08û?©@*cascade08©@¬@ *cascade08¬@³@*cascade08³@´@ *cascade08´@¸@*cascade08¸@¹@ *cascade08¹@Å@*cascade08Å@Æ@ *cascade08Æ@ä@*cascade08ä@æ@ *cascade08æ@ì@*cascade08ì@ò@ *cascade08ò@ô@*cascade08ô@B *cascade08BB*cascade08BŸB *cascade08ŸB·B *cascade08·BÉB*cascade08ÉBÎB *cascade08ÎBÏB *cascade08ÏBëB*cascade08ëBîB *cascade08îBóB*cascade08óBôB *cascade08ôBúB*cascade08úBûB *cascade08ûBÿB*cascade08ÿB€C *cascade08€CC*cascade08CƒC *cascade08ƒC‹C*cascade08‹CŒC *cascade08ŒCC*cascade08CC *cascade08CC*cascade08C‘C *cascade08‘C”C*cascade08”C•C *cascade08•C–C*cascade08–C›C *cascade08›C C*cascade08 C¢C *cascade08¢C©C*cascade08©CªC *cascade08ªCØC*cascade08ØCÙC *cascade08ÙCæC*cascade08æCèC *cascade08èCôC*cascade08ôCõC *cascade08õCD*cascade08DD *cascade08D˜D*cascade08˜DšD *cascade08šDœD*cascade08œDD *cascade08DŸD*cascade08ŸD D *cascade08 D¢D*cascade08¢D¦D *cascade08¦DìD*cascade08ìDíD *cascade08íDîD*cascade08îDïD *cascade08ïDôD*cascade08ôDõD *cascade08õDE*cascade08E‡E *cascade08‡EˆE*cascade08ˆE•E *cascade08•E—E*cascade08—E™E *cascade08™E°E*cascade08°E²E *cascade08²EÆE*cascade08ÆE¾F *cascade08¾F‘H*cascade08‘H§P *cascade08§P«P*cascade08«P±P *cascade08±P²P*cascade08²P¾P *cascade08¾P¿P*cascade08¿PÀP *cascade08ÀPÔP*cascade08ÔPÃU *cascade08ÃU­V*cascade08­VÓV *cascade08ÓVØV*cascade08ØVÄX *cascade08ÄXÅY*cascade08ÅYÿz *cascade0829file:///d:/erandRunning-front/pages/user/order/detail.vue