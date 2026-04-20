ÂE<template>
	<view class="container">
		<!-- æ”¶å…¥æ¦‚è§ˆå¡ç‰‡ -->
		<view class="income-overview">
			<view class="overview-bg"></view>
			<view class="overview-content">
				<view class="total-section">
					<text class="total-label">ç´¯è®¡æ”¶å…¥ï¼ˆå…ƒï¼‰</text>
					<text class="total-amount">{{ totalIncome }}</text>
				</view>
				
				<view class="stats-grid">
					<view class="stat-item">
						<text class="stat-value">{{ todayIncome }}</text>
						<text class="stat-label">ä»Šæ—¥æ”¶å…¥</text>
					</view>
					<view class="stat-divider"></view>
					<view class="stat-item">
						<text class="stat-value">{{ monthIncome }}</text>
						<text class="stat-label">æœ¬æœˆæ”¶å…¥</text>
					</view>
					<view class="stat-divider"></view>
					<view class="stat-item">
						<text class="stat-value">{{ availableBalance }}</text>
						<text class="stat-label">å¯æç°</text>
					</view>
				</view>
			</view>
		</view>

		<!-- å¿«æ·æ“ä½œ -->
		<view class="quick-actions">
			<view class="action-btn" @click="goToWithdraw">
				<text class="action-icon">ğŸ’³</text>
				<text class="action-text">æç°</text>
			</view>
			<view class="action-btn" @click="goToDetail">
				<text class="action-icon">ğŸ“Š</text>
				<text class="action-text">æ˜ç»†</text>
			</view>
			<view class="action-btn" @click="goToRecord">
				<text class="action-icon">ğŸ“</text>
				<text class="action-text">è®°å½•</text>
			</view>
			<view class="action-btn" @click="goToBankCard">
				<text class="action-icon">ğŸ¦</text>
				<text class="action-text">é“¶è¡Œå¡</text>
			</view>
		</view>

		<!-- æ”¶å…¥æ˜ç»† -->
		<view class="income-detail-section">
			<view class="section-header">
				<text class="section-title">æ”¶å…¥æ˜ç»†</text>
				<view class="more-link" @click="goToDetail">
					<text class="more-text">æŸ¥çœ‹å…¨éƒ¨</text>
					<text class="more-arrow">ï¼</text>
				</view>
			</view>

			<view class="detail-list">
				<view 
					v-for="(item, index) in incomeList" 
					:key="index"
					class="detail-item"
				>
					<view class="detail-left">
						<view class="detail-icon" :class="getIconClass(item.type)">
							<text>{{ getTypeIcon(item.type) }}</text>
						</view>
						<view class="detail-info">
							<text class="detail-title">{{ item.title }}</text>
							<text class="detail-time">{{ item.time }}</text>
						</view>
					</view>
					<view class="detail-right">
						<text class="detail-amount" :class="item.amount > 0 ? 'income' : 'expense'">
							{{ item.amount > 0 ? '+' : '' }}{{ item.amount }}
						</text>
					</view>
				</view>

				<!-- ç©ºçŠ¶æ€ -->
				<view v-if="incomeList.length === 0" class="empty-state">
					<text class="empty-icon">ğŸ’°</text>
					<text class="empty-text">æš‚æ— æ”¶å…¥è®°å½•</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				totalIncome: '0.00',
				todayIncome: '0.00',
				monthIncome: '0.00',
				availableBalance: '0.00',
				incomeList: []
			}
		},
		
		onLoad() {
			this.loadData();
		},
		
		methods: {
			loadData() {
				// åŠ è½½æ¦‚è§ˆ
				deliveryApi.getIncomeOverview().then(res => {
					this.totalIncome = res.totalIncome || '0.00';
					this.todayIncome = res.todayIncome || '0.00';
					this.monthIncome = res.monthIncome || '0.00';
					this.availableBalance = res.availableBalance || '0.00';
				});

				// åŠ è½½æ˜ç»†
				this.loadIncomeList();
			},

			// åŠ è½½æ”¶å…¥æ•°æ®
			loadIncomeList() {
				uni.showLoading({ title: 'åŠ è½½ä¸­' });
				deliveryApi.getIncomeList({ page: 1, pageSize: 10 }).then(res => {
					uni.hideLoading();
					this.incomeList = Array.isArray(res) ? res : (res.list || []);
				}).catch(() => {
					uni.hideLoading();
					uni.showToast({ title: 'åŠ è½½å¤±è´¥', icon: 'none' });
				});
			},
			
			// è·å–ç±»å‹å›¾æ ‡
			getTypeIcon(type) {
				const icons = {
					'order': 'ğŸ“¦',
					'withdraw': 'ğŸ’¸',
					'bonus': 'ğŸ'
				};
				return icons[type] || 'ğŸ’°';
			},
			
			// è·å–å›¾æ ‡æ ·å¼ç±»
			getIconClass(type) {
				return `icon-${type}`;
			},
			
			// å»æç°é¡µé¢
			goToWithdraw() {
				uni.navigateTo({
					url: '/pages/delivery/income/withdraw'
				});
			},
			
			// å»æ˜ç»†é¡µé¢
			goToDetail() {
				uni.navigateTo({
					url: '/pages/delivery/income/income-detail'
				});
			},
			
			// å»æç°è®°å½•
			goToRecord() {
				uni.navigateTo({
					url: '/pages/delivery/income/withdraw-record'
				});
			},
			
			// å»é“¶è¡Œå¡ç®¡ç†
			goToBankCard() {
				uni.navigateTo({
					url: '/pages/delivery/income/bank-card-list'
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: linear-gradient(180deg, #FFF5F0 0%, #F5F5F5 100%);
		padding-bottom: 20px;
	}

	/* æ”¶å…¥æ¦‚è§ˆå¡ç‰‡ */
	.income-overview {
		position: relative;
		margin: 16px;
		border-radius: 20px;
		overflow: hidden;
		box-shadow: 0 4px 20px rgba(255, 107, 53, 0.15);
	}

	.overview-bg {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
	}

	.overview-content {
		position: relative;
		padding: 24px 20px;
		color: #FFFFFF;
	}

	.total-section {
		margin-bottom: 24px;
	}

	.total-label {
		font-size: 14px;
		color: rgba(255, 255, 255, 0.9);
		display: block;
		margin-bottom: 8px;
	}

	.total-amount {
		font-size: 40px;
		font-weight: 700;
		color: #FFFFFF;
		display: block;
		line-height: 1.2;
	}

	.stats-grid {
		display: flex;
		background: rgba(255, 255, 255, 0.15);
		backdrop-filter: blur(10px);
		border-radius: 16px;
		padding: 16px 0;
	}

	.stat-item {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.stat-value {
		font-size: 20px;
		font-weight: 600;
		color: #FFFFFF;
		margin-bottom: 6px;
	}

	.stat-label {
		font-size: 12px;
		color: rgba(255, 255, 255, 0.8);
	}

	.stat-divider {
		width: 1px;
		background: rgba(255, 255, 255, 0.2);
	}

	/* å¿«æ·æ“ä½œ */
	.quick-actions {
		display: flex;
		background: #FFFFFF;
		margin: 0 16px 16px;
		padding: 20px 0;
		border-radius: 16px;
		box-shadow: 0 2px 12px rgba(255, 107, 53, 0.06);
	}

	.action-btn {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 8px;
	}

	.action-icon {
		font-size: 32px;
	}

	.action-text {
		font-size: 13px;
		color: #333333;
		font-weight: 500;
	}

	/* æ”¶å…¥æ˜ç»†åŒºåŸŸ */
	.income-detail-section {
		background: #FFFFFF;
		margin: 0 16px;
		border-radius: 16px;
		padding: 16px;
		box-shadow: 0 2px 12px rgba(255, 107, 53, 0.06);
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 16px;
	}

	.section-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	.more-link {
		display: flex;
		align-items: center;
		gap: 4px;
	}

	.more-text {
		font-size: 13px;
		color: #999999;
	}

	.more-arrow {
		font-size: 14px;
		color: #CCCCCC;
	}

	/* æ˜ç»†åˆ—è¡¨ */
	.detail-list {
		min-height: 200px;
	}

	.detail-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 14px 0;
		border-bottom: 1px solid #F5F5F5;
	}

	.detail-item:last-child {
		border-bottom: none;
	}

	.detail-left {
		display: flex;
		align-items: center;
		gap: 12px;
		flex: 1;
	}

	.detail-icon {
		width: 44px;
		height: 44px;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 24px;
	}

	.detail-icon.icon-order {
		background: linear-gradient(135deg, #FFF5F0 0%, #FFE8DC 100%);
	}

	.detail-icon.icon-withdraw {
		background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
	}

	.detail-icon.icon-bonus {
		background: linear-gradient(135deg, #FFF9C4 0%, #FFF59D 100%);
	}

	.detail-info {
		display: flex;
		flex-direction: column;
		gap: 4px;
		flex: 1;
	}

	.detail-title {
		font-size: 15px;
		color: #333333;
		font-weight: 500;
	}

	.detail-time {
		font-size: 12px;
		color: #999999;
	}

	.detail-right {
		flex-shrink: 0;
	}

	.detail-amount {
		font-size: 18px;
		font-weight: 600;
	}

	.detail-amount.income {
		color: #4CAF50;
	}

	.detail-amount.expense {
		color: #999999;
	}

	/* ç©ºçŠ¶æ€ */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 60px 20px;
	}

	.empty-icon {
		font-size: 60px;
		margin-bottom: 16px;
	}

	.empty-text {
		font-size: 15px;
		color: #999999;
	}
</style>
ì *cascade08ìœ*cascade08œÙ *cascade08ÙÚ*cascade08ÚÛ *cascade08ÛÜ*cascade08Üó *cascade08óô*cascade08ôõ *cascade08õö*cascade08ö *cascade08*cascade08¬ *cascade08¬­*cascade08­® *cascade08®¯*cascade08¯« *cascade08«·*cascade08·½ *cascade08½À*cascade08ÀÁ *cascade08ÁÈ*cascade08ÈÉ *cascade08ÉÍ*cascade08ÍÒ *cascade08Ò×*cascade08×Ø *cascade08Øİ*cascade08İŞ *cascade08Şå*cascade08åç *cascade08çè*cascade08èñ *cascade08ñö*cascade08ö÷ *cascade08÷€*cascade08€‚ *cascade08‚„*cascade08„† *cascade08†ˆ*cascade08ˆ‰ *cascade08‰Š*cascade08Š‹ *cascade08‹Œ*cascade08Œ *cascade08’*cascade08’“ *cascade08“–*cascade08–˜ *cascade08˜œ*cascade08œ *cascade08*cascade08¦ *cascade08¦§*cascade08§¨ *cascade08¨³*cascade08³µ *cascade08µÊ*cascade08ÊÍ *cascade08ÍÏ*cascade08ÏÑ *cascade08ÑÒ*cascade08ÒÙ *cascade08ÙŞ*cascade08Şâ *cascade08âë*cascade08ëì *cascade08ìï*cascade08ïğ *cascade08ğ€ *cascade08€ *cascade08†*cascade08† *cascade08¡*cascade08¡£ *cascade08£¥*cascade08¥§ *cascade08§¬*cascade08¬­ *cascade08­°*cascade08°² *cascade08²¼ *cascade08¼¾ *cascade08¾Â*cascade08ÂÃ *cascade08ÃÄ*cascade08ÄÊ *cascade08ÊÑ*cascade08ÑÓ *cascade08Ó×*cascade08×Ø *cascade08Øä*cascade08äê *cascade08êğ*cascade08ğñ *cascade08ñô*cascade08ôõ *cascade08õü*cascade08üı *cascade08ı€*cascade08€‡ *cascade08‡‰*cascade08‰ *cascade08£*cascade08£¨ *cascade08¨±*cascade08±² *cascade08²³*cascade08³´ *cascade08´µ*cascade08µ¶ *cascade08¶º*cascade08ºÀ *cascade08ÀÒ*cascade08ÒÚ *cascade08Úã*cascade08ãä *cascade08äè*cascade08èî *cascade08îü*cascade08üı *cascade08ı„*cascade08„… *cascade08…*cascade08‘ *cascade08‘’*cascade08’“ *cascade08“”*cascade08”• *cascade08•›*cascade08›Ÿ *cascade08Ÿ¢*cascade08¢£ *cascade08£¯*cascade08¯· *cascade08·¾*cascade08¾¿ *cascade08¿À*cascade08ÀÁ *cascade08ÁÂ*cascade08ÂÃ *cascade08ÃÉ*cascade08ÉĞ *cascade08ĞÑ *cascade08ÑÒ*cascade08ÒÓ *cascade08ÓÙ*cascade08ÙÛ *cascade08Ûß*cascade08ßà *cascade08àá*cascade08áâ *cascade08âí*cascade08íî *cascade08îû*cascade08ûı *cascade08ı*cascade08‚ *cascade08‚ *cascade08• *cascade08•£*cascade08£« *cascade08«²*cascade08²³ *cascade08³´*cascade08´µ *cascade08µ¸*cascade08¸¹ *cascade08¹½*cascade08½Ä *cascade08ÄÔ*cascade08ÔÜ *cascade08Üè*cascade08èê *cascade08êë*cascade08ëì *cascade08ìï*cascade08ïò *cascade08òó*cascade08óõ *cascade08õ÷*cascade08÷ø *cascade08øû*cascade08û‚ *cascade08‚ƒ*cascade08ƒÂE *cascade082=file:///d:/erandRunning-front/pages/delivery/income/index.vue