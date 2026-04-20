<template>
  <view class="goods-list">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="商品管理"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    >
      <template #right>
        <view class="nav-right" @click="addGoods">
          <uni-icons type="plus" size="22" color="#FFFFFF"></uni-icons>
        </view>
      </template>
    </uni-nav-bar>
    
    <view class="container">
      <!-- 搜索栏 -->
      <view class="search-bar">
        <uni-search-bar
          v-model="searchKeyword"
          placeholder="搜索商品名称"
          @input="onSearchInput"
          @confirm="onSearchConfirm"
          @clear="onSearchClear"
          focus-color="#FF9900"
          bg-color="#f5f5f5"
        />
      </view>
      
      <!-- 筛选栏 -->
      <view class="filter-bar">
        <view class="filter-item" @click="toggleCategoryFilter">
          <text class="filter-text">{{ currentCategory ? currentCategory.name : '全部分类' }}</text>
          <uni-icons type="down" size="14" color="#666"></uni-icons>
        </view>
        <view class="filter-item" @click="toggleStatusFilter">
          <text class="filter-text">{{ currentStatus ? currentStatus.name : '全部状态' }}</text>
          <uni-icons type="down" size="14" color="#666"></uni-icons>
        </view>
        <view class="filter-item" @click="toggleSortFilter">
          <text class="filter-text">{{ currentSort ? currentSort.name : '默认排序' }}</text>
          <uni-icons type="down" size="14" color="#666"></uni-icons>
        </view>
      </view>
      
      <!-- 商品统计 -->
      <view class="goods-stats">
        <view class="stat-item">
          <text class="stat-value">{{ goodsStats.total }}</text>
          <text class="stat-label">全部商品</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ goodsStats.onSale }}</text>
          <text class="stat-label">在售商品</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ goodsStats.outOfStock }}</text>
          <text class="stat-label">已售罄</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ goodsStats.offShelf }}</text>
          <text class="stat-label">已下架</text>
        </view>
      </view>
      
      <!-- 商品列表 -->
      <view class="goods-container" v-if="goodsList.length > 0">
        <view class="goods-item" v-for="(item, index) in goodsList" :key="index" @click="viewGoodsDetail(item.id)">
          <image class="goods-image" :src="item.image" mode="aspectFill"></image>
          <view class="goods-info">
            <text class="goods-name">{{ item.name }}</text>
            <text class="goods-desc" v-if="item.description">{{ item.description }}</text>
            <view class="goods-price-stock">
              <text class="goods-price">¥{{ item.price }}</text>
              <text class="goods-stock">库存: {{ item.stock }}</text>
            </view>
            <view class="goods-status">
              <text class="status-tag" :class="item.status">{{ getStatusText(item.status) }}</text>
            </view>
          </view>
          <view class="goods-actions">
            <button class="action-btn" @click.stop="editGoods(item.id)">编辑</button>
            <button class="action-btn" :class="item.status === 'on_sale' ? 'danger' : 'primary'" @click.stop="toggleGoodsStatus(item)">
              {{ item.status === 'on_sale' ? '下架' : '上架' }}
            </button>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view class="empty-state" v-else>
        <image class="empty-icon" src="/static/images/empty-goods.png" mode="aspectFit"></image>
        <text class="empty-text">暂无商品</text>
        <button class="add-btn" @click="addGoods">添加商品</button>
      </view>
      
      <!-- 加载更多 -->
      <view class="load-more" v-if="goodsList.length > 0 && hasMore">
        <text class="load-more-text">加载中...</text>
      </view>
      <view class="no-more" v-if="goodsList.length > 0 && !hasMore">
        <text class="no-more-text">没有更多了</text>
      </view>
    </view>
    
    <!-- 分类筛选弹窗 -->
    <uni-popup ref="categoryPopup" type="bottom">
      <view class="filter-popup">
        <view class="popup-header">
          <text class="popup-title">选择分类</text>
          <view class="close-btn" @click="closeCategoryFilter">×</view>
        </view>
        <view class="popup-content">
          <view class="filter-options">
            <view 
              class="filter-option" 
              :class="{ active: !currentCategory }"
              @click="selectCategory(null)"
            >
              <text>全部分类</text>
            </view>
            <view 
              class="filter-option" 
              v-for="(category, index) in categories" 
              :key="index"
              :class="{ active: currentCategory && currentCategory.id === category.id }"
              @click="selectCategory(category)"
            >
              <text>{{ category.name }}</text>
            </view>
          </view>
        </view>
      </view>
    </uni-popup>
    
    <!-- 状态筛选弹窗 -->
    <uni-popup ref="statusPopup" type="bottom">
      <view class="filter-popup">
        <view class="popup-header">
          <text class="popup-title">选择状态</text>
          <view class="close-btn" @click="closeStatusFilter">×</view>
        </view>
        <view class="popup-content">
          <view class="filter-options">
            <view 
              class="filter-option" 
              :class="{ active: !currentStatus }"
              @click="selectStatus(null)"
            >
              <text>全部状态</text>
            </view>
            <view 
              class="filter-option" 
              v-for="(status, index) in statusOptions" 
              :key="index"
              :class="{ active: currentStatus && currentStatus.value === status.value }"
              @click="selectStatus(status)"
            >
              <text>{{ status.name }}</text>
            </view>
          </view>
        </view>
      </view>
    </uni-popup>
    
    <!-- 排序筛选弹窗 -->
    <uni-popup ref="sortPopup" type="bottom">
      <view class="filter-popup">
        <view class="popup-header">
          <text class="popup-title">选择排序</text>
          <view class="close-btn" @click="closeSortFilter">×</view>
        </view>
        <view class="popup-content">
          <view class="filter-options">
            <view 
              class="filter-option" 
              v-for="(sort, index) in sortOptions" 
              :key="index"
              :class="{ active: currentSort && currentSort.value === sort.value }"
              @click="selectSort(sort)"
            >
              <text>{{ sort.name }}</text>
            </view>
          </view>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      // 搜索关键词
      searchKeyword: '',
      
      // 当前筛选条件
      currentCategory: null,
      currentStatus: null,
      currentSort: { value: 'default', name: '默认排序' },
      
      // 筛选选项
      categories: [
        { id: 1, name: '热销商品' },
        { id: 2, name: '主食' },
        { id: 3, name: '小吃' },
        { id: 4, name: '饮品' },
        { id: 5, name: '套餐' }
      ],
      
      statusOptions: [
        { value: 'on_sale', name: '在售' },
        { value: 'out_of_stock', name: '已售罄' },
        { value: 'off_shelf', name: '已下架' }
      ],
      
      sortOptions: [
        { value: 'default', name: '默认排序' },
        { value: 'sales_desc', name: '销量从高到低' },
        { value: 'sales_asc', name: '销量从低到高' },
        { value: 'price_asc', name: '价格从低到高' },
        { value: 'price_desc', name: '价格从高到低' },
        { value: 'create_time_desc', name: '创建时间从新到旧' },
        { value: 'create_time_asc', name: '创建时间从旧到新' }
      ],
      
      // 商品列表
      goodsList: [],
      
      // 商品统计
      goodsStats: {
        total: 0,
        onSale: 0,
        outOfStock: 0,
        offShelf: 0
      },
      
      // 分页
      page: 1,
      pageSize: 10,
      hasMore: true,
      
      // 加载状态
      loading: false
    }
  },
  
  onLoad() {
    this.loadGoodsList();
    this.loadGoodsStats();
  },
  
  onPullDownRefresh() {
    this.page = 1;
    this.hasMore = true;
    this.loadGoodsList(true);
  },
  
  onReachBottom() {
    if (this.hasMore && !this.loading) {
      this.page++;
      this.loadGoodsList();
    }
  },
  
  methods: {
    // 加载商品列表
    loadGoodsList(isRefresh = false) {
      if (this.loading) return;
      
      this.loading = true;
      
      // 模拟API请求
      setTimeout(() => {
        // 模拟数据
        const mockData = [
          {
            id: 1,
            name: '麻辣香锅套餐',
            description: '香辣可口，配菜丰富',
            price: '38.00',
            stock: 50,
            status: 'on_sale',
            image: 'https://picsum.photos/seed/goods1/200/200.jpg',
            categoryId: 2,
            sales: 120
          },
          {
            id: 2,
            name: '可乐',
            description: '冰镇可乐，解渴解腻',
            price: '5.00',
            stock: 0,
            status: 'out_of_stock',
            image: 'https://picsum.photos/seed/goods2/200/200.jpg',
            categoryId: 4,
            sales: 85
          },
          {
            id: 3,
            name: '炸鸡汉堡套餐',
            description: '香脆炸鸡配汉堡和薯条',
            price: '45.00',
            stock: 30,
            status: 'on_sale',
            image: 'https://picsum.photos/seed/goods3/200/200.jpg',
            categoryId: 5,
            sales: 95
          },
          {
            id: 4,
            name: '珍珠奶茶',
            description: '香浓奶茶配Q弹珍珠',
            price: '12.00',
            stock: 0,
            status: 'off_shelf',
            image: 'https://picsum.photos/seed/goods4/200/200.jpg',
            categoryId: 4,
            sales: 60
          }
        ];
        
        // 应用筛选条件
        let filteredData = mockData.filter(item => {
          // 搜索关键词筛选
          if (this.searchKeyword && !item.name.includes(this.searchKeyword)) {
            return false;
          }
          
          // 分类筛选
          if (this.currentCategory && item.categoryId !== this.currentCategory.id) {
            return false;
          }
          
          // 状态筛选
          if (this.currentStatus && item.status !== this.currentStatus.value) {
            return false;
          }
          
          return true;
        });
        
        // 应用排序
        filteredData.sort((a, b) => {
          switch (this.currentSort.value) {
            case 'sales_desc':
              return b.sales - a.sales;
            case 'sales_asc':
              return a.sales - b.sales;
            case 'price_asc':
              return parseFloat(a.price) - parseFloat(b.price);
            case 'price_desc':
              return parseFloat(b.price) - parseFloat(a.price);
            case 'create_time_desc':
              return b.id - a.id;
            case 'create_time_asc':
              return a.id - b.id;
            default:
              return 0;
          }
        });
        
        // 分页处理
        const start = (this.page - 1) * this.pageSize;
        const end = start + this.pageSize;
        const pageData = filteredData.slice(start, end);
        
        if (isRefresh || this.page === 1) {
          this.goodsList = pageData;
        } else {
          this.goodsList = [...this.goodsList, ...pageData];
        }
        
        // 判断是否还有更多数据
        this.hasMore = this.goodsList.length < filteredData.length;
        
        this.loading = false;
        
        if (isRefresh) {
          uni.stopPullDownRefresh();
        }
      }, 1000);
    },
    
    // 加载商品统计
    loadGoodsStats() {
      // 模拟API请求
      setTimeout(() => {
        this.goodsStats = {
          total: 24,
          onSale: 18,
          outOfStock: 3,
          offShelf: 3
        };
      }, 500);
    },
    
    // 搜索输入
    onSearchInput(e) {
      this.searchKeyword = e.value;
    },
    
    // 搜索确认
    onSearchConfirm() {
      this.page = 1;
      this.hasMore = true;
      this.loadGoodsList();
    },
    
    // 清空搜索
    onSearchClear() {
      this.searchKeyword = '';
      this.page = 1;
      this.hasMore = true;
      this.loadGoodsList();
    },
    
    // 打开分类筛选
    toggleCategoryFilter() {
      this.$refs.categoryPopup.open();
    },
    
    // 关闭分类筛选
    closeCategoryFilter() {
      this.$refs.categoryPopup.close();
    },
    
    // 选择分类
    selectCategory(category) {
      this.currentCategory = category;
      this.closeCategoryFilter();
      this.page = 1;
      this.hasMore = true;
      this.loadGoodsList();
    },
    
    // 打开状态筛选
    toggleStatusFilter() {
      this.$refs.statusPopup.open();
    },
    
    // 关闭状态筛选
    closeStatusFilter() {
      this.$refs.statusPopup.close();
    },
    
    // 选择状态
    selectStatus(status) {
      this.currentStatus = status;
      this.closeStatusFilter();
      this.page = 1;
      this.hasMore = true;
      this.loadGoodsList();
    },
    
    // 打开排序筛选
    toggleSortFilter() {
      this.$refs.sortPopup.open();
    },
    
    // 关闭排序筛选
    closeSortFilter() {
      this.$refs.sortPopup.close();
    },
    
    // 选择排序
    selectSort(sort) {
      this.currentSort = sort;
      this.closeSortFilter();
      this.page = 1;
      this.hasMore = true;
      this.loadGoodsList();
    },
    
    // 查看商品详情
    viewGoodsDetail(id) {
      uni.navigateTo({
        url: `/pages/merchant/goods/detail?id=${id}`
      });
    },
    
    // 添加商品
    addGoods() {
      uni.navigateTo({
        url: '/pages/merchant/goods/add'
      });
    },
    
    // 编辑商品
    editGoods(id) {
      uni.navigateTo({
        url: `/pages/merchant/goods/edit?id=${id}`
      });
    },
    
    // 切换商品状态
    toggleGoodsStatus(goods) {
      const action = goods.status === 'on_sale' ? '下架' : '上架';
      
      uni.showModal({
        title: `确认${action}`,
        content: `确定要${action}商品"${goods.name}"吗？`,
        success: (res) => {
          if (res.confirm) {
            // 模拟API请求
            uni.showLoading({
              title: `${action}中...`
            });
            
            setTimeout(() => {
              // 更新商品状态
              goods.status = goods.status === 'on_sale' ? 'off_shelf' : 'on_sale';
              
              uni.hideLoading();
              uni.showToast({
                title: `${action}成功`,
                icon: 'success'
              });
              
              // 更新统计
              this.loadGoodsStats();
            }, 1000);
          }
        }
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
.goods-list {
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
  
  // 搜索栏
  .search-bar {
    padding: 10px 15px;
    background-color: #fff;
  }
  
  // 筛选栏
  .filter-bar {
    display: flex;
    background-color: #fff;
    border-bottom: 1px solid #f0f0f0;
    
    .filter-item {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      height: 44px;
      
      .filter-text {
        font-size: 14px;
        color: #333;
        margin-right: 5px;
      }
    }
  }
  
  // 商品统计
  .goods-stats {
    display: flex;
    background-color: #fff;
    padding: 15px 0;
    margin-bottom: 10px;
    
    .stat-item {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .stat-value {
        font-size: 18px;
        font-weight: bold;
        color: #333;
        margin-bottom: 5px;
      }
      
      .stat-label {
        font-size: 12px;
        color: #999;
      }
    }
  }
  
  // 商品列表
  .goods-container {
    .goods-item {
      display: flex;
      background-color: #fff;
      padding: 15px;
      margin-bottom: 10px;
      
      .goods-image {
        width: 80px;
        height: 80px;
        border-radius: 6px;
        margin-right: 10px;
      }
      
      .goods-info {
        flex: 1;
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        
        .goods-name {
          font-size: 16px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .goods-desc {
          font-size: 12px;
          color: #999;
          margin-bottom: 8px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
        
        .goods-price-stock {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;
          
          .goods-price {
            font-size: 16px;
            font-weight: bold;
            color: #FF3B30;
          }
          
          .goods-stock {
            font-size: 12px;
            color: #666;
          }
        }
        
        .goods-status {
          .status-tag {
            display: inline-block;
            padding: 2px 6px;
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
      
      .goods-actions {
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        
        .action-btn {
          width: 60px;
          height: 30px;
          line-height: 30px;
          text-align: center;
          font-size: 12px;
          border-radius: 15px;
          border: none;
          margin-bottom: 10px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          &.primary {
            background-color: #FF9900;
            color: #fff;
          }
          
          &.danger {
            background-color: #FF3B30;
            color: #fff;
          }
          
          &:not(.primary):not(.danger) {
            background-color: #f5f5f5;
            color: #666;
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
    padding: 100px 20px;
    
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
      width: 120px;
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
  
  // 加载更多
  .load-more {
    padding: 15px;
    text-align: center;
    
    .load-more-text {
      font-size: 14px;
      color: #999;
    }
  }
  
  // 没有更多
  .no-more {
    padding: 15px;
    text-align: center;
    
    .no-more-text {
      font-size: 14px;
      color: #999;
    }
  }
  
  // 筛选弹窗
  .filter-popup {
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
      max-height: 300px;
      overflow-y: auto;
      
      .filter-options {
        .filter-option {
          padding: 15px;
          border-bottom: 1px solid #f0f0f0;
          
          &:last-child {
            border-bottom: none;
          }
          
          &.active {
            color: #FF9900;
            background-color: #FFF8E1;
          }
          
          text {
            font-size: 14px;
            color: inherit;
          }
        }
      }
    }
  }
}
</style>