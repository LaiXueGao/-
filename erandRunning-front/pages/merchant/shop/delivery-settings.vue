<template>
  <view class="delivery-settings">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="配送设置"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <!-- 配送模式选择 -->
    <view class="delivery-mode">
      <view class="section-title">配送模式</view>
      <view class="mode-options">
        <view class="mode-item" :class="{ active: deliveryMode === 'platform' }" @click="selectDeliveryMode('platform')">
          <view class="mode-icon platform-icon"></view>
          <view class="mode-info">
            <text class="mode-name">平台配送</text>
            <text class="mode-desc">由平台配送员接单配送</text>
          </view>
          <view class="mode-radio" :class="{ checked: deliveryMode === 'platform' }"></view>
        </view>
        <view class="mode-item" :class="{ active: deliveryMode === 'self' }" @click="selectDeliveryMode('self')">
          <view class="mode-icon self-icon"></view>
          <view class="mode-info">
            <text class="mode-name">商家自配送</text>
            <text class="mode-desc">由商家自行安排配送</text>
          </view>
          <view class="mode-radio" :class="{ checked: deliveryMode === 'self' }"></view>
        </view>
        <view class="mode-item" :class="{ active: deliveryMode === 'both' }" @click="selectDeliveryMode('both')">
          <view class="mode-icon both-icon"></view>
          <view class="mode-info">
            <text class="mode-name">混合配送</text>
            <text class="mode-desc">平台配送与商家自配送结合</text>
          </view>
          <view class="mode-radio" :class="{ checked: deliveryMode === 'both' }"></view>
        </view>
      </view>
    </view>
    
    <!-- 配送范围设置 -->
    <view class="delivery-range">
      <view class="section-title">配送范围</view>
      <view class="range-settings">
        <view class="setting-item">
          <text class="setting-label">配送距离</text>
          <view class="setting-value">
            <slider 
              :value="deliveryDistance" 
              min="1" 
              max="10" 
              step="0.5" 
              @change="onDistanceChange"
              activeColor="#FF9900"
            />
            <text class="distance-text">{{ deliveryDistance }}公里</text>
          </view>
        </view>
        <view class="setting-item">
          <text class="setting-label">起送金额</text>
          <view class="setting-value">
            <input 
              type="digit" 
              v-model="minOrderAmount" 
              placeholder="请输入起送金额" 
              class="amount-input"
            />
            <text class="unit">元</text>
          </view>
        </view>
        <view class="setting-item">
          <text class="setting-label">配送费</text>
          <view class="setting-value">
            <input 
              type="digit" 
              v-model="deliveryFee" 
              placeholder="请输入配送费" 
              class="amount-input"
            />
            <text class="unit">元</text>
          </view>
        </view>
        <view class="setting-item">
          <text class="setting-label">满额免配送费</text>
          <view class="setting-value">
            <switch 
              :checked="freeDeliveryEnabled" 
              @change="onFreeDeliveryChange"
              color="#FF9900"
            />
          </view>
        </view>
        <view class="setting-item" v-if="freeDeliveryEnabled">
          <text class="setting-label">满多少免配送费</text>
          <view class="setting-value">
            <input 
              type="digit" 
              v-model="freeDeliveryAmount" 
              placeholder="请输入金额" 
              class="amount-input"
            />
            <text class="unit">元</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 配送时间设置 -->
    <view class="delivery-time">
      <view class="section-title">配送时间</view>
      <view class="time-settings">
        <view class="setting-item">
          <text class="setting-label">预计送达时间</text>
          <view class="setting-value">
            <picker 
              mode="selector" 
              :range="deliveryTimeOptions" 
              @change="onDeliveryTimeChange"
            >
              <view class="picker-text">{{ deliveryTime || '请选择' }}</view>
            </picker>
          </view>
        </view>
        <view class="setting-item">
          <text class="setting-label">高峰期延长</text>
          <view class="setting-value">
            <switch 
              :checked="peakTimeEnabled" 
              @change="onPeakTimeChange"
              color="#FF9900"
            />
          </view>
        </view>
        <view class="setting-item" v-if="peakTimeEnabled">
          <text class="setting-label">高峰期时段</text>
          <view class="setting-value">
            <text class="time-range">{{ peakTimeRange }}</text>
            <text class="edit-btn" @click="editPeakTime">编辑</text>
          </view>
        </view>
        <view class="setting-item" v-if="peakTimeEnabled">
          <text class="setting-label">高峰期延长</text>
          <view class="setting-value">
            <picker 
              mode="selector" 
              :range="peakTimeOptions" 
              @change="onPeakTimeDurationChange"
            >
              <view class="picker-text">{{ peakTimeDuration || '请选择' }}</view>
            </picker>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 自配送设置 -->
    <view class="self-delivery" v-if="deliveryMode === 'self' || deliveryMode === 'both'">
      <view class="section-title">自配送设置</view>
      <view class="self-settings">
        <view class="setting-item">
          <text class="setting-label">配送员管理</text>
          <view class="setting-value">
            <text class="edit-btn" @click="manageDeliveryStaff">管理</text>
          </view>
        </view>
        <view class="setting-item">
          <text class="setting-label">配送员接单方式</text>
          <view class="setting-value">
            <picker 
              mode="selector" 
              :range="orderAssignOptions" 
              @change="onOrderAssignChange"
            >
              <view class="picker-text">{{ orderAssignMode || '请选择' }}</view>
            </picker>
          </view>
        </view>
        <view class="setting-item">
          <text class="setting-label">配送员接单范围</text>
          <view class="setting-value">
            <slider 
              :value="staffAcceptRange" 
              min="0.5" 
              max="5" 
              step="0.5" 
              @change="onStaffRangeChange"
              activeColor="#FF9900"
            />
            <text class="distance-text">{{ staffAcceptRange }}公里</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 特殊区域设置 -->
    <view class="special-areas">
      <view class="section-title">特殊区域设置</view>
      <view class="area-settings">
        <view class="setting-item">
          <text class="setting-label">特殊区域配送</text>
          <view class="setting-value">
            <switch 
              :checked="specialAreaEnabled" 
              @change="onSpecialAreaChange"
              color="#FF9900"
            />
          </view>
        </view>
        <view class="setting-item" v-if="specialAreaEnabled">
          <text class="setting-label">特殊区域管理</text>
          <view class="setting-value">
            <text class="edit-btn" @click="manageSpecialAreas">管理</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <button class="action-btn primary" @click="saveSettings">保存设置</button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 配送模式
      deliveryMode: 'platform', // platform, self, both
      
      // 配送范围设置
      deliveryDistance: 3, // 配送距离(公里)
      minOrderAmount: '20', // 起送金额
      deliveryFee: '5', // 配送费
      freeDeliveryEnabled: true, // 是否启用满额免配送费
      freeDeliveryAmount: '50', // 满额免配送费金额
      
      // 配送时间设置
      deliveryTimeOptions: ['30分钟内', '45分钟内', '1小时内', '1.5小时内', '2小时内'],
      deliveryTime: '45分钟内', // 预计送达时间
      peakTimeEnabled: true, // 是否启用高峰期延长
      peakTimeRange: '11:30-13:30, 17:30-19:30', // 高峰期时段
      peakTimeOptions: ['延长10分钟', '延长15分钟', '延长20分钟', '延长30分钟'],
      peakTimeDuration: '延长15分钟', // 高峰期延长时长
      
      // 自配送设置
      orderAssignOptions: ['自动分配', '抢单模式', '指派模式'],
      orderAssignMode: '抢单模式', // 配送员接单方式
      staffAcceptRange: 2, // 配送员接单范围(公里)
      
      // 特殊区域设置
      specialAreaEnabled: false, // 是否启用特殊区域配送
    }
  },
  
  onLoad() {
    this.loadDeliverySettings();
  },
  
  methods: {
    // 加载配送设置
    loadDeliverySettings() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
      }, 1000);
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 选择配送模式
    selectDeliveryMode(mode) {
      this.deliveryMode = mode;
    },
    
    // 配送距离变化
    onDistanceChange(e) {
      this.deliveryDistance = e.detail.value;
    },
    
    // 满额免配送费开关变化
    onFreeDeliveryChange(e) {
      this.freeDeliveryEnabled = e.detail.value;
    },
    
    // 配送时间选择
    onDeliveryTimeChange(e) {
      this.deliveryTime = this.deliveryTimeOptions[e.detail.value];
    },
    
    // 高峰期延长开关变化
    onPeakTimeChange(e) {
      this.peakTimeEnabled = e.detail.value;
    },
    
    // 编辑高峰期时段
    editPeakTime() {
      uni.navigateTo({
        url: '/pages/merchant/shop/peak-time'
      });
    },
    
    // 高峰期延长时长选择
    onPeakTimeDurationChange(e) {
      this.peakTimeDuration = this.peakTimeOptions[e.detail.value];
    },
    
    // 管理配送员
    manageDeliveryStaff() {
      uni.navigateTo({
        url: '/pages/merchant/shop/delivery-staff'
      });
    },
    
    // 配送员接单方式选择
    onOrderAssignChange(e) {
      this.orderAssignMode = this.orderAssignOptions[e.detail.value];
    },
    
    // 配送员接单范围变化
    onStaffRangeChange(e) {
      this.staffAcceptRange = e.detail.value;
    },
    
    // 特殊区域配送开关变化
    onSpecialAreaChange(e) {
      this.specialAreaEnabled = e.detail.value;
    },
    
    // 管理特殊区域
    manageSpecialAreas() {
      uni.navigateTo({
        url: '/pages/merchant/shop/special-areas'
      });
    },
    
    // 保存设置
    saveSettings() {
      // 表单验证
      if (!this.minOrderAmount || parseFloat(this.minOrderAmount) <= 0) {
        uni.showToast({
          title: '请输入有效的起送金额',
          icon: 'none'
        });
        return;
      }
      
      if (!this.deliveryFee || parseFloat(this.deliveryFee) < 0) {
        uni.showToast({
          title: '请输入有效的配送费',
          icon: 'none'
        });
        return;
      }
      
      if (this.freeDeliveryEnabled && (!this.freeDeliveryAmount || parseFloat(this.freeDeliveryAmount) <= 0)) {
        uni.showToast({
          title: '请输入有效的满额免配送费金额',
          icon: 'none'
        });
        return;
      }
      
      // 提交表单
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
.delivery-settings {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  padding-bottom: 80px;
  
  // 通用标题样式
  .section-title {
    font-size: 16px;
    font-weight: bold;
    color: #333;
    margin-bottom: 15px;
    padding-left: 5px;
  }
  
  // 配送模式选择
  .delivery-mode {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .mode-options {
      .mode-item {
        display: flex;
        align-items: center;
        padding: 15px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .mode-icon {
          width: 50px;
          height: 50px;
          border-radius: 10px;
          margin-right: 15px;
          background-size: 24px 24px;
          background-repeat: no-repeat;
          background-position: center;
          
          &.platform-icon {
            background-color: #FF9900;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.self-icon {
            background-color: #007AFF;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.both-icon {
            background-color: #34C759;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
        }
        
        .mode-info {
          flex: 1;
          
          .mode-name {
            display: block;
            font-size: 16px;
            font-weight: bold;
            color: #333;
            margin-bottom: 5px;
          }
          
          .mode-desc {
            font-size: 14px;
            color: #666;
          }
        }
        
        .mode-radio {
          width: 20px;
          height: 20px;
          border-radius: 50%;
          border: 2px solid #ddd;
          position: relative;
          
          &.checked {
            border-color: #FF9900;
            
            &::after {
              content: '';
              position: absolute;
              top: 50%;
              left: 50%;
              transform: translate(-50%, -50%);
              width: 10px;
              height: 10px;
              border-radius: 50%;
              background-color: #FF9900;
            }
          }
        }
        
        &.active {
          .mode-icon {
            transform: scale(1.05);
          }
        }
      }
    }
  }
  
  // 通用设置区域样式
  .delivery-range, .delivery-time, .self-delivery, .special-areas {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .setting-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 15px 0;
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .setting-label {
        font-size: 15px;
        color: #333;
        flex: 1;
      }
      
      .setting-value {
        display: flex;
        align-items: center;
        
        .amount-input {
          width: 80px;
          height: 36px;
          padding: 0 10px;
          border: 1px solid #eee;
          border-radius: 6px;
          font-size: 14px;
          text-align: center;
        }
        
        .unit {
          margin-left: 5px;
          font-size: 14px;
          color: #666;
        }
        
        .picker-text {
          font-size: 14px;
          color: #333;
          padding: 8px 15px;
          background-color: #f8f8f8;
          border-radius: 6px;
        }
        
        .time-range {
          font-size: 14px;
          color: #333;
          margin-right: 10px;
        }
        
        .edit-btn {
          font-size: 14px;
          color: #FF9900;
        }
        
        .distance-text {
          margin-left: 10px;
          font-size: 14px;
          color: #333;
          width: 60px;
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
    padding: 15px;
    box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
    
    .action-btn {
      width: 100%;
      height: 44px;
      line-height: 44px;
      text-align: center;
      border-radius: 22px;
      font-size: 16px;
      
      &.primary {
        background-color: #FF9900;
        color: #fff;
      }
    }
  }
}
</style>