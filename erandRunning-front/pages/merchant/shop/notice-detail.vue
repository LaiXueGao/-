<template>
  <view class="notice-detail">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="公告详情"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
      right-icon="more-filled"
      @clickRight="showMoreActions"
    />
    
    <!-- 公告内容 -->
    <view class="notice-content" v-if="noticeDetail">
      <view class="notice-header">
        <text class="notice-title">{{ noticeDetail.title }}</text>
        <view class="notice-status" :class="noticeDetail.status">
          <text class="status-text">{{ getStatusText(noticeDetail.status) }}</text>
        </view>
      </view>
      
      <view class="notice-info">
        <view class="info-item">
          <text class="info-label">发布时间</text>
          <text class="info-value">{{ noticeDetail.publishTime }}</text>
        </view>
        <view class="info-item">
          <text class="info-label">浏览次数</text>
          <text class="info-value">{{ noticeDetail.viewCount }}次</text>
        </view>
      </view>
      
      <view class="notice-body">
        <text class="notice-text">{{ noticeDetail.content }}</text>
      </view>
      
      <view class="notice-images" v-if="noticeDetail.images && noticeDetail.images.length > 0">
        <view 
          class="image-item" 
          v-for="(image, index) in noticeDetail.images" 
          :key="index"
          @click="previewImage(index)"
        >
          <image class="notice-image" :src="image" mode="aspectFill"></image>
        </view>
      </view>
    </view>
    
    <!-- 操作按钮 -->
    <view class="action-buttons" v-if="noticeDetail">
      <button class="action-btn edit" @click="editNotice">编辑</button>
      <button class="action-btn" :class="noticeDetail.status === 'published' ? 'offline' : 'online'" @click="toggleStatus">
        {{ noticeDetail.status === 'published' ? '下架' : '发布' }}
      </button>
      <button class="action-btn delete" @click="deleteNotice">删除</button>
    </view>
    
    <!-- 更多操作弹窗 -->
    <uni-popup ref="morePopup" type="bottom">
      <view class="more-popup">
        <view class="popup-header">
          <text class="popup-title">更多操作</text>
          <view class="close-btn" @click="closeMorePopup">×</view>
        </view>
        <view class="popup-content">
          <view class="action-item" @click="copyNotice">
            <text class="action-text">复制公告</text>
          </view>
          <view class="action-item" @click="shareNotice">
            <text class="action-text">分享公告</text>
          </view>
          <view class="action-item" @click="setTop" v-if="!noticeDetail.isTop">
            <text class="action-text">置顶公告</text>
          </view>
          <view class="action-item" @click="cancelTop" v-if="noticeDetail.isTop">
            <text class="action-text">取消置顶</text>
          </view>
          <view class="action-item" @click="viewStatistics">
            <text class="action-text">查看统计</text>
          </view>
        </view>
      </view>
    </uni-popup>
    
    <!-- 统计弹窗 -->
    <uni-popup ref="statisticsPopup" type="center">
      <view class="statistics-popup">
        <view class="popup-header">
          <text class="popup-title">公告统计</text>
          <view class="close-btn" @click="closeStatisticsPopup">×</view>
        </view>
        <view class="popup-content">
          <view class="stat-item">
            <text class="stat-label">总浏览量</text>
            <text class="stat-value">{{ statistics.totalViews }}</text>
          </view>
          <view class="stat-item">
            <text class="stat-label">今日浏览量</text>
            <text class="stat-value">{{ statistics.todayViews }}</text>
          </view>
          <view class="stat-item">
            <text class="stat-label">昨日浏览量</text>
            <text class="stat-value">{{ statistics.yesterdayViews }}</text>
          </view>
          <view class="stat-item">
            <text class="stat-label">平均停留时长</text>
            <text class="stat-value">{{ statistics.avgStayTime }}</text>
          </view>
          <view class="stat-chart">
            <text class="chart-title">最近7天浏览趋势</text>
            <view class="chart-container">
              <!-- 这里可以集成图表组件，如uCharts -->
              <text class="chart-placeholder">图表加载中...</text>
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
      // 公告ID
      noticeId: null,
      
      // 公告详情
      noticeDetail: null,
      
      // 统计数据
      statistics: {
        totalViews: 156,
        todayViews: 23,
        yesterdayViews: 31,
        avgStayTime: '1分23秒'
      }
    }
  },
  
  onLoad(options) {
    if (options.id) {
      this.noticeId = options.id;
      this.loadNoticeDetail();
    }
  },
  
  methods: {
    // 加载公告详情
    loadNoticeDetail() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 模拟数据
        this.noticeDetail = {
          id: this.noticeId,
          title: '五一劳动节放假通知',
          content: '尊敬的顾客，本店将于5月1日至5月3日放假，期间暂停营业，5月4日恢复正常营业，给您带来的不便敬请谅解。\n\n放假期间如有任何问题，可以通过以下方式联系我们：\n1. 客服电话：400-123-4567\n2. 微信客服：shop123\n\n感谢您的理解与支持！',
          status: 'published', // published, draft
          isTop: true,
          publishTime: '2023-04-28 10:00',
          viewCount: 156,
          images: [
            'https://picsum.photos/seed/notice1/400/300.jpg',
            'https://picsum.photos/seed/notice2/400/300.jpg'
          ]
        };
        
        uni.hideLoading();
      }, 1000);
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 获取状态文本
    getStatusText(status) {
      return status === 'published' ? '已发布' : '草稿';
    },
    
    // 显示更多操作
    showMoreActions() {
      this.$refs.morePopup.open();
    },
    
    // 关闭更多操作弹窗
    closeMorePopup() {
      this.$refs.morePopup.close();
    },
    
    // 编辑公告
    editNotice() {
      uni.navigateTo({
        url: `/pages/merchant/shop/notice-edit?id=${this.noticeId}`
      });
    },
    
    // 切换公告状态
    toggleStatus() {
      const action = this.noticeDetail.status === 'published' ? '下架' : '发布';
      uni.showModal({
        title: `${action}公告`,
        content: `确定要${action}此公告吗？`,
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '处理中...'
            });
            
            setTimeout(() => {
              this.noticeDetail.status = this.noticeDetail.status === 'published' ? 'draft' : 'published';
              uni.hideLoading();
              uni.showToast({
                title: `${action}成功`,
                icon: 'success'
              });
            }, 1000);
          }
        }
      });
    },
    
    // 删除公告
    deleteNotice() {
      uni.showModal({
        title: '删除公告',
        content: '确定要删除此公告吗？删除后不可恢复。',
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
              
              // 返回上一页
              setTimeout(() => {
                uni.navigateBack();
              }, 1500);
            }, 1000);
          }
        }
      });
    },
    
    // 复制公告
    copyNotice() {
      this.closeMorePopup();
      
      // 模拟API请求
      uni.showLoading({
        title: '复制中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        uni.showToast({
          title: '复制成功',
          icon: 'success'
        });
        
        // 跳转到编辑页面
        setTimeout(() => {
          uni.navigateTo({
            url: '/pages/merchant/shop/notice-edit?mode=copy'
          });
        }, 1500);
      }, 1000);
    },
    
    // 分享公告
    shareNotice() {
      this.closeMorePopup();
      
      // 模拟分享功能
      uni.share({
        provider: 'weixin',
        scene: 'WXSceneSession',
        type: 0,
        href: `https://example.com/notice/${this.noticeId}`,
        title: this.noticeDetail.title,
        summary: this.noticeDetail.content.substring(0, 50),
        imageUrl: this.noticeDetail.images && this.noticeDetail.images.length > 0 ? this.noticeDetail.images[0] : '',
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
    
    // 置顶公告
    setTop() {
      this.closeMorePopup();
      
      // 模拟API请求
      uni.showLoading({
        title: '设置中...'
      });
      
      setTimeout(() => {
        this.noticeDetail.isTop = true;
        uni.hideLoading();
        uni.showToast({
          title: '置顶成功',
          icon: 'success'
        });
      }, 1000);
    },
    
    // 取消置顶
    cancelTop() {
      this.closeMorePopup();
      
      // 模拟API请求
      uni.showLoading({
        title: '取消中...'
      });
      
      setTimeout(() => {
        this.noticeDetail.isTop = false;
        uni.hideLoading();
        uni.showToast({
          title: '取消置顶成功',
          icon: 'success'
        });
      }, 1000);
    },
    
    // 查看统计
    viewStatistics() {
      this.closeMorePopup();
      this.$refs.statisticsPopup.open();
    },
    
    // 关闭统计弹窗
    closeStatisticsPopup() {
      this.$refs.statisticsPopup.close();
    },
    
    // 预览图片
    previewImage(index) {
      if (this.noticeDetail.images && this.noticeDetail.images.length > 0) {
        uni.previewImage({
          current: index,
          urls: this.noticeDetail.images
        });
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.notice-detail {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  padding-bottom: 80px;
  
  // 公告内容
  .notice-content {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .notice-header {
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      margin-bottom: 15px;
      
      .notice-title {
        font-size: 18px;
        font-weight: bold;
        color: #333;
        flex: 1;
        line-height: 1.5;
        margin-right: 10px;
      }
      
      .notice-status {
        padding: 3px 8px;
        border-radius: 4px;
        flex-shrink: 0;
        
        &.published {
          background-color: rgba(52, 199, 89, 0.1);
          
          .status-text {
            color: #34C759;
          }
        }
        
        &.draft {
          background-color: rgba(153, 153, 153, 0.1);
          
          .status-text {
            color: #999;
          }
        }
        
        .status-text {
          font-size: 12px;
        }
      }
    }
    
    .notice-info {
      display: flex;
      margin-bottom: 15px;
      
      .info-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .info-label {
          font-size: 12px;
          color: #999;
          margin-bottom: 5px;
        }
        
        .info-value {
          font-size: 14px;
          color: #333;
        }
      }
    }
    
    .notice-body {
      margin-bottom: 15px;
      
      .notice-text {
        font-size: 16px;
        color: #333;
        line-height: 1.6;
        white-space: pre-wrap;
      }
    }
    
    .notice-images {
      display: flex;
      flex-wrap: wrap;
      margin: 0 -5px;
      
      .image-item {
        width: 50%;
        padding: 5px;
        box-sizing: border-box;
        
        .notice-image {
          width: 100%;
          height: 150px;
          border-radius: 8px;
        }
      }
    }
  }
  
  // 操作按钮
  .action-buttons {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background-color: #fff;
    padding: 15px;
    display: flex;
    box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
    
    .action-btn {
      flex: 1;
      height: 44px;
      line-height: 44px;
      text-align: center;
      border-radius: 22px;
      font-size: 16px;
      margin: 0 5px;
      
      &.edit {
        background-color: #007AFF;
        color: #fff;
      }
      
      &.online {
        background-color: #34C759;
        color: #fff;
      }
      
      &.offline {
        background-color: #FF9500;
        color: #fff;
      }
      
      &.delete {
        background-color: #FF3B30;
        color: #fff;
      }
    }
  }
  
  // 更多操作弹窗
  .more-popup {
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
        width: 24px;
        height: 24px;
        line-height: 24px;
        text-align: center;
        font-size: 20px;
        color: #999;
      }
    }
    
    .popup-content {
      padding: 10px 0;
      
      .action-item {
        padding: 15px;
        text-align: center;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .action-text {
          font-size: 16px;
          color: #333;
        }
      }
    }
  }
  
  // 统计弹窗
  .statistics-popup {
    width: 320px;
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
        width: 24px;
        height: 24px;
        line-height: 24px;
        text-align: center;
        font-size: 20px;
        color: #999;
      }
    }
    
    .popup-content {
      padding: 15px;
      max-height: 400px;
      overflow-y: auto;
      
      .stat-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 10px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .stat-label {
          font-size: 14px;
          color: #666;
        }
        
        .stat-value {
          font-size: 16px;
          font-weight: bold;
          color: #333;
        }
      }
      
      .stat-chart {
        margin-top: 15px;
        
        .chart-title {
          display: block;
          font-size: 14px;
          color: #333;
          margin-bottom: 10px;
        }
        
        .chart-container {
          height: 150px;
          background-color: #f8f8f8;
          border-radius: 6px;
          display: flex;
          align-items: center;
          justify-content: center;
          
          .chart-placeholder {
            font-size: 14px;
            color: #999;
          }
        }
      }
    }
  }
}
</style>