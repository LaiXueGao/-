<template>
  <view class="quiet-hours-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="免打扰时段"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    >
      <view slot="left" @click="goBack">
        <uni-icons type="arrowleft" size="20" color="#FFFFFF"></uni-icons>
      </view>
    </uni-nav-bar>
    
    <view class="container">
      <!-- 免打扰设置 -->
      <view class="section">
        <view class="setting-item">
          <view class="setting-info">
            <text class="setting-name">开启免打扰</text>
            <text class="setting-desc">在指定时间段内不接收通知</text>
          </view>
          <switch 
            :checked="quietHours.enabled" 
            @change="toggleQuietHours" 
            color="#FF9900"
          />
        </view>
      </view>
      
      <!-- 时间设置 -->
      <view class="section" v-if="quietHours.enabled">
        <view class="section-header">
          <uni-icons type="time" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">时间设置</text>
        </view>
        <view class="time-setting">
          <view class="time-item" @click="showStartTimePicker">
            <text class="time-label">开始时间</text>
            <view class="time-value">
              <text class="time-text">{{ quietHours.startTime }}</text>
              <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
            </view>
          </view>
          <view class="time-item" @click="showEndTimePicker">
            <text class="time-label">结束时间</text>
            <view class="time-value">
              <text class="time-text">{{ quietHours.endTime }}</text>
              <uni-icons type="arrowright" size="14" color="#999"></uni-icons>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 快速设置 -->
      <view class="section" v-if="quietHours.enabled">
        <view class="section-header">
          <uni-icons type="flash" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">快速设置</text>
        </view>
        <view class="quick-setting-list">
          <view 
            class="quick-setting-item" 
            v-for="(preset, index) in timePresets" 
            :key="index"
            @click="applyPreset(preset)"
          >
            <text class="preset-name">{{ preset.name }}</text>
            <text class="preset-time">{{ preset.startTime }} - {{ preset.endTime }}</text>
          </view>
        </view>
      </view>
      
      <!-- 免打扰说明 -->
      <view class="section">
        <view class="section-header">
          <uni-icons type="info" size="18" color="#FF9900"></uni-icons>
          <text class="section-title">免打扰说明</text>
        </view>
        <view class="notice-content">
          <text class="notice-text">1. 免打扰时段内，您将不会收到应用内通知</text>
          <text class="notice-text">2. 紧急通知（如安全提醒）仍会正常推送</text>
          <text class="notice-text">3. 免打扰时段外的通知将在时段结束后统一推送</text>
          <text class="notice-text">4. 您可以随时在通知设置中修改免打扰时段</text>
        </view>
      </view>
      
      <!-- 保存按钮 -->
      <view class="save-section" v-if="quietHours.enabled">
        <button class="save-btn" @click="saveSettings">保存设置</button>
      </view>
    </view>
    
    <!-- 时间选择器 -->
    <uni-popup ref="startTimePicker" type="bottom">
      <view class="time-picker-container">
        <view class="picker-header">
          <text class="cancel-btn" @click="cancelStartTimePicker">取消</text>
          <text class="picker-title">选择开始时间</text>
          <text class="confirm-btn" @click="confirmStartTimePicker">确定</text>
        </view>
        <picker-view 
          class="time-picker" 
          :indicator-style="indicatorStyle"
          :value="startTimeValue"
          @change="onStartTimeChange"
        >
          <picker-view-column>
            <view class="picker-item" v-for="(item, index) in hours" :key="index">
              {{ item }}
            </view>
          </picker-view-column>
          <picker-view-column>
            <view class="picker-item" v-for="(item, index) in minutes" :key="index">
              {{ item }}
            </view>
          </picker-view-column>
        </picker-view>
      </view>
    </uni-popup>
    
    <!-- 时间选择器 -->
    <uni-popup ref="endTimePicker" type="bottom">
      <view class="time-picker-container">
        <view class="picker-header">
          <text class="cancel-btn" @click="cancelEndTimePicker">取消</text>
          <text class="picker-title">选择结束时间</text>
          <text class="confirm-btn" @click="confirmEndTimePicker">确定</text>
        </view>
        <picker-view 
          class="time-picker" 
          :indicator-style="indicatorStyle"
          :value="endTimeValue"
          @change="onEndTimeChange"
        >
          <picker-view-column>
            <view class="picker-item" v-for="(item, index) in hours" :key="index">
              {{ item }}
            </view>
          </picker-view-column>
          <picker-view-column>
            <view class="picker-item" v-for="(item, index) in minutes" :key="index">
              {{ item }}
            </view>
          </picker-view-column>
        </picker-view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 免打扰时段
      quietHours: {
        enabled: false,
        startTime: '22:00',
        endTime: '08:00'
      },
      
      // 时间预设
      timePresets: [
        { name: '夜间模式', startTime: '22:00', endTime: '08:00' },
        { name: '午休时间', startTime: '12:00', endTime: '14:00' },
        { name: '工作时间', startTime: '09:00', endTime: '18:00' },
        { name: '全天免打扰', startTime: '00:00', endTime: '23:59' }
      ],
      
      // 时间选择器数据
      hours: [],
      minutes: [],
      startTimeValue: [22, 0],
      endTimeValue: [8, 0],
      tempStartTime: '22:00',
      tempEndTime: '08:00',
      indicatorStyle: `height: 50px`
    }
  },
  
  onLoad() {
    // 初始化时间数据
    this.initTimeData();
    
    // 加载免打扰设置
    this.loadQuietHours();
  },
  
  methods: {
    // 初始化时间数据
    initTimeData() {
      // 初始化小时
      for (let i = 0; i < 24; i++) {
        this.hours.push(i < 10 ? `0${i}` : `${i}`);
      }
      
      // 初始化分钟
      for (let i = 0; i < 60; i++) {
        this.minutes.push(i < 10 ? `0${i}` : `${i}`);
      }
    },
    
    // 加载免打扰设置
    loadQuietHours() {
      // 模拟从API加载免打扰设置
      // 实际项目中应该从API获取
      
      // 根据当前设置初始化时间选择器
      const [startHour, startMinute] = this.quietHours.startTime.split(':');
      const [endHour, endMinute] = this.quietHours.endTime.split(':');
      
      this.startTimeValue = [parseInt(startHour), parseInt(startMinute)];
      this.endTimeValue = [parseInt(endHour), parseInt(endMinute)];
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 切换免打扰
    toggleQuietHours(e) {
      this.quietHours.enabled = e.detail.value;
      
      // 如果关闭免打扰，直接保存
      if (!this.quietHours.enabled) {
        this.saveSettings();
      }
    },
    
    // 显示开始时间选择器
    showStartTimePicker() {
      this.tempStartTime = this.quietHours.startTime;
      const [hour, minute] = this.tempStartTime.split(':');
      this.startTimeValue = [parseInt(hour), parseInt(minute)];
      this.$refs.startTimePicker.open();
    },
    
    // 显示结束时间选择器
    showEndTimePicker() {
      this.tempEndTime = this.quietHours.endTime;
      const [hour, minute] = this.tempEndTime.split(':');
      this.endTimeValue = [parseInt(hour), parseInt(minute)];
      this.$refs.endTimePicker.open();
    },
    
    // 取消开始时间选择
    cancelStartTimePicker() {
      this.$refs.startTimePicker.close();
    },
    
    // 确认开始时间选择
    confirmStartTimePicker() {
      const hour = this.hours[this.startTimeValue[0]];
      const minute = this.minutes[this.startTimeValue[1]];
      this.quietHours.startTime = `${hour}:${minute}`;
      this.$refs.startTimePicker.close();
    },
    
    // 取消结束时间选择
    cancelEndTimePicker() {
      this.$refs.endTimePicker.close();
    },
    
    // 确认结束时间选择
    confirmEndTimePicker() {
      const hour = this.hours[this.endTimeValue[0]];
      const minute = this.minutes[this.endTimeValue[1]];
      this.quietHours.endTime = `${hour}:${minute}`;
      this.$refs.endTimePicker.close();
    },
    
    // 开始时间变化
    onStartTimeChange(e) {
      this.startTimeValue = e.detail.value;
    },
    
    // 结束时间变化
    onEndTimeChange(e) {
      this.endTimeValue = e.detail.value;
    },
    
    // 应用预设
    applyPreset(preset) {
      this.quietHours.startTime = preset.startTime;
      this.quietHours.endTime = preset.endTime;
      
      // 更新时间选择器
      const [startHour, startMinute] = preset.startTime.split(':');
      const [endHour, endMinute] = preset.endTime.split(':');
      
      this.startTimeValue = [parseInt(startHour), parseInt(startMinute)];
      this.endTimeValue = [parseInt(endHour), parseInt(endMinute)];
      
      uni.showToast({
        title: `已应用${preset.name}`,
        icon: 'success'
      });
    },
    
    // 保存设置
    saveSettings() {
      // 显示加载提示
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
.quiet-hours-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding: 15px;
  }
  
  // 区块
  .section {
    background-color: #fff;
    border-radius: 10px;
    margin-bottom: 15px;
    overflow: hidden;
    
    .section-header {
      display: flex;
      align-items: center;
      padding: 15px;
      background-color: #FFF7E6;
      
      .section-title {
        margin-left: 8px;
        font-size: 16px;
        font-weight: bold;
        color: #FF9900;
      }
    }
    
    .setting-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 15px;
      
      .setting-info {
        flex: 1;
        
        .setting-name {
          display: block;
          font-size: 15px;
          color: #333;
          margin-bottom: 5px;
        }
        
        .setting-desc {
          display: block;
          font-size: 13px;
          color: #999;
        }
      }
    }
    
    // 时间设置
    .time-setting {
      .time-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .time-label {
          font-size: 15px;
          color: #333;
        }
        
        .time-value {
          display: flex;
          align-items: center;
          
          .time-text {
            font-size: 15px;
            color: #666;
            margin-right: 5px;
          }
        }
      }
    }
    
    // 快速设置
    .quick-setting-list {
      .quick-setting-item {
        display: flex;
        flex-direction: column;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .preset-name {
          font-size: 15px;
          color: #333;
          margin-bottom: 5px;
        }
        
        .preset-time {
          font-size: 13px;
          color: #999;
        }
      }
    }
    
    // 免打扰说明
    .notice-content {
      padding: 15px;
      
      .notice-text {
        display: block;
        font-size: 14px;
        color: #666;
        line-height: 1.6;
        margin-bottom: 8px;
        
        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }
  
  // 保存按钮
  .save-section {
    margin-top: 30px;
    
    .save-btn {
      width: 100%;
      height: 50px;
      background-color: #FF9900;
      color: #fff;
      font-size: 16px;
      font-weight: bold;
      border: none;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}

// 时间选择器样式
.time-picker-container {
  background-color: #fff;
  border-radius: 10px 10px 0 0;
  overflow: hidden;
  
  .picker-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 15px;
    border-bottom: 1px solid #f0f0f0;
    
    .cancel-btn, .confirm-btn {
      font-size: 16px;
      color: #FF9900;
    }
    
    .picker-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
    }
  }
  
  .time-picker {
    height: 200px;
    
    .picker-item {
      display: flex;
      align-items: center;
      justify-content: center;
      height: 50px;
      font-size: 16px;
      color: #333;
    }
  }
}
</style>