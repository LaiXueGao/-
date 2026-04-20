<template>
    <view class="container">
        <user-order-list ref="userList"></user-order-list>
    </view>
</template>

<script>
import UserOrderList from '../../../components/user-order-list/user-order-list.vue';

export default {
    components: {
        UserOrderList
    },
    onLoad(options) {
        this.$nextTick(() => {
            if(this.$refs.userList && typeof this.$refs.userList.onLoad === 'function') {
                this.$refs.userList.onLoad(options);
            }
        });
    }
}
</script>

<style>
.container {
    height: 100vh;
    background-color: #F5F5F5;
}
</style>
