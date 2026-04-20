<template>
  <view class="product-analysis-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="商品分析"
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
      
      <!-- 商品概览 -->
      <view class="overview-section">
        <view class="overview-card">
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.totalProducts }}</text>
            <text class="overview-label">商品总数</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.soldProducts }}</text>
            <text class="overview-label">售出商品</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.soldRate }}%</text>
            <text class="overview-label">售出率</text>
          </view>
        </view>
      </view>
      
      <!-- 商品分类销售分析 -->
      <view class="category-analysis-section">
        <view class="section-header">
          <text class="section-title">分类销售分析</text>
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
      
      <!-- 商品销售排行 -->
      <view class="ranking-section">
        <view class="section-header">
          <text class="section-title">商品销售排行</text>
          <view class="ranking-tabs">
            <view 
              class="ranking-tab" 
              :class="{ active: currentRankingType === 'sales' }"
              @click="switchRankingType('sales')"
            >
              按销量
            </view>
            <view 
              class="ranking-tab" 
              :class="{ active: currentRankingType === 'amount' }"
              @click="switchRankingType('amount')"
            >
              按销售额
            </view>
          </view>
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
              <text class="product-category">{{ item.category }}</text>
            </view>
            <view class="product-data">
              <text class="product-sales" v-if="currentRankingType === 'sales'">{{ item.sales }}件</text>
              <text class="product-amount" v-else>¥{{ item.amount }}</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 商品库存分析 -->
      <view class="inventory-analysis-section">
        <view class="section-header">
          <text class="section-title">库存分析</text>
        </view>
        <view class="inventory-stats">
          <view class="inventory-item">
            <view class="inventory-label">充足</view>
            <view class="inventory-value">{{ inventoryStats.sufficient }}种</view>
            <view class="inventory-percent">{{ inventoryStats.sufficientPercent }}%</view>
          </view>
          <view class="inventory-item">
            <view class="inventory-label">偏低</view>
            <view class="inventory-value">{{ inventoryStats.low }}种</view>
            <view class="inventory-percent">{{ inventoryStats.lowPercent }}%</view>
          </view>
          <view class="inventory-item">
            <view class="inventory-label">缺货</view>
            <view class="inventory-value">{{ inventoryStats.outOfStock }}种</view>
            <view class="inventory-percent">{{ inventoryStats.outOfStockPercent }}%</view>
          </view>
        </view>
        <view class="inventory-chart-container">
          <canvas canvas-id="inventoryChart" class="inventory-chart"></canvas>
        </view>
      </view>
      
      <!-- 商品评价分析 -->
      <view class="review-analysis-section">
        <view class="section-header">
          <text class="section-title">评价分析</text>
        </view>
        <view class="review-stats">
          <view class="review-score">
            <text class="score-value">{{ reviewStats.avgScore }}</text>
            <view class="score-stars">
              <uni-icons 
                v-for="i in 5" 
                :key="i" 
                :type="i <= reviewStats.avgScore ? 'star-filled' : 'star'" 
                size="14" 
                :color="i <= reviewStats.avgScore ? '#FFD700' : '#ddd'"
              ></uni-icons>
            </view>
            <text class="score-label">平均评分</text>
          </view>
          <view class="review-distribution">
            <view 
              class="distribution-item" 
              v-for="(item, index) in reviewDistribution" 
              :key="index"
            >
              <text class="distribution-label">{{ item.label }}星</text>
              <view class="distribution-bar">
                <view 
                  class="distribution-progress" 
                  :style="{ width: item.percent + '%' }"
                ></view>
              </view>
              <text class="distribution-count">{{ item.count }}</text>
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
      
      // 当前排行类型
      currentRankingType: 'sales',
      
      // 商品概览数据
      overviewData: {
        totalProducts: 48,
        soldProducts: 32,
        soldRate: 67
      },
      
      // 商品分类数据
      categoryData: [
        { name: '主食', sales: '18,560.00', percent: 58.5, color: '#FF9900' },
        { name: '小吃', sales: '7,280.00', percent: 23.0, color: '#52C41A' },
        { name: '饮品', sales: '3,920.00', percent: 12.4, color: '#1890FF' },
        { name: '汤品', sales: '1,840.00', percent: 5.8, color: '#722ED1' },
        { name: '其他', sales: '60.00', percent: 0.3, color: '#999999' }
      ],
      
      // 商品销售排行数据
      productRanking: [
        {
          id: '1',
          name: '招牌牛肉面',
          category: '主食',
          image: '/static/images/product1.jpg',
          sales: 128,
          amount: '2,560.00'
        },
        {
          id: '2',
          name: '香辣鸡排饭',
          category: '主食',
          image: '/static/images/product2.jpg',
          sales: 96,
          amount: '1,920.00'
        },
        {
          id: '3',
          name: '鲜虾云吞面',
          category: '主食',
          image: '/static/images/product3.jpg',
          sales: 82,
          amount: '1,640.00'
        },
        {
          id: '4',
          name: '酸辣土豆丝',
          category: '小吃',
          image: '/static/images/product4.jpg',
          sales: 65,
          amount: '975.00'
        },
        {
          id: '5',
          name: '番茄鸡蛋面',
          category: '主食',
          image: '/static/images/product5.jpg',
          sales: 58,
          amount: '870.00'
        }
      ],
      
      // 库存统计数据
      inventoryStats: {
        sufficient: 32,
        sufficientPercent: 67,
        low: 12,
        lowPercent: 25,
        outOfStock: 4,
        outOfStockPercent: 8
      },
      
      // 评价统计数据
      reviewStats: {
        avgScore: 4.6
      },
      
      // 评价分布数据
      reviewDistribution: [
        { label: '5', count: 156, percent: 78 },
        { label: '4', count: 28, percent: 14 },
        { label: '3', count: 10, percent: 5 },
        { label: '2', count: 4, percent: 2 },
        { label: '1', count: 2, percent: 1 }
      ],
      
      // 自定义日期范围
      startDate: '',
      endDate: ''
    }
  },
  
  onReady() {
    // 绘制图表
    this.$nextTick(() => {
      this.drawCategoryChart();
      this.drawInventoryChart();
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
        this.drawCategoryChart();
        this.drawInventoryChart();
      });
    },
    
    // 切换排行类型
    switchRankingType(type) {
      this.currentRankingType = type;
      
      // 更新排行数据
      this.updateRankingData();
    },
    
    // 更新数据
    updateData() {
      // 根据时间类型生成不同的数据
      const dataMap = {
        'today': {
          totalProducts: 48,
          soldProducts: 32,
          soldRate: 67
        },
        'yesterday': {
          totalProducts: 48,
          soldProducts: 28,
          soldRate: 58
        },
        'week': {
          totalProducts: 48,
          soldProducts: 45,
          soldRate: 94
        },
        'month': {
          totalProducts: 48,
          soldProducts: 46,
          soldRate: 96
        },
        'lastMonth': {
          totalProducts: 48,
          soldProducts: 44,
          soldRate: 92
        }
      };
      
      this.overviewData = dataMap[this.currentTimeType] || dataMap['today'];
    },
    
    // 更新排行数据
    updateRankingData() {
      // 根据排行类型重新排序
      if (this.currentRankingType === 'amount') {
        this.productRanking.sort((a, b) => {
          const amountA = parseFloat(a.amount.replace(',', ''));
          const amountB = parseFloat(b.amount.replace(',', ''));
          return amountB - amountA;
        });
      } else {
        this.productRanking.sort((a, b) => b.sales - a.sales);
      }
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
    
    // 绘制库存分析图
    drawInventoryChart() {
      const ctx = uni.createCanvasContext('inventoryChart', this);
      
      // 获取画布尺寸
      const query = uni.createSelectorQuery().in(this);
      query.select('.inventory-chart').boundingClientRect(data => {
        if (!data) return;
        
        const width = data.width;
        const height = data.height;
        const padding = 40;
        const chartWidth = width - padding * 2;
        const chartHeight = height - padding * 2;
        
        // 清空画布
        ctx.clearRect(0, 0, width, height);
        
        // 库存数据
        const inventoryData = [
          { label: '充足', value: this.inventoryStats.sufficientPercent, color: '#52C41A' },
          { label: '偏低', value: this.inventoryStats.lowPercent, color: '#FF9900' },
          { label: '缺货', value: this.inventoryStats.outOfStockPercent, color: '#FF4D4F' }
        ];
        
        // 绘制柱状图
        const barWidth = chartWidth / (inventoryData.length * 2);
        const barGap = barWidth;
        
        inventoryData.forEach((item, index) => {
          const x = padding + barGap + index * (barWidth + barGap);
          const barHeight = (item.value / 100) * chartHeight;
          const y = height - padding - barHeight;
          
          // 绘制柱子
          ctx.setFillStyle(item.color);
          ctx.fillRect(x, y, barWidth, barHeight);
          
          // 绘制标签
          ctx.setFillStyle('#666');
          ctx.setFontSize(12);
          ctx.setTextAlign('center');
          ctx.fillText(item.label, x + barWidth / 2, height - padding + 15);
          
          // 绘制数值
          ctx.fillText(`${item.value}%`, x + barWidth / 2, y - 5);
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
        this.drawCategoryChart();
        this.drawInventoryChart();
      });
      
      // 关闭弹窗
      this.closeDatePicker();
      
      uni.showToast({
        title: '时间范围已更新',
        icon: 'success'
      });
    },
    
    // 跳转到商品详情
    goToProductDetail(id) {
      uni.navigateTo({
        url: `/pages/merchant/goods/detail?id=${id}`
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
.product-analysis-page {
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
  
  // 商品概览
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
  
  // 商品销售排行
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
      
      .ranking-tabs {
        display: flex;
        background-color: #f5f5f5;
        border-radius: 20px;
        
        .ranking-tab {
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
          
          .product-category {
            font-size: 12px;
            color: #999;
          }
        }
        
        .product-data {
          text-align: right;
          
          .product-sales,
          .product-amount {
            font-size: 14px;
            font-weight: bold;
            color: #FF9900;
          }
        }
      }
    }
  }
  
  // 库存分析
  .inventory-analysis-section {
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
    
    .inventory-stats {
      display: flex;
      padding: 15px;
      
      .inventory-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .inventory-label {
          font-size: 14px;
          color: #333;
          margin-bottom: 5px;
        }
        
        .inventory-value {
          font-size: 16px;
          font-weight: bold;
          color: #333;
          margin-bottom: 3px;
        }
        
        .inventory-percent {
          font-size: 12px;
          color: #999;
        }
      }
    }
    
    .inventory-chart-container {
      padding: 0 15px 15px;
      
      .inventory-chart {
        width: 100%;
        height: 150px;
      }
    }
  }
  
  // 评价分析
  .review-analysis-section {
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
    
    .review-stats {
      padding: 15px;
      
      .review-score {
        display: flex;
        flex-direction: column;
        align-items: center;
        margin-bottom: 20px;
        
        .score-value {
          font-size: 36px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .score-stars {
          display: flex;
          margin-bottom: 5px;
        }
        
        .score-label {
          font-size: 14px;
          color: #999;
        }
      }
      
      .review-distribution {
        .distribution-item {
          display: flex;
          align-items: center;
          margin-bottom: 8px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .distribution-label {
            width: 30px;
            font-size: 12px;
            color: #666;
          }
          
          .distribution-bar {
            flex: 1;
            height: 8px;
            background-color: #f0f0f0;
            border-radius: 4px;
            margin: 0 10px;
            overflow: hidden;
            
            .distribution-progress {
              height: 100%;
              background-color: #FFD700;
              border-radius: 4px;
            }
          }
          
          .distribution-count {
            width: 30px;
            font-size: 12px;
            color: #666;
            text-align: right;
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