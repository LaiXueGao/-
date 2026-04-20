<template>
  <view class="account-settings-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="账号设置"
    ></uni-nav-bar>
    
    <!-- 账号信息 -->
    <view class="card-section">
      <view class="section-title">账号信息</view>
      <view class="setting-item" @click="showPhoneDialog">
        <view class="setting-left">
          <view class="setting-label">手机号</view>
          <view class="setting-desc">用于登录和接收通知</view>
        </view>
        <view class="setting-right">
          <view class="setting-value">{{ userInfo.phone }}</view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="showEmailDialog">
        <view class="setting-left">
          <view class="setting-label">邮箱</view>
          <view class="setting-desc">用于接收重要通知</view>
        </view>
        <view class="setting-right">
          <view class="setting-value">{{ userInfo.email || '未设置' }}</view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="changePassword">
        <view class="setting-left">
          <view class="setting-label">登录密码</view>
          <view class="setting-desc">定期更换密码保护账号安全</view>
        </view>
        <view class="setting-right">
          <view class="setting-value">已设置</view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 第三方绑定 -->
    <view class="card-section">
      <view class="section-title">第三方绑定</view>
      <view class="setting-item" @click="bindWechat">
        <view class="setting-left">
          <view class="setting-label">
            <uni-icons type="weixin" size="20" color="#4cd964"></uni-icons>
            <text class="label-text">微信</text>
          </view>
          <view class="setting-desc">用于微信快速登录</view>
        </view>
        <view class="setting-right">
          <view class="setting-value" :class="{ 'bound': userInfo.wechatBound }">
            {{ userInfo.wechatBound ? '已绑定' : '未绑定' }}
          </view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="bindAlipay">
        <view class="setting-left">
          <view class="setting-label">
            <uni-icons type="wallet" size="20" color="#1677ff"></uni-icons>
            <text class="label-text">支付宝</text>
          </view>
          <view class="setting-desc">用于支付宝快速登录</view>
        </view>
        <view class="setting-right">
          <view class="setting-value" :class="{ 'bound': userInfo.alipayBound }">
            {{ userInfo.alipayBound ? '已绑定' : '未绑定' }}
          </view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 隐私设置 -->
    <view class="card-section">
      <view class="section-title">隐私设置</view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">手机号可见性</view>
          <view class="setting-desc">控制配送员是否可见您的手机号</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="privacySettings.phoneVisible"
            @change="togglePhoneVisible"
            color="#007aff"
          />
        </view>
      </view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">位置信息</view>
          <view class="setting-desc">允许应用获取您的位置信息</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="privacySettings.locationEnabled"
            @change="toggleLocationEnabled"
            color="#007aff"
          />
        </view>
      </view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">个性化推荐</view>
          <view class="setting-desc">基于您的偏好提供个性化内容</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="privacySettings.personalizedRecommend"
            @change="togglePersonalizedRecommend"
            color="#007aff"
          />
        </view>
      </view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">营销通知</view>
          <view class="setting-desc">接收优惠活动和新品通知</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="privacySettings.marketingNotification"
            @change="toggleMarketingNotification"
            color="#007aff"
          />
        </view>
      </view>
    </view>
    
    <!-- 安全设置 -->
    <view class="card-section">
      <view class="section-title">安全设置</view>
      <view class="setting-item" @click="setupGesture">
        <view class="setting-left">
          <view class="setting-label">手势密码</view>
          <view class="setting-desc">通过手势密码快速登录</view>
        </view>
        <view class="setting-right">
          <view class="setting-value" :class="{ 'bound': securitySettings.gestureEnabled }">
            {{ securitySettings.gestureEnabled ? '已开启' : '未开启' }}
          </view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="setupFingerprint">
        <view class="setting-left">
          <view class="setting-label">指纹/面容ID</view>
          <view class="setting-desc">使用生物识别快速登录</view>
        </view>
        <view class="setting-right">
          <view class="setting-value" :class="{ 'bound': securitySettings.biometricEnabled }">
            {{ securitySettings.biometricEnabled ? '已开启' : '未开启' }}
          </view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="showDeviceList">
        <view class="setting-left">
          <view class="setting-label">登录设备管理</view>
          <view class="setting-desc">管理已登录的设备</view>
        </view>
        <view class="setting-right">
          <view class="setting-value">{{ deviceCount }}台</view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 其他设置 -->
    <view class="card-section">
      <view class="section-title">其他设置</view>
      <view class="setting-item" @click="clearCache">
        <view class="setting-left">
          <view class="setting-label">清除缓存</view>
          <view class="setting-desc">当前缓存大小：{{ cacheSize }}</view>
        </view>
        <view class="setting-right">
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="showAbout">
        <view class="setting-left">
          <view class="setting-label">关于我们</view>
          <view class="setting-desc">版本信息和服务协议</view>
        </view>
        <view class="setting-right">
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="showFeedback">
        <view class="setting-left">
          <view class="setting-label">意见反馈</view>
          <view class="setting-desc">帮助我们改进产品</view>
        </view>
        <view class="setting-right">
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 退出登录按钮 -->
    <view class="logout-section">
      <button class="logout-btn" @click="showLogoutDialog">退出登录</button>
    </view>
    
    <!-- 手机号修改弹窗 -->
    <uni-popup ref="phonePopup" type="dialog">
      <uni-popup-dialog
        type="input"
        title="修改手机号"
        placeholder="请输入新手机号"
        :value="userInfo.phone"
        :duration="0"
        :before-close="true"
        @confirm="confirmPhoneChange"
        @close="closePhoneDialog"
      ></uni-popup-dialog>
    </uni-popup>
    
    <!-- 邮箱修改弹窗 -->
    <uni-popup ref="emailPopup" type="dialog">
      <uni-popup-dialog
        type="input"
        title="设置邮箱"
        placeholder="请输入邮箱地址"
        :value="userInfo.email"
        :duration="0"
        :before-close="true"
        @confirm="confirmEmailChange"
        @close="closeEmailDialog"
      ></uni-popup-dialog>
    </uni-popup>
    
    <!-- 退出登录确认弹窗 -->
    <uni-popup ref="logoutPopup" type="dialog">
      <uni-popup-dialog
        type="warn"
        title="退出登录"
        content="确定要退出登录吗？"
        :duration="0"
        :before-close="true"
        @confirm="confirmLogout"
        @close="closeLogoutDialog"
      ></uni-popup-dialog>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      userInfo: {
        phone: '138****8888',
        email: '',
        wechatBound: true,
        alipayBound: false
      },
      privacySettings: {
        phoneVisible: true,
        locationEnabled: true,
        personalizedRecommend: true,
        marketingNotification: false
      },
      securitySettings: {
        gestureEnabled: false,
        biometricEnabled: false
      },
      deviceCount: 2,
      cacheSize: '12.5MB'
    }
  },
  onLoad() {
    this.loadUserInfo()
    this.calculateCacheSize()
  },
  methods: {
    // 加载用户信息
    loadUserInfo() {
      // 实际项目中应该调用API获取数据
    },
    
    // 计算缓存大小
    calculateCacheSize() {
      // 实际项目中应该计算真实缓存大小
      // 这里使用模拟数据
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 显示手机号修改弹窗
    showPhoneDialog() {
      this.$refs.phonePopup.open()
    },
    
    // 关闭手机号修改弹窗
    closePhoneDialog() {
      this.$refs.phonePopup.close()
    },
    
    // 确认修改手机号
    confirmPhoneChange(value) {
      if (!value) {
        uni.showToast({
          title: '请输入手机号',
          icon: 'none'
        })
        return
      }
      
      if (!/^1[3-9]\d{9}$/.test(value)) {
        uni.showToast({
          title: '请输入正确的手机号',
          icon: 'none'
        })
        return
      }
      
      // 实际项目中应该调用API验证手机号
      uni.showLoading({
        title: '修改中...'
      })
      
      setTimeout(() => {
        uni.hideLoading()
        this.userInfo.phone = value.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
        this.$refs.phonePopup.close()
        
        uni.showToast({
          title: '修改成功',
          icon: 'success'
        })
      }, 1500)
    },
    
    // 显示邮箱修改弹窗
    showEmailDialog() {
      this.$refs.emailPopup.open()
    },
    
    // 关闭邮箱修改弹窗
    closeEmailDialog() {
      this.$refs.emailPopup.close()
    },
    
    // 确认修改邮箱
    confirmEmailChange(value) {
      if (!value) {
        uni.showToast({
          title: '请输入邮箱',
          icon: 'none'
        })
        return
      }
      
      if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)) {
        uni.showToast({
          title: '请输入正确的邮箱',
          icon: 'none'
        })
        return
      }
      
      // 实际项目中应该调用API验证邮箱
      uni.showLoading({
        title: '设置中...'
      })
      
      setTimeout(() => {
        uni.hideLoading()
        this.userInfo.email = value
        this.$refs.emailPopup.close()
        
        uni.showToast({
          title: '设置成功',
          icon: 'success'
        })
      }, 1500)
    },
    
    // 修改密码
    changePassword() {
      uni.navigateTo({
        url: '/pages/user/profile/change-password'
      })
    },
    
    // 绑定/解绑微信
    bindWechat() {
      if (this.userInfo.wechatBound) {
        // 解绑微信
        uni.showModal({
          title: '解绑微信',
          content: '解绑后将无法使用微信快速登录',
          success: (res) => {
            if (res.confirm) {
              uni.showLoading({
                title: '解绑中...'
              })
              
              setTimeout(() => {
                uni.hideLoading()
                this.userInfo.wechatBound = false
                
                uni.showToast({
                  title: '解绑成功',
                  icon: 'success'
                })
              }, 1500)
            }
          }
        })
      } else {
        // 绑定微信
        uni.showLoading({
          title: '绑定中...'
        })
        
        setTimeout(() => {
          uni.hideLoading()
          this.userInfo.wechatBound = true
          
          uni.showToast({
            title: '绑定成功',
            icon: 'success'
          })
        }, 1500)
      }
    },
    
    // 绑定/解绑支付宝
    bindAlipay() {
      if (this.userInfo.alipayBound) {
        // 解绑支付宝
        uni.showModal({
          title: '解绑支付宝',
          content: '解绑后将无法使用支付宝快速登录',
          success: (res) => {
            if (res.confirm) {
              uni.showLoading({
                title: '解绑中...'
              })
              
              setTimeout(() => {
                uni.hideLoading()
                this.userInfo.alipayBound = false
                
                uni.showToast({
                  title: '解绑成功',
                  icon: 'success'
                })
              }, 1500)
            }
          }
        })
      } else {
        // 绑定支付宝
        uni.showLoading({
          title: '绑定中...'
        })
        
        setTimeout(() => {
          uni.hideLoading()
          this.userInfo.alipayBound = true
          
          uni.showToast({
            title: '绑定成功',
            icon: 'success'
          })
        }, 1500)
      }
    },
    
    // 切换手机号可见性
    togglePhoneVisible(e) {
      this.privacySettings.phoneVisible = e.detail.value
      
      // 实际项目中应该调用API保存设置
      uni.showToast({
        title: e.detail.value ? '已开启' : '已关闭',
        icon: 'none'
      })
    },
    
    // 切换位置信息
    toggleLocationEnabled(e) {
      this.privacySettings.locationEnabled = e.detail.value
      
      // 实际项目中应该调用API保存设置
      uni.showToast({
        title: e.detail.value ? '已开启' : '已关闭',
        icon: 'none'
      })
    },
    
    // 切换个性化推荐
    togglePersonalizedRecommend(e) {
      this.privacySettings.personalizedRecommend = e.detail.value
      
      // 实际项目中应该调用API保存设置
      uni.showToast({
        title: e.detail.value ? '已开启' : '已关闭',
        icon: 'none'
      })
    },
    
    // 切换营销通知
    toggleMarketingNotification(e) {
      this.privacySettings.marketingNotification = e.detail.value
      
      // 实际项目中应该调用API保存设置
      uni.showToast({
        title: e.detail.value ? '已开启' : '已关闭',
        icon: 'none'
      })
    },
    
    // 设置手势密码
    setupGesture() {
      if (this.securitySettings.gestureEnabled) {
        // 关闭手势密码
        uni.showModal({
          title: '关闭手势密码',
          content: '关闭后需要使用账号密码登录',
          success: (res) => {
            if (res.confirm) {
              uni.navigateTo({
                url: '/pages/user/profile/verify-password?from=gesture&action=disable'
              })
            }
          }
        })
      } else {
        // 开启手势密码
        uni.navigateTo({
          url: '/pages/user/profile/verify-password?from=gesture&action=enable'
        })
      }
    },
    
    // 设置指纹/面容ID
    setupFingerprint() {
      if (this.securitySettings.biometricEnabled) {
        // 关闭生物识别
        uni.showModal({
          title: '关闭生物识别',
          content: '关闭后需要使用账号密码登录',
          success: (res) => {
            if (res.confirm) {
              uni.navigateTo({
                url: '/pages/user/profile/verify-password?from=biometric&action=disable'
              })
            }
          }
        })
      } else {
        // 开启生物识别
        uni.navigateTo({
          url: '/pages/user/profile/verify-password?from=biometric&action=enable'
        })
      }
    },
    
    // 显示设备列表
    showDeviceList() {
      uni.navigateTo({
        url: '/pages/user/profile/device-list'
      })
    },
    
    // 清除缓存
    clearCache() {
      uni.showModal({
        title: '清除缓存',
        content: '确定要清除缓存吗？清除后需要重新加载数据',
        success: (res) => {
          if (res.confirm) {
            uni.showLoading({
              title: '清除中...'
            })
            
            setTimeout(() => {
              uni.hideLoading()
              this.cacheSize = '0MB'
              
              uni.showToast({
                title: '清除成功',
                icon: 'success'
              })
            }, 1500)
          }
        }
      })
    },
    
    // 显示关于我们
    showAbout() {
      uni.navigateTo({
        url: '/pages/user/profile/about'
      })
    },
    
    // 显示意见反馈
    showFeedback() {
      uni.navigateTo({
        url: '/pages/user/profile/feedback'
      })
    },
    
    // 显示退出登录确认弹窗
    showLogoutDialog() {
      this.$refs.logoutPopup.open()
    },
    
    // 关闭退出登录确认弹窗
    closeLogoutDialog() {
      this.$refs.logoutPopup.close()
    },
    
    // 确认退出登录
    confirmLogout() {
      uni.showLoading({
        title: '退出中...'
      })
      
      setTimeout(() => {
        uni.hideLoading()
        
        // 清除登录状态
        uni.removeStorageSync('token')
        uni.removeStorageSync('userInfo')
        
        // 跳转到登录页
        uni.reLaunch({
          url: '/pages/login/login'
        })
      }, 1500)
    }
  }
}
</script>

<style lang="scss" scoped>
.account-settings-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 40rpx;
}

.card-section {
  margin: 30rpx;
  padding: 0 30rpx;
  border-radius: 16rpx;
  background-color: #fff;
  overflow: hidden;
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    padding: 40rpx 0 20rpx;
    border-bottom: 1rpx solid #f0f0f0;
  }
  
  .setting-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 30rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .setting-left {
      flex: 1;
      
      .setting-label {
        display: flex;
        align-items: center;
        font-size: 30rpx;
        color: #333;
        margin-bottom: 8rpx;
        
        .label-text {
          margin-left: 10rpx;
        }
      }
      
      .setting-desc {
        font-size: 24rpx;
        color: #999;
      }
    }
    
    .setting-right {
      display: flex;
      align-items: center;
      
      .setting-value {
        font-size: 28rpx;
        color: #999;
        margin-right: 10rpx;
        
        &.bound {
          color: #4cd964;
        }
      }
    }
  }
}

.logout-section {
  margin: 60rpx 30rpx 30rpx;
  
  .logout-btn {
    width: 100%;
    height: 88rpx;
    line-height: 88rpx;
    text-align: center;
    background-color: #fff;
    color: #ff3b30;
    border-radius: 44rpx;
    font-size: 32rpx;
    font-weight: bold;
    border: none;
  }
}
</style>