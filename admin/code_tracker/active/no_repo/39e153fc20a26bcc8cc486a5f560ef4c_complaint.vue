�H<template>
	<view class="container">
		<!-- 统计卡片 -->
		<view class="stats-card card-style">
			<view class="stat-item">
				<text class="stat-number warning">{{ totalViolations }}</text>
				<text class="stat-label">违规次数</text>
			</view>
			<view class="stat-divider"></view>
			<view class="stat-item">
				<text class="stat-number">{{ penaltyPoints }}</text>
				<text class="stat-label">扣除积分</text>
			</view>
			<view class="stat-divider"></view>
			<view class="stat-item">
				<text class="stat-number success">{{ appealCount }}</text>
				<text class="stat-label">申诉成功</text>
			</view>
		</view>

		<!-- 违规记录列表 -->
		<view class="violation-list">
			<view 
				v-for="(item, index) in violationList" 
				:key="index"
				class="violation-card card-style"
				@click="goToDetail(item)"
			>
				<!-- 头部 -->
				<view class="card-header">
					<view class="header-left">
						<view class="type-badge" :class="'type-' + item.severity">
							{{ getSeverityText(item.severity) }}
						</view>
						<text class="violation-title">{{ item.type }}</text>
					</view>
					<view class="status-tag" :class="'status-' + item.status">
						{{ getStatusText(item.status) }}
					</view>
				</view>

				<!-- 内容 -->
				<view class="card-content">
					<view class="content-item">
						<text class="item-label">违规时间</text>
						<text class="item-value">{{ item.time }}</text>
					</view>
					<view class="content-item">
						<text class="item-label">违规原因</text>
						<text class="item-value">{{ item.reason }}</text>
					</view>
					<view class="content-item">
						<text class="item-label">处罚措施</text>
						<text class="item-value penalty">{{ item.penalty }}</text>
					</view>
				</view>

				<!-- 操作 -->
				<view class="card-actions" v-if="item.canAppeal">
					<button class="btn-appeal" @click.stop="appeal(item)">
						申诉
					</button>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view v-if="violationList.length === 0" class="empty-state">
			<text class="empty-icon">✅</text>
			<text class="empty-text">暂无违规记录</text>
			<text class="empty-tip">保持良好记录，继续加油！</text>
		</view>

		<!-- 违规说明 -->
		<view class="rules-card card-style">
			<view class="section-title">
				<text class="title-icon">📖</text>
				<text class="title-text">违规处罚说明</text>
			</view>
			<view 
				v-for="(rule, index) in rules" 
				:key="index"
				class="rule-item"
			>
				<view class="rule-header">
					<text class="rule-name">{{ rule.name }}</text>
					<text class="rule-penalty">{{ rule.penalty }}</text>
				</view>
				<text class="rule-desc">{{ rule.desc }}</text>
			</view>
		</view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				totalViolations: 2,
				penaltyPoints: 10,
				appealCount: 1,
				violationList: [
					{
						id: 1,
						type: '超时送达',
						severity: 'medium',
						status: 'processed',
						time: '2025-11-18 14:30',
						reason: '订单超过预计送达时间30分钟以上',
						penalty: '扣除5积分',
						canAppeal: false
					},
					{
						id: 2,
						type: '用户投诉',
						severity: 'low',
						status: 'appealing',
						time: '2025-11-15 10:20',
						reason: '用户反映服务态度不佳',
						penalty: '扣除5积分',
						canAppeal: false
					}
				],
				rules: [
					{
						name: '轻微违规',
						penalty: '扣5积分',
						desc: '首次超时、用户轻微投诉等'
					},
					{
						name: '一般违规',
						penalty: '扣10积分',
						desc: '多次超时、服务质量问题等'
					},
					{
						name: '严重违规',
						penalty: '扣20积分+停单',
						desc: '私自取消订单、恶意行为等'
					}
				]
			}
		},
		
		onLoad() {
			this.loadData();
		},

		onShow() {
			// Refresh data when returning from detail/submit
			this.loadData();
		},

		methods: {
			loadData() {
				this.loadStats();
				this.loadViolations();
			},

			loadStats() {
				deliveryApi.getViolationStats().then(res => {
					this.totalViolations = res.totalViolations;
					this.penaltyPoints = res.penaltyPoints;
					this.appealCount = res.appealCount;
				});
			},

			loadViolations() {
				deliveryApi.getViolationList({ page: 1, pageSize: 20 }).then(res => {
					const list = res.list || res.records || [];
					this.violationList = list.map(item => ({
						...item,
						canAppeal: item.status === 'processed' // Example logic
					}));
				});
			},

			// 查看详情
			goToDetail(item) {
				uni.navigateTo({
					url: `/pages/delivery/profile/complaint-detail?id=${item.id}`
				});
			},
			
			// 申诉
			appeal(item) {
				uni.navigateTo({
					url: `/pages/delivery/profile/complaint-submit?id=${item.id}`
				});
			},
			
			// 获取严重程度文本
			getSeverityText(severity) {
				const map = {
					'low': '轻微',
					'medium': '一般',
					'high': '严重'
				};
				return map[severity] || '一般';
			},
			
			// 获取状态文本
			getStatusText(status) {
				const map = {
					'pending': '待处理',
					'processed': '已处理',
					'appealing': '申诉中',
					'appealed': '申诉成功',
					'rejected': '申诉驳回'
				};
				return map[status] || status;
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

	/* 统计卡片 */
	.stats-card {
		display: flex;
		background: linear-gradient(135deg, #FFFFFF 0%, #FFF9F5 100%);
	}

	.stat-item {
		flex: 1;
		text-align: center;
	}

	.stat-number {
		font-size: 28px;
		font-weight: 700;
		color: #333333;
		display: block;
		margin-bottom: 6px;
	}

	.stat-number.warning {
		color: #F57C00;
	}

	.stat-number.success {
		color: #4CAF50;
	}

	.stat-label {
		font-size: 13px;
		color: #999999;
	}

	.stat-divider {
		width: 1px;
		background: #F0F0F0;
	}

	/* 违规卡片 */
	.violation-card {
		margin-bottom: 12px;
	}

	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding-bottom: 12px;
		border-bottom: 1px solid #F5F5F5;
		margin-bottom: 12px;
	}

	.header-left {
		display: flex;
		align-items: center;
		gap: 10px;
		flex: 1;
	}

	.type-badge {
		padding: 4px 10px;
		border-radius: 12px;
		font-size: 11px;
		font-weight: 600;
		flex-shrink: 0;
	}

	.type-badge.type-low {
		background: linear-gradient(135deg, #FFF9C4 0%, #FFF59D 100%);
		color: #F57C00;
	}

	.type-badge.type-medium {
		background: linear-gradient(135deg, #FFE0B2 0%, #FFCC80 100%);
		color: #E65100;
	}

	.type-badge.type-high {
		background: linear-gradient(135deg, #FFCDD2 0%, #EF9A9A 100%);
		color: #C62828;
	}

	.violation-title {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
	}

	.status-tag {
		padding: 4px 12px;
		border-radius: 12px;
		font-size: 12px;
		font-weight: 600;
		flex-shrink: 0;
	}

	.status-tag.status-pending {
		background: #FFF9C4;
		color: #F57C00;
	}

	.status-tag.status-processed {
		background: #E0E0E0;
		color: #757575;
	}

	.status-tag.status-appealing {
		background: #BBDEFB;
		color: #1976D2;
	}

	.status-tag.status-appealed {
		background: #C8E6C9;
		color: #388E3C;
	}

	/* 卡片内容 */
	.card-content {
		margin-bottom: 12px;
	}

	.content-item {
		display: flex;
		margin-bottom: 8px;
	}

	.content-item:last-child {
		margin-bottom: 0;
	}

	.item-label {
		font-size: 13px;
		color: #999999;
		width: 80px;
		flex-shrink: 0;
	}

	.item-value {
		flex: 1;
		font-size: 13px;
		color: #333333;
	}

	.item-value.penalty {
		color: #F57C00;
		font-weight: 600;
	}

	/* 操作按钮 */
	.card-actions {
		padding-top: 12px;
		border-top: 1px solid #F5F5F5;
		text-align: right;
	}

	.btn-appeal {
		padding: 6px 20px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		border: none;
		border-radius: 16px;
		font-size: 13px;
		font-weight: 600;
	}

	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 80px 20px;
	}

	.empty-icon {
		font-size: 60px;
		margin-bottom: 16px;
	}

	.empty-text {
		font-size: 16px;
		color: #333333;
		font-weight: 600;
		margin-bottom: 8px;
	}

	.empty-tip {
		font-size: 13px;
		color: #999999;
	}

	/* 规则说明 */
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

	.rule-item {
		margin-bottom: 16px;
		padding-bottom: 16px;
		border-bottom: 1px solid #F5F5F5;
	}

	.rule-item:last-child {
		margin-bottom: 0;
		padding-bottom: 0;
		border-bottom: none;
	}

	.rule-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 8px;
	}

	.rule-name {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
	}

	.rule-penalty {
		font-size: 14px;
		font-weight: 600;
		color: #F57C00;
	}

	.rule-desc {
		font-size: 13px;
		color: #666666;
		line-height: 1.6;
	}
</style>� *cascade08��*cascade08��H *cascade082Bfile:///d:/erandRunning-front/pages/delivery/profile/complaint.vue