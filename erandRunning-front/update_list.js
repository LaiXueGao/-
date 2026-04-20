const fs = require('fs');
const path = require('path');

const basePath = 'd:\\erandRunning-front\\pages\\user\\order';
const listPath = path.join(basePath, 'list.vue');
const userListPath = path.join(basePath, 'user-list.vue');

// 1. Rename existing user list.vue to user-list.vue
if (fs.existsSync(listPath) && !fs.existsSync(userListPath)) {
    fs.renameSync(listPath, userListPath);
    console.log('Renamed list.vue to user-list.vue');
}

// 2. Create the wrapper list.vue
const wrapperContent = `<template>
    <view class="container">
        <!-- 骑手版本 -->
        <delivery-order-list 
            v-if="currentRole === 'delivery'" 
            ref="deliveryList" 
            class="full-height"
        ></delivery-order-list>
        
        <!-- 用户版本 -->
        <user-order-list 
            v-else 
            ref="userList" 
            class="full-height"
        ></user-order-list>
    </view>
</template>

<script>
import DeliveryOrderList from '@/pages/delivery/orders/list.vue';
import UserOrderList from './user-list.vue';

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
            if (this.currentRole === 'delivery' && this.$refs.deliveryList && this.$refs.deliveryList.onLoad) {
                this.$refs.deliveryList.onLoad(options);
            }
            if (this.currentRole === 'user' && this.$refs.userList && this.$refs.userList.onLoad) {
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
                if (this.currentRole === 'delivery' && this.$refs.deliveryList && this.$refs.deliveryList.onLoad) {
                    this.$refs.deliveryList.onLoad(this.options);
                }
                if (this.currentRole === 'user' && this.$refs.userList && this.$refs.userList.onLoad) {
                    this.$refs.userList.onLoad(this.options);
                }
            });
        }
        
        // Pass onShow to child
        this.$nextTick(() => {
            if (this.currentRole === 'delivery' && this.$refs.deliveryList && this.$refs.deliveryList.onShow) {
                this.$refs.deliveryList.onShow();
            }
            if (this.currentRole === 'user' && this.$refs.userList && this.$refs.userList.onShow) {
                this.$refs.userList.onShow();
            }
        });
    },
    onPullDownRefresh() {
        if (this.currentRole === 'user' && this.$refs.userList && this.$refs.userList.onPullDownRefresh) {
            this.$refs.userList.onPullDownRefresh();
        } else if (this.currentRole === 'delivery' && this.$refs.deliveryList) {
            if (this.$refs.deliveryList.page) {
                this.$refs.deliveryList.page = 1;
                this.$refs.deliveryList.orderList = [];
                this.$refs.deliveryList.loadOrderList();
            }
            uni.stopPullDownRefresh();
        } else {
            uni.stopPullDownRefresh();
        }
    },
    onReachBottom() {
        if (this.currentRole === 'user' && this.$refs.userList && this.$refs.userList.onReachBottom) {
            this.$refs.userList.onReachBottom();
        } else if (this.currentRole === 'delivery' && this.$refs.deliveryList && this.$refs.deliveryList.loadMore) {
            this.$refs.deliveryList.loadMore();
        }
    }
}
</script>

<style>
.full-height {
    display: block;
    height: 100%;
}
</style>`;

fs.writeFileSync(listPath, wrapperContent, 'utf8');
console.log('Created wrapper list.vue successfully');
