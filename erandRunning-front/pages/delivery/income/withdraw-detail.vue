<template>
  <view class="withdraw-detail-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="提现详情"
    />
    
    <view class="content-wrapper" v-if="withdrawDetail">
      <!-- 状态卡片 -->
      <view class="status-card">
        <view class="status-icon" :class="withdrawDetail.statusClass">
          <image :src="withdrawDetail.statusIcon" mode="aspectFit"></image>
        </view>
        <view class="status-text" :class="withdrawDetail.statusClass">
          {{ withdrawDetail.statusText }}
        </view>
        <view class="status-desc" v-if="withdrawDetail.statusDesc">
          {{ withdrawDetail.statusDesc }}
        </view>
      </view>
      
      <!-- 金额信息 -->
      <view class="amount-card">
        <view class="amount-item">
          <text class="amount-label">提现金额</text>
          <text class="amount-value">¥{{ withdrawDetail.amount }}</text>
        </view>
        <view class="amount-item">
          <text class="amount-label">手续费</text>
          <text class="amount-value">¥{{ withdrawDetail.fee }}</text>
        </view>
        <view class="amount-item">
          <text class="amount-label">实际到账</text>
          <text class="amount-value highlight">¥{{ withdrawDetail.actualAmount }}</text>
        </view>
      </view>
      
      <!-- 提现信息 -->
      <view class="info-card">
        <view class="card-title">提现信息</view>
        <view class="info-item">
          <text class="info-label">提现方式</text>
          <view class="info-value">
            <image class="method-icon" :src="withdrawDetail.methodIcon" mode="aspectFit"></image>
            <text>{{ withdrawDetail.methodName }}</text>
          </view>
        </view>
        <view class="info-item">
          <text class="info-label">{{ withdrawDetail.accountLabel }}</text>
          <text class="info-value">{{ withdrawDetail.accountValue }}</text>
        </view>
        <view class="info-item">
          <text class="info-label">申请时间</text>
          <text class="info-value">{{ withdrawDetail.createTime }}</text>
        </view>
        <view class="info-item" v-if="withdrawDetail.completeTime">
          <text class="info-label">完成时间</text>
          <text class="info-value">{{ withdrawDetail.completeTime }}</text>
        </view>
        <view class="info-item">
          <text class="info-label">提现单号</text>
          <text class="info-value">{{ withdrawDetail.orderNo }}</text>
          <view class="copy-btn" @click="copyOrderNo">复制</view>
        </view>
      </view>
      
      <!-- 处理进度 -->
      <view class="progress-card" v-if="withdrawDetail.status === 'processing'">
        <view class="card-title">处理进度</view>
        <view class="progress-steps">
          <view
            class="step-item"
            v-for="(step, index) in progressSteps"
            :key="index"
            :class="{ active: step.active, completed: step.completed }"
          >
            <view class="step-icon">
              <view class="step-dot" v-if="!step.completed"></view>
              <uni-icons v-else type="checkmarkempty" size="16" color="#fff"></uni-icons>
            </view>
            <view class="step-content">
              <view class="step-title">{{ step.title }}</view>
              <view class="step-time" v-if="step.time">{{ step.time }}</view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 失败原因 -->
      <view class="fail-reason-card" v-if="withdrawDetail.status === 'failed'">
        <view class="card-title">失败原因</view>
        <view class="fail-reason-content">
          {{ withdrawDetail.failReason }}
        </view>
        <view class="fail-solution" v-if="withdrawDetail.failSolution">
          <view class="solution-title">解决方案</view>
          <view class="solution-content">{{ withdrawDetail.failSolution }}</view>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="action-buttons" v-if="withdrawDetail.status === 'failed'">
        <view class="action-btn" @click="reapplyWithdraw">重新提现</view>
        <view class="action-btn secondary" @click="contactService">联系客服</view>
      </view>
    </view>
    
    <!-- 加载状态 -->
    <view class="loading-wrapper" v-else-if="isLoading">
      <view class="loading-text">加载中...</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      withdrawId: '',
      withdrawDetail: null,
      isLoading: true,
      progressSteps: []
    }
  },
  onLoad(options) {
    if (options.id) {
      this.withdrawId = options.id
      this.loadWithdrawDetail()
    } else {
      uni.showToast({
        title: '参数错误',
        icon: 'none'
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    }
  },
  methods: {
    // 加载提现详情
    loadWithdrawDetail() {
      // 实际项目中应该调用API获取提现详情
      // 这里使用模拟数据
      setTimeout(() => {
        this.withdrawDetail = this.getMockDetail()
        this.generateProgressSteps()
        this.isLoading = false
      }, 800)
    },
    
    // 获取模拟详情数据
    getMockDetail() {
      const statusOptions = [
        { 
          value: 'processing', 
          text: '处理中', 
          class: 'processing',
          icon: '/static/images/status/processing.png',
          desc: '预计1-3个工作日内到账'
        },
        { 
          value: 'completed', 
          text: '已完成', 
          class: 'completed',
          icon: '/static/images/status/completed.png',
          desc: '提现已成功到账'
        },
        { 
          value: 'failed', 
          text: '已失败', 
          class: 'failed',
          icon: '/static/images/status/failed.png',
          desc: '提现失败，请查看失败原因'
        }
      ]
      
      const methodOptions = [
        { name: '银行卡', icon: '/static/images/payment/bank.png' },
        { name: '支付宝', icon: '/static/images/payment/alipay.png' },
        { name: '微信', icon: '/static/images/payment/wechat.png' }
      ]
      
      const status = statusOptions[Math.floor(Math.random() * statusOptions.length)]
      const method = methodOptions[Math.floor(Math.random() * methodOptions.length)]
      
      const amount = (Math.random() * 1000 + 100).toFixed(2)
      const fee = (parseFloat(amount) * 0.001).toFixed(2)
      const actualAmount = (parseFloat(amount) - parseFloat(fee)).toFixed(2)
      
      let accountLabel = ''
      let accountValue = ''
      
      if (method.name === '银行卡') {
        accountLabel = '银行卡尾号'
        accountValue = '8888'
      } else if (method.name === '支付宝') {
        accountLabel = '支付宝账号'
        accountValue = '138****5678'
      } else if (method.name === '微信') {
        accountLabel = '微信昵称'
        accountValue = '配送员小王'
      }
      
      const createTime = '2023-11-15 14:30:25'
      let completeTime = ''
      
      if (status.value === 'completed') {
        const date = new Date()
        date.setDate(date.getDate() - 1)
        completeTime = `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}:${date.getSeconds().toString().padStart(2, '0')}`
      }
      
      const orderNo = `WD${Date.now()}${Math.floor(Math.random() * 1000)}`
      
      let failReason = ''
      let failSolution = ''
      
      if (status.value === 'failed') {
        const failReasons = [
          '收款账户信息有误，导致打款失败',
          '账户余额不足，无法完成提现',
          '系统异常，提现处理失败'
        ]
        
        const failSolutions = [
          '请检查并更新收款账户信息后重新申请',
          '请等待账户余额充足后重新申请',
          '请稍后重试，如问题持续请联系客服'
        ]
        
        const index = Math.floor(Math.random() * failReasons.length)
        failReason = failReasons[index]
        failSolution = failSolutions[index]
      }
      
      return {
        id: this.withdrawId,
        status: status.value,
        statusText: status.text,
        statusClass: status.class,
        statusIcon: status.icon,
        statusDesc: status.desc,
        amount: amount,
        fee: fee,
        actualAmount: actualAmount,
        methodIcon: method.icon,
        methodName: method.name,
        accountLabel: accountLabel,
        accountValue: accountValue,
        createTime: createTime,
        completeTime: completeTime,
        orderNo: orderNo,
        failReason: failReason,
        failSolution: failSolution
      }
    },
    
    // 生成进度步骤
    generateProgressSteps() {
      if (this.withdrawDetail.status !== 'processing') {
        return
      }
      
      const now = new Date()
      const createTime = new Date(this.withdrawDetail.createTime.replace(/-/g, '/'))
      
      // 基础步骤
      const steps = [
        {
          title: '申请提交',
          time: this.formatTime(createTime),
          active: true,
          completed: true
        },
        {
          title: '审核中',
          time: '',
          active: false,
          completed: false
        },
        {
          title: '处理中',
          time: '',
          active: false,
          completed: false
        },
        {
          title: '打款完成',
          time: '',
          active: false,
          completed: false
        }
      ]
      
      // 模拟进度
      const progress = Math.floor(Math.random() * 4)
      
      for (let i = 0; i <= progress && i < steps.length; i++) {
        steps[i].active = true
        
        if (i < progress) {
          steps[i].completed = true
          
          // 生成时间
          if (i > 0) {
            const stepTime = new Date(createTime.getTime() + i * 2 * 60 * 60 * 1000)
            steps[i].time = this.formatTime(stepTime)
          }
        }
      }
      
      this.progressSteps = steps
    },
    
    // 格式化时间
    formatTime(date) {
      const year = date.getFullYear()
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      const hour = date.getHours().toString().padStart(2, '0')
      const minute = date.getMinutes().toString().padStart(2, '0')
      
      return `${year}-${month}-${day} ${hour}:${minute}`
    },
    
    // 复制订单号
    copyOrderNo() {
      uni.setClipboardData({
        data: this.withdrawDetail.orderNo,
        success: () => {
          uni.showToast({
            title: '复制成功',
            icon: 'success'
          })
        }
      })
    },
    
    // 重新提现
    reapplyWithdraw() {
      uni.navigateTo({
        url: '/pages/delivery/income/withdraw'
      })
    },
    
    // 联系客服
    contactService() {
      uni.makePhoneCall({
        phoneNumber: '400-123-4567'
      })
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    }
  }
}
</script>

<style lang="scss" scoped>
.withdraw-detail-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 40rpx;
}

.content-wrapper {
  padding-top: 100rpx;
}

// 状态卡片
.status-card {
  margin: 0 30rpx 30rpx;
  background-color: #fff;
  border-radius: 20rpx;
  padding: 40rpx 30rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .status-icon {
    width: 100rpx;
    height: 100rpx;
    border-radius: 50%;
    display: flex;
    justify-content: center;
    align-items: center;
    margin-bottom: 20rpx;
    
    image {
      width: 60rpx;
      height: 60rpx;
    }
    
    &.processing {
      background-color: rgba(255, 149, 0, 0.1);
    }
    
    &.completed {
      background-color: rgba(52, 199, 89, 0.1);
    }
    
    &.failed {
      background-color: rgba(255, 59, 48, 0.1);
    }
  }
  
  .status-text {
    font-size: 32rpx;
    font-weight: bold;
    margin-bottom: 10rpx;
    
    &.processing {
      color: #ff9500;
    }
    
    &.completed {
      color: #34c759;
    }
    
    &.failed {
      color: #ff3b30;
    }
  }
  
  .status-desc {
    font-size: 26rpx;
    color: #666;
    text-align: center;
  }
}

// 金额卡片
.amount-card {
  margin: 0 30rpx 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  
  .amount-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .amount-label {
      font-size: 28rpx;
      color: #666;
    }
    
    .amount-value {
      font-size: 32rpx;
      color: #333;
      font-weight: bold;
      
      &.highlight {
        color: #ff9500;
        font-size: 36rpx;
      }
    }
  }
}

// 信息卡片
.info-card, .progress-card, .fail-reason-card {
  margin: 0 30rpx 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  
  .card-title {
    font-size: 30rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 20rpx;
  }
  
  .info-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .info-label {
      font-size: 28rpx;
      color: #666;
      min-width: 160rpx;
    }
    
    .info-value {
      flex: 1;
      font-size: 28rpx;
      color: #333;
      text-align: right;
      display: flex;
      align-items: center;
      justify-content: flex-end;
      
      .method-icon {
        width: 30rpx;
        height: 30rpx;
        margin-right: 10rpx;
      }
    }
    
    .copy-btn {
      margin-left: 15rpx;
      padding: 6rpx 15rpx;
      background-color: #f5f5f5;
      border-radius: 20rpx;
      font-size: 24rpx;
      color: #007aff;
    }
  }
}

// 进度卡片
.progress-card {
  .progress-steps {
    .step-item {
      display: flex;
      margin-bottom: 30rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .step-icon {
        width: 40rpx;
        height: 40rpx;
        border-radius: 50%;
        background-color: #f0f0f0;
        display: flex;
        justify-content: center;
        align-items: center;
        margin-right: 20rpx;
        position: relative;
        
        &::after {
          content: '';
          position: absolute;
          top: 40rpx;
          left: 50%;
          transform: translateX(-50%);
          width: 2rpx;
          height: 40rpx;
          background-color: #f0f0f0;
        }
        
        .step-dot {
          width: 12rpx;
          height: 12rpx;
          border-radius: 50%;
          background-color: #ccc;
        }
      }
      
      &:last-child .step-icon::after {
        display: none;
      }
      
      &.active .step-icon {
        background-color: #007aff;
        
        .step-dot {
          background-color: #fff;
        }
      }
      
      &.completed .step-icon {
        background-color: #34c759;
      }
      
      .step-content {
        flex: 1;
        
        .step-title {
          font-size: 28rpx;
          color: #333;
          margin-bottom: 8rpx;
        }
        
        .step-time {
          font-size: 24rpx;
          color: #999;
        }
      }
    }
  }
}

// 失败原因卡片
.fail-reason-card {
  .fail-reason-content {
    font-size: 28rpx;
    color: #333;
    line-height: 1.6;
    margin-bottom: 20rpx;
  }
  
  .fail-solution {
    .solution-title {
      font-size: 28rpx;
      color: #333;
      font-weight: bold;
      margin-bottom: 10rpx;
    }
    
    .solution-content {
      font-size: 28rpx;
      color: #666;
      line-height: 1.6;
    }
  }
}

// 操作按钮
.action-buttons {
  margin: 0 30rpx;
  display: flex;
  
  .action-btn {
    flex: 1;
    height: 80rpx;
    background-color: #007aff;
    color: #fff;
    border-radius: 40rpx;
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 30rpx;
    margin-right: 20rpx;
    
    &.secondary {
      background-color: #f5f5f5;
      color: #333;
    }
    
    &:last-child {
      margin-right: 0;
    }
  }
}

// 加载状态
.loading-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 400rpx;
  
  .loading-text {
    font-size: 28rpx;
    color: #999;
  }
}
</style>