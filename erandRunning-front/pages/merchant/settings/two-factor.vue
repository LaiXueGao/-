<template>
  <view class="two-factor-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="两步验证"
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
      <!-- 两步验证状态卡片 -->
      <view class="status-card">
        <view class="status-header">
          <view class="status-icon" :class="{ active: twoFactorEnabled }">
            <uni-icons :type="twoFactorEnabled ? 'checkmarkempty' : 'closeempty'" size="24" :color="twoFactorEnabled ? '#52C41A' : '#FF4D4F'"></uni-icons>
          </view>
          <view class="status-info">
            <text class="status-title">两步验证</text>
            <text class="status-desc">{{ twoFactorEnabled ? '已开启' : '已关闭' }}</text>
          </view>
          <switch 
            :checked="twoFactorEnabled" 
            @change="toggleTwoFactor" 
            color="#FF9900"
            class="status-switch"
          />
        </view>
        <text class="status-detail">{{ twoFactorEnabled ? '您的账户已启用两步验证，登录时需要额外验证' : '建议开启两步验证，提高账户安全性' }}</text>
      </view>
      
      <!-- 验证方式选择 -->
      <view class="method-section" v-if="twoFactorEnabled">
        <view class="section-title">验证方式</view>
        <view class="method-list">
          <view 
            class="method-item" 
            :class="{ active: selectedMethod === item.value }" 
            v-for="item in verifyMethods" 
            :key="item.value"
            @click="selectMethod(item.value)"
          >
            <view class="method-icon">
              <uni-icons :type="item.icon" size="20" color="#FF9900"></uni-icons>
            </view>
            <view class="method-info">
              <text class="method-name">{{ item.name }}</text>
              <text class="method-desc">{{ item.desc }}</text>
            </view>
            <view class="method-radio">
              <radio :checked="selectedMethod === item.value" color="#FF9900" />
            </view>
          </view>
        </view>
      </view>
      
      <!-- 设置两步验证 -->
      <view class="setup-section" v-if="showSetup">
        <view class="section-title">设置两步验证</view>
        
        <!-- 步骤指示器 -->
        <view class="steps-indicator">
          <view class="step" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
            <view class="step-number">1</view>
            <text class="step-text">选择验证方式</text>
          </view>
          <view class="step-line" :class="{ active: currentStep > 1 }"></view>
          <view class="step" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
            <view class="step-number">2</view>
            <text class="step-text">验证身份</text>
          </view>
          <view class="step-line" :class="{ active: currentStep > 2 }"></view>
          <view class="step" :class="{ active: currentStep >= 3 }">
            <view class="step-number">3</view>
            <text class="step-text">完成设置</text>
          </view>
        </view>
        
        <!-- 步骤1：选择验证方式 -->
        <view class="step-content" v-if="currentStep === 1">
          <view class="step-title">选择验证方式</view>
          <view class="method-list">
            <view 
              class="method-item" 
              :class="{ active: selectedMethod === item.value }" 
              v-for="item in verifyMethods" 
              :key="item.value"
              @click="selectMethod(item.value)"
            >
              <view class="method-icon">
                <uni-icons :type="item.icon" size="20" color="#FF9900"></uni-icons>
              </view>
              <view class="method-info">
                <text class="method-name">{{ item.name }}</text>
                <text class="method-desc">{{ item.desc }}</text>
              </view>
              <view class="method-radio">
                <radio :checked="selectedMethod === item.value" color="#FF9900" />
              </view>
            </view>
          </view>
          <view class="step-actions">
            <button class="next-btn" :disabled="!selectedMethod" @click="nextStep">下一步</button>
          </view>
        </view>
        
        <!-- 步骤2：验证身份 -->
        <view class="step-content" v-if="currentStep === 2">
          <view class="step-title">验证身份</view>
          <view class="verify-desc">为了您的账户安全，请完成身份验证</view>
          
          <!-- 短信验证 -->
          <view class="verify-form" v-if="selectedMethod === 'sms'">
            <view class="form-item">
              <text class="form-label">手机号</text>
              <view class="phone-display">{{ maskedPhone }}</view>
            </view>
            <view class="form-item">
              <text class="form-label">验证码</text>
              <view class="input-group">
                <input 
                  class="form-input" 
                  type="text" 
                  v-model="verifyCode" 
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
          </view>
          
          <!-- 邮箱验证 -->
          <view class="verify-form" v-if="selectedMethod === 'email'">
            <view class="form-item">
              <text class="form-label">邮箱</text>
              <view class="email-display">{{ maskedEmail }}</view>
            </view>
            <view class="form-item">
              <text class="form-label">验证码</text>
              <view class="input-group">
                <input 
                  class="form-input" 
                  type="text" 
                  v-model="verifyCode" 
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
          </view>
          
          <!-- 身份验证器验证 -->
          <view class="verify-form" v-if="selectedMethod === 'authenticator'">
            <view class="form-item">
              <text class="form-label">验证码</text>
              <input 
                class="form-input" 
                type="text" 
                v-model="verifyCode" 
                placeholder="请输入验证器生成的6位数字验证码"
                maxlength="6"
              />
            </view>
          </view>
          
          <view class="step-actions">
            <button class="prev-btn" @click="prevStep">上一步</button>
            <button class="next-btn" :disabled="!verifyCode" @click="nextStep">下一步</button>
          </view>
        </view>
        
        <!-- 步骤3：完成设置 -->
        <view class="step-content" v-if="currentStep === 3">
          <view class="step-title">设置成功</view>
          <view class="success-icon">
            <uni-icons type="checkmarkempty" size="60" color="#52C41A"></uni-icons>
          </view>
          <view class="success-desc">两步验证已成功开启</view>
          <view class="backup-codes">
            <text class="backup-title">备用验证码</text>
            <text class="backup-desc">请妥善保存以下备用验证码，当您无法使用主要验证方式时使用</text>
            <view class="codes-list">
              <view class="code-item" v-for="(code, index) in backupCodes" :key="index">
                <text class="code-text">{{ code }}</text>
                <button class="copy-btn" @click="copyCode(code)">复制</button>
              </view>
            </view>
          </view>
          <view class="step-actions">
            <button class="complete-btn" @click="completeSetup">完成设置</button>
          </view>
        </view>
      </view>
      
      <!-- 备用验证码 -->
      <view class="backup-section" v-if="twoFactorEnabled && !showSetup">
        <view class="section-header">
          <text class="section-title">备用验证码</text>
          <button class="refresh-btn" @click="refreshBackupCodes">刷新</button>
        </view>
        <view class="backup-codes-list">
          <view class="backup-code-item" v-for="(code, index) in backupCodes" :key="index">
            <text class="backup-code-text">{{ code }}</text>
            <button class="copy-btn" @click="copyCode(code)">复制</button>
          </view>
        </view>
        <text class="backup-desc">当您无法使用主要验证方式时，可以使用以上备用验证码</text>
      </view>
      
      <!-- 安全提示 -->
      <view class="security-tips">
        <view class="tips-header">
          <uni-icons type="info" size="16" color="#FF9900"></uni-icons>
          <text class="tips-title-text">安全提示</text>
        </view>
        <view class="tips-content">
          <text class="tips-text">1. 两步验证可以大幅提高账户安全性，防止账户被盗用</text>
          <text class="tips-text">2. 请确保您的验证方式（手机/邮箱/验证器）始终可用</text>
          <text class="tips-text">3. 备用验证码请妥善保管，不要与他人分享</text>
          <text class="tips-text">4. 如更换手机号或邮箱，请及时更新两步验证设置</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 两步验证状态
      twoFactorEnabled: false,
      
      // 是否显示设置流程
      showSetup: false,
      
      // 当前步骤
      currentStep: 1,
      
      // 选中的验证方式
      selectedMethod: '',
      
      // 验证方式列表
      verifyMethods: [
        {
          value: 'sms',
          name: '短信验证',
          desc: '通过手机短信接收验证码',
          icon: 'phone'
        },
        {
          value: 'email',
          name: '邮箱验证',
          desc: '通过邮箱接收验证码',
          icon: 'email'
        },
        {
          value: 'authenticator',
          name: '身份验证器',
          desc: '使用身份验证器应用生成验证码',
          icon: 'checkmarkempty'
        }
      ],
      
      // 用户信息
      userInfo: {
        phone: '13812345678',
        email: 'merchant@example.com'
      },
      
      // 验证码
      verifyCode: '',
      
      // 倒计时
      countdown: 0,
      countdownTimer: null,
      
      // 备用验证码
      backupCodes: [
        'ABCD-EFGH',
        'IJKL-MNOP',
        'QRST-UVWX',
        'YZAB-CDEF',
        'GHIJ-KLMN',
        'OPQR-STUV',
        'WXYZ-ABCD',
        'EFGH-IJKL'
      ]
    }
  },
  
  computed: {
    // 脱敏手机号
    maskedPhone() {
      if (!this.userInfo.phone) return '';
      return this.userInfo.phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');
    },
    
    // 脱敏邮箱
    maskedEmail() {
      if (!this.userInfo.email) return '';
      const email = this.userInfo.email;
      const atIndex = email.indexOf('@');
      if (atIndex <= 3) {
        return email.substring(0, 1) + '***' + email.substring(atIndex);
      }
      return email.substring(0, 3) + '***' + email.substring(atIndex);
    }
  },
  
  onLoad() {
    // 加载用户信息
    this.loadUserInfo();
  },
  
  onUnload() {
    // 页面卸载时清除倒计时
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer);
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
    
    // 切换两步验证状态
    toggleTwoFactor(e) {
      const enabled = e.detail.value;
      
      if (enabled) {
        // 开启两步验证
        this.showSetup = true;
        this.currentStep = 1;
      } else {
        // 关闭两步验证
        this.disableTwoFactor();
      }
    },
    
    // 关闭两步验证
    disableTwoFactor() {
      uni.showModal({
        title: '关闭两步验证',
        content: '关闭两步验证将降低账户安全性，确定要关闭吗？',
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '处理中...'
            });
            
            setTimeout(() => {
              uni.hideLoading();
              this.twoFactorEnabled = false;
              uni.showToast({
                title: '已关闭两步验证',
                icon: 'success'
              });
            }, 1000);
          }
        }
      });
    },
    
    // 选择验证方式
    selectMethod(method) {
      this.selectedMethod = method;
    },
    
    // 下一步
    nextStep() {
      if (this.currentStep === 2 && !this.verifyCode) {
        uni.showToast({
          title: '请输入验证码',
          icon: 'none'
        });
        return;
      }
      
      if (this.currentStep < 3) {
        this.currentStep++;
        
        // 如果是第2步，发送验证码
        if (this.currentStep === 2 && (this.selectedMethod === 'sms' || this.selectedMethod === 'email')) {
          this.sendVerifyCode();
        }
      }
    },
    
    // 上一步
    prevStep() {
      if (this.currentStep > 1) {
        this.currentStep--;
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
    
    // 完成设置
    completeSetup() {
      uni.showLoading({
        title: '设置中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        this.twoFactorEnabled = true;
        this.showSetup = false;
        this.currentStep = 1;
        this.verifyCode = '';
        
        uni.showToast({
          title: '两步验证设置成功',
          icon: 'success'
        });
      }, 1000);
    },
    
    // 刷新备用验证码
    refreshBackupCodes() {
      uni.showLoading({
        title: '刷新中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        
        // 生成新的备用验证码
        this.generateBackupCodes();
        
        uni.showToast({
          title: '备用验证码已刷新',
          icon: 'success'
        });
      }, 1000);
    },
    
    // 生成备用验证码
    generateBackupCodes() {
      const codes = [];
      const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
      
      for (let i = 0; i < 8; i++) {
        let code = '';
        for (let j = 0; j < 8; j++) {
          if (j === 4) {
            code += '-';
          } else {
            code += chars.charAt(Math.floor(Math.random() * chars.length));
          }
        }
        codes.push(code);
      }
      
      this.backupCodes = codes;
    },
    
    // 复制验证码
    copyCode(code) {
      uni.setClipboardData({
        data: code,
        success: () => {
          uni.showToast({
            title: '已复制到剪贴板',
            icon: 'success'
          });
        }
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.two-factor-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding: 15px;
  }
  
  // 状态卡片
  .status-card {
    background-color: #fff;
    border-radius: 10px;
    padding: 20px;
    margin-bottom: 15px;
    
    .status-header {
      display: flex;
      align-items: center;
      margin-bottom: 15px;
      
      .status-icon {
        width: 50px;
        height: 50px;
        border-radius: 25px;
        background-color: #f5f5f5;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 15px;
        
        &.active {
          background-color: #F6FFED;
        }
      }
      
      .status-info {
        flex: 1;
        
        .status-title {
          display: block;
          font-size: 16px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .status-desc {
          display: block;
          font-size: 14px;
          color: #666;
        }
      }
      
      .status-switch {
        transform: scale(0.8);
      }
    }
    
    .status-detail {
      display: block;
      font-size: 13px;
      color: #666;
      line-height: 1.5;
    }
  }
  
  // 验证方式选择
  .method-section {
    background-color: #fff;
    border-radius: 10px;
    padding: 20px;
    margin-bottom: 15px;
    
    .section-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
      margin-bottom: 15px;
    }
    
    .method-list {
      .method-item {
        display: flex;
        align-items: center;
        padding: 15px;
        border-radius: 8px;
        margin-bottom: 10px;
        background-color: #f9f9f9;
        border: 1px solid #f0f0f0;
        
        &.active {
          background-color: #FFF7E6;
          border-color: #FF9900;
        }
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .method-icon {
          width: 40px;
          height: 40px;
          border-radius: 20px;
          background-color: #fff;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 15px;
        }
        
        .method-info {
          flex: 1;
          
          .method-name {
            display: block;
            font-size: 15px;
            font-weight: bold;
            color: #333;
            margin-bottom: 5px;
          }
          
          .method-desc {
            display: block;
            font-size: 13px;
            color: #666;
          }
        }
        
        .method-radio {
          margin-left: 10px;
        }
      }
    }
  }
  
  // 设置两步验证
  .setup-section {
    background-color: #fff;
    border-radius: 10px;
    padding: 20px;
    margin-bottom: 15px;
    
    .section-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
      margin-bottom: 20px;
      text-align: center;
    }
    
    // 步骤指示器
    .steps-indicator {
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 30px;
      
      .step {
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .step-number {
          width: 30px;
          height: 30px;
          border-radius: 15px;
          background-color: #f0f0f0;
          color: #999;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 14px;
          font-weight: bold;
          margin-bottom: 5px;
        }
        
        .step-text {
          font-size: 12px;
          color: #999;
        }
        
        &.active {
          .step-number {
            background-color: #FF9900;
            color: #fff;
          }
          
          .step-text {
            color: #FF9900;
          }
        }
        
        &.completed {
          .step-number {
            background-color: #52C41A;
            color: #fff;
          }
          
          .step-text {
            color: #52C41A;
          }
        }
      }
      
      .step-line {
        width: 40px;
        height: 2px;
        background-color: #f0f0f0;
        margin: 0 10px 15px;
        
        &.active {
          background-color: #52C41A;
        }
      }
    }
    
    // 步骤内容
    .step-content {
      .step-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
        margin-bottom: 15px;
        text-align: center;
      }
      
      .verify-desc {
        font-size: 14px;
        color: #666;
        text-align: center;
        margin-bottom: 20px;
      }
      
      .verify-form {
        .form-item {
          margin-bottom: 15px;
          
          .form-label {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 10px;
          }
          
          .phone-display, .email-display {
            height: 50px;
            background-color: #f5f5f5;
            border-radius: 8px;
            display: flex;
            align-items: center;
            padding: 0 15px;
            font-size: 15px;
            color: #333;
            margin-bottom: 15px;
          }
          
          .input-group {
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
        }
      }
      
      .success-icon {
        width: 80px;
        height: 80px;
        border-radius: 40px;
        background-color: #F6FFED;
        display: flex;
        align-items: center;
        justify-content: center;
        margin: 0 auto 20px;
      }
      
      .success-desc {
        font-size: 16px;
        font-weight: bold;
        color: #333;
        text-align: center;
        margin-bottom: 20px;
      }
      
      .backup-codes {
        background-color: #f9f9f9;
        border-radius: 8px;
        padding: 15px;
        margin-bottom: 20px;
        
        .backup-title {
          display: block;
          font-size: 15px;
          font-weight: bold;
          color: #333;
          margin-bottom: 10px;
        }
        
        .backup-desc {
          display: block;
          font-size: 13px;
          color: #666;
          line-height: 1.5;
          margin-bottom: 15px;
        }
        
        .codes-list {
          .code-item {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 10px 15px;
            background-color: #fff;
            border-radius: 6px;
            margin-bottom: 8px;
            
            &:last-child {
              margin-bottom: 0;
            }
            
            .code-text {
              font-size: 14px;
              font-weight: bold;
              color: #333;
              font-family: monospace;
            }
            
            .copy-btn {
              height: 28px;
              padding: 0 10px;
              background-color: #FF9900;
              color: #fff;
              font-size: 12px;
              border: none;
              border-radius: 4px;
            }
          }
        }
      }
      
      .step-actions {
        display: flex;
        justify-content: space-between;
        
        .prev-btn, .next-btn, .complete-btn {
          height: 44px;
          padding: 0 20px;
          font-size: 15px;
          font-weight: bold;
          border: none;
          border-radius: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
        }
        
        .prev-btn {
          background-color: #f0f0f0;
          color: #666;
          flex: 1;
          margin-right: 10px;
        }
        
        .next-btn, .complete-btn {
          background-color: #FF9900;
          color: #fff;
          flex: 2;
          
          &:disabled {
            background-color: #ccc;
          }
        }
      }
    }
  }
  
  // 备用验证码
  .backup-section {
    background-color: #fff;
    border-radius: 10px;
    padding: 20px;
    margin-bottom: 15px;
    
    .section-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 15px;
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .refresh-btn {
        height: 32px;
        padding: 0 12px;
        background-color: #f0f0f0;
        color: #666;
        font-size: 13px;
        border: none;
        border-radius: 6px;
      }
    }
    
    .backup-codes-list {
      .backup-code-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 10px 15px;
        background-color: #f9f9f9;
        border-radius: 6px;
        margin-bottom: 8px;
        
        &:last-child {
          margin-bottom: 15px;
        }
        
        .backup-code-text {
          font-size: 14px;
          font-weight: bold;
          color: #333;
          font-family: monospace;
        }
        
        .copy-btn {
          height: 28px;
          padding: 0 10px;
          background-color: #FF9900;
          color: #fff;
          font-size: 12px;
          border: none;
          border-radius: 4px;
        }
      }
    }
    
    .backup-desc {
      display: block;
      font-size: 13px;
      color: #666;
      line-height: 1.5;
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