<template>
	<view class="container">
		<!-- 评级头部卡片 -->
		<view class="rating-header card-style">
			<view class="rating-score">
				<view class="score-number">{{ overallScore }}</view>
				<view class="score-stars">
					<text 
						v-for="(star, index) in 5" 
						:key="index"
						class="star"
						:class="{'active': index < Math.floor(overallScore)}"
					>
						{{ index < Math.floor(overallScore) ? '★' : '☆' }}
					</text>
				</view>
				<text class="score-text">综合评分</text>
			</view>
			<view class="rating-stats">
				<view class="stat-item">
					<text class="stat-number">{{ totalOrders }}</text>
					<text class="stat-label">服务单数</text>
				</view>
				<view class="stat-divider"></view>
				<view class="stat-item">
					<text class="stat-number">{{ goodRate }}%</text>
					<text class="stat-label">好评率</text>
				</view>
			</view>
		</view>

		<!-- 评分维度 -->
		<view class="rating-dimensions card-style">
			<view class="section-title">
				<text class="title-icon">📊</text>
				<text class="title-text">评分维度</text>
			</view>
			<view 
				v-for="(item, index) in dimensions" 
				:key="index"
				class="dimension-item"
			>
				<view class="dimension-label">{{ item.name }}</view>
				<view class="dimension-bar">
					<view class="bar-bg">
						<view 
							class="bar-fill" 
							:style="{width: (item.score / 5 * 100) + '%'}"
						></view>
					</view>
					<text class="dimension-score">{{ item.score }}</text>
				</view>
			</view>
		</view>

		<!-- 评级标签 -->
		<view class="rating-tags card-style">
			<view class="section-title">
				<text class="title-icon">🏷️</text>
				<text class="title-text">用户评价标签</text>
			</view>
			<view class="tags-wrapper">
				<view 
					v-for="(tag, index) in tags" 
					:key="index"
					class="tag-item"
				>
					<text class="tag-text">{{ tag.name }}</text>
					<text class="tag-count">{{ tag.count }}</text>
				</view>
			</view>
		</view>

		<!-- 等级进度 -->
		<view class="level-progress card-style">
			<view class="section-title">
				<text class="title-icon">🎖️</text>
				<text class="title-text">等级进度</text>
			</view>
			<view class="level-info">
				<view class="current-level">
					<text class="level-badge">{{ currentLevel }}</text>
					<text class="level-name">{{ levelName }}</text>
				</view>
				<view class="level-bar">
					<view class="bar-track">
						<view 
							class="bar-progress" 
							:style="{width: levelProgress + '%'}"
						></view>
					</view>
					<text class="progress-text">{{ levelProgress }}%</text>
				</view>
				<view class="next-level">
					<text class="next-text">距离{{ nextLevel }}还需</text>
					<text class="next-count">{{ needOrders }}单</text>
				</view>
			</view>
		</view>

		<!-- 提升建议 -->
		<view class="suggestions card-style">
			<view class="section-title">
				<text class="title-icon">💡</text>
				<text class="title-text">提升建议</text>
			</view>
			<view 
				v-for="(item, index) in suggestions" 
				:key="index"
				class="suggestion-item"
			>
				<view class="suggestion-dot"></view>
				<text class="suggestion-text">{{ item }}</text>
			</view>
		</view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				overallScore: 0,
				totalOrders: 0,
				goodRate: 0,
				currentLevel: 'LV.1',
				levelName: '青铜骑手',
				nextLevel: 'LV.2 白银骑手',
				levelProgress: 0,
				needOrders: 0,
				dimensions: [
					{ name: '服务态度', score: 0 },
					{ name: '配送速度', score: 0 },
					{ name: '物品完整', score: 0 },
					{ name: '准时送达', score: 0 }
				],
				tags: [],
				suggestions: []
			}
		},
		onShow() {
			this.loadProfile();
		},
		methods: {
			loadProfile() {
				deliveryApi.getProfile().then(res => {
					this.overallScore = res.overallScore || 0;
					this.totalOrders = res.totalOrders || 0;
					this.goodRate = res.goodRate || 0;
					this.currentLevel = res.currentLevel || '';
					this.levelName = res.levelName || '';
					this.nextLevel = res.nextLevel || '';
					this.levelProgress = res.levelProgress || 0;
					this.needOrders = res.needOrders || 0;
					if (res.dimensions) this.dimensions = res.dimensions;
					if (res.tags) this.tags = res.tags;
					if (res.suggestions) this.suggestions = res.suggestions;
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: linear-gradient(180deg, #FFF5F0 0%, #F5F5F5 100%);
		padding: 16px;
		padding-bottom: 40px;
	}

	.card-style {
		background: #FFFFFF;
		border-radius: 16px;
		padding: 18px;
		margin-bottom: 16px;
		box-shadow: 0 2px 12px rgba(255, 107, 53, 0.06);
	}

	/* 评级头部 */
	.rating-header {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
	}

	.rating-score {
		text-align: center;
		padding: 20px 0;
	}

	.score-number {
		font-size: 56px;
		font-weight: 700;
		line-height: 1;
		margin-bottom: 12px;
	}

	.score-stars {
		margin-bottom: 8px;
	}

	.star {
		font-size: 24px;
		color: rgba(255, 255, 255, 0.3);
		margin: 0 2px;
	}

	.star.active {
		color: #FFD700;
	}

	.score-text {
		font-size: 14px;
		opacity: 0.9;
	}

	.rating-stats {
		display: flex;
		background: rgba(255, 255, 255, 0.15);
		backdrop-filter: blur(10px);
		border-radius: 12px;
		padding: 16px 0;
	}

	.stat-item {
		flex: 1;
		text-align: center;
	}

	.stat-number {
		font-size: 24px;
		font-weight: 700;
		display: block;
		margin-bottom: 6px;
	}

	.stat-label {
		font-size: 12px;
		opacity: 0.9;
	}

	.stat-divider {
		width: 1px;
		background: rgba(255, 255, 255, 0.2);
	}

	/* 标题 */
	.section-title {
		display: flex;
		align-items: center;
		margin-bottom: 16px;
	}

	.title-icon {
		font-size: 20px;
		margin-right: 8px;
	}

	.title-text {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	/* 评分维度 */
	.dimension-item {
		margin-bottom: 16px;
	}

	.dimension-item:last-child {
		margin-bottom: 0;
	}

	.dimension-label {
		font-size: 14px;
		color: #666666;
		margin-bottom: 8px;
	}

	.dimension-bar {
		display: flex;
		align-items: center;
		gap: 12px;
	}

	.bar-bg {
		flex: 1;
		height: 8px;
		background: #F0F0F0;
		border-radius: 4px;
		overflow: hidden;
	}

	.bar-fill {
		height: 100%;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 4px;
		transition: width 0.3s;
	}

	.dimension-score {
		font-size: 14px;
		font-weight: 600;
		color: #FF6B35;
		min-width: 30px;
		text-align: right;
	}

	/* 标签 */
	.tags-wrapper {
		display: flex;
		flex-wrap: wrap;
		gap: 10px;
	}

	.tag-item {
		display: flex;
		align-items: center;
		gap: 6px;
		padding: 8px 14px;
		background: linear-gradient(135deg, #FFF5F0 0%, #FFE8DC 100%);
		border-radius: 20px;
		border: 1px solid rgba(255, 107, 53, 0.2);
	}

	.tag-text {
		font-size: 13px;
		color: #FF6B35;
		font-weight: 500;
	}

	.tag-count {
		font-size: 12px;
		color: #FF6B35;
		background: rgba(255, 107, 53, 0.15);
		padding: 2px 6px;
		border-radius: 10px;
	}

	/* 等级进度 */
	.level-info {
		padding: 12px 0;
	}

	.current-level {
		display: flex;
		align-items: center;
		gap: 12px;
		margin-bottom: 16px;
	}

	.level-badge {
		width: 50px;
		height: 50px;
		background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 14px;
		font-weight: 700;
		color: #FFFFFF;
		box-shadow: 0 4px 12px rgba(255, 215, 0, 0.3);
	}

	.level-name {
		font-size: 18px;
		font-weight: 600;
		color: #333333;
	}

	.level-bar {
		display: flex;
		align-items: center;
		gap: 12px;
		margin-bottom: 12px;
	}

	.bar-track {
		flex: 1;
		height: 10px;
		background: #F0F0F0;
		border-radius: 5px;
		overflow: hidden;
	}

	.bar-progress {
		height: 100%;
		background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
		border-radius: 5px;
		transition: width 0.3s;
	}

	.progress-text {
		font-size: 14px;
		font-weight: 600;
		color: #FF6B35;
		min-width: 40px;
		text-align: right;
	}

	.next-level {
		display: flex;
		align-items: center;
		gap: 8px;
		padding: 12px;
		background: linear-gradient(135deg, #FFF9F5 0%, #FFFFFF 100%);
		border-radius: 8px;
	}

	.next-text {
		font-size: 13px;
		color: #666666;
	}

	.next-count {
		font-size: 16px;
		font-weight: 600;
		color: #FF6B35;
	}

	/* 建议 */
	.suggestion-item {
		display: flex;
		align-items: flex-start;
		gap: 10px;
		margin-bottom: 12px;
	}

	.suggestion-item:last-child {
		margin-bottom: 0;
	}

	.suggestion-dot {
		width: 6px;
		height: 6px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		border-radius: 50%;
		margin-top: 7px;
		flex-shrink: 0;
	}

	.suggestion-text {
		flex: 1;
		font-size: 14px;
		color: #666666;
		line-height: 1.6;
	}
</style>