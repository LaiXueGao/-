<template>
    <view class="page-wrapper">
        <delivery-order-list ref="list" :status="queryStatus"></delivery-order-list>
    </view>
</template>
<script>
// 使用 easycom 自动引入，或者手动引入
import DeliveryOrderList from '../../../components/delivery-order-list/delivery-order-list.vue';

export default {
    components: { DeliveryOrderList },
    data() {
        return {
            queryStatus: ''
        }
    },
    onLoad(options) {
        console.log('--- 列表页 onLoad ---', options);
        if (options.status) {
            this.queryStatus = options.status;
        }

        // 动态设置标题
        const titleMap = {
            '1': '待接单广场',
            '2': '待取货清单',
            '3': '配送中订单',
            '4': '已完成历史'
        };
        if (options.status && titleMap[options.status]) {
            uni.setNavigationBarTitle({ title: titleMap[options.status] });
        } else {
            uni.setNavigationBarTitle({ title: '订单历史' });
            this.queryStatus = ''; // 确保进入历史模式
        }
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
