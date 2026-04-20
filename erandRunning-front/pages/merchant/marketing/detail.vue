<template>
  <view class="marketing-detail">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :title="pageTitle"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    >
      <template #right>
        <view class="nav-right" @click="showMoreActions">
          <uni-icons type="more-filled" size="20" color="#FFFFFF"></uni-icons>
        </view>
      </template>
    </uni-nav-bar>
    
    <view class="container" v-if="activityData">
      <!-- 活动状态卡片 -->
      <view class="status-card" :class="activityData.status">
        <view class="status-header">
          <view class="status-icon">
            <uni-icons :type="getStatusIcon" size="24" color="#fff"></uni-icons>
          </view>
          <view class="status-info">
            <text class="status-text">{{ getStatusText }}</text>
            <text class="status-desc">{{ getStatusDesc }}</text>
          </view>
        </view>
        <view class="status-data">
          <view class="data-item" v-if="activityData.type === 'discount'">
            <text class="data-value">{{ activityData.usedCount || 0 }}</text>
            <text class="data-label">使用次数</text>
          </view>
          <view class="data-item" v-if="activityData.type === 'coupon'">
            <text class="data-value">{{ activityData.receivedCount || 0 }}</text>
            <text class="data-label">领取次数</text>
          </view>
          <view class="data-item" v-if="activityData.type === 'special'">
            <text class="data-value">{{ activityData.salesCount || 0 }}</text>
            <text class="data-label">销售数量</text>
          </view>
          <view class="data-item" v-if="activityData.type === 'newcomer'">
            <text class="data-value">{{ activityData.usedCount || 0 }}</text>
            <text class="data-label">使用次数</text>
          </view>
        </view>
      </view>
      
      <!-- 基本信息 -->
      <view class="info-section">
        <view class="section-title">基本信息</view>
        <view class="info-list">
          <view class="info-item">
            <text class="info-label">活动名称</text>
            <text class="info-value">{{ activityData.title }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">活动类型</text>
            <text class="info-value">{{ getTypeText }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">活动时间</text>
            <text class="info-value">{{ activityData.startTime }} 至 {{ activityData.endTime }}</text>
          </view>
          <view class="info-item" v-if="activityData.description">
            <text class="info-label">活动描述</text>
            <text class="info-value">{{ activityData.description }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">创建时间</text>
            <text class="info-value">{{ activityData.createTime }}</text>
          </view>
        </view>
      </view>
      
      <!-- 活动规则 -->
      <view class="rule-section">
        <view class="section-title">活动规则</view>
        <!-- 满减活动规则 -->
        <view class="rule-content" v-if="activityData.type === 'discount'">
          <view class="rule-item" v-for="(condition, index) in activityData.conditions" :key="index">
            <text class="rule-text">满{{ condition.minAmount }}元减{{ condition.discountAmount }}元</text>
          </view>
          <view class="rule-item" v-if="activityData.limitCount">
            <text class="rule-text">每人限用{{ activityData.limitCount }}次</text>
          </view>
        </view>
        
        <!-- 优惠券规则 -->
        <view class="rule-content" v-else-if="activityData.type === 'coupon'">
          <view class="rule-item">
            <text class="rule-text">优惠券面值：{{ activityData.couponAmount }}元</text>
          </view>
          <view class="rule-item" v-if="activityData.minAmount > 0">
            <text class="rule-text">使用门槛：满{{ activityData.minAmount }}元可用</text>
          </view>
          <view class="rule-item">
            <text class="rule-text">发放数量：{{ activityData.totalCount }}张</text>
          </view>
          <view class="rule-item" v-if="activityData.limitCount">
            <text class="rule-text">每人限领{{ activityData.limitCount }}张</text>
          </view>
        </view>
        
        <!-- 特价商品规则 -->
        <view class="rule-content" v-else-if="activityData.type === 'special'">
          <view class="rule-item">
            <text class="rule-text">特价价格：{{ activityData.specialPrice }}元</text>
          </view>
          <view class="rule-goods">
            <text class="rule-label">特价商品：</text>
            <view class="goods-list">
              <view class="goods-item" v-for="goods in activityData.goods" :key="goods.id">
                <image class="goods-image" :src="goods.image" mode="aspectFill"></image>
                <text class="goods-name">{{ goods.name }}</text>
              </view>
            </view>
          </view>
        </view>
        
        <!-- 新人专享规则 -->
        <view class="rule-content" v-else-if="activityData.type === 'newcomer'">
          <view class="rule-item" v-if="activityData.discountType === 'amount'">
            <text class="rule-text">新人立减{{ activityData.discountAmount }}元</text>
          </view>
          <view class="rule-item" v-else-if="activityData.discountType === 'percent'">
            <text class="rule-text">新人专享{{ activityData.discountPercent }}折</text>
          </view>
        </view>
      </view>
      
      <!-- 活动数据 -->
      <view class="data-section">
        <view class="section-title">活动数据</view>
        <view class="data-grid">
          <view class="grid-item">
            <text class="grid-value">{{ activityData.viewCount || 0 }}</text>
            <text class="grid-label">浏览次数</text>
          </view>
          <view class="grid-item">
            <text class="grid-value">{{ activityData.shareCount || 0 }}</text>
            <text class="grid-label">分享次数</text>
          </view>
          <view class="grid-item">
            <text class="grid-value">{{ activityData.orderCount || 0 }}</text>
            <text class="grid-label">订单数量</text>
          </view>
          <view class="grid-item">
            <text class="grid-value">{{ activityData.totalAmount || 0 }}</text>
            <text class="grid-label">交易金额</text>
          </view>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="action-buttons">
        <button 
          class="action-btn primary" 
          v-if="activityData.status === 'draft'" 
          @click="startActivity"
        >
          开始活动
        </button>
        <button 
          class="action-btn warning" 
          v-if="activityData.status === 'active'" 
          @click="stopActivity"
        >
          停止活动
        </button>
        <button class="action-btn default" @click="editActivity">编辑活动</button>
      </view>
    </view>
    
    <!-- 更多操作弹窗 -->
    <uni-popup ref="morePopup" type="bottom">
      <view class="popup-container">
        <view class="popup-header">
          <text class="popup-title">更多操作</text>
          <view class="close-btn" @click="closeMoreActions">
            <uni-icons type="close" size="20" color="#999"></uni-icons>
          </view>
        </view>
        <view class="action-list">
          <view class="action-item" @click="copyActivity">
            <uni-icons type="copy" size="20" color="#FF9900"></uni-icons>
            <text class="action-text">复制活动</text>
          </view>
          <view class="action-item" @click="shareActivity">
            <uni-icons type="redo" size="20" color="#FF9900"></uni-icons>
            <text class="action-text">分享活动</text>
          </view>
          <view class="action-item" @click="viewStatistics">
            <uni-icons type="chart" size="20" color="#FF9900"></uni-icons>
            <text class="action-text">查看统计</text>
          </view>
          <view class="action-item danger" @click="deleteActivity">
            <uni-icons type="trash" size="20" color="#FF3B30"></uni-icons>
            <text class="action-text">删除活动</text>
          </view>
        </view>
      </view>
    </uni-popup>
    
    <!-- 统计弹窗 -->
    <uni-popup ref="statisticsPopup" type="center">
      <view class="statistics-popup">
        <view class="popup-header">
          <text class="popup-title">活动统计</text>
          <view class="close-btn" @click="closeStatistics">
            <uni-icons type="close" size="20" color="#999"></uni-icons>
          </view>
        </view>
        <view class="statistics-content" v-if="statisticsData">
          <view class="chart-container">
            <view class="chart-title">参与趋势</view>
            <view class="chart-placeholder">
              <text class="placeholder-text">图表区域（实际项目中应使用图表组件）</text>
            </view>
          </view>
          <view class="statistics-list">
            <view class="statistics-item">
              <text class="statistics-label">参与人数</text>
              <text class="statistics-value">{{ statisticsData.participantCount || 0 }}</text>
            </view>
            <view class="statistics-item">
              <text class="statistics-label">转化率</text>
              <text class="statistics-value">{{ statisticsData.conversionRate || 0 }}%</text>
            </view>
            <view class="statistics-item">
              <text class="statistics-label">平均订单金额</text>
              <text class="statistics-value">¥{{ statisticsData.avgOrderAmount || 0 }}</text>
            </view>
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
      id: '',
      activityData: null,
      statisticsData: null
    }
  },
  
  computed: {
    // 页面标题
    pageTitle() {
      return this.activityData ? this.activityData.title : '活动详情';
    },
    
    // 获取状态图标
    getStatusIcon() {
      const status = this.activityData?.status;
      if (status === 'draft') return 'compose';
      if (status === 'active') return 'checkmarkempty';
      if (status === 'stopped') return 'closeempty';
      if (status === 'expired') return 'time';
      return 'help';
    },
    
    // 获取状态文本
    getStatusText() {
      const status = this.activityData?.status;
      if (status === 'draft') return '草稿';
      if (status === 'active') return '进行中';
      if (status === 'stopped') return '已停止';
      if (status === 'expired') return '已过期';
      return '未知';
    },
    
    // 获取状态描述
    getStatusDesc() {
      const status = this.activityData?.status;
      if (status === 'draft') return '活动尚未开始';
      if (status === 'active') return '活动正在进行中';
      if (status === 'stopped') return '活动已手动停止';
      if (status === 'expired') return '活动已过期';
      return '';
    },
    
    // 获取类型文本
    getTypeText() {
      const type = this.activityData?.type;
      if (type === 'discount') return '满减活动';
      if (type === 'coupon') return '优惠券';
      if (type === 'special') return '特价商品';
      if (type === 'newcomer') return '新人专享';
      return '未知';
    }
  },
  
  onLoad(options) {
    if (options.id) {
      this.id = options.id;
      this.loadActivityDetail();
    }
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 加载活动详情
    loadActivityDetail() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 模拟数据
        this.activityData = {
          id: this.id,
          type: 'discount', // discount, coupon, special, newcomer
          title: '满30减10活动',
          description: '新用户专享优惠，满30元立减10元',
          status: 'active', // draft, active, stopped, expired
          startTime: '2023-06-01',
          endTime: '2023-06-30',
          createTime: '2023-05-25 10:30:00',
          conditions: [
            { minAmount: 30, discountAmount: 10 },
            { minAmount: 50, discountAmount: 20 }
          ],
          limitCount: 2,
          viewCount: 1250,
          shareCount: 85,
          usedCount: 320,
          orderCount: 280,
          totalAmount: 15680
        };
        
        uni.hideLoading();
      }, 800);
    },
    
    // 显示更多操作
    showMoreActions() {
      this.$refs.morePopup.open();
    },
    
    // 关闭更多操作
    closeMoreActions() {
      this.$refs.morePopup.close();
    },
    
    // 开始活动
    startActivity() {
      uni.showModal({
        title: '提示',
        content: '确定要开始此活动吗？',
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '处理中...'
            });
            
            setTimeout(() => {
              this.activityData.status = 'active';
              uni.hideLoading();
              uni.showToast({
                title: '活动已开始',
                icon: 'success'
              });
            }, 800);
          }
        }
      });
    },
    
    // 停止活动
    stopActivity() {
      uni.showModal({
        title: '提示',
        content: '确定要停止此活动吗？停止后活动将不再生效。',
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '处理中...'
            });
            
            setTimeout(() => {
              this.activityData.status = 'stopped';
              uni.hideLoading();
              uni.showToast({
                title: '活动已停止',
                icon: 'success'
              });
            }, 800);
          }
        }
      });
    },
    
    // 编辑活动
    editActivity() {
      uni.navigateTo({
        url: `/pages/merchant/marketing/edit?id=${this.id}`
      });
    },
    
    // 复制活动
    copyActivity() {
      this.closeMoreActions();
      uni.showLoading({
        title: '复制中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        uni.showToast({
          title: '复制成功',
          icon: 'success'
        });
        
        // 延迟跳转到编辑页面
        setTimeout(() => {
          uni.navigateTo({
            url: '/pages/merchant/marketing/create'
          });
        }, 1500);
      }, 800);
    },
    
    // 分享活动
    shareActivity() {
      this.closeMoreActions();
      
      // 生成分享内容
      const shareContent = {
        title: this.activityData.title,
        desc: this.activityData.description || '快来参与活动吧！',
        path: `/pages/activity/detail?id=${this.id}`
      };
      
      // 调用分享功能
      uni.share({
        provider: 'weixin',
        scene: 'WXSceneSession',
        type: 0,
        href: shareContent.path,
        title: shareContent.title,
        summary: shareContent.desc,
        success: () => {
          uni.showToast({
            title: '分享成功',
            icon: 'success'
          });
        },
        fail: () => {
          uni.showToast({
            title: '分享失败',
            icon: 'none'
          });
        }
      });
    },
    
    // 查看统计
    viewStatistics() {
      this.closeMoreActions();
      
      // 模拟加载统计数据
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        this.statisticsData = {
          participantCount: 450,
          conversionRate: 22.5,
          avgOrderAmount: 56
        };
        
        uni.hideLoading();
        this.$refs.statisticsPopup.open();
      }, 800);
    },
    
    // 关闭统计弹窗
    closeStatistics() {
      this.$refs.statisticsPopup.close();
    },
    
    // 删除活动
    deleteActivity() {
      this.closeMoreActions();
      
      uni.showModal({
        title: '提示',
        content: '确定要删除此活动吗？删除后不可恢复。',
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '删除中...'
            });
            
            setTimeout(() => {
              uni.hideLoading();
              uni.showToast({
                title: '删除成功',
                icon: 'success'
              });
              
              // 延迟返回列表页
              setTimeout(() => {
                uni.redirectTo({
                  url: '/pages/merchant/marketing/index'
                });
              }, 1500);
            }, 800);
          }
        }
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.marketing-detail {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 导航栏右侧按钮
  .nav-right {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  
  // 状态卡片
  .status-card {
    margin: 10px;
    padding: 15px;
    border-radius: 8px;
    color: #fff;
    
    &.draft {
      background-color: #999;
    }
    
    &.active {
      background-color: #52C41A;
    }
    
    &.stopped {
      background-color: #FF4D4F;
    }
    
    &.expired {
      background-color: #FA8C16;
    }
    
    .status-header {
      display: flex;
      align-items: center;
      margin-bottom: 15px;
      
      .status-icon {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        background-color: rgba(255, 255, 255, 0.2);
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 15px;
      }
      
      .status-info {
        flex: 1;
        
        .status-text {
          display: block;
          font-size: 18px;
          font-weight: bold;
          margin-bottom: 5px;
        }
        
        .status-desc {
          font-size: 14px;
          opacity: 0.8;
        }
      }
    }
    
    .status-data {
      display: flex;
      
      .data-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .data-value {
          font-size: 20px;
          font-weight: bold;
          margin-bottom: 5px;
        }
        
        .data-label {
          font-size: 12px;
          opacity: 0.8;
        }
      }
    }
  }
  
  // 区块标题
  .section-title {
    font-size: 16px;
    font-weight: bold;
    color: #333;
    padding: 15px;
    background-color: #fff;
    border-bottom: 1px solid #f0f0f0;
  }
  
  // 基本信息区块
  .info-section {
    background-color: #fff;
    margin-bottom: 10px;
    
    .info-list {
      .info-item {
        display: flex;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .info-label {
          width: 80px;
          font-size: 14px;
          color: #666;
        }
        
        .info-value {
          flex: 1;
          font-size: 14px;
          color: #333;
        }
      }
    }
  }
  
  // 活动规则区块
  .rule-section {
    background-color: #fff;
    margin-bottom: 10px;
    
    .rule-content {
      padding: 15px;
      
      .rule-item {
        margin-bottom: 10px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .rule-text {
          font-size: 14px;
          color: #333;
        }
      }
      
      .rule-goods {
        .rule-label {
          display: block;
          font-size: 14px;
          color: #333;
          margin-bottom: 10px;
        }
        
        .goods-list {
          .goods-item {
            display: flex;
            align-items: center;
            margin-bottom: 10px;
            
            &:last-child {
              margin-bottom: 0;
            }
            
            .goods-image {
              width: 40px;
              height: 40px;
              border-radius: 4px;
              margin-right: 10px;
            }
            
            .goods-name {
              flex: 1;
              font-size: 14px;
              color: #333;
            }
          }
        }
      }
    }
  }
  
  // 活动数据区块
  .data-section {
    background-color: #fff;
    margin-bottom: 10px;
    
    .data-grid {
      display: flex;
      padding: 15px;
      
      .grid-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .grid-value {
          font-size: 18px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .grid-label {
          font-size: 12px;
          color: #666;
        }
      }
    }
  }
  
  // 操作按钮
  .action-buttons {
    display: flex;
    padding: 15px;
    background-color: #fff;
    
    .action-btn {
      flex: 1;
      height: 40px;
      line-height: 40px;
      text-align: center;
      border-radius: 20px;
      font-size: 14px;
      margin: 0 5px;
      
      &.primary {
        background-color: #FF9900;
        color: #fff;
      }
      
      &.warning {
        background-color: #FA8C16;
        color: #fff;
      }
      
      &.default {
        background-color: #f0f0f0;
        color: #333;
      }
    }
  }
  
  // 弹窗样式
  .popup-container {
    background-color: #fff;
    border-radius: 10px 10px 0 0;
    overflow: hidden;
    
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
      
      .close-btn {
        width: 30px;
        height: 30px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
    
    .action-list {
      padding: 15px 0;
      
      .action-item {
        display: flex;
        align-items: center;
        padding: 15px;
        
        .action-text {
          margin-left: 15px;
          font-size: 16px;
          color: #333;
        }
        
        &.danger .action-text {
          color: #FF3B30;
        }
      }
    }
  }
  
  // 统计弹窗
  .statistics-popup {
    width: 300px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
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
      
      .close-btn {
        width: 30px;
        height: 30px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
    
    .statistics-content {
      padding: 15px;
      
      .chart-container {
        margin-bottom: 15px;
        
        .chart-title {
          font-size: 14px;
          color: #333;
          margin-bottom: 10px;
        }
        
        .chart-placeholder {
          height: 150px;
          background-color: #f5f5f5;
          display: flex;
          align-items: center;
          justify-content: center;
          border-radius: 6px;
          
          .placeholder-text {
            font-size: 14px;
            color: #999;
          }
        }
      }
      
      .statistics-list {
        .statistics-item {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 10px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .statistics-label {
            font-size: 14px;
            color: #666;
          }
          
          .statistics-value {
            font-size: 14px;
            font-weight: bold;
            color: #333;
          }
        }
      }
    }
  }
}
</style>