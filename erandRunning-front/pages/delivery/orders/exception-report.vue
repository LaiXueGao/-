<template>
  <view class="exception-report-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="异常上报"
    />
    
    <!-- 订单信息卡片 -->
    <view class="order-card">
      <view class="card-header">
        <view class="order-type">{{ getOrderTypeText(orderInfo.type) }}</view>
        <view class="order-no">订单号：{{ orderInfo.orderNo }}</view>
      </view>
      
      <view class="order-info">
        <view class="info-item">
          <view class="info-label">当前状态</view>
          <view class="info-value status">{{ getOrderStatusText(orderInfo.status) }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">取货地址</view>
          <view class="info-value">{{ orderInfo.pickupAddress }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">收货地址</view>
          <view class="info-value">{{ orderInfo.receiverAddress }}</view>
        </view>
      </view>
    </view>
    
    <!-- 异常类型选择 -->
    <view class="exception-type-section">
      <view class="section-title">异常类型</view>
      <view class="type-card">
        <view
          class="type-item"
          v-for="(type, index) in exceptionTypes"
          :key="index"
          :class="{ active: selectedTypeIndex === index }"
          @click="selectExceptionType(index)"
        >
          <view class="type-icon">
            <uni-icons :type="type.icon" size="24" :color="selectedTypeIndex === index ? '#007aff' : '#999'"></uni-icons>
          </view>
          <view class="type-info">
            <view class="type-name">{{ type.name }}</view>
            <view class="type-desc">{{ type.desc }}</view>
          </view>
          <view class="type-check">
            <radio
              :value="type.value"
              :checked="selectedTypeIndex === index"
              color="#007aff"
            />
          </view>
        </view>
      </view>
    </view>
    
    <!-- 异常详情 -->
    <view class="exception-detail-section">
      <view class="section-title">异常详情</view>
      <view class="detail-card">
        <textarea
          class="detail-input"
          v-model="exceptionDetail"
          placeholder="请详细描述异常情况..."
          maxlength="500"
        />
        <view class="detail-count">{{ exceptionDetail.length }}/500</view>
      </view>
    </view>
    
    <!-- 异常照片 -->
    <view class="exception-photo-section">
      <view class="section-title">异常照片</view>
      <view class="photo-card">
        <view class="photo-tips">请拍摄异常情况照片，有助于问题处理</view>
        <view class="photo-list">
          <view
            class="photo-item"
            v-for="(photo, index) in exceptionPhotos"
            :key="index"
          >
            <image class="photo-image" :src="photo" mode="aspectFill" @click="previewPhoto(index)"></image>
            <view class="photo-delete" @click="deletePhoto(index)">
              <uni-icons type="close" size="16" color="#fff"></uni-icons>
            </view>
          </view>
          <view class="photo-add" @click="takePhoto" v-if="exceptionPhotos.length < 5">
            <uni-icons type="camera" size="40" color="#ccc"></uni-icons>
            <text>添加照片</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 联系方式 -->
    <view class="contact-section">
      <view class="section-title">联系方式</view>
      <view class="contact-card">
        <view class="contact-item">
          <view class="contact-label">联系电话</view>
          <input
            class="contact-input"
            v-model="contactPhone"
            type="number"
            placeholder="请输入您的联系电话"
          />
        </view>
        <view class="contact-item">
          <view class="contact-label">是否需要客服联系</view>
          <switch
            :checked="needContact"
            @change="onNeedContactChange"
            color="#007aff"
          />
        </view>
      </view>
    </view>
    
    <!-- 处理建议 -->
    <view class="suggestion-section">
      <view class="section-title">处理建议</view>
      <view class="suggestion-card">
        <view class="suggestion-item" @click="selectSuggestion('continue')">
          <view class="suggestion-left">
            <radio
              value="continue"
              :checked="suggestion === 'continue'"
              color="#007aff"
            />
            <text class="suggestion-text">继续配送</text>
          </view>
          <view class="suggestion-desc">异常已解决，继续完成配送</view>
        </view>
        <view class="suggestion-item" @click="selectSuggestion('pause')">
          <view class="suggestion-left">
            <radio
              value="pause"
              :checked="suggestion === 'pause'"
              color="#007aff"
            />
            <text class="suggestion-text">暂停配送</text>
          </view>
          <view class="suggestion-desc">暂时无法配送，等待进一步处理</view>
        </view>
        <view class="suggestion-item" @click="selectSuggestion('cancel')">
          <view class="suggestion-left">
            <radio
              value="cancel"
              :checked="suggestion === 'cancel'"
              color="#007aff"
            />
            <text class="suggestion-text">取消订单</text>
          </view>
          <view class="suggestion-desc">无法完成配送，申请取消订单</view>
        </view>
      </view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <view class="action-wrapper">
        <view class="action-btn secondary" @click="goBack">
          返回
        </view>
        <view class="action-btn primary" @click="submitReport">
          提交上报
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      orderId: null,
      orderInfo: {
        id: 1,
        orderNo: 'E202306200001',
        type: 'delivery', // delivery配送, purchase代购, other其他
        status: 'delivering', // pending待接单, accepted已接单, picking取货中, delivering配送中, completed已完成, cancelled已取消
        pickupAddress: '北京市朝阳区建国路88号SOHO现代城A座1205室',
        receiverAddress: '北京市朝阳区建国路88号SOHO现代城B座2306室'
      },
      exceptionTypes: [
        {
          name: '联系不上',
          desc: '无法联系到取货人或收货人',
          icon: 'phone',
          value: 'contact'
        },
        {
          name: '商品问题',
          desc: '商品损坏、缺失或与描述不符',
          icon: 'close',
          value: 'goods'
        },
        {
          name: '地址问题',
          desc: '地址错误、找不到或无法进入',
          icon: 'location',
          value: 'address'
        },
        {
          name: '时间问题',
          desc: '取货或配送时间冲突',
          icon: 'calendar',
          value: 'time'
        },
        {
          name: '交通问题',
          desc: '交通拥堵、道路封闭或天气原因',
          icon: 'navigate',
          value: 'traffic'
        },
        {
          name: '其他问题',
          desc: '其他异常情况',
          icon: 'help',
          value: 'other'
        }
      ],
      selectedTypeIndex: null,
      exceptionDetail: '',
      exceptionPhotos: [],
      contactPhone: '',
      needContact: false,
      suggestion: 'continue'
    }
  },
  onLoad(options) {
    if (options.id) {
      this.orderId = options.id
      this.loadOrderInfo()
    }
  },
  methods: {
    // 加载订单信息
    loadOrderInfo() {
      // 实际项目中应该调用API获取订单信息
      // 这里使用模拟数据
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 选择异常类型
    selectExceptionType(index) {
      this.selectedTypeIndex = index
    },
    
    // 拍照
    takePhoto() {
      uni.chooseImage({
        count: 1,
        sourceType: ['camera'],
        success: (res) => {
          this.exceptionPhotos.push(res.tempFilePaths[0])
        }
      })
    },
    
    // 预览照片
    previewPhoto(index) {
      uni.previewImage({
        current: index,
        urls: this.exceptionPhotos
      })
    },
    
    // 删除照片
    deletePhoto(index) {
      this.exceptionPhotos.splice(index, 1)
    },
    
    // 是否需要客服联系
    onNeedContactChange(e) {
      this.needContact = e.detail.value
    },
    
    // 选择处理建议
    selectSuggestion(type) {
      this.suggestion = type
    },
    
    // 提交异常上报
    submitReport() {
      // 验证是否选择了异常类型
      if (this.selectedTypeIndex === null) {
        uni.showToast({
          title: '请选择异常类型',
          icon: 'none'
        })
        return
      }
      
      // 验证异常详情
      if (!this.exceptionDetail.trim()) {
        uni.showToast({
          title: '请描述异常详情',
          icon: 'none'
        })
        return
      }
      
      // 验证联系电话
      if (!this.contactPhone.trim()) {
        uni.showToast({
          title: '请输入联系电话',
          icon: 'none'
        })
        return
      }
      
      // 验证手机号格式
      const phoneReg = /^1[3-9]\d{9}$/
      if (!phoneReg.test(this.contactPhone)) {
        uni.showToast({
          title: '请输入正确的手机号',
          icon: 'none'
        })
        return
      }
      
      // 显示加载提示
      uni.showLoading({
        title: '提交中...'
      })
      
      // 实际项目中应该调用API提交异常上报
      const reportData = {
        orderId: this.orderId,
        exceptionType: this.exceptionTypes[this.selectedTypeIndex].value,
        exceptionDetail: this.exceptionDetail,
        exceptionPhotos: this.exceptionPhotos,
        contactPhone: this.contactPhone,
        needContact: this.needContact,
        suggestion: this.suggestion
      }
      
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({
          title: '上报成功',
          icon: 'success'
        })
        
        // 跳转到订单详情页面
        setTimeout(() => {
          uni.redirectTo({
            url: `/pages/delivery/orders/detail?id=${this.orderId}`
          })
        }, 1500)
      }, 1500)
    },
    
    // 获取订单类型文本
    getOrderTypeText(type) {
      const typeMap = {
        delivery: '配送',
        purchase: '代购',
        other: '其他'
      }
      return typeMap[type] || ''
    },
    
    // 获取订单状态文本
    getOrderStatusText(status) {
      const statusMap = {
        pending: '待接单',
        accepted: '已接单',
        picking: '取货中',
        delivering: '配送中',
        completed: '已完成',
        cancelled: '已取消'
      }
      return statusMap[status] || ''
    }
  }
}
</script>

<style lang="scss" scoped>
.exception-report-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 120rpx;
}

// 订单信息卡片
.order-card {
  margin: 20rpx 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  
  .card-header {
    display: flex;
    align-items: center;
    margin-bottom: 30rpx;
    padding-bottom: 20rpx;
    border-bottom: 1rpx solid #f0f0f0;
    
    .order-type {
      padding: 6rpx 12rpx;
      background-color: #e8f4fd;
      color: #007aff;
      border-radius: 20rpx;
      font-size: 22rpx;
      margin-right: 15rpx;
    }
    
    .order-no {
      font-size: 26rpx;
      color: #666;
    }
  }
  
  .order-info {
    .info-item {
      display: flex;
      align-items: center;
      margin-bottom: 20rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .info-label {
        font-size: 28rpx;
        color: #666;
        width: 140rpx;
        flex-shrink: 0;
      }
      
      .info-value {
        font-size: 28rpx;
        color: #333;
        flex: 1;
        
        &.status {
          color: #007aff;
          font-weight: bold;
        }
      }
    }
  }
}

// 通用区块标题
.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin: 40rpx 30rpx 20rpx;
}

// 异常类型选择
.exception-type-section {
  .type-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 20rpx 0;
    
    .type-item {
      display: flex;
      align-items: center;
      padding: 25rpx 30rpx;
      
      &:not(:last-child) {
        border-bottom: 1rpx solid #f0f0f0;
      }
      
      &.active {
        background-color: rgba(0, 122, 255, 0.05);
      }
      
      .type-icon {
        width: 60rpx;
        height: 60rpx;
        display: flex;
        justify-content: center;
        align-items: center;
        background-color: #f5f5f5;
        border-radius: 50%;
        margin-right: 20rpx;
      }
      
      .type-info {
        flex: 1;
        
        .type-name {
          font-size: 30rpx;
          color: #333;
          margin-bottom: 8rpx;
        }
        
        .type-desc {
          font-size: 24rpx;
          color: #999;
        }
      }
      
      .type-check {
        margin-left: 20rpx;
      }
    }
  }
}

// 异常详情
.exception-detail-section {
  .detail-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    position: relative;
    
    .detail-input {
      width: 100%;
      min-height: 200rpx;
      font-size: 28rpx;
      color: #333;
      line-height: 1.5;
    }
    
    .detail-count {
      position: absolute;
      bottom: 30rpx;
      right: 30rpx;
      font-size: 24rpx;
      color: #999;
    }
  }
}

// 异常照片
.exception-photo-section {
  .photo-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .photo-tips {
      font-size: 26rpx;
      color: #666;
      margin-bottom: 20rpx;
    }
    
    .photo-list {
      display: flex;
      flex-wrap: wrap;
      
      .photo-item {
        width: 200rpx;
        height: 200rpx;
        margin-right: 20rpx;
        margin-bottom: 20rpx;
        position: relative;
        
        &:nth-child(3n) {
          margin-right: 0;
        }
        
        .photo-image {
          width: 100%;
          height: 100%;
          border-radius: 10rpx;
        }
        
        .photo-delete {
          position: absolute;
          top: -10rpx;
          right: -10rpx;
          width: 40rpx;
          height: 40rpx;
          background-color: rgba(0, 0, 0, 0.5);
          border-radius: 50%;
          display: flex;
          justify-content: center;
          align-items: center;
        }
      }
      
      .photo-add {
        width: 200rpx;
        height: 200rpx;
        background-color: #f5f5f5;
        border-radius: 10rpx;
        display: flex;
        flex-direction: column;
        justify-content: center;
        align-items: center;
        
        text {
          font-size: 24rpx;
          color: #999;
          margin-top: 10rpx;
        }
      }
    }
  }
}

// 联系方式
.contact-section {
  .contact-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .contact-item {
      display: flex;
      align-items: center;
      margin-bottom: 30rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .contact-label {
        font-size: 30rpx;
        color: #333;
        width: 200rpx;
        flex-shrink: 0;
      }
      
      .contact-input {
        flex: 1;
        height: 70rpx;
        border: 1rpx solid #e0e0e0;
        border-radius: 8rpx;
        padding: 0 20rpx;
        font-size: 28rpx;
        color: #333;
      }
    }
  }
}

// 处理建议
.suggestion-section {
  .suggestion-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 20rpx 0;
    
    .suggestion-item {
      display: flex;
      flex-direction: column;
      padding: 25rpx 30rpx;
      
      &:not(:last-child) {
        border-bottom: 1rpx solid #f0f0f0;
      }
      
      .suggestion-left {
        display: flex;
        align-items: center;
        margin-bottom: 10rpx;
        
        .suggestion-text {
          font-size: 30rpx;
          color: #333;
          margin-left: 20rpx;
        }
      }
      
      .suggestion-desc {
        font-size: 26rpx;
        color: #999;
        margin-left: 50rpx;
      }
    }
  }
}

// 底部操作按钮
.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  padding: 20rpx 30rpx 40rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  
  .action-wrapper {
    display: flex;
    justify-content: space-between;
    
    .action-btn {
      width: 48%;
      height: 80rpx;
      border-radius: 40rpx;
      display: flex;
      justify-content: center;
      align-items: center;
      font-size: 30rpx;
      
      &.secondary {
        background-color: #f5f5f5;
        color: #666;
      }
      
      &.primary {
        background-color: #007aff;
        color: #fff;
      }
    }
  }
}
</style>