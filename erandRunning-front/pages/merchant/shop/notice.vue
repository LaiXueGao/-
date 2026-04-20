<template>
  <view class="shop-notice">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="店铺公告"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
      right-icon="plus"
      @clickRight="addNotice"
    />
    
    <!-- 公告列表 -->
    <view class="notice-list" v-if="noticeList.length > 0">
      <view class="notice-item" v-for="(item, index) in noticeList" :key="index" @click="viewNotice(item)">
        <view class="notice-header">
          <text class="notice-title" :class="{ 'top': item.isTop }">{{ item.title }}</text>
          <view class="notice-status" :class="item.status">
            <text class="status-text">{{ getStatusText(item.status) }}</text>
          </view>
        </view>
        <view class="notice-content">
          <text class="notice-text">{{ item.content }}</text>
        </view>
        <view class="notice-footer">
          <text class="notice-time">{{ item.publishTime }}</text>
          <view class="notice-actions">
            <view class="action-btn" @click.stop="editNotice(item)">
              <text class="action-text">编辑</text>
            </view>
            <view class="action-btn" @click.stop="toggleStatus(item)">
              <text class="action-text">{{ item.status === 'published' ? '下架' : '发布' }}</text>
            </view>
            <view class="action-btn delete" @click.stop="deleteNotice(item, index)">
              <text class="action-text">删除</text>
            </view>
          </view>
        </view>
        <view class="top-badge" v-if="item.isTop">置顶</view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <image class="empty-icon" src="/static/images/empty-notice.png" mode="aspectFit"></image>
      <text class="empty-text">暂无店铺公告</text>
      <button class="add-btn" @click="addNotice">添加公告</button>
    </view>
    
    <!-- 添加/编辑公告弹窗 -->
    <uni-popup ref="noticePopup" type="center" :mask-click="false">
      <view class="notice-popup">
        <view class="popup-header">
          <text class="popup-title">{{ isEdit ? '编辑公告' : '添加公告' }}</text>
          <view class="close-btn" @click="closePopup">×</view>
        </view>
        <view class="popup-content">
          <view class="form-item">
            <text class="form-label">公告标题</text>
            <input 
              type="text" 
              v-model="noticeForm.title" 
              placeholder="请输入公告标题" 
              class="form-input"
              maxlength="30"
            />
            <text class="form-tip">{{ noticeForm.title.length }}/30</text>
          </view>
          <view class="form-item">
            <text class="form-label">公告内容</text>
            <textarea 
              v-model="noticeForm.content" 
              placeholder="请输入公告内容" 
              class="form-textarea"
              maxlength="200"
            />
            <text class="form-tip">{{ noticeForm.content.length }}/200</text>
          </view>
          <view class="form-item">
            <view class="form-row">
              <text class="form-label">置顶公告</text>
              <switch 
                :checked="noticeForm.isTop" 
                @change="onTopChange"
                color="#FF9900"
              />
            </view>
          </view>
          <view class="form-item" v-if="!isEdit">
            <view class="form-row">
              <text class="form-label">立即发布</text>
              <switch 
                :checked="noticeForm.publishNow" 
                @change="onPublishChange"
                color="#FF9900"
              />
            </view>
          </view>
        </view>
        <view class="popup-footer">
          <button class="popup-btn cancel" @click="closePopup">取消</button>
          <button class="popup-btn confirm" @click="submitNotice">{{ isEdit ? '保存' : (noticeForm.publishNow ? '发布' : '保存草稿') }}</button>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 公告列表
      noticeList: [
        {
          id: 1,
          title: '五一劳动节放假通知',
          content: '尊敬的顾客，本店将于5月1日至5月3日放假，期间暂停营业，5月4日恢复正常营业，给您带来的不便敬请谅解。',
          status: 'published', // published, draft
          isTop: true,
          publishTime: '2023-04-28 10:00',
          viewCount: 156
        },
        {
          id: 2,
          title: '新品上市通知',
          content: '本店新品系列已全面上市，欢迎顾客前来选购，新品上市期间享受8.8折优惠，活动时间有限，先到先得。',
          status: 'published',
          isTop: false,
          publishTime: '2023-04-25 15:30',
          viewCount: 89
        },
        {
          id: 3,
          title: '店铺装修通知',
          content: '本店将于5月10日至5月15日进行店铺装修，期间可能影响正常营业，装修期间全场商品享受9折优惠。',
          status: 'draft',
          isTop: false,
          publishTime: '2023-04-20 09:15',
          viewCount: 0
        }
      ],
      
      // 弹窗相关
      isEdit: false,
      currentEditId: null,
      noticeForm: {
        title: '',
        content: '',
        isTop: false,
        publishNow: true
      }
    }
  },
  
  onLoad() {
    this.loadNoticeList();
  },
  
  methods: {
    // 加载公告列表
    loadNoticeList() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
      }, 1000);
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 获取状态文本
    getStatusText(status) {
      return status === 'published' ? '已发布' : '草稿';
    },
    
    // 查看公告详情
    viewNotice(notice) {
      uni.navigateTo({
        url: `/pages/merchant/shop/notice-detail?id=${notice.id}`
      });
    },
    
    // 添加公告
    addNotice() {
      this.isEdit = false;
      this.currentEditId = null;
      this.noticeForm = {
        title: '',
        content: '',
        isTop: false,
        publishNow: true
      };
      this.$refs.noticePopup.open();
    },
    
    // 编辑公告
    editNotice(notice) {
      this.isEdit = true;
      this.currentEditId = notice.id;
      this.noticeForm = {
        title: notice.title,
        content: notice.content,
        isTop: notice.isTop,
        publishNow: notice.status === 'published'
      };
      this.$refs.noticePopup.open();
    },
    
    // 切换公告状态
    toggleStatus(notice) {
      const action = notice.status === 'published' ? '下架' : '发布';
      uni.showModal({
        title: `${action}公告`,
        content: `确定要${action}此公告吗？`,
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '处理中...'
            });
            
            setTimeout(() => {
              notice.status = notice.status === 'published' ? 'draft' : 'published';
              uni.hideLoading();
              uni.showToast({
                title: `${action}成功`,
                icon: 'success'
              });
            }, 1000);
          }
        }
      });
    },
    
    // 删除公告
    deleteNotice(notice, index) {
      uni.showModal({
        title: '删除公告',
        content: '确定要删除此公告吗？删除后不可恢复。',
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '删除中...'
            });
            
            setTimeout(() => {
              this.noticeList.splice(index, 1);
              uni.hideLoading();
              uni.showToast({
                title: '删除成功',
                icon: 'success'
              });
            }, 1000);
          }
        }
      });
    },
    
    // 置顶开关变化
    onTopChange(e) {
      this.noticeForm.isTop = e.detail.value;
    },
    
    // 立即发布开关变化
    onPublishChange(e) {
      this.noticeForm.publishNow = e.detail.value;
    },
    
    // 关闭弹窗
    closePopup() {
      this.$refs.noticePopup.close();
    },
    
    // 提交公告
    submitNotice() {
      // 表单验证
      if (!this.noticeForm.title.trim()) {
        uni.showToast({
          title: '请输入公告标题',
          icon: 'none'
        });
        return;
      }
      
      if (!this.noticeForm.content.trim()) {
        uni.showToast({
          title: '请输入公告内容',
          icon: 'none'
        });
        return;
      }
      
      // 提交表单
      uni.showLoading({
        title: this.isEdit ? '保存中...' : '发布中...'
      });
      
      // 模拟API请求
      setTimeout(() => {
        if (this.isEdit) {
          // 编辑公告
          const index = this.noticeList.findIndex(item => item.id === this.currentEditId);
          if (index !== -1) {
            this.noticeList[index].title = this.noticeForm.title;
            this.noticeList[index].content = this.noticeForm.content;
            this.noticeList[index].isTop = this.noticeForm.isTop;
          }
          
          uni.hideLoading();
          uni.showToast({
            title: '保存成功',
            icon: 'success'
          });
        } else {
          // 添加新公告
          const newNotice = {
            id: Date.now(),
            title: this.noticeForm.title,
            content: this.noticeForm.content,
            status: this.noticeForm.publishNow ? 'published' : 'draft',
            isTop: this.noticeForm.isTop,
            publishTime: this.formatDate(new Date()),
            viewCount: 0
          };
          
          // 如果是置顶公告，插入到列表开头
          if (newNotice.isTop) {
            this.noticeList.unshift(newNotice);
          } else {
            this.noticeList.push(newNotice);
          }
          
          uni.hideLoading();
          uni.showToast({
            title: this.noticeForm.publishNow ? '发布成功' : '保存成功',
            icon: 'success'
          });
        }
        
        this.closePopup();
      }, 1500);
    },
    
    // 格式化日期
    formatDate(date) {
      const year = date.getFullYear();
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const day = date.getDate().toString().padStart(2, '0');
      const hours = date.getHours().toString().padStart(2, '0');
      const minutes = date.getMinutes().toString().padStart(2, '0');
      
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    }
  }
}
</script>

<style lang="scss" scoped>
.shop-notice {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  // 公告列表
  .notice-list {
    padding: 10px;
    
    .notice-item {
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      margin-bottom: 10px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
      position: relative;
      
      .notice-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 10px;
        
        .notice-title {
          font-size: 16px;
          font-weight: bold;
          color: #333;
          flex: 1;
          margin-right: 10px;
          
          &.top {
            color: #FF9900;
          }
        }
        
        .notice-status {
          padding: 3px 8px;
          border-radius: 4px;
          
          &.published {
            background-color: rgba(52, 199, 89, 0.1);
            
            .status-text {
              color: #34C759;
            }
          }
          
          &.draft {
            background-color: rgba(153, 153, 153, 0.1);
            
            .status-text {
              color: #999;
            }
          }
          
          .status-text {
            font-size: 12px;
          }
        }
      }
      
      .notice-content {
        margin-bottom: 10px;
        
        .notice-text {
          font-size: 14px;
          color: #666;
          line-height: 1.5;
          display: -webkit-box;
          -webkit-box-orient: vertical;
          -webkit-line-clamp: 2;
          overflow: hidden;
        }
      }
      
      .notice-footer {
        display: flex;
        align-items: center;
        justify-content: space-between;
        
        .notice-time {
          font-size: 12px;
          color: #999;
        }
        
        .notice-actions {
          display: flex;
          
          .action-btn {
            padding: 3px 8px;
            margin-left: 10px;
            
            &.delete {
              .action-text {
                color: #FF3B30;
              }
            }
            
            .action-text {
              font-size: 12px;
              color: #007AFF;
            }
          }
        }
      }
      
      .top-badge {
        position: absolute;
        top: 15px;
        right: 15px;
        background-color: #FF9900;
        color: #fff;
        font-size: 10px;
        padding: 2px 6px;
        border-radius: 4px;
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
      margin-bottom: 20px;
    }
    
    .add-btn {
      background-color: #FF9900;
      color: #fff;
      font-size: 14px;
      padding: 8px 20px;
      border-radius: 20px;
      border: none;
    }
  }
  
  // 弹窗样式
  .notice-popup {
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
        
        .form-input {
          width: 100%;
          height: 40px;
          padding: 0 10px;
          border: 1px solid #eee;
          border-radius: 6px;
          font-size: 14px;
        }
        
        .form-textarea {
          width: 100%;
          height: 100px;
          padding: 10px;
          border: 1px solid #eee;
          border-radius: 6px;
          font-size: 14px;
        }
        
        .form-row {
          display: flex;
          align-items: center;
          justify-content: space-between;
        }
        
        .form-tip {
          display: block;
          font-size: 12px;
          color: #999;
          text-align: right;
          margin-top: 5px;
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