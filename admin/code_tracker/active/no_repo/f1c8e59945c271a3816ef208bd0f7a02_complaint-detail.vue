��<template>
  <view class="complaint-detail-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="投诉详情"
    ></uni-nav-bar>
    
    <!-- 投诉状态卡片 -->
    <view class="status-card" :class="complaintData.status">
      <view class="status-header">
        <view class="status-icon">
          <uni-icons
            :type="getStatusIcon(complaintData.status)"
            size="32"
            :color="getStatusColor(complaintData.status)"
          ></uni-icons>
        </view>
        <view class="status-info">
          <view class="status-text">{{ getStatusText(complaintData.status) }}</view>
          <view class="status-desc">{{ getStatusDesc(complaintData.status) }}</view>
        </view>
      </view>
      <view class="status-time" v-if="complaintData.updateTime">
        更新时间：{{ formatTime(complaintData.updateTime) }}
      </view>
    </view>
    
    <!-- 投诉信息 -->
    <view class="card-section">
      <view class="section-title">投诉信息</view>
      <view class="info-item">
        <view class="info-label">投诉编号</view>
        <view class="info-value">{{ complaintData.complaintId }}</view>
      </view>
      <view class="info-item">
        <view class="info-label">投诉对象</view>
        <view class="info-value">{{ complaintData.target }}</view>
      </view>
      <view class="info-item">
        <view class="info-label">投诉类型</view>
        <view class="info-value">{{ getComplaintTypeText(complaintData.type) }}</view>
      </view>
      <view class="info-item">
        <view class="info-label">投诉时间</view>
        <view class="info-value">{{ formatTime(complaintData.createTime) }}</view>
      </view>
      <view class="info-item">
        <view class="info-label">关联订单</view>
        <view class="info-value order-link" @click="goToOrderDetail">
          {{ complaintData.orderId }}
          <uni-icons type="right" size="14" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 投诉内容 -->
    <view class="card-section">
      <view class="section-title">投诉内容</view>
      <view class="complaint-content">{{ complaintData.content }}</view>
      <view class="complaint-images" v-if="complaintData.images && complaintData.images.length">
        <image
          v-for="(img, index) in complaintData.images"
          :key="index"
          :src="img"
          mode="aspectFill"
          class="complaint-image"
          @click="previewImage(img, complaintData.images)"
        ></image>
      </view>
    </view>
    
    <!-- 处理进度 -->
    <view class="card-section">
      <view class="section-title">处理进度</view>
      <view class="timeline">
        <view
          class="timeline-item"
          v-for="(item, index) in complaintData.timeline"
          :key="index"
        >
          <view class="timeline-dot" :class="{ active: item.completed }"></view>
          <view class="timeline-content">
            <view class="timeline-title">{{ item.title }}</view>
            <view class="timeline-time">{{ formatTime(item.time) }}</view>
            <view class="timeline-desc" v-if="item.desc">{{ item.desc }}</view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 处理结果 -->
    <view class="card-section" v-if="complaintData.result">
      <view class="section-title">处理结果</view>
      <view class="result-content">{{ complaintData.result }}</view>
      <view class="result-images" v-if="complaintData.resultImages && complaintData.resultImages.length">
        <image
          v-for="(img, index) in complaintData.resultImages"
          :key="index"
          :src="img"
          mode="aspectFill"
          class="result-image"
          @click="previewImage(img, complaintData.resultImages)"
        ></image>
      </view>
      <view class="result-time" v-if="complaintData.resultTime">
        处理时间：{{ formatTime(complaintData.resultTime) }}
      </view>
    </view>
    
    <!-- 联系信息 -->
    <view class="card-section" v-if="complaintData.contact">
      <view class="section-title">联系方式</view>
      <view class="contact-item" @click="makePhoneCall">
        <uni-icons type="phone" size="18" color="#666"></uni-icons>
        <view class="contact-info">
          <view class="contact-label">客服电话</view>
          <view class="contact-value">{{ complaintData.contact.phone }}</view>
        </view>
      </view>
      <view class="contact-item" v-if="complaintData.contact.email">
        <uni-icons type="email" size="18" color="#666"></uni-icons>
        <view class="contact-info">
          <view class="contact-label">客服邮箱</view>
          <view class="contact-value">{{ complaintData.contact.email }}</view>
        </view>
      </view>
    </view>
    
    <!-- 操作按钮 -->
    <view class="action-buttons" v-if="showActionButtons">
      <button
        class="action-btn cancel-btn"
        v-if="complaintData.status === 'processing'"
        @click="cancelComplaint"
      >
        取消投诉
      </button>
      <button
        class="action-btn appeal-btn"
        v-if="complaintData.status === 'rejected'"
        @click="appealComplaint"
      >
        申诉
      </button>
      <button
        class="action-btn evaluate-btn"
        v-if="complaintData.status === 'resolved'"
        @click="evaluateService"
      >
        评价处理
      </button>
      <button
        class="action-btn contact-btn"
        @click="contactService"
      >
        联系客服
      </button>
    </view>
    
    <!-- 取消投诉弹窗 -->
    <uni-popup ref="cancelPopup" type="dialog">
      <uni-popup-dialog
        type="warn"
        title="取消投诉"
        content="确定要取消此投诉吗？取消后将无法恢复。"
        :duration="0"
        :before-close="true"
        @confirm="confirmCancel"
        @close="cancelPopup.close()"
      ></uni-popup-dialog>
    </uni-popup>
    
    <!-- 申诉弹窗 -->
    <uni-popup ref="appealPopup" type="bottom">
      <view class="appeal-popup">
        <view class="popup-header">
          <view class="popup-title">申诉</view>
          <uni-icons type="close" size="20" @click="appealPopup.close()"></uni-icons>
        </view>
        <view class="popup-content">
          <view class="form-item">
            <view class="form-label">申诉原因</view>
            <textarea
              v-model="appealForm.reason"
              placeholder="请详细描述申诉原因"
              maxlength="500"
              class="form-textarea"
            ></textarea>
            <view class="form-counter">{{ appealForm.reason.length }}/500</view>
          </view>
          <view class="form-item">
            <view class="form-label">上传凭证</view>
            <view class="upload-container">
              <view
                class="upload-item"
                v-for="(img, index) in appealForm.images"
                :key="index"
              >
                <image :src="img" mode="aspectFill" class="upload-image"></image>
                <view class="upload-delete" @click="deleteAppealImage(index)">
                  <uni-icons type="close" size="16" color="#fff"></uni-icons>
                </view>
              </view>
              <view class="upload-btn" @click="uploadAppealImage" v-if="appealForm.images.length < 3">
                <uni-icons type="camera" size="24" color="#999"></uni-icons>
                <view class="upload-text">上传凭证</view>
              </view>
            </view>
          </view>
        </view>
        <view class="popup-footer">
          <button class="popup-btn cancel" @click="appealPopup.close()">取消</button>
          <button class="popup-btn confirm" @click="submitAppeal">提交</button>
        </view>
      </view>
    </uni-popup>
    
    <!-- 评价弹窗 -->
    <uni-popup ref="evaluatePopup" type="bottom">
      <view class="evaluate-popup">
        <view class="popup-header">
          <view class="popup-title">评价处理</view>
          <uni-icons type="close" size="20" @click="evaluatePopup.close()"></uni-icons>
        </view>
        <view class="popup-content">
          <view class="form-item">
            <view class="form-label">处理满意度</view>
            <view class="rating-container">
              <uni-rate
                v-model="evaluateForm.rating"
                size="30"
                color="#ddd"
                active-color="#ff9900"
              ></uni-rate>
              <view class="rating-text">{{ getRatingText(evaluateForm.rating) }}</view>
            </view>
          </view>
          <view class="form-item">
            <view class="form-label">评价内容</view>
            <textarea
              v-model="evaluateForm.content"
              placeholder="请输入您的评价"
              maxlength="200"
              class="form-textarea"
            ></textarea>
            <view class="form-counter">{{ evaluateForm.content.length }}/200</view>
          </view>
        </view>
        <view class="popup-footer">
          <button class="popup-btn cancel" @click="evaluatePopup.close()">取消</button>
          <button class="popup-btn confirm" @click="submitEvaluate">提交</button>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
import complaintApi from '@/api/complaint.js'

export default {
  data() {
    return {
      complaintId: '',
      complaintData: {
        complaintId: '',
        orderId: '',
        target: '',
        type: '',
        status: 'pending', // pending, processing, resolved, rejected
        createTime: 0,
        updateTime: 0,
        content: '',
        images: [],
        timeline: [],
        result: '',
        resultImages: [],
        resultTime: null,
        contact: {
          phone: '',
          email: ''
        }
      },
      appealForm: {
        reason: '',
        images: []
      },
      evaluateForm: {
        rating: 0,
        content: ''
      }
    }
  },
  computed: {
    showActionButtons() {
      // 0:待处理(pending), 1:处理中(processing), 2:已解决(resolved), 3:已驳回(rejected/cancelled)
      // 根据后端返回的状态码或字符串调整
      const status = this.complaintData.status;
      return ['processing', 'rejected', 'resolved', 'pending', 0, 1, 2, 3].includes(status);
    }
  },
  onLoad(options) {
    if (options.id) {
      this.complaintId = options.id
      this.loadComplaintDetail()
    }
  },
  methods: {
    // 加载投诉详情
    loadComplaintDetail() {
      uni.showLoading({
        title: '加载中...'
      })
      
      complaintApi.getDetail(this.complaintId).then(res => {
        uni.hideLoading()
        this.complaintData = res || {};
      }).catch(err => {
        uni.hideLoading()
        uni.showToast({ title: '加载失败', icon: 'none' });
      });
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 获取投诉类型文本
    getComplaintTypeText(type) {
      const map = {
        1: '配送超时',
        2: '物品损坏',
        3: '服务态度差',
        4: '其他'
      };
      if (typeof type === 'string' && !map[type]) return type;
      return map[type] || '其他';
    },
    
    // 获取状态图标
    getStatusIcon(status) {
      const statusIcons = {
        pending: 'time',
        processing: 'loop',
        resolved: 'checkmarkempty',
        rejected: 'closeempty',
        cancelled: 'closeempty',
        0: 'time',
        1: 'loop',
        2: 'checkmarkempty',
        3: 'closeempty',
        4: 'closeempty'
      }
      return statusIcons[status] || 'help'
    },
    
    // 获取状态颜色
    getStatusColor(status) {
      const statusColors = {
        pending: '#ff9900',
        processing: '#007aff',
        resolved: '#4cd964',
        rejected: '#ff3b30',
        cancelled: '#999',
        0: '#ff9900',
        1: '#007aff',
        2: '#4cd964',
        3: '#ff3b30',
        4: '#999'
      }
      return statusColors[status] || '#999'
    },
    
    // 获取状态文本
    getStatusText(status) {
      const statusTexts = {
        pending: '待受理',
        processing: '处理中',
        resolved: '已解决',
        rejected: '已驳回',
        cancelled: '已取消',
        0: '待受理',
        1: '处理中',
        2: '已解决',
        3: '已驳回',
        4: '已取消'
      }
      return statusTexts[status] || '未知状态'
    },
    
    // 获取状态描述
    getStatusDesc(status) {
      const statusDescs = {
        pending: '您的投诉已提交，等待客服受理',
        processing: '客服正在处理您的投诉，请耐心等待',
        resolved: '您的投诉已处理完成',
        rejected: '您的投诉已被驳回',
        cancelled: '您的投诉已取消',
        0: '您的投诉已提交，等待客服受理',
        1: '客服正在处理您的投诉，请耐心等待',
        2: '您的投诉已处理完成',
        3: '您的投诉已被驳回',
        4: '您的投诉已取消'
      }
      return statusDescs[status] || ''
    },
    
    // 格式化时间
    formatTime(timestamp) {
      if (!timestamp) return ''
      const date = new Date(timestamp)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      
      return `${year}-${month}-${day} ${hours}:${minutes}`
    },
    
    // 跳转到订单详情
    goToOrderDetail() {
      if(this.complaintData.orderId) {
        uni.navigateTo({
            url: `/pages/user/order/detail?id=${this.complaintData.orderId}`
        })
      }
    },
    
    // 预览图片
    previewImage(current, urls) {
      uni.previewImage({
        current,
        urls
      })
    },
    
    // 拨打电话
    makePhoneCall() {
      if(this.complaintData.contact && this.complaintData.contact.phone) {
        uni.makePhoneCall({
            phoneNumber: this.complaintData.contact.phone
        })
      }
    },
    
    // 取消投诉
    cancelComplaint() {
      this.$refs.cancelPopup.open()
    },
    
    // 确认取消投诉
    confirmCancel() {
      uni.showLoading({
        title: '处理中...'
      })
      
      complaintApi.cancel(this.complaintId).then(() => {
        uni.hideLoading()
        uni.showToast({
          title: '投诉已取消',
          icon: 'success'
        })
        
        // 更新状态并刷新数据
        this.loadComplaintDetail();
        this.$refs.cancelPopup.close()
      }).catch(err => {
        uni.hideLoading();
      });
    },
    
    // 申诉
    appealComplaint() {
      this.$refs.appealPopup.open()
    },
    
    // 上传申诉图片
    uploadAppealImage() {
      uni.chooseImage({
        count: 3 - this.appealForm.images.length,
        sizeType: ['compressed'],
        sourceType: ['camera', 'album'],
        success: (res) => {
          this.appealForm.images = [...this.appealForm.images, ...res.tempFilePaths]
        }
      })
    },
    
    // 删除申诉图片
    deleteAppealImage(index) {
      this.appealForm.images.splice(index, 1)
    },
    
    // 提交申诉
    submitAppeal() {
      if (!this.appealForm.reason.trim()) {
        uni.showToast({
          title: '请填写申诉原因',
          icon: 'none'
        })
        return
      }
      
      uni.showLoading({
        title: '提交中...'
      })
      
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({
          title: '申诉已提交',
          icon: 'success'
        })
        
        // 更新状态
        this.complaintData.status = 'appealing'
        this.complaintData.timeline.push({
          title: '用户申诉',
          time: Date.now(),
          desc: '您已提交申诉，等待重新审核',
          completed: true
        })
        
        // 重置表单
        this.appealForm = {
          reason: '',
          images: []
        }
        
        this.$refs.appealPopup.close()
      }, 1500)
    },
    
    // 评价处理
    evaluateService() {
      this.$refs.evaluatePopup.open()
    },
    
    // 获取评分文本
    getRatingText(rating) {
      const ratingTexts = ['', '非常不满意', '不满意', '一般', '满意', '非常满意']
      return ratingTexts[rating] || ''
    },
    
    // 提交评价
    submitEvaluate() {
      if (this.evaluateForm.rating === 0) {
        uni.showToast({
          title: '请选择评分',
          icon: 'none'
        })
        return
      }
      
      uni.showLoading({
        title: '提交中...'
      })
      
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({
          title: '评价已提交',
          icon: 'success'
        })
        
        // 重置表单
        this.evaluateForm = {
          rating: 0,
          content: ''
        }
        
        this.$refs.evaluatePopup.close()
      }, 1500)
    },
    
    // 联系客服
    contactService() {
      uni.makePhoneCall({
        phoneNumber: this.complaintData.contact.phone
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.complaint-detail-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 120rpx;
}

.status-card {
  margin: 30rpx;
  padding: 40rpx 30rpx;
  border-radius: 16rpx;
  background-color: #fff;
  
  &.pending {
    border-left: 8rpx solid #ff9900;
  }
  
  &.processing {
    border-left: 8rpx solid #007aff;
  }
  
  &.resolved {
    border-left: 8rpx solid #4cd964;
  }
  
  &.rejected {
    border-left: 8rpx solid #ff3b30;
  }
  
  .status-header {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
    
    .status-icon {
      margin-right: 20rpx;
    }
    
    .status-info {
      flex: 1;
      
      .status-text {
        font-size: 36rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 10rpx;
      }
      
      .status-desc {
        font-size: 28rpx;
        color: #666;
      }
    }
  }
  
  .status-time {
    font-size: 24rpx;
    color: #999;
    text-align: right;
  }
}

.card-section {
  margin: 30rpx;
  padding: 30rpx;
  border-radius: 16rpx;
  background-color: #fff;
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 30rpx;
    position: relative;
    padding-left: 20rpx;
    
    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 6rpx;
      width: 8rpx;
      height: 30rpx;
      background-color: #007aff;
      border-radius: 4rpx;
    }
  }
}

.info-item {
  display: flex;
  margin-bottom: 30rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  .info-label {
    width: 160rpx;
    font-size: 28rpx;
    color: #666;
  }
  
  .info-value {
    flex: 1;
    font-size: 28rpx;
    color: #333;
    
    &.order-link {
      display: flex;
      align-items: center;
      color: #007aff;
    }
  }
}

.complaint-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  margin-bottom: 30rpx;
}

.complaint-images {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -10rpx;
  
  .complaint-image {
    width: 200rpx;
    height: 200rpx;
    border-radius: 8rpx;
    margin: 0 10rpx 10rpx;
  }
}

.timeline {
  padding-left: 40rpx;
  
  .timeline-item {
    position: relative;
    padding-bottom: 40rpx;
    
    &:last-child {
      padding-bottom: 0;
      
      &::after {
        display: none;
      }
    }
    
    &::after {
      content: '';
      position: absolute;
      left: -15rpx;
      top: 30rpx;
      width: 2rpx;
      height: calc(100% + 10rpx);
      background-color: #eee;
    }
    
    .timeline-dot {
      position: absolute;
      left: -25rpx;
      top: 6rpx;
      width: 20rpx;
      height: 20rpx;
      border-radius: 50%;
      background-color: #eee;
      border: 4rpx solid #fff;
      z-index: 1;
      
      &.active {
        background-color: #007aff;
      }
    }
    
    .timeline-content {
      .timeline-title {
        font-size: 30rpx;
        color: #333;
        margin-bottom: 10rpx;
      }
      
      .timeline-time {
        font-size: 24rpx;
        color: #999;
        margin-bottom: 10rpx;
      }
      
      .timeline-desc {
        font-size: 26rpx;
        color: #666;
        line-height: 1.5;
      }
    }
  }
}

.result-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  margin-bottom: 30rpx;
}

.result-images {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -10rpx;
  
  .result-image {
    width: 200rpx;
    height: 200rpx;
    border-radius: 8rpx;
    margin: 0 10rpx 10rpx;
  }
}

.result-time {
  font-size: 24rpx;
  color: #999;
  text-align: right;
}

.contact-item {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
  
  .contact-info {
    margin-left: 20rpx;
    flex: 1;
    
    .contact-label {
      font-size: 28rpx;
      color: #333;
      margin-bottom: 6rpx;
    }
    
    .contact-value {
      font-size: 26rpx;
      color: #007aff;
    }
  }
}

.action-buttons {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx 40rpx;
  background-color: #fff;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  
  .action-btn {
    width: 48%;
    height: 80rpx;
    line-height: 80rpx;
    text-align: center;
    border-radius: 40rpx;
    font-size: 28rpx;
    margin-bottom: 20rpx;
    
    &.cancel-btn {
      background-color: #f5f5f5;
      color: #666;
    }
    
    &.appeal-btn {
      background-color: #ff9900;
      color: #fff;
    }
    
    &.evaluate-btn {
      background-color: #4cd964;
      color: #fff;
    }
    
    &.contact-btn {
      width: 100%;
      background-color: #007aff;
      color: #fff;
      margin-bottom: 0;
    }
  }
}

// 弹窗样式
.appeal-popup, .evaluate-popup {
  background-color: #fff;
  border-radius: 20rpx 20rpx 0 0;
  overflow: hidden;
  
  .popup-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 40rpx 30rpx 20rpx;
    border-bottom: 1rpx solid #f0f0f0;
    
    .popup-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
    }
  }
  
  .popup-content {
    padding: 30rpx;
    max-height: 60vh;
    overflow-y: auto;
    
    .form-item {
      margin-bottom: 30rpx;
      
      .form-label {
        font-size: 28rpx;
        color: #333;
        margin-bottom: 20rpx;
      }
      
      .form-textarea {
        width: 100%;
        min-height: 200rpx;
        padding: 20rpx;
        border: 1rpx solid #e0e0e0;
        border-radius: 8rpx;
        font-size: 28rpx;
        box-sizing: border-box;
      }
      
      .form-counter {
        font-size: 24rpx;
        color: #999;
        text-align: right;
        margin-top: 10rpx;
      }
      
      .rating-container {
        display: flex;
        align-items: center;
        
        .rating-text {
          margin-left: 20rpx;
          font-size: 28rpx;
          color: #333;
        }
      }
      
      .upload-container {
        display: flex;
        flex-wrap: wrap;
        margin: 0 -10rpx;
        
        .upload-item {
          width: 160rpx;
          height: 160rpx;
          margin: 0 10rpx 10rpx;
          position: relative;
          
          .upload-image {
            width: 100%;
            height: 100%;
            border-radius: 8rpx;
          }
          
          .upload-delete {
            position: absolute;
            top: -10rpx;
            right: -10rpx;
            width: 40rpx;
            height: 40rpx;
            background-color: rgba(0, 0, 0, 0.5);
            border-radius: 50%;
            display: flex;
            justify-content: center;
            align-items: center;
          }
        }
        
        .upload-btn {
          width: 160rpx;
          height: 160rpx;
          border: 2rpx dashed #ddd;
          border-radius: 8rpx;
          display: flex;
          flex-direction: column;
          justify-content: center;
          align-items: center;
          margin: 0 10rpx 10rpx;
          
          .upload-text {
            font-size: 24rpx;
            color: #999;
            margin-top: 10rpx;
          }
        }
      }
    }
  }
  
  .popup-footer {
    display: flex;
    padding: 20rpx 30rpx 40rpx;
    
    .popup-btn {
      flex: 1;
      height: 80rpx;
      line-height: 80rpx;
      text-align: center;
      border-radius: 40rpx;
      font-size: 28rpx;
      
      &.cancel {
        background-color: #f5f5f5;
        color: #666;
        margin-right: 20rpx;
      }
      
      &.confirm {
        background-color: #007aff;
        color: #fff;
      }
    }
  }
}
</style>� *cascade08��*cascade08�� *cascade08��*cascade08��X *cascade08�X�Z*cascade08�Z�� *cascade082Efile:///d:/erandRunning-front/pages/user/profile/complaint-detail.vue