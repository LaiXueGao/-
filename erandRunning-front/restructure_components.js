const fs = require('fs');
const path = require('path');

// Ensure components dirs exist
function ensureDir(dir) {
    if (!fs.existsSync(dir)) fs.mkdirSync(dir, { recursive: true });
}

ensureDir('components/user-order-list');
ensureDir('components/delivery-order-list');

// 1. Move user-list.vue to components
if (fs.existsSync('pages/user/order/user-list.vue')) {
    const userContent = fs.readFileSync('pages/user/order/user-list.vue', 'utf8');
    fs.writeFileSync('components/user-order-list/user-order-list.vue', userContent, 'utf8');
    fs.unlinkSync('pages/user/order/user-list.vue');
}

// 2. Move delivery orders list to components
const deliveryListContent = fs.readFileSync('pages/delivery/orders/list.vue', 'utf8');
if (!deliveryListContent.includes('<delivery-order-list')) {
    fs.writeFileSync('components/delivery-order-list/delivery-order-list.vue', deliveryListContent, 'utf8');
    
    // Create thin wrapper for delivery/orders/list.vue
    const deliveryWrapper = `<template>
    <delivery-order-list ref="list"></delivery-order-list>
</template>
<script>
// 使用 easycom 自动引入，或者手动引入
import DeliveryOrderList from '@/components/delivery-order-list/delivery-order-list.vue';

export default {
    components: { DeliveryOrderList },
    onLoad(options) {
        this.$nextTick(() => {
            if (this.$refs.list && this.$refs.list.onLoad) {
                this.$refs.list.onLoad(options);
            }
        });
    },
    onShow() {
        this.$nextTick(() => {
            if (this.$refs.list && this.$refs.list.onShow) {
                this.$refs.list.onShow();
            }
        });
    },
    onPullDownRefresh() {
        if (this.$refs.list && this.$refs.list.onPullDownRefresh) {
            this.$refs.list.onPullDownRefresh();
        } else {
            uni.stopPullDownRefresh();
        }
    },
    onReachBottom() {
        if (this.$refs.list && this.$refs.list.onReachBottom) {
            this.$refs.list.onReachBottom();
        } else if (this.$refs.list && this.$refs.list.loadMore) {
            this.$refs.list.loadMore();
        }
    }
}
</script>
`;
    fs.writeFileSync('pages/delivery/orders/list.vue', deliveryWrapper, 'utf8');
}

// 3. Update pages/user/order/list.vue
const userListWrapper = `<template>
    <view class="container">
        <!-- 骑手版本 -->
        <view class="full-height" v-show="currentRole === 'delivery'">
            <delivery-order-list ref="deliveryList"></delivery-order-list>
        </view>
        
        <!-- 用户版本 -->
        <view class="full-height" v-show="currentRole === 'user'">
            <user-order-list ref="userList"></user-order-list>
        </view>
    </view>
</template>

<script>
import DeliveryOrderList from '@/components/delivery-order-list/delivery-order-list.vue';
import UserOrderList from '@/components/user-order-list/user-order-list.vue';

export default {
    components: {
        DeliveryOrderList,
        UserOrderList
    },
    data() {
        return {
            currentRole: 'user',
            options: {}
        };
    },
    onLoad(options) {
        this.options = options;
        this.currentRole = uni.getStorageSync('currentRole') || 'user';
        
        // Pass onLoad to child
        this.$nextTick(() => {
            if (this.$refs.deliveryList && typeof this.$refs.deliveryList.onLoad === 'function') {
                this.$refs.deliveryList.onLoad(options);
            }
            if (this.$refs.userList && typeof this.$refs.userList.onLoad === 'function') {
                this.$refs.userList.onLoad(options);
            }
        });
    },
    onShow() {
        const newRole = uni.getStorageSync('currentRole') || 'user';
        if (this.currentRole !== newRole) {
            this.currentRole = newRole;
            // Role changed, fire onLoad for new component
            this.$nextTick(() => {
                if (this.currentRole === 'delivery' && this.$refs.deliveryList && typeof this.$refs.deliveryList.onLoad === 'function') {
                    this.$refs.deliveryList.onLoad(this.options);
                }
                if (this.currentRole === 'user' && this.$refs.userList && typeof this.$refs.userList.onLoad === 'function') {
                    this.$refs.userList.onLoad(this.options);
                }
            });
        }
        
        // Pass onShow to child
        this.$nextTick(() => {
            if (this.currentRole === 'delivery' && this.$refs.deliveryList && typeof this.$refs.deliveryList.onShow === 'function') {
                this.$refs.deliveryList.onShow();
            }
            if (this.currentRole === 'user' && this.$refs.userList && typeof this.$refs.userList.onShow === 'function') {
                this.$refs.userList.onShow();
            }
        });
    },
    onPullDownRefresh() {
        if (this.currentRole === 'user' && this.$refs.userList && typeof this.$refs.userList.onPullDownRefresh === 'function') {
            this.$refs.userList.onPullDownRefresh();
        } else if (this.currentRole === 'delivery' && this.$refs.deliveryList) {
            if (this.$refs.deliveryList.page) {
                this.$refs.deliveryList.page = 1;
                this.$refs.deliveryList.orderList = [];
                this.$refs.deliveryList.loadOrderList();
            } else if (typeof this.$refs.deliveryList.onPullDownRefresh === 'function') {
                this.$refs.deliveryList.onPullDownRefresh();
            }
            uni.stopPullDownRefresh();
        } else {
            uni.stopPullDownRefresh();
        }
    },
    onReachBottom() {
        if (this.currentRole === 'user' && this.$refs.userList && typeof this.$refs.userList.onReachBottom === 'function') {
            this.$refs.userList.onReachBottom();
        } else if (this.currentRole === 'delivery' && this.$refs.deliveryList && typeof this.$refs.deliveryList.loadMore === 'function') {
            this.$refs.deliveryList.loadMore();
        } else if (this.currentRole === 'delivery' && this.$refs.deliveryList && typeof this.$refs.deliveryList.onReachBottom === 'function') {
            this.$refs.deliveryList.onReachBottom();
        }
    }
}
</script>

<style>
.container {
    height: 100vh;
}
.full-height {
    display: block;
    height: 100%;
}
</style>
`;
fs.writeFileSync('pages/user/order/list.vue', userListWrapper, 'utf8');

console.log('Restructured components successfully.');
