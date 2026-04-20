<template>
  <view class="withdraw-record-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="提现记录"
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
        
        <view class="status-filter">
          <scroll-view scroll-x class="status-scroll">
            <view class="status-list">
              <view 
                class="status-item" 
                :class="{ active: currentStatus === item.value }"
                v-for="(item, index) in statusList" 
                :key="index"
                @click="selectStatus(item.value)"
              >
                <text class="status-text">{{ item.label }}</text>
              </view>
            </view>
          </scroll-view>
        </view>
      </view>
      
      <!-- 统计数据 -->
      <view class="statistics-section">
        <view class="statistics-item">
          <text class="statistics-label">本月提现</text>
          <text class="statistics-value">¥{{ statisticsData.monthlyAmount }}</text>
        </view>
        <view class="statistics-item">
          <text class="statistics-label">累计提现</text>
          <text class="statistics-value">¥{{ statisticsData.totalAmount }}</text>
        </view>
      </view>
      
      <!-- 提现记录列表 -->
      <view class="withdraw-list">
        <view 
          class="withdraw-item" 
          v-for="(item, index) in withdrawList" 
          :key="index"
          @click="goToWithdrawDetail(item.id)"
        >
          <view class="withdraw-header">
            <view class="withdraw-info">
              <text class="withdraw-amount">¥{{ item.amount }}</text>
              <text class="withdraw-time">{{ item.time }}</text>
            </view>
            <view class="withdraw-status" :class="item.status">
              <text class="status-text">{{ getStatusText(item.status) }}</text>
            </view>
          </view>
          
          <view class="withdraw-details">
            <view class="detail-row">
              <text class="detail-label">提现方式</text>
              <text class="detail-value">{{ item.method }}</text>
            </view>
            <view class="detail-row">
              <text class="detail-label">提现账户</text>
              <text class="detail-value">{{ item.account }}</text>
            </view>
            <view class="detail-row">
              <text class="detail-label">手续费</text>
              <text class="detail-value">¥{{ item.fee }}</text>
            </view>
            <view class="detail-row">
              <text class="detail-label">实际到账</text>
              <text class="detail-value">¥{{ item.actualAmount }}</text>
            </view>
          </view>
          
          <view class="withdraw-actions" v-if="item.status === 'pending'">
            <button class="action-btn cancel" @click.stop="cancelWithdraw(item.id)">取消提现</button>
          </view>
        </view>
        
        <!-- 空状态 -->
        <view class="empty-state" v-if="withdrawList.length === 0">
          <image src="/static/images/empty-withdraw.png" mode="aspectFit"></image>
          <text class="empty-text">暂无提现记录</text>
        </view>
      </view>
      
      <!-- 加载更多 -->
      <view class="load-more" v-if="hasMore && withdrawList.length > 0">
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
      
      // 当前状态
      currentStatus: 'all',
      
      // 状态列表
      statusList: [
        { label: '全部', value: 'all' },
        { label: '处理中', value: 'pending' },
        { label: '已完成', value: 'completed' },
        { label: '已取消', value: 'cancelled' },
        { label: '失败', value: 'failed' }
      ],
      
      // 统计数据
      statisticsData: {
        monthlyAmount: '3,200.00',
        totalAmount: '15,680.50'
      },
      
      // 提现记录列表
      withdrawList: [],
      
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
    
    // 加载提现记录
    this.loadWithdrawData(true);
  },
  
  onPullDownRefresh() {
    this.page = 1;
    this.hasMore = true;
    this.loadWithdrawData(true);
  },
  
  onReachBottom() {
    if (this.hasMore && this.loadMoreStatus !== 'loading') {
      this.loadMoreStatus = 'loading';
      this.page++;
      this.loadWithdrawData(false);
    }
  },
  
  methods: {
    // 月份变化
    onMonthChange(e) {
      this.currentMonth = e.detail.value;
      this.page = 1;
      this.hasMore = true;
      this.loadWithdrawData(true);
    },
    
    // 选择状态
    selectStatus(status) {
      this.currentStatus = status;
      this.page = 1;
      this.hasMore = true;
      this.loadWithdrawData(true);
    },
    
    // 加载提现记录
    loadWithdrawData(refresh = false) {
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
          this.withdrawList = mockData.list;
          this.statisticsData = mockData.statistics;
        } else {
          this.withdrawList = [...this.withdrawList, ...mockData.list];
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
      const list = [];
      let monthlyAmount = 0;
      
      // 生成模拟数据
      for (let i = 0; i < 10; i++) {
        const date = new Date();
        date.setDate(date.getDate() - i * 3);
        
        const year = date.getFullYear();
        const month = date.getMonth() + 1;
        const day = date.getDate();
        const hour = Math.floor(Math.random() * 14) + 8; // 8-22点
        const minute = Math.floor(Math.random() * 60);
        
        const dateStr = `${year}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}`;
        const timeStr = `${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}`;
        const fullTimeStr = `${dateStr} ${timeStr}`;
        
        // 随机生成状态
        const statusOptions = ['pending', 'completed', 'cancelled', 'failed'];
        const status = statusOptions[Math.floor(Math.random() * statusOptions.length)];
        
        // 根据筛选条件决定是否包含此记录
        if (this.currentStatus !== 'all' && this.currentStatus !== status) {
          continue;
        }
        
        // 随机生成提现方式
        const methodOptions = ['银行卡', '支付宝', '微信'];
        const method = methodOptions[Math.floor(Math.random() * methodOptions.length)];
        
        // 生成账户信息
        let account = '';
        if (method === '银行卡') {
          const bankOptions = ['中国工商银行', '中国建设银行', '中国农业银行', '中国银行'];
          const bank = bankOptions[Math.floor(Math.random() * bankOptions.length)];
          const lastFour = Math.floor(Math.random() * 10000).toString().padStart(4, '0');
          account = `${bank} 尾号${lastFour}`;
        } else if (method === '支付宝') {
          const phone = `138****${Math.floor(Math.random() * 10000).toString().padStart(4, '0')}`;
          account = `支付宝 ${phone}`;
        } else {
          const phone = `139****${Math.floor(Math.random() * 10000).toString().padStart(4, '0')}`;
          account = `微信 ${phone}`;
        }
        
        // 生成金额
        const amount = (Math.random() * 2000 + 100).toFixed(2);
        const fee = (parseFloat(amount) * 0.001).toFixed(2);
        const actualAmount = (parseFloat(amount) - parseFloat(fee)).toFixed(2);
        
        // 累计本月提现金额
        if (date.getMonth() + 1 === new Date().getMonth() + 1 && status === 'completed') {
          monthlyAmount += parseFloat(actualAmount);
        }
        
        list.push({
          id: `withdraw_${i}`,
          amount: amount,
          time: fullTimeStr,
          status: status,
          method: method,
          account: account,
          fee: fee,
          actualAmount: actualAmount
        });
      }
      
      // 计算累计提现金额
      let totalAmount = 0;
      list.forEach(item => {
        if (item.status === 'completed') {
          totalAmount += parseFloat(item.actualAmount);
        }
      });
      
      return {
        list: list,
        statistics: {
          monthlyAmount: monthlyAmount.toFixed(2),
          totalAmount: totalAmount.toFixed(2)
        }
      };
    },
    
    // 获取状态文本
    getStatusText(status) {
      const statusMap = {
        'pending': '处理中',
        'completed': '已完成',
        'cancelled': '已取消',
        'failed': '失败'
      };
      
      return statusMap[status] || '未知';
    },
    
    // 跳转到提现详情
    goToWithdrawDetail(id) {
      uni.navigateTo({
        url: `/pages/merchant/finance/withdraw-detail?id=${id}`
      });
    },
    
    // 取消提现
    cancelWithdraw(id) {
      uni.showModal({
        title: '确认取消',
        content: '确定要取消这笔提现申请吗？',
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '处理中...'
            });
            
            setTimeout(() => {
              // 更新列表中对应项的状态
              const item = this.withdrawList.find(item => item.id === id);
              if (item) {
                item.status = 'cancelled';
              }
              
              uni.hideLoading();
              uni.showToast({
                title: '已取消提现',
                icon: 'success'
              });
            }, 1000);
          }
        }
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.withdraw-record-page {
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
    
    .status-filter {
      .status-scroll {
        white-space: nowrap;
        
        .status-list {
          display: flex;
          
          .status-item {
            flex-shrink: 0;
            padding: 8px 15px;
            margin-right: 10px;
            background-color: #f5f5f5;
            border-radius: 20px;
            
            &.active {
              background-color: #FF9900;
              
              .status-text {
                color: #fff;
              }
            }
            
            .status-text {
              font-size: 14px;
              color: #333;
            }
          }
        }
      }
    }
  }
  
  // 统计数据
  .statistics-section {
    display: flex;
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .statistics-item {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 15px;
      
      &:first-child {
        border-right: 1px solid #f0f0f0;
      }
      
      .statistics-label {
        font-size: 12px;
        color: #999;
        margin-bottom: 5px;
      }
      
      .statistics-value {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
  }
  
  // 提现记录列表
  .withdraw-list {
    margin: 0 10px;
    
    .withdraw-item {
      background-color: #fff;
      border-radius: 10px;
      margin-bottom: 10px;
      overflow: hidden;
      
      .withdraw-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        .withdraw-info {
          .withdraw-amount {
            display: block;
            font-size: 18px;
            font-weight: bold;
            color: #333;
            margin-bottom: 5px;
          }
          
          .withdraw-time {
            font-size: 12px;
            color: #999;
          }
        }
        
        .withdraw-status {
          padding: 4px 10px;
          border-radius: 12px;
          
          &.pending {
            background-color: rgba(255, 153, 0, 0.1);
            
            .status-text {
              color: #FF9900;
            }
          }
          
          &.completed {
            background-color: rgba(82, 196, 26, 0.1);
            
            .status-text {
              color: #52C41A;
            }
          }
          
          &.cancelled {
            background-color: rgba(153, 153, 153, 0.1);
            
            .status-text {
              color: #999;
            }
          }
          
          &.failed {
            background-color: rgba(255, 77, 79, 0.1);
            
            .status-text {
              color: #FF4D4F;
            }
          }
          
          .status-text {
            font-size: 12px;
          }
        }
      }
      
      .withdraw-details {
        padding: 15px;
        
        .detail-row {
          display: flex;
          align-items: center;
          margin-bottom: 10px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .detail-label {
            width: 80px;
            font-size: 14px;
            color: #999;
          }
          
          .detail-value {
            flex: 1;
            font-size: 14px;
            color: #333;
            text-align: right;
          }
        }
      }
      
      .withdraw-actions {
        display: flex;
        justify-content: flex-end;
        padding: 0 15px 15px;
        
        .action-btn {
          padding: 6px 15px;
          font-size: 14px;
          border-radius: 20px;
          border: none;
          
          &.cancel {
            background-color: #f5f5f5;
            color: #666;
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