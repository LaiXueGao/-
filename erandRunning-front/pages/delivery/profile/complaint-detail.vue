<template>
  <view class="complaint-detail-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="售后/违规详情"
      :fixed="true"
      :shadow="true"
      background-color="#007AFF"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <view v-if="complaintDetail">
      <!-- 售后状态卡片 -->
      <view class="status-card">
        <view class="status-header">
          <view class="complaint-id">业务单号: {{ complaintDetail.complaintId }}</view>
          <view class="complaint-status" :class="complaintDetail.statusClass">
            {{ complaintDetail.statusText }}
          </view>
        </view>
        <view class="status-time">
          <text class="time-label">发生时间:</text>
          <text class="time-value">{{ complaintDetail.createTime }}</text>
        </view>
      </view>
      
      <!-- 业务详情卡片 -->
      <view class="content-card">
        <view class="complaint-info">
          <view class="info-row">
            <text class="info-label">业务类型:</text>
            <text class="info-value">{{ complaintDetail.complaintType }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">相关方:</text>
            <text class="info-value">{{ complaintDetail.targetType }} - {{ complaintDetail.targetName }}</text>
          </view>
        </view>
        
        <view class="complaint-title">
          <text class="title-label">业务标题:</text>
          <text class="title-value">{{ complaintDetail.title }}</text>
        </view>
        
        <view class="complaint-desc">
          <text class="desc-label">详细情况:</text>
          <text class="desc-content">{{ complaintDetail.description }}</text>
        </view>
        
        <view class="complaint-images" v-if="complaintDetail.images && complaintDetail.images.length > 0">
          <text class="images-label">相关图片:</text>
          <view class="images-container">
            <image 
              class="image-item" 
              v-for="(img, index) in complaintDetail.images" 
              :key="index"
              :src="img" 
              mode="aspectFill"
              @click="previewImage(complaintDetail.images, index)"
            ></image>
          </view>
        </view>
      </view>
      
      <!-- 处理进度卡片 -->
      <view class="progress-card">
        <view class="progress-title">处理进度</view>
        <view class="progress-timeline">
          <view 
            class="timeline-item" 
            v-for="(item, index) in complaintDetail.progress" 
            :key="index"
          >
            <view class="timeline-dot" :class="{ active: item.completed }"></view>
            <view class="timeline-content">
              <view class="timeline-title">{{ item.title }}</view>
              <view class="timeline-time">{{ item.time }}</view>
              <view class="timeline-desc" v-if="item.description">{{ item.description }}</view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 平台回复卡片 -->
      <view class="reply-card" v-if="complaintDetail.reply">
        <view class="reply-header">
          <text class="reply-title">平台回复</text>
          <text class="reply-time">{{ complaintDetail.replyTime }}</text>
        </view>
        <text class="reply-content">{{ complaintDetail.reply }}</text>
      </view>
      
      <!-- 操作按钮 -->
      <view class="action-buttons" v-if="complaintDetail.status == 1">
        <button class="action-btn secondary" @click="cancelComplaint">撤回申诉</button>
        <button class="action-btn primary" @click="contactService">联系客服</button>
      </view>
      
      <view class="action-buttons" v-else-if="complaintDetail.status == 2">
        <button class="action-btn primary" @click="viewOrder">查看订单</button>
      </view>
      
      <view class="action-buttons" v-else>
        <button class="action-btn primary" @click="contactService">联系客服</button>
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
      <button class="retry-btn" @click="loadComplaintDetail">重试</button>
    </view>
  </view>
</template>

<script>
  import deliveryApi from '@/api/delivery.js';
  export default {
    data() {
      return {
        complaintId: '',
        complaintDetail: null,
        loading: true
      }
    },
    
    onLoad(options) {
      if (options.id) {
        this.complaintId = options.id;
        this.loadComplaintDetail();
      }
    },
    
    methods: {
      loadComplaintDetail() {
        this.loading = true;
        deliveryApi.getViolationDetail(this.complaintId).then(res => {
          if (res) {
            this.complaintDetail = res;
          }
          this.loading = false;
        }).catch(err => {
          this.loading = false;
          uni.showToast({ title: '加载失败', icon: 'none' });
        });
      },
      
      goBack() {
        uni.navigateBack();
      },
      
      previewImage(images, current) {
        uni.previewImage({
          urls: images,
          current: current
        });
      },
      
      cancelComplaint() {
        uni.showModal({
          title: '撤回申请',
          content: '确定要撤回此项申诉吗？撤回后将无法恢复。',
          success: (res) => {
            if (res.confirm) {
              uni.showLoading({ title: '撤销中...' });
              // 这里以后可以接入 API
              setTimeout(() => {
                uni.hideLoading();
                uni.showToast({ title: '撤销成功', icon: 'success' });
                this.loadComplaintDetail();
              }, 1500);
            }
          }
        });
      },
      
      contactService() {
        uni.showActionSheet({
          itemList: ['在线客服', '电话客服'],
          success: (res) => {
            if (res.tapIndex === 0) {
              uni.navigateTo({ url: '/pages/common/customer-service' });
            } else if (res.tapIndex === 1) {
              uni.makePhoneCall({ phoneNumber: '400-888-8888' });
            }
          }
        });
      },
      
      viewOrder() {
        uni.navigateTo({
          url: `/pages/delivery/orders/detail?id=${this.complaintDetail.orderId}`
        });
      },
      
      evaluateService() {
        uni.navigateTo({
          url: `/pages/delivery/profile/complaint-evaluate?id=${this.complaintDetail.id}`
        });
      }
    }
  }
</script>


<style lang="scss" scoped>
.complaint-detail-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  // 投诉状态卡片
  .status-card {
    background-color: #fff;
    margin: 10px;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .status-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
      
      .complaint-id {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .complaint-status {
        font-size: 14px;
        padding: 4px 8px;
        border-radius: 4px;
        
        &.status-0,
        &.status-cancelled {
          background-color: #F8D7DA;
          color: #721C24;
        }
        
        &.status-1,
        &.status-processing {
          background-color: #CCE5FF;
          color: #004085;
        }
      }
    }
    
    .status-time {
      display: flex;
      
      .time-label {
        font-size: 14px;
        color: #666;
        margin-right: 5px;
      }
      
      .time-value {
        font-size: 14px;
        color: #333;
      }
    }
  }
  
  // 投诉内容卡片
  .content-card {
    background-color: #fff;
    margin: 10px;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .complaint-info {
      margin-bottom: 15px;
      
      .info-row {
        display: flex;
        margin-bottom: 8px;
        
        .info-label {
          font-size: 14px;
          color: #666;
          width: 80px;
        }
        
        .info-value {
          font-size: 14px;
          color: #333;
          flex: 1;
        }
      }
    }
    
    .complaint-title {
      margin-bottom: 15px;
      
      .title-label {
        font-size: 14px;
        color: #666;
        display: block;
        margin-bottom: 5px;
      }
      
      .title-value {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
    
    .complaint-desc {
      margin-bottom: 15px;
      
      .desc-label {
        font-size: 14px;
        color: #666;
        display: block;
        margin-bottom: 5px;
      }
      
      .desc-content {
        font-size: 14px;
        color: #333;
        line-height: 1.6;
      }
    }
    
    .complaint-images {
      .images-label {
        font-size: 14px;
        color: #666;
        display: block;
        margin-bottom: 10px;
      }
      
      .images-container {
        display: flex;
        flex-wrap: wrap;
        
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
  
  // 处理进度卡片
  .progress-card {
    background-color: #fff;
    margin: 10px;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .progress-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
      margin-bottom: 15px;
    }
    
    .progress-timeline {
      .timeline-item {
        display: flex;
        margin-bottom: 20px;
        position: relative;
        
        &:last-child {
          margin-bottom: 0;
          
          &:before {
            display: none;
          }
        }
        
        &:before {
          content: '';
          position: absolute;
          left: 9px;
          top: 18px;
          width: 2px;
          height: calc(100% + 10px);
          background-color: #f0f0f0;
        }
        
        .timeline-dot {
          width: 20px;
          height: 20px;
          border-radius: 50%;
          background-color: #f0f0f0;
          margin-right: 15px;
          margin-top: 2px;
          position: relative;
          z-index: 1;
          
          &.active {
            background-color: #007AFF;
            
            &:after {
              content: '';
              position: absolute;
              top: 50%;
              left: 50%;
              transform: translate(-50%, -50%);
              width: 8px;
              height: 8px;
              border-radius: 50%;
              background-color: #fff;
            }
          }
        }
        
        .timeline-content {
          flex: 1;
          
          .timeline-title {
            font-size: 16px;
            font-weight: bold;
            color: #333;
            margin-bottom: 5px;
          }
          
          .timeline-time {
            font-size: 12px;
            color: #999;
            margin-bottom: 5px;
          }
          
          .timeline-desc {
            font-size: 14px;
            color: #666;
            line-height: 1.5;
          }
        }
      }
    }
  }
  
  // 平台回复卡片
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
}
</style>