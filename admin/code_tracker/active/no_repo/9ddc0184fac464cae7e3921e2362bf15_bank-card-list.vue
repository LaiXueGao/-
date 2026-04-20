�9<template>
  <view class="bank-card-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="银行卡管理"
    />
    
    <!-- 银行卡列表 -->
    <view class="card-list" v-if="bankCardList.length > 0">
      <view
        class="card-item"
        v-for="(card, index) in bankCardList"
        :key="index"
        :class="{ default: card.isDefault }"
        @click="onCardClick(card)"
      >
        <view class="card-header">
          <view class="bank-info">
            <image class="bank-icon" :src="card.bankIcon" mode="aspectFit"></image>
            <text class="bank-name">{{ card.bankName }}</text>
          </view>
          <view class="card-type">{{ card.cardType }}</view>
        </view>
        
        <view class="card-number">
          <text class="number-text">**** **** **** {{ card.lastNumbers }}</text>
        </view>
        
        <view class="card-footer">
          <view class="card-holder">持卡人：{{ card.holderName }}</view>
          <view class="card-actions">
            <view class="action-btn" v-if="!card.isDefault" @click="setDefaultCard(index)">
              设为默认
            </view>
            <view class="action-btn delete" @click="deleteCard(index)">
              删除
            </view>
          </view>
        </view>
        
        <view class="default-badge" v-if="card.isDefault">默认</view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <image class="empty-icon" src="/static/images/empty/bank-card.png" mode="aspectFit"></image>
      <view class="empty-text">暂无银行卡</view>
      <view class="empty-desc">添加银行卡用于提现</view>
    </view>
    
    <!-- 底部添加按钮 -->
    <view class="bottom-actions">
      <view class="add-card-btn" @click="addBankCard">
        <uni-icons type="plus" size="20" color="#fff"></uni-icons>
        <text>添加银行卡</text>
      </view>
    </view>
  </view>
</template>

<script>
import deliveryApi from '@/api/delivery.js'

export default {
  data() {
    return {
      bankCardList: [],
      isSelectMode: false
    }
  },
  onLoad(options) {
    if (options.mode === 'select') {
      this.isSelectMode = true;
    }
    this.loadBankCards()
  },
  onShow() {
    this.loadBankCards()
  },
  methods: {
    // 加载银行卡列表
    loadBankCards() {
      uni.showLoading({ title: '加载中...' })
      deliveryApi.getBankCardList().then(res => {
        uni.hideLoading()
        // 假设返回的是数组
        this.bankCardList = Array.isArray(res) ? res : (res.list || [])
      }).catch(() => {
        uni.hideLoading()
      })
    },
    
    // 点击卡片
    onCardClick(card) {
      if (this.isSelectMode) {
        // 选择模式：返回上一页并传递数据
        uni.$emit('selectBankCard', card);
        uni.navigateBack();
      }
    },
    
    // 设为默认银行卡
    setDefaultCard(index) {
      const card = this.bankCardList[index];
      uni.showModal({
        title: '提示',
        content: '确定要将此银行卡设为默认提现卡吗？',
        success: (res) => {
          if (res.confirm) {
            uni.showLoading({ title: '设置中...' });
            deliveryApi.setDefaultBankCard(card.id).then(() => {
               uni.hideLoading();
               uni.showToast({ title: '设置成功', icon: 'success' });
               this.loadBankCards();
            }).catch(() => {
               uni.hideLoading();
            });
          }
        }
      })
    },
    
    // 删除银行卡
    deleteCard(index) {
        const card = this.bankCardList[index];
      uni.showModal({
        title: '提示',
        content: '确定要删除此银行卡吗？',
        success: (res) => {
          if (res.confirm) {
             uni.showLoading({ title: '删除中...' });
             deliveryApi.deleteBankCard(card.id).then(() => {
                 uni.hideLoading();
                 uni.showToast({ title: '删除成功', icon: 'success' });
                 this.loadBankCards();
             }).catch(() => {
                 uni.hideLoading();
             });
          }
        }
      })
    },
    
    // 添加银行卡
    addBankCard() {
      uni.navigateTo({
        url: '/pages/delivery/income/add-bank-card'
      })
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    }
  }
}
</script>

<style lang="scss" scoped>
.bank-card-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 140rpx;
}

// 银行卡列表
.card-list {
  padding: 30rpx;
  
  .card-item {
    background: linear-gradient(135deg, #4a90e2, #5ac8fa);
    border-radius: 20rpx;
    padding: 30rpx;
    margin-bottom: 20rpx;
    color: #fff;
    position: relative;
    overflow: hidden;
    
    &.default {
      background: linear-gradient(135deg, #ff9500, #ffcc00);
    }
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 40rpx;
      
      .bank-info {
        display: flex;
        align-items: center;
        
        .bank-icon {
          width: 50rpx;
          height: 50rpx;
          margin-right: 15rpx;
        }
        
        .bank-name {
          font-size: 32rpx;
          font-weight: bold;
        }
      }
      
      .card-type {
        font-size: 26rpx;
        opacity: 0.9;
      }
    }
    
    .card-number {
      margin-bottom: 40rpx;
      
      .number-text {
        font-size: 36rpx;
        letter-spacing: 2rpx;
      }
    }
    
    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .card-holder {
        font-size: 26rpx;
        opacity: 0.9;
      }
      
      .card-actions {
        display: flex;
        
        .action-btn {
          padding: 8rpx 20rpx;
          background-color: rgba(255, 255, 255, 0.2);
          border-radius: 30rpx;
          font-size: 24rpx;
          margin-left: 15rpx;
          
          &.delete {
            background-color: rgba(255, 59, 48, 0.3);
          }
        }
      }
    }
    
    .default-badge {
      position: absolute;
      top: 30rpx;
      right: 30rpx;
      background-color: rgba(255, 255, 255, 0.3);
      padding: 6rpx 15rpx;
      border-radius: 30rpx;
      font-size: 24rpx;
    }
  }
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 150rpx 0;
  
  .empty-icon {
    width: 200rpx;
    height: 200rpx;
    margin-bottom: 30rpx;
  }
  
  .empty-text {
    font-size: 32rpx;
    color: #333;
    margin-bottom: 20rpx;
  }
  
  .empty-desc {
    font-size: 28rpx;
    color: #999;
  }
}

// 底部添加按钮
.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  padding: 30rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  
  .add-card-btn {
    height: 80rpx;
    background-color: #007aff;
    color: #fff;
    border-radius: 40rpx;
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 30rpx;
    
    text {
      margin-left: 10rpx;
    }
  }
}
</style>� *cascade08��*cascade08��9 *cascade082Ffile:///d:/erandRunning-front/pages/delivery/income/bank-card-list.vue