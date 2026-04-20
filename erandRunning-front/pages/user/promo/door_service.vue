<template>
	<view class="container">
		<!-- 自定义导航 -->
		<view class="custom-nav" :style="{paddingTop: statusBarHeight + 'px'}">
			<view class="nav-back" @click="goBack">
				<text class="back-icon">✕</text>
			</view>
			<text class="nav-title">校外代购专题</text>
			<view class="nav-placeholder"></view>
		</view>

		<scroll-view class="page-scroll" scroll-y>
			<!-- 头部视觉 -->
			<view class="hero-section animate-fade-in">
				<view class="hero-mask"></view>
				<view class="hero-content">
					<view class="status-badge">
						<view class="pulse"></view>
						<text>核心服务</text>
					</view>
					<text class="hero-h1">校外好物 一键即达</text>
					<text class="hero-p">连接校外便利，为您搬运惊喜</text>
				</view>
				<!-- 悬浮装饰图标 -->
				<view class="float-icons">
					<text class="float-item fast">🚀</text>
					<text class="float-item box">📦</text>
				</view>
			</view>

			<!-- 服务类目 -->
			<view class="section-container animate-fade-up">
				<view class="section-header">
					<text class="section-title">我们可以为您做这些</text>
				</view>
				<view class="service-grid">
					<view class="service-card" v-for="(item, index) in services" :key="index" @click="goToOrder">
						<view class="card-icon" :style="{background: item.color}">{{item.icon}}</view>
						<text class="card-name">{{item.name}}</text>
						<text class="card-desc">{{item.desc}}</text>
					</view>
				</view>
			</view>

			<!-- 服务特色/优势 -->
			<view class="section-container animate-fade-up" style="animation-delay: 0.1s">
				<view class="section-header">
					<text class="section-title">为什么选择我们</text>
				</view>
				<view class="features-list">
					<view class="feature-item">
						<view class="f-icon">🛡️</view>
						<view class="f-info">
							<text class="f-title">正品保障</text>
							<text class="f-desc">商品原单核对，价格客观透明</text>
						</view>
					</view>
					<view class="feature-item">
						<view class="f-icon">⏱️</view>
						<view class="f-info">
							<text class="f-title">急速送达</text>
							<text class="f-desc">专属骑手出校，最快30分钟入校</text>
						</view>
					</view>
					<view class="feature-item">
						<view class="f-icon">💬</view>
						<view class="f-info">
							<text class="f-title">实时沟通</text>
							<text class="f-desc">下单后骑手实时反馈购买动态</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 服务流程 -->
			<view class="section-container animate-fade-up" style="animation-delay: 0.2s">
				<view class="section-header">
					<text class="section-title">简单的服务流程</text>
				</view>
				<view class="flow-steps">
					<view class="flow-step">
						<view class="step-circle">1</view>
						<text>写要求</text>
					</view>
					<view class="flow-arrow">→</view>
					<view class="flow-step">
						<view class="step-circle">2</view>
						<text>骑手办</text>
					</view>
					<view class="flow-arrow">→</view>
					<view class="flow-step">
						<view class="step-circle active">3</view>
						<text>送到手</text>
					</view>
				</view>
			</view>

			<view class="disclaimer">
				温馨提示：校园骑手在代购过程中会严格遵守校园防疫及安保政策。如遇商超缺货或涨价，骑手会第一时间与您电联确认。
			</view>
			
			<view style="height: 180rpx;"></view>
		</scroll-view>

		<view class="bottom-bar">
			<view class="experience-btn" @click="goToOrder">
				立即体验校外服务
				<text class="btn-arrow">➔</text>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				statusBarHeight: 20,
				services: [
					{ name: '网红奶茶', desc: '喜茶/霸王茶姬等', icon: '🥤', color: '#FFF5E6' },
					{ name: '商圈美食', desc: '炸鸡/火锅/日料', icon: '🍔', color: '#EBF5FF' },
					{ name: '大型商超', desc: '山姆/开市客代购', icon: '🛒', color: '#E6F7ED' },
					{ name: '鲜花礼品', desc: '求婚/生日惊喜', icon: '🌹', color: '#F3EFFF' }
				]
			}
		},
		onLoad() {
			this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight || 20;
		},
		methods: {
			goBack() { 
				console.log('Close clicked');
				const pages = getCurrentPages();
				if (pages.length > 1) {
					uni.navigateBack(); 
				} else {
					uni.reLaunch({ url: '/pages/index/index' });
				}
			},
			goToOrder() {
				console.log('Experience button clicked');
				uni.showLoading({ title: '加载极速通道...', mask: true });
				
				// 强制延迟一点点确保反馈能被看到
				setTimeout(() => {
					uni.navigateTo({
						url: '/pages/user/order/create_off_campus',
						success: () => {
							console.log('Navigate success');
							uni.hideLoading();
						},
						fail: (err) => {
							uni.hideLoading();
							console.error('Navigate failed:', err);
							uni.showModal({
								title: '系统提示',
								content: '跳转失败，请确保您是从首页进入。错误: ' + (JSON.stringify(err) || '未知'),
								showCancel: false
							});
						}
					});
				}, 100);
			}
		}
	}
</script>

<style lang="scss" scoped>
.container {
	min-height: 100vh;
	background-color: #F8FAFC;
}

.custom-nav {
	background-color: #FFF;
	display: flex; align-items: center; padding: 0 32rpx 20rpx;
	position: sticky; top: 0; z-index: 100;
	.nav-back {
		width: 64rpx; height: 64rpx; background: #F1F5F9; border-radius: 50%;
		display: flex; align-items: center; justify-content: center;
		font-size: 28rpx; color: #475569;
	}
	.nav-title { flex: 1; text-align: center; font-size: 32rpx; font-weight: 800; color: #1E293B; }
	.nav-placeholder { width: 64rpx; }
}

.hero-section {
	height: 520rpx;
	background: linear-gradient(135deg, #4F46E5 0%, #3B82F6 100%);
	position: relative; overflow: hidden;
	display: flex; align-items: center; padding: 0 60rpx;
	
	.hero-mask {
		position: absolute; top: 0; left: 0; right: 0; bottom: 0;
		background: radial-gradient(circle at top right, rgba(255,255,255,0.15) 0%, transparent 60%);
	}
	
	.hero-content {
		position: relative; z-index: 5;
		.status-badge {
			display: inline-flex; align-items: center;
			background: rgba(255,255,255,0.15); border: 1px solid rgba(255,255,255,0.2);
			padding: 8rpx 20rpx; border-radius: 40rpx; margin-bottom: 30rpx;
			text { font-size: 22rpx; color: #FFF; font-weight: 600; }
			.pulse {
				width: 12rpx; height: 12rpx; background: #22C55E; border-radius: 50%;
				margin-right: 12rpx; box-shadow: 0 0 10rpx #22C55E;
				animation: pulse 2s infinite;
			}
		}
		.hero-h1 { font-size: 52rpx; font-weight: 900; color: #FFF; display: block; margin-bottom: 16rpx; }
		.hero-p { font-size: 26rpx; color: rgba(255,255,255,0.8); line-height: 1.5; }
	}
	
	.float-icons {
		position: absolute; right: 40rpx; top: 100rpx;
		.float-item {
			font-size: 100rpx; display: block;
			filter: drop-shadow(0 20rpx 40rpx rgba(0,0,0,0.1));
			&.fast { animation: float-icon 4s infinite ease-in-out; }
			&.box { font-size: 60rpx; margin-top: -20rpx; text-align: right; animation: float-icon 4s infinite reverse ease-in-out; }
		}
	}
}

.section-container {
	margin: 40rpx 32rpx;
}

.section-header {
	margin-bottom: 24rpx;
	.section-title { font-size: 32rpx; font-weight: 700; color: #1E293B; }
}

.service-grid {
	display: grid; grid-template-columns: repeat(2, 1fr); gap: 24rpx;
}

.service-card {
	background: #FFF; border-radius: 28rpx; padding: 36rpx;
	display: flex; flex-direction: column; align-items: center;
	box-shadow: 0 8rpx 30rpx rgba(0,0,0,0.03);
	transition: all 0.2s;
	&:active { transform: scale(0.96); opacity: 0.9; }
	
	.card-icon {
		width: 100rpx; height: 100rpx; border-radius: 24rpx;
		display: flex; align-items: center; justify-content: center;
		font-size: 44rpx; margin-bottom: 20rpx;
	}
	.card-name { font-size: 28rpx; font-weight: 700; color: #1E293B; margin-bottom: 8rpx; }
	.card-desc { font-size: 22rpx; color: #94A3B8; }
}

.features-list {
	background: #FFF; border-radius: 28rpx; padding: 40rpx;
	box-shadow: 0 8rpx 30rpx rgba(0,0,0,0.03);
}

.feature-item {
	display: flex; align-items: center;
	&:not(:last-child) { margin-bottom: 32rpx; }
	.f-icon { width: 80rpx; font-size: 44rpx; }
	.f-info {
		flex: 1;
		.f-title { font-size: 28rpx; font-weight: 700; color: #1E293B; display: block; }
		.f-desc { font-size: 24rpx; color: #94A3B8; }
	}
}

.flow-steps {
	display: flex; align-items: center; justify-content: space-around;
	background: #FFF; border-radius: 28rpx; padding: 40rpx 20rpx;
	box-shadow: 0 8rpx 30rpx rgba(0,0,0,0.03);
	
	.flow-step {
		display: flex; flex-direction: column; align-items: center;
		.step-circle {
			width: 60rpx; height: 60rpx; border-radius: 50%;
			background: #F1F5F9; color: #94A3B8;
			display: flex; align-items: center; justify-content: center;
			font-size: 24rpx; font-weight: 700; margin-bottom: 12rpx;
			&.active { background: #E0E7FF; color: #4F46E5; }
		}
		text { font-size: 24rpx; color: #475569; font-weight: 500; }
	}
	.flow-arrow { color: #CBD5E1; font-size: 24rpx; }
}

.disclaimer {
	padding: 0 40rpx; font-size: 22rpx; color: #94A3B8; line-height: 1.6; text-align: center;
}

.bottom-bar {
	position: fixed; bottom: 0; left: 0; right: 0;
	background: rgba(255,255,255,0.9); backdrop-filter: blur(10px);
	padding: 30rpx 40rpx calc(30rpx + env(safe-area-inset-bottom));
	z-index: 1000;
	
	.experience-btn {
		width: 100%; height: 100rpx; line-height: 100rpx;
		background: linear-gradient(135deg, #4F46E5 0%, #3B82F6 100%);
		color: #FFF; border-radius: 50rpx; border: none;
		font-size: 32rpx; font-weight: 800;
		box-shadow: 0 12rpx 30rpx rgba(79, 70, 229, 0.25);
		display: flex; align-items: center; justify-content: center;
		.btn-arrow { margin-left: 16rpx; font-size: 28rpx; opacity: 0.8; }
		&:active { transform: scale(0.97); opacity: 0.9; }
	}
}

/* 动画 */
@keyframes pulse {
	0% { box-shadow: 0 0 0 0 rgba(34, 197, 94, 0.4); }
	70% { box-shadow: 0 0 0 10rpx rgba(34, 197, 94, 0); }
	100% { box-shadow: 0 0 0 0 rgba(34, 197, 94, 0); }
}

@keyframes float-icon {
	0%, 100% { transform: translateY(0) rotate(5deg); }
	50% { transform: translateY(-20rpx) rotate(-5deg); }
}

@keyframes fade-in {
	from { opacity: 0; } to { opacity: 1; }
}
@keyframes fade-up {
	from { opacity: 0; transform: translateY(30rpx); }
	to { opacity: 1; transform: translateY(0); }
}
.animate-fade-in { animation: fade-in 0.6s ease-out; }
.animate-fade-up { animation: fade-up 0.5s ease-out forwards; opacity: 0; }
</style>
