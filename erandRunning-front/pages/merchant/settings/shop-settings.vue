<template>
  <view class="shop-settings-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="店铺设置"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    >
      <view slot="left" @click="goBack">
        <uni-icons type="arrowleft" size="20" color="#FFFFFF"></uni-icons>
      </view>
    </uni-nav-bar>
    
    <view class="container">
      <!-- 店铺基本信息 -->
      <view class="section">
        <view class="section-title">店铺基本信息</view>
        <view class="form-section">
          <view class="form-item">
            <text class="form-label">店铺名称</text>
            <input 
              class="form-input" 
              type="text" 
              v-model="shopInfo.name" 
              placeholder="请输入店铺名称"
            />
          </view>
          <view class="form-item">
            <text class="form-label">店铺分类</text>
            <picker 
              @change="bindCategoryChange" 
              :value="categoryIndex" 
              :range="categoryList" 
              range-key="name"
            >
              <view class="picker-content">
                <text class="picker-text">{{ categoryList[categoryIndex].name }}</text>
                <uni-icons type="arrowdown" size="14" color="#999"></uni-icons>
              </view>
            </picker>
          </view>
          <view class="form-item">
            <text class="form-label">店铺简介</text>
            <textarea 
              class="form-textarea" 
              v-model="shopInfo.description" 
              placeholder="请输入店铺简介"
              maxlength="200"
            />
            <text class="char-count">{{ shopInfo.description.length }}/200</text>
          </view>
        </view>
      </view>
      
      <!-- 店铺头像与封面 -->
      <view class="section">
        <view class="section-title">店铺头像与封面</view>
        <view class="upload-section">
          <view class="upload-item">
            <text class="upload-label">店铺头像</text>
            <view class="upload-box" @click="chooseAvatar">
              <image 
                v-if="shopInfo.avatar" 
                :src="shopInfo.avatar" 
                class="upload-image"
                mode="aspectFill"
              />
              <view v-else class="upload-placeholder">
                <uni-icons type="camera" size="30" color="#999"></uni-icons>
                <text class="upload-text">点击上传</text>
              </view>
            </view>
          </view>
          <view class="upload-item">
            <text class="upload-label">店铺封面</text>
            <view class="upload-box" @click="chooseCover">
              <image 
                v-if="shopInfo.cover" 
                :src="shopInfo.cover" 
                class="upload-image"
                mode="aspectFill"
              />
              <view v-else class="upload-placeholder">
                <uni-icons type="camera" size="30" color="#999"></uni-icons>
                <text class="upload-text">点击上传</text>
              </view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 联系信息 -->
      <view class="section">
        <view class="section-title">联系信息</view>
        <view class="form-section">
          <view class="form-item">
            <text class="form-label">联系电话</text>
            <input 
              class="form-input" 
              type="text" 
              v-model="shopInfo.phone" 
              placeholder="请输入联系电话"
            />
          </view>
          <view class="form-item">
            <text class="form-label">联系邮箱</text>
            <input 
              class="form-input" 
              type="text" 
              v-model="shopInfo.email" 
              placeholder="请输入联系邮箱"
            />
          </view>
          <view class="form-item">
            <text class="form-label">店铺地址</text>
            <view class="address-picker">
              <picker 
                mode="region" 
                @change="bindRegionChange" 
                :value="region"
              >
                <view class="picker-content">
                  <text class="picker-text">{{ region.join(' ') || '请选择省市区' }}</text>
                  <uni-icons type="arrowdown" size="14" color="#999"></uni-icons>
                </view>
              </picker>
            </view>
            <input 
              class="form-input" 
              type="text" 
              v-model="shopInfo.address" 
              placeholder="请输入详细地址"
            />
          </view>
        </view>
      </view>
      
      <!-- 营业时间 -->
      <view class="section">
        <view class="section-title">营业时间</view>
        <view class="business-hours">
          <view class="business-day" v-for="(day, index) in businessHours" :key="index">
            <view class="day-header">
              <text class="day-name">{{ day.name }}</text>
              <switch 
                :checked="day.isOpen" 
                @change="toggleDay(index, $event)" 
                color="#FF9900"
              />
            </view>
            <view class="time-range" v-if="day.isOpen">
              <picker 
                mode="time" 
                @change="bindStartTimeChange(index, $event)" 
                :value="day.startTime"
              >
                <view class="time-picker">
                  <text class="time-text">{{ day.startTime || '开始时间' }}</text>
                  <uni-icons type="arrowdown" size="14" color="#999"></uni-icons>
                </view>
              </picker>
              <text class="time-separator">至</text>
              <picker 
                mode="time" 
                @change="bindEndTimeChange(index, $event)" 
                :value="day.endTime"
              >
                <view class="time-picker">
                  <text class="time-text">{{ day.endTime || '结束时间' }}</text>
                  <uni-icons type="arrowdown" size="14" color="#999"></uni-icons>
                </view>
              </picker>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 配送设置 -->
      <view class="section">
        <view class="section-title">配送设置</view>
        <view class="form-section">
          <view class="form-item">
            <text class="form-label">配送范围</text>
            <input 
              class="form-input" 
              type="number" 
              v-model="shopInfo.deliveryRange" 
              placeholder="请输入配送范围（公里）"
            />
          </view>
          <view class="form-item">
            <text class="form-label">起送金额</text>
            <input 
              class="form-input" 
              type="digit" 
              v-model="shopInfo.minDeliveryAmount" 
              placeholder="请输入起送金额（元）"
            />
          </view>
          <view class="form-item">
            <text class="form-label">配送费用</text>
            <input 
              class="form-input" 
              type="digit" 
              v-model="shopInfo.deliveryFee" 
              placeholder="请输入配送费用（元）"
            />
          </view>
        </view>
      </view>
      
      <!-- 保存按钮 -->
      <view class="save-section">
        <button class="save-btn" @click="saveSettings">保存设置</button>
      </view>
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
        description: '提供各种美食，口味正宗，服务周到，欢迎光临！',
        avatar: '',
        cover: '',
        phone: '13812345678',
        email: 'shop@example.com',
        address: '中山路88号',
        deliveryRange: '5',
        minDeliveryAmount: '20',
        deliveryFee: '5'
      },
      
      // 店铺分类
      categoryList: [
        { id: 1, name: '餐饮美食' },
        { id: 2, name: '甜品饮品' },
        { id: 3, name: '生鲜果蔬' },
        { id: 4, name: '超市便利' },
        { id: 5, name: '鲜花礼品' },
        { id: 6, name: '医药健康' },
        { id: 7, name: '美妆个护' },
        { id: 8, name: '家居生活' },
        { id: 9, name: '数码电器' },
        { id: 10, name: '服饰鞋包' }
      ],
      
      // 当前选中的分类索引
      categoryIndex: 0,
      
      // 地区选择
      region: ['广东省', '深圳市', '南山区'],
      
      // 营业时间
      businessHours: [
        { name: '周一', isOpen: true, startTime: '09:00', endTime: '22:00' },
        { name: '周二', isOpen: true, startTime: '09:00', endTime: '22:00' },
        { name: '周三', isOpen: true, startTime: '09:00', endTime: '22:00' },
        { name: '周四', isOpen: true, startTime: '09:00', endTime: '22:00' },
        { name: '周五', isOpen: true, startTime: '09:00', endTime: '22:00' },
        { name: '周六', isOpen: true, startTime: '09:00', endTime: '23:00' },
        { name: '周日', isOpen: true, startTime: '09:00', endTime: '23:00' }
      ]
    }
  },
  
  onLoad() {
    // 加载店铺信息
    this.loadShopInfo();
  },
  
  methods: {
    // 加载店铺信息
    loadShopInfo() {
      // 模拟从API加载店铺信息
      // 实际项目中应该从API获取
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 选择店铺分类
    bindCategoryChange(e) {
      this.categoryIndex = e.detail.value;
    },
    
    // 选择地区
    bindRegionChange(e) {
      this.region = e.detail.value;
    },
    
    // 选择头像
    chooseAvatar() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.shopInfo.avatar = res.tempFilePaths[0];
        }
      });
    },
    
    // 选择封面
    chooseCover() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.shopInfo.cover = res.tempFilePaths[0];
        }
      });
    },
    
    // 切换营业日
    toggleDay(index, e) {
      this.businessHours[index].isOpen = e.detail.value;
    },
    
    // 选择开始时间
    bindStartTimeChange(index, e) {
      this.businessHours[index].startTime = e.detail.value;
    },
    
    // 选择结束时间
    bindEndTimeChange(index, e) {
      this.businessHours[index].endTime = e.detail.value;
    },
    
    // 保存设置
    saveSettings() {
      // 验证表单
      if (!this.shopInfo.name) {
        uni.showToast({
          title: '请输入店铺名称',
          icon: 'none'
        });
        return;
      }
      
      if (!this.shopInfo.phone) {
        uni.showToast({
          title: '请输入联系电话',
          icon: 'none'
        });
        return;
      }
      
      if (!this.shopInfo.address) {
        uni.showToast({
          title: '请输入店铺地址',
          icon: 'none'
        });
        return;
      }
      
      // 显示加载提示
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
        
        // 延迟返回上一页
        setTimeout(() => {
          uni.navigateBack();
        }, 1500);
      }, 1500);
    }
  }
}
</script>

<style lang="scss" scoped>
.shop-settings-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding: 15px;
  }
  
  // 区块标题
  .section {
    background-color: #fff;
    border-radius: 10px;
    padding: 20px 15px;
    margin-bottom: 15px;
    
    .section-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
      margin-bottom: 15px;
      padding-bottom: 10px;
      border-bottom: 1px solid #f0f0f0;
    }
    
    // 表单区块
    .form-section {
      .form-item {
        margin-bottom: 15px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .form-label {
          display: block;
          font-size: 14px;
          color: #333;
          margin-bottom: 10px;
        }
        
        .form-input {
          width: 100%;
          height: 50px;
          padding: 0 15px;
          border: 1px solid #e0e0e0;
          font-size: 15px;
          color: #333;
          background-color: #fff;
          border-radius: 8px;
          
          &:focus {
            border-color: #FF9900;
          }
        }
        
        .form-textarea {
          width: 100%;
          height: 100px;
          padding: 15px;
          border: 1px solid #e0e0e0;
          font-size: 15px;
          color: #333;
          background-color: #fff;
          border-radius: 8px;
          
          &:focus {
            border-color: #FF9900;
          }
        }
        
        .char-count {
          display: block;
          text-align: right;
          font-size: 12px;
          color: #999;
          margin-top: 5px;
        }
        
        .picker-content {
          display: flex;
          align-items: center;
          justify-content: space-between;
          height: 50px;
          padding: 0 15px;
          border: 1px solid #e0e0e0;
          border-radius: 8px;
          
          .picker-text {
            font-size: 15px;
            color: #333;
          }
        }
        
        .address-picker {
          margin-bottom: 10px;
        }
      }
    }
    
    // 上传区块
    .upload-section {
      display: flex;
      justify-content: space-between;
      
      .upload-item {
        width: 48%;
        
        .upload-label {
          display: block;
          font-size: 14px;
          color: #333;
          margin-bottom: 10px;
        }
        
        .upload-box {
          width: 100%;
          height: 120px;
          border: 1px dashed #ddd;
          border-radius: 8px;
          overflow: hidden;
          display: flex;
          align-items: center;
          justify-content: center;
          
          .upload-image {
            width: 100%;
            height: 100%;
          }
          
          .upload-placeholder {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            
            .upload-text {
              font-size: 12px;
              color: #999;
              margin-top: 5px;
            }
          }
        }
      }
    }
    
    // 营业时间
    .business-hours {
      .business-day {
        padding: 15px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .day-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 10px;
          
          .day-name {
            font-size: 15px;
            color: #333;
          }
        }
        
        .time-range {
          display: flex;
          align-items: center;
          
          .time-picker {
            flex: 1;
            display: flex;
            align-items: center;
            justify-content: space-between;
            height: 40px;
            padding: 0 15px;
            background-color: #f5f5f5;
            border-radius: 6px;
            
            .time-text {
              font-size: 14px;
              color: #333;
            }
          }
          
          .time-separator {
            margin: 0 10px;
            font-size: 14px;
            color: #666;
          }
        }
      }
    }
  }
  
  // 保存按钮
  .save-section {
    margin-top: 30px;
    
    .save-btn {
      width: 100%;
      height: 50px;
      background-color: #FF9900;
      color: #fff;
      font-size: 16px;
      font-weight: bold;
      border: none;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}
</style>