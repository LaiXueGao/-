<template>
  <view class="recharge-detail-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="充值详情"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <view class="container" v-if="rechargeDetail">
      <!-- 状态卡片 -->
      <view class="status-card" :class="rechargeDetail.status">
        <view class="status-icon">
          <uni-icons 
            :type="getStatusIcon(rechargeDetail.status)" 
            size="40" 
            :color="getStatusColor(rechargeDetail.status)"
          ></uni-icons>
        </view>
        <view class="status-info">
          <text class="status-title">{{ getStatusTitle(rechargeDetail.status) }}</text>
          <text class="status-desc">{{ getStatusDesc(rechargeDetail.status) }}</text>
        </view>
      </view>
      
      <!-- 充值金额 -->
      <view class="amount-card">
        <view class="amount-label">充值金额</view>
        <view class="amount-value">¥{{ rechargeDetail.amount }}</view>
        <view class="amount-info" v-if="rechargeDetail.bonusAmount && parseFloat(rechargeDetail.bonusAmount) > 0">
          <text class="bonus-text">赠送金额：¥{{ rechargeDetail.bonusAmount }}</text>
        </view>
        <view class="amount-info">
          <text class="info-item">到账金额：¥{{ rechargeDetail.actualAmount }}</text>
        </view>
      </view>
      
      <!-- 充值信息 -->
      <view class="info-section">
        <view class="section-title">充值信息</view>
        <view class="info-list">
          <view class="info-item">
            <text class="info-label">充值时间</text>
            <text class="info-value">{{ rechargeDetail.time }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">支付方式</text>
            <text class="info-value">{{ rechargeDetail.method }}</text>
          </view>
          <view class="info-item" v-if="rechargeDetail.promotion">
            <text class="info-label">优惠活动</text>
            <text class="info-value">{{ rechargeDetail.promotion }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">交易流水号</text>
            <text class="info-value">{{ rechargeDetail.orderNo }}</text>
          </view>
        </view>
      </view>
      
      <!-- 处理进度 -->
      <view class="progress-section" v-if="rechargeDetail.status !== 'failed'">
        <view class="section-title">处理进度</view>
        <view class="progress-timeline">
          <view 
            class="timeline-item" 
            :class="{ active: step.active, current: step.current }"
            v-for="(step, index) in progressSteps" 
            :key="index"
          >
            <view class="timeline-dot"></view>
            <view class="timeline-content">
              <text class="timeline-title">{{ step.title }}</text>
              <text class="timeline-time" v-if="step.time">{{ step.time }}</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 失败原因 -->
      <view class="fail-section" v-if="rechargeDetail.status === 'failed'">
        <view class="section-title">失败原因</view>
        <view class="fail-content">
          <text class="fail-reason">{{ rechargeDetail.failReason }}</text>
          <text class="fail-tip">如有疑问，请联系客服：400-888-8888</text>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="action-section" v-if="rechargeDetail.status === 'failed'">
        <button class="action-btn retry" @click="retryRecharge">重新充值</button>
      </view>
      
      <!-- 充值说明 -->
      <view class="notice-section">
        <view class="section-title">充值说明</view>
        <view class="notice-content">
          <text class="notice-item">1. 充值成功后，金额将立即到账</text>
          <text class="notice-item">2. 充值金额可用于支付配送费、平台服务费等</text>
          <text class="notice-item">3. 充值赠送金额不可提现，仅可用于平台消费</text>
          <text class="notice-item">4. 如遇充值失败，款项将在1-3个工作日内原路退回</text>
          <text class="notice-item">5. 如有疑问，请联系客服：400-888-8888</text>
        </view>
      </view>
    </view>
    
    <!-- 加载中状态 -->
    <view class="loading-container" v-else>
      <uni-load-more status="loading" />
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 充值ID
      rechargeId: '',
      
      // 充值详情
      rechargeDetail: null,
      
      // 进度步骤
      progressSteps: []
    }
  },
  
  onLoad(options) {
    // 获取充值ID
    this.rechargeId = options.id;
    
    // 加载充值详情
    this.loadRechargeDetail();
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 加载充值详情
    loadRechargeDetail() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 生成模拟数据
        this.rechargeDetail = this.generateMockDetail();
        
        // 生成进度步骤
        this.generateProgressSteps();
        
        uni.hideLoading();
      }, 800);
    },
    
    // 生成模拟详情数据
    generateMockDetail() {
      // 根据ID生成不同的状态
      const statusOptions = ['pending', 'completed', 'failed'];
      const statusIndex = parseInt(this.rechargeId.split('_')[1] || 0) % statusOptions.length;
      const status = statusOptions[statusIndex];
      
      // 生成时间
      const date = new Date();
      date.setHours(date.getHours() - 2);
      date.setMinutes(Math.floor(Math.random() * 60));
      
      const time = this.formatDate(date);
      
      // 生成支付方式
      const methodOptions = ['微信支付', '支付宝', '银行卡'];
      const method = methodOptions[Math.floor(Math.random() * methodOptions.length)];
      
      // 生成优惠活动（30%概率有优惠）
      let promotion = '';
      if (Math.random() < 0.3) {
        const promotionOptions = [
          '首充赠送10%',
          '周末充值优惠',
          '充值满200送20',
          '会员专享充值优惠'
        ];
        promotion = promotionOptions[Math.floor(Math.random() * promotionOptions.length)];
      }
      
      // 生成金额
      const amount = (Math.random() * 1000 + 100).toFixed(2);
      
      // 生成赠送金额
      let bonusAmount = '0.00';
      if (promotion && status === 'completed') {
        if (promotion.includes('10%')) {
          bonusAmount = (parseFloat(amount) * 0.1).toFixed(2);
        } else if (promotion.includes('送20')) {
          bonusAmount = (parseFloat(amount) >= 200 ? '20.00' : '0.00');
        } else {
          bonusAmount = (parseFloat(amount) * 0.05).toFixed(2);
        }
      }
      
      // 计算到账金额
      const actualAmount = (parseFloat(amount) + parseFloat(bonusAmount)).toFixed(2);
      
      // 生成失败原因（仅当状态为失败时）
      let failReason = '';
      if (status === 'failed') {
        const reasonOptions = [
          '支付超时，请重新尝试',
          '银行卡余额不足',
          '网络连接异常',
          '支付密码错误',
          '银行系统维护中'
        ];
        failReason = reasonOptions[Math.floor(Math.random() * reasonOptions.length)];
      }
      
      // 生成订单号
      const orderNo = `RC${Date.now()}${Math.floor(Math.random() * 1000).toString().padStart(3, '0')}`;
      
      return {
        id: this.rechargeId,
        amount: amount,
        bonusAmount: bonusAmount,
        actualAmount: actualAmount,
        time: time,
        status: status,
        method: method,
        promotion: promotion,
        failReason: failReason,
        orderNo: orderNo
      };
    },
    
    // 生成进度步骤
    generateProgressSteps() {
      const steps = [
        {
          title: '提交申请',
          time: this.rechargeDetail.time,
          active: true,
          current: false
        }
      ];
      
      // 根据状态添加不同的步骤
      if (this.rechargeDetail.status === 'pending') {
        steps.push({
          title: '支付处理中',
          time: '',
          active: false,
          current: true
        });
        steps.push({
          title: '充值成功',
          time: '',
          active: false,
          current: false
        });
      } else if (this.rechargeDetail.status === 'completed') {
        steps.push({
          title: '支付成功',
          time: this.rechargeDetail.time,
          active: true,
          current: false
        });
        steps.push({
          title: '充值成功',
          time: this.rechargeDetail.time,
          active: true,
          current: false
        });
      }
      
      this.progressSteps = steps;
    },
    
    // 格式化日期
    formatDate(date) {
      const year = date.getFullYear();
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const day = date.getDate().toString().padStart(2, '0');
      const hour = date.getHours().toString().padStart(2, '0');
      const minute = date.getMinutes().toString().padStart(2, '0');
      
      return `${year}-${month}-${day} ${hour}:${minute}`;
    },
    
    // 获取状态图标
    getStatusIcon(status) {
      const iconMap = {
        'pending': 'info',
        'completed': 'checkmarkempty',
        'failed': 'closeempty'
      };
      
      return iconMap[status] || 'info';
    },
    
    // 获取状态颜色
    getStatusColor(status) {
      const colorMap = {
        'pending': '#FF9900',
        'completed': '#52C41A',
        'failed': '#FF4D4F'
      };
      
      return colorMap[status] || '#999999';
    },
    
    // 获取状态标题
    getStatusTitle(status) {
      const titleMap = {
        'pending': '充值处理中',
        'completed': '充值成功',
        'failed': '充值失败'
      };
      
      return titleMap[status] || '未知状态';
    },
    
    // 获取状态描述
    getStatusDesc(status) {
      const descMap = {
        'pending': '您的充值申请正在处理中，请耐心等待',
        'completed': '充值成功，金额已到账',
        'failed': '充值失败，款项将原路退回'
      };
      
      return descMap[status] || '';
    },
    
    // 重新充值
    retryRecharge() {
      // 跳转到充值页面，并传递金额
      uni.navigateTo({
        url: `/pages/merchant/finance/recharge?amount=${this.rechargeDetail.amount}`
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.recharge-detail-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 状态卡片
  .status-card {
    display: flex;
    align-items: center;
    padding: 20px;
    margin: 10px;
    background-color: #fff;
    border-radius: 10px;
    
    &.pending {
      background-color: rgba(255, 153, 0, 0.05);
    }
    
    &.completed {
      background-color: rgba(82, 196, 26, 0.05);
    }
    
    &.failed {
      background-color: rgba(255, 77, 79, 0.05);
    }
    
    .status-icon {
      margin-right: 15px;
    }
    
    .status-info {
      flex: 1;
      
      .status-title {
        display: block;
        font-size: 18px;
        font-weight: bold;
        color: #333;
        margin-bottom: 5px;
      }
      
      .status-desc {
        font-size: 14px;
        color: #666;
      }
    }
  }
  
  // 金额卡片
  .amount-card {
    padding: 20px;
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    text-align: center;
    
    .amount-label {
      font-size: 14px;
      color: #999;
      margin-bottom: 10px;
    }
    
    .amount-value {
      font-size: 28px;
      font-weight: bold;
      color: #333;
      margin-bottom: 10px;
    }
    
    .amount-info {
      display: flex;
      justify-content: center;
      margin-bottom: 5px;
      
      .bonus-text {
        font-size: 14px;
        color: #FF9900;
        font-weight: bold;
      }
      
      .info-item {
        font-size: 14px;
        color: #666;
      }
    }
  }
  
  // 信息区域
  .info-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-title {
      padding: 15px;
      font-size: 16px;
      font-weight: bold;
      color: #333;
      border-bottom: 1px solid #f0f0f0;
    }
    
    .info-list {
      .info-item {
        display: flex;
        align-items: center;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .info-label {
          width: 80px;
          font-size: 14px;
          color: #999;
        }
        
        .info-value {
          flex: 1;
          font-size: 14px;
          color: #333;
          text-align: right;
        }
      }
    }
  }
  
  // 进度时间线
  .progress-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-title {
      padding: 15px;
      font-size: 16px;
      font-weight: bold;
      color: #333;
      border-bottom: 1px solid #f0f0f0;
    }
    
    .progress-timeline {
      padding: 20px 15px;
      
      .timeline-item {
        display: flex;
        position: relative;
        margin-bottom: 25px;
        
        &:last-child {
          margin-bottom: 0;
          
          &::after {
            display: none;
          }
        }
        
        &::after {
          content: '';
          position: absolute;
          left: 9px;
          top: 20px;
          width: 2px;
          height: calc(100% + 5px);
          background-color: #f0f0f0;
        }
        
        .timeline-dot {
          width: 20px;
          height: 20px;
          border-radius: 50%;
          background-color: #f0f0f0;
          margin-right: 15px;
          position: relative;
          z-index: 1;
        }
        
        &.active {
          .timeline-dot {
            background-color: #FF9900;
          }
        }
        
        &.current {
          .timeline-dot {
            background-color: #FF9900;
            box-shadow: 0 0 0 4px rgba(255, 153, 0, 0.2);
          }
        }
        
        .timeline-content {
          flex: 1;
          padding-top: 2px;
          
          .timeline-title {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 5px;
          }
          
          .timeline-time {
            font-size: 12px;
            color: #999;
          }
        }
      }
    }
  }
  
  // 失败原因区域
  .fail-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-title {
      padding: 15px;
      font-size: 16px;
      font-weight: bold;
      color: #333;
      border-bottom: 1px solid #f0f0f0;
    }
    
    .fail-content {
      padding: 15px;
      
      .fail-reason {
        display: block;
        font-size: 14px;
        color: #FF4D4F;
        margin-bottom: 10px;
      }
      
      .fail-tip {
        font-size: 13px;
        color: #999;
      }
    }
  }
  
  // 操作区域
  .action-section {
    margin: 0 10px 10px;
    
    .action-btn {
      width: 100%;
      height: 44px;
      line-height: 44px;
      text-align: center;
      border-radius: 22px;
      font-size: 16px;
      border: none;
      
      &.retry {
        background-color: #FF9900;
        color: #fff;
      }
    }
  }
  
  // 说明区域
  .notice-section {
    margin: 0 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-title {
      padding: 15px;
      font-size: 16px;
      font-weight: bold;
      color: #333;
      border-bottom: 1px solid #f0f0f0;
    }
    
    .notice-content {
      padding: 15px;
      
      .notice-item {
        display: block;
        font-size: 13px;
        color: #666;
        line-height: 1.6;
        margin-bottom: 8px;
        
        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }
  
  // 加载中状态
  .loading-container {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 300px;
  }
}
</style>