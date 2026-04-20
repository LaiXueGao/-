<template>
  <view class="bind-email-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="绑定邮箱"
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
      <!-- 当前绑定状态 -->
      <view class="status-section" v-if="userInfo.email">
        <view class="status-card">
          <view class="status-icon">
            <uni-icons type="checkmarkempty" size="30" color="#52C41A"></uni-icons>
          </view>
          <text class="status-title">已绑定邮箱</text>
          <text class="status-desc">当前绑定的邮箱为: {{ maskedEmail }}</text>
          <button class="change-btn" @click="showChangeEmail">更换邮箱</button>
        </view>
      </view>
      
      <!-- 绑定邮箱表单 -->
      <view class="form-section" v-if="!userInfo.email || showChangeForm">
        <view class="form-title">{{ userInfo.email ? '更换邮箱' : '绑定邮箱' }}</view>
        
        <!-- 验证当前邮箱 -->
        <view class="form-group" v-if="userInfo.email">
          <text class="form-label">验证当前邮箱</text>
          <view class="email-display">
            <text class="email-text">{{ maskedEmail }}</text>
          </view>
          <view class="form-item">
            <input 
              class="form-input" 
              type="text" 
              v-model="formData.currentVerifyCode" 
              placeholder="请输入验证码"
            />
            <button 
              class="verify-btn" 
              :disabled="currentCountdown > 0" 
              @click="sendCurrentVerifyCode"
            >
              {{ currentCountdown > 0 ? `${currentCountdown}s后重试` : '获取验证码' }}
            </button>
          </view>
        </view>
        
        <!-- 新邮箱 -->
        <view class="form-group">
          <text class="form-label">新邮箱</text>
          <view class="form-item">
            <input 
              class="form-input" 
              type="text" 
              v-model="formData.email" 
              placeholder="请输入邮箱地址"
            />
          </view>
          <text class="form-hint" v-if="formData.email && !isEmailValid">
            请输入有效的邮箱地址
          </text>
        </view>
        
        <!-- 验证新邮箱 -->
        <view class="form-group">
          <text class="form-label">验证新邮箱</text>
          <view class="form-item">
            <input 
              class="form-input" 
              type="text" 
              v-model="formData.verifyCode" 
              placeholder="请输入验证码"
            />
            <button 
              class="verify-btn" 
              :disabled="newCountdown > 0 || !isEmailValid" 
              @click="sendNewVerifyCode"
            >
              {{ newCountdown > 0 ? `${newCountdown}s后重试` : '获取验证码' }}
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
            {{ userInfo.email ? '确认更换' : '确认绑定' }}
          </button>
        </view>
      </view>
      
      <!-- 安全提示 -->
      <view class="security-tips">
        <view class="tips-header">
          <uni-icons type="info" size="16" color="#FF9900"></uni-icons>
          <text class="tips-title-text">安全提示</text>
        </view>
        <view class="tips-content">
          <text class="tips-text">1. 绑定邮箱可用于登录、找回密码、接收通知等操作</text>
          <text class="tips-text">2. 请确保邮箱为您本人所有，避免账户安全风险</text>
          <text class="tips-text">3. 更换邮箱后，原邮箱将无法用于账户验证</text>
          <text class="tips-text">4. 验证码有效期为10分钟，请及时使用</text>
        </view>
      </view>
      
      <!-- 邮箱功能说明 -->
      <view class="email-features">
        <view class="features-header">
          <uni-icons type="email" size="16" color="#FF9900"></uni-icons>
          <text class="features-title-text">邮箱功能</text>
        </view>
        <view class="features-content">
          <view class="feature-item">
            <uni-icons type="checkbox-filled" size="14" color="#52C41A"></uni-icons>
            <text class="feature-text">接收订单通知和营销活动信息</text>
          </view>
          <view class="feature-item">
            <uni-icons type="checkbox-filled" size="14" color="#52C41A"></uni-icons>
            <text class="feature-text">用于账户登录和找回密码</text>
          </view>
          <view class="feature-item">
            <uni-icons type="checkbox-filled" size="14" color="#52C41A"></uni-icons>
            <text class="feature-text">接收财务对账单和报表</text>
          </view>
          <view class="feature-item">
            <uni-icons type="checkbox-filled" size="14" color="#52C41A"></uni-icons>
            <text class="feature-text">接收系统重要通知</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 用户信息
      userInfo: {
        email: 'merchant@example.com'
      },
      
      // 是否显示更换表单
      showChangeForm: false,
      
      // 表单数据
      formData: {
        currentVerifyCode: '',
        email: '',
        verifyCode: ''
      },
      
      // 当前邮箱验证码倒计时
      currentCountdown: 0,
      currentCountdownTimer: null,
      
      // 新邮箱验证码倒计时
      newCountdown: 0,
      newCountdownTimer: null
    }
  },
  
  computed: {
    // 脱敏邮箱
    maskedEmail() {
      if (!this.userInfo.email) return '';
      const email = this.userInfo.email;
      const atIndex = email.indexOf('@');
      if (atIndex <= 3) {
        return email.substring(0, 1) + '***' + email.substring(atIndex);
      }
      return email.substring(0, 3) + '***' + email.substring(atIndex);
    },
    
    // 邮箱是否有效
    isEmailValid() {
      const email = this.formData.email;
      if (!email) return false;
      
      // 简单的邮箱验证
      const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      return emailRegex.test(email);
    },
    
    // 是否可以提交
    canSubmit() {
      const { currentVerifyCode, email, verifyCode } = this.formData;
      
      if (this.userInfo.email) {
        // 更换邮箱需要验证当前邮箱和新邮箱
        return (
          currentVerifyCode &&
          email &&
          verifyCode &&
          this.isEmailValid
        );
      } else {
        // 绑定新邮箱
        return (
          email &&
          verifyCode &&
          this.isEmailValid
        );
      }
    }
  },
  
  onLoad() {
    // 加载用户信息
    this.loadUserInfo();
  },
  
  onUnload() {
    // 页面卸载时清除倒计时
    if (this.currentCountdownTimer) {
      clearInterval(this.currentCountdownTimer);
    }
    if (this.newCountdownTimer) {
      clearInterval(this.newCountdownTimer);
    }
  },
  
  methods: {
    // 加载用户信息
    loadUserInfo() {
      // 模拟从API加载用户信息
      // 实际项目中应该从API获取
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 显示更换邮箱表单
    showChangeEmail() {
      this.showChangeForm = true;
    },
    
    // 发送当前邮箱验证码
    sendCurrentVerifyCode() {
      // 模拟发送验证码
      uni.showToast({
        title: '验证码已发送至您的邮箱',
        icon: 'success'
      });
      
      // 开始倒计时
      this.currentCountdown = 60;
      this.currentCountdownTimer = setInterval(() => {
        this.currentCountdown--;
        if (this.currentCountdown <= 0) {
          clearInterval(this.currentCountdownTimer);
          this.currentCountdownTimer = null;
        }
      }, 1000);
    },
    
    // 发送新邮箱验证码
    sendNewVerifyCode() {
      if (!this.isEmailValid) {
        uni.showToast({
          title: '请输入有效的邮箱地址',
          icon: 'none'
        });
        return;
      }
      
      // 模拟发送验证码
      uni.showToast({
        title: '验证码已发送至您的邮箱',
        icon: 'success'
      });
      
      // 开始倒计时
      this.newCountdown = 60;
      this.newCountdownTimer = setInterval(() => {
        this.newCountdown--;
        if (this.newCountdown <= 0) {
          clearInterval(this.newCountdownTimer);
          this.newCountdownTimer = null;
        }
      }, 1000);
    },
    
    // 提交表单
    submitForm() {
      if (!this.canSubmit) return;
      
      // 显示加载提示
      uni.showLoading({
        title: this.userInfo.email ? '更换中...' : '绑定中...'
      });
      
      // 模拟API请求
      setTimeout(() => {
        uni.hideLoading();
        
        // 操作成功
        uni.showToast({
          title: this.userInfo.email ? '邮箱更换成功' : '邮箱绑定成功',
          icon: 'success'
        });
        
        // 更新用户信息
        this.userInfo.email = this.formData.email;
        
        // 重置表单
        this.formData = {
          currentVerifyCode: '',
          email: '',
          verifyCode: ''
        };
        this.showChangeForm = false;
        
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
.bind-email-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding: 15px;
  }
  
  // 状态区块
  .status-section {
    .status-card {
      background-color: #fff;
      border-radius: 10px;
      padding: 30px 20px;
      text-align: center;
      
      .status-icon {
        width: 60px;
        height: 60px;
        border-radius: 30px;
        background-color: #F6FFED;
        display: flex;
        align-items: center;
        justify-content: center;
        margin: 0 auto 15px;
      }
      
      .status-title {
        display: block;
        font-size: 18px;
        font-weight: bold;
        color: #333;
        margin-bottom: 10px;
      }
      
      .status-desc {
        display: block;
        font-size: 14px;
        color: #666;
        margin-bottom: 20px;
      }
      
      .change-btn {
        height: 40px;
        padding: 0 20px;
        background-color: #FF9900;
        color: #fff;
        font-size: 14px;
        border: none;
        border-radius: 20px;
      }
    }
  }
  
  // 表单区块
  .form-section {
    background-color: #fff;
    border-radius: 10px;
    padding: 20px 15px;
    margin-bottom: 15px;
    
    .form-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
      margin-bottom: 20px;
      text-align: center;
    }
    
    .form-group {
      margin-bottom: 20px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .form-label {
        display: block;
        font-size: 14px;
        color: #333;
        margin-bottom: 10px;
      }
      
      .email-display {
        height: 50px;
        background-color: #f5f5f5;
        border-radius: 8px;
        display: flex;
        align-items: center;
        padding: 0 15px;
        margin-bottom: 15px;
        
        .email-text {
          font-size: 16px;
          color: #333;
        }
      }
      
      .form-item {
        display: flex;
        align-items: center;
        
        .form-input {
          flex: 1;
          height: 50px;
          padding: 0 15px;
          border: 1px solid #e0e0e0;
          font-size: 15px;
          color: #333;
          background-color: #fff;
          border-radius: 8px;
          
          &:focus {
            border-color: #FF9900;
          }
        }
        
        .verify-btn {
          height: 36px;
          padding: 0 15px;
          background-color: #FF9900;
          color: #fff;
          font-size: 13px;
          border: none;
          border-radius: 6px;
          margin-left: 10px;
          
          &:disabled {
            background-color: #ccc;
          }
        }
      }
      
      .form-hint {
        display: block;
        font-size: 12px;
        color: #FF4D4F;
        margin-top: 5px;
      }
    }
    
    // 提交按钮
    .submit-section {
      margin-top: 30px;
      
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
  }
  
  // 安全提示
  .security-tips {
    background-color: #FFF7E6;
    border-radius: 10px;
    padding: 15px;
    margin-bottom: 15px;
    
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
  
  // 邮箱功能说明
  .email-features {
    background-color: #fff;
    border-radius: 10px;
    padding: 15px;
    
    .features-header {
      display: flex;
      align-items: center;
      margin-bottom: 15px;
      
      .features-title-text {
        margin-left: 5px;
        font-size: 15px;
        font-weight: bold;
        color: #333;
      }
    }
    
    .features-content {
      .feature-item {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .feature-text {
          margin-left: 8px;
          font-size: 13px;
          color: #666;
        }
      }
    }
  }
}
</style>