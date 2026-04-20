<template>
  <view class="shop-verification">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="店铺认证"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    />
    
    <!-- 认证类型选择 -->
    <view class="verification-types" v-if="!currentType">
      <view class="type-title">选择认证类型</view>
      <view class="type-list">
        <view class="type-item" v-for="(item, index) in verificationTypes" :key="index" @click="selectType(item)">
          <view class="type-icon" :style="{ backgroundColor: item.color }"></view>
          <view class="type-info">
            <text class="type-name">{{ item.name }}</text>
            <text class="type-desc">{{ item.desc }}</text>
          </view>
          <view class="type-status" :class="item.status">
            {{ getStatusText(item.status) }}
          </view>
        </view>
      </view>
    </view>
    
    <!-- 认证表单 -->
    <view class="verification-form" v-else>
      <view class="form-header">
        <text class="form-title">{{ currentType.name }}</text>
        <text class="form-desc">{{ currentType.desc }}</text>
      </view>
      
      <!-- 营业执照认证 -->
      <view class="form-section" v-if="currentType.type === 'business'">
        <view class="section-title">营业执照信息</view>
        <view class="form-item">
          <text class="form-label">企业名称</text>
          <input class="form-input" v-model="formData.business.name" placeholder="请输入营业执照上的企业名称" />
        </view>
        <view class="form-item">
          <text class="form-label">统一社会信用代码</text>
          <input class="form-input" v-model="formData.business.creditCode" placeholder="请输入统一社会信用代码" />
        </view>
        <view class="form-item">
          <text class="form-label">法定代表人</text>
          <input class="form-input" v-model="formData.business.legalPerson" placeholder="请输入法定代表人姓名" />
        </view>
        <view class="form-item">
          <text class="form-label">注册地址</text>
          <input class="form-input" v-model="formData.business.address" placeholder="请输入营业执照上的注册地址" />
        </view>
        <view class="form-item">
          <text class="form-label">成立日期</text>
          <picker mode="date" :value="formData.business.establishDate" @change="onDateChange('business', 'establishDate', $event)">
            <view class="picker-content">
              <text class="picker-text" :class="{ 'placeholder': !formData.business.establishDate }">
                {{ formData.business.establishDate || '请选择成立日期' }}
              </text>
              <text class="picker-arrow">></text>
            </view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">营业期限</text>
          <view class="radio-group">
            <label class="radio-item" v-for="(item, index) in businessTermOptions" :key="index">
              <radio :value="item.value" :checked="formData.business.termType === item.value" @click="onRadioChange('business', 'termType', item.value)" />
              <text class="radio-text">{{ item.label }}</text>
            </label>
          </view>
        </view>
        <view class="form-item" v-if="formData.business.termType === 'fixed'">
          <text class="form-label">有效期至</text>
          <picker mode="date" :value="formData.business.expireDate" @change="onDateChange('business', 'expireDate', $event)">
            <view class="picker-content">
              <text class="picker-text" :class="{ 'placeholder': !formData.business.expireDate }">
                {{ formData.business.expireDate || '请选择有效期' }}
              </text>
              <text class="picker-arrow">></text>
            </view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">经营范围</text>
          <textarea class="form-textarea" v-model="formData.business.scope" placeholder="请输入营业执照上的经营范围" />
        </view>
        <view class="form-item">
          <text class="form-label">营业执照照片</text>
          <view class="image-upload">
            <view class="upload-item" v-for="(image, index) in formData.business.images" :key="index">
              <image class="upload-image" :src="image" mode="aspectFill" @click="previewImage(index)"></image>
              <view class="delete-btn" @click="deleteImage('business', index)">
                <text class="delete-icon">×</text>
              </view>
            </view>
            <view class="upload-item add-image" @click="addImage('business')" v-if="formData.business.images.length < 4">
              <view class="add-icon">+</view>
              <text class="add-text">上传照片</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 食品经营许可证认证 -->
      <view class="form-section" v-if="currentType.type === 'food'">
        <view class="section-title">食品经营许可证信息</view>
        <view class="form-item">
          <text class="form-label">许可证编号</text>
          <input class="form-input" v-model="formData.food.licenseNo" placeholder="请输入食品经营许可证编号" />
        </view>
        <view class="form-item">
          <text class="form-label">经营者名称</text>
          <input class="form-input" v-model="formData.food.operatorName" placeholder="请输入经营者名称" />
        </view>
        <view class="form-item">
          <text class="form-label">经营场所</text>
          <input class="form-input" v-model="formData.food.address" placeholder="请输入经营场所地址" />
        </view>
        <view class="form-item">
          <text class="form-label">经营项目</text>
          <view class="checkbox-group">
            <label class="checkbox-item" v-for="(item, index) in foodProjectOptions" :key="index">
              <checkbox :value="item.value" :checked="formData.food.projects.includes(item.value)" @click="onCheckboxChange('food', 'projects', item.value)" />
              <text class="checkbox-text">{{ item.label }}</text>
            </label>
          </view>
        </view>
        <view class="form-item">
          <text class="form-label">有效期至</text>
          <picker mode="date" :value="formData.food.expireDate" @change="onDateChange('food', 'expireDate', $event)">
            <view class="picker-content">
              <text class="picker-text" :class="{ 'placeholder': !formData.food.expireDate }">
                {{ formData.food.expireDate || '请选择有效期' }}
              </text>
              <text class="picker-arrow">></text>
            </view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">许可证照片</text>
          <view class="image-upload">
            <view class="upload-item" v-for="(image, index) in formData.food.images" :key="index">
              <image class="upload-image" :src="image" mode="aspectFill" @click="previewImage(index)"></image>
              <view class="delete-btn" @click="deleteImage('food', index)">
                <text class="delete-icon">×</text>
              </view>
            </view>
            <view class="upload-item add-image" @click="addImage('food')" v-if="formData.food.images.length < 4">
              <view class="add-icon">+</view>
              <text class="add-text">上传照片</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 实体店认证 -->
      <view class="form-section" v-if="currentType.type === 'physical'">
        <view class="section-title">实体店信息</view>
        <view class="form-item">
          <text class="form-label">店铺门头照片</text>
          <view class="image-upload">
            <view class="upload-item" v-for="(image, index) in formData.physical.shopImages" :key="index">
              <image class="upload-image" :src="image" mode="aspectFill" @click="previewImage(index)"></image>
              <view class="delete-btn" @click="deleteImage('physical', 'shopImages', index)">
                <text class="delete-icon">×</text>
              </view>
            </view>
            <view class="upload-item add-image" @click="addImage('physical', 'shopImages')" v-if="formData.physical.shopImages.length < 3">
              <view class="add-icon">+</view>
              <text class="add-text">上传照片</text>
            </view>
          </view>
        </view>
        <view class="form-item">
          <text class="form-label">店内环境照片</text>
          <view class="image-upload">
            <view class="upload-item" v-for="(image, index) in formData.physical.environmentImages" :key="index">
              <image class="upload-image" :src="image" mode="aspectFill" @click="previewImage(index)"></image>
              <view class="delete-btn" @click="deleteImage('physical', 'environmentImages', index)">
                <text class="delete-icon">×</text>
              </view>
            </view>
            <view class="upload-item add-image" @click="addImage('physical', 'environmentImages')" v-if="formData.physical.environmentImages.length < 3">
              <view class="add-icon">+</view>
              <text class="add-text">上传照片</text>
            </view>
          </view>
        </view>
        <view class="form-item">
          <text class="form-label">店铺地址</text>
          <input class="form-input" v-model="formData.physical.address" placeholder="请输入店铺实际地址" />
        </view>
        <view class="form-item">
          <text class="form-label">联系电话</text>
          <input class="form-input" v-model="formData.physical.phone" placeholder="请输入店铺联系电话" type="number" />
        </view>
      </view>
      
      <!-- 认证协议 -->
      <view class="agreement-section">
        <view class="agreement-item">
          <checkbox :checked="agreementChecked" @click="toggleAgreement" />
          <text class="agreement-text">我已阅读并同意</text>
          <text class="agreement-link" @click="viewAgreement">《商家认证服务协议》</text>
        </view>
      </view>
    </view>
    
    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <button class="action-btn secondary" v-if="currentType" @click="goBack">返回</button>
      <button class="action-btn primary" v-if="currentType" @click="submitVerification" :disabled="!agreementChecked">
        提交认证
      </button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 当前选中的认证类型
      currentType: null,
      
      // 认证类型列表
      verificationTypes: [
        {
          type: 'business',
          name: '营业执照认证',
          desc: '上传营业执照，提升店铺信誉度',
          color: '#FF9900',
          status: 'unverified' // verified: 已认证, pending: 待审核, unverified: 未认证
        },
        {
          type: 'food',
          name: '食品经营许可证',
          desc: '上传食品经营许可证，确保食品安全',
          color: '#007AFF',
          status: 'unverified'
        },
        {
          type: 'physical',
          name: '实体店认证',
          desc: '上传实体店照片，增加用户信任',
          color: '#34C759',
          status: 'unverified'
        }
      ],
      
      // 表单数据
      formData: {
        // 营业执照认证
        business: {
          name: '',
          creditCode: '',
          legalPerson: '',
          address: '',
          establishDate: '',
          termType: 'longterm', // longterm: 长期有效, fixed: 固定期限
          expireDate: '',
          scope: '',
          images: []
        },
        // 食品经营许可证认证
        food: {
          licenseNo: '',
          operatorName: '',
          address: '',
          projects: [],
          expireDate: '',
          images: []
        },
        // 实体店认证
        physical: {
          shopImages: [],
          environmentImages: [],
          address: '',
          phone: ''
        }
      },
      
      // 营业期限选项
      businessTermOptions: [
        { label: '长期有效', value: 'longterm' },
        { label: '固定期限', value: 'fixed' }
      ],
      
      // 经营项目选项
      foodProjectOptions: [
        { label: '预包装食品销售', value: 'prepackaged' },
        { label: '散装食品销售', value: 'bulk' },
        { label: '特殊食品销售', value: 'special' },
        { label: '热食类食品制售', value: 'hot' },
        { label: '冷食类食品制售', value: 'cold' },
        { label: '生食类食品制售', value: 'raw' },
        { label: '糕点类食品制售', value: 'pastry' }
      ],
      
      // 是否同意协议
      agreementChecked: false
    }
  },
  
  onLoad(options) {
    // 如果URL中有type参数，直接进入对应认证类型
    if (options.type) {
      const type = this.verificationTypes.find(item => item.type === options.type);
      if (type) {
        this.selectType(type);
      }
    }
  },
  
  methods: {
    // 返回上一页
    goBack() {
      if (this.currentType) {
        this.currentType = null;
      } else {
        uni.navigateBack();
      }
    },
    
    // 选择认证类型
    selectType(type) {
      this.currentType = type;
    },
    
    // 获取状态文本
    getStatusText(status) {
      const statusMap = {
        'verified': '已认证',
        'pending': '待审核',
        'unverified': '未认证'
      };
      return statusMap[status] || '未认证';
    },
    
    // 日期选择
    onDateChange(type, field, e) {
      this.formData[type][field] = e.detail.value;
    },
    
    // 单选框选择
    onRadioChange(type, field, value) {
      this.formData[type][field] = value;
    },
    
    // 复选框选择
    onCheckboxChange(type, field, value) {
      const index = this.formData[type][field].indexOf(value);
      if (index > -1) {
        this.formData[type][field].splice(index, 1);
      } else {
        this.formData[type][field].push(value);
      }
    },
    
    // 添加图片
    addImage(type, field = 'images') {
      const maxCount = type === 'physical' ? 3 : 4;
      const currentCount = this.formData[type][field].length;
      
      if (currentCount >= maxCount) {
        uni.showToast({
          title: `最多上传${maxCount}张照片`,
          icon: 'none'
        });
        return;
      }
      
      uni.chooseImage({
        count: maxCount - currentCount,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.formData[type][field] = [...this.formData[type][field], ...res.tempFilePaths];
        }
      });
    },
    
    // 删除图片
    deleteImage(type, field = 'images', index) {
      uni.showModal({
        title: '提示',
        content: '确定要删除这张图片吗？',
        success: (res) => {
          if (res.confirm) {
            this.formData[type][field].splice(index, 1);
          }
        }
      });
    },
    
    // 预览图片
    previewImage(index) {
      let images = [];
      
      if (this.currentType.type === 'business') {
        images = this.formData.business.images;
      } else if (this.currentType.type === 'food') {
        images = this.formData.food.images;
      } else if (this.currentType.type === 'physical') {
        // 实体店认证有两类图片，这里简化处理
        images = [...this.formData.physical.shopImages, ...this.formData.physical.environmentImages];
      }
      
      uni.previewImage({
        current: index,
        urls: images
      });
    },
    
    // 切换协议勾选状态
    toggleAgreement() {
      this.agreementChecked = !this.agreementChecked;
    },
    
    // 查看协议
    viewAgreement() {
      uni.navigateTo({
        url: '/pages/merchant/shop/agreement'
      });
    },
    
    // 提交认证
    submitVerification() {
      // 表单验证
      if (!this.validateForm()) {
        return;
      }
      
      // 提交表单
      uni.showLoading({
        title: '提交中...'
      });
      
      // 模拟API请求
      setTimeout(() => {
        uni.hideLoading();
        uni.showToast({
          title: '提交成功',
          icon: 'success'
        });
        
        // 更新认证状态
        const typeIndex = this.verificationTypes.findIndex(item => item.type === this.currentType.type);
        if (typeIndex > -1) {
          this.verificationTypes[typeIndex].status = 'pending';
        }
        
        // 延迟返回上一页
        setTimeout(() => {
          this.goBack();
        }, 1500);
      }, 1500);
    },
    
    // 表单验证
    validateForm() {
      const type = this.currentType.type;
      
      if (type === 'business') {
        const business = this.formData.business;
        if (!business.name.trim()) {
          uni.showToast({
            title: '请输入企业名称',
            icon: 'none'
          });
          return false;
        }
        
        if (!business.creditCode.trim()) {
          uni.showToast({
            title: '请输入统一社会信用代码',
            icon: 'none'
          });
          return false;
        }
        
        if (!business.legalPerson.trim()) {
          uni.showToast({
            title: '请输入法定代表人',
            icon: 'none'
          });
          return false;
        }
        
        if (!business.address.trim()) {
          uni.showToast({
            title: '请输入注册地址',
            icon: 'none'
          });
          return false;
        }
        
        if (!business.establishDate) {
          uni.showToast({
            title: '请选择成立日期',
            icon: 'none'
          });
          return false;
        }
        
        if (business.termType === 'fixed' && !business.expireDate) {
          uni.showToast({
            title: '请选择有效期',
            icon: 'none'
          });
          return false;
        }
        
        if (!business.scope.trim()) {
          uni.showToast({
            title: '请输入经营范围',
            icon: 'none'
          });
          return false;
        }
        
        if (business.images.length === 0) {
          uni.showToast({
            title: '请上传营业执照照片',
            icon: 'none'
          });
          return false;
        }
      } else if (type === 'food') {
        const food = this.formData.food;
        if (!food.licenseNo.trim()) {
          uni.showToast({
            title: '请输入许可证编号',
            icon: 'none'
          });
          return false;
        }
        
        if (!food.operatorName.trim()) {
          uni.showToast({
            title: '请输入经营者名称',
            icon: 'none'
          });
          return false;
        }
        
        if (!food.address.trim()) {
          uni.showToast({
            title: '请输入经营场所',
            icon: 'none'
          });
          return false;
        }
        
        if (food.projects.length === 0) {
          uni.showToast({
            title: '请选择经营项目',
            icon: 'none'
          });
          return false;
        }
        
        if (!food.expireDate) {
          uni.showToast({
            title: '请选择有效期',
            icon: 'none'
          });
          return false;
        }
        
        if (food.images.length === 0) {
          uni.showToast({
            title: '请上传许可证照片',
            icon: 'none'
          });
          return false;
        }
      } else if (type === 'physical') {
        const physical = this.formData.physical;
        if (physical.shopImages.length === 0) {
          uni.showToast({
            title: '请上传店铺门头照片',
            icon: 'none'
          });
          return false;
        }
        
        if (physical.environmentImages.length === 0) {
          uni.showToast({
            title: '请上传店内环境照片',
            icon: 'none'
          });
          return false;
        }
        
        if (!physical.address.trim()) {
          uni.showToast({
            title: '请输入店铺地址',
            icon: 'none'
          });
          return false;
        }
        
        if (!physical.phone.trim()) {
          uni.showToast({
            title: '请输入联系电话',
            icon: 'none'
          });
          return false;
        }
        
        if (!/^1[3-9]\d{9}$/.test(physical.phone)) {
          uni.showToast({
            title: '请输入正确的手机号',
            icon: 'none'
          });
          return false;
        }
      }
      
      return true;
    }
  }
}
</script>

<style lang="scss" scoped>
.shop-verification {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  padding-bottom: 80px;
  
  // 认证类型选择
  .verification-types {
    padding: 10px;
    
    .type-title {
      font-size: 16px;
      font-weight: bold;
      color: #333;
      margin-bottom: 15px;
      padding-left: 5px;
    }
    
    .type-list {
      .type-item {
        background-color: #fff;
        border-radius: 10px;
        padding: 15px;
        margin-bottom: 10px;
        display: flex;
        align-items: center;
        box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
        
        .type-icon {
          width: 50px;
          height: 50px;
          border-radius: 10px;
          margin-right: 15px;
          background-size: 24px 24px;
          background-repeat: no-repeat;
          background-position: center;
          background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjQiIGhlaWdodD0iMjQiIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTEyIDJMMjAgN0gyMlYxOEgxNlYxNkg4VjE4SDJWN0g0TDEyIDJaIiBmaWxsPSJ3aGl0ZSIvPgo8L3N2Zz4=');
        }
        
        .type-info {
          flex: 1;
          
          .type-name {
            font-size: 16px;
            font-weight: bold;
            color: #333;
            display: block;
            margin-bottom: 5px;
          }
          
          .type-desc {
            font-size: 14px;
            color: #666;
          }
        }
        
        .type-status {
          font-size: 14px;
          padding: 3px 8px;
          border-radius: 4px;
          
          &.verified {
            background-color: rgba(52, 199, 89, 0.1);
            color: #34C759;
          }
          
          &.pending {
            background-color: rgba(255, 153, 0, 0.1);
            color: #FF9900;
          }
          
          &.unverified {
            background-color: rgba(153, 153, 153, 0.1);
            color: #999;
          }
        }
      }
    }
  }
  
  // 认证表单
  .verification-form {
    padding: 10px;
    
    .form-header {
      background-color: #fff;
      border-radius: 10px;
      padding: 20px;
      margin-bottom: 15px;
      text-align: center;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
      
      .form-title {
        font-size: 18px;
        font-weight: bold;
        color: #333;
        display: block;
        margin-bottom: 10px;
      }
      
      .form-desc {
        font-size: 14px;
        color: #666;
        line-height: 1.5;
      }
    }
    
    // 表单区块
    .form-section {
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      margin-bottom: 15px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
        margin-bottom: 15px;
        padding-left: 5px;
      }
      
      // 表单项
      .form-item {
        margin-bottom: 15px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .form-label {
          font-size: 14px;
          color: #333;
          display: block;
          margin-bottom: 8px;
        }
        
        .form-input {
          width: 100%;
          height: 44px;
          padding: 0 15px;
          font-size: 14px;
          color: #333;
          background-color: #f8f8f8;
          border-radius: 8px;
          box-sizing: border-box;
        }
        
        .form-textarea {
          width: 100%;
          min-height: 100px;
          padding: 10px 15px;
          font-size: 14px;
          color: #333;
          background-color: #f8f8f8;
          border-radius: 8px;
          box-sizing: border-box;
        }
        
        // 选择器样式
        .picker-content {
          display: flex;
          align-items: center;
          justify-content: space-between;
          height: 44px;
          padding: 0 15px;
          background-color: #f8f8f8;
          border-radius: 8px;
          box-sizing: border-box;
          
          .picker-text {
            font-size: 14px;
            color: #333;
            
            &.placeholder {
              color: #999;
            }
          }
          
          .picker-arrow {
            font-size: 16px;
            color: #999;
          }
        }
        
        // 单选框组
        .radio-group {
          display: flex;
          flex-wrap: wrap;
          
          .radio-item {
            display: flex;
            align-items: center;
            margin-right: 20px;
            margin-bottom: 10px;
            
            .radio-text {
              font-size: 14px;
              color: #333;
              margin-left: 5px;
            }
          }
        }
        
        // 复选框组
        .checkbox-group {
          display: flex;
          flex-wrap: wrap;
          
          .checkbox-item {
            display: flex;
            align-items: center;
            margin-right: 15px;
            margin-bottom: 10px;
            
            .checkbox-text {
              font-size: 14px;
              color: #333;
              margin-left: 5px;
            }
          }
        }
        
        // 图片上传
        .image-upload {
          display: flex;
          flex-wrap: wrap;
          margin: 0 -5px;
          
          .upload-item {
            width: calc(25% - 10px);
            margin: 5px;
            position: relative;
            
            .upload-image {
              width: 100%;
              height: 80px;
              border-radius: 8px;
              object-fit: cover;
            }
            
            .delete-btn {
              position: absolute;
              top: -5px;
              right: -5px;
              width: 20px;
              height: 20px;
              background-color: #FF3B30;
              border-radius: 50%;
              display: flex;
              align-items: center;
              justify-content: center;
              
              .delete-icon {
                color: #fff;
                font-size: 14px;
                line-height: 1;
              }
            }
            
            &.add-image {
              height: 80px;
              border: 1px dashed #ddd;
              border-radius: 8px;
              display: flex;
              flex-direction: column;
              align-items: center;
              justify-content: center;
              
              .add-icon {
                font-size: 20px;
                color: #999;
                margin-bottom: 5px;
              }
              
              .add-text {
                font-size: 12px;
                color: #999;
              }
            }
          }
        }
      }
    }
    
    // 认证协议
    .agreement-section {
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      margin-bottom: 15px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
      
      .agreement-item {
        display: flex;
        align-items: center;
        
        .agreement-text {
          font-size: 14px;
          color: #333;
          margin: 0 5px;
        }
        
        .agreement-link {
          font-size: 14px;
          color: #FF9900;
          text-decoration: underline;
        }
      }
    }
  }
  
  // 底部操作按钮
  .bottom-actions {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background-color: #fff;
    padding: 15px;
    display: flex;
    box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
    
    .action-btn {
      flex: 1;
      height: 44px;
      line-height: 44px;
      text-align: center;
      border-radius: 22px;
      font-size: 16px;
      margin: 0 5px;
      
      &.secondary {
        background-color: #f5f5f5;
        color: #666;
        border: 1px solid #ddd;
      }
      
      &.primary {
        background-color: #FF9900;
        color: #fff;
        
        &[disabled] {
          background-color: #f5f5f5;
          color: #999;
        }
      }
    }
  }
}
</style>