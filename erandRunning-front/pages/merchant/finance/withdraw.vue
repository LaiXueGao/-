<template>
  <view class="withdraw-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="提现"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
    <view class="container">
      <!-- 账户余额卡片 -->
      <view class="balance-card">
        <view class="balance-header">
          <text class="balance-title">可提现余额</text>
        </view>
        <view class="balance-amount">
          <text class="currency">¥</text>
          <text class="amount">{{ balanceData.availableAmount }}</text>
        </view>
        <view class="balance-tips">
          <text class="tips-text">冻结金额：¥{{ balanceData.frozenAmount }}</text>
        </view>
      </view>
      
      <!-- 提现表单 -->
      <view class="withdraw-form">
        <!-- 提现金额 -->
        <view class="form-item">
          <view class="form-label">提现金额</view>
          <view class="amount-input">
            <text class="currency-symbol">¥</text>
            <input 
              type="digit" 
              v-model="withdrawForm.amount" 
              placeholder="请输入提现金额"
              @input="onAmountInput"
            />
          </view>
          <view class="amount-actions">
            <text class="action-btn" @click="withdrawAll">全部提现</text>
          </view>
        </view>
        
        <!-- 提现方式 -->
        <view class="form-item">
          <view class="form-label">提现方式</view>
          <view class="withdraw-methods">
            <view 
              class="method-item" 
              :class="{ active: withdrawForm.method === item.value }"
              v-for="(item, index) in withdrawMethods" 
              :key="index"
              @click="selectMethod(item.value)"
            >
              <view class="method-icon">
                <image :src="item.icon" mode="aspectFit"></image>
              </view>
              <view class="method-info">
                <text class="method-name">{{ item.name }}</text>
                <text class="method-desc">{{ item.desc }}</text>
              </view>
              <view class="method-radio">
                <radio :value="item.value" :checked="withdrawForm.method === item.value" />
              </view>
            </view>
          </view>
        </view>
        
        <!-- 提现账户 -->
        <view class="form-item" v-if="withdrawForm.method">
          <view class="form-label">提现账户</view>
          <view class="account-selector" @click="showAccountSelector">
            <view class="account-info" v-if="selectedAccount">
              <view class="account-bank">{{ selectedAccount.bankName }}</view>
              <view class="account-number">{{ selectedAccount.accountNumber }}</view>
            </view>
            <view class="account-placeholder" v-else>
              <text>请选择提现账户</text>
            </view>
            <uni-icons type="right" size="16" color="#999"></uni-icons>
          </view>
        </view>
        
        <!-- 提现说明 -->
        <view class="form-item">
          <view class="form-label">提现说明</view>
          <view class="withdraw-tips">
            <view class="tip-item">
              <uni-icons type="info" size="14" color="#FF9900"></uni-icons>
              <text class="tip-text">单笔提现金额最低{{ minAmount }}元，最高{{ maxAmount }}元</text>
            </view>
            <view class="tip-item">
              <uni-icons type="info" size="14" color="#FF9900"></uni-icons>
              <text class="tip-text">提现手续费{{ feeRate }}%，最低{{ minFee }}元</text>
            </view>
            <view class="tip-item">
              <uni-icons type="info" size="14" color="#FF9900"></uni-icons>
              <text class="tip-text">工作日提现预计2小时内到账，节假日可能延迟</text>
            </view>
          </view>
        </view>
        
        <!-- 提现信息确认 -->
        <view class="withdraw-summary" v-if="withdrawForm.amount && selectedAccount">
          <view class="summary-item">
            <text class="summary-label">提现金额</text>
            <text class="summary-value">¥{{ withdrawForm.amount }}</text>
          </view>
          <view class="summary-item">
            <text class="summary-label">手续费</text>
            <text class="summary-value">¥{{ withdrawFee }}</text>
          </view>
          <view class="summary-item total">
            <text class="summary-label">实际到账</text>
            <text class="summary-value">¥{{ actualAmount }}</text>
          </view>
        </view>
      </view>
      
      <!-- 底部按钮 -->
      <view class="bottom-actions">
        <button class="withdraw-btn" :disabled="!canWithdraw" @click="submitWithdraw">确认提现</button>
      </view>
    </view>
    
    <!-- 账户选择弹窗 -->
    <uni-popup ref="accountPopup" type="bottom">
      <view class="account-popup">
        <view class="popup-header">
          <text class="popup-title">选择提现账户</text>
          <view class="popup-close" @click="closeAccountSelector">
            <uni-icons type="close" size="20" color="#999"></uni-icons>
          </view>
        </view>
        <view class="account-list">
          <view 
            class="account-item" 
            v-for="(item, index) in accountList" 
            :key="index"
            @click="selectAccount(item)"
          >
            <view class="account-bank-icon">
              <image :src="item.bankIcon" mode="aspectFit"></image>
            </view>
            <view class="account-details">
              <view class="account-bank-name">{{ item.bankName }}</view>
              <view class="account-number">{{ item.accountNumber }}</view>
              <view class="account-name">{{ item.accountName }}</view>
            </view>
            <view class="account-select">
              <radio :value="item.id" :checked="selectedAccount && selectedAccount.id === item.id" />
            </view>
          </view>
          <view class="add-account" @click="goToAddAccount">
            <uni-icons type="plus" size="20" color="#FF9900"></uni-icons>
            <text class="add-text">添加银行卡</text>
          </view>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 账户余额数据
      balanceData: {
        availableAmount: '5,680.50',
        frozenAmount: '320.00'
      },
      
      // 提现表单
      withdrawForm: {
        amount: '',
        method: '',
        accountId: ''
      },
      
      // 提现方式列表
      withdrawMethods: [
        {
          value: 'bank',
          name: '银行卡',
          desc: '2小时内到账',
          icon: '/static/images/bank-icon.png'
        },
        {
          value: 'alipay',
          name: '支付宝',
          desc: '实时到账',
          icon: '/static/images/alipay-icon.png'
        },
        {
          value: 'wechat',
          name: '微信',
          desc: '实时到账',
          icon: '/static/images/wechat-icon.png'
        }
      ],
      
      // 选中的账户
      selectedAccount: null,
      
      // 账户列表
      accountList: [
        {
          id: '1',
          bankName: '中国工商银行',
          bankIcon: '/static/images/icbc-icon.png',
          accountNumber: '尾号 8866',
          accountName: '张三',
          type: 'bank'
        },
        {
          id: '2',
          bankName: '中国建设银行',
          bankIcon: '/static/images/ccb-icon.png',
          accountNumber: '尾号 3456',
          accountName: '张三',
          type: 'bank'
        },
        {
          id: '3',
          bankName: '支付宝',
          bankIcon: '/static/images/alipay-icon.png',
          accountNumber: '138****8888',
          accountName: '张三',
          type: 'alipay'
        }
      ],
      
      // 提现限制
      minAmount: 1,
      maxAmount: 50000,
      feeRate: 0.1,
      minFee: 1
    }
  },
  
  computed: {
    // 提现手续费
    withdrawFee() {
      if (!this.withdrawForm.amount) return '0.00';
      
      const amount = parseFloat(this.withdrawForm.amount);
      const fee = amount * this.feeRate / 100;
      
      return fee > this.minFee ? fee.toFixed(2) : this.minFee.toFixed(2);
    },
    
    // 实际到账金额
    actualAmount() {
      if (!this.withdrawForm.amount) return '0.00';
      
      const amount = parseFloat(this.withdrawForm.amount);
      const fee = parseFloat(this.withdrawFee);
      
      return (amount - fee).toFixed(2);
    },
    
    // 是否可以提现
    canWithdraw() {
      if (!this.withdrawForm.amount) return false;
      if (!this.withdrawForm.method) return false;
      if (!this.selectedAccount) return false;
      
      const amount = parseFloat(this.withdrawForm.amount);
      const availableAmount = parseFloat(this.balanceData.availableAmount.replace(',', ''));
      
      return amount >= this.minAmount && amount <= this.maxAmount && amount <= availableAmount;
    }
  },
  
  onLoad() {
    // 加载账户数据
    this.loadAccountData();
  },
  
  methods: {
    // 加载账户数据
    loadAccountData() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 更新余额数据
        this.balanceData = {
          availableAmount: '5,680.50',
          frozenAmount: '320.00'
        };
        
        // 更新账户列表
        this.accountList = [
          {
            id: '1',
            bankName: '中国工商银行',
            bankIcon: '/static/images/icbc-icon.png',
            accountNumber: '尾号 8866',
            accountName: '张三',
            type: 'bank'
          },
          {
            id: '2',
            bankName: '中国建设银行',
            bankIcon: '/static/images/ccb-icon.png',
            accountNumber: '尾号 3456',
            accountName: '张三',
            type: 'bank'
          },
          {
            id: '3',
            bankName: '支付宝',
            bankIcon: '/static/images/alipay-icon.png',
            accountNumber: '138****8888',
            accountName: '张三',
            type: 'alipay'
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
      
      this.withdrawForm.amount = value;
    },
    
    // 全部提现
    withdrawAll() {
      const availableAmount = parseFloat(this.balanceData.availableAmount.replace(',', ''));
      this.withdrawForm.amount = availableAmount.toFixed(2);
    },
    
    // 选择提现方式
    selectMethod(method) {
      this.withdrawForm.method = method;
      this.selectedAccount = null;
      this.withdrawForm.accountId = '';
    },
    
    // 显示账户选择器
    showAccountSelector() {
      this.$refs.accountPopup.open();
    },
    
    // 关闭账户选择器
    closeAccountSelector() {
      this.$refs.accountPopup.close();
    },
    
    // 选择账户
    selectAccount(account) {
      this.selectedAccount = account;
      this.withdrawForm.accountId = account.id;
      this.closeAccountSelector();
    },
    
    // 跳转到添加账户页面
    goToAddAccount() {
      this.closeAccountSelector();
      uni.navigateTo({
        url: '/pages/merchant/finance/add-account'
      });
    },
    
    // 提交提现申请
    submitWithdraw() {
      if (!this.canWithdraw) return;
      
      uni.showModal({
        title: '确认提现',
        content: `您将提现¥${this.withdrawForm.amount}到${this.selectedAccount.bankName}，实际到账¥${this.actualAmount}，确认提现吗？`,
        success: (res) => {
          if (res.confirm) {
            this.processWithdraw();
          }
        }
      });
    },
    
    // 处理提现
    processWithdraw() {
      uni.showLoading({
        title: '提交中...'
      });
      
      // 模拟API请求
      setTimeout(() => {
        uni.hideLoading();
        
        uni.showToast({
          title: '提现申请已提交',
          icon: 'success',
          duration: 2000
        });
        
        // 跳转到提现记录页面
        setTimeout(() => {
          uni.redirectTo({
            url: '/pages/merchant/finance/withdraw-record'
          });
        }, 2000);
      }, 1500);
    }
  }
}
</script>

<style lang="scss" scoped>
.withdraw-page {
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
    
    .balance-tips {
      .tips-text {
        font-size: 14px;
        opacity: 0.8;
      }
    }
  }
  
  // 提现表单
  .withdraw-form {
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
        margin-bottom: 10px;
        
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
      
      .amount-actions {
        display: flex;
        justify-content: flex-end;
        
        .action-btn {
          font-size: 14px;
          color: #FF9900;
        }
      }
      
      // 提现方式
      .withdraw-methods {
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
      
      // 账户选择器
      .account-selector {
        display: flex;
        align-items: center;
        padding: 15px;
        border: 1px solid #e0e0e0;
        border-radius: 8px;
        
        .account-info {
          flex: 1;
          
          .account-bank {
            font-size: 16px;
            color: #333;
            margin-bottom: 5px;
          }
          
          .account-number {
            font-size: 14px;
            color: #666;
          }
        }
        
        .account-placeholder {
          flex: 1;
          color: #999;
        }
      }
      
      // 提现说明
      .withdraw-tips {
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
      
      // 提现信息确认
      .withdraw-summary {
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
    
    .withdraw-btn {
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
  
  // 账户选择弹窗
  .account-popup {
    background-color: #fff;
    border-radius: 10px 10px 0 0;
    max-height: 70vh;
    
    .popup-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 15px 20px;
      border-bottom: 1px solid #f0f0f0;
      
      .popup-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .popup-close {
        width: 30px;
        height: 30px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
    
    .account-list {
      max-height: 50vh;
      overflow-y: auto;
      
      .account-item {
        display: flex;
        align-items: center;
        padding: 15px 20px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .account-bank-icon {
          width: 40px;
          height: 40px;
          margin-right: 15px;
          
          image {
            width: 100%;
            height: 100%;
          }
        }
        
        .account-details {
          flex: 1;
          
          .account-bank-name {
            font-size: 16px;
            color: #333;
            margin-bottom: 5px;
          }
          
          .account-number {
            font-size: 14px;
            color: #666;
            margin-bottom: 5px;
          }
          
          .account-name {
            font-size: 12px;
            color: #999;
          }
        }
        
        .account-select {
          radio {
            transform: scale(0.8);
          }
        }
      }
      
      .add-account {
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 15px 20px;
        border-top: 1px solid #f0f0f0;
        
        .add-text {
          font-size: 14px;
          color: #FF9900;
          margin-left: 5px;
        }
      }
    }
  }
}
</style>