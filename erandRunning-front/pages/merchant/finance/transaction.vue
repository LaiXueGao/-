<template>
  <view class="transaction-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="交易记录"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
    <view class="container">
      <!-- 月份选择和筛选 -->
      <view class="filter-section">
        <view class="month-filter">
          <picker mode="date" fields="month" :value="currentMonth" @change="onMonthChange">
            <view class="month-picker">
              <text class="month-text">{{ currentMonthText }}</text>
              <uni-icons type="down" size="14" color="#999"></uni-icons>
            </view>
          </picker>
        </view>
        
        <view class="type-filter">
          <scroll-view scroll-x class="type-scroll">
            <view class="type-list">
              <view 
                class="type-item" 
                :class="{ active: currentType === item.value }"
                v-for="(item, index) in typeList" 
                :key="index"
                @click="selectType(item.value)"
              >
                <text class="type-text">{{ item.label }}</text>
              </view>
            </view>
          </scroll-view>
        </view>
      </view>
      
      <!-- 收支统计 -->
      <view class="statistics-section">
        <view class="statistics-item income">
          <view class="statistics-icon">
            <uni-icons type="up" size="20" color="#52C41A"></uni-icons>
          </view>
          <view class="statistics-info">
            <text class="statistics-value">¥{{ statisticsData.income }}</text>
            <text class="statistics-label">收入</text>
          </view>
        </view>
        <view class="statistics-item expense">
          <view class="statistics-icon">
            <uni-icons type="down" size="20" color="#FF4D4F"></uni-icons>
          </view>
          <view class="statistics-info">
            <text class="statistics-value">¥{{ statisticsData.expense }}</text>
            <text class="statistics-label">支出</text>
          </view>
        </view>
      </view>
      
      <!-- 交易列表 -->
      <view class="transaction-list">
        <view class="transaction-group" v-for="(group, groupIndex) in transactionGroups" :key="groupIndex">
          <view class="group-header">
            <text class="group-date">{{ group.date }}</text>
            <text class="group-summary">收入¥{{ group.income }} 支出¥{{ group.expense }}</text>
          </view>
          
          <view class="transaction-item" v-for="(item, index) in group.transactions" :key="index" @click="goToTransactionDetail(item.id)">
            <view class="transaction-icon" :class="item.type">
              <uni-icons :type="getTransactionIcon(item.type, item.category)" size="20" color="#fff"></uni-icons>
            </view>
            <view class="transaction-info">
              <text class="transaction-title">{{ item.title }}</text>
              <text class="transaction-desc">{{ item.desc }}</text>
              <text class="transaction-time">{{ item.time }}</text>
            </view>
            <view class="transaction-amount" :class="item.type">
              <text class="amount-text">{{ item.type === 'income' ? '+' : '-' }}¥{{ item.amount }}</text>
            </view>
          </view>
        </view>
        
        <!-- 空状态 -->
        <view class="empty-state" v-if="transactionGroups.length === 0">
          <image src="/static/images/empty-transaction.png" mode="aspectFit"></image>
          <text class="empty-text">暂无交易记录</text>
        </view>
      </view>
      
      <!-- 加载更多 -->
      <view class="load-more" v-if="hasMore && transactionGroups.length > 0">
        <uni-load-more :status="loadMoreStatus" />
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 当前月份
      currentMonth: '',
      
      // 当前类型
      currentType: 'all',
      
      // 类型列表
      typeList: [
        { label: '全部', value: 'all' },
        { label: '收入', value: 'income' },
        { label: '支出', value: 'expense' },
        { label: '订单收入', value: 'order_income' },
        { label: '提现', value: 'withdraw' },
        { label: '充值', value: 'recharge' },
        { label: '退款', value: 'refund' },
        { label: '手续费', value: 'fee' }
      ],
      
      // 收支统计数据
      statisticsData: {
        income: '8,560.00',
        expense: '2,880.00'
      },
      
      // 交易记录分组
      transactionGroups: [],
      
      // 分页参数
      page: 1,
      pageSize: 10,
      hasMore: true,
      loadMoreStatus: 'more'
    }
  },
  
  computed: {
    // 当前月份文本
    currentMonthText() {
      if (!this.currentMonth) return '本月';
      
      const date = new Date(this.currentMonth);
      const year = date.getFullYear();
      const month = date.getMonth() + 1;
      
      // 如果是当前月份，显示"本月"
      const now = new Date();
      if (year === now.getFullYear() && month === now.getMonth() + 1) {
        return '本月';
      }
      
      return `${year}年${month}月`;
    }
  },
  
  onLoad() {
    // 设置当前月份
    const now = new Date();
    this.currentMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
    
    // 加载交易记录
    this.loadTransactionData(true);
  },
  
  onPullDownRefresh() {
    this.page = 1;
    this.hasMore = true;
    this.loadTransactionData(true);
  },
  
  onReachBottom() {
    if (this.hasMore && this.loadMoreStatus !== 'loading') {
      this.loadMoreStatus = 'loading';
      this.page++;
      this.loadTransactionData(false);
    }
  },
  
  methods: {
    // 月份变化
    onMonthChange(e) {
      this.currentMonth = e.detail.value;
      this.page = 1;
      this.hasMore = true;
      this.loadTransactionData(true);
    },
    
    // 选择类型
    selectType(type) {
      this.currentType = type;
      this.page = 1;
      this.hasMore = true;
      this.loadTransactionData(true);
    },
    
    // 加载交易记录
    loadTransactionData(refresh = false) {
      if (refresh) {
        uni.showLoading({
          title: '加载中...'
        });
      }
      
      // 模拟API请求
      setTimeout(() => {
        // 生成模拟数据
        const mockData = this.generateMockData();
        
        if (refresh) {
          this.transactionGroups = mockData.groups;
          this.statisticsData = mockData.statistics;
        } else {
          this.transactionGroups = [...this.transactionGroups, ...mockData.groups];
        }
        
        // 判断是否还有更多数据
        this.hasMore = this.page < 3;
        this.loadMoreStatus = this.hasMore ? 'more' : 'noMore';
        
        if (refresh) {
          uni.hideLoading();
          uni.stopPullDownRefresh();
        }
      }, 800);
    },
    
    // 生成模拟数据
    generateMockData() {
      // 根据筛选条件生成不同的数据
      const groups = [];
      let totalIncome = 0;
      let totalExpense = 0;
      
      // 生成最近几天的数据
      const today = new Date();
      for (let i = 0; i < 5; i++) {
        const date = new Date(today);
        date.setDate(today.getDate() - i);
        
        const dateStr = `${date.getMonth() + 1}月${date.getDate()}日`;
        const transactions = [];
        let dayIncome = 0;
        let dayExpense = 0;
        
        // 每天生成3-5条交易记录
        const transactionCount = Math.floor(Math.random() * 3) + 3;
        
        for (let j = 0; j < transactionCount; j++) {
          const hour = Math.floor(Math.random() * 14) + 8; // 8-22点
          const minute = Math.floor(Math.random() * 60);
          const timeStr = `${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}`;
          
          // 随机生成交易类型
          const typeOptions = [
            { type: 'income', category: 'order', title: '订单收入', desc: '订单号：ORD202306150001' },
            { type: 'expense', category: 'withdraw', title: '提现', desc: '提现到银行卡' },
            { type: 'income', category: 'recharge', title: '充值', desc: '账户充值' },
            { type: 'expense', category: 'fee', title: '平台服务费', desc: '订单服务费' },
            { type: 'expense', category: 'refund', title: '退款', desc: '订单退款' }
          ];
          
          const transactionOption = typeOptions[Math.floor(Math.random() * typeOptions.length)];
          
          // 根据筛选条件决定是否包含此交易
          if (this.currentType !== 'all') {
            if (this.currentType === 'income' && transactionOption.type !== 'income') continue;
            if (this.currentType === 'expense' && transactionOption.type !== 'expense') continue;
            if (this.currentType === 'order_income' && (transactionOption.type !== 'income' || transactionOption.category !== 'order')) continue;
            if (this.currentType === 'withdraw' && transactionOption.category !== 'withdraw') continue;
            if (this.currentType === 'recharge' && transactionOption.category !== 'recharge') continue;
            if (this.currentType === 'refund' && transactionOption.category !== 'refund') continue;
            if (this.currentType === 'fee' && transactionOption.category !== 'fee') continue;
          }
          
          const amount = (Math.random() * 500 + 10).toFixed(2);
          
          transactions.push({
            id: `transaction_${i}_${j}`,
            type: transactionOption.type,
            category: transactionOption.category,
            title: transactionOption.title,
            desc: transactionOption.desc,
            time: timeStr,
            amount: amount
          });
          
          if (transactionOption.type === 'income') {
            dayIncome += parseFloat(amount);
            totalIncome += parseFloat(amount);
          } else {
            dayExpense += parseFloat(amount);
            totalExpense += parseFloat(amount);
          }
        }
        
        // 如果当天有交易记录，添加到分组
        if (transactions.length > 0) {
          groups.push({
            date: dateStr,
            income: dayIncome.toFixed(2),
            expense: dayExpense.toFixed(2),
            transactions: transactions
          });
        }
      }
      
      return {
        groups: groups,
        statistics: {
          income: totalIncome.toFixed(2),
          expense: totalExpense.toFixed(2)
        }
      };
    },
    
    // 获取交易图标
    getTransactionIcon(type, category) {
      if (type === 'income') {
        if (category === 'order') return 'wallet';
        if (category === 'recharge') return 'plus';
        return 'up';
      } else {
        if (category === 'withdraw') return 'wallet';
        if (category === 'fee') return 'minus';
        if (category === 'refund') return 'undo';
        return 'down';
      }
    },
    
    // 跳转到交易详情
    goToTransactionDetail(id) {
      uni.navigateTo({
        url: `/pages/merchant/finance/transaction-detail?id=${id}`
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.transaction-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 筛选区域
  .filter-section {
    background-color: #fff;
    padding: 15px;
    margin-bottom: 10px;
    
    .month-filter {
      margin-bottom: 15px;
      
      .month-picker {
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 8px 15px;
        background-color: #f5f5f5;
        border-radius: 20px;
        width: 120px;
        margin: 0 auto;
        
        .month-text {
          font-size: 14px;
          color: #333;
          margin-right: 5px;
        }
      }
    }
    
    .type-filter {
      .type-scroll {
        white-space: nowrap;
        
        .type-list {
          display: flex;
          
          .type-item {
            flex-shrink: 0;
            padding: 8px 15px;
            margin-right: 10px;
            background-color: #f5f5f5;
            border-radius: 20px;
            
            &.active {
              background-color: #FF9900;
              
              .type-text {
                color: #fff;
              }
            }
            
            .type-text {
              font-size: 14px;
              color: #333;
            }
          }
        }
      }
    }
  }
  
  // 收支统计
  .statistics-section {
    display: flex;
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .statistics-item {
      flex: 1;
      display: flex;
      align-items: center;
      padding: 15px;
      
      .statistics-icon {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 10px;
      }
      
      &.income .statistics-icon {
        background-color: rgba(82, 196, 26, 0.1);
      }
      
      &.expense .statistics-icon {
        background-color: rgba(255, 77, 79, 0.1);
      }
      
      .statistics-info {
        .statistics-value {
          display: block;
          font-size: 16px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .statistics-label {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
  
  // 交易列表
  .transaction-list {
    margin: 0 10px;
    
    .transaction-group {
      margin-bottom: 15px;
      
      .group-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 10px 15px;
        background-color: #fff;
        border-radius: 10px 10px 0 0;
        border-bottom: 1px solid #f0f0f0;
        
        .group-date {
          font-size: 14px;
          color: #333;
          font-weight: bold;
        }
        
        .group-summary {
          font-size: 12px;
          color: #999;
        }
      }
      
      .transaction-item {
        display: flex;
        align-items: center;
        padding: 15px;
        background-color: #fff;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
          border-radius: 0 0 10px 10px;
        }
        
        .transaction-icon {
          width: 40px;
          height: 40px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 15px;
          
          &.income {
            background-color: #52C41A;
          }
          
          &.expense {
            background-color: #FF4D4F;
          }
        }
        
        .transaction-info {
          flex: 1;
          
          .transaction-title {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 5px;
          }
          
          .transaction-desc {
            display: block;
            font-size: 12px;
            color: #666;
            margin-bottom: 5px;
          }
          
          .transaction-time {
            font-size: 12px;
            color: #999;
          }
        }
        
        .transaction-amount {
          .amount-text {
            font-size: 16px;
            font-weight: bold;
          }
          
          &.income .amount-text {
            color: #52C41A;
          }
          
          &.expense .amount-text {
            color: #FF4D4F;
          }
        }
      }
    }
    
    // 空状态
    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 60px 0;
      background-color: #fff;
      border-radius: 10px;
      
      image {
        width: 120px;
        height: 120px;
        margin-bottom: 20px;
      }
      
      .empty-text {
        font-size: 14px;
        color: #999;
      }
    }
  }
  
  // 加载更多
  .load-more {
    padding: 15px 0;
  }
}
</style>