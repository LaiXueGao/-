<template>
  <view class="goods-detail">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="商品详情"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
      left-icon="left"
      @clickLeft="goBack"
    >
      <template #right>
        <view class="nav-right" @click="editGoods">
          <uni-icons type="compose" size="22" color="#FFFFFF"></uni-icons>
        </view>
      </template>
    </uni-nav-bar>
    
    <view class="container" v-if="goodsDetail">
      <!-- 商品基本信息 -->
      <view class="goods-basic">
        <image class="goods-image" :src="goodsDetail.image" mode="aspectFill"></image>
        <view class="goods-info">
          <text class="goods-name">{{ goodsDetail.name }}</text>
          <text class="goods-desc" v-if="goodsDetail.description">{{ goodsDetail.description }}</text>
          <view class="goods-price-stock">
            <text class="goods-price">¥{{ goodsDetail.price }}</text>
            <text class="goods-stock">库存: {{ goodsDetail.stock }}</text>
          </view>
          <view class="goods-category">
            <text class="category-label">分类:</text>
            <text class="category-name">{{ goodsDetail.categoryName }}</text>
          </view>
          <view class="goods-status">
            <text class="status-tag" :class="goodsDetail.status">{{ getStatusText(goodsDetail.status) }}</text>
          </view>
        </view>
      </view>
      
      <!-- 商品图片 -->
      <view class="goods-images" v-if="goodsDetail.images && goodsDetail.images.length > 0">
        <view class="section-header">
          <text class="section-title">商品图片</text>
        </view>
        <view class="image-list">
          <image 
            class="image-item" 
            v-for="(image, index) in goodsDetail.images" 
            :key="index"
            :src="image" 
            mode="aspectFill"
            @click="previewImage(image, goodsDetail.images)"
          ></image>
        </view>
      </view>
      
      <!-- 商品规格 -->
      <view class="goods-specs" v-if="goodsDetail.specs && goodsDetail.specs.length > 0">
        <view class="section-header">
          <text class="section-title">商品规格</text>
        </view>
        <view class="specs-list">
          <view class="specs-item" v-for="(spec, index) in goodsDetail.specs" :key="index">
            <text class="specs-name">{{ spec.name }}</text>
            <text class="specs-price">¥{{ spec.price }}</text>
            <text class="specs-stock">库存: {{ spec.stock }}</text>
          </view>
        </view>
      </view>
      
      <!-- 商品详情 -->
      <view class="goods-content" v-if="goodsDetail.content">
        <view class="section-header">
          <text class="section-title">商品详情</text>
        </view>
        <view class="content-rich-text">
          <rich-text :nodes="goodsDetail.content"></rich-text>
        </view>
      </view>
      
      <!-- 销售数据 -->
      <view class="sales-data">
        <view class="section-header">
          <text class="section-title">销售数据</text>
        </view>
        <view class="data-stats">
          <view class="data-item">
            <text class="data-value">{{ goodsDetail.salesCount || 0 }}</text>
            <text class="data-label">总销量</text>
          </view>
          <view class="data-item">
            <text class="data-value">{{ goodsDetail.viewCount || 0 }}</text>
            <text class="data-label">浏览量</text>
          </view>
          <view class="data-item">
            <text class="data-value">{{ goodsDetail.favoriteCount || 0 }}</text>
            <text class="data-label">收藏数</text>
          </view>
          <view class="data-item">
            <text class="data-value">{{ goodsDetail.rating || '0.0' }}</text>
            <text class="data-label">评分</text>
          </view>
        </view>
      </view>
      
      <!-- 创建时间 -->
      <view class="create-time">
        <view class="section-header">
          <text class="section-title">创建时间</text>
        </view>
        <view class="time-info">
          <text class="time-text">{{ goodsDetail.createTime }}</text>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="action-buttons">
        <button class="action-btn off-shelf" v-if="goodsDetail.status === 'on_sale'" @click="toggleGoodsStatus('off_shelf')">
          下架商品
        </button>
        <button class="action-btn on-sale" v-else @click="toggleGoodsStatus('on_sale')">
          上架商品
        </button>
        <button class="action-btn delete" @click="deleteGoods">
          删除商品
        </button>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <image class="empty-icon" src="/static/images/empty-goods.png" mode="aspectFit"></image>
      <text class="empty-text">商品不存在或已删除</text>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 商品ID
      goodsId: null,
      
      // 商品详情
      goodsDetail: null
    }
  },
  
  onLoad(options) {
    if (options.id) {
      this.goodsId = options.id;
      this.loadGoodsDetail();
    }
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack();
    },
    
    // 加载商品详情
    loadGoodsDetail() {
      // 模拟API请求
      uni.showLoading({
        title: '加载中...'
      });
      
      setTimeout(() => {
        // 模拟数据
        this.goodsDetail = {
          id: 1,
          name: '麻辣香锅套餐',
          description: '香辣可口，配菜丰富',
          price: '38.00',
          stock: 50,
          status: 'on_sale',
          image: 'https://picsum.photos/seed/goods1/400/400.jpg',
          images: [
            'https://picsum.photos/seed/goods1-1/400/400.jpg',
            'https://picsum.photos/seed/goods1-2/400/400.jpg',
            'https://picsum.photos/seed/goods1-3/400/400.jpg'
          ],
          categoryId: 2,
          categoryName: '主食',
          specs: [
            {
              name: '微辣',
              price: '38.00',
              stock: 30
            },
            {
              name: '中辣',
              price: '38.00',
              stock: 15
            },
            {
              name: '特辣',
              price: '38.00',
              stock: 5
            }
          ],
          content: '<p>麻辣香锅是一道色香味俱全的传统名菜，属于川菜系。此菜味道香麻辣，肉质鲜嫩，营养丰富，深受大众喜爱。</p><p>主要食材：各种蔬菜、肉类、豆制品等</p><p>口味特点：麻辣鲜香，回味无穷</p>',
          salesCount: 120,
          viewCount: 580,
          favoriteCount: 45,
          rating: '4.8',
          createTime: '2023-05-01 10:30:15'
        };
        
        uni.hideLoading();
      }, 1000);
    },
    
    // 编辑商品
    editGoods() {
      uni.navigateTo({
        url: `/pages/merchant/goods/edit?id=${this.goodsId}`
      });
    },
    
    // 切换商品状态
    toggleGoodsStatus(status) {
      const action = status === 'on_sale' ? '上架' : '下架';
      
      uni.showModal({
        title: `确认${action}`,
        content: `确定要${action}商品"${this.goodsDetail.name}"吗？`,
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: `${action}中...`
            });
            
            setTimeout(() => {
              // 更新商品状态
              this.goodsDetail.status = status;
              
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
    
    // 删除商品
    deleteGoods() {
      uni.showModal({
        title: '确认删除',
        content: `确定要删除商品"${this.goodsDetail.name}"吗？删除后不可恢复。`,
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: '删除中...'
            });
            
            setTimeout(() => {
              uni.hideLoading();
              uni.showToast({
                title: '删除成功',
                icon: 'success'
              });
              
              // 返回上一页
              setTimeout(() => {
                uni.navigateBack();
              }, 1500);
            }, 1000);
          }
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
    
    // 获取状态文本
    getStatusText(status) {
      const statusMap = {
        'on_sale': '在售',
        'out_of_stock': '已售罄',
        'off_shelf': '已下架'
      };
      return statusMap[status] || status;
    }
  }
}
</script>

<style lang="scss" scoped>
.goods-detail {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 导航栏右侧按钮
  .nav-right {
    padding: 0 15px;
  }
  
  // 商品基本信息
  .goods-basic {
    display: flex;
    background-color: #fff;
    padding: 15px;
    margin-bottom: 10px;
    
    .goods-image {
      width: 100px;
      height: 100px;
      border-radius: 8px;
      margin-right: 15px;
    }
    
    .goods-info {
      flex: 1;
      
      .goods-name {
        display: block;
        font-size: 18px;
        font-weight: bold;
        color: #333;
        margin-bottom: 8px;
      }
      
      .goods-desc {
        display: block;
        font-size: 14px;
        color: #666;
        margin-bottom: 10px;
        line-height: 1.5;
      }
      
      .goods-price-stock {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;
        
        .goods-price {
          font-size: 18px;
          font-weight: bold;
          color: #FF3B30;
        }
        
        .goods-stock {
          font-size: 14px;
          color: #666;
        }
      }
      
      .goods-category {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        
        .category-label {
          font-size: 14px;
          color: #666;
          margin-right: 5px;
        }
        
        .category-name {
          font-size: 14px;
          color: #333;
        }
      }
      
      .goods-status {
        .status-tag {
          display: inline-block;
          padding: 4px 8px;
          font-size: 12px;
          border-radius: 4px;
          
          &.on_sale {
            background-color: #E8F5E9;
            color: #4CAF50;
          }
          
          &.out_of_stock {
            background-color: #FFF3E0;
            color: #FF9800;
          }
          
          &.off_shelf {
            background-color: #EEEEEE;
            color: #9E9E9E;
          }
        }
      }
    }
  }
  
  // 通用区块样式
  .goods-images,
  .goods-specs,
  .goods-content,
  .sales-data,
  .create-time {
    background-color: #fff;
    margin-bottom: 10px;
    overflow: hidden;
    
    .section-header {
      padding: 15px;
      border-bottom: 1px solid #f0f0f0;
      
      .section-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
    }
  }
  
  // 商品图片
  .goods-images {
    .image-list {
      display: flex;
      flex-wrap: wrap;
      padding: 15px;
      
      .image-item {
        width: 100px;
        height: 100px;
        border-radius: 6px;
        margin-right: 10px;
        margin-bottom: 10px;
      }
    }
  }
  
  // 商品规格
  .goods-specs {
    .specs-list {
      padding: 15px;
      
      .specs-item {
        display: flex;
        align-items: center;
        padding: 10px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .specs-name {
          flex: 1;
          font-size: 14px;
          color: #333;
        }
        
        .specs-price {
          width: 80px;
          font-size: 14px;
          color: #FF3B30;
          text-align: right;
        }
        
        .specs-stock {
          width: 80px;
          font-size: 14px;
          color: #666;
          text-align: right;
        }
      }
    }
  }
  
  // 商品详情
  .goods-content {
    .content-rich-text {
      padding: 15px;
      font-size: 14px;
      color: #333;
      line-height: 1.6;
    }
  }
  
  // 销售数据
  .sales-data {
    .data-stats {
      display: flex;
      padding: 15px;
      
      .data-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .data-value {
          font-size: 18px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .data-label {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
  
  // 创建时间
  .create-time {
    .time-info {
      padding: 15px;
      
      .time-text {
        font-size: 14px;
        color: #666;
      }
    }
  }
  
  // 操作按钮
  .action-buttons {
    display: flex;
    padding: 15px;
    margin: 10px;
    background-color: #fff;
    border-radius: 10px;
    
    .action-btn {
      flex: 1;
      height: 44px;
      line-height: 44px;
      text-align: center;
      border-radius: 22px;
      font-size: 16px;
      margin: 0 5px;
      border: none;
      
      &.on-sale {
        background-color: #FF9900;
        color: #fff;
      }
      
      &.off-shelf {
        background-color: #FF9800;
        color: #fff;
      }
      
      &.delete {
        background-color: #FF3B30;
        color: #fff;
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