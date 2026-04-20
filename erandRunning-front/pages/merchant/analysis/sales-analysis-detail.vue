<template>
  <view class="sales-analysis-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="销售分析详情"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    >
      <view slot="left" @click="goBack">
        <uni-icons type="arrowleft" size="20" color="#FFFFFF"></uni-icons>
      </view>
      <view slot="right" @click="exportReport">
        <uni-icons type="download" size="20" color="#FFFFFF"></uni-icons>
      </view>
    </uni-nav-bar>
    
    <view class="container">
      <!-- 时间筛选 -->
      <view class="time-filter-section">
        <view class="time-filter">
          <text 
            class="time-item" 
            :class="{ active: currentTimeType === item.value }"
            v-for="(item, index) in timeTypeList" 
            :key="index"
            @click="selectTimeType(item.value)"
          >
            {{ item.label }}
          </text>
        </view>
        <view class="custom-time" @click="showDatePicker">
          <text class="custom-time-text">{{ customTimeText }}</text>
          <uni-icons type="calendar" size="16" color="#999"></uni-icons>
        </view>
      </view>
      
      <!-- 核心数据 -->
      <view class="core-data-section">
        <view class="section-header">
          <text class="section-title">核心数据</text>
        </view>
        <view class="core-data-cards">
          <view class="data-card">
            <view class="data-icon" style="background-color: #FF9900;">
              <uni-icons type="wallet" size="20" color="#FFFFFF"></uni-icons>
            </view>
            <view class="data-content">
              <text class="data-value">¥{{ coreData.totalRevenue }}</text>
              <text class="data-label">营业额</text>
              <view class="data-trend">
                <text class="trend-value" :style="{ color: coreData.revenueTrend > 0 ? '#52C41A' : '#F5222D' }">
                  {{ coreData.revenueTrend > 0 ? '+' : '' }}{{ coreData.revenueTrend }}%
                </text>
                <uni-icons 
                  :type="coreData.revenueTrend > 0 ? 'up' : 'down'" 
                  size="12" 
                  :color="coreData.revenueTrend > 0 ? '#52C41A' : '#F5222D'"
                ></uni-icons>
              </view>
            </view>
          </view>
          
          <view class="data-card">
            <view class="data-icon" style="background-color: #1890FF;">
              <uni-icons type="list" size="20" color="#FFFFFF"></uni-icons>
            </view>
            <view class="data-content">
              <text class="data-value">{{ coreData.totalOrders }}</text>
              <text class="data-label">订单数</text>
              <view class="data-trend">
                <text class="trend-value" :style="{ color: coreData.ordersTrend > 0 ? '#52C41A' : '#F5222D' }">
                  {{ coreData.ordersTrend > 0 ? '+' : '' }}{{ coreData.ordersTrend }}%
                </text>
                <uni-icons 
                  :type="coreData.ordersTrend > 0 ? 'up' : 'down'" 
                  size="12" 
                  :color="coreData.ordersTrend > 0 ? '#52C41A' : '#F5222D'"
                ></uni-icons>
              </view>
            </view>
          </view>
          
          <view class="data-card">
            <view class="data-icon" style="background-color: #52C41A;">
              <uni-icons type="person" size="20" color="#FFFFFF"></uni-icons>
            </view>
            <view class="data-content">
              <text class="data-value">{{ coreData.totalCustomers }}</text>
              <text class="data-label">顾客数</text>
              <view class="data-trend">
                <text class="trend-value" :style="{ color: coreData.customersTrend > 0 ? '#52C41A' : '#F5222D' }">
                  {{ coreData.customersTrend > 0 ? '+' : '' }}{{ coreData.customersTrend }}%
                </text>
                <uni-icons 
                  :type="coreData.customersTrend > 0 ? 'up' : 'down'" 
                  size="12" 
                  :color="coreData.customersTrend > 0 ? '#52C41A' : '#F5222D'"
                ></uni-icons>
              </view>
            </view>
          </view>
          
          <view class="data-card">
            <view class="data-icon" style="background-color: #722ED1;">
              <uni-icons type="wallet-filled" size="20" color="#FFFFFF"></uni-icons>
            </view>
            <view class="data-content">
              <text class="data-value">¥{{ coreData.avgOrderAmount }}</text>
              <text class="data-label">客单价</text>
              <view class="data-trend">
                <text class="trend-value" :style="{ color: coreData.avgAmountTrend > 0 ? '#52C41A' : '#F5222D' }">
                  {{ coreData.avgAmountTrend > 0 ? '+' : '' }}{{ coreData.avgAmountTrend }}%
                </text>
                <uni-icons 
                  :type="coreData.avgAmountTrend > 0 ? 'up' : 'down'" 
                  size="12" 
                  :color="coreData.avgAmountTrend > 0 ? '#52C41A' : '#F5222D'"
                ></uni-icons>
              </view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 营业额趋势 -->
      <view class="trend-section">
        <view class="section-header">
          <text class="section-title">营业额趋势</text>
          <view class="trend-type-filter">
            <text 
              class="trend-type-item" 
              :class="{ active: currentTrendType === item.value }"
              v-for="(item, index) in trendTypeList" 
              :key="index"
              @click="selectTrendType(item.value)"
            >
              {{ item.label }}
            </text>
          </view>
        </view>
        <view class="chart-container">
          <canvas canvas-id="revenueChart" class="chart-canvas"></canvas>
        </view>
      </view>
      
      <!-- 分时段分析 -->
      <view class="time-analysis-section">
        <view class="section-header">
          <text class="section-title">分时段分析</text>
        </view>
        <view class="time-analysis-tabs">
          <text 
            class="tab-item" 
            :class="{ active: currentTimeAnalysisType === item.value }"
            v-for="(item, index) in timeAnalysisTypeList" 
            :key="index"
            @click="selectTimeAnalysisType(item.value)"
          >
            {{ item.label }}
          </text>
        </view>
        <view class="time-analysis-content">
          <view class="time-chart">
            <view 
              class="time-bar" 
              v-for="(item, index) in timeAnalysisData" 
              :key="index"
            >
              <view class="time-label">{{ item.time }}</view>
              <view class="time-bar-container">
                <view 
                  class="time-bar-fill" 
                  :style="{ height: item.percent + '%' }"
                ></view>
              </view>
              <text class="time-value">{{ currentTimeAnalysisType === 'revenue' ? '¥' + item.value : item.value }}</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 商品分类分析 -->
      <view class="category-section">
        <view class="section-header">
          <text class="section-title">商品分类分析</text>
        </view>
        <view class="category-chart">
          <canvas canvas-id="categoryChart" class="category-canvas"></canvas>
        </view>
        <view class="category-list">
          <view 
            class="category-item" 
            v-for="(item, index) in categoryData" 
            :key="index"
          >
            <view class="category-color" :style="{ backgroundColor: item.color }"></view>
            <text class="category-name">{{ item.name }}</text>
            <text class="category-value">¥{{ item.value }}</text>
            <text class="category-percent">{{ item.percent }}%</text>
          </view>
        </view>
      </view>
      
      <!-- 支付方式分析 -->
      <view class="payment-section">
        <view class="section-header">
          <text class="section-title">支付方式分析</text>
        </view>
        <view class="payment-chart">
          <canvas canvas-id="paymentChart" class="payment-canvas"></canvas>
        </view>
        <view class="payment-list">
          <view 
            class="payment-item" 
            v-for="(item, index) in paymentData" 
            :key="index"
          >
            <view class="payment-icon">
              <uni-icons :type="item.icon" size="20" :color="item.color"></uni-icons>
            </view>
            <text class="payment-name">{{ item.name }}</text>
            <text class="payment-value">¥{{ item.value }}</text>
            <text class="payment-percent">{{ item.percent }}%</text>
          </view>
        </view>
      </view>
      
      <!-- 热销商品排行 -->
      <view class="hot-products-section">
        <view class="section-header">
          <text class="section-title">热销商品排行</text>
          <text class="section-more" @click="goToAllProducts">查看全部</text>
        </view>
        <view class="hot-products-tabs">
          <text 
            class="tab-item" 
            :class="{ active: currentHotType === item.value }"
            v-for="(item, index) in hotTypeList" 
            :key="index"
            @click="selectHotType(item.value)"
          >
            {{ item.label }}
          </text>
        </view>
        <view class="hot-products-list">
          <view 
            class="product-item" 
            v-for="(item, index) in hotProducts" 
            :key="index"
            @click="goToProductDetail(item.id)"
          >
            <view class="product-rank" :class="{ 'top-three': index < 3 }">
              {{ index + 1 }}
            </view>
            <image class="product-image" :src="item.image" mode="aspectFill"></image>
            <view class="product-info">
              <text class="product-name">{{ item.name }}</text>
              <text class="product-category">{{ item.category }}</text>
            </view>
            <view class="product-stats">
              <text class="product-value" v-if="currentHotType === 'sales'">
                销量: {{ item.salesCount }}
              </text>
              <text class="product-value" v-else>
                销售额: ¥{{ item.salesAmount }}
              </text>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 日期选择器 -->
    <uni-calendar
      ref="calendar"
      :insert="false"
      :lunar="false"
      :startDate="calendarStartDate"
      :endDate="calendarEndDate"
      :range="true"
      @confirm="confirmDate"
    ></uni-calendar>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 当前时间类型
      currentTimeType: 'month',
      
      // 时间类型列表
      timeTypeList: [
        { label: '今日', value: 'today' },
        { label: '本周', value: 'week' },
        { label: '本月', value: 'month' },
        { label: '自定义', value: 'custom' }
      ],
      
      // 自定义时间文本
      customTimeText: '选择日期范围',
      
      // 当前趋势类型
      currentTrendType: 'revenue',
      
      // 趋势类型列表
      trendTypeList: [
        { label: '营业额', value: 'revenue' },
        { label: '订单数', value: 'orders' },
        { label: '客单价', value: 'avgAmount' }
      ],
      
      // 当前时段分析类型
      currentTimeAnalysisType: 'revenue',
      
      // 时段分析类型列表
      timeAnalysisTypeList: [
        { label: '营业额', value: 'revenue' },
        { label: '订单数', value: 'orders' }
      ],
      
      // 当前热销类型
      currentHotType: 'sales',
      
      // 热销类型列表
      hotTypeList: [
        { label: '按销量', value: 'sales' },
        { label: '按销售额', value: 'amount' }
      ],
      
      // 核心数据
      coreData: {
        totalRevenue: '25,680.00',
        revenueTrend: 12.5,
        totalOrders: 428,
        ordersTrend: 8.3,
        totalCustomers: 312,
        customersTrend: 15.2,
        avgOrderAmount: '60.00',
        avgAmountTrend: 3.8
      },
      
      // 时段分析数据
      timeAnalysisData: [
        { time: '00-06', value: 1250, percent: 5 },
        { time: '06-09', value: 3850, percent: 15 },
        { time: '09-12', value: 6420, percent: 25 },
        { time: '12-15', value: 7690, percent: 30 },
        { time: '15-18', value: 3840, percent: 15 },
        { time: '18-21', value: 2560, percent: 10 },
        { time: '21-24', value: 70, percent: 0 }
      ],
      
      // 商品分类数据
      categoryData: [
        { name: '面食', value: '8,520.00', percent: 33, color: '#FF9900' },
        { name: '小吃', value: '6,420.00', percent: 25, color: '#1890FF' },
        { name: '凉菜', value: '5,136.00', percent: 20, color: '#52C41A' },
        { name: '饮料', value: '3,852.00', percent: 15, color: '#722ED1' },
        { name: '其他', value: '1,752.00', percent: 7, color: '#999999' }
      ],
      
      // 支付方式数据
      paymentData: [
        { name: '微信支付', value: '12,840.00', percent: 50, icon: 'weixin', color: '#09BB07' },
        { name: '支付宝', value: '7,704.00', percent: 30, icon: 'wallet', color: '#1677FF' },
        { name: '银行卡', value: '5,136.00', percent: 20, icon: 'card', color: '#FA8C16' }
      ],
      
      // 热销商品
      hotProducts: []
    }
  },
  
  computed: {
    // 日历开始日期
    calendarStartDate() {
      const date = new Date();
      date.setMonth(date.getMonth() - 12);
      return this.formatDate(date);
    },
    
    // 日历结束日期
    calendarEndDate() {
      return this.formatDate(new Date());
    }
  },
  
  onLoad() {
    this.loadHotProducts();
  },
  
  onReady() {
    // 绘制图表
    this.$nextTick(() => {
      this.drawRevenueChart();
      this.drawCategoryChart();
      this.drawPaymentChart();
    });
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 加载热销商品
    loadHotProducts() {
      // 模拟热销商品数据
      const salesData = [
        {
          id: '1',
          name: '招牌牛肉面',
          category: '面食',
          image: '/static/images/product1.jpg',
          salesCount: 186,
          salesAmount: '3,534.00'
        },
        {
          id: '2',
          name: '秘制小笼包',
          category: '小吃',
          image: '/static/images/product2.jpg',
          salesCount: 156,
          salesAmount: '1,872.00'
        },
        {
          id: '3',
          name: '酸辣土豆丝',
          category: '凉菜',
          image: '/static/images/product3.jpg',
          salesCount: 142,
          salesAmount: '2,130.00'
        },
        {
          id: '4',
          name: '冰镇可乐',
          category: '饮料',
          image: '/static/images/product4.jpg',
          salesCount: 128,
          salesAmount: '640.00'
        },
        {
          id: '5',
          name: '红烧牛肉面',
          category: '面食',
          image: '/static/images/product5.jpg',
          salesCount: 98,
          salesAmount: '1,862.00'
        }
      ];
      
      const amountData = [
        {
          id: '1',
          name: '招牌牛肉面',
          category: '面食',
          image: '/static/images/product1.jpg',
          salesCount: 186,
          salesAmount: '3,534.00'
        },
        {
          id: '6',
          name: '豪华套餐',
          category: '套餐',
          image: '/static/images/product6.jpg',
          salesCount: 68,
          salesAmount: '2,720.00'
        },
        {
          id: '3',
          name: '酸辣土豆丝',
          category: '凉菜',
          image: '/static/images/product3.jpg',
          salesCount: 142,
          salesAmount: '2,130.00'
        },
        {
          id: '2',
          name: '秘制小笼包',
          category: '小吃',
          image: '/static/images/product2.jpg',
          salesCount: 156,
          salesAmount: '1,872.00'
        },
        {
          id: '5',
          name: '红烧牛肉面',
          category: '面食',
          image: '/static/images/product5.jpg',
          salesCount: 98,
          salesAmount: '1,862.00'
        }
      ];
      
      this.hotProducts = this.currentHotType === 'sales' ? salesData : amountData;
    },
    
    // 选择时间类型
    selectTimeType(type) {
      this.currentTimeType = type;
      
      if (type === 'custom') {
        this.showDatePicker();
      } else {
        // 更新数据
        this.updateData();
        
        // 重新绘制图表
        this.$nextTick(() => {
          this.drawRevenueChart();
          this.drawCategoryChart();
          this.drawPaymentChart();
        });
      }
    },
    
    // 显示日期选择器
    showDatePicker() {
      this.$refs.calendar.open();
    },
    
    // 确认日期选择
    confirmDate(e) {
      const { range } = e;
      this.customTimeText = `${range.before} 至 ${range.after}`;
      
      // 更新数据
      this.updateData();
      
      // 重新绘制图表
      this.$nextTick(() => {
        this.drawRevenueChart();
        this.drawCategoryChart();
        this.drawPaymentChart();
      });
    },
    
    // 选择趋势类型
    selectTrendType(type) {
      this.currentTrendType = type;
      
      // 重新绘制图表
      this.$nextTick(() => {
        this.drawRevenueChart();
      });
    },
    
    // 选择时段分析类型
    selectTimeAnalysisType(type) {
      this.currentTimeAnalysisType = type;
    },
    
    // 选择热销类型
    selectHotType(type) {
      this.currentHotType = type;
      this.loadHotProducts();
    },
    
    // 更新数据
    updateData() {
      // 根据时间类型生成不同的数据
      const coreDataMap = {
        'today': {
          totalRevenue: '856.00',
          revenueTrend: 5.2,
          totalOrders: 14,
          ordersTrend: 2.1,
          totalCustomers: 12,
          customersTrend: 3.5,
          avgOrderAmount: '61.14',
          avgAmountTrend: 3.0
        },
        'week': {
          totalRevenue: '6,420.00',
          revenueTrend: 8.7,
          totalOrders: 106,
          ordersTrend: 5.3,
          totalCustomers: 78,
          customersTrend: 9.2,
          avgOrderAmount: '60.57',
          avgAmountTrend: 3.2
        },
        'month': {
          totalRevenue: '25,680.00',
          revenueTrend: 12.5,
          totalOrders: 428,
          ordersTrend: 8.3,
          totalCustomers: 312,
          customersTrend: 15.2,
          avgOrderAmount: '60.00',
          avgAmountTrend: 3.8
        },
        'custom': {
          totalRevenue: '15,420.00',
          revenueTrend: 10.2,
          totalOrders: 256,
          ordersTrend: 6.8,
          totalCustomers: 188,
          customersTrend: 11.5,
          avgOrderAmount: '60.23',
          avgAmountTrend: 3.3
        }
      };
      
      this.coreData = coreDataMap[this.currentTimeType] || coreDataMap['month'];
    },
    
    // 绘制营业额趋势图
    drawRevenueChart() {
      const ctx = uni.createCanvasContext('revenueChart', this);
      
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
        let chartData = [];
        let xLabels = [];
        
        if (this.currentTimeType === 'today') {
          xLabels = ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'];
          
          if (this.currentTrendType === 'revenue') {
            chartData = [0, 50, 180, 320, 150, 120, 36];
          } else if (this.currentTrendType === 'orders') {
            chartData = [0, 1, 3, 5, 2, 2, 1];
          } else {
            chartData = [0, 50, 60, 64, 75, 60, 36];
          }
        } else if (this.currentTimeType === 'week') {
          xLabels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
          
          if (this.currentTrendType === 'revenue') {
            chartData = [820, 932, 901, 934, 1290, 1330, 1120];
          } else if (this.currentTrendType === 'orders') {
            chartData = [14, 15, 15, 16, 21, 22, 18];
          } else {
            chartData = [58.6, 62.1, 60.1, 58.4, 61.4, 60.5, 62.2];
          }
        } else if (this.currentTimeType === 'month') {
          xLabels = ['第1周', '第2周', '第3周', '第4周'];
          
          if (this.currentTrendType === 'revenue') {
            chartData = [5420, 6380, 6720, 7160];
          } else if (this.currentTrendType === 'orders') {
            chartData = [88, 104, 110, 126];
          } else {
            chartData = [61.6, 61.3, 61.1, 56.8];
          }
        } else {
          xLabels = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月'];
          
          if (this.currentTrendType === 'revenue') {
            chartData = [18200, 19200, 21800, 23500, 24200, 23800, 25680, 26500];
          } else if (this.currentTrendType === 'orders') {
            chartData = [298, 315, 358, 386, 397, 390, 428, 445];
          } else {
            chartData = [61.1, 61.0, 60.9, 60.9, 61.0, 61.0, 60.0, 59.6];
          }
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
          
          if (this.currentTrendType === 'revenue') {
            ctx.fillText(`¥${value}`, padding - 5, y + 3);
          } else if (this.currentTrendType === 'avgAmount') {
            ctx.fillText(`¥${value}`, padding - 5, y + 3);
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
        
        for (let i = 0; i < xLabels.length; i++) {
          const x = padding + (chartWidth / (xLabels.length - 1)) * i;
          ctx.fillText(xLabels[i], x, height - padding + 15);
        }
        
        // 绘制折线
        ctx.setStrokeStyle('#FF9900');
        ctx.setLineWidth(2);
        ctx.beginPath();
        
        for (let i = 0; i < chartData.length; i++) {
          const x = padding + (chartWidth / (chartData.length - 1)) * i;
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
        for (let i = 0; i < chartData.length; i++) {
          const x = padding + (chartWidth / (chartData.length - 1)) * i;
          const y = height - padding - (chartData[i] / maxValue) * chartHeight;
          
          ctx.beginPath();
          ctx.arc(x, y, 3, 0, 2 * Math.PI);
          ctx.fill();
        }
        
        ctx.draw();
      }).exec();
    },
    
    // 绘制商品分类饼图
    drawCategoryChart() {
      const ctx = uni.createCanvasContext('categoryChart', this);
      
      // 获取画布尺寸
      const query = uni.createSelectorQuery().in(this);
      query.select('.category-canvas').boundingClientRect(data => {
        if (!data) return;
        
        const width = data.width;
        const height = data.height;
        const centerX = width / 2;
        const centerY = height / 2;
        const radius = Math.min(width, height) / 2 - 20;
        
        // 清空画布
        ctx.clearRect(0, 0, width, height);
        
        // 计算总和
        const total = this.categoryData.reduce((sum, item) => sum + item.percent, 0);
        
        // 绘制饼图
        let currentAngle = -Math.PI / 2;
        
        for (let i = 0; i < this.categoryData.length; i++) {
          const item = this.categoryData[i];
          const angle = (item.percent / total) * 2 * Math.PI;
          
          // 绘制扇形
          ctx.beginPath();
          ctx.moveTo(centerX, centerY);
          ctx.arc(centerX, centerY, radius, currentAngle, currentAngle + angle);
          ctx.closePath();
          ctx.setFillStyle(item.color);
          ctx.fill();
          
          // 绘制百分比文字
          const textAngle = currentAngle + angle / 2;
          const textX = centerX + Math.cos(textAngle) * (radius * 0.7);
          const textY = centerY + Math.sin(textAngle) * (radius * 0.7);
          
          ctx.setFillStyle('#FFFFFF');
          ctx.setFontSize(12);
          ctx.setTextAlign('center');
          ctx.setTextBaseline('middle');
          ctx.fillText(`${item.percent}%`, textX, textY);
          
          currentAngle += angle;
        }
        
        ctx.draw();
      }).exec();
    },
    
    // 绘制支付方式饼图
    drawPaymentChart() {
      const ctx = uni.createCanvasContext('paymentChart', this);
      
      // 获取画布尺寸
      const query = uni.createSelectorQuery().in(this);
      query.select('.payment-canvas').boundingClientRect(data => {
        if (!data) return;
        
        const width = data.width;
        const height = data.height;
        const centerX = width / 2;
        const centerY = height / 2;
        const radius = Math.min(width, height) / 2 - 20;
        
        // 清空画布
        ctx.clearRect(0, 0, width, height);
        
        // 计算总和
        const total = this.paymentData.reduce((sum, item) => sum + item.percent, 0);
        
        // 绘制饼图
        let currentAngle = -Math.PI / 2;
        
        for (let i = 0; i < this.paymentData.length; i++) {
          const item = this.paymentData[i];
          const angle = (item.percent / total) * 2 * Math.PI;
          
          // 绘制扇形
          ctx.beginPath();
          ctx.moveTo(centerX, centerY);
          ctx.arc(centerX, centerY, radius, currentAngle, currentAngle + angle);
          ctx.closePath();
          ctx.setFillStyle(item.color);
          ctx.fill();
          
          // 绘制百分比文字
          const textAngle = currentAngle + angle / 2;
          const textX = centerX + Math.cos(textAngle) * (radius * 0.7);
          const textY = centerY + Math.sin(textAngle) * (radius * 0.7);
          
          ctx.setFillStyle('#FFFFFF');
          ctx.setFontSize(12);
          ctx.setTextAlign('center');
          ctx.setTextBaseline('middle');
          ctx.fillText(`${item.percent}%`, textX, textY);
          
          currentAngle += angle;
        }
        
        ctx.draw();
      }).exec();
    },
    
    // 导出报表
    exportReport() {
      uni.showToast({
        title: '正在导出报表',
        icon: 'loading'
      });
      
      // 模拟导出操作
      setTimeout(() => {
        uni.showToast({
          title: '报表导出成功',
          icon: 'success'
        });
      }, 1500);
    },
    
    // 跳转到全部商品
    goToAllProducts() {
      uni.navigateTo({
        url: '/pages/merchant/analysis/product-analysis'
      });
    },
    
    // 跳转到商品详情
    goToProductDetail(productId) {
      uni.navigateTo({
        url: `/pages/merchant/analysis/product-analysis-detail?id=${productId}`
      });
    },
    
    // 格式化日期
    formatDate(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    }
  }
}
</script>

<style lang="scss" scoped>
.sales-analysis-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 时间筛选
  .time-filter-section {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background-color: #fff;
    padding: 15px;
    margin-bottom: 10px;
    
    .time-filter {
      display: flex;
      background-color: #f5f5f5;
      border-radius: 20px;
      
      .time-item {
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
    
    .custom-time {
      display: flex;
      align-items: center;
      
      .custom-time-text {
        font-size: 12px;
        color: #666;
        margin-right: 5px;
      }
    }
  }
  
  // 通用区块样式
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
    
    .trend-type-filter, .time-analysis-tabs, .hot-products-tabs {
      display: flex;
      background-color: #f5f5f5;
      border-radius: 20px;
      
      .trend-type-item, .tab-item {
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
  
  // 核心数据
  .core-data-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .core-data-cards {
      display: flex;
      flex-wrap: wrap;
      padding: 10px;
      
      .data-card {
        width: 50%;
        display: flex;
        align-items: center;
        padding: 15px 10px;
        box-sizing: border-box;
        
        .data-icon {
          width: 40px;
          height: 40px;
          border-radius: 20px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 10px;
        }
        
        .data-content {
          flex: 1;
          
          .data-value {
            display: block;
            font-size: 16px;
            font-weight: bold;
            color: #333;
            margin-bottom: 3px;
          }
          
          .data-label {
            display: block;
            font-size: 12px;
            color: #999;
            margin-bottom: 3px;
          }
          
          .data-trend {
            display: flex;
            align-items: center;
            
            .trend-value {
              font-size: 12px;
              font-weight: bold;
              margin-right: 3px;
            }
          }
        }
      }
    }
  }
  
  // 营业额趋势
  .trend-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .chart-container {
      padding: 15px;
      
      .chart-canvas {
        width: 100%;
        height: 200px;
      }
    }
  }
  
  // 分时段分析
  .time-analysis-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .time-analysis-content {
      padding: 15px;
      
      .time-chart {
        display: flex;
        align-items: flex-end;
        height: 120px;
        
        .time-bar {
          flex: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          margin: 0 3px;
          
          .time-label {
            font-size: 12px;
            color: #666;
            margin-bottom: 5px;
          }
          
          .time-bar-container {
            flex: 1;
            width: 20px;
            background-color: #f0f0f0;
            border-radius: 10px 10px 0 0;
            position: relative;
            
            .time-bar-fill {
              position: absolute;
              bottom: 0;
              left: 0;
              width: 100%;
              background-color: #FF9900;
              border-radius: 10px 10px 0 0;
            }
          }
          
          .time-value {
            font-size: 10px;
            color: #333;
            margin-top: 5px;
          }
        }
      }
    }
  }
  
  // 商品分类分析
  .category-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .category-chart {
      display: flex;
      justify-content: center;
      padding: 15px;
      
      .category-canvas {
        width: 150px;
        height: 150px;
      }
    }
    
    .category-list {
      padding: 0 15px 15px;
      
      .category-item {
        display: flex;
        align-items: center;
        margin-bottom: 8px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .category-color {
          width: 12px;
          height: 12px;
          border-radius: 6px;
          margin-right: 10px;
        }
        
        .category-name {
          flex: 1;
          font-size: 14px;
          color: #333;
        }
        
        .category-value {
          font-size: 14px;
          font-weight: bold;
          color: #333;
          margin-right: 10px;
        }
        
        .category-percent {
          font-size: 14px;
          color: #FF9900;
          font-weight: bold;
        }
      }
    }
  }
  
  // 支付方式分析
  .payment-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .payment-chart {
      display: flex;
      justify-content: center;
      padding: 15px;
      
      .payment-canvas {
        width: 150px;
        height: 150px;
      }
    }
    
    .payment-list {
      padding: 0 15px 15px;
      
      .payment-item {
        display: flex;
        align-items: center;
        margin-bottom: 8px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .payment-icon {
          width: 24px;
          height: 24px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 10px;
        }
        
        .payment-name {
          flex: 1;
          font-size: 14px;
          color: #333;
        }
        
        .payment-value {
          font-size: 14px;
          font-weight: bold;
          color: #333;
          margin-right: 10px;
        }
        
        .payment-percent {
          font-size: 14px;
          color: #FF9900;
          font-weight: bold;
        }
      }
    }
  }
  
  // 热销商品排行
  .hot-products-section {
    margin: 0 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .hot-products-list {
      .product-item {
        display: flex;
        align-items: center;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .product-rank {
          width: 24px;
          height: 24px;
          border-radius: 12px;
          background-color: #f0f0f0;
          color: #999;
          font-size: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 10px;
          
          &.top-three {
            background-color: #FF9900;
            color: #fff;
          }
        }
        
        .product-image {
          width: 40px;
          height: 40px;
          border-radius: 6px;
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
        
        .product-stats {
          text-align: right;
          
          .product-value {
            font-size: 14px;
            color: #333;
          }
        }
      }
    }
  }
}
</style>