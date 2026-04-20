<template>
  <view class="marketing-create">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="创建营销活动"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <view class="container">
      <form @submit="submitForm">
        <!-- 活动类型选择 -->
        <view class="form-section">
          <view class="section-header">
            <text class="section-title">活动类型</text>
          </view>
          <view class="form-content">
            <view class="type-list">
              <view 
                class="type-item" 
                :class="{ active: form.type === item.value }"
                v-for="item in typeOptions" 
                :key="item.value"
                @click="selectType(item.value)"
              >
                <view class="type-icon" :class="item.value">
                  <uni-icons :type="item.icon" size="24" color="#fff"></uni-icons>
                </view>
                <text class="type-name">{{ item.label }}</text>
                <text class="type-desc">{{ item.desc }}</text>
              </view>
            </view>
          </view>
        </view>
        
        <!-- 基本信息 -->
        <view class="form-section">
          <view class="section-header">
            <text class="section-title">基本信息</text>
          </view>
          <view class="form-content">
            <view class="form-item">
              <text class="form-label">活动名称</text>
              <input 
                v-model="form.title" 
                type="text" 
                placeholder="请输入活动名称" 
                class="form-input"
                maxlength="20"
              />
            </view>
            <view class="form-item">
              <text class="form-label">活动描述</text>
              <textarea 
                v-model="form.description" 
                placeholder="请输入活动描述" 
                class="form-textarea"
                maxlength="100"
              />
            </view>
            <view class="form-item">
              <text class="form-label">活动时间</text>
              <view class="time-range">
                <picker 
                  mode="date" 
                  :value="form.startTime" 
                  @change="onStartTimeChange"
                >
                  <view class="picker-container">
                    <text class="picker-text" :class="{ placeholder: !form.startTime }">
                      {{ form.startTime || '开始时间' }}
                    </text>
                    <uni-icons type="right" size="14" color="#999"></uni-icons>
                  </view>
                </picker>
                <text class="time-separator">至</text>
                <picker 
                  mode="date" 
                  :value="form.endTime" 
                  @change="onEndTimeChange"
                >
                  <view class="picker-container">
                    <text class="picker-text" :class="{ placeholder: !form.endTime }">
                      {{ form.endTime || '结束时间' }}
                    </text>
                    <uni-icons type="right" size="14" color="#999"></uni-icons>
                  </view>
                </picker>
              </view>
            </view>
          </view>
        </view>
        
        <!-- 活动规则 -->
        <view class="form-section" v-if="form.type">
          <view class="section-header">
            <text class="section-title">活动规则</text>
          </view>
          <view class="form-content">
            <!-- 满减活动规则 -->
            <template v-if="form.type === 'discount'">
              <view class="form-item">
                <text class="form-label">优惠条件</text>
                <view class="condition-list">
                  <view class="condition-item" v-for="(condition, index) in form.conditions" :key="index">
                    <view class="condition-inputs">
                      <text class="condition-text">满</text>
                      <input 
                        v-model="condition.minAmount" 
                        type="digit" 
                        placeholder="金额" 
                        class="condition-input"
                      />
                      <text class="condition-text">减</text>
                      <input 
                        v-model="condition.discountAmount" 
                        type="digit" 
                        placeholder="金额" 
                        class="condition-input"
                      />
                    </view>
                    <view class="delete-condition-btn" v-if="form.conditions.length > 1" @click="deleteCondition(index)">
                      <uni-icons type="close" size="16" color="#FF3B30"></uni-icons>
                    </view>
                  </view>
                </view>
                <button class="add-condition-btn" @click="addCondition" type="button">
                  <uni-icons type="plus" size="14" color="#FF9900"></uni-icons>
                  <text>添加优惠条件</text>
                </button>
              </view>
              <view class="form-item">
                <text class="form-label">每人限用次数</text>
                <input 
                  v-model="form.limitCount" 
                  type="number" 
                  placeholder="请输入每人限用次数" 
                  class="form-input"
                />
              </view>
            </template>
            
            <!-- 优惠券规则 -->
            <template v-else-if="form.type === 'coupon'">
              <view class="form-item">
                <text class="form-label">优惠券面值</text>
                <input 
                  v-model="form.couponAmount" 
                  type="digit" 
                  placeholder="请输入优惠券面值" 
                  class="form-input"
                />
              </view>
              <view class="form-item">
                <text class="form-label">使用门槛</text>
                <input 
                  v-model="form.minAmount" 
                  type="digit" 
                  placeholder="请输入最低消费金额" 
                  class="form-input"
                />
              </view>
              <view class="form-item">
                <text class="form-label">发放数量</text>
                <input 
                  v-model="form.totalCount" 
                  type="number" 
                  placeholder="请输入发放数量" 
                  class="form-input"
                />
              </view>
              <view class="form-item">
                <text class="form-label">每人限领数量</text>
                <input 
                  v-model="form.limitCount" 
                  type="number" 
                  placeholder="请输入每人限领数量" 
                  class="form-input"
                />
              </view>
            </template>
            
            <!-- 特价商品规则 -->
            <template v-else-if="form.type === 'special'">
              <view class="form-item">
                <text class="form-label">选择商品</text>
                <view class="goods-selector" @click="selectGoods">
                  <view class="selected-goods" v-if="selectedGoods.length > 0">
                    <view class="goods-item" v-for="(goods, index) in selectedGoods" :key="goods.id">
                      <image class="goods-image" :src="goods.image" mode="aspectFill"></image>
                      <text class="goods-name">{{ goods.name }}</text>
                      <view class="delete-goods-btn" @click.stop="deleteGoods(index)">
                        <uni-icons type="close" size="14" color="#FF3B30"></uni-icons>
                      </view>
                    </view>
                  </view>
                  <view class="selector-placeholder" v-else>
                    <text>请选择特价商品</text>
                    <uni-icons type="right" size="14" color="#999"></uni-icons>
                  </view>
                </view>
              </view>
              <view class="form-item">
                <text class="form-label">特价价格</text>
                <input 
                  v-model="form.specialPrice" 
                  type="digit" 
                  placeholder="请输入特价价格" 
                  class="form-input"
                />
              </view>
            </template>
            
            <!-- 新人专享规则 -->
            <template v-else-if="form.type === 'newcomer'">
              <view class="form-item">
                <text class="form-label">优惠方式</text>
                <radio-group @change="onDiscountTypeChange">
                  <label class="radio-item">
                    <radio value="amount" :checked="form.discountType === 'amount'" color="#FF9900" />
                    <text class="radio-text">立减金额</text>
                  </label>
                  <label class="radio-item">
                    <radio value="percent" :checked="form.discountType === 'percent'" color="#FF9900" />
                    <text class="radio-text">折扣比例</text>
                  </label>
                </radio-group>
              </view>
              <view class="form-item" v-if="form.discountType === 'amount'">
                <text class="form-label">立减金额</text>
                <input 
                  v-model="form.discountAmount" 
                  type="digit" 
                  placeholder="请输入立减金额" 
                  class="form-input"
                />
              </view>
              <view class="form-item" v-else-if="form.discountType === 'percent'">
                <text class="form-label">折扣比例</text>
                <input 
                  v-model="form.discountPercent" 
                  type="digit" 
                  placeholder="请输入折扣比例，如8.5表示8.5折" 
                  class="form-input"
                />
              </view>
            </template>
          </view>
        </view>
        
        <!-- 提交按钮 -->
        <view class="submit-container">
          <button class="submit-btn" form-type="submit" :disabled="!canSubmit">创建活动</button>
        </view>
      </form>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 表单数据
      form: {
        type: '',
        title: '',
        description: '',
        startTime: '',
        endTime: '',
        conditions: [
          {
            minAmount: '',
            discountAmount: ''
          }
        ],
        limitCount: '',
        couponAmount: '',
        minAmount: '',
        totalCount: '',
        specialPrice: '',
        discountType: 'amount',
        discountAmount: '',
        discountPercent: ''
      },
      
      // 活动类型选项
      typeOptions: [
        {
          value: 'discount',
          label: '满减活动',
          desc: '订单满指定金额减免',
          icon: 'wallet'
        },
        {
          value: 'coupon',
          label: '优惠券',
          desc: '发放优惠券供用户使用',
          icon: 'gift'
        },
        {
          value: 'special',
          label: '特价商品',
          desc: '指定商品特价销售',
          icon: 'star'
        },
        {
          value: 'newcomer',
          label: '新人专享',
          desc: '新用户专享优惠',
          icon: 'person'
        }
      ],
      
      // 已选择的商品
      selectedGoods: []
    }
  },
  
  computed: {
    // 是否可以提交
    canSubmit() {
      if (!this.form.type || !this.form.title.trim() || !this.form.startTime || !this.form.endTime) {
        return false;
      }
      
      // 根据不同类型验证必填项
      if (this.form.type === 'discount') {
        return this.form.conditions.some(condition => condition.minAmount && condition.discountAmount);
      } else if (this.form.type === 'coupon') {
        return this.form.couponAmount && this.form.totalCount;
      } else if (this.form.type === 'special') {
        return this.selectedGoods.length > 0 && this.form.specialPrice;
      } else if (this.form.type === 'newcomer') {
        return this.form.discountType === 'amount' ? this.form.discountAmount : this.form.discountPercent;
      }
      
      return false;
    }
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 选择活动类型
    selectType(type) {
      this.form.type = type;
    },
    
    // 开始时间变化
    onStartTimeChange(e) {
      this.form.startTime = e.detail.value;
    },
    
    // 结束时间变化
    onEndTimeChange(e) {
      this.form.endTime = e.detail.value;
    },
    
    // 添加优惠条件
    addCondition() {
      this.form.conditions.push({
        minAmount: '',
        discountAmount: ''
      });
    },
    
    // 删除优惠条件
    deleteCondition(index) {
      this.form.conditions.splice(index, 1);
    },
    
    // 优惠方式变化
    onDiscountTypeChange(e) {
      this.form.discountType = e.detail.value;
    },
    
    // 选择商品
    selectGoods() {
      // 这里应该跳转到商品选择页面
      // 为了演示，我们模拟选择了一些商品
      uni.showActionSheet({
        itemList: ['商品A', '商品B', '商品C'],
        success: (res) => {
          const goodsNames = ['商品A', '商品B', '商品C'];
          const goodsImages = [
            '/static/images/goods1.png',
            '/static/images/goods2.png',
            '/static/images/goods3.png'
          ];
          
          const newGoods = {
            id: Date.now(),
            name: goodsNames[res.tapIndex],
            image: goodsImages[res.tapIndex]
          };
          
          // 检查是否已选择
          const exists = this.selectedGoods.some(item => item.name === newGoods.name);
          if (!exists) {
            this.selectedGoods.push(newGoods);
          } else {
            uni.showToast({
              title: '该商品已选择',
              icon: 'none'
            });
          }
        }
      });
    },
    
    // 删除商品
    deleteGoods(index) {
      this.selectedGoods.splice(index, 1);
    },
    
    // 表单验证
    validateForm() {
      if (!this.form.type) {
        uni.showToast({
          title: '请选择活动类型',
          icon: 'none'
        });
        return false;
      }
      
      if (!this.form.title.trim()) {
        uni.showToast({
          title: '请输入活动名称',
          icon: 'none'
        });
        return false;
      }
      
      if (!this.form.startTime) {
        uni.showToast({
          title: '请选择开始时间',
          icon: 'none'
        });
        return false;
      }
      
      if (!this.form.endTime) {
        uni.showToast({
          title: '请选择结束时间',
          icon: 'none'
        });
        return false;
      }
      
      if (new Date(this.form.endTime) <= new Date(this.form.startTime)) {
        uni.showToast({
          title: '结束时间必须晚于开始时间',
          icon: 'none'
        });
        return false;
      }
      
      // 根据不同类型验证特定字段
      if (this.form.type === 'discount') {
        const hasValidCondition = this.form.conditions.some(condition => 
          condition.minAmount && condition.discountAmount && 
          parseFloat(condition.minAmount) > 0 && parseFloat(condition.discountAmount) > 0
        );
        
        if (!hasValidCondition) {
          uni.showToast({
            title: '请至少设置一个有效的优惠条件',
            icon: 'none'
          });
          return false;
        }
      } else if (this.form.type === 'coupon') {
        if (!this.form.couponAmount || parseFloat(this.form.couponAmount) <= 0) {
          uni.showToast({
            title: '请输入有效的优惠券面值',
            icon: 'none'
          });
          return false;
        }
        
        if (!this.form.totalCount || parseInt(this.form.totalCount) <= 0) {
          uni.showToast({
            title: '请输入有效的发放数量',
            icon: 'none'
          });
          return false;
        }
      } else if (this.form.type === 'special') {
        if (this.selectedGoods.length === 0) {
          uni.showToast({
            title: '请选择特价商品',
            icon: 'none'
          });
          return false;
        }
        
        if (!this.form.specialPrice || parseFloat(this.form.specialPrice) <= 0) {
          uni.showToast({
            title: '请输入有效的特价价格',
            icon: 'none'
          });
          return false;
        }
      } else if (this.form.type === 'newcomer') {
        if (this.form.discountType === 'amount') {
          if (!this.form.discountAmount || parseFloat(this.form.discountAmount) <= 0) {
            uni.showToast({
              title: '请输入有效的立减金额',
              icon: 'none'
            });
            return false;
          }
        } else if (this.form.discountType === 'percent') {
          if (!this.form.discountPercent || parseFloat(this.form.discountPercent) <= 0 || parseFloat(this.form.discountPercent) >= 10) {
            uni.showToast({
              title: '请输入有效的折扣比例（0-10之间）',
              icon: 'none'
            });
            return false;
          }
        }
      }
      
      return true;
    },
    
    // 提交表单
    submitForm() {
      if (!this.validateForm()) {
        return;
      }
      
      // 构建提交数据
      const submitData = {
        type: this.form.type,
        title: this.form.title.trim(),
        description: this.form.description.trim(),
        startTime: this.form.startTime,
        endTime: this.form.endTime
      };
      
      // 根据不同类型添加特定数据
      if (this.form.type === 'discount') {
        submitData.conditions = this.form.conditions.filter(condition => 
          condition.minAmount && condition.discountAmount
        );
        submitData.limitCount = this.form.limitCount || 1;
      } else if (this.form.type === 'coupon') {
        submitData.couponAmount = this.form.couponAmount;
        submitData.minAmount = this.form.minAmount || 0;
        submitData.totalCount = this.form.totalCount;
        submitData.limitCount = this.form.limitCount || 1;
      } else if (this.form.type === 'special') {
        submitData.goods = this.selectedGoods;
        submitData.specialPrice = this.form.specialPrice;
      } else if (this.form.type === 'newcomer') {
        submitData.discountType = this.form.discountType;
        if (this.form.discountType === 'amount') {
          submitData.discountAmount = this.form.discountAmount;
        } else {
          submitData.discountPercent = this.form.discountPercent;
        }
      }
      
      // 模拟API请求
      uni.showLoading({
        title: '创建中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        uni.showToast({
          title: '创建成功',
          icon: 'success'
        });
        
        // 延迟跳转到活动列表
        setTimeout(() => {
          uni.redirectTo({
            url: '/pages/merchant/marketing/index'
          });
        }, 1500);
      }, 1000);
    }
  }
}
</script>

<style lang="scss" scoped>
.marketing-create {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 表单区块
  .form-section {
    background-color: #fff;
    margin-bottom: 10px;
    overflow: hidden;
    
    .section-header {
      display: flex;
      align-items: center;
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
    
    .form-content {
      padding: 15px;
    }
  }
  
  // 活动类型选择
  .type-list {
    .type-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 15px;
      margin-bottom: 10px;
      border: 1px solid #eee;
      border-radius: 8px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      &.active {
        border-color: #FF9900;
        background-color: #FFF7E6;
      }
      
      .type-icon {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 50px;
        height: 50px;
        border-radius: 50%;
        margin-bottom: 10px;
        
        &.discount {
          background-color: #FF9900;
        }
        
        &.coupon {
          background-color: #1890FF;
        }
        
        &.special {
          background-color: #52C41A;
        }
        
        &.newcomer {
          background-color: #FF4D4F;
        }
      }
      
      .type-name {
        font-size: 16px;
        font-weight: bold;
        color: #333;
        margin-bottom: 5px;
      }
      
      .type-desc {
        font-size: 12px;
        color: #999;
        text-align: center;
      }
    }
  }
  
  // 表单项
  .form-item {
    margin-bottom: 15px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .form-label {
      display: block;
      font-size: 14px;
      color: #333;
      margin-bottom: 8px;
    }
    
    .form-input {
      width: 100%;
      height: 44px;
      line-height: 44px;
      padding: 0 15px;
      border: 1px solid #eee;
      border-radius: 6px;
      font-size: 14px;
    }
    
    .form-textarea {
      width: 100%;
      height: 80px;
      padding: 10px 15px;
      border: 1px solid #eee;
      border-radius: 6px;
      font-size: 14px;
    }
    
    .time-range {
      display: flex;
      align-items: center;
      
      .picker-container {
        flex: 1;
        display: flex;
        align-items: center;
        justify-content: space-between;
        height: 44px;
        padding: 0 15px;
        border: 1px solid #eee;
        border-radius: 6px;
        
        .picker-text {
          font-size: 14px;
          color: #333;
          
          &.placeholder {
            color: #999;
          }
        }
      }
      
      .time-separator {
        margin: 0 10px;
        font-size: 14px;
        color: #666;
      }
    }
    
    .condition-list {
      .condition-item {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .condition-inputs {
          display: flex;
          align-items: center;
          flex: 1;
          
          .condition-text {
            font-size: 14px;
            color: #333;
            margin: 0 5px;
          }
          
          .condition-input {
            width: 100px;
            height: 36px;
            line-height: 36px;
            padding: 0 10px;
            border: 1px solid #eee;
            border-radius: 4px;
            font-size: 14px;
          }
        }
        
        .delete-condition-btn {
          width: 24px;
          height: 24px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-left: 10px;
        }
      }
    }
    
    .add-condition-btn {
      display: flex;
      align-items: center;
      justify-content: center;
      height: 40px;
      background-color: #fff;
      color: #FF9900;
      font-size: 14px;
      border: 1px dashed #FF9900;
      border-radius: 6px;
      
      text {
        margin-left: 5px;
      }
    }
    
    .radio-item {
      display: flex;
      align-items: center;
      margin-bottom: 10px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .radio-text {
        font-size: 14px;
        color: #333;
        margin-left: 10px;
      }
    }
    
    .goods-selector {
      border: 1px solid #eee;
      border-radius: 6px;
      min-height: 44px;
      
      .selected-goods {
        padding: 10px;
        
        .goods-item {
          display: flex;
          align-items: center;
          margin-bottom: 10px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .goods-image {
            width: 40px;
            height: 40px;
            border-radius: 4px;
            margin-right: 10px;
          }
          
          .goods-name {
            flex: 1;
            font-size: 14px;
            color: #333;
          }
          
          .delete-goods-btn {
            width: 20px;
            height: 20px;
            display: flex;
            align-items: center;
            justify-content: center;
          }
        }
      }
      
      .selector-placeholder {
        display: flex;
        align-items: center;
        justify-content: space-between;
        height: 44px;
        padding: 0 15px;
        
        text {
          font-size: 14px;
          color: #999;
        }
      }
    }
  }
  
  // 提交按钮
  .submit-container {
    padding: 20px;
    
    .submit-btn {
      width: 100%;
      height: 44px;
      line-height: 44px;
      text-align: center;
      background-color: #FF9900;
      color: #fff;
      font-size: 16px;
      border-radius: 22px;
      border: none;
      
      &:disabled {
        background-color: #ccc;
      }
    }
  }
}
</style>