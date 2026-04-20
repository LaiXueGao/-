<template>
  <view class="achievement-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      background-color="#007aff"
      color="#fff"
      title="成就勋章"
    />
    
    <!-- 成就统计卡片 -->
    <view class="stats-card">
      <view class="stats-item">
        <view class="stats-value">{{ achievementStats.total }}</view>
        <view class="stats-label">获得勋章</view>
      </view>
      <view class="stats-item">
        <view class="stats-value">{{ achievementStats.points }}</view>
        <view class="stats-label">成就积分</view>
      </view>
      <view class="stats-item">
        <view class="stats-value">{{ achievementStats.level }}</view>
        <view class="stats-label">当前等级</view>
      </view>
    </view>
    
    <!-- 成就分类标签 -->
    <view class="category-tabs">
      <view 
        class="tab-item" 
        v-for="(category, index) in categories" 
        :key="index"
        :class="{ active: currentCategory === category.id }"
        @click="switchCategory(category.id)"
      >
        <image class="tab-icon" :src="category.icon" mode="aspectFit"></image>
        <text class="tab-text">{{ category.name }}</text>
        <view class="tab-badge" v-if="category.count > 0">{{ category.count }}</view>
      </view>
    </view>
    
    <!-- 成就列表 -->
    <view class="achievement-list">
      <view 
        class="achievement-item" 
        v-for="(achievement, index) in filteredAchievements" 
        :key="index"
        @click="viewAchievementDetail(achievement)"
      >
        <view class="achievement-icon">
          <image 
            :src="achievement.icon" 
            mode="aspectFit"
            :class="{ locked: !achievement.unlocked }"
          ></image>
          <view class="achievement-level" v-if="achievement.level">
            {{ achievement.level }}
          </view>
        </view>
        
        <view class="achievement-info">
          <view class="achievement-name">{{ achievement.name }}</view>
          <view class="achievement-desc">{{ achievement.description }}</view>
          <view class="achievement-progress" v-if="!achievement.unlocked">
            <view class="progress-bar">
              <view 
                class="progress-fill" 
                :style="{ width: (achievement.progress / achievement.target * 100) + '%' }"
              ></view>
            </view>
            <view class="progress-text">
              {{ achievement.progress }}/{{ achievement.target }}
            </view>
          </view>
          <view class="achievement-time" v-else>
            获得时间：{{ achievement.unlockTime }}
          </view>
        </view>
        
        <view class="achievement-reward">
          <view class="reward-points">+{{ achievement.points }}</view>
          <view class="reward-label">积分</view>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-if="filteredAchievements.length === 0">
      <image class="empty-icon" src="/static/images/empty/achievement.png" mode="aspectFit"></image>
      <view class="empty-text">暂无相关成就</view>
    </view>
    
    <!-- 成就详情弹窗 -->
    <uni-popup ref="achievementPopup" type="bottom">
      <view class="achievement-popup" v-if="selectedAchievement">
        <view class="popup-header">
          <view class="popup-title">成就详情</view>
          <view class="popup-close" @click="closeAchievementDetail">
            <uni-icons type="closeempty" size="24" color="#666"></uni-icons>
          </view>
        </view>
        
        <view class="popup-content">
          <view class="detail-icon">
            <image :src="selectedAchievement.icon" mode="aspectFit"></image>
            <view class="detail-level" v-if="selectedAchievement.level">
              {{ selectedAchievement.level }}
            </view>
          </view>
          
          <view class="detail-info">
            <view class="detail-name">{{ selectedAchievement.name }}</view>
            <view class="detail-desc">{{ selectedAchievement.description }}</view>
            
            <view class="detail-status" :class="{ unlocked: selectedAchievement.unlocked }">
              {{ selectedAchievement.unlocked ? '已获得' : '未获得' }}
            </view>
            
            <view class="detail-time" v-if="selectedAchievement.unlocked">
              获得时间：{{ selectedAchievement.unlockTime }}
            </view>
            
            <view class="detail-progress" v-if="!selectedAchievement.unlocked">
              <view class="progress-title">完成进度</view>
              <view class="progress-bar">
                <view 
                  class="progress-fill" 
                  :style="{ width: (selectedAchievement.progress / selectedAchievement.target * 100) + '%' }"
                ></view>
              </view>
              <view class="progress-text">
                {{ selectedAchievement.progress }}/{{ selectedAchievement.target }}
              </view>
            </view>
            
            <view class="detail-reward">
              <view class="reward-title">奖励</view>
              <view class="reward-item">
                <text class="reward-value">+{{ selectedAchievement.points }}</text>
                <text class="reward-label">成就积分</text>
              </view>
            </view>
            
            <view class="detail-tips" v-if="selectedAchievement.tips">
              <view class="tips-title">获得技巧</view>
              <view class="tips-content">{{ selectedAchievement.tips }}</view>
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
      achievementStats: {
        total: 15,
        points: 1280,
        level: '金牌配送员'
      },
      categories: [
        { id: 'all', name: '全部', icon: '/static/icons/achievement/all.png', count: 0 },
        { id: 'order', name: '订单', icon: '/static/icons/achievement/order.png', count: 5 },
        { id: 'time', name: '时间', icon: '/static/icons/achievement/time.png', count: 3 },
        { id: 'quality', name: '质量', icon: '/static/icons/achievement/quality.png', count: 4 },
        { id: 'special', name: '特殊', icon: '/static/icons/achievement/special.png', count: 3 }
      ],
      currentCategory: 'all',
      achievements: [
        {
          id: 1,
          name: '新手配送员',
          description: '完成第一个订单',
          icon: '/static/icons/achievement/newbie.png',
          category: 'order',
          unlocked: true,
          unlockTime: '2023-10-15 14:30',
          points: 10,
          progress: 1,
          target: 1
        },
        {
          id: 2,
          name: '勤劳的小蜜蜂',
          description: '单日完成10个订单',
          icon: '/static/icons/achievement/bee.png',
          category: 'order',
          unlocked: true,
          unlockTime: '2023-11-05 18:45',
          points: 50,
          progress: 12,
          target: 10
        },
        {
          id: 3,
          name: '订单达人',
          description: '累计完成100个订单',
          icon: '/static/icons/achievement/master.png',
          category: 'order',
          unlocked: true,
          unlockTime: '2023-11-10 20:15',
          points: 100,
          progress: 125,
          target: 100
        },
        {
          id: 4,
          name: '订单王者',
          description: '累计完成1000个订单',
          icon: '/static/icons/achievement/king.png',
          category: 'order',
          unlocked: false,
          points: 500,
          progress: 125,
          target: 1000
        },
        {
          id: 5,
          name: '早起鸟儿',
          description: '早上6点前开始工作',
          icon: '/static/icons/achievement/early-bird.png',
          category: 'time',
          unlocked: true,
          unlockTime: '2023-11-01 06:00',
          points: 30,
          progress: 1,
          target: 1
        },
        {
          id: 6,
          name: '夜猫子',
          description: '晚上10点后仍在工作',
          icon: '/static/icons/achievement/night-owl.png',
          category: 'time',
          unlocked: true,
          unlockTime: '2023-11-08 22:30',
          points: 30,
          progress: 1,
          target: 1
        },
        {
          id: 7,
          name: '全勤达人',
          description: '连续30天上线工作',
          icon: '/static/icons/achievement/full-attendance.png',
          category: 'time',
          unlocked: false,
          points: 200,
          progress: 18,
          target: 30
        },
        {
          id: 8,
          name: '五星好评',
          description: '获得10个五星好评',
          icon: '/static/icons/achievement/five-star.png',
          category: 'quality',
          unlocked: true,
          unlockTime: '2023-11-12 15:20',
          points: 80,
          progress: 12,
          target: 10
        },
        {
          id: 9,
          name: '准时达人',
          description: '连续50次准时送达',
          icon: '/static/icons/achievement/on-time.png',
          category: 'quality',
          unlocked: true,
          unlockTime: '2023-11-05 11:40',
          points: 100,
          progress: 52,
          target: 50
        },
        {
          id: 10,
          name: '无差评配送员',
          description: '连续100个订单无差评',
          icon: '/static/icons/achievement/no-bad-review.png',
          category: 'quality',
          unlocked: false,
          points: 300,
          progress: 78,
          target: 100
        },
        {
          id: 11,
          name: '雨中骑士',
          description: '雨天完成5个订单',
          icon: '/static/icons/achievement/rain-rider.png',
          category: 'special',
          unlocked: true,
          unlockTime: '2023-10-28 16:25',
          points: 60,
          progress: 5,
          target: 5
        },
        {
          id: 12,
          name: '周末战士',
          description: '周末单日完成15个订单',
          icon: '/static/icons/achievement/weekend-warrior.png',
          category: 'special',
          unlocked: false,
          points: 80,
          progress: 12,
          target: 15
        },
        {
          id: 13,
          name: '节日达人',
          description: '节假日完成20个订单',
          icon: '/static/icons/achievement/holiday-master.png',
          category: 'special',
          unlocked: false,
          points: 120,
          progress: 0,
          target: 20
        }
      ],
      selectedAchievement: null
    }
  },
  computed: {
    // 根据当前分类筛选成就
    filteredAchievements() {
      if (this.currentCategory === 'all') {
        return this.achievements
      }
      return this.achievements.filter(item => item.category === this.currentCategory)
    }
  },
  onLoad() {
    this.loadAchievementData()
  },
  methods: {
    // 加载成就数据
    loadAchievementData() {
      // 实际项目中应该调用API获取成就数据
      // 这里使用模拟数据
      
      // 更新分类计数
      this.updateCategoryCount()
    },
    
    // 更新分类计数
    updateCategoryCount() {
      this.categories.forEach(category => {
        if (category.id === 'all') {
          category.count = 0
        } else {
          category.count = this.achievements.filter(item => 
            item.category === category.id && !item.unlocked
          ).length
        }
      })
    },
    
    // 切换分类
    switchCategory(categoryId) {
      this.currentCategory = categoryId
    },
    
    // 查看成就详情
    viewAchievementDetail(achievement) {
      this.selectedAchievement = achievement
      this.$refs.achievementPopup.open()
    },
    
    // 关闭成就详情
    closeAchievementDetail() {
      this.$refs.achievementPopup.close()
    }
  }
}
</script>

<style lang="scss" scoped>
.achievement-container {
  min-height: 100vh;
  background-color: #f8f8f8;
}

// 成就统计卡片
.stats-card {
  margin: 20rpx;
  padding: 30rpx;
  background: linear-gradient(135deg, #007aff, #5ac8fa);
  border-radius: 16rpx;
  display: flex;
  justify-content: space-around;
  color: #fff;
  
  .stats-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    
    .stats-value {
      font-size: 40rpx;
      font-weight: bold;
      margin-bottom: 10rpx;
    }
    
    .stats-label {
      font-size: 24rpx;
      opacity: 0.9;
    }
  }
}

// 成就分类标签
.category-tabs {
  display: flex;
  padding: 20rpx;
  background-color: #fff;
  overflow-x: auto;
  white-space: nowrap;
  
  .tab-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-right: 40rpx;
    position: relative;
    
    &:last-child {
      margin-right: 0;
    }
    
    .tab-icon {
      width: 60rpx;
      height: 60rpx;
      margin-bottom: 10rpx;
    }
    
    .tab-text {
      font-size: 24rpx;
      color: #666;
    }
    
    .tab-badge {
      position: absolute;
      top: -5rpx;
      right: -5rpx;
      min-width: 32rpx;
      height: 32rpx;
      background-color: #ff3b30;
      color: #fff;
      border-radius: 16rpx;
      display: flex;
      justify-content: center;
      align-items: center;
      font-size: 20rpx;
      padding: 0 8rpx;
    }
    
    &.active {
      .tab-text {
        color: #007aff;
        font-weight: bold;
      }
    }
  }
}

// 成就列表
.achievement-list {
  padding: 20rpx;
  
  .achievement-item {
    display: flex;
    align-items: center;
    padding: 30rpx;
    margin-bottom: 20rpx;
    background-color: #fff;
    border-radius: 16rpx;
    
    .achievement-icon {
      position: relative;
      margin-right: 20rpx;
      
      image {
        width: 100rpx;
        height: 100rpx;
        
        &.locked {
          opacity: 0.5;
          filter: grayscale(100%);
        }
      }
      
      .achievement-level {
        position: absolute;
        bottom: -5rpx;
        right: -5rpx;
        background-color: #ff9500;
        color: #fff;
        font-size: 20rpx;
        padding: 4rpx 8rpx;
        border-radius: 10rpx;
      }
    }
    
    .achievement-info {
      flex: 1;
      
      .achievement-name {
        font-size: 30rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 8rpx;
      }
      
      .achievement-desc {
        font-size: 26rpx;
        color: #666;
        margin-bottom: 15rpx;
      }
      
      .achievement-progress {
        .progress-bar {
          height: 8rpx;
          background-color: #f0f0f0;
          border-radius: 4rpx;
          margin-bottom: 8rpx;
          overflow: hidden;
          
          .progress-fill {
            height: 100%;
            background-color: #007aff;
            border-radius: 4rpx;
          }
        }
        
        .progress-text {
          font-size: 24rpx;
          color: #999;
        }
      }
      
      .achievement-time {
        font-size: 24rpx;
        color: #34c759;
      }
    }
    
    .achievement-reward {
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .reward-points {
        font-size: 28rpx;
        font-weight: bold;
        color: #ff9500;
      }
      
      .reward-label {
        font-size: 22rpx;
        color: #999;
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
  padding: 100rpx 0;
  
  .empty-icon {
    width: 200rpx;
    height: 200rpx;
    margin-bottom: 30rpx;
    opacity: 0.5;
  }
  
  .empty-text {
    font-size: 28rpx;
    color: #999;
  }
}

// 成就详情弹窗
.achievement-popup {
  background-color: #fff;
  border-radius: 20rpx 20rpx 0 0;
  max-height: 80vh;
  overflow-y: auto;
  
  .popup-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 30rpx;
    border-bottom: 1rpx solid #f0f0f0;
    
    .popup-title {
      font-size: 32rpx;
      font-weight: bold;
    }
    
    .popup-close {
      width: 60rpx;
      height: 60rpx;
      display: flex;
      justify-content: center;
      align-items: center;
      border-radius: 30rpx;
      background-color: #f8f8f8;
    }
  }
  
  .popup-content {
    padding: 30rpx;
    
    .detail-icon {
      display: flex;
      justify-content: center;
      margin-bottom: 30rpx;
      position: relative;
      
      image {
        width: 150rpx;
        height: 150rpx;
      }
      
      .detail-level {
        position: absolute;
        bottom: 0;
        right: 50%;
        transform: translateX(50%);
        background-color: #ff9500;
        color: #fff;
        font-size: 24rpx;
        padding: 6rpx 12rpx;
        border-radius: 12rpx;
      }
    }
    
    .detail-info {
      .detail-name {
        font-size: 36rpx;
        font-weight: bold;
        text-align: center;
        margin-bottom: 15rpx;
      }
      
      .detail-desc {
        font-size: 28rpx;
        color: #666;
        text-align: center;
        margin-bottom: 20rpx;
      }
      
      .detail-status {
        font-size: 28rpx;
        text-align: center;
        padding: 10rpx 20rpx;
        border-radius: 30rpx;
        margin-bottom: 20rpx;
        display: inline-block;
        background-color: #f0f0f0;
        color: #999;
        
        &.unlocked {
          background-color: rgba(52, 199, 89, 0.1);
          color: #34c759;
        }
      }
      
      .detail-time {
        font-size: 26rpx;
        color: #34c759;
        text-align: center;
        margin-bottom: 30rpx;
      }
      
      .detail-progress {
        margin-bottom: 30rpx;
        
        .progress-title {
          font-size: 28rpx;
          color: #333;
          margin-bottom: 15rpx;
        }
        
        .progress-bar {
          height: 12rpx;
          background-color: #f0f0f0;
          border-radius: 6rpx;
          margin-bottom: 10rpx;
          overflow: hidden;
          
          .progress-fill {
            height: 100%;
            background-color: #007aff;
            border-radius: 6rpx;
          }
        }
        
        .progress-text {
          font-size: 26rpx;
          color: #666;
          text-align: right;
        }
      }
      
      .detail-reward {
        margin-bottom: 30rpx;
        
        .reward-title {
          font-size: 28rpx;
          color: #333;
          margin-bottom: 15rpx;
        }
        
        .reward-item {
          display: flex;
          align-items: center;
          padding: 15rpx 20rpx;
          background-color: #f8f8f8;
          border-radius: 12rpx;
          
          .reward-value {
            font-size: 32rpx;
            font-weight: bold;
            color: #ff9500;
            margin-right: 15rpx;
          }
          
          .reward-label {
            font-size: 26rpx;
            color: #666;
          }
        }
      }
      
      .detail-tips {
        .tips-title {
          font-size: 28rpx;
          color: #333;
          margin-bottom: 15rpx;
        }
        
        .tips-content {
          font-size: 26rpx;
          color: #666;
          line-height: 1.5;
          padding: 20rpx;
          background-color: #f8f8f8;
          border-radius: 12rpx;
        }
      }
    }
  }
}
</style>