<template>
	<view class="ai-agent-btn" @click="openChat" :style="{ bottom: bottom + 'px', right: right + 'px' }">
		<text class="agent-icon">🤖</text>
		<!-- 选项提示起泡，吸引用户点击 -->
		<view class="agent-bubble" v-if="showBubble">
			<text>需帮忙吗？</text>
		</view>
	</view>
</template>

<script>
export default {
	props: {
		bottom: {
			type: Number,
			default: 100
		},
		right: {
			type: Number,
			default: 20
		}
	},
	data() {
		return {
			showBubble: true
		}
	},
	mounted() {
		// 5秒后隐藏气泡
		setTimeout(() => {
			this.showBubble = false;
		}, 5000);
	},
	methods: {
		openChat() {
			uni.navigateTo({
				url: '/pages/user/assistant/chat'
			});
		}
	}
}
</script>

<style scoped>
.ai-agent-btn {
	position: fixed;
	width: 52px;
	height: 52px;
	background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
	border-radius: 50%;
	display: flex;
	justify-content: center;
	align-items: center;
	box-shadow: 0 4px 12px rgba(255, 107, 53, 0.4);
	z-index: 999;
	transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
	animation: float 3s ease-in-out infinite;
}

.ai-agent-btn:active {
	transform: scale(0.9);
}

.agent-icon {
	font-size: 28px;
	line-height: 1;
}

.agent-bubble {
	position: absolute;
	top: -30px;
	right: 0px;
	background: #ffffff;
	padding: 4px 8px;
	border-radius: 8px;
	border: 1px solid #FF6B35;
	font-size: 12px;
	color: #FF6B35;
	white-space: nowrap;
	box-shadow: 0 2px 4px rgba(0,0,0,0.1);
	animation: fadeInOut 5s forwards;
}

/* 小尖角 */
.agent-bubble::after {
	content: '';
	position: absolute;
	bottom: -4px;
	right: 15px;
	width: 8px;
	height: 8px;
	background: #ffffff;
	border-bottom: 1px solid #FF6B35;
	border-right: 1px solid #FF6B35;
	transform: rotate(45deg);
}

@keyframes float {
	0% { transform: translateY(0); }
	50% { transform: translateY(-8px); }
	100% { transform: translateY(0); }
}

@keyframes fadeInOut {
	0% { opacity: 0; transform: translateY(10px); }
	10% { opacity: 1; transform: translateY(0); }
	90% { opacity: 1; transform: translateY(0); }
	100% { opacity: 0; transform: translateY(-5px); visibility: hidden;}
}
</style>
