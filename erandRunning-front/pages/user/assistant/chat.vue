<template>
	<view class="container">
		<!-- 自定义导航栏 -->
		<view class="nav-bar" :style="{ paddingTop: (statusBarHeight + 15) + 'px' }">
			<view class="nav-back" @click="goBack">
				<text class="nav-back-icon">‹</text>
			</view>
			<view class="nav-center">
				<view class="nav-avatar">{{ isRiderMode ? '🛵' : '🤖' }}</view>
				<view>
					<text class="nav-title">{{ navTitle }}</text>
					<view class="nav-online">
						<view class="online-dot"></view>
						<text class="online-text">{{ isRiderMode ? '正在向您派送' : '在线服务中' }}</text>
					</view>
				</view>
			</view>
			<view class="nav-right"></view>
		</view>

		<!-- 消息列表 -->
		<scroll-view
			class="message-list"
			scroll-y
			:scroll-top="scrollTop"
			:scroll-with-animation="true"
			@scrolltoupper="loadHistory"
			:style="{ marginTop: (statusBarHeight + 56) + 'px' }"
		>
			<view class="message-wrapper">
				<view
					v-for="(msg, index) in messages"
					:key="index"
					class="message-item"
					:class="{ 'message-me': msg.isMe, 'message-ai': !msg.isMe }"
				>
					<!-- 对方头像 -->
					<view class="avatar-container" v-if="!msg.isMe">
						<view class="ai-avatar" :class="{'rider': isRiderMode}">{{ isRiderMode ? '🛵' : '🤖' }}</view>
					</view>

					<!-- 消息内容 -->
					<view class="content-container">
						<!-- 文本消息 -->
						<view class="text-bubble" v-if="msg.type === 'text'">
							<text>{{ msg.content }}</text>
						</view>

						<!-- 追问信息（降级为文本气泡展示） -->
						<view class="text-bubble" v-if="msg.type === 'ask'">
							<text>{{ msg.content.question || '请补充上述信息' }}</text>
						</view>

						<!-- 快速选项（quick chips） -->
						<view class="quick-chips" v-if="msg.type === 'chips'">
							<text class="chips-label">{{ msg.content.question }}</text>
							<view class="chips-list">
								<view
									class="chip"
									v-for="(chip, ci) in msg.content.options"
									:key="ci"
									@click="quickReply(chip)"
								>
									<text>{{ chip }}</text>
								</view>
							</view>
						</view>

						<!-- 订单草稿确认卡片（type=draft） -->
						<view class="draft-card" v-if="msg.type === 'draft'">
							<view class="draft-header">
								<text class="draft-title">📦 订单草稿</text>
								<text class="draft-badge">待确认</text>
							</view>
							<view class="draft-divider"></view>
							<view class="draft-body">
								<view class="draft-row" v-if="msg.content.pickupAddress">
									<text class="draft-icon">📍</text>
									<view class="draft-info">
										<text class="draft-key">取件地址</text>
										<text class="draft-val">{{ msg.content.pickupAddress }}</text>
									</view>
								</view>
								<view class="draft-row" v-if="msg.content.deliveryAddress">
									<text class="draft-icon">🏠</text>
									<view class="draft-info">
										<text class="draft-key">送达地址</text>
										<text class="draft-val">{{ msg.content.deliveryAddress }}</text>
									</view>
								</view>
								<view class="draft-row" v-if="msg.content.contactPhone">
									<text class="draft-icon">📞</text>
									<view class="draft-info">
										<text class="draft-key">联系电话</text>
										<text class="draft-val">{{ msg.content.contactPhone }}</text>
									</view>
								</view>
								<view class="draft-row" v-if="msg.content.itemDesc">
									<text class="draft-icon">📦</text>
									<view class="draft-info">
										<text class="draft-key">物品描述</text>
										<text class="draft-val">{{ msg.content.itemDesc }}</text>
									</view>
								</view>
								<view class="draft-row" v-if="msg.content.remark">
									<text class="draft-icon">📝</text>
									<view class="draft-info">
										<text class="draft-key">备注</text>
										<text class="draft-val">{{ msg.content.remark }}</text>
									</view>
								</view>
								<view class="draft-price-row" v-if="msg.content.estimatedFee">
									<text class="draft-price-label">预估费用</text>
									<text class="draft-price">¥{{ msg.content.estimatedFee }}</text>
								</view>
							</view>
							<view class="draft-divider"></view>
							<view class="draft-actions">
								<button
									class="btn-edit"
									@click="editDraft(msg)"
								>✏️ 修改信息</button>
								<button
									class="btn-confirm"
									:disabled="msg.confirmed"
									@click="confirmOrder(msg)"
								>
									<text v-if="!msg.confirmed">📍 去完成下单</text>
									<text v-else>✅ 已跳转</text>
								</button>
							</view>
						</view>

						<!-- 订单卡片（type=order，查询已有订单） -->
						<view class="order-card" v-if="msg.type === 'order'" @click="viewOrder(msg.content.id)">
							<view class="order-header">
								<text class="order-no">订单 {{ msg.content.orderNo }}</text>
								<text class="order-status">{{ msg.content.statusText }}</text>
							</view>
							<view class="order-body">
								<text class="order-desc">{{ msg.content.description }}</text>
							</view>
							<view class="order-footer">点击查看详情 ›</view>
						</view>

						<!-- 时间戳 -->
						<text class="msg-time" v-if="msg.time">{{ msg.time }}</text>
					</view>

					<!-- 用户头像 -->
					<view class="avatar-container" v-if="msg.isMe">
						<image class="user-avatar" :src="userAvatar" mode="aspectFill" @error="onUserAvatarError"></image>
					</view>
				</view>

				<!-- 正在输入 -->
				<view class="typing-indicator" v-if="isTyping">
					<view class="ai-avatar small" :class="{'rider': isRiderMode}">{{ isRiderMode ? '🛵' : '🤖' }}</view>
					<view class="typing-dots">
						<view class="dot"></view>
						<view class="dot"></view>
						<view class="dot"></view>
					</view>
				</view>
			</view>
		</scroll-view>

		<!-- 底部输入栏 -->
		<view class="input-area" :style="{ paddingBottom: safeBottom + 'px' }">
			<!-- 快捷工具栏 -->
			<scroll-view class="toolbar" scroll-x v-if="!isRiderMode">
				<view class="toolbar-inner">
					<view class="tool-chip" @click="quickAction('帮我取快递')">
						<text>📦 取快递</text>
					</view>
					<view class="tool-chip" @click="quickAction('帮我下单跑腿')">
						<text>🛵 跑腿下单</text>
					</view>
					<view class="tool-chip" @click="quickAction('我的订单在哪里')">
						<text>🔍 查订单</text>
					</view>
				</view>
			</scroll-view>

			<view class="input-box">
				<input
					class="text-input"
					v-model="inputText"
					placeholder="输入您的问题..."
					confirm-type="send"
					:adjust-position="true"
					@confirm="sendMessage"
					@focus="onInputFocus"
				/>
				<view
					class="send-btn"
					:class="{ 'send-active': inputText.trim() }"
					@click="sendMessage"
				>
					<text class="send-icon">↑</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import aiApi from '@/api/ai.js'
	import chatApi from '@/api/chat.js'
	import config from '@/utils/config.js'

	export default {
		data() {
			return {
				messages: [],
				inputText: '',
				scrollTop: 0,
				isTyping: false,
				sessionId: null,
				sessionReady: false,
				userAvatar: '/static/logo.png',
				statusBarHeight: 20,
				safeBottom: 0,
				isRiderMode: false,
				riderName: '配送员',
				navTitle: '智能助手',
				orderId: '',
				userId: '',
				socketTask: null,
				socketConnected: false
			}
		},
		onLoad(options) {
			// 获取状态栏高度
			try {
				const info = uni.getSystemInfoSync();
				this.statusBarHeight = info.statusBarHeight || 20;
				this.safeBottom = info.safeAreaInsets ? info.safeAreaInsets.bottom : 0;
			} catch(e) {
				console.error('System info sync failed', e);
			}

			// 获取用户信息
			const userInfo = uni.getStorageSync('userInfo') || {};
			this.userId = userInfo.id || 'guest_' + Math.random().toString(36).substr(2, 6);
			// 核心修复：优先使用用户真实头像，如果失效则用 logo
			let avatar = userInfo.avatarUrl || userInfo.avatar || '/static/logo.png';
			if (!avatar || avatar.indexOf('default-avatar') !== -1) {
				avatar = '/static/logo.png';
			}
			this.userAvatar = avatar;

			// 判断聊天模式
			if (options.type === 'delivery') {
				this.isRiderMode = true;
				this.riderName = options.riderName || '骑手';
				this.orderId = options.orderId || '0';
				this.navTitle = this.riderName;
				
				// 加载历史记录
				this.loadChatHistory();
				
				// 建立 WebSocket 连接
				this.initWebSocket();
			} else {
				this.navTitle = '智能助手';
				this.initSession(options);
			}
		},
		onUnload() {
			this.closeWebSocket();
		},
		methods: {
			// ──────────────────────────────────────────────
			// 会话初始化
			// ──────────────────────────────────────────────
			initSession(options) {
				const userInfo = uni.getStorageSync('userInfo');
				aiApi.createSession({ userId: userInfo && userInfo.id }).then(res => {
					this.sessionId = res.sessionId || res.data;
					this.sessionReady = true;
					if (options && options.orderId) {
						// 携带订单 ID 跳转后自动发起查询
						this.sendSystemMessage(`您好，我想咨询关于订单 ${options.orderId} 的问题`);
					} else {
						// 欢迎语
						this.addAiMessage('您好！我是您的智能跑腿助手 🤖\n\n我可以帮您：\n• 快速下跑腿单\n• 取快递代取\n• 查询订单状态\n\n请问有什么可以帮您？😊');
					}
				}).catch(err => {
					console.error('创建会话失败:', err);
					this.addAiMessage('😔 连接智能助手失败，请检查网络后重试。');
				});
			},

			// ──────────────────────────────────────────────
			// 发送消息
			// ──────────────────────────────────────────────
			sendMessage() {
				const text = this.inputText.trim();
				if (!text) return;

				// 只有在 AI 模式下才需要校验会话状态
				if (!this.isRiderMode) {
					if (!this.sessionReady || !this.sessionId) {
						uni.showToast({ title: '正在连线中...', icon: 'none' });
						return;
					}
				}

				this.inputText = '';
				this.addUserMessage(text);
				this.isTyping = true;
				this.scrollToBottom();

				// 配送员模式：通过 WebSocket 真实发送
				if (this.isRiderMode) {
					if (this.socketConnected && this.socketTask) {
						this.socketTask.send({
							data: JSON.stringify({
								fromId: this.userId,
								content: text,
								type: 'text'
							}),
							success: () => {
								this.isTyping = false;
							},
							fail: (err) => {
								this.isTyping = false;
								uni.showToast({ title: '发送失败，请检查网络', icon: 'none' });
							}
						});
					} else {
						this.isTyping = false;
						uni.showToast({ title: '连接已断开，正在尝试重连', icon: 'none' });
						this.initWebSocket(); 
					}
					return;
				}

				// 调用后端 AI 对话
				aiApi.sendMessage({
					sessionId: this.sessionId,
					content: text,
					context: this.context
				}).then(res => {
					this.isTyping = false;
					this.handleAiResponse(res.data || res);
				}).catch(err => {
					this.isTyping = false;
					console.error('AI 对话接口出错:', err);
					this.addAiMessage('😔 网络异常，消息发送失败，请稍后重试。');
				});
			},

			// ──────────────────────────────────────────────
			// 处理 AI 返回
			// ──────────────────────────────────────────────
			handleAiResponse(data) {
				const type = data.type || 'text';

				// ask 类型追问语已内嵌到卡片 tip 区，不再单独渲染气泡，避免重复显示
				// 其他类型（text/draft/order/chips）正常渲染 reply 气泡
				if (data.reply && type !== 'ask') {
					this.addAiMessage(data.reply);
				}

				if (type === 'ask') {
					// 信息收集中：后端返回已收集字段列表 + 当前追问
					if (data.content) {
						this.messages.push({
							isMe: false,
							type: 'ask',
							content: {
								fields: data.content.fields || [],
								question: data.content.question || '请补充上述信息'
							}
						});
						this.scrollToBottom();
					}
				} else if (type === 'chips') {
					// 快捷选项气泡
					this.messages.push({
						isMe: false,
						type: 'chips',
						content: data.content
					});
					this.scrollToBottom();
				} else if (type === 'draft') {
					// 草稿确认卡：信息收集完整，等待用户点击确认
					this.messages.push({
						isMe: false,
						type: 'draft',
						content: data.content,
						confirmed: false
					});
					this.scrollToBottom();
				} else if (type === 'order') {
					// 已有订单信息卡
					this.messages.push({
						isMe: false,
						type: 'order',
						content: data.content
					});
					this.scrollToBottom();
				} else if (!data.reply) {
					// 纯文本兜底
					const textContent = data.content || data.message || '收到，请稍等...';
					this.addAiMessage(textContent);
				}
			},


			// ──────────────────────────────────────────────
			// 确认订单（草稿 → 真实订单）
			// ──────────────────────────────────────────────
			confirmOrder(msg) {
				if (msg.confirmed) return;
				const content = msg.content;
				
				// 标记已操作
				msg.confirmed = true;

				// 根据服务类型跳转
				let url = '/pages/user/order/create?type=general';
				if (content.serviceType === 1) { // 帮忙取
					url = '/pages/user/order/create?type=pickup';
				} else if (content.serviceType === 2) { // 帮忙送
					url = '/pages/user/order/create?type=delivery';
				} else if (content.serviceType === 6) { // 驿站代取
					url = '/pages/user/service/express';
				} else {
					url = '/pages/user/order/create?type=general';
				}
				
				// 拼接参数
				const params = [
					`pickup=${encodeURIComponent(content.pickupAddress || '')}`,
					`delivery=${encodeURIComponent(content.deliveryAddress || '')}`,
					`phone=${encodeURIComponent(content.contactPhone || '')}`,
					`name=${encodeURIComponent(content.contactName || '')}`,
					`remark=${encodeURIComponent(content.remark || '')}`
				].join('&');
				
				const separator = url.includes('?') ? '&' : '?';
				uni.navigateTo({
					url: `${url}${separator}${params}`
				});
			},

			// 修改草稿 → 直接发给后端，让 AI 重新收集
			editDraft(msg) {
				this.inputText = '我想修改订单信息';
				this.sendMessage();
			},

			// 快捷操作
			quickAction(text) {
				this.inputText = text;
				this.sendMessage();
			},

			// 快捷回复（点击 chips）
			quickReply(text) {
				this.inputText = text;
				this.sendMessage();
			},

			// 系统自动发送消息（如从订单页跳转过来后自动触发）
			sendSystemMessage(text) {
				this.inputText = text;
				this.sendMessage();
			},



			// 添加消息
			addUserMessage(text) {
				this.messages.push({
					isMe: true,
					type: 'text',
					content: text,
					time: this.formatTime()
				});
				this.scrollToBottom();
			},

			addAiMessage(text) {
				this.messages.push({
					isMe: false,
					type: 'text',
					content: text
				});
				this.scrollToBottom();
			},

			scrollToBottom() {
				this.$nextTick(() => {
					this.scrollTop = this.scrollTop + 99999;
					// 兼容处理
					setTimeout(() => {
						this.scrollTop = 9999999;
					}, 100);
				});
			},

			loadHistory() {},

			viewOrder(id) {
				uni.navigateTo({
					url: `/pages/user/order/detail?id=${id}`
				});
			},

			onInputFocus() {
				this.scrollToBottom();
			},

			onUserAvatarError() {
				this.userAvatar = '/static/logo.png';
			},
			goBack() {
				uni.navigateBack();
			},

			formatTime() {
				const d = new Date();
				return `${d.getHours().toString().padStart(2,'0')}:${d.getMinutes().toString().padStart(2,'0')}`;
			},

			// ──────────────────────────────────────────────
			// WebSocket 逻辑
			// ──────────────────────────────────────────────
			initWebSocket() {
				const wsUrl = config.baseUrl.replace('http', 'ws') + `/chat/${this.orderId}/${this.userId}`;
				console.log('Connecting to WebSocket:', wsUrl);

				this.socketTask = uni.connectSocket({
					url: wsUrl,
					complete: () => {}
				});

				this.socketTask.onOpen(() => {
					console.log('WebSocket Connected');
					this.socketConnected = true;
				});

				this.socketTask.onMessage((res) => {
					console.log('Received message:', res.data);
					try {
						const msg = JSON.parse(res.data);
						if (msg.fromId !== this.userId) {
							this.addAiMessage(msg.content);
						}
					} catch (e) {
						console.error('Message format error', e);
					}
				});

				this.socketTask.onError((err) => {
					console.error('WebSocket Error', err);
					this.socketConnected = false;
				});

				this.socketTask.onClose(() => {
					console.log('WebSocket Closed');
					this.socketConnected = false;
				});
			},

			closeWebSocket() {
				if (this.socketTask) {
					this.socketTask.close();
					this.socketTask = null;
				}
				this.socketConnected = false;
			},

			// 加载历史记录
			loadChatHistory() {
				chatApi.getHistory(this.orderId).then(res => {
					const history = res.data || res;
					if (history && history.length > 0) {
						this.messages = history.map(item => ({
							isMe: String(item.fromUserId) === String(this.userId),
							type: item.msgType || 'text',
							content: item.content,
							time: this.formatTimeByLabel(item.createdAt)
						}));
						this.scrollToBottom();
					} else {
						// 无历史则显示欢迎语
						this.addAiMessage(`您好，我是为您服务的配送员 ${this.riderName}。关于订单 ${this.orderId} 有什么可以帮您的？`);
					}
				}).catch(err => {
					console.error('加载聊天历史失败:', err);
					this.addAiMessage(`您好，我是为您服务的配送员 ${this.riderName}。`);
				});
			},

			formatTimeByLabel(dateStr) {
				if (!dateStr) return '';
				const d = new Date(dateStr);
				return `${d.getHours().toString().padStart(2,'0')}:${d.getMinutes().toString().padStart(2,'0')}`;
			}
		}
	}
</script>

<style scoped>
/* ─────────────── 容器 ─────────────── */
.container {
	height: 100vh;
	display: flex;
	flex-direction: column;
	background-color: #F2F3F7;
}

/* ─────────────── 自定义导航栏 ─────────────── */
.nav-bar {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	z-index: 100;
	background: linear-gradient(135deg, #FF6B35 0%, #FF4500 100%);
	display: flex;
	align-items: center;
	padding-left: 12px;
	padding-right: 12px;
	padding-bottom: 12px;
	height: 56px;
	box-sizing: content-box;
}

.nav-back {
	width: 36px;
	height: 36px;
	display: flex;
	align-items: center;
	justify-content: center;
}

.nav-back-icon {
	font-size: 30px;
	color: #FFFFFF;
	font-weight: 300;
	line-height: 1;
}

.nav-center {
	flex: 1;
	display: flex;
	align-items: center;
	gap: 10px;
}

.nav-avatar {
	font-size: 30px;
	width: 40px;
	height: 40px;
	background: rgba(255,255,255,0.2);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.nav-title {
	font-size: 17px;
	font-weight: 600;
	color: #FFFFFF;
	display: block;
}

.nav-online {
	display: flex;
	align-items: center;
	gap: 4px;
	margin-top: 2px;
}

.online-dot {
	width: 6px;
	height: 6px;
	border-radius: 50%;
	background-color: #7FFF7F;
	animation: pulse 2s infinite;
}

.online-text {
	font-size: 11px;
	color: rgba(255,255,255,0.85);
}

.nav-right {
	width: 36px;
}

@keyframes pulse {
	0%, 100% { opacity: 1; }
	50% { opacity: 0.4; }
}

/* ─────────────── 消息列表 ─────────────── */
.message-list {
	flex: 1;
	height: 0;
}

.message-wrapper {
	padding: 16px 12px 180px;
	display: flex;
	flex-direction: column;
	gap: 4px;
}

/* ─────────────── 消息项 ─────────────── */
.message-item {
	display: flex;
	align-items: flex-start;
	margin-bottom: 16px;
	max-width: 100%;
}

.message-me {
	display: flex !important;
	flex-direction: row !important;
	justify-content: flex-end !important;
}

.message-ai {
	flex-direction: row;
}

/* 头像 */
.avatar-container {
	flex-shrink: 0;
}

.ai-avatar {
	width: 38px;
	height: 38px;
	background: linear-gradient(135deg, #FF6B35, #FF8C5A);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 20px;
	margin-right: 8px;
	box-shadow: 0 2px 8px rgba(255,107,53,0.3);
}

.ai-avatar.rider {
	background: linear-gradient(135deg, #4F46E5, #3B82F6);
	box-shadow: 0 2px 8px rgba(79,70,229,0.3);
}

.ai-avatar.small {
	width: 32px;
	height: 32px;
	font-size: 16px;
}

.user-avatar {
	width: 38px;
	height: 38px;
	border-radius: 50%;
	background-color: #ddd;
	margin-left: 8px;
}

/* ─────────────── 内容容器 ─────────────── */
.content-container {
	display: flex;
	flex-direction: column;
	max-width: calc(100% - 56px);
}

/* ─────────────── 文本气泡 ─────────────── */
.text-bubble {
	padding: 12px 16px;
	border-radius: 16px;
	font-size: 15px;
	line-height: 1.6;
	word-break: break-all;
	max-width: 260px;
}

.message-me .text-bubble {
	background: linear-gradient(135deg, #FF6B35 0%, #FF4500 100%);
	color: #FFFFFF;
	border-top-right-radius: 4px;
	align-self: flex-end;
}

.message-ai .text-bubble {
	background-color: #FFFFFF;
	color: #2C2C2C;
	border-top-left-radius: 4px;
	box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

/* ─────────────── 时间戳 ─────────────── */
.msg-time {
	font-size: 11px;
	color: #BBBCBF;
	align-self: flex-end;
	margin-top: 4px;
	padding-right: 4px;
}

.message-ai .msg-time {
	align-self: flex-start;
	padding-left: 4px;
	padding-right: 0;
}

/* ─────────────── 信息收集卡片（ask） ─────────────── */
.ask-card {
	background-color: #FFFFFF;
	border-radius: 16px;
	overflow: hidden;
	width: 270px;
	box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.ask-header {
	background: linear-gradient(135deg, #FFF5F0, #FFE8DC);
	padding: 12px 16px;
	border-bottom: 1px solid #FFE5D3;
}

.ask-title {
	font-size: 14px;
	font-weight: 700;
	color: #FF6B35;
	display: block;
}

.ask-subtitle {
	font-size: 12px;
	color: #FF9A6C;
	margin-top: 2px;
}

.ask-fields {
	padding: 12px 16px;
}

.field-item {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 8px 0;
	border-bottom: 1px dashed #F0F0F0;
}

.field-item:last-child {
	border-bottom: none;
}

.field-label {
	font-size: 13px;
	color: #666;
	width: 72px;
	flex-shrink: 0;
}

.field-value-wrap {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.field-value {
	font-size: 13px;
	color: #222;
	flex: 1;
	word-break: break-all;
}

.field-empty {
	color: #C0C0C0;
	font-style: italic;
}

.field-status {
	margin-left: 8px;
	width: 20px;
	height: 20px;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 11px;
	flex-shrink: 0;
}

.status-done {
	background: linear-gradient(135deg, #FF6B35, #FF8C5A);
	color: #fff;
}

.status-pending {
	background: #F0F0F0;
	color: #C0C0C0;
}

.ask-tip {
	background: #FFF9F5;
	padding: 10px 16px;
	border-top: 1px solid #FFE5D3;
}

.ask-tip text {
	font-size: 13px;
	color: #FF6B35;
	line-height: 1.5;
}

/* ─────────────── 快速选项（chips） ─────────────── */
.quick-chips {
	background-color: #FFFFFF;
	border-radius: 16px;
	padding: 12px 14px;
	max-width: 270px;
	box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.chips-label {
	font-size: 14px;
	color: #333;
	display: block;
	margin-bottom: 10px;
}

.chips-list {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
}

.chip {
	background: linear-gradient(135deg, #FFF5F0, #FFE8DC);
	border: 1px solid #FFD4B3;
	border-radius: 14px;
	padding: 6px 12px;
}

.chip text {
	font-size: 13px;
	color: #FF6B35;
}

/* ─────────────── 草稿确认卡片（draft） ─────────────── */
.draft-card {
	background-color: #FFFFFF;
	border-radius: 16px;
	overflow: hidden;
	width: 280px;
	box-shadow: 0 4px 20px rgba(0,0,0,0.1);
}

.draft-header {
	background: linear-gradient(135deg, #FF6B35 0%, #FF4500 100%);
	padding: 14px 16px;
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.draft-title {
	font-size: 15px;
	font-weight: 700;
	color: #FFFFFF;
}

.draft-badge {
	background: rgba(255,255,255,0.25);
	border-radius: 10px;
	padding: 2px 8px;
	font-size: 11px;
	color: #FFFFFF;
}

.draft-divider {
	height: 1px;
	background: #F5F5F5;
}

.draft-body {
	padding: 12px 16px;
}

.draft-row {
	display: flex;
	align-items: flex-start;
	margin-bottom: 10px;
}

.draft-icon {
	font-size: 16px;
	margin-right: 8px;
	flex-shrink: 0;
	margin-top: 1px;
}

.draft-info {
	flex: 1;
}

.draft-key {
	font-size: 11px;
	color: #999;
	display: block;
	margin-bottom: 2px;
}

.draft-val {
	font-size: 14px;
	color: #222;
	font-weight: 500;
	display: block;
}

.draft-price-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	background: #FFF8F5;
	border-radius: 8px;
	padding: 10px 12px;
	margin-top: 8px;
}

.draft-price-label {
	font-size: 13px;
	color: #666;
}

.draft-price {
	font-size: 20px;
	font-weight: 700;
	color: #FF6B35;
}

.draft-actions {
	display: flex;
	gap: 8px;
	padding: 12px 16px;
}

.btn-edit {
	flex: 1;
	height: 40px;
	line-height: 40px;
	border-radius: 20px;
	background: #F5F5F5;
	color: #666;
	font-size: 13px;
	text-align: center;
	border: none;
	padding: 0;
	margin: 0;
}

.btn-confirm {
	flex: 2;
	height: 40px;
	line-height: 40px;
	border-radius: 20px;
	background: linear-gradient(135deg, #FF6B35 0%, #FF4500 100%);
	color: #FFFFFF;
	font-size: 14px;
	font-weight: 600;
	text-align: center;
	border: none;
	padding: 0;
	margin: 0;
	box-shadow: 0 4px 12px rgba(255,107,53,0.4);
}

.btn-confirm[disabled] {
	background: linear-gradient(135deg, #AAAAAA, #888888);
	box-shadow: none;
}

/* ─────────────── 订单卡片（order） ─────────────── */
.order-card {
	background-color: #FFFFFF;
	border-radius: 16px;
	overflow: hidden;
	width: 260px;
	box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.order-header {
	padding: 10px 15px;
	border-bottom: 1px solid #F5F5F5;
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.order-no {
	font-size: 12px;
	color: #999;
}

.order-status {
	font-size: 12px;
	color: #FF6B35;
	font-weight: bold;
}

.order-body {
	padding: 14px 15px;
}

.order-desc {
	font-size: 14px;
	color: #333;
}

.order-footer {
	padding: 10px;
	text-align: center;
	font-size: 12px;
	color: #FF6B35;
	background-color: #FFF5F0;
}

/* ─────────────── 正在输入 ─────────────── */
.typing-indicator {
	display: flex;
	align-items: center;
	gap: 10px;
	padding-left: 4px;
}

.typing-dots {
	display: flex;
	align-items: center;
	gap: 4px;
	background: #FFFFFF;
	border-radius: 14px;
	padding: 10px 16px;
	box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.dot {
	width: 8px;
	height: 8px;
	border-radius: 50%;
	background-color: #FF6B35;
	animation: bounce 1.2s infinite;
}

.dot:nth-child(2) { animation-delay: 0.2s; }
.dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
	0%, 80%, 100% { transform: scale(0.7); opacity: 0.5; }
	40% { transform: scale(1.1); opacity: 1; }
}

/* ─────────────── 底部输入栏 ─────────────── */
.input-area {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background-color: #FFFFFF;
	border-top: 1px solid #EDEDED;
	padding: 10px 12px;
	box-shadow: 0 -4px 16px rgba(0,0,0,0.06);
	z-index: 50;
}

/* 快捷工具栏 */
.toolbar {
	margin-bottom: 8px;
	white-space: nowrap;
}

.toolbar-inner {
	display: flex;
	gap: 8px;
	padding-bottom: 2px;
}

.tool-chip {
	background: #F5F5F5;
	border-radius: 14px;
	padding: 6px 12px;
	white-space: nowrap;
	flex-shrink: 0;
}

.tool-chip text {
	font-size: 12px;
	color: #555;
}

/* 输入框 */
.input-box {
	display: flex;
	align-items: center;
	gap: 8px;
}

.text-input {
	flex: 1;
	height: 44px;
	background-color: #F5F5F5;
	border-radius: 22px;
	padding: 0 18px;
	font-size: 15px;
	color: #222;
}

.send-btn {
	width: 44px;
	height: 44px;
	border-radius: 50%;
	background: #E0E0E0;
	display: flex;
	align-items: center;
	justify-content: center;
	transition: all 0.2s;
	flex-shrink: 0;
}

.send-active {
	background: linear-gradient(135deg, #FF6B35 0%, #FF4500 100%);
	box-shadow: 0 4px 12px rgba(255,107,53,0.4);
}

.send-icon {
	font-size: 22px;
	color: #FFFFFF;
	font-weight: 700;
	line-height: 1;
}
</style>
