<template>
  <view class="help-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="使用帮助"
    ></uni-nav-bar>
    
    <!-- 搜索框 -->
    <view class="search-section">
      <view class="search-box">
        <uni-icons type="search" size="18" color="#999"></uni-icons>
        <input
          class="search-input"
          type="text"
          v-model="searchKeyword"
          placeholder="搜索帮助内容"
          @input="onSearchInput"
        />
      </view>
    </view>
    
    <!-- 帮助分类 -->
    <view class="category-section">
      <scroll-view class="category-scroll" scroll-x>
        <view class="category-list">
          <view
            class="category-item"
            v-for="(category, index) in categories"
            :key="index"
            :class="{ active: currentCategory === index }"
            @click="switchCategory(index)"
          >
            {{ category.name }}
          </view>
        </view>
      </scroll-view>
    </view>
    
    <!-- 帮助内容列表 -->
    <view class="help-list">
      <view
        class="help-item"
        v-for="(item, index) in filteredHelpList"
        :key="index"
        @click="viewHelpDetail(item)"
      >
        <view class="help-icon">
          <uni-icons :type="item.icon" size="24" color="#007aff"></uni-icons>
        </view>
        <view class="help-content">
          <view class="help-title">{{ item.title }}</view>
          <view class="help-desc">{{ item.desc }}</view>
        </view>
        <view class="help-arrow">
          <uni-icons type="right" size="16" color="#999"></uni-icons>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-if="filteredHelpList.length === 0">
      <image src="/static/images/empty-help.png" mode="aspectFit" class="empty-img"></image>
      <view class="empty-text">没有找到相关帮助</view>
      <view class="empty-desc">请尝试其他关键词或分类</view>
    </view>
    
    <!-- 帮助详情弹窗 -->
    <uni-popup ref="detailPopup" type="center">
      <view class="detail-popup">
        <view class="popup-header">
          <view class="popup-title">{{ currentHelp.title }}</view>
          <uni-icons type="close" size="20" @click="closeDetailPopup"></uni-icons>
        </view>
        <view class="popup-content">
          <view class="help-detail-content">
            <rich-text :nodes="currentHelp.content"></rich-text>
          </view>
          
          <!-- 相关帮助 -->
          <view class="related-help" v-if="relatedHelpList.length > 0">
            <view class="related-title">相关帮助</view>
            <view class="related-list">
              <view
                class="related-item"
                v-for="(item, index) in relatedHelpList"
                :key="index"
                @click="viewRelatedHelp(item)"
              >
                <view class="related-dot"></view>
                <view class="related-text">{{ item.title }}</view>
              </view>
            </view>
          </view>
          
          <!-- 帮助评价 -->
          <view class="help-feedback">
            <view class="feedback-title">这个帮助对您有用吗？</view>
            <view class="feedback-buttons">
              <button class="feedback-btn" @click="submitFeedback('useful')">
                <uni-icons type="hand-thumbsup" size="16" color="#007aff"></uni-icons>
                <text>有用</text>
              </button>
              <button class="feedback-btn" @click="submitFeedback('useless')">
                <uni-icons type="hand-thumbsdown" size="16" color="#999"></uni-icons>
                <text>没用</text>
              </button>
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
      searchKeyword: '',
      currentCategory: 0,
      categories: [
        { name: '全部', value: 'all' },
        { name: '基础功能', value: 'basic' },
        { name: '语音交互', value: 'voice' },
        { name: '快捷指令', value: 'commands' },
        { name: '个性化设置', value: 'settings' },
        { name: '常见问题', value: 'faq' }
      ],
      helpList: [
        {
          id: 1,
          category: 'basic',
          title: '如何开始使用AI助手',
          desc: '了解AI助手的基本使用方法',
          icon: 'help',
          content: '<h3>如何开始使用AI助手</h3><p>AI助手是您的智能伙伴，可以帮助您完成各种任务。以下是开始使用AI助手的简单步骤：</p><ol><li>在首页点击"AI助手"按钮进入对话界面</li><li>在输入框中输入您的问题或需求</li><li>点击发送按钮或使用语音输入</li><li>AI助手会根据您的需求提供相应的帮助</li></ol><p>您也可以使用快捷指令，让AI助手更快理解您的需求。</p>',
          tags: ['入门', '基础', '新手']
        },
        {
          id: 2,
          category: 'basic',
          title: 'AI助手能做什么',
          desc: '了解AI助手的功能和用途',
          icon: 'list',
          content: '<h3>AI助手能做什么</h3><p>AI助手是您的全能助手，可以为您提供以下服务：</p><ul><li><strong>订单管理</strong>：查询订单状态、创建新订单、修改订单信息</li><li><strong>地址管理</strong>：添加、编辑、删除收货地址</li><li><strong>余额查询</strong>：查询账户余额、充值记录</li><li><strong>投诉建议</strong>：提交投诉、建议和反馈</li><li><strong>智能推荐</strong>：根据您的习惯推荐服务</li><li><strong>智能提醒</strong>：提醒重要事项和活动</li></ul>',
          tags: ['功能', '用途', '能力']
        },
        {
          id: 3,
          category: 'voice',
          title: '如何使用语音交互',
          desc: '学习语音输入和语音播报功能',
          icon: 'mic',
          content: '<h3>如何使用语音交互</h3><p>AI助手支持语音交互，让您无需打字也能与助手对话：</p><h4>语音输入</h4><ol><li>在对话界面点击麦克风图标</li><li>按住麦克风按钮说话</li><li>松开按钮，语音将自动转换为文字</li><li>AI助手会根据您的语音内容进行回复</li></ol><h4>语音播报</h4><p>您可以在设置中开启"语音播报"功能，AI助手回复时会自动播放语音。</p><p>注意：语音功能需要授权麦克风权限。</p>',
          tags: ['语音', '输入', '播报']
        },
        {
          id: 4,
          category: 'voice',
          title: '语音识别不准确怎么办',
          desc: '解决语音识别问题的方法',
          icon: 'gear',
          content: '<h3>语音识别不准确怎么办</h3><p>如果遇到语音识别不准确的问题，可以尝试以下方法：</p><ul><li><strong>环境安静</strong>：在相对安静的环境中使用语音功能</li><li><strong>语速适中</strong>：保持适中的语速，不要过快或过慢</li><li><strong>发音清晰</strong>：尽量发音清晰，避免含糊不清</li><li><strong>靠近麦克风</strong>：保持手机与嘴巴适当距离</li><li><strong>使用普通话</strong>：尽量使用标准普通话</li></ul><p>如果问题仍然存在，您也可以使用文字输入代替语音输入。</p>',
          tags: ['语音识别', '问题', '解决']
        },
        {
          id: 5,
          category: 'commands',
          title: '如何创建快捷指令',
          desc: '学习创建和使用自定义快捷指令',
          icon: 'plus',
          content: '<h3>如何创建快捷指令</h3><p>快捷指令可以让AI助手更快理解您的需求，以下是创建步骤：</p><ol><li>进入AI助手设置页面</li><li>点击"管理快捷指令"</li><li>点击右上角的"+"按钮</li><li>填写指令名称、描述、触发词和内容</li><li>选择指令类型</li><li>保存指令</li></ol><h4>使用快捷指令</h4><p>创建后，您可以直接输入触发词或点击快捷指令按钮，AI助手会自动执行相应内容。</p>',
          tags: ['快捷指令', '创建', '自定义']
        },
        {
          id: 6,
          category: 'commands',
          title: '常用快捷指令示例',
          desc: '查看一些实用的快捷指令示例',
          icon: 'list',
          content: '<h3>常用快捷指令示例</h3><p>以下是一些实用的快捷指令示例，您可以直接使用或参考创建自己的指令：</p><ul><li><strong>查订单</strong>：触发词"查订单"，内容"帮我查询最近的订单状态"</li><li><strong>快速下单</strong>：触发词"快速下单"，内容"帮我创建一个新的配送订单"</li><li><strong>余额查询</strong>：触发词"余额查询"，内容"帮我查询账户余额"</li><li><strong>地址管理</strong>：触发词"地址管理"，内容"我要管理收货地址"</li><li><strong>投诉建议</strong>：触发词"投诉建议"，内容"我要提交投诉或建议"</li></ul>',
          tags: ['快捷指令', '示例', '实用']
        },
        {
          id: 7,
          category: 'settings',
          title: '如何个性化AI助手',
          desc: '了解如何自定义AI助手的设置',
          icon: 'gear',
          content: '<h3>如何个性化AI助手</h3><p>您可以通过以下方式个性化AI助手：</p><ul><li><strong>修改助手名称</strong>：在设置中修改AI助手的名称</li><li><strong>更换助手形象</strong>：上传自定义头像作为助手形象</li><li><strong>选择语音风格</strong>：选择喜欢的语音风格（温柔、活力、专业、可爱）</li><li><strong>调整回复风格</strong>：选择AI回复的语气和风格（友好、专业、幽默、简洁）</li><li><strong>开启智能服务</strong>：开启智能推荐、智能提醒等功能</li></ul>',
          tags: ['个性化', '设置', '自定义']
        },
        {
          id: 8,
          category: 'settings',
          title: '如何管理对话历史',
          desc: '学习如何查看和清理对话记录',
          icon: 'list',
          content: '<h3>如何管理对话历史</h3><p>AI助手可以保存您的对话历史，方便您查看和回顾：</p><h4>查看对话历史</h4><ol><li>进入AI助手设置页面</li><li>确保"保存对话历史"开关已开启</li><li>返回对话界面，向上滑动可以查看历史对话</li></ol><h4>清空对话历史</h4><ol><li>进入AI助手设置页面</li><li>点击"清空对话历史"</li><li>确认清空操作</li></ol><p>注意：清空对话历史后，所有对话记录将被永久删除，无法恢复。</p>',
          tags: ['对话历史', '管理', '清理']
        },
        {
          id: 9,
          category: 'faq',
          title: 'AI助手回答不准确怎么办',
          desc: '解决AI助手回答问题的方法',
          icon: 'help',
          content: '<h3>AI助手回答不准确怎么办</h3><p>如果AI助手的回答不准确，您可以尝试以下方法：</p><ul><li><strong>重新表述问题</strong>：尝试用不同的方式表达您的问题</li><li><strong>提供更多上下文</strong>：给AI助手更多背景信息</li><li><strong>使用快捷指令</strong>：使用预设的快捷指令获得更准确的回答</li><li><strong>反馈问题</strong>：通过意见反馈功能报告问题</li></ul><p>AI助手在不断学习和改进，您的反馈对我们非常重要。</p>',
          tags: ['回答不准确', '问题', '解决']
        },
        {
          id: 10,
          category: 'faq',
          title: 'AI助手无法连接怎么办',
          desc: '解决网络连接问题的方法',
          icon: 'gear',
          content: '<h3>AI助手无法连接怎么办</h3><p>如果遇到AI助手无法连接的问题，可以尝试以下方法：</p><ul><li><strong>检查网络连接</strong>：确保您的设备已连接到互联网</li><li><strong>切换网络</strong>：尝试切换WiFi或移动数据网络</li><li><strong>重启应用</strong>：完全关闭应用后重新打开</li><li><strong>更新应用</strong>：确保您的应用是最新版本</li><li><strong>清除缓存</strong>：在设置中清除应用缓存</li></ul><p>如果问题仍然存在，请联系客服获取帮助。</p>',
          tags: ['连接问题', '网络', '解决']
        }
      ],
      currentHelp: {},
      relatedHelpList: []
    }
  },
  computed: {
    // 过滤后的帮助列表
    filteredHelpList() {
      let result = this.helpList
      
      // 按分类过滤
      if (this.currentCategory > 0) {
        const category = this.categories[this.currentCategory].value
        result = result.filter(item => item.category === category)
      }
      
      // 按关键词搜索
      if (this.searchKeyword.trim()) {
        const keyword = this.searchKeyword.trim().toLowerCase()
        result = result.filter(item => {
          return item.title.toLowerCase().includes(keyword) ||
                 item.desc.toLowerCase().includes(keyword) ||
                 (item.tags && item.tags.some(tag => tag.toLowerCase().includes(keyword)))
        })
      }
      
      return result
    }
  },
  onLoad() {
    this.loadHelpData()
  },
  methods: {
    // 加载帮助数据
    loadHelpData() {
      // 实际项目中应该从服务器加载帮助数据
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 搜索输入
    onSearchInput() {
      // 搜索逻辑已在计算属性中处理
    },
    
    // 切换分类
    switchCategory(index) {
      this.currentCategory = index
    },
    
    // 查看帮助详情
    viewHelpDetail(item) {
      this.currentHelp = item
      this.findRelatedHelp(item)
      this.$refs.detailPopup.open()
    },
    
    // 查找相关帮助
    findRelatedHelp(currentItem) {
      // 根据标签和分类查找相关帮助
      this.relatedHelpList = this.helpList.filter(item => {
        if (item.id === currentItem.id) return false
        
        // 如果有相同标签
        if (currentItem.tags && item.tags) {
          const hasCommonTag = currentItem.tags.some(tag => item.tags.includes(tag))
          if (hasCommonTag) return true
        }
        
        // 如果是相同分类
        if (item.category === currentItem.category) return true
        
        return false
      }).slice(0, 3) // 最多显示3个相关帮助
    },
    
    // 查看相关帮助
    viewRelatedHelp(item) {
      this.currentHelp = item
      this.findRelatedHelp(item)
    },
    
    // 关闭详情弹窗
    closeDetailPopup() {
      this.$refs.detailPopup.close()
    },
    
    // 提交反馈
    submitFeedback(type) {
      // 实际项目中应该提交反馈到服务器
      uni.showToast({
        title: type === 'useful' ? '感谢您的反馈' : '我们会改进',
        icon: 'success'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.help-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 40rpx;
}

.search-section {
  padding: 20rpx 30rpx;
  background-color: #fff;
  
  .search-box {
    display: flex;
    align-items: center;
    height: 70rpx;
    padding: 0 30rpx;
    background-color: #f5f5f5;
    border-radius: 35rpx;
    
    .search-input {
      flex: 1;
      height: 100%;
      margin-left: 15rpx;
      font-size: 28rpx;
      color: #333;
    }
  }
}

.category-section {
  background-color: #fff;
  padding: 20rpx 0;
  margin-bottom: 20rpx;
  
  .category-scroll {
    white-space: nowrap;
  }
  
  .category-list {
    display: flex;
    padding: 0 30rpx;
    
    .category-item {
      flex-shrink: 0;
      padding: 15rpx 30rpx;
      margin-right: 20rpx;
      font-size: 28rpx;
      color: #666;
      background-color: #f5f5f5;
      border-radius: 30rpx;
      
      &.active {
        background-color: #007aff;
        color: #fff;
      }
    }
  }
}

.help-list {
  padding: 0 30rpx;
  
  .help-item {
    display: flex;
    align-items: center;
    padding: 30rpx;
    background-color: #fff;
    border-radius: 16rpx;
    margin-bottom: 20rpx;
    
    .help-icon {
      width: 70rpx;
      height: 70rpx;
      background-color: #f0f8ff;
      border-radius: 50%;
      display: flex;
      justify-content: center;
      align-items: center;
      margin-right: 20rpx;
    }
    
    .help-content {
      flex: 1;
      
      .help-title {
        font-size: 30rpx;
        color: #333;
        font-weight: bold;
        margin-bottom: 10rpx;
      }
      
      .help-desc {
        font-size: 26rpx;
        color: #999;
      }
    }
    
    .help-arrow {
      width: 40rpx;
      height: 40rpx;
      display: flex;
      justify-content: center;
      align-items: center;
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 30rpx;
  
  .empty-img {
    width: 200rpx;
    height: 200rpx;
    margin-bottom: 30rpx;
  }
  
  .empty-text {
    font-size: 32rpx;
    color: #999;
    margin-bottom: 15rpx;
  }
  
  .empty-desc {
    font-size: 26rpx;
    color: #ccc;
  }
}

// 详情弹窗样式
.detail-popup {
  width: 700rpx;
  max-height: 80vh;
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
    max-height: 60vh;
    overflow-y: auto;
    
    .help-detail-content {
      margin-bottom: 40rpx;
      font-size: 28rpx;
      color: #333;
      line-height: 1.6;
    }
    
    .related-help {
      margin-bottom: 40rpx;
      
      .related-title {
        font-size: 30rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 20rpx;
      }
      
      .related-list {
        .related-item {
          display: flex;
          align-items: center;
          padding: 15rpx 0;
          
          .related-dot {
            width: 10rpx;
            height: 10rpx;
            background-color: #007aff;
            border-radius: 50%;
            margin-right: 15rpx;
          }
          
          .related-text {
            font-size: 28rpx;
            color: #007aff;
          }
        }
      }
    }
    
    .help-feedback {
      .feedback-title {
        font-size: 30rpx;
        color: #333;
        margin-bottom: 20rpx;
        text-align: center;
      }
      
      .feedback-buttons {
        display: flex;
        justify-content: center;
        
        .feedback-btn {
          display: flex;
          align-items: center;
          justify-content: center;
          width: 200rpx;
          height: 70rpx;
          margin: 0 20rpx;
          background-color: #f5f5f5;
          border-radius: 35rpx;
          font-size: 26rpx;
          color: #666;
          border: none;
          
          text {
            margin-left: 10rpx;
          }
        }
      }
    }
  }
}
</style>