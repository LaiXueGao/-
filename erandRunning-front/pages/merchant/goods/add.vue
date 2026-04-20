<template>
  <view class="goods-add">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="添加商品"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <view class="container">
      <form @submit="submitForm">
        <!-- 基本信息 -->
        <view class="form-section">
          <view class="section-header">
            <text class="section-title">基本信息</text>
          </view>
          <view class="form-content">
            <view class="form-item">
              <text class="form-label">商品名称</text>
              <input 
                v-model="form.name" 
                type="text" 
                placeholder="请输入商品名称" 
                class="form-input"
                maxlength="50"
              />
            </view>
            <view class="form-item">
              <text class="form-label">商品分类</text>
              <picker 
                mode="selector" 
                :range="categoryOptions" 
                range-key="name"
                :value="categoryIndex"
                @change="onCategoryChange"
              >
                <view class="picker-container">
                  <text class="picker-text" :class="{ placeholder: !form.categoryId }">
                    {{ form.categoryId ? categoryOptions[categoryIndex].name : '请选择商品分类' }}
                  </text>
                  <uni-icons type="right" size="14" color="#999"></uni-icons>
                </view>
              </picker>
            </view>
            <view class="form-item">
              <text class="form-label">商品价格</text>
              <input 
                v-model="form.price" 
                type="digit" 
                placeholder="请输入商品价格" 
                class="form-input"
              />
            </view>
            <view class="form-item">
              <text class="form-label">商品库存</text>
              <input 
                v-model="form.stock" 
                type="number" 
                placeholder="请输入商品库存" 
                class="form-input"
              />
            </view>
            <view class="form-item">
              <text class="form-label">商品简介</text>
              <textarea 
                v-model="form.description" 
                placeholder="请输入商品简介" 
                class="form-textarea"
                maxlength="200"
              />
            </view>
          </view>
        </view>
        
        <!-- 商品图片 -->
        <view class="form-section">
          <view class="section-header">
            <text class="section-title">商品图片</text>
            <text class="section-tip">（第一张为封面图）</text>
          </view>
          <view class="form-content">
            <view class="image-upload">
              <view class="image-list">
                <view class="image-item" v-for="(image, index) in form.images" :key="index">
                  <image class="image-preview" :src="image" mode="aspectFill" @click="previewImage(image, form.images)"></image>
                  <view class="image-cover" v-if="index === 0">
                    <text class="cover-text">封面</text>
                  </view>
                  <view class="delete-btn" @click="deleteImage(index)">×</view>
                </view>
                <view class="upload-btn" v-if="form.images.length < 5" @click="chooseImage">
                  <uni-icons type="camera" size="30" color="#999"></uni-icons>
                  <text class="upload-text">上传图片</text>
                </view>
              </view>
              <text class="upload-tip">最多上传5张图片，建议尺寸750*750像素</text>
            </view>
          </view>
        </view>
        
        <!-- 商品规格 -->
        <view class="form-section">
          <view class="section-header">
            <text class="section-title">商品规格</text>
            <text class="section-tip">（选填）</text>
          </view>
          <view class="form-content">
            <view class="spec-list">
              <view class="spec-item" v-for="(spec, index) in form.specs" :key="index">
                <view class="spec-header">
                  <text class="spec-title">规格{{ index + 1 }}</text>
                  <view class="delete-spec-btn" v-if="form.specs.length > 1" @click="deleteSpec(index)">
                    <uni-icons type="close" size="16" color="#FF3B30"></uni-icons>
                  </view>
                </view>
                <view class="spec-content">
                  <view class="spec-field">
                    <text class="field-label">规格名称</text>
                    <input 
                      v-model="spec.name" 
                      type="text" 
                      placeholder="如：微辣、中辣" 
                      class="field-input"
                      maxlength="20"
                    />
                  </view>
                  <view class="spec-field">
                    <text class="field-label">规格价格</text>
                    <input 
                      v-model="spec.price" 
                      type="digit" 
                      placeholder="请输入规格价格" 
                      class="field-input"
                    />
                  </view>
                  <view class="spec-field">
                    <text class="field-label">规格库存</text>
                    <input 
                      v-model="spec.stock" 
                      type="number" 
                      placeholder="请输入规格库存" 
                      class="field-input"
                    />
                  </view>
                </view>
              </view>
            </view>
            <button class="add-spec-btn" @click="addSpec" type="button">
              <uni-icons type="plus" size="14" color="#FF9900"></uni-icons>
              <text>添加规格</text>
            </button>
          </view>
        </view>
        
        <!-- 商品详情 -->
        <view class="form-section">
          <view class="section-header">
            <text class="section-title">商品详情</text>
          </view>
          <view class="form-content">
            <editor 
              id="editor"
              class="editor"
              placeholder="请输入商品详情"
              @ready="onEditorReady"
              @input="onEditorInput"
            ></editor>
          </view>
        </view>
        
        <!-- 提交按钮 -->
        <view class="submit-container">
          <button class="submit-btn" form-type="submit" :disabled="!canSubmit">保存商品</button>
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
        name: '',
        categoryId: null,
        price: '',
        stock: '',
        description: '',
        images: [],
        specs: [
          {
            name: '',
            price: '',
            stock: ''
          }
        ],
        content: ''
      },
      
      // 分类选项
      categoryOptions: [
        { id: 1, name: '热销商品' },
        { id: 2, name: '主食' },
        { id: 3, name: '小吃' },
        { id: 4, name: '饮品' },
        { id: 5, name: '套餐' }
      ],
      categoryIndex: -1,
      
      // 编辑器实例
      editorCtx: null
    }
  },
  
  computed: {
    // 是否可以提交
    canSubmit() {
      return (
        this.form.name.trim() &&
        this.form.categoryId &&
        this.form.price &&
        this.form.stock &&
        this.form.images.length > 0
      );
    }
  },
  
  onLoad() {
    // 初始化编辑器
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 分类选择变化
    onCategoryChange(e) {
      const index = e.detail.value;
      this.categoryIndex = index;
      this.form.categoryId = this.categoryOptions[index].id;
    },
    
    // 选择图片
    chooseImage() {
      uni.chooseImage({
        count: 5 - this.form.images.length,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.form.images = [...this.form.images, ...res.tempFilePaths];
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
      this.form.images.splice(index, 1);
    },
    
    // 添加规格
    addSpec() {
      this.form.specs.push({
        name: '',
        price: '',
        stock: ''
      });
    },
    
    // 删除规格
    deleteSpec(index) {
      this.form.specs.splice(index, 1);
    },
    
    // 编辑器初始化完成
    onEditorReady() {
      uni.createSelectorQuery().select('#editor').context((res) => {
        this.editorCtx = res.context;
      }).exec();
    },
    
    // 编辑器输入
    onEditorInput(e) {
      this.form.content = e.detail.html;
    },
    
    // 表单验证
    validateForm() {
      if (!this.form.name.trim()) {
        uni.showToast({
          title: '请输入商品名称',
          icon: 'none'
        });
        return false;
      }
      
      if (!this.form.categoryId) {
        uni.showToast({
          title: '请选择商品分类',
          icon: 'none'
        });
        return false;
      }
      
      if (!this.form.price || parseFloat(this.form.price) <= 0) {
        uni.showToast({
          title: '请输入正确的商品价格',
          icon: 'none'
        });
        return false;
      }
      
      if (!this.form.stock || parseInt(this.form.stock) < 0) {
        uni.showToast({
          title: '请输入正确的商品库存',
          icon: 'none'
        });
        return false;
      }
      
      if (this.form.images.length === 0) {
        uni.showToast({
          title: '请上传商品图片',
          icon: 'none'
        });
        return false;
      }
      
      // 验证规格
      for (let i = 0; i < this.form.specs.length; i++) {
        const spec = this.form.specs[i];
        if (spec.name.trim()) {
          if (!spec.price || parseFloat(spec.price) <= 0) {
            uni.showToast({
              title: `请输入规格${i + 1}的正确价格`,
              icon: 'none'
            });
            return false;
          }
          
          if (!spec.stock || parseInt(spec.stock) < 0) {
            uni.showToast({
              title: `请输入规格${i + 1}的正确库存`,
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
      
      // 过滤空的规格
      const validSpecs = this.form.specs.filter(spec => spec.name.trim());
      
      // 构建提交数据
      const submitData = {
        name: this.form.name.trim(),
        categoryId: this.form.categoryId,
        price: this.form.price,
        stock: this.form.stock,
        description: this.form.description.trim(),
        images: this.form.images,
        specs: validSpecs.length > 0 ? validSpecs : [],
        content: this.form.content
      };
      
      // 模拟API请求
      uni.showLoading({
        title: '保存中...'
      });
      
      setTimeout(() => {
        uni.hideLoading();
        uni.showToast({
          title: '保存成功',
          icon: 'success'
        });
        
        // 延迟跳转到商品列表
        setTimeout(() => {
          uni.redirectTo({
            url: '/pages/merchant/goods/index'
          });
        }, 1500);
      }, 1000);
    }
  }
}
</script>

<style lang="scss" scoped>
.goods-add {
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
      
      .section-tip {
        font-size: 12px;
        color: #999;
        margin-left: 5px;
      }
    }
    
    .form-content {
      padding: 15px;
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
    
    .picker-container {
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
  }
  
  // 图片上传
  .image-upload {
    .image-list {
      display: flex;
      flex-wrap: wrap;
      
      .image-item {
        position: relative;
        width: 100px;
        height: 100px;
        margin-right: 10px;
        margin-bottom: 10px;
        
        .image-preview {
          width: 100%;
          height: 100%;
          border-radius: 6px;
        }
        
        .image-cover {
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          background-color: rgba(0, 0, 0, 0.3);
          border-radius: 6px;
          display: flex;
          align-items: center;
          justify-content: center;
          
          .cover-text {
            color: #fff;
            font-size: 12px;
          }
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
        width: 100px;
        height: 100px;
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
  
  // 商品规格
  .spec-list {
    .spec-item {
      margin-bottom: 15px;
      padding: 15px;
      background-color: #f8f8f8;
      border-radius: 6px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .spec-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 10px;
        
        .spec-title {
          font-size: 14px;
          font-weight: bold;
          color: #333;
        }
        
        .delete-spec-btn {
          width: 20px;
          height: 20px;
          display: flex;
          align-items: center;
          justify-content: center;
        }
      }
      
      .spec-content {
        .spec-field {
          margin-bottom: 10px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .field-label {
            display: block;
            font-size: 12px;
            color: #666;
            margin-bottom: 5px;
          }
          
          .field-input {
            width: 100%;
            height: 36px;
            line-height: 36px;
            padding: 0 10px;
            border: 1px solid #eee;
            border-radius: 4px;
            font-size: 12px;
          }
        }
      }
    }
  }
  
  .add-spec-btn {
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
  
  // 编辑器
  .editor {
    width: 100%;
    height: 300px;
    background-color: #fff;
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