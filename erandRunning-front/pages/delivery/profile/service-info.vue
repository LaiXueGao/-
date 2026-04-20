<template>
  <view class="service-info-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      background-color="#007aff"
      color="#fff"
      title="服务信息"
    />
    
    <!-- 服务状态卡片 -->
    <view class="status-card" :class="serviceInfo.workStatus">
      <view class="status-header">
        <view class="status-icon">
          <uni-icons 
            :type="statusIcon" 
            :size="40" 
            :color="statusColor"
          ></uni-icons>
        </view>
        <view class="status-text">{{ statusText }}</view>
      </view>
      <view class="status-desc">{{ statusDesc }}</view>
      
      <view class="status-actions" v-if="serviceInfo.workStatus === 'offline'">
        <button class="status-btn online" @click="changeWorkStatus('online')">
          上线工作
        </button>
      </view>
      
      <view class="status-actions" v-else-if="serviceInfo.workStatus === 'online'">
        <button class="status-btn busy" @click="changeWorkStatus('busy')">
          临时忙碌
        </button>
        <button class="status-btn offline" @click="changeWorkStatus('offline')">
          下线休息
        </button>
      </view>
      
      <view class="status-actions" v-else-if="serviceInfo.workStatus === 'busy'">
        <button class="status-btn online" @click="changeWorkStatus('online')">
          恢复接单
        </button>
        <button class="status-btn offline" @click="changeWorkStatus('offline')">
          下线休息
        </button>
      </view>
    </view>
    
    <!-- 服务统计 -->
    <view class="stats-section">
      <view class="stats-title">今日数据</view>
      <view class="stats-grid">
        <view class="stats-item">
          <view class="stats-value">{{ todayStats.completedOrders }}</view>
          <view class="stats-label">完成订单</view>
        </view>
        <view class="stats-item">
          <view class="stats-value">{{ todayStats.workHours }}</view>
          <view class="stats-label">工作时长</view>
        </view>
        <view class="stats-item">
          <view class="stats-value">{{ todayStats.income }}</view>
          <view class="stats-label">今日收入</view>
        </view>
        <view class="stats-item">
          <view class="stats-value">{{ todayStats.distance }}</view>
          <view class="stats-label">配送里程</view>
        </view>
      </view>
    </view>
    
    <!-- 服务区域 -->
    <view class="section-card">
      <view class="section-title">
        <text>服务区域</text>
        <text class="edit-btn" @click="editServiceArea">编辑</text>
      </view>
      <view class="service-area">
        <view class="area-item" v-for="(area, index) in serviceInfo.serviceAreas" :key="index">
          <view class="area-name">{{ area.name }}</view>
          <view class="area-status" :class="{ active: area.isActive }">
            {{ area.isActive ? '启用' : '禁用' }}
          </view>
        </view>
      </view>
    </view>
    
    <!-- 服务类型 -->
    <view class="section-card">
      <view class="section-title">
        <text>服务类型</text>
        <text class="edit-btn" @click="editServiceType">编辑</text>
      </view>
      <view class="service-type">
        <view class="type-item" v-for="(type, index) in serviceInfo.serviceTypes" :key="index">
          <view class="type-info">
            <image class="type-icon" :src="type.icon" mode="aspectFit"></image>
            <view class="type-name">{{ type.name }}</view>
          </view>
          <view class="type-status" :class="{ active: type.isActive }">
            {{ type.isActive ? '启用' : '禁用' }}
          </view>
        </view>
      </view>
    </view>
    
    <!-- 工作时间 -->
    <view class="section-card">
      <view class="section-title">
        <text>工作时间</text>
        <text class="edit-btn" @click="editWorkTime">编辑</text>
      </view>
      <view class="work-time">
        <view class="time-item" v-for="(time, index) in serviceInfo.workTimes" :key="index">
          <view class="time-day">{{ time.day }}</view>
          <view class="time-period">
            {{ time.startTime }} - {{ time.endTime }}
          </view>
          <view class="time-status" :class="{ active: time.isActive }">
            {{ time.isActive ? '启用' : '禁用' }}
          </view>
        </view>
      </view>
    </view>
    
    <!-- 配送工具 -->
    <view class="section-card">
      <view class="section-title">
        <text>配送工具</text>
        <text class="edit-btn" @click="editDeliveryTool">编辑</text>
      </view>
      <view class="delivery-tool">
        <view class="tool-item" v-for="(tool, index) in serviceInfo.deliveryTools" :key="index">
          <view class="tool-info">
            <image class="tool-icon" :src="tool.icon" mode="aspectFit"></image>
            <view class="tool-name">{{ tool.name }}</view>
          </view>
          <view class="tool-status" :class="{ active: tool.isActive, default: tool.isDefault }">
            {{ tool.isDefault ? '默认' : (tool.isActive ? '启用' : '禁用') }}
          </view>
        </view>
      </view>
    </view>
    
    <!-- 服务评分 -->
    <view class="section-card">
      <view class="section-title">服务评分</view>
      <view class="rating-section">
        <view class="rating-overview">
          <view class="rating-score">{{ serviceInfo.rating }}</view>
          <view class="rating-stars">
            <uni-icons 
              v-for="i in 5" 
              :key="i" 
              :type="i <= Math.floor(serviceInfo.rating) ? 'star-filled' : 'star'"
              size="20"
              :color="i <= Math.floor(serviceInfo.rating) ? '#ffcc00' : '#ddd'"
            ></uni-icons>
          </view>
          <view class="rating-count">{{ serviceInfo.ratingCount }}条评价</view>
        </view>
        
        <view class="rating-details">
          <view class="rating-item" v-for="(item, index) in serviceInfo.ratingDetails" :key="index">
            <view class="rating-label">{{ item.label }}</view>
            <view class="rating-bar">
              <view class="rating-progress" :style="{ width: item.percentage + '%' }"></view>
            </view>
            <view class="rating-value">{{ item.percentage }}%</view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 服务记录 -->
    <view class="section-card">
      <view class="section-title">
        <text>服务记录</text>
        <text class="more-btn" @click="viewServiceRecord">查看全部</text>
      </view>
      <view class="service-record">
        <view class="record-item" v-for="(record, index) in serviceInfo.recentRecords" :key="index">
          <view class="record-info">
            <view class="record-type">{{ record.type }}</view>
            <view class="record-time">{{ record.time }}</view>
          </view>
          <view class="record-desc">{{ record.description }}</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      serviceInfo: {
        workStatus: 'online', // online, offline, busy
        rating: 4.8,
        ratingCount: 1256,
        serviceAreas: [
          { name: '朝阳区', isActive: true },
          { name: '海淀区', isActive: true },
          { name: '东城区', isActive: false },
          { name: '西城区', isActive: false }
        ],
        serviceTypes: [
          { name: '外卖配送', icon: '/static/icons/food.png', isActive: true },
          { name: '文件配送', icon: '/static/icons/document.png', isActive: true },
          { name: '生鲜配送', icon: '/static/icons/fresh.png', isActive: false },
          { name: '医药配送', icon: '/static/icons/medicine.png', isActive: false }
        ],
        workTimes: [
          { day: '周一至周五', startTime: '08:00', endTime: '22:00', isActive: true },
          { day: '周六', startTime: '09:00', endTime: '22:00', isActive: true },
          { day: '周日', startTime: '09:00', endTime: '20:00', isActive: true }
        ],
        deliveryTools: [
          { name: '电动车', icon: '/static/icons/e-bike.png', isActive: true, isDefault: true },
          { name: '摩托车', icon: '/static/icons/motorcycle.png', isActive: true, isDefault: false },
          { name: '汽车', icon: '/static/icons/car.png', isActive: false, isDefault: false }
        ],
        ratingDetails: [
          { label: '5星', percentage: 75 },
          { label: '4星', percentage: 15 },
          { label: '3星', percentage: 7 },
          { label: '2星', percentage: 2 },
          { label: '1星', percentage: 1 }
        ],
        recentRecords: [
          { type: '接单', time: '10:25', description: '完成外卖订单配送' },
          { type: '取货', time: '09:30', description: '成功取货，开始配送' },
          { type: '上线', time: '08:00', description: '开始工作，上线接单' }
        ]
      },
      todayStats: {
        completedOrders: 15,
        workHours: '6.5h',
        income: '¥128.5',
        distance: '45.2km'
      }
    }
  },
  computed: {
    // 状态图标
    statusIcon() {
      const iconMap = {
        online: 'checkmarkempty',
        offline: 'closeempty',
        busy: 'clock'
      }
      return iconMap[this.serviceInfo.workStatus] || 'help'
    },
    
    // 状态颜色
    statusColor() {
      const colorMap = {
        online: '#34c759',
        offline: '#8e8e93',
        busy: '#ff9500'
      }
      return colorMap[this.serviceInfo.workStatus] || '#8e8e93'
    },
    
    // 状态文本
    statusText() {
      const textMap = {
        online: '在线接单',
        offline: '离线休息',
        busy: '临时忙碌'
      }
      return textMap[this.serviceInfo.workStatus] || '未知状态'
    },
    
    // 状态描述
    statusDesc() {
      const descMap = {
        online: '您正在接单中，系统会自动为您分配订单',
        offline: '您当前处于离线状态，不会收到订单推送',
        busy: '您当前处于忙碌状态，暂时不会接收新订单'
      }
      return descMap[this.serviceInfo.workStatus] || ''
    }
  },
  onLoad() {
    this.loadServiceInfo()
    this.loadTodayStats()
  },
  onShow() {
    // 页面显示时刷新数据
    this.loadServiceInfo()
    this.loadTodayStats()
  },
  methods: {
    // 加载服务信息
    loadServiceInfo() {
      // 实际项目中应该调用API获取服务信息
      // 这里使用模拟数据
    },
    
    // 加载今日统计数据
    loadTodayStats() {
      // 实际项目中应该调用API获取今日统计数据
      // 这里使用模拟数据
    },
    
    // 更改工作状态
    changeWorkStatus(status) {
      uni.showModal({
        title: '提示',
        content: `确定要切换到${status === 'online' ? '在线接单' : (status === 'offline' ? '离线休息' : '临时忙碌')}状态吗？`,
        success: (res) => {
          if (res.confirm) {
            // 实际项目中应该调用API更新状态
            this.serviceInfo.workStatus = status
            
            uni.showToast({
              title: '状态更新成功',
              icon: 'success'
            })
          }
        }
      })
    },
    
    // 编辑服务区域
    editServiceArea() {
      uni.navigateTo({
        url: '/pages/delivery/profile/service-area-edit'
      })
    },
    
    // 编辑服务类型
    editServiceType() {
      uni.navigateTo({
        url: '/pages/delivery/profile/service-type-edit'
      })
    },
    
    // 编辑工作时间
    editWorkTime() {
      uni.navigateTo({
        url: '/pages/delivery/profile/work-time-edit'
      })
    },
    
    // 编辑配送工具
    editDeliveryTool() {
      uni.navigateTo({
        url: '/pages/delivery/profile/delivery-tool-edit'
      })
    },
    
    // 查看服务记录
    viewServiceRecord() {
      uni.navigateTo({
        url: '/pages/delivery/profile/service-record'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.service-info-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 30rpx;
}

// 服务状态卡片
.status-card {
  margin: 20rpx;
  padding: 40rpx 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .status-header {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
    
    .status-icon {
      margin-right: 15rpx;
    }
    
    .status-text {
      font-size: 36rpx;
      font-weight: bold;
    }
  }
  
  .status-desc {
    font-size: 26rpx;
    color: #666;
    margin-bottom: 30rpx;
  }
  
  .status-actions {
    display: flex;
    justify-content: space-between;
    
    .status-btn {
      flex: 1;
      height: 70rpx;
      line-height: 70rpx;
      text-align: center;
      border-radius: 35rpx;
      font-size: 28rpx;
      color: #fff;
      margin: 0 10rpx;
      
      &.online {
        background-color: #34c759;
      }
      
      &.offline {
        background-color: #8e8e93;
      }
      
      &.busy {
        background-color: #ff9500;
      }
    }
  }
  
  &.online {
    border-left: 8rpx solid #34c759;
  }
  
  &.offline {
    border-left: 8rpx solid #8e8e93;
  }
  
  &.busy {
    border-left: 8rpx solid #ff9500;
  }
}

// 服务统计
.stats-section {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .stats-title {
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
  
  .stats-grid {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    
    .stats-item {
      width: 48%;
      padding: 25rpx 0;
      text-align: center;
      border-radius: 12rpx;
      background-color: #f8f8f8;
      margin-bottom: 20rpx;
      
      .stats-value {
        font-size: 36rpx;
        font-weight: bold;
        color: #007aff;
        margin-bottom: 10rpx;
      }
      
      .stats-label {
        font-size: 24rpx;
        color: #666;
      }
    }
  }
}

// 通用卡片样式
.section-card {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .section-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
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
    
    .edit-btn, .more-btn {
      font-size: 26rpx;
      color: #007aff;
      font-weight: normal;
      padding-right: 20rpx;
    }
  }
}

// 服务区域
.service-area {
  .area-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .area-name {
      font-size: 28rpx;
      color: #333;
    }
    
    .area-status {
      font-size: 26rpx;
      color: #999;
      padding: 6rpx 15rpx;
      border-radius: 30rpx;
      background-color: #f0f0f0;
      
      &.active {
        color: #34c759;
        background-color: rgba(52, 199, 89, 0.1);
      }
    }
  }
}

// 服务类型
.service-type {
  .type-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .type-info {
      display: flex;
      align-items: center;
      
      .type-icon {
        width: 40rpx;
        height: 40rpx;
        margin-right: 20rpx;
      }
      
      .type-name {
        font-size: 28rpx;
        color: #333;
      }
    }
    
    .type-status {
      font-size: 26rpx;
      color: #999;
      padding: 6rpx 15rpx;
      border-radius: 30rpx;
      background-color: #f0f0f0;
      
      &.active {
        color: #34c759;
        background-color: rgba(52, 199, 89, 0.1);
      }
      
      &.default {
        color: #007aff;
        background-color: rgba(0, 122, 255, 0.1);
      }
    }
  }
}

// 工作时间
.work-time {
  .time-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .time-day {
      font-size: 28rpx;
      color: #333;
      width: 150rpx;
    }
    
    .time-period {
      font-size: 26rpx;
      color: #666;
      flex: 1;
      text-align: center;
    }
    
    .time-status {
      font-size: 26rpx;
      color: #999;
      padding: 6rpx 15rpx;
      border-radius: 30rpx;
      background-color: #f0f0f0;
      
      &.active {
        color: #34c759;
        background-color: rgba(52, 199, 89, 0.1);
      }
    }
  }
}

// 配送工具
.delivery-tool {
  .tool-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .tool-info {
      display: flex;
      align-items: center;
      
      .tool-icon {
        width: 40rpx;
        height: 40rpx;
        margin-right: 20rpx;
      }
      
      .tool-name {
        font-size: 28rpx;
        color: #333;
      }
    }
    
    .tool-status {
      font-size: 26rpx;
      color: #999;
      padding: 6rpx 15rpx;
      border-radius: 30rpx;
      background-color: #f0f0f0;
      
      &.active {
        color: #34c759;
        background-color: rgba(52, 199, 89, 0.1);
      }
      
      &.default {
        color: #007aff;
        background-color: rgba(0, 122, 255, 0.1);
      }
    }
  }
}

// 服务评分
.rating-section {
  .rating-overview {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 30rpx;
    
    .rating-score {
      font-size: 60rpx;
      font-weight: bold;
      color: #ffcc00;
      margin-bottom: 10rpx;
    }
    
    .rating-stars {
      display: flex;
      margin-bottom: 10rpx;
    }
    
    .rating-count {
      font-size: 24rpx;
      color: #999;
    }
  }
  
  .rating-details {
    .rating-item {
      display: flex;
      align-items: center;
      margin-bottom: 15rpx;
      
      .rating-label {
        width: 60rpx;
        font-size: 24rpx;
        color: #666;
      }
      
      .rating-bar {
        flex: 1;
        height: 12rpx;
        background-color: #f0f0f0;
        border-radius: 6rpx;
        margin: 0 20rpx;
        overflow: hidden;
        
        .rating-progress {
          height: 100%;
          background-color: #ffcc00;
          border-radius: 6rpx;
        }
      }
      
      .rating-value {
        width: 80rpx;
        font-size: 24rpx;
        color: #666;
        text-align: right;
      }
    }
  }
}

// 服务记录
.service-record {
  .record-item {
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .record-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10rpx;
      
      .record-type {
        font-size: 28rpx;
        color: #333;
        font-weight: bold;
      }
      
      .record-time {
        font-size: 24rpx;
        color: #999;
      }
    }
    
    .record-desc {
      font-size: 26rpx;
      color: #666;
    }
  }
}
</style>