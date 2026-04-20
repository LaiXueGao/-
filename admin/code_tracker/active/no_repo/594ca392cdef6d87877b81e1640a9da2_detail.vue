†Ò<template>
  <view class="order-detail-container">
    <!-- é¡¶éƒ¨å¯¼èˆªæ  -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="è®¢å•è¯¦æƒ…"
    >
      <view class="nav-right" slot="right">
        <uni-icons type="more-filled" size="22" @click="showMoreActions"></uni-icons>
      </view>
    </uni-nav-bar>
    
    <!-- è®¢å•çŠ¶æ€å¡ç‰‡ -->
    <view class="status-card" :class="orderDetail.status">
      <view class="status-header">
        <view class="status-icon">
          <uni-icons :type="getStatusIcon(orderDetail.status)" size="40" color="#fff"></uni-icons>
        </view>
        <view class="status-info">
          <view class="status-text">{{ getOrderStatusText(orderDetail.status) }}</view>
          <view class="status-time" v-if="orderDetail.statusText">{{ orderDetail.statusText }}</view>
        </view>
      </view>
      
      <!-- å€’è®¡æ—¶ -->
      <view class="countdown" v-if="orderDetail.status === 'pending' && countdown > 0">
        <view class="countdown-text">å‰©ä½™æ¥å•æ—¶é—´</view>
        <view class="countdown-time">{{ formatCountdown(countdown) }}</view>
      </view>
    </view>
    
    <!-- è®¢å•è¿›åº¦ -->
    <view class="progress-section" v-if="orderDetail.status !== 'pending' && orderDetail.status !== 'cancelled'">
      <view class="section-title">è®¢å•è¿›åº¦</view>
      <view class="progress-timeline">
        <view
          class="timeline-item"
          v-for="(item, index) in orderProgress"
          :key="index"
          :class="{ active: item.completed }"
        >
          <view class="timeline-dot"></view>
          <view class="timeline-content">
            <view class="timeline-title">{{ item.title }}</view>
            <view class="timeline-time" v-if="item.time">{{ formatTime(item.time) }}</view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- è®¢å•ä¿¡æ¯ -->
    <view class="order-section">
      <view class="section-title">è®¢å•ä¿¡æ¯</view>
      <view class="order-info-card">
        <view class="info-row">
          <view class="info-label">è®¢å•ç¼–å·</view>
          <view class="info-value">{{ orderDetail.orderNo }}</view>
          <view class="copy-btn" @click="copyOrderNo">å¤åˆ¶</view>
        </view>
        <view class="info-row">
          <view class="info-label">è®¢å•ç±»å‹</view>
          <view class="info-value">{{ getOrderTypeText(orderDetail.type) }}</view>
        </view>
        <view class="info-row">
          <view class="info-label">ä¸‹å•æ—¶é—´</view>
          <view class="info-value">{{ formatTime(orderDetail.createTime) }}</view>
        </view>
        <view class="info-row">
          <view class="info-label">é…é€è·ç¦»</view>
          <view class="info-value">{{ orderDetail.distance }}km</view>
        </view>
        <view class="info-row">
          <view class="info-label">é¢„è®¡æ”¶å…¥</view>
          <view class="info-value income">Â¥{{ orderDetail.income }}</view>
        </view>
      </view>
    </view>
    
    <!-- åœ°å€ä¿¡æ¯ -->
    <view class="address-section">
      <view class="section-title">é…é€ä¿¡æ¯</view>
      <view class="address-card">
        <!-- å–è´§åœ°å€ -->
        <view class="address-item">
          <view class="address-header">
            <view class="address-tag pickup">å–</view>
            <view class="address-name">{{ orderDetail.pickupName }}</view>
            <view class="address-phone">{{ orderDetail.pickupPhone }}</view>
          </view>
          <view class="address-detail">{{ orderDetail.pickupAddress }}</view>
          <view class="address-actions" v-if="orderDetail.status === 'accepted' || orderDetail.status === 'picking'">
            <view class="action-btn" @click="callPhone(orderDetail.pickupPhone)">
              <uni-icons type="phone" size="16" color="#007aff"></uni-icons>
              <text>è”ç³»</text>
            </view>
            <view class="action-btn" @click="navigateTo('pickup')">
              <uni-icons type="location" size="16" color="#007aff"></uni-icons>
              <text>å¯¼èˆª</text>
            </view>
          </view>
        </view>
        
        <!-- é…é€åœ°å€ -->
        <view class="address-item">
          <view class="address-header">
            <view class="address-tag delivery">é€</view>
            <view class="address-name">{{ orderDetail.deliveryName }}</view>
            <view class="address-phone">{{ orderDetail.deliveryPhone }}</view>
          </view>
          <view class="address-detail">{{ orderDetail.deliveryAddress }}</view>
          <view class="address-actions" v-if="orderDetail.status === 'picking' || orderDetail.status === 'delivering'">
            <view class="action-btn" @click="callPhone(orderDetail.deliveryPhone)">
              <uni-icons type="phone" size="16" color="#007aff"></uni-icons>
              <text>è”ç³»</text>
            </view>
            <view class="action-btn" @click="navigateTo('delivery')">
              <uni-icons type="location" size="16" color="#007aff"></uni-icons>
              <text>å¯¼èˆª</text>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- å•†å“ä¿¡æ¯ -->
    <view class="goods-section" v-if="orderDetail.goods && orderDetail.goods.length > 0">
      <view class="section-title">å•†å“ä¿¡æ¯</view>
      <view class="goods-card">
        <view
          class="goods-item"
          v-for="(item, index) in orderDetail.goods"
          :key="index"
        >
          <image class="goods-image" :src="item.image" mode="aspectFill"></image>
          <view class="goods-info">
            <view class="goods-name">{{ item.name }}</view>
            <view class="goods-spec" v-if="item.spec">{{ item.spec }}</view>
            <view class="goods-price">Â¥{{ item.price }} Ã— {{ item.quantity }}</view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- å¤‡æ³¨ä¿¡æ¯ -->
    <view class="remark-section" v-if="orderDetail.remark">
      <view class="section-title">å¤‡æ³¨ä¿¡æ¯</view>
      <view class="remark-card">
        {{ orderDetail.remark }}
      </view>
    </view>
    
    <!-- åº•éƒ¨æ“ä½œæŒ‰é’® -->
    <view class="bottom-actions" v-if="orderDetail.status !== 'completed' && orderDetail.status !== 'cancelled'">
      <view class="action-wrapper">
        <view
          class="action-btn reject"
          v-if="orderDetail.status === 'pending'"
          @click="rejectOrder"
        >
          æ‹’ç»è®¢å•
        </view>
        <view
          class="action-btn accept"
          v-if="orderDetail.status === 'pending'"
          @click="acceptOrder"
        >
          æ¥å—è®¢å•
        </view>
        <view
          class="action-btn primary"
          v-if="orderDetail.status === 'accepted'"
          @click="startPickup"
        >
          å¼€å§‹å–è´§
        </view>
        <view
          class="action-btn primary"
          v-if="orderDetail.status === 'picking'"
          @click="completePickup"
        >
          å®Œæˆå–è´§
        </view>
        <view
          class="action-btn primary"
          v-if="orderDetail.status === 'delivering'"
          @click="completeDelivery"
        >
          å®Œæˆé…é€
        </view>
      </view>
    </view>
    
    <!-- æ›´å¤šæ“ä½œå¼¹çª— -->
    <uni-popup ref="morePopup" type="bottom">
      <view class="more-popup">
        <view class="popup-header">
          <view class="popup-title">æ›´å¤šæ“ä½œ</view>
          <uni-icons type="close" size="20" @click="closeMorePopup"></uni-icons>
        </view>
        <view class="popup-content">
          <view class="action-list">
            <view class="action-item" @click="shareOrder">
              <uni-icons type="redo" size="20" color="#333"></uni-icons>
              <text>åˆ†äº«è®¢å•</text>
            </view>
            <view class="action-item" @click="contactSupport">
              <uni-icons type="help" size="20" color="#333"></uni-icons>
              <text>è”ç³»å®¢æœ</text>
            </view>
            <view class="action-item" @click="reportIssue">
              <uni-icons type="flag" size="20" color="#333"></uni-icons>
              <text>ä¸ŠæŠ¥é—®é¢˜</text>
            </view>
            <view class="action-item" v-if="orderDetail.status === 'completed'" @click="viewIncomeDetail">
              <uni-icons type="wallet" size="20" color="#333"></uni-icons>
              <text>æ”¶å…¥æ˜ç»†</text>
            </view>
          </view>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
import deliveryApi from '@/api/delivery.js'

export default {
  data() {
    return {
      orderId: null,
      orderDetail: {
        id: '',
        orderNo: '',
        type: 'delivery',
        status: 'pending',
        statusText: '',
        createTime: '',
        distance: '',
        income: '0.00',
        pickupName: '',
        pickupAddress: '',
        pickupPhone: '',
        deliveryName: '',
        deliveryAddress: '',
        deliveryPhone: '',
        remark: '',
        goods: []
      },
      orderProgress: [],
      countdown: 900,
      countdownTimer: null
    }
  },
  onLoad(options) {
    if (options.id) {
      this.orderId = options.id
      this.loadOrderDetail()
    }
  },
  onShow() {
    // If pending, sync countdown
    if (this.orderDetail.status === 'pending') {
      this.startCountdown()
    }
  },
  onHide() {
    this.clearCountdown()
  },
  onUnload() {
    this.clearCountdown()
  },
  methods: {
    // åŠ è½½è®¢å•è¯¦æƒ…
    // åŠ è½½è®¢å•è¯¦æƒ…
    loadOrderDetail() {
      uni.showLoading({ title: 'åŠ è½½ä¸­...' });
      deliveryApi.getOrderDetail(this.orderId).then(res => {
        uni.hideLoading();
        
        let pickup = {};
        let delivery = {};
        try {
            // Handle both camelCase and snake_case or just check for existence
            const pJson = res.pickupAddressJson || res.pickup_address_json;
            const dJson = res.deliveryAddressJson || res.delivery_address_json;
            
            pickup = pJson ? (typeof pJson === 'string' ? JSON.parse(pJson) : pJson) : {};
            delivery = dJson ? (typeof dJson === 'string' ? JSON.parse(dJson) : dJson) : {};
        } catch (e) {
            console.error('JSON Parse Error', e);
        }

        this.orderDetail = {
            ...res,
            id: res.id,
            orderNo: res.orderNo || res.order_no || res.id,
            status: this.mapStatus(res.status),
            type: this.mapType(res.serviceType || res.service_type),
            income: res.income || res.totalAmount || res.total_amount,
            distance: res.distance || '0',
            createTime: res.createTime || res.createdAt || res.created_at,
            pickupName: pickup.contactName || pickup.contact_name || pickup.name || pickup.userName || res.pickupName || 'å®¢æˆ·',
            pickupAddress: ((pickup.addressName || pickup.address_name || pickup.address || '') + ' ' + (pickup.detailAddress || pickup.detail_address || '')).trim() || res.pickupAddress || '',
            pickupPhone: pickup.contactPhone || pickup.contact_phone || pickup.phone || res.pickupPhone || '',
            deliveryName: delivery.contactName || delivery.contact_name || delivery.name || delivery.userName || res.deliveryName || 'å®¢æˆ·',
            deliveryAddress: ((delivery.addressName || delivery.address_name || delivery.address || '') + ' ' + (delivery.detailAddress || delivery.detail_address || '')).trim() || res.deliveryAddress || '',
            deliveryPhone: delivery.contactPhone || delivery.contact_phone || delivery.phone || res.deliveryPhone || '',
            remark: res.remark,
            goods: res.goods || []
        };
        
        this.initOrderProgress();
        if (this.orderDetail.status === 'pending') {
            this.startCountdown();
        }
      }).catch((err) => {
        console.error(err);
        uni.hideLoading();
        uni.showToast({ title: 'åŠ è½½å¤±è´¥', icon: 'none' });
      });
    },

	mapStatus(status) {
		const map = { 1: 'pending', 2: 'accepted', 3: 'picking', 4: 'delivering', 5: 'completed', 6: 'cancelled' };
		return map[status] || status;
	},
	
	mapType(type) {
		const map = { 1: 'delivery', 2: 'purchase', 3: 'other' };
		return map[type] || 'other';
	},
    
    // åˆå§‹åŒ–è®¢å•è¿›åº¦
    initOrderProgress() {
      const { status } = this.orderDetail
      // Simplified progress logic, ideally backend returns timeline
	  // Constructing timeline based on current status
	  const timeline = [
		  { title: 'è®¢å•å·²åˆ›å»º', time: this.orderDetail.createTime, completed: true }
	  ];
	  
	  if (status === 'accepted' || status === 'picking' || status === 'delivering' || status === 'completed') {
		  timeline.push({ title: 'é…é€å‘˜å·²æ¥å•', time: this.orderDetail.acceptedTime || '', completed: true });
	  } else if (status === 'pending') {
		  timeline.push({ title: 'ç­‰å¾…é…é€å‘˜æ¥å•', time: '', completed: false });
	  }
	  
	  if (status === 'picking' || status === 'delivering' || status === 'completed') {
		  timeline.push({ title: 'é…é€å‘˜å·²å–è´§', time: this.orderDetail.pickedUpTime || '', completed: true });
	  } else if (status === 'accepted') {
		  timeline.push({ title: 'é…é€å‘˜å·²å–è´§', time: '', completed: false });
	  }
	  
	  if (status === 'delivering' || status === 'completed') {
		  timeline.push({ title: 'é…é€ä¸­', time: '', completed: true });
	  }
	  
	  if (status === 'completed') {
		  timeline.push({ title: 'è®¢å•å·²é€è¾¾', time: this.orderDetail.completedTime || '', completed: true });
	  } else {
		  timeline.push({ title: 'è®¢å•å·²é€è¾¾', time: '', completed: false });
	  }
	  
      this.orderProgress = timeline;
    },
    
    // å¯åŠ¨å€’è®¡æ—¶ (ä»…æ¨¡æ‹Ÿï¼Œåç«¯åº”è¿”å›expireTime)
    startCountdown() {
      this.clearCountdown()
      this.countdownTimer = setInterval(() => {
        if (this.countdown > 0) {
          this.countdown--
        } else {
          this.clearCountdown()
		  // Expired logic
        }
      }, 1000)
    },
    
    clearCountdown() {
      if (this.countdownTimer) {
        clearInterval(this.countdownTimer)
        this.countdownTimer = null
      }
    },
    
    formatCountdown(seconds) {
      const minutes = Math.floor(seconds / 60)
      const secs = seconds % 60
      return `${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
    },
    
    goBack() {
      uni.navigateBack()
    },
    
    showMoreActions() {
      this.$refs.morePopup.open()
    },
    
    closeMorePopup() {
      this.$refs.morePopup.close()
    },
    
    copyOrderNo() {
      uni.setClipboardData({
        data: this.orderDetail.orderNo,
        success: () => {
          uni.showToast({ title: 'è®¢å•å·å·²å¤åˆ¶', icon: 'success' })
        }
      })
    },
    
    callPhone(phone) {
      if(phone) uni.makePhoneCall({ phoneNumber: phone })
    },
    
    navigateTo(type) {
      // è¿™é‡Œçš„å¯¼èˆªé€»è¾‘é€šå¸¸éœ€è¦é›†æˆåœ°å›¾SDKæˆ–æ‰“å¼€ç¬¬ä¸‰æ–¹åœ°å›¾
	  const name = type === 'pickup' ? this.orderDetail.pickupAddress : this.orderDetail.deliveryAddress;
      uni.showToast({ title: `å¯¼èˆªåˆ°: ${name}`, icon: 'none' })
    },
    
    rejectOrder() {
      uni.showModal({
        title: 'ç¡®è®¤æ‹’ç»',
        content: 'ç¡®å®šè¦æ‹’ç»æ­¤è®¢å•å—ï¼Ÿ',
        success: (res) => {
          if (res.confirm) {
            deliveryApi.rejectOrder(this.orderId).then(() => {
                uni.showToast({ title: 'å·²æ‹’ç»è®¢å•', icon: 'success' });
                setTimeout(() => uni.navigateBack(), 1500);
            });
          }
        }
      })
    },
    
    acceptOrder() {
      uni.showModal({
        title: 'ç¡®è®¤æ¥å•',
        content: 'ç¡®å®šè¦æ¥å—æ­¤è®¢å•å—ï¼Ÿ',
        success: (res) => {
          if (res.confirm) {
            deliveryApi.acceptOrder(this.orderId).then(() => {
                uni.showToast({ title: 'å·²æ¥å—è®¢å•', icon: 'success' });
                this.loadOrderDetail();
            });
          }
        }
      })
    },
    
    startPickup() {
		// è¿™é‡Œå¯èƒ½ä¸éœ€è¦ç‹¬ç«‹APIï¼Œé€šå¸¸çŠ¶æ€æµè½¬ï¼šæ¥å• -> å–è´§(ç‚¹ç¡®è®¤å–è´§)
		// å¦‚æœå·²æ¥å•ï¼Œä¸‹ä¸€æ­¥æ˜¯ç¡®è®¤å–è´§
		this.completePickup();
    },
    
    completePickup() {
		uni.showModal({
			title: 'ç¡®è®¤å–è´§',
			content: 'ç¡®è®¤å·²å–åˆ°å•†å“ï¼Ÿ',
			success: (res) => {
				if(res.confirm) {
					deliveryApi.pickupOrder(this.orderId).then(() => {
						uni.showToast({ title: 'æ“ä½œæˆåŠŸ', icon: 'success' });
						this.loadOrderDetail();
					});
				}
			}
		});
    },
    
    completeDelivery() {
      uni.showModal({
        title: 'ç¡®è®¤é€è¾¾',
        content: 'ç¡®è®¤å·²å°†å•†å“é€è¾¾ç»™æ”¶ä»¶äººï¼Ÿ',
        success: (res) => {
          if (res.confirm) {
            deliveryApi.completeOrder(this.orderId).then(() => {
                uni.showToast({ title: 'è®¢å•å·²å®Œæˆ', icon: 'success' });
                this.loadOrderDetail();
            });
          }
        }
      })
    },
    
    shareOrder() {
      uni.showToast({ title: 'åˆ†äº«åŠŸèƒ½å¼€å‘ä¸­', icon: 'none' })
      this.closeMorePopup()
    },
    
    contactSupport() {
      uni.showToast({ title: 'æ­£åœ¨è”ç³»å®¢æœ', icon: 'none' })
      this.closeMorePopup()
    },
    
    reportIssue() {
      uni.navigateTo({
        url: '/pages/delivery/orders/report-issue?orderId=' + this.orderId
      })
      this.closeMorePopup()
    },
    
    viewIncomeDetail() {
      uni.navigateTo({
        url: '/pages/delivery/income/detail?orderId=' + this.orderId
      })
      this.closeMorePopup()
    },
    
    getStatusIcon(status) {
      const iconMap = {
        pending: 'notification',
        accepted: 'checkmarkempty',
        picking: 'loop',
        delivering: 'navigate',
        completed: 'checkmarkempty',
        cancelled: 'closeempty'
      }
      return iconMap[status] || 'notification'
    },
    
    getOrderStatusText(status) {
      const statusMap = {
        pending: 'å¾…æ¥å•',
        accepted: 'å·²æ¥å•',
        picking: 'å–è´§ä¸­',
        delivering: 'é…é€ä¸­',
        completed: 'å·²å®Œæˆ',
        cancelled: 'å·²å–æ¶ˆ'
      }
      return statusMap[status] || status
    },
    
    getOrderTypeText(type) {
      const typeMap = {
        delivery: 'é…é€',
        purchase: 'ä»£è´­',
        other: 'å…¶ä»–'
      }
      return typeMap[type] || 'å…¶ä»–'
    },
    
    formatTime(time) {
      return time
    }
  }
}
</script>

<style lang="scss" scoped>
.order-detail-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 120rpx;
}

// å¯¼èˆªæ å³ä¾§æŒ‰é’®
.nav-right {
  padding-right: 20rpx;
}

// è®¢å•çŠ¶æ€å¡ç‰‡
.status-card {
  margin: 20rpx 30rpx;
  padding: 40rpx 30rpx;
  border-radius: 16rpx;
  color: #fff;
  
  &.pending {
    background: linear-gradient(135deg, #ff9500, #ff6200);
  }
  
  &.accepted {
    background: linear-gradient(135deg, #007aff, #0051d5);
  }
  
  &.picking {
    background: linear-gradient(135deg, #5ac8fa, #007aff);
  }
  
  &.delivering {
    background: linear-gradient(135deg, #34c759, #30d158);
  }
  
  &.completed {
    background: linear-gradient(135deg, #8e8e93, #636366);
  }
  
  &.cancelled {
    background: linear-gradient(135deg, #ff3b30, #d70015);
  }
  
  .status-header {
    display: flex;
    align-items: center;
    
    .status-icon {
      margin-right: 20rpx;
    }
    
    .status-info {
      .status-text {
        font-size: 36rpx;
        font-weight: bold;
        margin-bottom: 10rpx;
      }
      
      .status-time {
        font-size: 26rpx;
        opacity: 0.9;
      }
    }
  }
  
  .countdown {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 30rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid rgba(255, 255, 255, 0.3);
    
    .countdown-text {
      font-size: 26rpx;
      opacity: 0.9;
    }
    
    .countdown-time {
      font-size: 32rpx;
      font-weight: bold;
    }
  }
}

// é€šç”¨åŒºå—æ ·å¼
.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin: 40rpx 30rpx 20rpx;
}

// è®¢å•è¿›åº¦
.progress-section {
  .progress-timeline {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .timeline-item {
      display: flex;
      position: relative;
      padding-bottom: 40rpx;
      
      &:last-child {
        padding-bottom: 0;
        
        &::after {
          display: none;
        }
      }
      
      &::after {
        content: '';
        position: absolute;
        left: 15rpx;
        top: 30rpx;
        width: 2rpx;
        height: calc(100% + 10rpx);
        background-color: #f0f0f0;
      }
      
      .timeline-dot {
        width: 30rpx;
        height: 30rpx;
        border-radius: 50%;
        background-color: #f0f0f0;
        margin-right: 20rpx;
        margin-top: 5rpx;
        position: relative;
        z-index: 1;
      }
      
      &.active {
        .timeline-dot {
          background-color: #007aff;
        }
        
        .timeline-title {
          color: #333;
          font-weight: bold;
        }
      }
      
      .timeline-content {
        flex: 1;
        
        .timeline-title {
          font-size: 28rpx;
          color: #999;
          margin-bottom: 8rpx;
        }
        
        .timeline-time {
          font-size: 24rpx;
          color: #999;
        }
      }
    }
  }
}

// è®¢å•ä¿¡æ¯
.order-section {
  .order-info-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .info-row {
      display: flex;
      align-items: center;
      margin-bottom: 20rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .info-label {
        font-size: 28rpx;
        color: #666;
        width: 160rpx;
        flex-shrink: 0;
      }
      
      .info-value {
        font-size: 28rpx;
        color: #333;
        flex: 1;
        
        &.income {
          color: #ff3b30;
          font-weight: bold;
        }
      }
      
      .copy-btn {
        font-size: 24rpx;
        color: #007aff;
        padding: 8rpx 16rpx;
        border: 1rpx solid #007aff;
        border-radius: 20rpx;
        margin-left: 20rpx;
      }
    }
  }
}

// åœ°å€ä¿¡æ¯
.address-section {
  .address-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    overflow: hidden;
    
    .address-item {
      padding: 30rpx;
      border-bottom: 1rpx solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .address-header {
        display: flex;
        align-items: center;
        margin-bottom: 15rpx;
        
        .address-tag {
          width: 50rpx;
          height: 50rpx;
          border-radius: 50%;
          display: flex;
          justify-content: center;
          align-items: center;
          color: #fff;
          font-size: 24rpx;
          font-weight: bold;
          margin-right: 20rpx;
          flex-shrink: 0;
          
          &.pickup {
            background-color: #ff9500;
          }
          
          &.delivery {
            background-color: #34c759;
          }
        }
        
        .address-name {
          font-size: 30rpx;
          color: #333;
          font-weight: bold;
          margin-right: 15rpx;
        }
        
        .address-phone {
          font-size: 26rpx;
          color: #666;
        }
      }
      
      .address-detail {
        font-size: 28rpx;
        color: #333;
        line-height: 1.5;
        margin-bottom: 15rpx;
      }
      
      .address-actions {
        display: flex;
        
        .action-btn {
          display: flex;
          align-items: center;
          padding: 10rpx 20rpx;
          background-color: #f5f5f5;
          border-radius: 30rpx;
          margin-right: 20rpx;
          font-size: 24rpx;
          color: #007aff;
          
          text {
            margin-left: 8rpx;
          }
        }
      }
    }
  }
}

// å•†å“ä¿¡æ¯
.goods-section {
  .goods-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    
    .goods-item {
      display: flex;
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
    }
  }
}

// å¤‡æ³¨ä¿¡æ¯
.remark-section {
  .remark-card {
    margin: 0 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    font-size: 28rpx;
    color: #333;
    line-height: 1.5;
  }
}

// åº•éƒ¨æ“ä½œæŒ‰é’®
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
    justify-content: flex-end;
    
    .action-btn {
      width: 200rpx;
      height: 80rpx;
      border-radius: 40rpx;
      display: flex;
      justify-content: center;
      align-items: center;
      font-size: 30rpx;
      margin-left: 20rpx;
      
      &.reject {
        background-color: #f5f5f5;
        color: #666;
      }
      
      &.accept {
        background-color: #e8f5e8;
        color: #34c759;
      }
      
      &.primary {
        background-color: #007aff;
        color: #fff;
      }
    }
  }
}

// æ›´å¤šæ“ä½œå¼¹çª—
.more-popup {
  background-color: #fff;
  border-radius: 20rpx 20rpx 0 0;
  overflow: hidden;
  
  .popup-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 40rpx 30rpx 20rpx;
    border-bottom: 1rpx solid #f0f0f0;
    
    .popup-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
    }
  }
  
  .popup-content {
    padding: 20rpx 0;
    
    .action-list {
      .action-item {
        display: flex;
        align-items: center;
        padding: 30rpx;
        
        text {
          margin-left: 20rpx;
          font-size: 30rpx;
          color: #333;
        }
      }
    }
  }
}
</style>ÓK *cascade08ÓKíK*cascade08íK“M *cascade08“MâQ*cascade08âQ÷Q *cascade08÷QƒR*cascade08ƒR‹R *cascade08‹RëR*cascade08ëRS *cascade08SS*cascade08SS *cascade08SÕS*cascade08ÕSÖS *cascade08ÖSáS*cascade08áSâS *cascade08âSêS*cascade08êSëS *cascade08ëS‚T*cascade08‚TƒT *cascade08ƒT‰T*cascade08‰T‹T *cascade08‹TŸT*cascade08ŸT T *cascade08 T©T*cascade08©T¬T *cascade08¬T¸T*cascade08¸T¹T *cascade08¹TàT*cascade08àTáT *cascade08áTïT*cascade08ïTğT *cascade08ğTòT*cascade08òTóT *cascade08óTøT*cascade08øTùT *cascade08ùTU*cascade08U‚U *cascade08‚UU*cascade08UŸU *cascade08ŸU¨U*cascade08¨U©U *cascade08©U¹U*cascade08¹UºU *cascade08ºUÊU*cascade08ÊUËU *cascade08ËUÌU*cascade08ÌUÍU *cascade08ÍUÖU *cascade08ÖUøU*cascade08øUşU *cascade08şUÿU *cascade08ÿU“V*cascade08“V”V *cascade08”V¯V *cascade08¯V±V*cascade08±V¿V *cascade08¿VÃV*cascade08ÃVÎV *cascade08ÎVÕV *cascade08ÕVÚV*cascade08ÚVŞV *cascade08ŞVğV *cascade08ğVıV*cascade08ıV„W *cascade08„W‡W*cascade08‡WˆW *cascade08ˆW‹W*cascade08‹WœW *cascade08œW£W*cascade08£WªW *cascade08ªW¹W*cascade08¹W½W *cascade08½WÎW *cascade08ÎWÔW*cascade08ÔWçW *cascade08çWèW *cascade08èWìW*cascade08ìWïW *cascade08ïWùW*cascade08ùWúW *cascade08úWşW*cascade08şWÿW *cascade08ÿW‡X*cascade08‡XˆX *cascade08ˆXX *cascade08X®X*cascade08®X°X *cascade08°X²X *cascade08²X½X *cascade08½XÃX*cascade08ÃXÛX *cascade08ÛXÜX *cascade08ÜXìX*cascade08ìXíX *cascade08íXşX*cascade08şXÿX *cascade08ÿX‹Y*cascade08‹YŒY *cascade08ŒYY*cascade08Y¶Y*cascade08¶YºY *cascade08ºYíY*cascade08íYîY *cascade08îYñY *cascade08ñYóY*cascade08óYøY *cascade08øYúY *cascade08úYƒZ *cascade08ƒZ‡Z*cascade08‡ZZ *cascade08ZZ *cascade08Z”Z *cascade08”Z›Z *cascade08›Z Z*cascade08 Z¤Z *cascade08¤Z¸Z *cascade08¸ZÅZ*cascade08ÅZÎZ *cascade08ÎZÑZ*cascade08ÑZÒZ *cascade08ÒZÕZ*cascade08ÕZèZ *cascade08èZïZ*cascade08ïZöZ *cascade08öZ…[*cascade08…[‰[ *cascade08‰[œ[ *cascade08œ[¢[*cascade08¢[È[ *cascade08È[É[ *cascade08É[Ó[*cascade08Ó[Ô[ *cascade08Ô[ß[*cascade08ß[à[ *cascade08à[é[*cascade08é[ê[ *cascade08ê[ò[ *cascade08ò[„\*cascade08„\‰\ *cascade08‰\Š\ *cascade08Š\•\ *cascade08•\›\*cascade08›\ß\ *cascade08ß\à\ *cascade08à\è\*cascade08è\ê\ *cascade08ê\ó\*cascade08ó\ˆ^ *cascade08ˆ^‹^*cascade08‹^‘^ *cascade08‘^­^*cascade08­^†Ò *cascade082>file:///d:/erandRunning-front/pages/delivery/orders/detail.vue