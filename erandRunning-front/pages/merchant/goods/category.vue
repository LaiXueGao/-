<template>
  <view class="category-manage">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="分类管理"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      right-icon="plus"
      @clickRight="addCategory"
    />
    
    <view class="container">
      <!-- 分类列表 -->
      <view class="category-list">
        <view class="category-item" v-for="(category, index) in categoryList" :key="category.id">
          <view class="category-content">
            <view class="category-image" v-if="category.image">
              <image :src="category.image" mode="aspectFill"></image>
            </view>
            <view class="category-info">
              <text class="category-name">{{ category.name }}</text>
              <text class="category-count">共 {{ category.goodsCount || 0 }} 件商品</text>
            </view>
          </view>
          <view class="category-actions">
            <view class="action-btn" @click="editCategory(category)">
              <uni-icons type="compose" size="16" color="#FF9900"></uni-icons>
              <text>编辑</text>
            </view>
            <view class="action-btn" @click="deleteCategory(category, index)">
              <uni-icons type="trash" size="16" color="#FF3B30"></uni-icons>
              <text>删除</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view class="empty-state" v-if="categoryList.length === 0">
        <image class="empty-image" src="/static/images/empty-category.png" mode="aspectFit"></image>
        <text class="empty-text">暂无分类</text>
        <button class="add-first-btn" @click="addCategory">添加第一个分类</button>
      </view>
    </view>
    
    <!-- 添加/编辑分类弹窗 -->
    <uni-popup ref="categoryPopup" type="center">
      <view class="popup-container">
        <view class="popup-header">
          <text class="popup-title">{{ isEdit ? '编辑分类' : '添加分类' }}</text>
          <view class="close-btn" @click="closePopup">
            <uni-icons type="closeempty" size="20" color="#999"></uni-icons>
          </view>
        </view>
        <view class="popup-content">
          <view class="form-item">
            <text class="form-label">分类名称</text>
            <input 
              v-model="categoryForm.name" 
              type="text" 
              placeholder="请输入分类名称" 
              class="form-input"
              maxlength="10"
            />
          </view>
          <view class="form-item">
            <text class="form-label">分类图标</text>
            <view class="image-upload">
              <view class="image-preview" v-if="categoryForm.image">
                <image :src="categoryForm.image" mode="aspectFill" @click="previewImage(categoryForm.image)"></image>
                <view class="delete-btn" @click="deleteCategoryImage">×</view>
              </view>
              <view class="upload-btn" v-else @click="chooseImage">
                <uni-icons type="camera" size="30" color="#999"></uni-icons>
                <text class="upload-text">上传图标</text>
              </view>
            </view>
            <text class="upload-tip">建议尺寸200*200像素</text>
          </view>
          <view class="form-item">
            <text class="form-label">排序</text>
            <input 
              v-model="categoryForm.sort" 
              type="number" 
              placeholder="数字越小排序越靠前" 
              class="form-input"
            />
          </view>
          <view class="form-item">
            <text class="form-label">状态</text>
            <switch 
              v-model="categoryForm.status" 
              :checked="categoryForm.status"
              color="#FF9900"
              @change="onStatusChange"
            />
            <text class="status-text">{{ categoryForm.status ? '启用' : '禁用' }}</text>
          </view>
        </view>
        <view class="popup-footer">
          <button class="cancel-btn" @click="closePopup">取消</button>
          <button class="confirm-btn" @click="saveCategory">保存</button>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 分类列表
      categoryList: [
        {
          id: 1,
          name: '热销商品',
          image: '/static/images/category-hot.png',
          goodsCount: 15,
          sort: 1,
          status: true
        },
        {
          id: 2,
          name: '主食',
          image: '/static/images/category-main.png',
          goodsCount: 20,
          sort: 2,
          status: true
        },
        {
          id: 3,
          name: '小吃',
          image: '/static/images/category-snack.png',
          goodsCount: 12,
          sort: 3,
          status: true
        },
        {
          id: 4,
          name: '饮品',
          image: '/static/images/category-drink.png',
          goodsCount: 18,
          sort: 4,
          status: true
        },
        {
          id: 5,
          name: '套餐',
          image: '/static/images/category-combo.png',
          goodsCount: 8,
          sort: 5,
          status: false
        }
      ],
      
      // 是否为编辑模式
      isEdit: false,
      
      // 分类表单
      categoryForm: {
        id: null,
        name: '',
        image: '',
        sort: 0,
        status: true
      }
    }
  },
  
  onLoad() {
    // 加载分类列表
  },
  
  onShow() {
    // 页面显示时刷新数据
  },
  
  methods: {
    // 添加分类
    addCategory() {
      this.isEdit = false;
      this.categoryForm = {
        id: null,
        name: '',
        image: '',
        sort: this.categoryList.length + 1,
        status: true
      };
      this.$refs.categoryPopup.open();
    },
    
    // 编辑分类
    editCategory(category) {
      this.isEdit = true;
      this.categoryForm = {
        id: category.id,
        name: category.name,
        image: category.image,
        sort: category.sort,
        status: category.status
      };
      this.$refs.categoryPopup.open();
    },
    
    // 删除分类
    deleteCategory(category, index) {
      uni.showModal({
        title: '提示',
        content: `确定要删除"${category.name}"分类吗？`,
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '删除中...'
            });
            
            setTimeout(() => {
              uni.hideLoading();
              this.categoryList.splice(index, 1);
              uni.showToast({
                title: '删除成功',
                icon: 'success'
              });
            }, 500);
          }
        }
      });
    },
    
    // 关闭弹窗
    closePopup() {
      this.$refs.categoryPopup.close();
    },
    
    // 选择图片
    chooseImage() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.categoryForm.image = res.tempFilePaths[0];
        }
      });
    },
    
    // 预览图片
    previewImage(url) {
      uni.previewImage({
        current: url,
        urls: [url]
      });
    },
    
    // 删除分类图片
    deleteCategoryImage() {
      this.categoryForm.image = '';
    },
    
    // 状态变化
    onStatusChange(e) {
      this.categoryForm.status = e.detail.value;
    },
    
    // 表单验证
    validateForm() {
      if (!this.categoryForm.name.trim()) {
        uni.showToast({
          title: '请输入分类名称',
          icon: 'none'
        });
        return false;
      }
      
      if (!this.categoryForm.image) {
        uni.showToast({
          title: '请上传分类图标',
          icon: 'none'
        });
        return false;
      }
      
      return true;
    },
    
    // 保存分类
    saveCategory() {
      if (!this.validateForm()) {
        return;
      }
      
      // 模拟API请求
      uni.showLoading({
        title: this.isEdit ? '更新中...' : '保存中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        
        if (this.isEdit) {
          // 更新分类
          const index = this.categoryList.findIndex(item => item.id === this.categoryForm.id);
          if (index !== -1) {
            this.categoryList[index] = {
              ...this.categoryList[index],
              ...this.categoryForm
            };
          }
          
          uni.showToast({
            title: '更新成功',
            icon: 'success'
          });
        } else {
          // 添加分类
          const newCategory = {
            ...this.categoryForm,
            id: Date.now(),
            goodsCount: 0
          };
          this.categoryList.push(newCategory);
          
          uni.showToast({
            title: '添加成功',
            icon: 'success'
          });
        }
        
        this.closePopup();
      }, 500);
    }
  }
}
</script>

<style lang="scss" scoped>
.category-manage {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding: 10px;
  }
  
  // 分类列表
  .category-list {
    .category-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      background-color: #fff;
      padding: 15px;
      margin-bottom: 10px;
      border-radius: 8px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .category-content {
        display: flex;
        align-items: center;
        flex: 1;
        
        .category-image {
          width: 50px;
          height: 50px;
          margin-right: 15px;
          
          image {
            width: 100%;
            height: 100%;
            border-radius: 8px;
          }
        }
        
        .category-info {
          .category-name {
            display: block;
            font-size: 16px;
            font-weight: bold;
            color: #333;
            margin-bottom: 5px;
          }
          
          .category-count {
            font-size: 12px;
            color: #999;
          }
        }
      }
      
      .category-actions {
        display: flex;
        
        .action-btn {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          width: 50px;
          height: 50px;
          
          text {
            font-size: 12px;
            color: #666;
            margin-top: 3px;
          }
          
          &:last-child {
            margin-left: 10px;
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
    
    .empty-image {
      width: 120px;
      height: 120px;
      margin-bottom: 20px;
    }
    
    .empty-text {
      font-size: 16px;
      color: #999;
      margin-bottom: 20px;
    }
    
    .add-first-btn {
      width: 200px;
      height: 40px;
      line-height: 40px;
      text-align: center;
      background-color: #FF9900;
      color: #fff;
      font-size: 14px;
      border-radius: 20px;
      border: none;
    }
  }
  
  // 弹窗
  .popup-container {
    width: 300px;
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
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
    
    .popup-content {
      padding: 15px;
      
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
          height: 40px;
          line-height: 40px;
          padding: 0 10px;
          border: 1px solid #eee;
          border-radius: 4px;
          font-size: 14px;
        }
        
        .image-upload {
          .image-preview {
            position: relative;
            width: 80px;
            height: 80px;
            margin-bottom: 10px;
            
            image {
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
          
          .upload-tip {
            font-size: 12px;
            color: #999;
          }
        }
        
        .status-text {
          font-size: 14px;
          color: #666;
          margin-left: 10px;
        }
      }
    }
    
    .popup-footer {
      display: flex;
      border-top: 1px solid #f0f0f0;
      
      button {
        flex: 1;
        height: 44px;
        line-height: 44px;
        text-align: center;
        font-size: 14px;
        border: none;
        border-radius: 0;
        
        &.cancel-btn {
          background-color: #f8f8f8;
          color: #666;
        }
        
        &.confirm-btn {
          background-color: #FF9900;
          color: #fff;
        }
      }
    }
  }
}
</style>