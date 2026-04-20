<template>
	<view class="container">
		<!-- 骑手工作台 -->
		<view class="delivery-view">
			<scroll-view class="scroll-content-delivery" scroll-y>
				<!-- 1. 顶部收入统计区 -->
				<view class="rider-stats-header" :style="{paddingTop: (statusBarHeight + 20) + 'px'}">
					<view class="working-status-tag" @click="toggleWorkStatus">
						<text class="status-dot" :class="{ 'active': isWorking }"></text>
						<text class="status-text">{{ isWorking ? '今日接单中' : '休息中' }}</text>
						<text class="switch-tip">点击切换</text>
					</view>
					
					<view class="role-switch-back" @click="switchToUser">
						<uni-icons type="person" size="14" color="#5C768D"></uni-icons>
						<text>切换用户</text>
					</view>
					
					<text class="income-label">今日预计收入</text>
					<view class="income-val-row">
						<text class="currency">¥</text>
						<text class="amount">{{ workbenchData.todayStats.income }}</text>
					</view>
					
					<view class="header-sub-stats">
						<view class="sub-stat-item">
							<text class="sub-label">已完成</text>
							<text class="sub-value">{{ workbenchData.todayStats.completedCount }}</text>
							<text class="sub-unit">单</text>
						</view>
						<view class="v-line"></view>
						<view class="sub-stat-item">
							<text class="sub-label">当前评分</text>
							<text class="sub-value">{{ workbenchData.todayStats.rating }}</text>
							<text class="sub-unit">分</text>
						</view>
					</view>
				</view>

				<!-- 2. 抢单大厅入口卡片 -->
				<view class="grab-entrance" @click="navigateTo('/pages/delivery/orders/grab')">
					<view class="grab-box">
						<text class="grab-title">抢单大厅</text>
						<view class="grab-tag">NEW</view>
					</view>
					<uni-icons type="right" size="20" color="#FFF"></uni-icons>
				</view>

				<!-- 3. 功能网格 -->
				<view class="function-grid">
					<view class="func-item" @click="navigateTo('/pages/delivery/orders/list?status=2')">
						<view class="func-icon-wrap bg-orange">
							<text class="emoji">📦</text>
							<view class="badge" v-if="workbenchData.pendingOrderCount > 0">{{ workbenchData.pendingOrderCount }}</view>
						</view>
						<text class="func-name">待取货({{ workbenchData.pendingOrderCount }})</text>
					</view>
					<view class="func-item" @click="navigateTo('/pages/delivery/orders/list?status=3')">
						<view class="func-icon-wrap bg-blue">
							<text class="emoji">🚚</text>
							<view class="badge" v-if="workbenchData.processingOrderCount > 0">{{ workbenchData.processingOrderCount }}</view>
						</view>
						<text class="func-name">配送中({{ workbenchData.processingOrderCount }})</text>
					</view>
					<view class="func-item" @click="navigateTo('/pages/delivery/income/income-detail')">
						<view class="func-icon-wrap bg-grey">
							<text class="emoji">📜</text>
						</view>
						<text class="func-name">收入明细</text>
					</view>
					<view class="func-item" @click="navigateTo('/pages/delivery/profile/stats')">
						<view class="func-icon-wrap bg-purple">
							<text class="emoji">📊</text>
						</view>
						<text class="func-name">订单统计</text>
					</view>
					<view class="func-item" @click="navigateTo('/pages/delivery/profile/evaluation')">
						<view class="func-icon-wrap bg-white">
							<text class="emoji">💬</text>
						</view>
						<text class="func-name">服务态度</text>
					</view>
					<view class="func-item" @click="navigateTo('/pages/delivery/profile/complaint')">
						<view class="func-icon-wrap bg-yellow">
							<text class="emoji">⚖️</text>
						</view>
						<text class="func-name">违规中心</text>
					</view>
					<view class="func-item" @click="navigateTo('/pages/delivery/income/withdraw')">
						<view class="func-icon-wrap bg-blue-light">
							<text class="emoji">💰</text>
						</view>
						<text class="func-name">提现管理</text>
					</view>
					<view class="func-item" @click="navigateTo('/pages/delivery/notices/list')">
						<view class="func-icon-wrap bg-yellow-bright">
							<text class="emoji">🔔</text>
						</view>
						<text class="func-name">系统公告</text>
					</view>
				</view>

				<!-- 4. 实时播报 -->
				<view class="broadcast">
					<view class="bc-inner">
						<text class="bc-icon">📢</text>
						<text class="bc-text">实时播报: {{ broadcastMsg }}</text>
						<uni-icons type="right" size="14" color="#D1D5DB"></uni-icons>
					</view>
				</view>

				<!-- 5. 任务动态 -->
				<view class="dynamics">
					<view class="dyn-head">
						<text class="dyn-title">任务动态</text>
						<view class="dyn-more" @click="navigateTo('/pages/delivery/orders/history')">
							<text>历史动态</text>
							<uni-icons type="right" size="12" color="#9CA3AF"></uni-icons>
						</view>
					</view>
					<view class="dyn-content">
						<view class="timeline-empty" v-if="!workbenchData.recentDynamics || workbenchData.recentDynamics.length === 0">
							<text>暂无动态</text>
						</view>
						<view class="timeline-item" v-for="(item, index) in workbenchData.recentDynamics" :key="index">
							<text class="tl-time">{{ item.time }}</text>
							<view class="tl-node">
								<view class="tl-dot"></view>
								<view class="tl-line" v-if="index !== workbenchData.recentDynamics.length - 1"></view>
							</view>
							<view class="tl-main">
								<view class="tl-title-row">
									<text class="tl-title">{{ item.title }}</text>
									<text class="tl-tag" :class="item.tagClass">{{ item.tagText }}</text>
								</view>
								<text class="tl-desc">{{ item.desc }}</text>
							</view>
						</view>
					</view>
				</view>

				<view class="safe-bottom"></view>
			</scroll-view>
		</view>

		<!-- 工作状态切换确认 -->
		<uni-popup ref="workStatusPopup" type="center">
			<view class="popup-box">
				<view class="popup-title">{{ isWorking ? '切换休息' : '开始接单' }}</view>
				<view class="popup-text">
					{{ isWorking ? '切换为休息状态后将停止接收新订单推送，确定吗？' : '开工后系统将为您实时推送附近订单，确定吗？' }}
				</view>
				<view class="popup-btns">
					<button class="btn-cancel" @click="$refs.workStatusPopup.close()">取消</button>
					<button class="btn-confirm" @click="confirmToggleWorkStatus">确定</button>
				</view>
			</view>
		</uni-popup>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js';

	export default {
		data() {
			return {
				statusBarHeight: 20,
				isWorking: false,
				broadcastMsg: '欢迎回来，开启高效接单的一天吧',
				workbenchData: {
					todayStats: { income: '0.00', completedCount: 0, rating: '5.0' },
					pendingOrderCount: 0,
					processingOrderCount: 0,
					recentDynamics: []
				},
				locationTimer: null
			}
		},
		onLoad() {
			const sys = uni.getSystemInfoSync();
			this.statusBarHeight = sys.statusBarHeight || 20;
		},
		onShow() {
			this.fetchWorkbenchData();
		},
		onHide() {
			this.stopLocationPoll();
		},
		onUnload() {
			this.stopLocationPoll();
		},
		methods: {
			fetchWorkbenchData() {
				deliveryApi.getWorkbenchData().then(res => {
					if (res) {
						this.isWorking = !!res.isWorking;
						this.workbenchData = {
							todayStats: res.todayStats || { income: '0.00', completedCount: 0, rating: '5.0' },
							pendingOrderCount: Number(res.pendingOrderCount || 0),
							processingOrderCount: Number(res.processingOrderCount || 0),
							recentDynamics: res.recentDynamics || []
						};
						if (this.workbenchData.pendingOrderCount > 0) {
							this.broadcastMsg = `当前校内有 ${this.workbenchData.pendingOrderCount} 个新订单待接手`;
						}
						this.checkLocationPoll();
					}
				}).catch(err => {
					console.error('获取工作台数据失败:', err);
				});
			},
			toggleWorkStatus() {
				this.$refs.workStatusPopup.open();
			},
			confirmToggleWorkStatus() {
				const newStatus = !this.isWorking;
				deliveryApi.toggleWorkStatus(newStatus).then(() => {
					this.isWorking = newStatus;
					this.$refs.workStatusPopup.close();
					this.checkLocationPoll();
					uni.showToast({
						title: this.isWorking ? '已开工' : '已休息状态',
						icon: 'success'
					});
					this.fetchWorkbenchData();
				}).catch(err => {
					console.error(err);
					this.$refs.workStatusPopup.close();
				});
			},
			checkLocationPoll() {
				if (this.isWorking) {
					this.startLocationPoll();
				} else {
					this.stopLocationPoll();
				}
			},
			startLocationPoll() {
				if (this.locationTimer) return;
				this.reportLocation();
				this.locationTimer = setInterval(() => {
					this.reportLocation();
				}, 30000);
			},
			stopLocationPoll() {
				if (this.locationTimer) {
					clearInterval(this.locationTimer);
					this.locationTimer = null;
				}
			},
			reportLocation() {
				uni.getLocation({
					type: 'gcj02',
					success: (res) => {
						deliveryApi.updateLocation(res.latitude, res.longitude).catch(e => {});
					}
				});
			},
			switchToUser() {
				uni.showModal({
					title: '提示',
					content: '确定要切换回普通用户模式吗？',
					success: (res) => {
						if (res.confirm) {
							uni.setStorageSync('currentRole', 'user');
							uni.reLaunch({
								url: '/pages/index/index'
							});
						}
					}
				});
			},
			navigateTo(url) {
				uni.navigateTo({
					url: url,
					fail: () => { uni.redirectTo({ url }); }
				});
			}
		}
	}
</script>

<style scoped>
	.container { background-color: #F7FBFF; min-height: 100vh; }
	.scroll-content-delivery { height: 100vh; }
	
	.rider-stats-header {
		background: linear-gradient(180deg, #E6F3FF 0%, #F7FBFF 100%);
		padding: 40rpx 40rpx 60rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		position: relative;
	}
	
	.working-status-tag {
		position: absolute;
		right: 32rpx;
		top: 60rpx;
		background: rgba(255, 255, 255, 0.9);
		padding: 8rpx 16rpx;
		border-radius: 30rpx;
		display: flex;
		align-items: center;
		gap: 8rpx;
		box-shadow: 0 4rpx 10rpx rgba(0,0,0,0.05);
	}
	
	.role-switch-back {
		position: absolute;
		left: 32rpx;
		top: 60rpx;
		background: rgba(255, 255, 255, 0.7);
		padding: 8rpx 20rpx;
		border-radius: 30rpx;
		display: flex;
		align-items: center;
		gap: 6rpx;
		font-size: 22rpx;
		color: #5C768D;
		box-shadow: 0 2rpx 6rpx rgba(0,0,0,0.03);
	}
	
	.status-dot { width: 12rpx; height: 12rpx; border-radius: 50%; background: #94A3B8; }
	.status-dot.active { background: #22C55E; box-shadow: 0 0 8rpx #22C55E; }
	.status-text { font-size: 22rpx; font-weight: bold; color: #334155; }
	.switch-tip { font-size: 16rpx; color: #94A3B8; }

	.income-label { font-size: 26rpx; color: #8BA2B9; margin-bottom: 12rpx; margin-top: 20rpx; }
	.income-val-row { display: flex; align-items: baseline; color: #FF7E4D; margin-bottom: 40rpx; }
	.currency { font-size: 36rpx; font-weight: bold; margin-right: 8rpx; }
	.amount { font-size: 90rpx; font-weight: 800; line-height: 1; }

	.header-sub-stats { display: flex; align-items: center; gap: 40rpx; }
	.sub-stat-item { display: flex; align-items: baseline; gap: 8rpx; }
	.sub-label { font-size: 24rpx; color: #8BA2B9; }
	.sub-value { font-size: 34rpx; font-weight: 700; color: #5C768D; }
	.sub-unit { font-size: 20rpx; color: #8BA2B9; }
	.v-line { width: 2rpx; height: 30rpx; background: #DDE6EE; }

	.grab-entrance {
		margin: -30rpx 32rpx 32rpx;
		background: linear-gradient(90deg, #4F46E5, #6366F1);
		height: 120rpx;
		border-radius: 60rpx;
		padding: 0 40rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		box-shadow: 0 10rpx 25rpx rgba(79, 70, 229, 0.2);
	}
	.grab-box { display: flex; align-items: center; gap: 16rpx; }
	.grab-title { font-size: 38rpx; font-weight: 800; color: #FFF; letter-spacing: 2rpx; }
	.grab-tag { background: #FF6B35; color: #FFF; font-size: 18rpx; font-weight: bold; padding: 2rpx 10rpx; border-radius: 8rpx; }

	.function-grid {
		background: #FFF;
		margin: 0 32rpx 32rpx;
		border-radius: 36rpx;
		padding: 32rpx 10rpx;
		display: flex;
		flex-wrap: wrap;
		box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.02);
	}
	.func-item {
		width: 25%;
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 32rpx;
	}
	.func-icon-wrap {
		width: 88rpx;
		height: 88rpx;
		border-radius: 28rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
		margin-bottom: 12rpx;
	}
	.bg-orange { background: #FFF5EC; }
	.bg-blue { background: #F0F7FF; }
	.bg-grey { background: #F5F7F9; }
	.bg-purple { background: #F5F3FF; }
	.bg-white { background: #FAFAFA; border: 1px solid #F3F4F6; }
	.bg-yellow { background: #FFFBF0; }
	.bg-blue-light { background: #F0FAFF; }
	.bg-yellow-bright { background: #FFFCF2; }
	
	.emoji { font-size: 40rpx; }
	.badge {
		position: absolute;
		top: -8rpx;
		right: -8rpx;
		background: #EF4444;
		color: #FFF;
		font-size: 20rpx;
		font-weight: 800;
		min-width: 30rpx;
		height: 30rpx;
		border-radius: 15rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border: 4rpx solid #FFF;
	}
	.func-name { font-size: 22rpx; color: #64748B; font-weight: 500; }

	.broadcast { margin: 0 32rpx 32rpx; }
	.bc-inner {
		background: #FFF;
		height: 88rpx;
		border-radius: 24rpx;
		padding: 0 28rpx;
		display: flex;
		align-items: center;
		gap: 20rpx;
		box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.02);
	}
	.bc-icon { font-size: 32rpx; }
	.bc-text { flex: 1; font-size: 24rpx; color: #94A3B8; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

	.dynamics {
		background: #FFF;
		margin: 0 32rpx 32rpx;
		border-radius: 36rpx;
		padding: 40rpx;
		box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.02);
	}
	.dyn-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 32rpx; }
	.dyn-title { font-size: 32rpx; font-weight: 800; color: #1E293B; }
	.dyn-more { display: flex; align-items: center; gap: 4rpx; font-size: 22rpx; color: #9CA3AF; }

	.timeline-item { display: flex; margin-bottom: 32rpx; }
	.tl-time { width: 80rpx; font-size: 22rpx; color: #94A3B8; }
	.tl-node { width: 40rpx; display: flex; flex-direction: column; align-items: center; margin: 0 16rpx; }
	.tl-dot { width: 12rpx; height: 12rpx; border-radius: 50%; background: #38BDF8; margin-top: 10rpx; }
	.tl-line { width: 2rpx; flex: 1; background: #F1F5F9; margin-top: 8rpx; }
	.tl-main { flex: 1; }
	.tl-title-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4rpx; }
	.tl-title { font-size: 26rpx; font-weight: 700; color: #1E293B; }
	.tl-tag { font-size: 18rpx; padding: 2rpx 12rpx; border-radius: 8rpx; }
	.tl-tag.success { background: #F0FDF4; color: #22C55E; }
	.tl-tag.warning { background: #FFFBEB; color: #F59E0B; }
	.tl-desc { font-size: 22rpx; color: #64748B; }
	.timeline-empty { text-align: center; padding: 32rpx; color: #94A3B8; font-size: 24rpx; }

	.safe-bottom { height: 60rpx; }

	.popup-box { width: 560rpx; background: #FFF; border-radius: 32rpx; padding: 48rpx; }
	.popup-title { text-align: center; font-size: 34rpx; font-weight: 800; margin-bottom: 24rpx; color: #1E293B; }
	.popup-text { text-align: center; font-size: 26rpx; color: #64748B; line-height: 1.6; margin-bottom: 48rpx; }
	.popup-btns { display: flex; gap: 24rpx; }
	.btn-cancel, .btn-confirm { flex: 1; height: 80rpx; border-radius: 40rpx; font-size: 28rpx; display: flex; align-items: center; justify-content: center; }
	.btn-cancel { background: #F1F5F9; color: #64748B; border: none; }
	.btn-confirm { background: linear-gradient(90deg, #4F46E5, #6366F1); color: #FFF; border: none; }
</style>
