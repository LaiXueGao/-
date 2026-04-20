ûJ<template>
	<view class="container">
		<!-- È°∂ÈÉ®Tabs -->
		<view class="tabs-header">
			<view 
				class="tab-item" 
				:class="{'active': activeTab === 'all'}" 
				@click="switchTab('all')"
			>
				ÂÖ®ÈÉ®
			</view>
			<view 
				class="tab-item" 
				:class="{'active': activeTab === 'hasPic'}" 
				@click="switchTab('hasPic')"
			>
				ÊúâÂõæ
			</view>
			<view 
				class="tab-item" 
				:class="{'active': activeTab === 'hasReply'}" 
				@click="switchTab('hasReply')"
			>
				ÊúâÂõûÂ§ç
			</view>
		</view>

		<!-- ËØÑ‰ª∑ÂàóË°® -->
		<view class="review-list">
			<view class="review-card" v-for="(item, index) in filteredList" :key="index">
				<!-- Â§¥ÈÉ®ÔºöÈÖçÈÄÅÂëò‰ø°ÊÅØ -->
				<view class="card-header">
					<view class="user-info">
						<image class="avatar" :src="item.courierAvatar" mode="aspectFill"></image>
						<text class="username">{{ item.courierName }}</text>
					</view>
					<text class="time">{{ item.createTime }}</text>
				</view>

				<!-- ËØÑÂàÜ‰∏éÊ†áÁ≠æ -->
				<view class="rating-row">
					<view class="stars">
						<text 
							class="star-icon" 
							:class="{'active': s <= item.score}" 
							v-for="s in 5" 
							:key="s"
						></text>
					</view>
					<view class="tags">
						<text class="tag" v-for="(tag, tIndex) in item.tags" :key="tIndex">{{ tag }}</text>
					</view>
				</view>

				<!-- ËØÑ‰ª∑ÂÜÖÂÆπ -->
				<view class="content">
					<text>{{ item.content }}</text>
				</view>

				<!-- ÂõæÁâáÂàóË°® -->
				<view class="image-list" v-if="item.images && item.images.length">
					<image 
						class="review-img" 
						v-for="(img, imgIndex) in item.images" 
						:key="imgIndex" 
						:src="img" 
						mode="aspectFill"
						@click.stop="previewImage(item.images, imgIndex)"
					></image>
				</view>

				<!-- ÂõûÂ§çÂå∫Âüü -->
				<view class="reply-box" v-if="item.reply">
					<text class="reply-text">
						<text class="reply-label">Ë∑ëËÖøÂëòÂõûÂ§çÔºö</text>
						{{ item.reply }}
					</text>
				</view>

				<!-- Â∫ïÈÉ®ËÆ¢ÂçïÈìæÊé• -->
				<view class="card-footer" @click="goToOrderDetail(item.orderId)">
					<text class="order-link">ËÆ¢ÂçïÔºö{{ item.orderItem }}</text>
					<text class="arrow">></text>
				</view>
			</view>
			
			<!-- Á©∫Áä∂ÊÄÅ -->
			<view class="empty-state" v-if="filteredList.length === 0">
				<image class="empty-img" src="/static/empty-review.png" mode="aspectFit"></image>
				<text>ÊöÇÊó†Áõ∏ÂÖ≥ËØÑ‰ª∑</text>
			</view>
		</view>
	</view>
</template>

<script>
	import userApi from '@/api/user.js'

	export default {
		data() {
			return {
				activeTab: 'all',
				reviewList: [],
				loading: false
			}
		},
		onShow() {
			this.loadReviews();
		},
		computed: {
			filteredList() {
				if (this.activeTab === 'all') return this.reviewList;
				if (this.activeTab === 'hasPic') return this.reviewList.filter(item => item.images && item.images.length > 0);
				if (this.activeTab === 'hasReply') return this.reviewList.filter(item => !!item.reply);
				return this.reviewList;
			}
		},
		methods: {
			loadReviews() {
				this.loading = true;
				userApi.getReviews().then(res => {
					const list = res.list || res || []; // Adapt to response wrapper
					this.reviewList = list.map(item => {
						// Parse images safely
						let imgs = [];
						try {
							imgs = typeof item.images === 'string' ? JSON.parse(item.images) : (item.images || []);
						} catch (e) {}
						
						// Extract tags from content (assuming "Comment #Tag1 #Tag2")
						let content = item.content || '';
						let tags = [];
						if (content.includes('#')) {
							const parts = content.split('#');
							content = parts[0].trim();
							tags = parts.slice(1).map(t => t.trim()).filter(t => t);
						}
						
						return {
							id: item.id,
							orderId: item.orderId || item.order_id,
							// Backend should provide runner info, otherwise default
							courierName: item.runnerName || item.runner_name || 'ÈÖçÈÄÅÂëò',
							courierAvatar: item.runnerAvatar || item.runner_avatar || '/static/default-avatar.png',
							createTime: item.createTime || item.created_at || '',
							score: item.star || item.score || 5,
							tags: tags.length ? tags : (item.tags || []),
							content: content || 'Êú™Â°´ÂÜôËØÑ‰ª∑ÂÜÖÂÆπ',
							images: imgs,
							reply: item.reply || '',
							orderItem: item.itemName || item.item_name || 'ËÆ¢ÂçïÊúçÂä°'
						};
					});
				}).catch(err => {
					console.error('Fetch reviews failed', err);
					// Fallback empty state is handled by template
				}).finally(() => {
					this.loading = false;
				});
			},
			switchTab(tab) {
				this.activeTab = tab;
			},
// ... legacy methods match ...
			previewImage(urls, index) {
				uni.previewImage({
					urls: urls,
					current: index
				});
			},
			goToOrderDetail(orderId) {
				// Navigate to detail page
				uni.navigateTo({
					url: `/pages/user/order/detail?id=${orderId}`,
					fail: () => {
						uni.showToast({ title: 'ËÆ¢ÂçïËØ¶ÊÉÖÂç≥Â∞Ü‰∏äÁ∫ø', icon: 'none' });
					}
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #F8F9FA;
		padding-bottom: 20px;
	}

	.tabs-header {
		display: flex;
		align-items: center;
		padding: 0 16px;
		background-color: #F8F9FA;
		position: sticky;
		top: 0;
		z-index: 10;
		padding-top: 12px;
		padding-bottom: 12px;
	}

	.tab-item {
		font-size: 15px;
		color: #333;
		margin-right: 24px;
		padding-bottom: 4px;
		position: relative;
		font-weight: 500;
	}

	.tab-item.active {
		font-size: 17px;
		font-weight: 600;
	}

	.tab-item.active::after {
		content: '';
		position: absolute;
		bottom: -2px;
		left: 50%;
		transform: translateX(-50%);
		width: 16px;
		height: 3px;
		background-color: #FF6B35;
		border-radius: 2px;
	}

	.review-list {
		padding: 0 16px;
	}

	.review-card {
		background-color: #FFFFFF;
		border-radius: 12px;
		padding: 16px;
		margin-bottom: 12px;
	}

	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12px;
	}

	.user-info {
		display: flex;
		align-items: center;
	}

	.avatar {
		width: 40px;
		height: 40px;
		border-radius: 50%;
		margin-right: 12px;
		background-color: #eee;
	}

	.username {
		font-size: 16px;
		font-weight: 600;
		color: #333;
	}

	.time {
		font-size: 12px;
		color: #999;
	}

	.rating-row {
		display: flex;
		align-items: center;
		margin-bottom: 12px;
		flex-wrap: wrap;
		gap: 8px;
	}

	.stars {
		display: flex;
		margin-right: 8px;
	}

	.star-icon {
		display: block;
		width: 18px;
		height: 18px;
		background-size: contain;
		margin-right: 2px;
		/* Gray Star */
		background-image: url("data:image/svg+xml,%3Csvg width='32' height='32' viewBox='0 0 32 32' fill='none' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M14.0734 3.78465C14.673 2.57011 16.3989 2.57011 16.9984 3.78465L19.9678 9.79518C20.2059 10.2774 20.666 10.6116 21.1982 10.689L27.8315 11.6527C29.1706 11.8473 29.7042 13.4891 28.7354 14.4332L23.9363 19.1105C23.5513 19.4858 23.3756 20.0267 23.4665 20.5562L24.5991 27.1611C24.8277 28.4946 23.4312 29.509 22.2335 28.8795L16.3014 25.7606C15.8255 25.5104 15.2464 25.5104 14.7705 25.7606L8.83833 28.8795C7.64062 29.509 6.24419 28.4946 6.47278 27.1611L7.60537 20.5562C7.69624 20.0267 7.52048 19.4858 7.13554 19.1105L2.33644 14.4332C1.36768 13.4891 1.90124 11.8473 3.24035 11.6527L9.87369 10.689C10.4059 10.6116 10.8659 10.2774 11.104 9.79518L14.0734 3.78465Z' fill='%23E0E0E0'/%3E%3C/svg%3E");
	}

	.star-icon.active {
		/* Orange Star */
		background-image: url("data:image/svg+xml,%3Csvg width='32' height='32' viewBox='0 0 32 32' fill='none' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M14.0734 3.78465C14.673 2.57011 16.3989 2.57011 16.9984 3.78465L19.9678 9.79518C20.2059 10.2774 20.666 10.6116 21.1982 10.689L27.8315 11.6527C29.1706 11.8473 29.7042 13.4891 28.7354 14.4332L23.9363 19.1105C23.5513 19.4858 23.3756 20.0267 23.4665 20.5562L24.5991 27.1611C24.8277 28.4946 23.4312 29.509 22.2335 28.8795L16.3014 25.7606C15.8255 25.5104 15.2464 25.5104 14.7705 25.7606L8.83833 28.8795C7.64062 29.509 6.24419 28.4946 6.47278 27.1611L7.60537 20.5562C7.69624 20.0267 7.52048 19.4858 7.13554 19.1105L2.33644 14.4332C1.36768 13.4891 1.90124 11.8473 3.24035 11.6527L9.87369 10.689C10.4059 10.6116 10.8659 10.2774 11.104 9.79518L14.0734 3.78465Z' fill='%23FF8800'/%3E%3C/svg%3E");
	}

	.tags {
		display: flex;
		gap: 8px;
	}

	.tag {
		background-color: #FFF0E6;
		color: #555;
		font-size: 11px;
		padding: 2px 8px;
		border-radius: 4px;
	}

	.content {
		font-size: 15px;
		color: #333;
		line-height: 1.5;
		margin-bottom: 12px;
	}

	.image-list {
		display: flex;
		gap: 8px;
		margin-bottom: 12px;
	}

	.review-img {
		width: 90px;
		height: 90px;
		border-radius: 8px;
		background-color: #f5f5f5;
	}

	.reply-box {
		background-color: #F2F4F7;
		padding: 12px;
		border-radius: 8px;
		margin-bottom: 12px;
		font-size: 14px;
		line-height: 1.5;
	}

	.reply-label {
		color: #666;
		margin-right: 4px;
		font-weight: 500;
	}

	.reply-text {
		color: #333;
	}

	.card-footer {
		border-top: 1px solid #F5F5F5;
		padding-top: 12px;
		display: flex;
		justify-content: flex-end;
		align-items: center;
		font-size: 12px;
		color: #666;
	}

	.order-link {
		margin-right: 4px;
	}

	.arrow {
		font-family: monospace;
	}

	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding-top: 100px;
	}
	
	.empty-img {
		width: 120px; 
		height: 120px; 
		filter: grayscale(100%); 
		opacity: 0.5;
		margin-bottom: 16px;
	}
</style>∑ *cascade08∑›*cascade08›¨ *cascade08¨Æ*cascade08Æ≥ *cascade08≥ƒ*cascade08ƒ≈ *cascade08≈∆*cascade08∆… *cascade08…Ã*cascade08ÃŒ *cascade08ŒŸ*cascade08Ÿ€ *cascade08€ﬁ*cascade08ﬁﬂ *cascade08ﬂ‰*cascade08‰Â *cascade08ÂÔ*cascade08ÔÚ *cascade08Úı*cascade08ı˘ *cascade08˘˚*cascade08˚¸ *cascade08¸á*cascade08áà *cascade08àä*cascade08äç *cascade08çî*cascade08îï *cascade08ïñ*cascade08ñõ *cascade08õ•*cascade08•¶ *cascade08¶º*cascade08ºæ *cascade08æ¬*cascade08¬√ *cascade08√≈*cascade08≈∆ *cascade08∆«*cascade08«» *cascade08»ﬁ*cascade08ﬁﬂ *cascade08ﬂ‡*cascade08‡· *cascade08·Â*cascade08ÂÊ *cascade08ÊÎ*cascade08ÎÓ *cascade08Ó¯*cascade08¯˘ *cascade08˘˝*cascade08˝˛ *cascade08˛ˇ*cascade08ˇÄ *cascade08ÄÅ*cascade08ÅÇ *cascade08ÇÖ*cascade08Öá *cascade08áë*cascade08ëì *cascade08ìó*cascade08óò *cascade08ò†*cascade08†° *cascade08°£*cascade08£§ *cascade08§≤*cascade08≤≥ *cascade08≥ª*cascade08ªº *cascade08º—*cascade08—“ *cascade08“ÿ*cascade08ÿŸ *cascade08Ÿ·*cascade08·‚ *cascade08‚Î*cascade08ÎÏ *cascade08Ïı*cascade08ıˆ *cascade08ˆ˘*cascade08˘˙ *cascade08˙ˇ*cascade08ˇÄ *cascade08ÄÜ*cascade08Üá *cascade08áã*cascade08ãå *cascade08åé*cascade08éè *cascade08èï*cascade08ïñ *cascade08ñõ*cascade08õú *cascade08ú∑*cascade08∑∏ *cascade08∏ƒ*cascade08ƒ≈ *cascade08≈–*cascade08–— *cascade08—◊*cascade08◊Ÿ *cascade08Ÿ‹*cascade08‹› *cascade08›Í*cascade08ÍÎ *cascade08ÎÒ*cascade08ÒÚ *cascade08Ú˙*cascade08˙˚ *cascade08˚˛*cascade08˛É *cascade08É©*cascade08©¨ *cascade08¨∏*cascade08∏∫ *cascade08∫‘*cascade08‘’ *cascade08’÷*cascade08÷◊ *cascade08◊‹*cascade08‹› *cascade08›Ñ*cascade08ÑÖ *cascade08Öà*cascade08àâ *cascade08âé*cascade08éè *cascade08èê*cascade08êë *cascade08ëì*cascade08ìî *cascade08îï*cascade08ïú *cascade08ú¢*cascade08¢£ *cascade08£©*cascade08©™ *cascade08™´*cascade08´¨ *cascade08¨≤*cascade08≤π *cascade08πª*cascade08ªº *cascade08ºø*cascade08ø¡ *cascade08¡√*cascade08√∆ *cascade08∆«*cascade08«œ *cascade08œ—*cascade08—“ *cascade08“”*cascade08”⁄ *cascade08⁄Ó*cascade08ÓÙ *cascade08Ùú*cascade08úû *cascade08ûÆ*cascade08ÆØ *cascade08Ø≤*cascade08≤π *cascade08πΩ*cascade08Ωæ *cascade08æ’*cascade08’◊ *cascade08◊·*cascade08·‰ *cascade08‰Ï*cascade08ÏÌ *cascade08ÌÛ*cascade08Ûı *cascade08ı˛*cascade08˛Ä *cascade08ÄÉ*cascade08ÉÖ *cascade08Öä*cascade08äã *cascade08ãô*cascade08ôõ *cascade08õú*cascade08úù *cascade08ù†*cascade08†¢ *cascade08¢§*cascade08§• *cascade08•©*cascade08©™ *cascade08™Æ*cascade08ÆØ *cascade08Ø∞*cascade08∞± *cascade08±∫*cascade08∫¡ *cascade08¡√*cascade08√ƒ *cascade08ƒ≈*cascade08≈» *cascade08»ﬁ*cascade08ﬁﬂ *cascade08ﬂ·*cascade08·‚ *cascade08‚Ê*cascade08ÊÁ *cascade08Á¸*cascade08¸˛ *cascade08˛Ä*cascade08ÄÇ *cascade08ÇÑ*cascade08ÑÖ *cascade08Öà*cascade08àä *cascade08äë*cascade08ëí *cascade08í§*cascade08§• *cascade08•©*cascade08©™ *cascade08™≥*cascade08≥¥ *cascade08¥∆*cascade08∆« *cascade08« *cascade08 Ã *cascade08ÃÕ*cascade08ÕŒ *cascade08Œ’*cascade08’÷ *cascade08÷‹*cascade08‹› *cascade08›‡*cascade08‡· *cascade08·Ú*cascade08ÚÙ *cascade08Ù˝*cascade08˝Ñ *cascade08ÑÖ*cascade08Öï *cascade08ïó*cascade08óò *cascade08ò§*cascade08§ß *cascade08ßÆ*cascade08Æ∞ *cascade08∞±*cascade08±Ω *cascade08Ω¡*cascade08¡ƒ *cascade08ƒÃ*cascade08ÃÕ *cascade08Õ›*cascade08›Ê *cascade08Ê¸*cascade08¸˛ *cascade08˛ˇ*cascade08ˇÄ *cascade08Äã*cascade08ãå *cascade08åû*cascade08ûü *cascade08ü†*cascade08†≥ *cascade08≥⁄*cascade08⁄€ *cascade08€‰*cascade08‰Á *cascade08ÁË*cascade08Ë˝ *cascade08˝˛*cascade08˛ˇ *cascade08ˇã*cascade08ãç *cascade08çí*cascade08íì *cascade08ìñ*cascade08ñó *cascade08óõ*cascade08õù *cascade08ùû*cascade08û§ *cascade08§©*cascade08©´ *cascade08´±*cascade08±≥ *cascade08≥∂*cascade08∂∑ *cascade08∑√*cascade08√∆ *cascade08∆«*cascade08«Ÿ *cascade08ŸÎ*cascade08ÎÏ *cascade08ÏÄ *cascade08Ä â  *cascade08â ä *cascade08ä ë  *cascade08ë ≠ *cascade08≠ Ø  *cascade08Ø ∞ *cascade08∞ º  *cascade08º ﬂ *cascade08ﬂ ·  *cascade08· ‚ *cascade08‚ Í  *cascade08Í Î *cascade08Î Ù  *cascade08Ù ˇ *cascade08ˇ Ä! *cascade08Ä!â!*cascade08â!å! *cascade08å!ï!*cascade08ï!ò! *cascade08ò!ô!*cascade08ô!ß! *cascade08ß!´!*cascade08´!≠! *cascade08≠!Æ!*cascade08Æ!ª! *cascade08ª!¿!*cascade08¿!¬! *cascade08¬!»!*cascade08»!Õ! *cascade08Õ!Œ!*cascade08Œ!ﬂ! *cascade08ﬂ!Ç"*cascade08Ç"É" *cascade08É"è"*cascade08è"ñ" *cascade08ñ"ó"*cascade08ó"ò" *cascade08ò"ô"*cascade08ô"†" *cascade08†"¢"*cascade08¢"ß" *cascade08ß"™"*cascade08™"´" *cascade08´"¨"*cascade08¨"≠" *cascade08≠"∞"*cascade08∞"±" *cascade08±"∂"*cascade08∂"º" *cascade08º"√"*cascade08√"≈" *cascade08≈"∆"*cascade08∆"«" *cascade08«"À"*cascade08À"Ã" *cascade08Ã"œ"*cascade08œ"–" *cascade08–"—"*cascade08—"“" *cascade08“"÷"*cascade08÷"◊" *cascade08◊"Ÿ"*cascade08Ÿ"⁄" *cascade08⁄"‹"*cascade08‹"ﬁ" *cascade08ﬁ"ﬂ"*cascade08ﬂ"‡" *cascade08‡"·"*cascade08·"‚" *cascade08‚"„"*cascade08„"Á" *cascade08Á"Ë"*cascade08Ë"Ó" *cascade08Ó"Ò"*cascade08Ò"Ú" *cascade08Ú"Û"*cascade08Û"Ù" *cascade08Ù"ˆ"*cascade08ˆ"˘" *cascade08˘"˙"*cascade08˙"¸" *cascade08¸"˛"*cascade08˛"ˇ" *cascade08ˇ"Ä#*cascade08Ä#É# *cascade08É#Ñ#*cascade08Ñ#à# *cascade08à#ã#*cascade08ã#å# *cascade08å#è#*cascade08è#ê# *cascade08ê#ë#*cascade08ë#í# *cascade08í#î#*cascade08î#ò# *cascade08ò#ö#*cascade08ö#ú# *cascade08ú#ù#*cascade08ù#¢# *cascade08¢#£#*cascade08£#ß# *cascade08ß#©#*cascade08©#™# *cascade08™#¨#*cascade08¨#≠# *cascade08≠#Ø#*cascade08Ø#≥# *cascade08≥#¥#*cascade08¥#π# *cascade08π#∫#*cascade08∫#ø# *cascade08ø#√#*cascade08√#ƒ# *cascade08ƒ#Ã#*cascade08Ã#Õ# *cascade08Õ#Œ#*cascade08Œ#–# *cascade08–#—#*cascade08—#’# *cascade08’#◊#*cascade08◊#ÿ# *cascade08ÿ#Ÿ#*cascade08Ÿ#ë$ *cascade08ë$±$*cascade08±$ûJ *cascade082<file:///d:/erandRunning-front/pages/user/profile/reviews.vue