�P<template>
	<view class="container">
		<!-- 消息列表 -->
		<scroll-view 
			class="message-list" 
			scroll-y 
			:scroll-top="scrollTop" 
			:scroll-with-animation="true"
			@scrolltoupper="loadHistory"
		>
			<view class="message-wrapper">
				<view 
					v-for="(msg, index) in messages" 
					:key="index" 
					class="message-item"
					:class="{ 'message-me': msg.isMe, 'message-ai': !msg.isMe }"
				>
					<!-- AI 头像 -->
					<view class="avatar-container" v-if="!msg.isMe">
						<image class="avatar" src="/static/ai-avatar.png" mode="aspectFill"></image>
					</view>
					
					<!-- 消息内容 -->
					<view class="content-container">
						<!-- 文本消息 -->
						<view class="text-bubble" v-if="msg.type === 'text'">
							<text>{{ msg.content }}</text>
						</view>
						
						<!-- 订单卡片 -->
						<view class="order-card" v-if="msg.type === 'order'" @click="viewOrder(msg.content.id)">
							<view class="order-header">
								<text class="order-no">订单 {{ msg.content.orderNo }}</text>
								<text class="order-status">{{ msg.content.statusText }}</text>
							</view>
							<view class="order-body">
								<text class="order-desc">{{ msg.content.description }}</text>
							</view>
							<view class="order-footer">点击查看详情 ></view>
						</view>

						<!-- 草稿卡片 -->
						<view class="draft-card" v-if="msg.type === 'draft'">
							<view class="draft-title">确认订单信息</view>
							<view class="draft-item">
								<text class="label">取件：</text>
								<text class="value">{{ msg.content.pickup }}</text>
							</view>
							<view class="draft-item">
								<text class="label">送达：</text>
								<text class="value">{{ msg.content.delivery }}</text>
							</view>
							<view class="draft-actions">
								<button class="btn-confirm" @click="createOrder(msg.content)">确认下单</button>
								<button class="btn-edit" @click="editDraft(msg.content)">修改</button>
							</view>
						</view>
					</view>
					
					<!-- 用户头像 -->
					<view class="avatar-container" v-if="msg.isMe">
						<image class="avatar" :src="userAvatar" mode="aspectFill"></image>
					</view>
				</view>
				
				<!-- Loading状态 -->
				<view class="loading-status" v-if="isTyping">
					<text>AI正在输入...</text>
				</view>
			</view>
		</scroll-view>

		<!-- 底部输入栏 -->
		<view class="input-area">
			<view class="toolbar" v-if="showToolbar">
				<view class="tool-item" @click="quickAction('我的订单在哪')">
					<text>📦 查订单</text>
				</view>
				<view class="tool-item" @click="quickAction('帮我取快递')">
					<text>🚚 取快递</text>
				</view>
				<view class="tool-item" @click="quickAction('联系人工客服')">
					<text>🎧 转人工</text>
				</view>
			</view>
			
			<view class="input-box">
				<input 
					class="input" 
					v-model="inputText" 
					placeholder="输入您的问题..." 
					confirm-type="send"
					@confirm="sendMessage"
				/>
				<button class="send-btn" :disabled="!inputText.trim()" @click="sendMessage">发送</button>
			</view>
		</view>
	</view>
</template>

<script>
	import aiApi from '@/api/ai.js'
	
	export default {
		data() {
			return {
				messages: [],
				inputText: '',
				scrollTop: 0,
				isTyping: false,
				sessionId: null,
				userAvatar: '/static/default-avatar.png', // 默认头像
				showToolbar: true,
				context: {} // 存储上下文，如 orderId
			}
		},
		onLoad(options) {
			// 初始化用户信息
			const userInfo = uni.getStorageSync('userInfo');
			if (userInfo && userInfo.avatar) {
				this.userAvatar = userInfo.avatar;
			}
			
			// 处理上下文
			if (options.orderId) {
				this.context.orderId = options.orderId;
				this.sendSystemMessage(`您好，我想咨询关于订单 ${options.orderId} 的问题`);
			} else {
				// 欢迎语
				this.addAiMessage('您好！我是您的智能助手，请问有什么可以帮您？');
			}
			
			// 创建或恢复会话 (简化：每次进入创建新会话，或根据本地存储恢复)
			this.initSession();
		},
		methods: {
			initSession() {
				// 模拟会话初始化
				this.sessionId = 'SESSION_' + Date.now();
			},
			
			sendMessage() {
				if (!this.inputText.trim()) return;
				
				const content = this.inputText;
				this.inputText = ''; // 清空输入框
				this.addUserMessage(content);
				
				this.isTyping = true;
				this.scrollToBottom();
				
				// 调用 API
				aiApi.sendMessage({
					sessionId: this.sessionId,
					content: content,
					context: this.context
				}).then(res => {
					this.isTyping = false;
					// 假设后端返回 { type: 'text', content: '回复内容' }
					// 这里做简单模拟处理
					if (res.reply) {
						this.addAiMessage(res.reply);
					} else {
						// 模拟回复
						setTimeout(() => {
							this.mockReply(content);
						}, 1000);
					}
				}).catch(err => {
					this.isTyping = false;
					this.addAiMessage('抱歉，我现在有点忙，请稍后再试。');
				});
			},
			
			quickAction(text) {
				this.inputText = text;
				this.sendMessage();
			},
			
			// 发送系统预设的用户消息（如从订单页跳转过来自动发送）
			sendSystemMessage(text) {
				this.addUserMessage(text);
				this.isTyping = true;
				// 模拟API调用
				setTimeout(() => {
					this.isTyping = false;
					this.addAiMessage(`收到，正在为您查询订单 ${this.context.orderId} 的状态...`);
				}, 1000);
			},
			
			// 模拟回复逻辑 (当后端未准备好时)
			mockReply(content) {
				if (content.includes('订单')) {
					this.addAiMessage('您最近有一笔订单正在配送中，预计10分钟送达。');
					this.messages.push({
						isMe: false,
						type: 'order',
						content: {
							id: this.context.orderId || '123',
							orderNo: 'DD202305200001',
							statusText: '配送中',
							description: '拿铁咖啡 x1'
						}
					});
				} else if (content.includes('取快递')) {
					this.addAiMessage('好的，请提供取件码和地址，我帮您生成订单草稿。');
				} else {
					this.addAiMessage('我收到了您的消息：' + content);
				}
				this.scrollToBottom();
			},
			
			addUserMessage(text) {
				this.messages.push({
					isMe: true,
					type: 'text',
					content: text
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
					this.scrollTop = 99999;
				});
			},
			
			loadHistory() {
				// 加载更多历史记录
			},
			
			viewOrder(id) {
				uni.navigateTo({
					url: `/pages/user/order/detail?id=${id}`
				});
			},
			
			createOrder(draft) {
				// 跳转到创建订单页并带入参数
				uni.navigateTo({
					url: `/pages/user/order/create?draft=${JSON.stringify(draft)}`
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		height: 100vh;
		display: flex;
		flex-direction: column;
		background-color: #F5F5F5;
	}
	
	.message-list {
		flex: 1;
		padding: 15px;
		height: 0; /* Important for flex to work with scroll-view */
	}
	
	.message-wrapper {
		padding-bottom: 20px;
		display: flex;
		flex-direction: column;
	}
	
	.message-item {
		display: flex;
		margin-bottom: 20px;
		max-width: 80%;
	}
	
	.message-me {
		align-self: flex-end;
		flex-direction: row-reverse;
	}
	
	.message-ai {
		align-self: flex-start;
	}
	
	.avatar-container {
		margin: 0 10px;
	}
	
	.avatar {
		width: 40px;
		height: 40px;
		border-radius: 50%;
		background-color: #ddd;
	}
	
	.content-container {
		display: flex;
		flex-direction: column;
	}
	
	.text-bubble {
		padding: 12px 16px;
		border-radius: 12px;
		font-size: 15px;
		line-height: 1.5;
		position: relative;
		word-break: break-all;
	}
	
	.message-me .text-bubble {
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		border-top-right-radius: 2px;
	}
	
	.message-ai .text-bubble {
		background-color: #FFFFFF;
		color: #333333;
		border-top-left-radius: 2px;
		box-shadow: 0 2px 5px rgba(0,0,0,0.05);
	}
	
	.loading-status {
		text-align: center;
		font-size: 12px;
		color: #999;
		margin-top: 5px;
	}
	
	/* 订单卡片 */
	.order-card {
		background-color: #FFFFFF;
		border-radius: 12px;
		overflow: hidden;
		width: 240px;
		box-shadow: 0 2px 8px rgba(0,0,0,0.1);
	}
	
	.order-header {
		padding: 10px 15px;
		border-bottom: 1px solid #F0F0F0;
		display: flex;
		justify-content: space-between;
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
		padding: 15px;
	}
	
	.order-desc {
		font-size: 14px;
		color: #333;
	}
	
	.order-footer {
		padding: 10px;
		text-align: center;
		font-size: 12px;
		color: #666;
		background-color: #F9F9F9;
	}
	
	/* 底部输入栏 */
	.input-area {
		background-color: #FFFFFF;
		padding: 10px 15px;
		border-top: 1px solid #E5E5E5;
		padding-bottom: calc(10px + env(safe-area-inset-bottom));
	}
	
	.toolbar {
		display: flex;
		margin-bottom: 10px;
		overflow-x: auto;
	}
	
	.tool-item {
		padding: 6px 12px;
		background-color: #F0F0F0;
		border-radius: 15px;
		margin-right: 10px;
		white-space: nowrap;
	}
	
	.tool-item text {
		font-size: 12px;
		color: #555;
	}
	
	.input-box {
		display: flex;
		align-items: center;
	}
	
	.input {
		flex: 1;
		height: 40px;
		background-color: #F5F5F5;
		border-radius: 20px;
		padding: 0 15px;
		margin-right: 10px;
		font-size: 14px;
	}
	
	.send-btn {
		width: 70px;
		height: 40px;
		line-height: 40px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		border-radius: 20px;
		font-size: 14px;
		padding: 0;
	}
	
	.send-btn[disabled] {
		opacity: 0.6;
	}
</style>
�P*cascade082;file:///d:/erandRunning-front/pages/user/assistant/chat.vue