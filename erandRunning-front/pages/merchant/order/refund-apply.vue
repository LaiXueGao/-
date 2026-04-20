<template>
  <view class="refund-apply">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="申请退款"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <view class="container" v-if="orderDetail">
      <!-- 订单信息 -->
      <view class="order-info">
        <view class="info-header">
          <text class="header-title">订单信息</text>
        </view>
        <view class="info-content">
          <view class="info-item">
            <text class="info-label">订单号</text>
            <text class="info-value">{{ orderDetail.orderNo }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">下单时间</text>
            <text class="info-value">{{ orderDetail.createTime }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">订单金额</text>
            <text class="info-value amount">¥{{ orderDetail.amount }}</text>
          </view>
        </view>
      </view>
      
      <!-- 退款商品 -->
      <view class="refund-goods">
        <view class="info-header">
          <text class="header-title">退款商品</text>
        </view>
        <view class="goods-list">
          <view class="goods-item" v-for="(item, index) in orderDetail.goods" :key="index">
            <checkbox-group @change="onGoodsSelectChange">
              <label class="goods-label">
                <checkbox 
                  :value="item.id" 
                  :checked="selectedGoodsIds.includes(item.id)" 
                  color="#FF9900"
                />
                <image class="goods-image" :src="item.image" mode="aspectFill"></image>
                <view class="goods-info">
                  <text class="goods-name">{{ item.name }}</text>
                  <text class="goods-spec" v-if="item.spec">{{ item.spec }}</text>
                  <view class="goods-price-quantity">
                    <text class="goods-price">¥{{ item.price }}</text>
                    <text class="goods-quantity">x{{ item.quantity }}</text>
                  </view>
                </view>
              </label>
            </checkbox-group>
          </view>
        </view>
        <view class="refund-amount">
          <text class="amount-label">退款金额</text>
          <text class="amount-value">¥{{ calculateRefundAmount() }}</text>
        </view>
      </view>
      
      <!-- 退款原因 -->
      <view class="refund-reason">
        <view class="info-header">
          <text class="header-title">退款原因</text>
          <text class="required">*</text>
        </view>
        <view class="reason-list">
          <radio-group @change="onReasonChange">
            <label class="reason-item" v-for="(reason, index) in refundReasons" :key="index">
              <radio :value="reason.value" :checked="refundForm.reason === reason.value" color="#FF9900" />
              <text class="reason-text">{{ reason.label }}</text>
            </label>
          </radio-group>
        </view>
        <view class="reason-detail" v-if="refundForm.reason === 'other'">
          <textarea 
            v-model="refundForm.otherReason" 
            placeholder="请输入具体退款原因" 
            class="reason-textarea"
            maxlength="100"
          />
        </view>
      </view>
      
      <!-- 退款说明 -->
      <view class="refund-desc">
        <view class="info-header">
          <text class="header-title">退款说明</text>
        </view>
        <textarea 
          v-model="refundForm.description" 
          placeholder="请详细描述退款原因，有助于商家快速处理" 
          class="desc-textarea"
          maxlength="200"
        />
      </view>
      
      <!-- 上传凭证 -->
      <view class="upload-evidence">
        <view class="info-header">
          <text class="header-title">上传凭证</text>
          <text class="optional">（选填）</text>
        </view>
        <view class="upload-container">
          <view class="image-list">
            <view class="image-item" v-for="(image, index) in refundForm.images" :key="index">
              <image class="image-preview" :src="image" mode="aspectFill" @click="previewImage(image, refundForm.images)"></image>
              <view class="delete-btn" @click="deleteImage(index)">×</view>
            </view>
            <view class="upload-btn" v-if="refundForm.images.length < 6" @click="chooseImage">
              <uni-icons type="camera" size="30" color="#999"></uni-icons>
              <text class="upload-text">上传图片</text>
            </view>
          </view>
          <text class="upload-tip">最多上传6张图片，支持jpg、png格式</text>
        </view>
      </view>
      
      <!-- 联系方式 -->
      <view class="contact-info">
        <view class="info-header">
          <text class="header-title">联系方式</text>
          <text class="required">*</text>
        </view>
        <view class="contact-item">
          <text class="contact-label">手机号码</text>
          <input 
            v-model="refundForm.phone" 
            type="number" 
            placeholder="请输入手机号码" 
            class="contact-input"
            maxlength="11"
          />
        </view>
      </view>
      
      <!-- 退款协议 -->
      <view class="refund-agreement">
        <checkbox-group @change="onAgreementChange">
          <label class="agreement-item">
            <checkbox :value="'agree'" :checked="refundForm.agreement" color="#FF9900" />
            <text class="agreement-text">我已阅读并同意《退款服务协议》</text>
          </label>
        </checkbox-group>
      </view>
      
      <!-- 提交按钮 -->
      <view class="submit-container">
        <button class="submit-btn" :disabled="!canSubmit" @click="submitRefund">提交申请</button>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <image class="empty-icon" src="/static/images/empty-order.png" mode="aspectFit"></image>
      <text class="empty-text">订单不存在或已删除</text>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 订单ID
      orderId: null,
      
      // 订单详情
      orderDetail: null,
      
      // 选中的商品ID
      selectedGoodsIds: [],
      
      // 退款表单
      refundForm: {
        reason: '',
        otherReason: '',
        description: '',
        images: [],
        phone: '',
        agreement: false
      },
      
      // 退款原因选项
      refundReasons: [
        { label: '商品质量问题', value: 'quality' },
        { label: '商品描述不符', value: 'description' },
        { label: '商品损坏', value: 'damage' },
        { label: '商品少发/漏发', value: 'shortage' },
        { label: '商品错发', value: 'wrong' },
        { label: '不想要了', value: 'not_want' },
        { label: '其他原因', value: 'other' }
      ]
    }
  },
  
  computed: {
    // 是否可以提交
    canSubmit() {
      return (
        this.selectedGoodsIds.length > 0 &&
        this.refundForm.reason &&
        (this.refundForm.reason !== 'other' || this.refundForm.otherReason.trim()) &&
        this.refundForm.phone.trim() &&
        this.refundForm.agreement
      );
    }
  },
  
  onLoad(options) {
    if (options.id) {
      this.orderId = options.id;
      this.loadOrderDetail();
    }
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 加载订单详情
    loadOrderDetail() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 模拟数据
        this.orderDetail = {
          id: 1,
          orderNo: 'DD202305010001',
          createTime: '2023-05-01 12:30:15',
          amount: '58.00',
          goods: [
            {
              id: 1,
              name: '麻辣香锅套餐',
              spec: '微辣',
              price: '38.00',
              quantity: 1,
              image: 'https://picsum.photos/seed/goods1/100/100.jpg'
            },
            {
              id: 2,
              name: '可乐',
              spec: '中杯',
              price: '10.00',
              quantity: 2,
              image: 'https://picsum.photos/seed/goods2/100/100.jpg'
            }
          ]
        };
        
        // 默认选中所有商品
        this.selectedGoodsIds = this.orderDetail.goods.map(item => item.id);
        
        uni.hideLoading();
      }, 1000);
    },
    
    // 商品选择变化
    onGoodsSelectChange(e) {
      this.selectedGoodsIds = e.detail.value;
    },
    
    // 退款原因选择
    onReasonChange(e) {
      this.refundForm.reason = e.detail.value;
    },
    
    // 协议选择
    onAgreementChange(e) {
      this.refundForm.agreement = e.detail.value.length > 0;
    },
    
    // 计算退款金额
    calculateRefundAmount() {
      if (!this.orderDetail || this.selectedGoodsIds.length === 0) {
        return '0.00';
      }
      
      let totalAmount = 0;
      this.orderDetail.goods.forEach(item => {
        if (this.selectedGoodsIds.includes(item.id)) {
          totalAmount += parseFloat(item.price) * item.quantity;
        }
      });
      
      return totalAmount.toFixed(2);
    },
    
    // 选择图片
    chooseImage() {
      uni.chooseImage({
        count: 6 - this.refundForm.images.length,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.refundForm.images = [...this.refundForm.images, ...res.tempFilePaths];
        }
      });
    },
    
    // 预览图片
    previewImage(current, urls) {
      uni.previewImage({
        current: current,
        urls: urls
      });
    },
    
    // 删除图片
    deleteImage(index) {
      this.refundForm.images.splice(index, 1);
    },
    
    // 提交退款申请
    submitRefund() {
      if (!this.canSubmit) {
        return;
      }
      
      // 表单验证
      if (!/^1[3-9]\d{9}$/.test(this.refundForm.phone)) {
        uni.showToast({
          title: '请输入正确的手机号码',
          icon: 'none'
        });
        return;
      }
      
      // 构建退款数据
      const refundData = {
        orderId: this.orderId,
        goodsIds: this.selectedGoodsIds,
        reason: this.refundForm.reason,
        otherReason: this.refundForm.otherReason,
        description: this.refundForm.description,
        images: this.refundForm.images,
        phone: this.refundForm.phone,
        amount: this.calculateRefundAmount()
      };
      
      // 模拟API请求
      uni.showLoading({
        title: '提交中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        uni.showToast({
          title: '提交成功',
          icon: 'success'
        });
        
        // 延迟跳转到退款列表
        setTimeout(() => {
          uni.redirectTo({
            url: '/pages/merchant/order/refund'
          });
        }, 1500);
      }, 1000);
    }
  }
}
</script>

<style lang="scss" scoped>
.refund-apply {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 信息卡片通用样式
  .order-info,
  .refund-goods,
  .refund-reason,
  .refund-desc,
  .upload-evidence,
  .contact-info {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    overflow: hidden;
    
    .info-header {
      display: flex;
      align-items: center;
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .header-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .required {
        color: #FF3B30;
        margin-left: 4px;
      }
      
      .optional {
        font-size: 14px;
        color: #999;
        margin-left: 4px;
      }
    }
    
    .info-content {
      padding: 15px;
    }
  }
  
  // 订单信息
  .order-info {
    .info-item {
      display: flex;
      align-items: center;
      margin-bottom: 10px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .info-label {
        flex: 1;
        font-size: 14px;
        color: #666;
      }
      
      .info-value {
        flex: 2;
        font-size: 14px;
        color: #333;
        text-align: right;
        
        &.amount {
          font-size: 16px;
          font-weight: bold;
          color: #FF3B30;
        }
      }
    }
  }
  
  // 退款商品
  .refund-goods {
    .goods-list {
      .goods-item {
        padding: 10px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .goods-label {
          display: flex;
          align-items: center;
        }
        
        .goods-image {
          width: 60px;
          height: 60px;
          border-radius: 6px;
          margin-left: 10px;
        }
        
        .goods-info {
          flex: 1;
          margin-left: 10px;
          
          .goods-name {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 5px;
          }
          
          .goods-spec {
            display: block;
            font-size: 12px;
            color: #999;
            margin-bottom: 5px;
          }
          
          .goods-price-quantity {
            display: flex;
            justify-content: space-between;
            
            .goods-price {
              font-size: 14px;
              color: #FF3B30;
            }
            
            .goods-quantity {
              font-size: 14px;
              color: #999;
            }
          }
        }
      }
    }
    
    .refund-amount {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 15px;
      border-top: 1px solid #f0f0f0;
      
      .amount-label {
        font-size: 16px;
        color: #333;
      }
      
      .amount-value {
        font-size: 18px;
        font-weight: bold;
        color: #FF3B30;
      }
    }
  }
  
  // 退款原因
  .refund-reason {
    .reason-list {
      padding: 15px;
      
      .reason-item {
        display: flex;
        align-items: center;
        margin-bottom: 15px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .reason-text {
          margin-left: 10px;
          font-size: 14px;
          color: #333;
        }
      }
    }
    
    .reason-detail {
      padding: 0 15px 15px;
      
      .reason-textarea {
        width: 100%;
        padding: 10px;
        border: 1px solid #eee;
        border-radius: 6px;
        font-size: 14px;
      }
    }
  }
  
  // 退款说明
  .refund-desc {
    .desc-textarea {
      width: 100%;
      height: 100px;
      padding: 10px;
      border: 1px solid #eee;
      border-radius: 6px;
      font-size: 14px;
    }
  }
  
  // 上传凭证
  .upload-evidence {
    .upload-container {
      padding: 15px;
      
      .image-list {
        display: flex;
        flex-wrap: wrap;
        
        .image-item {
          position: relative;
          width: 80px;
          height: 80px;
          margin-right: 10px;
          margin-bottom: 10px;
          
          .image-preview {
            width: 100%;
            height: 100%;
            border-radius: 6px;
          }
          
          .delete-btn {
            position: absolute;
            top: -5px;
            right: -5px;
            width: 20px;
            height: 20px;
            line-height: 20px;
            text-align: center;
            background-color: rgba(0, 0, 0, 0.5);
            color: #fff;
            border-radius: 50%;
            font-size: 14px;
          }
        }
        
        .upload-btn {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          width: 80px;
          height: 80px;
          border: 1px dashed #ddd;
          border-radius: 6px;
          
          .upload-text {
            font-size: 12px;
            color: #999;
            margin-top: 5px;
          }
        }
      }
      
      .upload-tip {
        display: block;
        font-size: 12px;
        color: #999;
        margin-top: 10px;
      }
    }
  }
  
  // 联系方式
  .contact-info {
    .contact-item {
      display: flex;
      align-items: center;
      padding: 15px;
      
      .contact-label {
        width: 80px;
        font-size: 14px;
        color: #666;
      }
      
      .contact-input {
        flex: 1;
        height: 40px;
        line-height: 40px;
        padding: 0 10px;
        border: 1px solid #eee;
        border-radius: 6px;
        font-size: 14px;
      }
    }
  }
  
  // 退款协议
  .refund-agreement {
    padding: 15px;
    margin: 10px;
    background-color: #fff;
    border-radius: 10px;
    
    .agreement-item {
      display: flex;
      align-items: center;
      
      .agreement-text {
        margin-left: 10px;
        font-size: 14px;
        color: #333;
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
  
  // 空状态
  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 100px 20px;
    
    .empty-icon {
      width: 120px;
      height: 120px;
      margin-bottom: 20px;
    }
    
    .empty-text {
      font-size: 16px;
      color: #999;
    }
  }
}
</style>