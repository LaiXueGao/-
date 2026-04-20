<template>
  <view class="schedule-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      background-color="#007aff"
      color="#fff"
      title="工作排班"
    />
    
    <!-- 排班状态卡片 -->
    <view class="status-card">
      <view class="status-info">
        <view class="status-title">当前状态</view>
        <view class="status-value" :class="scheduleInfo.currentStatus">
          {{ statusText }}
        </view>
      </view>
      <view class="status-actions">
        <button 
          v-if="scheduleInfo.currentStatus === 'off'"
          class="status-btn start" 
          @click="startWork"
        >
          开始工作
        </button>
        <button 
          v-else
          class="status-btn end" 
          @click="endWork"
        >
          结束工作
        </button>
      </view>
    </view>
    
    <!-- 工作统计 -->
    <view class="stats-section">
      <view class="stats-title">今日工作</view>
      <view class="stats-grid">
        <view class="stats-item">
          <view class="stats-value">{{ todayStats.workTime }}</view>
          <view class="stats-label">工作时长</view>
        </view>
        <view class="stats-item">
          <view class="stats-value">{{ todayStats.completedOrders }}</view>
          <view class="stats-label">完成订单</view>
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
    
    <!-- 本月排班统计 -->
    <view class="month-stats">
      <view class="month-title">本月排班统计</view>
      <view class="month-grid">
        <view class="month-item">
          <view class="month-value">{{ monthStats.workDays }}</view>
          <view class="month-label">工作天数</view>
        </view>
        <view class="month-item">
          <view class="month-value">{{ monthStats.totalHours }}</view>
          <view class="month-label">总工作时长</view>
        </view>
        <view class="month-item">
          <view class="month-value">{{ monthStats.totalOrders }}</view>
          <view class="month-label">总订单数</view>
        </view>
        <view class="month-item">
          <view class="month-value">{{ monthStats.totalIncome }}</view>
          <view class="month-label">总收入</view>
        </view>
      </view>
    </view>
    
    <!-- 排班日历 -->
    <view class="calendar-section">
      <view class="calendar-header">
        <view class="calendar-title">排班日历</view>
        <view class="calendar-nav">
          <view class="nav-btn" @click="prevMonth">
            <uni-icons type="left" size="16" color="#666"></uni-icons>
          </view>
          <view class="current-month">{{ currentYear }}年{{ currentMonth }}月</view>
          <view class="nav-btn" @click="nextMonth">
            <uni-icons type="right" size="16" color="#666"></uni-icons>
          </view>
        </view>
      </view>
      
      <view class="calendar-week">
        <view class="week-day" v-for="(day, index) in weekDays" :key="index">
          {{ day }}
        </view>
      </view>
      
      <view class="calendar-days">
        <view 
          class="calendar-day" 
          v-for="(day, index) in calendarDays" 
          :key="index"
          :class="{
            'other-month': day.isOtherMonth,
            'today': day.isToday,
            'selected': day.isSelected,
            'has-schedule': day.hasSchedule
          }"
          @click="selectDay(day)"
        >
          <view class="day-number">{{ day.day }}</view>
          <view class="day-indicator" v-if="day.hasSchedule"></view>
        </view>
      </view>
    </view>
    
    <!-- 排班详情 -->
    <view class="schedule-detail" v-if="selectedDaySchedule">
      <view class="detail-header">
        <view class="detail-title">{{ selectedDayDate }} 排班详情</view>
        <view class="detail-actions">
          <button class="edit-btn" @click="editSchedule">编辑</button>
        </view>
      </view>
      
      <view class="detail-content">
        <view class="schedule-item" v-for="(item, index) in selectedDaySchedule" :key="index">
          <view class="schedule-time">{{ item.startTime }} - {{ item.endTime }}</view>
          <view class="schedule-type">{{ item.type }}</view>
          <view class="schedule-status" :class="item.status">
            {{ item.statusText }}
          </view>
        </view>
      </view>
    </view>
    
    <!-- 排班设置 -->
    <view class="setting-section">
      <view class="setting-title">排班设置</view>
      
      <view class="setting-item">
        <view class="setting-label">自动排班</view>
        <switch 
          :checked="scheduleSettings.autoSchedule" 
          @change="toggleAutoSchedule"
          color="#007aff"
        />
      </view>
      
      <view class="setting-item">
        <view class="setting-label">工作提醒</view>
        <switch 
          :checked="scheduleSettings.workReminder" 
          @change="toggleWorkReminder"
          color="#007aff"
        />
      </view>
      
      <view class="setting-item">
        <view class="setting-label">休息提醒</view>
        <switch 
          :checked="scheduleSettings.restReminder" 
          @change="toggleRestReminder"
          color="#007aff"
        />
      </view>
      
      <view class="setting-item">
        <view class="setting-label">默认工作时段</view>
        <view class="setting-value" @click="setDefaultWorkTime">
          {{ scheduleSettings.defaultWorkTime }}
        </view>
      </view>
    </view>
    
    <!-- 排班记录 -->
    <view class="record-section">
      <view class="record-header">
        <view class="record-title">排班记录</view>
        <view class="record-more" @click="viewAllRecords">查看全部</view>
      </view>
      
      <view class="record-list">
        <view class="record-item" v-for="(record, index) in recentRecords" :key="index">
          <view class="record-info">
            <view class="record-date">{{ record.date }}</view>
            <view class="record-time">{{ record.workTime }}</view>
          </view>
          <view class="record-status" :class="record.status">
            {{ record.statusText }}
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      scheduleInfo: {
        currentStatus: 'off', // on, off
        todaySchedule: [
          { startTime: '08:00', endTime: '12:00', type: '早班', status: 'completed', statusText: '已完成' },
          { startTime: '14:00', endTime: '18:00', type: '午班', status: 'ongoing', statusText: '进行中' },
          { startTime: '18:00', endTime: '22:00', type: '晚班', status: 'pending', statusText: '待开始' }
        ]
      },
      todayStats: {
        workTime: '4.5小时',
        completedOrders: 12,
        income: '¥96.5',
        distance: '32.8km'
      },
      monthStats: {
        workDays: 18,
        totalHours: '126小时',
        totalOrders: 324,
        totalIncome: '¥2,856'
      },
      currentYear: new Date().getFullYear(),
      currentMonth: new Date().getMonth() + 1,
      weekDays: ['日', '一', '二', '三', '四', '五', '六'],
      calendarDays: [],
      selectedDay: null,
      selectedDaySchedule: null,
      scheduleSettings: {
        autoSchedule: true,
        workReminder: true,
        restReminder: true,
        defaultWorkTime: '08:00-22:00'
      },
      recentRecords: [
        { date: '2023-11-14', workTime: '8小时', status: 'completed', statusText: '已完成' },
        { date: '2023-11-13', workTime: '7.5小时', status: 'completed', statusText: '已完成' },
        { date: '2023-11-12', workTime: '6小时', status: 'completed', statusText: '已完成' },
        { date: '2023-11-11', workTime: '0小时', status: 'absent', statusText: '缺勤' }
      ]
    }
  },
  computed: {
    // 状态文本
    statusText() {
      const textMap = {
        on: '工作中',
        off: '休息中'
      }
      return textMap[this.scheduleInfo.currentStatus] || '未知状态'
    },
    
    // 选中日期文本
    selectedDayDate() {
      if (!this.selectedDay) return ''
      return `${this.currentYear}年${this.currentMonth}月${this.selectedDay}日`
    }
  },
  onLoad() {
    this.initCalendar()
    this.loadScheduleInfo()
  },
  methods: {
    // 初始化日历
    initCalendar() {
      const year = this.currentYear
      const month = this.currentMonth
      
      // 获取当月第一天是星期几
      const firstDay = new Date(year, month - 1, 1).getDay()
      
      // 获取当月天数
      const daysInMonth = new Date(year, month, 0).getDate()
      
      // 获取上月天数
      const prevMonthDays = new Date(year, month - 1, 0).getDate()
      
      // 构建日历数组
      const days = []
      
      // 上月日期
      for (let i = firstDay - 1; i >= 0; i--) {
        days.push({
          day: prevMonthDays - i,
          isOtherMonth: true,
          isToday: false,
          isSelected: false,
          hasSchedule: false
        })
      }
      
      // 当月日期
      const today = new Date()
      for (let i = 1; i <= daysInMonth; i++) {
        const isToday = year === today.getFullYear() && 
                        month === today.getMonth() + 1 && 
                        i === today.getDate()
        
        // 模拟有排班的日期
        const hasSchedule = [5, 8, 12, 15, 18, 22, 25, 28].includes(i)
        
        days.push({
          day: i,
          isOtherMonth: false,
          isToday,
          isSelected: isToday,
          hasSchedule
        })
      }
      
      // 下月日期
      const remainingDays = 42 - days.length
      for (let i = 1; i <= remainingDays; i++) {
        days.push({
          day: i,
          isOtherMonth: true,
          isToday: false,
          isSelected: false,
          hasSchedule: false
        })
      }
      
      this.calendarDays = days
      
      // 默认选中今天
      if (today.getDate() <= daysInMonth) {
        this.selectedDay = today.getDate()
        this.loadDaySchedule(today.getDate())
      }
    },
    
    // 加载排班信息
    loadScheduleInfo() {
      // 实际项目中应该调用API获取排班信息
      // 这里使用模拟数据
    },
    
    // 加载某天的排班详情
    loadDaySchedule(day) {
      // 实际项目中应该调用API获取某天的排班详情
      // 这里使用模拟数据
      
      // 模拟数据：只有特定日期有排班
      const scheduleDays = [5, 8, 12, 15, 18, 22, 25, 28]
      
      if (scheduleDays.includes(day)) {
        this.selectedDaySchedule = [
          { startTime: '08:00', endTime: '12:00', type: '早班', status: 'completed', statusText: '已完成' },
          { startTime: '14:00', endTime: '18:00', type: '午班', status: 'completed', statusText: '已完成' },
          { startTime: '18:00', endTime: '22:00', type: '晚班', status: 'pending', statusText: '待开始' }
        ]
      } else {
        this.selectedDaySchedule = null
      }
    },
    
    // 上一个月
    prevMonth() {
      if (this.currentMonth === 1) {
        this.currentMonth = 12
        this.currentYear--
      } else {
        this.currentMonth--
      }
      this.initCalendar()
    },
    
    // 下一个月
    nextMonth() {
      if (this.currentMonth === 12) {
        this.currentMonth = 1
        this.currentYear++
      } else {
        this.currentMonth++
      }
      this.initCalendar()
    },
    
    // 选择日期
    selectDay(day) {
      if (day.isOtherMonth) return
      
      // 更新选中状态
      this.calendarDays.forEach(item => {
        item.isSelected = false
      })
      day.isSelected = true
      
      this.selectedDay = day.day
      this.loadDaySchedule(day.day)
    },
    
    // 开始工作
    startWork() {
      uni.showModal({
        title: '提示',
        content: '确定要开始工作吗？',
        success: (res) => {
          if (res.confirm) {
            // 实际项目中应该调用API开始工作
            this.scheduleInfo.currentStatus = 'on'
            
            uni.showToast({
              title: '已开始工作',
              icon: 'success'
            })
          }
        }
      })
    },
    
    // 结束工作
    endWork() {
      uni.showModal({
        title: '提示',
        content: '确定要结束工作吗？',
        success: (res) => {
          if (res.confirm) {
            // 实际项目中应该调用API结束工作
            this.scheduleInfo.currentStatus = 'off'
            
            uni.showToast({
              title: '已结束工作',
              icon: 'success'
            })
          }
        }
      })
    },
    
    // 编辑排班
    editSchedule() {
      uni.navigateTo({
        url: `/pages/delivery/profile/schedule-edit?date=${this.selectedDayDate}`
      })
    },
    
    // 切换自动排班
    toggleAutoSchedule(e) {
      this.scheduleSettings.autoSchedule = e.detail.value
      
      // 实际项目中应该调用API更新设置
      uni.showToast({
        title: e.detail.value ? '已开启自动排班' : '已关闭自动排班',
        icon: 'success'
      })
    },
    
    // 切换工作提醒
    toggleWorkReminder(e) {
      this.scheduleSettings.workReminder = e.detail.value
      
      // 实际项目中应该调用API更新设置
      uni.showToast({
        title: e.detail.value ? '已开启工作提醒' : '已关闭工作提醒',
        icon: 'success'
      })
    },
    
    // 切换休息提醒
    toggleRestReminder(e) {
      this.scheduleSettings.restReminder = e.detail.value
      
      // 实际项目中应该调用API更新设置
      uni.showToast({
        title: e.detail.value ? '已开启休息提醒' : '已关闭休息提醒',
        icon: 'success'
      })
    },
    
    // 设置默认工作时段
    setDefaultWorkTime() {
      uni.navigateTo({
        url: '/pages/delivery/profile/work-time-setting'
      })
    },
    
    // 查看所有排班记录
    viewAllRecords() {
      uni.navigateTo({
        url: '/pages/delivery/profile/schedule-record'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.schedule-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 30rpx;
}

// 排班状态卡片
.status-card {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .status-info {
    .status-title {
      font-size: 26rpx;
      color: #666;
      margin-bottom: 10rpx;
    }
    
    .status-value {
      font-size: 36rpx;
      font-weight: bold;
      
      &.on {
        color: #34c759;
      }
      
      &.off {
        color: #8e8e93;
      }
    }
  }
  
  .status-actions {
    .status-btn {
      padding: 15rpx 30rpx;
      border-radius: 30rpx;
      font-size: 28rpx;
      color: #fff;
      
      &.start {
        background-color: #34c759;
      }
      
      &.end {
        background-color: #ff9500;
      }
    }
  }
}

// 工作统计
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

// 本月排班统计
.month-stats {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .month-title {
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
  
  .month-grid {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    
    .month-item {
      width: 48%;
      padding: 25rpx 0;
      text-align: center;
      border-radius: 12rpx;
      background-color: #f8f8f8;
      margin-bottom: 20rpx;
      
      .month-value {
        font-size: 36rpx;
        font-weight: bold;
        color: #ff9500;
        margin-bottom: 10rpx;
      }
      
      .month-label {
        font-size: 24rpx;
        color: #666;
      }
    }
  }
}

// 排班日历
.calendar-section {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .calendar-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30rpx;
    
    .calendar-title {
      font-size: 32rpx;
      font-weight: bold;
    }
    
    .calendar-nav {
      display: flex;
      align-items: center;
      
      .nav-btn {
        width: 60rpx;
        height: 60rpx;
        display: flex;
        justify-content: center;
        align-items: center;
        border-radius: 30rpx;
        background-color: #f8f8f8;
      }
      
      .current-month {
        margin: 0 30rpx;
        font-size: 30rpx;
        font-weight: bold;
      }
    }
  }
  
  .calendar-week {
    display: flex;
    
    .week-day {
      flex: 1;
      text-align: center;
      font-size: 26rpx;
      color: #666;
      padding: 20rpx 0;
    }
  }
  
  .calendar-days {
    display: flex;
    flex-wrap: wrap;
    
    .calendar-day {
      width: 14.28%;
      height: 100rpx;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      position: relative;
      
      .day-number {
        font-size: 28rpx;
        color: #333;
      }
      
      .day-indicator {
        width: 12rpx;
        height: 12rpx;
        background-color: #007aff;
        border-radius: 6rpx;
        margin-top: 8rpx;
      }
      
      &.other-month .day-number {
        color: #ccc;
      }
      
      &.today {
        .day-number {
          color: #007aff;
          font-weight: bold;
        }
      }
      
      &.selected {
        .day-number {
          color: #fff;
          font-weight: bold;
        }
        
        background-color: #007aff;
        border-radius: 50%;
        width: 80rpx;
        height: 80rpx;
        margin: 10rpx;
      }
      
      &.has-schedule .day-indicator {
        background-color: #34c759;
      }
    }
  }
}

// 排班详情
.schedule-detail {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30rpx;
    
    .detail-title {
      font-size: 32rpx;
      font-weight: bold;
    }
    
    .detail-actions {
      .edit-btn {
        padding: 10rpx 20rpx;
        border-radius: 30rpx;
        font-size: 26rpx;
        color: #007aff;
        background-color: rgba(0, 122, 255, 0.1);
      }
    }
  }
  
  .detail-content {
    .schedule-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20rpx 0;
      border-bottom: 1rpx solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .schedule-time {
        font-size: 28rpx;
        color: #333;
        width: 180rpx;
      }
      
      .schedule-type {
        font-size: 26rpx;
        color: #666;
        flex: 1;
        text-align: center;
      }
      
      .schedule-status {
        font-size: 26rpx;
        padding: 6rpx 15rpx;
        border-radius: 30rpx;
        
        &.completed {
          color: #34c759;
          background-color: rgba(52, 199, 89, 0.1);
        }
        
        &.ongoing {
          color: #007aff;
          background-color: rgba(0, 122, 255, 0.1);
        }
        
        &.pending {
          color: #ff9500;
          background-color: rgba(255, 149, 0, 0.1);
        }
      }
    }
  }
}

// 排班设置
.setting-section {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .setting-title {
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
  
  .setting-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .setting-label {
      font-size: 28rpx;
      color: #333;
    }
    
    .setting-value {
      font-size: 28rpx;
      color: #666;
      padding: 10rpx 20rpx;
      background-color: #f8f8f8;
      border-radius: 8rpx;
    }
  }
}

// 排班记录
.record-section {
  margin: 20rpx;
  padding: 30rpx;
  background-color: #fff;
  border-radius: 16rpx;
  
  .record-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30rpx;
    
    .record-title {
      font-size: 32rpx;
      font-weight: bold;
    }
    
    .record-more {
      font-size: 26rpx;
      color: #007aff;
    }
  }
  
  .record-list {
    .record-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20rpx 0;
      border-bottom: 1rpx solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .record-info {
        .record-date {
          font-size: 28rpx;
          color: #333;
          margin-bottom: 8rpx;
        }
        
        .record-time {
          font-size: 24rpx;
          color: #666;
        }
      }
      
      .record-status {
        font-size: 26rpx;
        padding: 6rpx 15rpx;
        border-radius: 30rpx;
        
        &.completed {
          color: #34c759;
          background-color: rgba(52, 199, 89, 0.1);
        }
        
        &.absent {
          color: #ff3b30;
          background-color: rgba(255, 59, 48, 0.1);
        }
      }
    }
  }
}
</style>