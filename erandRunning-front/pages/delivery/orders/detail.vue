<template>
  <view class="order-detail-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :status-bar="true"
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="订单详情"
    >
    </uni-nav-bar>
    
    <!-- 订单状态卡片 -->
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
      
      <!-- 倒计时 -->
      <view class="countdown" v-if="orderDetail.status === 'pending' && countdown > 0">
        <view class="countdown-text">剩余接单时间</view>
        <view class="countdown-time">{{ formatCountdown(countdown) }}</view>
      </view>
    </view>
    
    <!-- 订单进度 -->
    <view class="progress-section" v-if="orderDetail.status !== 'pending' && orderDetail.status !== 'cancelled'">
      <view class="section-title">订单进度</view>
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
    
    <!-- 订单信息 -->
    <view class="order-section">
      <view class="section-title">订单信息</view>
      <view class="order-info-card">
        <view class="info-row">
          <view class="info-label">订单编号</view>
          <view class="info-value">{{ orderDetail.orderNo }}</view>
          <view class="copy-btn" @click="copyOrderNo">复制</view>
        </view>
        <view class="info-row">
          <view class="info-label">订单类型</view>
          <view class="info-value">{{ getOrderTypeText(orderDetail.type) }}</view>
        </view>
        <view class="info-row">
          <view class="info-label">下单时间</view>
          <view class="info-value">{{ formatTime(orderDetail.createTime) }}</view>
        </view>
        <view class="info-row">
          <view class="info-label">配送距离</view>
          <view class="info-value">{{ orderDetail.distance }}km</view>
        </view>
        <view class="info-row">
          <view class="info-label">预计收入</view>
          <view class="info-value income">¥{{ orderDetail.income }}</view>
        </view>
      </view>
    </view>
    
    <!-- 打印文件信息 (挪到这里，更显眼) -->
    <view class="file-section" v-if="orderDetail.serviceType == 4 || orderDetail.service_type == 4">
      <view class="section-title">打印文件 (共{{ parsedFiles.length }}个)</view>
      <view class="file-card-list">
        <view class="file-card" v-for="(fileUrl, index) in parsedFiles" :key="index">
          <view class="file-info-box">
            <text class="file-emoji">📄</text>
            <text class="file-label">文件 {{ index + 1 }}</text>
          </view>
          <button class="download-btn-small" @click="downloadSingleFile(fileUrl)">点击查看/下载</button>
        </view>
        <view class="no-file-tip" v-if="parsedFiles.length === 0">暂无附件</view>
      </view>
    </view>
    
    <!-- 地址信息 -->
    <view class="address-section">
      <view class="section-title">配送信息</view>
      <view class="address-card">
        <!-- 取货地址 -->
        <view class="address-item">
          <view class="address-header">
            <view class="address-tag pickup">取</view>
            <view class="address-name">{{ orderDetail.pickupName }}</view>
            <view class="address-phone">{{ orderDetail.pickupPhone }}</view>
          </view>
          <view class="address-detail">{{ orderDetail.pickupAddress }}</view>
          <view class="address-actions" v-if="orderDetail.status === 'accepted' || orderDetail.status === 'picking'">
            <view class="action-btn" @click="callPhone(orderDetail.pickupPhone)">
              <uni-icons type="phone" size="16" color="#007aff"></uni-icons>
              <text>联系</text>
            </view>
            <view class="action-btn" @click="chatCustomer">
              <uni-icons type="chat" size="16" color="#007aff"></uni-icons>
              <text>消息</text>
            </view>
            <view class="action-btn" @click="navigateTo('pickup')">
              <uni-icons type="location" size="16" color="#007aff"></uni-icons>
              <text>导航</text>
            </view>
          </view>
        </view>
        
        <!-- 配送地址 -->
        <view class="address-item">
          <view class="address-header">
            <view class="address-tag delivery">送</view>
            <view class="address-name">{{ orderDetail.deliveryName }}</view>
            <view class="address-phone">{{ orderDetail.deliveryPhone }}</view>
          </view>
          <view class="address-detail">{{ orderDetail.deliveryAddress }}</view>
          <view class="address-actions" v-if="orderDetail.status === 'picking' || orderDetail.status === 'delivering'">
            <view class="action-btn" @click="callPhone(orderDetail.deliveryPhone)">
              <uni-icons type="phone" size="16" color="#007aff"></uni-icons>
              <text>联系</text>
            </view>
            <view class="action-btn" @click="chatCustomer">
              <uni-icons type="chat" size="16" color="#007aff"></uni-icons>
              <text>消息</text>
            </view>
            <view class="action-btn" @click="navigateTo('delivery')">
              <uni-icons type="location" size="16" color="#007aff"></uni-icons>
              <text>导航</text>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 商品信息 -->
    <view class="goods-section" v-if="orderDetail.goods && orderDetail.goods.length > 0">
      <view class="section-title">商品信息</view>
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
            <view class="goods-price">¥{{ item.price }} × {{ item.quantity }}</view>
          </view>
        </view>
      </view>
    </view>
    
    <view class="remark-section" v-if="orderDetail.remark">
      <view class="section-title">备注信息</view>
      <view class="remark-card">
        {{ orderDetail.remark }}
      </view>
    </view>
    
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions" v-if="orderDetail.status !== 'completed' && orderDetail.status !== 'cancelled'">
      <view class="action-wrapper">
        <view
          class="action-btn reject"
          v-if="orderDetail.status === 'accepted'"
          @click="rejectOrder"
        >
          取消接单
        </view>
        <view
          class="action-btn accept"
          v-if="orderDetail.status === 'pending'"
          @click="acceptOrder"
        >
          接受订单
        </view>
        <view
          class="action-btn primary"
          v-if="orderDetail.status === 'accepted'"
          @click="startPickup"
        >
          开始取货
        </view>
        <view
          class="action-btn primary"
          v-if="orderDetail.status === 'picking'"
          @click="completePickup"
        >
          完成取货
        </view>
        <view
          class="action-btn primary"
          v-if="orderDetail.status === 'delivering'"
          @click="completeDelivery"
        >
          完成配送
        </view>
      </view>
    </view>
    
  </view>
</template>

<script>
import deliveryApi from '@/api/delivery.js'
import config from '@/utils/config.js'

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
      countdownTimer: null,
      parsedFiles: []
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
    // 加载订单详情
    // 加载订单详情
    loadOrderDetail() {
      uni.showLoading({ title: '加载中...' });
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
            pickupName: pickup.contactName || pickup.contact_name || pickup.name || pickup.userName || res.pickupName || '客户',
            pickupAddress: ((pickup.addressName || pickup.address_name || pickup.address || '') + ' ' + (pickup.detailAddress || pickup.detail_address || '')).trim() || res.pickupAddress || '',
            pickupPhone: pickup.contactPhone || pickup.contact_phone || pickup.phone || res.pickupPhone || '',
            deliveryName: delivery.contactName || delivery.contact_name || delivery.name || delivery.userName || res.deliveryName || '客户',
            deliveryAddress: ((delivery.addressName || delivery.address_name || delivery.address || '') + ' ' + (delivery.detailAddress || delivery.detail_address || '')).trim() || res.deliveryAddress || '',
            deliveryPhone: delivery.contactPhone || delivery.contact_phone || delivery.phone || res.deliveryPhone || '',
            remark: res.remark,
            serviceType: res.serviceType || res.service_type, // 显式统一字段名
            goods: res.goods || []
        };
        console.log('订单详情数据加载完成:', this.orderDetail);
        
        this.initOrderProgress();
        this.parsePrintFiles(); // 解析文件列表
        if (this.orderDetail.status === 'pending') {
            this.startCountdown();
        }
      }).catch((err) => {
        console.error(err);
        uni.hideLoading();
        uni.showToast({ title: '加载失败', icon: 'none' });
      });
    },

	mapStatus(status) {
		const map = { 
			0: 'unpaid', 
			1: 'pending', 
			2: 'accepted', 
			3: 'delivering', 
			4: 'completed', 
			5: 'cancelled' 
		};
		return map[status] || status;
	},
	
	mapType(type) {
		const names = { 
			1: '帮忙取', 
			2: '帮忙送', 
			3: '校外服务', 
			4: '打印服务', 
			5: '行李代搬', 
			6: '驿站代取'
		};
		return names[type] || '跑腿服务';
	},
    
    // 初始化订单进度
    initOrderProgress() {
      const { status } = this.orderDetail
      // Simplified progress logic, ideally backend returns timeline
	  // Constructing timeline based on current status
	  const timeline = [
		  { title: '订单已创建', time: this.orderDetail.createTime, completed: true }
	  ];
	  
	  if (status === 'accepted' || status === 'picking' || status === 'delivering' || status === 'completed') {
		  timeline.push({ title: '配送员已接单', time: this.orderDetail.acceptedTime || '', completed: true });
	  } else if (status === 'pending') {
		  timeline.push({ title: '等待配送员接单', time: '', completed: false });
	  }
	  
	  if (status === 'picking' || status === 'delivering' || status === 'completed') {
		  timeline.push({ title: '配送员已取货', time: this.orderDetail.pickedUpTime || '', completed: true });
	  } else if (status === 'accepted') {
		  timeline.push({ title: '配送员已取货', time: '', completed: false });
	  }
	  
	  if (status === 'delivering' || status === 'completed') {
		  timeline.push({ title: '配送中', time: '', completed: true });
	  }
	  
	  if (status === 'completed') {
		  timeline.push({ title: '订单已送达', time: this.orderDetail.completedTime || '', completed: true });
	  } else {
		  timeline.push({ title: '订单已送达', time: '', completed: false });
	  }
	  
      this.orderProgress = timeline;
    },
    
    // 启动倒计时 (仅模拟，后端应返回expireTime)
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
    
    
    copyOrderNo() {
      uni.setClipboardData({
        data: this.orderDetail.orderNo,
        success: () => {
          uni.showToast({ title: '订单号已复制', icon: 'success' })
        }
      })
    },
    
    callPhone(phone) {
      if(phone) uni.makePhoneCall({ phoneNumber: phone })
    },
    
    chatCustomer() {
      uni.navigateTo({
        url: `/pages/user/order/contact?orderId=${this.orderId}`
      });
    },
    
    navigateTo(type) {
      // 这里的导航逻辑通常需要集成地图SDK或打开第三方地图
	  const name = type === 'pickup' ? this.orderDetail.pickupAddress : this.orderDetail.deliveryAddress;
      uni.showToast({ title: `导航到: ${name}`, icon: 'none' })
    },
    
    rejectOrder() {
      uni.showModal({
        title: '放弃确认',
        content: '确定要放弃此订单吗？操作后订单将被退回大厅。',
        confirmColor: '#ff4d4f',
        success: (res) => {
          if (res.confirm) {
            deliveryApi.rejectOrder(this.orderId).then(() => {
                uni.showToast({ title: '已取消接单，订单退回', icon: 'success' });
                setTimeout(() => {
                    // 发送事件通知列表页刷新
                    uni.$emit('refreshDeliveryList');
                    uni.navigateBack();
                }, 1500);
            });
          }
        }
      })
    },
    
    acceptOrder() {
      uni.showModal({
        title: '确认接单',
        content: '确定要接受此订单吗？',
        success: (res) => {
          if (res.confirm) {
            deliveryApi.acceptOrder(this.orderId).then(() => {
                uni.showToast({ title: '已接受订单', icon: 'success' });
                this.loadOrderDetail();
            });
          }
        }
      })
    },
    
    startPickup() {
		// 这里可能不需要独立API，通常状态流转：接单 -> 取货(点确认取货)
		// 如果已接单，下一步是确认取货
		this.completePickup();
    },
    
    completePickup() {
		uni.showModal({
			title: '确认取货',
			content: '确认已取到商品？',
			success: (res) => {
				if(res.confirm) {
					deliveryApi.pickupOrder(this.orderId).then(() => {
						uni.showToast({ title: '操作成功', icon: 'success' });
						this.loadOrderDetail();
					});
				}
			}
		});
    },
    
    completeDelivery() {
      uni.showModal({
        title: '确认送达',
        content: '确认已将商品送达给收件人？',
        success: (res) => {
          if (res.confirm) {
            deliveryApi.completeOrder(this.orderId).then(() => {
                uni.showToast({ title: '订单已完成', icon: 'success' });
                this.loadOrderDetail();
            });
          }
        }
      })
    },
    
    
    parsePrintFiles() {
      this.parsedFiles = [];
      const images = this.orderDetail.images;
      if (!images) return;
      
      try {
        const parsed = typeof images === 'string' ? JSON.parse(images) : images;
        this.parsedFiles = Array.isArray(parsed) ? parsed : [parsed];
      } catch (e) {
        this.parsedFiles = [images];
      }
    },

    downloadSingleFile(fileUrl) {
      if (!fileUrl) return;
      
      let finalUrl = fileUrl;
      if (fileUrl.indexOf('http') !== 0) {
        finalUrl = config.baseUrl + (fileUrl.startsWith('/') ? '' : '/') + fileUrl;
      }
      
      const fileExt = fileUrl.split('.').pop().toLowerCase();
      console.log('正在处理文件, 最终地址:', finalUrl, '识别后缀:', fileExt);
      
      // #ifdef H5
      // 在 H5/浏览器环境下，直接打开新窗口预览/下载是最稳健的做法
      window.open(finalUrl);
      return;
      // #endif

      // #ifndef H5
      uni.showLoading({ title: '正在下载...' });
      uni.downloadFile({
        url: finalUrl,
        success: (res) => {
          if (res.statusCode === 200) {
            // 自动推断文件类型 hint
            const docTypes = ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx'];
            const fileType = docTypes.includes(fileExt) ? fileExt : 'pdf';
            
            uni.openDocument({
              filePath: res.tempFilePath,
              fileType: fileType, // 显式传入类型，解决部分机型无法识别的问题
              success: () => {
                uni.hideLoading();
                uni.showToast({ title: '文件已打开', icon: 'success' });
              },
              fail: (err) => {
                uni.hideLoading();
                console.error('openDocument 失败:', err);
                uni.showModal({
                  title: '预览失败',
                  content: '无法直接打开该文件，是否复制下载链接？',
                  confirmText: '复制链接',
                  success: (modalRes) => {
                    if (modalRes.confirm) {
                      uni.setClipboardData({
                        data: finalUrl,
                        success: () => uni.showToast({ title: '链接已复制', icon: 'none' })
                      });
                    }
                  }
                });
              }
            });
          } else {
            uni.hideLoading();
            uni.showToast({ title: '下载失败(码:'+res.statusCode+')', icon: 'none' });
          }
        },
        fail: (err) => {
          uni.hideLoading();
          uni.showToast({ title: '网络下载出错', icon: 'none' });
        }
      });
      // #endif
    },
    
    downloadPrintFile() {
      // 保留旧函数防止报错，逻辑已迁移到 downloadSingleFile
      if (this.parsedFiles.length > 0) {
        this.downloadSingleFile(this.parsedFiles[0]);
      }
    },
    
    
    getStatusIcon(status) {
      const iconMap = {
        unpaid: 'card',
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
        unpaid: '待支付',
        pending: '待接单',
        accepted: '已接单',
        picking: '取货中',
        delivering: '配送中',
        completed: '已完成',
        cancelled: '已取消'
      }
      return statusMap[status] || status
    },
    
    getOrderTypeText(type) {
      // type 已经是经过 mapType 处理后的中文字符串
      return type || '跑腿服务'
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

// 导航栏右侧按钮
.nav-right {
  padding-right: 20rpx;
}

// 订单状态卡片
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

// 通用区块样式
.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin: 40rpx 30rpx 20rpx;
}

// 订单进度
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

// 订单信息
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

// 地址信息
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

// 商品信息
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

// 打印文件信息
.file-section {
  .file-card-list {
    margin: 0 30rpx;
  }
  
  .file-card {
    background-color: #fff;
    border-radius: 16rpx;
    padding: 24rpx 30rpx;
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;
    box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.03);
    
    .file-info-box {
      display: flex;
      align-items: center;
      
      .file-emoji {
        font-size: 32rpx;
        margin-right: 15rpx;
      }
      
      .file-label {
        font-size: 28rpx;
        color: #333;
        font-weight: 500;
      }
    }
    
    .download-btn-small {
      width: 200rpx;
      height: 60rpx;
      line-height: 60rpx;
      background-color: #007aff;
      color: #fff;
      font-size: 24rpx;
      margin: 0;
      border-radius: 30rpx;
      
      &:active {
        opacity: 0.8;
      }
    }
  }
}

.no-file-tip {
  text-align: center;
  color: #999;
  font-size: 24rpx;
  padding: 20rpx;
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

// 备注信息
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

</style>