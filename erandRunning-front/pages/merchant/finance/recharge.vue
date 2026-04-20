<template>
  <view class="recharge-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="充值"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
    <view class="container">
      <!-- 账户余额卡片 -->
      <view class="balance-card">
        <view class="balance-header">
          <text class="balance-title">当前余额</text>
        </view>
        <view class="balance-amount">
          <text class="currency">¥</text>
          <text class="amount">{{ balanceData.currentAmount }}</text>
        </view>
      </view>
      
      <!-- 充值表单 -->
      <view class="recharge-form">
        <!-- 充值金额 -->
        <view class="form-item">
          <view class="form-label">充值金额</view>
          <view class="amount-input">
            <text class="currency-symbol">¥</text>
            <input 
              type="digit" 
              v-model="rechargeForm.amount" 
              placeholder="请输入充值金额"
              @input="onAmountInput"
            />
          </view>
          
          <!-- 快捷金额 -->
          <view class="quick-amounts">
            <view 
              class="quick-amount-item" 
              :class="{ active: rechargeForm.amount === item }"
              v-for="(item, index) in quickAmounts" 
              :key="index"
              @click="selectQuickAmount(item)"
            >
              <text class="amount-text">¥{{ item }}</text>
            </view>
          </view>
        </view>
        
        <!-- 充值方式 -->
        <view class="form-item">
          <view class="form-label">支付方式</view>
          <view class="payment-methods">
            <view 
              class="method-item" 
              :class="{ active: rechargeForm.paymentMethod === item.value }"
              v-for="(item, index) in paymentMethods" 
              :key="index"
              @click="selectPaymentMethod(item.value)"
            >
              <view class="method-icon">
                <image :src="item.icon" mode="aspectFit"></image>
              </view>
              <view class="method-info">
                <text class="method-name">{{ item.name }}</text>
                <text class="method-desc">{{ item.desc }}</text>
              </view>
              <view class="method-radio">
                <radio :value="item.value" :checked="rechargeForm.paymentMethod === item.value" />
              </view>
            </view>
          </view>
        </view>
        
        <!-- 充值优惠 -->
        <view class="form-item" v-if="rechargePromotions.length > 0">
          <view class="form-label">充值优惠</view>
          <view class="promotion-list">
            <view 
              class="promotion-item" 
              :class="{ active: selectedPromotion && selectedPromotion.id === item.id }"
              v-for="(item, index) in rechargePromotions" 
              :key="index"
              @click="selectPromotion(item)"
            >
              <view class="promotion-tag" v-if="item.isRecommended">推荐</view>
              <view class="promotion-content">
                <view class="promotion-condition">充值满{{ item.minAmount }}元</view>
                <view class="promotion-bonus">送{{ item.bonusAmount }}元</view>
              </view>
              <view class="promotion-radio">
                <radio :value="item.id" :checked="selectedPromotion && selectedPromotion.id === item.id" />
              </view>
            </view>
          </view>
        </view>
        
        <!-- 充值说明 -->
        <view class="form-item">
          <view class="form-label">充值说明</view>
          <view class="recharge-tips">
            <view class="tip-item">
              <uni-icons type="info" size="14" color="#FF9900"></uni-icons>
              <text class="tip-text">单笔充值金额最低{{ minAmount }}元，最高{{ maxAmount }}元</text>
            </view>
            <view class="tip-item">
              <uni-icons type="info" size="14" color="#FF9900"></uni-icons>
              <text class="tip-text">充值成功后，金额将实时到账</text>
            </view>
            <view class="tip-item">
              <uni-icons type="info" size="14" color="#FF9900"></uni-icons>
              <text class="tip-text">充值过程中请勿关闭页面，以免造成充值失败</text>
            </view>
          </view>
        </view>
        
        <!-- 充值信息确认 -->
        <view class="recharge-summary" v-if="rechargeForm.amount">
          <view class="summary-item">
            <text class="summary-label">充值金额</text>
            <text class="summary-value">¥{{ rechargeForm.amount }}</text>
          </view>
          <view class="summary-item" v-if="selectedPromotion">
            <text class="summary-label">赠送金额</text>
            <text class="summary-value">¥{{ selectedPromotion.bonusAmount }}</text>
          </view>
          <view class="summary-item total">
            <text class="summary-label">到账金额</text>
            <text class="summary-value">¥{{ totalAmount }}</text>
          </view>
        </view>
      </view>
      
      <!-- 底部按钮 -->
      <view class="bottom-actions">
        <button class="recharge-btn" :disabled="!canRecharge" @click="submitRecharge">立即充值</button>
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
        currentAmount: '5,680.50'
      },
      
      // 充值表单
      rechargeForm: {
        amount: '',
        paymentMethod: '',
        promotionId: ''
      },
      
      // 快捷金额
      quickAmounts: [50, 100, 200, 500, 1000],
      
      // 支付方式列表
      paymentMethods: [
        {
          value: 'wechat',
          name: '微信支付',
          desc: '推荐使用',
          icon: '/static/images/wechat-pay-icon.png'
        },
        {
          value: 'alipay',
          name: '支付宝',
          desc: '安全快捷',
          icon: '/static/images/alipay-pay-icon.png'
        },
        {
          value: 'bank',
          name: '银行卡',
          desc: '支持储蓄卡',
          icon: '/static/images/bank-pay-icon.png'
        }
      ],
      
      // 充值优惠活动
      rechargePromotions: [
        {
          id: '1',
          minAmount: 100,
          bonusAmount: 5,
          isRecommended: false
        },
        {
          id: '2',
          minAmount: 500,
          bonusAmount: 30,
          isRecommended: true
        },
        {
          id: '3',
          minAmount: 1000,
          bonusAmount: 80,
          isRecommended: false
        }
      ],
      
      // 选中的优惠活动
      selectedPromotion: null,
      
      // 充值限制
      minAmount: 1,
      maxAmount: 50000
    }
  },
  
  computed: {
    // 总到账金额
    totalAmount() {
      if (!this.rechargeForm.amount) return '0.00';
      
      let amount = parseFloat(this.rechargeForm.amount);
      let bonus = 0;
      
      if (this.selectedPromotion) {
        bonus = parseFloat(this.selectedPromotion.bonusAmount);
      }
      
      return (amount + bonus).toFixed(2);
    },
    
    // 是否可以充值
    canRecharge() {
      if (!this.rechargeForm.amount) return false;
      if (!this.rechargeForm.paymentMethod) return false;
      
      const amount = parseFloat(this.rechargeForm.amount);
      
      return amount >= this.minAmount && amount <= this.maxAmount;
    }
  },
  
  onLoad() {
    // 加载充值数据
    this.loadRechargeData();
  },
  
  methods: {
    // 加载充值数据
    loadRechargeData() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 更新余额数据
        this.balanceData = {
          currentAmount: '5,680.50'
        };
        
        // 更新充值优惠活动
        this.rechargePromotions = [
          {
            id: '1',
            minAmount: 100,
            bonusAmount: 5,
            isRecommended: false
          },
          {
            id: '2',
            minAmount: 500,
            bonusAmount: 30,
            isRecommended: true
          },
          {
            id: '3',
            minAmount: 1000,
            bonusAmount: 80,
            isRecommended: false
          }
        ];
        
        uni.hideLoading();
      }, 800);
    },
    
    // 金额输入
    onAmountInput(e) {
      let value = e.detail.value;
      
      // 限制只能输入数字和小数点，且最多两位小数
      value = value.replace(/[^\d.]/g, '');
      const parts = value.split('.');
      if (parts.length > 2) {
        value = parts[0] + '.' + parts[1];
      }
      if (parts[1] && parts[1].length > 2) {
        value = parts[0] + '.' + parts[1].substring(0, 2);
      }
      
      this.rechargeForm.amount = value;
      
      // 检查是否有符合条件的优惠活动
      this.checkPromotion();
    },
    
    // 选择快捷金额
    selectQuickAmount(amount) {
      this.rechargeForm.amount = amount.toString();
      this.checkPromotion();
    },
    
    // 检查优惠活动
    checkPromotion() {
      if (!this.rechargeForm.amount) {
        this.selectedPromotion = null;
        return;
      }
      
      const amount = parseFloat(this.rechargeForm.amount);
      
      // 找到符合条件的最大优惠
      let matchedPromotion = null;
      
      for (const promotion of this.rechargePromotions) {
        if (amount >= promotion.minAmount) {
          if (!matchedPromotion || promotion.bonusAmount > matchedPromotion.bonusAmount) {
            matchedPromotion = promotion;
          }
        }
      }
      
      this.selectedPromotion = matchedPromotion;
      this.rechargeForm.promotionId = matchedPromotion ? matchedPromotion.id : '';
    },
    
    // 选择支付方式
    selectPaymentMethod(method) {
      this.rechargeForm.paymentMethod = method;
    },
    
    // 选择优惠活动
    selectPromotion(promotion) {
      this.selectedPromotion = promotion;
      this.rechargeForm.promotionId = promotion.id;
    },
    
    // 提交充值
    submitRecharge() {
      if (!this.canRecharge) return;
      
      uni.showModal({
        title: '确认充值',
        content: `您将充值¥${this.rechargeForm.amount}，实际到账¥${this.totalAmount}，确认充值吗？`,
        success: (res) => {
          if (res.confirm) {
            this.processRecharge();
          }
        }
      });
    },
    
    // 处理充值
    processRecharge() {
      uni.showLoading({
        title: '支付中...'
      });
      
      // 模拟支付请求
      setTimeout(() => {
        uni.hideLoading();
        
        // 根据支付方式调用不同的支付接口
        if (this.rechargeForm.paymentMethod === 'wechat') {
          this.requestWechatPay();
        } else if (this.rechargeForm.paymentMethod === 'alipay') {
          this.requestAlipay();
        } else if (this.rechargeForm.paymentMethod === 'bank') {
          this.requestBankPay();
        }
      }, 1000);
    },
    
    // 请求微信支付
    requestWechatPay() {
      // 模拟微信支付
      uni.showLoading({
        title: '调起微信支付...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        
        // 模拟支付成功
        this.onPaymentSuccess();
      }, 1500);
    },
    
    // 请求支付宝支付
    requestAlipay() {
      // 模拟支付宝支付
      uni.showLoading({
        title: '调起支付宝...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        
        // 模拟支付成功
        this.onPaymentSuccess();
      }, 1500);
    },
    
    // 请求银行卡支付
    requestBankPay() {
      // 跳转到银行卡支付页面
      uni.navigateTo({
        url: `/pages/merchant/finance/bank-pay?amount=${this.rechargeForm.amount}`
      });
    },
    
    // 支付成功处理
    onPaymentSuccess() {
      uni.showToast({
        title: '充值成功',
        icon: 'success',
        duration: 2000
      });
      
      // 跳转到充值记录页面
      setTimeout(() => {
        uni.redirectTo({
          url: '/pages/merchant/finance/recharge-record'
        });
      }, 2000);
    }
  }
}
</script>

<style lang="scss" scoped>
.recharge-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 80px;
  }
  
  // 账户余额卡片
  .balance-card {
    margin: 10px;
    padding: 20px;
    background: linear-gradient(135deg, #FF9900, #FFB366);
    border-radius: 10px;
    color: #fff;
    
    .balance-header {
      margin-bottom: 15px;
      
      .balance-title {
        font-size: 16px;
        opacity: 0.9;
      }
    }
    
    .balance-amount {
      display: flex;
      align-items: baseline;
      
      .currency {
        font-size: 20px;
        margin-right: 5px;
      }
      
      .amount {
        font-size: 32px;
        font-weight: bold;
      }
    }
  }
  
  // 充值表单
  .recharge-form {
    margin: 10px;
    background-color: #fff;
    border-radius: 10px;
    padding: 15px;
    
    .form-item {
      margin-bottom: 20px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .form-label {
        font-size: 16px;
        font-weight: bold;
        color: #333;
        margin-bottom: 10px;
      }
      
      // 金额输入
      .amount-input {
        display: flex;
        align-items: center;
        border: 1px solid #e0e0e0;
        border-radius: 8px;
        padding: 12px 15px;
        margin-bottom: 15px;
        
        .currency-symbol {
          font-size: 18px;
          font-weight: bold;
          color: #333;
          margin-right: 5px;
        }
        
        input {
          flex: 1;
          font-size: 18px;
          font-weight: bold;
          color: #333;
        }
      }
      
      // 快捷金额
      .quick-amounts {
        display: flex;
        flex-wrap: wrap;
        gap: 10px;
        
        .quick-amount-item {
          flex: 1;
          min-width: calc(20% - 8px);
          padding: 10px 0;
          text-align: center;
          border: 1px solid #e0e0e0;
          border-radius: 8px;
          
          &.active {
            border-color: #FF9900;
            background-color: rgba(255, 153, 0, 0.05);
          }
          
          .amount-text {
            font-size: 14px;
            color: #333;
          }
        }
      }
      
      // 支付方式
      .payment-methods {
        .method-item {
          display: flex;
          align-items: center;
          padding: 15px;
          border: 1px solid #e0e0e0;
          border-radius: 8px;
          margin-bottom: 10px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          &.active {
            border-color: #FF9900;
            background-color: rgba(255, 153, 0, 0.05);
          }
          
          .method-icon {
            width: 40px;
            height: 40px;
            margin-right: 15px;
            
            image {
              width: 100%;
              height: 100%;
            }
          }
          
          .method-info {
            flex: 1;
            
            .method-name {
              display: block;
              font-size: 16px;
              color: #333;
              margin-bottom: 5px;
            }
            
            .method-desc {
              font-size: 12px;
              color: #999;
            }
          }
          
          .method-radio {
            radio {
              transform: scale(0.8);
            }
          }
        }
      }
      
      // 充值优惠
      .promotion-list {
        .promotion-item {
          position: relative;
          display: flex;
          align-items: center;
          padding: 15px;
          border: 1px solid #e0e0e0;
          border-radius: 8px;
          margin-bottom: 10px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          &.active {
            border-color: #FF9900;
            background-color: rgba(255, 153, 0, 0.05);
          }
          
          .promotion-tag {
            position: absolute;
            top: -1px;
            right: 30px;
            padding: 2px 8px;
            background-color: #FF9900;
            color: #fff;
            font-size: 10px;
            border-radius: 0 0 8px 8px;
          }
          
          .promotion-content {
            flex: 1;
            
            .promotion-condition {
              font-size: 14px;
              color: #333;
              margin-bottom: 5px;
            }
            
            .promotion-bonus {
              font-size: 16px;
              color: #FF9900;
              font-weight: bold;
            }
          }
          
          .promotion-radio {
            radio {
              transform: scale(0.8);
            }
          }
        }
      }
      
      // 充值说明
      .recharge-tips {
        .tip-item {
          display: flex;
          align-items: flex-start;
          margin-bottom: 8px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .tip-text {
            font-size: 12px;
            color: #666;
            margin-left: 5px;
            line-height: 1.5;
          }
        }
      }
      
      // 充值信息确认
      .recharge-summary {
        padding: 15px;
        background-color: #f9f9f9;
        border-radius: 8px;
        
        .summary-item {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 10px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          &.total {
            padding-top: 10px;
            border-top: 1px dashed #e0e0e0;
          }
          
          .summary-label {
            font-size: 14px;
            color: #666;
          }
          
          .summary-value {
            font-size: 16px;
            color: #333;
            font-weight: bold;
          }
          
          &.total .summary-value {
            color: #FF9900;
            font-size: 18px;
          }
        }
      }
    }
  }
  
  // 底部按钮
  .bottom-actions {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    padding: 15px;
    background-color: #fff;
    box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
    
    .recharge-btn {
      width: 100%;
      height: 50px;
      line-height: 50px;
      background-color: #FF9900;
      color: #fff;
      font-size: 16px;
      font-weight: bold;
      border-radius: 25px;
      border: none;
      
      &[disabled] {
        background-color: #ccc;
        color: #fff;
      }
    }
  }
}
</style>