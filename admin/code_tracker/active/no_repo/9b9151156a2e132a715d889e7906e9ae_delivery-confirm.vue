��<template>
  <view class="delivery-confirm-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="送达确认"
    />
    
    <!-- 订单信息卡片 -->
    <view class="order-card">
      <view class="card-header">
        <view class="order-type">{{ getOrderTypeText(orderInfo.type) }}</view>
        <view class="order-no">订单号：{{ orderInfo.orderNo }}</view>
      </view>
      
      <view class="delivery-info">
        <view class="info-title">收货信息</view>
        <view class="info-item">
          <view class="info-label">收货人</view>
          <view class="info-value">{{ orderInfo.receiverName }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">联系电话</view>
          <view class="info-value">{{ orderInfo.receiverPhone }}</view>
          <view class="action-btn" @click="callPhone(orderInfo.receiverPhone)">
            <uni-icons type="phone" size="16" color="#007aff"></uni-icons>
            <text>联系</text>
          </view>
        </view>
        <view class="info-item">
          <view class="info-label">收货地址</view>
          <view class="info-value">{{ orderInfo.receiverAddress }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">配送时间</view>
          <view class="info-value">{{ orderInfo.deliveryTime }}</view>
        </view>
      </view>
    </view>
    
    <!-- 送达照片 -->
    <view class="photo-section">
      <view class="section-title">送达照片</view>
      <view class="photo-card">
        <view class="photo-tips">请拍摄送达照片，确保商品已送达</view>
        <view class="photo-list">
          <view
            class="photo-item"
            v-for="(photo, index) in deliveryPhotos"
            :key="index"
          >
            <image class="photo-image" :src="photo" mode="aspectFill" @click="previewPhoto(index)"></image>
            <view class="photo-delete" @click="deletePhoto(index)">
              <uni-icons type="close" size="16" color="#fff"></uni-icons>
            </view>
          </view>
          <view class="photo-add" @click="takePhoto" v-if="deliveryPhotos.length < 3">
            <uni-icons type="camera" size="40" color="#ccc"></uni-icons>
            <text>添加照片</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 收货确认方式 -->
    <view class="confirm-section">
      <view class="section-title">收货确认方式</view>
      <view class="confirm-card">
        <view class="confirm-option" @click="selectConfirmType('signature')">
          <view class="option-left">
            <radio
              value="signature"
              :checked="confirmType === 'signature'"
              color="#007aff"
            />
            <text class="option-text">本人签收</text>
          </view>
          <view class="option-desc">需要收货人本人签字确认</view>
        </view>
        <view class="confirm-option" @click="selectConfirmType('code')">
          <view class="option-left">
            <radio
              value="code"
              :checked="confirmType === 'code'"
              color="#007aff"
            />
            <text class="option-text">收货码</text>
          </view>
          <view class="option-desc">输入收货人提供的收货码</view>
        </view>
        <view class="confirm-option" @click="selectConfirmType('photo')">
          <view class="option-left">
            <radio
              value="photo"
              :checked="confirmType === 'photo'"
              color="#007aff"
            />
            <text class="option-text">拍照确认</text>
          </view>
          <view class="option-desc">拍摄收货人接收商品的照片</view>
        </view>
        <view class="confirm-option" @click="selectConfirmType('other')">
          <view class="option-left">
            <radio
              value="other"
              :checked="confirmType === 'other'"
              color="#007aff"
            />
            <text class="option-text">其他方式</text>
          </view>
          <view class="option-desc">其他约定的确认方式</view>
        </view>
      </view>
    </view>
    
    <!-- 收货码输入（当选择收货码时显示） -->
    <view class="code-section" v-if="confirmType === 'code'">
      <view class="section-title">输入收货码</view>
      <view class="code-card">
        <input
          class="code-input"
          v-model="deliveryCode"
          type="number"
          placeholder="请输入收货码"
          maxlength="6"
        />
      </view>
    </view>
    
    <!-- 签收区域（当选择本人签收时显示） -->
    <view class="signature-section" v-if="confirmType === 'signature'">
      <view class="section-title">收货人签名</view>
      <view class="signature-card">
        <view class="signature-board">
          <canvas
            canvas-id="signatureCanvas"
            class="signature-canvas"
            @touchstart="onTouchStart"
            @touchmove="onTouchMove"
            @touchend="onTouchEnd"
          ></canvas>
          <view class="signature-tips">请收货人在上方签名</view>
        </view>
        <view class="signature-actions">
          <view class="action-btn secondary" @click="clearSignature">
            清除
          </view>
          <view class="action-btn primary" @click="saveSignature">
            保存签名
          </view>
        </view>
      </view>
    </view>
    
    <!-- 收货人照片（当选择拍照确认时显示） -->
    <view class="receiver-photo-section" v-if="confirmType === 'photo'">
      <view class="section-title">收货人照片</view>
      <view class="photo-card">
        <view class="photo-tips">请拍摄收货人接收商品的照片</view>
        <view class="photo-list">
          <view
            class="photo-item"
            v-for="(photo, index) in receiverPhotos"
            :key="index"
          >
            <image class="photo-image" :src="photo" mode="aspectFill" @click="previewReceiverPhoto(index)"></image>
            <view class="photo-delete" @click="deleteReceiverPhoto(index)">
              <uni-icons type="close" size="16" color="#fff"></uni-icons>
            </view>
          </view>
          <view class="photo-add" @click="takeReceiverPhoto" v-if="receiverPhotos.length < 2">
            <uni-icons type="camera" size="40" color="#ccc"></uni-icons>
            <text>添加照片</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 备注信息 -->
    <view class="remark-section">
      <view class="section-title">送达备注</view>
      <view class="remark-card">
        <textarea
          class="remark-input"
          v-model="deliveryRemark"
          placeholder="请输入送达备注信息（选填）"
          maxlength="200"
        />
        <view class="remark-count">{{ deliveryRemark.length }}/200</view>
      </view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <view class="action-wrapper">
        <view class="action-btn secondary" @click="goBack">
          返回
        </view>
        <view class="action-btn primary" @click="confirmDelivery">
          确认送达
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import deliveryApi from '@/api/delivery.js'

export default {
  data() {
    return {
      orderId: null,
      orderInfo: {
        id: '',
        orderNo: '',
        type: 'delivery',
        receiverName: '',
        receiverAddress: '',
        receiverPhone: '',
        deliveryTime: ''
      },
      deliveryPhotos: [],
      confirmType: 'signature', // signature本人签收, code收货码, photo拍照确认, other其他方式
      deliveryCode: '',
      signaturePath: '',
      receiverPhotos: [],
      deliveryRemark: '',
      // 签名相关
      signatureContext: null,
      isDrawing: false,
      lastX: 0,
      lastY: 0
    }
  },
  onLoad(options) {
    if (options.id) {
      this.orderId = options.id
      this.loadOrderInfo()
    }
  },
  onReady() {
    // 初始化签名画布
    this.initSignatureCanvas()
  },
  methods: {
    // 加载订单信息
    // 加载订单信息
    loadOrderInfo() {
      uni.showLoading({ title: '加载中...' });
      deliveryApi.getOrderDetail(this.orderId).then(res => {
        uni.hideLoading();
        
        let delivery = {};
        try {
            const dJson = res.deliveryAddressJson || res.delivery_address_json;
            delivery = dJson ? (typeof dJson === 'string' ? JSON.parse(dJson) : dJson) : {};
        } catch (e) {
             console.error('JSON Parse Error', e);
        }

        this.orderInfo = {
            id: res.id,
            orderNo: res.orderNo || res.order_no || res.id,
            type: this.mapType(res.serviceType || res.service_type),
            receiverName: delivery.contactName || delivery.contact_name || delivery.name || delivery.userName || res.deliveryName || '客户',
            receiverAddress: delivery.detailAddress || delivery.detail_address || delivery.addressName || delivery.address_name || delivery.address || res.deliveryAddress || '',
            receiverPhone: delivery.contactPhone || delivery.contact_phone || delivery.phone || res.deliveryPhone || '',
            deliveryTime: res.startTime || res.start_time || ''
        };
      }).catch(err => {
        console.error(err);
        uni.hideLoading();
        uni.showToast({ title: '加载失败', icon: 'none' });
      });
    },

    mapType(type) {
        const map = { 1: 'delivery', 2: 'purchase', 3: 'other' };
        return map[type] || 'other';
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 拍摄送达照片
    takePhoto() {
      uni.chooseImage({
        count: 1,
        sourceType: ['camera'],
        success: (res) => {
          this.deliveryPhotos.push(res.tempFilePaths[0])
        }
      })
    },
    
    // 预览送达照片
    previewPhoto(index) {
      uni.previewImage({
        current: index,
        urls: this.deliveryPhotos
      })
    },
    
    // 删除送达照片
    deletePhoto(index) {
      this.deliveryPhotos.splice(index, 1)
    },
    
    // 拍摄收货人照片
    takeReceiverPhoto() {
      uni.chooseImage({
        count: 1,
        sourceType: ['camera'],
        success: (res) => {
          this.receiverPhotos.push(res.tempFilePaths[0])
        }
      })
    },
    
    // 预览收货人照片
    previewReceiverPhoto(index) {
      uni.previewImage({
        current: index,
        urls: this.receiverPhotos
      })
    },
    
    // 删除收货人照片
    deleteReceiverPhoto(index) {
      this.receiverPhotos.splice(index, 1)
    },
    
    // 选择确认方式
    selectConfirmType(type) {
      this.confirmType = type
    },
    
    // 拨打电话
    callPhone(phone) {
      uni.makePhoneCall({
        phoneNumber: phone
      })
    },
    
    // 初始化签名画布
    initSignatureCanvas() {
      const ctx = uni.createCanvasContext('signatureCanvas', this)
      this.signatureContext = ctx
      ctx.setLineWidth(3)
      ctx.setStrokeStyle('#000000')
      ctx.setLineCap('round')
      ctx.setLineJoin('round')
    },
    
    // 签名触摸开始
    onTouchStart(e) {
      this.isDrawing = true
      const { x, y } = e.touches[0]
      this.lastX = x
      this.lastY = y
    },
    
    // 签名触摸移动
    onTouchMove(e) {
      if (!this.isDrawing) return
      
      const { x, y } = e.touches[0]
      this.signatureContext.beginPath()
      this.signatureContext.moveTo(this.lastX, this.lastY)
      this.signatureContext.lineTo(x, y)
      this.signatureContext.stroke()
      this.signatureContext.draw(true)
      
      this.lastX = x
      this.lastY = y
    },
    
    // 签名触摸结束
    onTouchEnd() {
      this.isDrawing = false
    },
    
    // 清除签名
    clearSignature() {
      this.signatureContext.clearRect(0, 0, 300, 150)
      this.signatureContext.draw()
      this.signaturePath = ''
    },
    
    // 保存签名
    saveSignature() {
      uni.canvasToTempFilePath({
        canvasId: 'signatureCanvas',
        success: (res) => {
          this.signaturePath = res.tempFilePath
          uni.showToast({
            title: '签名保存成功',
            icon: 'success'
          })
        },
        fail: () => {
          uni.showToast({
            title: '签名保存失败',
            icon: 'none'
          })
        }
      }, this)
    },
    
    // 确认送达
    confirmDelivery() {
      // 验证是否已上传送达照片
      if (this.deliveryPhotos.length === 0) {
        uni.showModal({
          title: '提示',
          content: '您还未上传送达照片，确定要继续吗？',
          success: (res) => {
            if (res.confirm) {
              this.submitDelivery()
            }
          }
        })
        return
      }
      
      // 验证收货码
      if (this.confirmType === 'code' && !this.deliveryCode) {
        uni.showToast({
          title: '请输入收货码',
          icon: 'none'
        })
        return
      }
      
      // 验证签名
      if (this.confirmType === 'signature' && !this.signaturePath) {
        uni.showToast({
          title: '请保存签名',
          icon: 'none'
        })
        return
      }
      
      // 验证收货人照片
      if (this.confirmType === 'photo' && this.receiverPhotos.length === 0) {
        uni.showToast({
          title: '请上传收货人照片',
          icon: 'none'
        })
        return
      }
      
      this.submitDelivery()
    },
    
    // 提交送达信息
    submitDelivery() {
      // 显示加载提示
      uni.showLoading({
        title: '提交中...'
      })
      
      // 实际项目中应该调用API提交送达信息
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({
          title: '送达成功',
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
    }
  }
}
</script>

<style lang="scss" scoped>
.delivery-confirm-container {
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
  
  .delivery-info {
    .info-title {
      font-size: 30rpx;
      font-weight: bold;
      color: #333;
      margin-bottom: 20rpx;
    }
    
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
      }
      
      .action-btn {
        display: flex;
        align-items: center;
        padding: 8rpx 16rpx;
        background-color: #f5f5f5;
        border-radius: 30rpx;
        margin-left: 20rpx;
        font-size: 24rpx;
        color: #007aff;
        
        text {
          margin-left: 8rpx;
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

// 送达照片
.photo-section {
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

// 收货确认方式
.confirm-section {
  .confirm-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 20rpx 0;
    
    .confirm-option {
      display: flex;
      flex-direction: column;
      padding: 25rpx 30rpx;
      
      &:not(:last-child) {
        border-bottom: 1rpx solid #f0f0f0;
      }
      
      .option-left {
        display: flex;
        align-items: center;
        margin-bottom: 10rpx;
        
        .option-text {
          font-size: 30rpx;
          color: #333;
          margin-left: 20rpx;
        }
      }
      
      .option-desc {
        font-size: 26rpx;
        color: #999;
        margin-left: 50rpx;
      }
    }
  }
}

// 收货码输入
.code-section {
  .code-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .code-input {
      width: 100%;
      height: 80rpx;
      border: 1rpx solid #e0e0e0;
      border-radius: 8rpx;
      padding: 0 20rpx;
      font-size: 30rpx;
      color: #333;
      text-align: center;
      letter-spacing: 10rpx;
    }
  }
}

// 签名区域
.signature-section {
  .signature-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .signature-board {
      position: relative;
      width: 100%;
      height: 300rpx;
      border: 1rpx solid #e0e0e0;
      border-radius: 8rpx;
      margin-bottom: 20rpx;
      
      .signature-canvas {
        width: 100%;
        height: 100%;
      }
      
      .signature-tips {
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        font-size: 28rpx;
        color: #ccc;
        pointer-events: none;
      }
    }
    
    .signature-actions {
      display: flex;
      justify-content: space-between;
      
      .action-btn {
        width: 48%;
        height: 70rpx;
        border-radius: 35rpx;
        display: flex;
        justify-content: center;
        align-items: center;
        font-size: 28rpx;
        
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
}

// 收货人照片
.receiver-photo-section {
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

// 备注信息
.remark-section {
  .remark-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    position: relative;
    
    .remark-input {
      width: 100%;
      min-height: 200rpx;
      font-size: 28rpx;
      color: #333;
      line-height: 1.5;
    }
    
    .remark-count {
      position: absolute;
      bottom: 30rpx;
      right: 30rpx;
      font-size: 24rpx;
      color: #999;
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
</style>�H *cascade08�H�H*cascade08�H�I *cascade08�I�I*cascade08�I�I *cascade08�I�J*cascade08�J�J *cascade08�J�J*cascade08�J�J *cascade08�J�J*cascade08�J�� *cascade082Hfile:///d:/erandRunning-front/pages/delivery/orders/delivery-confirm.vue