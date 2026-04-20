�k<template>
  <view class="pickup-confirm-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="取货确认"
    />
    
    <!-- 订单信息卡片 -->
    <view class="order-card">
      <view class="card-header">
        <view class="order-type">{{ getOrderTypeText(orderInfo.type) }}</view>
        <view class="order-no">订单号：{{ orderInfo.orderNo }}</view>
      </view>
      
      <view class="pickup-info">
        <view class="info-title">取货信息</view>
        <view class="info-item">
          <view class="info-label">取货人</view>
          <view class="info-value">{{ orderInfo.pickupName }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">联系电话</view>
          <view class="info-value">{{ orderInfo.pickupPhone }}</view>
          <view class="action-btn" @click="callPhone(orderInfo.pickupPhone)">
            <uni-icons type="phone" size="16" color="#007aff"></uni-icons>
            <text>联系</text>
          </view>
        </view>
        <view class="info-item">
          <view class="info-label">取货地址</view>
          <view class="info-value">{{ orderInfo.pickupAddress }}</view>
        </view>
      </view>
    </view>
    
    <!-- 商品信息 -->
    <view class="goods-section" v-if="orderInfo.goods && orderInfo.goods.length > 0">
      <view class="section-title">商品清单</view>
      <view class="goods-card">
        <view
          class="goods-item"
          v-for="(item, index) in orderInfo.goods"
          :key="index"
        >
          <image class="goods-image" :src="item.image" mode="aspectFill"></image>
          <view class="goods-info">
            <view class="goods-name">{{ item.name }}</view>
            <view class="goods-spec" v-if="item.spec">{{ item.spec }}</view>
            <view class="goods-price">¥{{ item.price }} × {{ item.quantity }}</view>
          </view>
          <view class="goods-check">
            <checkbox
              :value="item.id"
              :checked="item.checked"
              @change="onGoodsCheckChange"
              color="#007aff"
            />
          </view>
        </view>
      </view>
    </view>
    
    <!-- 取货照片 -->
    <view class="photo-section">
      <view class="section-title">取货照片</view>
      <view class="photo-card">
        <view class="photo-tips">请拍摄商品照片，确保商品完好无损</view>
        <view class="photo-list">
          <view
            class="photo-item"
            v-for="(photo, index) in pickupPhotos"
            :key="index"
          >
            <image class="photo-image" :src="photo" mode="aspectFill" @click="previewPhoto(index)"></image>
            <view class="photo-delete" @click="deletePhoto(index)">
              <uni-icons type="close" size="16" color="#fff"></uni-icons>
            </view>
          </view>
          <view class="photo-add" @click="takePhoto" v-if="pickupPhotos.length < 3">
            <uni-icons type="camera" size="40" color="#ccc"></uni-icons>
            <text>添加照片</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 备注信息 -->
    <view class="remark-section">
      <view class="section-title">取货备注</view>
      <view class="remark-card">
        <textarea
          class="remark-input"
          v-model="pickupRemark"
          placeholder="请输入取货备注信息（选填）"
          maxlength="200"
        />
        <view class="remark-count">{{ pickupRemark.length }}/200</view>
      </view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <view class="action-wrapper">
        <view class="action-btn secondary" @click="goBack">
          返回
        </view>
        <view class="action-btn primary" @click="confirmPickup">
          确认取货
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
        pickupName: '',
        pickupAddress: '',
        pickupPhone: '',
        goods: []
      },
      pickupPhotos: [],
      pickupRemark: ''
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
    // 加载订单信息
    loadOrderInfo() {
      uni.showLoading({ title: '加载中...' });
      deliveryApi.getOrderDetail(this.orderId).then(res => {
        uni.hideLoading();
        
        let pickup = {};
        try {
            const pJson = res.pickupAddressJson || res.pickup_address_json;
            pickup = pJson ? (typeof pJson === 'string' ? JSON.parse(pJson) : pJson) : {};
        } catch (e) {
             console.error('JSON Parse Error', e);
        }

        this.orderInfo = {
            id: res.id,
            orderNo: res.orderNo || res.order_no || res.id,
            type: this.mapType(res.serviceType || res.service_type),
            pickupName: pickup.contactName || pickup.contact_name || pickup.name || pickup.userName || res.pickupName || '客户',
            pickupAddress: pickup.detailAddress || pickup.detail_address || pickup.addressName || pickup.address_name || pickup.address || res.pickupAddress || '',
            pickupPhone: pickup.contactPhone || pickup.contact_phone || pickup.phone || res.pickupPhone || '',
            goods: res.goods || []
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
    
    // 商品勾选状态变化
    onGoodsCheckChange(e) {
      const value = e.detail.value
      this.orderInfo.goods.forEach(item => {
        item.checked = value.includes(item.id)
      })
    },
    
    // 拍照
    takePhoto() {
      uni.chooseImage({
        count: 1,
        sourceType: ['camera'],
        success: (res) => {
          this.pickupPhotos.push(res.tempFilePaths[0])
        }
      })
    },
    
    // 预览照片
    previewPhoto(index) {
      uni.previewImage({
        current: index,
        urls: this.pickupPhotos
      })
    },
    
    // 删除照片
    deletePhoto(index) {
      this.pickupPhotos.splice(index, 1)
    },
    
    // 拨打电话
    callPhone(phone) {
      uni.makePhoneCall({
        phoneNumber: phone
      })
    },
    
    // 确认取货
    confirmPickup() {
      // 验证是否已勾选所有商品
      const uncheckedGoods = this.orderInfo.goods.filter(item => !item.checked)
      if (uncheckedGoods.length > 0) {
        uni.showModal({
          title: '提示',
          content: '您还有商品未勾选，确定要继续吗？',
          success: (res) => {
            if (res.confirm) {
              this.submitPickup()
            }
          }
        })
        return
      }
      
      // 验证是否已上传照片
      if (this.pickupPhotos.length === 0) {
        uni.showModal({
          title: '提示',
          content: '您还未上传取货照片，确定要继续吗？',
          success: (res) => {
            if (res.confirm) {
              this.submitPickup()
            }
          }
        })
        return
      }
      
      this.submitPickup()
    },
    
    // 提交取货信息
    submitPickup() {
      // 显示加载提示
      uni.showLoading({
        title: '提交中...'
      })
      
      // 实际项目中应该调用API提交取货信息
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({
          title: '取货成功',
          icon: 'success'
        })
        
        // 跳转到配送导航页面
        setTimeout(() => {
          uni.redirectTo({
            url: `/pages/delivery/navigation/map?id=${this.orderId}&type=delivery`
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
.pickup-confirm-container {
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
  
  .pickup-info {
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

// 商品信息
.goods-section {
  .goods-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .goods-item {
      display: flex;
      align-items: center;
      margin-bottom: 20rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .goods-image {
        width: 120rpx;
        height: 120rpx;
        border-radius: 10rpx;
        margin-right: 20rpx;
        background-color: #f5f5f5;
      }
      
      .goods-info {
        flex: 1;
        
        .goods-name {
          font-size: 28rpx;
          color: #333;
          margin-bottom: 10rpx;
          font-weight: bold;
        }
        
        .goods-spec {
          font-size: 24rpx;
          color: #999;
          margin-bottom: 10rpx;
        }
        
        .goods-price {
          font-size: 28rpx;
          color: #ff3b30;
        }
      }
      
      .goods-check {
        margin-left: 20rpx;
      }
    }
  }
}

// 取货照片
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
</style>�) *cascade08�)�**cascade08�*�* *cascade08�*�+*cascade08�+�+ *cascade08�+�+*cascade08�+�, *cascade08�,�,*cascade08�,�, *cascade08�,�,*cascade08�,�k *cascade082Ffile:///d:/erandRunning-front/pages/delivery/orders/pickup-confirm.vue