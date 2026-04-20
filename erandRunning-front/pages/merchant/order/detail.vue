<template>
  <view class="order-detail">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="订单详情"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <view class="container" v-if="orderDetail">
      <!-- 订单状态卡片 -->
      <view class="status-card" :class="orderDetail.status">
        <view class="status-icon">
          <uni-icons :type="getStatusIcon(orderDetail.status)" size="40" color="#FFFFFF"></uni-icons>
        </view>
        <view class="status-info">
          <text class="status-text">{{ getStatusText(orderDetail.status) }}</text>
          <text class="status-desc" v-if="orderDetail.statusDesc">{{ orderDetail.statusDesc }}</text>
        </view>
      </view>
      
      <!-- 配送信息 -->
      <view class="delivery-info" v-if="orderDetail.status !== 'pending' && orderDetail.status !== 'cancelled'">
        <view class="info-header">
          <text class="header-title">配送信息</text>
        </view>
        <view class="info-content">
          <view class="delivery-address">
            <view class="address-icon">
              <uni-icons type="location" size="20" color="#FF9900"></uni-icons>
            </view>
            <view class="address-info">
              <text class="address-name">{{ orderDetail.customer.name }} {{ orderDetail.customer.phone }}</text>
              <text class="address-detail">{{ orderDetail.address }}</text>
            </view>
          </view>
          
          <view class="delivery-time" v-if="orderDetail.deliveryTime">
            <view class="time-icon">
              <uni-icons type="calendar" size="20" color="#FF9900"></uni-icons>
            </view>
            <view class="time-info">
              <text class="time-label">预计送达时间</text>
              <text class="time-value">{{ orderDetail.deliveryTime }}</text>
            </view>
          </view>
          
          <view class="delivery-person" v-if="orderDetail.deliveryPerson">
            <view class="person-icon">
              <uni-icons type="person" size="20" color="#FF9900"></uni-icons>
            </view>
            <view class="person-info">
              <text class="person-name">{{ orderDetail.deliveryPerson.name }}</text>
              <text class="person-phone">{{ orderDetail.deliveryPerson.phone }}</text>
            </view>
            <view class="person-actions">
              <button class="contact-btn" @click="callDeliveryPerson">联系配送员</button>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 订单信息 -->
      <view class="order-info">
        <view class="info-header">
          <text class="header-title">订单信息</text>
        </view>
        <view class="info-content">
          <view class="info-item">
            <text class="info-label">订单号</text>
            <text class="info-value">{{ orderDetail.orderNo }}</text>
            <button class="copy-btn" @click="copyOrderNo">复制</button>
          </view>
          <view class="info-item">
            <text class="info-label">下单时间</text>
            <text class="info-value">{{ orderDetail.createTime }}</text>
          </view>
          <view class="info-item" v-if="orderDetail.payTime">
            <text class="info-label">支付时间</text>
            <text class="info-value">{{ orderDetail.payTime }}</text>
          </view>
          <view class="info-item" v-if="orderDetail.confirmTime">
            <text class="info-label">接单时间</text>
            <text class="info-value">{{ orderDetail.confirmTime }}</text>
          </view>
          <view class="info-item" v-if="orderDetail.readyTime">
            <text class="info-label">制作完成时间</text>
            <text class="info-value">{{ orderDetail.readyTime }}</text>
          </view>
          <view class="info-item" v-if="orderDetail.pickupTime">
            <text class="info-label">取餐时间</text>
            <text class="info-value">{{ orderDetail.pickupTime }}</text>
          </view>
          <view class="info-item" v-if="orderDetail.completeTime">
            <text class="info-label">送达时间</text>
            <text class="info-value">{{ orderDetail.completeTime }}</text>
          </view>
        </view>
      </view>
      
      <!-- 商品信息 -->
      <view class="goods-info">
        <view class="info-header">
          <text class="header-title">商品信息</text>
        </view>
        <view class="info-content">
          <view class="goods-item" v-for="(goods, index) in orderDetail.goods" :key="index">
            <image class="goods-image" :src="goods.image" mode="aspectFill"></image>
            <view class="goods-detail">
              <text class="goods-name">{{ goods.name }}</text>
              <text class="goods-spec" v-if="goods.spec">{{ goods.spec }}</text>
            </view>
            <view class="goods-price">
              <text class="price">¥{{ goods.price }}</text>
              <text class="quantity">x{{ goods.quantity }}</text>
            </view>
          </view>
          
          <view class="order-remark" v-if="orderDetail.remark">
            <text class="remark-label">备注</text>
            <text class="remark-text">{{ orderDetail.remark }}</text>
          </view>
        </view>
      </view>
      
      <!-- 费用明细 -->
      <view class="price-info">
        <view class="info-header">
          <text class="header-title">费用明细</text>
        </view>
        <view class="info-content">
          <view class="price-item">
            <text class="price-label">商品金额</text>
            <text class="price-value">¥{{ orderDetail.goodsAmount }}</text>
          </view>
          <view class="price-item" v-if="orderDetail.packagingFee > 0">
            <text class="price-label">包装费</text>
            <text class="price-value">¥{{ orderDetail.packagingFee }}</text>
          </view>
          <view class="price-item" v-if="orderDetail.deliveryFee > 0">
            <text class="price-label">配送费</text>
            <text class="price-value">¥{{ orderDetail.deliveryFee }}</text>
          </view>
          <view class="price-item" v-if="orderDetail.discountAmount > 0">
            <text class="price-label">优惠金额</text>
            <text class="price-value">-¥{{ orderDetail.discountAmount }}</text>
          </view>
          <view class="price-total">
            <text class="total-label">实付金额</text>
            <text class="total-value">¥{{ orderDetail.totalAmount }}</text>
          </view>
        </view>
      </view>
      
      <!-- 订单操作 -->
      <view class="order-actions" v-if="getActions(orderDetail.status).length > 0">
        <button 
          class="action-btn" 
          :class="action.type" 
          v-for="(action, index) in getActions(orderDetail.status)" 
          :key="index"
          @click="handleAction(action.type, orderDetail)"
        >
          {{ action.text }}
        </button>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <image class="empty-icon" src="/static/images/empty-order.png" mode="aspectFit"></image>
      <text class="empty-text">订单不存在或已删除</text>
    </view>
    
    <!-- 拒单原因弹窗 -->
    <uni-popup ref="rejectPopup" type="center">
      <view class="reject-popup">
        <view class="popup-header">
          <text class="popup-title">拒绝接单</text>
          <view class="close-btn" @click="closeRejectPopup">×</view>
        </view>
        <view class="popup-content">
          <view class="form-item">
            <text class="form-label">拒绝原因</text>
            <radio-group @change="onRejectReasonChange">
              <label class="radio-item" v-for="(reason, index) in rejectReasons" :key="index">
                <radio :value="reason.value" :checked="rejectForm.reason === reason.value" color="#FF9900" />
                <text class="radio-text">{{ reason.label }}</text>
              </label>
            </radio-group>
          </view>
          <view class="form-item" v-if="rejectForm.reason === 'other'">
            <text class="form-label">请输入具体原因</text>
            <textarea 
              v-model="rejectForm.otherReason" 
              placeholder="请输入拒绝原因" 
              class="form-textarea"
              maxlength="100"
            />
          </view>
        </view>
        <view class="popup-footer">
          <button class="popup-btn cancel" @click="closeRejectPopup">取消</button>
          <button class="popup-btn confirm" @click="submitReject">确认拒绝</button>
        </view>
      </view>
    </uni-popup>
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
      
      // 拒单表单
      rejectForm: {
        reason: '',
        otherReason: ''
      },
      
      // 拒单原因选项
      rejectReasons: [
        { label: '商品已售罄', value: 'sold_out' },
        { label: '店铺已打烊', value: 'closed' },
        { label: '距离太远无法配送', value: 'too_far' },
        { label: '其他原因', value: 'other' }
      ]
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
          status: 'preparing',
          statusDesc: '商家正在准备您的餐品',
          createTime: '2023-05-01 12:30:15',
          payTime: '2023-05-01 12:30:45',
          confirmTime: '2023-05-01 12:31:20',
          deliveryTime: '预计 13:00 送达',
          totalAmount: '58.00',
          goodsAmount: '56.00',
          packagingFee: '2.00',
          deliveryFee: '0.00',
          discountAmount: '0.00',
          remark: '少放辣，谢谢',
          goods: [
            {
              name: '宫保鸡丁',
              image: 'https://picsum.photos/seed/gongbao/100/100.jpg',
              price: '28.00',
              quantity: 1,
              spec: '大份'
            },
            {
              name: '鱼香肉丝',
              image: 'https://picsum.photos/seed/yuxiang/100/100.jpg',
              price: '30.00',
              quantity: 1,
              spec: '标准份'
            }
          ],
          customer: {
            name: '张先生',
            phone: '138****5678'
          },
          address: '北京市朝阳区建国路88号SOHO现代城A座2805室',
          deliveryPerson: {
            name: '李配送员',
            phone: '139****1234'
          }
        };
        
        uni.hideLoading();
      }, 1000);
    },
    
    // 获取状态图标
    getStatusIcon(status) {
      const iconMap = {
        'pending': 'time',
        'preparing': 'loop',
        'ready': 'checkmarkempty',
        'delivering': 'paperplane',
        'completed': 'checkmarkempty',
        'cancelled': 'closeempty'
      };
      return iconMap[status] || 'help';
    },
    
    // 获取状态文本
    getStatusText(status) {
      const statusMap = {
        'pending': '待接单',
        'preparing': '制作中',
        'ready': '待配送',
        'delivering': '配送中',
        'completed': '已完成',
        'cancelled': '已取消'
      };
      return statusMap[status] || status;
    },
    
    // 获取操作按钮
    getActions(status) {
      const actions = {
        'pending': [
          { type: 'primary', text: '接单' },
          { type: 'danger', text: '拒单' }
        ],
        'preparing': [
          { type: 'primary', text: '制作完成' }
        ],
        'ready': [
          { type: 'primary', text: '通知配送员' }
        ],
        'delivering': [
          { type: 'default', text: '联系顾客' },
          { type: 'default', text: '联系配送员' }
        ],
        'completed': [
          { type: 'default', text: '再来一单' }
        ],
        'cancelled': []
      };
      return actions[status] || [];
    },
    
    // 处理操作
    handleAction(action, order) {
      switch (action) {
        case 'primary':
          if (order.status === 'pending') {
            this.confirmOrder();
          } else if (order.status === 'preparing') {
            this.finishPrepare();
          } else if (order.status === 'ready') {
            this.notifyDelivery();
          }
          break;
        case 'danger':
          this.openRejectPopup();
          break;
        case 'default':
          if (order.status === 'delivering') {
            this.contactCustomer();
          } else if (order.status === 'completed') {
            this.reorder();
          }
          break;
      }
    },
    
    // 确认接单
    confirmOrder() {
      // 模拟API请求
      uni.showLoading({
        title: '处理中...'
      });
      
      setTimeout(() => {
        this.orderDetail.status = 'preparing';
        this.orderDetail.statusDesc = '商家正在准备您的餐品';
        this.orderDetail.confirmTime = '2023-05-01 12:31:20';
        uni.hideLoading();
        uni.showToast({
          title: '接单成功',
          icon: 'success'
        });
      }, 1000);
    },
    
    // 制作完成
    finishPrepare() {
      // 模拟API请求
      uni.showLoading({
        title: '处理中...'
      });
      
      setTimeout(() => {
        this.orderDetail.status = 'ready';
        this.orderDetail.statusDesc = '等待配送员取餐';
        this.orderDetail.readyTime = '2023-05-01 12:45:30';
        uni.hideLoading();
        uni.showToast({
          title: '制作完成',
          icon: 'success'
        });
      }, 1000);
    },
    
    // 通知配送员
    notifyDelivery() {
      // 模拟API请求
      uni.showLoading({
        title: '通知中...'
      });
      
      setTimeout(() => {
        this.orderDetail.status = 'delivering';
        this.orderDetail.statusDesc = '配送员正在配送中';
        this.orderDetail.pickupTime = '2023-05-01 12:50:15';
        uni.hideLoading();
        uni.showToast({
          title: '已通知配送员',
          icon: 'success'
        });
      }, 1000);
    },
    
    // 联系顾客
    contactCustomer() {
      // 模拟拨打电话
      uni.makePhoneCall({
        phoneNumber: this.orderDetail.customer.phone,
        success: () => {
          console.log('拨打电话成功');
        },
        fail: () => {
          uni.showToast({
            title: '拨打电话失败',
            icon: 'none'
          });
        }
      });
    },
    
    // 联系配送员
    callDeliveryPerson() {
      // 模拟拨打电话
      uni.makePhoneCall({
        phoneNumber: this.orderDetail.deliveryPerson.phone,
        success: () => {
          console.log('拨打电话成功');
        },
        fail: () => {
          uni.showToast({
            title: '拨打电话失败',
            icon: 'none'
          });
        }
      });
    },
    
    // 再来一单
    reorder() {
      uni.showToast({
        title: '功能开发中',
        icon: 'none'
      });
    },
    
    // 复制订单号
    copyOrderNo() {
      uni.setClipboardData({
        data: this.orderDetail.orderNo,
        success: () => {
          uni.showToast({
            title: '复制成功',
            icon: 'success'
          });
        }
      });
    },
    
    // 打开拒单弹窗
    openRejectPopup() {
      this.$refs.rejectPopup.open();
    },
    
    // 关闭拒单弹窗
    closeRejectPopup() {
      this.$refs.rejectPopup.close();
      this.rejectForm = {
        reason: '',
        otherReason: ''
      };
    },
    
    // 拒单原因选择
    onRejectReasonChange(e) {
      this.rejectForm.reason = e.detail.value;
    },
    
    // 提交拒单
    submitReject() {
      if (!this.rejectForm.reason) {
        uni.showToast({
          title: '请选择拒单原因',
          icon: 'none'
        });
        return;
      }
      
      if (this.rejectForm.reason === 'other' && !this.rejectForm.otherReason.trim()) {
        uni.showToast({
          title: '请输入具体原因',
          icon: 'none'
        });
        return;
      }
      
      this.closeRejectPopup();
      
      // 模拟API请求
      uni.showLoading({
        title: '处理中...'
      });
      
      setTimeout(() => {
        this.orderDetail.status = 'cancelled';
        this.orderDetail.statusDesc = '订单已取消';
        uni.hideLoading();
        uni.showToast({
          title: '拒单成功',
          icon: 'success'
        });
      }, 1000);
    }
  }
}
</script>

<style lang="scss" scoped>
.order-detail {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 订单状态卡片
  .status-card {
    display: flex;
    align-items: center;
    padding: 20px 15px;
    margin: 10px;
    border-radius: 10px;
    
    &.pending {
      background-color: #FF9900;
    }
    
    &.preparing {
      background-color: #007AFF;
    }
    
    &.ready {
      background-color: #34C759;
    }
    
    &.delivering {
      background-color: #AF52DE;
    }
    
    &.completed {
      background-color: #8E8E93;
    }
    
    &.cancelled {
      background-color: #FF3B30;
    }
    
    .status-icon {
      margin-right: 15px;
    }
    
    .status-info {
      flex: 1;
      
      .status-text {
        display: block;
        font-size: 18px;
        font-weight: bold;
        color: #fff;
        margin-bottom: 5px;
      }
      
      .status-desc {
        font-size: 14px;
        color: rgba(255, 255, 255, 0.8);
      }
    }
  }
  
  // 信息卡片通用样式
  .delivery-info,
  .order-info,
  .goods-info,
  .price-info {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    overflow: hidden;
    
    .info-header {
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .header-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
    
    .info-content {
      padding: 15px;
    }
  }
  
  // 配送信息
  .delivery-info {
    .delivery-address,
    .delivery-time,
    .delivery-person {
      display: flex;
      align-items: flex-start;
      margin-bottom: 15px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .address-icon,
      .time-icon,
      .person-icon {
        margin-right: 10px;
        margin-top: 2px;
      }
      
      .address-info,
      .time-info,
      .person-info {
        flex: 1;
        
        .address-name,
        .time-label,
        .person-name {
          display: block;
          font-size: 14px;
          color: #333;
          margin-bottom: 5px;
        }
        
        .address-detail,
        .time-value,
        .person-phone {
          font-size: 14px;
          color: #666;
        }
      }
      
      .person-actions {
        .contact-btn {
          padding: 5px 10px;
          background-color: #FF9900;
          color: #fff;
          font-size: 12px;
          border-radius: 15px;
          border: none;
        }
      }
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
      }
      
      .copy-btn {
        margin-left: 10px;
        padding: 3px 8px;
        background-color: #f5f5f5;
        color: #666;
        font-size: 12px;
        border-radius: 4px;
        border: none;
      }
    }
  }
  
  // 商品信息
  .goods-info {
    .goods-item {
      display: flex;
      align-items: center;
      margin-bottom: 15px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .goods-image {
        width: 60px;
        height: 60px;
        border-radius: 6px;
        margin-right: 10px;
      }
      
      .goods-detail {
        flex: 1;
        
        .goods-name {
          display: block;
          font-size: 14px;
          color: #333;
          margin-bottom: 5px;
        }
        
        .goods-spec {
          font-size: 12px;
          color: #999;
        }
      }
      
      .goods-price {
        text-align: right;
        
        .price {
          display: block;
          font-size: 14px;
          color: #333;
          margin-bottom: 5px;
        }
        
        .quantity {
          font-size: 12px;
          color: #999;
        }
      }
    }
    
    .order-remark {
      margin-top: 15px;
      padding: 10px;
      background-color: #f8f8f8;
      border-radius: 6px;
      
      .remark-label {
        display: block;
        font-size: 12px;
        color: #666;
        margin-bottom: 5px;
      }
      
      .remark-text {
        font-size: 14px;
        color: #333;
      }
    }
  }
  
  // 费用明细
  .price-info {
    .price-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 10px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .price-label {
        font-size: 14px;
        color: #666;
      }
      
      .price-value {
        font-size: 14px;
        color: #333;
      }
    }
    
    .price-total {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-top: 10px;
      padding-top: 10px;
      border-top: 1px solid #f0f0f0;
      
      .total-label {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .total-value {
        font-size: 18px;
        font-weight: bold;
        color: #FF3B30;
      }
    }
  }
  
  // 订单操作
  .order-actions {
    display: flex;
    padding: 15px;
    margin: 10px;
    background-color: #fff;
    border-radius: 10px;
    
    .action-btn {
      flex: 1;
      height: 40px;
      line-height: 40px;
      text-align: center;
      border-radius: 20px;
      font-size: 14px;
      margin: 0 5px;
      border: none;
      
      &.primary {
        background-color: #FF9900;
        color: #fff;
      }
      
      &.danger {
        background-color: #FF3B30;
        color: #fff;
      }
      
      &.default {
        background-color: #f5f5f5;
        color: #666;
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
  
  // 拒单弹窗
  .reject-popup {
    width: 320px;
    background-color: #fff;
    border-radius: 10px;
    overflow: hidden;
    
    .popup-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .popup-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      
      .close-btn {
        width: 24px;
        height: 24px;
        line-height: 24px;
        text-align: center;
        font-size: 20px;
        color: #999;
      }
    }
    
    .popup-content {
      padding: 15px;
      max-height: 300px;
      overflow-y: auto;
      
      .form-item {
        margin-bottom: 15px;
        
        .form-label {
          display: block;
          font-size: 14px;
          color: #333;
          margin-bottom: 8px;
        }
        
        .radio-item {
          display: flex;
          align-items: center;
          margin-bottom: 10px;
          
          .radio-text {
            margin-left: 10px;
            font-size: 14px;
            color: #333;
          }
        }
        
        .form-textarea {
          width: 100%;
          height: 80px;
          padding: 10px;
          border: 1px solid #eee;
          border-radius: 6px;
          font-size: 14px;
        }
      }
    }
    
    .popup-footer {
      display: flex;
      padding: 15px;
      border-top: 1px solid #f0f0f0;
      
      .popup-btn {
        flex: 1;
        height: 40px;
        line-height: 40px;
        text-align: center;
        border-radius: 20px;
        font-size: 14px;
        margin: 0 5px;
        
        &.cancel {
          background-color: #f5f5f5;
          color: #666;
          border: 1px solid #ddd;
        }
        
        &.confirm {
          background-color: #FF9900;
          color: #fff;
        }
      }
    }
  }
}
</style>