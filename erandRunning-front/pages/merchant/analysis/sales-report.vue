<template>
  <view class="sales-report-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="销售报表"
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
      
      <!-- 数据概览 -->
      <view class="overview-section">
        <view class="overview-card">
          <view class="overview-item">
            <text class="overview-value">¥{{ overviewData.totalSales }}</text>
            <text class="overview-label">总销售额</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.totalOrders }}</text>
            <text class="overview-label">总订单数</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">¥{{ overviewData.avgOrderValue }}</text>
            <text class="overview-label">平均客单价</text>
          </view>
        </view>
      </view>
      
      <!-- 销售趋势图 -->
      <view class="chart-section">
        <view class="chart-header">
          <text class="chart-title">销售趋势</text>
          <view class="chart-tabs">
            <view 
              class="chart-tab" 
              :class="{ active: currentChartType === 'sales' }"
              @click="switchChartType('sales')"
            >
              销售额
            </view>
            <view 
              class="chart-tab" 
              :class="{ active: currentChartType === 'orders' }"
              @click="switchChartType('orders')"
            >
              订单数
            </view>
          </view>
        </view>
        <view class="chart-container">
          <canvas canvas-id="salesChart" class="chart-canvas"></canvas>
        </view>
      </view>
      
      <!-- 分时段销售分析 -->
      <view class="time-analysis-section">
        <view class="section-header">
          <text class="section-title">分时段销售分析</text>
        </view>
        <view class="time-analysis-grid">
          <view 
            class="time-period-item" 
            v-for="(item, index) in timeAnalysisData" 
            :key="index"
          >
            <view class="period-name">{{ item.period }}</view>
            <view class="period-sales">¥{{ item.sales }}</view>
            <view class="period-orders">{{ item.orders }}单</view>
            <view class="period-percent">{{ item.percent }}%</view>
          </view>
        </view>
      </view>
      
      <!-- 商品分类销售分析 -->
      <view class="category-analysis-section">
        <view class="section-header">
          <text class="section-title">商品分类销售分析</text>
        </view>
        <view class="chart-container">
          <canvas canvas-id="categoryChart" class="chart-canvas"></canvas>
        </view>
        <view class="category-list">
          <view 
            class="category-item" 
            v-for="(item, index) in categoryData" 
            :key="index"
          >
            <view class="category-info">
              <view class="category-dot" :style="{ backgroundColor: item.color }"></view>
              <text class="category-name">{{ item.name }}</text>
            </view>
            <view class="category-data">
              <text class="category-sales">¥{{ item.sales }}</text>
              <text class="category-percent">{{ item.percent }}%</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 支付方式分析 -->
      <view class="payment-analysis-section">
        <view class="section-header">
          <text class="section-title">支付方式分析</text>
        </view>
        <view class="payment-list">
          <view 
            class="payment-item" 
            v-for="(item, index) in paymentData" 
            :key="index"
          >
            <view class="payment-icon">
              <image :src="item.icon" class="payment-image"></image>
            </view>
            <view class="payment-info">
              <text class="payment-name">{{ item.name }}</text>
              <text class="payment-count">{{ item.count }}笔</text>
            </view>
            <view class="payment-amount">¥{{ item.amount }}</view>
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
      
      // 当前图表类型
      currentChartType: 'sales',
      
      // 数据概览
      overviewData: {
        totalSales: '12,580.00',
        totalOrders: 158,
        avgOrderValue: '79.62'
      },
      
      // 分时段销售数据
      timeAnalysisData: [
        { period: '早餐', sales: '2,180.00', orders: 28, percent: 17.3 },
        { period: '午餐', sales: '6,580.00', orders: 82, percent: 52.3 },
        { period: '下午茶', sales: '1,280.00', orders: 18, percent: 10.2 },
        { period: '晚餐', sales: '2,540.00', orders: 30, percent: 20.2 }
      ],
      
      // 商品分类数据
      categoryData: [
        { name: '主食', sales: '7,280.00', percent: 57.9, color: '#FF9900' },
        { name: '小吃', sales: '2,860.00', percent: 22.7, color: '#52C41A' },
        { name: '饮品', sales: '1,540.00', percent: 12.2, color: '#1890FF' },
        { name: '汤品', sales: '900.00', percent: 7.2, color: '#722ED1' }
      ],
      
      // 支付方式数据
      paymentData: [
        { 
          name: '微信支付', 
          icon: '/static/images/wechat-pay.png', 
          count: 95, 
          amount: '7,580.00' 
        },
        { 
          name: '支付宝', 
          icon: '/static/images/alipay.png', 
          count: 48, 
          amount: '3,850.00' 
        },
        { 
          name: '银行卡', 
          icon: '/static/images/bank-card.png', 
          count: 15, 
          amount: '1,150.00' 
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
      this.drawSalesChart();
      this.drawCategoryChart();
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
        this.drawSalesChart();
        this.drawCategoryChart();
      });
    },
    
    // 切换图表类型
    switchChartType(type) {
      this.currentChartType = type;
      
      // 重新绘制图表
      this.$nextTick(() => {
        this.drawSalesChart();
      });
    },
    
    // 更新数据
    updateData() {
      // 根据时间类型生成不同的数据
      const dataMap = {
        'today': {
          totalSales: '12,580.00',
          totalOrders: 158,
          avgOrderValue: '79.62'
        },
        'yesterday': {
          totalSales: '10,280.00',
          totalOrders: 132,
          avgOrderValue: '77.88'
        },
        'week': {
          totalSales: '85,640.00',
          totalOrders: 1086,
          avgOrderValue: '78.88'
        },
        'month': {
          totalSales: '342,560.00',
          totalOrders: 4344,
          avgOrderValue: '78.88'
        },
        'lastMonth': {
          totalSales: '298,420.00',
          totalOrders: 3852,
          avgOrderValue: '77.46'
        }
      };
      
      this.overviewData = dataMap[this.currentTimeType] || dataMap['today'];
    },
    
    // 绘制销售趋势图
    drawSalesChart() {
      const ctx = uni.createCanvasContext('salesChart', this);
      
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
        const dataCount = this.currentTimeType === 'today' || this.currentTimeType === 'yesterday' ? 24 : 30;
        let chartData = [];
        let xLabels = [];
        
        if (this.currentTimeType === 'today' || this.currentTimeType === 'yesterday') {
          // 按小时显示
          for (let i = 0; i < dataCount; i++) {
            chartData.push(Math.floor(Math.random() * 500) + 100);
            xLabels.push(`${i}:00`);
          }
        } else if (this.currentTimeType === 'week' || this.currentTimeType === 'lastMonth') {
          // 按天显示
          for (let i = 1; i <= dataCount; i++) {
            chartData.push(Math.floor(Math.random() * 2000) + 1000);
            xLabels.push(`${i}日`);
          }
        } else {
          // 按天显示
          for (let i = 1; i <= dataCount; i++) {
            chartData.push(Math.floor(Math.random() * 2000) + 1000);
            xLabels.push(`${i}日`);
          }
        }
        
        // 如果是订单数，使用不同的数据
        if (this.currentChartType === 'orders') {
          chartData = chartData.map(val => Math.floor(val / 50));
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
          
          if (this.currentChartType === 'sales') {
            ctx.fillText(`¥${value}`, padding - 5, y + 3);
          } else {
            ctx.fillText(`${value}单`, padding - 5, y + 3);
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
        const step = Math.ceil(dataCount / 6);
        
        for (let i = 0; i < dataCount; i += step) {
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
    
    // 绘制商品分类图
    drawCategoryChart() {
      const ctx = uni.createCanvasContext('categoryChart', this);
      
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
        const totalSales = this.categoryData.reduce((sum, item) => {
          return sum + parseFloat(item.sales.replace(',', ''));
        }, 0);
        
        // 绘制饼图
        let currentAngle = -Math.PI / 2;
        
        this.categoryData.forEach(item => {
          const salesValue = parseFloat(item.sales.replace(',', ''));
          const angle = (salesValue / totalSales) * 2 * Math.PI;
          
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
        this.drawSalesChart();
        this.drawCategoryChart();
      });
      
      // 关闭弹窗
      this.closeDatePicker();
      
      uni.showToast({
        title: '时间范围已更新',
        icon: 'success'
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
.sales-report-page {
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
  
  // 数据概览
  .overview-section {
    margin: 0 10px 10px;
    
    .overview-card {
      display: flex;
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      
      .overview-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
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
  
  // 图表区域
  .chart-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .chart-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .chart-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .chart-tabs {
        display: flex;
        background-color: #f5f5f5;
        border-radius: 20px;
        
        .chart-tab {
          padding: 6px 15px;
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
  
  // 分时段销售分析
  .time-analysis-section {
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
    
    .time-analysis-grid {
      display: flex;
      padding: 15px;
      
      .time-period-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .period-name {
          font-size: 14px;
          color: #333;
          margin-bottom: 5px;
        }
        
        .period-sales {
          font-size: 16px;
          font-weight: bold;
          color: #FF9900;
          margin-bottom: 3px;
        }
        
        .period-orders {
          font-size: 12px;
          color: #999;
          margin-bottom: 3px;
        }
        
        .period-percent {
          font-size: 12px;
          color: #666;
        }
      }
    }
  }
  
  // 商品分类销售分析
  .category-analysis-section {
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
    
    .category-list {
      padding: 0 15px 15px;
      
      .category-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 10px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .category-info {
          display: flex;
          align-items: center;
          
          .category-dot {
            width: 10px;
            height: 10px;
            border-radius: 50%;
            margin-right: 8px;
          }
          
          .category-name {
            font-size: 14px;
            color: #333;
          }
        }
        
        .category-data {
          text-align: right;
          
          .category-sales {
            display: block;
            font-size: 14px;
            font-weight: bold;
            color: #333;
            margin-bottom: 3px;
          }
          
          .category-percent {
            font-size: 12px;
            color: #999;
          }
        }
      }
    }
  }
  
  // 支付方式分析
  .payment-analysis-section {
    margin: 0 10px;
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
    
    .payment-list {
      .payment-item {
        display: flex;
        align-items: center;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .payment-icon {
          width: 40px;
          height: 40px;
          margin-right: 12px;
          
          .payment-image {
            width: 100%;
            height: 100%;
          }
        }
        
        .payment-info {
          flex: 1;
          
          .payment-name {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 3px;
          }
          
          .payment-count {
            font-size: 12px;
            color: #999;
          }
        }
        
        .payment-amount {
          font-size: 16px;
          font-weight: bold;
          color: #FF9900;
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