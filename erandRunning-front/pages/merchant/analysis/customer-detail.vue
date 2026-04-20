<template>
  <view class="customer-detail-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="顾客详情"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    >
      <view slot="left" @click="goBack">
        <uni-icons type="arrowleft" size="20" color="#FFFFFF"></uni-icons>
      </view>
    </uni-nav-bar>
    
    <view class="container" v-if="customerData">
      <!-- 顾客基本信息 -->
      <view class="customer-info-section">
        <view class="customer-header">
          <image class="customer-avatar" :src="customerData.avatar" mode="aspectFill"></image>
          <view class="customer-basic">
            <view class="customer-name-row">
              <text class="customer-name">{{ customerData.name }}</text>
              <view class="customer-tag" :style="{ backgroundColor: customerData.tagColor }">
                <text class="tag-text">{{ customerData.tag }}</text>
              </view>
            </view>
            <text class="customer-phone">{{ customerData.phone }}</text>
            <text class="customer-join-time">注册时间：{{ customerData.joinTime }}</text>
          </view>
          <view class="customer-actions">
            <view class="action-btn" @click="sendMessage">
              <uni-icons type="chat" size="16" color="#FF9900"></uni-icons>
              <text class="action-text">发消息</text>
            </view>
            <view class="action-btn" @click="sendCoupon">
              <uni-icons type="gift" size="16" color="#52C41A"></uni-icons>
              <text class="action-text">发优惠券</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 消费统计 -->
      <view class="stats-section">
        <view class="section-header">
          <text class="section-title">消费统计</text>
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
        </view>
        <view class="stats-card">
          <view class="stats-item">
            <text class="stats-value">{{ statsData.orderCount }}</text>
            <text class="stats-label">订单数</text>
          </view>
          <view class="stats-item">
            <text class="stats-value">¥{{ statsData.totalAmount }}</text>
            <text class="stats-label">消费额</text>
          </view>
          <view class="stats-item">
            <text class="stats-value">¥{{ statsData.avgAmount }}</text>
            <text class="stats-label">客单价</text>
          </view>
          <view class="stats-item">
            <text class="stats-value">{{ statsData.cancelRate }}%</text>
            <text class="stats-label">取消率</text>
          </view>
        </view>
      </view>
      
      <!-- 消费趋势 -->
      <view class="trend-section">
        <view class="section-header">
          <text class="section-title">消费趋势</text>
        </view>
        <view class="chart-container">
          <canvas canvas-id="trendChart" class="chart-canvas"></canvas>
        </view>
      </view>
      
      <!-- 偏好分析 -->
      <view class="preference-section">
        <view class="section-header">
          <text class="section-title">偏好分析</text>
        </view>
        <view class="preference-content">
          <view class="preference-item">
            <text class="preference-label">最爱商品</text>
            <view class="preference-products">
              <view 
                class="product-item" 
                v-for="(item, index) in customerData.favoriteProducts" 
                :key="index"
              >
                <image class="product-image" :src="item.image" mode="aspectFill"></image>
                <text class="product-name">{{ item.name }}</text>
                <text class="product-count">购买{{ item.count }}次</text>
              </view>
            </view>
          </view>
          
          <view class="preference-item">
            <text class="preference-label">最爱品类</text>
            <view class="preference-categories">
              <view 
                class="category-item" 
                v-for="(item, index) in customerData.favoriteCategories" 
                :key="index"
              >
                <text class="category-name">{{ item.name }}</text>
                <text class="category-percent">{{ item.percent }}%</text>
              </view>
            </view>
          </view>
          
          <view class="preference-item">
            <text class="preference-label">消费时段</text>
            <view class="preference-time">
              <view class="time-chart">
                <view 
                  class="time-bar" 
                  v-for="(item, index) in customerData.timeDistribution" 
                  :key="index"
                >
                  <view class="time-label">{{ item.time }}</view>
                  <view class="time-bar-container">
                    <view 
                      class="time-bar-fill" 
                      :style="{ height: item.percent + '%' }"
                    ></view>
                  </view>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 最近订单 -->
      <view class="orders-section">
        <view class="section-header">
          <text class="section-title">最近订单</text>
          <text class="section-more" @click="goToAllOrders">查看全部</text>
        </view>
        <view class="order-list">
          <view 
            class="order-item" 
            v-for="(item, index) in recentOrders" 
            :key="index"
            @click="goToOrderDetail(item.id)"
          >
            <view class="order-header">
              <text class="order-id">订单号：{{ item.orderNo }}</text>
              <text class="order-status" :style="{ color: item.statusColor }">
                {{ item.status }}
              </text>
            </view>
            <view class="order-content">
              <view class="order-products">
                <image 
                  class="order-product" 
                  v-for="(product, pIndex) in item.products.slice(0, 3)" 
                  :key="pIndex"
                  :src="product.image" 
                  mode="aspectFill"
                ></image>
                <view class="order-more" v-if="item.products.length > 3">
                  <text class="more-text">+{{ item.products.length - 3 }}</text>
                </view>
              </view>
              <view class="order-info">
                <text class="order-amount">¥{{ item.amount }}</text>
                <text class="order-time">{{ item.createTime }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 优惠券使用 -->
      <view class="coupon-section">
        <view class="section-header">
          <text class="section-title">优惠券使用</text>
          <text class="section-more" @click="goToAllCoupons">查看全部</text>
        </view>
        <view class="coupon-stats">
          <view class="coupon-stat-item">
            <text class="coupon-stat-value">{{ couponData.receivedCount }}</text>
            <text class="coupon-stat-label">已领取</text>
          </view>
          <view class="coupon-stat-item">
            <text class="coupon-stat-value">{{ couponData.usedCount }}</text>
            <text class="coupon-stat-label">已使用</text>
          </view>
          <view class="coupon-stat-item">
            <text class="coupon-stat-value">{{ couponData.expiredCount }}</text>
            <text class="coupon-stat-label">已过期</text>
          </view>
          <view class="coupon-stat-item">
            <text class="coupon-stat-value">{{ couponData.useRate }}%</text>
            <text class="coupon-stat-label">使用率</text>
          </view>
        </view>
        <view class="coupon-list">
          <view 
            class="coupon-item" 
            v-for="(item, index) in recentCoupons" 
            :key="index"
          >
            <view class="coupon-info">
              <view class="coupon-name">{{ item.name }}</view>
              <view class="coupon-desc">{{ item.description }}</view>
              <view class="coupon-time">领取时间：{{ item.receiveTime }}</view>
            </view>
            <view class="coupon-status" :style="{ color: item.statusColor }">
              {{ item.status }}
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-if="!customerData && !loading">
      <image class="empty-image" src="/static/images/empty-customer.png" mode="aspectFit"></image>
      <text class="empty-text">顾客信息不存在</text>
      <button class="empty-button" @click="goBack">返回</button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 顾客ID
      customerId: '',
      
      // 加载状态
      loading: true,
      
      // 当前时间类型
      currentTimeType: 'month',
      
      // 时间类型列表
      timeTypeList: [
        { label: '本周', value: 'week' },
        { label: '本月', value: 'month' },
        { label: '近三月', value: 'quarter' },
        { label: '全部', value: 'all' }
      ],
      
      // 顾客数据
      customerData: null,
      
      // 统计数据
      statsData: {
        orderCount: 18,
        totalAmount: '1,650.00',
        avgAmount: '91.67',
        cancelRate: 5
      },
      
      // 最近订单
      recentOrders: [
        {
          id: '1',
          orderNo: 'DD202308150001',
          status: '已完成',
          statusColor: '#52C41A',
          amount: '98.50',
          createTime: '2023-08-15 12:30',
          products: [
            { image: '/static/images/product1.jpg' },
            { image: '/static/images/product2.jpg' },
            { image: '/static/images/product3.jpg' }
          ]
        },
        {
          id: '2',
          orderNo: 'DD202308120002',
          status: '已完成',
          statusColor: '#52C41A',
          amount: '76.80',
          createTime: '2023-08-12 18:45',
          products: [
            { image: '/static/images/product4.jpg' },
            { image: '/static/images/product5.jpg' }
          ]
        },
        {
          id: '3',
          orderNo: 'DD202308080003',
          status: '已取消',
          statusColor: '#999999',
          amount: '125.00',
          createTime: '2023-08-08 13:20',
          products: [
            { image: '/static/images/product6.jpg' },
            { image: '/static/images/product7.jpg' },
            { image: '/static/images/product8.jpg' },
            { image: '/static/images/product9.jpg' }
          ]
        }
      ],
      
      // 优惠券数据
      couponData: {
        receivedCount: 12,
        usedCount: 8,
        expiredCount: 2,
        useRate: 67
      },
      
      // 最近优惠券
      recentCoupons: [
        {
          id: '1',
          name: '满50减10',
          description: '满50元可用，限店内使用',
          status: '已使用',
          statusColor: '#52C41A',
          receiveTime: '2023-08-10 10:30'
        },
        {
          id: '2',
          name: '新人专享券',
          description: '无门槛，全场通用',
          status: '已使用',
          statusColor: '#52C41A',
          receiveTime: '2023-08-05 14:20'
        },
        {
          id: '3',
          name: '周末特惠',
          description: '周末专享，满100减20',
          status: '已过期',
          statusColor: '#999999',
          receiveTime: '2023-07-28 09:15'
        }
      ]
    }
  },
  
  onLoad(options) {
    if (options.id) {
      this.customerId = options.id;
      this.loadCustomerDetail();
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
    
    // 加载顾客详情
    loadCustomerDetail() {
      this.loading = true;
      
      // 模拟API请求
      setTimeout(() => {
        // 模拟顾客数据
        this.customerData = {
          id: this.customerId,
          name: '王先生',
          phone: '137****7890',
          avatar: '/static/images/avatar3.jpg',
          joinTime: '2022-06-22',
          tag: '黄金顾客',
          tagColor: '#FA8C16',
          favoriteProducts: [
            {
              name: '招牌牛肉面',
              image: '/static/images/product1.jpg',
              count: 8
            },
            {
              name: '秘制小笼包',
              image: '/static/images/product2.jpg',
              count: 6
            },
            {
              name: '酸辣土豆丝',
              image: '/static/images/product3.jpg',
              count: 5
            }
          ],
          favoriteCategories: [
            { name: '面食', percent: 45 },
            { name: '小吃', percent: 30 },
            { name: '凉菜', percent: 15 },
            { name: '饮料', percent: 10 }
          ],
          timeDistribution: [
            { time: '早餐', percent: 15 },
            { time: '午餐', percent: 55 },
            { time: '晚餐', percent: 25 },
            { time: '夜宵', percent: 5 }
          ]
        };
        
        this.loading = false;
        
        // 绘制图表
        this.$nextTick(() => {
          this.drawTrendChart();
        });
      }, 800);
    },
    
    // 选择时间类型
    selectTimeType(type) {
      this.currentTimeType = type;
      
      // 更新统计数据
      this.updateStatsData();
      
      // 重新绘制图表
      this.$nextTick(() => {
        this.drawTrendChart();
      });
    },
    
    // 更新统计数据
    updateStatsData() {
      // 根据时间类型生成不同的数据
      const dataMap = {
        'week': {
          orderCount: 5,
          totalAmount: '458.50',
          avgAmount: '91.70',
          cancelRate: 0
        },
        'month': {
          orderCount: 18,
          totalAmount: '1,650.00',
          avgAmount: '91.67',
          cancelRate: 5
        },
        'quarter': {
          orderCount: 52,
          totalAmount: '4,780.00',
          avgAmount: '91.92',
          cancelRate: 4
        },
        'all': {
          orderCount: 126,
          totalAmount: '11,580.00',
          avgAmount: '91.90',
          cancelRate: 6
        }
      };
      
      this.statsData = dataMap[this.currentTimeType] || dataMap['month'];
    },
    
    // 绘制消费趋势图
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
          chartData = [0, 95.5, 0, 88.0, 98.5, 76.8, 99.7];
        } else if (this.currentTimeType === 'month') {
          xLabels = ['第1周', '第2周', '第3周', '第4周'];
          chartData = [420.5, 380.0, 450.8, 398.7];
        } else if (this.currentTimeType === 'quarter') {
          xLabels = ['第1月', '第2月', '第3月'];
          chartData = [1580.5, 1620.0, 1579.5];
        } else {
          xLabels = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月'];
          chartData = [980.5, 1020.0, 950.8, 1080.7, 990.5, 1050.0, 970.8, 1017.7];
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
    
    // 发送消息
    sendMessage() {
      uni.showToast({
        title: `正在向${this.customerData.name}发送消息`,
        icon: 'none'
      });
    },
    
    // 发送优惠券
    sendCoupon() {
      uni.navigateTo({
        url: `/pages/merchant/marketing/send-coupon?customerId=${this.customerData.id}&customerName=${this.customerData.name}`
      });
    },
    
    // 跳转到全部订单
    goToAllOrders() {
      uni.navigateTo({
        url: `/pages/merchant/orders/list?customerId=${this.customerData.id}`
      });
    },
    
    // 跳转到订单详情
    goToOrderDetail(orderId) {
      uni.navigateTo({
        url: `/pages/merchant/orders/detail?id=${orderId}`
      });
    },
    
    // 跳转到全部优惠券
    goToAllCoupons() {
      uni.navigateTo({
        url: `/pages/merchant/marketing/customer-coupons?customerId=${this.customerData.id}`
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.customer-detail-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 顾客基本信息
  .customer-info-section {
    background-color: #fff;
    padding: 20px 15px;
    margin-bottom: 10px;
    
    .customer-header {
      display: flex;
      align-items: flex-start;
      
      .customer-avatar {
        width: 60px;
        height: 60px;
        border-radius: 50%;
        margin-right: 15px;
      }
      
      .customer-basic {
        flex: 1;
        
        .customer-name-row {
          display: flex;
          align-items: center;
          margin-bottom: 5px;
          
          .customer-name {
            font-size: 18px;
            font-weight: bold;
            color: #333;
            margin-right: 8px;
          }
          
          .customer-tag {
            padding: 3px 8px;
            border-radius: 10px;
            
            .tag-text {
              font-size: 10px;
              color: #fff;
            }
          }
        }
        
        .customer-phone {
          display: block;
          font-size: 14px;
          color: #666;
          margin-bottom: 5px;
        }
        
        .customer-join-time {
          font-size: 12px;
          color: #999;
        }
      }
      
      .customer-actions {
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
  }
  
  // 消费统计
  .stats-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .stats-card {
      display: flex;
      padding: 15px;
      
      .stats-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .stats-value {
          font-size: 16px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .stats-label {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
  
  // 消费趋势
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
  
  // 偏好分析
  .preference-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .preference-content {
      padding: 15px;
      
      .preference-item {
        margin-bottom: 20px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .preference-label {
          display: block;
          font-size: 14px;
          font-weight: bold;
          color: #333;
          margin-bottom: 10px;
        }
        
        // 最爱商品
        .preference-products {
          display: flex;
          overflow-x: auto;
          padding-bottom: 5px;
          
          .product-item {
            flex-shrink: 0;
            width: 100px;
            margin-right: 10px;
            text-align: center;
            
            &:last-child {
              margin-right: 0;
            }
            
            .product-image {
              width: 60px;
              height: 60px;
              border-radius: 8px;
              margin-bottom: 8px;
            }
            
            .product-name {
              display: block;
              font-size: 12px;
              color: #333;
              margin-bottom: 3px;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }
            
            .product-count {
              font-size: 10px;
              color: #999;
            }
          }
        }
        
        // 最爱品类
        .preference-categories {
          .category-item {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 8px 0;
            border-bottom: 1px solid #f0f0f0;
            
            &:last-child {
              border-bottom: none;
            }
            
            .category-name {
              font-size: 14px;
              color: #333;
            }
            
            .category-percent {
              font-size: 14px;
              font-weight: bold;
              color: #FF9900;
            }
          }
        }
        
        // 消费时段
        .preference-time {
          .time-chart {
            display: flex;
            align-items: flex-end;
            height: 100px;
            
            .time-bar {
              flex: 1;
              display: flex;
              flex-direction: column;
              align-items: center;
              margin: 0 5px;
              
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
            }
          }
        }
      }
    }
  }
  
  // 最近订单
  .orders-section {
    margin: 0 10px 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .order-list {
      .order-item {
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .order-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 10px;
          
          .order-id {
            font-size: 14px;
            color: #666;
          }
          
          .order-status {
            font-size: 14px;
            font-weight: bold;
          }
        }
        
        .order-content {
          display: flex;
          align-items: center;
          
          .order-products {
            display: flex;
            align-items: center;
            margin-right: 10px;
            
            .order-product {
              width: 40px;
              height: 40px;
              border-radius: 4px;
              margin-right: 5px;
              
              &:last-child {
                margin-right: 0;
              }
            }
            
            .order-more {
              width: 40px;
              height: 40px;
              background-color: #f5f5f5;
              border-radius: 4px;
              display: flex;
              align-items: center;
              justify-content: center;
              
              .more-text {
                font-size: 12px;
                color: #999;
              }
            }
          }
          
          .order-info {
            flex: 1;
            text-align: right;
            
            .order-amount {
              display: block;
              font-size: 14px;
              font-weight: bold;
              color: #333;
              margin-bottom: 3px;
            }
            
            .order-time {
              font-size: 12px;
              color: #999;
            }
          }
        }
      }
    }
  }
  
  // 优惠券使用
  .coupon-section {
    margin: 0 10px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .coupon-stats {
      display: flex;
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .coupon-stat-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .coupon-stat-value {
          font-size: 16px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .coupon-stat-label {
          font-size: 12px;
          color: #999;
        }
      }
    }
    
    .coupon-list {
      .coupon-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .coupon-info {
          flex: 1;
          
          .coupon-name {
            font-size: 14px;
            font-weight: bold;
            color: #333;
            margin-bottom: 3px;
          }
          
          .coupon-desc {
            font-size: 12px;
            color: #666;
            margin-bottom: 5px;
          }
          
          .coupon-time {
            font-size: 12px;
            color: #999;
          }
        }
        
        .coupon-status {
          font-size: 14px;
          font-weight: bold;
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