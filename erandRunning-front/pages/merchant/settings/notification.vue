<template>
  <view class="notification-settings-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="通知设置"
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
      <!-- 订单通知 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="list" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">订单通知</text>
        </view>
        <view class="setting-list">
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">新订单提醒</text>
              <text class="setting-desc">有新订单时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.newOrder" 
              @change="toggleSetting('newOrder', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">订单取消提醒</text>
              <text class="setting-desc">顾客取消订单时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.orderCancel" 
              @change="toggleSetting('orderCancel', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">订单完成提醒</text>
              <text class="setting-desc">订单完成时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.orderComplete" 
              @change="toggleSetting('orderComplete', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">订单退款提醒</text>
              <text class="setting-desc">有退款申请时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.orderRefund" 
              @change="toggleSetting('orderRefund', $event)" 
              color="#FF9900"
            />
          </view>
        </view>
      </view>
      
      <!-- 营销活动通知 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="gift" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">营销活动通知</text>
        </view>
        <view class="setting-list">
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">优惠券领取提醒</text>
              <text class="setting-desc">顾客领取优惠券时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.couponReceive" 
              @change="toggleSetting('couponReceive', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">优惠券使用提醒</text>
              <text class="setting-desc">顾客使用优惠券时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.couponUse" 
              @change="toggleSetting('couponUse', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">活动参与提醒</text>
              <text class="setting-desc">顾客参与营销活动时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.activityJoin" 
              @change="toggleSetting('activityJoin', $event)" 
              color="#FF9900"
            />
          </view>
        </view>
      </view>
      
      <!-- 财务通知 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="wallet" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">财务通知</text>
        </view>
        <view class="setting-list">
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">提现到账提醒</text>
              <text class="setting-desc">提现成功时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.withdrawSuccess" 
              @change="toggleSetting('withdrawSuccess', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">提现失败提醒</text>
              <text class="setting-desc">提现失败时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.withdrawFail" 
              @change="toggleSetting('withdrawFail', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">账单提醒</text>
              <text class="setting-desc">生成账单时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.billGenerate" 
              @change="toggleSetting('billGenerate', $event)" 
              color="#FF9900"
            />
          </view>
        </view>
      </view>
      
      <!-- 系统通知 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="gear" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">系统通知</text>
        </view>
        <view class="setting-list">
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">系统更新提醒</text>
              <text class="setting-desc">系统更新时通知您</text>
            </view>
            <switch 
              :checked="notificationSettings.systemUpdate" 
              @change="toggleSetting('systemUpdate', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">安全提醒</text>
              <text class="setting-desc">账户安全相关通知</text>
            </view>
            <switch 
              :checked="notificationSettings.securityAlert" 
              @change="toggleSetting('securityAlert', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">平台公告</text>
              <text class="setting-desc">平台重要公告通知</text>
            </view>
            <switch 
              :checked="notificationSettings.platformAnnouncement" 
              @change="toggleSetting('platformAnnouncement', $event)" 
              color="#FF9900"
            />
          </view>
        </view>
      </view>
      
      <!-- 通知方式 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="notification" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">通知方式</text>
        </view>
        <view class="setting-list">
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">应用内通知</text>
              <text class="setting-desc">在应用内接收通知</text>
            </view>
            <switch 
              :checked="notificationMethods.app" 
              @change="toggleMethod('app', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">短信通知</text>
              <text class="setting-desc">通过短信接收通知</text>
            </view>
            <switch 
              :checked="notificationMethods.sms" 
              @change="toggleMethod('sms', $event)" 
              color="#FF9900"
            />
          </view>
          <view class="setting-item">
            <view class="setting-info">
              <text class="setting-name">邮件通知</text>
              <text class="setting-desc">通过邮件接收通知</text>
            </view>
            <switch 
              :checked="notificationMethods.email" 
              @change="toggleMethod('email', $event)" 
              color="#FF9900"
            />
          </view>
        </view>
      </view>
      
      <!-- 通知免打扰 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="eye-slash" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">通知免打扰</text>
        </view>
        <view class="setting-list">
          <view class="setting-item" @click="goToQuietHours">
            <view class="setting-info">
              <text class="setting-name">免打扰时段</text>
              <text class="setting-desc">设置免打扰时间段</text>
            </view>
            <view class="setting-value">
              <text class="value-text">{{ quietHoursText }}</text>
              <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
            </view>
          </view>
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
      // 通知设置
      notificationSettings: {
        // 订单通知
        newOrder: true,
        orderCancel: true,
        orderComplete: true,
        orderRefund: true,
        
        // 营销活动通知
        couponReceive: true,
        couponUse: true,
        activityJoin: true,
        
        // 财务通知
        withdrawSuccess: true,
        withdrawFail: true,
        billGenerate: true,
        
        // 系统通知
        systemUpdate: true,
        securityAlert: true,
        platformAnnouncement: true
      },
      
      // 通知方式
      notificationMethods: {
        app: true,
        sms: false,
        email: false
      },
      
      // 免打扰时段
      quietHours: {
        enabled: false,
        startTime: '22:00',
        endTime: '08:00'
      }
    }
  },
  
  computed: {
    // 免打扰时段文本
    quietHoursText() {
      if (!this.quietHours.enabled) {
        return '未设置';
      }
      return `${this.quietHours.startTime} - ${this.quietHours.endTime}`;
    }
  },
  
  onLoad() {
    // 加载通知设置
    this.loadNotificationSettings();
  },
  
  methods: {
    // 加载通知设置
    loadNotificationSettings() {
      // 模拟从API加载通知设置
      // 实际项目中应该从API获取
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 切换通知设置
    toggleSetting(key, e) {
      this.notificationSettings[key] = e.detail.value;
    },
    
    // 切换通知方式
    toggleMethod(key, e) {
      this.notificationMethods[key] = e.detail.value;
    },
    
    // 跳转到免打扰时段设置
    goToQuietHours() {
      uni.navigateTo({
        url: '/pages/merchant/settings/quiet-hours'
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
.notification-settings-page {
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