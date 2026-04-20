<template>
  <view class="commands-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="快捷指令"
    >
      <template #right>
        <view class="nav-right" @click="addCommand">
          <uni-icons type="plus" size="20" color="#007aff"></uni-icons>
        </view>
      </template>
    </uni-nav-bar>
    
    <!-- 快捷指令列表 -->
    <view class="commands-list">
      <view
        class="command-item"
        v-for="(item, index) in commandList"
        :key="item.id"
      >
        <view class="command-header">
          <view class="command-icon">
            <uni-icons :type="item.icon" size="24" color="#007aff"></uni-icons>
          </view>
          <view class="command-title">{{ item.title }}</view>
          <view class="command-actions">
            <view class="action-btn" @click="editCommand(item)">
              <uni-icons type="compose" size="18" color="#666"></uni-icons>
            </view>
            <view class="action-btn" @click="deleteCommand(item, index)">
              <uni-icons type="trash" size="18" color="#ff4d4f"></uni-icons>
            </view>
          </view>
        </view>
        <view class="command-content">
          <view class="command-desc">{{ item.desc }}</view>
          <view class="command-keyword">
            <text class="keyword-label">触发词：</text>
            <text class="keyword-text">{{ item.keyword }}</text>
          </view>
        </view>
        <view class="command-footer">
          <view class="command-type">{{ getCommandTypeText(item.type) }}</view>
          <view class="command-status">
            <switch
              :checked="item.enabled"
              @change="toggleCommand(item, index)"
              color="#007aff"
            />
          </view>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-if="commandList.length === 0">
      <image src="/static/images/empty-commands.png" mode="aspectFit" class="empty-img"></image>
      <view class="empty-text">暂无快捷指令</view>
      <view class="empty-desc">添加快捷指令，让AI助手更懂你</view>
      <button class="add-btn" @click="addCommand">添加指令</button>
    </view>
    
    <!-- 添加/编辑指令弹窗 -->
    <uni-popup ref="commandPopup" type="center" :mask-click="false">
      <view class="command-popup">
        <view class="popup-header">
          <view class="popup-title">{{ isEdit ? '编辑指令' : '添加指令' }}</view>
          <uni-icons type="close" size="20" @click="closeCommandDialog"></uni-icons>
        </view>
        <view class="popup-content">
          <view class="form-item">
            <view class="form-label">指令名称</view>
            <input
              class="form-input"
              type="text"
              v-model="commandForm.title"
              placeholder="请输入指令名称"
              maxlength="20"
            />
          </view>
          <view class="form-item">
            <view class="form-label">指令描述</view>
            <input
              class="form-input"
              type="text"
              v-model="commandForm.desc"
              placeholder="请输入指令描述"
              maxlength="50"
            />
          </view>
          <view class="form-item">
            <view class="form-label">触发词</view>
            <input
              class="form-input"
              type="text"
              v-model="commandForm.keyword"
              placeholder="请输入触发词，如：查订单"
              maxlength="30"
            />
          </view>
          <view class="form-item">
            <view class="form-label">指令类型</view>
            <view class="type-selector">
              <view
                class="type-item"
                v-for="type in commandTypes"
                :key="type.value"
                :class="{ active: commandForm.type === type.value }"
                @click="selectType(type)"
              >
                <uni-icons :type="type.icon" size="20" :color="commandForm.type === type.value ? '#007aff' : '#999'"></uni-icons>
                <text class="type-text">{{ type.name }}</text>
              </view>
            </view>
          </view>
          <view class="form-item">
            <view class="form-label">指令内容</view>
            <textarea
              class="form-textarea"
              v-model="commandForm.content"
              placeholder="请输入指令内容，AI助手将执行此内容"
              maxlength="200"
            ></textarea>
          </view>
        </view>
        <view class="popup-footer">
          <button class="cancel-btn" @click="closeCommandDialog">取消</button>
          <button class="confirm-btn" @click="saveCommand">{{ isEdit ? '保存' : '添加' }}</button>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      commandList: [
        {
          id: 1,
          title: '查订单',
          desc: '快速查询我的订单',
          keyword: '查订单',
          type: 'order',
          content: '帮我查询最近的订单状态',
          icon: 'list',
          enabled: true
        },
        {
          id: 2,
          title: '快速下单',
          desc: '快速创建配送订单',
          keyword: '快速下单',
          type: 'order',
          content: '帮我创建一个新的配送订单',
          icon: 'plus',
          enabled: true
        },
        {
          id: 3,
          title: '投诉建议',
          desc: '提交投诉或建议',
          keyword: '投诉建议',
          type: 'feedback',
          content: '我要提交投诉或建议',
          icon: 'notification',
          enabled: true
        },
        {
          id: 4,
          title: '地址管理',
          desc: '管理收货地址',
          keyword: '地址管理',
          type: 'address',
          content: '我要管理收货地址',
          icon: 'location',
          enabled: true
        },
        {
          id: 5,
          title: '余额查询',
          desc: '查询账户余额',
          keyword: '余额查询',
          type: 'wallet',
          content: '帮我查询账户余额',
          icon: 'wallet',
          enabled: true
        }
      ],
      commandTypes: [
        {
          value: 'order',
          name: '订单',
          icon: 'list'
        },
        {
          value: 'address',
          name: '地址',
          icon: 'location'
        },
        {
          value: 'wallet',
          name: '钱包',
          icon: 'wallet'
        },
        {
          value: 'feedback',
          name: '反馈',
          icon: 'notification'
        },
        {
          value: 'other',
          name: '其他',
          icon: 'gear'
        }
      ],
      isEdit: false,
      commandForm: {
        id: null,
        title: '',
        desc: '',
        keyword: '',
        type: 'order',
        content: '',
        icon: 'list',
        enabled: true
      }
    }
  },
  onLoad() {
    this.loadCommands()
  },
  methods: {
    // 加载指令列表
    loadCommands() {
      // 实际项目中应该从本地存储或服务器加载
    },
    
    // 保存指令列表
    saveCommands() {
      // 实际项目中应该保存到本地存储或服务器
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 添加指令
    addCommand() {
      this.isEdit = false
      this.commandForm = {
        id: null,
        title: '',
        desc: '',
        keyword: '',
        type: 'order',
        content: '',
        icon: 'list',
        enabled: true
      }
      this.$refs.commandPopup.open()
    },
    
    // 编辑指令
    editCommand(item) {
      this.isEdit = true
      this.commandForm = {
        id: item.id,
        title: item.title,
        desc: item.desc,
        keyword: item.keyword,
        type: item.type,
        content: item.content,
        icon: item.icon,
        enabled: item.enabled
      }
      this.$refs.commandPopup.open()
    },
    
    // 删除指令
    deleteCommand(item, index) {
      uni.showModal({
        title: '删除指令',
        content: `确定要删除指令"${item.title}"吗？`,
        success: (res) => {
          if (res.confirm) {
            this.commandList.splice(index, 1)
            this.saveCommands()
            
            uni.showToast({
              title: '删除成功',
              icon: 'success'
            })
          }
        }
      })
    },
    
    // 切换指令状态
    toggleCommand(item, index) {
      this.commandList[index].enabled = !this.commandList[index].enabled
      this.saveCommands()
    },
    
    // 关闭指令弹窗
    closeCommandDialog() {
      this.$refs.commandPopup.close()
    },
    
    // 选择指令类型
    selectType(type) {
      this.commandForm.type = type.value
      this.commandForm.icon = type.icon
    },
    
    // 保存指令
    saveCommand() {
      // 验证表单
      if (!this.commandForm.title.trim()) {
        uni.showToast({
          title: '请输入指令名称',
          icon: 'none'
        })
        return
      }
      
      if (!this.commandForm.keyword.trim()) {
        uni.showToast({
          title: '请输入触发词',
          icon: 'none'
        })
        return
      }
      
      if (!this.commandForm.content.trim()) {
        uni.showToast({
          title: '请输入指令内容',
          icon: 'none'
        })
        return
      }
      
      // 检查触发词是否重复
      const isDuplicate = this.commandList.some(item => {
        return item.keyword === this.commandForm.keyword && item.id !== this.commandForm.id
      })
      
      if (isDuplicate) {
        uni.showToast({
          title: '触发词已存在',
          icon: 'none'
        })
        return
      }
      
      if (this.isEdit) {
        // 编辑现有指令
        const index = this.commandList.findIndex(item => item.id === this.commandForm.id)
        if (index !== -1) {
          this.commandList[index] = { ...this.commandForm }
        }
        
        uni.showToast({
          title: '修改成功',
          icon: 'success'
        })
      } else {
        // 添加新指令
        const newCommand = {
          ...this.commandForm,
          id: Date.now()
        }
        this.commandList.push(newCommand)
        
        uni.showToast({
          title: '添加成功',
          icon: 'success'
        })
      }
      
      this.saveCommands()
      this.$refs.commandPopup.close()
    },
    
    // 获取指令类型文本
    getCommandTypeText(type) {
      const typeItem = this.commandTypes.find(item => item.value === type)
      return typeItem ? typeItem.name : '其他'
    }
  }
}
</script>

<style lang="scss" scoped>
.commands-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 40rpx;
}

.nav-right {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  justify-content: center;
  align-items: center;
}

.commands-list {
  padding: 20rpx 30rpx;
  
  .command-item {
    background-color: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    margin-bottom: 20rpx;
    
    .command-header {
      display: flex;
      align-items: center;
      margin-bottom: 20rpx;
      
      .command-icon {
        width: 60rpx;
        height: 60rpx;
        background-color: #f0f8ff;
        border-radius: 50%;
        display: flex;
        justify-content: center;
        align-items: center;
        margin-right: 20rpx;
      }
      
      .command-title {
        flex: 1;
        font-size: 32rpx;
        font-weight: bold;
        color: #333;
      }
      
      .command-actions {
        display: flex;
        
        .action-btn {
          width: 60rpx;
          height: 60rpx;
          display: flex;
          justify-content: center;
          align-items: center;
          margin-left: 20rpx;
        }
      }
    }
    
    .command-content {
      margin-bottom: 20rpx;
      
      .command-desc {
        font-size: 28rpx;
        color: #666;
        margin-bottom: 15rpx;
      }
      
      .command-keyword {
        display: flex;
        align-items: center;
        
        .keyword-label {
          font-size: 26rpx;
          color: #999;
        }
        
        .keyword-text {
          font-size: 26rpx;
          color: #007aff;
          background-color: #f0f8ff;
          padding: 5rpx 15rpx;
          border-radius: 8rpx;
        }
      }
    }
    
    .command-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .command-type {
        font-size: 26rpx;
        color: #999;
      }
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 30rpx;
  
  .empty-img {
    width: 200rpx;
    height: 200rpx;
    margin-bottom: 30rpx;
  }
  
  .empty-text {
    font-size: 32rpx;
    color: #999;
    margin-bottom: 15rpx;
  }
  
  .empty-desc {
    font-size: 26rpx;
    color: #ccc;
    margin-bottom: 40rpx;
  }
  
  .add-btn {
    width: 240rpx;
    height: 80rpx;
    line-height: 80rpx;
    background-color: #007aff;
    color: #fff;
    font-size: 28rpx;
    border-radius: 40rpx;
    border: none;
  }
}

// 弹窗样式
.command-popup {
  width: 650rpx;
  background-color: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  
  .popup-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 40rpx 30rpx 20rpx;
    border-bottom: 1rpx solid #f0f0f0;
    
    .popup-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
    }
  }
  
  .popup-content {
    padding: 30rpx;
    max-height: 60vh;
    overflow-y: auto;
    
    .form-item {
      margin-bottom: 30rpx;
      
      .form-label {
        font-size: 28rpx;
        color: #333;
        margin-bottom: 15rpx;
      }
      
      .form-input {
        width: 100%;
        height: 80rpx;
        padding: 0 20rpx;
        border: 1rpx solid #e0e0e0;
        border-radius: 8rpx;
        font-size: 28rpx;
        color: #333;
        background-color: #fff;
        
        &:focus {
          border-color: #007aff;
        }
      }
      
      .form-textarea {
        width: 100%;
        height: 200rpx;
        padding: 20rpx;
        border: 1rpx solid #e0e0e0;
        border-radius: 8rpx;
        font-size: 28rpx;
        color: #333;
        background-color: #fff;
        
        &:focus {
          border-color: #007aff;
        }
      }
      
      .type-selector {
        display: flex;
        flex-wrap: wrap;
        
        .type-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          width: 120rpx;
          padding: 20rpx 10rpx;
          margin-right: 20rpx;
          margin-bottom: 20rpx;
          border-radius: 8rpx;
          
          &.active {
            background-color: #f0f8ff;
          }
          
          .type-text {
            font-size: 24rpx;
            color: #666;
            margin-top: 10rpx;
            
            &.active {
              color: #007aff;
            }
          }
        }
      }
    }
  }
  
  .popup-footer {
    display: flex;
    padding: 20rpx 30rpx 40rpx;
    
    .cancel-btn, .confirm-btn {
      flex: 1;
      height: 80rpx;
      line-height: 80rpx;
      text-align: center;
      border-radius: 40rpx;
      font-size: 28rpx;
      border: none;
    }
    
    .cancel-btn {
      background-color: #f0f0f0;
      color: #666;
      margin-right: 20rpx;
    }
    
    .confirm-btn {
      background-color: #007aff;
      color: #fff;
    }
  }
}
</style>