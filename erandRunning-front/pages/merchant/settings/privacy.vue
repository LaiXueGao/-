<template>
  <view class="privacy-settings-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="隐私设置"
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
      <!-- 账号隐私 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="person" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">账号隐私</text>
        </view>
        <view class="setting-list">
          <view class="setting-item" @click="goToPhonePrivacy">
            <view class="setting-info">
              <text class="setting-name">手机号隐私</text>
              <text class="setting-desc">设置手机号可见范围</text>
            </view>
            <view class="setting-value">
              <text class="value-text">{{ phonePrivacyText }}</text>
              <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
            </view>
          </view>
          <view class="setting-item" @click="goToEmailPrivacy">
            <view class="setting-info">
              <text class="setting-name">邮箱隐私</text>
              <text class="setting-desc">设置邮箱可见范围</text>
            </view>
            <view class="setting-value">
              <text class="value-text">{{ emailPrivacyText }}</text>
              <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
            </view>
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">实名信息</text>
              <text class="setting-desc">仅用于身份验证，不会对外展示</text>
            </view>
            <view class="setting-value">
              <text class="value-text">已保护</text>
              <uni-icons type="locked" size="14" color="#FF9900"></uni-icons>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 店铺隐私 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="shop" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">店铺隐私</text>
        </view>
        <view class="setting-list">
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">店铺地址</text>
              <text class="setting-desc">仅对下单顾客展示</text>
            </view>
            <switch 
              :checked="privacySettings.shopAddress" 
              @change="toggleSetting('shopAddress', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">店铺电话</text>
              <text class="setting-desc">仅对下单顾客展示</text>
            </view>
            <switch 
              :checked="privacySettings.shopPhone" 
              @change="toggleSetting('shopPhone', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">营业数据</text>
              <text class="setting-desc">仅自己可见</text>
            </view>
            <view class="setting-value">
              <text class="value-text">已保护</text>
              <uni-icons type="locked" size="14" color="#FF9900"></uni-icons>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 数据隐私 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="database" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">数据隐私</text>
        </view>
        <view class="setting-list">
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">订单数据</text>
              <text class="setting-desc">平台加密存储，仅您可查看</text>
            </view>
            <view class="setting-value">
              <text class="value-text">已加密</text>
              <uni-icons type="locked" size="14" color="#FF9900"></uni-icons>
            </view>
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">财务数据</text>
              <text class="setting-desc">平台加密存储，仅您可查看</text>
            </view>
            <view class="setting-value">
              <text class="value-text">已加密</text>
              <uni-icons type="locked" size="14" color="#FF9900"></uni-icons>
            </view>
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">顾客数据</text>
              <text class="setting-desc">脱敏处理，保护顾客隐私</text>
            </view>
            <view class="setting-value">
              <text class="value-text">已脱敏</text>
              <uni-icons type="locked" size="14" color="#FF9900"></uni-icons>
            </view>
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">数据分析</text>
              <text class="setting-desc">允许平台使用匿名数据进行统计分析</text>
            </view>
            <switch 
              :checked="privacySettings.dataAnalysis" 
              @change="toggleSetting('dataAnalysis', $event)" 
              color="#FF9900"
            />
          </view>
        </view>
      </view>
      
      <!-- 隐私协议 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="document" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">隐私协议</text>
        </view>
        <view class="setting-list">
          <view class="setting-item" @click="goToPrivacyPolicy">
            <view class="setting-info">
              <text class="setting-name">隐私政策</text>
              <text class="setting-desc">查看平台隐私政策</text>
            </view>
            <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
          </view>
          <view class="setting-item" @click="goToUserAgreement">
            <view class="setting-info">
              <text class="setting-name">用户协议</text>
              <text class="setting-desc">查看用户服务协议</text>
            </view>
            <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
          </view>
          <view class="setting-item" @click="goToDataUsage">
            <view class="setting-info">
              <text class="setting-name">数据使用说明</text>
              <text class="setting-desc">了解数据如何被使用</text>
            </view>
            <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
          </view>
        </view>
      </view>
      
      <!-- 隐私保护提示 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="info" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">隐私保护提示</text>
        </view>
        <view class="notice-content">
          <text class="notice-text">1. 我们采用银行级加密技术保护您的数据</text>
          <text class="notice-text">2. 未经您的同意，我们不会向第三方共享您的个人信息</text>
          <text class="notice-text">3. 您有权随时查看、修改或删除您的个人信息</text>
          <text class="notice-text">4. 如有隐私相关问题，请联系客服</text>
        </view>
      </view>
      
      <!-- 保存按钮 -->
      <view class="save-section">
        <button class="save-btn" @click="saveSettings">保存设置</button>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 隐私设置
      privacySettings: {
        // 店铺隐私
        shopAddress: true,
        shopPhone: true,
        
        // 数据隐私
        dataAnalysis: true
      },
      
      // 手机号隐私
      phonePrivacy: 'customers', // all: 所有人, customers: 仅顾客, private: 仅自己
      
      // 邮箱隐私
      emailPrivacy: 'private' // all: 所有人, customers: 仅顾客, private: 仅自己
    }
  },
  
  computed: {
    // 手机号隐私文本
    phonePrivacyText() {
      const options = {
        'all': '所有人可见',
        'customers': '仅顾客可见',
        'private': '仅自己可见'
      };
      return options[this.phonePrivacy] || '仅顾客可见';
    },
    
    // 邮箱隐私文本
    emailPrivacyText() {
      const options = {
        'all': '所有人可见',
        'customers': '仅顾客可见',
        'private': '仅自己可见'
      };
      return options[this.emailPrivacy] || '仅自己可见';
    }
  },
  
  onLoad() {
    // 加载隐私设置
    this.loadPrivacySettings();
  },
  
  methods: {
    // 加载隐私设置
    loadPrivacySettings() {
      // 模拟从API加载隐私设置
      // 实际项目中应该从API获取
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 切换隐私设置
    toggleSetting(key, e) {
      this.privacySettings[key] = e.detail.value;
    },
    
    // 跳转到手机号隐私设置
    goToPhonePrivacy() {
      uni.navigateTo({
        url: '/pages/merchant/settings/phone-privacy'
      });
    },
    
    // 跳转到邮箱隐私设置
    goToEmailPrivacy() {
      uni.navigateTo({
        url: '/pages/merchant/settings/email-privacy'
      });
    },
    
    // 跳转到隐私政策
    goToPrivacyPolicy() {
      uni.navigateTo({
        url: '/pages/merchant/settings/privacy-policy'
      });
    },
    
    // 跳转到用户协议
    goToUserAgreement() {
      uni.navigateTo({
        url: '/pages/merchant/settings/user-agreement'
      });
    },
    
    // 跳转到数据使用说明
    goToDataUsage() {
      uni.navigateTo({
        url: '/pages/merchant/settings/data-usage'
      });
    },
    
    // 保存设置
    saveSettings() {
      // 显示加载提示
      uni.showLoading({
        title: '保存中...'
      });
      
      // 模拟API请求
      setTimeout(() => {
        uni.hideLoading();
        
        uni.showToast({
          title: '保存成功',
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
.privacy-settings-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding: 15px;
  }
  
  // 区块
  .section {
    background-color: #fff;
    border-radius: 10px;
    margin-bottom: 15px;
    overflow: hidden;
    
    .section-header {
      display: flex;
      align-items: center;
      padding: 15px;
      background-color: #FFF7E6;
      
      .section-title {
        margin-left: 8px;
        font-size: 16px;
        font-weight: bold;
        color: #FF9900;
      }
    }
    
    .setting-list {
      .setting-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .setting-info {
          flex: 1;
          
          .setting-name {
            display: block;
            font-size: 15px;
            color: #333;
            margin-bottom: 5px;
          }
          
          .setting-desc {
            display: block;
            font-size: 13px;
            color: #999;
          }
        }
        
        .setting-value {
          display: flex;
          align-items: center;
          
          .value-text {
            font-size: 14px;
            color: #666;
            margin-right: 5px;
          }
        }
      }
    }
    
    // 隐私保护提示
    .notice-content {
      padding: 15px;
      
      .notice-text {
        display: block;
        font-size: 14px;
        color: #666;
        line-height: 1.6;
        margin-bottom: 8px;
        
        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }
  
  // 保存按钮
  .save-section {
    margin-top: 30px;
    
    .save-btn {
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
    }
  }
}
</style>