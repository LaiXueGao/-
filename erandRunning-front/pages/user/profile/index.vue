<template>
	<view class="container">
		<!-- 骑手模式视图 -->
		<delivery-profile v-if="currentRole === 'delivery'" ref="deliveryProfile" @roleChanged="handleRoleChange"></delivery-profile>
		
		<!-- 用户模式视图 -->
		<user-profile v-else ref="userProfile"></user-profile>

		<!-- 智能体入口 -->
		<ai-agent v-if="currentRole === 'user'"></ai-agent>
	</view>
</template>

<script>
	import DeliveryProfile from '@/components/delivery-profile/delivery-profile.vue';
	import UserProfile from '@/components/user-profile/user-profile.vue';

	export default {
		components: {
			DeliveryProfile,
			UserProfile
		},
		data() {
			return {
				currentRole: 'user'
			}
		},
		onLoad() {
			this.checkRole();
		},
		onShow() {
			this.checkRole();
			// 触发子组件的刷新逻辑
			this.$nextTick(() => {
				const activeComp = this.currentRole === 'delivery' ? this.$refs.deliveryProfile : this.$refs.userProfile;
				if (activeComp && activeComp.loadData) {
					activeComp.loadData();
				}
			});
		},
		methods: {
			checkRole() {
				const role = uni.getStorageSync('currentRole') || 'user';
				if (this.currentRole !== role) {
					this.currentRole = role;
				}
			},
			handleRoleChange(newRole) {
				this.currentRole = newRole;
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #F8F9FB;
	}
</style>