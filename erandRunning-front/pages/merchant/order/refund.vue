<template>
  <view class="refund-management">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="退款管理"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    />
    
    <!-- 退款统计卡片 -->
    <view class="stats-card">
      <view class="stats-item">
        <text class="stats-value">{{ stats.pending }}</text>
        <text class="stats-label">待处理</text>
      </view>
      <view class="stats-item">
        <text class="stats-value">{{ stats.processing }}</text>
        <text class="stats-label">处理中</text>
      </view>
      <view class="stats-item">
        <text class="stats-value">{{ stats.approved }}</text>
        <text class="stats-label">已同意</text>
      </view>
      <view class="stats-item">
        <text class="stats-value">{{ stats.rejected }}</text>
        <text class="stats-label">已拒绝</text>
      </view>
    </view>
    
    <!-- 退款状态标签 -->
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
    
    <!-- 退款列表 -->
    <view class="refund-list" v-if="refundList.length > 0">
      <view class="refund-item" v-for="(refund, index) in refundList" :key="refund.id" @click="viewRefundDetail(refund)">
        <view class="refund-header">
          <view class="refund-info">
            <text class="refund-no">退款单号：{{ refund.refundNo }}</text>
            <text class="refund-time">{{ refund.createTime }}</text>
          </view>
          <view class="refund-status" :class="refund.status">
            <text class="status-text">{{ getStatusText(refund.status) }}</text>
          </view>
        </view>
        
        <view class="refund-content">
          <view class="order-info">
            <text class="order-no">订单号：{{ refund.orderNo }}</text>
            <text class="order-time">下单时间：{{ refund.orderTime }}</text>
          </view>
          
          <view class="refund-reason">
            <text class="reason-label">退款原因：</text>
            <text class="reason-text">{{ refund.reason }}</text>
          </view>
          
          <view class="refund-amount">
            <text class="amount-label">退款金额：</text>
            <text class="amount-value">¥{{ refund.amount }}</text>
          </view>
        </view>
        
        <view class="refund-footer">
          <view class="refund-customer">
            <text class="customer-label">申请人：</text>
            <text class="customer-name">{{ refund.customer.name }}</text>
          </view>
          <view class="refund-actions">
            <button 
              class="action-btn" 
              :class="action.type" 
              v-for="(action, aIndex) in getActions(refund.status)" 
              :key="aIndex"
              @click.stop="handleAction(action.type, refund)"
            >
              {{ action.text }}
            </button>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <image class="empty-icon" src="/static/images/empty-refund.png" mode="aspectFit"></image>
      <text class="empty-text">暂无{{ getStatusText(currentStatus) }}退款申请</text>
    </view>
    
    <!-- 退款处理弹窗 -->
    <uni-popup ref="actionPopup" type="bottom">
      <view class="action-popup">
        <view class="popup-header">
          <text class="popup-title">退款处理</text>
          <view class="close-btn" @click="closeActionPopup">×</view>
        </view>
        <view class="popup-content">
          <view class="action-item" @click="approveRefund" v-if="currentAction === 'approve'">
            <text class="action-text">同意退款</text>
          </view>
          <view class="action-item" @click="rejectRefund" v-if="currentAction === 'reject'">
            <text class="action-text">拒绝退款</text>
          </view>
          <view class="action-item" @click="contactCustomer" v-if="currentAction === 'contact'">
            <text class="action-text">联系顾客</text>
          </view>
        </view>
      </view>
    </uni-popup>
    
    <!-- 拒绝退款弹窗 -->
    <uni-popup ref="rejectPopup" type="center">
      <view class="reject-popup">
        <view class="popup-header">
          <text class="popup-title">拒绝退款</text>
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
      // 退款统计
      stats: {
        pending: 3,
        processing: 2,
        approved: 5,
        rejected: 1
      },
      
      // 退款状态标签
      statusTabs: [
        { label: '全部', value: 'all', count: 0 },
        { label: '待处理', value: 'pending', count: 3 },
        { label: '处理中', value: 'processing', count: 2 },
        { label: '已同意', value: 'approved', count: 5 },
        { label: '已拒绝', value: 'rejected', count: 1 },
        { label: '已完成', value: 'completed', count: 12 }
      ],
      
      // 当前选中的状态
      currentStatus: 'pending',
      
      // 退款列表
      refundList: [],
      
      // 当前操作
      currentAction: '',
      currentRefund: null,
      
      // 拒单表单
      rejectForm: {
        reason: '',
        otherReason: ''
      },
      
      // 拒绝退款原因选项
      rejectReasons: [
        { label: '商品已送达，不符合退款条件', value: 'delivered' },
        { label: '超过退款时限', value: 'timeout' },
        { label: '退款原因不成立', value: 'invalid' },
        { label: '其他原因', value: 'other' }
      ]
    }
  },
  
  onLoad() {
    this.loadRefundList();
  },
  
  onPullDownRefresh() {
    this.loadRefundList();
    setTimeout(() => {
      uni.stopPullDownRefresh();
    }, 1000);
  },
  
  methods: {
    // 加载退款列表
    loadRefundList() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 模拟数据
        this.refundList = [
          {
            id: 1,
            refundNo: 'TK202305010001',
            orderNo: 'DD202305010001',
            status: 'pending',
            createTime: '2023-05-01 14:30:15',
            orderTime: '2023-05-01 12:30:15',
            amount: '58.00',
            reason: '商品质量问题',
            customer: {
              name: '张先生',
              phone: '138****5678'
            }
          },
          {
            id: 2,
            refundNo: 'TK202305010002',
            orderNo: 'DD202305010003',
            status: 'pending',
            createTime: '2023-05-01 15:20:42',
            orderTime: '2023-05-01 12:15:30',
            amount: '68.00',
            reason: '送餐超时',
            customer: {
              name: '王先生',
              phone: '137****9876'
            }
          },
          {
            id: 3,
            refundNo: 'TK202305010003',
            orderNo: 'DD202305010005',
            status: 'processing',
            createTime: '2023-05-01 13:45:20',
            orderTime: '2023-05-01 11:20:10',
            amount: '45.00',
            reason: '商品错发',
            customer: {
              name: '李女士',
              phone: '139****1234'
            }
          }
        ];
        
        // 根据当前状态筛选退款
        if (this.currentStatus !== 'all') {
          this.refundList = this.refundList.filter(refund => refund.status === this.currentStatus);
        }
        
        uni.hideLoading();
      }, 1000);
    },
    
    // 切换退款状态
    switchStatus(status) {
      this.currentStatus = status;
      this.loadRefundList();
    },
    
    // 获取状态文本
    getStatusText(status) {
      const statusMap = {
        'pending': '待处理',
        'processing': '处理中',
        'approved': '已同意',
        'rejected': '已拒绝',
        'completed': '已完成'
      };
      return statusMap[status] || status;
    },
    
    // 获取操作按钮
    getActions(status) {
      const actions = {
        'pending': [
          { type: 'primary', text: '同意退款' },
          { type: 'danger', text: '拒绝退款' }
        ],
        'processing': [
          { type: 'default', text: '联系顾客' }
        ],
        'approved': [
          { type: 'default', text: '查看详情' }
        ],
        'rejected': [
          { type: 'default', text: '查看详情' }
        ],
        'completed': [
          { type: 'default', text: '查看详情' }
        ]
      };
      return actions[status] || [];
    },
    
    // 查看退款详情
    viewRefundDetail(refund) {
      uni.navigateTo({
        url: `/pages/merchant/order/refund-detail?id=${refund.id}`
      });
    },
    
    // 处理操作
    handleAction(action, refund) {
      this.currentRefund = refund;
      
      switch (action) {
        case 'primary':
          this.currentAction = 'approve';
          this.openActionPopup();
          break;
        case 'danger':
          this.currentAction = 'reject';
          this.openRejectPopup();
          break;
        case 'default':
          if (refund.status === 'processing') {
            this.currentAction = 'contact';
            this.openActionPopup();
          } else {
            this.viewRefundDetail(refund);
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
    
    // 同意退款
    approveRefund() {
      this.closeActionPopup();
      
      // 模拟API请求
      uni.showLoading({
        title: '处理中...'
      });
      
      setTimeout(() => {
        this.currentRefund.status = 'approved';
        uni.hideLoading();
        uni.showToast({
          title: '已同意退款',
          icon: 'success'
        });
        this.loadRefundList();
      }, 1000);
    },
    
    // 拒绝退款
    rejectRefund() {
      this.closeActionPopup();
      this.openRejectPopup();
    },
    
    // 联系顾客
    contactCustomer() {
      this.closeActionPopup();
      
      // 模拟拨打电话
      uni.makePhoneCall({
        phoneNumber: this.currentRefund.customer.phone,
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
    
    // 打开拒绝退款弹窗
    openRejectPopup() {
      this.$refs.rejectPopup.open();
    },
    
    // 关闭拒绝退款弹窗
    closeRejectPopup() {
      this.$refs.rejectPopup.close();
      this.rejectForm = {
        reason: '',
        otherReason: ''
      };
    },
    
    // 拒绝退款原因选择
    onRejectReasonChange(e) {
      this.rejectForm.reason = e.detail.value;
    },
    
    // 提交拒绝退款
    submitReject() {
      if (!this.rejectForm.reason) {
        uni.showToast({
          title: '请选择拒绝原因',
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
        this.currentRefund.status = 'rejected';
        uni.hideLoading();
        uni.showToast({
          title: '已拒绝退款',
          icon: 'success'
        });
        this.loadRefundList();
      }, 1000);
    }
  }
}
</script>

<style lang="scss" scoped>
.refund-management {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  // 退款统计卡片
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
  
  // 退款状态标签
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
  
  // 退款列表
  .refund-list {
    padding: 10px;
    
    .refund-item {
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      margin-bottom: 10px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
      
      .refund-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 10px;
        
        .refund-info {
          .refund-no {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 3px;
          }
          
          .refund-time {
            font-size: 12px;
            color: #999;
          }
        }
        
        .refund-status {
          padding: 3px 8px;
          border-radius: 4px;
          
          &.pending {
            background-color: rgba(255, 153, 0, 0.1);
            
            .status-text {
              color: #FF9900;
            }
          }
          
          &.processing {
            background-color: rgba(0, 122, 255, 0.1);
            
            .status-text {
              color: #007AFF;
            }
          }
          
          &.approved {
            background-color: rgba(52, 199, 89, 0.1);
            
            .status-text {
              color: #34C759;
            }
          }
          
          &.rejected {
            background-color: rgba(255, 59, 48, 0.1);
            
            .status-text {
              color: #FF3B30;
            }
          }
          
          &.completed {
            background-color: rgba(142, 142, 147, 0.1);
            
            .status-text {
              color: #8E8E93;
            }
          }
          
          .status-text {
            font-size: 12px;
          }
        }
      }
      
      .refund-content {
        margin-bottom: 10px;
        
        .order-info {
          margin-bottom: 8px;
          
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
        
        .refund-reason {
          margin-bottom: 8px;
          
          .reason-label {
            font-size: 14px;
            color: #666;
          }
          
          .reason-text {
            font-size: 14px;
            color: #333;
          }
        }
        
        .refund-amount {
          .amount-label {
            font-size: 14px;
            color: #666;
          }
          
          .amount-value {
            font-size: 16px;
            font-weight: bold;
            color: #FF3B30;
          }
        }
      }
      
      .refund-footer {
        display: flex;
        align-items: center;
        justify-content: space-between;
        
        .refund-customer {
          .customer-label {
            font-size: 14px;
            color: #666;
          }
          
          .customer-name {
            font-size: 14px;
            color: #333;
          }
        }
        
        .refund-actions {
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
  
  // 拒绝退款弹窗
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