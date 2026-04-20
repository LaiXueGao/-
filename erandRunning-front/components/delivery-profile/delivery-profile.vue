<template>
	<view class="delivery-profile">


		<!-- 骑手信息头部 -->
		<view class="profile-header">
			<view class="header-main">
				<view class="avatar-wrapper">
					<image class="avatar" :src="userInfo.avatar || '/static/default-avatar.png'" mode="aspectFill"></image>
				</view>
				<view class="info-content">
					<view class="name-row">
						<text class="rider-name">{{ userInfo.nickname || '骑手用户' }}</text>
						<view class="role-badge" @click="toggleRole">
							<text>切换为用户模式</text>
							<text class="switch-icon">🔄</text>
						</view>
					</view>
					<text class="rider-phone">{{ userInfo.phone || '138****8000' }}</text>
					<view class="badge-row">
						<view class="badge-item">
							<text class="badge-icon">⭐</text>
							<text class="badge-text">认证合伙人</text>
						</view>
						<view class="badge-item">
							<text class="badge-text">骑手身份已认证</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 收入与评分卡片 -->
			<view class="stats-card">
				<view class="stat-item" @click="navigateTo('/pages/delivery/income/index')">
					<view class="stat-left">
						<text class="stat-icon">👑</text>
						<text class="stat-label">今日收入</text>
					</view>
					<text class="stat-value">¥{{ stats.todayIncome || '95.00' }}</text>
				</view>
				<view class="stat-divider"></view>
				<view class="stat-item" @click="navigateTo('/pages/delivery/profile/index')">
					<view class="stat-left">
						<text class="stat-icon yellow">⭐</text>
						<text class="stat-label">我的评分</text>
					</view>
					<view class="stat-right">
						<text class="stat-value-large">{{ stats.rating || '4.9' }}</text>
						<text class="stat-unit">分</text>
						<uni-icons type="right" size="12" color="#CCC"></uni-icons>
					</view>
				</view>
			</view>
		</view>

		<!-- 核心业务列表 -->
		<view class="section-v2 first-section">
			<view class="list-card">
				<!-- 身份认证 -->
				<view class="list-item-v2" @click="navigateTo('/pages/delivery/profile/identity')">
					<view class="item-left">
						<view class="icon-wrap bg-l-gold">
							<text class="emoji-v2">📝</text>
						</view>
						<view class="text-content">
							<text class="title-v2">身份认证</text>
							<text class="sub-v2">完善资料，开启接单权限</text>
						</view>
					</view>
					<uni-icons type="right" size="14" color="#D1D5DB"></uni-icons>
				</view>

				<!-- 异常报备 -->
				<view class="list-item-v2" @click="navigateTo('/pages/delivery/profile/complaint-submit')">
					<view class="item-left">
						<view class="icon-wrap bg-l-red">
							<text class="emoji-v2">⚠️</text>
						</view>
						<view class="text-content">
							<text class="title-v2">异常报备</text>
							<text class="sub-v2">因故无法准时？及时报备免责</text>
						</view>
					</view>
					<uni-icons type="right" size="14" color="#D1D5DB"></uni-icons>
				</view>

				<!-- 安全守则 -->
				<view class="list-item-v2" @click="navigateTo('/pages/delivery/profile/safety-rules')">
					<view class="item-left">
						<view class="icon-wrap bg-l-blue">
							<text class="emoji-v2">🛡️</text>
						</view>
						<view class="text-content">
							<text class="title-v2">安全守则</text>
							<text class="sub-v2">规范配送，守护自己与他人</text>
						</view>
					</view>
					<uni-icons type="right" size="14" color="#D1D5DB"></uni-icons>
				</view>
			</view>
		</view>

		<!-- 反馈中心 -->
		<view class="section-v2">
			<view class="list-card">
				<view class="list-item-v2" @click="navigateTo('/pages/delivery/profile/feedback')">
					<view class="item-left">
						<view class="icon-wrap bg-l-green">
							<text class="emoji-v2">💡</text>
						</view>
						<view class="text-content">
							<text class="title-v2">关于/反馈</text>
							<text class="sub-v2">了解平台动态及意见反馈</text>
						</view>
					</view>
					<uni-icons type="right" size="14" color="#D1D5DB"></uni-icons>
				</view>
			</view>
		</view>

		<!-- 退出登录 -->
		<view class="logout-section">
			<button class="logout-btn" @click="handleLogout">退出登录</button>
		</view>
		
		<!-- 底部占位 -->
		<view class="safe-area-bottom"></view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js';

	export default {
		name: 'DeliveryProfile',
		data() {
			return {
				statusBarHeight: 0,
				userInfo: {
					nickname: '张三',
					phone: '138***8001',
					avatar: ''
				},
				stats: {
					todayIncome: '95.00',
					rating: '4.9'
				},
				badges: {
					todayOrders: 2,
					reviews: 3
				}
			}
		},
		created() {
			const sys = uni.getSystemInfoSync();
			this.statusBarHeight = sys.statusBarHeight || 0;
			this.loadData();
		},
		methods: {
			loadData() {
				const savedInfo = uni.getStorageSync('userInfo');
				if (savedInfo) {
					this.userInfo = { ...this.userInfo, ...savedInfo };
				}
				
				// 获取后端真实统计数据
				deliveryApi.getStats().then(res => {
					this.stats = {
						todayIncome: res.todayIncome || '0.00',
						rating: res.rating || '5.0'
					};
				}).catch(err => {
					console.error('获取骑手统计失败', err);
				});
			},
			toggleRole() {
				// Trigger role switch logic
				uni.showModal({
					title: '提示',
					content: '确定要切换回普通用户模式吗？',
					success: (res) => {
						if (res.confirm) {
							uni.setStorageSync('currentRole', 'user');
							// Emit simple event or reload
							this.$emit('roleChanged', 'user');
							uni.reLaunch({ url: '/pages/index/index' });
						}
					}
				});
			},
			navigateTo(url) {
				uni.navigateTo({
					url: url,
					fail: () => {
						uni.switchTab({ url: url });
					}
				});
			},
			showToast(msg) {
				uni.showToast({ title: msg, icon: 'none' });
			},
			handleLogout() {
				uni.showModal({
					title: '提示',
					content: '确定要退出当前账号吗？',
					success: (res) => {
						if (res.confirm) {
							// 清除登录态
							uni.removeStorageSync('token');
							uni.removeStorageSync('userInfo');
							uni.showToast({ title: '已退出登录' });
							setTimeout(() => {
								uni.reLaunch({ url: '/pages/login/login' });
							}, 1000);
						}
					}
				});
			}
		}
	}
</script>

<style scoped>
	.delivery-profile {
		min-height: 100vh;
		background-color: #F8F9FB;
		padding-bottom: 50px;
	}

	/* 自定义导航 */
	.custom-nav {
		background: linear-gradient(135deg, #FF9B71 0%, #FF6B35 100%);
		width: 100%;
	}

	.nav-content {
		height: 44px;
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
	}

	.nav-title {
		color: #FFFFFF;
		font-size: 18px;
		font-weight: 600;
	}

	.nav-right {
		position: absolute;
		right: 15px;
		display: flex;
		align-items: center;
		gap: 12px;
	}

	.nav-icon {
		color: #FFFFFF;
		font-size: 20px;
		font-weight: bold;
	}

	.nav-circle {
		width: 20px;
		height: 20px;
		border: 2px solid #FFFFFF;
		border-radius: 50%;
	}

	/* 头部信息 */
	.profile-header {
		background: linear-gradient(135deg, #FF6B35 0%, #FFB086 100%);
		padding: 20px 16px 40px;
		border-bottom-left-radius: 24px;
		border-bottom-right-radius: 24px;
		position: relative;
	}

	.header-main {
		display: flex;
		align-items: center;
		gap: 16px;
		margin-bottom: 24px;
	}

	.avatar-wrapper {
		width: 72px;
		height: 72px;
		background: #FFFFFF;
		border-radius: 50%;
		padding: 2px;
		box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
	}

	.avatar {
		width: 100%;
		height: 100%;
		border-radius: 50%;
	}

	.info-content {
		flex: 1;
	}

	.name-row {
		display: flex;
		align-items: center;
		gap: 10px;
		margin-bottom: 4px;
	}

	.role-badge {
		background: rgba(255, 255, 255, 0.2);
		padding: 4px 10px;
		border-radius: 12px;
		display: flex;
		align-items: center;
		gap: 6px;
		backdrop-filter: blur(4px);
		font-size: 11px;
		color: #FFFFFF;
		margin-left: auto;
	}

	.switch-icon {
		font-size: 12px;
	}

	.rider-phone {
		font-size: 14px;
		color: rgba(255, 255, 255, 0.9);
		margin-bottom: 8px;
		display: block;
	}

	.badge-row {
		display: flex;
		gap: 8px;
	}

	.badge-item {
		background: rgba(255, 255, 255, 0.2);
		padding: 4px 10px;
		border-radius: 12px;
		display: flex;
		align-items: center;
		gap: 4px;
		backdrop-filter: blur(4px);
	}

	.badge-icon {
		font-size: 10px;
	}

	.badge-text {
		font-size: 11px;
		color: #FFFFFF;
	}

	/* 数据统计卡片 */
	.stats-card {
		background: #FFFFFF;
		border-radius: 16px;
		display: flex;
		align-items: center;
		padding: 16px;
		box-shadow: 0 8px 24px rgba(255, 107, 53, 0.1);
		position: absolute;
		bottom: -30px;
		left: 16px;
		right: 16px;
		z-index: 10;
	}

	.stat-item {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 6px;
	}

	.stat-left {
		display: flex;
		align-items: center;
		gap: 6px;
	}

	.stat-icon {
		font-size: 14px;
	}

	.stat-label {
		font-size: 13px;
		color: #666666;
	}

	.stat-value {
		font-size: 18px;
		font-weight: 700;
		color: #FF6B35;
		margin-left: 20px;
	}

	.stat-divider {
		width: 1px;
		height: 30px;
		background: #EEEEEE;
		margin: 0 16px;
	}

	.stat-right {
		display: flex;
		align-items: baseline;
		gap: 2px;
		margin-left: 20px;
	}

	.stat-value-large {
		font-size: 20px;
		font-weight: 700;
		color: #333333;
	}

	.stat-unit {
		font-size: 12px;
		color: #666666;
		margin-right: 4px;
	}

	.arrow {
		color: #CCCCCC;
		font-size: 12px;
	}

	/* 块级部分 */
	.section-card {
		margin: 20px 16px 0;
		background: #FFFFFF;
		border-radius: 16px;
		padding: 16px;
		box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
	}

	.section-card:first-of-type {
		margin-top: 50px;
	}

	.section-header {
		font-size: 16px;
		font-weight: 700;
		color: #333333;
		margin-bottom: 20px;
	}

	.first-section {
		margin-top: 55px !important; /* 增加一点间距，与上方卡片拉开 */
	}

	/* --- V2 列表布局样式 (匹配图二) --- */
	.section-v2 {
		margin: 16px 16px 0;
	}

	.list-card {
		background: #FFFFFF;
		border-radius: 16px;
		padding: 4px 16px;
		box-shadow: 0 4px 16px rgba(0, 0, 0, 0.02);
	}

	.list-item-v2 {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 16px 0;
		border-bottom: 0.5px solid #F3F4F6;
	}

	.list-item-v2:last-child {
		border-bottom: none;
	}

	.item-left {
		display: flex;
		align-items: center;
		gap: 12px;
	}

	.icon-wrap {
		width: 44px;
		height: 44px;
		border-radius: 12px;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.bg-l-gold { background-color: #FFF9E9; }
	.bg-l-red { background-color: #FFF1F1; }
	.bg-l-blue { background-color: #F0F7FF; }
	.bg-l-green { background-color: #F0FAF0; }

	.emoji-v2 {
		font-size: 20px;
	}

	.text-content {
		display: flex;
		flex-direction: column;
		gap: 2px;
	}

	.title-v2 {
		font-size: 15px;
		font-weight: 600;
		color: #1F2937;
	}

	.sub-v2 {
		font-size: 11px;
		color: #9CA3AF;
	}

	.arrow-v2 {
		font-size: 14px;
		color: #D1D5DB;
		font-family: serif;
		margin-left: 10px;
	}

	/* 退出登录 */
	.logout-section {
		margin: 30px 16px 10px;
	}

	.logout-btn {
		height: 48px;
		line-height: 48px;
		background-color: #FFFFFF;
		color: #EF4444;
		border: 1px solid #FEE2E2;
		border-radius: 12px;
		font-size: 15px;
		font-weight: 600;
	}

	/* 之前旧的样式清理 (按需保留部分) */
	.safe-area-bottom {
		height: 60px;
	}
</style>
