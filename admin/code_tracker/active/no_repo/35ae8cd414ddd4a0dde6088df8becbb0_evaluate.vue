Ù”<template>
	<view class="container">
		<!-- é¡¶éƒ¨è®¢å•å¡ç‰‡ -->
		<view class="order-info-card" v-if="orderDetail.id">
			<view class="card-header" @click="goToDetail">
				<view class="header-left">
					<text class="service-icon">{{ orderDetail.typeIcon }}</text>
					<text class="service-name">{{ orderDetail.typeName }}</text>
				</view>
				<view class="header-right">
					<text class="price">Â¥{{ orderDetail.fee }}</text>
					<text class="arrow">></text>
				</view>
			</view>
			
			<view class="card-content">
				<view class="info-row">
					<text class="label">ç‰©å“ï¼š</text>
					<text class="value">{{ orderDetail.itemName }}</text>
				</view>
				<view class="info-row">
					<text class="label">å–ä»¶åœ°å€ï¼š</text>
					<text class="value">{{ orderDetail.pickupAddress }}</text>
				</view>
				<view class="info-row">
					<text class="label">æ”¶è´§åœ°å€ï¼š</text>
					<text class="value">{{ orderDetail.deliveryAddress }}</text>
				</view>
				
				<view class="time-row">
					<view class="times">
						<text class="time">{{ orderDetail.createTime }}</text>
						<text class="time">å®Œæˆæ—¶é—´ï¼š{{ orderDetail.finishTime || '-' }}</text>
					</view>
					<view class="contact-btn" @click.stop="contactCourier">
						è”ç³»
					</view>
				</view>
			</view>
		</view>

		<!-- é…é€å‘˜å¡ç‰‡ (Always Show) -->
		<view class="courier-card">
			<image class="courier-avatar" :src="orderDetail.courierAvatar || '/static/default-avatar.png'" mode="aspectFill"></image>
			<view class="courier-info">
				<text class="courier-name">æœ¬å•é…é€å‘˜ï¼š{{ orderDetail.courierName || 'æœªè®°å½•' }}</text>
				<view class="courier-stats" v-if="orderDetail.courierName && orderDetail.courierName !== 'æš‚æ— é…é€å‘˜'">
					<text class="stat-score">æœåŠ¡è¯„åˆ† {{ orderDetail.courierScore || '0.0' }}</text>
					<text class="divider">|</text>
					<text class="stat-count">å·²å®Œæˆ {{ orderDetail.courierCount || '0' }} å•</text>
				</view>
				<view class="courier-stats" v-else>
					<text style="font-size: 12px; color: #ccc;">æš‚æ— é…é€å‘˜è¯¦ç»†ä¿¡æ¯</text>
				</view>
			</view>
			<view class="courier-contact-btn" @click.stop="contactCourier">
				è”ç³»
			</view>
		</view>

		<!-- è¯„ä»·åŒºåŸŸ -->
		<view class="evaluation-card">
			<view class="eval-header">
				<text class="eval-title">è¯·å¯¹æœ¬æ¬¡æœåŠ¡è¿›è¡Œè¯„ä»·</text>
				<view class="sparkles">âœ¨</view>
			</view>

			<!-- æ˜Ÿçº§è¯„åˆ† -->
			<view class="stars-container">
				<view 
					class="star-item" 
					v-for="i in 5" 
					:key="i"
					@click="setScore(i)"
				>
					<!-- Removed text content to fix visual glitch where text overlaid image -->
					<text class="star-icon" :class="{ 'active': i <= score }"></text>
				</view>
			</view>

			<!-- è¯„ä»·æ ‡ç­¾ -->
			<view class="tags-container">
				<view 
					class="tag-item" 
					v-for="(tag, index) in evalTags" 
					:key="index"
					:class="{ 'active': selectedTags.includes(tag) }"
					@click="toggleTag(tag)"
				>
					{{ tag }}
				</view>
			</view>

			<!-- è¾“å…¥æ¡† -->
			<view class="input-wrapper">
				<textarea 
					class="eval-textarea" 
					placeholder="è¯·åˆ†äº«ä½ çš„è·‘è…¿ä½“éªŒï¼Œ5å­—ä»¥ä¸Šå¯è·å¾—ç§¯åˆ†" 
					placeholder-style="color:#999;font-size:14px;"
					v-model="content"
					maxlength="200"
				></textarea>
				<text class="word-count">{{ content.length }}/6</text>
			</view>

			<!-- å›¾ç‰‡ä¸Šä¼  -->
			<view class="upload-wrapper">
				<view 
					class="image-item" 
					v-for="(img, index) in images" 
					:key="index"
				>
					<image :src="img" mode="aspectFill" @click="previewImage(index)"></image>
					<view class="close-icon" @click.stop="deleteImage(index)">Ã—</view>
				</view>
				<view class="upload-btn" @click="chooseImage" v-if="images.length < 4">
					<text class="plus-icon">+</text>
				</view>
			</view>
		</view>

		<!-- åº•éƒ¨æäº¤æŒ‰é’® -->
		<view class="footer-bar">
			<button class="submit-btn" @click="submitEvaluation">æäº¤è¯„ä»·</button>
		</view>
	</view>
</template>

<script>
	import orderApi from '@/api/order.js'
	import commonApi from '@/api/common.js'

	export default {
		data() {
			return {
				orderId: '',
				orderDetail: {
                    courierName: 'æ ¡å›­é£æ¯›è…¿',
                }, 
				score: 5, // é»˜è®¤5æ˜Ÿ
				content: '',
				images: [],
				// Reduced to 3 tags as requested
				evalTags: ['æ€åº¦å‹å¥½', 'å‡†æ—¶åˆ°è¾¾', 'æœåŠ¡å‘¨åˆ°'],
				selectedTags: []
			}
		},
		onLoad(options) {
			this.orderId = options.orderId || '';
			if (this.orderId) {
				this.loadOrderDetail();
			} else {
				// No mock data - show empty state or handle error
				uni.showToast({ title: 'å‚æ•°é”™è¯¯', icon: 'none' });
			}
		},
	methods: {
			loadOrderDetail() {
				uni.showLoading({ title: 'åŠ è½½ä¸­...' });
				orderApi.getDetail(this.orderId).then(res => {
					uni.hideLoading();
					this.orderDetail = { ...this.orderDetail, ...this.mapOrder(res) };
				}).catch(err => {
					uni.hideLoading();
					uni.showToast({ title: 'è·å–è®¢å•è¯¦æƒ…å¤±è´¥', icon: 'none' });
				});
			},
			mapOrder(order) {
				// Helper to safely parse JSON
				const tryParse = (str) => {
					if (!str) return null;
					if (typeof str === 'object') return str;
					try {
						// Only try parsing if it looks like an object/array
						if (str.trim().startsWith('{') || str.trim().startsWith('[')) {
							return JSON.parse(str);
						}
					} catch (e) {}
					return null;
				};

				// Try to get structured data from dedicate JSON fields first, then try the flat fields
				const pickupObj = tryParse(order.pickupAddressJson) || 
								  tryParse(order.pickup_address_json) || 
								  tryParse(order.pickupAddress) || 
								  tryParse(order.pickup_address) || {};
								  
				const deliveryObj = tryParse(order.deliveryAddressJson) || 
									tryParse(order.delivery_address_json) || 
									tryParse(order.deliveryAddress) || 
									tryParse(order.delivery_address) || {};

				// Extract readable string from object (supporting multiple common structures)
				const formatAddress = (obj, rawFallback) => {
					if (!obj || Object.keys(obj).length === 0) return rawFallback || 'æš‚æ— åœ°å€ä¿¡æ¯';
					
					// Case 1: Standard structure { addressName/address, detailAddress }
					const basicAddr = obj.addressName || obj.address || '';
					const detail = obj.detailAddress || obj.detail_address || obj.detail || '';
					
					// Case 2: Screenshot structure { name, phone, address: "Full Address" }
					// If 'address' contains the full string, use it.
					
					const fullAddr = (basicAddr + ' ' + detail).trim();
					
					// If the parsed object has valid content, use it. Otherwise use raw string (if not JSON)
					return fullAddr || rawFallback || 'æš‚æ— åœ°å€ä¿¡æ¯';
				};

				// Clean up time string (remove 'T' and milliseconds if present)
				const formatTime = (timeStr) => {
					if (!timeStr) return '';
					return timeStr.replace('T', ' ').split('.')[0];
				};
				
				// Identify raw strings (if they are NOT JSON strings, use them as fallback)
				const isJsonStr = (str) => typeof str === 'string' && str.trim().startsWith('{');
				const rawPickup = (!isJsonStr(order.pickupAddress) ? order.pickupAddress : '') || '';
				const rawDelivery = (!isJsonStr(order.deliveryAddress) ? order.deliveryAddress : '') || '';

				return {
					id: order.id,
					typeIcon: this.getTypeIcon(order.serviceType || order.service_type) || 'ğŸ“¦',
					typeName: this.getTypeName(order.serviceType || order.service_type) || 'è·‘è…¿æœåŠ¡',
					itemName: order.remark || order.item_name || 'æš‚æ— ç‰©å“æè¿°',
					
					pickupAddress: formatAddress(pickupObj, rawPickup),
					deliveryAddress: formatAddress(deliveryObj, rawDelivery),
					
					fee: order.totalAmount || order.total_amount || order.amount || '0',
					createTime: formatTime(order.createTime || order.create_time),
					finishTime: formatTime(order.finishTime || order.finish_time),
					
					// Use strictly real data from backend
					courierName: order.courierName || order.courier_name || '', 
					courierAvatar: order.courierAvatar || '', 
					courierScore: order.courierScore ? String(order.courierScore).replace(/[^0-9.]/g, '') : '0.0',
					courierCount: order.courierCount || '0'
				};
			},
// ... keep existing methods ...
			getTypeIcon(type) {
				const icons = { 1: 'ğŸ“¦', 2: 'ğŸŸ', 3: 'â˜•', 4: 'ğŸ›’' };
				return icons[type];
			},
			getTypeName(type) {
				const names = { 1: 'ä»£æ‹¿å¿«é€’', 2: 'ä»£ä¹°åˆé¤', 3: 'ä»£ä¹°å’–å•¡', 4: 'è¶…å¸‚ä»£è´­' };
				return names[type];
			},
			setScore(s) {
				this.score = s;
			},
			toggleTag(tag) {
				const index = this.selectedTags.indexOf(tag);
				if (index > -1) {
					this.selectedTags.splice(index, 1);
				} else {
					this.selectedTags.push(tag);
				}
			},
			chooseImage() {
				uni.chooseImage({
					count: 4 - this.images.length,
					success: (res) => {
						uni.showLoading({ title: 'ä¸Šä¼ ä¸­...' });
						// Mock upload for now or use real API
						const promises = res.tempFilePaths.map(path => commonApi.upload(path));
						Promise.all(promises).then(urls => {
							uni.hideLoading();
							this.images = [...this.images, ...urls];
						}).catch(() => {
							uni.hideLoading();
							// For demo/offline dev
							// this.images = [...this.images, ...res.tempFilePaths];
						});
					}
				});
			},
			deleteImage(index) {
				this.images.splice(index, 1);
			},
			previewImage(index) {
				uni.previewImage({
					urls: this.images,
					current: index
				});
			},
			contactCourier() {
				uni.showToast({ title: 'è”ç³»åŠŸèƒ½å¼€å‘ä¸­', icon: 'none' });
			},
			goToDetail() {
				// Prevent navigation if data is incomplete mock
				if (this.orderDetail.id) {
					uni.navigateTo({
						url: '/pages/user/order/detail?id=' + this.orderDetail.id
					});
				}
			},
			submitEvaluation() {
				if (this.score === 0) {
                    uni.showToast({ title: 'è¯·ç‚¹å‡»æ˜Ÿæ˜Ÿè¯„åˆ†', icon: 'none' });
                    return;
                }
				
				uni.showLoading({ title: 'æäº¤ä¸­...' });
				
                // Prepare dta
				const data = {
					orderId: this.orderId,
					score: this.score,
                    // If backend expects tags concatenated in content:
					content: this.content + (this.selectedTags.length ? (' #' + this.selectedTags.join(' #')) : ''),
                    // If backend expects images as JSON string or array (CommonApi usually handles uploads returning URLs)
                    // We send the array of URLs directly if backend supports, or JSON string
					images: JSON.stringify(this.images),
                    // If backend supports tags field
					tags: this.selectedTags 
				};
                
                console.log('Submitting evaluation:', data);
				
				orderApi.evaluate(data).then(res => {
					uni.hideLoading();
					uni.showToast({ title: 'è¯„ä»·æˆåŠŸ', icon: 'success' });
					setTimeout(() => {
						uni.navigateBack();
					}, 1500);
				}).catch(err => {
					uni.hideLoading();
                    console.error('Evaluation failed:', err);
                    const msg = err.data?.msg || err.errMsg || 'æäº¤å¤±è´¥ï¼Œè¯·é‡è¯•';
                    uni.showToast({ title: msg, icon: 'none' });
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #F8F9FA;
		padding: 12px;
		padding-bottom: 80px;
	}

	/* è®¢å•å¡ç‰‡ - æµ…æ©™è‰²èƒŒæ™¯ */
	.order-info-card {
		background-color: #FFF8F5; /* ç±»ä¼¼æˆªå›¾çš„æµ…è‰² */
		border-radius: 16px;
		padding: 16px;
		margin-bottom: 12px;
	}

	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding-bottom: 12px;
		border-bottom: 1px solid rgba(0,0,0,0.03);
		margin-bottom: 12px;
	}

	.header-left {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.service-icon {
		font-size: 20px;
	}

	.service-name {
		font-size: 16px;
		font-weight: 600;
		color: #333;
	}

	.header-right {
		display: flex;
		align-items: center;
		gap: 4px;
	}

	.price {
		font-size: 18px;
		font-weight: 600;
		color: #FF6B35;
	}

	.arrow {
		font-size: 14px;
		color: #999;
	}

	.card-content {
		display: flex;
		flex-direction: column;
		gap: 8px;
	}

	.info-row {
		display: flex;
		font-size: 13px;
		line-height: 1.4;
	}

	.label {
		color: #666;
		flex-shrink: 0;
	}

	.value {
		color: #333;
		flex: 1;
		
		overflow: hidden;
		text-overflow: ellipsis;
	}
	
	.time-row {
		display: flex;
		justify-content: space-between;
		align-items: flex-end;
		margin-top: 8px;
	}
	
	.times {
		display: flex;
		flex-direction: column;
		gap: 4px;
	}
	
	.time {
		font-size: 12px;
		color: #999;
	}
	
	.contact-btn {
		background-color: #F2EBE9;
		color: #666;
		font-size: 12px;
		padding: 4px 12px;
		border-radius: 4px;
	}

	/* é…é€å‘˜å¡ç‰‡ */
	.courier-card {
		background-color: #FFFFFF;
		border-radius: 16px;
		padding: 16px;
		margin-bottom: 12px;
		display: flex;
		align-items: center;
		padding-right: 12px;
	}

	.courier-avatar {
		width: 48px;
		height: 48px;
		border-radius: 50%;
		margin-right: 12px;
		background-color: #eee;
	}

	.courier-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.courier-name {
		font-size: 15px;
		font-weight: 600;
		color: #333;
		margin-bottom: 4px;
	}

	.courier-stats {
		display: flex;
		align-items: center;
		font-size: 12px;
		color: #999;
	}

	.stat-score {
		color: #FF6B35;
		margin-right: 6px;
	}
	
	.divider {
		margin-right: 6px;
		color: #ddd;
	}

	.courier-contact-btn {
		background: linear-gradient(90deg, #FF6B35 0%, #FF9F5A 100%);
		color: #FFF;
		font-size: 13px;
		padding: 6px 16px;
		border-radius: 20px;
		font-weight: 500;
	}

	/* è¯„ä»·å¡ç‰‡ */
	.evaluation-card {
		background-color: #FFFFFF;
		border-radius: 16px;
		padding: 20px;
		margin-bottom: 20px;
	}

	.eval-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20px;
	}

	.eval-title {
		font-size: 16px;
		font-weight: 600;
		color: #333;
	}
	
	.sparkles {
		font-size: 18px;
	}

	/* æ˜Ÿæ˜Ÿ */
	.stars-container {
		display: flex;
		gap: 16px;
		margin-bottom: 24px;
	}

	.star-icon {
		display: block;
		width: 32px;
		height: 32px;
		background-size: contain;
		background-repeat: no-repeat;
		/* Default Gray Star SVG (Rounded) */
		background-image: url("data:image/svg+xml,%3Csvg width='32' height='32' viewBox='0 0 32 32' fill='none' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M14.0734 3.78465C14.673 2.57011 16.3989 2.57011 16.9984 3.78465L19.9678 9.79518C20.2059 10.2774 20.666 10.6116 21.1982 10.689L27.8315 11.6527C29.1706 11.8473 29.7042 13.4891 28.7354 14.4332L23.9363 19.1105C23.5513 19.4858 23.3756 20.0267 23.4665 20.5562L24.5991 27.1611C24.8277 28.4946 23.4312 29.509 22.2335 28.8795L16.3014 25.7606C15.8255 25.5104 15.2464 25.5104 14.7705 25.7606L8.83833 28.8795C7.64062 29.509 6.24419 28.4946 6.47278 27.1611L7.60537 20.5562C7.69624 20.0267 7.52048 19.4858 7.13554 19.1105L2.33644 14.4332C1.36768 13.4891 1.90124 11.8473 3.24035 11.6527L9.87369 10.689C10.4059 10.6116 10.8659 10.2774 11.104 9.79518L14.0734 3.78465Z' fill='%23E0E0E0'/%3E%3C/svg%3E");
		transition: transform 0.2s;
	}

	.star-icon.active {
		/* Orange Star SVG (Rounded) */
		background-image: url("data:image/svg+xml,%3Csvg width='32' height='32' viewBox='0 0 32 32' fill='none' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M14.0734 3.78465C14.673 2.57011 16.3989 2.57011 16.9984 3.78465L19.9678 9.79518C20.2059 10.2774 20.666 10.6116 21.1982 10.689L27.8315 11.6527C29.1706 11.8473 29.7042 13.4891 28.7354 14.4332L23.9363 19.1105C23.5513 19.4858 23.3756 20.0267 23.4665 20.5562L24.5991 27.1611C24.8277 28.4946 23.4312 29.509 22.2335 28.8795L16.3014 25.7606C15.8255 25.5104 15.2464 25.5104 14.7705 25.7606L8.83833 28.8795C7.64062 29.509 6.24419 28.4946 6.47278 27.1611L7.60537 20.5562C7.69624 20.0267 7.52048 19.4858 7.13554 19.1105L2.33644 14.4332C1.36768 13.4891 1.90124 11.8473 3.24035 11.6527L9.87369 10.689C10.4059 10.6116 10.8659 10.2774 11.104 9.79518L14.0734 3.78465Z' fill='%23FF8800'/%3E%3C/svg%3E");
	}
	
	.star-icon:active {
		transform: scale(1.2);
	}

	/* æ ‡ç­¾ */
	.tags-container {
		display: flex;
		flex-wrap: wrap;
		gap: 10px;
		margin-bottom: 20px;
	}

	.tag-item {
		padding: 6px 16px;
		background-color: #F5F7FA;
		color: #666;
		font-size: 13px;
		border-radius: 20px;
		transition: all 0.2s;
	}

	.tag-item.active {
		background-color: #FFF0E6; /* Light orange bg */
		color: #FF6B35; /* Orange text */
		font-weight: 500;
	}

	/* è¾“å…¥æ¡†åŒºåŸŸ */
	.input-wrapper {
		background-color: #F9FAFC;
		border-radius: 12px;
		padding: 12px;
		position: relative;
		margin-bottom: 16px;
		border: 1px solid #F0F0F0;
	}

	.eval-textarea {
		width: 100%;
		height: 80px;
		font-size: 14px;
		color: #333;
		line-height: 1.5;
	}

	.word-count {
		position: absolute;
		right: 12px;
		bottom: 12px;
		font-size: 12px;
		color: #999;
	}

	/* å›¾ç‰‡ä¸Šä¼  */
	.upload-wrapper {
		display: flex;
		gap: 12px;
	}

	.image-item {
		width: 70px;
		height: 70px;
		position: relative;
		border-radius: 8px;
		overflow: hidden;
	}

	.image-item image {
		width: 100%;
		height: 100%;
	}

	.close-icon {
		position: absolute;
		top: 0;
		right: 0;
		width: 18px;
		height: 18px;
		background: rgba(0,0,0,0.4);
		color: white;
		display: flex;
		align-items: center;
		justify-content: center;
		border-bottom-left-radius: 6px;
		font-size: 14px;
	}

	.upload-btn {
		width: 70px;
		height: 70px;
		border: 1px dashed #DDD;
		border-radius: 8px;
		display: flex;
		align-items: center;
		justify-content: center;
		background-color: #FAFAFA;
		color: #CCC;
		font-size: 30px;
		font-weight: 300;
	}

	.plus-icon {
		/* Font size handled in parent for better centering */
		margin-top: -4px; /* Optical adjustment */
	}

	/* åº•éƒ¨æ  */
	.footer-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background: #FFF;
		padding: 12px 20px;
		padding-bottom: calc(12px + env(safe-area-inset-bottom));
		box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
	}

	.submit-btn {
		background: linear-gradient(90deg, #FF6B35 0%, #FF9F5A 100%);
		color: #FFF;
		border-radius: 25px;
		height: 44px;
		line-height: 44px;
		font-size: 16px;
		font-weight: 600;
	}
	
	.submit-btn:active {
		opacity: 0.9;
	}
</style>
. *cascade08.4*cascade084: *cascade08:@*cascade08@[ *cascade08[`*cascade08`q *cascade08qy*cascade08y‚ *cascade08‚×*cascade08×ã *cascade08ãô*cascade08ôù *cascade08ùû*cascade08ûü *cascade08üı*cascade08ış *cascade08ş€*cascade08€ *cascade08 *cascade08 ¡ *cascade08¡±*cascade08±¼ *cascade08¼Ë*cascade08ËÚ *cascade08ÚŠ*cascade08Š— *cascade08—£*cascade08£¨ *cascade08¨ª*cascade08ª« *cascade08«¬*cascade08¬­ *cascade08­Õ*cascade08Õ× *cascade08×Ø*cascade08Øá *cascade08áâ*cascade08âä *cascade08äå*cascade08åî *cascade08îø*cascade08øü *cascade08ü‚*cascade08‚ƒ *cascade08ƒ‡*cascade08‡ˆ *cascade08ˆ“*cascade08“” *cascade08”œ*cascade08œŸ *cascade08Ÿ¡*cascade08¡² *cascade08²´*cascade08´µ *cascade08µÃ*cascade08ÃÄ *cascade08ÄÇ*cascade08ÇÈ *cascade08Èà*cascade08àá *cascade08áñ*cascade08ñó *cascade08óô*cascade08ôõ *cascade08õ„*cascade08„† *cascade08†Š*cascade08Š‹ *cascade08‹*cascade08 *cascade08–*cascade08–— *cascade08— *cascade08 £ *cascade08£±*cascade08±Ã *cascade08ÃÅ*cascade08ÅÆ *cascade08ÆÔ*cascade08ÔÕ *cascade08ÕÚ*cascade08ÚÛ *cascade08Ûâ*cascade08âã *cascade08ãä*cascade08äæ *cascade08æü*cascade08üş *cascade08şÿ*cascade08ÿ *cascade08›*cascade08›œ *cascade08œ¢*cascade08¢£ *cascade08£¸*cascade08¸¹ *cascade08¹İ*cascade08İß *cascade08ßá*cascade08áâ *cascade08âï*cascade08ïğ *cascade08ğò*cascade08òó *cascade08óõ*cascade08õö *cascade08öş*cascade08şÿ *cascade08ÿ€*cascade08€‚ *cascade08‚‘*cascade08‘š *cascade08š›*cascade08›¬ *cascade08¬º*cascade08º» *cascade08»¾*cascade08¾¿ *cascade08¿Ö*cascade08Ö× *cascade08×ä*cascade08äå *cascade08å…*cascade08…† *cascade08†›*cascade08›œ *cascade08œ´*cascade08´µ *cascade08µ¾*cascade08¾Æ *cascade08ÆÙ*cascade08ÙÛ *cascade08Ûã*cascade08ãä *cascade08äñ*cascade08ñò *cascade08òõ*cascade08õö *cascade08ö‘	*cascade08‘	“	 *cascade08“	¦	*cascade08¦	¨	 *cascade08¨	ª	*cascade08ª	¬	 *cascade08¬	­	 *cascade08­	º	 *cascade08º	¼	*cascade08¼	Ë	 *cascade08Ë	Í	*cascade08Í	Ú	 *cascade08Ú	î	*cascade08î	ğ	 *cascade08ğ	ø	*cascade08ø	ù	 *cascade08ù	ş	*cascade08ş	ÿ	 *cascade08ÿ	Œ
 *cascade08Œ
’
*cascade08’
È
 *cascade08È
ß
 *cascade08ß
í
*cascade08í
 *cascade08û *cascade08ûÿ *cascade08ÿˆ*cascade08ˆŠ *cascade08Š´ *cascade08´„*cascade08„Í *cascade08ÍÒ *cascade08ÒÓ*cascade08ÓÖ *cascade08ÖË *cascade08ËÒ*cascade08ÒØ *cascade08Ø¡ *cascade08¡Ç*cascade08ÇÈ *cascade08ÈÎ*cascade08Î× *cascade08×ã*cascade08ãî *cascade08î’ *cascade08’“ *cascade08“ *cascade08 ¡ *cascade08¡°*cascade08°± *cascade08±Ã*cascade08ÃÄ *cascade08ÄÔ*cascade08ÔÕ *cascade08Õ*cascade08Ÿ *cascade08Ÿø*cascade08øğ *cascade08ğÃÃ *cascade08º*cascade08ºÊ *cascade08ÊË*cascade08ËÌ *cascade08ÌÒ*cascade08ÒÓ *cascade08ÓÔ*cascade08ÔÖ *cascade08Öî*cascade08îğ *cascade08ğñ*cascade08ñò *cascade08òü*cascade08üş *cascade08ş…*cascade08…ˆ *cascade08ˆŠ*cascade08ŠŒ *cascade08Œ•*cascade08•– *cascade08–˜*cascade08˜™ *cascade08™›*cascade08›œ *cascade08œ¤*cascade08¤¥ *cascade08¥¦*cascade08¦¬ *cascade08¬¶*cascade08¶¸ *cascade08¸Á*cascade08ÁÈ *cascade08ÈË*cascade08ËÌ *cascade08ÌÍ*cascade08ÍÏ *cascade08ÏÕ*cascade08ÕØ *cascade08ØÙ*cascade08ÙÛ *cascade08Ûİ*cascade08İŞ *cascade08Şß*cascade08ßà *cascade08àã*cascade08ãä *cascade08äç*cascade08çè *cascade08èí*cascade08íğ *cascade08ğ€*cascade08€ *cascade08…*cascade08…† *cascade08†Š*cascade08Š‹ *cascade08‹•*cascade08•› *cascade08›¬*cascade08¬µ *cascade08µ¶*cascade08¶Ã *cascade08ÃÄ*cascade08ÄÑ *cascade08ÑÔ*cascade08ÔÚ *cascade08ÚÛ*cascade08Ûê *cascade08êë*cascade08ëì *cascade08ìî*cascade08îğ *cascade08ğò*cascade08òó *cascade08óö*cascade08öû *cascade08ûü*cascade08ü‹ *cascade08‹Œ*cascade08Œ™ *cascade08™›*cascade08›¨ *cascade08¨©*cascade08©º *cascade08ºÆ*cascade08ÆÉ *cascade08ÉÏ*cascade08ÏÕ *cascade08Õñ*cascade08ñù *cascade08ù¯*cascade08¯Æ *cascade08ÆÇ*cascade08ÇØ *cascade08ØÙ*cascade08Ùí *cascade08íî*cascade08îï *cascade08ïğ*cascade08ğñ *cascade08ñó*cascade08óœ *cascade08œ*cascade08Ÿ *cascade08Ÿ *cascade08 ¡ *cascade08¡£*cascade08£¦ *cascade08¦§*cascade08§´ *cascade08´µ*cascade08µĞ *cascade08ĞÑ*cascade08Ñæ *cascade08æç*cascade08çè *cascade08èê*cascade08êë *cascade08ëì*cascade08ì¸ *cascade08¸¹*cascade08¹º *cascade08º¼*cascade08¼¾ *cascade08¾Á*cascade08Áç *cascade08çè*cascade08è *cascade08¤*cascade08¤Å *cascade08ÅÈ*cascade08ÈÉ *cascade08ÉË*cascade08Ëæ! *cascade08æ!ô! *cascade08ô!»"*cascade08»"¾" *cascade08¾"Ä" *cascade08Ä"Ë" *cascade08Ë"Ì"*cascade08Ì"Í" *cascade08Í"Û"*cascade08Û"„# *cascade08„#«#*cascade08«#²#*cascade08²#µ# *cascade08µ#ì# *cascade08ì#î# *cascade08î#ü#*cascade08ü#Ë$ *cascade08Ë$‚% *cascade08‚%‹% *cascade08‹%%*cascade08%’% *cascade08’%“%*cascade08“%% *cascade08%%*cascade08%¤% *cascade08¤%¥%*cascade08¥%ª% *cascade08ª%«%*cascade08«%¬% *cascade08¬%­% *cascade08­%¯% *cascade08¯%´% *cascade08´%º% *cascade08º%¼% *cascade08¼%¿% *cascade08¿%À% *cascade08À%Á%*cascade08Á%Ã% *cascade08Ã%É% *cascade08É%Ê% *cascade08Ê%Ë%*cascade08Ë%Ì% *cascade08Ì%Ğ%*cascade08Ğ%Ñ% *cascade08Ñ%Ò% *cascade08Ò%Ó% *cascade08Ó%Ô% *cascade08Ô%Ö%*cascade08Ö%Ú% *cascade08Ú%Û%*cascade08Û%ß% *cascade08ß%ë%*cascade08ë%î% *cascade08î%ï% *cascade08ï%ğ% *cascade08ğ%ñ% *cascade08ñ%ò%*cascade08ò%õ% *cascade08õ%ö%*cascade08ö%÷% *cascade08÷%ø%*cascade08ø%ü% *cascade08ü%ı%*cascade08ı%ş% *cascade08ş%„& *cascade08„&Š& *cascade08Š&Œ& *cascade08Œ&Í&*cascade08Í&Î& *cascade08Î&Ø&*cascade08Ø&Û& *cascade08Û&Ü&*cascade08Ü&İ& *cascade08İ&ø&*cascade08ø&ù& *cascade08ù&ü&*cascade08ü&ı& *cascade08ı&’'*cascade08’'“' *cascade08“'›'*cascade08›'' *cascade08'Ÿ'*cascade08Ÿ' ' *cascade08 '¥'*cascade08¥'¦' *cascade08¦'¨'*cascade08¨'ª' *cascade08ª'¼'¼'½' *cascade08½'Ó'*cascade08Ó'Ô' *cascade08Ô'İ'*cascade08İ'Ş' *cascade08Ş'æ'*cascade08æ'ç' *cascade08ç'ì'*cascade08ì'í' *cascade08í'((‚( *cascade08‚(ƒ(*cascade08ƒ(„( *cascade08„(((( *cascade08(Ÿ(*cascade08Ÿ( ( *cascade08 (±(±(²( *cascade08²(î(*cascade08î(ï( *cascade08ï(€)*cascade08€)…) *cascade08…)©) *cascade08©)°)*cascade08°)¶) *cascade08¶)Ê)*cascade08Ê)Ì) *cascade08Ì)Í)*cascade08Í)Î) *cascade08Î)Ò)*cascade08Ò)Ó) *cascade08Ó)ç)*cascade08ç)è) *cascade08è)ƒ**cascade08ƒ*‡* *cascade08‡*‰**cascade08‰*‹* *cascade08‹*À**cascade08À*Á* *cascade08Á*È**cascade08È*Ê* *cascade08Ê*Î**cascade08Î*Ï* *cascade08Ï*Ó**cascade08Ó*Ô* *cascade08Ô*Ö**cascade08Ö*×* *cascade08×*Ú**cascade08Ú*İ* *cascade08İ*û**cascade08û*ı* *cascade08ı*•+*cascade08•+–+ *cascade08–+¦+*cascade08¦+§+ *cascade08§+¶+*cascade08¶+¼+ *cascade08¼+À+*cascade08À+Á+ *cascade08Á+Â+ *cascade08Â+Å+*cascade08Å+Æ+ *cascade08Æ+Ë+*cascade08Ë+Ì+ *cascade08Ì+è+*cascade08è+é+ *cascade08é+í+*cascade08í+î+ *cascade08î+ñ+*cascade08ñ+ú+ *cascade08ú+ü+*cascade08ü+ş+ *cascade08ş+,*cascade08,‚, *cascade08‚,„,*cascade08„,…, *cascade08…,,*cascade08,, *cascade08,‘,*cascade08‘,—, *cascade08—,Û,*cascade08Û,ß, *cascade08ß,î,*cascade08î,ô, *cascade08ô,ö, *cascade08ö,û, *cascade08û,ƒ-*cascade08ƒ-†- *cascade08†--*cascade08-- *cascade08- - *cascade08 -¦- *cascade08¦-§-*cascade08§-«- *cascade08«-À-*cascade08À-Ù- *cascade08Ù-».*cascade08».Ã. *cascade08Ã.Î.*cascade08Î.Õ. *cascade08Õ.ß.*cascade08ß.â. *cascade08â.ë.*cascade08ë./ *cascade08/„/ *cascade08„/…/*cascade08…/‰/ *cascade08‰//*cascade08/µ/ *cascade08µ/¸/ *cascade08¸/½/*cascade08½/¿/ *cascade08¿/À/*cascade08À/Å/ *cascade08Å/Î/*cascade08Î/Ï/ *cascade08Ï/Ñ/*cascade08Ñ/Ò/ *cascade08Ò/Ş/*cascade08Ş/ß/ *cascade08ß/ã/*cascade08ã/å/ *cascade08å/ç/*cascade08ç/è/ *cascade08è/ê/*cascade08ê/ë/ *cascade08ë/ö/*cascade08ö/ø/ *cascade08ø/ú/*cascade08ú/û/ *cascade08û/€0 *cascade08€0”0*cascade08”0—0 *cascade08—0™0*cascade08™0Ÿ0 *cascade08Ÿ0¡0*cascade08¡0¥0 *cascade08¥0³0*cascade08³0´0 *cascade08´0·0*cascade08·0¸0 *cascade08¸0¼0*cascade08¼0½0 *cascade08½0Á0*cascade08Á0Â0 *cascade08Â0Ä0*cascade08Ä0Å0 *cascade08Å0Ë0*cascade08Ë0Ì0 *cascade08Ì0Í0*cascade08Í0Î0 *cascade08Î0Ñ0*cascade08Ñ0Ò0 *cascade08Ò0Õ0*cascade08Õ0Ö0 *cascade08Ö0×0*cascade08×0Ø0 *cascade08Ø0Û0*cascade08Û0Ü0 *cascade08Ü0İ0*cascade08İ0Ş0 *cascade08Ş0ß0*cascade08ß0à0 *cascade08à0â0*cascade08â0ã0 *cascade08ã0å0*cascade08å0ë0 *cascade08ë0ï0*cascade08ï0ò0 *cascade08ò0ú0*cascade08ú0ü0 *cascade08ü0ş0*cascade08ş0ÿ0 *cascade08ÿ0†1*cascade08†1‡1 *cascade08‡1‹1*cascade08‹1Œ1 *cascade08Œ11*cascade081‘1 *cascade08‘1 1*cascade08 1¢1 *cascade08¢1¤1*cascade08¤1¥1 *cascade08¥1¦1 *cascade08¦1¨1 *cascade08¨1©1*cascade08©1­1 *cascade08­1¯1*cascade08¯1°1 *cascade08°1½1*cascade08½1¾1 *cascade08¾1Î1*cascade08Î1Ñ1 *cascade08Ñ1Ù1*cascade08Ù1Ú1 *cascade08Ú1ê1*cascade08ê1ë1 *cascade08ë1ƒ2*cascade08ƒ2…2 *cascade08…2Š2*cascade08Š22 *cascade082“2*cascade08“2”2 *cascade08”2•2*cascade08•2–2 *cascade08–2—2*cascade08—2™2 *cascade08™2›2*cascade08›2œ2 *cascade08œ2©2*cascade08©2ª2 *cascade08ª2«2*cascade08«2¬2 *cascade08¬2±2*cascade08±2¼2 *cascade08¼2Å2*cascade08Å2Æ2 *cascade08Æ2Ê2*cascade08Ê2Ë2 *cascade08Ë2Í2*cascade08Í2Ô2 *cascade08Ô2Õ2*cascade08Õ2×2 *cascade08×2Ø2*cascade08Ø2â2 *cascade08â2é2*cascade08é2ê2 *cascade08ê2ë2*cascade08ë2î2 *cascade08î2ñ2*cascade08ñ2ò2 *cascade08ò2ó2 *cascade08ó23 *cascade083„3*cascade08„3‹3 *cascade08‹33 *cascade0833*cascade083’3 *cascade08’3•3 *cascade08•3™3 *cascade08™3š3*cascade08š3 3 *cascade08 3¡3*cascade08¡3©3 *cascade08©3¬3*cascade08¬3¾3 *cascade08¾3Á3*cascade08Á3Ô3 *cascade08Ô3â3*cascade08â3ë3 *cascade08ë3ÿ3*cascade08ÿ3€4 *cascade08€4†4*cascade08†4‡4 *cascade08‡4•4*cascade08•4–4 *cascade08–4¨4*cascade08¨4©4 *cascade08©4ª4*cascade08ª4«4 *cascade08«4²4*cascade08²4³4 *cascade08³4µ4*cascade08µ4¶4 *cascade08¶4Õ4*cascade08Õ4Ø4 *cascade08Ø4â4*cascade08â4ä4 *cascade08ä45*cascade085’5 *cascade08’5¥5*cascade08¥5§5 *cascade08§5ª5*cascade08ª5«5 *cascade08«5¯5*cascade08¯5°5 *cascade08°5Ê5*cascade08Ê5Ë5 *cascade08Ë5Î5*cascade08Î5Ï5 *cascade08Ï5Ñ5*cascade08Ñ5Ò5 *cascade08Ò5Ö5*cascade08Ö5×5 *cascade08×5Ø5*cascade08Ø5Ù5 *cascade08Ù5Û5*cascade08Û5Ü5 *cascade08Ü5á5*cascade08á5â5 *cascade08â5¬6*cascade08¬6±6 *cascade08±6À6*cascade08À6Ä6 *cascade08Ä6î6*cascade08î6ï6 *cascade08ï6ö6*cascade08ö6÷6 *cascade08÷6ø6*cascade08ø6ù6 *cascade08ù6ü6*cascade08ü6ı6 *cascade08ı6‡7*cascade08‡7ˆ7 *cascade08ˆ77*cascade0877 *cascade087’7*cascade08’7”7 *cascade08”7›7*cascade08›7œ7 *cascade08œ7¢7*cascade08¢7¥7 *cascade08¥7²7*cascade08²7³7 *cascade08³7´7*cascade08´7µ7 *cascade08µ7ë7*cascade08ë7õ7 *cascade08õ7³8*cascade08³8¼8 *cascade08¼8ı8*cascade08ı8„9 *cascade08„99*cascade089‘9 *cascade08‘9¶9*cascade08¶9¼9 *cascade08¼9Á9*cascade08Á9Â9 *cascade08Â9Ü9*cascade08Ü9ô9 *cascade08ô9€:*cascade08€:“: *cascade08“:”:*cascade08”:•: *cascade08•:–:*cascade08–:£: *cascade08£:¤:*cascade08¤:«: *cascade08«:±:*cascade08±:Ñ: *cascade08Ñ:İ:*cascade08İ:ò: *cascade08ò:ó:*cascade08ó:ô: *cascade08ô:õ:*cascade08õ:„; *cascade08„;…;*cascade08…;Œ; *cascade08Œ;’;*cascade08’;š; *cascade08š;»; *cascade08»;¼; *cascade08¼;ì; *cascade08ì;‚<*cascade08‚<‰< *cascade08‰<‹< *cascade08‹<<*cascade08<‘< *cascade08‘<Ä< *cascade08Ä<Ú<*cascade08Ú<Ş< *cascade08Ş<à< *cascade08à<ì<*cascade08ì<î< *cascade08î<=*cascade08== *cascade08=¢=*cascade08¢=£= *cascade08£=µ=*cascade08µ=·= *cascade08·=¾= *cascade08¾=Å=*cascade08Å=Ô= *cascade08Ô=×=*cascade08×=Ø= *cascade08Ø=Ù= *cascade08Ù=Ú= *cascade08Ú=İ=*cascade08İ=Ş= *cascade08Ş=ã=*cascade08ã=ä= *cascade08ä=ì=*cascade08ì=î= *cascade08î=ñ=*cascade08ñ=ö= *cascade08ö=÷=*cascade08÷=ø= *cascade08ø=ş= *cascade08ş=€>*cascade08€>> *cascade08>…>*cascade08…>†> *cascade08†>> *cascade08>—>*cascade08—>˜> *cascade08˜>š>*cascade08š>›> *cascade08›>>*cascade08>Ÿ> *cascade08Ÿ> > *cascade08 >¡> *cascade08¡>¢> *cascade08¢>ª>*cascade08ª>¬> *cascade08¬>¯>*cascade08¯>±> *cascade08±>¶> *cascade08¶>·>*cascade08·>¸> *cascade08¸>¿>*cascade08¿>Ê> *cascade08Ê>Ë> *cascade08Ë>×> *cascade08×>í>*cascade08í>ò> *cascade08ò>ó> *cascade08ó>‚?*cascade08‚?‡? *cascade08‡?ˆ?*cascade08ˆ?‰? *cascade08‰?? *cascade08?¨?*cascade08¨?Í? *cascade08Í?Î?*cascade08Î?â? *cascade08â?í?*cascade08í?’@ *cascade08’@“@*cascade08“@–@ *cascade08–@¢@*cascade08¢@¥@ *cascade08¥@¦@*cascade08¦@¨@ *cascade08¨@©@ *cascade08©@«@*cascade08«@­@ *cascade08­@±@*cascade08±@²@ *cascade08²@³@*cascade08³@´@ *cascade08´@µ@*cascade08µ@¶@ *cascade08¶@·@*cascade08·@¸@ *cascade08¸@¼@ *cascade08¼@¾@*cascade08¾@¿@ *cascade08¿@À@*cascade08À@Á@ *cascade08Á@Å@*cascade08Å@Æ@ *cascade08Æ@Ç@ *cascade08Ç@È@*cascade08È@Ê@ *cascade08Ê@Ï@*cascade08Ï@ñ@ *cascade08ñ@‡A*cascade08‡AˆA *cascade08ˆAŠA *cascade08ŠA‹A*cascade08‹AA *cascade08A A*cascade08 A¡A *cascade08¡A´A*cascade08´AµA *cascade08µA·A*cascade08·A¸A *cascade08¸A»A *cascade08»A¼A*cascade08¼AĞA *cascade08ĞAÑA *cascade08ÑA×A*cascade08×AäA *cascade08äAíA*cascade08íAÿA *cascade08ÿA”B*cascade08”B•B *cascade08•BšB*cascade08šBœB *cascade08œBB*cascade08BB *cascade08BŸB*cascade08ŸB£B *cascade08£B¨B*cascade08¨BÍB *cascade08ÍBÎB*cascade08ÎBÏB *cascade08ÏBÖB *cascade08ÖBŞB *cascade08ŞB€C*cascade08€C…C *cascade08…C‡C*cascade08‡CˆC *cascade08ˆCC*cascade08CC *cascade08C”C*cascade08”C•C *cascade08•CåC*cascade08åCæC *cascade08æCéC*cascade08éCëC *cascade08ëCîC*cascade08îCïC *cascade08ïCˆD*cascade08ˆD‰D *cascade08‰D™D*cascade08™DšD *cascade08šDşD*cascade08şDÿD *cascade08ÿD†E*cascade08†E‡E *cascade08‡E¢E*cascade08¢E£E *cascade08£E¤E*cascade08¤E²E *cascade08²EºE*cascade08ºE»E *cascade08»EßE*cascade08ßEâE *cascade08âEéE*cascade08éEñE *cascade08ñE«F*cascade08«F­F *cascade08­FÃF*cascade08ÃFÄF *cascade08ÄFôF*cascade08ôFöF *cascade08öFüF*cascade08üFıF *cascade08ıF„G*cascade08„GªH *cascade08ªHØH*cascade08ØHÙJ *cascade08ÙJäJ *cascade08äJæJ*cascade08æJçJ *cascade08çJèJ *cascade08èJéJ *cascade08éJêJ *cascade08êJëJ*cascade08ëJìJ *cascade08ìJíJ*cascade08íJîJ *cascade08îJğJ*cascade08ğJûJ *cascade08ûJıJ *cascade08ıJşJ*cascade08şJÿJ *cascade08ÿJK*cascade08KK *cascade08K—K*cascade08—K˜K *cascade08˜K™K*cascade08™K›K *cascade08›K§K*cascade08§K¨K *cascade08¨K©K*cascade08©KªK *cascade08ªK°K*cascade08°KŒM *cascade08ŒMM*cascade08MM *cascade08M‘M*cascade08‘M’M *cascade08’M”M*cascade08”M•M *cascade08•M–M*cascade08–M—M *cascade08—M˜M*cascade08˜M™M *cascade08™M›M*cascade08›M¼M *cascade08¼MÑM*cascade08ÑMéM *cascade08éMíM*cascade08íMïM *cascade08ïM„N *cascade08„NÛN*cascade08ÛNíN *cascade08íNîN*cascade08îNôN *cascade08ôNõN *cascade08õNıN*cascade08ıNşN *cascade08şN€O*cascade08€OO *cascade08O†O*cascade08†O‡O *cascade08‡O£O *cascade08£O«O*cascade08«O¬O *cascade08¬O²O *cascade08²O³O*cascade08³O´O *cascade08´O¶O *cascade08¶O½O*cascade08½OùO *cascade08ùOæP*cascade08æPíP *cascade08íP€Q*cascade08€Q¹Q *cascade08¹QßQ*cascade08ßQ©R *cascade08©RòR*cascade08òRŒS *cascade08ŒSÖS*cascade08ÖSÙS *cascade08ÙSµU*cascade08µUàU *cascade08àU—V*cascade08—VœV *cascade08œVŸV*cascade08ŸV¨V *cascade08¨V²V*cascade08²V´V *cascade08´VßV*cascade08ßVáV *cascade08áVâV*cascade08âVãV *cascade08ãVğV*cascade08ğVòV *cascade08òVóV*cascade08óVôV *cascade08ôVõV*cascade08õVöV *cascade08öV÷V*cascade08÷VøV *cascade08øVùV *cascade08ùVşV*cascade08şVÿV *cascade08ÿV€W *cascade08€W†W*cascade08†W‡W *cascade08‡W‹W*cascade08‹WµW *cascade08µW¸W*cascade08¸WËX *cascade08ËXËX*cascade08ËXêX *cascade08êXíX*cascade08íX‰Y *cascade08‰YæZ*cascade08æZ°[ *cascade08°[±[*cascade08±[³[ *cascade08³[·[*cascade08·[¸[ *cascade08¸[º[*cascade08º[½[ *cascade08½[Á[*cascade08Á[Ü[ *cascade08Ü[İ[*cascade08İ[Ş[ *cascade08Ş[ß[*cascade08ß[ä[ *cascade08ä[è[*cascade08è[ê[ *cascade08ê[ú[*cascade08ú[û[ *cascade08û[ü[*cascade08ü[ı[ *cascade08ı[\*cascade08\‚\ *cascade08‚\„\*cascade08„\†\ *cascade08†\‡\*cascade08‡\ˆ\ *cascade08ˆ\Š\*cascade08Š\‘\ *cascade08‘\“\*cascade08“\”\ *cascade08”\¸\*cascade08¸\¼\ *cascade08¼\Ç\*cascade08Ç\Û\ *cascade08Û\á\*cascade08á\ç\ *cascade08ç\è\*cascade08è\é\ *cascade08é\ê\*cascade08ê\ë\ *cascade08ë\‡]*cascade08‡]›] *cascade08›]œ]*cascade08œ]¬] *cascade08¬]®]*cascade08®]Å] *cascade08Å]Æ]*cascade08Æ]Ì] *cascade08Ì]Ñ]*cascade08Ñ]Ò] *cascade08Ò]×]*cascade08×]Ù] *cascade08Ù]Ú]*cascade08Ú]Ü] *cascade08Ü]ÿ]*cascade08ÿ]€^ *cascade08€^^*cascade08^‘^ *cascade08‘^¤^*cascade08¤^¦^ *cascade08¦^À^*cascade08À^Á^ *cascade08Á^Â^*cascade08Â^Å^ *cascade08Å^Ø^*cascade08Ø^Ù^ *cascade08Ù^Ú^*cascade08Ú^Ü^ *cascade08Ü^â^*cascade08â^ñ^ *cascade08ñ^ò^*cascade08ò^÷^ *cascade08÷^Œ_*cascade08Œ__ *cascade08_’_*cascade08’_–_ *cascade08–_›_*cascade08›_œ_ *cascade08œ_§_*cascade08§_¨_ *cascade08¨_Ê_*cascade08Ê_Ì_ *cascade08Ì_ë_*cascade08ë_ì_ *cascade08ì_í_*cascade08í_î_ *cascade08î_™`*cascade08™`š` *cascade08š`Ï`*cascade08Ï`Ğ` *cascade08Ğ`ä`*cascade08ä`å` *cascade08å`í`*cascade08í`ó` *cascade08ó`…a*cascade08…a†a *cascade08†a—a*cascade08—a˜a *cascade08˜aa*cascade08aa *cascade08a²a*cascade08²a³a *cascade08³a½a*cascade08½a¾a *cascade08¾a¿a*cascade08¿aÀa *cascade08ÀaĞa*cascade08ĞaÑa *cascade08ÑaÒa*cascade08ÒaÓa *cascade08ÓaÙa*cascade08ÙaÚa *cascade08Úaça*cascade08çaèa *cascade08èaéa*cascade08éaëa *cascade08ëaîa*cascade08îaïa *cascade08ïa•b*cascade08•b›b *cascade08›b¨b*cascade08¨b«b *cascade08«b®b*cascade08®b²b *cascade08²b´b*cascade08´b¶b *cascade08¶b»b*cascade08»b¼b *cascade08¼b½b*cascade08½b¾b *cascade08¾bÅb*cascade08ÅbÆb *cascade08ÆbÎb*cascade08ÎbĞb *cascade08ĞbŒc*cascade08Œc’c *cascade08’c¤c*cascade08¤c°c *cascade08°c±c*cascade08±c¸c *cascade08¸cŞc*cascade08Şcîc *cascade08îc®d *cascade08®d®d*cascade08®død *cascade08øde *cascade08e‚e*cascade08‚eƒe *cascade08ƒe“e*cascade08“e”e *cascade08”ee*cascade08eŸe *cascade08ŸeÂe*cascade08ÂeĞe *cascade08ĞeÑe*cascade08ÑeÓe *cascade08ÓeÔe*cascade08Ôeâe *cascade08âeíe*cascade08íeîe *cascade08îeøe*cascade08øeùe *cascade08ùeƒf*cascade08ƒf„f *cascade08„f‰f*cascade08‰f‹f *cascade08‹fœf*cascade08œff *cascade08f²f*cascade08²fÄf *cascade08ÄfÅf*cascade08ÅfÌf *cascade08Ìfäf*cascade08äfæf *cascade08æféf*cascade08éfëf *cascade08ëføf*cascade08øfùf *cascade08ùf„g*cascade08„g†g *cascade08†gg*cascade08gšg *cascade08šgÄg *cascade08ÄgÅg*cascade08ÅgŞg *cascade08Şg°o*cascade08°oµo *cascade08µo·o*cascade08·oºo *cascade08ºoÌo*cascade08ÌoĞo *cascade08Ğoİo*cascade08İoŞo *cascade08Şoæo*cascade08æoço *cascade08çoŸp*cascade08Ÿp¢p *cascade08¢pÏp*cascade08Ïp¸q *cascade08¸qºq*cascade08ºqÇq *cascade08ÇqÉq*cascade08ÉqÊq *cascade08ÊqËq*cascade08Ëq˜r *cascade08˜ršr*cascade08šr›r *cascade08›rr*cascade08rr *cascade08rŸr*cascade08Ÿr±r *cascade08±r²r*cascade08²r¸r *cascade08¸r¹r*cascade08¹r¾r *cascade08¾rÊr*cascade08ÊrÔr *cascade08ÔrØr*cascade08ØrÙr *cascade08ÙrÛr*cascade08Ûrûr *cascade08ûrür*cascade08ür’s *cascade08’s”s*cascade08”ss *cascade08ss*cascade08s°s *cascade08°sês*cascade08êsës *cascade08ësìs*cascade08ìsís *cascade08ísîs*cascade08îsõs *cascade08õst*cascade08tt *cascade08tt*cascade08t¢t *cascade08¢tÍt*cascade08ÍtÎt *cascade08ÎtÑt*cascade08ÑtÒt *cascade08Òtßt*cascade08ßtàt *cascade08àtÈu*cascade08ÈuÊu *cascade08Êu–y*cascade08–y—y *cascade08—yøz*cascade08øzşz *cascade08şz®{*cascade08®{µ{ *cascade08µ{µ{*cascade08µ{Ï{ *cascade08Ï{ô{*cascade08ô{õ{ *cascade08õ{ø{*cascade08ø{ù{ *cascade08ù{†|*cascade08†|‡| *cascade08‡|ï|*cascade08ï|ñ| *cascade08ñ|©}*cascade08©}ª} *cascade08ª}«}*cascade08«}¬}*cascade08¬}­}*cascade08­}®} *cascade08®}´}*cascade08´}µ} *cascade08µ}¹}*cascade08¹}º} *cascade08º}Á}*cascade08Á}Â} *cascade08Â}Ä‚*cascade08Ä‚Å‚ *cascade08Å‚Ê‚*cascade08Ê‚Ë‚ *cascade08Ë‚Ñ‚*cascade08Ñ‚Ó‚ *cascade08Ó‚Ø‚*cascade08Ø‚Ù‚ *cascade08Ù‚Ú‚*cascade08Ú‚Û‚ *cascade08Û‚ß‚*cascade08ß‚à‚ *cascade08à‚â‚*cascade08â‚ã‚ *cascade08ã‚î‚*cascade08î‚ô‚ *cascade08ô‚ö‚*cascade08ö‚÷‚ *cascade08÷‚ƒƒ*cascade08ƒƒ‡ƒ *cascade08‡ƒˆƒ*cascade08ˆƒ‰ƒ *cascade08‰ƒƒ*cascade08ƒƒ *cascade08ƒ‘ƒ*cascade08‘ƒ“ƒ *cascade08“ƒŸƒ*cascade08Ÿƒ¡ƒ *cascade08¡ƒ¥ƒ*cascade08¥ƒ¦ƒ *cascade08¦ƒ©ƒ*cascade08©ƒ­ƒ *cascade08­ƒ¯ƒ*cascade08¯ƒ²ƒ *cascade08²ƒ´ƒ*cascade08´ƒµƒ *cascade08µƒ¶ƒ*cascade08¶ƒ¸ƒ *cascade08¸ƒ¹ƒ*cascade08¹ƒºƒ *cascade08ºƒÊƒ*cascade08ÊƒÖƒ *cascade08ÖƒÙƒ*cascade08ÙƒÛƒ *cascade08ÛƒÜƒ*cascade08ÜƒŞƒ *cascade08Şƒßƒ*cascade08ßƒíƒ *cascade08íƒîƒ*cascade08îƒïƒ *cascade08ïƒòƒ*cascade08òƒóƒ *cascade08óƒÿƒ*cascade08ÿƒ‚„ *cascade08‚„›„*cascade08›„œ„ *cascade08œ„„*cascade08„Ÿ„ *cascade08Ÿ„±„*cascade08±„²„ *cascade08²„µ„*cascade08µ„¶„ *cascade08¶„»„*cascade08»„Ë„ *cascade08Ë„Ì„*cascade08Ì„Ó„ *cascade08Ó„ª…*cascade08ª…´… *cascade08´…µ…*cascade08µ…¶… *cascade08¶…¸…*cascade08¸…¹… *cascade08¹…ô…*cascade08ô…† *cascade08†‘†*cascade08‘†’† *cascade08’†§†*cascade08§†«† *cascade08«†²†*cascade08²†³† *cascade08³†¶†*cascade08¶†·† *cascade08·†–‡*cascade08–‡—‡ *cascade08—‡¡‡*cascade08¡‡¢‡ *cascade08¢‡¹‡*cascade08¹‡º‡ *cascade08º‡İ‡*cascade08İ‡„ˆ *cascade08„ˆ…ˆ*cascade08…ˆÈˆ *cascade08ÈˆÈˆ*cascade08ÈˆÜˆ *cascade08Üˆİˆ*cascade08İˆàˆ *cascade08àˆâˆ*cascade08âˆãˆ *cascade08ãˆäˆ*cascade08äˆçˆ *cascade08çˆèˆ*cascade08èˆëˆ *cascade08ëˆìˆ*cascade08ìˆúˆ *cascade08úˆşˆ*cascade08şˆ·‰ *cascade08·‰¸‰*cascade08¸‰½‰ *cascade08½‰Ï‰*cascade08Ï‰Ó‰ *cascade08Ó‰Ü‰*cascade08Ü‰İ‰ *cascade08İ‰ß‰*cascade08ß‰à‰ *cascade08à‰á‰*cascade08á‰‰Š *cascade08‰Š‰Š*cascade08‰Š¤Š *cascade08¤Š¥Š*cascade08¥ŠµŠ *cascade08µŠ¶Š*cascade08¶Šƒ‹ *cascade08ƒ‹ƒ‹*cascade08ƒ‹Ä‹ *cascade08Ä‹Å‹*cascade08Å‹Æ‹ *cascade08Æ‹È‹*cascade08È‹Ê‹ *cascade08Ê‹Í‹*cascade08Í‹ŠŒ *cascade08ŠŒŒŒ*cascade08ŒŒ›Œ *cascade08›ŒŒ*cascade08Œ½Œ *cascade08½Œ¾Œ*cascade08¾ŒËŒ *cascade08ËŒĞŒ*cascade08ĞŒ¶ *cascade08¶·*cascade08·Ê *cascade08ÊË*cascade08ËÔ *cascade08ÔÔ*cascade08Ôï *cascade08ïğ*cascade08ğ€ *cascade08€*cascade08Œ *cascade08Œ’*cascade08’Ÿ *cascade08ŸØ*cascade08Øß *cascade08ßã*cascade08ãî *cascade08îò*cascade08òõ *cascade08õö*cascade08öú *cascade08ú…*cascade08…‡ *cascade08‡¤*cascade08¤¨ *cascade08¨°*cascade08°± *cascade08±²*cascade08²´ *cascade08´¸*cascade08¸¹ *cascade08¹Ò*cascade08ÒÕ *cascade08ÕÖ*cascade08ÖÛ *cascade08Ûê*cascade08êî *cascade08îğ*cascade08ğó *cascade08óø*cascade08øş *cascade08şÿ*cascade08ÿ‚‘ *cascade08‚‘†‘*cascade08†‘ˆ‘ *cascade08ˆ‘Š‘*cascade08Š‘‹‘ *cascade08‹‘‘*cascade08‘’‘ *cascade08’‘“‘*cascade08“‘”‘ *cascade08”‘–‘*cascade08–‘—‘ *cascade08—‘˜‘*cascade08˜‘š‘ *cascade08š‘›‘*cascade08›‘ ‘ *cascade08 ‘¡‘*cascade08¡‘¢‘ *cascade08¢‘£‘*cascade08£‘¦‘ *cascade08¦‘§‘*cascade08§‘¬‘ *cascade08¬‘­‘*cascade08­‘¯‘ *cascade08¯‘°‘*cascade08°‘³‘ *cascade08³‘´‘*cascade08´‘¹‘ *cascade08¹‘»‘*cascade08»‘¼‘ *cascade08¼‘¿‘*cascade08¿‘À‘ *cascade08À‘Á‘*cascade08Á‘Â‘ *cascade08Â‘Ã‘*cascade08Ã‘Å‘ *cascade08Å‘É‘*cascade08É‘×‘ *cascade08×‘İ‘*cascade08İ‘å‘ *cascade08å‘æ‘*cascade08æ‘ç‘ *cascade08ç‘é‘*cascade08é‘ë‘ *cascade08ë‘ì‘*cascade08ì‘ù‘ *cascade08ù‘ú‘*cascade08ú‘û‘ *cascade08û‘ü‘*cascade08ü‘ş‘ *cascade08ş‘€’*cascade08€’‚’ *cascade08‚’…’*cascade08…’†’ *cascade08†’ˆ’*cascade08ˆ’’’ *cascade08’’“’*cascade08“’•’ *cascade08•’–’*cascade08–’™’ *cascade08™’’*cascade08’¦’ *cascade08¦’§’*cascade08§’«’ *cascade08«’¬’*cascade08¬’®’ *cascade08®’¯’*cascade08¯’¶’ *cascade08¶’·’*cascade08·’»’ *cascade08»’¼’*cascade08¼’¾’ *cascade08¾’Á’*cascade08Á’Â’ *cascade08Â’Ê’*cascade08Ê’“ *cascade08“ƒ“*cascade08ƒ“—“ *cascade08—“™“*cascade08™“Æ“ *cascade08Æ“Ç“*cascade08Ç“Î“ *cascade08Î“Ï“*cascade08Ï“Ğ“ *cascade08Ğ“Ô“*cascade08Ô“Ö“ *cascade08Ö“Ø“*cascade08Ø“ß“ *cascade08ß“á“*cascade08á“â“ *cascade08â“ã“*cascade08ã“ä“ *cascade08ä“å“*cascade08å“ì“ *cascade08ì“ğ“*cascade08ğ“õ“ *cascade08õ“û“*cascade08û“ü“ *cascade08ü“ş“*cascade08ş“€” *cascade08€”‚”*cascade08‚”‰” *cascade08‰”‹”*cascade08‹”Œ” *cascade08Œ””*cascade08”” *cascade08””*cascade08”–” *cascade08–”™”*cascade08™”¯” *cascade08¯”³”*cascade08³”´” *cascade08´”µ”*cascade08µ”Ç” *cascade08Ç”È”*cascade08È”Ù” *cascade082;file:///d:/erandRunning-front/pages/user/order/evaluate.vue