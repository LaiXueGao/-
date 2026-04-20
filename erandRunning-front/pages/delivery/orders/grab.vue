<template>
	<view class="container">
		<!-- 自定义导航栏 -->
		<view class="nav-bar" :style="{paddingTop: (statusBarHeight + 15) + 'px'}">
			<view class="nav-content">
				<text class="back-icon" @click="goBack">⬅️</text>
				<text class="nav-title">抢单大厅</text>
				<view class="nav-right"></view>
			</view>
		</view>

		<!-- 订单列表组件 -->
		<view class="list-wrapper">
			<delivery-order-list ref="orderList" status="1"></delivery-order-list>
		</view>
	</view>
</template>

<script>
	import DeliveryOrderList from '@/components/delivery-order-list/delivery-order-list.vue';

	export default {
		components: {
			DeliveryOrderList
		},
		data() {
			return {
				statusBarHeight: 0
			}
		},
		onLoad() {
			this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight;
		},
		onShow() {
			this.$nextTick(() => {
				if (this.$refs.orderList) {
					if (this.$refs.orderList.onShow) {
						this.$refs.orderList.onShow();
					} else {
						this.$refs.orderList.refreshList();
					}
				}
			});
		},
		methods: {
			goBack() {
				uni.navigateBack();
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #F8F9FB;
		display: flex;
		flex-direction: column;
	}

	.nav-bar {
		background-color: #FFFFFF;
		position: sticky;
		top: 0;
		z-index: 100;
	}

	.nav-content {
		height: 44px;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 0 15px;
	}

	.back-icon {
		font-size: 20px;
		width: 40px;
	}

	.nav-title {
		font-size: 18px;
		font-weight: bold;
		color: #333;
	}

	.nav-right {
		width: 40px;
	}

	.list-wrapper {
		flex: 1;
	}
</style>
