<template>
  <view class="data-analysis-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="数据分析"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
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
      </view>
      
      <!-- 核心数据卡片 -->
      <view class="core-data-section">
        <view class="data-card">
          <view class="data-item">
            <text class="data-value">¥{{ coreData.turnover }}</text>
            <text class="data-label">营业额</text>
            <view class="data-trend" :class="coreData.turnoverTrend >= 0 ? 'up' : 'down'">
              <uni-icons 
                :type="coreData.turnoverTrend >= 0 ? 'up' : 'down'" 
                size="12" 
                :color="coreData.turnoverTrend >= 0 ? '#52C41A' : '#FF4D4F'"
              ></uni-icons>
              <text class="trend-text">{{ Math.abs(coreData.turnoverTrend) }}%</text>
            </view>
          </view>
          <view class="data-item">
            <text class="data-value">{{ coreData.orderCount }}</text>
            <text class="data-label">订单数</text>
            <view class="data-trend" :class="coreData.orderTrend >= 0 ? 'up' : 'down'">
              <uni-icons 
                :type="coreData.orderTrend >= 0 ? 'up' : 'down'" 
                size="12" 
                :color="coreData.orderTrend >= 0 ? '#52C41A' : '#FF4D4F'"
              ></uni-icons>
              <text class="trend-text">{{ Math.abs(coreData.orderTrend) }}%</text>
            </view>
          </view>
          <view class="data-item">
            <text class="data-value">¥{{ coreData.avgOrderValue }}</text>
            <text class="data-label">客单价</text>
            <view class="data-trend" :class="coreData.avgOrderTrend >= 0 ? 'up' : 'down'">
              <uni-icons 
                :type="coreData.avgOrderTrend >= 0 ? 'up' : 'down'" 
                size="12" 
                :color="coreData.avgOrderTrend >= 0 ? '#52C41A' : '#FF4D4F'"
              ></uni-icons>
              <text class="trend-text">{{ Math.abs(coreData.avgOrderTrend) }}%</text>
            </view>
          </view>
          <view class="data-item">
            <text class="data-value">{{ coreData.customerCount }}</text>
            <text class="data-label">顾客数</text>
            <view class="data-trend" :class="coreData.customerTrend >= 0 ? 'up' : 'down'">
              <uni-icons 
                :type="coreData.customerTrend >= 0 ? 'up' : 'down'" 
                size="12" 
                :color="coreData.customerTrend >= 0 ? '#52C41A' : '#FF4D4F'"
              ></uni-icons>
              <text class="trend-text">{{ Math.abs(coreData.customerTrend) }}%</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 营业额趋势图 -->
      <view class="chart-section">
        <view class="chart-header">
          <text class="chart-title">营业额趋势</text>
          <view class="chart-legend">
            <view class="legend-item">
              <view class="legend-dot" style="background-color: #FF9900;"></view>
              <text class="legend-text">营业额</text>
            </view>
            <view class="legend-item">
              <view class="legend-dot" style="background-color: #52C41A;"></view>
              <text class="legend-text">订单数</text>
            </view>
          </view>
        </view>
        <view class="chart-container">
          <canvas canvas-id="turnoverChart" class="chart-canvas"></canvas>
        </view>
      </view>
      
      <!-- 商品销售排行 -->
      <view class="ranking-section">
        <view class="section-header">
          <text class="section-title">商品销售排行</text>
          <text class="section-more" @click="goToProductRanking">查看更多</text>
        </view>
        <view class="ranking-list">
          <view 
            class="ranking-item" 
            v-for="(item, index) in productRanking" 
            :key="index"
            @click="goToProductDetail(item.id)"
          >
            <view class="ranking-num" :class="{ 'top-three': index < 3 }">{{ index + 1 }}</view>
            <image class="product-image" :src="item.image" mode="aspectFill"></image>
            <view class="product-info">
              <text class="product-name">{{ item.name }}</text>
              <text class="product-sales">销量: {{ item.sales }}</text>
            </view>
            <text class="product-amount">¥{{ item.amount }}</text>
          </view>
        </view>
      </view>
      
      <!-- 订单状态分布 -->
      <view class="distribution-section">
        <view class="section-header">
          <text class="section-title">订单状态分布</text>
        </view>
        <view class="chart-container">
          <canvas canvas-id="orderDistributionChart" class="chart-canvas"></canvas>
        </view>
        <view class="distribution-legend">
          <view 
            class="legend-item" 
            v-for="(item, index) in orderDistribution" 
            :key="index"
          >
            <view class="legend-dot" :style="{ backgroundColor: item.color }"></view>
            <text class="legend-text">{{ item.name }}: {{ item.count }}单</text>
          </view>
        </view>
      </view>
      
      <!-- 快捷入口 -->
      <view class="shortcut-section">
        <view class="section-header">
          <text class="section-title">快捷入口</text>
        </view>
        <view class="shortcut-grid">
          <view class="shortcut-item" @click="goToPage('sales-report')">
            <view class="shortcut-icon sales"></view>
            <text class="shortcut-text">销售报表</text>
          </view>
          <view class="shortcut-item" @click="goToPage('product-analysis')">
            <view class="shortcut-icon product"></view>
            <text class="shortcut-text">商品分析</text>
          </view>
          <view class="shortcut-item" @click="goToPage('customer-analysis')">
            <view class="shortcut-icon customer"></view>
            <text class="shortcut-text">顾客分析</text>
          </view>
          <view class="shortcut-item" @click="goToPage('finance-report')">
            <view class="shortcut-icon finance"></view>
            <text class="shortcut-text">财务报表</text>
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
      
      // 核心数据
      coreData: {
        turnover: '3,580.00',
        turnoverTrend: 12.5,
        orderCount: 45,
        orderTrend: 8.3,
        avgOrderValue: '79.56',
        avgOrderTrend: -3.2,
        customerCount: 38,
        customerTrend: 15.7
      },
      
      // 商品销售排行
      productRanking: [
        {
          id: '1',
          name: '招牌牛肉面',
          image: '/static/images/product1.jpg',
          sales: 128,
          amount: '2,560.00'
        },
        {
          id: '2',
          name: '香辣鸡排饭',
          image: '/static/images/product2.jpg',
          sales: 96,
          amount: '1,920.00'
        },
        {
          id: '3',
          name: '鲜虾云吞面',
          image: '/static/images/product3.jpg',
          sales: 82,
          amount: '1,640.00'
        },
        {
          id: '4',
          name: '酸辣土豆丝',
          image: '/static/images/product4.jpg',
          sales: 65,
          amount: '975.00'
        },
        {
          id: '5',
          name: '番茄鸡蛋面',
          image: '/static/images/product5.jpg',
          sales: 58,
          amount: '870.00'
        }
      ],
      
      // 订单状态分布
      orderDistribution: [
        { name: '已完成', count: 156, color: '#52C41A' },
        { name: '配送中', count: 24, color: '#1890FF' },
        { name: '待接单', count: 12, color: '#FF9900' },
        { name: '已取消', count: 8, color: '#999999' }
      ]
    }
  },
  
  onReady() {
    // 绘制图表
    this.$nextTick(() => {
      this.drawTurnoverChart();
      this.drawOrderDistributionChart();
    });
  },
  
  methods: {
    // 选择时间类型
    selectTimeType(type) {
      this.currentTimeType = type;
      
      // 更新数据
      this.updateCoreData();
      
      // 重新绘制图表
      this.$nextTick(() => {
        this.drawTurnoverChart();
        this.drawOrderDistributionChart();
      });
    },
    
    // 更新核心数据
    updateCoreData() {
      // 根据时间类型生成不同的数据
      const dataMap = {
        'today': {
          turnover: '3,580.00',
          turnoverTrend: 12.5,
          orderCount: 45,
          orderTrend: 8.3,
          avgOrderValue: '79.56',
          avgOrderTrend: -3.2,
          customerCount: 38,
          customerTrend: 15.7
        },
        'yesterday': {
          turnover: '3,180.00',
          turnoverTrend: -5.2,
          orderCount: 41,
          orderTrend: -2.1,
          avgOrderValue: '77.56',
          avgOrderTrend: 1.8,
          customerCount: 35,
          customerTrend: -4.3
        },
        'week': {
          turnover: '24,560.00',
          turnoverTrend: 18.7,
          orderCount: 312,
          orderTrend: 12.4,
          avgOrderValue: '78.72',
          avgOrderTrend: 2.3,
          customerCount: 256,
          customerTrend: 22.1
        },
        'month': {
          turnover: '98,240.00',
          turnoverTrend: 25.3,
          orderCount: 1248,
          orderTrend: 18.6,
          avgOrderValue: '78.72',
          avgOrderTrend: 1.5,
          customerCount: 1024,
          customerTrend: 28.9
        },
        'lastMonth': {
          turnover: '78,420.00',
          turnoverTrend: -8.5,
          orderCount: 1052,
          orderTrend: -5.2,
          avgOrderValue: '74.54',
          avgOrderTrend: -2.7,
          customerCount: 896,
          customerTrend: -10.3
        }
      };
      
      this.coreData = dataMap[this.currentTimeType] || dataMap['today'];
    },
    
    // 绘制营业额趋势图
    drawTurnoverChart() {
      const ctx = uni.createCanvasContext('turnoverChart', this);
      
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
        const turnoverData = [1200, 1800, 1500, 2200, 2800, 2400, 3200];
        const orderData = [15, 22, 18, 28, 35, 30, 40];
        
        // 计算最大值
        const maxTurnover = Math.max(...turnoverData);
        const maxOrder = Math.max(...orderData);
        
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
          const value = Math.round(maxTurnover * (1 - i / 5));
          ctx.fillText(`¥${value}`, padding - 5, y + 3);
          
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
        const xLabels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
        
        for (let i = 0; i < dataCount; i++) {
          const x = padding + (chartWidth / (dataCount - 1)) * i;
          ctx.fillText(xLabels[i], x, height - padding + 15);
        }
        
        // 绘制营业额折线
        ctx.setStrokeStyle('#FF9900');
        ctx.setLineWidth(2);
        ctx.beginPath();
        
        for (let i = 0; i < dataCount; i++) {
          const x = padding + (chartWidth / (dataCount - 1)) * i;
          const y = height - padding - (turnoverData[i] / maxTurnover) * chartHeight;
          
          if (i === 0) {
            ctx.moveTo(x, y);
          } else {
            ctx.lineTo(x, y);
          }
        }
        
        ctx.stroke();
        
        // 绘制营业额数据点
        ctx.setFillStyle('#FF9900');
        for (let i = 0; i < dataCount; i++) {
          const x = padding + (chartWidth / (dataCount - 1)) * i;
          const y = height - padding - (turnoverData[i] / maxTurnover) * chartHeight;
          
          ctx.beginPath();
          ctx.arc(x, y, 4, 0, 2 * Math.PI);
          ctx.fill();
        }
        
        // 绘制订单数折线
        ctx.setStrokeStyle('#52C41A');
        ctx.setLineWidth(2);
        ctx.beginPath();
        
        for (let i = 0; i < dataCount; i++) {
          const x = padding + (chartWidth / (dataCount - 1)) * i;
          const y = height - padding - (orderData[i] / maxOrder) * chartHeight;
          
          if (i === 0) {
            ctx.moveTo(x, y);
          } else {
            ctx.lineTo(x, y);
          }
        }
        
        ctx.stroke();
        
        // 绘制订单数数据点
        ctx.setFillStyle('#52C41A');
        for (let i = 0; i < dataCount; i++) {
          const x = padding + (chartWidth / (dataCount - 1)) * i;
          const y = height - padding - (orderData[i] / maxOrder) * chartHeight;
          
          ctx.beginPath();
          ctx.arc(x, y, 4, 0, 2 * Math.PI);
          ctx.fill();
        }
        
        ctx.draw();
      }).exec();
    },
    
    // 绘制订单状态分布图
    drawOrderDistributionChart() {
      const ctx = uni.createCanvasContext('orderDistributionChart', this);
      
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
        const totalCount = this.orderDistribution.reduce((sum, item) => sum + item.count, 0);
        
        // 绘制饼图
        let currentAngle = -Math.PI / 2;
        
        this.orderDistribution.forEach(item => {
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
          const percentage = Math.round((item.count / totalCount) * 100);
          
          ctx.setFillStyle('#FFFFFF');
          ctx.setFontSize(12);
          ctx.setTextAlign('center');
          ctx.fillText(`${percentage}%`, textX, textY);
          
          currentAngle += angle;
        });
        
        ctx.draw();
      }).exec();
    },
    
    // 跳转到商品排行页面
    goToProductRanking() {
      uni.navigateTo({
        url: '/pages/merchant/analysis/product-ranking'
      });
    },
    
    // 跳转到商品详情
    goToProductDetail(id) {
      uni.navigateTo({
        url: `/pages/merchant/goods/detail?id=${id}`
      });
    },
    
    // 跳转到指定页面
    goToPage(page) {
      const pageMap = {
        'sales-report': '/pages/merchant/analysis/sales-report',
        'product-analysis': '/pages/merchant/analysis/product-analysis',
        'customer-analysis': '/pages/merchant/analysis/customer-analysis',
        'finance-report': '/pages/merchant/analysis/finance-report'
      };
      
      if (pageMap[page]) {
        uni.navigateTo({
          url: pageMap[page]
        });
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.data-analysis-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 时间筛选
  .time-filter {
    background-color: #fff;
    padding: 15px;
    margin-bottom: 10px;
    
    .time-scroll {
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
  }
  
  // 核心数据卡片
  .core-data-section {
    margin: 0 10px 10px;
    
    .data-card {
      display: flex;
      flex-wrap: wrap;
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      
      .data-item {
        width: 50%;
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 10px 0;
        
        .data-value {
          font-size: 18px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .data-label {
          font-size: 12px;
          color: #999;
          margin-bottom: 5px;
        }
        
        .data-trend {
          display: flex;
          align-items: center;
          
          &.up {
            .trend-text {
              color: #52C41A;
            }
          }
          
          &.down {
            .trend-text {
              color: #FF4D4F;
            }
          }
          
          .trend-text {
            font-size: 12px;
            margin-left: 2px;
          }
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
      
      .chart-legend {
        display: flex;
        
        .legend-item {
          display: flex;
          align-items: center;
          margin-left: 15px;
          
          &:first-child {
            margin-left: 0;
          }
          
          .legend-dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            margin-right: 5px;
          }
          
          .legend-text {
            font-size: 12px;
            color: #666;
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
  
  // 排行区域
  .ranking-section {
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
      
      .section-more {
        font-size: 14px;
        color: #999;
      }
    }
    
    .ranking-list {
      .ranking-item {
        display: flex;
        align-items: center;
        padding: 12px 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .ranking-num {
          width: 24px;
          height: 24px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          color: #999;
          margin-right: 10px;
          
          &.top-three {
            background-color: #FF9900;
            color: #fff;
            border-radius: 50%;
          }
        }
        
        .product-image {
          width: 40px;
          height: 40px;
          border-radius: 4px;
          margin-right: 10px;
        }
        
        .product-info {
          flex: 1;
          
          .product-name {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 3px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
          
          .product-sales {
            font-size: 12px;
            color: #999;
          }
        }
        
        .product-amount {
          font-size: 14px;
          font-weight: bold;
          color: #FF9900;
        }
      }
    }
  }
  
  // 分布区域
  .distribution-section {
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
    
    .distribution-legend {
      display: flex;
      flex-wrap: wrap;
      padding: 0 15px 15px;
      
      .legend-item {
        display: flex;
        align-items: center;
        width: 50%;
        margin-bottom: 8px;
        
        .legend-dot {
          width: 8px;
          height: 8px;
          border-radius: 50%;
          margin-right: 5px;
        }
        
        .legend-text {
          font-size: 12px;
          color: #666;
        }
      }
    }
  }
  
  // 快捷入口
  .shortcut-section {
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
    
    .shortcut-grid {
      display: flex;
      flex-wrap: wrap;
      padding: 15px 0;
      
      .shortcut-item {
        width: 25%;
        display: flex;
        flex-direction: column;
        align-items: center;
        margin-bottom: 15px;
        
        .shortcut-icon {
          width: 40px;
          height: 40px;
          border-radius: 8px;
          margin-bottom: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
          
          &.sales {
            background-color: rgba(255, 153, 0, 0.1);
            
            &::before {
              content: '';
              width: 20px;
              height: 20px;
              background-color: #FF9900;
              mask: url('/static/icons/chart.svg') no-repeat center;
              mask-size: contain;
              -webkit-mask: url('/static/icons/chart.svg') no-repeat center;
              -webkit-mask-size: contain;
            }
          }
          
          &.product {
            background-color: rgba(82, 196, 26, 0.1);
            
            &::before {
              content: '';
              width: 20px;
              height: 20px;
              background-color: #52C41A;
              mask: url('/static/icons/product.svg') no-repeat center;
              mask-size: contain;
              -webkit-mask: url('/static/icons/product.svg') no-repeat center;
              -webkit-mask-size: contain;
            }
          }
          
          &.customer {
            background-color: rgba(24, 144, 255, 0.1);
            
            &::before {
              content: '';
              width: 20px;
              height: 20px;
              background-color: #1890FF;
              mask: url('/static/icons/user.svg') no-repeat center;
              mask-size: contain;
              -webkit-mask: url('/static/icons/user.svg') no-repeat center;
              -webkit-mask-size: contain;
            }
          }
          
          &.finance {
            background-color: rgba(245, 34, 45, 0.1);
            
            &::before {
              content: '';
              width: 20px;
              height: 20px;
              background-color: #F5222D;
              mask: url('/static/icons/money.svg') no-repeat center;
              mask-size: contain;
              -webkit-mask: url('/static/icons/money.svg') no-repeat center;
              -webkit-mask-size: contain;
            }
          }
        }
        
        .shortcut-text {
          font-size: 12px;
          color: #333;
        }
      }
    }
  }
}
</style>