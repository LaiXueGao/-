<template>
	<view class="container">
		<!-- 顶部统计卡片 -->
		<view class="stats-card">
			<view class="stats-header">
				<view class="header-left">
					<text class="total-label">本月总收入</text>
					<view class="month-selector">
						<picker mode="date" fields="month" :value="selectedMonth" @change="onMonthChange">
							<view class="picker-wrap">
								<text>{{ selectedMonth }}</text>
								<text class="picker-arrow">▼</text>
							</view>
						</picker>
					</view>
				</view>
				<text class="total-amount">¥{{ monthIncome }}</text>
			</view>

			<!-- 图表切换 -->
			<view class="chart-tabs">
				<view 
					class="chart-tab" 
					:class="{ active: chartType === 'trend' }"
					@click="chartType = 'trend'"
				>
					收入趋势
				</view>
				<view 
					class="chart-tab" 
					:class="{ active: chartType === 'composition' }"
					@click="chartType = 'composition'"
				>
					收入构成
				</view>
			</view>

			<!-- 趋势图 (柱状图) -->
			<view v-if="chartType === 'trend'" class="chart-box trend-chart">
				<scroll-view class="chart-scroll" scroll-x show-scrollbar="false" :scroll-left="99999">
					<view class="bar-chart" :style="{ width: Math.max(dailyStats.length * 40, 300) + 'px' }">
						<view 
							v-for="(item, index) in dailyStats" 
							:key="index"
							class="bar-item"
						>
							<view class="bar-track">
								<!-- 即使是 0 也显示一点点高度 -->
								<view 
									class="bar-fill" 
									:style="{ height: (Number(item.amount) > 0 ? (Number(item.amount) / maxDailyAmount * 100) : 5) + '%' }"
								>
									<text class="bar-value" v-if="Number(item.amount) > 0">¥{{ item.amount }}</text>
									<text class="bar-value" v-else>0</text>
								</view>
							</view>
							<text class="bar-label">{{ item.date }}日</text>
						</view>
					</view>
				</scroll-view>
			</view>

			<!-- 构成图 (环形图) -->
			<view v-else class="chart-box composition-chart">
				<view class="donut-wrap">
					<view class="donut-chart" :style="donutStyle"></view>
					<view class="donut-center">
						<text class="center-label">总计</text>
						<text class="center-value">¥{{ monthIncome }}</text>
					</view>
				</view>
				<view class="legend-list">
					<view v-for="(item, index) in incomeTypes" :key="index" class="legend-item">
						<view class="legend-color" :style="{ background: item.color }"></view>
						<text class="legend-name">{{ item.name }}</text>
						<text class="legend-percent">{{ item.percent }}%</text>
						<text class="legend-amount">¥{{ item.amount }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 筛选器 -->
		<view class="filter-section">
			<scroll-view class="filter-scroll" scroll-x show-scrollbar="false">
				<view 
					v-for="(item, index) in filterTypes" 
					:key="index"
					class="filter-pill"
					:class="{'active': currentFilter === item.value}"
					@click="switchFilter(item.value)"
				>
					{{ item.label }}
				</view>
			</scroll-view>
		</view>

		<!-- 收入列表 -->
		<scroll-view class="list-container" scroll-y show-scrollbar="false" @scrolltolower="loadMore">
			<view v-if="incomeList.length > 0" class="income-list">
				<view 
					v-for="(item, index) in incomeList" 
					:key="index"
					class="income-item"
				>
					<view class="item-icon" :class="'type-' + item.type">
						{{ getTypeIcon(item.type) }}
					</view>
					<view class="item-content">
						<view class="item-row">
							<text class="item-title">{{ item.typeName }}</text>
							<text 
								class="item-amount" 
								:class="item.amount > 0 ? 'income' : 'expense'"
							>
								{{ item.amount > 0 ? '+' : '' }}{{ item.amount }}
							</text>
						</view>
						<view class="item-row sub-info">
							<text class="item-time">{{ item.time }}</text>
							<text class="item-balance" v-if="item.orderNo">单号: {{ item.orderNo }}</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view v-else class="empty-state">
				<text class="empty-emoji">💸</text>
				<text class="empty-text">暂无收支记录</text>
			</view>

			<!-- 加载更多 -->
			<view v-if="incomeList.length > 0" class="loading-status">
				<text>{{ hasMore ? '加载中...' : '没有更多了' }}</text>
			</view>
			
			<view class="safe-area-placeholder"></view>
		</scroll-view>
	</view>
</template>

<script>
	import deliveryApi from '@/api/delivery.js'

	export default {
		data() {
			return {
				selectedMonth: '',
				monthIncome: '0.00',
				chartType: 'trend',
				dailyStats: [],
				incomeTypes: [],
				currentFilter: 'all',
				filterTypes: [
					{ label: '全部', value: 'all' },
					{ label: '订单', value: 'order' },
					{ label: '奖励', value: 'bonus' },
					{ label: '提现', value: 'withdraw' }
				],
				incomeList: [],
				page: 1,
				pageSize: 10,
				hasMore: true,
				loading: false
			}
		},
		
		computed: {
			maxDailyAmount() {
				if (!this.dailyStats || this.dailyStats.length === 0) return 100;
				const amounts = this.dailyStats.map(d => Number(d.amount) || 0);
				// 设置一个底数（如 50），防止小金额直接占满整条高度，看起来更美观
				const max = Math.max(...amounts);
				return Math.max(max * 1.2, 50);
			},
			donutStyle() {
				if (!this.incomeTypes || this.incomeTypes.length === 0) return { background: '#eee' };
				let start = 0;
				const segments = this.incomeTypes.map(item => {
					const end = start + item.percent;
					const segment = `${item.color} ${start}% ${end}%`;
					start = end;
					return segment;
				});
				return { background: `conic-gradient(${segments.join(', ')})` };
			}
		},
		
		onLoad() {
			this.setCurrentMonth();
			this.loadOverview();
			this.loadIncomeList();
		},
		
		methods: {
			setCurrentMonth() {
				const now = new Date();
				this.selectedMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
			},
			onMonthChange(e) {
				this.selectedMonth = e.detail.value;
				this.resetList();
				this.loadOverview();
			},
			switchFilter(value) {
				this.currentFilter = value;
				this.resetList();
			},
			resetList() {
				this.page = 1;
				this.incomeList = [];
				this.hasMore = true;
				this.loadIncomeList();
			},
			loadOverview() {
				deliveryApi.getIncomeOverview({ month: this.selectedMonth }).then(res => {
					this.monthIncome = res.monthIncome || '0.00';
					this.dailyStats = res.dailyStats || [];
					this.incomeTypes = res.incomeTypes || [];
					console.log('Daily Stats Received:', this.dailyStats);
				});
			},
			loadIncomeList() {
				if (this.loading) return;
				this.loading = true;
				uni.showLoading({ title: '加载中...' });
				
				deliveryApi.getIncomeList({
					page: this.page,
					pageSize: this.pageSize,
					month: this.selectedMonth,
					type: this.currentFilter === 'all' ? null : this.currentFilter
				}).then(res => {
					uni.hideLoading();
					this.loading = false;
					const list = res.list || [];
					const mappedList = list.map(item => ({
						id: item.id,
						type: item.type,
						typeName: item.title || item.typeName,
						time: item.time || item.createTime,
						amount: item.amount,
						orderNo: item.orderNo || ''
					}));
					if (this.page === 1) this.incomeList = mappedList;
					else this.incomeList = [...this.incomeList, ...mappedList];
					this.hasMore = list.length >= this.pageSize;
				}).catch(() => {
					uni.hideLoading();
					this.loading = false;
				});
			},
			loadMore() {
				if (!this.hasMore || this.loading) return;
				this.page++;
				this.loadIncomeList();
			},
			getTypeIcon(type) {
				const icons = { 'order': '📦', 'bonus': '🎁', 'withdraw': '💸' };
				return icons[type] || '💰';
			}
		}
	}
</script>

<style scoped>
	.container { min-height: 100vh; background: #F5F7FA; display: flex; flex-direction: column; }
	.stats-card { margin: 16px; padding: 20px; background: #FFF; border-radius: 24px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); }
	.stats-header { margin-bottom: 20px; }
	.header-left { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
	.total-label { font-size: 14px; color: #999; }
	.picker-wrap { font-size: 14px; color: #666; background: #F5F7FA; padding: 4px 12px; border-radius: 12px; display: flex; align-items: center; gap: 4px; }
	.total-amount { font-size: 32px; font-weight: 700; color: #333; }
	.chart-tabs { display: flex; background: #F5F7FA; padding: 4px; border-radius: 12px; margin-bottom: 20px; }
	.chart-tab { flex: 1; text-align: center; padding: 8px; font-size: 13px; color: #666; border-radius: 10px; }
	.chart-tab.active { background: #FFF; color: #FF6B35; font-weight: 600; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
	.chart-scroll { width: 100%; white-space: nowrap; }
	.bar-chart { display: flex; justify-content: space-around; align-items: flex-end; height: 180px; padding-top: 30px; padding-bottom: 10px; }
	.bar-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8px; }
	.bar-track { width: 12px; height: 140px; background: #F5F7FA; border-radius: 6px; position: relative; display: flex; align-items: flex-end; }
	.bar-fill { width: 100%; background: linear-gradient(180deg, #FF6B35 0%, #FF8C5A 100%); border-radius: 6px; position: relative; transition: height 0.6s; }
	.bar-value { position: absolute; top: -20px; left: 50%; transform: translateX(-50%); font-size: 10px; color: #FF6B35; white-space: nowrap; }
	.bar-label { font-size: 11px; color: #999; }
	.composition-chart { display: flex; align-items: center; gap: 20px; }
	.donut-wrap { position: relative; width: 120px; height: 120px; }
	.donut-chart { width: 100%; height: 100%; border-radius: 50%; }
	.donut-center { position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); width: 80px; height: 80px; background: #FFF; border-radius: 50%; display: flex; flex-direction: column; align-items: center; justify-content: center; }
	.center-value { font-size: 14px; font-weight: 700; color: #333; }
	.legend-list { flex: 1; }
	.legend-item { display: flex; align-items: center; margin-bottom: 12px; }
	.legend-color { width: 8px; height: 8px; border-radius: 50%; margin-right: 8px; }
	.legend-name { flex: 1; font-size: 12px; color: #666; }
	.legend-percent { font-size: 12px; color: #999; margin-right: 8px; }
	.legend-amount { font-size: 12px; font-weight: 600; color: #333; }
	.filter-section { padding: 0 16px 16px; }
	.filter-scroll { white-space: nowrap; }
	.filter-pill { display: inline-block; padding: 6px 16px; margin-right: 10px; background: #FFF; border-radius: 20px; font-size: 13px; color: #666; border: 1px solid transparent; }
	.filter-pill.active { background: #FFF5F0; color: #FF6B35; border-color: #FF6B35; font-weight: 500; }
	.list-container { flex: 1; background: #FFF; border-radius: 24px 24px 0 0; padding: 20px 24px 0; box-shadow: 0 -4px 16px rgba(0,0,0,0.02); box-sizing: border-box; }
	.income-item { display: flex; align-items: center; padding: 16px 0; border-bottom: 1px solid #F5F7FA; }
	.item-icon { width: 40px; height: 40px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 20px; margin-right: 12px; }
	.item-icon.type-order { background: #FFF5F0; }
	.item-icon.type-bonus { background: #FFF9C4; }
	.item-icon.type-withdraw { background: #E3F2FD; }
	.item-content { flex: 1; min-width: 0; }
	.item-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
	.item-title { font-size: 15px; color: #333; font-weight: 500; flex: 1; margin-right: 12px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
	.item-amount { font-size: 16px; font-weight: 700; flex-shrink: 0; text-align: right; margin-left: 10px; min-width: 60px; }
	.item-amount.income { color: #FF6B35; }
	.item-amount.expense { color: #333; }
	.item-time { font-size: 12px; color: #999; }
	.item-balance { font-size: 12px; color: #999; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-left: 10px; text-align: right; }
	.empty-state { padding: 40px 0; text-align: center; }
	.empty-emoji { font-size: 48px; margin-bottom: 12px; display: block; }
	.empty-text { font-size: 14px; color: #999; }
	.loading-status { text-align: center; padding: 20px 0; color: #999; font-size: 12px; }
	.safe-area-placeholder { height: calc(40px + constant(safe-area-inset-bottom)); height: calc(40px + env(safe-area-inset-bottom)); width: 100%; }
</style>