<template>
  <view class="review-manage">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="评价管理"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
    <view class="container">
      <!-- 评价统计 -->
      <view class="review-stats">
        <view class="stat-item">
          <text class="stat-value">4.8</text>
          <text class="stat-label">综合评分</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">256</text>
          <text class="stat-label">总评价数</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">98%</text>
          <text class="stat-label">好评率</text>
        </view>
      </view>
      
      <!-- 评分筛选 -->
      <view class="filter-section">
        <scroll-view scroll-x class="filter-scroll">
          <view class="filter-list">
            <view 
              class="filter-item" 
              :class="{ active: currentFilter === item.value }"
              v-for="item in filterOptions" 
              :key="item.value"
              @click="changeFilter(item.value)"
            >
              <text class="filter-text">{{ item.label }}</text>
              <text class="filter-count" v-if="item.count">({{ item.count }})</text>
            </view>
          </view>
        </scroll-view>
      </view>
      
      <!-- 评价列表 -->
      <view class="review-list">
        <view class="review-item" v-for="review in reviewList" :key="review.id">
          <view class="review-header">
            <view class="user-info">
              <image class="user-avatar" :src="review.userAvatar" mode="aspectFill"></image>
              <view class="user-details">
                <text class="user-name">{{ review.userName }}</text>
                <view class="review-rating">
                  <uni-rate 
                    :value="review.rating" 
                    :size="12" 
                    :readonly="true"
                    :color="'#FF9900'"
                  />
                </view>
              </view>
            </view>
            <text class="review-date">{{ review.date }}</text>
          </view>
          
          <view class="review-content">
            <text class="review-text">{{ review.content }}</text>
            <view class="review-images" v-if="review.images && review.images.length > 0">
              <image 
                class="review-image" 
                v-for="(image, index) in review.images" 
                :key="index"
                :src="image" 
                mode="aspectFill"
                @click="previewImage(image, review.images)"
              ></image>
            </view>
          </view>
          
          <view class="review-goods" v-if="review.goods">
            <text class="goods-label">商品：</text>
            <text class="goods-name">{{ review.goods.name }}</text>
          </view>
          
          <view class="review-footer">
            <view class="reply-info" v-if="review.reply">
              <text class="reply-label">商家回复：</text>
              <text class="reply-content">{{ review.reply.content }}</text>
              <text class="reply-date">{{ review.reply.date }}</text>
            </view>
            <view class="review-actions" v-else>
              <button class="action-btn" @click="showReplyInput(review.id)">
                <uni-icons type="chat" size="14" color="#FF9900"></uni-icons>
                <text>回复</text>
              </button>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view class="empty-state" v-if="reviewList.length === 0">
        <image class="empty-image" src="/static/images/empty-review.png" mode="aspectFit"></image>
        <text class="empty-text">暂无评价</text>
      </view>
    </view>
    
    <!-- 回复输入框 -->
    <view class="reply-input-container" v-if="showReplyBox">
      <view class="reply-input-wrapper">
        <input 
          v-model="replyContent" 
          type="text" 
          placeholder="请输入回复内容" 
          class="reply-input"
          @confirm="submitReply"
          focus
        />
        <button class="send-btn" @click="submitReply">发送</button>
        <button class="cancel-btn" @click="hideReplyInput">取消</button>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 当前筛选条件
      currentFilter: 'all',
      
      // 筛选选项
      filterOptions: [
        { label: '全部', value: 'all', count: 256 },
        { label: '好评', value: 'good', count: 250 },
        { label: '中评', value: 'medium', count: 4 },
        { label: '差评', value: 'bad', count: 2 },
        { label: '有图', value: 'hasImage', count: 120 },
        { label: '待回复', value: 'pending', count: 15 }
      ],
      
      // 评价列表
      reviewList: [
        {
          id: 1,
          userId: 101,
          userName: '美食达人',
          userAvatar: '/static/images/avatar1.png',
          rating: 5,
          content: '味道非常棒，包装也很精美，配送速度很快，下次还会再点的！',
          images: [
            '/static/images/review1.jpg',
            '/static/images/review2.jpg'
          ],
          date: '2023-06-15 18:30',
          goods: {
            id: 1,
            name: '招牌红烧肉套餐'
          },
          reply: {
            content: '感谢您的评价，我们会继续努力提供更好的服务和美食！',
            date: '2023-06-15 19:00'
          }
        },
        {
          id: 2,
          userId: 102,
          userName: '小吃货',
          userAvatar: '/static/images/avatar2.png',
          rating: 5,
          content: '超级好吃，分量也很足，性价比很高，强烈推荐！',
          images: [],
          date: '2023-06-15 12:20',
          goods: {
            id: 2,
            name: '香辣鸡腿堡套餐'
          },
          reply: null
        },
        {
          id: 3,
          userId: 103,
          userName: '吃货小王子',
          userAvatar: '/static/images/avatar3.png',
          rating: 4,
          content: '味道不错，就是配送时间有点长，希望下次能快一点。',
          images: [
            '/static/images/review3.jpg'
          ],
          date: '2023-06-14 20:15',
          goods: {
            id: 3,
            name: '麻辣香锅'
          },
          reply: null
        },
        {
          id: 4,
          userId: 104,
          userName: '美食探索者',
          userAvatar: '/static/images/avatar4.png',
          rating: 3,
          content: '味道一般，分量有点少，价格有点贵，不太划算。',
          images: [],
          date: '2023-06-14 18:45',
          goods: {
            id: 4,
            name: '招牌牛肉面'
          },
          reply: null
        }
      ],
      
      // 是否显示回复输入框
      showReplyBox: false,
      
      // 当前回复的评价ID
      currentReplyId: null,
      
      // 回复内容
      replyContent: ''
    }
  },
  
  onLoad() {
    // 加载评价列表
  },
  
  methods: {
    // 切换筛选条件
    changeFilter(value) {
      this.currentFilter = value;
      this.loadReviews();
    },
    
    // 加载评价列表
    loadReviews() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        // 这里应该根据筛选条件加载不同的评价数据
        // 为了演示，我们直接使用现有数据
      }, 500);
    },
    
    // 预览图片
    previewImage(current, urls) {
      uni.previewImage({
        current: current,
        urls: urls
      });
    },
    
    // 显示回复输入框
    showReplyInput(reviewId) {
      this.currentReplyId = reviewId;
      this.showReplyBox = true;
      this.replyContent = '';
    },
    
    // 隐藏回复输入框
    hideReplyInput() {
      this.showReplyBox = false;
      this.currentReplyId = null;
      this.replyContent = '';
    },
    
    // 提交回复
    submitReply() {
      if (!this.replyContent.trim()) {
        uni.showToast({
          title: '请输入回复内容',
          icon: 'none'
        });
        return;
      }
      
      // 模拟API请求
      uni.showLoading({
        title: '回复中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        
        // 更新评价列表
        const reviewIndex = this.reviewList.findIndex(item => item.id === this.currentReplyId);
        if (reviewIndex !== -1) {
          this.reviewList[reviewIndex].reply = {
            content: this.replyContent.trim(),
            date: this.formatDate(new Date())
          };
        }
        
        uni.showToast({
          title: '回复成功',
          icon: 'success'
        });
        
        this.hideReplyInput();
      }, 500);
    },
    
    // 格式化日期
    formatDate(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    }
  }
}
</script>

<style lang="scss" scoped>
.review-manage {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 评价统计
  .review-stats {
    display: flex;
    background-color: #fff;
    padding: 15px;
    margin-bottom: 10px;
    
    .stat-item {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .stat-value {
        font-size: 20px;
        font-weight: bold;
        color: #FF9900;
        margin-bottom: 5px;
      }
      
      .stat-label {
        font-size: 12px;
        color: #999;
      }
    }
  }
  
  // 筛选区域
  .filter-section {
    background-color: #fff;
    margin-bottom: 10px;
    padding: 10px 0;
    
    .filter-scroll {
      white-space: nowrap;
      
      .filter-list {
        display: flex;
        padding: 0 15px;
        
        .filter-item {
          display: flex;
          align-items: center;
          padding: 8px 15px;
          margin-right: 10px;
          background-color: #f5f5f5;
          border-radius: 20px;
          white-space: nowrap;
          
          &.active {
            background-color: #FF9900;
            
            .filter-text {
              color: #fff;
            }
            
            .filter-count {
              color: #fff;
            }
          }
          
          .filter-text {
            font-size: 14px;
            color: #333;
          }
          
          .filter-count {
            font-size: 12px;
            color: #999;
            margin-left: 3px;
          }
        }
      }
    }
  }
  
  // 评价列表
  .review-list {
    .review-item {
      background-color: #fff;
      padding: 15px;
      margin-bottom: 10px;
      
      .review-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 10px;
        
        .user-info {
          display: flex;
          align-items: center;
          
          .user-avatar {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            margin-right: 10px;
          }
          
          .user-details {
            .user-name {
              display: block;
              font-size: 14px;
              color: #333;
              margin-bottom: 3px;
            }
            
            .review-rating {
              display: flex;
            }
          }
        }
        
        .review-date {
          font-size: 12px;
          color: #999;
        }
      }
      
      .review-content {
        margin-bottom: 10px;
        
        .review-text {
          display: block;
          font-size: 14px;
          color: #333;
          line-height: 1.5;
          margin-bottom: 10px;
        }
        
        .review-images {
          display: flex;
          flex-wrap: wrap;
          
          .review-image {
            width: 80px;
            height: 80px;
            border-radius: 6px;
            margin-right: 10px;
            margin-bottom: 10px;
          }
        }
      }
      
      .review-goods {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        
        .goods-label {
          font-size: 12px;
          color: #999;
        }
        
        .goods-name {
          font-size: 12px;
          color: #666;
        }
      }
      
      .review-footer {
        .reply-info {
          background-color: #f8f8f8;
          padding: 10px;
          border-radius: 6px;
          
          .reply-label {
            font-size: 12px;
            color: #FF9900;
            margin-right: 5px;
          }
          
          .reply-content {
            font-size: 13px;
            color: #333;
            line-height: 1.5;
          }
          
          .reply-date {
            display: block;
            font-size: 12px;
            color: #999;
            margin-top: 5px;
            text-align: right;
          }
        }
        
        .review-actions {
          display: flex;
          justify-content: flex-end;
          
          .action-btn {
            display: flex;
            align-items: center;
            justify-content: center;
            height: 30px;
            padding: 0 15px;
            background-color: #fff;
            color: #FF9900;
            font-size: 12px;
            border: 1px solid #FF9900;
            border-radius: 15px;
            
            text {
              margin-left: 5px;
            }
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
    justify-content: center;
    padding: 50px 20px;
    
    .empty-image {
      width: 120px;
      height: 120px;
      margin-bottom: 20px;
    }
    
    .empty-text {
      font-size: 16px;
      color: #999;
    }
  }
  
  // 回复输入框
  .reply-input-container {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background-color: #fff;
    padding: 10px 15px;
    border-top: 1px solid #eee;
    z-index: 999;
    
    .reply-input-wrapper {
      display: flex;
      align-items: center;
      
      .reply-input {
        flex: 1;
        height: 36px;
        line-height: 36px;
        padding: 0 10px;
        border: 1px solid #eee;
        border-radius: 18px;
        font-size: 14px;
        margin-right: 10px;
      }
      
      .send-btn {
        height: 36px;
        line-height: 36px;
        padding: 0 15px;
        background-color: #FF9900;
        color: #fff;
        font-size: 14px;
        border-radius: 18px;
        border: none;
        margin-right: 10px;
      }
      
      .cancel-btn {
        height: 36px;
        line-height: 36px;
        padding: 0 15px;
        background-color: #f5f5f5;
        color: #666;
        font-size: 14px;
        border-radius: 18px;
        border: none;
      }
    }
  }
}
</style>