<template>
  <view class="order-management">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="订单管理"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
    <!-- 订单统计卡片 -->
    <view class="stats-card">
      <view class="stats-item">
        <text class="stats-value">{{ stats.pending }}</text>
        <text class="stats-label">待接单</text>
      </view>
      <view class="stats-item">
        <text class="stats-value">{{ stats.preparing }}</text>
        <text class="stats-label">制作中</text>
      </view>
      <view class="stats-item">
        <text class="stats-value">{{ stats.ready }}</text>
        <text class="stats-label">待配送</text>
      </view>
      <view class="stats-item">
        <text class="stats-value">{{ stats.delivering }}</text>
        <text class="stats-label">配送中</text>
      </view>
    </view>
    
    <!-- 订单状态标签 -->
    <view class="status-tabs">
      <scroll-view scroll-x="true" class="tab-scroll">
        <view class="tab-list">
          <view 
            class="tab-item" 
            :class="{ active: currentStatus === status.value }" 
            v-for="status in statusTabs" 
            :key="status.value"
            @click="switchStatus(status.value)"
          >
            <text class="tab-text">{{ status.label }}</text>
            <view class="tab-badge" v-if="status.count > 0">{{ status.count }}</view>
          </view>
        </view>
      </scroll-view>
    </view>
    
    <!-- 订单列表 -->
    <view class="order-list" v-if="orderList.length > 0">
      <view class="order-item" v-for="(order, index) in orderList" :key="order.id" @click="viewOrderDetail(order)">
        <view class="order-header">
          <view class="order-info">
            <text class="order-no">订单号：{{ order.orderNo }}</text>
            <text class="order-time">{{ order.createTime }}</text>
          </view>
          <view class="order-status" :class="order.status">
            <text class="status-text">{{ getStatusText(order.status) }}</text>
          </view>
        </view>
        
        <view class="order-content">
          <view class="goods-list">
            <view class="goods-item" v-for="(goods, gIndex) in order.goods" :key="gIndex">
              <image class="goods-image" :src="goods.image" mode="aspectFill"></image>
              <view class="goods-info">
                <text class="goods-name">{{ goods.name }}</text>
                <text class="goods-spec" v-if="goods.spec">{{ goods.spec }}</text>
              </view>
              <view class="goods-price">
                <text class="price">¥{{ goods.price }}</text>
                <text class="quantity">x{{ goods.quantity }}</text>
              </view>
            </view>
          </view>
          
          <view class="order-remark" v-if="order.remark">
            <text class="remark-label">备注：</text>
            <text class="remark-text">{{ order.remark }}</text>
          </view>
        </view>
        
        <view class="order-footer">
          <view class="order-total">
            <text class="total-label">共{{ getTotalQuantity(order.goods) }}件商品，合计：</text>
            <text class="total-price">¥{{ order.totalAmount }}</text>
          </view>
          <view class="order-actions">
            <button 
              class="action-btn" 
              :class="action.type" 
              v-for="(action, aIndex) in getActions(order.status)" 
              :key="aIndex"
              @click.stop="handleAction(action.type, order)"
            >
              {{ action.text }}
            </button>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <image class="empty-icon" src="/static/images/empty-order.png" mode="aspectFit"></image>
      <text class="empty-text">暂无{{ getStatusText(currentStatus) }}订单</text>
    </view>
    
    <!-- 订单操作弹窗 -->
    <uni-popup ref="actionPopup" type="bottom">
      <view class="action-popup">
        <view class="popup-header">
          <text class="popup-title">订单操作</text>
          <view class="close-btn" @click="closeActionPopup">×</view>
        </view>
        <view class="popup-content">
          <view class="action-item" @click="confirmOrder" v-if="currentAction === 'confirm'">
            <text class="action-text">确认接单</text>
          </view>
          <view class="action-item" @click="startPrepare" v-if="currentAction === 'prepare'">
            <text class="action-text">开始制作</text>
          </view>
          <view class="action-item" @click="finishPrepare" v-if="currentAction === 'ready'">
            <text class="action-text">制作完成</text>
          </view>
          <view class="action-item" @click="rejectOrder" v-if="currentAction === 'reject'">
            <text class="action-text">拒绝接单</text>
          </view>
          <view class="action-item" @click="contactCustomer" v-if="currentAction === 'contact'">
            <text class="action-text">联系顾客</text>
          </view>
        </view>
      </view>
    </uni-popup>
    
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
      // 订单统计
      stats: {
        pending: 5,
        preparing: 3,
        ready: 2,
        delivering: 8
      },
      
      // 订单状态标签
      statusTabs: [
        { label: '全部', value: 'all', count: 0 },
        { label: '待接单', value: 'pending', count: 5 },
        { label: '制作中', value: 'preparing', count: 3 },
        { label: '待配送', value: 'ready', count: 2 },
        { label: '配送中', value: 'delivering', count: 8 },
        { label: '已完成', value: 'completed', count: 42 },
        { label: '已取消', value: 'cancelled', count: 3 }
      ],
      
      // 当前选中的状态
      currentStatus: 'pending',
      
      // 订单列表
      orderList: [],
      
      // 当前操作
      currentAction: '',
      currentOrder: null,
      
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
  
  onLoad() {
    this.loadOrderList();
  },
  
  onPullDownRefresh() {
    this.loadOrderList();
    setTimeout(() => {
      uni.stopPullDownRefresh();
    }, 1000);
  },
  
  methods: {
    // 加载订单列表
    loadOrderList() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 模拟数据
        this.orderList = [
          {
            id: 1,
            orderNo: 'DD202305010001',
            status: 'pending',
            createTime: '2023-05-01 12:30:15',
            totalAmount: '58.00',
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
            address: '北京市朝阳区建国路88号SOHO现代城A座2805室'
          },
          {
            id: 2,
            orderNo: 'DD202305010002',
            status: 'pending',
            createTime: '2023-05-01 12:28:42',
            totalAmount: '45.00',
            remark: '',
            goods: [
              {
                name: '麻婆豆腐',
                image: 'https://picsum.photos/seed/mapo/100/100.jpg',
                price: '22.00',
                quantity: 2,
                spec: '标准份'
              }
            ],
            customer: {
              name: '李女士',
              phone: '139****1234'
            },
            address: '北京市海淀区中关村大街1号海龙大厦1010室'
          },
          {
            id: 3,
            orderNo: 'DD202305010003',
            status: 'preparing',
            createTime: '2023-05-01 12:15:30',
            totalAmount: '68.00',
            remark: '多放香菜',
            goods: [
              {
                name: '水煮鱼',
                image: 'https://picsum.photos/seed/shuizhu/100/100.jpg',
                price: '48.00',
                quantity: 1,
                spec: '大份'
              },
              {
                name: '蒜泥白肉',
                image: 'https://picsum.photos/seed/suanni/100/100.jpg',
                price: '20.00',
                quantity: 1,
                spec: '标准份'
              }
            ],
            customer: {
              name: '王先生',
              phone: '137****9876'
            },
            address: '北京市东城区王府井大街255号王府井百货大楼6层'
          }
        ];
        
        // 根据当前状态筛选订单
        if (this.currentStatus !== 'all') {
          this.orderList = this.orderList.filter(order => order.status === this.currentStatus);
        }
        
        uni.hideLoading();
      }, 1000);
    },
    
    // 切换订单状态
    switchStatus(status) {
      this.currentStatus = status;
      this.loadOrderList();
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
    
    // 获取商品总数量
    getTotalQuantity(goods) {
      return goods.reduce((total, item) => total + item.quantity, 0);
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
          { type: 'default', text: '联系顾客' }
        ],
        'completed': [
          { type: 'default', text: '再来一单' }
        ],
        'cancelled': [
          { type: 'default', text: '查看详情' }
        ]
      };
      return actions[status] || [];
    },
    
    // 查看订单详情
    viewOrderDetail(order) {
      uni.navigateTo({
        url: `/pages/merchant/order/detail?id=${order.id}`
      });
    },
    
    // 处理操作
    handleAction(action, order) {
      this.currentOrder = order;
      
      switch (action) {
        case 'primary':
          if (order.status === 'pending') {
            this.currentAction = 'confirm';
            this.openActionPopup();
          } else if (order.status === 'preparing') {
            this.finishPrepare();
          } else if (order.status === 'ready') {
            this.notifyDelivery();
          }
          break;
        case 'danger':
          this.currentAction = 'reject';
          this.openRejectPopup();
          break;
        case 'default':
          if (order.status === 'delivering' || order.status === 'completed') {
            this.currentAction = 'contact';
            this.openActionPopup();
          } else if (order.status === 'cancelled') {
            this.viewOrderDetail(order);
          }
          break;
      }
    },
    
    // 打开操作弹窗
    openActionPopup() {
      this.$refs.actionPopup.open();
    },
    
    // 关闭操作弹窗
    closeActionPopup() {
      this.$refs.actionPopup.close();
    },
    
    // 确认接单
    confirmOrder() {
      this.closeActionPopup();
      
      // 模拟API请求
      uni.showLoading({
        title: '处理中...'
      });
      
      setTimeout(() => {
        this.currentOrder.status = 'preparing';
        uni.hideLoading();
        uni.showToast({
          title: '接单成功',
          icon: 'success'
        });
        this.loadOrderList();
      }, 1000);
    },
    
    // 开始制作
    startPrepare() {
      this.closeActionPopup();
      
      // 模拟API请求
      uni.showLoading({
        title: '处理中...'
      });
      
      setTimeout(() => {
        this.currentOrder.status = 'preparing';
        uni.hideLoading();
        uni.showToast({
          title: '开始制作',
          icon: 'success'
        });
        this.loadOrderList();
      }, 1000);
    },
    
    // 制作完成
    finishPrepare() {
      // 模拟API请求
      uni.showLoading({
        title: '处理中...'
      });
      
      setTimeout(() => {
        this.currentOrder.status = 'ready';
        uni.hideLoading();
        uni.showToast({
          title: '制作完成',
          icon: 'success'
        });
        this.loadOrderList();
      }, 1000);
    },
    
    // 通知配送员
    notifyDelivery() {
      // 模拟API请求
      uni.showLoading({
        title: '通知中...'
      });
      
      setTimeout(() => {
        this.currentOrder.status = 'delivering';
        uni.hideLoading();
        uni.showToast({
          title: '已通知配送员',
          icon: 'success'
        });
        this.loadOrderList();
      }, 1000);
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
        this.currentOrder.status = 'cancelled';
        uni.hideLoading();
        uni.showToast({
          title: '拒单成功',
          icon: 'success'
        });
        this.loadOrderList();
      }, 1000);
    },
    
    // 联系顾客
    contactCustomer() {
      this.closeActionPopup();
      
      // 模拟拨打电话
      uni.makePhoneCall({
        phoneNumber: this.currentOrder.customer.phone,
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
    }
  }
}
</script>

<style lang="scss" scoped>
.order-management {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  // 订单统计卡片
  .stats-card {
    display: flex;
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 15px 0;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .stats-item {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .stats-value {
        font-size: 20px;
        font-weight: bold;
        color: #FF9900;
        margin-bottom: 5px;
      }
      
      .stats-label {
        font-size: 12px;
        color: #666;
      }
    }
  }
  
  // 订单状态标签
  .status-tabs {
    background-color: #fff;
    margin: 10px;
    border-radius: 10px;
    padding: 10px 0;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    
    .tab-scroll {
      white-space: nowrap;
    }
    
    .tab-list {
      display: flex;
      padding: 0 10px;
      
      .tab-item {
        position: relative;
        padding: 8px 15px;
        margin-right: 10px;
        border-radius: 20px;
        background-color: #f5f5f5;
        display: inline-flex;
        align-items: center;
        
        &.active {
          background-color: #FF9900;
          
          .tab-text {
            color: #fff;
          }
        }
        
        .tab-text {
          font-size: 14px;
          color: #333;
        }
        
        .tab-badge {
          margin-left: 5px;
          padding: 2px 5px;
          background-color: #FF3B30;
          color: #fff;
          font-size: 10px;
          border-radius: 10px;
          min-width: 16px;
          height: 16px;
          line-height: 12px;
          text-align: center;
        }
      }
    }
  }
  
  // 订单列表
  .order-list {
    padding: 10px;
    
    .order-item {
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      margin-bottom: 10px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
      
      .order-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 10px;
        
        .order-info {
          .order-no {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 3px;
          }
          
          .order-time {
            font-size: 12px;
            color: #999;
          }
        }
        
        .order-status {
          padding: 3px 8px;
          border-radius: 4px;
          
          &.pending {
            background-color: rgba(255, 153, 0, 0.1);
            
            .status-text {
              color: #FF9900;
            }
          }
          
          &.preparing {
            background-color: rgba(0, 122, 255, 0.1);
            
            .status-text {
              color: #007AFF;
            }
          }
          
          &.ready {
            background-color: rgba(52, 199, 89, 0.1);
            
            .status-text {
              color: #34C759;
            }
          }
          
          &.delivering {
            background-color: rgba(175, 82, 222, 0.1);
            
            .status-text {
              color: #AF52DE;
            }
          }
          
          &.completed {
            background-color: rgba(142, 142, 147, 0.1);
            
            .status-text {
              color: #8E8E93;
            }
          }
          
          &.cancelled {
            background-color: rgba(255, 59, 48, 0.1);
            
            .status-text {
              color: #FF3B30;
            }
          }
          
          .status-text {
            font-size: 12px;
          }
        }
      }
      
      .order-content {
        margin-bottom: 10px;
        
        .goods-list {
          .goods-item {
            display: flex;
            align-items: center;
            margin-bottom: 10px;
            
            &:last-child {
              margin-bottom: 0;
            }
            
            .goods-image {
              width: 50px;
              height: 50px;
              border-radius: 6px;
              margin-right: 10px;
            }
            
            .goods-info {
              flex: 1;
              
              .goods-name {
                display: block;
                font-size: 14px;
                color: #333;
                margin-bottom: 3px;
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
                margin-bottom: 3px;
              }
              
              .quantity {
                font-size: 12px;
                color: #999;
              }
            }
          }
        }
        
        .order-remark {
          margin-top: 10px;
          padding: 8px;
          background-color: #f8f8f8;
          border-radius: 6px;
          
          .remark-label {
            font-size: 12px;
            color: #666;
          }
          
          .remark-text {
            font-size: 12px;
            color: #333;
          }
        }
      }
      
      .order-footer {
        display: flex;
        align-items: center;
        justify-content: space-between;
        
        .order-total {
          .total-label {
            font-size: 14px;
            color: #666;
          }
          
          .total-price {
            font-size: 16px;
            font-weight: bold;
            color: #FF3B30;
          }
        }
        
        .order-actions {
          display: flex;
          
          .action-btn {
            padding: 6px 12px;
            margin-left: 10px;
            border-radius: 15px;
            font-size: 12px;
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
      }
    }
  }
  
  // 空状态
  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 50px 20px;
    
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
  
  // 操作弹窗
  .action-popup {
    background-color: #fff;
    border-radius: 10px 10px 0 0;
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
      padding: 10px 0;
      
      .action-item {
        padding: 15px;
        text-align: center;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .action-text {
          font-size: 16px;
          color: #333;
        }
      }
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