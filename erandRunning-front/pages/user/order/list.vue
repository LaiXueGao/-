<template>
    <view class="container">
        <!-- 骑手版本 -->
        <view class="full-height" v-if="currentRole === 'delivery'">
            <delivery-order-list ref="deliveryList"></delivery-order-list>
        </view>
        
        <!-- 用户版本 -->
        <view class="full-height" v-if="currentRole === 'user'">
            <user-order-list ref="userList"></user-order-list>
            <ai-agent></ai-agent>
        </view>
    </view>
</template>

<script>
import DeliveryOrderList from '../../../components/delivery-order-list/delivery-order-list.vue';
import UserOrderList from '../../../components/user-order-list/user-order-list.vue';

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
        this.options = options || {};
        const savedRole = uni.getStorageSync('currentRole');
        if (savedRole) {
            this.currentRole = savedRole;
        }
        
        // Disable warning for missing component name
        this.$nextTick(() => {
            if (this.currentRole === 'delivery') {
                if(this.$refs.deliveryList && typeof this.$refs.deliveryList.onLoad === 'function') this.$refs.deliveryList.onLoad(this.options);
                // Also trigger standard page lifecycle if mapped to component methods manually
                else if (this.$refs.deliveryList && this.$refs.deliveryList.loadOrderList) this.$refs.deliveryList.loadOrderList(); 
            }
            if (this.currentRole === 'user') {
                 if(this.$refs.userList && typeof this.$refs.userList.onLoad === 'function') this.$refs.userList.onLoad(this.options);
                 else if (this.$refs.userList && this.$refs.userList.loadOrderList) this.$refs.userList.loadOrderList();
            }
        });
    },
    onShow() {
        const newRole = uni.getStorageSync('currentRole') || 'user';
        if (this.currentRole !== newRole) {
            this.currentRole = newRole;
            this.$nextTick(() => {
                if (this.currentRole === 'delivery') {
                    if (this.$refs.deliveryList && typeof this.$refs.deliveryList.onLoad === 'function') this.$refs.deliveryList.onLoad(this.options);
                    else if (this.$refs.deliveryList && this.$refs.deliveryList.loadOrderList) { this.$refs.deliveryList.page = 1; this.$refs.deliveryList.orderList = []; this.$refs.deliveryList.loadOrderList(); }
                }
                if (this.currentRole === 'user') {
                    if(this.$refs.userList && typeof this.$refs.userList.onLoad === 'function') this.$refs.userList.onLoad(this.options);
                    else if (this.$refs.userList && this.$refs.userList.loadOrderList) { this.$refs.userList.switchTab(-1); }
                }
            });
        } else {
            this.$nextTick(() => {
                if (this.currentRole === 'delivery' && this.$refs.deliveryList && typeof this.$refs.deliveryList.onShow === 'function') {
                    this.$refs.deliveryList.onShow();
                } else if (this.currentRole === 'delivery' && this.$refs.deliveryList && this.$refs.deliveryList.loadOrderList) {
                    this.$refs.deliveryList.page = 1; this.$refs.deliveryList.orderList = []; this.$refs.deliveryList.loadOrderList();
                }

                if (this.currentRole === 'user' && this.$refs.userList && typeof this.$refs.userList.onShow === 'function') {
                    this.$refs.userList.onShow();
                } 
            });
        }
    },
    onPullDownRefresh() {
        if (this.currentRole === 'user' && this.$refs.userList) {
            if (typeof this.$refs.userList.onPullDownRefresh === 'function') {
                this.$refs.userList.onPullDownRefresh();
            } else if (this.$refs.userList.loadOrderList) {
                 this.$refs.userList.page = 1;
                 this.$refs.userList.noMoreData = false;
                 this.$refs.userList.loadOrderList(true);
            }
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
        if (this.currentRole === 'user' && this.$refs.userList) {
            if(typeof this.$refs.userList.onReachBottom === 'function') {
                this.$refs.userList.onReachBottom();
            } else if (!this.$refs.userList.noMoreData && !this.$refs.userList.loading && this.$refs.userList.loadOrderList) {
                this.$refs.userList.page++;
                this.$refs.userList.loadOrderList();
            }
        } else if (this.currentRole === 'delivery' && this.$refs.deliveryList) {
            if (typeof this.$refs.deliveryList.loadMore === 'function') {
                this.$refs.deliveryList.loadMore();
            }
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
