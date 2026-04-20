<template>
  <view class="shop-info">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="店铺信息"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
    <!-- 店铺基本信息 -->
    <view class="info-section">
      <view class="section-title">基本信息</view>
      <view class="info-card">
        <view class="info-item">
          <text class="info-label">店铺名称</text>
          <text class="info-value">{{ shopInfo.name }}</text>
        </view>
        <view class="info-item">
          <text class="info-label">店铺类型</text>
          <text class="info-value">{{ shopInfo.type }}</text>
        </view>
        <view class="info-item">
          <text class="info-label">营业状态</text>
          <text class="info-value status" :class="shopInfo.status === 'open' ? 'status-open' : 'status-closed'">
            {{ shopInfo.status === 'open' ? '营业中' : '已打烊' }}
          </text>
        </view>
        <view class="info-item">
          <text class="info-label">店铺评分</text>
          <view class="rating">
            <uni-rate :value="shopInfo.rating" :size="16" :readonly="true" />
            <text class="rating-text">{{ shopInfo.rating }}分</text>
          </view>
        </view>
        <view class="info-item">
          <text class="info-label">联系电话</text>
          <text class="info-value">{{ shopInfo.phone }}</text>
        </view>
        <view class="info-item">
          <text class="info-label">店铺地址</text>
          <text class="info-value address">{{ shopInfo.address }}</text>
        </view>
      </view>
    </view>
    
    <!-- 营业时间 -->
    <view class="info-section">
      <view class="section-title">营业时间</view>
      <view class="info-card">
        <view class="business-hours">
          <view class="hours-item" v-for="(item, index) in shopInfo.businessHours" :key="index">
            <text class="day-label" :class="{ 'today': item.isToday }">{{ item.day }}</text>
            <text class="time-range">{{ item.time }}</text>
            <text class="status" :class="{ 'open': item.isOpen }">
              {{ item.isOpen ? '营业' : '休息' }}
            </text>
          </view>
        </view>
        <view class="edit-btn" @click="editBusinessHours">
          <text>编辑营业时间</text>
        </view>
      </view>
    </view>
    
    <!-- 店铺公告 -->
    <view class="info-section">
      <view class="section-title">店铺公告</view>
      <view class="info-card">
        <view class="notice-content">
          {{ shopInfo.notice || '暂无店铺公告' }}
        </view>
        <view class="edit-btn" @click="editNotice">
          <text>编辑公告</text>
        </view>
      </view>
    </view>
    
    <!-- 店铺图片 -->
    <view class="info-section">
      <view class="section-title">店铺图片</view>
      <view class="info-card">
        <view class="image-list">
          <view class="image-item" v-for="(image, index) in shopInfo.images" :key="index">
            <image class="shop-image" :src="image" mode="aspectFill" @click="previewImage(index)"></image>
            <view class="delete-btn" @click="deleteImage(index)" v-if="isEditing">
              <text class="delete-icon">×</text>
            </view>
          </view>
          <view class="image-item add-image" @click="addImage" v-if="isEditing">
            <view class="add-icon">+</view>
            <text class="add-text">添加图片</text>
          </view>
        </view>
        <view class="edit-btn" @click="toggleImageEdit">
          <text>{{ isEditing ? '完成编辑' : '编辑图片' }}</text>
        </view>
      </view>
    </view>
    
    <!-- 店铺认证 -->
    <view class="info-section">
      <view class="section-title">店铺认证</view>
      <view class="info-card">
        <view class="verification-status">
          <view class="status-item" v-for="(item, index) in verificationList" :key="index">
            <view class="status-icon" :class="item.status"></view>
            <view class="status-info">
              <text class="status-title">{{ item.title }}</text>
              <text class="status-desc">{{ item.desc }}</text>
            </view>
            <view class="status-action" v-if="item.status !== 'verified'">
              <text class="action-text" @click="goToVerification(item.type)">{{ item.actionText }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <button class="action-btn secondary" @click="editShopInfo">编辑店铺信息</button>
      <button class="action-btn primary" @click="saveShopInfo">保存修改</button>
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
        type: '美食',
        status: 'open', // open: 营业中, closed: 已打烊
        rating: 4.8,
        phone: '13800138000',
        address: '北京市朝阳区建国路88号SOHO现代城A座2801',
        notice: '本店所有食材均为当日新鲜采购，保证品质。欢迎新老顾客光临！',
        images: [
          'https://picsum.photos/seed/shop1/300/200.jpg',
          'https://picsum.photos/seed/shop2/300/200.jpg',
          'https://picsum.photos/seed/shop3/300/200.jpg'
        ],
        businessHours: [
          { day: '周一', time: '09:00-22:00', isOpen: true, isToday: false },
          { day: '周二', time: '09:00-22:00', isOpen: true, isToday: false },
          { day: '周三', time: '09:00-22:00', isOpen: true, isToday: false },
          { day: '周四', time: '09:00-22:00', isOpen: true, isToday: false },
          { day: '周五', time: '09:00-22:00', isOpen: true, isToday: false },
          { day: '周六', time: '10:00-23:00', isOpen: true, isToday: false },
          { day: '周日', time: '10:00-23:00', isOpen: true, isToday: true }
        ]
      },
      
      // 认证列表
      verificationList: [
        {
          title: '营业执照认证',
          desc: '已通过营业执照认证',
          status: 'verified', // verified: 已认证, pending: 待审核, unverified: 未认证
          type: 'business',
          actionText: '去认证'
        },
        {
          title: '食品经营许可证',
          desc: '已通过食品经营许可证认证',
          status: 'verified',
          type: 'food',
          actionText: '去认证'
        },
        {
          title: '实体店认证',
          desc: '未进行实体店认证',
          status: 'unverified',
          type: 'physical',
          actionText: '去认证'
        }
      ],
      
      // 是否正在编辑图片
      isEditing: false
    }
  },
  
  onLoad() {
    this.loadShopInfo();
  },
  
  methods: {
    // 加载店铺信息
    loadShopInfo() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
      }, 1000);
    },
    
    // 编辑营业时间
    editBusinessHours() {
      uni.navigateTo({
        url: '/pages/merchant/shop/business-hours'
      });
    },
    
    // 编辑公告
    editNotice() {
      uni.navigateTo({
        url: '/pages/merchant/shop/notice'
      });
    },
    
    // 切换图片编辑状态
    toggleImageEdit() {
      this.isEditing = !this.isEditing;
    },
    
    // 预览图片
    previewImage(index) {
      if (this.isEditing) return;
      
      uni.previewImage({
        current: index,
        urls: this.shopInfo.images
      });
    },
    
    // 添加图片
    addImage() {
      uni.chooseImage({
        count: 5 - this.shopInfo.images.length,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.shopInfo.images = [...this.shopInfo.images, ...res.tempFilePaths];
        }
      });
    },
    
    // 删除图片
    deleteImage(index) {
      uni.showModal({
        title: '提示',
        content: '确定要删除这张图片吗？',
        success: (res) => {
          if (res.confirm) {
            this.shopInfo.images.splice(index, 1);
          }
        }
      });
    },
    
    // 去认证
    goToVerification(type) {
      uni.navigateTo({
        url: `/pages/merchant/shop/verification?type=${type}`
      });
    },
    
    // 编辑店铺信息
    editShopInfo() {
      uni.navigateTo({
        url: '/pages/merchant/shop/edit'
      });
    },
    
    // 保存店铺信息
    saveShopInfo() {
      uni.showLoading({
        title: '保存中...'
      });
      
      // 模拟API请求
      setTimeout(() => {
        uni.hideLoading();
        uni.showToast({
          title: '保存成功',
          icon: 'success'
        });
      }, 1500);
    }
  }
}
</script>

<style lang="scss" scoped>
.shop-info {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  padding-bottom: 80px;
  
  // 信息区块
  .info-section {
    margin: 10px;
    
    .section-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
      margin-bottom: 10px;
      padding-left: 5px;
    }
    
    .info-card {
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
      
      // 信息项
      .info-item {
        display: flex;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .info-label {
          font-size: 14px;
          color: #666;
          width: 80px;
          flex-shrink: 0;
        }
        
        .info-value {
          font-size: 14px;
          color: #333;
          flex: 1;
          
          &.address {
            line-height: 1.5;
          }
          
          &.status {
            padding: 3px 8px;
            border-radius: 4px;
            font-size: 12px;
            
            &.status-open {
              background-color: rgba(52, 199, 89, 0.1);
              color: #34C759;
            }
            
            &.status-closed {
              background-color: rgba(255, 59, 48, 0.1);
              color: #FF3B30;
            }
          }
        }
        
        // 评分
        .rating {
          display: flex;
          align-items: center;
          
          .rating-text {
            font-size: 14px;
            color: #333;
            margin-left: 5px;
          }
        }
      }
      
      // 营业时间
      .business-hours {
        .hours-item {
          display: flex;
          align-items: center;
          padding: 10px 0;
          border-bottom: 1px solid #f0f0f0;
          
          &:last-child {
            border-bottom: none;
          }
          
          .day-label {
            font-size: 14px;
            color: #333;
            width: 50px;
            
            &.today {
              font-weight: bold;
              color: #FF9900;
            }
          }
          
          .time-range {
            font-size: 14px;
            color: #666;
            flex: 1;
          }
          
          .status {
            font-size: 12px;
            padding: 2px 8px;
            border-radius: 4px;
            
            &.open {
              background-color: rgba(52, 199, 89, 0.1);
              color: #34C759;
            }
          }
        }
      }
      
      // 店铺公告
      .notice-content {
        font-size: 14px;
        color: #333;
        line-height: 1.5;
        min-height: 60px;
      }
      
      // 店铺图片
      .image-list {
        display: flex;
        flex-wrap: wrap;
        margin: 0 -5px;
        
        .image-item {
          width: calc(33.33% - 10px);
          margin: 5px;
          position: relative;
          
          .shop-image {
            width: 100%;
            height: 100px;
            border-radius: 8px;
            object-fit: cover;
          }
          
          .delete-btn {
            position: absolute;
            top: -5px;
            right: -5px;
            width: 20px;
            height: 20px;
            background-color: #FF3B30;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            
            .delete-icon {
              color: #fff;
              font-size: 14px;
              line-height: 1;
            }
          }
          
          &.add-image {
            height: 100px;
            border: 1px dashed #ddd;
            border-radius: 8px;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            
            .add-icon {
              font-size: 24px;
              color: #999;
              margin-bottom: 5px;
            }
            
            .add-text {
              font-size: 12px;
              color: #999;
            }
          }
        }
      }
      
      // 认证状态
      .verification-status {
        .status-item {
          display: flex;
          align-items: center;
          padding: 15px 0;
          border-bottom: 1px solid #f0f0f0;
          
          &:last-child {
            border-bottom: none;
          }
          
          .status-icon {
            width: 20px;
            height: 20px;
            border-radius: 50%;
            margin-right: 15px;
            
            &.verified {
              background-color: #34C759;
              position: relative;
              
              &::after {
                content: '';
                position: absolute;
                top: 5px;
                left: 7px;
                width: 6px;
                height: 10px;
                border: 2px solid #fff;
                border-top: none;
                border-left: none;
                transform: rotate(45deg);
              }
            }
            
            &.pending {
              background-color: #FF9900;
              position: relative;
              
              &::after {
                content: '?';
                position: absolute;
                top: 50%;
                left: 50%;
                transform: translate(-50%, -50%);
                color: #fff;
                font-size: 12px;
                font-weight: bold;
              }
            }
            
            &.unverified {
              background-color: #999;
              position: relative;
              
              &::after {
                content: '!';
                position: absolute;
                top: 50%;
                left: 50%;
                transform: translate(-50%, -50%);
                color: #fff;
                font-size: 12px;
                font-weight: bold;
              }
            }
          }
          
          .status-info {
            flex: 1;
            
            .status-title {
              font-size: 15px;
              color: #333;
              display: block;
              margin-bottom: 5px;
            }
            
            .status-desc {
              font-size: 13px;
              color: #666;
            }
          }
          
          .status-action {
            .action-text {
              font-size: 14px;
              color: #FF9900;
            }
          }
        }
      }
      
      // 编辑按钮
      .edit-btn {
        margin-top: 15px;
        text-align: center;
        padding: 10px;
        background-color: #f8f8f8;
        border-radius: 8px;
        
        text {
          font-size: 14px;
          color: #666;
        }
      }
    }
  }
  
  // 底部操作按钮
  .bottom-actions {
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
      
      &.secondary {
        background-color: #f5f5f5;
        color: #666;
        border: 1px solid #ddd;
      }
      
      &.primary {
        background-color: #FF9900;
        color: #fff;
      }
    }
  }
}
</style>