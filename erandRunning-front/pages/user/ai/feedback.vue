<template>
  <view class="feedback-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="意见反馈"
    ></uni-nav-bar>
    
    <!-- 反馈类型选择 -->
    <view class="feedback-type-section">
      <view class="section-title">反馈类型</view>
      <view class="type-list">
        <view
          class="type-item"
          v-for="(type, index) in feedbackTypes"
          :key="index"
          :class="{ active: selectedType === type.value }"
          @click="selectType(type)"
        >
          <view class="type-icon">
            <uni-icons :type="type.icon" size="24" :color="selectedType === type.value ? '#007aff' : '#999'"></uni-icons>
          </view>
          <view class="type-name">{{ type.name }}</view>
        </view>
      </view>
    </view>
    
    <!-- 反馈内容 -->
    <view class="feedback-content-section">
      <view class="section-title">反馈内容</view>
      <view class="content-form">
        <view class="form-item">
          <view class="form-label">问题标题</view>
          <input
            class="form-input"
            type="text"
            v-model="feedbackForm.title"
            placeholder="请简要描述问题"
            maxlength="50"
          />
        </view>
        
        <view class="form-item">
          <view class="form-label">详细描述</view>
          <textarea
            class="form-textarea"
            v-model="feedbackForm.content"
            placeholder="请详细描述您遇到的问题或建议，我们会认真对待每一条反馈"
            maxlength="500"
          ></textarea>
          <view class="char-count">{{ feedbackForm.content.length }}/500</view>
        </view>
        
        <!-- 图片上传 -->
        <view class="form-item">
          <view class="form-label">上传图片（选填）</view>
          <view class="image-upload">
            <view
              class="image-item"
              v-for="(image, index) in feedbackForm.images"
              :key="index"
            >
              <image :src="image" mode="aspectFill" class="uploaded-img" @click="previewImage(index)"></image>
              <view class="delete-btn" @click="deleteImage(index)">
                <uni-icons type="close" size="16" color="#fff"></uni-icons>
              </view>
            </view>
            <view
              class="upload-btn"
              v-if="feedbackForm.images.length < 3"
              @click="chooseImage"
            >
              <uni-icons type="camera" size="30" color="#ccc"></uni-icons>
              <view class="upload-text">添加图片</view>
            </view>
          </view>
          <view class="upload-tip">最多上传3张图片，每张不超过5MB</view>
        </view>
        
        <!-- 联系方式 -->
        <view class="form-item">
          <view class="form-label">联系方式</view>
          <input
            class="form-input"
            type="text"
            v-model="feedbackForm.contact"
            placeholder="请输入手机号或邮箱，方便我们联系您"
          />
        </view>
      </view>
    </view>
    
    <!-- 历史反馈 -->
    <view class="history-section">
      <view class="section-header">
        <view class="section-title">历史反馈</view>
        <view class="view-all" @click="viewAllHistory">
          <text>查看全部</text>
          <uni-icons type="right" size="14" color="#999"></uni-icons>
        </view>
      </view>
      
      <view class="history-list" v-if="historyList.length > 0">
        <view
          class="history-item"
          v-for="(item, index) in historyList"
          :key="index"
          @click="viewHistoryDetail(item)"
        >
          <view class="history-header">
            <view class="history-type">{{ getFeedbackTypeText(item.type) }}</view>
            <view class="history-status" :class="item.status">
              {{ getFeedbackStatusText(item.status) }}
            </view>
          </view>
          <view class="history-title">{{ item.title }}</view>
          <view class="history-time">{{ formatTime(item.createTime) }}</view>
        </view>
      </view>
      
      <view class="empty-history" v-else>
        <image src="/static/images/empty-feedback.png" mode="aspectFit" class="empty-img"></image>
        <view class="empty-text">暂无历史反馈</view>
      </view>
    </view>
    
    <!-- 提交按钮 -->
    <view class="submit-section">
      <button class="submit-btn" @click="submitFeedback">提交反馈</button>
    </view>
    
    <!-- 图片预览 -->
    <uni-popup ref="imagePreview" type="center">
      <view class="image-preview">
        <image :src="previewImageSrc" mode="aspectFit" class="preview-img"></image>
        <view class="preview-close" @click="closePreview">
          <uni-icons type="close" size="24" color="#fff"></uni-icons>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      feedbackTypes: [
        {
          value: 'bug',
          name: '功能异常',
          icon: 'notification'
        },
        {
          value: 'suggestion',
          name: '功能建议',
          icon: 'lightbulb'
        },
        {
          value: 'experience',
          name: '体验问题',
          icon: 'heart'
        },
        {
          value: 'other',
          name: '其他',
          icon: 'gear'
        }
      ],
      selectedType: 'bug',
      feedbackForm: {
        type: 'bug',
        title: '',
        content: '',
        images: [],
        contact: ''
      },
      historyList: [
        {
          id: 1,
          type: 'bug',
          title: '语音识别不准确',
          status: 'resolved',
          createTime: '2023-06-15 10:30:00'
        },
        {
          id: 2,
          type: 'suggestion',
          title: '希望增加自定义指令',
          status: 'processing',
          createTime: '2023-06-10 14:20:00'
        }
      ],
      previewImageSrc: ''
    }
  },
  onLoad() {
    this.loadHistory()
  },
  methods: {
    // 加载历史反馈
    loadHistory() {
      // 实际项目中应该从服务器加载历史反馈
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 选择反馈类型
    selectType(type) {
      this.selectedType = type.value
      this.feedbackForm.type = type.value
    },
    
    // 选择图片
    chooseImage() {
      uni.chooseImage({
        count: 3 - this.feedbackForm.images.length,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          // 检查图片大小
          const validImages = []
          
          res.tempFilePaths.forEach((path, index) => {
            // 获取图片信息
            uni.getImageInfo({
              src: path,
              success: (info) => {
                // 检查图片大小（这里简化处理，实际应该检查文件大小）
                if (info.size > 5 * 1024 * 1024) {
                  uni.showToast({
                    title: '图片大小不能超过5MB',
                    icon: 'none'
                  })
                  return
                }
                
                validImages.push(path)
                
                // 所有图片检查完毕后添加到表单
                if (validImages.length === res.tempFilePaths.length) {
                  this.feedbackForm.images = [...this.feedbackForm.images, ...validImages]
                }
              },
              fail: () => {
                uni.showToast({
                  title: '图片加载失败',
                  icon: 'none'
                })
              }
            })
          })
        }
      })
    },
    
    // 预览图片
    previewImage(index) {
      this.previewImageSrc = this.feedbackForm.images[index]
      this.$refs.imagePreview.open()
    },
    
    // 关闭图片预览
    closePreview() {
      this.$refs.imagePreview.close()
    },
    
    // 删除图片
    deleteImage(index) {
      this.feedbackForm.images.splice(index, 1)
    },
    
    // 提交反馈
    submitFeedback() {
      // 表单验证
      if (!this.feedbackForm.title.trim()) {
        uni.showToast({
          title: '请输入问题标题',
          icon: 'none'
        })
        return
      }
      
      if (!this.feedbackForm.content.trim()) {
        uni.showToast({
          title: '请输入详细描述',
          icon: 'none'
        })
        return
      }
      
      if (this.feedbackForm.content.trim().length < 10) {
        uni.showToast({
          title: '详细描述至少需要10个字',
          icon: 'none'
        })
        return
      }
      
      // 验证联系方式格式
      if (this.feedbackForm.contact.trim()) {
        const contact = this.feedbackForm.contact.trim()
        const isPhone = /^1[3-9]\d{9}$/.test(contact)
        const isEmail = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(contact)
        
        if (!isPhone && !isEmail) {
          uni.showToast({
            title: '请输入正确的手机号或邮箱',
            icon: 'none'
          })
          return
        }
      }
      
      // 提交反馈
      uni.showLoading({
        title: '提交中...'
      })
      
      // 实际项目中应该调用API提交反馈
      setTimeout(() => {
        uni.hideLoading()
        
        // 重置表单
        this.feedbackForm = {
          type: this.selectedType,
          title: '',
          content: '',
          images: [],
          contact: ''
        }
        
        // 刷新历史记录
        this.loadHistory()
        
        uni.showToast({
          title: '提交成功',
          icon: 'success'
        })
      }, 1500)
    },
    
    // 查看全部历史
    viewAllHistory() {
      uni.navigateTo({
        url: '/pages/user/ai/feedback-history'
      })
    },
    
    // 查看历史详情
    viewHistoryDetail(item) {
      uni.navigateTo({
        url: `/pages/user/ai/feedback-detail?id=${item.id}`
      })
    },
    
    // 获取反馈类型文本
    getFeedbackTypeText(type) {
      const typeItem = this.feedbackTypes.find(item => item.value === type)
      return typeItem ? typeItem.name : '其他'
    },
    
    // 获取反馈状态文本
    getFeedbackStatusText(status) {
      const statusMap = {
        'pending': '待处理',
        'processing': '处理中',
        'resolved': '已解决',
        'closed': '已关闭'
      }
      return statusMap[status] || '未知'
    },
    
    // 格式化时间
    formatTime(time) {
      // 简化时间格式，实际项目中应该使用更复杂的时间格式化
      return time.substring(0, 16)
    }
  }
}
</script>

<style lang="scss" scoped>
.feedback-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 120rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.feedback-type-section {
  padding: 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
  
  .type-list {
    display: flex;
    flex-wrap: wrap;
    
    .type-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      width: 160rpx;
      padding: 30rpx 0;
      margin-right: 20rpx;
      margin-bottom: 20rpx;
      border-radius: 16rpx;
      background-color: #f8f8f8;
      
      &:nth-child(4n) {
        margin-right: 0;
      }
      
      &.active {
        background-color: #f0f8ff;
        
        .type-name {
          color: #007aff;
        }
      }
      
      .type-icon {
        width: 60rpx;
        height: 60rpx;
        display: flex;
        justify-content: center;
        align-items: center;
        margin-bottom: 15rpx;
      }
      
      .type-name {
        font-size: 26rpx;
        color: #666;
      }
    }
  }
}

.feedback-content-section {
  padding: 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
  
  .content-form {
    .form-item {
      margin-bottom: 40rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .form-label {
        font-size: 28rpx;
        color: #333;
        margin-bottom: 15rpx;
      }
      
      .form-input {
        width: 100%;
        height: 80rpx;
        padding: 0 20rpx;
        border: 1rpx solid #e0e0e0;
        border-radius: 8rpx;
        font-size: 28rpx;
        color: #333;
        background-color: #fff;
        
        &:focus {
          border-color: #007aff;
        }
      }
      
      .form-textarea {
        width: 100%;
        height: 200rpx;
        padding: 20rpx;
        border: 1rpx solid #e0e0e0;
        border-radius: 8rpx;
        font-size: 28rpx;
        color: #333;
        background-color: #fff;
        
        &:focus {
          border-color: #007aff;
        }
      }
      
      .char-count {
        font-size: 24rpx;
        color: #999;
        text-align: right;
        margin-top: 10rpx;
      }
      
      .image-upload {
        display: flex;
        flex-wrap: wrap;
        
        .image-item {
          position: relative;
          width: 160rpx;
          height: 160rpx;
          margin-right: 20rpx;
          margin-bottom: 20rpx;
          
          .uploaded-img {
            width: 100%;
            height: 100%;
            border-radius: 8rpx;
          }
          
          .delete-btn {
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
          border: 1rpx dashed #ddd;
          border-radius: 8rpx;
          display: flex;
          flex-direction: column;
          justify-content: center;
          align-items: center;
          
          .upload-text {
            font-size: 24rpx;
            color: #999;
            margin-top: 10rpx;
          }
        }
      }
      
      .upload-tip {
        font-size: 24rpx;
        color: #999;
        margin-top: 10rpx;
      }
    }
  }
}

.history-section {
  padding: 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;
    
    .view-all {
      display: flex;
      align-items: center;
      font-size: 26rpx;
      color: #999;
    }
  }
  
  .history-list {
    .history-item {
      padding: 20rpx 0;
      border-bottom: 1rpx solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .history-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10rpx;
        
        .history-type {
          font-size: 26rpx;
          color: #666;
        }
        
        .history-status {
          font-size: 24rpx;
          padding: 4rpx 12rpx;
          border-radius: 12rpx;
          
          &.pending {
            color: #ff9500;
            background-color: #fff7e6;
          }
          
          &.processing {
            color: #007aff;
            background-color: #f0f8ff;
          }
          
          &.resolved {
            color: #34c759;
            background-color: #f0fff4;
          }
          
          &.closed {
            color: #999;
            background-color: #f5f5f5;
          }
        }
      }
      
      .history-title {
        font-size: 28rpx;
        color: #333;
        margin-bottom: 10rpx;
      }
      
      .history-time {
        font-size: 24rpx;
        color: #999;
      }
    }
  }
  
  .empty-history {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 40rpx 0;
    
    .empty-img {
      width: 120rpx;
      height: 120rpx;
      margin-bottom: 20rpx;
    }
    
    .empty-text {
      font-size: 28rpx;
      color: #999;
    }
  }
}

.submit-section {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx 40rpx;
  background-color: #fff;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  
  .submit-btn {
    width: 100%;
    height: 80rpx;
    line-height: 80rpx;
    background-color: #007aff;
    color: #fff;
    font-size: 30rpx;
    border-radius: 40rpx;
    border: none;
  }
}

// 图片预览弹窗
.image-preview {
  width: 600rpx;
  height: 600rpx;
  position: relative;
  
  .preview-img {
    width: 100%;
    height: 100%;
  }
  
  .preview-close {
    position: absolute;
    top: 20rpx;
    right: 20rpx;
    width: 60rpx;
    height: 60rpx;
    background-color: rgba(0, 0, 0, 0.5);
    border-radius: 50%;
    display: flex;
    justify-content: center;
    align-items: center;
  }
}
</style>