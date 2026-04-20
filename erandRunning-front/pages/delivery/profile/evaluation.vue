<template>
	<view class="container">
		<!-- 顶部评分卡片 -->
		<view class="score-card">
			<view class="score-header">
				<view class="score-left">
					<text class="score-num">{{ avgScore }}</text>
					<view class="score-stars">
						<view class="stars-row">
							<text v-for="i in 5" :key="i" class="star-icon" :class="{ active: i <= Math.round(avgScore) }">★</text>
						</view>
						<text class="total-reviews">共 {{ totalReviews }} 条评价</text>
					</view>
				</view>
				<view class="score-right">
					<view class="rate-circle">
						<text class="rate-value">{{ goodRate }}%</text>
						<text class="rate-label">好评率</text>
					</view>
				</view>
			</view>
			
			<!-- 标签云 -->
			<view class="tags-cloud">
				<view 
					v-for="(tag, index) in tagStats" 
					:key="index"
					class="tag-pill"
				>
					<text class="tag-text">{{ tag.label }}</text>
					<text class="tag-count">{{ tag.count }}</text>
				</view>
			</view>
		</view>

		<!-- 筛选栏 -->
		<view class="filter-bar">
			<scroll-view class="filter-scroll" scroll-x show-scrollbar="false">
				<view 
					v-for="(item, index) in filterTabs" 
					:key="index"
					class="filter-item"
					:class="{'active': currentTab === item.value}"
					@click="switchTab(item.value)"
				>
					{{ item.label }} {{ item.count > 0 ? item.count : '' }}
				</view>
			</scroll-view>
		</view>

		<!-- 评价列表 -->
		<scroll-view class="review-list" scroll-y @scrolltolower="loadMore">
			<view v-if="reviewList.length > 0">
				<view 
					v-for="(review, index) in reviewList" 
					:key="index"
					class="review-card"
				>
					<view class="card-header">
						<image class="user-avatar" :src="review.avatar" mode="aspectFill"></image>
						<view class="header-info">
							<view class="user-row">
								<text class="user-name">{{ review.userName }}</text>
								<text class="review-time">{{ review.time }}</text>
							</view>
							<view class="star-row">
								<text 
									v-for="(star, idx) in 5" 
									:key="idx"
									class="mini-star"
									:class="{'active': idx < review.score}"
								>★</text>
							</view>
						</view>
					</view>

					<view class="review-body">
						<text class="content-text">{{ review.content }}</text>
						<view class="review-tags" v-if="review.tags && review.tags.length > 0">
							<text 
								v-for="(tag, idx) in review.tags" 
								:key="idx"
								class="mini-tag"
							>
								{{ tag }}
							</text>
						</view>
					</view>

					<view class="order-ref">
						<text class="ref-label">订单号</text>
						<text class="ref-value">{{ review.orderNo }}</text>
					</view>

					<!-- 商家回复 -->
					<view class="reply-box" v-if="review.reply">
						<view class="reply-top">
							<text class="reply-title">我的回复</text>
							<text class="reply-time">{{ review.replyTime }}</text>
						</view>
						<text class="reply-text">{{ review.reply }}</text>
					</view>

				</view>
			</view>

			<!-- 空状态 -->
			<view v-else class="empty-state">
				<text class="empty-emoji">💬</text>
				<text class="empty-text">暂无评价记录</text>
			</view>

			<!-- 加载状态 -->
			<view v-if="reviewList.length > 0" class="loading-more">
				<text>{{ hasMore ? '加载中...' : '没有更多了' }}</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				totalReviews: 0,
				goodRate: 100,
				avgScore: 5.0,
				
				// 标签统计
				tagStats: [],

				currentTab: 'all',
				filterTabs: [
					{ label: '全部', value: 'all', count: 0 },
					{ label: '好评', value: 'good', count: 0 },
					{ label: '中评', value: 'medium', count: 0 },
					{ label: '差评', value: 'bad', count: 0 }
				],
				reviewList: [],
				page: 1,
				pageSize: 10,
				hasMore: true
			}
		},
		
		onLoad() {
			this.loadReviewList();
		},
		
		methods: {
			switchTab(value) {
				this.currentTab = value;
				this.page = 1;
				this.reviewList = [];
				this.hasMore = true;
				this.loadReviewList();
			},
			
			loadReviewList() {
				uni.showLoading({ title: '加载中...' });
				
				const params = {
					page: this.page,
					pageSize: this.pageSize,
					type: this.currentTab === 'all' ? null : this.currentTab
				};
				
				deliveryApi.getReviews(params).then(res => {
					uni.hideLoading();
					const list = res.list || res.records || [];
                    
                    const mappedList = list.map(item => ({
                        ...item,
                        userName: item.userName || item.user_name || item.name || '匿名用户',
                        orderNo: item.orderNo || item.order_no,
                        replyTime: item.replyTime || item.reply_time,
                        avatar: item.avatar || item.avatarUrl || item.avatar_url || '/static/default-avatar.png'
                    }));
					
					if (this.page === 1) {
						this.reviewList = mappedList;
						// Update stats if available in response
						if (res.stats) {
							this.totalReviews = res.stats.total || 0;
							this.goodRate = res.stats.goodRate || res.stats.good_rate || 100;
							this.avgScore = res.stats.avgScore || res.stats.avg_score || 5.0;
							this.tagStats = res.stats.tags || [];
							this.filterTabs = [
								{ label: '全部', value: 'all', count: res.stats.total },
								{ label: '好评', value: 'good', count: res.stats.goodCount || res.stats.good_count },
								{ label: '中评', value: 'medium', count: res.stats.mediumCount || res.stats.medium_count },
								{ label: '差评', value: 'bad', count: res.stats.badCount || res.stats.bad_count }
							];
						}
					} else {
						this.reviewList = [...this.reviewList, ...mappedList];
					}
					
					this.hasMore = list.length >= this.pageSize;
				}).catch(err => {
					uni.hideLoading();
					// uni.showToast({ title: '加载失败', icon: 'none' });
				});
			},
			
			loadMore() {
				if (!this.hasMore) return;
				this.page++;
				this.loadReviewList();
			},
			
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: #F5F7FA;
		display: flex;
		flex-direction: column;
	}

	/* 评分卡片 */
	.score-card {
		margin: 16px;
		padding: 24px;
		background: linear-gradient(135deg, #FFFFFF 0%, #FFF9F5 100%);
		border-radius: 24px;
		box-shadow: 0 8px 24px rgba(255, 107, 53, 0.08);
	}

	.score-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20px;
	}

	.score-left {
		display: flex;
		align-items: center;
		gap: 16px;
	}

	.score-num {
		font-size: 48px;
		font-weight: 700;
		color: #FF6B35;
		line-height: 1;
		font-family: 'DIN Alternate', sans-serif;
	}

	.score-stars {
		display: flex;
		flex-direction: column;
		gap: 4px;
	}

	.stars-row {
		display: flex;
		gap: 2px;
	}

	.star-icon {
		font-size: 16px;
		color: #E0E0E0;
	}

	.star-icon.active {
		color: #FFB300;
	}

	.total-reviews {
		font-size: 12px;
		color: #999999;
	}

	.rate-circle {
		width: 70px;
		height: 70px;
		border-radius: 50%;
		border: 4px solid #FFF5F0;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		background: #FFFFFF;
		box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
	}

	.rate-value {
		font-size: 18px;
		font-weight: 700;
		color: #FF6B35;
	}

	.rate-label {
		font-size: 10px;
		color: #999999;
	}

	.tags-cloud {
		display: flex;
		flex-wrap: wrap;
		gap: 8px;
		padding-top: 16px;
		border-top: 1px solid rgba(0, 0, 0, 0.03);
	}

	.tag-pill {
		padding: 6px 12px;
		background: #FFFFFF;
		border: 1px solid #F0F0F0;
		border-radius: 16px;
		display: flex;
		align-items: center;
		gap: 4px;
	}

	.tag-text {
		font-size: 12px;
		color: #666666;
	}

	.tag-count {
		font-size: 10px;
		color: #999999;
		background: #F5F7FA;
		padding: 2px 6px;
		border-radius: 8px;
	}

	/* 筛选栏 */
	.filter-bar {
		padding: 0 16px 12px;
	}

	.filter-scroll {
		white-space: nowrap;
	}

	.filter-item {
		display: inline-block;
		padding: 8px 20px;
		margin-right: 10px;
		background: #FFFFFF;
		border-radius: 20px;
		font-size: 13px;
		color: #666666;
		transition: all 0.3s;
	}

	.filter-item.active {
		background: #333333;
		color: #FFFFFF;
		font-weight: 500;
		box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
	}

	/* 评价列表 */
	.review-list {
		flex: 1;
		padding: 0 16px;
	}

	.review-card {
		background: #FFFFFF;
		border-radius: 16px;
		padding: 16px;
		margin-bottom: 12px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
	}

	.card-header {
		display: flex;
		gap: 12px;
		margin-bottom: 12px;
	}

	.user-avatar {
		width: 40px;
		height: 40px;
		border-radius: 50%;
		background: #F0F0F0;
	}

	.header-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.user-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.user-name {
		font-size: 14px;
		font-weight: 600;
		color: #333333;
	}

	.review-time {
		font-size: 11px;
		color: #999999;
	}

	.star-row {
		display: flex;
		gap: 2px;
	}

	.mini-star {
		font-size: 12px;
		color: #E0E0E0;
	}

	.mini-star.active {
		color: #FFB300;
	}

	.review-body {
		margin-bottom: 12px;
	}

	.content-text {
		font-size: 14px;
		color: #333333;
		line-height: 1.6;
		display: block;
		margin-bottom: 8px;
	}

	.review-tags {
		display: flex;
		flex-wrap: wrap;
		gap: 6px;
	}

	.mini-tag {
		font-size: 11px;
		color: #FF6B35;
		background: #FFF5F0;
		padding: 2px 8px;
		border-radius: 4px;
	}

	.order-ref {
		display: flex;
		align-items: center;
		gap: 8px;
		padding: 8px 12px;
		background: #F9FAFC;
		border-radius: 8px;
		margin-bottom: 12px;
	}

	.ref-label {
		font-size: 11px;
		color: #999999;
	}

	.ref-value {
		font-size: 11px;
		color: #666666;
		font-family: monospace;
	}

	.reply-box {
		background: #F5F7FA;
		border-radius: 12px;
		padding: 12px;
		position: relative;
	}

	.reply-box::before {
		content: '';
		position: absolute;
		top: -6px;
		left: 20px;
		width: 12px;
		height: 12px;
		background: #F5F7FA;
		transform: rotate(45deg);
	}

	.reply-top {
		display: flex;
		justify-content: space-between;
		margin-bottom: 4px;
	}

	.reply-title {
		font-size: 12px;
		font-weight: 600;
		color: #333333;
	}

	.reply-time {
		font-size: 11px;
		color: #999999;
	}

	.reply-text {
		font-size: 13px;
		color: #666666;
		line-height: 1.5;
	}


	.empty-state {
		padding: 60px 0;
		text-align: center;
	}

	.empty-emoji {
		font-size: 48px;
		margin-bottom: 12px;
		display: block;
	}

	.empty-text {
		font-size: 14px;
		color: #999999;
	}

	.loading-more {
		text-align: center;
		padding: 20px;
		font-size: 12px;
		color: #999999;
	}
</style>