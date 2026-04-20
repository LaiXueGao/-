<template>
  <view class="finance-index">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="财务管理"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
    <view class="container">
      <!-- 账户余额卡片 -->
      <view class="balance-card">
        <view class="balance-header">
          <text class="balance-title">账户余额</text>
          <view class="balance-actions">
            <view class="action-btn" @click="goToWithdraw">
              <uni-icons type="wallet" size="16" color="#FF9900"></uni-icons>
              <text class="action-text">提现</text>
            </view>
            <view class="action-btn" @click="goToRecharge">
              <uni-icons type="plus" size="16" color="#FF9900"></uni-icons>
              <text class="action-text">充值</text>
            </view>
          </view>
        </view>
        <view class="balance-amount">
          <text class="currency">¥</text>
          <text class="amount">{{ balanceData.availableAmount }}</text>
        </view>
        <view class="balance-details">
          <view class="detail-item">
            <text class="detail-label">冻结金额</text>
            <text class="detail-value">¥{{ balanceData.frozenAmount }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">累计收入</text>
            <text class="detail-value">¥{{ balanceData.totalIncome }}</text>
          </view>
        </view>
      </view>
      
      <!-- 收支统计 -->
      <view class="statistics-card">
        <view class="card-header">
          <text class="card-title">本月收支</text>
          <picker mode="date" fields="month" :value="currentMonth" @change="onMonthChange">
            <view class="month-picker">
              <text class="month-text">{{ currentMonthText }}</text>
              <uni-icons type="down" size="14" color="#999"></uni-icons>
            </view>
          </picker>
        </view>
        <view class="statistics-content">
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
      </view>
      
      <!-- 快捷入口 -->
      <view class="quick-entry">
        <view class="entry-item" @click="goToTransaction">
          <view class="entry-icon transaction">
            <uni-icons type="list" size="24" color="#FF9900"></uni-icons>
          </view>
          <text class="entry-text">交易记录</text>
        </view>
        <view class="entry-item" @click="goToWithdrawRecord">
          <view class="entry-icon withdraw">
            <uni-icons type="wallet" size="24" color="#FF9900"></uni-icons>
          </view>
          <text class="entry-text">提现记录</text>
        </view>
        <view class="entry-item" @click="goToRechargeRecord">
          <view class="entry-icon recharge">
            <uni-icons type="plus" size="24" color="#FF9900"></uni-icons>
          </view>
          <text class="entry-text">充值记录</text>
        </view>
        <view class="entry-item" @click="goToBill">
          <view class="entry-icon bill">
            <uni-icons type="document" size="24" color="#FF9900"></uni-icons>
          </view>
          <text class="entry-text">账单管理</text>
        </view>
      </view>
      
      <!-- 最近交易 -->
      <view class="recent-transaction">
        <view class="section-header">
          <text class="section-title">最近交易</text>
          <view class="more-btn" @click="goToTransaction">
            <text class="more-text">查看全部</text>
            <uni-icons type="right" size="14" color="#999"></uni-icons>
          </view>
        </view>
        <view class="transaction-list">
          <view class="transaction-item" v-for="(item, index) in transactionList" :key="index" @click="goToTransactionDetail(item.id)">
            <view class="transaction-icon" :class="item.type">
              <uni-icons :type="getTransactionIcon(item.type)" size="20" color="#fff"></uni-icons>
            </view>
            <view class="transaction-info">
              <text class="transaction-title">{{ item.title }}</text>
              <text class="transaction-time">{{ item.time }}</text>
            </view>
            <view class="transaction-amount" :class="item.type">
              <text class="amount-text">{{ item.type === 'income' ? '+' : '-' }}¥{{ item.amount }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 账户余额数据
      balanceData: {
        availableAmount: '5,680.50',
        frozenAmount: '320.00',
        totalIncome: '25,680.50'
      },
      
      // 当前月份
      currentMonth: '',
      
      // 收支统计数据
      statisticsData: {
        income: '8,560.00',
        expense: '2,880.00'
      },
      
      // 最近交易列表
      transactionList: [
        {
          id: '1',
          type: 'income',
          title: '订单收入',
          time: '2023-06-15 14:30:25',
          amount: '68.50'
        },
        {
          id: '2',
          type: 'expense',
          title: '提现手续费',
          time: '2023-06-15 10:15:30',
          amount: '2.00'
        },
        {
          id: '3',
          type: 'income',
          title: '订单收入',
          time: '2023-06-14 18:45:12',
          amount: '125.00'
        },
        {
          id: '4',
          type: 'expense',
          title: '平台服务费',
          time: '2023-06-14 16:20:45',
          amount: '5.00'
        },
        {
          id: '5',
          type: 'income',
          title: '订单收入',
          time: '2023-06-13 12:30:18',
          amount: '45.80'
        }
      ]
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
    
    // 加载财务数据
    this.loadFinanceData();
  },
  
  onShow() {
    // 每次显示页面时刷新数据
    this.loadFinanceData();
  },
  
  methods: {
    // 加载财务数据
    loadFinanceData() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 更新余额数据
        this.balanceData = {
          availableAmount: '5,680.50',
          frozenAmount: '320.00',
          totalIncome: '25,680.50'
        };
        
        // 更新收支统计
        this.statisticsData = {
          income: '8,560.00',
          expense: '2,880.00'
        };
        
        // 更新交易记录
        this.transactionList = [
          {
            id: '1',
            type: 'income',
            title: '订单收入',
            time: '2023-06-15 14:30:25',
            amount: '68.50'
          },
          {
            id: '2',
            type: 'expense',
            title: '提现手续费',
            time: '2023-06-15 10:15:30',
            amount: '2.00'
          },
          {
            id: '3',
            type: 'income',
            title: '订单收入',
            time: '2023-06-14 18:45:12',
            amount: '125.00'
          },
          {
            id: '4',
            type: 'expense',
            title: '平台服务费',
            time: '2023-06-14 16:20:45',
            amount: '5.00'
          },
          {
            id: '5',
            type: 'income',
            title: '订单收入',
            time: '2023-06-13 12:30:18',
            amount: '45.80'
          }
        ];
        
        uni.hideLoading();
      }, 800);
    },
    
    // 月份变化
    onMonthChange(e) {
      this.currentMonth = e.detail.value;
      this.loadStatisticsData();
    },
    
    // 加载统计数据
    loadStatisticsData() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 根据月份更新统计数据
        this.statisticsData = {
          income: '8,560.00',
          expense: '2,880.00'
        };
        
        uni.hideLoading();
      }, 500);
    },
    
    // 获取交易图标
    getTransactionIcon(type) {
      if (type === 'income') return 'up';
      if (type === 'expense') return 'down';
      return 'help';
    },
    
    // 跳转到提现页面
    goToWithdraw() {
      uni.navigateTo({
        url: '/pages/merchant/finance/withdraw'
      });
    },
    
    // 跳转到充值页面
    goToRecharge() {
      uni.navigateTo({
        url: '/pages/merchant/finance/recharge'
      });
    },
    
    // 跳转到交易记录页面
    goToTransaction() {
      uni.navigateTo({
        url: '/pages/merchant/finance/transaction'
      });
    },
    
    // 跳转到提现记录页面
    goToWithdrawRecord() {
      uni.navigateTo({
        url: '/pages/merchant/finance/withdraw-record'
      });
    },
    
    // 跳转到充值记录页面
    goToRechargeRecord() {
      uni.navigateTo({
        url: '/pages/merchant/finance/recharge-record'
      });
    },
    
    // 跳转到账单管理页面
    goToBill() {
      uni.navigateTo({
        url: '/pages/merchant/finance/bill'
      });
    },
    
    // 跳转到交易详情页面
    goToTransactionDetail(id) {
      uni.navigateTo({
        url: `/pages/merchant/finance/transaction-detail?id=${id}`
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.finance-index {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 账户余额卡片
  .balance-card {
    margin: 10px;
    padding: 20px;
    background: linear-gradient(135deg, #FF9900, #FFB366);
    border-radius: 10px;
    color: #fff;
    
    .balance-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 15px;
      
      .balance-title {
        font-size: 16px;
        opacity: 0.9;
      }
      
      .balance-actions {
        display: flex;
        
        .action-btn {
          display: flex;
          align-items: center;
          padding: 6px 12px;
          background-color: rgba(255, 255, 255, 0.2);
          border-radius: 20px;
          margin-left: 10px;
          
          &:first-child {
            margin-left: 0;
          }
          
          .action-text {
            font-size: 12px;
            margin-left: 4px;
          }
        }
      }
    }
    
    .balance-amount {
      display: flex;
      align-items: baseline;
      margin-bottom: 15px;
      
      .currency {
        font-size: 20px;
        margin-right: 5px;
      }
      
      .amount {
        font-size: 32px;
        font-weight: bold;
      }
    }
    
    .balance-details {
      display: flex;
      
      .detail-item {
        flex: 1;
        
        .detail-label {
          display: block;
          font-size: 12px;
          opacity: 0.8;
          margin-bottom: 5px;
        }
        
        .detail-value {
          font-size: 16px;
          font-weight: bold;
        }
      }
    }
  }
  
  // 收支统计卡片
  .statistics-card {
    margin: 10px;
    padding: 15px;
    background-color: #fff;
    border-radius: 10px;
    
    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 15px;
      
      .card-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .month-picker {
        display: flex;
        align-items: center;
        
        .month-text {
          font-size: 14px;
          color: #666;
          margin-right: 5px;
        }
      }
    }
    
    .statistics-content {
      display: flex;
      
      .statistics-item {
        flex: 1;
        display: flex;
        align-items: center;
        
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
            font-size: 18px;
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
  }
  
  // 快捷入口
  .quick-entry {
    display: flex;
    margin: 10px;
    background-color: #fff;
    border-radius: 10px;
    padding: 15px 0;
    
    .entry-item {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .entry-icon {
        width: 50px;
        height: 50px;
        border-radius: 50%;
        background-color: rgba(255, 153, 0, 0.1);
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 8px;
      }
      
      .entry-text {
        font-size: 12px;
        color: #666;
      }
    }
  }
  
  // 最近交易
  .recent-transaction {
    margin: 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .more-btn {
        display: flex;
        align-items: center;
        
        .more-text {
          font-size: 14px;
          color: #999;
          margin-right: 5px;
        }
      }
    }
    
    .transaction-list {
      .transaction-item {
        display: flex;
        align-items: center;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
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
  }
}
</style>