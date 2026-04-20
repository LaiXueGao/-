<template>
  <view class="shop-edit">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="编辑店铺信息"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <!-- 表单内容 -->
    <view class="form-container">
      <!-- 店铺头像 -->
      <view class="form-section">
        <view class="section-title">店铺头像</view>
        <view class="avatar-upload">
          <image class="avatar-image" :src="formData.avatar || '/static/default-shop.png'" mode="aspectFill" @click="chooseAvatar"></image>
          <view class="upload-tip">点击更换店铺头像</view>
        </view>
      </view>
      
      <!-- 基本信息 -->
      <view class="form-section">
        <view class="section-title">基本信息</view>
        <view class="form-item">
          <text class="form-label">店铺名称</text>
          <input class="form-input" v-model="formData.name" placeholder="请输入店铺名称" maxlength="30" />
        </view>
        <view class="form-item">
          <text class="form-label">店铺类型</text>
          <picker mode="selector" :range="shopTypes" range-key="name" @change="onShopTypeChange">
            <view class="picker-content">
              <text class="picker-text" :class="{ 'placeholder': !formData.type }">
                {{ formData.typeName || '请选择店铺类型' }}
              </text>
              <text class="picker-arrow">></text>
            </view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">联系电话</text>
          <input class="form-input" v-model="formData.phone" placeholder="请输入联系电话" type="number" />
        </view>
        <view class="form-item">
          <text class="form-label">店铺地址</text>
          <view class="address-picker" @click="chooseAddress">
            <text class="address-text" :class="{ 'placeholder': !formData.address }">
              {{ formData.address || '请选择店铺地址' }}
            </text>
            <text class="picker-arrow">></text>
          </view>
        </view>
        <view class="form-item">
          <text class="form-label">详细地址</text>
          <input class="form-input" v-model="formData.detailAddress" placeholder="请输入详细地址" maxlength="100" />
        </view>
      </view>
      
      <!-- 配送设置 -->
      <view class="form-section">
        <view class="section-title">配送设置</view>
        <view class="form-item">
          <text class="form-label">配送范围</text>
          <input class="form-input" v-model="formData.deliveryRange" placeholder="请输入配送范围（公里）" type="digit" />
        </view>
        <view class="form-item">
          <text class="form-label">起送金额</text>
          <input class="form-input" v-model="formData.minAmount" placeholder="请输入起送金额（元）" type="digit" />
        </view>
        <view class="form-item">
          <text class="form-label">配送费</text>
          <input class="form-input" v-model="formData.deliveryFee" placeholder="请输入配送费（元）" type="digit" />
        </view>
      </view>
      
      <!-- 营业时间 -->
      <view class="form-section">
        <view class="section-title">营业时间</view>
        <view class="business-hours">
          <view class="hours-item" v-for="(item, index) in formData.businessHours" :key="index">
            <text class="day-label">{{ item.day }}</text>
            <switch class="hours-switch" :checked="item.isOpen" @change="onSwitchChange(index, $event)" />
            <view class="time-range" v-if="item.isOpen">
              <picker mode="time" :value="item.openTime" @change="onTimeChange(index, 'openTime', $event)">
                <view class="time-picker">{{ item.openTime || '开始时间' }}</view>
              </picker>
              <text class="time-separator">-</text>
              <picker mode="time" :value="item.closeTime" @change="onTimeChange(index, 'closeTime', $event)">
                <view class="time-picker">{{ item.closeTime || '结束时间' }}</view>
              </picker>
            </view>
            <text class="closed-text" v-else>休息</text>
          </view>
        </view>
      </view>
      
      <!-- 店铺公告 -->
      <view class="form-section">
        <view class="section-title">店铺公告</view>
        <textarea class="form-textarea" v-model="formData.notice" placeholder="请输入店铺公告内容" maxlength="200" />
        <view class="char-count">{{ formData.notice.length }}/200</view>
      </view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <button class="action-btn" @click="saveShopInfo">保存修改</button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 表单数据
      formData: {
        avatar: '',
        name: '美味餐厅',
        type: '',
        typeName: '',
        phone: '13800138000',
        address: '北京市朝阳区建国路88号SOHO现代城',
        detailAddress: 'A座2801室',
        deliveryRange: '5',
        minAmount: '20',
        deliveryFee: '3',
        notice: '本店所有食材均为当日新鲜采购，保证品质。欢迎新老顾客光临！',
        businessHours: [
          { day: '周一', isOpen: true, openTime: '09:00', closeTime: '22:00' },
          { day: '周二', isOpen: true, openTime: '09:00', closeTime: '22:00' },
          { day: '周三', isOpen: true, openTime: '09:00', closeTime: '22:00' },
          { day: '周四', isOpen: true, openTime: '09:00', closeTime: '22:00' },
          { day: '周五', isOpen: true, openTime: '09:00', closeTime: '22:00' },
          { day: '周六', isOpen: true, openTime: '10:00', closeTime: '23:00' },
          { day: '周日', isOpen: true, openTime: '10:00', closeTime: '23:00' }
        ]
      },
      
      // 店铺类型选项
      shopTypes: [
        { id: 1, name: '美食' },
        { id: 2, name: '饮品' },
        { id: 3, name: '超市' },
        { id: 4, name: '生鲜' },
        { id: 5, name: '药店' },
        { id: 6, name: '鲜花' },
        { id: 7, name: '蛋糕' },
        { id: 8, name: '其他' }
      ]
    }
  },
  
  onLoad() {
    this.loadShopInfo();
  },
  
  methods: {
    // 加载店铺信息
    loadShopInfo() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 设置默认店铺类型
        this.formData.type = this.shopTypes[0].id;
        this.formData.typeName = this.shopTypes[0].name;
        
        uni.hideLoading();
      }, 1000);
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 选择店铺头像
    chooseAvatar() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.formData.avatar = res.tempFilePaths[0];
        }
      });
    },
    
    // 选择店铺类型
    onShopTypeChange(e) {
      const index = e.detail.value;
      this.formData.type = this.shopTypes[index].id;
      this.formData.typeName = this.shopTypes[index].name;
    },
    
    // 选择地址
    chooseAddress() {
      // 这里应该调用地图选择地址的API
      uni.showToast({
        title: '功能开发中',
        icon: 'none'
      });
    },
    
    // 切换营业状态
    onSwitchChange(index, e) {
      this.formData.businessHours[index].isOpen = e.detail.value;
    },
    
    // 选择时间
    onTimeChange(index, field, e) {
      this.formData.businessHours[index][field] = e.detail.value;
    },
    
    // 保存店铺信息
    saveShopInfo() {
      // 表单验证
      if (!this.formData.name.trim()) {
        uni.showToast({
          title: '请输入店铺名称',
          icon: 'none'
        });
        return;
      }
      
      if (!this.formData.type) {
        uni.showToast({
          title: '请选择店铺类型',
          icon: 'none'
        });
        return;
      }
      
      if (!this.formData.phone.trim()) {
        uni.showToast({
          title: '请输入联系电话',
          icon: 'none'
        });
        return;
      }
      
      if (!/^1[3-9]\d{9}$/.test(this.formData.phone)) {
        uni.showToast({
          title: '请输入正确的手机号',
          icon: 'none'
        });
        return;
      }
      
      if (!this.formData.address.trim()) {
        uni.showToast({
          title: '请选择店铺地址',
          icon: 'none'
        });
        return;
      }
      
      if (!this.formData.detailAddress.trim()) {
        uni.showToast({
          title: '请输入详细地址',
          icon: 'none'
        });
        return;
      }
      
      // 验证营业时间
      for (let i = 0; i < this.formData.businessHours.length; i++) {
        const item = this.formData.businessHours[i];
        if (item.isOpen) {
          if (!item.openTime || !item.closeTime) {
            uni.showToast({
              title: `请设置${item.day}的营业时间`,
              icon: 'none'
            });
            return;
          }
          
          // 验证时间是否合理
          if (item.openTime >= item.closeTime) {
            uni.showToast({
              title: `${item.day}的营业时间设置不合理`,
              icon: 'none'
            });
            return;
          }
        }
      }
      
      // 提交表单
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
.shop-edit {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  padding-bottom: 80px;
  
  // 表单容器
  .form-container {
    padding: 10px;
    
    // 表单区块
    .form-section {
      background-color: #fff;
      border-radius: 10px;
      margin-bottom: 15px;
      padding: 15px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
        margin-bottom: 15px;
        padding-left: 5px;
      }
      
      // 店铺头像
      .avatar-upload {
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .avatar-image {
          width: 100px;
          height: 100px;
          border-radius: 10px;
          margin-bottom: 10px;
        }
        
        .upload-tip {
          font-size: 14px;
          color: #666;
        }
      }
      
      // 表单项
      .form-item {
        display: flex;
        align-items: center;
        padding: 15px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .form-label {
          font-size: 14px;
          color: #333;
          width: 80px;
          flex-shrink: 0;
        }
        
        .form-input {
          flex: 1;
          font-size: 14px;
          color: #333;
        }
        
        // 选择器样式
        .picker-content {
          flex: 1;
          display: flex;
          align-items: center;
          justify-content: space-between;
          
          .picker-text {
            font-size: 14px;
            color: #333;
            
            &.placeholder {
              color: #999;
            }
          }
          
          .picker-arrow {
            font-size: 16px;
            color: #999;
          }
        }
        
        // 地址选择器
        .address-picker {
          flex: 1;
          display: flex;
          align-items: center;
          justify-content: space-between;
          
          .address-text {
            font-size: 14px;
            color: #333;
            
            &.placeholder {
              color: #999;
            }
          }
          
          .picker-arrow {
            font-size: 16px;
            color: #999;
          }
        }
      }
      
      // 营业时间
      .business-hours {
        .hours-item {
          display: flex;
          align-items: center;
          padding: 12px 0;
          border-bottom: 1px solid #f0f0f0;
          
          &:last-child {
            border-bottom: none;
          }
          
          .day-label {
            font-size: 14px;
            color: #333;
            width: 50px;
          }
          
          .hours-switch {
            margin-right: 15px;
          }
          
          .time-range {
            flex: 1;
            display: flex;
            align-items: center;
            
            .time-picker {
              padding: 5px 10px;
              background-color: #f8f8f8;
              border-radius: 4px;
              font-size: 14px;
              color: #333;
            }
            
            .time-separator {
              margin: 0 10px;
              color: #666;
            }
          }
          
          .closed-text {
            flex: 1;
            font-size: 14px;
            color: #999;
          }
        }
      }
      
      // 店铺公告
      .form-textarea {
        width: 100%;
        min-height: 100px;
        padding: 10px;
        font-size: 14px;
        color: #333;
        border: 1px solid #f0f0f0;
        border-radius: 8px;
        box-sizing: border-box;
      }
      
      .char-count {
        text-align: right;
        font-size: 12px;
        color: #999;
        margin-top: 5px;
      }
    }
  }
  
  // 底部操作按钮
  .bottom-actions {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background-color: #fff;
    padding: 15px;
    box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
    
    .action-btn {
      width: 100%;
      height: 44px;
      line-height: 44px;
      text-align: center;
      background-color: #FF9900;
      color: #fff;
      border-radius: 22px;
      font-size: 16px;
    }
  }
}
</style>