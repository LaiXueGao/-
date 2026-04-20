<template>
  <view class="ai-settings-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="AI助手设置"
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
    </view>
    
    <!-- 对话设置 -->
    <view class="card-section">
      <view class="section-title">对话设置</view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">语音播报</view>
          <view class="setting-desc">AI回复时自动播放语音</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="dialogSettings.voiceBroadcast"
            @change="toggleVoiceBroadcast"
            color="#007aff"
          />
        </view>
      </view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">语音识别</view>
          <view class="setting-desc">支持语音输入对话</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="dialogSettings.voiceRecognition"
            @change="toggleVoiceRecognition"
            color="#007aff"
          />
        </view>
      </view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">对话历史</view>
          <view class="setting-desc">保存对话记录便于查看</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="dialogSettings.saveHistory"
            @change="toggleSaveHistory"
            color="#007aff"
          />
        </view>
      </view>
      <view class="setting-item" @click="clearHistory">
        <view class="setting-left">
          <view class="setting-label">清空对话历史</view>
          <view class="setting-desc">删除所有对话记录</view>
        </view>
        <view class="setting-right">
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 智能服务设置 -->
    <view class="card-section">
      <view class="section-title">智能服务</view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">智能推荐</view>
          <view class="setting-desc">根据您的习惯推荐服务</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="intelligentSettings.smartRecommend"
            @change="toggleSmartRecommend"
            color="#007aff"
          />
        </view>
      </view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">智能提醒</view>
          <view class="setting-desc">主动提醒重要事项</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="intelligentSettings.smartReminder"
            @change="toggleSmartReminder"
            color="#007aff"
          />
        </view>
      </view>
      <view class="setting-item">
        <view class="setting-left">
          <view class="setting-label">快捷指令</view>
          <view class="setting-desc">使用自定义指令快速操作</view>
        </view>
        <view class="setting-right">
          <switch
            :checked="intelligentSettings.quickCommands"
            @change="toggleQuickCommands"
            color="#007aff"
          />
        </view>
      </view>
      <view class="setting-item" @click="manageCommands">
        <view class="setting-left">
          <view class="setting-label">管理快捷指令</view>
          <view class="setting-desc">添加或编辑自定义指令</view>
        </view>
        <view class="setting-right">
          <view class="setting-value">{{ commandCount }}条</view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 个性化设置 -->
    <view class="card-section">
      <view class="section-title">个性化设置</view>
      <view class="setting-item" @click="changeName">
        <view class="setting-left">
          <view class="setting-label">助手名称</view>
          <view class="setting-desc">自定义AI助手名称</view>
        </view>
        <view class="setting-right">
          <view class="setting-value">{{ aiSettings.name }}</view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="changeAvatar">
        <view class="setting-left">
          <view class="setting-label">助手形象</view>
          <view class="setting-desc">更换AI助手头像</view>
        </view>
        <view class="setting-right">
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="changeVoice">
        <view class="setting-left">
          <view class="setting-label">语音风格</view>
          <view class="setting-desc">选择AI语音风格</view>
        </view>
        <view class="setting-right">
          <view class="setting-value">{{ getVoiceStyleText(aiSettings.voiceStyle) }}</view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="changeResponseStyle">
        <view class="setting-left">
          <view class="setting-label">回复风格</view>
          <view class="setting-desc">调整AI回复的语气和风格</view>
        </view>
        <view class="setting-right">
          <view class="setting-value">{{ getResponseStyleText(aiSettings.responseStyle) }}</view>
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 其他设置 -->
    <view class="card-section">
      <view class="section-title">其他设置</view>
      <view class="setting-item" @click="showHelp">
        <view class="setting-left">
          <view class="setting-label">使用帮助</view>
          <view class="setting-desc">查看AI助手使用指南</view>
        </view>
        <view class="setting-right">
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="showFeedback">
        <view class="setting-left">
          <view class="setting-label">意见反馈</view>
          <view class="setting-desc">反馈AI助手使用体验</view>
        </view>
        <view class="setting-right">
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
      <view class="setting-item" @click="showAbout">
        <view class="setting-left">
          <view class="setting-label">关于AI助手</view>
          <view class="setting-desc">了解更多技术信息</view>
        </view>
        <view class="setting-right">
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 助手名称修改弹窗 -->
    <uni-popup ref="namePopup" type="dialog">
      <uni-popup-dialog
        type="input"
        title="修改助手名称"
        placeholder="请输入助手名称"
        :value="aiSettings.name"
        :duration="0"
        :before-close="true"
        @confirm="confirmNameChange"
        @close="closeNameDialog"
      ></uni-popup-dialog>
    </uni-popup>
    
    <!-- 语音风格选择弹窗 -->
    <uni-popup ref="voicePopup" type="bottom">
      <view class="voice-popup">
        <view class="popup-header">
          <view class="popup-title">选择语音风格</view>
          <uni-icons type="close" size="20" @click="closeVoiceDialog"></uni-icons>
        </view>
        <view class="voice-list">
          <view
            class="voice-item"
            v-for="(item, index) in voiceStyles"
            :key="index"
            :class="{ active: aiSettings.voiceStyle === item.value }"
            @click="selectVoiceStyle(item)"
          >
            <view class="voice-info">
              <view class="voice-name">{{ item.name }}</view>
              <view class="voice-desc">{{ item.desc }}</view>
            </view>
            <view class="voice-check" v-if="aiSettings.voiceStyle === item.value">
              <uni-icons type="checkmarkempty" size="20" color="#007aff"></uni-icons>
            </view>
          </view>
        </view>
        <view class="popup-footer">
          <button class="popup-btn" @click="testVoice">试听语音</button>
        </view>
      </view>
    </uni-popup>
    
    <!-- 回复风格选择弹窗 -->
    <uni-popup ref="responsePopup" type="bottom">
      <view class="response-popup">
        <view class="popup-header">
          <view class="popup-title">选择回复风格</view>
          <uni-icons type="close" size="20" @click="closeResponseDialog"></uni-icons>
        </view>
        <view class="response-list">
          <view
            class="response-item"
            v-for="(item, index) in responseStyles"
            :key="index"
            :class="{ active: aiSettings.responseStyle === item.value }"
            @click="selectResponseStyle(item)"
          >
            <view class="response-info">
              <view class="response-name">{{ item.name }}</view>
              <view class="response-desc">{{ item.desc }}</view>
            </view>
            <view class="response-check" v-if="aiSettings.responseStyle === item.value">
              <uni-icons type="checkmarkempty" size="20" color="#007aff"></uni-icons>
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
      dialogSettings: {
        voiceBroadcast: true,
        voiceRecognition: true,
        saveHistory: true
      },
      intelligentSettings: {
        smartRecommend: true,
        smartReminder: false,
        quickCommands: true
      },
      aiSettings: {
        name: '小E助手',
        voiceStyle: 'gentle',
        responseStyle: 'friendly'
      },
      commandCount: 5,
      voiceStyles: [
        {
          value: 'gentle',
          name: '温柔',
          desc: '柔和亲切的语音风格'
        },
        {
          value: 'energetic',
          name: '活力',
          desc: '充满活力的语音风格'
        },
        {
          value: 'professional',
          name: '专业',
          desc: '专业严谨的语音风格'
        },
        {
          value: 'cute',
          name: '可爱',
          desc: '活泼可爱的语音风格'
        }
      ],
      responseStyles: [
        {
          value: 'friendly',
          name: '友好',
          desc: '亲切友好的回复风格'
        },
        {
          value: 'professional',
          name: '专业',
          desc: '严谨专业的回复风格'
        },
        {
          value: 'humorous',
          name: '幽默',
          desc: '风趣幽默的回复风格'
        },
        {
          value: 'concise',
          name: '简洁',
          desc: '言简意赅的回复风格'
        }
      ]
    }
  },
  onLoad() {
    this.loadSettings()
  },
  methods: {
    // 加载设置
    loadSettings() {
      // 实际项目中应该从本地存储或服务器加载设置
    },
    
    // 保存设置
    saveSettings() {
      // 实际项目中应该保存到本地存储或服务器
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 切换语音播报
    toggleVoiceBroadcast(e) {
      this.dialogSettings.voiceBroadcast = e.detail.value
      this.saveSettings()
    },
    
    // 切换语音识别
    toggleVoiceRecognition(e) {
      this.dialogSettings.voiceRecognition = e.detail.value
      this.saveSettings()
    },
    
    // 切换保存历史
    toggleSaveHistory(e) {
      this.dialogSettings.saveHistory = e.detail.value
      this.saveSettings()
    },
    
    // 清空对话历史
    clearHistory() {
      uni.showModal({
        title: '清空对话历史',
        content: '确定要清空所有对话历史吗？此操作不可恢复。',
        success: (res) => {
          if (res.confirm) {
            // 实际项目中应该调用API清空历史
            uni.showLoading({
              title: '清空中...'
            })
            
            setTimeout(() => {
              uni.hideLoading()
              uni.showToast({
                title: '已清空',
                icon: 'success'
              })
            }, 1500)
          }
        }
      })
    },
    
    // 切换智能推荐
    toggleSmartRecommend(e) {
      this.intelligentSettings.smartRecommend = e.detail.value
      this.saveSettings()
    },
    
    // 切换智能提醒
    toggleSmartReminder(e) {
      this.intelligentSettings.smartReminder = e.detail.value
      this.saveSettings()
    },
    
    // 切换快捷指令
    toggleQuickCommands(e) {
      this.intelligentSettings.quickCommands = e.detail.value
      this.saveSettings()
    },
    
    // 管理快捷指令
    manageCommands() {
      uni.navigateTo({
        url: '/pages/user/ai/commands'
      })
    },
    
    // 修改助手名称
    changeName() {
      this.$refs.namePopup.open()
    },
    
    // 关闭名称修改弹窗
    closeNameDialog() {
      this.$refs.namePopup.close()
    },
    
    // 确认修改名称
    confirmNameChange(value) {
      if (!value.trim()) {
        uni.showToast({
          title: '请输入助手名称',
          icon: 'none'
        })
        return
      }
      
      this.aiSettings.name = value.trim()
      this.saveSettings()
      this.$refs.namePopup.close()
      
      uni.showToast({
        title: '修改成功',
        icon: 'success'
      })
    },
    
    // 修改助手形象
    changeAvatar() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album'],
        success: (res) => {
          // 实际项目中应该上传图片并保存
          uni.showLoading({
            title: '上传中...'
          })
          
          setTimeout(() => {
            uni.hideLoading()
            uni.showToast({
              title: '修改成功',
              icon: 'success'
            })
          }, 1500)
        }
      })
    },
    
    // 修改语音风格
    changeVoice() {
      this.$refs.voicePopup.open()
    },
    
    // 关闭语音风格弹窗
    closeVoiceDialog() {
      this.$refs.voicePopup.close()
    },
    
    // 选择语音风格
    selectVoiceStyle(item) {
      this.aiSettings.voiceStyle = item.value
      this.saveSettings()
    },
    
    // 试听语音
    testVoice() {
      // 实际项目中应该播放语音
      uni.showToast({
        title: '正在播放语音',
        icon: 'none'
      })
    },
    
    // 修改回复风格
    changeResponseStyle() {
      this.$refs.responsePopup.open()
    },
    
    // 关闭回复风格弹窗
    closeResponseDialog() {
      this.$refs.responsePopup.close()
    },
    
    // 选择回复风格
    selectResponseStyle(item) {
      this.aiSettings.responseStyle = item.value
      this.saveSettings()
      this.$refs.responsePopup.close()
      
      uni.showToast({
        title: '修改成功',
        icon: 'success'
      })
    },
    
    // 获取语音风格文本
    getVoiceStyleText(value) {
      const style = this.voiceStyles.find(item => item.value === value)
      return style ? style.name : '温柔'
    },
    
    // 获取回复风格文本
    getResponseStyleText(value) {
      const style = this.responseStyles.find(item => item.value === value)
      return style ? style.name : '友好'
    },
    
    // 显示使用帮助
    showHelp() {
      uni.navigateTo({
        url: '/pages/user/ai/help'
      })
    },
    
    // 显示意见反馈
    showFeedback() {
      uni.navigateTo({
        url: '/pages/user/ai/feedback'
      })
    },
    
    // 显示关于AI助手
    showAbout() {
      uni.navigateTo({
        url: '/pages/user/ai/about'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-settings-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 40rpx;
}

.ai-info-section {
  display: flex;
  align-items: center;
  padding: 40rpx 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
  
  .ai-avatar {
    margin-right: 30rpx;
    
    .avatar-img {
      width: 120rpx;
      height: 120rpx;
      border-radius: 50%;
    }
  }
  
  .ai-info {
    flex: 1;
    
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
      line-height: 1.5;
    }
  }
}

.card-section {
  margin: 20rpx 30rpx;
  padding: 0 30rpx;
  border-radius: 16rpx;
  background-color: #fff;
  overflow: hidden;
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    padding: 40rpx 0 20rpx;
    border-bottom: 1rpx solid #f0f0f0;
  }
  
  .setting-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 30rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .setting-left {
      flex: 1;
      
      .setting-label {
        font-size: 30rpx;
        color: #333;
        margin-bottom: 8rpx;
      }
      
      .setting-desc {
        font-size: 24rpx;
        color: #999;
      }
    }
    
    .setting-right {
      display: flex;
      align-items: center;
      
      .setting-value {
        font-size: 28rpx;
        color: #999;
        margin-right: 10rpx;
      }
    }
  }
}

// 弹窗样式
.voice-popup, .response-popup {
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
  
  .voice-list, .response-list {
    padding: 20rpx 0;
    max-height: 60vh;
    overflow-y: auto;
    
    .voice-item, .response-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 30rpx;
      border-bottom: 1rpx solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      &.active {
        background-color: #f0f8ff;
      }
      
      .voice-info, .response-info {
        flex: 1;
        
        .voice-name, .response-name {
          font-size: 30rpx;
          color: #333;
          margin-bottom: 8rpx;
        }
        
        .voice-desc, .response-desc {
          font-size: 24rpx;
          color: #999;
        }
      }
      
      .voice-check, .response-check {
        width: 40rpx;
        height: 40rpx;
        display: flex;
        justify-content: center;
        align-items: center;
      }
    }
  }
  
  .popup-footer {
    padding: 20rpx 30rpx 40rpx;
    
    .popup-btn {
      width: 100%;
      height: 80rpx;
      line-height: 80rpx;
      text-align: center;
      background-color: #f0f8ff;
      color: #007aff;
      border-radius: 40rpx;
      font-size: 28rpx;
      border: none;
    }
  }
}
</style>