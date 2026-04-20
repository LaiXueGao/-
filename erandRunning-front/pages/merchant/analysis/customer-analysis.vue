<template>
  <view class="customer-analysis-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="顾客分析"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    >
      <view slot="right" @click="exportReport">
        <uni-icons type="download" size="20" color="#FFFFFF"></uni-icons>
      </view>
    </uni-nav-bar>
    
    <view class="container">
      <!-- 时间筛选 -->
      <view class="time-filter">
        <scroll-view scroll-x class="time-scroll">
          <view class="time-list">
            <view 
              class="time-item" 
              :class="{ active: currentTimeType === item.value }"
              v-for="(item, index) in timeTypeList" 
              :key="index"
              @click="selectTimeType(item.value)"
            >
              <text class="time-text">{{ item.label }}</text>
            </view>
          </view>
        </scroll-view>
        <view class="custom-time" @click="showDatePicker">
          <uni-icons type="calendar" size="16" color="#999"></uni-icons>
          <text class="custom-time-text">自定义</text>
        </view>
      </view>
      
      <!-- 顾客概览 -->
      <view class="overview-section">
        <view class="overview-card">
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.totalCustomers }}</text>
            <text class="overview-label">总顾客数</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.newCustomers }}</text>
            <text class="overview-label">新增顾客</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.returnRate }}%</text>
            <text class="overview-label">复购率</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">¥{{ overviewData.avgOrderValue }}</text>
            <text class="overview-label">客单价</text>
          </view>
        </view>
      </view>
      
      <!-- 顾客增长趋势 -->
      <view class="trend-section">
        <view class="section-header">
          <text class="section-title">顾客增长趋势</text>
          <view class="chart-tabs">
            <view 
              class="chart-tab" 
              :class="{ active: currentTrendType === 'total' }"
              @click="switchTrendType('total')"
            >
              总顾客
            </view>
            <view 
              class="chart-tab" 
              :class="{ active: currentTrendType === 'new' }"
              @click="switchTrendType('new')"
            >
              新顾客
            </view>
            <view 
              class="chart-tab" 
              :class="{ active: currentTrendType === 'active' }"
              @click="switchTrendType('active')"
            >
              活跃顾客
            </view>
          </view>
        </view>
        <view class="chart-container">
          <canvas canvas-id="trendChart" class="chart-canvas"></canvas>
        </view>
      </view>
      
      <!-- 顾客类型分布 -->
      <view class="customer-type-section">
        <view class="section-header">
          <text class="section-title">顾客类型分布</text>
        </view>
        <view class="chart-container">
          <canvas canvas-id="customerTypeChart" class="chart-canvas"></canvas>
        </view>
        <view class="customer-type-list">
          <view 
            class="customer-type-item" 
            v-for="(item, index) in customerTypeData" 
            :key="index"
          >
            <view class="type-info">
              <view class="type-dot" :style="{ backgroundColor: item.color }"></view>
              <text class="type-name">{{ item.name }}</text>
            </view>
            <view class="type-data">
              <text class="type-count">{{ item.count }}人</text>
              <text class="type-percent">{{ item.percent }}%</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 顾客消费频次分析 -->
      <view class="frequency-section">
        <view class="section-header">
          <text class="section-title">消费频次分析</text>
        </view>
        <view class="frequency-stats">
          <view 
            class="frequency-item" 
            v-for="(item, index) in frequencyData" 
            :key="index"
          >
            <view class="frequency-label">{{ item.label }}</view>
            <view class="frequency-value">{{ item.count }}人</view>
            <view class="frequency-bar">
              <view 
                class="frequency-progress" 
                :style="{ width: item.percent + '%' }"
              ></view>
            </view>
            <view class="frequency-percent">{{ item.percent }}%</view>
          </view>
        </view>
      </view>
      
      <!-- 顾客消费金额分析 -->
      <view class="amount-section">
        <view class="section-header">
          <text class="section-title">消费金额分析</text>
        </view>
        <view class="amount-stats">
          <view 
            class="amount-item" 
            v-for="(item, index) in amountData" 
            :key="index"
          >
            <view class="amount-label">{{ item.label }}</view>
            <view class="amount-value">{{ item.count }}人</view>
            <view class="amount-bar">
              <view 
                class="amount-progress" 
                :style="{ width: item.percent + '%' }"
              ></view>
            </view>
            <view class="amount-percent">{{ item.percent }}%</view>
          </view>
        </view>
      </view>
      
      <!-- 高价值顾客 -->
      <view class="vip-section">
        <view class="section-header">
          <text class="section-title">高价值顾客</text>
          <text class="section-more" @click="goToVipList">查看全部</text>
        </view>
        <view class="vip-list">
          <view 
            class="vip-item" 
            v-for="(item, index) in vipCustomers" 
            :key="index"
            @click="goToCustomerDetail(item.id)"
          >
            <image class="vip-avatar" :src="item.avatar" mode="aspectFill"></image>
            <view class="vip-info">
              <text class="vip-name">{{ item.name }}</text>
              <text class="vip-phone">{{ item.phone }}</text>
            </view>
            <view class="vip-data">
              <text class="vip-orders">{{ item.orders }}单</text>
              <text class="vip-amount">¥{{ item.amount }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 日期选择弹窗 -->
    <uni-popup ref="datePickerPopup" type="bottom">
      <view class="date-picker-popup">
        <view class="popup-header">
          <text class="popup-title">选择时间范围</text>
          <view class="popup-close" @click="closeDatePicker">
            <uni-icons type="close" size="20" color="#999"></uni-icons>
          </view>
        </view>
        <view class="date-picker-content">
          <view class="date-range">
            <view class="date-item">
              <text class="date-label">开始日期</text>
              <picker mode="date" @change="onStartDateChange">
                <view class="date-value">{{ startDate || '请选择' }}</view>
              </picker>
            </view>
            <view class="date-separator">至</view>
            <view class="date-item">
              <text class="date-label">结束日期</text>
              <picker mode="date" @change="onEndDateChange">
                <view class="date-value">{{ endDate || '请选择' }}</view>
              </picker>
            </view>
          </view>
          <view class="popup-buttons">
            <view class="popup-button cancel" @click="closeDatePicker">取消</view>
            <view class="popup-button confirm" @click="confirmDateRange">确定</view>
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
      // 当前时间类型
      currentTimeType: 'today',
      
      // 时间类型列表
      timeTypeList: [
        { label: '今日', value: 'today' },
        { label: '昨日', value: 'yesterday' },
        { label: '本周', value: 'week' },
        { label: '本月', value: 'month' },
        { label: '上月', value: 'lastMonth' }
      ],
      
      // 当前趋势类型
      currentTrendType: 'total',
      
      // 顾客概览数据
      overviewData: {
        totalCustomers: 1258,
        newCustomers: 38,
        returnRate: 42,
        avgOrderValue: '79.56'
      },
      
      // 顾客类型数据
      customerTypeData: [
        { name: '新顾客', count: 38, percent: 30, color: '#FF9900' },
        { name: '回头客', count: 52, percent: 42, color: '#52C41A' },
        { name: '常客', count: 28, percent: 22, color: '#1890FF' },
        { name: '流失顾客', count: 7, percent: 6, color: '#999999' }
      ],
      
      // 消费频次数据
      frequencyData: [
        { label: '1次', count: 38, percent: 30 },
        { label: '2-3次', count: 45, percent: 36 },
        { label: '4-5次', count: 28, percent: 22 },
        { label: '5次以上', count: 14, percent: 12 }
      ],
      
      // 消费金额数据
      amountData: [
        { label: '0-50元', count: 28, percent: 22 },
        { label: '50-100元', count: 65, percent: 52 },
        { label: '100-200元', count: 25, percent: 20 },
        { label: '200元以上', count: 7, percent: 6 }
      ],
      
      // 高价值顾客数据
      vipCustomers: [
        {
          id: '1',
          name: '张先生',
          phone: '138****5678',
          avatar: '/static/images/avatar1.jpg',
          orders: 28,
          amount: '2,580.00'
        },
        {
          id: '2',
          name: '李女士',
          phone: '139****3456',
          avatar: '/static/images/avatar2.jpg',
          orders: 22,
          amount: '1,980.00'
        },
        {
          id: '3',
          name: '王先生',
          phone: '137****7890',
          avatar: '/static/images/avatar3.jpg',
          orders: 18,
          amount: '1,650.00'
        },
        {
          id: '4',
          name: '赵女士',
          phone: '136****2345',
          avatar: '/static/images/avatar4.jpg',
          orders: 15,
          amount: '1,420.00'
        },
        {
          id: '5',
          name: '陈先生',
          phone: '135****6789',
          avatar: '/static/images/avatar5.jpg',
          orders: 12,
          amount: '1,180.00'
        }
      ],
      
      // 自定义日期范围
      startDate: '',
      endDate: ''
    }
  },
  
  onReady() {
    // 绘制图表
    this.$nextTick(() => {
      this.drawTrendChart();
      this.drawCustomerTypeChart();
    });
  },
  
  methods: {
    // 选择时间类型
    selectTimeType(type) {
      this.currentTimeType = type;
      
      // 更新数据
      this.updateData();
      
      // 重新绘制图表
      this.$nextTick(() => {
        this.drawTrendChart();
        this.drawCustomerTypeChart();
      });
    },
    
    // 切换趋势类型
    switchTrendType(type) {
      this.currentTrendType = type;
      
      // 重新绘制图表
      this.$nextTick(() => {
        this.drawTrendChart();
      });
    },
    
    // 更新数据
    updateData() {
      // 根据时间类型生成不同的数据
      const dataMap = {
        'today': {
          totalCustomers: 1258,
          newCustomers: 38,
          returnRate: 42,
          avgOrderValue: '79.56'
        },
        'yesterday': {
          totalCustomers: 1220,
          newCustomers: 32,
          returnRate: 40,
          avgOrderValue: '77.88'
        },
        'week': {
          totalCustomers: 1258,
          newCustomers: 186,
          returnRate: 45,
          avgOrderValue: '78.72'
        },
        'month': {
          totalCustomers: 1258,
          newCustomers: 386,
          returnRate: 48,
          avgOrderValue: '78.88'
        },
        'lastMonth': {
          totalCustomers: 872,
          newCustomers: 298,
          returnRate: 46,
          avgOrderValue: '77.46'
        }
      };
      
      this.overviewData = dataMap[this.currentTimeType] || dataMap['today'];
    },
    
    // 绘制顾客增长趋势图
    drawTrendChart() {
      const ctx = uni.createCanvasContext('trendChart', this);
      
      // 获取画布尺寸
      const query = uni.createSelectorQuery().in(this);
      query.select('.chart-canvas').boundingClientRect(data => {
        if (!data) return;
        
        const width = data.width;
        const height = data.height;
        const padding = 40;
        const chartWidth = width - padding * 2;
        const chartHeight = height - padding * 2;
        
        // 清空画布
        ctx.clearRect(0, 0, width, height);
        
        // 生成模拟数据
        const dataCount = 7;
        let chartData = [];
        let xLabels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
        
        if (this.currentTrendType === 'total') {
          chartData = [1180, 1195, 1210, 1225, 1240, 1250, 1258];
        } else if (this.currentTrendType === 'new') {
          chartData = [25, 28, 32, 30, 35, 40, 38];
        } else {
          chartData = [180, 195, 210, 225, 240, 250, 258];
        }
        
        // 计算最大值
        const maxValue = Math.max(...chartData);
        
        // 绘制坐标轴
        ctx.setStrokeStyle('#E8E8E8');
        ctx.setLineWidth(1);
        
        // Y轴
        ctx.beginPath();
        ctx.moveTo(padding, padding);
        ctx.lineTo(padding, height - padding);
        ctx.stroke();
        
        // X轴
        ctx.beginPath();
        ctx.moveTo(padding, height - padding);
        ctx.lineTo(width - padding, height - padding);
        ctx.stroke();
        
        // 绘制Y轴刻度
        ctx.setFillStyle('#999999');
        ctx.setFontSize(10);
        ctx.setTextAlign('right');
        
        for (let i = 0; i <= 5; i++) {
          const y = padding + (chartHeight / 5) * i;
          const value = Math.round(maxValue * (1 - i / 5));
          
          if (this.currentTrendType === 'total' || this.currentTrendType === 'new') {
            ctx.fillText(`${value}人`, padding - 5, y + 3);
          } else {
            ctx.fillText(`${value}`, padding - 5, y + 3);
          }
          
          // 绘制网格线
          if (i > 0) {
            ctx.setStrokeStyle('#F0F0F0');
            ctx.beginPath();
            ctx.moveTo(padding, y);
            ctx.lineTo(width - padding, y);
            ctx.stroke();
          }
        }
        
        // 绘制X轴刻度
        ctx.setTextAlign('center');
        
        for (let i = 0; i < dataCount; i++) {
          const x = padding + (chartWidth / (dataCount - 1)) * i;
          ctx.fillText(xLabels[i], x, height - padding + 15);
        }
        
        // 绘制折线
        ctx.setStrokeStyle('#FF9900');
        ctx.setLineWidth(2);
        ctx.beginPath();
        
        for (let i = 0; i < dataCount; i++) {
          const x = padding + (chartWidth / (dataCount - 1)) * i;
          const y = height - padding - (chartData[i] / maxValue) * chartHeight;
          
          if (i === 0) {
            ctx.moveTo(x, y);
          } else {
            ctx.lineTo(x, y);
          }
        }
        
        ctx.stroke();
        
        // 绘制数据点
        ctx.setFillStyle('#FF9900');
        for (let i = 0; i < dataCount; i++) {
          const x = padding + (chartWidth / (dataCount - 1)) * i;
          const y = height - padding - (chartData[i] / maxValue) * chartHeight;
          
          ctx.beginPath();
          ctx.arc(x, y, 3, 0, 2 * Math.PI);
          ctx.fill();
        }
        
        ctx.draw();
      }).exec();
    },
    
    // 绘制顾客类型分布图
    drawCustomerTypeChart() {
      const ctx = uni.createCanvasContext('customerTypeChart', this);
      
      // 获取画布尺寸
      const query = uni.createSelectorQuery().in(this);
      query.select('.chart-canvas').boundingClientRect(data => {
        if (!data) return;
        
        const width = data.width;
        const height = data.height;
        const centerX = width / 2;
        const centerY = height / 2;
        const radius = Math.min(width, height) / 3;
        
        // 清空画布
        ctx.clearRect(0, 0, width, height);
        
        // 计算总数
        const totalCount = this.customerTypeData.reduce((sum, item) => sum + item.count, 0);
        
        // 绘制饼图
        let currentAngle = -Math.PI / 2;
        
        this.customerTypeData.forEach(item => {
          const angle = (item.count / totalCount) * 2 * Math.PI;
          
          // 绘制扇形
          ctx.beginPath();
          ctx.moveTo(centerX, centerY);
          ctx.arc(centerX, centerY, radius, currentAngle, currentAngle + angle);
          ctx.closePath();
          ctx.setFillStyle(item.color);
          ctx.fill();
          
          // 绘制百分比文本
          const textAngle = currentAngle + angle / 2;
          const textX = centerX + Math.cos(textAngle) * (radius * 0.7);
          const textY = centerY + Math.sin(textAngle) * (radius * 0.7);
          
          ctx.setFillStyle('#FFFFFF');
          ctx.setFontSize(12);
          ctx.setTextAlign('center');
          ctx.fillText(`${item.percent}%`, textX, textY);
          
          currentAngle += angle;
        });
        
        ctx.draw();
      }).exec();
    },
    
    // 显示日期选择器
    showDatePicker() {
      this.$refs.datePickerPopup.open();
    },
    
    // 关闭日期选择器
    closeDatePicker() {
      this.$refs.datePickerPopup.close();
    },
    
    // 开始日期变化
    onStartDateChange(e) {
      this.startDate = e.detail.value;
    },
    
    // 结束日期变化
    onEndDateChange(e) {
      this.endDate = e.detail.value;
    },
    
    // 确认日期范围
    confirmDateRange() {
      if (!this.startDate || !this.endDate) {
        uni.showToast({
          title: '请选择完整的时间范围',
          icon: 'none'
        });
        return;
      }
      
      // 设置为自定义时间类型
      this.currentTimeType = 'custom';
      
      // 更新数据
      this.updateData();
      
      // 重新绘制图表
      this.$nextTick(() => {
        this.drawTrendChart();
        this.drawCustomerTypeChart();
      });
      
      // 关闭弹窗
      this.closeDatePicker();
      
      uni.showToast({
        title: '时间范围已更新',
        icon: 'success'
      });
    },
    
    // 跳转到高价值顾客列表
    goToVipList() {
      uni.navigateTo({
        url: '/pages/merchant/analysis/vip-list'
      });
    },
    
    // 跳转到顾客详情
    goToCustomerDetail(id) {
      uni.navigateTo({
        url: `/pages/merchant/analysis/customer-detail?id=${id}`
      });
    },
    
    // 导出报表
    exportReport() {
      uni.showLoading({
        title: '导出中...'
      });
      
      // 模拟导出操作
      setTimeout(() => {
        uni.hideLoading();
        uni.showToast({
          title: '报表已导出',
          icon: 'success'
        });
      }, 1500);
    }
  }
}
</script>

<style lang="scss" scoped>
.customer-analysis-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 时间筛选
  .time-filter {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background-color: #fff;
    padding: 15px;
    margin-bottom: 10px;
    
    .time-scroll {
      flex: 1;
      white-space: nowrap;
      
      .time-list {
        display: flex;
        
        .time-item {
          flex-shrink: 0;
          padding: 8px 15px;
          margin-right: 10px;
          background-color: #f5f5f5;
          border-radius: 20px;
          
          &.active {
            background-color: #FF9900;
            
            .time-text {
              color: #fff;
            }
          }
          
          .time-text {
            font-size: 14px;
            color: #333;
          }
        }
      }
    }
    
    .custom-time {
      display: flex;
      align-items: center;
      padding: 8px 12px;
      background-color: #f5f5f5;
      border-radius: 20px;
      margin-left: 10px;
      
      .custom-time-text {
        font-size: 14px;
        color: #333;
        margin-left: 5px;
      }
    }
  }
  
  // 顾客概览
  .overview-section {
    margin: 0 10px 10px;
    
    .overview-card {
      display: flex;
      flex-wrap: wrap;
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      
      .overview-item {
        width: 50%;
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 10px 0;
        
        .overview-value {
          font-size: 18px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .overview-label {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
  
  // 趋势分析
  .trend-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .chart-tabs {
        display: flex;
        background-color: #f5f5f5;
        border-radius: 20px;
        
        .chart-tab {
          padding: 6px 12px;
          font-size: 12px;
          color: #666;
          border-radius: 20px;
          
          &.active {
            background-color: #FF9900;
            color: #fff;
          }
        }
      }
    }
    
    .chart-container {
      padding: 15px;
      
      .chart-canvas {
        width: 100%;
        height: 200px;
      }
    }
  }
  
  // 顾客类型分布
  .customer-type-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-header {
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
    
    .chart-container {
      padding: 15px;
      
      .chart-canvas {
        width: 100%;
        height: 200px;
      }
    }
    
    .customer-type-list {
      padding: 0 15px 15px;
      
      .customer-type-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 10px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .type-info {
          display: flex;
          align-items: center;
          
          .type-dot {
            width: 10px;
            height: 10px;
            border-radius: 50%;
            margin-right: 8px;
          }
          
          .type-name {
            font-size: 14px;
            color: #333;
          }
        }
        
        .type-data {
          text-align: right;
          
          .type-count {
            display: block;
            font-size: 14px;
            font-weight: bold;
            color: #333;
            margin-bottom: 3px;
          }
          
          .type-percent {
            font-size: 12px;
            color: #999;
          }
        }
      }
    }
  }
  
  // 消费频次分析
  .frequency-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-header {
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
    
    .frequency-stats {
      padding: 15px;
      
      .frequency-item {
        display: flex;
        align-items: center;
        margin-bottom: 12px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .frequency-label {
          width: 60px;
          font-size: 14px;
          color: #333;
        }
        
        .frequency-value {
          width: 50px;
          font-size: 14px;
          font-weight: bold;
          color: #333;
        }
        
        .frequency-bar {
          flex: 1;
          height: 8px;
          background-color: #f0f0f0;
          border-radius: 4px;
          margin: 0 10px;
          overflow: hidden;
          
          .frequency-progress {
            height: 100%;
            background-color: #FF9900;
            border-radius: 4px;
          }
        }
        
        .frequency-percent {
          width: 40px;
          font-size: 12px;
          color: #999;
          text-align: right;
        }
      }
    }
  }
  
  // 消费金额分析
  .amount-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-header {
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
    
    .amount-stats {
      padding: 15px;
      
      .amount-item {
        display: flex;
        align-items: center;
        margin-bottom: 12px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .amount-label {
          width: 80px;
          font-size: 14px;
          color: #333;
        }
        
        .amount-value {
          width: 50px;
          font-size: 14px;
          font-weight: bold;
          color: #333;
        }
        
        .amount-bar {
          flex: 1;
          height: 8px;
          background-color: #f0f0f0;
          border-radius: 4px;
          margin: 0 10px;
          overflow: hidden;
          
          .amount-progress {
            height: 100%;
            background-color: #52C41A;
            border-radius: 4px;
          }
        }
        
        .amount-percent {
          width: 40px;
          font-size: 12px;
          color: #999;
          text-align: right;
        }
      }
    }
  }
  
  // 高价值顾客
  .vip-section {
    margin: 0 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .section-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .section-more {
        font-size: 14px;
        color: #999;
      }
    }
    
    .vip-list {
      .vip-item {
        display: flex;
        align-items: center;
        padding: 12px 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .vip-avatar {
          width: 40px;
          height: 40px;
          border-radius: 50%;
          margin-right: 10px;
        }
        
        .vip-info {
          flex: 1;
          
          .vip-name {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 3px;
          }
          
          .vip-phone {
            font-size: 12px;
            color: #999;
          }
        }
        
        .vip-data {
          text-align: right;
          
          .vip-orders {
            display: block;
            font-size: 12px;
            color: #666;
            margin-bottom: 3px;
          }
          
          .vip-amount {
            font-size: 14px;
            font-weight: bold;
            color: #FF9900;
          }
        }
      }
    }
  }
}

// 日期选择弹窗
.date-picker-popup {
  background-color: #fff;
  border-radius: 10px 10px 0 0;
  
  .popup-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 15px;
    border-bottom: 1px solid #f0f0f0;
    
    .popup-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
    }
    
    .popup-close {
      padding: 5px;
    }
  }
  
  .date-picker-content {
    padding: 20px;
    
    .date-range {
      display: flex;
      align-items: center;
      margin-bottom: 20px;
      
      .date-item {
        flex: 1;
        
        .date-label {
          display: block;
          font-size: 14px;
          color: #666;
          margin-bottom: 8px;
        }
        
        .date-value {
          padding: 10px;
          background-color: #f5f5f5;
          border-radius: 4px;
          font-size: 14px;
          color: #333;
          text-align: center;
        }
      }
      
      .date-separator {
        margin: 0 15px;
        font-size: 14px;
        color: #666;
      }
    }
    
    .popup-buttons {
      display: flex;
      
      .popup-button {
        flex: 1;
        padding: 12px;
        text-align: center;
        font-size: 16px;
        border-radius: 4px;
        
        &.cancel {
          background-color: #f5f5f5;
          color: #666;
          margin-right: 10px;
        }
        
        &.confirm {
          background-color: #FF9900;
          color: #fff;
        }
      }
    }
  }
}
</style>