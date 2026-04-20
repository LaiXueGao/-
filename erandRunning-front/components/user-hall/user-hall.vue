<template>
	<view class="user-hall">
		<!-- 顶部导航栏 (高保原胶囊样式) -->
		<view class="header-section" :style="{paddingTop: (statusBarHeight + 5) + 'px'}">
			<view class="nav-header">
				<view class="brand-box">
					<image class="brand-logo" src="/static/logo.png" mode="aspectFit"></image>
					<text class="brand-text">校园跑腿</text>
				</view>
				<view class="header-right">
					<text class="weather-text">26°C 晴天 🌤️</text>
				</view>
			</view>
		</view>

		<scroll-view class="scroll-content" scroll-y>
			<!-- 1. 推广卡片 -->
			<view class="promo-grid">
				<view class="p-card card-pink" @click="navigateTo('/pages/user/promo/new_user')">
					<view class="p-info">
						<text class="p-title">新人专享</text>
						<text class="p-sub">首单立减5元</text>
					</view>
					<text class="p-icon">🧧</text>
					<view class="p-btn">去领取</view>
				</view>
				<view class="p-card card-orange" @click="navigateTo('/pages/user/promo/door_service')">
					<view class="p-info">
						<text class="p-title">校外服务</text>
						<text class="p-sub">代抢校外资源</text>
					</view>
					<text class="p-icon">🌆</text>
					<view class="p-btn">查看</view>
				</view>
				<view class="p-card card-purple" @click="navigateTo('/pages/user/promo/limited_discount')">
					<view class="p-info">
						<text class="p-title">限时减免</text>
						<text class="p-sub">配送费1元起</text>
					</view>
					<text class="p-icon">⚡</text>
					<view class="p-btn">去看看</view>
				</view>
			</view>

			<!-- 2. 核心操作 -->
			<view class="action-grid">
				<view class="action-card bg-orange" @click="goToCreateOrder('pickup')">
					<view class="action-text">
						<text class="at-main">帮忙取</text>
						<text class="at-sub">餐食/快递/文件</text>
					</view>
					<view class="at-icon">📦</view>
				</view>
				<view class="action-card bg-blue" @click="goToCreateOrder('delivery')">
					<view class="action-text">
						<text class="at-main">帮忙送</text>
						<text class="at-sub">鲜花/礼物/钥匙</text>
					</view>
					<view class="at-icon">🚀</view>
				</view>
			</view>

			<!-- 3. 校园生活 -->
			<view class="section-box">
				<text class="section-title">校园生活</text>
				<view class="life-grid">
					<view class="life-item" @click="navigateTo('/pages/user/service/print')">
						<view class="li-icon bg-green-l">🖨️</view>
						<text class="li-text">打印服务</text>
					</view>
					<view class="life-item" @click="navigateTo('/pages/user/service/luggage')">
						<view class="li-icon bg-blue-l">🧳</view>
						<text class="li-text">行李代搬</text>
					</view>
					<view class="life-item" @click="navigateTo('/pages/user/service/express')">
						<view class="li-icon bg-yellow-l">🏡</view>
						<text class="li-text">驿站代取</text>
					</view>
				</view>
			</view>

			<!-- 4. 活跃订单 (仅在有配送中或待接单任务时显示) -->
			<view class="order-monitor" v-if="activeOrder">
				<view class="om-head">
					<view class="om-status">
						<text class="om-dot">{{ activeOrder.status === 1 ? '⌛' : '📦' }}</text>
						<text class="om-txt">{{ activeOrder.status === 1 ? '待接单' : '配送中' }} - DD{{ activeOrder.id }}</text>
					</view>
					<text class="om-history" @click="navigateTo('/pages/user/order/list')">记录</text>
				</view>
				<view class="om-body">
					<view class="om-rider">
						<image v-if="activeOrder.riderAvatar" class="om-avatar-img" :src="activeOrder.riderAvatar" mode="aspectFill"></image>
						<view v-else class="om-pink-avatar"></view>
						<view class="om-meta">
							<text class="omn">{{ activeOrder.riderName || '校园飞毛腿' }} ⚡</text>
							<text class="omd">{{ activeOrder.status === 2 ? '正在快马加鞭 ' : '等待分拣配送' }}</text>
						</view>
					</view>
					<button class="om-btn" v-if="activeOrder.status === 2" @click="oneClickUrge">一键催单</button>
				</view>
				<view class="om-footer">
					<text class="om-time">{{ activeOrder.createTime }}</text>
					<view class="om-more" @click="navigateTo('/pages/user/order/detail?id=' + activeOrder.id)">
						<text>更多详情</text>
						<uni-icons type="right" size="12" color="#7F8C8D"></uni-icons>
					</view>
				</view>
			</view>

			<view class="safe-bottom"></view>
		</scroll-view>
	</view>
</template>

<script>
	import orderApi from '@/api/order.js'
	import chatApi from '@/api/chat.js'

	export default {
		name: 'UserHall',
		data() {
			return {
				statusBarHeight: 20,
				activeOrder: null
			}
		},
		created() {
			const sys = uni.getSystemInfoSync();
			this.statusBarHeight = sys.statusBarHeight || 20;
			this.loadActiveOrder();
		},
		methods: {
			loadActiveOrder() {
				orderApi.getActive().then(res => {
					this.activeOrder = res;
				}).catch(err => {
					console.error('[UserHall] Load Active Order Error:', err);
				});
			},
			oneClickUrge() {
				if (!this.activeOrder) return;
				
				const userInfo = uni.getStorageSync('userInfo');
				if (!userInfo) return;

				const message = `[系统提醒] 顾客正在催单：单号 ${this.activeOrder.orderNo || this.activeOrder.id}。请注意配送进度，注意安全哦！🚀`;
				
				chatApi.send({
					orderId: this.activeOrder.id,
					fromUserId: userInfo.id,
					content: message,
					msgType: 'text'
				}).then(() => {
					uni.showToast({
						title: '已成功发送催单信息',
						icon: 'success'
					});
				}).catch(err => {
					uni.showToast({
						title: '催单失败，请稍后重试',
						icon: 'none'
					});
				});
			},
			navigateTo(url) {
				uni.navigateTo({ url });
			},
			goToCreateOrder(type) {
				uni.navigateTo({ url: '/pages/user/order/create?type=' + type });
			}
		}
	}
</script>

<style scoped>
	.user-hall { background-color: #F8F9FB; min-height: 100vh; width: 100%; }
	.header-section { background-color: #FFFFFF; padding: 10rpx 36rpx; position: sticky; top: 0; z-index: 99; }
	.nav-header { display: flex; justify-content: space-between; align-items: center; }
	.brand-box { display: flex; align-items: center; gap: 12rpx; }
	.brand-logo { width: 56rpx; height: 56rpx; border-radius: 12rpx; animation: logoFloat 3s infinite ease-in-out; }
	.brand-text { font-size: 36rpx; font-weight: 850; color: #1E293B; letter-spacing: 1rpx; }
	
	@keyframes logoFloat {
		0%, 100% { transform: translateY(0); }
		50% { transform: translateY(-4rpx); }
	}
	
	.weather-text { font-size: 22rpx; color: #94A3B8; }

	.scroll-content { padding: 32rpx; box-sizing: border-box; }

	.promo-grid { display: flex; gap: 20rpx; margin-bottom: 40rpx; }
	.p-card { flex: 1; height: 340rpx; border-radius: 24rpx; padding: 24rpx; display: flex; flex-direction: column; align-items: center; position: relative; }
	.p-title { font-size: 26rpx; font-weight: 800; color: #FFF; display: block; }
	.p-sub { font-size: 18rpx; color: rgba(255,255,255,0.8); margin-top: 4rpx; }
	.p-icon { font-size: 60rpx; margin: 20rpx 0; }
	.p-btn { background: #FFF; width: 100%; height: 44rpx; border-radius: 22rpx; font-size: 20rpx; font-weight: bold; display: flex; align-items: center; justify-content: center; position: absolute; bottom: 20rpx; left: 0; transform: scale(0.85); }
	
	.card-pink { background: linear-gradient(135deg, #FF9A9E 0%, #FAD0C4 100%); }
	.card-pink .p-btn { color: #FF6B6B; }
	.card-orange { background: linear-gradient(135deg, #FFD166 0%, #FFB347 100%); }
	.card-orange .p-btn { color: #FF8C00; }
	.card-purple { background: linear-gradient(135deg, #A18CD1 0%, #FBC2EB 100%); }
	.card-purple .p-btn { color: #6A11CB; }

	.action-grid { display: flex; gap: 24rpx; margin-bottom: 40rpx; }
	.action-card { flex: 1; height: 160rpx; border-radius: 36rpx; padding: 32rpx; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.02); background: #FFF; }
	.at-main { font-size: 34rpx; font-weight: 800; color: #1E293B; display: block; }
	.at-sub { font-size: 22rpx; color: #94A3B8; margin-top: 4rpx; }
	.at-icon { font-size: 44rpx; width: 80rpx; height: 80rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; }
	.bg-orange { background: #FFF7ED; }
	.bg-blue { background: #EFF6FF; }

	.section-box { background: #FFF; border-radius: 40rpx; padding: 40rpx; margin-bottom: 40rpx; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.02); }
	.section-title { font-size: 32rpx; font-weight: 800; color: #1E293B; margin-bottom: 32rpx; display: block; }
	.life-grid { display: flex; justify-content: space-between; }
	.life-item { display: flex; flex-direction: column; align-items: center; width: 30%; }
	.li-icon { width: 100rpx; height: 100rpx; border-radius: 32rpx; display: flex; align-items: center; justify-content: center; font-size: 48rpx; margin-bottom: 16rpx; }
	.bg-green-l { background: #F0FDF4; }
	.bg-blue-l { background: #F0F9FF; }
	.bg-yellow-l { background: #FFFBE6; }
	.li-text { font-size: 24rpx; color: #475569; font-weight: 500; }

	.order-monitor { background: #FFF; border-radius: 40rpx; padding: 32rpx; box-shadow: 0 8rpx 30rpx rgba(0,0,0,0.04); }
	.om-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24rpx; }
	.om-status { display: flex; align-items: center; }
	.om-dot { font-size: 32rpx; margin-right: 12rpx; }
	.om-txt { font-size: 34rpx; font-weight: 800; color: #334155; }
	.om-history { font-size: 24rpx; color: #94A3B8; }
	.om-body { display: flex; justify-content: space-between; align-items: center; background: #F8FAFC; padding: 32rpx; border-radius: 28rpx; margin-bottom: 24rpx; }
	.om-rider { display: flex; align-items: center; gap: 24rpx; }
	.om-pink-avatar { width: 90rpx; height: 90rpx; border-radius: 50%; background: #FFB6C1; }
	.om-avatar-img { width: 90rpx; height: 90rpx; border-radius: 50%; }
	.om-meta { display: flex; flex-direction: column; gap: 4rpx; }
	.omn { font-size: 32rpx; font-weight: 800; color: #334155; }
	.omd { font-size: 24rpx; color: #94A3B8; }
	.om-btn { background: linear-gradient(90deg, #FF7E4D, #FF9B71); color: #FFF; font-size: 24rpx; font-weight: 800; padding: 0 40rpx; height: 72rpx; line-height: 72rpx; border-radius: 36rpx; border: none; margin: 0; box-shadow: 0 6rpx 15rpx rgba(255, 126, 77, 0.2); }
	.om-footer { display: flex; justify-content: space-between; align-items: center; }
	.om-time { font-size: 24rpx; color: #BDC3C7; }
	.om-more { font-size: 24rpx; color: #7F8C8D; display: flex; align-items: center; gap: 4rpx; }

	.safe-bottom { height: 60rpx; }
</style>
