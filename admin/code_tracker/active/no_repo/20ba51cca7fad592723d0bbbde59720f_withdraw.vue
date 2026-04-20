��<template>
  <view class="withdraw-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="提现"
    />
    
    <!-- 账户余额卡片 -->
    <view class="balance-card">
      <view class="card-title">可提现余额</view>
      <view class="balance-amount">
        <text class="currency">¥</text>
        <text class="amount">{{ availableBalance }}</text>
      </view>
      <view class="balance-info">
        <view class="info-item">
          <text class="info-label">冻结金额：</text>
          <text class="info-value">¥{{ frozenBalance }}</text>
        </view>
        <view class="info-item">
          <text class="info-label">累计收入：</text>
          <text class="info-value">¥{{ totalIncome }}</text>
        </view>
      </view>
    </view>
    
    <!-- 提现金额输入 -->
    <view class="withdraw-amount-section">
      <view class="section-title">提现金额</view>
      <view class="amount-input-card">
        <view class="input-wrapper">
          <text class="currency-symbol">¥</text>
          <input
            class="amount-input"
            v-model="withdrawAmount"
            type="digit"
            placeholder="请输入提现金额"
            @input="onAmountInput"
          />
        </view>
        <view class="amount-actions">
          <view class="action-btn" @click="setAmount('all')">全部提现</view>
          <view class="action-btn" @click="setAmount('half')">一半</view>
          <view class="action-btn" @click="setAmount('100')">100元</view>
          <view class="action-btn" @click="setAmount('500')">500元</view>
        </view>
      </view>
    </view>
    
    <!-- 提现方式选择 -->
    <view class="withdraw-method-section">
      <view class="section-title">提现方式</view>
      <view class="method-card">
        <view
          class="method-item"
          v-for="(method, index) in withdrawMethods"
          :key="index"
          :class="{ active: selectedMethodIndex === index }"
          @click="selectMethod(index)"
        >
          <view class="method-icon">
            <image :src="method.icon" mode="aspectFit"></image>
          </view>
          <view class="method-info">
            <view class="method-name">{{ method.name }}</view>
            <view class="method-desc">{{ method.desc }}</view>
            <view class="method-fee">手续费：{{ method.fee }}</view>
          </view>
          <view class="method-check">
            <radio
              :value="method.value"
              :checked="selectedMethodIndex === index"
              color="#007aff"
            />
          </view>
        </view>
      </view>
    </view>
    
    <!-- 提现账户信息 -->
    <view class="account-section" v-if="selectedMethod">
      <view class="section-title">提现账户</view>
      <view class="account-card">
        <!-- 银行卡 -->
        <template v-if="selectedMethod.value === 'bank'">
          <view class="bank-card" v-if="bankCard">
            <view class="card-info">
              <image class="bank-icon" :src="bankCard.icon" mode="aspectFit"></image>
              <view class="bank-info">
                <view class="bank-name">{{ bankCard.bankName }}</view>
                <view class="card-number">{{ bankCard.cardNumber }}</view>
              </view>
            </view>
            <view class="card-action" @click="selectBankCard">
              <text>更换</text>
            </view>
          </view>
          <view class="add-card" v-else @click="addBankCard">
            <uni-icons type="plus" size="20" color="#007aff"></uni-icons>
            <text>添加银行卡</text>
          </view>
        </template>
        
        <!-- 支付宝 -->
        <template v-else-if="selectedMethod.value === 'alipay'">
          <view class="alipay-card" v-if="alipayAccount">
            <view class="account-info">
              <image class="alipay-icon" src="/static/images/payment/alipay.png" mode="aspectFit"></image>
              <view class="account-detail">
                <view class="account-name">支付宝</view>
                <view class="account-number">{{ alipayAccount }}</view>
              </view>
            </view>
            <view class="account-action" @click="editAlipayAccount">
              <text>修改</text>
            </view>
          </view>
          <view class="add-account" v-else @click="addAlipayAccount">
            <uni-icons type="plus" size="20" color="#007aff"></uni-icons>
            <text>添加支付宝账号</text>
          </view>
        </template>
        
        <!-- 微信 -->
        <template v-else-if="selectedMethod.value === 'wechat'">
          <view class="wechat-card" v-if="wechatAccount">
            <view class="account-info">
              <image class="wechat-icon" src="/static/images/payment/wechat.png" mode="aspectFit"></image>
              <view class="account-detail">
                <view class="account-name">微信</view>
                <view class="account-number">{{ wechatAccount }}</view>
              </view>
            </view>
            <view class="account-action" @click="editWechatAccount">
              <text>修改</text>
            </view>
          </view>
          <view class="add-account" v-else @click="addWechatAccount">
            <uni-icons type="plus" size="20" color="#007aff"></uni-icons>
            <text>添加微信账号</text>
          </view>
        </template>
      </view>
    </view>
    
    <!-- 提现说明 -->
    <view class="withdraw-note-section">
      <view class="section-title">提现说明</view>
      <view class="note-card">
        <view class="note-item" v-for="(note, index) in withdrawNotes" :key="index">
          <text class="note-text">{{ note }}</text>
        </view>
      </view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <view class="withdraw-info">
        <text class="info-text">实际到账：</text>
        <text class="actual-amount">¥{{ actualAmount }}</text>
      </view>
      <view class="action-btn" :class="{ disabled: !canWithdraw }" @click="submitWithdraw">
        确认提现
      </view>
    </view>
  </view>
</template>

<script>
import deliveryApi from '@/api/delivery.js'

export default {
  data() {
    return {
      availableBalance: '0.00',
      frozenBalance: '0.00',
      totalIncome: '0.00',
      withdrawAmount: '',
      withdrawMethods: [
        {
          name: '银行卡',
          desc: '提现到银行卡',
          fee: '0.1%',
          icon: '/static/images/payment/bank.png',
          value: 'bank'
        },
        {
          name: '支付宝',
          desc: '提现到支付宝账户',
          fee: '0.1%',
          icon: '/static/images/payment/alipay.png',
          value: 'alipay'
        },
        {
          name: '微信',
          desc: '提现到微信账户',
          fee: '0.1%',
          icon: '/static/images/payment/wechat.png',
          value: 'wechat'
        }
      ],
      selectedMethodIndex: 0,
      bankCard: null,
      alipayAccount: '',
      wechatAccount: '',
      withdrawNotes: [
        '1. 提现金额需大于等于1元',
        '2. 单笔提现上限为50000元',
        '3. 提现将在1-3个工作日内到账',
        '4. 提现手续费按实际提现金额收取',
        '5. 节假日期间提现可能延迟到账'
      ]
    }
  },
  computed: {
    // 选中的提现方式
    selectedMethod() {
      return this.withdrawMethods[this.selectedMethodIndex] || null
    },
    
    // 实际到账金额
    actualAmount() {
      if (!this.withdrawAmount || parseFloat(this.withdrawAmount) <= 0) {
        return '0.00'
      }
      
      const amount = parseFloat(this.withdrawAmount)
      const feeRate = 0.001 // 0.1%手续费
      const fee = amount * feeRate
      const actualAmount = amount - fee
      
      return actualAmount.toFixed(2)
    },
    
    // 是否可以提现
    canWithdraw() {
      if (!this.withdrawAmount || parseFloat(this.withdrawAmount) <= 0) {
        return false
      }
      
      const amount = parseFloat(this.withdrawAmount)
      const balance = parseFloat(this.availableBalance.toString().replace(/,/g, ''))
      
      if (amount > balance) {
        return false
      }
      
      if (!this.selectedMethod) {
        return false
      }
      
      // 验证提现账户
      if (this.selectedMethod.value === 'bank' && !this.bankCard) {
        // Allow select/add bank card logic, currently returning false if not set
        return false
      }
      
      if (this.selectedMethod.value === 'alipay' && !this.alipayAccount) {
         // return false // Relaxing for now as we might need to add one
      }
      
      if (this.selectedMethod.value === 'wechat' && !this.wechatAccount) {
         // return false
      }
      
      return true
    }
  },
  onLoad() {
    this.loadWithdrawInfo()
    this.loadDefaultBankCard()
    uni.$on('selectBankCard', (card) => {
        this.bankCard = card;
    })
  },
  onUnload() {
    uni.$off('selectBankCard')
  },
  methods: {
    // 加载提现信息
    loadWithdrawInfo() {
      deliveryApi.getIncomeOverview().then(res => {
          this.availableBalance = res.availableBalance || res.available_balance || '0.00';
          this.frozenBalance = res.frozenBalance || res.frozen_balance || '0.00';
          this.totalIncome = res.totalIncome || res.total_income || '0.00';
      });
    },

    // 加载默认银行卡
    loadDefaultBankCard() {
        deliveryApi.getBankCardList().then(res => {
            const list = Array.isArray(res) ? res : (res.list || []);
            if (list.length > 0) {
                // 找默认卡，没有则取第一张
                this.bankCard = list.find(item => item.isDefault) || list[0];
            }
        });
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 金额输入
    onAmountInput(e) {
      let value = e.detail.value
      
      // 限制只能输入数字和小数点
      value = value.replace(/[^\d.]/g, '')
      
      // 限制只能有一个小数点
      const dotIndex = value.indexOf('.')
      if (dotIndex !== -1) {
        value = value.substring(0, dotIndex + 1) + value.substring(dotIndex + 1).replace(/\./g, '')
      }
      
      // 限制小数点后两位
      if (dotIndex !== -1 && value.length > dotIndex + 3) {
        value = value.substring(0, dotIndex + 3)
      }
      
      // 限制最大金额
      const balance = parseFloat(this.availableBalance.toString().replace(/,/g, ''))
      if (parseFloat(value) > balance) {
        value = balance.toString()
      }
      
      this.withdrawAmount = value
    },
    
    // 设置提现金额
    setAmount(type) {
      const balance = parseFloat(this.availableBalance.toString().replace(/,/g, ''))
      
      switch (type) {
        case 'all':
          this.withdrawAmount = balance.toString()
          break
        case 'half':
          this.withdrawAmount = (balance / 2).toFixed(2)
          break
        case '100':
          this.withdrawAmount = '100'
          break
        case '500':
          this.withdrawAmount = '500'
          break
      }
    },
    
    // 选择提现方式
    selectMethod(index) {
      this.selectedMethodIndex = index
      if (this.withdrawMethods[index].value === 'bank' && !this.bankCard) {
          this.loadDefaultBankCard();
      }
    },
    
    // 选择银行卡
    selectBankCard() {
      uni.navigateTo({
        url: '/pages/delivery/income/bank-card-list?mode=select'
      })
    },
    
    // 添加银行卡
    addBankCard() {
      uni.navigateTo({
        url: '/pages/delivery/income/add-bank-card'
      })
    },
    
    // 编辑支付宝账号
    editAlipayAccount() {
      uni.navigateTo({
        url: '/pages/delivery/income/edit-alipay'
      })
    },
    
    // 添加支付宝账号
    addAlipayAccount() {
      uni.navigateTo({
        url: '/pages/delivery/income/add-alipay'
      })
    },
    
    // 编辑微信账号
    editWechatAccount() {
      uni.navigateTo({
        url: '/pages/delivery/income/edit-wechat'
      })
    },
    
    // 添加微信账号
    addWechatAccount() {
      uni.navigateTo({
        url: '/pages/delivery/income/add-wechat'
      })
    },
    
    // 提交提现申请
    submitWithdraw() {
      if (!this.canWithdraw) {
        return
      }
      
      // 验证提现金额
      const amount = parseFloat(this.withdrawAmount)
      if (amount < 1) {
        uni.showToast({
          title: '提现金额不能小于1元',
          icon: 'none'
        })
        return
      }
      
      // 显示确认弹窗
      let accountInfo = ''
      if (this.selectedMethod.value === 'bank') {
        accountInfo = `银行卡：${this.bankCard ? this.bankCard.bankName : ''}(${this.bankCard ? this.bankCard.cardNumber : ''})`
      } else if (this.selectedMethod.value === 'alipay') {
        accountInfo = `支付宝：${this.alipayAccount}`
      } else if (this.selectedMethod.value === 'wechat') {
        accountInfo = `微信：${this.wechatAccount}`
      }
      
      uni.showModal({
        title: '确认提现',
        content: `提现金额：¥${this.withdrawAmount}\n实际到账：¥${this.actualAmount}\n提现方式：${this.selectedMethod.name}\n${accountInfo}`,
        success: (res) => {
          if (res.confirm) {
            this.doWithdraw()
          }
        }
      })
    },
    
    // 执行提现
    doWithdraw() {
      uni.showLoading({ title: '提交中...' })
      
      const withdrawData = {
        amount: parseFloat(this.withdrawAmount),
        actualAmount: parseFloat(this.actualAmount),
        method: this.selectedMethod.value,
        accountInfo: this.getAccountInfo()
      }
      
      deliveryApi.applyWithdraw(withdrawData).then(() => {
          uni.hideLoading();
          uni.showToast({ title: '提现申请已提交', icon: 'success' });
          setTimeout(() => {
              uni.redirectTo({ url: '/pages/delivery/income/withdraw-record' });
          }, 1500);
      }).catch(() => {
          uni.hideLoading();
      });
    },
    
    // 获取账户信息
    getAccountInfo() {
      if (this.selectedMethod.value === 'bank') {
        return this.bankCard
      } else if (this.selectedMethod.value === 'alipay') {
        return this.alipayAccount
      } else if (this.selectedMethod.value === 'wechat') {
        return this.wechatAccount
      }
      return null
    }
  }
}
</script>

<style lang="scss" scoped>
.withdraw-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 140rpx;
}

// 账户余额卡片
.balance-card {
  margin: 20rpx 30rpx;
  background: linear-gradient(135deg, #007aff, #5ac8fa);
  border-radius: 20rpx;
  padding: 40rpx 30rpx;
  color: #fff;
  
  .card-title {
    font-size: 28rpx;
    opacity: 0.9;
    margin-bottom: 20rpx;
  }
  
  .balance-amount {
    display: flex;
    align-items: baseline;
    margin-bottom: 30rpx;
    
    .currency {
      font-size: 36rpx;
      margin-right: 8rpx;
    }
    
    .amount {
      font-size: 60rpx;
      font-weight: bold;
    }
  }
  
  .balance-info {
    display: flex;
    justify-content: space-between;
    
    .info-item {
      .info-label {
        font-size: 24rpx;
        opacity: 0.8;
      }
      
      .info-value {
        font-size: 26rpx;
        font-weight: bold;
      }
    }
  }
}

// 通用区块标题
.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin: 40rpx 30rpx 20rpx;
}

// 提现金额输入
.withdraw-amount-section {
  .amount-input-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .input-wrapper {
      display: flex;
      align-items: center;
      border-bottom: 1rpx solid #f0f0f0;
      padding-bottom: 20rpx;
      margin-bottom: 20rpx;
      
      .currency-symbol {
        font-size: 40rpx;
        color: #333;
        margin-right: 10rpx;
      }
      
      .amount-input {
        flex: 1;
        font-size: 40rpx;
        color: #333;
        font-weight: bold;
      }
    }
    
    .amount-actions {
      display: flex;
      
      .action-btn {
        flex: 1;
        height: 60rpx;
        background-color: #f5f5f5;
        border-radius: 30rpx;
        display: flex;
        justify-content: center;
        align-items: center;
        font-size: 26rpx;
        color: #666;
        margin-right: 15rpx;
        
        &:last-child {
          margin-right: 0;
        }
      }
    }
  }
}

// 提现方式选择
.withdraw-method-section {
  .method-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 20rpx 0;
    
    .method-item {
      display: flex;
      align-items: center;
      padding: 25rpx 30rpx;
      
      &:not(:last-child) {
        border-bottom: 1rpx solid #f0f0f0;
      }
      
      &.active {
        background-color: rgba(0, 122, 255, 0.05);
      }
      
      .method-icon {
        width: 60rpx;
        height: 60rpx;
        margin-right: 20rpx;
        
        image {
          width: 100%;
          height: 100%;
        }
      }
      
      .method-info {
        flex: 1;
        
        .method-name {
          font-size: 30rpx;
          color: #333;
          margin-bottom: 8rpx;
          font-weight: bold;
        }
        
        .method-desc {
          font-size: 26rpx;
          color: #666;
          margin-bottom: 8rpx;
        }
        
        .method-fee {
          font-size: 24rpx;
          color: #ff9500;
        }
      }
      
      .method-check {
        margin-left: 20rpx;
      }
    }
  }
}

// 提现账户信息
.account-section {
  .account-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    // 银行卡
    .bank-card {
      display: flex;
      align-items: center;
      justify-content: space-between;
      
      .card-info {
        display: flex;
        align-items: center;
        
        .bank-icon {
          width: 60rpx;
          height: 60rpx;
          margin-right: 20rpx;
        }
        
        .bank-info {
          .bank-name {
            font-size: 30rpx;
            color: #333;
            margin-bottom: 8rpx;
            font-weight: bold;
          }
          
          .card-number {
            font-size: 26rpx;
            color: #666;
          }
        }
      }
      
      .card-action {
        padding: 10rpx 20rpx;
        background-color: #f5f5f5;
        border-radius: 30rpx;
        font-size: 26rpx;
        color: #007aff;
      }
    }
    
    // 支付宝
    .alipay-card {
      display: flex;
      align-items: center;
      justify-content: space-between;
      
      .account-info {
        display: flex;
        align-items: center;
        
        .alipay-icon {
          width: 60rpx;
          height: 60rpx;
          margin-right: 20rpx;
        }
        
        .account-detail {
          .account-name {
            font-size: 30rpx;
            color: #333;
            margin-bottom: 8rpx;
            font-weight: bold;
          }
          
          .account-number {
            font-size: 26rpx;
            color: #666;
          }
        }
      }
      
      .account-action {
        padding: 10rpx 20rpx;
        background-color: #f5f5f5;
        border-radius: 30rpx;
        font-size: 26rpx;
        color: #007aff;
      }
    }
    
    // 微信
    .wechat-card {
      display: flex;
      align-items: center;
      justify-content: space-between;
      
      .account-info {
        display: flex;
        align-items: center;
        
        .wechat-icon {
          width: 60rpx;
          height: 60rpx;
          margin-right: 20rpx;
        }
        
        .account-detail {
          .account-name {
            font-size: 30rpx;
            color: #333;
            margin-bottom: 8rpx;
            font-weight: bold;
          }
          
          .account-number {
            font-size: 26rpx;
            color: #666;
          }
        }
      }
      
      .account-action {
        padding: 10rpx 20rpx;
        background-color: #f5f5f5;
        border-radius: 30rpx;
        font-size: 26rpx;
        color: #007aff;
      }
    }
    
    // 添加账户
    .add-card, .add-account {
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 40rpx 0;
      
      text {
        font-size: 30rpx;
        color: #007aff;
        margin-left: 10rpx;
      }
    }
  }
}

// 提现说明
.withdraw-note-section {
  .note-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .note-item {
      margin-bottom: 15rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .note-text {
        font-size: 26rpx;
        color: #666;
        line-height: 1.5;
      }
    }
  }
}

// 底部操作按钮
.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  padding: 20rpx 30rpx 40rpx;
  display: flex;
  align-items: center;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  
  .withdraw-info {
    flex: 1;
    
    .info-text {
      font-size: 28rpx;
      color: #666;
    }
    
    .actual-amount {
      font-size: 32rpx;
      color: #ff9500;
      font-weight: bold;
    }
  }
  
  .action-btn {
    width: 240rpx;
    height: 80rpx;
    background-color: #007aff;
    color: #fff;
    border-radius: 40rpx;
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 30rpx;
    
    &.disabled {
      background-color: #ccc;
    }
  }
}
</style>�G *cascade08�G�H*cascade08�H�J *cascade08�J�J*cascade08�J�J *cascade08�J�K*cascade08�K�K *cascade08�K�K*cascade08�K�K *cascade08�K�K*cascade08�K�K *cascade08�K�K*cascade08�K�K *cascade08�K�K*cascade08�K�K *cascade08�K�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�L *cascade08�L�L*cascade08�L�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�M*cascade08�M�M *cascade08�M�N*cascade08�N�N *cascade08�N�N*cascade08�N�N *cascade08�N�N*cascade08�N�N *cascade08�N�N*cascade08�N�N *cascade08�N�N*cascade08�N�N *cascade08�N�N*cascade08�N�N *cascade08�N�N*cascade08�N�N *cascade08�N�N*cascade08�N�N *cascade08�N�N*cascade08�N�N *cascade08�N�N*cascade08�N�N *cascade08�N�N*cascade08�N�Z *cascade08�Z�[*cascade08�[�\ *cascade08�\�\*cascade08�\�� *cascade082@file:///d:/erandRunning-front/pages/delivery/income/withdraw.vue