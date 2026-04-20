<template>
	<view class="container">
		<!-- 列表区域 -->
		<scroll-view 
			class="list-container" 
			scroll-y 
			@scrolltolower="loadMore"
			enable-back-to-top
		>
			<view v-if="loading && list.length === 0" class="loading-state">
				<text>数据加载中...</text>
			</view>
			
			<view v-else-if="list.length > 0" class="notice-list">
				<view 
					class="notice-item" 
					v-for="(item, index) in list" 
					:key="index"
					@click="goToDetail(item.id)"
				>
					<view class="notice-header">
						<view class="notice-tag" :class="item.type">
							{{ getTypeText(item.type) }}
						</view>
						<text class="notice-time">{{ item.time }}</text>
					</view>
					<view class="notice-body">
						<text class="notice-title">{{ item.title }}</text>
						<view class="notice-dot" v-if="!item.read"></view>
					</view>
				</view>
			</view>
			
			<!-- 空状态 -->
			<view v-else class="empty-state">
				<uni-icons type="info" size="50" color="#ccc"></uni-icons>
				<text class="empty-text">后台暂无公告发布</text>
			</view>
			
			<view v-if="list.length > 0" class="load-more">
				<text>{{ hasMore ? '加载中...' : '没有更多了' }}</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				page: 1,
				pageSize: 10,
				list: [],
				hasMore: true,
				loading: false
			}
		},
		onLoad() {
			this.loadData()
		},
		methods: {
			loadData() {
				if (this.loading || (!this.hasMore && this.page > 1)) return
				
				this.loading = true
				const params = {
					page: this.page,
					pageSize: this.pageSize
				}
				
				deliveryApi.getNoticeList(params).then(res => {
					const newList = (res && res.list) || (Array.isArray(res) ? res : [])
					if (this.page === 1) {
						this.list = newList
					} else {
						this.list = [...this.list, ...newList]
					}
					
					this.hasMore = newList.length >= this.pageSize
					this.loading = false
				}).catch(err => {
					this.loading = false
					uni.showToast({ title: '加载失败', icon: 'none' })
				})
			},
			loadMore() {
				if (this.hasMore) {
					this.page++
					this.loadData()
				}
			},
			goToDetail(id) {
				uni.navigateTo({
					url: `/pages/delivery/notices/detail?id=${id}`
				})
			},
			getTypeText(type) {
				const map = {
					system: '系统',
					reward: '奖励',
					penalty: '处罚'
				}
				return map[type] || '通知'
			}
		}
	}
</script>

<style scoped>
	.container {
		display: flex;
		flex-direction: column;
		height: 100vh;
		background-color: #F8F8F8;
	}
	
	.list-container {
		flex: 1;
		padding: 10px;
		box-sizing: border-box;
	}
	
	.notice-item {
		background-color: #FFFFFF;
		border-radius: 8px;
		padding: 15px;
		margin-bottom: 10px;
		position: relative;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.05);
	}
	
	.notice-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 8px;
	}
	
	.notice-tag {
		font-size: 12px;
		padding: 2px 6px;
		border-radius: 4px;
	}
	
	.notice-tag.system {
		background-color: #E3F2FD;
		color: #1976D2;
	}
	
	.notice-tag.reward {
		background-color: #E8F5E9;
		color: #388E3C;
	}
	
	.notice-tag.penalty {
		background-color: #FFEBEE;
		color: #D32F2F;
	}
	
	.notice-time {
		font-size: 12px;
		color: #999;
	}
	
	.notice-body {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	
	.notice-title {
		font-size: 15px;
		color: #333;
		font-weight: 500;
		flex: 1;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}
	
	.notice-dot {
		width: 8px;
		height: 8px;
		background-color: #FF3B30;
		border-radius: 50%;
		margin-left: 8px;
	}
	
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding-top: 100px;
	}
	
	.empty-text {
		margin-top: 10px;
		font-size: 14px;
		color: #999;
	}
	
	.load-more {
		text-align: center;
		padding: 10px;
		color: #999;
		font-size: 12px;
	}
	
	.loading-state {
		text-align: center;
		padding: 20px;
		color: #999;
	}
</style>
