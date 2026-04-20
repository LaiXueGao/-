<template>
	<view class="container">
		<!-- 顶部Tabs -->
		<view class="tabs-header">
			<view 
				class="tab-item active"
			>
				全部评价
			</view>
		</view>

		<!-- 评价列表 -->
		<view class="review-list">
			<view class="review-card" v-for="(item, index) in filteredList" :key="index">
				<!-- 头部：配送员信息 -->
				<view class="card-header">
					<view class="user-info">
						<image class="avatar" :src="item.courierAvatar" mode="aspectFill"></image>
						<text class="username">{{ item.courierName }}</text>
					</view>
					<text class="time">{{ item.createTime }}</text>
				</view>

				<!-- 评分与标签 -->
				<view class="rating-row">
					<view class="stars">
						<text 
							class="star-icon" 
							:class="{'active': s <= item.score}" 
							v-for="s in 5" 
							:key="s"
						></text>
					</view>
					<view class="tags">
						<text class="tag" v-for="(tag, tIndex) in item.tags" :key="tIndex">{{ tag }}</text>
					</view>
				</view>

				<!-- 评价内容 -->
				<view class="content">
					<text>{{ item.content }}</text>
				</view>


				<!-- 底部订单链接 -->
				<view class="card-footer" @click="goToOrderDetail(item.orderId)">
					<text class="order-link">查看详情</text>
					<text class="arrow">»</text>
				</view>
			</view>
			
			<!-- 空状态 -->
			<view class="empty-state" v-if="filteredList.length === 0">
				<image class="empty-img" src="/static/empty-review.png" mode="aspectFit"></image>
				<text>暂无相关评价</text>
			</view>
		</view>
	</view>
</template>

<script>
	import userApi from '@/api/user.js'

	export default {
		data() {
			return {
				activeTab: 'all',
				reviewList: [],
				loading: false
			}
		},
		onShow() {
			this.loadReviews();
		},
		computed: {
			filteredList() {
				return this.reviewList;
			}
		},
		methods: {
			loadReviews() {
				this.loading = true;
				userApi.getReviews().then(res => {
					const list = res.list || res || []; // Adapt to response wrapper
					this.reviewList = list.map(item => {
						// Parse images safely
						let imgs = [];
						try {
							imgs = typeof item.images === 'string' ? JSON.parse(item.images) : (item.images || []);
						} catch (e) {}
						
						// Extract tags from content (assuming "Comment #Tag1 #Tag2")
						let content = item.content || '';
						let tags = [];
						if (content.includes('#')) {
							const parts = content.split('#');
							content = parts[0].trim();
							tags = parts.slice(1).map(t => t.trim()).filter(t => t);
						}
						
						return {
							id: item.id,
							orderId: item.orderId || item.order_id,
							// Backend should provide runner info, otherwise default
							courierName: item.runnerName || item.runner_name || '配送员',
							courierAvatar: item.runnerAvatar || item.runner_avatar || '/static/default-avatar.png',
							createTime: item.createTime || item.created_at || '',
							score: item.star || item.score || 5,
							tags: tags.length ? tags : (item.tags || []),
							content: content || '未填写评价内容',
							images: imgs,
							reply: item.reply || '',
							orderItem: item.itemName || item.item_name || '订单服务'
						};
					});
				}).catch(err => {
					console.error('Fetch reviews failed', err);
					// Fallback empty state is handled by template
				}).finally(() => {
					this.loading = false;
				});
			},
			switchTab(tab) {
				this.activeTab = tab;
			},
// ... legacy methods match ...
			previewImage(urls, index) {
				uni.previewImage({
					urls: urls,
					current: index
				});
			},
			goToOrderDetail(orderId) {
				// Navigate to detail page
				uni.navigateTo({
					url: `/pages/user/order/detail?id=${orderId}`,
					fail: () => {
						uni.showToast({ title: '订单详情即将上线', icon: 'none' });
					}
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #F8F9FA;
		padding-bottom: 20px;
	}

	.tabs-header {
		display: flex;
		align-items: center;
		padding: 0 16px;
		background-color: #F8F9FA;
		position: sticky;
		top: 0;
		z-index: 10;
		padding-top: 12px;
		padding-bottom: 12px;
	}

	.tab-item {
		font-size: 15px;
		color: #333;
		margin-right: 24px;
		padding-bottom: 4px;
		position: relative;
		font-weight: 500;
	}

	.tab-item.active {
		font-size: 17px;
		font-weight: 600;
	}

	.tab-item.active::after {
		content: '';
		position: absolute;
		bottom: -2px;
		left: 50%;
		transform: translateX(-50%);
		width: 16px;
		height: 3px;
		background-color: #FF6B35;
		border-radius: 2px;
	}

	.review-list {
		padding: 0 16px;
	}

	.review-card {
		background-color: #FFFFFF;
		border-radius: 12px;
		padding: 16px;
		margin-bottom: 12px;
	}

	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12px;
	}

	.user-info {
		display: flex;
		align-items: center;
	}

	.avatar {
		width: 40px;
		height: 40px;
		border-radius: 50%;
		margin-right: 12px;
		background-color: #eee;
	}

	.username {
		font-size: 16px;
		font-weight: 600;
		color: #333;
	}

	.time {
		font-size: 12px;
		color: #999;
	}

	.rating-row {
		display: flex;
		align-items: center;
		margin-bottom: 12px;
		flex-wrap: wrap;
		gap: 8px;
	}

	.stars {
		display: flex;
		margin-right: 8px;
	}

	.star-icon {
		display: block;
		width: 18px;
		height: 18px;
		background-size: contain;
		margin-right: 2px;
		/* Gray Star */
		background-image: url("data:image/svg+xml,%3Csvg width='32' height='32' viewBox='0 0 32 32' fill='none' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M14.0734 3.78465C14.673 2.57011 16.3989 2.57011 16.9984 3.78465L19.9678 9.79518C20.2059 10.2774 20.666 10.6116 21.1982 10.689L27.8315 11.6527C29.1706 11.8473 29.7042 13.4891 28.7354 14.4332L23.9363 19.1105C23.5513 19.4858 23.3756 20.0267 23.4665 20.5562L24.5991 27.1611C24.8277 28.4946 23.4312 29.509 22.2335 28.8795L16.3014 25.7606C15.8255 25.5104 15.2464 25.5104 14.7705 25.7606L8.83833 28.8795C7.64062 29.509 6.24419 28.4946 6.47278 27.1611L7.60537 20.5562C7.69624 20.0267 7.52048 19.4858 7.13554 19.1105L2.33644 14.4332C1.36768 13.4891 1.90124 11.8473 3.24035 11.6527L9.87369 10.689C10.4059 10.6116 10.8659 10.2774 11.104 9.79518L14.0734 3.78465Z' fill='%23E0E0E0'/%3E%3C/svg%3E");
	}

	.star-icon.active {
		/* Orange Star */
		background-image: url("data:image/svg+xml,%3Csvg width='32' height='32' viewBox='0 0 32 32' fill='none' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M14.0734 3.78465C14.673 2.57011 16.3989 2.57011 16.9984 3.78465L19.9678 9.79518C20.2059 10.2774 20.666 10.6116 21.1982 10.689L27.8315 11.6527C29.1706 11.8473 29.7042 13.4891 28.7354 14.4332L23.9363 19.1105C23.5513 19.4858 23.3756 20.0267 23.4665 20.5562L24.5991 27.1611C24.8277 28.4946 23.4312 29.509 22.2335 28.8795L16.3014 25.7606C15.8255 25.5104 15.2464 25.5104 14.7705 25.7606L8.83833 28.8795C7.64062 29.509 6.24419 28.4946 6.47278 27.1611L7.60537 20.5562C7.69624 20.0267 7.52048 19.4858 7.13554 19.1105L2.33644 14.4332C1.36768 13.4891 1.90124 11.8473 3.24035 11.6527L9.87369 10.689C10.4059 10.6116 10.8659 10.2774 11.104 9.79518L14.0734 3.78465Z' fill='%23FF8800'/%3E%3C/svg%3E");
	}

	.tags {
		display: flex;
		gap: 8px;
	}

	.tag {
		background-color: #FFF0E6;
		color: #555;
		font-size: 11px;
		padding: 2px 8px;
		border-radius: 4px;
	}

	.content {
		font-size: 15px;
		color: #333;
		line-height: 1.5;
		margin-bottom: 12px;
	}

	.image-list {
		display: flex;
		gap: 8px;
		margin-bottom: 12px;
	}

	.review-img {
		width: 90px;
		height: 90px;
		border-radius: 8px;
		background-color: #f5f5f5;
	}

	.reply-box {
		background-color: #F2F4F7;
		padding: 12px;
		border-radius: 8px;
		margin-bottom: 12px;
		font-size: 14px;
		line-height: 1.5;
	}

	.reply-label {
		color: #666;
		margin-right: 4px;
		font-weight: 500;
	}

	.reply-text {
		color: #333;
	}

	.card-footer {
		border-top: 1px solid #F5F5F5;
		padding-top: 12px;
		display: flex;
		justify-content: flex-end;
		align-items: center;
		font-size: 12px;
		color: #666;
	}

	.order-link {
		margin-right: 4px;
	}

	.arrow {
		font-family: monospace;
	}

	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding-top: 100px;
	}
	
	.empty-img {
		width: 120px; 
		height: 120px; 
		filter: grayscale(100%); 
		opacity: 0.5;
		margin-bottom: 16px;
	}
</style>