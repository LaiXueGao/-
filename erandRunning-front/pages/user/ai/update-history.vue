<template>
  <view class="update-history-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="更新历史"
    ></uni-nav-bar>
    
    <!-- 筛选标签 -->
    <view class="filter-tabs">
      <view
        class="tab-item"
        :class="{ active: currentTab === 'all' }"
        @click="switchTab('all')"
      >
        全部
      </view>
      <view
        class="tab-item"
        :class="{ active: currentTab === 'major' }"
        @click="switchTab('major')"
      >
        重大更新
      </view>
      <view
        class="tab-item"
        :class="{ active: currentTab === 'minor' }"
        @click="switchTab('minor')"
      >
        小版本更新
      </view>
      <view
        class="tab-item"
        :class="{ active: currentTab === 'patch' }"
        @click="switchTab('patch')"
      >
        修复补丁
      </view>
    </view>
    
    <!-- 更新列表 -->
    <view class="update-list">
      <view
        class="update-item"
        v-for="(item, index) in filteredUpdateList"
        :key="index"
        @click="viewUpdateDetail(item)"
      >
        <view class="update-header">
          <view class="update-version">
            <text class="version-text">v{{ item.version }}</text>
            <view class="version-tag" :class="item.type">{{ getVersionTypeText(item.type) }}</view>
          </view>
          <view class="update-date">{{ formatDate(item.date) }}</view>
        </view>
        <view class="update-title">{{ item.title }}</view>
        <view class="update-desc">{{ item.desc }}</view>
        <view class="update-features" v-if="item.features && item.features.length > 0">
          <view class="feature-item" v-for="(feature, idx) in item.features" :key="idx">
            <uni-icons type="checkmarkempty" size="14" color="#4cd964"></uni-icons>
            <text>{{ feature }}</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 加载更多 -->
    <view class="load-more" v-if="hasMore" @click="loadMore">
      <text>加载更多</text>
      <uni-icons type="right" size="14" color="#999"></uni-icons>
    </view>
    
    <!-- 没有更多数据 -->
    <view class="no-more" v-else>
      <text>没有更多更新记录了</text>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-if="filteredUpdateList.length === 0">
      <image src="/static/images/empty-update.png" mode="aspectFit" class="empty-img"></image>
      <text class="empty-text">暂无更新记录</text>
    </view>
    
    <!-- 更新详情弹窗 -->
    <uni-popup ref="updateDetailPopup" type="center">
      <view class="update-detail-popup">
        <view class="popup-header">
          <view class="popup-title">更新详情</view>
          <uni-icons type="close" size="20" @click="closeUpdateDetail"></uni-icons>
        </view>
        <view class="popup-content">
          <view class="detail-version">
            <text>v{{ currentUpdate.version }}</text>
            <view class="version-tag" :class="currentUpdate.type">{{ getVersionTypeText(currentUpdate.type) }}</view>
          </view>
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
      currentTab: 'all',
      updateList: [
        {
          version: '2.0.1',
          date: '2023-06-20',
          title: '优化语音识别准确率',
          desc: '提升了语音识别的准确性和稳定性',
          type: 'patch',
          features: ['优化语音识别算法', '修复语音播报异常', '新增语音风格选择'],
          content: '<h3>更新内容</h3><ul><li>优化语音识别算法，提高识别准确率</li><li>修复部分场景下语音播报异常的问题</li><li>新增语音风格选择功能</li><li>优化对话历史加载速度</li></ul>'
        },
        {
          version: '2.0.0',
          date: '2023-06-01',
          title: '重大版本更新',
          desc: '全新UI设计，更智能的对话体验',
          type: 'major',
          features: ['全新UI设计', '新增快捷指令功能', '优化对话逻辑', '新增个性化设置'],
          content: '<h3>更新内容</h3><ul><li>全新UI设计，界面更加美观</li><li>新增快捷指令功能</li><li>优化对话逻辑，提高理解能力</li><li>新增个性化设置</li><li>修复已知问题，提升稳定性</li></ul>'
        },
        {
          version: '1.9.5',
          date: '2023-05-15',
          title: '性能优化',
          desc: '提升响应速度，优化内存占用',
          type: 'minor',
          features: ['优化内存占用', '提升响应速度', '修复已知问题'],
          content: '<h3>更新内容</h3><ul><li>优化内存占用，提升运行效率</li><li>提高对话响应速度</li><li>修复部分机型兼容性问题</li></ul>'
        },
        {
          version: '1.9.0',
          date: '2023-05-01',
          title: '新增语音交互功能',
          desc: '支持语音输入和语音播报',
          type: 'major',
          features: ['新增语音输入', '新增语音播报', '优化语音识别'],
          content: '<h3>更新内容</h3><ul><li>新增语音输入功能，支持语音对话</li><li>新增语音播报功能，可自动播报回复内容</li><li>优化语音识别算法，提高识别准确率</li><li>新增语音设置选项</li></ul>'
        },
        {
          version: '1.8.2',
          date: '2023-04-15',
          title: '修复已知问题',
          desc: '修复部分机型兼容性问题',
          type: 'patch',
          features: ['修复兼容性问题', '优化稳定性'],
          content: '<h3>更新内容</h3><ul><li>修复部分机型语音输入异常的问题</li><li>优化内存占用，提升运行效率</li><li>修复对话历史加载异常的问题</li></ul>'
        },
        {
          version: '1.8.0',
          date: '2023-04-01',
          title: '新增个性化设置',
          desc: '支持自定义AI助手名称和形象',
          type: 'minor',
          features: ['自定义AI助手名称', '自定义AI助手形象', '个性化回复风格'],
          content: '<h3>更新内容</h3><ul><li>新增自定义AI助手名称功能</li><li>新增自定义AI助手形象功能</li><li>新增个性化回复风格设置</li><li>优化设置界面交互</li></ul>'
        },
        {
          version: '1.7.0',
          date: '2023-03-15',
          title: '新增快捷指令功能',
          desc: '支持自定义快捷指令，提高使用效率',
          type: 'major',
          features: ['新增快捷指令', '指令管理', '预设指令'],
          content: '<h3>更新内容</h3><ul><li>新增快捷指令功能，可自定义常用指令</li><li>新增指令管理界面，可添加、编辑、删除指令</li><li>新增预设指令，覆盖常用场景</li><li>优化指令触发机制</li></ul>'
        },
        {
          version: '1.6.1',
          date: '2023-03-01',
          title: '修复已知问题',
          desc: '修复部分场景下对话异常的问题',
          type: 'patch',
          features: ['修复对话异常', '优化稳定性'],
          content: '<h3>更新内容</h3><ul><li>修复部分场景下对话异常的问题</li><li>优化对话历史加载逻辑</li><li>提高应用稳定性</li></ul>'
        },
        {
          version: '1.6.0',
          date: '2023-02-15',
          title: '优化对话体验',
          desc: '提升对话理解能力，优化回复质量',
          type: 'minor',
          features: ['优化对话理解', '提升回复质量', '优化交互体验'],
          content: '<h3>更新内容</h3><ul><li>优化对话理解能力，提高回复准确性</li><li>提升回复质量，更加贴近用户需求</li><li>优化交互体验，提高使用便捷性</li><li>新增对话建议功能</li></ul>'
        },
        {
          version: '1.5.0',
          date: '2023-02-01',
          title: '新增对话历史功能',
          desc: '支持查看历史对话记录',
          type: 'major',
          features: ['新增对话历史', '历史搜索', '历史管理'],
          content: '<h3>更新内容</h3><ul><li>新增对话历史功能，可查看历史对话记录</li><li>新增历史搜索功能，可快速查找历史对话</li><li>新增历史管理功能，可删除历史对话</li><li>优化历史记录加载速度</li></ul>'
        }
      ],
      currentUpdate: {},
      hasMore: false
    }
  },
  computed: {
    // 根据当前标签筛选更新列表
    filteredUpdateList() {
      if (this.currentTab === 'all') {
        return this.updateList
      }
      return this.updateList.filter(item => item.type === this.currentTab)
    }
  },
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 切换标签
    switchTab(tab) {
      this.currentTab = tab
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
    
    // 加载更多
    loadMore() {
      // 实际项目中应该调用API加载更多数据
      uni.showToast({
        title: '已加载全部数据',
        icon: 'none'
      })
    },
    
    // 获取版本类型文本
    getVersionTypeText(type) {
      const typeMap = {
        major: '重大更新',
        minor: '小版本更新',
        patch: '修复补丁'
      }
      return typeMap[type] || ''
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
.update-history-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 40rpx;
}

// 筛选标签
.filter-tabs {
  display: flex;
  background-color: #fff;
  padding: 20rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
  
  .tab-item {
    flex: 1;
    text-align: center;
    font-size: 28rpx;
    color: #666;
    padding: 15rpx 0;
    position: relative;
    
    &.active {
      color: #007aff;
      font-weight: bold;
      
      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 50%;
        transform: translateX(-50%);
        width: 40rpx;
        height: 4rpx;
        background-color: #007aff;
        border-radius: 2rpx;
      }
    }
  }
}

// 更新列表
.update-list {
  padding: 0 30rpx;
  
  .update-item {
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    margin-top: 20rpx;
    
    .update-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15rpx;
      
      .update-version {
        display: flex;
        align-items: center;
        
        .version-text {
          font-size: 32rpx;
          font-weight: bold;
          color: #007aff;
          margin-right: 15rpx;
        }
        
        .version-tag {
          padding: 4rpx 12rpx;
          border-radius: 20rpx;
          font-size: 22rpx;
          
          &.major {
            background-color: #fff2e8;
            color: #ff9500;
          }
          
          &.minor {
            background-color: #e8f4fd;
            color: #007aff;
          }
          
          &.patch {
            background-color: #e8f5e8;
            color: #34c759;
          }
        }
      }
      
      .update-date {
        font-size: 24rpx;
        color: #999;
      }
    }
    
    .update-title {
      font-size: 30rpx;
      color: #333;
      font-weight: bold;
      margin-bottom: 10rpx;
    }
    
    .update-desc {
      font-size: 26rpx;
      color: #666;
      line-height: 1.5;
      margin-bottom: 15rpx;
    }
    
    .update-features {
      .feature-item {
        display: flex;
        align-items: center;
        font-size: 24rpx;
        color: #666;
        margin-bottom: 8rpx;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        text {
          margin-left: 8rpx;
        }
      }
    }
  }
}

// 加载更多
.load-more {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 30rpx 0;
  font-size: 28rpx;
  color: #999;
}

// 没有更多数据
.no-more {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 30rpx 0;
  font-size: 26rpx;
  color: #ccc;
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 200rpx;
  
  .empty-img {
    width: 200rpx;
    height: 200rpx;
    margin-bottom: 30rpx;
  }
  
  .empty-text {
    font-size: 28rpx;
    color: #999;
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
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 10rpx;
      
      text {
        font-size: 36rpx;
        font-weight: bold;
        color: #007aff;
        margin-right: 15rpx;
      }
      
      .version-tag {
        padding: 4rpx 12rpx;
        border-radius: 20rpx;
        font-size: 22rpx;
        
        &.major {
          background-color: #fff2e8;
          color: #ff9500;
        }
        
        &.minor {
          background-color: #e8f4fd;
          color: #007aff;
        }
        
        &.patch {
          background-color: #e8f5e8;
          color: #34c759;
        }
      }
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