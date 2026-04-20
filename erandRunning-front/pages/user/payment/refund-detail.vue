<template>
	<view class="container">
		<!-- 退款状态卡片 -->
		<view class="refund-status-card" :class="refundInfo.status">
			<view class="status-icon">
				<text class="icon">{{getStatusIcon(refundInfo.status)}}</text>
			</view>
			<view class="status-info">
				<text class="status-text">{{getStatusText(refundInfo.status)}}</text>
				<text class="status-desc">{{getStatusDesc(refundInfo.status)}}</text>
			</view>
		</view>

		<!-- 退款进度 -->
		<view class="refund-progress">
			<view class="progress-title">退款进度</view>
			<view class="progress-timeline">
				<view 
					class="timeline-item" 
					v-for="(item, index) in progressList" 
					:key="index"
					:class="{'active': item.active, 'current': item.current}"
				>
					<view class="timeline-dot">
						<view class="dot-inner" v-if="item.active"></view>
					</view>
					<view class="timeline-content">
						<text class="timeline-title">{{item.title}}</text>
						<text class="timeline-time">{{item.time}}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 退款信息 -->
		<view class="refund-info">
			<view class="info-title">退款信息</view>
			<view class="info-content">
				<view class="info-row">
					<text class="info-label">退款单号：</text>
					<text class="info-value">{{refundInfo.refundNo}}</text>
				</view>
				<view class="info-row">
					<text class="info-label">原订单号：</text>
					<text class="info-value">{{refundInfo.orderNo}}</text>
				</view>
				<view class="info-row">
					<text class="info-label">退款金额：</text>
					<text class="info-value price">¥{{refundInfo.amount}}</text>
				</view>
				<view class="info-row">
					<text class="info-label">退款原因：</text>
					<text class="info-value">{{refundInfo.reason}}</text>
				</view>
				<view class="info-row">
					<text class="info-label">申请时间：</text>
					<text class="info-value">{{refundInfo.applyTime}}</text>
				</view>
				<view class="info-row" v-if="refundInfo.processTime">
					<text class="info-label">处理时间：</text>
					<text class="info-value">{{refundInfo.processTime}}</text>
				</view>
				<view class="info-row" v-if="refundInfo.completeTime">
					<text class="info-label">完成时间：</text>
					<text class="info-value">{{refundInfo.completeTime}}</text>
				</view>
			</view>
		</view>

		<!-- 退款凭证 -->
		<view class="refund-evidence" v-if="refundInfo.evidence && refundInfo.evidence.length > 0">
			<view class="evidence-title">退款凭证</view>
			<view class="evidence-list">
				<image 
					class="evidence-img" 
					v-for="(img, index) in refundInfo.evidence" 
					:key="index"
					:src="img" 
					mode="aspectFill"
					@click="previewImage(index)"
				></image>
			</view>
		</view>

		<!-- 审核说明 -->
		<view class="refund-review" v-if="refundInfo.reviewNote">
			<view class="review-title">审核说明</view>
			<view class="review-content">{{refundInfo.reviewNote}}</view>
		</view>

		<!-- 操作按钮 -->
		<view class="action-buttons" v-if="showActions">
			<button class="action-btn cancel" @click="cancelRefund" v-if="refundInfo.status === 'pending'">
				取消申请
			</button>
			<button class="action-btn contact" @click="contactService">
				联系客服
			</button>
			<button class="action-btn appeal" @click="appealRefund" v-if="refundInfo.status === 'rejected'">
				申诉
			</button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				refundId: '',
				refundInfo: {
					id: 'refund001',
					refundNo: 'RF202305200001',
					orderNo: 'ER202305200001',
					amount: '25.00',
					reason: '配送员未送达',
					status: 'processing', // pending, processing, approved, rejected, completed
					applyTime: '2023-05-20 14:35:22',
					processTime: '2023-05-21 10:15:30',
					completeTime: '',
					evidence: [
						'https://picsum.photos/seed/refund1/300/300.jpg',
						'https://picsum.photos/seed/refund2/300/300.jpg'
					],
					reviewNote: '经核实，配送员确实未完成配送，同意退款申请。'
				},
				progressList: []
			}
		},
		computed: {
			showActions() {
				return this.refundInfo.status === 'pending' || 
					   this.refundInfo.status === 'rejected' || 
					   this.refundInfo.status === 'processing';
			}
		},
		onLoad(options) {
			if (options.id) {
				this.refundId = options.id;
				this.loadRefundDetail();
			}
		},
		methods: {
			loadRefundDetail() {
				// 模拟获取退款详情
				// 实际项目中应该从服务器获取
				
				// 根据状态生成进度列表
				this.generateProgressList();
			},
			generateProgressList() {
				const status = this.refundInfo.status;
				const progressList = [
					{
						title: '提交申请',
						time: this.refundInfo.applyTime,
						active: true,
						current: status === 'pending'
					},
					{
						title: '审核中',
						time: '',
						active: status !== 'pending',
						current: status === 'processing'
					},
					{
						title: this.getStatusProgressText(status),
						time: status === 'approved' ? this.refundInfo.processTime : '',
						active: status === 'approved' || status === 'rejected' || status === 'completed',
						current: status === 'approved' || status === 'rejected'
					},
					{
						title: '退款完成',
						time: this.refundInfo.completeTime,
						active: status === 'completed',
						current: false
					}
				];
				
				this.progressList = progressList;
			},
			getStatusIcon(status) {
				const iconMap = {
					'pending': '⏳',
					'processing': '🔍',
					'approved': '✅',
					'rejected': '❌',
					'completed': '🎉'
				};
				return iconMap[status] || '❓';
			},
			getStatusText(status) {
				const textMap = {
					'pending': '审核中',
					'processing': '处理中',
					'approved': '已通过',
					'rejected': '已拒绝',
					'completed': '已完成'
				};
				return textMap[status] || '未知状态';
			},
			getStatusDesc(status) {
				const descMap = {
					'pending': '您的退款申请已提交，等待审核',
					'processing': '退款申请正在处理中，请耐心等待',
					'approved': '退款申请已通过，将尽快为您退款',
					'rejected': '退款申请被拒绝，您可以申诉或联系客服',
					'completed': '退款已完成，款项已原路返回'
				};
				return descMap[status] || '';
			},
			getStatusProgressText(status) {
				if (status === 'approved') return '审核通过';
				if (status === 'rejected') return '审核拒绝';
				return '审核结果';
			},
			previewImage(index) {
				uni.previewImage({
					urls: this.refundInfo.evidence,
					current: index
				});
			},
			cancelRefund() {
				uni.showModal({
					title: '提示',
					content: '确定要取消退款申请吗？',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({
								title: '取消中...'
							});
							
							// 模拟取消退款申请
							setTimeout(() => {
								uni.hideLoading();
								uni.showToast({
									title: '已取消',
									icon: 'success'
								});
								
								// 返回上一页
								setTimeout(() => {
									uni.navigateBack();
								}, 1500);
							}, 1000);
						}
					}
				});
			},
			contactService() {
				uni.navigateTo({
					url: '/pages/user/order/contact?service=refund'
				});
			},
			appealRefund() {
				uni.navigateTo({
					url: '/pages/user/payment/refund-appeal?id=' + this.refundId
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F5F5F5;
		min-height: 100vh;
		padding-bottom: 20px;
	}

	/* 退款状态卡片 */
	.refund-status-card {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		padding: 25px 20px;
		display: flex;
		align-items: center;
		color: #FFFFFF;
	}

	.refund-status-card.pending {
		background: linear-gradient(135deg, #FFA500 0%, #FFB84D 100%);
	}

	.refund-status-card.processing {
		background: linear-gradient(135deg, #3498DB 0%, #5DADE2 100%);
	}

	.refund-status-card.approved {
		background: linear-gradient(135deg, #2ECC71 0%, #58D68D 100%);
	}

	.refund-status-card.rejected {
		background: linear-gradient(135deg, #E74C3C 0%, #EC7063 100%);
	}

	.refund-status-card.completed {
		background: linear-gradient(135deg, #9B59B6 0%, #AF7AC5 100%);
	}

	.status-icon {
		width: 50px;
		height: 50px;
		background-color: rgba(255, 255, 255, 0.2);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 15px;
	}

	.icon {
		font-size: 28px;
	}

	.status-info {
		flex: 1;
	}

	.status-text {
		display: block;
		font-size: 18px;
		font-weight: 600;
		margin-bottom: 5px;
	}

	.status-desc {
		display: block;
		font-size: 14px;
		opacity: 0.9;
	}

	/* 退款进度 */
	.refund-progress {
		background-color: #FFFFFF;
		margin-top: 10px;
		padding: 15px;
	}

	.progress-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 20px;
	}

	.progress-timeline {
		position: relative;
		padding-left: 20px;
	}

	.progress-timeline::before {
		content: '';
		position: absolute;
		left: 8px;
		top: 10px;
		bottom: 10px;
		width: 2px;
		background-color: #E0E0E0;
	}

	.timeline-item {
		position: relative;
		padding-bottom: 25px;
	}

	.timeline-item:last-child {
		padding-bottom: 0;
	}

	.timeline-item:last-child::before {
		display: none;
	}

	.timeline-dot {
		position: absolute;
		left: -20px;
		top: 5px;
		width: 16px;
		height: 16px;
		border-radius: 50%;
		background-color: #E0E0E0;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.timeline-item.active .timeline-dot {
		background-color: #FF6B35;
	}

	.timeline-item.current .timeline-dot {
		width: 20px;
		height: 20px;
		left: -22px;
		top: 3px;
		background-color: #FF6B35;
		box-shadow: 0 0 0 4px rgba(255, 107, 53, 0.2);
	}

	.dot-inner {
		width: 8px;
		height: 8px;
		border-radius: 50%;
		background-color: #FFFFFF;
	}

	.timeline-content {
		padding-left: 10px;
	}

	.timeline-title {
		display: block;
		font-size: 14px;
		color: #333333;
		margin-bottom: 4px;
	}

	.timeline-item.active .timeline-title {
		font-weight: 600;
	}

	.timeline-item:not(.active) .timeline-title {
		color: #999999;
	}

	.timeline-time {
		display: block;
		font-size: 12px;
		color: #999999;
	}

	/* 退款信息 */
	.refund-info {
		background-color: #FFFFFF;
		margin-top: 10px;
		padding: 15px;
	}

	.info-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 15px;
	}

	.info-content {
		background-color: #F8F8F8;
		border-radius: 8px;
		padding: 12px;
	}

	.info-row {
		display: flex;
		margin-bottom: 8px;
	}

	.info-row:last-child {
		margin-bottom: 0;
	}

	.info-label {
		font-size: 14px;
		color: #666666;
		width: 80px;
	}

	.info-value {
		font-size: 14px;
		color: #333333;
		flex: 1;
	}

	.info-value.price {
		color: #FF6B35;
		font-weight: 600;
	}

	/* 退款凭证 */
	.refund-evidence {
		background-color: #FFFFFF;
		margin-top: 10px;
		padding: 15px;
	}

	.evidence-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 15px;
	}

	.evidence-list {
		display: flex;
		flex-wrap: wrap;
	}

	.evidence-img {
		width: 80px;
		height: 80px;
		border-radius: 8px;
		margin-right: 10px;
		margin-bottom: 10px;
	}

	/* 审核说明 */
	.refund-review {
		background-color: #FFFFFF;
		margin-top: 10px;
		padding: 15px;
	}

	.review-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 15px;
	}

	.review-content {
		background-color: #F8F8F8;
		border-radius: 8px;
		padding: 12px;
		font-size: 14px;
		color: #333333;
		line-height: 1.6;
	}

	/* 操作按钮 */
	.action-buttons {
		display: flex;
		margin-top: 20px;
		padding: 0 15px;
	}

	.action-btn {
		flex: 1;
		height: 44px;
		line-height: 44px;
		text-align: center;
		border-radius: 22px;
		font-size: 15px;
		margin-right: 10px;
		border: none;
	}

	.action-btn:last-child {
		margin-right: 0;
	}

	.action-btn.cancel {
		background-color: #F5F5F5;
		color: #666666;
	}

	.action-btn.contact {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
	}

	.action-btn.appeal {
		background-color: #3498DB;
		color: #FFFFFF;
	}
</style>