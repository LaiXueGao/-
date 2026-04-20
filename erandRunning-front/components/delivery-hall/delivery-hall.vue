<template>
	<view class="delivery-hall">
		<!-- 骑手端内容区域 -->
		<scroll-view class="scroll-v" scroll-y>
			<!-- 1. 顶部收入统计区 (纯净版，移除状态切换和切换用户) -->
			<view class="stat-header" :style="{paddingTop: (statusBarHeight + 30) + 'px'}">
				<view class="income-box">
					<text class="label">今日预计收入</text>
					<view class="val">
						<text class="unit">¥</text>
						<text class="num">{{ workbenchData.todayStats.income }}</text>
					</view>
				</view>
				
				<view class="sub-stats">
					<view class="item">
						<text class="il">已完成</text>
						<view class="iv">{{ workbenchData.todayStats.completedCount }} <text class="iu">单</text></view>
					</view>
					<view class="line"></view>
					<view class="item">
						<text class="il">当前评分</text>
						<view class="iv">{{ workbenchData.todayStats.rating }} <text class="iu">分</text></view>
					</view>
				</view>
			</view>

			<!-- 2. 抢单大厅卡片 -->
			<view class="grab-portal" @click="go('/pages/delivery/orders/grab')">
				<view class="portal-body">
					<text class="portal-title">抢 单 大 厅</text>
					<view class="portal-tag">NEW</view>
				</view>
			</view>

			<!-- 3. 功能网格 -->
			<view class="menu-grid">
				<view class="menu-node" @click="go('/pages/delivery/orders/list?status=2')">
					<view class="node-ico bg-o">
						<text class="emoji">📦</text>
						<view class="dot-badge" v-if="workbenchData.pendingOrderCount > 0">{{ workbenchData.pendingOrderCount }}</view>
					</view>
					<text class="node-name">待取货({{ workbenchData.pendingOrderCount }})</text>
				</view>
				<view class="menu-node" @click="go('/pages/delivery/orders/list?status=3')">
					<view class="node-ico bg-b">
						<text class="emoji">🚚</text>
						<view class="dot-badge" v-if="workbenchData.processingOrderCount > 0">{{ workbenchData.processingOrderCount }}</view>
					</view>
					<text class="node-name">配送中({{ workbenchData.processingOrderCount }})</text>
				</view>
				<view class="menu-node" @click="go('/pages/delivery/income/income-detail')">
					<view class="node-ico bg-g">
						<text class="emoji">📜</text>
					</view>
					<text class="node-name">收入明细</text>
				</view>
				<view class="menu-node" @click="go('/pages/delivery/profile/stats')">
					<view class="node-ico bg-p">
						<text class="emoji">📊</text>
					</view>
					<text class="node-name">订单统计</text>
				</view>
				<view class="menu-node" @click="go('/pages/delivery/profile/evaluation')">
					<view class="node-ico bg-w">
						<text class="emoji">💬</text>
					</view>
					<text class="node-name">服务态度</text>
				</view>
				<view class="menu-node" @click="go('/pages/delivery/profile/complaint')">
					<view class="node-ico bg-y">
						<text class="emoji">⚖️</text>
					</view>
					<text class="node-name">违规中心</text>
				</view>
				<view class="menu-node" @click="go('/pages/delivery/income/withdraw')">
					<view class="node-ico bg-s">
						<text class="emoji">💰</text>
					</view>
					<text class="node-name">提现管理</text>
				</view>
				<view class="menu-node" @click="go('/pages/delivery/notices/list')">
					<view class="node-ico bg-l">
						<text class="emoji">🔔</text>
					</view>
					<text class="node-name">系统公告</text>
				</view>
			</view>

			<!-- 4. 实时播报 -->
			<view class="broadcast-wrap">
				<view class="bc-content">
					<text class="bc-ico">📢</text>
					<text class="bc-msg">实时播报: {{ broadcastMsg }}</text>
					<uni-icons type="right" size="14" color="#D1D5DB"></uni-icons>
				</view>
			</view>

			<!-- 5. 任务动态 -->
			<view class="dynamics-wrap">
				<view class="dyn-head">
					<text class="vh">任务动态</text>
					<view class="vm" @click="go('/pages/delivery/orders/history')">
						<text>历史动态</text>
						<uni-icons type="right" size="12" color="#94A3B8"></uni-icons>
					</view>
				</view>
				<view class="dyn-list">
					<view class="dyn-empty" v-if="!workbenchData.recentDynamics || workbenchData.recentDynamics.length === 0">
						<text>暂无动态</text>
					</view>
					<view class="dyn-li" v-for="(item, index) in workbenchData.recentDynamics" :key="index">
						<text class="li-t">{{ item.time }}</text>
						<view class="li-node">
							<view class="li-dot" :class="item.tagClass === 'warning' ? 'dot-o' : 'dot-b'"></view>
							<view class="li-line" v-if="index !== workbenchData.recentDynamics.length - 1"></view>
						</view>
						<view class="li-main">
							<view class="li-row">
								<text class="li-title">{{ item.title }}</text>
								<text class="li-tag" :class="item.tagClass">{{ item.tagText }}</text>
							</view>
							<text class="li-desc">{{ item.desc }}</text>
						</view>
					</view>
				</view>
			</view>

			<view class="bot-safe"></view>
		</scroll-view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js';

	export default {
		name: 'DeliveryHall',
		data() {
			return {
				statusBarHeight: 20,
				isWorking: true, // 默认处于工作状态
				broadcastMsg: '开启高效接单的一天吧',
				workbenchData: {
					todayStats: { income: '0.00', completedCount: 0, rating: '5.0' },
					pendingOrderCount: 0,
					processingOrderCount: 0,
					recentDynamics: []
				},
				locTimer: null
			}
		},
		created() {
			const sys = uni.getSystemInfoSync();
			this.statusBarHeight = sys.statusBarHeight || 20;
			this.fetchData();
		},
		beforeDestroy() {
			this.clearLocTimer();
		},
		methods: {
			fetchData() {
				deliveryApi.getWorkbenchData().then(res => {
					if (res) {
						// 即使删除了切换，我们逻辑上仍以此标志为准，确保位置上报功能正常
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
						this.handleLocTimer();
					}
				}).catch(e => console.error(e));
			},
			handleLocTimer() {
				if (this.isWorking) {
					if (!this.locTimer) {
						this.reportLoc();
						this.locTimer = setInterval(() => this.reportLoc(), 30000);
					}
				} else {
					this.clearLocTimer();
				}
			},
			clearLocTimer() {
				if (this.locTimer) {
					clearInterval(this.locTimer);
					this.locTimer = null;
				}
			},
			reportLoc() {
				uni.getLocation({
					type: 'gcj02',
					success: (res) => {
						deliveryApi.updateLocation(res.latitude, res.longitude).catch(() => {});
					}
				});
			},
			go(url) {
				uni.navigateTo({ url });
			}
		}
	}
</script>

<style scoped>
	.delivery-hall { background-color: #F7FBFF; min-height: 100vh; display: flex; flex-direction: column; width: 100%; border: none; }
	.scroll-v { flex: 1; height: 100vh; }

	/* 1. 顶部样式（移除顶层工具栏） */
	.stat-header {
		background: linear-gradient(180deg, #E6F3FF 0%, #F7FBFF 100%);
		padding: 40rpx 40rpx 60rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.income-box { display: flex; flex-direction: column; align-items: center; }
	.income-box .label { font-size: 26rpx; color: #8BA2B9; margin-bottom: 20rpx; }
	.income-box .val { display: flex; align-items: baseline; color: #FF7E4D; margin-bottom: 40rpx; }
	.unit { font-size: 40rpx; font-weight: bold; margin-right: 8rpx; }
	.num { font-size: 106rpx; font-weight: 800; line-height: 1; text-shadow: 0 4rpx 12rpx rgba(255, 126, 77, 0.15); }

	.sub-stats { display: flex; align-items: center; gap: 40rpx; }
	.sub-stats .item { display: flex; align-items: baseline; gap: 8rpx; }
	.il { font-size: 22rpx; color: #8BA2B9; }
	.iv { font-size: 34rpx; font-weight: 700; color: #1E293B; }
	.iu { font-size: 18rpx; color: #8BA2B9; }
	.line { width: 2rpx; height: 32rpx; background: #DDE6EE; }

	/* 2. 抢单大厅卡片 */
	.grab-portal {
		margin: -30rpx 40rpx 40rpx;
		background: #FFFFFF;
		height: 140rpx;
		border-radius: 70rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 10rpx 30rpx rgba(139, 162, 185, 0.15);
		border: 1rpx solid rgba(230, 243, 255, 0.8);
	}
	.portal-body { position: relative; }
	.portal-title { font-size: 44rpx; font-weight: 800; color: #334155; letter-spacing: 4rpx; }
	.portal-tag { position: absolute; top: -15rpx; right: -60rpx; background: linear-gradient(90deg, #FF6B35, #FF8E5B); color: #FFF; font-size: 18rpx; font-weight: bold; padding: 4rpx 10rpx; border-radius: 12rpx; transform: skew(-8deg); box-shadow: 0 4rpx 10rpx rgba(255, 107, 53, 0.3); }

	/* 3. 网格样式 */
	.menu-grid { background: #FFF; margin: 0 32rpx 32rpx; border-radius: 40rpx; padding: 40rpx 20rpx; display: flex; flex-wrap: wrap; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.02); }
	.menu-node { width: 25%; display: flex; flex-direction: column; align-items: center; margin-bottom: 36rpx; }
	.node-ico { width: 88rpx; height: 88rpx; border-radius: 28rpx; display: flex; align-items: center; justify-content: center; position: relative; margin-bottom: 14rpx; }
	.bg-o { background: #FFF5EC; } .bg-b { background: #F0F7FF; } .bg-g { background: #F5F7F9; } .bg-p { background: #F5F3FF; }
	.bg-w { background: #FAFAFA; border: 1rpx solid #F0F0F0; } .bg-y { background: #FFFBF0; } .bg-s { background: #F0FAFF; } .bg-l { background: #FFFCF2; }
	.emoji { font-size: 44rpx; }
	.dot-badge { position: absolute; top: -8rpx; right: -8rpx; min-width: 30rpx; height: 30rpx; background: #FF4D4F; border-radius: 50%; color: #FFF; font-size: 18rpx; font-weight: bold; display: flex; align-items: center; justify-content: center; border: 4rpx solid #FFF; }
	.node-name { font-size: 22rpx; color: #64748B; font-weight: 500; }

	/* 4. 播报展示 */
	.broadcast-wrap { margin: 0 32rpx 32rpx; }
	.bc-content { background: #FFF; height: 88rpx; border-radius: 24rpx; padding: 0 30rpx; display: flex; align-items: center; gap: 20rpx; box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.02); }
	.bc-ico { font-size: 32rpx; }
	.bc-msg { flex: 1; font-size: 24rpx; color: #94A3B8; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

	/* 5. 任务动态 */
	.dynamics-wrap { background: #FFF; margin: 0 32rpx 32rpx; border-radius: 40rpx; padding: 40rpx; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.02); }
	.dyn-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 40rpx; }
	.vh { font-size: 32rpx; font-weight: 800; color: #1E293B; }
	.vm { display: flex; align-items: center; gap: 6rpx; font-size: 22rpx; color: #94A3B8; }
	.dyn-li { display: flex; margin-bottom: 32rpx; }
	.li-t { width: 80rpx; font-size: 20rpx; color: #94A3B8; margin-top: 10rpx; }
	.li-node { width: 40rpx; display: flex; flex-direction: column; align-items: center; margin: 0 20rpx; }
	.li-dot { width: 12rpx; height: 12rpx; border-radius: 50%; margin-top: 14rpx; }
	.dot-b { background: #38BDF8; } .dot-o { background: #FDBA74; }
	.li-line { width: 2rpx; flex: 1; background: #F1F5F9; margin-top: 10rpx; }
	.li-main { flex: 1; }
	.li-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6rpx; }
	.li-title { font-size: 26rpx; font-weight: 700; color: #1E293B; }
	.li-tag { font-size: 18rpx; padding: 2rpx 12rpx; border-radius: 6rpx; }
	.li-tag.success { background: #F0FDF4; color: #22C55E; }
	.li-tag.warning { background: #FFFBEB; color: #F59E0B; }
	.li-desc { font-size: 22rpx; color: #64748B; }
	.dyn-empty { text-align: center; color: #94A3B8; font-size: 24rpx; padding: 30rpx 0; }

	.bot-safe { height: 120rpx; }
</style>
