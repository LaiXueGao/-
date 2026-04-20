<template>
  <view class="withdraw-detail-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="提现详情"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <view class="container" v-if="withdrawDetail">
      <!-- 状态卡片 -->
      <view class="status-card" :class="withdrawDetail.status">
        <view class="status-icon">
          <uni-icons 
            :type="getStatusIcon(withdrawDetail.status)" 
            size="40" 
            :color="getStatusColor(withdrawDetail.status)"
          ></uni-icons>
        </view>
        <view class="status-info">
          <text class="status-title">{{ getStatusTitle(withdrawDetail.status) }}</text>
          <text class="status-desc">{{ getStatusDesc(withdrawDetail.status) }}</text>
        </view>
      </view>
      
      <!-- 提现金额 -->
      <view class="amount-card">
        <view class="amount-label">提现金额</view>
        <view class="amount-value">¥{{ withdrawDetail.amount }}</view>
        <view class="amount-info">
          <text class="info-item">手续费：¥{{ withdrawDetail.fee }}</text>
          <text class="info-item">实际到账：¥{{ withdrawDetail.actualAmount }}</text>
        </view>
      </view>
      
      <!-- 提现信息 -->
      <view class="info-section">
        <view class="section-title">提现信息</view>
        <view class="info-list">
          <view class="info-item">
            <text class="info-label">申请时间</text>
            <text class="info-value">{{ withdrawDetail.applyTime }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">提现方式</text>
            <text class="info-value">{{ withdrawDetail.method }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">提现账户</text>
            <text class="info-value">{{ withdrawDetail.account }}</text>
          </view>
          <view class="info-item" v-if="withdrawDetail.status === 'completed'">
            <text class="info-label">到账时间</text>
            <text class="info-value">{{ withdrawDetail.arrivalTime }}</text>
          </view>
          <view class="info-item" v-if="withdrawDetail.status === 'failed'">
            <text class="info-label">失败原因</text>
            <text class="info-value">{{ withdrawDetail.failReason }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">交易流水号</text>
            <text class="info-value">{{ withdrawDetail.orderNo }}</text>
          </view>
        </view>
      </view>
      
      <!-- 处理进度 -->
      <view class="progress-section" v-if="withdrawDetail.status !== 'cancelled'">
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
      
      <!-- 操作按钮 -->
      <view class="action-section" v-if="withdrawDetail.status === 'pending'">
        <button class="action-btn cancel" @click="cancelWithdraw">取消提现</button>
      </view>
      
      <!-- 提现说明 -->
      <view class="notice-section">
        <view class="section-title">提现说明</view>
        <view class="notice-content">
          <text class="notice-item">1. 提现申请提交后，系统将在1-3个工作日内处理</text>
          <text class="notice-item">2. 提现手续费为提现金额的0.1%，最低1元</text>
          <text class="notice-item">3. 单笔提现金额最低100元，最高50000元</text>
          <text class="notice-item">4. 如遇提现失败，款项将原路退回账户余额</text>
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
      // 提现ID
      withdrawId: '',
      
      // 提现详情
      withdrawDetail: null,
      
      // 进度步骤
      progressSteps: []
    }
  },
  
  onLoad(options) {
    // 获取提现ID
    this.withdrawId = options.id;
    
    // 加载提现详情
    this.loadWithdrawDetail();
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 加载提现详情
    loadWithdrawDetail() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 生成模拟数据
        this.withdrawDetail = this.generateMockDetail();
        
        // 生成进度步骤
        this.generateProgressSteps();
        
        uni.hideLoading();
      }, 800);
    },
    
    // 生成模拟详情数据
    generateMockDetail() {
      // 根据ID生成不同的状态
      const statusOptions = ['pending', 'completed', 'cancelled', 'failed'];
      const statusIndex = parseInt(this.withdrawId.split('_')[1] || 0) % statusOptions.length;
      const status = statusOptions[statusIndex];
      
      // 生成时间
      const applyDate = new Date();
      applyDate.setDate(applyDate.getDate() - 2);
      applyDate.setHours(14, 30, 0);
      
      const applyTime = this.formatDate(applyDate);
      
      // 生成到账时间（仅当状态为已完成时）
      let arrivalTime = '';
      if (status === 'completed') {
        const arrivalDate = new Date(applyDate);
        arrivalDate.setDate(arrivalDate.getDate() + 1);
        arrivalDate.setHours(10, 15, 0);
        arrivalTime = this.formatDate(arrivalDate);
      }
      
      // 生成失败原因（仅当状态为失败时）
      let failReason = '';
      if (status === 'failed') {
        const reasonOptions = [
          '银行账户信息有误',
          '银行系统维护中',
          '提现金额超出当日限额',
          '账户余额不足'
        ];
        failReason = reasonOptions[Math.floor(Math.random() * reasonOptions.length)];
      }
      
      // 生成提现方式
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
      const fee = Math.max((parseFloat(amount) * 0.001).toFixed(2), 1);
      const actualAmount = (parseFloat(amount) - parseFloat(fee)).toFixed(2);
      
      // 生成订单号
      const orderNo = `WD${Date.now()}${Math.floor(Math.random() * 1000).toString().padStart(3, '0')}`;
      
      return {
        id: this.withdrawId,
        amount: amount,
        fee: fee,
        actualAmount: actualAmount,
        applyTime: applyTime,
        arrivalTime: arrivalTime,
        status: status,
        method: method,
        account: account,
        failReason: failReason,
        orderNo: orderNo
      };
    },
    
    // 生成进度步骤
    generateProgressSteps() {
      const steps = [
        {
          title: '提交申请',
          time: this.withdrawDetail.applyTime,
          active: true,
          current: false
        }
      ];
      
      // 根据状态添加不同的步骤
      if (this.withdrawDetail.status === 'pending') {
        steps.push({
          title: '审核中',
          time: '',
          active: false,
          current: true
        });
        steps.push({
          title: '处理完成',
          time: '',
          active: false,
          current: false
        });
      } else if (this.withdrawDetail.status === 'completed') {
        steps.push({
          title: '审核通过',
          time: this.withdrawDetail.applyTime,
          active: true,
          current: false
        });
        steps.push({
          title: '处理完成',
          time: this.withdrawDetail.arrivalTime,
          active: true,
          current: false
        });
      } else if (this.withdrawDetail.status === 'failed') {
        steps.push({
          title: '审核失败',
          time: this.withdrawDetail.applyTime,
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
        'cancelled': 'closeempty',
        'failed': 'closeempty'
      };
      
      return iconMap[status] || 'info';
    },
    
    // 获取状态颜色
    getStatusColor(status) {
      const colorMap = {
        'pending': '#FF9900',
        'completed': '#52C41A',
        'cancelled': '#999999',
        'failed': '#FF4D4F'
      };
      
      return colorMap[status] || '#999999';
    },
    
    // 获取状态标题
    getStatusTitle(status) {
      const titleMap = {
        'pending': '提现处理中',
        'completed': '提现成功',
        'cancelled': '提现已取消',
        'failed': '提现失败'
      };
      
      return titleMap[status] || '未知状态';
    },
    
    // 获取状态描述
    getStatusDesc(status) {
      const descMap = {
        'pending': '您的提现申请正在处理中，请耐心等待',
        'completed': '提现已完成，款项已到账',
        'cancelled': '您已取消提现申请',
        'failed': '提现失败，款项已退回账户余额'
      };
      
      return descMap[status] || '';
    },
    
    // 取消提现
    cancelWithdraw() {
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
              // 更新状态
              this.withdrawDetail.status = 'cancelled';
              
              // 重新生成进度步骤
              this.generateProgressSteps();
              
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
.withdraw-detail-page {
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
    
    &.cancelled {
      background-color: rgba(153, 153, 153, 0.05);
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
      margin-bottom: 15px;
    }
    
    .amount-info {
      display: flex;
      justify-content: space-between;
      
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
      
      &.cancel {
        background-color: #f5f5f5;
        color: #666;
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