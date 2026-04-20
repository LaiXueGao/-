<template>
	<view class="container">
		<!-- 顶部订单卡片 -->
		<view class="order-info-card" v-if="orderDetail.id">
			<view class="card-header" @click="goToDetail">
				<view class="header-left">
					<text class="service-icon">{{ orderDetail.typeIcon }}</text>
					<text class="service-name">{{ orderDetail.typeName }}</text>
				</view>
				<view class="header-right">
					<text class="price">¥{{ orderDetail.fee }}</text>
				</view>
			</view>
			
			<view class="card-content">
				<view class="info-row">
					<text class="label">物品：</text>
					<text class="value">{{ orderDetail.itemName }}</text>
				</view>
				<view class="info-row">
					<text class="label">取件地址：</text>
					<text class="value">{{ orderDetail.pickupAddress }}</text>
				</view>
				<view class="info-row">
					<text class="label">收货地址：</text>
					<text class="value">{{ orderDetail.deliveryAddress }}</text>
				</view>
				
				<view class="time-row">
					<view class="times">
						<text class="time">{{ orderDetail.createTime }}</text>
						<text class="time">完成时间：{{ orderDetail.finishTime || '-' }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 配送员卡片 -->
		<view class="courier-card">
			<image class="courier-avatar" :src="orderDetail.courierAvatar || '/static/default-avatar.png'" mode="aspectFill"></image>
			<view class="courier-info">
				<text class="courier-name">本单配送员：{{ orderDetail.courierName || '未记录' }}</text>
				<view class="courier-stats" v-if="orderDetail.courierName && orderDetail.courierName !== '暂无配送员'">
					<text class="stat-score">服务评分 {{ orderDetail.courierScore || '0.0' }}</text>
					<text class="divider">|</text>
					<text class="stat-count">已完成 {{ orderDetail.courierCount || '0' }} 单</text>
				</view>
				<view class="courier-stats" v-else>
					<text style="font-size: 12px; color: #ccc;">暂无配送员详细信息</text>
				</view>
			</view>
		</view>

		<!-- 评价区域 -->
		<view class="evaluation-card">
			<view class="eval-header">
				<text class="eval-title">{{ isEvaluated ? '您的服务评价' : '请对本次服务进行评价' }}</text>
				<view class="sparkles">✨</view>
			</view>

			<!-- 星级评分 -->
			<view class="stars-container">
				<view 
					class="star-item" 
					v-for="i in 5" 
					:key="i"
					@click="!isEvaluated && setScore(i)"
				>
					<text class="star-icon" :class="{ 'active': i <= score }"></text>
				</view>
			</view>

			<!-- 评价标签 -->
			<view class="tags-container" v-if="!isEvaluated || selectedTags.length > 0">
				<view 
					class="tag-item" 
					v-for="(tag, index) in evalTags" 
					:key="index"
					:class="{ 'active': selectedTags.includes(tag) }"
					@click="!isEvaluated && toggleTag(tag)"
				>
					{{ tag }}
				</view>
			</view>

			<!-- 输入框 -->
			<view class="input-wrapper">
				<textarea 
					class="eval-textarea" 
					:placeholder="isEvaluated ? '' : '请分享你的跑腿体验，5字以上可获得积分'" 
					placeholder-style="color:#999;font-size:14px;"
					v-model="content"
					maxlength="200"
					:disabled="isEvaluated"
				></textarea>
				<text class="word-count" v-if="!isEvaluated">{{ content.length }}/200</text>
			</view>

			<!-- 图片查看/上传 -->
			<view class="upload-wrapper">
				<view 
					class="image-item" 
					v-for="(img, index) in images" 
					:key="index"
				>
					<image :src="img" mode="aspectFill" @click="previewImage(index)"></image>
					<view class="close-icon" v-if="!isEvaluated" @click.stop="deleteImage(index)">×</view>
				</view>
				<view class="upload-btn" @click="chooseImage" v-if="!isEvaluated && images.length < 4">
					<text class="plus-icon">+</text>
				</view>
			</view>
		</view>

		<!-- 底部提交按钮 -->
		<view class="footer-bar">
			<button 
				class="submit-btn" 
				:class="{ 'disabled': isEvaluated }"
				@click="!isEvaluated && submitEvaluation()"
			>
				{{ isEvaluated ? '已评价' : '提交评价' }}
			</button>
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
                  courierName: '', 
                  courierAvatar: '',
                  courierScore: '0.0',
                  courierCount: '0'
                }, 
				score: 5,
				content: '',
				images: [],
				evalTags: ['态度友好', '准时到达', '服务周到'],
				selectedTags: [],
				isEvaluated: false
			}
		},
		onLoad(options) {
			this.orderId = options.orderId || '';
			if (this.orderId) {
				this.loadOrderDetail();
			} else {
				uni.showToast({ title: '参数错误', icon: 'none' });
			}
		},
		methods: {
			loadOrderDetail() {
				uni.showLoading({ title: '加载中...' });
				orderApi.getDetail(this.orderId).then(res => {
					uni.hideLoading();
					this.orderDetail = { ...this.orderDetail, ...this.mapOrder(res) };
					
					// 处理已评价状态
					if (res.review) {
						this.isEvaluated = true;
						this.score = res.review.star;
						
						// 解析内容和标签
						let rawContent = res.review.content || '';
						const tagMatches = rawContent.match(/#([^#\s]+)/g);
						if (tagMatches) {
							this.selectedTags = tagMatches.map(t => t.substring(1));
							// 过滤掉内容中的标签部分
							this.content = rawContent.split(' #')[0];
						} else {
							this.content = rawContent;
						}
						
						// 处理图片
						if (res.review.images) {
							try {
								const imgs = typeof res.review.images === 'string' 
											? JSON.parse(res.review.images) 
											: res.review.images;
								this.images = Array.isArray(imgs) ? imgs : [];
							} catch (e) {
								this.images = [];
							}
						}
					}
				}).catch(err => {
					uni.hideLoading();
					uni.showToast({ title: '获取订单详情失败', icon: 'none' });
				});
			},
			mapOrder(order) {
				const tryParse = (str) => {
					if (!str) return null;
					if (typeof str === 'object') return str;
					try {
						if (str.trim().startsWith('{') || str.trim().startsWith('[')) {
							return JSON.parse(str);
						}
					} catch (e) {}
					return null;
				};

				const pickupObj = tryParse(order.pickupAddress || order.pickupAddressJson || order.pickup_address_json) || {};
				const deliveryObj = tryParse(order.deliveryAddress || order.deliveryAddressJson || order.delivery_address_json) || {};

				const formatAddress = (obj, rawFallback) => {
					if (!obj || Object.keys(obj).length === 0) return rawFallback || '暂无地址信息';
					const basicAddr = obj.addressName || obj.address || '';
					const detail = obj.detailAddress || obj.detail_address || obj.detail || '';
					return (basicAddr + ' ' + detail).trim() || rawFallback || '暂无地址信息';
				};

				const formatTime = (timeStr) => {
					if (!timeStr) return '';
					return timeStr.replace('T', ' ').split('.')[0];
				};

				return {
					id: order.id,
					typeIcon: this.getTypeIcon(order.serviceType) || '📦',
					typeName: this.getTypeName(order.serviceType) || '跑腿服务',
					itemName: order.itemInfo || order.goodsName || order.remark || '暂无物品描述',
					pickupAddress: formatAddress(pickupObj, order.pickupAddress || ''),
					deliveryAddress: formatAddress(deliveryObj, order.deliveryAddress || ''),
					fee: order.totalAmount || '0',
					createTime: formatTime(order.createTime),
					finishTime: formatTime(order.finishTime),
					courierName: order.riderName || '', 
					courierAvatar: order.riderAvatar || '', 
					courierScore: order.riderRating ? String(order.riderRating) : '0.0',
					courierCount: order.riderOrderCount || '0'
				};
			},
			getTypeIcon(type) {
				const icons = { 1: '📥', 2: '📤', 3: '🏙️', 4: '🖨️', 5: '🧳', 6: '🏘️' };
				return icons[type] || '📦';
			},
			getTypeName(type) {
				const names = { 1: '帮忙取', 2: '帮忙送', 3: '校外服务', 4: '打印服务', 5: '行李代搬', 6: '驿站代取' };
				return names[type] || '跑腿服务';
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
						uni.showLoading({ title: '上传中...' });
						const promises = res.tempFilePaths.map(path => commonApi.upload(path));
						Promise.all(promises).then(urls => {
							uni.hideLoading();
							this.images = [...this.images, ...urls];
						}).catch(() => {
							uni.hideLoading();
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
			goToDetail() {
				if (this.orderDetail.id) {
					uni.navigateTo({
						url: '/pages/user/order/detail?id=' + this.orderDetail.id
					});
				}
			},
			submitEvaluation() {
				if (this.score === 0) {
                    uni.showToast({ title: '请点击星星评分', icon: 'none' });
                    return;
                }
				
				uni.showLoading({ title: '提交中...' });
				
				const data = {
					orderId: this.orderId,
					score: this.score,
					content: this.content + (this.selectedTags.length ? (' #' + this.selectedTags.join(' #')) : ''),
					images: this.images,
					tags: this.selectedTags 
				};
				
				orderApi.evaluate(data).then(res => {
					uni.hideLoading();
					uni.showToast({ title: '评价成功', icon: 'success' });
					setTimeout(() => {
						uni.navigateBack();
					}, 1500);
				}).catch(err => {
					uni.hideLoading();
                    const msg = err.data?.msg || err.errMsg || '提交失败，请重试';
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

	.order-info-card {
		background-color: #FFF8F5;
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

	.inner-arrow {
		width: 14rpx; 
		height: 14rpx; 
		border-top: 3rpx solid #999; 
		border-right: 3rpx solid #999;
		transform: rotate(45deg); 
		margin-left: 10rpx;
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
		background-image: url("data:image/svg+xml,%3Csvg width='32' height='32' viewBox='0 0 32 32' fill='none' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M14.0734 3.78465C14.673 2.57011 16.3989 2.57011 16.9984 3.78465L19.9678 9.79518C20.2059 10.2774 20.666 10.6116 21.1982 10.689L27.8315 11.6527C29.1706 11.8473 29.7042 13.4891 28.7354 14.4332L23.9363 19.1105C23.5513 19.4858 23.3756 20.0267 23.4665 20.5562L24.5991 27.1611C24.8277 28.4946 23.4312 29.509 22.2335 28.8795L16.3014 25.7606C15.8255 25.5104 15.2464 25.5104 14.7705 25.7606L8.83833 28.8795C7.64062 29.509 6.24419 28.4946 6.47278 27.1611L7.60537 20.5562C7.69624 20.0267 7.52048 19.4858 7.13554 19.1105L2.33644 14.4332C1.36768 13.4891 1.90124 11.8473 3.24035 11.6527L9.87369 10.689C10.4059 10.6116 10.8659 10.2774 11.104 9.79518L14.0734 3.78465Z' fill='%23E0E0E0'/%3E%3C/svg%3E");
		transition: transform 0.2s;
	}

	.star-icon.active {
		background-image: url("data:image/svg+xml,%3Csvg width='32' height='32' viewBox='0 0 32 32' fill='none' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M14.0734 3.78465C14.673 2.57011 16.3989 2.57011 16.9984 3.78465L19.9678 9.79518C20.2059 10.2774 20.666 10.6116 21.1982 10.689L27.8315 11.6527C29.1706 11.8473 29.7042 13.4891 28.7354 14.4332L23.9363 19.1105C23.5513 19.4858 23.3756 20.0267 23.4665 20.5562L24.5991 27.1611C24.8277 28.4946 23.4312 29.509 22.2335 28.8795L16.3014 25.7606C15.8255 25.5104 15.2464 25.5104 14.7705 25.7606L8.83833 28.8795C7.64062 29.509 6.24419 28.4946 6.47278 27.1611L7.60537 20.5562C7.69624 20.0267 7.52048 19.4858 7.13554 19.1105L2.33644 14.4332C1.36768 13.4891 1.90124 11.8473 3.24035 11.6527L9.87369 10.689C10.4059 10.6116 10.8659 10.2774 11.104 9.79518L14.0734 3.78465Z' fill='%23FF8800'/%3E%3C/svg%3E");
	}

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
		background-color: #FFF0E6;
		color: #FF6B35;
		font-weight: 500;
	}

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
	
	.submit-btn.disabled {
		background: #CCCCCC;
		color: #FFFFFF;
		cursor: not-allowed;
	}
	
	.submit-btn:not(.disabled):active {
		opacity: 0.9;
	}
</style>
