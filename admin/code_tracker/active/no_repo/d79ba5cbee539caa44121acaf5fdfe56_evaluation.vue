‡_<template>
	<view class="container">
		<!-- é¡¶éƒ¨è¯„åˆ†å¡ç‰‡ -->
		<view class="score-card">
			<view class="score-header">
				<view class="score-left">
					<text class="score-num">{{ avgScore }}</text>
					<view class="score-stars">
						<view class="stars-row">
							<text v-for="i in 5" :key="i" class="star-icon" :class="{ active: i <= Math.round(avgScore) }">â˜…</text>
						</view>
						<text class="total-reviews">å…± {{ totalReviews }} æ¡è¯„ä»·</text>
					</view>
				</view>
				<view class="score-right">
					<view class="rate-circle">
						<text class="rate-value">{{ goodRate }}%</text>
						<text class="rate-label">å¥½è¯„ç‡</text>
					</view>
				</view>
			</view>
			
			<!-- æ ‡ç­¾äº‘ -->
			<view class="tags-cloud">
				<view 
					v-for="(tag, index) in tagStats" 
					:key="index"
					class="tag-pill"
				>
					<text class="tag-text">{{ tag.label }}</text>
					<text class="tag-count">{{ tag.count }}</text>
				</view>
			</view>
		</view>

		<!-- ç­›é€‰æ  -->
		<view class="filter-bar">
			<scroll-view class="filter-scroll" scroll-x show-scrollbar="false">
				<view 
					v-for="(item, index) in filterTabs" 
					:key="index"
					class="filter-item"
					:class="{'active': currentTab === item.value}"
					@click="switchTab(item.value)"
				>
					{{ item.label }} {{ item.count > 0 ? item.count : '' }}
				</view>
			</scroll-view>
		</view>

		<!-- è¯„ä»·åˆ—è¡¨ -->
		<scroll-view class="review-list" scroll-y @scrolltolower="loadMore">
			<view v-if="reviewList.length > 0">
				<view 
					v-for="(review, index) in reviewList" 
					:key="index"
					class="review-card"
				>
					<view class="card-header">
						<image class="user-avatar" :src="review.avatar" mode="aspectFill"></image>
						<view class="header-info">
							<view class="user-row">
								<text class="user-name">{{ review.userName }}</text>
								<text class="review-time">{{ review.time }}</text>
							</view>
							<view class="star-row">
								<text 
									v-for="(star, idx) in 5" 
									:key="idx"
									class="mini-star"
									:class="{'active': idx < review.score}"
								>â˜…</text>
							</view>
						</view>
					</view>

					<view class="review-body">
						<text class="content-text">{{ review.content }}</text>
						<view class="review-tags" v-if="review.tags && review.tags.length > 0">
							<text 
								v-for="(tag, idx) in review.tags" 
								:key="idx"
								class="mini-tag"
							>
								{{ tag }}
							</text>
						</view>
					</view>

					<view class="order-ref">
						<text class="ref-label">è®¢å•å·</text>
						<text class="ref-value">{{ review.orderNo }}</text>
					</view>

					<!-- å•†å®¶å›å¤ -->
					<view class="reply-box" v-if="review.reply">
						<view class="reply-top">
							<text class="reply-title">æˆ‘çš„å›å¤</text>
							<text class="reply-time">{{ review.replyTime }}</text>
						</view>
						<text class="reply-text">{{ review.reply }}</text>
					</view>

					<!-- æ“ä½œæ  -->
					<view class="action-bar" v-if="!review.reply">
						<view class="action-btn" @click.stop="replyReview(review)">
							<text class="btn-icon">â†©ï¸</text>
							<text>å›å¤è¯„ä»·</text>
						</view>
					</view>
				</view>
			</view>

			<!-- ç©ºçŠ¶æ€ -->
			<view v-else class="empty-state">
				<text class="empty-emoji">ğŸ’¬</text>
				<text class="empty-text">æš‚æ— è¯„ä»·è®°å½•</text>
			</view>

			<!-- åŠ è½½çŠ¶æ€ -->
			<view v-if="reviewList.length > 0" class="loading-more">
				<text>{{ hasMore ? 'åŠ è½½ä¸­...' : 'æ²¡æœ‰æ›´å¤šäº†' }}</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				totalReviews: 0,
				goodRate: 100,
				avgScore: 5.0,
				
				// æ ‡ç­¾ç»Ÿè®¡
				tagStats: [],

				currentTab: 'all',
				filterTabs: [
					{ label: 'å…¨éƒ¨', value: 'all', count: 0 },
					{ label: 'å¥½è¯„', value: 'good', count: 0 },
					{ label: 'ä¸­è¯„', value: 'medium', count: 0 },
					{ label: 'å·®è¯„', value: 'bad', count: 0 }
				],
				reviewList: [],
				page: 1,
				pageSize: 10,
				hasMore: true
			}
		},
		
		onLoad() {
			this.loadReviewList();
		},
		
		methods: {
			switchTab(value) {
				this.currentTab = value;
				this.page = 1;
				this.reviewList = [];
				this.hasMore = true;
				this.loadReviewList();
			},
			
			loadReviewList() {
				uni.showLoading({ title: 'åŠ è½½ä¸­...' });
				
				const params = {
					page: this.page,
					pageSize: this.pageSize,
					type: this.currentTab === 'all' ? null : this.currentTab
				};
				
				deliveryApi.getReviews(params).then(res => {
					uni.hideLoading();
					const list = res.list || res.records || [];
                    
                    const mappedList = list.map(item => ({
                        ...item,
                        userName: item.userName || item.user_name || item.name || 'åŒ¿åç”¨æˆ·',
                        orderNo: item.orderNo || item.order_no,
                        replyTime: item.replyTime || item.reply_time,
                        avatar: item.avatar || item.avatarUrl || item.avatar_url || '/static/default-avatar.png'
                    }));
					
					if (this.page === 1) {
						this.reviewList = mappedList;
						// Update stats if available in response
						if (res.stats) {
							this.totalReviews = res.stats.total || 0;
							this.goodRate = res.stats.goodRate || res.stats.good_rate || 100;
							this.avgScore = res.stats.avgScore || res.stats.avg_score || 5.0;
							this.tagStats = res.stats.tags || [];
							this.filterTabs = [
								{ label: 'å…¨éƒ¨', value: 'all', count: res.stats.total },
								{ label: 'å¥½è¯„', value: 'good', count: res.stats.goodCount || res.stats.good_count },
								{ label: 'ä¸­è¯„', value: 'medium', count: res.stats.mediumCount || res.stats.medium_count },
								{ label: 'å·®è¯„', value: 'bad', count: res.stats.badCount || res.stats.bad_count }
							];
						}
					} else {
						this.reviewList = [...this.reviewList, ...mappedList];
					}
					
					this.hasMore = list.length >= this.pageSize;
				}).catch(err => {
					uni.hideLoading();
					// uni.showToast({ title: 'åŠ è½½å¤±è´¥', icon: 'none' });
				});
			},
			
			loadMore() {
				if (!this.hasMore) return;
				this.page++;
				this.loadReviewList();
			},
			
			replyReview(review) {
				uni.showModal({
					title: 'å›å¤è¯„ä»·',
					editable: true,
					placeholderText: 'è¯·è¾“å…¥å›å¤å†…å®¹...',
					success: (res) => {
						if (res.confirm && res.content) {
							uni.showLoading({ title: 'æäº¤ä¸­...' });
							deliveryApi.replyReview({
								id: review.id,
								content: res.content
							}).then(() => {
								uni.hideLoading();
								uni.showToast({ title: 'å›å¤æˆåŠŸ', icon: 'success' });
								
								// Update local list
								const index = this.reviewList.findIndex(item => item.id === review.id);
								if (index !== -1) {
									this.reviewList[index].reply = res.content;
									this.reviewList[index].replyTime = 'åˆšåˆš';
								}
							}).catch(() => {
								uni.hideLoading();
							});
						}
					}
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: #F5F7FA;
		display: flex;
		flex-direction: column;
	}

	/* è¯„åˆ†å¡ç‰‡ */
	.score-card {
		margin: 16px;
		padding: 24px;
		background: linear-gradient(135deg, #FFFFFF 0%, #FFF9F5 100%);
		border-radius: 24px;
		box-shadow: 0 8px 24px rgba(255, 107, 53, 0.08);
	}

	.score-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20px;
	}

	.score-left {
		display: flex;
		align-items: center;
		gap: 16px;
	}

	.score-num {
		font-size: 48px;
		font-weight: 700;
		color: #FF6B35;
		line-height: 1;
		font-family: 'DIN Alternate', sans-serif;
	}

	.score-stars {
		display: flex;
		flex-direction: column;
		gap: 4px;
	}

	.stars-row {
		display: flex;
		gap: 2px;
	}

	.star-icon {
		font-size: 16px;
		color: #E0E0E0;
	}

	.star-icon.active {
		color: #FFB300;
	}

	.total-reviews {
		font-size: 12px;
		color: #999999;
	}

	.rate-circle {
		width: 70px;
		height: 70px;
		border-radius: 50%;
		border: 4px solid #FFF5F0;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		background: #FFFFFF;
		box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
	}

	.rate-value {
		font-size: 18px;
		font-weight: 700;
		color: #FF6B35;
	}

	.rate-label {
		font-size: 10px;
		color: #999999;
	}

	.tags-cloud {
		display: flex;
		flex-wrap: wrap;
		gap: 8px;
		padding-top: 16px;
		border-top: 1px solid rgba(0, 0, 0, 0.03);
	}

	.tag-pill {
		padding: 6px 12px;
		background: #FFFFFF;
		border: 1px solid #F0F0F0;
		border-radius: 16px;
		display: flex;
		align-items: center;
		gap: 4px;
	}

	.tag-text {
		font-size: 12px;
		color: #666666;
	}

	.tag-count {
		font-size: 10px;
		color: #999999;
		background: #F5F7FA;
		padding: 2px 6px;
		border-radius: 8px;
	}

	/* ç­›é€‰æ  */
	.filter-bar {
		padding: 0 16px 12px;
	}

	.filter-scroll {
		white-space: nowrap;
	}

	.filter-item {
		display: inline-block;
		padding: 8px 20px;
		margin-right: 10px;
		background: #FFFFFF;
		border-radius: 20px;
		font-size: 13px;
		color: #666666;
		transition: all 0.3s;
	}

	.filter-item.active {
		background: #333333;
		color: #FFFFFF;
		font-weight: 500;
		box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
	}

	/* è¯„ä»·åˆ—è¡¨ */
	.review-list {
		flex: 1;
		padding: 0 16px;
	}

	.review-card {
		background: #FFFFFF;
		border-radius: 16px;
		padding: 16px;
		margin-bottom: 12px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
	}

	.card-header {
		display: flex;
		gap: 12px;
		margin-bottom: 12px;
	}

	.user-avatar {
		width: 40px;
		height: 40px;
		border-radius: 50%;
		background: #F0F0F0;
	}

	.header-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.user-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.user-name {
		font-size: 14px;
		font-weight: 600;
		color: #333333;
	}

	.review-time {
		font-size: 11px;
		color: #999999;
	}

	.star-row {
		display: flex;
		gap: 2px;
	}

	.mini-star {
		font-size: 12px;
		color: #E0E0E0;
	}

	.mini-star.active {
		color: #FFB300;
	}

	.review-body {
		margin-bottom: 12px;
	}

	.content-text {
		font-size: 14px;
		color: #333333;
		line-height: 1.6;
		display: block;
		margin-bottom: 8px;
	}

	.review-tags {
		display: flex;
		flex-wrap: wrap;
		gap: 6px;
	}

	.mini-tag {
		font-size: 11px;
		color: #FF6B35;
		background: #FFF5F0;
		padding: 2px 8px;
		border-radius: 4px;
	}

	.order-ref {
		display: flex;
		align-items: center;
		gap: 8px;
		padding: 8px 12px;
		background: #F9FAFC;
		border-radius: 8px;
		margin-bottom: 12px;
	}

	.ref-label {
		font-size: 11px;
		color: #999999;
	}

	.ref-value {
		font-size: 11px;
		color: #666666;
		font-family: monospace;
	}

	.reply-box {
		background: #F5F7FA;
		border-radius: 12px;
		padding: 12px;
		position: relative;
	}

	.reply-box::before {
		content: '';
		position: absolute;
		top: -6px;
		left: 20px;
		width: 12px;
		height: 12px;
		background: #F5F7FA;
		transform: rotate(45deg);
	}

	.reply-top {
		display: flex;
		justify-content: space-between;
		margin-bottom: 4px;
	}

	.reply-title {
		font-size: 12px;
		font-weight: 600;
		color: #333333;
	}

	.reply-time {
		font-size: 11px;
		color: #999999;
	}

	.reply-text {
		font-size: 13px;
		color: #666666;
		line-height: 1.5;
	}

	.action-bar {
		display: flex;
		justify-content: flex-end;
		padding-top: 12px;
		border-top: 1px solid #F5F7FA;
	}

	.action-btn {
		display: flex;
		align-items: center;
		gap: 4px;
		padding: 6px 16px;
		background: #FFFFFF;
		border: 1px solid #E0E0E0;
		border-radius: 16px;
		font-size: 12px;
		color: #666666;
	}

	.btn-icon {
		font-size: 12px;
	}

	.empty-state {
		padding: 60px 0;
		text-align: center;
	}

	.empty-emoji {
		font-size: 48px;
		margin-bottom: 12px;
		display: block;
	}

	.empty-text {
		font-size: 14px;
		color: #999999;
	}

	.loading-more {
		text-align: center;
		padding: 20px;
		font-size: 12px;
		color: #999999;
	}
</style>, *cascade08,2*cascade0825 *cascade085>*cascade08>S *cascade08Sj*cascade08jk *cascade08ko*cascade08op *cascade08pt*cascade08t{ *cascade08{‡*cascade08‡‰ *cascade08‰Š*cascade08Š‹ *cascade08‹’*cascade08’“ *cascade08“”*cascade08”• *cascade08•¥*cascade08¥¦ *cascade08¦¨*cascade08¨© *cascade08©²*cascade08²³ *cascade08³·*cascade08·¹ *cascade08¹Î*cascade08ÎÏ *cascade08ÏÑ*cascade08Ñâ *cascade08âè*cascade08èê *cascade08êë*cascade08ëï *cascade08ïñ*cascade08ñ… *cascade08…‡*cascade08‡ˆ *cascade08ˆ‹*cascade08‹ *cascade08*cascade08› *cascade08›³*cascade08³½ *cascade08½¾*cascade08¾¿ *cascade08¿Â*cascade08ÂÃ *cascade08ÃÄ*cascade08ÄÅ *cascade08ÅÈ*cascade08ÈÉ *cascade08ÉÌ*cascade08ÌÎ *cascade08ÎÛ*cascade08ÛÜ *cascade08ÜŞ*cascade08Şß *cascade08ßâ*cascade08âã *cascade08ãç*cascade08çé *cascade08éî*cascade08îï *cascade08ïğ*cascade08ğò *cascade08ò÷*cascade08÷„ *cascade08„“*cascade08“¡ *cascade08¡¢*cascade08¢¥ *cascade08¥­*cascade08­¯ *cascade08¯É*cascade08É× *cascade08×Ø*cascade08Øé *cascade08éõ*cascade08õ‚ *cascade08‚†*cascade08†‡ *cascade08‡ˆ*cascade08ˆ‰ *cascade08‰Œ*cascade08Œ *cascade08*cascade08¡ *cascade08¡¢*cascade08¢¤ *cascade08¤¥*cascade08¥¦ *cascade08¦§*cascade08§¨ *cascade08¨«*cascade08«¯ *cascade08¯°*cascade08°Â *cascade08ÂÃ*cascade08ÃÅ *cascade08ÅÆ*cascade08ÆÇ *cascade08ÇÊ*cascade08Êê *cascade08êë*cascade08ëø *cascade08øù*cascade08ùû *cascade08ûü*cascade08ü• *cascade08•–*cascade08–§ *cascade08§×*cascade08×å *cascade08åç*cascade08çè *cascade08èì*cascade08ìï *cascade08ïô*cascade08ôù *cascade08ùú*cascade08úÿ *cascade08ÿ€*cascade08€ *cascade08*cascade08 *cascade08*cascade08‘ *cascade08‘“*cascade08“” *cascade08”¹*cascade08¹Â *cascade08ÂÃ*cascade08ÃÄ *cascade08ÄÅ*cascade08ÅÆ *cascade08ÆÈ*cascade08ÈÉ *cascade08ÉÎ*cascade08Îä *cascade08äå*cascade08åæ *cascade08æç*cascade08çè *cascade08èê*cascade08êï *cascade08ïğ*cascade08ğò *cascade08òö*cascade08ö÷ *cascade08÷ø*cascade08ø— *cascade08—˜*cascade08˜™ *cascade08™*cascade08  *cascade08 ¯*cascade08¯æ *cascade08æé*cascade08é *cascade08•*cascade08•š *cascade08šĞ*cascade08ĞÕ *cascade08Õá*cascade08á†	 *cascade08†	‡	*cascade08‡	œ	 *cascade08œ		*cascade08	«	 *cascade08«	¬	*cascade08¬	­	 *cascade08­	¯	*cascade08¯	±	 *cascade08±	²	*cascade08²	é	 *cascade08é	ê	*cascade08ê	Œ
 *cascade08Œ

*cascade08
“
 *cascade08“
”
*cascade08”
¤
 *cascade08¤
§
*cascade08§
·
 *cascade08·
¸
*cascade08¸
Ä
 *cascade08Ä
É
*cascade08É
İ
 *cascade08İ
ä
*cascade08ä
õ *cascade08õ÷*cascade08÷ø *cascade08øù*cascade08ùÚ *cascade08Úû*cascade08û *cascade08‘*cascade08‘Ú *cascade08ÚÛ*cascade08ÛÜ *cascade08ÜŞ*cascade08Şí *cascade08í¯*cascade08¯³ *cascade08³·*cascade08· *cascade08•*cascade08•‚ *cascade08‚Š*cascade08Š¤ *cascade08¤¥*cascade08¥¦ *cascade08¦¨*cascade08¨¶ *cascade08¶·*cascade08·¾ *cascade08¾¿*cascade08¿À *cascade08ÀÂ*cascade08ÂÄ *cascade08ÄÅ*cascade08Åö *cascade08ö÷*cascade08÷‰ *cascade08‰Š*cascade08Š‘ *cascade08‘–*cascade08–› *cascade08›œ*cascade08œ« *cascade08«¬*cascade08¬¼ *cascade08¼½*cascade08½¿ *cascade08¿À*cascade08ÀÁ *cascade08ÁÃ*cascade08ÃÅ *cascade08ÅÆ*cascade08ÆÙ *cascade08ÙŞ*cascade08Şß *cascade08ßà*cascade08àù *cascade08ùû*cascade08û’ *cascade08’”*cascade08”Á *cascade08ÁÃ*cascade08Ã€ *cascade08€†*cascade08†¨ *cascade08¨¬*cascade08¬Ü *cascade08Üß*cascade08ßü *cascade08ü€*cascade08€ƒ *cascade08ƒ‰*cascade08‰ş *cascade08şÿ*cascade08ÿº *cascade08º½*cascade08½Ú *cascade08ÚŞ*cascade08Şı *cascade08ı*cascade08‰ *cascade08‰‹*cascade08‹Œ *cascade08Œ*cascade08 *cascade08“*cascade08“¶ *cascade08¶·*cascade08·¾ *cascade08¾â*cascade08âë *cascade08ëñ*cascade08ñ÷ *cascade08÷„*cascade08„ *cascade08‘*cascade08‘Š *cascade08Š*cascade08Æ *cascade08ÆÌ*cascade08Ìî *cascade08îô*cascade08ô¿ *cascade08¿Á*cascade08ÁÊ *cascade08ÊË*cascade08ËÌ *cascade08ÌÖ*cascade08Ö× *cascade08×Ú*cascade08ÚÛ *cascade08ÛÜ*cascade08Üİ *cascade08İŞ*cascade08Şí *cascade08íñ*cascade08ñµ *cascade08µã*cascade08ã *cascade08*cascade08® *cascade08®±*cascade08±Á *cascade08ÁÂ*cascade08ÂÃ *cascade08ÃÄ*cascade08ÄÅ *cascade08Åñ *cascade08ñÈ *cascade08ÈÉ*cascade08Éû *cascade08ûü*cascade08üâ *cascade08âã*cascade08ãî" *cascade08î"ï"*cascade08ï"ğ" *cascade08ğ"ñ"*cascade08ñ"ò" *cascade08ò"ô"*cascade08ô"÷" *cascade08÷"„#*cascade08„#‰# *cascade08‰#‹#*cascade08‹## *cascade08##*cascade08#”# *cascade08”#—#*cascade08—#˜# *cascade08˜#™#*cascade08™#š# *cascade08š#›#*cascade08›#œ# *cascade08œ##*cascade08#£# *cascade08£#¦#*cascade08¦#§# *cascade08§#¨#*cascade08¨#©# *cascade08©#ª#*cascade08ª#³# *cascade08³#¹#*cascade08¹#½# *cascade08½#À#*cascade08À#Â# *cascade08Â#Ç#*cascade08Ç#É# *cascade08É#Ë#*cascade08Ë#Ì# *cascade08Ì#Í#*cascade08Í#Ï# *cascade08Ï#Ô#*cascade08Ô#Õ# *cascade08Õ#Ø#*cascade08Ø#Ù# *cascade08Ù#Ú#*cascade08Ú#à# *cascade08à#á#*cascade08á#â# *cascade08â#ä#*cascade08ä#å# *cascade08å#è#*cascade08è#é# *cascade08é#ê#*cascade08ê#õ# *cascade08õ#ö#*cascade08ö#û# *cascade08û#‡$*cascade08‡$Š$ *cascade08Š$“$*cascade08“$”$ *cascade08”$•$*cascade08•$–$ *cascade08–$—$*cascade08—$˜$ *cascade08˜$š$*cascade08š$›$ *cascade08›$$*cascade08$$ *cascade08$ $*cascade08 $¤$ *cascade08¤$¥$*cascade08¥$¦$ *cascade08¦$§$*cascade08§$¬$ *cascade08¬$¶$*cascade08¶$¸$ *cascade08¸$»$*cascade08»$¼$ *cascade08¼$¿$*cascade08¿$Ë$ *cascade08Ë$Î$*cascade08Î$Ï$ *cascade08Ï$Ó$*cascade08Ó$Ô$ *cascade08Ô$Ù$*cascade08Ù$Ú$ *cascade08Ú$è$*cascade08è$ê$ *cascade08ê$ì$*cascade08ì$ñ$ *cascade08ñ$Ô(*cascade08Ô(Ú( *cascade08Ú(Û(*cascade08Û(ß( *cascade08ß(à(*cascade08à(í( *cascade08í(ò(*cascade08ò(û( *cascade08û(ü(*cascade08ü(ı( *cascade08ı(ÿ(*cascade08ÿ(€) *cascade08€))*cascade08)ƒ) *cascade08ƒ)‹)*cascade08‹)) *cascade08)•)*cascade08•)Ÿ) *cascade08Ÿ)¥)*cascade08¥)¨) *cascade08¨)¬)*cascade08¬)­) *cascade08­)Ã)*cascade08Ã)Ä) *cascade08Ä)Æ)*cascade08Æ)Ç) *cascade08Ç)È)*cascade08È)Ğ) *cascade08Ğ)Ñ)*cascade08Ñ)Ò) *cascade08Ò)Ù)*cascade08Ù)Û) *cascade08Û)Ü)*cascade08Ü)Ş) *cascade08Ş)ß)*cascade08ß)æ) *cascade08æ)ê)*cascade08ê)ë) *cascade08ë)ï)*cascade08ï)ğ) *cascade08ğ)ò)*cascade08ò)ó) *cascade08ó)ø)*cascade08ø)ù) *cascade08ù)ü)*cascade08ü)ş) *cascade08ş)**cascade08*ƒ* *cascade08ƒ*„**cascade08„*…* *cascade08…*†**cascade08†*‰* *cascade08‰*Š**cascade08Š*‹* *cascade08‹***cascade08** *cascade08***cascade08*—* *cascade08—*˜**cascade08˜*™* *cascade08™*¢**cascade08¢*£* *cascade08£*¨**cascade08¨*©* *cascade08©*¬**cascade08¬*°* *cascade08°*²**cascade08²*³* *cascade08³*·**cascade08·*º* *cascade08º*»* *cascade08»*½**cascade08½*¾* *cascade08¾*Õ**cascade08Õ*Ù**cascade08Ù*Ú* *cascade08Ú*Û**cascade08Û*á* *cascade08á*ä**cascade08ä*å* *cascade08å*ê**cascade08ê*î* *cascade08î*ğ**cascade08ğ*ñ* *cascade08ñ*ó**cascade08ó*ô* *cascade08ô*ÿ**cascade08ÿ*–+*cascade08–+š+ *cascade08š+¢+*cascade08¢+£+ *cascade08£+¤+*cascade08¤+«+ *cascade08«+¬+*cascade08¬+­+ *cascade08­+·+*cascade08·+¸+ *cascade08¸+¹+*cascade08¹+º+ *cascade08º+À+*cascade08À+Â+ *cascade08Â+Ã+*cascade08Ã+Ä+ *cascade08Ä+È+*cascade08È+É+ *cascade08É+Ë+*cascade08Ë+Ì+ *cascade08Ì+Ï+*cascade08Ï+Ö+ *cascade08Ö+×+*cascade08×+Ø+ *cascade08Ø+Ú+*cascade08Ú+İ+ *cascade08İ+Ş+*cascade08Ş+à+ *cascade08à+á+*cascade08á+â+ *cascade08â+ã+*cascade08ã+ä+ *cascade08ä+æ+*cascade08æ+ç+ *cascade08ç+è+*cascade08è+é+ *cascade08é+ê+*cascade08ê+ñ+ *cascade08ñ+ö+*cascade08ö+÷+ *cascade08÷+ú+*cascade08ú+ü+ *cascade08ü+‡,*cascade08‡,ˆ, *cascade08ˆ,,*cascade08,, *cascade08,,*cascade08,‘, *cascade08‘,•,*cascade08•,–, *cascade08–,›,*cascade08›,œ, *cascade08œ,¡,*cascade08¡,£, *cascade08£,¤,*cascade08¤,¥, *cascade08¥,¦,*cascade08¦,ª, *cascade08ª,¬,*cascade08¬,´, *cascade08´,Ó,*cascade08Ó,Õ, *cascade08Õ,Ù,*cascade08Ù,Ú, *cascade08Ú,İ,*cascade08İ,ß, *cascade08ß,å,*cascade08å,ç, *cascade08ç,è,*cascade08è,é, *cascade08é,ê,*cascade08ê,ë, *cascade08ë,ó,*cascade08ó,‹-*cascade08‹-”- *cascade08”-›-*cascade08›- - *cascade08 -£-*cascade08£-§- *cascade08§-¨-*cascade08¨-©- *cascade08©-®-*cascade08®-±- *cascade08±-·-*cascade08·-¹- *cascade08¹-×- *cascade08×-ñ-*cascade08ñ-ó- *cascade08ó-ú- *cascade08ú-ş-*cascade08ş-ÿ- *cascade08ÿ-.*cascade08.‚. *cascade08‚.ƒ.*cascade08ƒ.…. *cascade08…..*cascade08.. *cascade08.•.*cascade08•.–. *cascade08–.œ.*cascade08œ.. *cascade08.£.*cascade08£.¤. *cascade08¤.ª.*cascade08ª.¬. *cascade08¬.­.*cascade08­.®. *cascade08®.².*cascade08².³. *cascade08³.¶.*cascade08¶.·. *cascade08·.Î.*cascade08Î.×. *cascade08×.Ù.*cascade08Ù.ç. *cascade08ç.é.*cascade08é.ê. *cascade08ê.ì.*cascade08ì.ô. *cascade08ô.ù.*cascade08ù.ú. *cascade08ú.€/*cascade08€// *cascade08/‚/*cascade08‚/ƒ/ *cascade08ƒ/„/*cascade08„/†/ *cascade08†/Œ/*cascade08Œ/“/ *cascade08“/š/*cascade08š/›/ *cascade08›/œ/*cascade08œ// *cascade08/ / *cascade08 /§/*cascade08§/¬/ *cascade08¬/²/ *cascade08²/Å/*cascade08Å/Ç/ *cascade08Ç/È/*cascade08È/É/ *cascade08É/Ë/ *cascade08Ë/Ñ/*cascade08Ñ/Ò/ *cascade08Ò/Õ/*cascade08Õ/Ö/ *cascade08Ö/Ù/*cascade08Ù/Ú/ *cascade08Ú/ê/*cascade08ê/ğ/ *cascade08ğ/ó/*cascade08ó/õ/ *cascade08õ/ù/*cascade08ù/ú/ *cascade08ú/ü/ *cascade08ü/ÿ/*cascade08ÿ/€0 *cascade08€00*cascade080‡0 *cascade08‡00*cascade0800 *cascade080‘0*cascade08‘0“0 *cascade08“0”0*cascade08”0•0 *cascade08•0˜0*cascade08˜0Ÿ0 *cascade08Ÿ0¢0*cascade08¢0¤0 *cascade08¤0¥0*cascade08¥0¦0 *cascade08¦0¬0*cascade08¬0­0 *cascade08­0¯0*cascade08¯0°0 *cascade08°0±0*cascade08±0²0 *cascade08²0¸0*cascade08¸0¹0 *cascade08¹0È0*cascade08È0É0 *cascade08É0Í0*cascade08Í0Ï0 *cascade08Ï0Ğ0*cascade08Ğ0Ò0 *cascade08Ò0Õ0*cascade08Õ0Ö0 *cascade08Ö0×0*cascade08×0ß0 *cascade08ß0á0*cascade08á0Û2 *cascade08Û2Ş2*cascade08Ş2±3 *cascade08±3ì4*cascade08ì4¦5 *cascade08¦5Í5*cascade08Í5œ6 *cascade08œ66*cascade086±6 *cascade08±6²6*cascade08²6î6 *cascade08î6ï6*cascade08ï6œ7 *cascade08œ77*cascade087¥7 *cascade08¥7ã7*cascade08ã7Ö8 *cascade08Ö8×8*cascade08×8Ø8 *cascade08Ø8Ù8*cascade08Ù8‹9 *cascade08‹9Ÿ9*cascade08Ÿ9 9 *cascade08 9¦9*cascade08¦9¯9 *cascade08¯9Ğ9*cascade08Ğ9Ü9 *cascade08Ü9ô9*cascade08ô9û9 *cascade08û9:*cascade08: : *cascade08 :¢:*cascade08¢:¶: *cascade08¶:·:*cascade08·:»: *cascade08»:¼:*cascade08¼:Õ: *cascade08Õ:Ö:*cascade08Ö:à: *cascade08à:ä:*cascade08ä:ğ: *cascade08ğ:õ:*cascade08õ:ö: *cascade08ö:÷:*cascade08÷:ù: *cascade08ù:ü:*cascade08ü:; *cascade08;‰;*cascade08‰;‹; *cascade08‹;;*cascade08;; *cascade08;;*cascade08;’; *cascade08’;¤;*cascade08¤;¦; *cascade08¦;§;*cascade08§;¨; *cascade08¨;«;*cascade08«;¬; *cascade08¬;»;*cascade08»;À; *cascade08À;Ã;*cascade08Ã;Ä; *cascade08Ä;È;*cascade08È;É; *cascade08É;Ê;*cascade08Ê;Ë; *cascade08Ë;Í;*cascade08Í;Ö; *cascade08Ö;Ø;*cascade08Ø;Ù; *cascade08Ù;ß;*cascade08ß;ö; *cascade08ö;ú;*cascade08ú;ÿ; *cascade08ÿ;€<*cascade08€<‚< *cascade08‚<ˆ<*cascade08ˆ<Œ< *cascade08Œ<<*cascade08<< *cascade08<<*cascade08<‘< *cascade08‘<•<*cascade08•<< *cascade08<¢<*cascade08¢<¶< *cascade08¶<·<*cascade08·<Ú< *cascade08Ú<Ş<*cascade08Ş<ß< *cascade08ß<à<*cascade08à<ä< *cascade08ä<å<*cascade08å<æ< *cascade08æ<ï<*cascade08ï<ñ< *cascade08ñ<ò<*cascade08ò<ö< *cascade08ö<ø<*cascade08ø<ú< *cascade08ú<ı<*cascade08ı<ş< *cascade08ş<=*cascade08=ƒ= *cascade08ƒ==*cascade08=§= *cascade08§=­=*cascade08­=°= *cascade08°=·=*cascade08·=¸= *cascade08¸=»=*cascade08»=½= *cascade08½=¾=*cascade08¾=¿= *cascade08¿=Ä=*cascade08Ä=Ç= *cascade08Ç=Ğ=*cascade08Ğ=Ñ= *cascade08Ñ=Ó=*cascade08Ó=×= *cascade08×=Ù=*cascade08Ù=Ú= *cascade08Ú=Ü=*cascade08Ü=İ= *cascade08İ=á=*cascade08á=ã= *cascade08ã=å=*cascade08å=æ= *cascade08æ=é=*cascade08é=ì= *cascade08ì=ï=*cascade08ï=ğ= *cascade08ğ=ò=*cascade08ò=ó= *cascade08ó=ö=*cascade08ö=ù= *cascade08ù=ÿ=*cascade08ÿ=> *cascade08>‚>*cascade08‚>ƒ> *cascade08ƒ>†>*cascade08†>ˆ> *cascade08ˆ>Š>*cascade08Š>> *cascade08>—>*cascade08—>˜> *cascade08˜>¡>*cascade08¡>¢> *cascade08¢>¤>*cascade08¤>¨> *cascade08¨>¯>*cascade08¯>°> *cascade08°>±>*cascade08±>²> *cascade08²>³>*cascade08³>´> *cascade08´>¶>*cascade08¶>·> *cascade08·>½>*cascade08½>Ä> *cascade08Ä>Æ>*cascade08Æ>È> *cascade08È>Ï>*cascade08Ï>Ú> *cascade08Ú>Û>*cascade08Û>Ü> *cascade08Ü>ß>*cascade08ß>á> *cascade08á>â>*cascade08â>ã> *cascade08ã>æ>*cascade08æ>ô> *cascade08ô>õ>*cascade08õ>ö> *cascade08ö>ù>*cascade08ù>‚? *cascade08‚?„?*cascade08„?‡? *cascade08‡?‰?*cascade08‰?Š? *cascade08Š??*cascade08? ? *cascade08 ?¡?*cascade08¡?½? *cascade08½?¾?*cascade08¾?À? *cascade08À?Á?*cascade08Á?Â? *cascade08Â?Ã?*cascade08Ã?Å? *cascade08Å?È?*cascade08È?Ô? *cascade08Ô?æ?*cascade08æ?î? *cascade08î?÷?*cascade08÷?ø? *cascade08ø?…@*cascade08…@†@ *cascade08†@ˆ@*cascade08ˆ@Š@ *cascade08Š@”@*cascade08”@–@ *cascade08–@—@*cascade08—@˜@ *cascade08˜@™@*cascade08™@Ÿ@ *cascade08Ÿ@§@*cascade08§@¨@ *cascade08¨@­@*cascade08­@¯@ *cascade08¯@°@*cascade08°@³@ *cascade08³@´@*cascade08´@µ@ *cascade08µ@·@*cascade08·@¸@ *cascade08¸@¿@*cascade08¿@À@ *cascade08À@Ç@*cascade08Ç@Ê@ *cascade08Ê@Ì@*cascade08Ì@Í@ *cascade08Í@Ô@*cascade08Ô@×@ *cascade08×@æ@*cascade08æ@ç@ *cascade08ç@í@*cascade08í@î@ *cascade08î@ø@*cascade08ø@¡A *cascade08¡A¢A*cascade08¢A¥A *cascade08¥A§A*cascade08§A»A *cascade08»A¼A*cascade08¼AÀA *cascade08ÀAÃA*cascade08ÃAÄA *cascade08ÄAÕA*cascade08ÕAÖA *cascade08ÖA×A*cascade08×AØA *cascade08ØAÚA*cascade08ÚAÛA *cascade08ÛAİA*cascade08İAßA *cascade08ßAãA*cascade08ãAçA *cascade08çAñA*cascade08ñAôA *cascade08ôAöA*cascade08öAûA *cascade08ûA€B*cascade08€B‚B *cascade08‚B‰B*cascade08‰B‘B *cascade08‘B“B*cascade08“B–B *cascade08–B—B*cascade08—B™B *cascade08™B›B*cascade08›B¡B *cascade08¡B¨B*cascade08¨B¬B *cascade08¬B¯B*cascade08¯B³B *cascade08³BÉB*cascade08ÉBËB *cascade08ËBÏB*cascade08ÏBĞB *cascade08ĞBÙB*cascade08ÙBÚB *cascade08ÚBßB*cascade08ßBáB *cascade08áBãB*cascade08ãBäB *cascade08äBëB*cascade08ëBìB *cascade08ìBïB*cascade08ïBğB *cascade08ğB„C*cascade08„CC *cascade08C“C*cascade08“CC *cascade08CC*cascade08CŸC *cascade08ŸC¤C*cascade08¤C¦C *cascade08¦C§C*cascade08§C©C *cascade08©C¯C*cascade08¯C±C *cascade08±C³C*cascade08³C´C *cascade08´C¶C*cascade08¶C·C *cascade08·C½C*cascade08½C¾C *cascade08¾CÀC*cascade08ÀCÃC *cascade08ÃCÄC*cascade08ÄCÅC *cascade08ÅCÆC*cascade08ÆCĞC *cascade08ĞCÑC*cascade08ÑCÒC *cascade08ÒCÖC*cascade08ÖCÛC *cascade08ÛCàC*cascade08àCáC *cascade08áCâC*cascade08âCäC *cascade08äCèC*cascade08èCéC *cascade08éCêC*cascade08êCğC *cascade08ğCòC*cascade08òCóC *cascade08óCöC*cascade08öC÷C *cascade08÷CˆD*cascade08ˆDŠD *cascade08ŠDD*cascade08DD *cascade08D™D*cascade08™DšD *cascade08šD D*cascade08 D¤D *cascade08¤D¥D*cascade08¥D¦D *cascade08¦DªD*cascade08ªD«D *cascade08«D®D*cascade08®D¯D *cascade08¯D±D*cascade08±D³D *cascade08³D·D*cascade08·D»D *cascade08»DÄD*cascade08ÄDÇD *cascade08ÇDÑD*cascade08ÑDÒD *cascade08ÒDÓD*cascade08ÓDÔD *cascade08ÔDÙD*cascade08ÙDÚD *cascade08ÚDÜD*cascade08ÜDŞD *cascade08ŞDçD*cascade08çDèD *cascade08èDòD*cascade08òDõD *cascade08õDöD*cascade08öD€E *cascade08€EE*cascade08E‚E *cascade08‚E‰E*cascade08‰E‹E *cascade08‹EE*cascade08E“E *cascade08“E”E*cascade08”E•E *cascade08•E˜E*cascade08˜EšE *cascade08šEE*cascade08EŸE *cascade08ŸE¡E*cascade08¡E«E *cascade08«E¬E*cascade08¬EÃE *cascade08ÃEÄE*cascade08ÄEÜE *cascade08ÜEİE*cascade08İEŞE *cascade08ŞEàE*cascade08àEáE *cascade08áE÷E*cascade08÷EùE *cascade08ùEF*cascade08FF *cascade08F”F*cascade08”F–F *cascade08–F—F*cascade08—F F *cascade08 F±F*cascade08±F¹F *cascade08¹FºF*cascade08ºF»F *cascade08»FÂF*cascade08ÂFÃF *cascade08ÃFÅF*cascade08ÅFÆF *cascade08ÆFÉF*cascade08ÉFÊF *cascade08ÊFÜF*cascade08ÜFİF *cascade08İFàF*cascade08àFáF *cascade08áFãF*cascade08ãFäF *cascade08äFåF*cascade08åFæF *cascade08æFçF*cascade08çFèF *cascade08èFêF*cascade08êFïF *cascade08ïFøF*cascade08øFùF *cascade08ùFúF*cascade08úFüF *cascade08üF‚G*cascade08‚GŠG *cascade08ŠGG*cascade08GG *cascade08GG*cascade08G“G *cascade08“G•G*cascade08•GšG *cascade08šGG*cascade08GG *cascade08G£G*cascade08£G¤G *cascade08¤G¦G*cascade08¦G§G *cascade08§G¬G*cascade08¬G­G *cascade08­G¸G*cascade08¸G¹G *cascade08¹GºG*cascade08ºG¼G *cascade08¼GÉG*cascade08ÉGÊG *cascade08ÊGŞG*cascade08ŞGßG *cascade08ßGäG*cascade08äGæG *cascade08æGñG*cascade08ñG÷G *cascade08÷G‚H*cascade08‚H„H *cascade08„H…H*cascade08…H†H *cascade08†HˆH*cascade08ˆHH *cascade08HH*cascade08HH *cascade08H•H*cascade08•H—H *cascade08—H›H*cascade08›HŸH *cascade08ŸH¢H*cascade08¢H¦H *cascade08¦H±H*cascade08±H¶H *cascade08¶H·H*cascade08·H¹H *cascade08¹H»H*cascade08»H½H *cascade08½HÁH*cascade08ÁHÂH *cascade08ÂHÅH*cascade08ÅHÈH *cascade08ÈHËH*cascade08ËHÌH *cascade08ÌHÑH*cascade08ÑHÒH *cascade08ÒHÔH*cascade08ÔHÖH *cascade08ÖHßH*cascade08ßHàH *cascade08àHáH*cascade08áHğH *cascade08ğHıH*cascade08ıHşH *cascade08şHÿH*cascade08ÿH€I *cascade08€II*cascade08I…I *cascade08…I‡I*cascade08‡I‰I *cascade08‰I™I*cascade08™IšI *cascade08šI›I*cascade08›I£I *cascade08£I¤I*cascade08¤I¥I *cascade08¥I§I*cascade08§I©I *cascade08©I«I*cascade08«I­I *cascade08­I´I*cascade08´I·I *cascade08·IÊI*cascade08ÊIŠJ *cascade08ŠJŒJ*cascade08ŒJ¨J *cascade08¨J©J*cascade08©JªJ *cascade08ªJ¬J*cascade08¬J­J *cascade08­J®J*cascade08®J¯J *cascade08¯J²J*cascade08²J´J *cascade08´J»J*cascade08»J¿J *cascade08¿JÁJ*cascade08ÁJÂJ *cascade08ÂJÃJ*cascade08ÃJÄJ *cascade08ÄJÅJ*cascade08ÅJÆJ *cascade08ÆJÇJ*cascade08ÇJÊJ *cascade08ÊJËJ*cascade08ËJÎJ *cascade08ÎJÑJ*cascade08ÑJØJ *cascade08ØJÚJ*cascade08ÚJÜJ *cascade08ÜJİJ*cascade08İJßJ *cascade08ßJâJ*cascade08âJıJ *cascade08ıJªK*cascade08ªK¯K *cascade08¯K±K*cascade08±K²K *cascade08²K³K*cascade08³K´K *cascade08´KºK*cascade08ºKİK *cascade08İKêK*cascade08êKíK *cascade08íKğK*cascade08ğKL *cascade08L‘L*cascade08‘L L *cascade08 L¡L*cascade08¡LØL *cascade08ØLÜL*cascade08ÜLßL *cascade08ßLóL*cascade08óLôL *cascade08ôLŒM*cascade08ŒMM *cascade08MM*cascade08MM *cascade08M–M*cascade08–M—M *cascade08—MÌM*cascade08ÌMÑM *cascade08ÑMÚM*cascade08ÚMŞM *cascade08ŞMñM*cascade08ñMóM *cascade08óM—N*cascade08—N¹N *cascade08¹NºN*cascade08ºNåN *cascade08åNèN*cascade08èNéN *cascade08éNòN*cascade08òNóN *cascade08óNÿN*cascade08ÿN€O *cascade08€OƒO*cascade08ƒO…O *cascade08…O‰O*cascade08‰OO *cascade08OO*cascade08OO *cascade08OO*cascade08O‘O *cascade08‘O’O*cascade08’O”O *cascade08”O›O*cascade08›O§O *cascade08§O«O*cascade08«OÑO *cascade08ÑOÖO*cascade08ÖOëO *cascade08ëOìO*cascade08ìOˆP *cascade08ˆPP*cascade08P§P *cascade08§P©P*cascade08©PºP *cascade08ºP»P*cascade08»P¼P *cascade08¼P¾P*cascade08¾P§Q *cascade08§Q·Q*cascade08·Q¹Q *cascade08¹QÈQ*cascade08ÈQÉQ *cascade08ÉQÑQ*cascade08ÑQR *cascade08RR*cascade08R“R *cascade08“R–R*cascade08–R—R *cascade08—R˜R*cascade08˜R›R *cascade08›RœR*cascade08œRR *cascade08R R*cascade08 R¡R *cascade08¡R¢R*cascade08¢R¥R *cascade08¥R¨R*cascade08¨RªR *cascade08ªR«R*cascade08«R¬R *cascade08¬R­R*cascade08­R®R *cascade08®R¯R*cascade08¯R°R *cascade08°RµR*cascade08µR¸R *cascade08¸R½R*cascade08½R¿R *cascade08¿RÆR*cascade08ÆRİR *cascade08İRéR*cascade08éRêR *cascade08êRíR*cascade08íRïR *cascade08ïRñR*cascade08ñR„S *cascade08„S…S*cascade08…SŠS *cascade08ŠSS*cascade08SS *cascade08SS*cascade08SS *cascade08S”S*cascade08”S•S *cascade08•S–S*cascade08–S—S *cascade08—S˜S*cascade08˜S™S *cascade08™SšS*cascade08šSS *cascade08S¡S*cascade08¡S¢S *cascade08¢S¤S*cascade08¤S¦S *cascade08¦SªS*cascade08ªS®S *cascade08®S³S*cascade08³SµS *cascade08µS½S*cascade08½S¾S *cascade08¾SÉS*cascade08ÉSÊS *cascade08ÊSÎS*cascade08ÎSôS *cascade08ôSõS*cascade08õSöS *cascade08öS÷S*cascade08÷SøS *cascade08øSùS*cascade08ùS®T *cascade08®T°T*cascade08°TÈT *cascade08ÈTÉT*cascade08ÉTåT *cascade08åTçT*cascade08çTÿT *cascade08ÿT€U*cascade08€UU *cascade08U®U*cascade08®UµU *cascade08µU¿U*cascade08¿UÀU *cascade08ÀUÏU*cascade08ÏUĞU *cascade08ĞUØU*cascade08ØUÚU *cascade08ÚUİU*cascade08İUŞU *cascade08ŞUßU*cascade08ßUàU *cascade08àUáU*cascade08áUãU *cascade08ãUéU*cascade08éUêU *cascade08êUïU*cascade08ïUƒV *cascade08ƒV„V*cascade08„V…V *cascade08…VŠV*cascade08ŠVV *cascade08VV*cascade08VV *cascade08V’V*cascade08’V“V *cascade08“V”V*cascade08”V•V *cascade08•VV*cascade08VV *cascade08V¢V*cascade08¢V£V *cascade08£V¬V*cascade08¬V®V *cascade08®VµV*cascade08µV¸V *cascade08¸V»V*cascade08»V¼V *cascade08¼V¾V*cascade08¾VÂV *cascade08ÂVÍV*cascade08ÍVÎV *cascade08ÎVÏV*cascade08ÏVĞV *cascade08ĞVÓV*cascade08ÓVÔV *cascade08ÔVİV*cascade08İVŞV *cascade08ŞVåV*cascade08åVëV *cascade08ëVíV*cascade08íVïV *cascade08ïVùV*cascade08ùVúV *cascade08úV„W*cascade08„W…W *cascade08…W›W*cascade08›WœW *cascade08œWW*cascade08W W *cascade08 W£W*cascade08£W¤W *cascade08¤W¥W*cascade08¥W©W *cascade08©WªW*cascade08ªW¬W *cascade08¬W­W*cascade08­W®W *cascade08®W²W*cascade08²W´W *cascade08´WÁW*cascade08ÁWÏW *cascade08ÏWÒW*cascade08ÒW™X *cascade08™XšX*cascade08šXªX *cascade08ªX®X*cascade08®XÙX *cascade08ÙXëX*cascade08ëXŒY *cascade08ŒYY*cascade08Y±Y *cascade08±Y²Y*cascade08²YìY *cascade08ìYíY*cascade08íYôY *cascade08ôYÿY*cascade08ÿY€Z *cascade08€ZŒZ*cascade08ŒZZ *cascade08Z’Z*cascade08’Z”Z *cascade08”Z™Z*cascade08™ZšZ *cascade08šZœZ*cascade08œZ Z *cascade08 Z¥Z*cascade08¥Z¦Z *cascade08¦Z¯Z*cascade08¯ZáZ *cascade08áZâZ*cascade08âZãZ *cascade08ãZäZ*cascade08äZçZ *cascade08çZêZ*cascade08êZëZ *cascade08ëZôZ*cascade08ôZõZ *cascade08õZ†[*cascade08†[ˆ[ *cascade08ˆ[Œ[*cascade08Œ[‘[ *cascade08‘[—[*cascade08—[™[ *cascade08™[[*cascade08[£[ *cascade08£[¥[*cascade08¥[¦[ *cascade08¦[§[*cascade08§[¨[ *cascade08¨[¬[*cascade08¬[¼[ *cascade08¼[¾[*cascade08¾[ã[ *cascade08ã[è[*cascade08è[é[ *cascade08é[ô[*cascade08ô[›\ *cascade08›\œ\*cascade08œ\¢\ *cascade08¢\¥\*cascade08¥\¦\ *cascade08¦\§\*cascade08§\©\ *cascade08©\­\*cascade08­\®\ *cascade08®\°\*cascade08°\·\ *cascade08·\À\*cascade08À\Á\ *cascade08Á\Ï\*cascade08Ï\Ğ\ *cascade08Ğ\Ù\*cascade08Ù\î\ *cascade08î\ó\*cascade08ó\õ\ *cascade08õ\ø\*cascade08ø\ù\ *cascade08ù\û\*cascade08û\ÿ\ *cascade08ÿ\€]*cascade08€]‚] *cascade08‚]ƒ]*cascade08ƒ]Ÿ] *cascade08Ÿ]¡]*cascade08¡]¢] *cascade08¢]¤]*cascade08¤]´] *cascade08´]¶]*cascade08¶]Ì] *cascade08Ì]Í]*cascade08Í]Ò] *cascade08Ò]ä]*cascade08ä]„^ *cascade08„^…^*cascade08…^å^ *cascade08å^æ^*cascade08æ^‡_ *cascade082Cfile:///d:/erandRunning-front/pages/delivery/profile/evaluation.vue