<script>
	import chatApi from '@/api/chat.js'

	export default {
		onLaunch: function() {
			console.log('App Launch')
			this.updateBadge(); // 启动时检查
		},
		onShow: function() {
			console.log('App Show')
			this.startBadgeTimer();
		},
		onHide: function() {
			console.log('App Hide')
			this.stopBadgeTimer();
		},
		methods: {
			startBadgeTimer() {
				this.stopBadgeTimer();
				this.updateBadge();
				this.badgeTimer = setInterval(() => {
					this.updateBadge();
				}, 10000); // 10秒检查一次
			},
			stopBadgeTimer() {
				if (this.badgeTimer) {
					clearInterval(this.badgeTimer);
					this.badgeTimer = null;
				}
			},
			updateBadge() {
				const userInfo = uni.getStorageSync('userInfo');
				if (!userInfo || !userInfo.id) return;
				
				chatApi.getUnreadCount(userInfo.id).then(count => {
					try {
						if (count > 0) {
							uni.setTabBarBadge({
								index: 2,
								text: count > 99 ? '99+' : String(count),
								fail: (err) => {}
							});
						} else {
							uni.removeTabBarBadge({ 
								index: 2,
								fail: (err) => {}
							});
						}
					} catch (e) {}
				}).catch(err => {});
			}
		}
	}
</script>

<style>
	/* 每个页面公共css */
	page {
		background-color: #F5F5F5;
		font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
	}
	
	/* 重置样式 */
	view, text, image {
		box-sizing: border-box;
	}
</style>
