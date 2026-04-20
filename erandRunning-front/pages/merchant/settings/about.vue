<template>
  <view class="about-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="关于我们"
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
      <!-- 应用信息 -->
      <view class="app-info-section">
        <view class="app-logo">
          <image src="/static/logo.png" mode="aspectFit" class="logo-img"></image>
        </view>
        <text class="app-name">饿了么商家版</text>
        <text class="app-version">版本 {{ appVersion }}</text>
      </view>
      
      <!-- 平台介绍 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="shop" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">平台介绍</text>
        </view>
        <view class="intro-content">
          <text class="intro-text">饿了么商家版是为餐饮商家提供的一站式经营管理平台，帮助商家轻松管理订单、商品、营销活动和财务数据，提升经营效率，实现数字化转型。</text>
          <text class="intro-text">我们致力于为商家提供最优质的服务和最便捷的管理工具，让商家能够专注于美食制作和顾客服务，实现生意增长。</text>
        </view>
      </view>
      
      <!-- 核心功能 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="star" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">核心功能</text>
        </view>
        <view class="feature-list">
          <view class="feature-item">
            <view class="feature-icon">
              <uni-icons type="list" size="20" color="#FF9900"></uni-icons>
            </view>
            <view class="feature-info">
              <text class="feature-name">订单管理</text>
              <text class="feature-desc">实时接收订单，快速处理，提高接单效率</text>
            </view>
          </view>
          <view class="feature-item">
            <view class="feature-icon">
              <uni-icons type="cart" size="20" color="#FF9900"></uni-icons>
            </view>
            <view class="feature-info">
              <text class="feature-name">商品管理</text>
              <text class="feature-desc">轻松上架商品，分类管理，库存实时同步</text>
            </view>
          </view>
          <view class="feature-item">
            <view class="feature-icon">
              <uni-icons type="gift" size="20" color="#FF9900"></uni-icons>
            </view>
            <view class="feature-info">
              <text class="feature-name">营销活动</text>
              <text class="feature-desc">多样化营销工具，吸引顾客，提升销量</text>
            </view>
          </view>
          <view class="feature-item">
            <view class="feature-icon">
              <uni-icons type="wallet" size="20" color="#FF9900"></uni-icons>
            </view>
            <view class="feature-info">
              <text class="feature-name">财务管理</text>
              <text class="feature-desc">收支明细清晰，财务报表一键生成</text>
            </view>
          </view>
          <view class="feature-item">
            <view class="feature-icon">
              <uni-icons type="chart" size="20" color="#FF9900"></uni-icons>
            </view>
            <view class="feature-info">
              <text class="feature-name">数据分析</text>
              <text class="feature-desc">多维度数据分析，助力经营决策</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 联系我们 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="phone" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">联系我们</text>
        </view>
        <view class="contact-list">
          <view class="contact-item" @click="makePhoneCall">
            <view class="contact-info">
              <text class="contact-label">客服热线</text>
              <text class="contact-value">400-123-4567</text>
            </view>
            <uni-icons type="phone" size="16" color="#FF9900"></uni-icons>
          </view>
          <view class="contact-item" @click="copyEmail">
            <view class="contact-info">
              <text class="contact-label">商务合作</text>
              <text class="contact-value">business@ele.me</text>
            </view>
            <uni-icons type="email" size="16" color="#FF9900"></uni-icons>
          </view>
          <view class="contact-item" @click="openWebsite">
            <view class="contact-info">
              <text class="contact-label">官方网站</text>
              <text class="contact-value">www.ele.me</text>
            </view>
            <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
          </view>
        </view>
      </view>
      
      <!-- 法律信息 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="document" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">法律信息</text>
        </view>
        <view class="legal-list">
          <view class="legal-item" @click="goToPrivacyPolicy">
            <text class="legal-name">隐私政策</text>
            <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
          </view>
          <view class="legal-item" @click="goToUserAgreement">
            <text class="legal-name">用户协议</text>
            <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
          </view>
          <view class="legal-item" @click="goToBusinessLicense">
            <text class="legal-name">营业执照</text>
            <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
          </view>
        </view>
      </view>
      
      <!-- 版权信息 -->
      <view class="copyright-section">
        <text class="copyright-text">Copyright © 2023 饿了么商家版</text>
        <text class="copyright-text">All Rights Reserved</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 应用版本
      appVersion: '2.5.1'
    }
  },
  
  onLoad() {
    // 获取应用版本
    this.getAppVersion();
  },
  
  methods: {
    // 获取应用版本
    getAppVersion() {
      // #ifdef APP-PLUS
      plus.runtime.getProperty(plus.runtime.appid, (wgtinfo) => {
        this.appVersion = wgtinfo.version;
      });
      // #endif
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 拨打电话
    makePhoneCall() {
      uni.makePhoneCall({
        phoneNumber: '400-123-4567'
      });
    },
    
    // 复制邮箱
    copyEmail() {
      uni.setClipboardData({
        data: 'business@ele.me',
        success: () => {
          uni.showToast({
            title: '邮箱已复制',
            icon: 'success'
          });
        }
      });
    },
    
    // 打开网站
    openWebsite() {
      // #ifdef H5
      window.open('https://www.ele.me', '_blank');
      // #endif
      
      // #ifndef H5
      uni.showModal({
        title: '提示',
        content: '请在浏览器中访问 www.ele.me',
        showCancel: false
      });
      // #endif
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
    
    // 跳转到营业执照
    goToBusinessLicense() {
      uni.navigateTo({
        url: '/pages/merchant/settings/business-license'
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.about-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding: 15px;
  }
  
  // 应用信息
  .app-info-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 30px 0;
    background-color: #fff;
    border-radius: 10px;
    margin-bottom: 15px;
    
    .app-logo {
      width: 80px;
      height: 80px;
      margin-bottom: 15px;
      
      .logo-img {
        width: 100%;
        height: 100%;
      }
    }
    
    .app-name {
      font-size: 20px;
      font-weight: bold;
      color: #333;
      margin-bottom: 5px;
    }
    
    .app-version {
      font-size: 14px;
      color: #999;
    }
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
    
    // 平台介绍
    .intro-content {
      padding: 15px;
      
      .intro-text {
        display: block;
        font-size: 14px;
        color: #666;
        line-height: 1.6;
        margin-bottom: 10px;
        
        &:last-child {
          margin-bottom: 0;
        }
      }
    }
    
    // 核心功能
    .feature-list {
      .feature-item {
        display: flex;
        align-items: flex-start;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .feature-icon {
          width: 40px;
          height: 40px;
          background-color: #FFF7E6;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 15px;
        }
        
        .feature-info {
          flex: 1;
          
          .feature-name {
            display: block;
            font-size: 15px;
            font-weight: bold;
            color: #333;
            margin-bottom: 5px;
          }
          
          .feature-desc {
            display: block;
            font-size: 13px;
            color: #999;
            line-height: 1.4;
          }
        }
      }
    }
    
    // 联系我们
    .contact-list {
      .contact-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .contact-info {
          flex: 1;
          
          .contact-label {
            display: block;
            font-size: 15px;
            color: #333;
            margin-bottom: 5px;
          }
          
          .contact-value {
            display: block;
            font-size: 14px;
            color: #FF9900;
          }
        }
      }
    }
    
    // 法律信息
    .legal-list {
      .legal-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .legal-name {
          font-size: 15px;
          color: #333;
        }
      }
    }
  }
  
  // 版权信息
  .copyright-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 20px 0;
    
    .copyright-text {
      font-size: 12px;
      color: #999;
      margin-bottom: 5px;
      
      &:last-child {
        margin-bottom: 0;
      }
    }
  }
}
</style>