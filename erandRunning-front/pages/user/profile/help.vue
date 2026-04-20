<template>
	<view class="container">
		<view class="search-wrap">
			<view class="search-box">
				<text class="search-icon">🔍</text>
				<input type="text" placeholder="输入问题关键词" />
			</view>
		</view>
		
		<view class="section">
			<view class="section-title">常见问题</view>
			<view class="faq-list">
				<view class="faq-item" v-for="(item, index) in faqs" :key="index">
					<view class="faq-header" @click="toggleFaq(index)">
						<text class="faq-q">{{item.q}}</text>
						<text class="arrow" :class="{active: item.open}">›</text>
					</view>
					<view class="faq-content" v-if="item.open">
						<text>{{item.a}}</text>
					</view>
				</view>
			</view>
		</view>
		
		<view class="contact-card">
			<view class="contact-info">
				<text class="contact-title">在线人工客服</text>
				<text class="contact-time">服务时间：09:00 - 22:00</text>
			</view>
			<button class="contact-btn">立即咨询</button>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			faqs: [
				{ q: '如何注册并登录？', a: '在本应用首页点击“登录”按钮，可以使用手机号注册或微信授权一键登录。', open: false },
				{ q: '如何发布跑腿订单？', a: '在首页选择您需要的服务类型（取快递、帮我买等），填写详细要求后支付费用即可发布。', open: false },
				{ q: '订单取消规则是什么？', a: '在骑手接单前可随时免费取消；骑手接单后取消可能需要支付一定的违约补偿费。', open: false },
				{ q: '如何申请售后？', a: '在“我的”页面点击“售后申请”，选择对应订单并描述问题，我们会尽快为您处理。', open: false }
			]
		}
	},
	methods: {
		toggleFaq(index) {
			this.faqs[index].open = !this.faqs[index].open;
		}
	}
}
</script>

<style scoped>
.container {
	padding: 20px;
	background-color: #F8F9FB;
	min-height: 100vh;
}

.search-wrap {
	margin-bottom: 25px;
}

.search-box {
	background: #fff;
	height: 48px;
	border-radius: 24px;
	display: flex;
	align-items: center;
	padding: 0 20px;
	box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.search-icon {
	font-size: 18px;
	margin-right: 10px;
}

.section-title {
	font-size: 16px;
	font-weight: 600;
	color: #333;
	margin-bottom: 15px;
}

.faq-list {
	background: #fff;
	border-radius: 12px;
	overflow: hidden;
}

.faq-item {
	border-bottom: 1px solid #F5F5F5;
}

.faq-item:last-child {
	border-bottom: none;
}

.faq-header {
	padding: 18px 20px;
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.faq-q {
	font-size: 14px;
	color: #333;
}

.arrow {
	font-size: 20px;
	color: #CCC;
	transition: transform 0.3s;
}

.arrow.active {
	transform: rotate(90deg);
}

.faq-content {
	padding: 0 20px 20px;
	font-size: 13px;
	color: #666;
	line-height: 1.6;
}

.contact-card {
	margin-top: 30px;
	background: linear-gradient(135deg, #2E5BFF 0%, #00C6FF 100%);
	padding: 20px;
	border-radius: 12px;
	display: flex;
	justify-content: space-between;
	align-items: center;
	color: #fff;
}

.contact-title {
	font-size: 15px;
	font-weight: 600;
	display: block;
	margin-bottom: 4px;
}

.contact-time {
	font-size: 12px;
	opacity: 0.8;
}

.contact-btn {
	background: #fff;
	color: #2E5BFF;
	font-size: 13px;
	padding: 0 15px;
	height: 32px;
	line-height: 32px;
	border-radius: 16px;
	margin: 0;
}
</style>
