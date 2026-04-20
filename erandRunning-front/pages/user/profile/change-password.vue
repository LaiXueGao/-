<template>
  <view class="change-password-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="修改密码"
    ></uni-nav-bar>
    
    <!-- 表单内容 -->
    <view class="form-container">
      <!-- 原密码 -->
      <view class="form-item">
        <view class="form-label">原密码</view>
        <view class="form-input-wrapper">
          <input
            :type="showOldPassword ? 'text' : 'password'"
            v-model="passwordForm.oldPassword"
            placeholder="请输入原密码"
            class="form-input"
            maxlength="20"
          />
          <view class="input-icon" @click="toggleOldPasswordVisibility">
            <uni-icons
              :type="showOldPassword ? 'eye-slash' : 'eye'"
              size="20"
              color="#999"
            ></uni-icons>
          </view>
        </view>
      </view>
      
      <!-- 新密码 -->
      <view class="form-item">
        <view class="form-label">新密码</view>
        <view class="form-input-wrapper">
          <input
            :type="showNewPassword ? 'text' : 'password'"
            v-model="passwordForm.newPassword"
            placeholder="请输入8-20位字母、数字组合"
            class="form-input"
            maxlength="20"
          />
          <view class="input-icon" @click="toggleNewPasswordVisibility">
            <uni-icons
              :type="showNewPassword ? 'eye-slash' : 'eye'"
              size="20"
              color="#999"
            ></uni-icons>
          </view>
        </view>
        <view class="password-tips">
          <view class="tip-item" :class="{ active: passwordLengthValid }">
            <uni-icons
              :type="passwordLengthValid ? 'checkmarkempty' : 'closeempty'"
              size="14"
              :color="passwordLengthValid ? '#4cd964' : '#ddd'"
            ></uni-icons>
            <text>8-20个字符</text>
          </view>
          <view class="tip-item" :class="{ active: passwordComplexValid }">
            <uni-icons
              :type="passwordComplexValid ? 'checkmarkempty' : 'closeempty'"
              size="14"
              :color="passwordComplexValid ? '#4cd964' : '#ddd'"
            ></uni-icons>
            <text>包含字母和数字</text>
          </view>
        </view>
      </view>
      
      <!-- 确认新密码 -->
      <view class="form-item">
        <view class="form-label">确认新密码</view>
        <view class="form-input-wrapper">
          <input
            :type="showConfirmPassword ? 'text' : 'password'"
            v-model="passwordForm.confirmPassword"
            placeholder="请再次输入新密码"
            class="form-input"
            maxlength="20"
          />
          <view class="input-icon" @click="toggleConfirmPasswordVisibility">
            <uni-icons
              :type="showConfirmPassword ? 'eye-slash' : 'eye'"
              size="20"
              color="#999"
            ></uni-icons>
          </view>
        </view>
      </view>
      
      <!-- 验证码 -->
      <view class="form-item">
        <view class="form-label">验证码</view>
        <view class="form-input-wrapper">
          <input
            type="number"
            v-model="passwordForm.verifyCode"
            placeholder="请输入验证码"
            class="form-input"
            maxlength="6"
          />
          <button
            class="verify-btn"
            :disabled="countdown > 0"
            @click="sendVerifyCode"
          >
            {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
          </button>
        </view>
      </view>
      
      <!-- 提交按钮 -->
      <button
        class="submit-btn"
        :disabled="!canSubmit"
        @click="submitForm"
      >
        确认修改
      </button>
      
      <!-- 忘记密码 -->
      <view class="forgot-password" @click="forgotPassword">
        忘记原密码？
      </view>
    </view>
    
    <!-- 密码强度提示 -->
    <view class="password-strength" v-if="passwordForm.newPassword">
      <view class="strength-title">密码强度</view>
      <view class="strength-bar">
        <view class="strength-item" :class="{ active: passwordStrength >= 1 }"></view>
        <view class="strength-item" :class="{ active: passwordStrength >= 2 }"></view>
        <view class="strength-item" :class="{ active: passwordStrength >= 3 }"></view>
        <view class="strength-item" :class="{ active: passwordStrength >= 4 }"></view>
      </view>
      <view class="strength-text" :class="strengthClass">
        {{ strengthText }}
      </view>
    </view>
    
    <!-- 安全提示 -->
    <view class="security-tips">
      <view class="tips-title">安全提示</view>
      <view class="tips-content">
        <view class="tips-item">
          <uni-icons type="info" size="16" color="#ff9900"></uni-icons>
          <text>请使用字母、数字和符号组合，提高密码安全性</text>
        </view>
        <view class="tips-item">
          <uni-icons type="info" size="16" color="#ff9900"></uni-icons>
          <text>不要使用生日、手机号等容易被猜到的密码</text>
        </view>
        <view class="tips-item">
          <uni-icons type="info" size="16" color="#ff9900"></uni-icons>
          <text>建议定期更换密码，保护账号安全</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: '',
        verifyCode: ''
      },
      showOldPassword: false,
      showNewPassword: false,
      showConfirmPassword: false,
      countdown: 0,
      timer: null
    }
  },
  computed: {
    // 密码长度验证
    passwordLengthValid() {
      return this.passwordForm.newPassword.length >= 8 && this.passwordForm.newPassword.length <= 20
    },
    
    // 密码复杂度验证
    passwordComplexValid() {
      const hasLetter = /[a-zA-Z]/.test(this.passwordForm.newPassword)
      const hasNumber = /[0-9]/.test(this.passwordForm.newPassword)
      return hasLetter && hasNumber
    },
    
    // 密码强度
    passwordStrength() {
      const password = this.passwordForm.newPassword
      let strength = 0
      
      // 长度
      if (password.length >= 8) strength++
      if (password.length >= 12) strength++
      
      // 包含数字
      if (/[0-9]/.test(password)) strength++
      
      // 包含小写字母
      if (/[a-z]/.test(password)) strength++
      
      // 包含大写字母
      if (/[A-Z]/.test(password)) strength++
      
      // 包含特殊字符
      if (/[^a-zA-Z0-9]/.test(password)) strength++
      
      // 返回0-4的强度值
      return Math.min(Math.floor(strength / 1.5), 4)
    },
    
    // 强度文本
    strengthText() {
      const strengthTexts = ['很弱', '弱', '一般', '强', '很强']
      return strengthTexts[this.passwordStrength] || ''
    },
    
    // 强度样式类
    strengthClass() {
      const strengthClasses = ['very-weak', 'weak', 'medium', 'strong', 'very-strong']
      return strengthClasses[this.passwordStrength] || ''
    },
    
    // 是否可以提交
    canSubmit() {
      return (
        this.passwordForm.oldPassword &&
        this.passwordForm.newPassword &&
        this.passwordForm.confirmPassword &&
        this.passwordForm.verifyCode &&
        this.passwordLengthValid &&
        this.passwordComplexValid &&
        this.passwordForm.newPassword === this.passwordForm.confirmPassword &&
        this.passwordForm.verifyCode.length === 6
      )
    }
  },
  onLoad() {
    // 页面加载时的逻辑
  },
  onUnload() {
    // 页面卸载时清除定时器
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 切换原密码可见性
    toggleOldPasswordVisibility() {
      this.showOldPassword = !this.showOldPassword
    },
    
    // 切换新密码可见性
    toggleNewPasswordVisibility() {
      this.showNewPassword = !this.showNewPassword
    },
    
    // 切换确认密码可见性
    toggleConfirmPasswordVisibility() {
      this.showConfirmPassword = !this.showConfirmPassword
    },
    
    // 发送验证码
    sendVerifyCode() {
      if (this.countdown > 0) return
      
      // 实际项目中应该调用API发送验证码
      uni.showLoading({
        title: '发送中...'
      })
      
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({
          title: '验证码已发送',
          icon: 'success'
        })
        
        // 开始倒计时
        this.countdown = 60
        this.timer = setInterval(() => {
          this.countdown--
          if (this.countdown <= 0) {
            clearInterval(this.timer)
            this.timer = null
          }
        }, 1000)
      }, 1500)
    },
    
    // 提交表单
    submitForm() {
      if (!this.canSubmit) return
      
      // 验证原密码和新密码是否相同
      if (this.passwordForm.oldPassword === this.passwordForm.newPassword) {
        uni.showToast({
          title: '新密码不能与原密码相同',
          icon: 'none'
        })
        return
      }
      
      // 实际项目中应该调用API提交数据
      uni.showLoading({
        title: '修改中...'
      })
      
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({
          title: '密码修改成功',
          icon: 'success'
        })
        
        // 延迟返回上一页
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      }, 1500)
    },
    
    // 忘记密码
    forgotPassword() {
      uni.showModal({
        title: '忘记密码',
        content: '忘记原密码需要通过手机号验证后重置密码，是否继续？',
        success: (res) => {
          if (res.confirm) {
            // 跳转到重置密码页面
            uni.redirectTo({
              url: '/pages/user/profile/reset-password'
            })
          }
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.change-password-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-top: 100rpx;
}

.form-container {
  padding: 0 30rpx;
}

.form-item {
  margin-bottom: 40rpx;
  
  .form-label {
    font-size: 30rpx;
    color: #333;
    margin-bottom: 20rpx;
  }
  
  .form-input-wrapper {
    position: relative;
    display: flex;
    align-items: center;
    
    .form-input {
      flex: 1;
      height: 88rpx;
      padding: 0 30rpx;
      border: 1rpx solid #e0e0e0;
      border-radius: 8rpx;
      font-size: 28rpx;
      background-color: #fff;
      
      &:focus {
        border-color: #007aff;
      }
    }
    
    .input-icon {
      position: absolute;
      right: 20rpx;
      width: 40rpx;
      height: 40rpx;
      display: flex;
      justify-content: center;
      align-items: center;
    }
    
    .verify-btn {
      margin-left: 20rpx;
      width: 200rpx;
      height: 88rpx;
      line-height: 88rpx;
      text-align: center;
      background-color: #007aff;
      color: #fff;
      border-radius: 8rpx;
      font-size: 26rpx;
      border: none;
      
      &:disabled {
        background-color: #ccc;
        color: #fff;
      }
    }
  }
  
  .password-tips {
    margin-top: 20rpx;
    
    .tip-item {
      display: flex;
      align-items: center;
      font-size: 24rpx;
      color: #999;
      margin-bottom: 10rpx;
      
      &.active {
        color: #4cd964;
      }
      
      uni-icons {
        margin-right: 10rpx;
      }
    }
  }
}

.submit-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background-color: #007aff;
  color: #fff;
  border-radius: 44rpx;
  font-size: 32rpx;
  font-weight: bold;
  margin-top: 60rpx;
  border: none;
  
  &:disabled {
    background-color: #ccc;
    color: #fff;
  }
}

.forgot-password {
  text-align: center;
  font-size: 26rpx;
  color: #007aff;
  margin-top: 30rpx;
}

.password-strength {
  margin: 40rpx 30rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .strength-title {
    font-size: 28rpx;
    color: #333;
    margin-bottom: 20rpx;
  }
  
  .strength-bar {
    display: flex;
    margin-bottom: 20rpx;
    
    .strength-item {
      flex: 1;
      height: 8rpx;
      background-color: #f0f0f0;
      margin-right: 10rpx;
      border-radius: 4rpx;
      
      &:last-child {
        margin-right: 0;
      }
      
      &.active {
        background-color: #ff3b30;
      }
      
      &:nth-child(1).active {
        background-color: #ff3b30;
      }
      
      &:nth-child(2).active {
        background-color: #ff9900;
      }
      
      &:nth-child(3).active {
        background-color: #4cd964;
      }
      
      &:nth-child(4).active {
        background-color: #007aff;
      }
    }
  }
  
  .strength-text {
    font-size: 26rpx;
    
    &.very-weak {
      color: #ff3b30;
    }
    
    &.weak {
      color: #ff9900;
    }
    
    &.medium {
      color: #ff9900;
    }
    
    &.strong {
      color: #4cd964;
    }
    
    &.very-strong {
      color: #007aff;
    }
  }
}

.security-tips {
  margin: 40rpx 30rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .tips-title {
    font-size: 28rpx;
    color: #333;
    margin-bottom: 20rpx;
  }
  
  .tips-content {
    .tips-item {
      display: flex;
      align-items: flex-start;
      font-size: 24rpx;
      color: #666;
      margin-bottom: 15rpx;
      line-height: 1.5;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      uni-icons {
        margin-right: 10rpx;
        margin-top: 4rpx;
        flex-shrink: 0;
      }
    }
  }
}
</style>