<template>
  <view class="marketing-manage">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="营销活动"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      right-icon="plus"
      @clickRight="createActivity"
    />
    
    <view class="container">
      <!-- 活动统计 -->
      <view class="activity-stats">
        <view class="stat-item">
          <text class="stat-value">3</text>
          <text class="stat-label">进行中</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">5</text>
          <text class="stat-label">已结束</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">2</text>
          <text class="stat-label">待开始</text>
        </view>
      </view>
      
      <!-- 活动类型筛选 -->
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
            </view>
          </view>
        </scroll-view>
      </view>
      
      <!-- 活动列表 -->
      <view class="activity-list">
        <view class="activity-item" v-for="activity in activityList" :key="activity.id">
          <view class="activity-header">
            <view class="activity-type" :class="activity.type">
              <text class="type-text">{{ getActivityTypeText(activity.type) }}</text>
            </view>
            <view class="activity-status" :class="activity.status">
              <text class="status-text">{{ getActivityStatusText(activity.status) }}</text>
            </view>
          </view>
          
          <view class="activity-content">
            <text class="activity-title">{{ activity.title }}</text>
            <text class="activity-desc">{{ activity.description }}</text>
            
            <view class="activity-time">
              <text class="time-label">活动时间：</text>
              <text class="time-value">{{ activity.startTime }} 至 {{ activity.endTime }}</text>
            </view>
            
            <view class="activity-data" v-if="activity.status === 'ongoing' || activity.status === 'ended'">
              <view class="data-item">
                <text class="data-label">参与人数</text>
                <text class="data-value">{{ activity.participantCount }}</text>
              </view>
              <view class="data-item">
                <text class="data-label">订单数</text>
                <text class="data-value">{{ activity.orderCount }}</text>
              </view>
              <view class="data-item">
                <text class="data-label">优惠金额</text>
                <text class="data-value">¥{{ activity.discountAmount }}</text>
              </view>
            </view>
          </view>
          
          <view class="activity-actions">
            <button class="action-btn edit-btn" @click="editActivity(activity)">
              <uni-icons type="compose" size="14" color="#FF9900"></uni-icons>
              <text>编辑</text>
            </button>
            <button class="action-btn stop-btn" v-if="activity.status === 'ongoing'" @click="stopActivity(activity)">
              <uni-icons type="close" size="14" color="#FF3B30"></uni-icons>
              <text>停止</text>
            </button>
            <button class="action-btn delete-btn" v-else @click="deleteActivity(activity)">
              <uni-icons type="trash" size="14" color="#FF3B30"></uni-icons>
              <text>删除</text>
            </button>
            <button class="action-btn view-btn" @click="viewActivity(activity)">
              <uni-icons type="eye" size="14" color="#666"></uni-icons>
              <text>查看</text>
            </button>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view class="empty-state" v-if="activityList.length === 0">
        <image class="empty-image" src="/static/images/empty-activity.png" mode="aspectFit"></image>
        <text class="empty-text">暂无活动</text>
        <button class="add-first-btn" @click="createActivity">创建第一个活动</button>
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
        { label: '全部', value: 'all' },
        { label: '满减活动', value: 'discount' },
        { label: '优惠券', value: 'coupon' },
        { label: '特价商品', value: 'special' },
        { label: '新人专享', value: 'newcomer' }
      ],
      
      // 活动列表
      activityList: [
        {
          id: 1,
          type: 'discount',
          title: '满50减10',
          description: '订单满50元立减10元，每人限用1次',
          startTime: '2023-06-01',
          endTime: '2023-06-30',
          status: 'ongoing',
          participantCount: 128,
          orderCount: 95,
          discountAmount: 950
        },
        {
          id: 2,
          type: 'coupon',
          title: '新人专享优惠券',
          description: '新用户注册即送20元优惠券，满30可用',
          startTime: '2023-06-01',
          endTime: '2023-07-31',
          status: 'ongoing',
          participantCount: 56,
          orderCount: 42,
          discountAmount: 840
        },
        {
          id: 3,
          type: 'special',
          title: '特价汉堡套餐',
          description: '招牌汉堡套餐特价19.9元，原价29.9元',
          startTime: '2023-06-15',
          endTime: '2023-06-25',
          status: 'ongoing',
          participantCount: 87,
          orderCount: 87,
          discountAmount: 870
        },
        {
          id: 4,
          type: 'discount',
          title: '满100减25',
          description: '订单满100元立减25元，每人限用2次',
          startTime: '2023-05-01',
          endTime: '2023-05-31',
          status: 'ended',
          participantCount: 156,
          orderCount: 210,
          discountAmount: 5250
        },
        {
          id: 5,
          type: 'newcomer',
          title: '新人首单立减5元',
          description: '新用户首单立减5元，无门槛使用',
          startTime: '2023-04-01',
          endTime: '2023-04-30',
          status: 'ended',
          participantCount: 98,
          orderCount: 98,
          discountAmount: 490
        }
      ]
    }
  },
  
  onLoad() {
    // 加载活动列表
  },
  
  methods: {
    // 创建活动
    createActivity() {
      uni.navigateTo({
        url: '/pages/merchant/marketing/create'
      });
    },
    
    // 编辑活动
    editActivity(activity) {
      uni.navigateTo({
        url: `/pages/merchant/marketing/edit?id=${activity.id}`
      });
    },
    
    // 查看活动
    viewActivity(activity) {
      uni.navigateTo({
        url: `/pages/merchant/marketing/detail?id=${activity.id}`
      });
    },
    
    // 停止活动
    stopActivity(activity) {
      uni.showModal({
        title: '提示',
        content: `确定要停止"${activity.title}"活动吗？`,
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '停止中...'
            });
            
            setTimeout(() => {
              uni.hideLoading();
              
              // 更新活动状态
              const index = this.activityList.findIndex(item => item.id === activity.id);
              if (index !== -1) {
                this.activityList[index].status = 'stopped';
              }
              
              uni.showToast({
                title: '活动已停止',
                icon: 'success'
              });
            }, 500);
          }
        }
      });
    },
    
    // 删除活动
    deleteActivity(activity) {
      uni.showModal({
        title: '提示',
        content: `确定要删除"${activity.title}"活动吗？`,
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '删除中...'
            });
            
            setTimeout(() => {
              uni.hideLoading();
              
              // 从列表中移除活动
              const index = this.activityList.findIndex(item => item.id === activity.id);
              if (index !== -1) {
                this.activityList.splice(index, 1);
              }
              
              uni.showToast({
                title: '删除成功',
                icon: 'success'
              });
            }, 500);
          }
        }
      });
    },
    
    // 切换筛选条件
    changeFilter(value) {
      this.currentFilter = value;
      this.loadActivities();
    },
    
    // 加载活动列表
    loadActivities() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        // 这里应该根据筛选条件加载不同的活动数据
        // 为了演示，我们直接使用现有数据
      }, 500);
    },
    
    // 获取活动类型文本
    getActivityTypeText(type) {
      const typeMap = {
        'discount': '满减',
        'coupon': '优惠券',
        'special': '特价',
        'newcomer': '新人专享'
      };
      return typeMap[type] || '其他';
    },
    
    // 获取活动状态文本
    getActivityStatusText(status) {
      const statusMap = {
        'pending': '待开始',
        'ongoing': '进行中',
        'ended': '已结束',
        'stopped': '已停止'
      };
      return statusMap[status] || '未知';
    }
  }
}
</script>

<style lang="scss" scoped>
.marketing-manage {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding: 10px;
    padding-bottom: 20px;
  }
  
  // 活动统计
  .activity-stats {
    display: flex;
    background-color: #fff;
    padding: 15px;
    margin-bottom: 10px;
    border-radius: 8px;
    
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
    border-radius: 8px;
    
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
          }
          
          .filter-text {
            font-size: 14px;
            color: #333;
          }
        }
      }
    }
  }
  
  // 活动列表
  .activity-list {
    .activity-item {
      background-color: #fff;
      padding: 15px;
      margin-bottom: 10px;
      border-radius: 8px;
      
      .activity-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 10px;
        
        .activity-type {
          padding: 4px 8px;
          border-radius: 4px;
          
          &.discount {
            background-color: #FFE8D6;
            
            .type-text {
              color: #FF9900;
            }
          }
          
          &.coupon {
            background-color: #E6F7FF;
            
            .type-text {
              color: #1890FF;
            }
          }
          
          &.special {
            background-color: #F6FFED;
            
            .type-text {
              color: #52C41A;
            }
          }
          
          &.newcomer {
            background-color: #FFF1F0;
            
            .type-text {
              color: #FF4D4F;
            }
          }
          
          .type-text {
            font-size: 12px;
            font-weight: bold;
          }
        }
        
        .activity-status {
          padding: 4px 8px;
          border-radius: 4px;
          
          &.pending {
            background-color: #F0F0F0;
            
            .status-text {
              color: #999;
            }
          }
          
          &.ongoing {
            background-color: #F6FFED;
            
            .status-text {
              color: #52C41A;
            }
          }
          
          &.ended {
            background-color: #F0F0F0;
            
            .status-text {
              color: #999;
            }
          }
          
          &.stopped {
            background-color: #FFF1F0;
            
            .status-text {
              color: #FF4D4F;
            }
          }
          
          .status-text {
            font-size: 12px;
          }
        }
      }
      
      .activity-content {
        margin-bottom: 15px;
        
        .activity-title {
          display: block;
          font-size: 16px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .activity-desc {
          display: block;
          font-size: 14px;
          color: #666;
          margin-bottom: 10px;
          line-height: 1.4;
        }
        
        .activity-time {
          display: flex;
          align-items: center;
          margin-bottom: 10px;
          
          .time-label {
            font-size: 12px;
            color: #999;
          }
          
          .time-value {
            font-size: 12px;
            color: #666;
          }
        }
        
        .activity-data {
          display: flex;
          background-color: #f8f8f8;
          padding: 10px;
          border-radius: 6px;
          
          .data-item {
            flex: 1;
            display: flex;
            flex-direction: column;
            align-items: center;
            
            .data-label {
              font-size: 12px;
              color: #999;
              margin-bottom: 3px;
            }
            
            .data-value {
              font-size: 14px;
              font-weight: bold;
              color: #333;
            }
          }
        }
      }
      
      .activity-actions {
        display: flex;
        justify-content: flex-end;
        
        .action-btn {
          display: flex;
          align-items: center;
          justify-content: center;
          height: 30px;
          padding: 0 10px;
          margin-left: 10px;
          border-radius: 15px;
          font-size: 12px;
          border: 1px solid;
          
          text {
            margin-left: 3px;
          }
          
          &.edit-btn {
            background-color: #fff;
            color: #FF9900;
            border-color: #FF9900;
          }
          
          &.stop-btn {
            background-color: #fff;
            color: #FF3B30;
            border-color: #FF3B30;
          }
          
          &.delete-btn {
            background-color: #fff;
            color: #FF3B30;
            border-color: #FF3B30;
          }
          
          &.view-btn {
            background-color: #f5f5f5;
            color: #666;
            border-color: #eee;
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
      margin-bottom: 20px;
    }
    
    .add-first-btn {
      width: 200px;
      height: 40px;
      line-height: 40px;
      text-align: center;
      background-color: #FF9900;
      color: #fff;
      font-size: 14px;
      border-radius: 20px;
      border: none;
    }
  }
}
</style>