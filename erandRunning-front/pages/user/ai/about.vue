<template>
  <view class="about-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="关于AI助手"
    ></uni-nav-bar>
    
    <!-- AI助手信息 -->
    <view class="ai-info-section">
      <view class="ai-avatar">
        <image src="/static/images/ai-avatar.png" mode="aspectFill" class="avatar-img"></image>
      </view>
      <view class="ai-info">
        <view class="ai-name">小E助手</view>
        <view class="ai-version">版本 2.0.1</view>
        <view class="ai-desc">基于大语言模型的智能助手，为您提供便捷的服务</view>
      </view>
      <view class="check-update" @click="checkUpdate">
        <text>检查更新</text>
        <uni-icons type="right" size="14" color="#999"></uni-icons>
      </view>
    </view>
    
    <!-- 技术介绍 -->
    <view class="tech-section">
      <view class="section-title">技术介绍</view>
      <view class="tech-content">
        <view class="tech-item">
          <view class="tech-icon">
            <uni-icons type="gear" size="24" color="#007aff"></uni-icons>
          </view>
          <view class="tech-info">
            <view class="tech-name">大语言模型</view>
            <view class="tech-desc">基于最新的自然语言处理技术，理解并生成人类语言</view>
          </view>
        </view>
        <view class="tech-item">
          <view class="tech-icon">
            <uni-icons type="mic" size="24" color="#007aff"></uni-icons>
          </view>
          <view class="tech-info">
            <view class="tech-name">语音交互</view>
            <view class="tech-desc">支持语音输入和语音播报，提供更自然的交互体验</view>
          </view>
        </view>
        <view class="tech-item">
          <view class="tech-icon">
            <uni-icons type="heart" size="24" color="#007aff"></uni-icons>
          </view>
          <view class="tech-info">
            <view class="tech-name">个性化学习</view>
            <view class="tech-desc">根据用户习惯不断学习，提供更贴心的服务</view>
          </view>
        </view>
        <view class="tech-item">
          <view class="tech-icon">
            <uni-icons type="loop" size="24" color="#007aff"></uni-icons>
          </view>
          <view class="tech-info">
            <view class="tech-name">持续迭代</view>
            <view class="tech-desc">定期更新模型和功能，不断提升服务质量</view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 版本更新 -->
    <view class="update-section">
      <view class="section-header">
        <view class="section-title">版本更新</view>
        <view class="view-all" @click="viewAllUpdates">
          <text>查看全部</text>
          <uni-icons type="right" size="14" color="#999"></uni-icons>
        </view>
      </view>
      
      <view class="update-list">
        <view
          class="update-item"
          v-for="(item, index) in updateList"
          :key="index"
          @click="viewUpdateDetail(item)"
        >
          <view class="update-header">
            <view class="update-version">v{{ item.version }}</view>
            <view class="update-date">{{ formatDate(item.date) }}</view>
          </view>
          <view class="update-title">{{ item.title }}</view>
          <view class="update-desc">{{ item.desc }}</view>
        </view>
      </view>
    </view>
    
    <!-- 隐私政策 -->
    <view class="policy-section">
      <view class="section-title">隐私与安全</view>
      <view class="policy-list">
        <view class="policy-item" @click="viewPrivacyPolicy">
          <view class="policy-left">
            <uni-icons type="locked" size="20" color="#666"></uni-icons>
            <text class="policy-name">隐私政策</text>
          </view>
          <view class="policy-right">
            <uni-icons type="right" size="16" color="#999"></uni-icons>
          </view>
        </view>
        <view class="policy-item" @click="viewUserAgreement">
          <view class="policy-left">
            <uni-icons type="paper" size="20" color="#666"></uni-icons>
            <text class="policy-name">用户协议</text>
          </view>
          <view class="policy-right">
            <uni-icons type="right" size="16" color="#999"></uni-icons>
          </view>
        </view>
        <view class="policy-item" @click="viewDataSecurity">
          <view class="policy-left">
            <uni-icons type="shield" size="20" color="#666"></uni-icons>
            <text class="policy-name">数据安全</text>
          </view>
          <view class="policy-right">
            <uni-icons type="right" size="16" color="#999"></uni-icons>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 其他信息 -->
    <view class="other-section">
      <view class="section-title">其他信息</view>
      <view class="info-list">
        <view class="info-item">
          <view class="info-label">开发团队</view>
          <view class="info-value">E跑腿技术团队</view>
        </view>
        <view class="info-item">
          <view class="info-label">技术支持</view>
          <view class="info-value">support@erandrunning.com</view>
        </view>
        <view class="info-item">
          <view class="info-label">官方网站</view>
          <view class="info-value">www.erandrunning.com</view>
        </view>
      </view>
    </view>
    
    <!-- 更新详情弹窗 -->
    <uni-popup ref="updateDetailPopup" type="center">
      <view class="update-detail-popup">
        <view class="popup-header">
          <view class="popup-title">更新详情</view>
          <uni-icons type="close" size="20" @click="closeUpdateDetail"></uni-icons>
        </view>
        <view class="popup-content">
          <view class="detail-version">v{{ currentUpdate.version }}</view>
          <view class="detail-date">{{ formatDate(currentUpdate.date) }}</view>
          <view class="detail-title">{{ currentUpdate.title }}</view>
          <view class="detail-content">
            <rich-text :nodes="currentUpdate.content"></rich-text>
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
      currentVersion: '2.0.1',
      updateList: [
        {
          version: '2.0.1',
          date: '2023-06-20',
          title: '优化语音识别准确率',
          desc: '提升了语音识别的准确性和稳定性',
          content: '<h3>更新内容</h3><ul><li>优化语音识别算法，提高识别准确率</li><li>修复部分场景下语音播报异常的问题</li><li>新增语音风格选择功能</li><li>优化对话历史加载速度</li></ul>'
        },
        {
          version: '2.0.0',
          date: '2023-06-01',
          title: '重大版本更新',
          desc: '全新UI设计，更智能的对话体验',
          content: '<h3>更新内容</h3><ul><li>全新UI设计，界面更加美观</li><li>新增快捷指令功能</li><li>优化对话逻辑，提高理解能力</li><li>新增个性化设置</li><li>修复已知问题，提升稳定性</li></ul>'
        },
        {
          version: '1.5.2',
          date: '2023-05-15',
          title: '修复已知问题',
          desc: '修复部分机型兼容性问题',
          content: '<h3>更新内容</h3><ul><li>修复部分机型语音输入异常的问题</li><li>优化内存占用，提升运行效率</li><li>修复对话历史加载异常的问题</li></ul>'
        }
      ],
      currentUpdate: {}
    }
  },
  onLoad() {
    this.loadUpdateInfo()
  },
  methods: {
    // 加载更新信息
    loadUpdateInfo() {
      // 实际项目中应该从服务器加载更新信息
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 检查更新
    checkUpdate() {
      uni.showLoading({
        title: '检查中...'
      })
      
      // 实际项目中应该调用API检查更新
      setTimeout(() => {
        uni.hideLoading()
        
        uni.showModal({
          title: '检查更新',
          content: '当前已是最新版本',
          showCancel: false
        })
      }, 1500)
    },
    
    // 查看全部更新
    viewAllUpdates() {
      uni.navigateTo({
        url: '/pages/user/ai/update-history'
      })
    },
    
    // 查看更新详情
    viewUpdateDetail(item) {
      this.currentUpdate = item
      this.$refs.updateDetailPopup.open()
    },
    
    // 关闭更新详情
    closeUpdateDetail() {
      this.$refs.updateDetailPopup.close()
    },
    
    // 查看隐私政策
    viewPrivacyPolicy() {
      uni.navigateTo({
        url: '/pages/user/ai/privacy-policy'
      })
    },
    
    // 查看用户协议
    viewUserAgreement() {
      uni.navigateTo({
        url: '/pages/user/ai/user-agreement'
      })
    },
    
    // 查看数据安全
    viewDataSecurity() {
      uni.navigateTo({
        url: '/pages/user/ai/data-security'
      })
    },
    
    // 格式化日期
    formatDate(date) {
      // 简化日期格式，实际项目中应该使用更复杂的日期格式化
      return date
    }
  }
}
</script>

<style lang="scss" scoped>
.about-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 40rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.ai-info-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
  position: relative;
  
  .ai-avatar {
    margin-bottom: 20rpx;
    
    .avatar-img {
      width: 120rpx;
      height: 120rpx;
      border-radius: 50%;
    }
  }
  
  .ai-info {
    display: flex;
    flex-direction: column;
    align-items: center;
    
    .ai-name {
      font-size: 36rpx;
      font-weight: bold;
      color: #333;
      margin-bottom: 10rpx;
    }
    
    .ai-version {
      font-size: 26rpx;
      color: #999;
      margin-bottom: 15rpx;
    }
    
    .ai-desc {
      font-size: 26rpx;
      color: #666;
      text-align: center;
      line-height: 1.5;
      max-width: 500rpx;
    }
  }
  
  .check-update {
    position: absolute;
    top: 40rpx;
    right: 30rpx;
    display: flex;
    align-items: center;
    font-size: 26rpx;
    color: #007aff;
  }
}

.tech-section {
  padding: 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
  
  .tech-content {
    .tech-item {
      display: flex;
      align-items: flex-start;
      margin-bottom: 30rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .tech-icon {
        width: 60rpx;
        height: 60rpx;
        background-color: #f0f8ff;
        border-radius: 50%;
        display: flex;
        justify-content: center;
        align-items: center;
        margin-right: 20rpx;
        flex-shrink: 0;
      }
      
      .tech-info {
        flex: 1;
        
        .tech-name {
          font-size: 30rpx;
          font-weight: bold;
          color: #333;
          margin-bottom: 10rpx;
        }
        
        .tech-desc {
          font-size: 26rpx;
          color: #666;
          line-height: 1.5;
        }
      }
    }
  }
}

.update-section {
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
  
  .update-list {
    .update-item {
      padding: 20rpx 0;
      border-bottom: 1rpx solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .update-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10rpx;
        
        .update-version {
          font-size: 28rpx;
          font-weight: bold;
          color: #007aff;
        }
        
        .update-date {
          font-size: 24rpx;
          color: #999;
        }
      }
      
      .update-title {
        font-size: 28rpx;
        color: #333;
        font-weight: bold;
        margin-bottom: 10rpx;
      }
      
      .update-desc {
        font-size: 26rpx;
        color: #666;
        line-height: 1.5;
      }
    }
  }
}

.policy-section {
  padding: 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
  
  .policy-list {
    .policy-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20rpx 0;
      border-bottom: 1rpx solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .policy-left {
        display: flex;
        align-items: center;
        
        .policy-name {
          font-size: 28rpx;
          color: #333;
          margin-left: 15rpx;
        }
      }
      
      .policy-right {
        display: flex;
        align-items: center;
      }
    }
  }
}

.other-section {
  padding: 30rpx;
  background-color: #fff;
  
  .info-list {
    .info-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 15rpx 0;
      
      .info-label {
        font-size: 28rpx;
        color: #666;
      }
      
      .info-value {
        font-size: 28rpx;
        color: #333;
      }
    }
  }
}

// 更新详情弹窗
.update-detail-popup {
  width: 650rpx;
  max-height: 70vh;
  background-color: #fff;
  border-radius: 20rpx;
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
    max-height: 50vh;
    overflow-y: auto;
    
    .detail-version {
      font-size: 36rpx;
      font-weight: bold;
      color: #007aff;
      margin-bottom: 10rpx;
      text-align: center;
    }
    
    .detail-date {
      font-size: 24rpx;
      color: #999;
      margin-bottom: 20rpx;
      text-align: center;
    }
    
    .detail-title {
      font-size: 30rpx;
      font-weight: bold;
      color: #333;
      margin-bottom: 20rpx;
    }
    
    .detail-content {
      font-size: 28rpx;
      color: #333;
      line-height: 1.6;
    }
  }
}
</style>