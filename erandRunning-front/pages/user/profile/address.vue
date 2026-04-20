<template>
	<view class="container">
		<!-- 地址列表 -->
		<view class="address-list" v-if="addressList.length > 0">
			<view 
				class="address-item" 
				v-for="(item, index) in addressList" 
				:key="index"
			>
				<view class="address-content" @click="selectAddress(item)">
					<view class="address-header">
						<text class="contact-name">{{item.name}}</text>
						<text class="contact-phone">{{item.phone}}</text>
						<view class="default-tag" v-if="item.isDefault">默认</view>
					</view>
					<view class="address-detail">
						<text class="address-text">{{item.province}}{{item.city}}{{item.district}}{{item.detail}}</text>
					</view>
				</view>
				<view class="address-actions">
					<view class="action-item" @click="setDefault(index)">
						<text class="action-icon" :class="{'selected': item.isDefault}">✓</text>
						<text class="action-text">默认地址</text>
					</view>
					<view class="action-item" @click="editAddress(index)">
						<text class="action-icon">✏️</text>
						<text class="action-text">编辑</text>
					</view>
					<view class="action-item" @click="deleteAddress(index)">
						<text class="action-icon">🗑️</text>
						<text class="action-text">删除</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view class="empty-state" v-else>
			<text class="empty-icon">📍</text>
			<text class="empty-text">暂无收货地址</text>
			<text class="empty-desc">添加收货地址，方便快速下单</text>
		</view>

		<!-- 添加地址按钮 -->
		<view class="add-btn-wrapper">
			<button class="add-btn" @click="addAddress">+ 添加新地址</button>
		</view>
	</view>
</template>

<script>
	import addressApi from '@/api/address.js'

	export default {
		data() {
			return {
				addressList: [],
				selectMode: false, // 是否为选择地址模式
				fromOrder: false // 是否来自订单页面
			}
		},
		onLoad(options) {
			if (options.select) {
				this.selectMode = true;
			}
			if (options.fromOrder) {
				this.fromOrder = true;
			}
		},
		onShow() {
			this.loadAddressList();
		},
		methods: {
			loadAddressList() {
				uni.showLoading({ title: '加载中...' });
				addressApi.getList().then(res => {
					uni.hideLoading();
					// Map API fields to UI
					if (Array.isArray(res)) {
						this.addressList = res.map(item => ({
							id: item.id,
							name: item.contactName,
							phone: item.contactPhone,
							// Display logic adjustment based on available fields
							province: '', 
							city: '', 
							district: '', 
							detail: item.detailAddress,
							fullRegion: item.addressName, 
							isDefault: item.isDefault === 1
						}));
					}
				}).catch(err => {
					uni.hideLoading();
					console.error(err);
				});
			},
			selectAddress(address) {
				if (this.selectMode) {
					// 选择地址模式，返回选中的地址
					const selected = {
						id: address.id,
						name: address.name,
						phone: address.phone,
						detail: address.detail,
						fullRegion: address.fullRegion
					};

					// 触发全局事件
					uni.$emit('selectAddress', selected);
					
					uni.navigateBack();
				}
			},
			setDefault(index) {
				const item = this.addressList[index];
				// 如果已经是默认地址，则不做处理
				if (item.isDefault) return;
				
				uni.showLoading({ title: '设置中...' });
				
				const payload = {
					id: item.id,
					isDefault: 1
				};
				
				addressApi.update(payload).then(() => {
					uni.hideLoading();
					uni.showToast({ title: '设置成功', icon: 'success' });
					this.loadAddressList(); // Reload to reflect changes
				}).catch(err => {
					uni.hideLoading();
				});
			},
			editAddress(index) {
				const address = this.addressList[index];
				uni.navigateTo({
					url: `/pages/user/profile/address-edit?mode=edit&id=${address.id}`
				});
			},
			deleteAddress(index) {
				const item = this.addressList[index];
				uni.showModal({
					title: '提示',
					content: '确定要删除该地址吗？',
					success: (res) => {
						if (res.confirm) {
							uni.showLoading({ title: '删除中...' });
							addressApi.delete(item.id).then(() => {
								uni.hideLoading();
								this.addressList.splice(index, 1);
								uni.showToast({ title: '删除成功', icon: 'success' });
							}).catch(err => {
								uni.hideLoading();
							});
						}
					}
				});
			},
			addAddress() {
				uni.navigateTo({
					url: '/pages/user/profile/address-edit?mode=add'
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F5F5F5;
		min-height: 100vh;
		padding-bottom: 80px;
	}

	/* 地址列表 */
	.address-list {
		padding: 0 15px;
	}

	.address-item {
		background-color: #FFFFFF;
		border-radius: 8px;
		margin-bottom: 10px;
		padding: 15px;
	}

	.address-content {
		padding-bottom: 15px;
		border-bottom: 1px solid #F0F0F0;
	}

	.address-header {
		display: flex;
		align-items: center;
		margin-bottom: 8px;
	}

	.contact-name {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
		margin-right: 10px;
	}

	.contact-phone {
		font-size: 14px;
		color: #666666;
		margin-right: 10px;
	}

	.default-tag {
		background-color: #FFF9F5;
		color: #FF6B35;
		font-size: 12px;
		padding: 2px 6px;
		border-radius: 10px;
	}

	.address-detail {
		padding-left: 5px;
	}

	.address-text {
		font-size: 14px;
		color: #333333;
		line-height: 1.5;
	}

	.address-actions {
		display: flex;
		justify-content: space-around;
		padding-top: 10px;
	}

	.action-item {
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.action-icon {
		font-size: 18px;
		margin-bottom: 5px;
	}

	.action-icon.selected {
		color: #FF6B35;
	}

	.action-text {
		font-size: 12px;
		color: #666666;
	}

	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 80px 0;
	}

	.empty-icon {
		font-size: 48px;
		margin-bottom: 15px;
	}

	.empty-text {
		font-size: 16px;
		color: #333333;
		margin-bottom: 8px;
	}

	.empty-desc {
		font-size: 14px;
		color: #999999;
	}

	/* 添加地址按钮 */
	.add-btn-wrapper {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: #FFFFFF;
		padding: 15px;
		box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
	}

	.add-btn {
		width: 100%;
		height: 44px;
		line-height: 44px;
		text-align: center;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 16px;
		border-radius: 22px;
		border: none;
	}
</style>