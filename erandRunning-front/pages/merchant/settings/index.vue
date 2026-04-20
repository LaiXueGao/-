<template>
  <view class="settings-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="账户设置"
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
      <!-- 用户信息卡片 -->
      <view class="user-card">
        <view class="user-info">
          <image class="user-avatar" :src="userInfo.avatar" mode="aspectFill"></image>
          <view class="user-detail">
            <text class="user-name">{{ userInfo.name }}</text>
            <text class="user-role">{{ userInfo.role }}</text>
          </view>
          <view class="edit-btn" @click="goToEditProfile">
            <uni-icons type="gear" size="20" color="#FF9900"></uni-icons>
          </view>
        </view>
        <view class="shop-info">
          <text class="shop-name">{{ shopInfo.name }}</text>
          <text class="shop-id">店铺ID: {{ shopInfo.id }}</text>
        </view>
      </view>
      
      <!-- 账户安全 -->
      <view class="settings-section">
        <view class="section-title">账户安全</view>
        <view class="settings-list">
          <view class="settings-item" @click="goToChangePassword">
            <view class="item-left">
              <uni-icons type="locked" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">修改密码</text>
            </view>
            <view class="item-right">
              <text class="item-desc">上次修改: {{ userInfo.lastPasswordChange }}</text>
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
          
          <view class="settings-item" @click="goToBindPhone">
            <view class="item-left">
              <uni-icons type="phone" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">绑定手机</text>
            </view>
            <view class="item-right">
              <text class="item-desc">{{ userInfo.phone || '未绑定' }}</text>
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
          
          <view class="settings-item" @click="goToBindEmail">
            <view class="item-left">
              <uni-icons type="email" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">绑定邮箱</text>
            </view>
            <view class="item-right">
              <text class="item-desc">{{ userInfo.email || '未绑定' }}</text>
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
          
          <view class="settings-item" @click="goToTwoFactor">
            <view class="item-left">
              <uni-icons type="checkmarkempty" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">两步验证</text>
            </view>
            <view class="item-right">
              <text class="item-desc" :style="{ color: userInfo.twoFactorEnabled ? '#52C41A' : '#999' }">
                {{ userInfo.twoFactorEnabled ? '已开启' : '未开启' }}
              </text>
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 店铺设置 -->
      <view class="settings-section">
        <view class="section-title">店铺设置</view>
        <view class="settings-list">
          <view class="settings-item" @click="goToShopInfo">
            <view class="item-left">
              <uni-icons type="shop" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">店铺信息</text>
            </view>
            <view class="item-right">
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
          
          <view class="settings-item" @click="goToShopHours">
            <view class="item-left">
              <uni-icons type="clock" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">营业时间</text>
            </view>
            <view class="item-right">
              <text class="item-desc">{{ shopInfo.hours }}</text>
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
          
          <view class="settings-item" @click="goToDeliverySettings">
            <view class="item-left">
              <uni-icons type="location" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">配送范围</text>
            </view>
            <view class="item-right">
              <text class="item-desc">{{ shopInfo.deliveryRange }}km</text>
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
          
          <view class="settings-item" @click="goToPaymentSettings">
            <view class="item-left">
              <uni-icons type="wallet" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">支付设置</text>
            </view>
            <view class="item-right">
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 通知设置 -->
      <view class="settings-section">
        <view class="section-title">通知设置</view>
        <view class="settings-list">
          <view class="settings-item">
            <view class="item-left">
              <uni-icons type="notification" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">新订单通知</text>
            </view>
            <view class="item-right">
              <switch 
                :checked="notificationSettings.newOrder" 
                @change="toggleNotification('newOrder', $event)"
                color="#FF9900"
              ></switch>
            </view>
          </view>
          
          <view class="settings-item">
            <view class="item-left">
              <uni-icons type="notification" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">退款通知</text>
            </view>
            <view class="item-right">
              <switch 
                :checked="notificationSettings.refund" 
                @change="toggleNotification('refund', $event)"
                color="#FF9900"
              ></switch>
            </view>
          </view>
          
          <view class="settings-item">
            <view class="item-left">
              <uni-icons type="notification" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">评价通知</text>
            </view>
            <view class="item-right">
              <switch 
                :checked="notificationSettings.review" 
                @change="toggleNotification('review', $event)"
                color="#FF9900"
              ></switch>
            </view>
          </view>
          
          <view class="settings-item">
            <view class="item-left">
              <uni-icons type="notification" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">系统通知</text>
            </view>
            <view class="item-right">
              <switch 
                :checked="notificationSettings.system" 
                @change="toggleNotification('system', $event)"
                color="#FF9900"
              ></switch>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 其他设置 -->
      <view class="settings-section">
        <view class="section-title">其他设置</view>
        <view class="settings-list">
          <view class="settings-item" @click="goToLanguageSettings">
            <view class="item-left">
              <uni-icons type="world" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">语言设置</text>
            </view>
            <view class="item-right">
              <text class="item-desc">{{ currentLanguage }}</text>
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
          
          <view class="settings-item" @click="goToPrivacySettings">
            <view class="item-left">
              <uni-icons type="eye-slash" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">隐私设置</text>
            </view>
            <view class="item-right">
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
          
          <view class="settings-item" @click="goToAbout">
            <view class="item-left">
              <uni-icons type="info" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">关于我们</text>
            </view>
            <view class="item-right">
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
          
          <view class="settings-item" @click="goToFeedback">
            <view class="item-left">
              <uni-icons type="help" size="20" color="#FF9900"></uni-icons>
              <text class="item-title">意见反馈</text>
            </view>
            <view class="item-right">
              <uni-icons type="arrowright" size="16" color="#999"></uni-icons>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 退出登录 -->
      <view class="logout-section">
        <button class="logout-btn" @click="showLogoutConfirm">退出登录</button>
      </view>
      
      <!-- 版本信息 -->
      <view class="version-info">
        <text class="version-text">当前版本: {{ appVersion }}</text>
      </view>
    </view>
    
    <!-- 退出登录确认弹窗 -->
    <uni-popup ref="logoutPopup" type="dialog">
      <uni-popup-dialog 
        title="提示" 
        content="确定要退出登录吗？" 
        :duration="0" 
        :before-close="true" 
        @confirm="confirmLogout" 
        @close="cancelLogout"
      ></uni-popup-dialog>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 用户信息
      userInfo: {
        name: '张老板',
        avatar: '/static/images/avatar.png',
        role: '店主',
        phone: '138****5678',
        email: 'zhang@example.com',
        lastPasswordChange: '2023-10-15',
        twoFactorEnabled: false
      },
      
      // 店铺信息
      shopInfo: {
        name: '美味餐厅',
        id: 'SHOP10086',
        hours: '09:00-22:00',
        deliveryRange: 5
      },
      
      // 通知设置
      notificationSettings: {
        newOrder: true,
        refund: true,
        review: true,
        system: false
      },
      
      // 当前语言
      currentLanguage: '简体中文',
      
      // 应用版本
      appVersion: 'v1.0.0'
    }
  },
  
  onLoad() {
    this.loadSettings();
  },
  
  methods: {
    // 加载设置
    loadSettings() {
      // 从本地存储加载设置
      try {
        const notificationSettings = uni.getStorageSync('notificationSettings');
        if (notificationSettings) {
          this.notificationSettings = JSON.parse(notificationSettings);
        }
        
        const currentLanguage = uni.getStorageSync('currentLanguage');
        if (currentLanguage) {
          this.currentLanguage = currentLanguage;
        }
      } catch (e) {
        console.error('加载设置失败', e);
      }
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 跳转到编辑个人资料
    goToEditProfile() {
      uni.navigateTo({
        url: '/pages/merchant/settings/edit-profile'
      });
    },
    
    // 跳转到修改密码
    goToChangePassword() {
      uni.navigateTo({
        url: '/pages/merchant/settings/change-password'
      });
    },
    
    // 跳转到绑定手机
    goToBindPhone() {
      uni.navigateTo({
        url: '/pages/merchant/settings/bind-phone'
      });
    },
    
    // 跳转到绑定邮箱
    goToBindEmail() {
      uni.navigateTo({
        url: '/pages/merchant/settings/bind-email'
      });
    },
    
    // 跳转到两步验证
    goToTwoFactor() {
      uni.navigateTo({
        url: '/pages/merchant/settings/two-factor'
      });
    },
    
    // 跳转到店铺信息
    goToShopInfo() {
      uni.navigateTo({
        url: '/pages/merchant/shop/edit'
      });
    },
    
    // 跳转到营业时间
    goToShopHours() {
      uni.navigateTo({
        url: '/pages/merchant/settings/shop-hours'
      });
    },
    
    // 跳转到配送范围
    goToDeliverySettings() {
      uni.navigateTo({
        url: '/pages/merchant/settings/delivery-range'
      });
    },
    
    // 跳转到支付设置
    goToPaymentSettings() {
      uni.navigateTo({
        url: '/pages/merchant/settings/payment-settings'
      });
    },
    
    // 跳转到语言设置
    goToLanguageSettings() {
      uni.navigateTo({
        url: '/pages/merchant/settings/language'
      });
    },
    
    // 跳转到隐私设置
    goToPrivacySettings() {
      uni.navigateTo({
        url: '/pages/merchant/settings/privacy'
      });
    },
    
    // 跳转到关于我们
    goToAbout() {
      uni.navigateTo({
        url: '/pages/merchant/settings/about'
      });
    },
    
    // 跳转到意见反馈
    goToFeedback() {
      uni.navigateTo({
        url: '/pages/merchant/settings/feedback'
      });
    },
    
    // 切换通知设置
    toggleNotification(type, event) {
      this.notificationSettings[type] = event.detail.value;
      
      // 保存到本地存储
      try {
        uni.setStorageSync('notificationSettings', JSON.stringify(this.notificationSettings));
      } catch (e) {
        console.error('保存通知设置失败', e);
      }
      
      // 发送通知设置更新请求
      this.updateNotificationSettings();
    },
    
    // 更新通知设置
    updateNotificationSettings() {
      // 这里应该调用API更新通知设置
      console.log('更新通知设置:', this.notificationSettings);
    },
    
    // 显示退出登录确认
    showLogoutConfirm() {
      this.$refs.logoutPopup.open();
    },
    
    // 确认退出登录
    confirmLogout() {
      // 清除登录信息
      try {
        uni.removeStorageSync('token');
        uni.removeStorageSync('userInfo');
      } catch (e) {
        console.error('清除登录信息失败', e);
      }
      
      // 跳转到登录页
      uni.reLaunch({
        url: '/pages/login/login'
      });
    },
    
    // 取消退出登录
    cancelLogout() {
      this.$refs.logoutPopup.close();
    }
  }
}
</script>

<style lang="scss" scoped>
.settings-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 用户信息卡片
  .user-card {
    background-color: #FF9900;
    padding: 20px;
    margin: 0 10px 15px;
    border-radius: 10px;
    color: #fff;
    
    .user-info {
      display: flex;
      align-items: center;
      margin-bottom: 15px;
      
      .user-avatar {
        width: 60px;
        height: 60px;
        border-radius: 30px;
        border: 2px solid #fff;
        margin-right: 15px;
      }
      
      .user-detail {
        flex: 1;
        
        .user-name {
          display: block;
          font-size: 18px;
          font-weight: bold;
          margin-bottom: 5px;
        }
        
        .user-role {
          font-size: 14px;
          opacity: 0.8;
        }
      }
      
      .edit-btn {
        width: 40px;
        height: 40px;
        border-radius: 20px;
        background-color: rgba(255, 255, 255, 0.2);
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
    
    .shop-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .shop-name {
        font-size: 16px;
        font-weight: bold;
      }
      
      .shop-id {
        font-size: 14px;
        opacity: 0.8;
      }
    }
  }
  
  // 设置区块
  .settings-section {
    margin: 0 10px 15px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-title {
      padding: 15px;
      font-size: 16px;
      font-weight: bold;
      color: #333;
      border-bottom: 1px solid #f0f0f0;
    }
    
    .settings-list {
      .settings-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .item-left {
          display: flex;
          align-items: center;
          
          .item-title {
            margin-left: 10px;
            font-size: 15px;
            color: #333;
          }
        }
        
        .item-right {
          display: flex;
          align-items: center;
          
          .item-desc {
            font-size: 14px;
            color: #999;
            margin-right: 5px;
          }
        }
      }
    }
  }
  
  // 退出登录
  .logout-section {
    margin: 0 10px 15px;
    
    .logout-btn {
      width: 100%;
      height: 50px;
      background-color: #fff;
      color: #FF4D4F;
      font-size: 16px;
      font-weight: bold;
      border: none;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
  
  // 版本信息
  .version-info {
    text-align: center;
    padding: 10px;
    
    .version-text {
      font-size: 12px;
      color: #999;
    }
  }
}
</style>