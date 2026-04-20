<template>
	<view class="container">
		<!-- 强力 V3 导航栏 -->
		<view class="nav-fixed-v3" :style="{paddingTop: statusBarHeight + 'px'}">
			<view class="nav-content-v3">
				<view class="back-btn-v3" @click="goBack">
					<text class="back-icon-v3">〈</text>
				</view>
				<text class="nav-title-v3">提交反馈</text>
				<view class="nav-extra-v3"></view>
			</view>
		</view>

		<view class="header" :style="{paddingTop: (statusBarHeight + 50) + 'px'}">
			<text class="header-title">安全配送守则</text>
			<text class="header-sub">守护校内交通安全，共建和谐校园</text>
		</view>

		<view class="rules-list">
			<view v-for="(item, index) in rules" :key="index" class="rule-card">
				<view class="rule-header">
					<view class="rule-index">{{ index + 1 }}</view>
					<text class="rule-title">{{ item.title }}</text>
				</view>
				<view class="rule-content">
					<text class="rule-desc">{{ item.desc }}</text>
				</view>
			</view>
		</view>

		<view class="footer-tip">
			<text>安全是接单的前提，请务必遵守</text>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				statusBarHeight: 0,
				rules: [
					{ title: '严禁超速行驶', desc: '校园内行人密集，请务必保持低速行驶，最高车速不超过20km/h，禁止在教学楼区竞速。' },
					{ title: '礼让行人优先', desc: '斑马线、十字路口及人行道必须主动停车礼让，禁止鸣笛催促学生，严禁在人流高峰期强行穿插。' },
					{ title: '规范停放车辆', desc: '取送件时，请将车辆规范停放在指定区域或不阻碍交通的空旷处，禁止占用无障碍通道及宿舍入口。' },
					{ title: '佩戴安全头盔', desc: '如使用电动自行车进行配送，必须规范佩戴安全头盔。平台将进行随机抽查。' },
					{ title: '保持服务礼仪', desc: '与顾客沟通时请使用文明用语及礼貌态度，严禁与他人发生肢体接触或言语冲突。' }
				]
			}
		},
		created() {
			const info = uni.getSystemInfoSync();
			this.statusBarHeight = info.statusBarHeight || 0;
		},
		methods: {
			goBack() {
				const pages = getCurrentPages();
				if (pages.length > 1) {
					uni.navigateBack();
				} else {
					uni.reLaunch({
						url: '/pages/user/profile/index'
					});
				}
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: #F8FAFC;
		padding-bottom: 40px;
	}

	/* --- 统一 V3 导航样式 --- */
	.nav-fixed-v3 {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		z-index: 99999;
		background: #FF6B35; /* 实色背景 */
	}

	.nav-content-v3 {
		height: 44px;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 0 10px;
	}

	.back-btn-v3 {
		width: 44px;
		height: 44px;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.back-icon-v3 {
		color: #FFFFFF;
		font-size: 24px;
		font-weight: bold;
	}

	.nav-title-v3 {
		color: #FFFFFF;
		font-size: 17px;
		font-weight: 600;
	}

	.nav-extra-v3 {
		width: 44px;
	}

	.header-banner {
		background: linear-gradient(135deg, #1E293B 0%, #334155 100%);
		padding: 40px 20px;
		display: flex;
		flex-direction: column;
		gap: 8px;
	}

	.header-title {
		font-size: 24px;
		font-weight: 700;
		color: #FFFFFF;
	}

	.header-sub {
		font-size: 14px;
		color: rgba(255, 255, 255, 0.7);
	}

	.rules-list {
		margin-top: -20px;
		padding: 0 16px;
	}

	.rule-card {
		background: #FFFFFF;
		border-radius: 16px;
		padding: 20px;
		margin-bottom: 16px;
		box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
	}

	.rule-header {
		display: flex;
		align-items: center;
		gap: 12px;
		margin-bottom: 12px;
	}

	.rule-index {
		width: 24px;
		height: 24px;
		background: #F1F5F9;
		color: #475569;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 12px;
		font-weight: 700;
	}

	.rule-title {
		font-size: 16px;
		font-weight: 700;
		color: #1E293B;
	}

	.rule-desc {
		font-size: 14px;
		color: #64748B;
		line-height: 1.6;
	}

	.footer-tip {
		text-align: center;
		color: #94A3B8;
		font-size: 12px;
		margin-top: 20px;
	}
</style>
