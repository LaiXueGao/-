<template>
	<view class="container">
		<!-- 1. 全屏初始化遮罩：防止逻辑判定时的白屏或闪烁 -->
		<view class="init-mask" v-if="!isInitialized">
			<image class="loading-logo" src="/static/logo.png" mode="aspectFit"></image>
			<view class="loading-text">系统加载中...</view>
		</view>

		<!-- 2. 核心大厅容器 -->
		<view class="hall-container" v-if="isInitialized">
			<!-- 用户端大厅 -->
			<user-hall v-if="currentRole === 'user'"></user-hall>
			
			<!-- 骑手端大厅 (高度解耦的独立组件) -->
			<delivery-hall v-else-if="currentRole === 'delivery'"></delivery-hall>
		</view>
		
		<!-- 3. AI 助手悬浮球 (仅普通用户可见) -->
		<ai-agent v-if="isInitialized && currentRole === 'user'"></ai-agent>
	</view>
</template>

<script>
	import UserHall from '@/components/user-hall/user-hall.vue';
	import DeliveryHall from '@/components/delivery-hall/delivery-hall.vue';

	export default {
		components: {
			UserHall,
			DeliveryHall
		},
		data() {
			return {
				isInitialized: false,
				currentRole: 'user'
			}
		},
		onLoad() {
			this.initializeApp();
		},
		onShow() {
			// 确保从其他页面切换角色回来后，首页能实时更新
			this.syncRole();
		},
		methods: {
			initializeApp() {
				// 模拟读取本地存储并判定角色
				const role = uni.getStorageSync('currentRole') || 'user';
				this.currentRole = role;
				
				// 稍微延迟渲染，确保初始化完成，避免视觉上的跳跃
				setTimeout(() => {
					this.isInitialized = true;
				}, 300);
			},
			syncRole() {
				const role = uni.getStorageSync('currentRole') || 'user';
				if (this.currentRole !== role) {
					this.currentRole = role;
				}
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #F8F9FB;
		width: 100%;
		overflow-x: hidden;
	}

	/* 初始化加载样式 */
	.init-mask {
		position: fixed;
		top: 0; left: 0; right: 0; bottom: 0;
		background-color: #FFFFFF;
		z-index: 99999;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}

	.loading-logo {
		width: 120rpx;
		height: 120rpx;
		margin-bottom: 24rpx;
		animation: breathing 2s infinite ease-in-out;
	}

	.loading-text {
		font-size: 24rpx;
		color: #94A3B8;
		letter-spacing: 2rpx;
	}

	@keyframes breathing {
		0%, 100% { transform: scale(1); opacity: 0.7; }
		50% { transform: scale(1.1); opacity: 1; }
	}

	.hall-container {
		width: 100%;
		height: 100vh;
	}
</style>
