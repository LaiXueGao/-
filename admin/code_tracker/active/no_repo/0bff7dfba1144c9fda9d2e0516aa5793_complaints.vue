�Z<template>
	<view class="container">
		<!-- 投诉统计 -->
		<view class="stats-section">
			<view class="stats-card">
				<view class="stats-item">
					<text class="stats-value">{{stats.totalCount}}</text>
					<text class="stats-label">总投诉数</text>
				</view>
				<view class="stats-divider"></view>
				<view class="stats-item">
					<text class="stats-value">{{stats.processingCount}}</text>
					<text class="stats-label">处理中</text>
				</view>
				<view class="stats-divider"></view>
				<view class="stats-item">
					<text class="stats-value">{{stats.resolvedCount}}</text>
					<text class="stats-label">已解决</text>
				</view>
			</view>
		</view>

		<!-- 投诉列表 -->
		<view class="complaint-list" v-if="complaintList.length > 0">
			<view class="complaint-item" v-for="(item, index) in complaintList" :key="index">
				<view class="complaint-header">
					<view class="complaint-info">
						<text class="complaint-id">投诉编号：{{item.id}}</text>
						<text class="complaint-time">{{item.createTime}}</text>
					</view>
					<view class="complaint-status" :class="item.status">
						<text class="status-text">{{getStatusText(item.status)}}</text>
					</view>
				</view>
				
				<view class="complaint-content">
					<view class="content-row">
						<text class="content-label">投诉对象：</text>
						<text class="content-value">{{item.target}}</text>
					</view>
					<view class="content-row">
						<text class="content-label">投诉类型：</text>
						<text class="content-value">{{getComplaintTypeText(item.type)}}</text>
					</view>
					<view class="content-row">
						<text class="content-label">投诉内容：</text>
						<text class="content-value">{{item.content}}</text>
					</view>
					<view class="complaint-images" v-if="item.images && item.images.length > 0">
						<image 
							class="complaint-image" 
							:src="image" 
							mode="aspectFill"
							v-for="(image, imgIndex) in item.images" 
							:key="imgIndex"
							@click="previewImage(item.images, imgIndex)"
						></image>
					</view>
				</view>
				
				<view class="complaint-footer" v-if="item.result">
					<view class="result-row">
						<text class="result-label">处理结果：</text>
						<text class="result-value">{{item.result}}</text>
					</view>
				</view>
				
				<view class="complaint-actions">
					<view class="action-btn" @click="viewDetail(item)">
						<text class="action-text">查看详情</text>
					</view>
					<view class="action-btn" v-if="item.status === 'pending'" @click="cancelComplaint(item)">
						<text class="action-text">取消投诉</text>
					</view>
					<view class="action-btn" v-if="item.status === 'resolved'" @click="evaluateComplaint(item)">
						<text class="action-text">评价处理</text>
					</view>
				</view>
			</view>
			
			<!-- 加载更多 -->
			<view class="load-more" v-if="hasMore" @click="loadMore">
				<text class="load-text">{{loading ? '加载中...' : '点击加载更多'}}</text>
			</view>
			
			<!-- 没有更多数据 -->
			<view class="no-more" v-else>
				<text class="no-more-text">没有更多投诉记录了</text>
			</view>
		</view>
		
		<!-- 空状态 -->
		<view class="empty-state" v-else>
			<image class="empty-icon" src="/static/images/empty-complaint.png" mode="aspectFit"></image>
			<text class="empty-text">暂无投诉记录</text>
			<text class="empty-desc">遇到问题可以发起投诉，我们会尽快处理</text>
			<button class="create-complaint-btn" @click="createComplaint">发起投诉</button>
		</view>

		<!-- 发起投诉按钮 -->
		<view class="create-btn-wrapper" v-if="complaintList.length > 0">
			<button class="create-btn" @click="createComplaint">发起投诉</button>
		</view>
	</view>
</template>

<script>
	import complaintApi from '@/api/complaint.js'

	export default {
		data() {
			return {
				stats: {
					totalCount: 0,
					processingCount: 0,
					resolvedCount: 0
				},
				complaintList: [],
				page: 1,
				pageSize: 10,
				hasMore: true,
				loading: false
			}
		},
		onLoad() {
			this.loadStats();
			this.loadComplaints();
		},
		onPullDownRefresh() {
			this.page = 1;
			this.hasMore = true;
			this.loadComplaints(true).then(() => {
				uni.stopPullDownRefresh();
			});
		},
		methods: {
			loadStats() {
				complaintApi.getStats().then(res => {
					this.stats = res || { totalCount: 0, processingCount: 0, resolvedCount: 0 };
				});
			},
			loadComplaints(refresh = false) {
				return new Promise(resolve => {
					if (this.loading) {
						resolve();
						return;
					}
					
					this.loading = true;
					const params = {
						page: this.page,
						pageSize: this.pageSize
					};

					complaintApi.getList(params).then(res => {
						const list = res.list || res.records || [];
						if (refresh || this.page === 1) {
							this.complaintList = list;
						} else {
							this.complaintList = [...this.complaintList, ...list];
						}
						
						this.hasMore = list.length >= this.pageSize;
						if (this.hasMore) {
							this.page++;
						}
						this.loading = false;
						resolve();
					}).catch(err => {
						this.loading = false;
						resolve();
						uni.showToast({ title: '加载失败', icon: 'none' });
					});
				});
			},
			getComplaintTypeText(type) {
				const map = {
					1: '配送超时',
					2: '物品损坏',
					3: '服务态度差',
					4: '其他'
				};
				// Keep fallback for old string data if any
				if (typeof type === 'string' && !map[type]) return type;
				return map[type] || '其他';
			},
			getStatusText(status) {
				const statusMap = {
					'pending': '待处理',
					'processing': '处理中',
					'resolved': '已解决',
					'rejected': '已驳回',
					'cancelled': '已取消'
				};
				// 兼容后端返回数字状态 0:待处理 1:处理中 2:已解决 3:已驳回 4:已取消
				const statusIntMap = {
					0: '待处理',
					1: '处理中',
					2: '已解决',
					3: '已驳回',
					4: '已取消'
				};
				if (typeof status === 'number') return statusIntMap[status] || '未知状态';
				return statusMap[status] || '未知状态';
			},
			loadMore() {
				if (!this.hasMore || this.loading) return;
				this.loadComplaints();
			},
			previewImage(images, current) {
				uni.previewImage({
					urls: images,
					current: current
				});
			},
			viewDetail(complaint) {
				uni.navigateTo({
					url: '/pages/user/profile/complaint-detail?id=' + complaint.id
				});
			},
			cancelComplaint(complaint) {
				uni.showModal({
					title: '提示',
					content: '确定要取消这条投诉吗？',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: '处理中...' });
							
							complaintApi.cancel(complaint.id).then(() => {
								uni.hideLoading();
								uni.showToast({ title: '投诉已取消', icon: 'success' });
								
								// 刷新列表
								this.page = 1;
								this.loadComplaints(true);
								this.loadStats(); // 刷新统计
							}).catch(err => {
								uni.hideLoading();
							});
						}
					}
				});
			},
			evaluateComplaint(complaint) {
				uni.navigateTo({
					url: '/pages/user/profile/complaint-evaluate?id=' + complaint.id
				});
			},
			createComplaint() {
				// 引导用户去订单列表选择订单
				uni.showToast({ title: '请在订单详情页发起投诉', icon: 'none' });
				setTimeout(() => {
					uni.switchTab({
						url: '/pages/user/order/list' // Assuming this is the tab for orders
					});
				}, 1500);
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F5F5F5;
		min-height: 100vh;
		padding-bottom: 80px;
	}

	/* 投诉统计 */
	.stats-section {
		background-color: #FFFFFF;
		padding: 15px;
		margin-bottom: 10px;
	}

	.stats-card {
		display: flex;
		align-items: center;
		background-color: #FFF0EB;
		border-radius: 12px;
		padding: 20px 0;
	}

	.stats-item {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.stats-value {
		font-size: 24px;
		font-weight: 600;
		color: #FF6B35;
		margin-bottom: 5px;
	}

	.stats-label {
		font-size: 12px;
		color: #666666;
	}

	.stats-divider {
		width: 1px;
		height: 40px;
		background-color: rgba(255, 107, 53, 0.2);
	}

	/* 投诉列表 */
	.complaint-list {
		padding: 0 15px;
	}

	.complaint-item {
		background-color: #FFFFFF;
		border-radius: 12px;
		padding: 15px;
		margin-bottom: 10px;
	}

	.complaint-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 10px;
	}

	.complaint-info {
		display: flex;
		flex-direction: column;
	}

	.complaint-id {
		font-size: 14px;
		color: #333333;
		font-weight: 500;
		margin-bottom: 3px;
	}

	.complaint-time {
		font-size: 12px;
		color: #999999;
	}

	.complaint-status {
		padding: 4px 8px;
		border-radius: 4px;
		font-size: 12px;
	}

	.complaint-status.pending {
		background-color: #FFF7E6;
		color: #FF9500;
	}

	.complaint-status.processing {
		background-color: #E6F7FF;
		color: #1890FF;
	}

	.complaint-status.resolved {
		background-color: #F6FFED;
		color: #52C41A;
	}

	.complaint-status.rejected {
		background-color: #FFF0F0;
		color: #FF4D4F;
	}

	.complaint-content {
		margin-bottom: 10px;
	}

	.content-row {
		display: flex;
		margin-bottom: 5px;
	}

	.content-label {
		width: 70px;
		font-size: 13px;
		color: #666666;
	}

	.content-value {
		flex: 1;
		font-size: 13px;
		color: #333333;
	}

	.complaint-images {
		display: flex;
		flex-wrap: wrap;
		margin-top: 10px;
	}

	.complaint-image {
		width: 80px;
		height: 80px;
		border-radius: 8px;
		margin-right: 10px;
		margin-bottom: 10px;
	}

	.complaint-footer {
		background-color: #F5F5F5;
		border-radius: 8px;
		padding: 10px;
		margin-bottom: 10px;
	}

	.result-row {
		display: flex;
	}

	.result-label {
		width: 70px;
		font-size: 13px;
		color: #666666;
	}

	.result-value {
		flex: 1;
		font-size: 13px;
		color: #333333;
	}

	.complaint-actions {
		display: flex;
		justify-content: flex-end;
	}

	.action-btn {
		padding: 6px 12px;
		border-radius: 4px;
		margin-left: 10px;
		border: 1px solid #E0E0E0;
	}

	.action-text {
		font-size: 12px;
		color: #666666;
	}

	/* 加载更多 */
	.load-more {
		height: 40px;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-top: 10px;
	}

	.load-text {
		font-size: 14px;
		color: #999999;
	}

	.no-more {
		height: 40px;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-top: 10px;
	}

	.no-more-text {
		font-size: 14px;
		color: #CCCCCC;
	}

	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding-top: 60px;
	}

	.empty-icon {
		width: 120px;
		height: 120px;
		margin-bottom: 20px;
	}

	.empty-text {
		font-size: 16px;
		color: #333333;
		margin-bottom: 10px;
	}

	.empty-desc {
		font-size: 14px;
		color: #999999;
		margin-bottom: 30px;
		text-align: center;
		padding: 0 30px;
	}

	.create-complaint-btn {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 14px;
		padding: 8px 24px;
		border-radius: 20px;
		border: none;
	}

	/* 发起投诉按钮 */
	.create-btn-wrapper {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: #FFFFFF;
		padding: 15px;
		box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
	}

	.create-btn {
		width: 100%;
		height: 44px;
		line-height: 44px;
		text-align: center;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 16px;
		border-radius: 22px;
		border: none;
	}
</style>� *cascade08��*cascade08�� *cascade08��*cascade08��) *cascade08�)�+*cascade08�+�8 *cascade08�8�9*cascade08�9�9 *cascade08�9�9*cascade08�9�9 *cascade08�9�9*cascade08�9�9 *cascade08�9�9*cascade08�9�9 *cascade08�9�9*cascade08�9�9 *cascade08�9�9*cascade08�9�9 *cascade08�9�9*cascade08�9�9 *cascade08�9�9*cascade08�9�9 *cascade08�9�:�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:*cascade08�:�: *cascade08�:�:�:�Z *cascade082?file:///d:/erandRunning-front/pages/user/profile/complaints.vue