<template>
	<view class="container">
		<!-- 聊天头部 -->
		<view class="chat-header" :style="{ paddingTop: statusBarHeight + 'px' }">
			<view class="header-left" @click="goBack">
				<text class="back-icon">◀</text>
			</view>
			<view class="header-center">
				<text class="chat-title">{{chatTitle}}</text>
			</view>
			<view class="header-right" @click="showMoreActions">
				<text class="more-icon">⋯</text>
			</view>
		</view>

		<!-- 聊天内容区域 -->
		<scroll-view 
			class="chat-content" 
			scroll-y 
			:scroll-top="scrollTop"
			scroll-with-animation
		>
			<view class="message-list">
				<view 
					class="message-item" 
					v-for="(message, index) in messageList" 
					:key="index"
					:class="message.type"
				>
					<!-- 时间分隔 -->
					<view class="time-divider" v-if="message.showTime">
						<text class="time-text">{{message.time}}</text>
					</view>
					
					<!-- 消息内容 -->
					<view class="message-wrapper">
						<!-- 对方头像 -->
						<view class="avatar other" v-if="message.type === 'other'">
							<image class="avatar-img" :src="otherAvatar" mode="aspectFill" @error="onAvatarError('other')"></image>
						</view>
						
						<!-- 消息气泡 -->
						<view class="message-bubble" :class="message.type">
							<!-- 文本消息 -->
							<text class="message-text" v-if="message.contentType === 'text'">{{message.content}}</text>
							
							<!-- 图片消息 (保留逻辑但隐藏入口) -->
							<view class="message-image" v-if="message.contentType === 'image'">
								<image class="image-content" :src="message.content" mode="widthFix" @click="previewImage(message.content)"></image>
							</view>
						</view>
						
						<!-- 自己头像 -->
						<view class="avatar self" v-if="message.type === 'self'">
							<image class="avatar-img" :src="selfAvatar" mode="aspectFill" @error="onAvatarError('self')"></image>
						</view>
					</view>
				</view>
			</view>
		</scroll-view>

		<!-- 输入区域 -->
		<view class="input-area">
			<view class="input-wrapper">
				<view class="input-center">
					<input 
						class="message-input" 
						v-model="inputText" 
						placeholder="输入消息..." 
						@confirm="sendMessage"
						confirm-type="send"
					/>
				</view>
				
				<view class="input-right">
					<view class="send-btn" @click="sendMessage" :class="{'active': inputText.trim()}">
						<text class="send-text">发送</text>
					</view>
				</view>
			</view>
			
			<!-- 快捷回复 -->
			<view class="quick-replies" v-if="showQuickReplies">
				<view class="reply-item" v-for="(reply, index) in quickReplies" :key="index" @click="sendQuickReply(reply)">
					<text class="reply-text">{{reply}}</text>
				</view>
			</view>
		</view>

		<!-- 更多操作弹窗 -->
		<view class="more-actions" v-if="showMore" @click="hideMoreActions">
			<view class="actions-content" @click.stop>
				<view class="action-item" @click="viewOrderInfo" v-if="chatType === 'delivery'">
					<text class="action-icon">📦</text>
					<text class="action-name">查看订单</text>
				</view>
				<view class="action-item" @click="makePhoneCall" v-if="chatType === 'delivery'">
					<text class="action-icon">📞</text>
					<text class="action-name">拨打电话</text>
				</view>
				<view class="action-item" @click="reportIssue">
					<text class="action-icon">⚠️</text>
					<text class="action-name">举报问题</text>
				</view>
				<view class="action-item" @click="clearChat">
					<text class="action-icon">🗑️</text>
					<text class="action-name">清空聊天</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import chatApi from '@/api/chat.js'
	import orderApi from '@/api/order.js'

	export default {
		data() {
			return {
				statusBarHeight: 20,
				chatType: 'delivery', // delivery-配送员, service-客服
				chatTitle: '聊天会话',
				orderId: '',
				userId: '', // 当前登录用户ID
				otherNickname: '...',
				otherAvatar: '/static/logo.png', // 默认头像
				selfAvatar: '/static/logo.png',
				messageList: [],
				inputText: '',
				scrollTop: 0,
				showQuickReplies: false,
				quickReplies: [
					'请问取件码是多少？',
					'大概多久能送到？',
					'我这边有点急事，能快点吗？',
					'谢谢，辛苦了！'
				],
				showMore: false,
				timer: null
			}
		},
		onLoad(options) {
			const sys = uni.getSystemInfoSync();
			this.statusBarHeight = sys.statusBarHeight || 20;
			
			this.orderId = options.orderId || '';
			const userInfo = uni.getStorageSync('userInfo');
			console.log('[Chat] 当前用户信息:', userInfo);
			
			if (userInfo) {
				this.userId = userInfo.id;
				// 核心修复：如果缓存里的头像是坏的或者是那个没用的 default-avatar，强行修正
				let avatar = userInfo.avatarUrl || userInfo.avatar || '/static/logo.png';
				if (!avatar || avatar.indexOf('default-avatar') !== -1) {
					avatar = '/static/logo.png';
				}
				this.selfAvatar = avatar;
			}
			
			// 获取订单详情以确定聊天双方
			this.fetchOrderContext();
			
			// 加载并开启自动轮询
			this.loadChatHistory();
			this.startPolling();
			
			// 用户端也可以显示快捷回复
			this.showQuickReplies = true;
		},
		onUnload() {
			if (this.timer) {
				clearInterval(this.timer);
			}
		},
		onShow() {
			// 滚动到底部
			this.$nextTick(() => {
				this.scrollToBottom();
			});
		},
		methods: {
			fetchOrderContext() {
				if (!this.orderId) return;
				orderApi.getDetail(this.orderId).then(res => {
					// 识别谁是“对方”
					const isRunner = this.userId == res.runnerId;
					this.chatTitle = isRunner ? '联系客户' : (res.riderName || '配送员');
					this.otherNickname = isRunner ? '顾客' : (res.riderName || '配送员');
					if (!isRunner && res.riderAvatar) this.otherAvatar = res.riderAvatar;
				}).catch(err => {
					console.error('[Contact] Fetch Context Error:', err);
				});
			},
			startPolling() {
				this.timer = setInterval(() => {
					this.loadChatHistory(false);
				}, 5000);
			},
			loadChatHistory(showLoading = true) {
				if (!this.orderId) return;
				chatApi.getHistory(this.orderId).then(res => {
					if (res && res.length >= 0) {
						this.messageList = res.map((msg, index) => {
							const date = new Date(msg.createdAt);
							const time = `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
							return {
								id: msg.id,
								type: this.originUserId ? (msg.fromUserId == this.originUserId ? 'other' : 'self') : (msg.fromUserId == this.userId ? 'self' : 'other'),
								contentType: msg.msgType || 'text',
								content: msg.content,
								time: time,
								showTime: index === 0 || (new Date(res[index].createdAt) - new Date(res[index-1].createdAt) > 5 * 60 * 1000)
							};
						});
						this.$nextTick(() => {
							this.scrollToBottom();
						});
					}
					// 标记为已读
					this.markRead();
				});
			},
			markRead() {
				if (this.orderId && this.userId) {
					chatApi.read(this.orderId, this.userId).then(() => {
						// 触发全局手动更新一次
						const app = getApp();
						if (app && app.updateBadge) app.updateBadge();
					});
				}
			},
			sendMessage() {
				if (!this.inputText.trim()) return;
				
				const msgData = {
					orderId: this.orderId,
					fromUserId: this.userId,
					content: this.inputText.trim(),
					msgType: 'text'
				};
				
				chatApi.send(msgData).then(res => {
					this.inputText = '';
					this.loadChatHistory(false);
				}).catch(err => {
					uni.showToast({ title: '发送失败', icon: 'none' });
				});
			},
			sendQuickReply(text) {
				this.inputText = text;
				this.sendMessage();
			},
			simulateReply() {
				// 已移除模拟逻辑，交由真实后端轮询
			},
			needShowTime() {
				return false; // 已在 map 逻辑中处理
			},
			scrollToBottom() {
				this.scrollTop = 999999;
			},
			chooseImage() {
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						const now = new Date();
						const time = `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`;
						
						this.messageList.push({
							type: 'self',
							contentType: 'image',
							content: res.tempFilePaths[0],
							time: time,
							showTime: this.needShowTime()
						});
						
						// 滚动到底部
						this.$nextTick(() => {
							this.scrollToBottom();
						});
						
						// 模拟对方回复
						this.simulateReply();
					}
				});
			},
			chooseLocation() {
				uni.chooseLocation({
					success: (res) => {
						const now = new Date();
						const time = `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`;
						
						this.messageList.push({
							type: 'self',
							contentType: 'location',
							location: {
								name: res.name || '位置信息',
								address: res.address,
								preview: 'https://picsum.photos/seed/map' + Date.now() + '/300/200.jpg',
								latitude: res.latitude,
								longitude: res.longitude
							},
							time: time,
							showTime: this.needShowTime()
						});
						
						// 滚动到底部
						this.$nextTick(() => {
							this.scrollToBottom();
						});
						
						// 模拟对方回复
						this.simulateReply();
					}
				});
			},
			previewImage(url) {
				uni.previewImage({
					urls: [url]
				});
			},
			openLocation(location) {
				uni.openLocation({
					latitude: location.latitude,
					longitude: location.longitude,
					name: location.name,
					address: location.address
				});
			},
			viewOrder(orderId) {
				uni.navigateTo({
					url: '/pages/user/order/detail?id=' + orderId
				});
			},
			viewOrderInfo() {
				if (this.orderId) {
					uni.navigateTo({
						url: '/pages/user/order/detail?id=' + this.orderId
					});
				}
				this.hideMoreActions();
			},
			makePhoneCall() {
				uni.makePhoneCall({
					phoneNumber: '13812345678'
				});
				this.hideMoreActions();
			},
			reportIssue() {
				uni.navigateTo({
					url: '/pages/user/profile/complaint'
				});
				this.hideMoreActions();
			},
			clearChat() {
				uni.showModal({
					title: '提示',
					content: '确定要清空聊天记录吗？',
					success: (res) => {
						if (res.confirm) {
							this.messageList = [];
							this.hideMoreActions();
						}
					}
				});
			},
			showMoreActions() {
				this.showMore = true;
			},
			hideMoreActions() {
				this.showMore = false;
			},
			onAvatarError(type) {
				if (type === 'self') {
					this.selfAvatar = '/static/logo.png';
				} else {
					this.otherAvatar = '/static/logo.png';
				}
			},
			goBack() {
				uni.navigateBack();
			}
		}
	}
</script>

<style scoped>
	.container {
		display: flex;
		flex-direction: column;
		height: 100vh;
		background-color: #F5F5F5;
	}

	/* 聊天头部 */
	.chat-header {
		display: flex;
		align-items: center;
		padding: 10px 15px;
		background-color: #FFFFFF;
		border-bottom: 1px solid #E5E5E5;
	}

	.header-left, .header-right {
		width: 30px;
		height: 30px;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.back-icon, .more-icon {
		font-size: 18px;
		color: #333333;
	}

	.header-center {
		flex: 1;
		text-align: center;
	}

	.chat-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	/* 聊天内容区域 */
	.chat-content {
		flex: 1;
		padding: 15px;
	}

	.message-list {
		display: flex;
		flex-direction: column;
	}

	.message-item {
		margin-bottom: 15px;
	}

	/* 时间分隔 */
	.time-divider {
		display: flex;
		justify-content: center;
		margin-bottom: 15px;
	}

	.time-text {
		font-size: 12px;
		color: #999999;
		background-color: rgba(255, 255, 255, 0.7);
		padding: 4px 8px;
		border-radius: 4px;
	}

	/* 消息包装器 */
	.message-wrapper {
		display: flex;
		align-items: flex-start;
		width: 100%;
		box-sizing: border-box;
	}

	.message-item.self .message-wrapper {
		display: flex;
		justify-content: flex-end;
		width: 100%;
	}

	/* 头像 */
	.avatar {
		width: 38px;
		height: 38px;
		border-radius: 19px;
		overflow: hidden;
		flex-shrink: 0;
	}
	.avatar.other {
		margin-right: 12px;
	}
	.avatar.self {
		margin-left: 12px;
		margin-right: 12px;
	}

	.avatar-img {
		width: 100%;
		height: 100%;
	}

	/* 消息气泡 */
	.message-bubble {
		max-width: 70%;
		padding: 10px 12px;
		border-radius: 8px;
		word-wrap: break-word;
	}

	.message-item.other .message-bubble {
		background-color: #FFFFFF;
		border-top-left-radius: 0;
	}

	.message-item.self .message-bubble {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		border-top-right-radius: 0;
	}

	/* 文本消息 */
	.message-text {
		font-size: 14px;
		line-height: 1.4;
	}

	/* 图片消息 */
	.message-image {
		max-width: 200px;
	}

	.image-content {
		width: 100%;
		border-radius: 6px;
	}

	/* 位置消息 */
	.message-location {
		display: flex;
		flex-direction: column;
		width: 200px;
	}

	.location-map {
		width: 100%;
		height: 100px;
		border-radius: 6px;
		overflow: hidden;
		margin-bottom: 8px;
	}

	.map-preview {
		width: 100%;
		height: 100%;
	}

	.location-info {
		padding: 0 4px;
	}

	.location-name {
		display: block;
		font-size: 14px;
		font-weight: 600;
		margin-bottom: 4px;
	}

	.location-address {
		display: block;
		font-size: 12px;
		opacity: 0.8;
	}

	/* 订单消息 */
	.message-order {
		display: flex;
		justify-content: space-between;
		align-items: center;
		width: 200px;
		padding: 8px 0;
	}

	.order-info {
		flex: 1;
	}

	.order-type {
		display: block;
		font-size: 14px;
		font-weight: 600;
		margin-bottom: 4px;
	}

	.order-desc {
		display: block;
		font-size: 12px;
		opacity: 0.8;
	}

	.order-status {
		font-size: 12px;
		padding: 2px 6px;
		border-radius: 4px;
	}

	.status-delivering {
		color: #34C759;
		background-color: rgba(52, 199, 89, 0.1);
	}

	/* 输入区域 */
	.input-area {
		background-color: #FFFFFF;
		border-top: 1px solid #E5E5E5;
	}

	.input-wrapper {
		display: flex;
		align-items: center;
		padding: 10px 15px;
	}

	.input-left {
		display: flex;
		margin-right: 10px;
	}

	.action-btn {
		width: 32px;
		height: 32px;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 8px;
	}

	.action-icon {
		font-size: 20px;
		color: #666666;
	}

	.input-center {
		flex: 1;
	}

	.message-input {
		height: 36px;
		background-color: #F5F5F5;
		border-radius: 18px;
		padding: 0 15px;
		font-size: 14px;
		color: #333333;
	}

	.input-right {
		margin-left: 10px;
	}

	.send-btn {
		width: 60px;
		height: 32px;
		display: flex;
		align-items: center;
		justify-content: center;
		background-color: #F5F5F5;
		border-radius: 16px;
	}

	.send-btn.active {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
	}

	.send-text {
		font-size: 14px;
		color: #666666;
	}

	.send-btn.active .send-text {
		color: #FFFFFF;
	}

	/* 快捷回复 */
	.quick-replies {
		display: flex;
		flex-wrap: wrap;
		padding: 10px 15px;
		border-top: 1px solid #F0F0F0;
	}

	.reply-item {
		padding: 6px 12px;
		background-color: #F5F5F5;
		border-radius: 16px;
		margin-right: 10px;
		margin-bottom: 8px;
	}

	.reply-text {
		font-size: 13px;
		color: #333333;
	}

	/* 更多操作弹窗 */
	.more-actions {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: flex-end;
		z-index: 100;
	}

	.actions-content {
		width: 100%;
		background-color: #FFFFFF;
		border-radius: 12px 12px 0 0;
		padding: 15px 0;
	}

	.action-item {
		display: flex;
		align-items: center;
		padding: 12px 20px;
	}

	.action-icon {
		font-size: 20px;
		margin-right: 12px;
	}

	.action-name {
		font-size: 15px;
		color: #333333;
	}
</style>