<template>
  <view class="map-container">
    <!-- 顶部导航栏 -->
    <view class="nav-header">
      <view class="nav-left" @click="goBack">
        <uni-icons type="left" size="24" color="#fff"></uni-icons>
      </view>
      <view class="nav-center">
        <view class="nav-title">{{ navigationTitle }}</view>
        <view class="nav-subtitle" v-if="orderInfo">{{ orderInfo.orderNo }}</view>
      </view>
      <view class="nav-right" @click="showMoreOptions">
        <uni-icons type="more-filled" size="24" color="#fff"></uni-icons>
      </view>
    </view>
    
    <!-- 地图区域 -->
    <view class="map-section">
      <map
        id="deliveryMap"
        class="delivery-map"
        :latitude="mapCenter.latitude"
        :longitude="mapCenter.longitude"
        :scale="mapScale"
        :markers="mapMarkers"
        :polyline="mapPolyline"
        :show-location="true"
        @markertap="onMarkerTap"
        @regionchange="onRegionChange"
      ></map>
      
      <!-- 地图控制按钮 -->
      <view class="map-controls">
        <view class="control-btn" @click="centerToCurrentLocation">
          <uni-icons type="location" size="20" color="#007aff"></uni-icons>
        </view>
        <view class="control-btn" @click="zoomIn">
          <uni-icons type="plus" size="20" color="#007aff"></uni-icons>
        </view>
        <view class="control-btn" @click="zoomOut">
          <uni-icons type="minus" size="20" color="#007aff"></uni-icons>
        </view>
      </view>
      
      <!-- 导航信息卡片 -->
      <view class="navigation-info" v-if="navigationInfo">
        <view class="nav-info-header">
          <view class="nav-info-title">导航信息</view>
          <view class="nav-info-close" @click="closeNavigationInfo">
            <uni-icons type="close" size="16" color="#999"></uni-icons>
          </view>
        </view>
        <view class="nav-info-content">
          <view class="nav-info-item">
            <view class="nav-info-label">剩余距离</view>
            <view class="nav-info-value">{{ navigationInfo.distance }}</view>
          </view>
          <view class="nav-info-item">
            <view class="nav-info-label">预计时间</view>
            <view class="nav-info-value">{{ navigationInfo.duration }}</view>
          </view>
          <view class="nav-info-item">
            <view class="nav-info-label">当前路段</view>
            <view class="nav-info-value">{{ navigationInfo.currentRoad }}</view>
          </view>
          <view class="nav-info-item">
            <view class="nav-info-label">下个路口</view>
            <view class="nav-info-value">{{ navigationInfo.nextTurn }}</view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 底部信息栏 -->
    <view class="bottom-info">
      <!-- 当前位置信息 -->
      <view class="current-location">
        <view class="location-icon">
          <uni-icons type="location" size="20" color="#007aff"></uni-icons>
        </view>
        <view class="location-text">
          <view class="location-address">{{ currentLocation.address || '正在获取位置...' }}</view>
          <view class="location-time">{{ formatTime(currentLocation.updateTime) }}</view>
        </view>
      </view>
      
      <!-- 目的地信息 -->
      <view class="destination-info">
        <view class="destination-header">
          <view class="destination-icon">
            <uni-icons type="flag" size="20" color="#ff3b30"></uni-icons>
          </view>
          <view class="destination-text">
            <view class="destination-name">{{ destinationInfo.name }}</view>
            <view class="destination-address">{{ destinationInfo.address }}</view>
          </view>
        </view>
        <view class="destination-contact" v-if="destinationInfo.phone">
          <view class="contact-btn" @click="callPhone(destinationInfo.phone)">
            <uni-icons type="phone" size="16" color="#fff"></uni-icons>
            <text>联系</text>
          </view>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="action-buttons">
        <view class="action-btn secondary" @click="switchNavigationType">
          <uni-icons type="loop" size="18" color="#007aff"></uni-icons>
          <text>切换导航</text>
        </view>
        <view class="action-btn primary" @click="confirmArrival" v-if="navigationType === 'pickup'">
          <uni-icons type="checkmarkempty" size="18" color="#fff"></uni-icons>
          <text>确认到达</text>
        </view>
        <view class="action-btn primary" @click="confirmDelivery" v-else>
          <uni-icons type="checkmarkempty" size="18" color="#fff"></uni-icons>
          <text>确认送达</text>
        </view>
      </view>
    </view>
    
    <!-- 更多选项弹窗 -->
    <uni-popup ref="morePopup" type="bottom">
      <view class="more-popup">
        <view class="popup-header">
          <view class="popup-title">更多选项</view>
          <uni-icons type="close" size="20" @click="closeMorePopup"></uni-icons>
        </view>
        <view class="popup-content">
          <view class="action-list">
            <view class="action-item" @click="viewOrderDetail">
              <uni-icons type="list" size="20" color="#333"></uni-icons>
              <text>查看订单详情</text>
            </view>
            <view class="action-item" @click="reportIssue">
              <uni-icons type="flag" size="20" color="#333"></uni-icons>
              <text>上报问题</text>
            </view>
            <view class="action-item" @click="contactSupport">
              <uni-icons type="help" size="20" color="#333"></uni-icons>
              <text>联系客服</text>
            </view>
            <view class="action-item" @click="cancelNavigation">
              <uni-icons type="close" size="20" color="#333"></uni-icons>
              <text>取消导航</text>
            </view>
          </view>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      orderId: null,
      navigationType: 'pickup', // pickup取货, delivery配送
      orderInfo: null,
      mapCenter: {
        latitude: 39.908823,
        longitude: 116.397470
      },
      mapScale: 16,
      mapMarkers: [],
      mapPolyline: [],
      navigationInfo: {
        distance: '2.5公里',
        duration: '约8分钟',
        currentRoad: '建国路',
        nextTurn: '前方200米右转进入朝阳路'
      },
      currentLocation: {
        latitude: 39.908823,
        longitude: 116.397470,
        address: '北京市朝阳区建国路88号',
        updateTime: new Date()
      },
      destinationInfo: {
        name: '张先生',
        address: '北京市朝阳区建国路88号SOHO现代城A座1205室',
        phone: '138****5678',
        latitude: 39.908823,
        longitude: 116.397470
      },
      locationTimer: null,
      navigationTimer: null
    }
  },
  computed: {
    navigationTitle() {
      return this.navigationType === 'pickup' ? '取货导航' : '配送导航'
    }
  },
  onLoad(options) {
    if (options.id) {
      this.orderId = options.id
    }
    if (options.type) {
      this.navigationType = options.type
    }
    this.loadOrderInfo()
    this.initMap()
    this.startLocationTracking()
    this.startNavigation()
  },
  onUnload() {
    this.clearTimers()
  },
  methods: {
    // 加载订单信息
    loadOrderInfo() {
      // 实际项目中应该调用API获取订单信息
      this.orderInfo = {
        id: 1,
        orderNo: 'E202306200001',
        status: 'picking'
      }
      
      // 根据导航类型设置目的地信息
      if (this.navigationType === 'pickup') {
        this.destinationInfo = {
          name: '张先生',
          address: '北京市朝阳区建国路88号SOHO现代城A座1205室',
          phone: '138****5678',
          latitude: 39.908823,
          longitude: 116.397470
        }
      } else {
        this.destinationInfo = {
          name: '李女士',
          address: '北京市海淀区中关村大街1号鼎好大厦B座1808室',
          phone: '139****1234',
          latitude: 39.984239,
          longitude: 116.307490
        }
      }
    },
    
    // 初始化地图
    initMap() {
      // 获取当前位置
      this.getCurrentLocation()
      
      // 设置地图标记
      this.updateMapMarkers()
      
      // 绘制路线
      this.drawRoute()
    },
    
    // 获取当前位置
    getCurrentLocation() {
      // 实际项目中应该调用定位API获取当前位置
      uni.getLocation({
        type: 'gcj02',
        success: (res) => {
          this.currentLocation.latitude = res.latitude
          this.currentLocation.longitude = res.longitude
          this.currentLocation.updateTime = new Date()
          
          // 更新地图中心点
          this.mapCenter = {
            latitude: res.latitude,
            longitude: res.longitude
          }
          
          // 逆地理编码获取地址
          this.reverseGeocode(res.latitude, res.longitude)
        },
        fail: () => {
          uni.showToast({
            title: '获取位置失败',
            icon: 'none'
          })
        }
      })
    },
    
    // 逆地理编码
    reverseGeocode(latitude, longitude) {
      // 实际项目中应该调用地图API进行逆地理编码
      this.currentLocation.address = '北京市朝阳区建国路88号'
    },
    
    // 更新地图标记
    updateMapMarkers() {
      this.mapMarkers = [
        {
          id: 1,
          latitude: this.currentLocation.latitude,
          longitude: this.currentLocation.longitude,
          iconPath: '/static/images/marker/current-location.png',
          width: 30,
          height: 30,
          callout: {
            content: '我的位置',
            color: '#333',
            fontSize: 12,
            borderRadius: 5,
            bgColor: '#fff',
            padding: 5
          }
        },
        {
          id: 2,
          latitude: this.destinationInfo.latitude,
          longitude: this.destinationInfo.longitude,
          iconPath: this.navigationType === 'pickup' 
            ? '/static/images/marker/pickup-location.png' 
            : '/static/images/marker/delivery-location.png',
          width: 30,
          height: 30,
          callout: {
            content: this.navigationType === 'pickup' ? '取货点' : '配送点',
            color: '#333',
            fontSize: 12,
            borderRadius: 5,
            bgColor: '#fff',
            padding: 5
          }
        }
      ]
    },
    
    // 绘制路线
    drawRoute() {
      // 实际项目中应该调用地图API获取路线规划
      const points = [
        {
          latitude: this.currentLocation.latitude,
          longitude: this.currentLocation.longitude
        },
        {
          latitude: (this.currentLocation.latitude + this.destinationInfo.latitude) / 2,
          longitude: (this.currentLocation.longitude + this.destinationInfo.longitude) / 2
        },
        {
          latitude: this.destinationInfo.latitude,
          longitude: this.destinationInfo.longitude
        }
      ]
      
      this.mapPolyline = [
        {
          points: points,
          color: '#007aff',
          width: 6,
          arrowLine: true
        }
      ]
    },
    
    // 开始位置跟踪
    startLocationTracking() {
      this.locationTimer = setInterval(() => {
        this.getCurrentLocation()
        this.updateMapMarkers()
        this.drawRoute()
      }, 5000) // 每5秒更新一次位置
    },
    
    // 开始导航
    startNavigation() {
      this.navigationTimer = setInterval(() => {
        // 更新导航信息
        this.updateNavigationInfo()
      }, 3000) // 每3秒更新一次导航信息
    },
    
    // 更新导航信息
    updateNavigationInfo() {
      // 实际项目中应该调用导航API获取最新导航信息
      // 这里使用模拟数据
      const distances = ['2.5公里', '2.2公里', '1.8公里', '1.5公里', '1.2公里', '0.8公里', '0.5公里', '0.2公里', '0.1公里', '已到达']
      const durations = ['约8分钟', '约7分钟', '约6分钟', '约5分钟', '约4分钟', '约3分钟', '约2分钟', '约1分钟', '约30秒', '已到达']
      const roads = ['建国路', '朝阳路', '东三环', '北三环', '中关村大街']
      const turns = ['前方200米右转进入朝阳路', '直行500米', '前方300米左转进入东三环', '直行1公里', '前方500米右转进入北三环']
      
      const randomIndex = Math.floor(Math.random() * 10)
      
      if (randomIndex < 9) {
        this.navigationInfo = {
          distance: distances[randomIndex],
          duration: durations[randomIndex],
          currentRoad: roads[Math.floor(Math.random() * roads.length)],
          nextTurn: turns[Math.floor(Math.random() * turns.length)]
        }
      } else {
        this.navigationInfo = {
          distance: '已到达',
          duration: '已到达',
          currentRoad: '已到达目的地',
          nextTurn: '导航结束'
        }
      }
    },
    
    // 清除定时器
    clearTimers() {
      if (this.locationTimer) {
        clearInterval(this.locationTimer)
        this.locationTimer = null
      }
      if (this.navigationTimer) {
        clearInterval(this.navigationTimer)
        this.navigationTimer = null
      }
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 显示更多选项
    showMoreOptions() {
      this.$refs.morePopup.open()
    },
    
    // 关闭更多选项弹窗
    closeMorePopup() {
      this.$refs.morePopup.close()
    },
    
    // 关闭导航信息
    closeNavigationInfo() {
      this.navigationInfo = null
    },
    
    // 定位到当前位置
    centerToCurrentLocation() {
      this.mapCenter = {
        latitude: this.currentLocation.latitude,
        longitude: this.currentLocation.longitude
      }
    },
    
    // 放大地图
    zoomIn() {
      if (this.mapScale < 20) {
        this.mapScale += 1
      }
    },
    
    // 缩小地图
    zoomOut() {
      if (this.mapScale > 3) {
        this.mapScale -= 1
      }
    },
    
    // 地图标记点击事件
    onMarkerTap(e) {
      const markerId = e.detail.markerId
      // 实际项目中可以根据标记ID执行相应操作
    },
    
    // 地图区域变化事件
    onRegionChange(e) {
      // 实际项目中可以根据地图区域变化执行相应操作
    },
    
    // 切换导航类型
    switchNavigationType() {
      // 切换取货/配送导航
      if (this.navigationType === 'pickup') {
        this.navigationType = 'delivery'
        uni.showToast({
          title: '已切换为配送导航',
          icon: 'none'
        })
      } else {
        this.navigationType = 'pickup'
        uni.showToast({
          title: '已切换为取货导航',
          icon: 'none'
        })
      }
      
      // 重新加载目的地信息
      this.loadOrderInfo()
      this.initMap()
    },
    
    // 确认到达
    confirmArrival() {
      uni.showModal({
        title: '确认到达',
        content: '确定已到达取货点吗？',
        success: (res) => {
          if (res.confirm) {
            // 实际项目中应该调用API更新订单状态
            uni.showToast({
              title: '已确认到达',
              icon: 'success'
            })
            
            // 跳转到取货确认页面
            uni.navigateTo({
              url: `/pages/delivery/orders/pickup-confirm?id=${this.orderId}`
            })
          }
        }
      })
    },
    
    // 确认送达
    confirmDelivery() {
      uni.showModal({
        title: '确认送达',
        content: '确定已将商品送达给收件人吗？',
        success: (res) => {
          if (res.confirm) {
            // 实际项目中应该调用API更新订单状态
            uni.showToast({
              title: '已确认送达',
              icon: 'success'
            })
            
            // 跳转到配送确认页面
            uni.navigateTo({
              url: `/pages/delivery/orders/delivery-confirm?id=${this.orderId}`
            })
          }
        }
      })
    },
    
    // 查看订单详情
    viewOrderDetail() {
      uni.navigateTo({
        url: `/pages/delivery/orders/detail?id=${this.orderId}`
      })
      this.closeMorePopup()
    },
    
    // 上报问题
    reportIssue() {
      uni.navigateTo({
        url: `/pages/delivery/orders/report-issue?orderId=${this.orderId}`
      })
      this.closeMorePopup()
    },
    
    // 联系客服
    contactSupport() {
      // 实际项目中应该调用客服API
      uni.showToast({
        title: '正在联系客服',
        icon: 'none'
      })
      this.closeMorePopup()
    },
    
    // 取消导航
    cancelNavigation() {
      uni.showModal({
        title: '取消导航',
        content: '确定要取消当前导航吗？',
        success: (res) => {
          if (res.confirm) {
            this.clearTimers()
            uni.navigateBack()
          }
        }
      })
      this.closeMorePopup()
    },
    
    // 拨打电话
    callPhone(phone) {
      uni.makePhoneCall({
        phoneNumber: phone
      })
    },
    
    // 格式化时间
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      const hours = date.getHours().toString().padStart(2, '0')
      const minutes = date.getMinutes().toString().padStart(2, '0')
      return `${hours}:${minutes}`
    }
  }
}
</script>

<style lang="scss" scoped>
.map-container {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

// 顶部导航栏
.nav-header {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 44rpx 30rpx 20rpx;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0.7), rgba(0, 0, 0, 0));
  
  .nav-left, .nav-right {
    width: 60rpx;
    height: 60rpx;
    display: flex;
    justify-content: center;
    align-items: center;
    background-color: rgba(255, 255, 255, 0.2);
    border-radius: 50%;
  }
  
  .nav-center {
    flex: 1;
    text-align: center;
    
    .nav-title {
      font-size: 32rpx;
      color: #fff;
      font-weight: bold;
      margin-bottom: 5rpx;
    }
    
    .nav-subtitle {
      font-size: 24rpx;
      color: rgba(255, 255, 255, 0.8);
    }
  }
}

// 地图区域
.map-section {
  position: relative;
  width: 100%;
  height: 100%;
  
  .delivery-map {
    width: 100%;
    height: 100%;
  }
  
  // 地图控制按钮
  .map-controls {
    position: absolute;
    right: 30rpx;
    top: 200rpx;
    display: flex;
    flex-direction: column;
    
    .control-btn {
      width: 80rpx;
      height: 80rpx;
      background-color: #fff;
      border-radius: 50%;
      display: flex;
      justify-content: center;
      align-items: center;
      margin-bottom: 20rpx;
      box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
    }
  }
  
  // 导航信息卡片
  .navigation-info {
    position: absolute;
    left: 30rpx;
    top: 200rpx;
    width: 400rpx;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
    
    .nav-info-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20rpx;
      
      .nav-info-title {
        font-size: 28rpx;
        font-weight: bold;
        color: #333;
      }
      
      .nav-info-close {
        width: 40rpx;
        height: 40rpx;
        display: flex;
        justify-content: center;
        align-items: center;
      }
    }
    
    .nav-info-content {
      .nav-info-item {
        display: flex;
        margin-bottom: 15rpx;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .nav-info-label {
          font-size: 24rpx;
          color: #666;
          width: 120rpx;
          flex-shrink: 0;
        }
        
        .nav-info-value {
          font-size: 24rpx;
          color: #333;
          flex: 1;
        }
      }
    }
  }
}

// 底部信息栏
.bottom-info {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  border-radius: 30rpx 30rpx 0 0;
  padding: 30rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  
  // 当前位置信息
  .current-location {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
    padding-bottom: 20rpx;
    border-bottom: 1rpx solid #f0f0f0;
    
    .location-icon {
      width: 50rpx;
      height: 50rpx;
      background-color: #e8f4fd;
      border-radius: 50%;
      display: flex;
      justify-content: center;
      align-items: center;
      margin-right: 20rpx;
    }
    
    .location-text {
      flex: 1;
      
      .location-address {
        font-size: 28rpx;
        color: #333;
        margin-bottom: 5rpx;
      }
      
      .location-time {
        font-size: 24rpx;
        color: #999;
      }
    }
  }
  
  // 目的地信息
  .destination-info {
    margin-bottom: 30rpx;
    
    .destination-header {
      display: flex;
      align-items: flex-start;
      margin-bottom: 15rpx;
      
      .destination-icon {
        width: 50rpx;
        height: 50rpx;
        background-color: #ffe8e8;
        border-radius: 50%;
        display: flex;
        justify-content: center;
        align-items: center;
        margin-right: 20rpx;
        margin-top: 5rpx;
      }
      
      .destination-text {
        flex: 1;
        
        .destination-name {
          font-size: 28rpx;
          color: #333;
          font-weight: bold;
          margin-bottom: 5rpx;
        }
        
        .destination-address {
          font-size: 24rpx;
          color: #666;
          line-height: 1.4;
        }
      }
    }
    
    .destination-contact {
      display: flex;
      justify-content: flex-end;
      
      .contact-btn {
        display: flex;
        align-items: center;
        padding: 10rpx 20rpx;
        background-color: #007aff;
        border-radius: 30rpx;
        
        text {
          color: #fff;
          font-size: 24rpx;
          margin-left: 8rpx;
        }
      }
    }
  }
  
  // 操作按钮
  .action-buttons {
    display: flex;
    
    .action-btn {
      flex: 1;
      height: 80rpx;
      border-radius: 40rpx;
      display: flex;
      justify-content: center;
      align-items: center;
      font-size: 28rpx;
      
      &.secondary {
        background-color: #f5f5f5;
        color: #007aff;
        margin-right: 20rpx;
        
        text {
          margin-left: 8rpx;
        }
      }
      
      &.primary {
        background-color: #007aff;
        color: #fff;
        
        text {
          margin-left: 8rpx;
        }
      }
    }
  }
}

// 更多选项弹窗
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
</style>