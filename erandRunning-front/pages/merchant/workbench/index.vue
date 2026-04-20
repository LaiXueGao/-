<template>
  <view class="merchant-workbench">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="商家工作台"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
    <!-- 店铺信息卡片 -->
    <view class="shop-info-card">
      <view class="shop-header">
        <image class="shop-avatar" :src="shopInfo.avatar || '/static/default-shop.png'" mode="aspectFill"></image>
        <view class="shop-details">
          <text class="shop-name">{{ shopInfo.name }}</text>
          <text class="shop-status" :class="shopInfo.status === 'open' ? 'status-open' : 'status-closed'">
            {{ shopInfo.status === 'open' ? '营业中' : '已打烊' }}
          </text>
        </view>
        <view class="shop-action" @click="toggleShopStatus">
          <text class="action-text">{{ shopInfo.status === 'open' ? '打烊' : '开店' }}</text>
        </view>
      </view>
      <view class="shop-stats">
        <view class="stat-item">
          <text class="stat-value">{{ shopInfo.todayOrders }}</text>
          <text class="stat-label">今日订单</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ shopInfo.todayRevenue }}</text>
          <text class="stat-label">今日营收</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ shopInfo.monthOrders }}</text>
          <text class="stat-label">本月订单</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ shopInfo.monthRevenue }}</text>
          <text class="stat-label">本月营收</text>
        </view>
      </view>
    </view>
    
    <!-- 快捷操作 -->
    <view class="quick-actions">
      <view class="section-title">快捷操作</view>
      <view class="action-grid">
        <view class="action-item" @click="navigateTo('/pages/merchant/orders/list')">
          <view class="action-icon order-icon"></view>
          <text class="action-text">订单管理</text>
          <view class="action-badge" v-if="pendingOrdersCount > 0">{{ pendingOrdersCount }}</view>
        </view>
        <view class="action-item" @click="navigateTo('/pages/merchant/goods/list')">
          <view class="action-icon goods-icon"></view>
          <text class="action-text">商品管理</text>
        </view>
        <view class="action-item" @click="navigateTo('/pages/merchant/shop/info')">
          <view class="action-icon shop-icon"></view>
          <text class="action-text">店铺设置</text>
        </view>
        <view class="action-item" @click="navigateTo('/pages/merchant/finance/overview')">
          <view class="action-icon finance-icon"></view>
          <text class="action-text">财务中心</text>
        </view>
        <view class="action-item" @click="navigateTo('/pages/merchant/marketing/coupon')">
          <view class="action-icon marketing-icon"></view>
          <text class="action-text">营销活动</text>
        </view>
        <view class="action-item" @click="navigateTo('/pages/merchant/data/analysis')">
          <view class="action-icon data-icon"></view>
          <text class="action-text">数据分析</text>
        </view>
      </view>
    </view>
    
    <!-- 待处理事项 -->
    <view class="pending-tasks">
      <view class="section-title">待处理事项</view>
      <view class="task-list">
        <view class="task-item" @click="navigateTo('/pages/merchant/orders/list?status=pending')" v-if="pendingOrdersCount > 0">
          <view class="task-icon pending-icon"></view>
          <view class="task-content">
            <text class="task-title">待处理订单</text>
            <text class="task-desc">您有 {{ pendingOrdersCount }} 个订单待处理</text>
          </view>
          <view class="task-arrow">></view>
        </view>
        
        <view class="task-item" @click="navigateTo('/pages/merchant/goods/out-of-stock')" v-if="outOfStockCount > 0">
          <view class="task-icon stock-icon"></view>
          <view class="task-content">
            <text class="task-title">商品库存不足</text>
            <text class="task-desc">您有 {{ outOfStockCount }} 个商品库存不足</text>
          </view>
          <view class="task-arrow">></view>
        </view>
        
        <view class="task-item" @click="navigateTo('/pages/merchant/shop/verification')" v-if="!shopInfo.verified">
          <view class="task-icon verify-icon"></view>
          <view class="task-content">
            <text class="task-title">店铺未认证</text>
            <text class="task-desc">请完成店铺认证以获得更多权益</text>
          </view>
          <view class="task-arrow">></view>
        </view>
      </view>
    </view>
    
    <!-- 今日数据 -->
    <view class="today-data">
      <view class="section-title">今日数据</view>
      <view class="data-chart">
        <view class="chart-placeholder">
          <text class="placeholder-text">数据图表加载中...</text>
        </view>
      </view>
      <view class="data-details">
        <view class="data-item">
          <text class="data-label">订单数</text>
          <text class="data-value">{{ todayData.orders }}</text>
          <text class="data-change" :class="todayData.ordersChange >= 0 ? 'positive' : 'negative'">
            {{ todayData.ordersChange >= 0 ? '+' : '' }}{{ todayData.ordersChange }}%
          </text>
        </view>
        <view class="data-item">
          <text class="data-label">营收额</text>
          <text class="data-value">¥{{ todayData.revenue }}</text>
          <text class="data-change" :class="todayData.revenueChange >= 0 ? 'positive' : 'negative'">
            {{ todayData.revenueChange >= 0 ? '+' : '' }}{{ todayData.revenueChange }}%
          </text>
        </view>
        <view class="data-item">
          <text class="data-label">客单价</text>
          <text class="data-value">¥{{ todayData.avgPrice }}</text>
          <text class="data-change" :class="todayData.avgPriceChange >= 0 ? 'positive' : 'negative'">
            {{ todayData.avgPriceChange >= 0 ? '+' : '' }}{{ todayData.avgPriceChange }}%
          </text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 店铺信息
      shopInfo: {
        name: '美味餐厅',
        avatar: '',
        status: 'open', // open: 营业中, closed: 已打烊
        todayOrders: 28,
        todayRevenue: '1,280',
        monthOrders: 456,
        monthRevenue: '18,650',
        verified: true
      },
      
      // 待处理订单数量
      pendingOrdersCount: 5,
      
      // 库存不足商品数量
      outOfStockCount: 3,
      
      // 今日数据
      todayData: {
        orders: 28,
        ordersChange: 12.5,
        revenue: '1,280',
        revenueChange: 8.3,
        avgPrice: '45.7',
        avgPriceChange: -3.2
      }
    }
  },
  
  onLoad() {
    this.loadShopData();
  },
  
  onPullDownRefresh() {
    this.loadShopData();
  },
  
  methods: {
    // 加载店铺数据
    loadShopData() {
      // 模拟API请求
      setTimeout(() => {
        // 停止下拉刷新
        uni.stopPullDownRefresh();
      }, 1000);
    },
    
    // 切换店铺状态
    toggleShopStatus() {
      const newStatus = this.shopInfo.status === 'open' ? 'closed' : 'open';
      const statusText = newStatus === 'open' ? '营业中' : '已打烊';
      
      uni.showModal({
        title: '状态切换',
        content: `确定要将店铺状态切换为"${statusText}"吗？`,
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '切换中...'
            });
            
            setTimeout(() => {
              this.shopInfo.status = newStatus;
              uni.hideLoading();
              uni.showToast({
                title: `已${statusText}`,
                icon: 'success'
              });
            }, 1000);
          }
        }
      });
    },
    
    // 页面导航
    navigateTo(url) {
      uni.navigateTo({
        url
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.merchant-workbench {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  // 店铺信息卡片
  .shop-info-card {
    background: linear-gradient(135deg, #FF9900, #FFCC00);
    margin: 10px;
    border-radius: 10px;
    padding: 20px;
    color: #fff;
    box-shadow: 0 4px 15px rgba(255, 153, 0, 0.3);
    
    .shop-header {
      display: flex;
      align-items: center;
      margin-bottom: 20px;
      
      .shop-avatar {
        width: 60px;
        height: 60px;
        border-radius: 10px;
        margin-right: 15px;
      }
      
      .shop-details {
        flex: 1;
        
        .shop-name {
          font-size: 20px;
          font-weight: bold;
          display: block;
          margin-bottom: 5px;
        }
        
        .shop-status {
          font-size: 14px;
          padding: 3px 8px;
          border-radius: 4px;
          
          &.status-open {
            background-color: rgba(255, 255, 255, 0.3);
          }
          
          &.status-closed {
            background-color: rgba(0, 0, 0, 0.2);
          }
        }
      }
      
      .shop-action {
        padding: 8px 15px;
        background-color: rgba(255, 255, 255, 0.2);
        border-radius: 20px;
        
        .action-text {
          font-size: 14px;
        }
      }
    }
    
    .shop-stats {
      display: flex;
      justify-content: space-between;
      
      .stat-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        flex: 1;
        
        .stat-value {
          font-size: 18px;
          font-weight: bold;
          margin-bottom: 5px;
        }
        
        .stat-label {
          font-size: 12px;
          opacity: 0.8;
        }
      }
    }
  }
  
  // 通用标题样式
  .section-title {
    font-size: 16px;
    font-weight: bold;
    color: #333;
    margin-bottom: 15px;
    padding-left: 5px;
  }
  
  // 快捷操作
  .quick-actions {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .action-grid {
      display: flex;
      flex-wrap: wrap;
      
      .action-item {
        width: 25%;
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 15px 0;
        position: relative;
        
        .action-icon {
          width: 50px;
          height: 50px;
          border-radius: 10px;
          margin-bottom: 10px;
          background-size: 24px 24px;
          background-repeat: no-repeat;
          background-position: center;
          
          &.order-icon {
            background-color: #FF9900;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTE5IDdIMTVWMTNIMTlWNyBaIiBmaWxsPSJ3aGl0ZSIvPgo8cGF0aCBkPSJNOSA3SDVWMTNIOVY3IFoiIGZpbGw9IndoaXRlIi8+CjxwYXRoIGQ9Ik0xOSAxNUgxNVYyMUgxOVYxNSBaIiBmaWxsPSJ3aGl0ZSIvPgo8cGF0aCBkPSJNOSAxNUg1VjIxSDlWMTUgWiIgZmlsbD0id2hpdGUiLz4KPC9zdmc+');
          }
          
          &.goods-icon {
            background-color: #007AFF;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.shop-icon {
            background-color: #34C759;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.finance-icon {
            background-color: #FF3B30;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.marketing-icon {
            background-color: #AF52DE;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.data-icon {
            background-color: #5AC8FA;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
        }
        
        .action-text {
          font-size: 14px;
          color: #333;
        }
        
        .action-badge {
          position: absolute;
          top: 10px;
          right: 20px;
          background-color: #FF3B30;
          color: #fff;
          font-size: 12px;
          min-width: 18px;
          height: 18px;
          line-height: 18px;
          text-align: center;
          border-radius: 9px;
        }
      }
    }
  }
  
  // 待处理事项
  .pending-tasks {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .task-list {
      .task-item {
        display: flex;
        align-items: center;
        padding: 15px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .task-icon {
          width: 40px;
          height: 40px;
          border-radius: 8px;
          margin-right: 15px;
          background-size: 20px 20px;
          background-repeat: no-repeat;
          background-position: center;
          
          &.pending-icon {
            background-color: #FF9900;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAiIGhlaWdodD0iMjAiIHZpZXdCb3g9IjAgMCAyMCAyMCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEwIDJMMTcgNkgxOVYxNkgxNFYxNEg2VjE2SDFWNkgzTDEwIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.stock-icon {
            background-color: #FF3B30;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAiIGhlaWdodD0iMjAiIHZpZXdCb3g9IjAgMCAyMCAyMCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEwIDJMMTcgNkgxOVYxNkgxNFYxNEg2VjE2SDFWNkgzTDEwIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
          
          &.verify-icon {
            background-color: #007AFF;
            background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAiIGhlaWdodD0iMjAiIHZpZXdCb3g9IjAgMCAyMCAyMCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEwIDJMMTcgNkgxOVYxNkgxNFYxNEg2VjE2SDFWNkgzTDEwIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
          }
        }
        
        .task-content {
          flex: 1;
          
          .task-title {
            font-size: 16px;
            font-weight: bold;
            color: #333;
            display: block;
            margin-bottom: 5px;
          }
          
          .task-desc {
            font-size: 14px;
            color: #666;
          }
        }
        
        .task-arrow {
          font-size: 16px;
          color: #999;
        }
      }
    }
  }
  
  // 今日数据
  .today-data {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .data-chart {
      height: 150px;
      margin-bottom: 15px;
      
      .chart-placeholder {
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        background-color: #f8f8f8;
        border-radius: 8px;
        
        .placeholder-text {
          font-size: 14px;
          color: #999;
        }
      }
    }
    
    .data-details {
      display: flex;
      justify-content: space-between;
      
      .data-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        flex: 1;
        
        .data-label {
          font-size: 12px;
          color: #666;
          margin-bottom: 5px;
        }
        
        .data-value {
          font-size: 16px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .data-change {
          font-size: 12px;
          
          &.positive {
            color: #34C759;
          }
          
          &.negative {
            color: #FF3B30;
          }
        }
      }
    }
  }
}
</style>