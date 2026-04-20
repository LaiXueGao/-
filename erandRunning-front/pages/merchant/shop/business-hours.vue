<template>
  <view class="business-hours">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="营业时间设置"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <!-- 快捷设置 -->
    <view class="quick-settings">
      <view class="section-title">快捷设置</view>
      <view class="setting-options">
        <view class="option-item" @click="setAllDay">
          <view class="option-icon allday-icon"></view>
          <text class="option-text">全天营业</text>
        </view>
        <view class="option-item" @click="setBusinessHours">
          <view class="option-icon business-icon"></view>
          <text class="option-text">常规营业</text>
        </view>
        <view class="option-item" @click="setWeekendMode">
          <view class="option-icon weekend-icon"></view>
          <text class="option-text">周末模式</text>
        </view>
        <view class="option-item" @click="setCustom">
          <view class="option-icon custom-icon"></view>
          <text class="option-text">自定义</text>
        </view>
      </view>
    </view>
    
    <!-- 营业时间设置 -->
    <view class="hours-settings">
      <view class="section-title">营业时间设置</view>
      <view class="hours-list">
        <view class="hours-item" v-for="(item, index) in businessHours" :key="index">
          <view class="day-info">
            <text class="day-label" :class="{ 'today': item.isToday }">{{ item.day }}</text>
            <switch class="hours-switch" :checked="item.isOpen" @change="onSwitchChange(index, $event)" />
          </view>
          <view class="time-settings" v-if="item.isOpen">
            <view class="time-range">
              <picker mode="time" :value="item.openTime" @change="onTimeChange(index, 'openTime', $event)">
                <view class="time-picker">{{ item.openTime || '开始时间' }}</view>
              </picker>
              <text class="time-separator">-</text>
              <picker mode="time" :value="item.closeTime" @change="onTimeChange(index, 'closeTime', $event)">
                <view class="time-picker">{{ item.closeTime || '结束时间' }}</view>
              </picker>
            </view>
            <view class="add-period-btn" @click="addPeriod(index)" v-if="item.periods.length < 2">
              <text class="btn-text">+ 添加营业时段</text>
            </view>
            <view class="period-list" v-if="item.periods.length > 0">
              <view class="period-item" v-for="(period, pIndex) in item.periods" :key="pIndex">
                <view class="period-time">
                  <picker mode="time" :value="period.openTime" @change="onPeriodTimeChange(index, pIndex, 'openTime', $event)">
                    <view class="time-picker">{{ period.openTime || '开始时间' }}</view>
                  </picker>
                  <text class="time-separator">-</text>
                  <picker mode="time" :value="period.closeTime" @change="onPeriodTimeChange(index, pIndex, 'closeTime', $event)">
                    <view class="time-picker">{{ period.closeTime || '结束时间' }}</view>
                  </picker>
                </view>
                <view class="delete-period-btn" @click="deletePeriod(index, pIndex)">
                  <text class="btn-text">删除</text>
                </view>
              </view>
            </view>
          </view>
          <view class="closed-text" v-else>
            <text>休息</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 营业时间说明 -->
    <view class="hours-tips">
      <view class="section-title">营业时间说明</view>
      <view class="tips-content">
        <view class="tip-item">
          <view class="tip-icon">1</view>
          <text class="tip-text">您可以设置多个营业时段，如早餐、午餐、晚餐等</text>
        </view>
        <view class="tip-item">
          <view class="tip-icon">2</view>
          <text class="tip-text">营业时间设置后，用户只能在营业时间内下单</text>
        </view>
        <view class="tip-item">
          <view class="tip-icon">3</view>
          <text class="tip-text">如遇特殊情况，可临时调整营业时间</text>
        </view>
      </view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <button class="action-btn secondary" @click="resetHours">重置</button>
      <button class="action-btn primary" @click="saveHours">保存</button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 营业时间数据
      businessHours: [
        { 
          day: '周一', 
          isOpen: true, 
          openTime: '09:00', 
          closeTime: '22:00',
          isToday: false,
          periods: []
        },
        { 
          day: '周二', 
          isOpen: true, 
          openTime: '09:00', 
          closeTime: '22:00',
          isToday: false,
          periods: []
        },
        { 
          day: '周三', 
          isOpen: true, 
          openTime: '09:00', 
          closeTime: '22:00',
          isToday: false,
          periods: []
        },
        { 
          day: '周四', 
          isOpen: true, 
          openTime: '09:00', 
          closeTime: '22:00',
          isToday: false,
          periods: []
        },
        { 
          day: '周五', 
          isOpen: true, 
          openTime: '09:00', 
          closeTime: '22:00',
          isToday: false,
          periods: []
        },
        { 
          day: '周六', 
          isOpen: true, 
          openTime: '10:00', 
          closeTime: '23:00',
          isToday: false,
          periods: []
        },
        { 
          day: '周日', 
          isOpen: true, 
          openTime: '10:00', 
          closeTime: '23:00',
          isToday: true,
          periods: []
        }
      ]
    }
  },
  
  onLoad() {
    this.loadBusinessHours();
  },
  
  methods: {
    // 加载营业时间
    loadBusinessHours() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 设置今天为周日
        const today = new Date().getDay();
        if (today === 0) {
          this.businessHours[6].isToday = true;
        } else {
          this.businessHours[today - 1].isToday = true;
        }
        
        uni.hideLoading();
      }, 1000);
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 设置全天营业
    setAllDay() {
      uni.showModal({
        title: '设置全天营业',
        content: '确定要将所有日期设置为全天营业吗？',
        success: (res) => {
          if (res.confirm) {
            this.businessHours.forEach(item => {
              item.isOpen = true;
              item.openTime = '00:00';
              item.closeTime = '23:59';
              item.periods = [];
            });
          }
        }
      });
    },
    
    // 设置常规营业时间
    setBusinessHours() {
      uni.showModal({
        title: '设置常规营业时间',
        content: '确定要将所有日期设置为常规营业时间（09:00-22:00）吗？',
        success: (res) => {
          if (res.confirm) {
            this.businessHours.forEach(item => {
              item.isOpen = true;
              item.openTime = '09:00';
              item.closeTime = '22:00';
              item.periods = [];
            });
          }
        }
      });
    },
    
    // 设置周末模式
    setWeekendMode() {
      uni.showModal({
        title: '设置周末模式',
        content: '确定要设置周末模式吗？\n周一至周五：09:00-22:00\n周六至周日：10:00-23:00',
        success: (res) => {
          if (res.confirm) {
            this.businessHours.forEach((item, index) => {
              item.isOpen = true;
              if (index < 5) { // 周一至周五
                item.openTime = '09:00';
                item.closeTime = '22:00';
              } else { // 周六至周日
                item.openTime = '10:00';
                item.closeTime = '23:00';
              }
              item.periods = [];
            });
          }
        }
      });
    },
    
    // 设置自定义
    setCustom() {
      // 自定义模式不需要额外操作，用户可以手动设置
      uni.showToast({
        title: '请手动设置各天营业时间',
        icon: 'none'
      });
    },
    
    // 切换营业状态
    onSwitchChange(index, e) {
      this.businessHours[index].isOpen = e.detail.value;
    },
    
    // 选择时间
    onTimeChange(index, field, e) {
      this.businessHours[index][field] = e.detail.value;
    },
    
    // 添加营业时段
    addPeriod(index) {
      this.businessHours[index].periods.push({
        openTime: '',
        closeTime: ''
      });
    },
    
    // 删除营业时段
    deletePeriod(index, pIndex) {
      this.businessHours[index].periods.splice(pIndex, 1);
    },
    
    // 选择时段时间
    onPeriodTimeChange(index, pIndex, field, e) {
      this.businessHours[index].periods[pIndex][field] = e.detail.value;
    },
    
    // 重置营业时间
    resetHours() {
      uni.showModal({
        title: '重置营业时间',
        content: '确定要重置所有营业时间设置吗？',
        success: (res) => {
          if (res.confirm) {
            // 重置为默认值
            this.businessHours.forEach((item, index) => {
              item.isOpen = true;
              if (index < 5) { // 周一至周五
                item.openTime = '09:00';
                item.closeTime = '22:00';
              } else { // 周六至周日
                item.openTime = '10:00';
                item.closeTime = '23:00';
              }
              item.periods = [];
            });
            
            uni.showToast({
              title: '已重置',
              icon: 'success'
            });
          }
        }
      });
    },
    
    // 保存营业时间
    saveHours() {
      // 验证营业时间设置
      for (let i = 0; i < this.businessHours.length; i++) {
        const item = this.businessHours[i];
        if (item.isOpen) {
          if (!item.openTime || !item.closeTime) {
            uni.showToast({
              title: `请设置${item.day}的营业时间`,
              icon: 'none'
            });
            return;
          }
          
          // 验证时间是否合理
          if (item.openTime >= item.closeTime) {
            uni.showToast({
              title: `${item.day}的营业时间设置不合理`,
              icon: 'none'
            });
            return;
          }
          
          // 验证额外时段
          for (let j = 0; j < item.periods.length; j++) {
            const period = item.periods[j];
            if (!period.openTime || !period.closeTime) {
              uni.showToast({
                title: `请设置${item.day}的第${j+1}个营业时段`,
                icon: 'none'
              });
              return;
            }
            
            if (period.openTime >= period.closeTime) {
              uni.showToast({
                title: `${item.day}的第${j+1}个营业时段设置不合理`,
                icon: 'none'
              });
              return;
            }
          }
        }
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
.business-hours {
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
  
  // 快捷设置
  .quick-settings {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .setting-options {
      display: flex;
      flex-wrap: wrap;
      
      .option-item {
        width: 25%;
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 15px 0;
        
        .option-icon {
          width: 50px;
          height: 50px;
          border-radius: 10px;
          margin-bottom: 10px;
          background-size: 24px 24px;
          background-repeat: no-repeat;
          background-position: center;
          
          &.allday-icon {
            background-color: #FF9900;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.business-icon {
            background-color: #007AFF;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.weekend-icon {
            background-color: #34C759;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.custom-icon {
            background-color: #AF52DE;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
        }
        
        .option-text {
          font-size: 14px;
          color: #333;
        }
      }
    }
  }
  
  // 营业时间设置
  .hours-settings {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .hours-list {
      .hours-item {
        padding: 15px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .day-info {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 10px;
          
          .day-label {
            font-size: 16px;
            font-weight: bold;
            color: #333;
            
            &.today {
              color: #FF9900;
            }
          }
          
          .hours-switch {
            transform: scale(0.8);
          }
        }
        
        .time-settings {
          .time-range {
            display: flex;
            align-items: center;
            margin-bottom: 10px;
            
            .time-picker {
              flex: 1;
              padding: 8px 10px;
              background-color: #f8f8f8;
              border-radius: 6px;
              font-size: 14px;
              color: #333;
              text-align: center;
            }
            
            .time-separator {
              margin: 0 10px;
              color: #666;
            }
          }
          
          .add-period-btn {
            margin-top: 10px;
            text-align: center;
            
            .btn-text {
              font-size: 14px;
              color: #FF9900;
            }
          }
          
          .period-list {
            margin-top: 10px;
            
            .period-item {
              display: flex;
              align-items: center;
              margin-bottom: 10px;
              
              .period-time {
                flex: 1;
                display: flex;
                align-items: center;
                
                .time-picker {
                  flex: 1;
                  padding: 8px 10px;
                  background-color: #f8f8f8;
                  border-radius: 6px;
                  font-size: 14px;
                  color: #333;
                  text-align: center;
                }
                
                .time-separator {
                  margin: 0 10px;
                  color: #666;
                }
              }
              
              .delete-period-btn {
                margin-left: 10px;
                padding: 5px 10px;
                background-color: rgba(255, 59, 48, 0.1);
                border-radius: 4px;
                
                .btn-text {
                  font-size: 12px;
                  color: #FF3B30;
                }
              }
            }
          }
        }
        
        .closed-text {
          text-align: center;
          padding: 10px 0;
          color: #999;
          font-size: 14px;
        }
      }
    }
  }
  
  // 营业时间说明
  .hours-tips {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .tips-content {
      .tip-item {
        display: flex;
        align-items: flex-start;
        margin-bottom: 10px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .tip-icon {
          width: 20px;
          height: 20px;
          line-height: 20px;
          text-align: center;
          background-color: #FF9900;
          color: #fff;
          border-radius: 50%;
          font-size: 12px;
          margin-right: 10px;
          flex-shrink: 0;
        }
        
        .tip-text {
          font-size: 14px;
          color: #666;
          line-height: 1.5;
          flex: 1;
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
    display: flex;
    box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
    
    .action-btn {
      flex: 1;
      height: 44px;
      line-height: 44px;
      text-align: center;
      border-radius: 22px;
      font-size: 16px;
      margin: 0 5px;
      
      &.secondary {
        background-color: #f5f5f5;
        color: #666;
        border: 1px solid #ddd;
      }
      
      &.primary {
        background-color: #FF9900;
        color: #fff;
      }
    }
  }
}
</style>