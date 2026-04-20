<template>
  <view class="change-password-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="修改密码"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    >
      <view slot="left" @click="goBack">
        <uni-icons type="arrowleft" size="20" color="#FFFFFF"></uni-icons>
      </view>
    </uni-nav-bar>
    
    <view class="container">
      <!-- 密码修改表单 -->
      <view class="form-section">
        <view class="form-item">
          <text class="form-label">当前密码</text>
          <input 
            class="form-input" 
            type="password" 
            v-model="formData.currentPassword" 
            placeholder="请输入当前密码"
            :password="!showCurrentPassword"
          />
          <view class="password-toggle" @click="togglePassword('current')">
            <uni-icons 
              :type="showCurrentPassword ? 'eye-slash' : 'eye'" 
              size="20" 
              color="#999"
            ></uni-icons>
          </view>
        </view>
        
        <view class="form-item">
          <text class="form-label">新密码</text>
          <input 
            class="form-input" 
            type="password" 
            v-model="formData.newPassword" 
            placeholder="请输入新密码（8-20位，包含字母和数字）"
            :password="!showNewPassword"
          />
          <view class="password-toggle" @click="togglePassword('new')">
            <uni-icons 
              :type="showNewPassword ? 'eye-slash' : 'eye'" 
              size="20" 
              color="#999"
            ></uni-icons>
          </view>
        </view>
        
        <view class="password-strength">
          <text class="strength-label">密码强度</text>
          <view class="strength-bars">
            <view 
              class="strength-bar" 
              :class="{ active: passwordStrength >= 1, weak: passwordStrength === 1 }"
            ></view>
            <view 
              class="strength-bar" 
              :class="{ active: passwordStrength >= 2, medium: passwordStrength === 2 }"
            ></view>
            <view 
              class="strength-bar" 
              :class="{ active: passwordStrength >= 3, strong: passwordStrength === 3 }"
            ></view>
          </view>
          <text class="strength-text" :class="passwordStrengthClass">{{ passwordStrengthText }}</text>
        </view>
        
        <view class="form-item">
          <text class="form-label">确认新密码</text>
          <input 
            class="form-input" 
            type="password" 
            v-model="formData.confirmPassword" 
            placeholder="请再次输入新密码"
            :password="!showConfirmPassword"
          />
          <view class="password-toggle" @click="togglePassword('confirm')">
            <uni-icons 
              :type="showConfirmPassword ? 'eye-slash' : 'eye'" 
              size="20" 
              color="#999"
            ></uni-icons>
          </view>
        </view>
      </view>
      
      <!-- 密码要求提示 -->
      <view class="tips-section">
        <view class="tips-title">密码要求</view>
        <view class="tips-list">
          <view class="tip-item" :class="{ valid: passwordRequirements.length }">
            <uni-icons 
              :type="passwordRequirements.length ? 'checkmarkempty' : 'circle'" 
              size="14" 
              :color="passwordRequirements.length ? '#52C41A' : '#999'"
            ></uni-icons>
            <text class="tip-text">长度为8-20个字符</text>
          </view>
          <view class="tip-item" :class="{ valid: passwordRequirements.hasLetter }">
            <uni-icons 
              :type="passwordRequirements.hasLetter ? 'checkmarkempty' : 'circle'" 
              size="14" 
              :color="passwordRequirements.hasLetter ? '#52C41A' : '#999'"
            ></uni-icons>
            <text class="tip-text">包含至少一个字母</text>
          </view>
          <view class="tip-item" :class="{ valid: passwordRequirements.hasNumber }">
            <uni-icons 
              :type="passwordRequirements.hasNumber ? 'checkmarkempty' : 'circle'" 
              size="14" 
              :color="passwordRequirements.hasNumber ? '#52C41A' : '#999'"
            ></uni-icons>
            <text class="tip-text">包含至少一个数字</text>
          </view>
          <view class="tip-item" :class="{ valid: !passwordRequirements.hasCommon }">
            <uni-icons 
              :type="!passwordRequirements.hasCommon ? 'checkmarkempty' : 'circle'" 
              size="14" 
              :color="!passwordRequirements.hasCommon ? '#52C41A' : '#999'"
            ></uni-icons>
            <text class="tip-text">不能使用常见密码</text>
          </view>
        </view>
      </view>
      
      <!-- 验证码 -->
      <view class="form-section">
        <view class="form-item">
          <text class="form-label">验证码</text>
          <input 
            class="form-input" 
            type="text" 
            v-model="formData.verifyCode" 
            placeholder="请输入验证码"
          />
          <button 
            class="verify-btn" 
            :disabled="countdown > 0" 
            @click="sendVerifyCode"
          >
            {{ countdown > 0 ? `${countdown}s后重试` : '获取验证码' }}
          </button>
        </view>
      </view>
      
      <!-- 提交按钮 -->
      <view class="submit-section">
        <button 
          class="submit-btn" 
          :disabled="!canSubmit" 
          @click="submitForm"
        >
          确认修改
        </button>
      </view>
      
      <!-- 安全提示 -->
      <view class="security-tips">
        <view class="tips-header">
          <uni-icons type="info" size="16" color="#FF9900"></uni-icons>
          <text class="tips-title-text">安全提示</text>
        </view>
        <view class="tips-content">
          <text class="tips-text">1. 请勿使用与其他网站相同的密码</text>
          <text class="tips-text">2. 建议定期更换密码，保障账户安全</text>
          <text class="tips-text">3. 修改密码后，您需要在所有设备上重新登录</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 表单数据
      formData: {
        currentPassword: '',
        newPassword: '',
        confirmPassword: '',
        verifyCode: ''
      },
      
      // 密码显示状态
      showCurrentPassword: false,
      showNewPassword: false,
      showConfirmPassword: false,
      
      // 验证码倒计时
      countdown: 0,
      countdownTimer: null,
      
      // 常见密码列表
      commonPasswords: [
        '123456', 'password', '123456789', '12345678', '12345',
        '1234567', '1234567890', '1234', 'qwerty', 'abc123',
        '111111', '123123', 'admin', 'letmein', 'welcome'
      ]
    }
  },
  
  computed: {
    // 密码强度
    passwordStrength() {
      const password = this.formData.newPassword;
      if (!password) return 0;
      
      let strength = 0;
      
      // 长度
      if (password.length >= 8) strength++;
      if (password.length >= 12) strength++;
      
      // 包含字母
      if (/[a-zA-Z]/.test(password)) strength++;
      
      // 包含数字
      if (/[0-9]/.test(password)) strength++;
      
      // 包含特殊字符
      if (/[^a-zA-Z0-9]/.test(password)) strength++;
      
      // 大小写混合
      if (/[a-z]/.test(password) && /[A-Z]/.test(password)) strength++;
      
      return Math.min(strength, 3);
    },
    
    // 密码强度文本
    passwordStrengthText() {
      switch (this.passwordStrength) {
        case 0: return '';
        case 1: return '弱';
        case 2: return '中';
        case 3: return '强';
        default: return '';
      }
    },
    
    // 密码强度样式类
    passwordStrengthClass() {
      switch (this.passwordStrength) {
        case 0: return '';
        case 1: return 'weak';
        case 2: return 'medium';
        case 3: return 'strong';
        default: return '';
      }
    },
    
    // 密码要求检查
    passwordRequirements() {
      const password = this.formData.newPassword;
      
      return {
        length: password.length >= 8 && password.length <= 20,
        hasLetter: /[a-zA-Z]/.test(password),
        hasNumber: /[0-9]/.test(password),
        hasCommon: this.commonPasswords.includes(password.toLowerCase())
      };
    },
    
    // 是否可以提交
    canSubmit() {
      const { currentPassword, newPassword, confirmPassword, verifyCode } = this.formData;
      const { length, hasLetter, hasNumber, hasCommon } = this.passwordRequirements;
      
      return (
        currentPassword &&
        newPassword &&
        confirmPassword &&
        verifyCode &&
        length &&
        hasLetter &&
        hasNumber &&
        !hasCommon &&
        newPassword === confirmPassword
      );
    }
  },
  
  onLoad() {
    // 页面加载时的逻辑
  },
  
  onUnload() {
    // 页面卸载时清除倒计时
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer);
    }
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 切换密码显示状态
    togglePassword(type) {
      switch (type) {
        case 'current':
          this.showCurrentPassword = !this.showCurrentPassword;
          break;
        case 'new':
          this.showNewPassword = !this.showNewPassword;
          break;
        case 'confirm':
          this.showConfirmPassword = !this.showConfirmPassword;
          break;
      }
    },
    
    // 发送验证码
    sendVerifyCode() {
      // 模拟发送验证码
      uni.showToast({
        title: '验证码已发送',
        icon: 'success'
      });
      
      // 开始倒计时
      this.countdown = 60;
      this.countdownTimer = setInterval(() => {
        this.countdown--;
        if (this.countdown <= 0) {
          clearInterval(this.countdownTimer);
          this.countdownTimer = null;
        }
      }, 1000);
    },
    
    // 提交表单
    submitForm() {
      if (!this.canSubmit) return;
      
      // 显示加载提示
      uni.showLoading({
        title: '修改中...'
      });
      
      // 模拟API请求
      setTimeout(() => {
        uni.hideLoading();
        
        // 修改成功
        uni.showToast({
          title: '密码修改成功',
          icon: 'success'
        });
        
        // 延迟返回上一页
        setTimeout(() => {
          uni.navigateBack();
        }, 1500);
      }, 1500);
    }
  }
}
</script>

<style lang="scss" scoped>
.change-password-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding: 15px;
  }
  
  // 表单区块
  .form-section {
    background-color: #fff;
    border-radius: 10px;
    padding: 15px;
    margin-bottom: 15px;
    
    .form-item {
      position: relative;
      margin-bottom: 20px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .form-label {
        display: block;
        font-size: 14px;
        color: #333;
        margin-bottom: 8px;
      }
      
      .form-input {
        width: 100%;
        height: 50px;
        padding: 0 50px 0 15px;
        border: 1px solid #e0e0e0;
        border-radius: 8px;
        font-size: 15px;
        color: #333;
        background-color: #fff;
        
        &:focus {
          border-color: #FF9900;
        }
      }
      
      .password-toggle {
        position: absolute;
        right: 15px;
        top: 50%;
        transform: translateY(-50%);
        width: 30px;
        height: 30px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
      
      .verify-btn {
        position: absolute;
        right: 5px;
        top: 50%;
        transform: translateY(-50%);
        height: 36px;
        padding: 0 15px;
        background-color: #FF9900;
        color: #fff;
        font-size: 13px;
        border: none;
        border-radius: 6px;
        
        &:disabled {
          background-color: #ccc;
        }
      }
    }
    
    // 密码强度
    .password-strength {
      display: flex;
      align-items: center;
      margin-top: -10px;
      margin-bottom: 15px;
      
      .strength-label {
        font-size: 13px;
        color: #666;
        margin-right: 10px;
      }
      
      .strength-bars {
        display: flex;
        margin-right: 10px;
        
        .strength-bar {
          width: 30px;
          height: 4px;
          background-color: #e0e0e0;
          margin-right: 5px;
          border-radius: 2px;
          
          &.active {
            &.weak {
              background-color: #F5222D;
            }
            
            &.medium {
              background-color: #FA8C16;
            }
            
            &.strong {
              background-color: #52C41A;
            }
          }
        }
      }
      
      .strength-text {
        font-size: 13px;
        
        &.weak {
          color: #F5222D;
        }
        
        &.medium {
          color: #FA8C16;
        }
        
        &.strong {
          color: #52C41A;
        }
      }
    }
  }
  
  // 密码要求提示
  .tips-section {
    background-color: #fff;
    border-radius: 10px;
    padding: 15px;
    margin-bottom: 15px;
    
    .tips-title {
      font-size: 15px;
      font-weight: bold;
      color: #333;
      margin-bottom: 10px;
    }
    
    .tips-list {
      .tip-item {
        display: flex;
        align-items: center;
        margin-bottom: 8px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        &.valid {
          .tip-text {
            color: #52C41A;
          }
        }
        
        .tip-text {
          margin-left: 8px;
          font-size: 13px;
          color: #666;
        }
      }
    }
  }
  
  // 提交按钮
  .submit-section {
    margin-bottom: 15px;
    
    .submit-btn {
      width: 100%;
      height: 50px;
      background-color: #FF9900;
      color: #fff;
      font-size: 16px;
      font-weight: bold;
      border: none;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      &:disabled {
        background-color: #ccc;
      }
    }
  }
  
  // 安全提示
  .security-tips {
    background-color: #FFF7E6;
    border-radius: 10px;
    padding: 15px;
    
    .tips-header {
      display: flex;
      align-items: center;
      margin-bottom: 10px;
      
      .tips-title-text {
        margin-left: 5px;
        font-size: 15px;
        font-weight: bold;
        color: #FF9900;
      }
    }
    
    .tips-content {
      .tips-text {
        display: block;
        font-size: 13px;
        color: #666;
        line-height: 1.6;
        margin-bottom: 5px;
        
        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }
}
</style>