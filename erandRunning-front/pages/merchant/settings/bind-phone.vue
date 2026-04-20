<template>
  <view class="bind-phone-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="绑定手机"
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
      <view class="status-section" v-if="userInfo.phone">
        <view class="status-card">
          <view class="status-icon">
            <uni-icons type="checkmarkempty" size="30" color="#52C41A"></uni-icons>
          </view>
          <text class="status-title">已绑定手机</text>
          <text class="status-desc">当前绑定的手机号为: {{ maskedPhone }}</text>
          <button class="change-btn" @click="showChangePhone">更换手机号</button>
        </view>
      </view>
      
      <!-- 绑定手机表单 -->
      <view class="form-section" v-if="!userInfo.phone || showChangeForm">
        <view class="form-title">{{ userInfo.phone ? '更换手机号' : '绑定手机号' }}</view>
        
        <!-- 验证当前手机号 -->
        <view class="form-group" v-if="userInfo.phone">
          <text class="form-label">验证当前手机号</text>
          <view class="phone-display">
            <text class="phone-text">{{ maskedPhone }}</text>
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
        
        <!-- 新手机号 -->
        <view class="form-group">
          <text class="form-label">新手机号</text>
          <view class="form-item">
            <picker 
              @change="bindPickerChange" 
              :value="countryIndex" 
              :range="countryList" 
              range-key="label"
            >
              <view class="country-picker">
                <text class="country-code">+{{ countryList[countryIndex].code }}</text>
                <uni-icons type="arrowdown" size="12" color="#999"></uni-icons>
              </view>
            </picker>
            <input 
              class="form-input phone-input" 
              type="number" 
              v-model="formData.phone" 
              placeholder="请输入手机号"
              maxlength="11"
            />
          </view>
        </view>
        
        <!-- 验证新手机号 -->
        <view class="form-group">
          <text class="form-label">验证新手机号</text>
          <view class="form-item">
            <input 
              class="form-input" 
              type="text" 
              v-model="formData.verifyCode" 
              placeholder="请输入验证码"
            />
            <button 
              class="verify-btn" 
              :disabled="newCountdown > 0 || !isPhoneValid" 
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
            {{ userInfo.phone ? '确认更换' : '确认绑定' }}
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
          <text class="tips-text">1. 绑定手机号可用于登录、找回密码等操作</text>
          <text class="tips-text">2. 请确保手机号为您本人所有，避免账户安全风险</text>
          <text class="tips-text">3. 更换手机号后，原手机号将无法用于账户验证</text>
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
        phone: '13812345678'
      },
      
      // 是否显示更换表单
      showChangeForm: false,
      
      // 国家/地区列表
      countryList: [
        { label: '中国', code: '86' },
        { label: '中国香港', code: '852' },
        { label: '中国澳门', code: '853' },
        { label: '中国台湾', code: '886' },
        { label: '美国', code: '1' },
        { label: '英国', code: '44' },
        { label: '日本', code: '81' },
        { label: '韩国', code: '82' },
        { label: '新加坡', code: '65' },
        { label: '澳大利亚', code: '61' }
      ],
      
      // 当前选中的国家/地区索引
      countryIndex: 0,
      
      // 表单数据
      formData: {
        currentVerifyCode: '',
        phone: '',
        verifyCode: ''
      },
      
      // 当前手机验证码倒计时
      currentCountdown: 0,
      currentCountdownTimer: null,
      
      // 新手机验证码倒计时
      newCountdown: 0,
      newCountdownTimer: null
    }
  },
  
  computed: {
    // 脱敏手机号
    maskedPhone() {
      if (!this.userInfo.phone) return '';
      return this.userInfo.phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');
    },
    
    // 手机号是否有效
    isPhoneValid() {
      const phone = this.formData.phone;
      if (!phone) return false;
      
      // 简单的手机号验证
      const phoneRegex = /^1[3-9]\d{9}$/;
      return phoneRegex.test(phone);
    },
    
    // 是否可以提交
    canSubmit() {
      const { currentVerifyCode, phone, verifyCode } = this.formData;
      
      if (this.userInfo.phone) {
        // 更换手机号需要验证当前手机和新手机
        return (
          currentVerifyCode &&
          phone &&
          verifyCode &&
          this.isPhoneValid
        );
      } else {
        // 绑定新手机
        return (
          phone &&
          verifyCode &&
          this.isPhoneValid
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
    
    // 显示更换手机表单
    showChangePhone() {
      this.showChangeForm = true;
    },
    
    // 选择国家/地区
    bindPickerChange(e) {
      this.countryIndex = e.detail.value;
    },
    
    // 发送当前手机验证码
    sendCurrentVerifyCode() {
      // 模拟发送验证码
      uni.showToast({
        title: '验证码已发送',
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
    
    // 发送新手机验证码
    sendNewVerifyCode() {
      if (!this.isPhoneValid) {
        uni.showToast({
          title: '请输入有效的手机号',
          icon: 'none'
        });
        return;
      }
      
      // 模拟发送验证码
      uni.showToast({
        title: '验证码已发送',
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
        title: this.userInfo.phone ? '更换中...' : '绑定中...'
      });
      
      // 模拟API请求
      setTimeout(() => {
        uni.hideLoading();
        
        // 操作成功
        uni.showToast({
          title: this.userInfo.phone ? '手机号更换成功' : '手机号绑定成功',
          icon: 'success'
        });
        
        // 更新用户信息
        this.userInfo.phone = this.formData.phone;
        
        // 重置表单
        this.formData = {
          currentVerifyCode: '',
          phone: '',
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
.bind-phone-page {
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
      
      .phone-display {
        height: 50px;
        background-color: #f5f5f5;
        border-radius: 8px;
        display: flex;
        align-items: center;
        padding: 0 15px;
        margin-bottom: 15px;
        
        .phone-text {
          font-size: 16px;
          color: #333;
        }
      }
      
      .form-item {
        display: flex;
        align-items: center;
        
        .country-picker {
          display: flex;
          align-items: center;
          height: 50px;
          padding: 0 10px;
          background-color: #f5f5f5;
          border-radius: 8px 0 0 8px;
          border-right: 1px solid #e0e0e0;
          
          .country-code {
            font-size: 15px;
            color: #333;
            margin-right: 5px;
          }
        }
        
        .form-input {
          flex: 1;
          height: 50px;
          padding: 0 15px;
          border: 1px solid #e0e0e0;
          font-size: 15px;
          color: #333;
          background-color: #fff;
          
          &.phone-input {
            border-radius: 0 8px 8px 0;
            border-left: none;
          }
          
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