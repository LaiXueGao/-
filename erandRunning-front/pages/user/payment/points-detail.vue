<template>
	<view class="container">
		<!-- 筛选标签 -->
		<view class="filter-tabs">
			<view 
				class="filter-tab" 
				:class="{'active': currentFilter === 'all'}" 
				@click="switchFilter('all')"
			>
				全部
			</view>
			<view 
				class="filter-tab" 
				:class="{'active': currentFilter === 'earn'}" 
				@click="switchFilter('earn')"
			>
				获得
			</view>
			<view 
				class="filter-tab" 
				:class="{'active': currentFilter === 'use'}" 
				@click="switchFilter('use')"
			>
				使用
			</view>
		</view>

		<!-- 时间筛选 -->
		<view class="date-filter">
			<view class="date-picker" @click="showDatePicker">
				<text class="date-text">{{dateRangeText}}</text>
				<text class="date-icon">▼</text>
			</view>
		</view>

		<!-- 积分明细列表 -->
		<view class="points-list">
			<view 
				class="points-item" 
				v-for="(item, index) in filteredPointsList" 
				:key="index"
			>
				<view class="points-left">
					<view class="points-icon">{{item.icon}}</view>
					<view class="points-info">
						<text class="points-title">{{item.title}}</text>
						<text class="points-desc">{{item.desc}}</text>
						<text class="points-time">{{item.time}}</text>
					</view>
				</view>
				<view class="points-right" :class="{'earn': item.type === 'earn', 'use': item.type === 'use'}">
					<text class="points-value">{{item.type === 'earn' ? '+' : '-'}}{{item.points}}</text>
					<text class="points-balance">余额: {{item.balance}}</text>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view class="empty-state" v-if="filteredPointsList.length === 0">
			<text class="empty-icon">📋</text>
			<text class="empty-text">暂无积分记录</text>
		</view>

		<!-- 加载更多 -->
		<view class="load-more" v-if="hasMore && filteredPointsList.length > 0">
			<text class="load-more-text">{{loading ? '加载中...' : '上拉加载更多'}}</text>
		</view>

		<!-- 没有更多 -->
		<view class="no-more" v-if="!hasMore && filteredPointsList.length > 0">
			<text class="no-more-text">没有更多数据了</text>
		</view>

		<!-- 日期选择弹窗 -->
		<view class="date-picker-modal" v-if="showDateModal" @click="hideDatePicker">
			<view class="date-picker-content" @click.stop>
				<view class="date-picker-header">
					<text class="date-picker-title">选择时间范围</text>
					<text class="date-picker-close" @click="hideDatePicker">×</text>
				</view>
				<view class="date-picker-options">
					<view 
						class="date-option" 
						v-for="(option, index) in dateOptions" 
						:key="index"
						:class="{'selected': selectedDateOption === index}"
						@click="selectDateOption(index)"
					>
						{{option.text}}
					</view>
				</view>
				<view class="date-picker-actions">
					<button class="date-picker-btn" @click="confirmDateRange">确定</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import pointsApi from '@/api/points.js'

	export default {
		data() {
			return {
				currentFilter: 'all',
				showDateModal: false,
				selectedDateOption: 0,
				dateRangeText: '最近30天',
				loading: false,
				hasMore: true,
				dateOptions: [
					{ text: '最近7天', value: 7 },
					{ text: '最近30天', value: 30 },
					{ text: '最近3个月', value: 90 },
					{ text: '全部', value: 0 }
				],
				pointsList: []
			}
		},
		computed: {
			filteredPointsList() {
				let list = [...this.pointsList];
				
				// 按类型筛选
				if (this.currentFilter === 'earn') {
					list = list.filter(item => item.type === 'earn');
				} else if (this.currentFilter === 'use') {
					list = list.filter(item => item.type === 'use');
				}
				
				// 按时间筛选
				const selectedOption = this.dateOptions[this.selectedDateOption];
				if (selectedOption.value > 0) {
					const now = new Date();
					const daysAgo = new Date(now.getTime() - selectedOption.value * 24 * 60 * 60 * 1000);
					list = list.filter(item => item.timestamp >= daysAgo.getTime());
				}
				
				// 按时间倒序排列
				list.sort((a, b) => b.timestamp - a.timestamp);
				
				return list;
			}
		},
		onLoad() {
			this.fetchDetails();
		},
		onShow() {
			this.fetchDetails();
		},
		onReachBottom() {
			// 如果有分页API则在这里调用加载更多
			// 目前后端接口一次性返回全部数据
		},
		methods: {
			async fetchDetails() {
				if (this.loading) return;
				this.loading = true;
				try {
					const data = await pointsApi.getLogs();
					this.pointsList = data.map(item => {
						const isEarn = item.changePoints > 0;
						return {
							id: item.id,
							type: isEarn ? 'earn' : 'use',
							icon: this.getIconByType(item.type, isEarn),
							title: item.description || (isEarn ? '积分获取' : '积分消耗'),
							desc: item.relatedId ? `详情ID: ${item.relatedId}` : '',
							points: Math.abs(item.changePoints),
							balance: item.afterPoints,
							time: this.formatTime(item.createdAt),
							timestamp: new Date(item.createdAt).getTime()
						};
					});
					this.hasMore = false; // 目前一次性返回，不分页
				} catch (e) {
					console.error('获取积分明细失败', e);
				} finally {
					this.loading = false;
				}
			},
			getIconByType(type, isEarn) {
				if (type === 2) return '🎫'; // 兑换
				if (type === 1) return '🛒'; // 获得
				return isEarn ? '⭐' : '💰';
			},
			formatTime(timeStr) {
				if (!timeStr) return '';
				const date = new Date(timeStr);
				const y = date.getFullYear();
				const m = String(date.getMonth() + 1).padStart(2, '0');
				const d = String(date.getDate()).padStart(2, '0');
				const hh = String(date.getHours()).padStart(2, '0');
				const mm = String(date.getMinutes()).padStart(2, '0');
				return `${y}-${m}-${d} ${hh}:${mm}`;
			},
			switchFilter(filter) {
				this.currentFilter = filter;
			},
			showDatePicker() {
				this.showDateModal = true;
			},
			hideDatePicker() {
				this.showDateModal = false;
			},
			selectDateOption(index) {
				this.selectedDateOption = index;
			},
			confirmDateRange() {
				this.dateRangeText = this.dateOptions[this.selectedDateOption].text;
				this.hideDatePicker();
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F5F5F5;
		min-height: 100vh;
	}

	/* 筛选标签 */
	.filter-tabs {
		display: flex;
		background-color: #FFFFFF;
		padding: 0 15px;
		position: sticky;
		top: 0;
		z-index: 10;
	}

	.filter-tab {
		flex: 1;
		text-align: center;
		padding: 15px 0;
		font-size: 14px;
		color: #666666;
		position: relative;
	}

	.filter-tab.active {
		color: #FF6B35;
		font-weight: 500;
	}

	.filter-tab.active::after {
		content: '';
		position: absolute;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 40px;
		height: 3px;
		background-color: #FF6B35;
		border-radius: 3px;
	}

	/* 时间筛选 */
	.date-filter {
		background-color: #FFFFFF;
		padding: 10px 15px;
		border-bottom: 1px solid #F0F0F0;
	}

	.date-picker {
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 8px 15px;
		background-color: #F5F5F5;
		border-radius: 20px;
		width: fit-content;
		margin: 0 auto;
	}

	.date-text {
		font-size: 13px;
		color: #333333;
		margin-right: 5px;
	}

	.date-icon {
		font-size: 12px;
		color: #999999;
	}

	/* 积分明细列表 */
	.points-list {
		padding: 0 15px;
	}

	.points-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 15px 0;
		background-color: #FFFFFF;
		margin-bottom: 10px;
		border-radius: 8px;
		padding: 15px;
	}

	.points-left {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.points-icon {
		width: 40px;
		height: 40px;
		background-color: #FFF9F5;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 20px;
		margin-right: 12px;
	}

	.points-info {
		flex: 1;
	}

	.points-title {
		display: block;
		font-size: 14px;
		color: #333333;
		margin-bottom: 4px;
	}

	.points-desc {
		display: block;
		font-size: 12px;
		color: #999999;
		margin-bottom: 4px;
	}

	.points-time {
		display: block;
		font-size: 11px;
		color: #CCCCCC;
	}

	.points-right {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
	}

	.points-value {
		font-size: 16px;
		font-weight: 600;
		margin-bottom: 4px;
	}

	.points-right.earn .points-value {
		color: #34C759;
	}

	.points-right.use .points-value {
		color: #FF3B30;
	}

	.points-balance {
		font-size: 12px;
		color: #999999;
	}

	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 60px 0;
	}

	.empty-icon {
		font-size: 48px;
		margin-bottom: 15px;
	}

	.empty-text {
		font-size: 14px;
		color: #999999;
	}

	/* 加载更多 */
	.load-more, .no-more {
		text-align: center;
		padding: 15px 0;
	}

	.load-more-text, .no-more-text {
		font-size: 13px;
		color: #999999;
	}

	/* 日期选择弹窗 */
	.date-picker-modal {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 100;
	}

	.date-picker-content {
		width: 80%;
		background-color: #FFFFFF;
		border-radius: 12px;
		overflow: hidden;
	}

	.date-picker-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 15px;
		border-bottom: 1px solid #F0F0F0;
	}

	.date-picker-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	.date-picker-close {
		font-size: 20px;
		color: #999999;
	}

	.date-picker-options {
		padding: 15px 0;
	}

	.date-option {
		padding: 12px 15px;
		font-size: 14px;
		color: #333333;
	}

	.date-option.selected {
		background-color: #FFF9F5;
		color: #FF6B35;
		font-weight: 500;
	}

	.date-picker-actions {
		padding: 15px;
		border-top: 1px solid #F0F0F0;
	}

	.date-picker-btn {
		width: 100%;
		height: 40px;
		line-height: 40px;
		text-align: center;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 15px;
		border-radius: 20px;
		border: none;
	}
</style>