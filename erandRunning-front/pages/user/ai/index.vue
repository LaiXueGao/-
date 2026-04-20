<template>
  <view class="ai-assistant-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      background-color="#f8f8f8"
      color="#333"
      title="AI助手"
    >
      <template #right>
        <view class="nav-right" @click="showSettings">
          <uni-icons type="gear" size="22" color="#333"></uni-icons>
        </view>
      </template>
    </uni-nav-bar>
    
    <!-- AI助手欢迎区域 -->
    <view class="welcome-section">
      <view class="ai-avatar">
        <image src="/static/images/ai-avatar.png" mode="aspectFill" class="avatar-img"></image>
        <view class="ai-status online"></view>
      </view>
      <view class="welcome-text">
        <view class="greeting">{{ greetingText }}</view>
        <view class="ai-intro">我是您的智能助手，有什么可以帮助您的吗？</view>
      </view>
    </view>
    
    <!-- 快捷功能入口 -->
    <view class="quick-actions">
      <view class="action-item" @click="startOrder">
        <view class="action-icon order-icon">
          <uni-icons type="shop" size="28" color="#fff"></uni-icons>
        </view>
        <view class="action-text">快速下单</view>
      </view>
      <view class="action-item" @click="trackOrder">
        <view class="action-icon track-icon">
          <uni-icons type="location" size="28" color="#fff"></uni-icons>
        </view>
        <view class="action-text">订单追踪</view>
      </view>
      <view class="action-item" @click="askQuestion">
        <view class="action-icon question-icon">
          <uni-icons type="help" size="28" color="#fff"></uni-icons>
        </view>
        <view class="action-text">常见问题</view>
      </view>
      <view class="action-item" @click="voiceChat">
        <view class="action-icon voice-icon">
          <uni-icons type="mic" size="28" color="#fff"></uni-icons>
        </view>
        <view class="action-text">语音对话</view>
      </view>
    </view>
    
    <!-- 对话区域 -->
    <view class="chat-section">
      <scroll-view
        class="chat-list"
        scroll-y
        :scroll-top="scrollTop"
        scroll-with-animation
      >
        <view
          class="chat-item"
          v-for="(item, index) in chatMessages"
          :key="index"
          :class="{ 'user-message': item.type === 'user', 'ai-message': item.type === 'ai' }"
        >
          <view class="message-avatar" v-if="item.type === 'ai'">
            <image src="/static/images/ai-avatar.png" mode="aspectFill" class="avatar-img"></image>
          </view>
          <view class="message-content">
            <view class="message-text">{{ item.content }}</view>
            <view class="message-time">{{ formatTime(item.timestamp) }}</view>
          </view>
          <view class="message-avatar" v-if="item.type === 'user'">
            <image :src="userAvatar" mode="aspectFill" class="avatar-img"></image>
          </view>
        </view>
        
        <!-- AI思考中状态 -->
        <view class="chat-item ai-message" v-if="isThinking">
          <view class="message-avatar">
            <image src="/static/images/ai-avatar.png" mode="aspectFill" class="avatar-img"></image>
          </view>
          <view class="message-content">
            <view class="thinking-dots">
              <view class="dot"></view>
              <view class="dot"></view>
              <view class="dot"></view>
            </view>
          </view>
        </view>
      </scroll-view>
      
      <!-- 输入区域 -->
      <view class="input-section">
        <view class="input-wrapper">
          <input
            type="text"
            v-model="inputMessage"
            placeholder="请输入您的问题..."
            class="message-input"
            @confirm="sendMessage"
            confirm-type="send"
          />
          <view class="input-actions">
            <view class="action-btn voice-btn" @click="toggleVoiceInput">
              <uni-icons
                :type="isRecording ? 'closeempty' : 'mic'"
                size="24"
                :color="isRecording ? '#ff3b30' : '#999'"
              ></uni-icons>
            </view>
            <view class="action-btn send-btn" @click="sendMessage" v-if="inputMessage">
              <uni-icons type="paperplane" size="24" color="#007aff"></uni-icons>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 常见问题浮窗 -->
    <uni-popup ref="questionsPopup" type="bottom">
      <view class="questions-popup">
        <view class="popup-header">
          <view class="popup-title">常见问题</view>
          <uni-icons type="close" size="20" @click="closeQuestionsPopup"></uni-icons>
        </view>
        <view class="questions-list">
          <view
            class="question-item"
            v-for="(item, index) in commonQuestions"
            :key="index"
            @click="selectQuestion(item)"
          >
            <view class="question-icon">
              <uni-icons :type="item.icon" size="20" color="#007aff"></uni-icons>
            </view>
            <view class="question-text">{{ item.question }}</view>
          </view>
        </view>
      </view>
    </uni-popup>
    
    <!-- 语音输入浮窗 -->
    <uni-popup ref="voicePopup" type="center" :mask-click="false">
      <view class="voice-popup">
        <view class="voice-title">{{ isRecording ? '正在录音...' : '点击开始录音' }}</view>
        <view class="voice-wave" v-if="isRecording">
          <view class="wave-item" v-for="n in 5" :key="n" :style="{ animationDelay: n * 0.1 + 's' }"></view>
        </view>
        <view class="voice-btn" :class="{ recording: isRecording }" @click="toggleRecording">
          <uni-icons :type="isRecording ? 'pause' : 'mic'" size="40" color="#fff"></uni-icons>
        </view>
        <view class="voice-cancel" @click="cancelRecording" v-if="isRecording">取消</view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      userAvatar: '/static/images/default-avatar.png',
      greetingText: '您好，有什么可以帮助您的吗？',
      inputMessage: '',
      scrollTop: 0,
      isThinking: false,
      isRecording: false,
      chatMessages: [
        {
          type: 'ai',
          content: '您好！我是您的智能助手，可以帮您下单、查询订单、回答问题等。请问有什么可以帮助您的吗？',
          timestamp: Date.now() - 60000
        }
      ],
      commonQuestions: [
        {
          icon: 'shop',
          question: '如何快速下单？',
          answer: '您可以直接告诉我您需要什么服务，比如"帮我取个快递"，我会引导您完成下单。'
        },
        {
          icon: 'location',
          question: '如何查看订单进度？',
          answer: '您可以询问"我的订单到哪了"，我会为您查询最新的订单状态和配送进度。'
        },
        {
          icon: 'wallet',
          question: '有哪些支付方式？',
          answer: '我们支持微信支付、支付宝、银行卡等多种支付方式，您可以在下单时选择。'
        },
        {
          icon: 'star',
          question: '如何评价配送员？',
          answer: '订单完成后，您可以在订单详情页对配送员进行评价，或者直接告诉我"我要评价配送员"。'
        },
        {
          icon: 'help',
          question: '遇到问题如何联系客服？',
          answer: '您可以随时告诉我"联系客服"，我会为您转接人工客服，或者拨打客服热线400-888-8888。'
        },
        {
          icon: 'gift',
          question: '如何获取优惠券？',
          answer: '您可以询问"有什么优惠活动"，我会为您推荐当前可用的优惠券和活动。'
        }
      ]
    }
  },
  onLoad() {
    this.setGreetingText()
    this.loadChatHistory()
  },
  onShow() {
    this.setGreetingText()
  },
  methods: {
    // 设置问候语
    setGreetingText() {
      const hour = new Date().getHours()
      if (hour < 6) {
        this.greetingText = '夜深了，注意休息'
      } else if (hour < 12) {
        this.greetingText = '早上好，今天有什么计划吗？'
      } else if (hour < 14) {
        this.greetingText = '中午好，需要帮您订餐吗？'
      } else if (hour < 18) {
        this.greetingText = '下午好，工作辛苦了'
      } else if (hour < 22) {
        this.greetingText = '晚上好，今天过得怎么样？'
      } else {
        this.greetingText = '夜深了，注意休息'
      }
    },
    
    // 加载聊天历史
    loadChatHistory() {
      // 实际项目中应该从本地存储或服务器加载聊天历史
    },
    
    // 保存聊天历史
    saveChatHistory() {
      // 实际项目中应该保存到本地存储或服务器
    },
    
    // 格式化时间
    formatTime(timestamp) {
      const date = new Date(timestamp)
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${hours}:${minutes}`
    },
    
    // 滚动到底部
    scrollToBottom() {
      this.$nextTick(() => {
        this.scrollTop = 9999
      })
    },
    
    // 发送消息
    sendMessage() {
      if (!this.inputMessage.trim()) return
      
      // 添加用户消息
      this.chatMessages.push({
        type: 'user',
        content: this.inputMessage,
        timestamp: Date.now()
      })
      
      const message = this.inputMessage
      this.inputMessage = ''
      this.scrollToBottom()
      
      // 显示AI思考状态
      this.isThinking = true
      this.scrollToBottom()
      
      // 模拟AI回复
      setTimeout(() => {
        this.isThinking = false
        
        // 检查是否是常见问题
        const matchedQuestion = this.commonQuestions.find(item => 
          message.includes(item.question.split('？')[0]) || 
          message.includes(item.question.split('？')[0].split('如何')[1])
        )
        
        if (matchedQuestion) {
          this.chatMessages.push({
            type: 'ai',
            content: matchedQuestion.answer,
            timestamp: Date.now()
          })
        } else {
          // 默认回复
          this.chatMessages.push({
            type: 'ai',
            content: '我正在学习中，暂时无法回答这个问题。您可以尝试换个方式提问，或者联系人工客服获得帮助。',
            timestamp: Date.now()
          })
        }
        
        this.scrollToBottom()
        this.saveChatHistory()
      }, 1500)
    },
    
    // 快速下单
    startOrder() {
      this.inputMessage = '帮我下单'
      this.sendMessage()
    },
    
    // 订单追踪
    trackOrder() {
      this.inputMessage = '查看我的订单'
      this.sendMessage()
    },
    
    // 常见问题
    askQuestion() {
      this.$refs.questionsPopup.open()
    },
    
    // 关闭常见问题弹窗
    closeQuestionsPopup() {
      this.$refs.questionsPopup.close()
    },
    
    // 选择问题
    selectQuestion(item) {
      this.inputMessage = item.question
      this.$refs.questionsPopup.close()
      this.sendMessage()
    },
    
    // 语音对话
    voiceChat() {
      this.$refs.voicePopup.open()
    },
    
    // 切换语音输入
    toggleVoiceInput() {
      this.$refs.voicePopup.open()
    },
    
    // 开始/停止录音
    toggleRecording() {
      this.isRecording = !this.isRecording
      
      if (this.isRecording) {
        // 开始录音
        uni.startRecord({
          success: () => {
            console.log('录音开始')
          },
          fail: (err) => {
            console.error('录音失败', err)
            uni.showToast({
              title: '录音失败',
              icon: 'none'
            })
            this.isRecording = false
          }
        })
      } else {
        // 停止录音
        uni.stopRecord({
          success: (res) => {
            console.log('录音结束', res)
            // 这里应该将录音转换为文字，然后发送消息
            this.inputMessage = '这是语音识别的文本内容'
            this.$refs.voicePopup.close()
            this.sendMessage()
          },
          fail: (err) => {
            console.error('录音结束失败', err)
            uni.showToast({
              title: '录音结束失败',
              icon: 'none'
            })
          }
        })
      }
    },
    
    // 取消录音
    cancelRecording() {
      this.isRecording = false
      uni.stopRecord()
      this.$refs.voicePopup.close()
    },
    
    // 显示设置
    showSettings() {
      uni.navigateTo({
        url: '/pages/user/ai/settings'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-assistant-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f8f8f8;
}

.nav-right {
  padding: 10rpx;
}

.welcome-section {
  display: flex;
  align-items: center;
  padding: 30rpx;
  background-color: #fff;
  border-bottom: 1rpx solid #f0f0f0;
  
  .ai-avatar {
    position: relative;
    margin-right: 20rpx;
    
    .avatar-img {
      width: 80rpx;
      height: 80rpx;
      border-radius: 50%;
    }
    
    .ai-status {
      position: absolute;
      bottom: 5rpx;
      right: 5rpx;
      width: 20rpx;
      height: 20rpx;
      border-radius: 50%;
      border: 2rpx solid #fff;
      
      &.online {
        background-color: #4cd964;
      }
    }
  }
  
  .welcome-text {
    flex: 1;
    
    .greeting {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
      margin-bottom: 10rpx;
    }
    
    .ai-intro {
      font-size: 26rpx;
      color: #666;
    }
  }
}

.quick-actions {
  display: flex;
  padding: 30rpx;
  background-color: #fff;
  border-bottom: 1rpx solid #f0f0f0;
  
  .action-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    
    .action-icon {
      width: 80rpx;
      height: 80rpx;
      border-radius: 50%;
      display: flex;
      justify-content: center;
      align-items: center;
      margin-bottom: 15rpx;
      
      &.order-icon {
        background-color: #007aff;
      }
      
      &.track-icon {
        background-color: #4cd964;
      }
      
      &.question-icon {
        background-color: #ff9900;
      }
      
      &.voice-icon {
        background-color: #ff3b30;
      }
    }
    
    .action-text {
      font-size: 24rpx;
      color: #333;
    }
  }
}

.chat-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-list {
  flex: 1;
  padding: 20rpx;
  
  .chat-item {
    display: flex;
    margin-bottom: 30rpx;
    
    &.user-message {
      justify-content: flex-end;
      
      .message-content {
        background-color: #007aff;
        color: #fff;
        margin-right: 20rpx;
        
        .message-time {
          color: rgba(255, 255, 255, 0.7);
        }
      }
    }
    
    &.ai-message {
      justify-content: flex-start;
      
      .message-content {
        background-color: #fff;
        color: #333;
        margin-left: 20rpx;
      }
    }
    
    .message-avatar {
      flex-shrink: 0;
      
      .avatar-img {
        width: 60rpx;
        height: 60rpx;
        border-radius: 50%;
      }
    }
    
    .message-content {
      max-width: 70%;
      padding: 20rpx;
      border-radius: 16rpx;
      
      .message-text {
        font-size: 28rpx;
        line-height: 1.5;
        margin-bottom: 10rpx;
      }
      
      .message-time {
        font-size: 22rpx;
        color: #999;
      }
    }
  }
  
  .thinking-dots {
    display: flex;
    align-items: center;
    padding: 20rpx 0;
    
    .dot {
      width: 10rpx;
      height: 10rpx;
      border-radius: 50%;
      background-color: #ccc;
      margin-right: 10rpx;
      animation: thinking 1.4s infinite ease-in-out both;
      
      &:nth-child(1) {
        animation-delay: -0.32s;
      }
      
      &:nth-child(2) {
        animation-delay: -0.16s;
      }
      
      &:nth-child(3) {
        animation-delay: 0;
      }
    }
  }
}

@keyframes thinking {
  0%, 80%, 100% {
    transform: scale(0);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.input-section {
  padding: 20rpx;
  background-color: #fff;
  border-top: 1rpx solid #f0f0f0;
  
  .input-wrapper {
    display: flex;
    align-items: center;
    background-color: #f5f5f5;
    border-radius: 40rpx;
    padding: 10rpx 20rpx;
    
    .message-input {
      flex: 1;
      height: 60rpx;
      font-size: 28rpx;
      padding: 0 20rpx;
      background-color: transparent;
      border: none;
    }
    
    .input-actions {
      display: flex;
      align-items: center;
      
      .action-btn {
        width: 60rpx;
        height: 60rpx;
        display: flex;
        justify-content: center;
        align-items: center;
        border-radius: 50%;
        margin-left: 10rpx;
        
        &.voice-btn {
          background-color: #f5f5f5;
        }
        
        &.send-btn {
          background-color: #e6f2ff;
        }
      }
    }
  }
}

// 弹窗样式
.questions-popup {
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
  
  .questions-list {
    padding: 20rpx 0;
    max-height: 60vh;
    overflow-y: auto;
    
    .question-item {
      display: flex;
      align-items: center;
      padding: 30rpx;
      border-bottom: 1rpx solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .question-icon {
        width: 60rpx;
        height: 60rpx;
        background-color: #f0f8ff;
        border-radius: 50%;
        display: flex;
        justify-content: center;
        align-items: center;
        margin-right: 20rpx;
      }
      
      .question-text {
        flex: 1;
        font-size: 28rpx;
        color: #333;
      }
    }
  }
}

.voice-popup {
  width: 600rpx;
  background-color: #fff;
  border-radius: 20rpx;
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .voice-title {
    font-size: 30rpx;
    color: #333;
    margin-bottom: 40rpx;
  }
  
  .voice-wave {
    display: flex;
    align-items: center;
    height: 100rpx;
    margin-bottom: 40rpx;
    
    .wave-item {
      width: 8rpx;
      height: 40rpx;
      background-color: #007aff;
      margin: 0 6rpx;
      border-radius: 4rpx;
      animation: wave 1.2s infinite ease-in-out both;
    }
  }
  
  @keyframes wave {
    0%, 40%, 100% {
      transform: scaleY(0.4);
    }
    20% {
      transform: scaleY(1);
    }
  }
  
  .voice-btn {
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    background-color: #007aff;
    display: flex;
    justify-content: center;
    align-items: center;
    margin-bottom: 30rpx;
    
    &.recording {
      background-color: #ff3b30;
      animation: pulse 1.5s infinite;
    }
  }
  
  @keyframes pulse {
    0% {
      box-shadow: 0 0 0 0 rgba(255, 59, 48, 0.7);
    }
    70% {
      box-shadow: 0 0 0 20rpx rgba(255, 59, 48, 0);
    }
    100% {
      box-shadow: 0 0 0 0 rgba(255, 59, 48, 0);
    }
  }
  
  .voice-cancel {
    font-size: 28rpx;
    color: #999;
  }
}
</style>