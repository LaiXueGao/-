<template>
  <view class="refund-detail">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="退款详情"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <view class="container" v-if="refundDetail">
      <!-- 退款状态卡片 -->
      <view class="status-card" :class="refundDetail.status">
        <view class="status-icon">
          <uni-icons :type="getStatusIcon(refundDetail.status)" size="40" color="#FFFFFF"></uni-icons>
        </view>
        <view class="status-info">
          <text class="status-text">{{ getStatusText(refundDetail.status) }}</text>
          <text class="status-desc" v-if="refundDetail.statusDesc">{{ refundDetail.statusDesc }}</text>
        </view>
      </view>
      
      <!-- 退款信息 -->
      <view class="refund-info">
        <view class="info-header">
          <text class="header-title">退款信息</text>
        </view>
        <view class="info-content">
          <view class="info-item">
            <text class="info-label">退款单号</text>
            <text class="info-value">{{ refundDetail.refundNo }}</text>
            <button class="copy-btn" @click="copyRefundNo">复制</button>
          </view>
          <view class="info-item">
            <text class="info-label">申请时间</text>
            <text class="info-value">{{ refundDetail.createTime }}</text>
          </view>
          <view class="info-item" v-if="refundDetail.processTime">
            <text class="info-label">处理时间</text>
            <text class="info-value">{{ refundDetail.processTime }}</text>
          </view>
          <view class="info-item" v-if="refundDetail.completeTime">
            <text class="info-label">完成时间</text>
            <text class="info-value">{{ refundDetail.completeTime }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">退款金额</text>
            <text class="info-value amount">¥{{ refundDetail.amount }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">退款方式</text>
            <text class="info-value">{{ refundDetail.refundMethod }}</text>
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
            <text class="info-value">{{ refundDetail.orderNo }}</text>
            <button class="view-btn" @click="viewOrderDetail">查看</button>
          </view>
          <view class="info-item">
            <text class="info-label">下单时间</text>
            <text class="info-value">{{ refundDetail.orderTime }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">订单金额</text>
            <text class="info-value">¥{{ refundDetail.orderAmount }}</text>
          </view>
        </view>
      </view>
      
      <!-- 退款原因 -->
      <view class="reason-info">
        <view class="info-header">
          <text class="header-title">退款原因</text>
        </view>
        <view class="info-content">
          <view class="reason-item">
            <text class="reason-type">{{ refundDetail.reasonType }}</text>
            <text class="reason-detail">{{ refundDetail.reason }}</text>
          </view>
          
          <!-- 退款凭证 -->
          <view class="evidence-list" v-if="refundDetail.evidence && refundDetail.evidence.length > 0">
            <text class="evidence-label">退款凭证</text>
            <view class="evidence-images">
              <image 
                class="evidence-image" 
                v-for="(image, index) in refundDetail.evidence" 
                :key="index"
                :src="image" 
                mode="aspectFill"
                @click="previewImage(image, refundDetail.evidence)"
              ></image>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 处理记录 -->
      <view class="process-info" v-if="refundDetail.processRecords && refundDetail.processRecords.length > 0">
        <view class="info-header">
          <text class="header-title">处理记录</text>
        </view>
        <view class="info-content">
          <view class="timeline">
            <view class="timeline-item" v-for="(record, index) in refundDetail.processRecords" :key="index">
              <view class="timeline-dot" :class="record.status"></view>
              <view class="timeline-content">
                <view class="timeline-header">
                  <text class="timeline-title">{{ record.title }}</text>
                  <text class="timeline-time">{{ record.time }}</text>
                </view>
                <text class="timeline-desc" v-if="record.desc">{{ record.desc }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 商家回复 -->
      <view class="reply-info" v-if="refundDetail.merchantReply">
        <view class="info-header">
          <text class="header-title">商家回复</text>
        </view>
        <view class="info-content">
          <view class="reply-content">
            <text class="reply-text">{{ refundDetail.merchantReply }}</text>
          </view>
        </view>
      </view>
      
      <!-- 退款操作 -->
      <view class="refund-actions" v-if="getActions(refundDetail.status).length > 0">
        <button 
          class="action-btn" 
          :class="action.type" 
          v-for="(action, index) in getActions(refundDetail.status)" 
          :key="index"
          @click="handleAction(action.type, refundDetail)"
        >
          {{ action.text }}
        </button>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <image class="empty-icon" src="/static/images/empty-refund.png" mode="aspectFit"></image>
      <text class="empty-text">退款申请不存在或已删除</text>
    </view>
    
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
          <view class="form-item">
            <text class="form-label">商家回复</text>
            <textarea 
              v-model="rejectForm.reply" 
              placeholder="请输入回复内容（选填）" 
              class="form-textarea"
              maxlength="200"
            />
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
      // 退款ID
      refundId: null,
      
      // 退款详情
      refundDetail: null,
      
      // 拒绝退款表单
      rejectForm: {
        reason: '',
        otherReason: '',
        reply: ''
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
  
  onLoad(options) {
    if (options.id) {
      this.refundId = options.id;
      this.loadRefundDetail();
    }
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 加载退款详情
    loadRefundDetail() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 模拟数据
        this.refundDetail = {
          id: 1,
          refundNo: 'TK202305010001',
          orderNo: 'DD202305010001',
          status: 'pending',
          statusDesc: '等待商家处理',
          createTime: '2023-05-01 14:30:15',
          processTime: null,
          completeTime: null,
          amount: '58.00',
          refundMethod: '原路退回',
          reasonType: '商品质量问题',
          reason: '收到的菜品中有异物，无法食用',
          evidence: [
            'https://picsum.photos/seed/evidence1/300/300.jpg',
            'https://picsum.photos/seed/evidence2/300/300.jpg'
          ],
          orderTime: '2023-05-01 12:30:15',
          orderAmount: '58.00',
          merchantReply: null,
          processRecords: [
            {
              title: '用户申请退款',
              time: '2023-05-01 14:30:15',
              desc: '用户申请退款，退款金额¥58.00',
              status: 'pending'
            }
          ]
        };
        
        uni.hideLoading();
      }, 1000);
    },
    
    // 获取状态图标
    getStatusIcon(status) {
      const iconMap = {
        'pending': 'time',
        'processing': 'loop',
        'approved': 'checkmarkempty',
        'rejected': 'closeempty',
        'completed': 'checkmarkempty'
      };
      return iconMap[status] || 'help';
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
        'approved': [],
        'rejected': [],
        'completed': []
      };
      return actions[status] || [];
    },
    
    // 处理操作
    handleAction(action, refund) {
      switch (action) {
        case 'primary':
          this.approveRefund();
          break;
        case 'danger':
          this.openRejectPopup();
          break;
        case 'default':
          this.contactCustomer();
          break;
      }
    },
    
    // 同意退款
    approveRefund() {
      // 模拟API请求
      uni.showLoading({
        title: '处理中...'
      });
      
      setTimeout(() => {
        this.refundDetail.status = 'approved';
        this.refundDetail.statusDesc = '退款已同意，将原路退回';
        this.refundDetail.processTime = '2023-05-01 15:00:30';
        
        // 添加处理记录
        this.refundDetail.processRecords.push({
          title: '商家同意退款',
          time: '2023-05-01 15:00:30',
          desc: '商家已同意退款申请，退款将原路退回',
          status: 'approved'
        });
        
        uni.hideLoading();
        uni.showToast({
          title: '已同意退款',
          icon: 'success'
        });
      }, 1000);
    },
    
    // 联系顾客
    contactCustomer() {
      uni.showToast({
        title: '功能开发中',
        icon: 'none'
      });
    },
    
    // 查看订单详情
    viewOrderDetail() {
      uni.navigateTo({
        url: `/pages/merchant/order/detail?id=${this.refundDetail.orderId}`
      });
    },
    
    // 复制退款单号
    copyRefundNo() {
      uni.setClipboardData({
        data: this.refundDetail.refundNo,
        success: () => {
          uni.showToast({
            title: '复制成功',
            icon: 'success'
          });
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
    
    // 打开拒绝退款弹窗
    openRejectPopup() {
      this.$refs.rejectPopup.open();
    },
    
    // 关闭拒绝退款弹窗
    closeRejectPopup() {
      this.$refs.rejectPopup.close();
      this.rejectForm = {
        reason: '',
        otherReason: '',
        reply: ''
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
        this.refundDetail.status = 'rejected';
        this.refundDetail.statusDesc = '退款已拒绝';
        this.refundDetail.processTime = '2023-05-01 15:00:30';
        this.refundDetail.merchantReply = this.rejectForm.reply || '退款申请已拒绝，如有疑问请联系客服';
        
        // 添加处理记录
        this.refundDetail.processRecords.push({
          title: '商家拒绝退款',
          time: '2023-05-01 15:00:30',
          desc: `商家拒绝退款，原因：${this.getRejectReasonText(this.rejectForm.reason)}`,
          status: 'rejected'
        });
        
        uni.hideLoading();
        uni.showToast({
          title: '已拒绝退款',
          icon: 'success'
        });
      }, 1000);
    },
    
    // 获取拒绝原因文本
    getRejectReasonText(reason) {
      const reasonMap = {
        'delivered': '商品已送达，不符合退款条件',
        'timeout': '超过退款时限',
        'invalid': '退款原因不成立',
        'other': this.rejectForm.otherReason
      };
      return reasonMap[reason] || reason;
    }
  }
}
</script>

<style lang="scss" scoped>
.refund-detail {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 退款状态卡片
  .status-card {
    display: flex;
    align-items: center;
    padding: 20px 15px;
    margin: 10px;
    border-radius: 10px;
    
    &.pending {
      background-color: #FF9900;
    }
    
    &.processing {
      background-color: #007AFF;
    }
    
    &.approved {
      background-color: #34C759;
    }
    
    &.rejected {
      background-color: #FF3B30;
    }
    
    &.completed {
      background-color: #8E8E93;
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
  .refund-info,
  .order-info,
  .reason-info,
  .process-info,
  .reply-info {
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
  
  // 退款信息、订单信息
  .refund-info,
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
      
      .copy-btn,
      .view-btn {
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
  
  // 退款原因
  .reason-info {
    .reason-item {
      margin-bottom: 15px;
      
      .reason-type {
        display: block;
        font-size: 16px;
        font-weight: bold;
        color: #333;
        margin-bottom: 8px;
      }
      
      .reason-detail {
        font-size: 14px;
        color: #666;
        line-height: 1.5;
      }
    }
    
    .evidence-list {
      .evidence-label {
        display: block;
        font-size: 14px;
        color: #666;
        margin-bottom: 10px;
      }
      
      .evidence-images {
        display: flex;
        flex-wrap: wrap;
        
        .evidence-image {
          width: 80px;
          height: 80px;
          border-radius: 6px;
          margin-right: 10px;
          margin-bottom: 10px;
        }
      }
    }
  }
  
  // 处理记录
  .process-info {
    .timeline {
      .timeline-item {
        display: flex;
        margin-bottom: 20px;
        
        &:last-child {
          margin-bottom: 0;
          
          .timeline-dot {
            background-color: #FF9900;
          }
        }
        
        .timeline-dot {
          width: 12px;
          height: 12px;
          border-radius: 50%;
          background-color: #ddd;
          margin-right: 15px;
          margin-top: 5px;
          position: relative;
          
          &::after {
            content: '';
            position: absolute;
            top: 12px;
            left: 50%;
            transform: translateX(-50%);
            width: 2px;
            height: 30px;
            background-color: #eee;
          }
          
          &.pending {
            background-color: #FF9900;
          }
          
          &.processing {
            background-color: #007AFF;
          }
          
          &.approved {
            background-color: #34C759;
          }
          
          &.rejected {
            background-color: #FF3B30;
          }
        }
        
        .timeline-content {
          flex: 1;
          
          .timeline-header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 5px;
            
            .timeline-title {
              font-size: 14px;
              color: #333;
            }
            
            .timeline-time {
              font-size: 12px;
              color: #999;
            }
          }
          
          .timeline-desc {
            font-size: 14px;
            color: #666;
            line-height: 1.5;
          }
        }
      }
    }
  }
  
  // 商家回复
  .reply-info {
    .reply-content {
      padding: 15px;
      background-color: #f8f8f8;
      border-radius: 6px;
      
      .reply-text {
        font-size: 14px;
        color: #333;
        line-height: 1.5;
      }
    }
  }
  
  // 退款操作
  .refund-actions {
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
      max-height: 400px;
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