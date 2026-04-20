<template>
	<view class="user-profile">
		<!-- 用户信息卡片 -->
		<view class="user-card">
			<view class="user-info">
				<image class="avatar" :src="userInfo.avatar || '/static/default-avatar.png'" mode="aspectFill"></image>
				<view class="user-details">
					<view class="name-row">
						<view class="user-name">{{userInfo.nickname || '未登录'}}</view>
						<view class="role-switch" @click="switchToDelivery">
							<text>切换为骑手模式</text>
							<text class="switch-icon">🚚</text>
						</view>
					</view>
					<view class="user-phone">{{userInfo.phone || '绑定手机号享受更多服务'}}</view>
				</view>
				<view class="edit-profile" @click="editProfile">
					<text class="edit-icon">✏️</text>
				</view>
			</view>
			<view class="user-stats">
				<view class="stat-item" @click="navigateTo('/pages/user/profile/reviews')">
					<text class="stat-value">{{userInfo.reviewCount || 0}}</text>
					<text class="stat-label">我的评价</text>
				</view>
				<view class="stat-item" @click="navigateTo('/pages/user/profile/complaints')">
					<text class="stat-value">{{userInfo.complaintCount || 0}}</text>
					<text class="stat-label">我的售后</text>
				</view>
				<view class="stat-item" @click="navigateTo('/pages/user/profile/after-sale')">
					<text class="stat-value">{{userInfo.processingCount || 0}}</text>
					<text class="stat-label">售后申请</text>
				</view>
			</view>
		</view>

		<!-- 会员卡片 -->
		<view class="member-card" @click="navigateTo('/pages/user/payment/points')">
			<view class="member-info">
				<view class="member-level">
					<text class="level-icon">👑</text>
					<text class="level-text">我的积分</text>
				</view>
				<view class="member-points">
					<text class="points-value">{{userInfo.points || 0}}</text>
					<text class="points-label">积分</text>
				</view>
			</view>
			<view class="member-benefits">
				<text class="benefits-text">积分可兑换优惠券</text>
				<text class="benefits-arrow"></text>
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
					<text class="function-text">我的售后</text>
				</view>
			</view>
		</view>

		<!-- 其他功能 -->
		<view class="other-section">
			<view class="section-title">其他功能</view>
			<view class="other-list">
				<view class="other-item" @click="navigateTo('/pages/user/profile/after-sale')">
					<view class="other-left">
						<text class="other-icon">🔧</text>
						<text class="other-text">售后申请</text>
					</view>
					<uni-icons type="right" size="14" color="#CCCCCC"></uni-icons>
				</view>
				<view class="other-item" @click="navigateTo('/pages/user/profile/account-settings')">
					<view class="other-left">
						<text class="other-icon">⚙️</text>
						<text class="other-text">账号设置</text>
					</view>
					<uni-icons type="right" size="14" color="#CCCCCC"></uni-icons>
				</view>
				<view class="other-item" @click="navigateTo('/pages/user/profile/about')">
					<view class="other-left">
						<text class="other-icon">ℹ️</text>
						<text class="other-text">关于我们</text>
					</view>
					<uni-icons type="right" size="14" color="#CCCCCC"></uni-icons>
				</view>
				<view class="other-item" @click="navigateTo('/pages/user/profile/help')">
					<view class="other-left">
						<text class="other-icon">❓</text>
						<text class="other-text">帮助与反馈</text>
					</view>
					<uni-icons type="right" size="14" color="#CCCCCC"></uni-icons>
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
	import complaintApi from '@/api/complaint.js'
	import deliveryApi from '@/api/delivery.js'

	export default {
		name: 'UserProfile',
		data() {
			return {
				userInfo: {
					avatar: '',
					nickname: '',
					phone: '',
					reviewCount: 0,
					complaintCount: 0,
					processingCount: 0,
					aftersaleCount: 0,
					memberLevel: '普通会员',
					points: 0
				}
			}
		},
		created() {
			this.loadData();
		},
		methods: {
			loadData() {
				userApi.getProfile().then(res => {
					this.userInfo = {
						...this.userInfo,
						...res
					};
				}).catch(err => {
					if (err.statusCode !== 401) {
						console.error('加载用户信息失败', err);
					}
				});

				// 加载售后统计数据
				complaintApi.getStats().then(res => {
					if (res) {
						this.userInfo.complaintCount = res.totalCount || 0;
						this.userInfo.processingCount = res.processingCount || 0;
					}
				}).catch(err => {
					console.error('获取售后统计失败', err);
				});
			},
			switchToDelivery() {
				uni.showLoading({ title: '身份验证中...' });
				
				deliveryApi.getIdentityInfo().then(res => {
					uni.hideLoading();
					const status = res.status;
					
					// status 意义：0:未认证, 1:审核中, 2:已认证, 3:已拒绝
					if (status === 2) {
						// 已认证，允许切换
						uni.showModal({
							title: '身份验证通过',
							content: '确定要切换为骑手模式吗？',
							success: (confirmRes) => {
								if (confirmRes.confirm) {
									uni.setStorageSync('currentRole', 'delivery');
									uni.reLaunch({
										url: '/pages/index/index'
									});
								}
							}
						});
					} else if (status === 1) {
						uni.showModal({
							title: '审核中',
							content: '您的骑手身份正在审核中，请耐心等待审核完成后再切换。',
							showCancel: false
						});
					} else if (status === 3) {
						uni.showModal({
							title: '审核未通过',
							content: '很抱歉，您的骑手认证申请被拒绝。您可以重新提交认证信息。',
							confirmText: '去认证',
							success: (modalRes) => {
								if (modalRes.confirm) {
									uni.navigateTo({ url: '/pages/delivery/profile/identity' });
								}
							}
						});
					} else {
						// status === 0 或其他情况
						uni.showModal({
							title: '未认证',
							content: '您尚未提交骑手认证申请，请先完成身份认证。',
							confirmText: '去认证',
							success: (modalRes) => {
								if (modalRes.confirm) {
									uni.navigateTo({ url: '/pages/delivery/profile/identity' });
								}
							}
						});
					}
				}).catch(err => {
					uni.hideLoading();
					uni.showToast({ title: '身份校验失败，请重试', icon: 'none' });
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
			showToast(msg) {
				uni.showToast({ title: msg, icon: 'none' });
			},
			logout() {
				uni.showModal({
					title: '提示',
					content: '确定要退出登录吗？',
					success: (res) => {
						if (res.confirm) {
							uni.removeStorageSync('token');
							uni.removeStorageSync('userInfo');
							uni.showToast({
								title: '已退出登录',
								icon: 'success'
							});
							setTimeout(() => {
								uni.reLaunch({
									url: '/pages/login/login'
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
	.user-profile {
		background-color: #F8F9FB;
		min-height: 100vh;
		padding-bottom: 40px;
	}

	/* 用户信息卡片 */
	.user-card {
		background-color: #FFFFFF;
		padding: 60px 20px 30px;
		margin-bottom: 20px;
		color: #333333;
		position: relative;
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
		border: 1px solid #EEEEEE;
		background-color: #F8F9FB;
	}

	.user-details {
		flex: 1;
	}

	.name-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 5px;
	}

	.user-name {
		font-size: 18px;
		font-weight: 600;
	}

	.role-switch {
		background-color: #F3F4F6;
		padding: 4px 10px;
		border-radius: 12px;
		display: flex;
		align-items: center;
		gap: 6px;
		font-size: 11px;
		color: #4F46E5;
	}

	.switch-icon {
		font-size: 12px;
	}

	.user-phone {
		font-size: 14px;
		opacity: 0.9;
	}

	.edit-profile {
		width: 40px;
		height: 40px;
		background-color: #F3F4F6;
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
		margin-bottom: 4px;
	}

	.stat-label {
		font-size: 13px;
		opacity: 0.85;
	}

	/* 会员卡片 */
	.member-card {
		background-color: #FFFFFF;
		padding: 18px 20px;
		margin: -25px 15px 15px;
		display: flex;
		justify-content: space-between;
		align-items: center;
		border-radius: 12px;
		box-shadow: 0 8px 20px rgba(0,0,0,0.06);
		position: relative;
		z-index: 1;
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
		position: relative;
		padding: 0 30rpx;
	}

	.member-points::before {
		content: '';
		position: absolute;
		left: 0;
		top: 20%;
		height: 60%;
		width: 1px;
		background-color: #EEEEEE;
	}

	.points-value {
		font-size: 36rpx;
		font-weight: bold;
		color: #FF6B35;
		line-height: 1;
		margin-bottom: 6rpx;
	}

	.points-label {
		font-size: 20rpx;
		color: #999999;
	}

	.member-benefits {
		display: flex;
		align-items: center;
		margin-left: auto;
	}

	.benefits-text {
		font-size: 24rpx;
		color: #555555;
		margin-right: 8rpx;
	}

	.benefits-arrow {
		width: 12rpx;
		height: 12rpx;
		border-top: 3rpx solid #CCCCCC;
		border-right: 3rpx solid #CCCCCC;
		transform: rotate(45deg);
		margin-left: 8rpx;
	}

	/* 常用功能 */
	.function-section {
		background-color: #FFFFFF;
		margin: 10px 15px;
		padding: 15px;
		border-radius: 12px;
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
		width: 44px;
		height: 44px;
		background-color: #FFF9F5;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 22px;
		margin-bottom: 8px;
	}

	.function-text {
		font-size: 13px;
		color: #333333;
	}

	/* 其他功能 */
	.other-section {
		background-color: #FFFFFF;
		margin: 10px 15px;
		padding: 15px;
		border-radius: 12px;
	}

	.other-list {
		
	}

	.other-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 15px 0;
		border-bottom: 1px solid #F8F8F8;
	}

	.other-item:last-child {
		border-bottom: none;
	}

	.other-left {
		display: flex;
		align-items: center;
	}

	.other-icon {
		font-size: 18px;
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
		padding: 15px 30px;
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
		border: 1px solid #F0F0F0;
	}
</style>