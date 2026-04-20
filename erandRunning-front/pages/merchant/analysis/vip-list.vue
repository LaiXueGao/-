<template>
  <view class="vip-list-page">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      title="高价值顾客"
      :fixed="true"
      :shadow="true"
      background-color="#FF9900"
      color="#FFFFFF"
    >
      <view slot="right" @click="exportData">
        <uni-icons type="download" size="20" color="#FFFFFF"></uni-icons>
      </view>
    </uni-nav-bar>
    
    <view class="container">
      <!-- 筛选条件 -->
      <view class="filter-section">
        <view class="filter-row">
          <view class="filter-item">
            <text class="filter-label">消费金额</text>
            <view class="filter-select" @click="showAmountFilter">
              <text class="filter-text">{{ amountFilterText }}</text>
              <uni-icons type="arrowdown" size="12" color="#999"></uni-icons>
            </view>
          </view>
          <view class="filter-item">
            <text class="filter-label">消费频次</text>
            <view class="filter-select" @click="showFrequencyFilter">
              <text class="filter-text">{{ frequencyFilterText }}</text>
              <uni-icons type="arrowdown" size="12" color="#999"></uni-icons>
            </view>
          </view>
        </view>
        <view class="filter-row">
          <view class="filter-item">
            <text class="filter-label">最近消费</text>
            <view class="filter-select" @click="showLastOrderFilter">
              <text class="filter-text">{{ lastOrderFilterText }}</text>
              <uni-icons type="arrowdown" size="12" color="#999"></uni-icons>
            </view>
          </view>
          <view class="filter-item">
            <text class="filter-label">排序方式</text>
            <view class="filter-select" @click="showSortFilter">
              <text class="filter-text">{{ sortFilterText }}</text>
              <uni-icons type="arrowdown" size="12" color="#999"></uni-icons>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 搜索框 -->
      <view class="search-section">
        <view class="search-box">
          <uni-icons type="search" size="16" color="#999"></uni-icons>
          <input 
            class="search-input" 
            placeholder="搜索顾客姓名或手机号" 
            v-model="searchKeyword"
            @input="onSearchInput"
          />
          <view class="search-clear" v-if="searchKeyword" @click="clearSearch">
            <uni-icons type="clear" size="16" color="#999"></uni-icons>
          </view>
        </view>
      </view>
      
      <!-- 统计数据 -->
      <view class="stats-section">
        <view class="stats-card">
          <view class="stats-item">
            <text class="stats-value">{{ statsData.totalCount }}</text>
            <text class="stats-label">高价值顾客</text>
          </view>
          <view class="stats-item">
            <text class="stats-value">¥{{ statsData.totalAmount }}</text>
            <text class="stats-label">累计消费</text>
          </view>
          <view class="stats-item">
            <text class="stats-value">¥{{ statsData.avgAmount }}</text>
            <text class="stats-label">人均消费</text>
          </view>
          <view class="stats-item">
            <text class="stats-value">{{ statsData.avgOrders }}</text>
            <text class="stats-label">人均订单</text>
          </view>
        </view>
      </view>
      
      <!-- 顾客列表 -->
      <view class="customer-list">
        <view 
          class="customer-item" 
          v-for="(item, index) in customerList" 
          :key="index"
          @click="goToCustomerDetail(item.id)"
        >
          <view class="customer-info">
            <image class="customer-avatar" :src="item.avatar" mode="aspectFill"></image>
            <view class="customer-basic">
              <view class="customer-name-row">
                <text class="customer-name">{{ item.name }}</text>
                <view class="customer-tag" :style="{ backgroundColor: item.tagColor }">
                  <text class="tag-text">{{ item.tag }}</text>
                </view>
              </view>
              <text class="customer-phone">{{ item.phone }}</text>
              <text class="customer-join-time">注册时间：{{ item.joinTime }}</text>
            </view>
          </view>
          
          <view class="customer-data">
            <view class="data-row">
              <view class="data-item">
                <text class="data-label">订单数</text>
                <text class="data-value">{{ item.orderCount }}</text>
              </view>
              <view class="data-item">
                <text class="data-label">消费额</text>
                <text class="data-value">¥{{ item.totalAmount }}</text>
              </view>
            </view>
            <view class="data-row">
              <view class="data-item">
                <text class="data-label">客单价</text>
                <text class="data-value">¥{{ item.avgAmount }}</text>
              </view>
              <view class="data-item">
                <text class="data-label">最近消费</text>
                <text class="data-value">{{ item.lastOrderTime }}</text>
              </view>
            </view>
          </view>
          
          <view class="customer-actions">
            <view class="action-btn" @click.stop="sendMessage(item)">
              <uni-icons type="chat" size="16" color="#FF9900"></uni-icons>
              <text class="action-text">发消息</text>
            </view>
            <view class="action-btn" @click.stop="sendCoupon(item)">
              <uni-icons type="gift" size="16" color="#52C41A"></uni-icons>
              <text class="action-text">发优惠券</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 加载更多 -->
      <view class="load-more" v-if="hasMore">
        <text class="load-more-text">加载中...</text>
      </view>
      
      <!-- 无更多数据 -->
      <view class="no-more" v-if="!hasMore && customerList.length > 0">
        <text class="no-more-text">没有更多数据了</text>
      </view>
      
      <!-- 空状态 -->
      <view class="empty-state" v-if="customerList.length === 0 && !loading">
        <image class="empty-image" src="/static/images/empty-customer.png" mode="aspectFit"></image>
        <text class="empty-text">暂无高价值顾客</text>
        <text class="empty-desc">顾客消费达到一定标准后将显示在这里</text>
      </view>
    </view>
    
    <!-- 消费金额筛选弹窗 -->
    <uni-popup ref="amountFilterPopup" type="bottom">
      <view class="filter-popup">
        <view class="popup-header">
          <text class="popup-title">消费金额筛选</text>
          <view class="popup-close" @click="closeAmountFilter">
            <uni-icons type="close" size="20" color="#999"></uni-icons>
          </view>
        </view>
        <view class="popup-content">
          <view class="filter-options">
            <view 
              class="filter-option" 
              :class="{ active: currentAmountFilter === item.value }"
              v-for="(item, index) in amountFilterOptions" 
              :key="index"
              @click="selectAmountFilter(item.value, item.label)"
            >
              <text class="option-text">{{ item.label }}</text>
              <uni-icons 
                type="checkmarkempty" 
                size="16" 
                color="#FF9900" 
                v-if="currentAmountFilter === item.value"
              ></uni-icons>
            </view>
          </view>
          <view class="custom-range" v-if="currentAmountFilter === 'custom'">
            <view class="range-input">
              <input 
                class="range-field" 
                type="number" 
                placeholder="最小金额" 
                v-model="minAmount"
              />
              <text class="range-separator">-</text>
              <input 
                class="range-field" 
                type="number" 
                placeholder="最大金额" 
                v-model="maxAmount"
              />
            </view>
          </view>
          <view class="popup-buttons">
            <view class="popup-button reset" @click="resetAmountFilter">重置</view>
            <view class="popup-button confirm" @click="confirmAmountFilter">确定</view>
          </view>
        </view>
      </view>
    </uni-popup>
    
    <!-- 消费频次筛选弹窗 -->
    <uni-popup ref="frequencyFilterPopup" type="bottom">
      <view class="filter-popup">
        <view class="popup-header">
          <text class="popup-title">消费频次筛选</text>
          <view class="popup-close" @click="closeFrequencyFilter">
            <uni-icons type="close" size="20" color="#999"></uni-icons>
          </view>
        </view>
        <view class="popup-content">
          <view class="filter-options">
            <view 
              class="filter-option" 
              :class="{ active: currentFrequencyFilter === item.value }"
              v-for="(item, index) in frequencyFilterOptions" 
              :key="index"
              @click="selectFrequencyFilter(item.value, item.label)"
            >
              <text class="option-text">{{ item.label }}</text>
              <uni-icons 
                type="checkmarkempty" 
                size="16" 
                color="#FF9900" 
                v-if="currentFrequencyFilter === item.value"
              ></uni-icons>
            </view>
          </view>
          <view class="popup-buttons">
            <view class="popup-button reset" @click="resetFrequencyFilter">重置</view>
            <view class="popup-button confirm" @click="confirmFrequencyFilter">确定</view>
          </view>
        </view>
      </view>
    </uni-popup>
    
    <!-- 最近消费筛选弹窗 -->
    <uni-popup ref="lastOrderFilterPopup" type="bottom">
      <view class="filter-popup">
        <view class="popup-header">
          <text class="popup-title">最近消费筛选</text>
          <view class="popup-close" @click="closeLastOrderFilter">
            <uni-icons type="close" size="20" color="#999"></uni-icons>
          </view>
        </view>
        <view class="popup-content">
          <view class="filter-options">
            <view 
              class="filter-option" 
              :class="{ active: currentLastOrderFilter === item.value }"
              v-for="(item, index) in lastOrderFilterOptions" 
              :key="index"
              @click="selectLastOrderFilter(item.value, item.label)"
            >
              <text class="option-text">{{ item.label }}</text>
              <uni-icons 
                type="checkmarkempty" 
                size="16" 
                color="#FF9900" 
                v-if="currentLastOrderFilter === item.value"
              ></uni-icons>
            </view>
          </view>
          <view class="popup-buttons">
            <view class="popup-button reset" @click="resetLastOrderFilter">重置</view>
            <view class="popup-button confirm" @click="confirmLastOrderFilter">确定</view>
          </view>
        </view>
      </view>
    </uni-popup>
    
    <!-- 排序方式筛选弹窗 -->
    <uni-popup ref="sortFilterPopup" type="bottom">
      <view class="filter-popup">
        <view class="popup-header">
          <text class="popup-title">排序方式</text>
          <view class="popup-close" @click="closeSortFilter">
            <uni-icons type="close" size="20" color="#999"></uni-icons>
          </view>
        </view>
        <view class="popup-content">
          <view class="filter-options">
            <view 
              class="filter-option" 
              :class="{ active: currentSortFilter === item.value }"
              v-for="(item, index) in sortFilterOptions" 
              :key="index"
              @click="selectSortFilter(item.value, item.label)"
            >
              <text class="option-text">{{ item.label }}</text>
              <uni-icons 
                type="checkmarkempty" 
                size="16" 
                color="#FF9900" 
                v-if="currentSortFilter === item.value"
              ></uni-icons>
            </view>
          </view>
          <view class="popup-buttons">
            <view class="popup-button reset" @click="resetSortFilter">重置</view>
            <view class="popup-button confirm" @click="confirmSortFilter">确定</view>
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
      
      // 筛选条件
      currentAmountFilter: 'all',
      amountFilterText: '全部',
      amountFilterOptions: [
        { label: '全部', value: 'all' },
        { label: '500元以下', value: '0-500' },
        { label: '500-1000元', value: '500-1000' },
        { label: '1000-2000元', value: '1000-2000' },
        { label: '2000-5000元', value: '2000-5000' },
        { label: '5000元以上', value: '5000-' },
        { label: '自定义', value: 'custom' }
      ],
      minAmount: '',
      maxAmount: '',
      
      currentFrequencyFilter: 'all',
      frequencyFilterText: '全部',
      frequencyFilterOptions: [
        { label: '全部', value: 'all' },
        { label: '1-3次', value: '1-3' },
        { label: '4-6次', value: '4-6' },
        { label: '7-10次', value: '7-10' },
        { label: '10次以上', value: '10-' }
      ],
      
      currentLastOrderFilter: 'all',
      lastOrderFilterText: '全部',
      lastOrderFilterOptions: [
        { label: '全部', value: 'all' },
        { label: '3天内', value: '3' },
        { label: '7天内', value: '7' },
        { label: '15天内', value: '15' },
        { label: '30天内', value: '30' },
        { label: '30天以上', value: '30+' }
      ],
      
      currentSortFilter: 'amount-desc',
      sortFilterText: '消费额降序',
      sortFilterOptions: [
        { label: '消费额降序', value: 'amount-desc' },
        { label: '消费额升序', value: 'amount-asc' },
        { label: '订单数降序', value: 'order-desc' },
        { label: '订单数升序', value: 'order-asc' },
        { label: '最近消费', value: 'lastorder' },
        { label: '注册时间', value: 'jointime' }
      ],
      
      // 统计数据
      statsData: {
        totalCount: 156,
        totalAmount: '156,890.50',
        avgAmount: '1,005.71',
        avgOrders: '8.5'
      },
      
      // 顾客列表
      customerList: [
        {
          id: '1',
          name: '张先生',
          phone: '138****5678',
          avatar: '/static/images/avatar1.jpg',
          joinTime: '2022-05-12',
          tag: '钻石顾客',
          tagColor: '#722ED1',
          orderCount: 28,
          totalAmount: '2,580.00',
          avgAmount: '92.14',
          lastOrderTime: '2天前'
        },
        {
          id: '2',
          name: '李女士',
          phone: '139****3456',
          avatar: '/static/images/avatar2.jpg',
          joinTime: '2022-03-18',
          tag: '黄金顾客',
          tagColor: '#FA8C16',
          orderCount: 22,
          totalAmount: '1,980.00',
          avgAmount: '90.00',
          lastOrderTime: '5天前'
        },
        {
          id: '3',
          name: '王先生',
          phone: '137****7890',
          avatar: '/static/images/avatar3.jpg',
          joinTime: '2022-06-22',
          tag: '黄金顾客',
          tagColor: '#FA8C16',
          orderCount: 18,
          totalAmount: '1,650.00',
          avgAmount: '91.67',
          lastOrderTime: '1天前'
        },
        {
          id: '4',
          name: '赵女士',
          phone: '136****2345',
          avatar: '/static/images/avatar4.jpg',
          joinTime: '2022-04-05',
          tag: '白银顾客',
          tagColor: '#52C41A',
          orderCount: 15,
          totalAmount: '1,420.00',
          avgAmount: '94.67',
          lastOrderTime: '3天前'
        },
        {
          id: '5',
          name: '陈先生',
          phone: '135****6789',
          avatar: '/static/images/avatar5.jpg',
          joinTime: '2022-07-10',
          tag: '白银顾客',
          tagColor: '#52C41A',
          orderCount: 12,
          totalAmount: '1,180.00',
          avgAmount: '98.33',
          lastOrderTime: '7天前'
        }
      ],
      
      // 加载状态
      loading: false,
      hasMore: true,
      page: 1,
      pageSize: 10
    }
  },
  
  onLoad() {
    this.loadCustomerList();
  },
  
  onReachBottom() {
    if (this.hasMore && !this.loading) {
      this.loadMore();
    }
  },
  
  methods: {
    // 搜索输入
    onSearchInput() {
      // 防抖处理
      clearTimeout(this.searchTimer);
      this.searchTimer = setTimeout(() => {
        this.resetAndLoad();
      }, 500);
    },
    
    // 清除搜索
    clearSearch() {
      this.searchKeyword = '';
      this.resetAndLoad();
    },
    
    // 重置并加载数据
    resetAndLoad() {
      this.page = 1;
      this.hasMore = true;
      this.customerList = [];
      this.loadCustomerList();
    },
    
    // 加载顾客列表
    loadCustomerList() {
      this.loading = true;
      
      // 模拟API请求
      setTimeout(() => {
        // 根据筛选条件生成不同的数据
        let mockData = this.generateMockData();
        
        if (this.page === 1) {
          this.customerList = mockData;
        } else {
          this.customerList = [...this.customerList, ...mockData];
        }
        
        // 判断是否还有更多数据
        this.hasMore = this.page < 3;
        
        this.loading = false;
      }, 800);
    },
    
    // 生成模拟数据
    generateMockData() {
      const tags = [
        { name: '钻石顾客', color: '#722ED1' },
        { name: '黄金顾客', color: '#FA8C16' },
        { name: '白银顾客', color: '#52C41A' },
        { name: '青铜顾客', color: '#1890FF' }
      ];
      
      const mockData = [];
      const count = this.pageSize;
      
      for (let i = 0; i < count; i++) {
        const tagIndex = Math.floor(Math.random() * tags.length);
        const orderCount = Math.floor(Math.random() * 30) + 10;
        const totalAmount = Math.floor(Math.random() * 3000) + 1000;
        
        mockData.push({
          id: `${this.page}-${i}`,
          name: `顾客${this.page}-${i}`,
          phone: `138****${Math.floor(Math.random() * 10000).toString().padStart(4, '0')}`,
          avatar: `/static/images/avatar${(i % 5) + 1}.jpg`,
          joinTime: `2022-${Math.floor(Math.random() * 12) + 1}-${Math.floor(Math.random() * 28) + 1}`,
          tag: tags[tagIndex].name,
          tagColor: tags[tagIndex].color,
          orderCount: orderCount,
          totalAmount: totalAmount.toFixed(2),
          avgAmount: (totalAmount / orderCount).toFixed(2),
          lastOrderTime: `${Math.floor(Math.random() * 30) + 1}天前`
        });
      }
      
      return mockData;
    },
    
    // 加载更多
    loadMore() {
      this.page++;
      this.loadCustomerList();
    },
    
    // 显示消费金额筛选
    showAmountFilter() {
      this.$refs.amountFilterPopup.open();
    },
    
    // 关闭消费金额筛选
    closeAmountFilter() {
      this.$refs.amountFilterPopup.close();
    },
    
    // 选择消费金额筛选
    selectAmountFilter(value, label) {
      this.currentAmountFilter = value;
      this.amountFilterText = label;
    },
    
    // 重置消费金额筛选
    resetAmountFilter() {
      this.currentAmountFilter = 'all';
      this.amountFilterText = '全部';
      this.minAmount = '';
      this.maxAmount = '';
    },
    
    // 确认消费金额筛选
    confirmAmountFilter() {
      this.closeAmountFilter();
      this.resetAndLoad();
    },
    
    // 显示消费频次筛选
    showFrequencyFilter() {
      this.$refs.frequencyFilterPopup.open();
    },
    
    // 关闭消费频次筛选
    closeFrequencyFilter() {
      this.$refs.frequencyFilterPopup.close();
    },
    
    // 选择消费频次筛选
    selectFrequencyFilter(value, label) {
      this.currentFrequencyFilter = value;
      this.frequencyFilterText = label;
    },
    
    // 重置消费频次筛选
    resetFrequencyFilter() {
      this.currentFrequencyFilter = 'all';
      this.frequencyFilterText = '全部';
    },
    
    // 确认消费频次筛选
    confirmFrequencyFilter() {
      this.closeFrequencyFilter();
      this.resetAndLoad();
    },
    
    // 显示最近消费筛选
    showLastOrderFilter() {
      this.$refs.lastOrderFilterPopup.open();
    },
    
    // 关闭最近消费筛选
    closeLastOrderFilter() {
      this.$refs.lastOrderFilterPopup.close();
    },
    
    // 选择最近消费筛选
    selectLastOrderFilter(value, label) {
      this.currentLastOrderFilter = value;
      this.lastOrderFilterText = label;
    },
    
    // 重置最近消费筛选
    resetLastOrderFilter() {
      this.currentLastOrderFilter = 'all';
      this.lastOrderFilterText = '全部';
    },
    
    // 确认最近消费筛选
    confirmLastOrderFilter() {
      this.closeLastOrderFilter();
      this.resetAndLoad();
    },
    
    // 显示排序筛选
    showSortFilter() {
      this.$refs.sortFilterPopup.open();
    },
    
    // 关闭排序筛选
    closeSortFilter() {
      this.$refs.sortFilterPopup.close();
    },
    
    // 选择排序筛选
    selectSortFilter(value, label) {
      this.currentSortFilter = value;
      this.sortFilterText = label;
    },
    
    // 重置排序筛选
    resetSortFilter() {
      this.currentSortFilter = 'amount-desc';
      this.sortFilterText = '消费额降序';
    },
    
    // 确认排序筛选
    confirmSortFilter() {
      this.closeSortFilter();
      this.resetAndLoad();
    },
    
    // 跳转到顾客详情
    goToCustomerDetail(id) {
      uni.navigateTo({
        url: `/pages/merchant/analysis/customer-detail?id=${id}`
      });
    },
    
    // 发送消息
    sendMessage(customer) {
      uni.showToast({
        title: `正在向${customer.name}发送消息`,
        icon: 'none'
      });
    },
    
    // 发送优惠券
    sendCoupon(customer) {
      uni.navigateTo({
        url: `/pages/merchant/marketing/send-coupon?customerId=${customer.id}&customerName=${customer.name}`
      });
    },
    
    // 导出数据
    exportData() {
      uni.showLoading({
        title: '导出中...'
      });
      
      // 模拟导出操作
      setTimeout(() => {
        uni.hideLoading();
        uni.showToast({
          title: '数据已导出',
          icon: 'success'
        });
      }, 1500);
    }
  }
}
</script>

<style lang="scss" scoped>
.vip-list-page {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-top: 44px;
  
  .container {
    padding-bottom: 20px;
  }
  
  // 筛选条件
  .filter-section {
    background-color: #fff;
    padding: 15px;
    margin-bottom: 10px;
    
    .filter-row {
      display: flex;
      margin-bottom: 10px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .filter-item {
        flex: 1;
        display: flex;
        align-items: center;
        margin-right: 10px;
        
        &:last-child {
          margin-right: 0;
        }
        
        .filter-label {
          font-size: 14px;
          color: #666;
          margin-right: 8px;
          white-space: nowrap;
        }
        
        .filter-select {
          flex: 1;
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 8px 10px;
          background-color: #f5f5f5;
          border-radius: 4px;
          
          .filter-text {
            font-size: 14px;
            color: #333;
          }
        }
      }
    }
  }
  
  // 搜索框
  .search-section {
    padding: 0 15px 10px;
    
    .search-box {
      display: flex;
      align-items: center;
      padding: 10px 15px;
      background-color: #fff;
      border-radius: 20px;
      
      .search-input {
        flex: 1;
        margin-left: 10px;
        font-size: 14px;
        color: #333;
      }
      
      .search-clear {
        margin-left: 10px;
      }
    }
  }
  
  // 统计数据
  .stats-section {
    margin: 0 15px 10px;
    
    .stats-card {
      display: flex;
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      
      .stats-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .stats-value {
          font-size: 16px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .stats-label {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
  
  // 顾客列表
  .customer-list {
    margin: 0 15px;
    
    .customer-item {
      background-color: #fff;
      border-radius: 10px;
      padding: 15px;
      margin-bottom: 10px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .customer-info {
        display: flex;
        margin-bottom: 15px;
        
        .customer-avatar {
          width: 50px;
          height: 50px;
          border-radius: 50%;
          margin-right: 12px;
        }
        
        .customer-basic {
          flex: 1;
          
          .customer-name-row {
            display: flex;
            align-items: center;
            margin-bottom: 5px;
            
            .customer-name {
              font-size: 16px;
              font-weight: bold;
              color: #333;
              margin-right: 8px;
            }
            
            .customer-tag {
              padding: 2px 8px;
              border-radius: 10px;
              
              .tag-text {
                font-size: 10px;
                color: #fff;
              }
            }
          }
          
          .customer-phone {
            display: block;
            font-size: 14px;
            color: #666;
            margin-bottom: 3px;
          }
          
          .customer-join-time {
            font-size: 12px;
            color: #999;
          }
        }
      }
      
      .customer-data {
        background-color: #f9f9f9;
        border-radius: 8px;
        padding: 12px;
        margin-bottom: 12px;
        
        .data-row {
          display: flex;
          margin-bottom: 8px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .data-item {
            flex: 1;
            display: flex;
            flex-direction: column;
            align-items: center;
            
            .data-label {
              font-size: 12px;
              color: #999;
              margin-bottom: 3px;
            }
            
            .data-value {
              font-size: 14px;
              font-weight: bold;
              color: #333;
            }
          }
        }
      }
      
      .customer-actions {
        display: flex;
        justify-content: space-between;
        
        .action-btn {
          flex: 1;
          display: flex;
          align-items: center;
          justify-content: center;
          padding: 8px;
          border-radius: 6px;
          background-color: #f5f5f5;
          margin-right: 10px;
          
          &:last-child {
            margin-right: 0;
          }
          
          .action-text {
            font-size: 14px;
            color: #333;
            margin-left: 5px;
          }
        }
      }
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
  
  // 无更多数据
  .no-more {
    padding: 15px;
    text-align: center;
    
    .no-more-text {
      font-size: 14px;
      color: #999;
    }
  }
  
  // 空状态
  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 60px 20px;
    
    .empty-image {
      width: 120px;
      height: 120px;
      margin-bottom: 20px;
    }
    
    .empty-text {
      font-size: 16px;
      color: #333;
      margin-bottom: 10px;
    }
    
    .empty-desc {
      font-size: 14px;
      color: #999;
      text-align: center;
    }
  }
}

// 筛选弹窗
.filter-popup {
  background-color: #fff;
  border-radius: 10px 10px 0 0;
  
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
    
    .popup-close {
      padding: 5px;
    }
  }
  
  .popup-content {
    padding: 15px;
    
    .filter-options {
      max-height: 300px;
      overflow-y: auto;
      
      .filter-option {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        &.active {
          .option-text {
            color: #FF9900;
          }
        }
        
        .option-text {
          font-size: 14px;
          color: #333;
        }
      }
    }
    
    .custom-range {
      margin-top: 15px;
      
      .range-input {
        display: flex;
        align-items: center;
        
        .range-field {
          flex: 1;
          padding: 10px;
          background-color: #f5f5f5;
          border-radius: 4px;
          font-size: 14px;
          color: #333;
          text-align: center;
        }
        
        .range-separator {
          margin: 0 10px;
          font-size: 16px;
          color: #666;
        }
      }
    }
    
    .popup-buttons {
      display: flex;
      margin-top: 20px;
      
      .popup-button {
        flex: 1;
        padding: 12px;
        text-align: center;
        font-size: 16px;
        border-radius: 4px;
        
        &.reset {
          background-color: #f5f5f5;
          color: #666;
          margin-right: 10px;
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