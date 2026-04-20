<template>
  <view class="withdraw-record-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="提现记录"
    />
    
    <!-- 筛选标签 -->
    <view class="filter-tabs">
      <view
        class="tab-item"
        v-for="(tab, index) in filterTabs"
        :key="index"
        :class="{ active: currentTab === index }"
        @click="switchTab(index)"
      >
        {{ tab.name }}
      </view>
    </view>
    
    <!-- 提现记录列表 -->
    <view class="record-list" v-if="recordList.length > 0">
      <view
        class="record-item"
        v-for="(record, index) in recordList"
        :key="index"
        @click="viewRecordDetail(record)"
      >
        <view class="record-header">
          <view class="record-method">
            <image class="method-icon" :src="record.methodIcon" mode="aspectFit"></image>
            <text class="method-name">{{ record.methodName }}</text>
          </view>
          <view class="record-status" :class="record.statusClass">
            {{ record.statusText }}
          </view>
        </view>
        
        <view class="record-amount">
          <view class="amount-info">
            <text class="amount-label">提现金额</text>
            <text class="amount-value">¥{{ record.amount }}</text>
          </view>
          <view class="fee-info">
            <text class="fee-label">手续费</text>
            <text class="fee-value">¥{{ record.fee }}</text>
          </view>
          <view class="actual-info">
            <text class="actual-label">实际到账</text>
            <text class="actual-value">¥{{ record.actualAmount }}</text>
          </view>
        </view>
        
        <view class="record-footer">
          <view class="account-info">
            <text class="account-label">{{ record.accountLabel }}：</text>
            <text class="account-value">{{ record.accountValue }}</text>
          </view>
          <view class="record-time">{{ record.createTime }}</view>
        </view>
        
        <!-- 处理中状态显示进度 -->
        <view class="record-progress" v-if="record.status === 'processing'">
          <view class="progress-title">处理进度</view>
          <view class="progress-bar">
            <view class="progress-active" :style="{ width: record.progress + '%' }"></view>
          </view>
          <view class="progress-text">{{ record.progressText }}</view>
        </view>
      </view>
      
      <!-- 加载更多 -->
      <view class="load-more" v-if="hasMore" @click="loadMore">
        <text>加载更多</text>
      </view>
      
      <!-- 没有更多数据 -->
      <view class="no-more" v-else>
        <text>没有更多数据了</text>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <image class="empty-icon" src="/static/images/empty/withdraw.png" mode="aspectFit"></image>
      <view class="empty-text">暂无提现记录</view>
      <view class="empty-desc">完成配送任务后可申请提现</view>
      <view class="empty-btn" @click="goToWithdraw">去提现</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      filterTabs: [
        { name: '全部', value: 'all' },
        { name: '处理中', value: 'processing' },
        { name: '已完成', value: 'completed' },
        { name: '已失败', value: 'failed' }
      ],
      currentTab: 0,
      recordList: [],
      page: 1,
      pageSize: 10,
      hasMore: true,
      isLoading: false
    }
  },
  onLoad() {
    this.loadWithdrawRecords()
  },
  onPullDownRefresh() {
    this.refreshData()
  },
  onReachBottom() {
    if (this.hasMore && !this.isLoading) {
      this.loadMore()
    }
  },
  methods: {
    // 加载提现记录
    loadWithdrawRecords(isRefresh = false) {
      if (this.isLoading) return
      
      this.isLoading = true
      
      if (isRefresh) {
        this.page = 1
        this.hasMore = true
      }
      
      // 实际项目中应该调用API获取提现记录
      // 这里使用模拟数据
      setTimeout(() => {
        const mockData = this.getMockData()
        
        if (isRefresh) {
          this.recordList = mockData
        } else {
          this.recordList = [...this.recordList, ...mockData]
        }
        
        // 模拟分页
        this.hasMore = this.page < 3
        this.page++
        this.isLoading = false
        
        // 停止下拉刷新
        if (isRefresh) {
          uni.stopPullDownRefresh()
        }
      }, 800)
    },
    
    // 获取模拟数据
    getMockData() {
      const statusOptions = [
        { value: 'processing', text: '处理中', class: 'processing' },
        { value: 'completed', text: '已完成', class: 'completed' },
        { value: 'failed', text: '已失败', class: 'failed' }
      ]
      
      const methodOptions = [
        { name: '银行卡', icon: '/static/images/payment/bank.png' },
        { name: '支付宝', icon: '/static/images/payment/alipay.png' },
        { name: '微信', icon: '/static/images/payment/wechat.png' }
      ]
      
      const records = []
      const currentTabValue = this.filterTabs[this.currentTab].value
      
      for (let i = 0; i < 10; i++) {
        const status = statusOptions[Math.floor(Math.random() * statusOptions.length)]
        const method = methodOptions[Math.floor(Math.random() * methodOptions.length)]
        
        // 根据当前筛选标签过滤数据
        if (currentTabValue !== 'all' && status.value !== currentTabValue) {
          continue
        }
        
        const amount = (Math.random() * 1000 + 100).toFixed(2)
        const fee = (parseFloat(amount) * 0.001).toFixed(2)
        const actualAmount = (parseFloat(amount) - parseFloat(fee)).toFixed(2)
        
        let accountLabel = ''
        let accountValue = ''
        
        if (method.name === '银行卡') {
          accountLabel = '尾号'
          accountValue = '8888'
        } else if (method.name === '支付宝') {
          accountLabel = '账号'
          accountValue = '138****5678'
        } else if (method.name === '微信') {
          accountLabel = '昵称'
          accountValue = '配送员小王'
        }
        
        let progress = 0
        let progressText = ''
        
        if (status.value === 'processing') {
          progress = Math.floor(Math.random() * 80)
          if (progress < 30) {
            progressText = '申请已提交，等待审核'
          } else if (progress < 60) {
            progressText = '审核通过，处理中'
          } else {
            progressText = '正在打款，即将到账'
          }
        }
        
        const createTime = this.getRandomTime()
        
        records.push({
          id: `withdraw_${this.page}_${i}`,
          methodIcon: method.icon,
          methodName: method.name,
          status: status.value,
          statusText: status.text,
          statusClass: status.class,
          amount: amount,
          fee: fee,
          actualAmount: actualAmount,
          accountLabel: accountLabel,
          accountValue: accountValue,
          createTime: createTime,
          progress: progress,
          progressText: progressText
        })
      }
      
      return records
    },
    
    // 获取随机时间
    getRandomTime() {
      const now = new Date()
      const randomDays = Math.floor(Math.random() * 30)
      const randomHours = Math.floor(Math.random() * 24)
      const randomMinutes = Math.floor(Math.random() * 60)
      
      const date = new Date(now.getTime() - randomDays * 24 * 60 * 60 * 1000 - randomHours * 60 * 60 * 1000 - randomMinutes * 60 * 1000)
      
      const year = date.getFullYear()
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      const hour = date.getHours().toString().padStart(2, '0')
      const minute = date.getMinutes().toString().padStart(2, '0')
      
      return `${year}-${month}-${day} ${hour}:${minute}`
    },
    
    // 切换标签
    switchTab(index) {
      if (this.currentTab === index) return
      
      this.currentTab = index
      this.page = 1
      this.hasMore = true
      this.recordList = []
      this.loadWithdrawRecords(true)
    },
    
    // 加载更多
    loadMore() {
      this.loadWithdrawRecords()
    },
    
    // 刷新数据
    refreshData() {
      this.loadWithdrawRecords(true)
    },
    
    // 查看记录详情
    viewRecordDetail(record) {
      uni.navigateTo({
        url: `/pages/delivery/income/withdraw-detail?id=${record.id}`
      })
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 去提现
    goToWithdraw() {
      uni.navigateTo({
        url: '/pages/delivery/income/withdraw'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.withdraw-record-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 20rpx;
}

// 筛选标签
.filter-tabs {
  display: flex;
  background-color: #fff;
  padding: 0 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
  
  .tab-item {
    flex: 1;
    height: 90rpx;
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 30rpx;
    color: #666;
    position: relative;
    
    &.active {
      color: #007aff;
      font-weight: bold;
      
      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 50%;
        transform: translateX(-50%);
        width: 60rpx;
        height: 6rpx;
        background-color: #007aff;
        border-radius: 3rpx;
      }
    }
  }
}

// 记录列表
.record-list {
  margin-top: 20rpx;
  
  .record-item {
    margin: 0 30rpx 20rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .record-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20rpx;
      
      .record-method {
        display: flex;
        align-items: center;
        
        .method-icon {
          width: 40rpx;
          height: 40rpx;
          margin-right: 10rpx;
        }
        
        .method-name {
          font-size: 30rpx;
          color: #333;
          font-weight: bold;
        }
      }
      
      .record-status {
        font-size: 26rpx;
        padding: 6rpx 16rpx;
        border-radius: 30rpx;
        
        &.processing {
          color: #ff9500;
          background-color: rgba(255, 149, 0, 0.1);
        }
        
        &.completed {
          color: #34c759;
          background-color: rgba(52, 199, 89, 0.1);
        }
        
        &.failed {
          color: #ff3b30;
          background-color: rgba(255, 59, 48, 0.1);
        }
      }
    }
    
    .record-amount {
      display: flex;
      margin-bottom: 20rpx;
      
      .amount-info, .fee-info, .actual-info {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .amount-label, .fee-label, .actual-label {
          font-size: 24rpx;
          color: #999;
          margin-bottom: 8rpx;
        }
        
        .amount-value, .fee-value, .actual-value {
          font-size: 30rpx;
          color: #333;
          font-weight: bold;
        }
        
        .actual-value {
          color: #ff9500;
        }
      }
    }
    
    .record-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 20rpx;
      border-top: 1rpx solid #f0f0f0;
      
      .account-info {
        display: flex;
        align-items: center;
        
        .account-label {
          font-size: 26rpx;
          color: #666;
        }
        
        .account-value {
          font-size: 26rpx;
          color: #333;
        }
      }
      
      .record-time {
        font-size: 26rpx;
        color: #999;
      }
    }
    
    .record-progress {
      margin-top: 20rpx;
      padding-top: 20rpx;
      border-top: 1rpx solid #f0f0f0;
      
      .progress-title {
        font-size: 26rpx;
        color: #666;
        margin-bottom: 15rpx;
      }
      
      .progress-bar {
        height: 8rpx;
        background-color: #f0f0f0;
        border-radius: 4rpx;
        overflow: hidden;
        margin-bottom: 10rpx;
        
        .progress-active {
          height: 100%;
          background-color: #007aff;
          transition: width 0.3s;
        }
      }
      
      .progress-text {
        font-size: 24rpx;
        color: #666;
        text-align: center;
      }
    }
  }
}

// 加载更多
.load-more {
  text-align: center;
  padding: 30rpx 0;
  font-size: 28rpx;
  color: #666;
}

// 没有更多数据
.no-more {
  text-align: center;
  padding: 30rpx 0;
  font-size: 28rpx;
  color: #999;
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
  
  .empty-icon {
    width: 200rpx;
    height: 200rpx;
    margin-bottom: 30rpx;
  }
  
  .empty-text {
    font-size: 32rpx;
    color: #333;
    margin-bottom: 20rpx;
  }
  
  .empty-desc {
    font-size: 28rpx;
    color: #999;
    margin-bottom: 40rpx;
  }
  
  .empty-btn {
    width: 200rpx;
    height: 70rpx;
    background-color: #007aff;
    color: #fff;
    border-radius: 35rpx;
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 28rpx;
  }
}
</style>