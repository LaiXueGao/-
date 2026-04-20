�<template>
	<view class="container">
		<view class="notice-detail" v-if="detail">
			<view class="detail-header">
				<text class="detail-title">{{ detail.title }}</text>
				<view class="detail-meta">
					<text class="detail-type" :class="detail.type">{{ getTypeText(detail.type) }}</text>
					<text class="detail-time">{{ detail.time }}</text>
				</view>
			</view>
			<view class="detail-content">
				<rich-text :nodes="detail.content"></rich-text>
			</view>
		</view>
		<view v-else class="loading-state">
			<text>加载中...</text>
		</view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				id: null,
				detail: null
			}
		},
		onLoad(options) {
			if (options.id) {
				this.id = options.id
				this.loadDetail(this.id)
			}
		},
		methods: {
			loadDetail(id) {
				deliveryApi.getNoticeDetail(id).then(res => {
					this.detail = res
				}).catch(err => {
					uni.showToast({ title: '加载失败', icon: 'none' })
					setTimeout(() => uni.navigateBack(), 1500)
				})
			},
			getTypeText(type) {
				const map = {
					system: '系统通知',
					reward: '奖励通知',
					penalty: '处罚通知'
				}
				return map[type] || '通知'
			}
		}
	}
</script>

<style scoped>
	.container {
		padding: 20px;
		background-color: #FFFFFF;
		min-height: 100vh;
	}

	.detail-header {
		margin-bottom: 20px;
		border-bottom: 1px solid #EEEEEE;
		padding-bottom: 15px;
	}

	.detail-title {
		font-size: 20px;
		font-weight: bold;
		color: #333;
		margin-bottom: 10px;
		display: block;
	}

	.detail-meta {
		display: flex;
		justify-content: space-between;
		align-items: center;
		font-size: 13px;
		color: #999;
	}
	
	.detail-type {
		padding: 2px 6px;
		border-radius: 4px;
		background-color: #F5F5F5;
	}
	
	.detail-type.system { color: #1976D2; background-color: #E3F2FD; }
	.detail-type.reward { color: #388E3C; background-color: #E8F5E9; }
	.detail-type.penalty { color: #D32F2F; background-color: #FFEBEE; }

	.detail-content {
		font-size: 15px;
		line-height: 1.6;
		color: #333;
	}
	
	.loading-state {
		text-align: center;
		padding-top: 100px;
		color: #999;
	}
</style>
�*cascade082?file:///d:/erandRunning-front/pages/delivery/notices/detail.vue