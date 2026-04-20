<template>
	<view class="container">
		<view class="chat-header" :style="{ paddingTop: statusBarHeight + 'px' }">
			<view class="header-center">
				<text class="header-title">对话交流</text>
			</view>
			<view class="header-right">
				<view class="refresh-btn" @click="manualRefresh">
					<text class="refresh-icon">🔄</text>
				</view>
			</view>
		</view>

		<view class="content-area">
			<view class="loading-wrap" v-if="loading">
				<text class="loading-text">正在同步真实数据...</text>
			</view>

			<view v-if="!loading && sessions.length > 0">
				<view
					class="chat-item-wrapper"
					v-for="(session, index) in sessions"
					:key="session.orderId"
					@touchstart="onTouchStart($event, index)"
					catchtouchmove="onTouchMove"
					@touchend="onTouchEnd"
					@touchcancel="onTouchEnd"
				>
					<view
						class="chat-item-content"
						:class="{ 'swiping': !session.isDragging && session.swipeOffset !== 0 }"
						:style="{ transform: 'translateX(' + (session.swipeOffset || 0) + 'px)' }"
						@click="goToChat(session)"
					>
						<view class="avatar-box">
							<image v-if="session.otherAvatar" class="avatar-img" :src="session.otherAvatar" mode="aspectFill"></image>
							<text v-else class="avatar-emoji">👤</text>
							<view class="unread-badge" v-if="session.unreadCount > 0">
								<text class="badge-text">{{ session.unreadCount > 9 ? '9+' : session.unreadCount }}</text>
							</view>
						</view>
						<view class="chat-info">
							<view class="info-top">
								<text class="order-no">{{ session.otherNickname || ('订单 #' + session.orderId) }}</text>
								<text class="chat-time">{{ session.time }}</text>
							</view>
							<view class="info-bottom">
								<text class="last-msg line-1">{{ session.content }}</text>
							</view>
						</view>
						<text class="arrow-icon">›</text>
					</view>
					<view class="delete-btn" @click.stop="confirmDelete(session)">
						<text class="delete-text">删除</text>
					</view>
				</view>
			</view>

			<view class="empty-state" v-if="!loading && sessions.length === 0">
				<view class="empty-icon-box">
					<text class="empty-emoji">💬</text>
				</view>
				<text class="empty-title">暂无通话记录</text>
				<text class="empty-sub">与配送员建立联系后，对话将同步至此</text>
				<view class="retry-btn" @click="manualRefresh">
					<text class="retry-text">刷新一下</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import chatApi from '@/api/chat.js'

	export default {
		data() {
			return {
				statusBarHeight: 20,
				sessions: [],
				loading: false,
				timer: null,
				userId: null,
				currentRole: 'user',
				touchStartX: 0,
				touchStartY: 0,
				activeSession: null
			}
		},
		onLoad() {
			console.log('[ChatList] Page Loaded at /pages/user/chat/index');
			const sys = uni.getSystemInfoSync();
			this.statusBarHeight = sys.statusBarHeight || 20;
			
			this.refreshRole();
			this.loadSessions();
			this.startPolling();
		},
		onShow() {
			this.refreshRole();
			this.loadSessions(false);
		},
		onUnload() {
			if (this.timer) clearInterval(this.timer);
		},
		methods: {
			refreshRole() {
				const userInfo = uni.getStorageSync('userInfo');
				if (userInfo) this.userId = userInfo.id;
				this.currentRole = uni.getStorageSync('currentRole') || 'user';
			},
			manualRefresh() {
				this.loadSessions(true);
			},
			startPolling() {
				if (this.timer) clearInterval(this.timer);
				this.timer = setInterval(() => {
					this.loadSessions(false);
				}, 6000);
			},
			loadSessions(showLoad = true) {
				if (showLoad) this.loading = true;
				
				chatApi.getSessions(this.userId, this.currentRole).then(res => {
					this.loading = false;
					if (res && Array.isArray(res)) {
						this.sessions = res.map(msg => {
							let timeStr = '--:--';
							if (msg.createdAt) {
								const date = new Date(msg.createdAt);
								timeStr = `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
							}
							return {
								orderId: msg.orderId,
								fromUserId: msg.fromUserId,
								content: msg.content,
								time: timeStr,
								otherNickname: msg.otherNickname,
								otherAvatar: msg.otherAvatar,
								unreadCount: msg.unreadCount || 0,
								swipeOffset: 0
							};
						});
					} else {
						this.sessions = [];
					}
				}).catch(err => {
					this.loading = false;
					console.error('[ChatList] Load Error:', err);
				});
			},
			goToChat(session) {
				if (session.swipeOffset < -40) {
					this.resetSwipe(session);
					return;
				}
				uni.navigateTo({
					url: `/pages/user/order/contact?orderId=${session.orderId}`
				});
			},
			onTouchStart(e, index) {
				this.activeSession = index;
				const session = this.sessions[index];
				this.$set(session, 'isDragging', true);
				this.touchStartX = e.touches[0].clientX;
				this.touchStartY = e.touches[0].clientY;
			},
			onTouchMove(e) {
				if (this.activeSession === null) return;
				const session = this.sessions[this.activeSession];
				if (!session.isDragging) return;
				const moveX = e.touches[0].clientX - this.touchStartX;
				const moveY = e.touches[0].clientY - this.touchStartY;
				if (Math.abs(moveY) > Math.abs(moveX)) return;
				if (moveX > 0) return;
				const offset = Math.max(moveX, -120);
				this.$set(session, 'swipeOffset', offset);
			},
			onTouchEnd(e) {
				if (this.activeSession === null) return;
				const session = this.sessions[this.activeSession];
				if (!session.isDragging) return;
				this.$set(session, 'isDragging', false);
				if (session.swipeOffset < -60) {
					this.$set(session, 'swipeOffset', -120);
				} else {
					this.resetSwipe(session);
				}
				this.activeSession = null;
			},
			resetSwipe(session) {
				this.$set(session, 'swipeOffset', 0);
			},
			confirmDelete(session) {
				uni.showModal({
					title: '提示',
					content: '确定要删除该对话记录吗？',
					success: (res) => {
						if (res.confirm) {
							this.deleteSession(session);
						} else {
							this.resetSwipe(session);
						}
					}
				});
			},
			deleteSession(session) {
				uni.showLoading({ title: '删除中...' });
				chatApi.deleteSession(session.orderId).then(() => {
					uni.hideLoading();
					uni.showToast({ title: '删除成功', icon: 'success' });
					this.sessions = this.sessions.filter(s => s.orderId !== session.orderId);
				}).catch(err => {
					uni.hideLoading();
					uni.showToast({ title: '删除失败', icon: 'none' });
					console.error('[ChatList] Delete Error:', err);
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F8F9FA;
		min-height: 100vh;
		display: flex;
		flex-direction: column;
	}

	.chat-header {
		display: flex;
		align-items: center;
		padding: 20px 16px 14px;
		background-color: #FFFFFF;
		border-bottom: 1px solid #F0F0F0;
	}
	
	.header-center {
		flex: 1;
		text-align: center;
	}
	
	.header-title {
		font-size: 18px;
		font-weight: 600;
		color: #1A1A1A;
	}
	
	.header-right {
		width: 40px;
		display: flex;
		justify-content: flex-end;
	}

	.content-area {
		flex: 1;
	}

	.loading-wrap {
		display: flex;
		justify-content: center;
		padding-top: 200rpx;
	}
	
	.loading-text {
		color: #94A3B8;
		font-size: 28rpx;
	}

	.chat-item-wrapper {
		position: relative;
		overflow: hidden;
	}

	.chat-item-content {
		display: flex;
		align-items: center;
		padding: 32rpx;
		background-color: #FFFFFF;
		border-bottom: 1px solid #F8F9FA;
		position: relative;
		z-index: 2;
	}

	.chat-item-content.swiping {
		transition: transform 0.3s ease;
	}

	.delete-btn {
		position: absolute;
		right: 0;
		top: 0;
		bottom: 0;
		width: 120rpx;
		background-color: #EF4444;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 1;
	}
	
	.delete-text {
		color: #FFFFFF;
		font-size: 28rpx;
		font-weight: 500;
	}

	.avatar-box {
		width: 96rpx;
		height: 96rpx;
		background: #E5E7EB;
		border-radius: 48rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 24rpx;
		flex-shrink: 0;
		overflow: hidden;
		position: relative;
	}
	
	.avatar-img {
		width: 100%;
		height: 100%;
	}
	
	.avatar-emoji {
		font-size: 44rpx;
	}

	.unread-badge {
		position: absolute;
		top: 0;
		right: 0;
		background-color: #EF4444;
		min-width: 32rpx;
		height: 32rpx;
		border-radius: 16rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 0 4rpx;
		border: 2rpx solid #FFFFFF;
		z-index: 10;
	}
	
	.badge-text {
		color: #FFFFFF;
		font-size: 20rpx;
		font-weight: 700;
	}

	.chat-info {
		flex: 1;
		overflow: hidden;
	}
	
	.info-top {
		display: flex;
		justify-content: space-between;
		margin-bottom: 8rpx;
	}
	
	.order-no {
		font-size: 30rpx;
		font-weight: 600;
		color: #1F2937;
	}
	
	.chat-time {
		font-size: 24rpx;
		color: #9CA3AF;
	}
	
	.last-msg {
		font-size: 26rpx;
		color: #6B7280;
	}
	
	.line-1 {
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 1;
		overflow: hidden;
	}

	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding-top: 300rpx;
	}
	
	.empty-icon-box {
		width: 160rpx;
		height: 160rpx;
		background-color: #F3F4F6;
		border-radius: 80rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 32rpx;
	}
	
	.empty-emoji {
		font-size: 80rpx;
	}
	
	.empty-title {
		font-size: 32rpx;
		color: #374151;
		font-weight: 600;
		margin-bottom: 12rpx;
	}
	
	.empty-sub {
		font-size: 26rpx;
		color: #9CA3AF;
		margin-bottom: 48rpx;
	}

	.retry-btn {
		background-color: #4F46E5;
		padding: 20rpx 60rpx;
		border-radius: 40rpx;
	}
	
	.retry-text {
		color: #FFFFFF;
		font-size: 28rpx;
		font-weight: 500;
	}
</style>
  
 
 