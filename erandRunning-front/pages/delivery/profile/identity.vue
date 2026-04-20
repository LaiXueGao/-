<template>
  <view class="identity-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      background-color="#007aff"
      color="#fff"
      title="身份认证"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <!-- 认证状态卡片 -->
    <view class="status-card" :class="identityInfo.status">
      <view class="status-icon">
        <uni-icons 
          :type="statusIcon" 
          :size="60" 
          :color="statusColor"
        ></uni-icons>
      </view>
      <view class="status-text">{{ statusText }}</view>
      <view class="status-desc">{{ statusDesc }}</view>
    </view>
    
    <!-- 认证表单 -->
    <view class="form-section" v-if="identityInfo.status === 'unverified' || identityInfo.status === 'rejected'">
      <view class="form-title">身份信息</view>
      
      <view class="form-item">
        <view class="form-label">真实姓名</view>
        <input 
          class="form-input" 
          v-model="form.realName" 
          placeholder="请输入您的真实姓名"
          maxlength="20"
        />
      </view>
      
      <view class="form-item">
        <view class="form-label">身份证号</view>
        <input 
          class="form-input" 
          v-model="form.idCard" 
          placeholder="请输入您的身份证号"
          maxlength="18"
        />
      </view>
      
      <view class="form-item">
        <view class="form-label">手机号码</view>
        <input 
          class="form-input" 
          v-model="form.phone" 
          placeholder="请输入您的手机号码"
          maxlength="11"
          type="number"
        />
      </view>
      
      <view class="form-item">
        <view class="form-label">紧急联系人</view>
        <input 
          class="form-input" 
          v-model="form.emergencyContact" 
          placeholder="请输入紧急联系人姓名"
          maxlength="20"
        />
      </view>
      
      <view class="form-item">
        <view class="form-label">紧急联系人电话</view>
        <input 
          class="form-input" 
          v-model="form.emergencyPhone" 
          placeholder="请输入紧急联系人电话"
          maxlength="11"
          type="number"
        />
      </view>
      
      <view class="form-title">证件照片</view>
      
      <view class="photo-section">
        <view class="photo-item">
          <view class="photo-label">身份证正面</view>
          <view class="photo-upload" @click="uploadPhoto('idCardFront')">
            <image 
              v-if="form.idCardFront" 
              :src="form.idCardFront" 
              class="photo-img"
              mode="aspectFill"
            ></image>
            <view v-else class="photo-placeholder">
              <uni-icons type="camera" size="40" color="#999"></uni-icons>
              <text class="photo-text">点击上传</text>
            </view>
          </view>
          <view class="photo-delete" v-if="form.idCardFront" @click="deletePhoto('idCardFront')">
            <uni-icons type="close" size="20" color="#fff"></uni-icons>
          </view>
        </view>
        
        <view class="photo-item">
          <view class="photo-label">身份证反面</view>
          <view class="photo-upload" @click="uploadPhoto('idCardBack')">
            <image 
              v-if="form.idCardBack" 
              :src="form.idCardBack" 
              class="photo-img"
              mode="aspectFill"
            ></image>
            <view v-else class="photo-placeholder">
              <uni-icons type="camera" size="40" color="#999"></uni-icons>
              <text class="photo-text">点击上传</text>
            </view>
          </view>
          <view class="photo-delete" v-if="form.idCardBack" @click="deletePhoto('idCardBack')">
            <uni-icons type="close" size="20" color="#fff"></uni-icons>
          </view>
        </view>
        
        <view class="photo-item">
          <view class="photo-label">学生证</view>
          <view class="photo-upload" @click="uploadPhoto('studentCard')">
            <image 
              v-if="form.studentCard" 
              :src="form.studentCard" 
              class="photo-img"
              mode="aspectFill"
            ></image>
            <view v-else class="photo-placeholder">
              <uni-icons type="camera" size="40" color="#999"></uni-icons>
              <text class="photo-text">点击上传</text>
            </view>
          </view>
          <view class="photo-delete" v-if="form.studentCard" @click="deletePhoto('studentCard')">
            <uni-icons type="close" size="20" color="#fff"></uni-icons>
          </view>
        </view>
      </view>
      
      <view class="agreement-section">
        <view class="agreement-item" @click="toggleAgreement('userAgreement')">
          <view class="checkbox" :class="{ checked: form.userAgreement }">
            <uni-icons v-if="form.userAgreement" type="checkmarkempty" size="16" color="#fff"></uni-icons>
          </view>
          <text class="agreement-text">我已阅读并同意《用户服务协议》</text>
        </view>
        
        <view class="agreement-item" @click="toggleAgreement('privacyPolicy')">
          <view class="checkbox" :class="{ checked: form.privacyPolicy }">
            <uni-icons v-if="form.privacyPolicy" type="checkmarkempty" size="16" color="#fff"></uni-icons>
          </view>
          <text class="agreement-text">我已阅读并同意《隐私政策》</text>
        </view>
      </view>
    </view>
    
    <!-- 已认证信息展示 -->
    <view class="info-section" v-if="identityInfo.status === 'verified'">
      <view class="info-item">
        <view class="info-label">真实姓名</view>
        <view class="info-value">{{ identityInfo.realName }}</view>
      </view>
      
      <view class="info-item">
        <view class="info-label">身份证号</view>
        <view class="info-value">{{ formatIdCard(identityInfo.idCard) }}</view>
      </view>
      
      <view class="info-item">
        <view class="info-label">手机号码</view>
        <view class="info-value">{{ identityInfo.phone }}</view>
      </view>
      
      <view class="info-item">
        <view class="info-label">紧急联系人</view>
        <view class="info-value">{{ identityInfo.emergencyContact }}</view>
      </view>
      
      <view class="info-item">
        <view class="info-label">紧急联系人电话</view>
        <view class="info-value">{{ identityInfo.emergencyPhone }}</view>
      </view>
    </view>
    
    <!-- 证件照片展示 -->
    <view class="photo-display-section" v-if="identityInfo.status === 'verified'">
      <view class="section-title">证件照片</view>
      <view class="photo-grid">
        <view class="photo-card">
          <view class="photo-card-label">身份证正面</view>
          <image 
            v-if="identityInfo.idCardFront" 
            :src="identityInfo.idCardFront" 
            class="photo-card-img"
            mode="aspectFill"
            @click="previewImage(identityInfo.idCardFront)"
          ></image>
          <view v-else class="photo-card-empty">暂无照片</view>
        </view>
        <view class="photo-card">
          <view class="photo-card-label">身份证反面</view>
          <image 
            v-if="identityInfo.idCardBack" 
            :src="identityInfo.idCardBack" 
            class="photo-card-img"
            mode="aspectFill"
            @click="previewImage(identityInfo.idCardBack)"
          ></image>
          <view v-else class="photo-card-empty">暂无照片</view>
        </view>
        <view class="photo-card">
          <view class="photo-card-label">学生证</view>
          <image 
            v-if="identityInfo.studentCard" 
            :src="identityInfo.studentCard" 
            class="photo-card-img"
            mode="aspectFill"
            @click="previewImage(identityInfo.studentCard)"
          ></image>
          <view v-else class="photo-card-empty">暂无照片</view>
        </view>
      </view>
    </view>
    
    <!-- 认证失败信息 -->
    <view class="reject-section" v-if="identityInfo.status === 'rejected'">
      <view class="reject-title">认证失败原因</view>
      <view class="reject-content">{{ identityInfo.rejectReason }}</view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-bar">
      <button 
        v-if="identityInfo.status === 'unverified' || identityInfo.status === 'rejected'"
        class="submit-btn" 
        :disabled="!canSubmit"
        @click="submitIdentity"
      >
        提交认证
      </button>
      
      <button 
        v-if="identityInfo.status === 'verified'"
        class="renew-btn" 
        @click="renewIdentity"
      >
        重新认证
      </button>
    </view>
  </view>
</template>

<script>
import deliveryApi from '@/api/delivery.js'

export default {
  data() {
    return {
      identityInfo: {
        status: 'unverified',
        realName: '',
        idCard: '',
        phone: '',
        verifiedTime: '',
        expireTime: '',
        rejectReason: '',
        emergencyContact: '',
        emergencyPhone: '',
        studentCard: '',
        idCardFront: '',
        idCardBack: ''
      },
      form: {
        realName: '',
        idCard: '',
        phone: '',
        emergencyContact: '',
        emergencyPhone: '',
        idCardFront: '',
        idCardBack: '',
        studentCard: '',
        userAgreement: false,
        privacyPolicy: false
      }
    }
  },
  computed: {
    // 状态图标
    statusIcon() {
      const statusMap = {
        unverified: 'info',
        verifying: 'spinner-cycle',
        verified: 'checkmarkempty',
        rejected: 'closeempty',
        expired: 'clock'
      }
      return statusMap[this.identityInfo.status] || 'info'
    },
    
    // 状态颜色
    statusColor() {
      const colorMap = {
        unverified: '#999',
        verifying: '#007aff',
        verified: '#34c759',
        rejected: '#ff3b30',
        expired: '#ff9500'
      }
      return colorMap[this.identityInfo.status] || '#999'
    },
    
    // 状态文本
    statusText() {
      const textMap = {
        unverified: '未认证',
        verifying: '待审核',
        verified: '已认证',
        rejected: '认证失败',
        expired: '已过期'
      }
      return textMap[this.identityInfo.status] || '未知状态'
    },
    
    // 状态描述
    statusDesc() {
      const descMap = {
        unverified: '请完成身份认证以开始接单',
        verifying: '资质申请已提交，系统正在审核中',
        verified: '您的身份认证已通过，可以正常接单',
        rejected: '您的身份认证未通过，请重新提交',
        expired: '您的身份认证已过期，请重新认证'
      }
      return descMap[this.identityInfo.status] || ''
    },
    
    // 是否可以提交
    canSubmit() {
      const { realName, idCard, phone, emergencyContact, emergencyPhone, 
              idCardFront, idCardBack, studentCard, 
              userAgreement, privacyPolicy } = this.form
      
      return realName && idCard && phone && emergencyContact && emergencyPhone &&
             idCardFront && idCardBack && studentCard &&
             userAgreement && privacyPolicy
    }
  },
  onLoad() {
    this.loadIdentityInfo()
  },
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    // 加载身份认证信息
    loadIdentityInfo() {
      uni.showLoading({ title: '加载中...' });
      deliveryApi.getIdentityInfo().then(res => {
        uni.hideLoading();
        if (res) {
            this.identityInfo = {
                status: this.mapIdentityStatus(res.status),
                realName: res.realName || res.real_name || '',
                idCard: res.idCard || res.id_card || '',
                phone: res.phone || '',
                verifiedTime: res.verifiedAt || res.verified_time || '',
                expireTime: res.expireTime || '', 
                rejectReason: res.rejectReason || res.reject_reason || '',
                emergencyContact: res.emergencyContact || res.emergency_contact || '',
                emergencyPhone: res.emergencyPhone || res.emergency_phone || '',
                studentCard: res.studentCard || res.student_card || '',
                idCardFront: res.idCardFront || res.id_card_front || '',
                idCardBack: res.idCardBack || res.id_card_back || ''
            };
            
            // If rejected or having data, pre-fill form
            if (this.identityInfo.status !== 'unverified') {
                this.form = {
                    realName: res.realName || res.real_name || '',
                    idCard: res.idCard || res.id_card || '',
                    phone: res.phone || '',
                    emergencyContact: res.emergencyContact || res.emergency_contact || '',
                    emergencyPhone: res.emergencyPhone || res.emergency_phone || '',
                    idCardFront: res.idCardFront || res.id_card_front || '',
                    idCardBack: res.idCardBack || res.id_card_back || '',
                    studentCard: res.studentCard || res.student_card || '',
                    userAgreement: true,
                    privacyPolicy: true
                };
            }
        }
      }).catch(err => {
        uni.hideLoading();
        console.error(err);
      });
    },

    mapIdentityStatus(status) {
        // Backend: 0:unverified, 1:verifying, 2:verified, 3:rejected
        const map = { 0: 'unverified', 1: 'verifying', 2: 'verified', 3: 'rejected' };
        return map[status] || 'unverified';
    },
    
    // 上传照片
    uploadPhoto(type) {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['camera', 'album'],
        success: (res) => {
          const tempFilePath = res.tempFilePaths[0]
          this.form[type] = tempFilePath
          
          // 实际项目中应该上传到服务器
          // this.uploadToServer(type, tempFilePath)
        }
      })
    },
    
    // 删除照片
    deletePhoto(type) {
      this.form[type] = ''
    },
    
    // 切换协议同意状态
    toggleAgreement(type) {
      this.form[type] = !this.form[type]
    },
    
    // 提交身份认证
    submitIdentity() {
      if (!this.canSubmit) {
        uni.showToast({
          title: '请完善所有必填信息',
          icon: 'none'
        })
        return
      }
      
      // 表单验证
      if (!this.validateForm()) {
        return
      }
      
      uni.showLoading({
        title: '提交中...'
      })
      
      // TODO: Need to upload images first to get URLs if they are local paths
      // For now, assuming image handling or direct submit for simplification in this step context
      // Detailed upload logic might be needed if backend expects URLs.
      
      const submitData = {
          realName: this.form.realName,
          idCard: this.form.idCard,
          phone: this.form.phone,
          emergencyContact: this.form.emergencyContact,
          emergencyPhone: this.form.emergencyPhone,
          idCardFront: this.form.idCardFront,
          idCardBack: this.form.idCardBack,
          studentCard: this.form.studentCard
      };
      
      deliveryApi.submitIdentity(submitData).then(() => {
        uni.hideLoading()
        uni.showToast({
          title: '提交成功',
          icon: 'success'
        })
        
        // 更新状态为认证中
        this.identityInfo.status = 'verifying'
      }).catch(() => {
          uni.hideLoading();
          uni.showToast({ title: '提交失败', icon: 'none' });
      });
    },
    
    // 重新认证
    renewIdentity() {
      // 重置表单
      this.form = {
        realName: '',
        idCard: '',
        phone: '',
        emergencyContact: '',
        emergencyPhone: '',
        idCardFront: '',
        idCardBack: '',
        studentCard: '',
        userAgreement: false,
        privacyPolicy: false
      }
      
      // 更新状态为未认证
      this.identityInfo.status = 'unverified'
    },
    
    // 表单验证
    validateForm() {
      const { realName, idCard, phone, emergencyContact, emergencyPhone } = this.form
      
      // 验证姓名
      if (!realName) {
        uni.showToast({
          title: '请输入真实姓名',
          icon: 'none'
        })
        return false
      }
      
      // 验证身份证号
      if (!idCard || !this.validateIdCard(idCard)) {
        uni.showToast({
          title: '请输入正确的身份证号',
          icon: 'none'
        })
        return false
      }
      
      // 验证手机号
      if (!phone || !this.validatePhone(phone)) {
        uni.showToast({
          title: '请输入正确的手机号',
          icon: 'none'
        })
        return false
      }
      
      // 验证紧急联系人
      if (!emergencyContact) {
        uni.showToast({
          title: '请输入紧急联系人姓名',
          icon: 'none'
        })
        return false
      }
      
      // 验证紧急联系人电话
      if (!emergencyPhone || !this.validatePhone(emergencyPhone)) {
        uni.showToast({
          title: '请输入正确的紧急联系人电话',
          icon: 'none'
        })
        return false
      }
      
      return true
    },
    
    // 验证身份证号
    validateIdCard(idCard) {
      const reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/
      return reg.test(idCard)
    },
    
    // 验证手机号
    validatePhone(phone) {
      const reg = /^1[3-9]\d{9}$/
      return reg.test(phone)
    },
    
    // 格式化身份证号
    formatIdCard(idCard) {
      if (!idCard) return ''
      return idCard.replace(/(\d{6})\d{8}(\d{4})/, '$1********$2')
    },
    
    // 预览图片
    previewImage(url) {
      if (url) {
        uni.previewImage({
          urls: [url],
          current: url
        })
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.identity-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 120rpx;
}

// 认证状态卡片
.status-card {
  margin: 20rpx;
  padding: 40rpx;
  background-color: #fff;
  border-radius: 16rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .status-icon {
    margin-bottom: 20rpx;
  }
  
  .status-text {
    font-size: 32rpx;
    font-weight: bold;
    margin-bottom: 10rpx;
  }
  
  .status-desc {
    font-size: 26rpx;
    color: #666;
    text-align: center;
  }
  
  &.verified {
    border-left: 8rpx solid #34c759;
  }
  
  &.rejected {
    border-left: 8rpx solid #ff3b30;
  }
  
  &.expired {
    border-left: 8rpx solid #ff9500;
  }
}

// 表单区域
.form-section {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .form-title {
    font-size: 32rpx;
    font-weight: bold;
    margin-bottom: 30rpx;
    position: relative;
    padding-left: 20rpx;
    
    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 8rpx;
      width: 8rpx;
      height: 32rpx;
      background-color: #007aff;
      border-radius: 4rpx;
    }
  }
  
  .form-item {
    margin-bottom: 30rpx;
    
    .form-label {
      font-size: 28rpx;
      color: #333;
      margin-bottom: 15rpx;
    }
    
    .form-input {
      width: 100%;
      height: 80rpx;
      padding: 0 20rpx;
      background-color: #f8f8f8;
      border-radius: 8rpx;
      font-size: 28rpx;
    }
  }
}

// 照片上传区域
.photo-section {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  margin-bottom: 30rpx;
  
  .photo-item {
    width: 48%;
    margin-bottom: 30rpx;
    position: relative;
    
    .photo-label {
      font-size: 26rpx;
      color: #666;
      margin-bottom: 15rpx;
    }
    
    .photo-upload {
      width: 100%;
      height: 200rpx;
      background-color: #f8f8f8;
      border-radius: 8rpx;
      display: flex;
      justify-content: center;
      align-items: center;
      overflow: hidden;
      
      .photo-img {
        width: 100%;
        height: 100%;
      }
      
      .photo-placeholder {
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .photo-text {
          font-size: 24rpx;
          color: #999;
          margin-top: 10rpx;
        }
      }
    }
    
    .photo-delete {
      position: absolute;
      top: -10rpx;
      right: -10rpx;
      width: 40rpx;
      height: 40rpx;
      background-color: #ff3b30;
      border-radius: 20rpx;
      display: flex;
      justify-content: center;
      align-items: center;
    }
  }
}

// 协议区域
.agreement-section {
  margin-top: 30rpx;
  
  .agreement-item {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
    
    .checkbox {
      width: 36rpx;
      height: 36rpx;
      border: 2rpx solid #ddd;
      border-radius: 6rpx;
      margin-right: 20rpx;
      display: flex;
      justify-content: center;
      align-items: center;
      
      &.checked {
        background-color: #007aff;
        border-color: #007aff;
      }
    }
    
    .agreement-text {
      font-size: 26rpx;
      color: #666;
    }
  }
}

// 信息展示区域
.info-section {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .info-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .info-label {
      font-size: 28rpx;
      color: #666;
    }
    
    .info-value {
      font-size: 28rpx;
      color: #333;
    }
  }
}

// 证件照片展示区域
.photo-display-section {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    margin-bottom: 30rpx;
    position: relative;
    padding-left: 20rpx;
    
    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 8rpx;
      width: 8rpx;
      height: 32rpx;
      background-color: #007aff;
      border-radius: 4rpx;
    }
  }
  
  .photo-grid {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    
    .photo-card {
      width: 31%;
      margin-bottom: 20rpx;
      
      .photo-card-label {
        font-size: 24rpx;
        color: #666;
        margin-bottom: 10rpx;
        text-align: center;
      }
      
      .photo-card-img {
        width: 100%;
        height: 180rpx;
        border-radius: 8rpx;
        background-color: #f8f8f8;
      }
      
      .photo-card-empty {
        width: 100%;
        height: 180rpx;
        border-radius: 8rpx;
        background-color: #f8f8f8;
        display: flex;
        justify-content: center;
        align-items: center;
        font-size: 24rpx;
        color: #999;
      }
    }
  }
}

// 认证失败信息
.reject-section {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  border-left: 8rpx solid #ff3b30;
  
  .reject-title {
    font-size: 28rpx;
    color: #ff3b30;
    margin-bottom: 15rpx;
  }
  
  .reject-content {
    font-size: 26rpx;
    color: #666;
    line-height: 1.5;
  }
}

// 底部操作栏
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx 40rpx;
  background-color: #fff;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  
  .submit-btn, .renew-btn {
    width: 100%;
    height: 88rpx;
    line-height: 88rpx;
    text-align: center;
    border-radius: 44rpx;
    font-size: 32rpx;
    color: #fff;
  }
  
  .submit-btn {
    background-color: #007aff;
    
    &[disabled] {
      background-color: #ccc;
    }
  }
  
  .renew-btn {
    background-color: #ff9500;
  }
}
</style>