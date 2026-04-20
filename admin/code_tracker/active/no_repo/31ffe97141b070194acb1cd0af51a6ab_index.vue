�H<template>
	<view class="container">
		<!-- 用户信息卡片 -->
		<view class="user-card">
			<view class="user-info">
				<image class="avatar" :src="userInfo.avatar" mode="aspectFill"></image>
				<view class="user-details">
					<view class="user-name">{{userInfo.nickname}}</view>
					<view class="user-phone">{{userInfo.phone}}</view>
				</view>
				<view class="edit-profile" @click="editProfile">
					<text class="edit-icon">✏️</text>
				</view>
			</view>
			<view class="user-stats">
				<view class="stat-item" @click="navigateTo('/pages/user/profile/reviews')">
					<text class="stat-value">{{userInfo.reviewCount}}</text>
					<text class="stat-label">我的评价</text>
				</view>
				<view class="stat-item" @click="navigateTo('/pages/user/profile/complaints')">
					<text class="stat-value">{{userInfo.complaintCount}}</text>
					<text class="stat-label">我的投诉</text>
				</view>
				<view class="stat-item" @click="navigateTo('/pages/user/profile/aftersale')">
					<text class="stat-value">{{userInfo.aftersaleCount}}</text>
					<text class="stat-label">售后申请</text>
				</view>
			</view>
		</view>

		<!-- 会员卡片 -->
		<view class="member-card" @click="navigateTo('/pages/user/payment/points')">
			<view class="member-info">
				<view class="member-level">
					<text class="level-icon">👑</text>
					<text class="level-text">{{userInfo.memberLevel}}</text>
				</view>
				<view class="member-points">
					<text class="points-value">{{userInfo.points}}</text>
					<text class="points-label">积分</text>
				</view>
			</view>
			<view class="member-benefits">
				<text class="benefits-text">积分可抵扣订单金额</text>
				<text class="benefits-arrow">></text>
			</view>
		</view>

		<!-- 常用功能 -->
		<view class="function-section">
			<view class="section-title">常用功能</view>
			<view class="function-grid">
				<view class="function-item" @click="navigateTo('/pages/user/profile/address')">
					<view class="function-icon">📍</view>
					<text class="function-text">收货地址</text>
				</view>
				<view class="function-item" @click="navigateTo('/pages/user/payment/coupons')">
					<view class="function-icon">🎫</view>
					<text class="function-text">优惠券</text>
				</view>
				<view class="function-item" @click="navigateTo('/pages/user/profile/reviews')">
					<view class="function-icon">⭐</view>
					<text class="function-text">我的评价</text>
				</view>
				<view class="function-item" @click="navigateTo('/pages/user/profile/complaints')">
					<view class="function-icon">📝</view>
					<text class="function-text">我的投诉</text>
				</view>
			</view>
		</view>

		<!-- 其他功能 -->
		<view class="other-section">
			<view class="section-title">其他功能</view>
			<view class="other-list">
				<view class="other-item" @click="navigateTo('/pages/user/profile/aftersale')">
					<view class="other-left">
						<text class="other-icon">🔧</text>
						<text class="other-text">售后申请</text>
					</view>
					<text class="other-arrow">></text>
				</view>
				<view class="other-item" @click="navigateTo('/pages/user/profile/settings')">
					<view class="other-left">
						<text class="other-icon">⚙️</text>
						<text class="other-text">账号设置</text>
					</view>
					<text class="other-arrow">></text>
				</view>
				<view class="other-item" @click="navigateTo('/pages/user/profile/about')">
					<view class="other-left">
						<text class="other-icon">ℹ️</text>
						<text class="other-text">关于我们</text>
					</view>
					<text class="other-arrow">></text>
				</view>
				<view class="other-item" @click="navigateTo('/pages/user/profile/help')">
					<view class="other-left">
						<text class="other-icon">❓</text>
						<text class="other-text">帮助与反馈</text>
					</view>
					<text class="other-arrow">></text>
				</view>
			</view>
		</view>

		<!-- 退出登录 -->
		<view class="logout-section">
			<button class="logout-btn" @click="logout">退出登录</button>
		</view>
	</view>
</template>

<script>
	import userApi from '@/api/user.js'

	export default {
		data() {
			return {
				userInfo: {
					avatar: '/static/default-avatar.png',
					nickname: '未登录',
					phone: '',
					reviewCount: 0,
					complaintCount: 0,
					aftersaleCount: 0,
					memberLevel: '普通会员',
					points: 0
				}
			}
		},
		onLoad() {
			this.loadUserInfo();
		},
		onShow() {
			// 每次显示页面时刷新用户信息
			this.loadUserInfo();
		},
		methods: {
			loadUserInfo() {
				userApi.getProfile().then(res => {
					this.userInfo = {
						...this.userInfo,
						...res
					};
				}).catch(err => {
					// 仅在非因为未登录导致的错误时提示
					if (err.statusCode !== 401) {
						console.error('加载用户信息失败', err);
					}
				});
			},
			editProfile() {
				uni.navigateTo({
					url: '/pages/user/profile/edit'
				});
			},
			navigateTo(url) {
				uni.navigateTo({
					url: url
				});
			},
			logout() {
				uni.showModal({
					title: '提示',
					content: '确定要退出登录吗？',
					success: (res) => {
						if (res.confirm) {
							// 清除用户登录信息
							uni.removeStorageSync('token');
							uni.removeStorageSync('userInfo');
							
							uni.showToast({
								title: '已退出登录',
								icon: 'success'
							});
							
							// 跳转到登录页面
							setTimeout(() => {
								uni.reLaunch({
									url: '/pages/user/auth/login'
								});
							}, 1500);
						}
					}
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

	/* 用户信息卡片 */
	.user-card {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		padding: 20px;
		margin-bottom: 10px;
		color: #FFFFFF;
	}

	.user-info {
		display: flex;
		align-items: center;
		margin-bottom: 20px;
	}

	.avatar {
		width: 60px;
		height: 60px;
		border-radius: 50%;
		margin-right: 15px;
		border: 2px solid rgba(255, 255, 255, 0.3);
	}

	.user-details {
		flex: 1;
	}

	.user-name {
		font-size: 18px;
		font-weight: 600;
		margin-bottom: 5px;
	}

	.user-phone {
		font-size: 14px;
		opacity: 0.9;
	}

	.edit-profile {
		width: 40px;
		height: 40px;
		background-color: rgba(255, 255, 255, 0.2);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.edit-icon {
		font-size: 18px;
	}

	.user-stats {
		display: flex;
		justify-content: space-around;
	}

	.stat-item {
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.stat-value {
		font-size: 20px;
		font-weight: 600;
		margin-bottom: 5px;
	}

	.stat-label {
		font-size: 12px;
		opacity: 0.9;
	}

	/* 会员卡片 */
	.member-card {
		background-color: #FFFFFF;
		padding: 15px;
		margin-bottom: 10px;
		display: flex;
		justify-content: space-between;
		align-items: center;
		border-radius: 8px;
	}

	.member-info {
		display: flex;
		align-items: center;
	}

	.member-level {
		display: flex;
		align-items: center;
		margin-right: 20px;
	}

	.level-icon {
		font-size: 18px;
		margin-right: 5px;
	}

	.level-text {
		font-size: 14px;
		color: #333333;
		font-weight: 500;
	}

	.member-points {
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.points-value {
		font-size: 18px;
		font-weight: 600;
		color: #FF6B35;
	}

	.points-label {
		font-size: 12px;
		color: #999999;
	}

	.member-benefits {
		display: flex;
		align-items: center;
	}

	.benefits-text {
		font-size: 13px;
		color: #666666;
		margin-right: 5px;
	}

	.benefits-arrow {
		font-size: 14px;
		color: #CCCCCC;
	}

	/* 常用功能 */
	.function-section {
		background-color: #FFFFFF;
		margin-bottom: 10px;
		padding: 15px;
	}

	.section-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 15px;
	}

	.function-grid {
		display: flex;
		flex-wrap: wrap;
	}

	.function-item {
		width: 25%;
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 15px;
	}

	.function-icon {
		width: 50px;
		height: 50px;
		background-color: #FFF9F5;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 24px;
		margin-bottom: 8px;
	}

	.function-text {
		font-size: 13px;
		color: #333333;
	}

	/* 其他功能 */
	.other-section {
		background-color: #FFFFFF;
		margin-bottom: 10px;
		padding: 15px;
	}

	.other-list {
		border-top: 1px solid #F0F0F0;
	}

	.other-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 15px 0;
		border-bottom: 1px solid #F0F0F0;
	}

	.other-item:last-child {
		border-bottom: none;
	}

	.other-left {
		display: flex;
		align-items: center;
	}

	.other-icon {
		font-size: 20px;
		margin-right: 12px;
	}

	.other-text {
		font-size: 14px;
		color: #333333;
	}

	.other-arrow {
		font-size: 14px;
		color: #CCCCCC;
	}

	/* 退出登录 */
	.logout-section {
		padding: 15px;
	}

	.logout-btn {
		width: 100%;
		height: 44px;
		line-height: 44px;
		text-align: center;
		background-color: #FFFFFF;
		color: #FF3B30;
		font-size: 15px;
		border-radius: 22px;
		border: none;
	}
</style>�H *cascade082:file:///d:/erandRunning-front/pages/user/profile/index.vue