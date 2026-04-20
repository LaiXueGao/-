<template>
  <view class="product-analysis-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="商品分析详情"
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
    
    <view class="container" v-if="productData">
      <!-- 商品基本信息 -->
      <view class="product-info-section">
        <view class="product-header">
          <image class="product-image" :src="productData.image" mode="aspectFill"></image>
          <view class="product-basic">
            <text class="product-name">{{ productData.name }}</text>
            <text class="product-category">分类：{{ productData.category }}</text>
            <text class="product-price">售价：¥{{ productData.price }}</text>
            <text class="product-status" :style="{ color: productData.statusColor }">
              {{ productData.status }}
            </text>
          </view>
          <view class="product-actions">
            <view class="action-btn" @click="editProduct">
              <uni-icons type="compose" size="16" color="#FF9900"></uni-icons>
              <text class="action-text">编辑</text>
            </view>
            <view class="action-btn" @click="toggleStatus">
              <uni-icons type="reload" size="16" color="#52C41A"></uni-icons>
              <text class="action-text">{{ productData.status === '上架中' ? '下架' : '上架' }}</text>
            </view>
          </view>
        </view>
      </view>
      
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
      
      <!-- 销售概览 -->
      <view class="overview-section">
        <view class="section-header">
          <text class="section-title">销售概览</text>
        </view>
        <view class="overview-card">
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.salesCount }}</text>
            <text class="overview-label">销量</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">¥{{ overviewData.salesAmount }}</text>
            <text class="overview-label">销售额</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.orderCount }}</text>
            <text class="overview-label">订单数</text>
          </view>
          <view class="overview-item">
            <text class="overview-value">{{ overviewData.customerCount }}</text>
            <text class="overview-label">购买人数</text>
          </view>
        </view>
        <view class="trend-indicator">
          <text class="trend-label">较上期</text>
          <text class="trend-value" :style="{ color: trendData.salesCountTrend > 0 ? '#52C41A' : '#F5222D' }">
            {{ trendData.salesCountTrend > 0 ? '+' : '' }}{{ trendData.salesCountTrend }}%
          </text>
          <uni-icons 
            :type="trendData.salesCountTrend > 0 ? 'up' : 'down'" 
            size="12" 
            :color="trendData.salesCountTrend > 0 ? '#52C41A' : '#F5222D'"
          ></uni-icons>
        </view>
      </view>
      
      <!-- 销售趋势 -->
      <view class="trend-section">
        <view class="section-header">
          <text class="section-title">销售趋势</text>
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
          <canvas canvas-id="trendChart" class="chart-canvas"></canvas>
        </view>
      </view>
      
      <!-- 销售分布 -->
      <view class="distribution-section">
        <view class="section-header">
          <text class="section-title">销售分布</text>
        </view>
        <view class="distribution-tabs">
          <text 
            class="tab-item" 
            :class="{ active: currentDistributionType === item.value }"
            v-for="(item, index) in distributionTypeList" 
            :key="index"
            @click="selectDistributionType(item.value)"
          >
            {{ item.label }}
          </text>
        </view>
        <view class="distribution-content">
          <!-- 时段分布 -->
          <view v-if="currentDistributionType === 'time'" class="time-distribution">
            <view class="time-chart">
              <view 
                class="time-bar" 
                v-for="(item, index) in timeDistributionData" 
                :key="index"
              >
                <view class="time-label">{{ item.time }}</view>
                <view class="time-bar-container">
                  <view 
                    class="time-bar-fill" 
                    :style="{ height: item.percent + '%' }"
                  ></view>
                </view>
                <text class="time-value">{{ item.value }}</text>
              </view>
            </view>
          </view>
          
          <!-- 周分布 -->
          <view v-if="currentDistributionType === 'week'" class="week-distribution">
            <view class="week-chart">
              <view 
                class="week-bar" 
                v-for="(item, index) in weekDistributionData" 
                :key="index"
              >
                <view class="week-label">{{ item.day }}</view>
                <view class="week-bar-container">
                  <view 
                    class="week-bar-fill" 
                    :style="{ height: item.percent + '%' }"
                  ></view>
                </view>
                <text class="week-value">{{ item.value }}</text>
              </view>
            </view>
          </view>
          
          <!-- 月分布 -->
          <view v-if="currentDistributionType === 'month'" class="month-distribution">
            <view class="month-chart">
              <view 
                class="month-bar" 
                v-for="(item, index) in monthDistributionData" 
                :key="index"
              >
                <view class="month-label">{{ item.month }}</view>
                <view class="month-bar-container">
                  <view 
                    class="month-bar-fill" 
                    :style="{ height: item.percent + '%' }"
                  ></view>
                </view>
                <text class="month-value">{{ item.value }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 顾客评价 -->
      <view class="review-section">
        <view class="section-header">
          <text class="section-title">顾客评价</text>
          <text class="section-more" @click="goToAllReviews">查看全部</text>
        </view>
        <view class="review-overview">
          <view class="rating-score">
            <text class="score-value">{{ reviewData.avgScore }}</text>
            <uni-rate readonly :value="reviewData.avgScore" size="14"></uni-rate>
            <text class="score-count">{{ reviewData.reviewCount }}条评价</text>
          </view>
          <view class="rating-distribution">
            <view 
              class="rating-item" 
              v-for="(item, index) in reviewData.ratingDistribution" 
              :key="index"
            >
              <text class="rating-label">{{ 5 - index }}星</text>
              <view class="rating-bar-container">
                <view 
                  class="rating-bar-fill" 
                  :style="{ width: item.percent + '%' }"
                ></view>
              </view>
              <text class="rating-count">{{ item.count }}</text>
            </view>
          </view>
        </view>
        <view class="review-list">
          <view 
            class="review-item" 
            v-for="(item, index) in recentReviews" 
            :key="index"
          >
            <view class="review-header">
              <image class="reviewer-avatar" :src="item.avatar" mode="aspectFill"></image>
              <view class="reviewer-info">
                <text class="reviewer-name">{{ item.name }}</text>
                <uni-rate readonly :value="item.score" size="12"></uni-rate>
              </view>
              <text class="review-time">{{ item.createTime }}</text>
            </view>
            <text class="review-content">{{ item.content }}</text>
            <view class="review-images" v-if="item.images && item.images.length > 0">
              <image 
                class="review-image" 
                v-for="(img, imgIndex) in item.images" 
                :key="imgIndex"
                :src="img" 
                mode="aspectFill"
                @click="previewImage(item.images, imgIndex)"
              ></image>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 关联商品 -->
      <view class="related-section">
        <view class="section-header">
          <text class="section-title">关联商品</text>
        </view>
        <view class="related-tabs">
          <text 
            class="tab-item" 
            :class="{ active: currentRelatedType === item.value }"
            v-for="(item, index) in relatedTypeList" 
            :key="index"
            @click="selectRelatedType(item.value)"
          >
            {{ item.label }}
          </text>
        </view>
        <view class="related-products">
          <view 
            class="product-item" 
            v-for="(item, index) in relatedProducts" 
            :key="index"
            @click="goToProductDetail(item.id)"
          >
            <image class="product-image" :src="item.image" mode="aspectFill"></image>
            <view class="product-info">
              <text class="product-name">{{ item.name }}</text>
              <text class="product-price">¥{{ item.price }}</text>
              <text class="product-sales">销量{{ item.salesCount }}</text>
            </view>
            <view class="product-relation">
              <text class="relation-value">{{ item.relationValue }}</text>
              <text class="relation-label">{{ item.relationLabel }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-if="!productData && !loading">
      <image class="empty-image" src="/static/images/empty-product.png" mode="aspectFit"></image>
      <text class="empty-text">商品信息不存在</text>
      <button class="empty-button" @click="goBack">返回</button>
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
      // 商品ID
      productId: '',
      
      // 加载状态
      loading: true,
      
      // 当前时间类型
      currentTimeType: 'month',
      
      // 时间类型列表
      timeTypeList: [
        { label: '本周', value: 'week' },
        { label: '本月', value: 'month' },
        { label: '近三月', value: 'quarter' },
        { label: '自定义', value: 'custom' }
      ],
      
      // 自定义时间文本
      customTimeText: '选择日期范围',
      
      // 当前趋势类型
      currentTrendType: 'sales',
      
      // 趋势类型列表
      trendTypeList: [
        { label: '销量', value: 'sales' },
        { label: '销售额', value: 'amount' },
        { label: '订单数', value: 'orders' }
      ],
      
      // 当前分布类型
      currentDistributionType: 'time',
      
      // 分布类型列表
      distributionTypeList: [
        { label: '时段', value: 'time' },
        { label: '周', value: 'week' },
        { label: '月', value: 'month' }
      ],
      
      // 当前关联类型
      currentRelatedType: 'often',
      
      // 关联类型列表
      relatedTypeList: [
        { label: '常买', value: 'often' },
        { label: '搭配', value: 'together' },
        { label: '替代', value: 'replace' }
      ],
      
      // 商品数据
      productData: null,
      
      // 销售概览数据
      overviewData: {
        salesCount: 186,
        salesAmount: '3,534.00',
        orderCount: 165,
        customerCount: 98
      },
      
      // 趋势数据
      trendData: {
        salesCountTrend: 12.5
      },
      
      // 时段分布数据
      timeDistributionData: [
        { time: '早餐', value: 28, percent: 15 },
        { time: '午餐', value: 102, percent: 55 },
        { time: '晚餐', value: 46, percent: 25 },
        { time: '夜宵', value: 10, percent: 5 }
      ],
      
      // 周分布数据
      weekDistributionData: [
        { day: '周一', value: 22, percent: 12 },
        { day: '周二', value: 26, percent: 14 },
        { day: '周三', value: 28, percent: 15 },
        { day: '周四', value: 32, percent: 17 },
        { day: '周五', value: 38, percent: 20 },
        { day: '周六', value: 24, percent: 13 },
        { day: '周日', value: 16, percent: 9 }
      ],
      
      // 月分布数据
      monthDistributionData: [
        { month: '1月', value: 45, percent: 24 },
        { month: '2月', value: 38, percent: 20 },
        { month: '3月', value: 52, percent: 28 },
        { month: '4月', value: 51, percent: 28 }
      ],
      
      // 评价数据
      reviewData: {
        avgScore: 4.7,
        reviewCount: 156,
        ratingDistribution: [
          { count: 98, percent: 63 },
          { count: 32, percent: 21 },
          { count: 18, percent: 11 },
          { count: 6, percent: 4 },
          { count: 2, percent: 1 }
        ]
      },
      
      // 最近评价
      recentReviews: [
        {
          id: '1',
          name: '李女士',
          avatar: '/static/images/avatar1.jpg',
          score: 5,
          content: '味道非常好，分量也足，下次还会再点！',
          createTime: '2023-08-15 12:30',
          images: [
            '/static/images/review1.jpg',
            '/static/images/review2.jpg'
          ]
        },
        {
          id: '2',
          name: '张先生',
          avatar: '/static/images/avatar2.jpg',
          score: 4,
          content: '整体不错，就是有点咸，其他都挺好的。',
          createTime: '2023-08-14 18:45',
          images: []
        },
        {
          id: '3',
          name: '王女士',
          avatar: '/static/images/avatar3.jpg',
          score: 5,
          content: '超级好吃，已经推荐给朋友了！',
          createTime: '2023-08-13 19:20',
          images: [
            '/static/images/review3.jpg'
          ]
        }
      ],
      
      // 关联商品
      relatedProducts: []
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
  
  onLoad(options) {
    if (options.id) {
      this.productId = options.id;
      this.loadProductDetail();
    }
  },
  
  onReady() {
    // 绘制图表
    this.$nextTick(() => {
      this.drawTrendChart();
    });
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 加载商品详情
    loadProductDetail() {
      this.loading = true;
      
      // 模拟API请求
      setTimeout(() => {
        // 模拟商品数据
        this.productData = {
          id: this.productId,
          name: '招牌牛肉面',
          category: '面食',
          price: '19.00',
          image: '/static/images/product1.jpg',
          status: '上架中',
          statusColor: '#52C41A'
        };
        
        // 加载关联商品
        this.loadRelatedProducts();
        
        this.loading = false;
        
        // 绘制图表
        this.$nextTick(() => {
          this.drawTrendChart();
        });
      }, 800);
    },
    
    // 加载关联商品
    loadRelatedProducts() {
      // 模拟关联商品数据
      const relatedData = {
        'often': [
          {
            id: '2',
            name: '秘制小笼包',
            price: '12.00',
            image: '/static/images/product2.jpg',
            salesCount: 238,
            relationValue: '68%',
            relationLabel: '同时购买'
          },
          {
            id: '3',
            name: '酸辣土豆丝',
            price: '15.00',
            image: '/static/images/product3.jpg',
            salesCount: 156,
            relationValue: '45%',
            relationLabel: '同时购买'
          },
          {
            id: '4',
            name: '冰镇可乐',
            price: '5.00',
            image: '/static/images/product4.jpg',
            salesCount: 312,
            relationValue: '72%',
            relationLabel: '同时购买'
          }
        ],
        'together': [
          {
            id: '5',
            name: '牛肉拉面套餐',
            price: '28.00',
            image: '/static/images/product5.jpg',
            salesCount: 98,
            relationValue: '52%',
            relationLabel: '套餐包含'
          },
          {
            id: '6',
            name: '红烧牛肉',
            price: '22.00',
            image: '/static/images/product6.jpg',
            salesCount: 124,
            relationValue: '38%',
            relationLabel: '搭配推荐'
          }
        ],
        'replace': [
          {
            id: '7',
            name: '招牌鸡肉面',
            price: '18.00',
            image: '/static/images/product7.jpg',
            salesCount: 142,
            relationValue: '28%',
            relationLabel: '替代选择'
          },
          {
            id: '8',
            name: '素食拉面',
            price: '16.00',
            image: '/static/images/product8.jpg',
            salesCount: 86,
            relationValue: '15%',
            relationLabel: '替代选择'
          }
        ]
      };
      
      this.relatedProducts = relatedData[this.currentRelatedType] || [];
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
          this.drawTrendChart();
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
        this.drawTrendChart();
      });
    },
    
    // 选择趋势类型
    selectTrendType(type) {
      this.currentTrendType = type;
      
      // 重新绘制图表
      this.$nextTick(() => {
        this.drawTrendChart();
      });
    },
    
    // 选择分布类型
    selectDistributionType(type) {
      this.currentDistributionType = type;
    },
    
    // 选择关联类型
    selectRelatedType(type) {
      this.currentRelatedType = type;
      this.loadRelatedProducts();
    },
    
    // 更新数据
    updateData() {
      // 根据时间类型生成不同的数据
      const overviewDataMap = {
        'week': {
          salesCount: 42,
          salesAmount: '798.00',
          orderCount: 38,
          customerCount: 28
        },
        'month': {
          salesCount: 186,
          salesAmount: '3,534.00',
          orderCount: 165,
          customerCount: 98
        },
        'quarter': {
          salesCount: 542,
          salesAmount: '10,298.00',
          orderCount: 486,
          customerCount: 267
        },
        'custom': {
          salesCount: 124,
          salesAmount: '2,356.00',
          orderCount: 112,
          customerCount: 68
        }
      };
      
      this.overviewData = overviewDataMap[this.currentTimeType] || overviewDataMap['month'];
    },
    
    // 绘制趋势图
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
        let chartData = [];
        let xLabels = [];
        
        if (this.currentTimeType === 'week') {
          xLabels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
          
          if (this.currentTrendType === 'sales') {
            chartData = [5, 8, 6, 9, 7, 4, 3];
          } else if (this.currentTrendType === 'amount') {
            chartData = [95.0, 152.0, 114.0, 171.0, 133.0, 76.0, 57.0];
          } else {
            chartData = [4, 7, 5, 8, 6, 3, 2];
          }
        } else if (this.currentTimeType === 'month') {
          xLabels = ['第1周', '第2周', '第3周', '第4周'];
          
          if (this.currentTrendType === 'sales') {
            chartData = [42, 48, 52, 44];
          } else if (this.currentTrendType === 'amount') {
            chartData = [798.0, 912.0, 988.0, 836.0];
          } else {
            chartData = [38, 45, 48, 34];
          }
        } else if (this.currentTimeType === 'quarter') {
          xLabels = ['第1月', '第2月', '第3月'];
          
          if (this.currentTrendType === 'sales') {
            chartData = [168, 192, 182];
          } else if (this.currentTrendType === 'amount') {
            chartData = [3192.0, 3648.0, 3458.0];
          } else {
            chartData = [152, 174, 160];
          }
        } else {
          xLabels = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月'];
          
          if (this.currentTrendType === 'sales') {
            chartData = [142, 156, 138, 165, 152, 168, 145, 172];
          } else if (this.currentTrendType === 'amount') {
            chartData = [2698.0, 2964.0, 2622.0, 3135.0, 2888.0, 3192.0, 2755.0, 3268.0];
          } else {
            chartData = [128, 142, 124, 148, 136, 152, 130, 156];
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
          
          if (this.currentTrendType === 'amount') {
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
    
    // 编辑商品
    editProduct() {
      uni.navigateTo({
        url: `/pages/merchant/products/edit?id=${this.productData.id}`
      });
    },
    
    // 切换商品状态
    toggleStatus() {
      const newStatus = this.productData.status === '上架中' ? '下架' : '上架中';
      const newStatusColor = newStatus === '上架中' ? '#52C41A' : '#999999';
      
      uni.showModal({
        title: '提示',
        content: `确定要${newStatus === '上架中' ? '上架' : '下架'}该商品吗？`,
        success: (res) => {
          if (res.confirm) {
            this.productData.status = newStatus;
            this.productData.statusColor = newStatusColor;
            
            uni.showToast({
              title: `${newStatus}成功`,
              icon: 'success'
            });
          }
        }
      });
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
    
    // 跳转到全部评价
    goToAllReviews() {
      uni.navigateTo({
        url: `/pages/merchant/products/reviews?productId=${this.productData.id}`
      });
    },
    
    // 跳转到商品详情
    goToProductDetail(productId) {
      uni.redirectTo({
        url: `/pages/merchant/analysis/product-analysis-detail?id=${productId}`
      });
    },
    
    // 预览图片
    previewImage(images, current) {
      uni.previewImage({
        current: current,
        urls: images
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
.product-analysis-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 商品基本信息
  .product-info-section {
    background-color: #fff;
    padding: 20px 15px;
    margin-bottom: 10px;
    
    .product-header {
      display: flex;
      align-items: flex-start;
      
      .product-image {
        width: 80px;
        height: 80px;
        border-radius: 8px;
        margin-right: 15px;
      }
      
      .product-basic {
        flex: 1;
        
        .product-name {
          display: block;
          font-size: 18px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .product-category, .product-price {
          display: block;
          font-size: 14px;
          color: #666;
          margin-bottom: 5px;
        }
        
        .product-status {
          display: block;
          font-size: 14px;
          font-weight: bold;
        }
      }
      
      .product-actions {
        display: flex;
        flex-direction: column;
        
        .action-btn {
          display: flex;
          align-items: center;
          justify-content: center;
          padding: 8px 12px;
          background-color: #f5f5f5;
          border-radius: 6px;
          margin-bottom: 8px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .action-text {
            font-size: 12px;
            color: #333;
            margin-left: 5px;
          }
        }
      }
    }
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
    
    .trend-type-filter, .distribution-tabs, .related-tabs {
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
  
  // 销售概览
  .overview-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .overview-card {
      display: flex;
      padding: 15px;
      
      .overview-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .overview-value {
          font-size: 16px;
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
    
    .trend-indicator {
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 10px;
      border-top: 1px solid #f0f0f0;
      
      .trend-label {
        font-size: 12px;
        color: #999;
        margin-right: 5px;
      }
      
      .trend-value {
        font-size: 12px;
        font-weight: bold;
        margin-right: 3px;
      }
    }
  }
  
  // 销售趋势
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
  
  // 销售分布
  .distribution-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .distribution-content {
      padding: 15px;
      
      // 时段分布、周分布、月分布
      .time-chart, .week-chart, .month-chart {
        display: flex;
        align-items: flex-end;
        height: 120px;
        
        .time-bar, .week-bar, .month-bar {
          flex: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          margin: 0 3px;
          
          .time-label, .week-label, .month-label {
            font-size: 12px;
            color: #666;
            margin-bottom: 5px;
          }
          
          .time-bar-container, .week-bar-container, .month-bar-container {
            flex: 1;
            width: 20px;
            background-color: #f0f0f0;
            border-radius: 10px 10px 0 0;
            position: relative;
            
            .time-bar-fill, .week-bar-fill, .month-bar-fill {
              position: absolute;
              bottom: 0;
              left: 0;
              width: 100%;
              background-color: #FF9900;
              border-radius: 10px 10px 0 0;
            }
          }
          
          .time-value, .week-value, .month-value {
            font-size: 10px;
            color: #333;
            margin-top: 5px;
          }
        }
      }
    }
  }
  
  // 顾客评价
  .review-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .review-overview {
      display: flex;
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .rating-score {
        display: flex;
        flex-direction: column;
        align-items: center;
        margin-right: 20px;
        
        .score-value {
          font-size: 24px;
          font-weight: bold;
          color: #FF9900;
          margin-bottom: 5px;
        }
        
        .score-count {
          font-size: 12px;
          color: #999;
          margin-top: 5px;
        }
      }
      
      .rating-distribution {
        flex: 1;
        
        .rating-item {
          display: flex;
          align-items: center;
          margin-bottom: 5px;
          
          .rating-label {
            width: 30px;
            font-size: 12px;
            color: #666;
          }
          
          .rating-bar-container {
            flex: 1;
            height: 8px;
            background-color: #f0f0f0;
            border-radius: 4px;
            margin: 0 10px;
            overflow: hidden;
            
            .rating-bar-fill {
              height: 100%;
              background-color: #FF9900;
            }
          }
          
          .rating-count {
            width: 30px;
            font-size: 12px;
            color: #666;
            text-align: right;
          }
        }
      }
    }
    
    .review-list {
      .review-item {
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .review-header {
          display: flex;
          align-items: center;
          margin-bottom: 10px;
          
          .reviewer-avatar {
            width: 30px;
            height: 30px;
            border-radius: 50%;
            margin-right: 10px;
          }
          
          .reviewer-info {
            flex: 1;
            
            .reviewer-name {
              display: block;
              font-size: 14px;
              color: #333;
              margin-bottom: 3px;
            }
          }
          
          .review-time {
            font-size: 12px;
            color: #999;
          }
        }
        
        .review-content {
          font-size: 14px;
          color: #333;
          line-height: 1.5;
          margin-bottom: 10px;
        }
        
        .review-images {
          display: flex;
          
          .review-image {
            width: 60px;
            height: 60px;
            border-radius: 4px;
            margin-right: 5px;
            
            &:last-child {
              margin-right: 0;
            }
          }
        }
      }
    }
  }
  
  // 关联商品
  .related-section {
    margin: 0 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .related-products {
      .product-item {
        display: flex;
        align-items: center;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .product-image {
          width: 50px;
          height: 50px;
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
          
          .product-price {
            display: block;
            font-size: 14px;
            font-weight: bold;
            color: #FF9900;
            margin-bottom: 3px;
          }
          
          .product-sales {
            font-size: 12px;
            color: #999;
          }
        }
        
        .product-relation {
          display: flex;
          flex-direction: column;
          align-items: center;
          
          .relation-value {
            font-size: 16px;
            font-weight: bold;
            color: #FF9900;
            margin-bottom: 3px;
          }
          
          .relation-label {
            font-size: 12px;
            color: #999;
          }
        }
      }
    }
  }
  
  // 空状态
  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 60px 20px;
    
    .empty-image {
      width: 120px;
      height: 120px;
      margin-bottom: 20px;
    }
    
    .empty-text {
      font-size: 16px;
      color: #333;
      margin-bottom: 20px;
    }
    
    .empty-button {
      padding: 10px 30px;
      background-color: #FF9900;
      color: #fff;
      font-size: 14px;
      border-radius: 20px;
      border: none;
    }
  }
}
</style>