�x<template>
  <view class="add-bank-card-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="添加银行卡"
    />
    
    <!-- 表单内容 -->
    <view class="form-content">
      <!-- 银行选择 -->
      <view class="form-item">
        <view class="item-label">选择银行</view>
        <view class="item-content" @click="showBankPicker">
          <text class="content-text" :class="{ placeholder: !selectedBank }">
            {{ selectedBank ? selectedBank.name : '请选择银行' }}
          </text>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      
      <!-- 持卡人姓名 -->
      <view class="form-item">
        <view class="item-label">持卡人姓名</view>
        <view class="item-content">
          <input
            class="content-input"
            v-model="cardData.holderName"
            placeholder="请输入持卡人姓名"
            maxlength="20"
          />
        </view>
      </view>
      
      <!-- 银行卡号 -->
      <view class="form-item">
        <view class="item-label">银行卡号</view>
        <view class="item-content">
          <input
            class="content-input"
            v-model="cardData.cardNumber"
            type="number"
            placeholder="请输入银行卡号"
            maxlength="19"
            @input="onCardNumberInput"
          />
        </view>
      </view>
      
      <!-- 开户行信息 -->
      <view class="form-item">
        <view class="item-label">开户行信息</view>
        <view class="item-content">
          <input
            class="content-input"
            v-model="cardData.branchName"
            placeholder="请输入开户行信息（选填）"
            maxlength="50"
          />
        </view>
      </view>
      
      <!-- 手机号 -->
      <view class="form-item">
        <view class="item-label">手机号</view>
        <view class="item-content">
          <input
            class="content-input"
            v-model="cardData.phoneNumber"
            type="number"
            placeholder="请输入银行预留手机号"
            maxlength="11"
          />
        </view>
      </view>
      
      <!-- 验证码 -->
      <view class="form-item">
        <view class="item-label">验证码</view>
        <view class="item-content with-btn">
          <input
            class="content-input"
            v-model="cardData.verifyCode"
            type="number"
            placeholder="请输入验证码"
            maxlength="6"
          />
          <view
            class="verify-btn"
            :class="{ disabled: !canSendCode || countdown > 0 }"
            @click="sendVerifyCode"
          >
            {{ countdown > 0 ? `${countdown}s后重发` : '获取验证码' }}
          </view>
        </view>
      </view>
      
      <!-- 设为默认银行卡 -->
      <view class="form-item switch-item">
        <view class="item-label">设为默认银行卡</view>
        <view class="item-content">
          <switch
            :checked="cardData.isDefault"
            @change="onDefaultChange"
            color="#007aff"
          />
        </view>
      </view>
    </view>
    
    <!-- 安全提示 -->
    <view class="security-tips">
      <view class="tips-title">安全提示</view>
      <view class="tips-content">
        <view class="tip-item">1. 请确保银行卡信息准确无误</view>
        <view class="tip-item">2. 提现资金将转入此银行卡账户</view>
        <view class="tip-item">3. 银行卡信息将被加密存储</view>
        <view class="tip-item">4. 如有疑问请联系客服</view>
      </view>
    </view>
    
    <!-- 底部按钮 -->
    <view class="bottom-actions">
      <view
        class="submit-btn"
        :class="{ disabled: !canSubmit }"
        @click="submitCard"
      >
        确认添加
      </view>
    </view>
    
    <!-- 银行选择弹窗 (Custom Implementation) -->
    <view class="custom-popup-mask" v-if="isBankPickerVisible" @click="closeBankPicker">
      <view class="bank-picker-popup" @click.stop>
        <view class="popup-header">
          <view class="header-btn" @click="closeBankPicker">取消</view>
          <view class="header-title">选择银行</view>
          <view class="header-btn confirm" @click="confirmBankPicker">确定</view>
        </view>
        <view class="popup-content">
          <view class="bank-list">
            <view
              class="bank-item"
              v-for="(bank, index) in bankList"
              :key="index"
              :class="{ active: tempSelectedBankIndex === index }"
              @click="selectBank(index)"
            >
              <image class="bank-icon" :src="bank.icon" mode="aspectFit"></image>
              <text class="bank-name">{{ bank.name }}</text>
              <view class="bank-check" v-if="tempSelectedBankIndex === index">
                <uni-icons type="checkmarkempty" size="16" color="#007aff"></uni-icons>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import deliveryApi from '@/api/delivery.js'

export default {
  data() {
    return {
      cardData: {
        holderName: '',
        cardNumber: '',
        branchName: '',
        phoneNumber: '',
        verifyCode: '',
        isDefault: false
      },
      selectedBank: null,
      tempSelectedBankIndex: -1,
      isBankPickerVisible: false, // Control visibility manually
      bankList: [
        { name: '中国工商银行', icon: '/static/images/bank/icbc.png', code: 'ICBC' },
        { name: '中国建设银行', icon: '/static/images/bank/ccb.png', code: 'CCB' },
        { name: '中国农业银行', icon: '/static/images/bank/abc.png', code: 'ABC' },
        { name: '中国银行', icon: '/static/images/bank/boc.png', code: 'BOC' },
        { name: '交通银行', icon: '/static/images/bank/bcm.png', code: 'BCM' },
        { name: '招商银行', icon: '/static/images/bank/cmb.png', code: 'CMB' },
        { name: '中信银行', icon: '/static/images/bank/citic.png', code: 'CITIC' },
        { name: '光大银行', icon: '/static/images/bank/ceb.png', code: 'CEB' },
        { name: '民生银行', icon: '/static/images/bank/cmbc.png', code: 'CMBC' },
        { name: '平安银行', icon: '/static/images/bank/pab.png', code: 'PAB' },
        { name: '浦发银行', icon: '/static/images/bank/spdb.png', code: 'SPDB' },
        { name: '兴业银行', icon: '/static/images/bank/ib.png', code: 'IB' }
      ],
      countdown: 0,
      timer: null
    }
  },
  // ... existing computed and lifecycle ...
  computed: {
    // 是否可以发送验证码
    canSendCode() {
      return this.cardData.phoneNumber && /^1[3-9]\d{9}$/.test(this.cardData.phoneNumber)
    },
    
    // 是否可以提交
    canSubmit() {
      return (
        this.selectedBank &&
        this.cardData.holderName.trim() &&
        this.cardData.cardNumber.trim() &&
        this.cardData.phoneNumber.trim() &&
        this.cardData.verifyCode.trim() &&
        this.cardData.cardNumber.length >= 16 &&
        this.cardData.verifyCode.length === 6
      )
    }
  },
  onLoad() {
    // 如果有默认手机号，自动填充
    this.loadUserInfo()
  },
  onUnload() {
    // 清除倒计时
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    // 加载用户信息
    loadUserInfo() {
      // 实际项目中应该调用API获取用户信息
      // 这里使用模拟数据
      this.cardData.phoneNumber = '13800138000'
    },
    
    // 银行卡号输入
    onCardNumberInput(e) {
      let value = e.detail.value
      // 只保留数字
      value = value.replace(/\D/g, '')
      // 格式化银行卡号（每4位加一个空格）
      if (value.length > 0) {
        value = value.replace(/(\d{4})(?=\d)/g, '$1 ')
      }
      this.cardData.cardNumber = value
    },
    
    // 显示银行选择器
    showBankPicker() {
      this.isBankPickerVisible = true
    },
    
    // 关闭银行选择器
    closeBankPicker() {
      console.log('Closing bank picker');
      this.isBankPickerVisible = false;
    },
    
    // 选择银行
    selectBank(index) {
      this.tempSelectedBankIndex = index
    },
    
    // 确认选择银行
    confirmBankPicker() {
      if (this.tempSelectedBankIndex >= 0) {
        this.selectedBank = this.bankList[this.tempSelectedBankIndex]
      }
      this.closeBankPicker()
    },
    
    // 发送验证码
    sendVerifyCode() {
        // ... same as before
      if (!this.canSendCode || this.countdown > 0) {
        return
      }
      uni.showLoading({ title: '发送中...' })
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({ title: '验证码已发送', icon: 'success' })
        this.countdown = 60
        this.timer = setInterval(() => {
          this.countdown--
          if (this.countdown <= 0) {
            clearInterval(this.timer)
            this.timer = null
          }
        }, 1000)
      }, 1000)
    },
    
    // 默认银行卡切换
    onDefaultChange(e) {
      this.cardData.isDefault = e.detail.value
    },
    
    // 提交银行卡信息
    submitCard() {
        // ... same as before
      if (!this.canSubmit) return
      
      const cardNumber = this.cardData.cardNumber.replace(/\s/g, '')
      if (!this.validateCardNumber(cardNumber)) {
        uni.showToast({ title: '银行卡号格式不正确', icon: 'none' })
        return
      }
      
      uni.showModal({
        title: '确认添加',
        content: `银行：${this.selectedBank.name}\n持卡人：${this.cardData.holderName}\n卡号：**** **** **** ${cardNumber.slice(-4)}`,
        success: (res) => {
          if (res.confirm) {
            this.doSubmitCard(cardNumber)
          }
        }
      })
    },
    
    // 执行提交
    doSubmitCard(cardNumber) {
        // ... same as before
      uni.showLoading({ title: '提交中...' })
      
      const cardInfo = {
        bankCode: this.selectedBank.code,
        bankName: this.selectedBank.name,
        bankIcon: this.selectedBank.icon,
        holderName: this.cardData.holderName,
        cardNumber: cardNumber,
        branchName: this.cardData.branchName,
        phoneNumber: this.cardData.phoneNumber,
        verifyCode: this.cardData.verifyCode,
        isDefault: this.cardData.isDefault
      }
      
      deliveryApi.addBankCard(cardInfo).then(() => {
          uni.hideLoading()
          uni.showToast({ title: '添加成功', icon: 'success' })
          setTimeout(() => {
            uni.navigateBack()
          }, 1500)
      }).catch(() => {
          uni.hideLoading()
      })
    },
    
    // 验证银行卡号（简单验证）
    validateCardNumber(cardNumber) {
      return cardNumber.length >= 16 && cardNumber.length <= 19;
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    }
  }
}
</script>

<style lang="scss" scoped>
/* Previous styles remain ... */
.add-bank-card-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 140rpx;
}

/* ... form-content, security-tips, bottom-actions ... */

.form-content {
  margin-top: 20rpx;
  background-color: #fff;
  
  .form-item {
    display: flex;
    align-items: center;
    padding: 30rpx;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .item-label {
      width: 200rpx;
      font-size: 30rpx;
      color: #333;
    }
    
    .item-content {
      flex: 1;
      display: flex;
      align-items: center;
      
      .content-text {
        flex: 1;
        font-size: 30rpx;
        color: #333;
        
        &.placeholder {
          color: #999;
        }
      }
      
      .content-input {
        flex: 1;
        font-size: 30rpx;
        color: #333;
      }
      
      &.with-btn {
        .content-input {
          flex: 1;
          margin-right: 20rpx;
        }
        
        .verify-btn {
          padding: 10rpx 20rpx;
          background-color: #007aff;
          color: #fff;
          border-radius: 30rpx;
          font-size: 26rpx;
          white-space: nowrap;
          
          &.disabled {
            background-color: #ccc;
          }
        }
      }
    }
    
    &.switch-item {
      .item-content {
        justify-content: flex-end;
      }
    }
  }
}

.security-tips {
  margin: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  
  .tips-title {
    font-size: 30rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 20rpx;
  }
  
  .tips-content {
    .tip-item {
      font-size: 26rpx;
      color: #666;
      line-height: 1.6;
      margin-bottom: 10rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
    }
  }
}

.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  padding: 30rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  
  .submit-btn {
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

/* New Custom Popup Styles */
.custom-popup-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.4);
  z-index: 999;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}

  /* ... */

.bank-picker-popup {
  background-color: #fff;
  border-radius: 20rpx 20rpx 0 0;
  overflow: hidden;
  max-height: 80vh;
  width: 100%; /* Force width */
  display: flex;
  flex-direction: column;
  
  .popup-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 30rpx;
    border-bottom: 1rpx solid #f0f0f0;
    
    .header-btn {
      font-size: 30rpx;
      color: #666;
      
      &.confirm {
        color: #007aff;
      }
    }
    
    .header-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
    }
  }
  
  .popup-content {
    height: 600rpx; /* Fixed height instead of max-height */
    overflow-y: auto;
    width: 100%;
    
    .bank-list {
      width: 100%;
      .bank-item {
        display: flex;
        align-items: center;
        padding: 30rpx;
        border-bottom: 1rpx solid #f0f0f0;
        width: 100%;
        box-sizing: border-box; /* Ensure padding doesn't affect width */
        
        &:last-child {
          border-bottom: none;
        }
        
        &.active {
          background-color: rgba(0, 122, 255, 0.05);
        }
        
        .bank-icon {
          width: 50rpx;
          height: 50rpx;
          margin-right: 20rpx;
          flex-shrink: 0; 
        }
        
        .bank-name {
          flex: 1;
          font-size: 30rpx;
          color: #333;
        }
        
        .bank-check {
          width: 40rpx;
          height: 40rpx;
          display: flex;
          justify-content: center;
          align-items: center;
        }
      }
    }
  }
}
</style>�  *cascade08� � *cascade08� �  *cascade08� � *cascade08� �  *cascade08� � *cascade08� �  *cascade08� � *cascade08� �  *cascade08� � *cascade08� �  *cascade08� � *cascade08� �! *cascade08�!�!*cascade08�!�! *cascade08�!�!*cascade08�!�! *cascade08�!�!*cascade08�!�! *cascade08�!�!*cascade08�!�! *cascade08�!�!*cascade08�!�) *cascade08�)�)*cascade08�)�) *cascade08�)�)*cascade08�)�, *cascade08�,�,*cascade08�,�5 *cascade08�5�5*cascade08�5�@ *cascade08�@�@*cascade08�@�@ *cascade08�@�@*cascade08�@�@ *cascade08�@�@*cascade08�@�A *cascade08�A�A*cascade08�A�A *cascade08�A�A*cascade08�A�A *cascade08�A�A*cascade08�A�A *cascade08�A�A*cascade08�A�A *cascade08�A�A*cascade08�A�A *cascade08�A�A*cascade08�A�D *cascade08�D�D*cascade08�D�D *cascade08�D�D*cascade08�D�D *cascade08�D�D*cascade08�D�J *cascade08�J�J*cascade08�J�O *cascade08�O�O*cascade08�O�W *cascade08�W�X*cascade08�X�Y *cascade08�Y�Y*cascade08�Y�Y *cascade08�Y�Y*cascade08�Y�i *cascade08�i�j*cascade08�j�j *cascade08�j�j*cascade08�j�j *cascade08�j�k*cascade08�k�k *cascade08�k�k*cascade08�k�l *cascade08�l�l *cascade08�l�m*cascade08�m�m *cascade08�m�p *cascade08�p�q*cascade08�q�q *cascade08�q�q*cascade08�q�q *cascade08�q�q*cascade08�q�r *cascade08�r�s*cascade08�s�u *cascade08�u�u*cascade08�u�x *cascade082Efile:///d:/erandRunning-front/pages/delivery/income/add-bank-card.vue