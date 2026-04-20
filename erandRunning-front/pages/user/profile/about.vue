<template>
	<view class="container">
		<view class="logo-section">
			<view class="logo">🚀</view>
			<text class="app-name">校园跑腿帮</text>
			<text class="version">Version 1.2.0</text>
		</view>
		
		<view class="content-section">
			<view class="info-item">
				<text class="label">公司名称</text>
				<text class="value">校园技术实验室</text>
			</view>
			<view class="info-item">
				<text class="label">官方网站</text>
				<text class="value">www.campusexpress.com</text>
			</view>
			<view class="info-item">
				<text class="label">合作邮箱</text>
				<text class="value">partner@campus.com</text>
			</view>
			<view class="info-item">
				<text class="label">当前环境</text>
				<text class="value">生产环境</text>
			</view>
		</view>
		
		<view class="footer">
			<text class="copyright">Copyright © 2024-2026 Campus Lab. All Rights Reserved.</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {}
	}
}
</script>

<style scoped>
.container {
	padding: 40px 20px;
	display: flex;
	flex-direction: column;
	min-height: 100vh;
	background-color: #F8F9FB;
}

.logo-section {
	display: flex;
	flex-direction: column;
	align-items: center;
	margin-bottom: 40px;
}

.logo {
	width: 80px;
	height: 80px;
	background: linear-gradient(135deg, #2E5BFF 0%, #00C6FF 100%);
	border-radius: 20px;
	display: flex;
	justify-content: center;
	align-items: center;
	font-size: 40px;
	box-shadow: 0 10px 20px rgba(46, 91, 255, 0.2);
	margin-bottom: 15px;
}

.app-name {
	font-size: 20px;
	font-weight: 600;
	color: #333;
	margin-bottom: 5px;
}

.version {
	font-size: 14px;
	color: #999;
}

.content-section {
	background-color: #fff;
	border-radius: 12px;
	padding: 10px 20px;
}

.info-item {
	display: flex;
	justify-content: space-between;
	padding: 15px 0;
	border-bottom: 1px solid #F5F5F5;
}

.info-item:last-child {
	border-bottom: none;
}

.label {
	font-size: 14px;
	color: #666;
}

.value {
	font-size: 14px;
	color: #333;
	font-weight: 500;
}

.footer {
	margin-top: auto;
	text-align: center;
	padding-bottom: 20px;
}

.copyright {
	font-size: 12px;
	color: #BBB;
}
</style>
