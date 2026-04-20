<template>
  <view class="evaluation-detail-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="评价详情"
      :fixed="true"
      :shadow="true"
      background-color="#007AFF"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <view v-if="evaluationDetail">
      <!-- 用户信息卡片 -->
      <view class="user-card">
        <view class="user-info">
          <image class="user-avatar" :src="evaluationDetail.userAvatar || '/static/default-avatar.png'" mode="aspectFill"></image>
          <view class="user-details">
            <text class="user-name">{{ evaluationDetail.userName }}</text>
            <text class="order-info">{{ evaluationDetail.orderInfo }}</text>
            <text class="order-time">{{ evaluationDetail.orderTime }}</text>
          </view>
        </view>
        <view class="evaluation-time">{{ evaluationDetail.createTime }}</view>
      </view>
      
      <!-- 评价内容卡片 -->
      <view class="content-card">
        <view class="rating-section">
          <view class="rating-stars">
            <uni-rate 
              :value="evaluationDetail.rating" 
              :size="20"
              :readonly="true"
              color="#FFD700"
            />
            <text class="rating-text">{{ evaluationDetail.ratingText }}</text>
          </view>
          <text class="rating-score">{{ evaluationDetail.rating }}.0分</text>
        </view>
        
        <view class="tags-section" v-if="evaluationDetail.tags && evaluationDetail.tags.length > 0">
          <text class="section-title">评价标签</text>
          <view class="tags-container">
            <text 
              class="tag-item" 
              v-for="(tag, index) in evaluationDetail.tags" 
              :key="index"
            >{{ tag }}</text>
          </view>
        </view>
        
        <view class="comment-section" v-if="evaluationDetail.comment">
          <text class="section-title">评价内容</text>
          <text class="comment-content">{{ evaluationDetail.comment }}</text>
        </view>
        
        <view class="images-section" v-if="evaluationDetail.images && evaluationDetail.images.length > 0">
          <text class="section-title">评价图片</text>
          <view class="images-container">
            <image 
              class="image-item" 
              v-for="(img, index) in evaluationDetail.images" 
              :key="index"
              :src="img" 
              mode="aspectFill"
              @click="previewImage(evaluationDetail.images, index)"
            ></image>
          </view>
        </view>
      </view>
      
      <!-- 商家回复卡片 -->
      <view class="reply-card" v-if="evaluationDetail.reply">
        <view class="reply-header">
          <text class="reply-title">商家回复</text>
          <text class="reply-time">{{ evaluationDetail.replyTime }}</text>
        </view>
        <text class="reply-content">{{ evaluationDetail.reply }}</text>
      </view>
      
      <!-- 订单信息卡片 -->
      <view class="order-card">
        <text class="section-title">订单信息</text>
        <view class="order-details">
          <view class="detail-item">
            <text class="detail-label">订单编号</text>
            <text class="detail-value">{{ evaluationDetail.orderNo }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">下单时间</text>
            <text class="detail-value">{{ evaluationDetail.orderTime }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">完成时间</text>
            <text class="detail-value">{{ evaluationDetail.completeTime }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">配送距离</text>
            <text class="detail-value">{{ evaluationDetail.distance }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">配送时长</text>
            <text class="detail-value">{{ evaluationDetail.duration }}</text>
          </view>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="action-buttons">
        <button class="action-btn secondary" @click="contactUser">联系用户</button>
        <button class="action-btn primary" @click="viewOrder">查看订单</button>
      </view>
    </view>
    
    <!-- 加载状态 -->
    <view class="loading-state" v-else-if="loading">
      <uni-load-more status="loading" />
    </view>
    
    <!-- 错误状态 -->
    <view class="error-state" v-else>
      <image class="error-icon" src="/static/error.png" mode="aspectFit"></image>
      <text class="error-text">加载失败</text>
      <button class="retry-btn" @click="loadEvaluationDetail">重试</button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      evaluationId: '',
      evaluationDetail: null,
      loading: true
    }
  },
  
  onLoad(options) {
    if (options.id) {
      this.evaluationId = options.id;
      this.loadEvaluationDetail();
    }
  },
  
  methods: {
    // 加载评价详情
    loadEvaluationDetail() {
      this.loading = true;
      
      // 模拟API请求
      setTimeout(() => {
        this.evaluationDetail = {
          id: this.evaluationId,
          userName: '张先生',
          userAvatar: '',
          orderInfo: '订单号: DD20230520001',
          orderNo: 'DD20230520001',
          orderTime: '2023-05-20 11:30:00',
          completeTime: '2023-05-20 12:15:00',
          rating: 5,
          ratingText: '非常满意',
          tags: ['服务态度好', '配送快', '包装完好'],
          comment: '配送员服务态度非常好，送餐速度快，食物包装完好，没有洒漏，非常满意！会继续支持！',
          images: [
            'https://picsum.photos/seed/eval1/300/300.jpg',
            'https://picsum.photos/seed/eval2/300/300.jpg',
            'https://picsum.photos/seed/eval3/300/300.jpg'
          ],
          reply: '感谢您的认可，我们会继续努力提供更好的服务！期待您的下次光临！',
          replyTime: '2023-05-20 14:30:00',
          createTime: '2023-05-20 12:30',
          distance: '3.2公里',
          duration: '25分钟'
        };
        this.loading = false;
      }, 1000);
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 预览图片
    previewImage(images, current) {
      uni.previewImage({
        urls: images,
        current: current
      });
    },
    
    // 联系用户
    contactUser() {
      uni.showActionSheet({
        itemList: ['拨打电话', '发送短信'],
        success: (res) => {
          if (res.tapIndex === 0) {
            // 拨打电话
            uni.makePhoneCall({
              phoneNumber: '13800138000'
            });
          } else if (res.tapIndex === 1) {
            // 发送短信
            uni.showToast({
              title: '正在开发中',
              icon: 'none'
            });
          }
        }
      });
    },
    
    // 查看订单
    viewOrder() {
      uni.navigateTo({
        url: `/pages/delivery/orders/order-detail?id=${this.evaluationDetail.orderNo}`
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.evaluation-detail-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  // 用户信息卡片
  .user-card {
    background-color: #fff;
    margin: 10px;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    
    .user-info {
      display: flex;
      align-items: flex-start;
      
      .user-avatar {
        width: 50px;
        height: 50px;
        border-radius: 25px;
        margin-right: 15px;
      }
      
      .user-details {
        display: flex;
        flex-direction: column;
        
        .user-name {
          font-size: 18px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .order-info {
          font-size: 14px;
          color: #666;
          margin-bottom: 3px;
        }
        
        .order-time {
          font-size: 12px;
          color: #999;
        }
      }
    }
    
    .evaluation-time {
      font-size: 12px;
      color: #999;
    }
  }
  
  // 评价内容卡片
  .content-card {
    background-color: #fff;
    margin: 10px;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .rating-section {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;
      
      .rating-stars {
        display: flex;
        align-items: center;
        
        .rating-text {
          font-size: 16px;
          color: #666;
          margin-left: 10px;
        }
      }
      
      .rating-score {
        font-size: 18px;
        font-weight: bold;
        color: #FFD700;
      }
    }
    
    .tags-section {
      margin-bottom: 15px;
      
      .tags-container {
        display: flex;
        flex-wrap: wrap;
        margin-top: 10px;
        
        .tag-item {
          background-color: #f0f0f0;
          color: #666;
          font-size: 14px;
          padding: 6px 12px;
          border-radius: 4px;
          margin-right: 10px;
          margin-bottom: 8px;
        }
      }
    }
    
    .comment-section {
      margin-bottom: 15px;
      
      .comment-content {
        font-size: 16px;
        color: #333;
        line-height: 1.6;
        margin-top: 10px;
      }
    }
    
    .images-section {
      .images-container {
        display: flex;
        flex-wrap: wrap;
        margin-top: 10px;
        
        .image-item {
          width: 100px;
          height: 100px;
          border-radius: 8px;
          margin-right: 10px;
          margin-bottom: 10px;
        }
      }
    }
  }
  
  // 商家回复卡片
  .reply-card {
    background-color: #fff;
    margin: 10px;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    border-left: 4px solid #007AFF;
    
    .reply-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
      
      .reply-title {
        font-size: 16px;
        font-weight: bold;
        color: #007AFF;
      }
      
      .reply-time {
        font-size: 12px;
        color: #999;
      }
    }
    
    .reply-content {
      font-size: 14px;
      color: #333;
      line-height: 1.5;
    }
  }
  
  // 订单信息卡片
  .order-card {
    background-color: #fff;
    margin: 10px;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .order-details {
      margin-top: 10px;
      
      .detail-item {
        display: flex;
        justify-content: space-between;
        padding: 10px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .detail-label {
          font-size: 14px;
          color: #666;
        }
        
        .detail-value {
          font-size: 14px;
          color: #333;
        }
      }
    }
  }
  
  // 操作按钮
  .action-buttons {
    display: flex;
    padding: 15px;
    background-color: #fff;
    margin-top: 10px;
    
    .action-btn {
      flex: 1;
      height: 44px;
      line-height: 44px;
      text-align: center;
      border-radius: 22px;
      font-size: 16px;
      margin: 0 5px;
      
      &.secondary {
        background-color: #f5f5f5;
        color: #333;
        border: none;
      }
      
      &.primary {
        background-color: #007AFF;
        color: #fff;
        border: none;
      }
    }
  }
  
  // 加载状态
  .loading-state {
    display: flex;
    justify-content: center;
    padding: 50px 0;
  }
  
  // 错误状态
  .error-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 50px 0;
    
    .error-icon {
      width: 80px;
      height: 80px;
      margin-bottom: 15px;
    }
    
    .error-text {
      font-size: 16px;
      color: #999;
      margin-bottom: 20px;
    }
    
    .retry-btn {
      background-color: #007AFF;
      color: #fff;
      border: none;
      border-radius: 22px;
      padding: 8px 24px;
      font-size: 14px;
    }
  }
  
  // 通用标题样式
  .section-title {
    font-size: 16px;
    font-weight: bold;
    color: #333;
  }
}
</style>