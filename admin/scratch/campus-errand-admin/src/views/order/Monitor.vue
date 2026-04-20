<template>
  <div class="order-monitor">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="always" style="background:#409EFF; color:#fff;">
          <div slot="header"><span>今日总订单</span></div>
          <h2 style="margin:0">{{ stats.total }}</h2>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="always" style="background:#67C23A; color:#fff;">
          <div slot="header"><span>进行中订单</span></div>
          <h2 style="margin:0">{{ stats.inProgress }}</h2>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="always" style="background:#909399; color:#fff;">
          <div slot="header"><span>已完成订单</span></div>
          <h2 style="margin:0">{{ stats.completed }}</h2>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="beautiful-card" style="margin-top:20px;">
      <div slot="header" style="display:flex; justify-content:space-between; align-items:center;">
        <span>实时系统订单流监控面板</span>
        <el-button type="text" @click="loadOrders">刷新</el-button>
      </div>
      <el-table :data="orders" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="订单编号" width="150"></el-table-column>
        <el-table-column prop="serviceType" label="订单类型" width="150">
          <template slot-scope="scope">
            {{ getServiceTypeText(scope.row.serviceType) }}
          </template>
        </el-table-column>
        <el-table-column prop="runnerName" label="当前配送员" width="180">
          <template slot-scope="scope">
            {{ scope.row.runnerName || '未分配' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="220"></el-table-column>
        <el-table-column prop="status" label="订单状态" width="150">
          <template slot-scope="scope">
            <el-tag :type="getStatusColor(scope.row.status)" size="small">
              <i class="el-icon-loading" v-if="scope.row.status === 2"></i>
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top: 20px; text-align: right;"
        @current-change="handlePageChange"
        :current-page="pagination.current"
        :page-size="pagination.size"
        layout="total, prev, pager, next"
        :total="pagination.total">
      </el-pagination>
    </el-card>
  </div>
</template>

<script>
import { getOrderList, getOrderStats } from '@/api/order'

export default {
  data() {
    return {
      loading: false,
      orders: [],
      stats: {
        total: 0,
        inProgress: 0,
        completed: 0
      },
      pagination: {
        current: 1,
        size: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadOrders()
    this.loadStats()
  },
  methods: {
    async loadOrders() {
      this.loading = true
      try {
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        const response = await getOrderList(params)
        this.orders = response.records || []
        this.pagination.total = response.total || 0
      } catch (error) {
        this.$message.error('加载订单失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    async loadStats() {
      try {
        const statsRes = await getOrderStats()
        this.stats.total = statsRes.todayTotal || 0
        this.stats.inProgress = statsRes.inProgress || 0

        const completedRes = await getOrderList({ current: 1, size: 1, status: 3 })
        this.stats.completed = completedRes.total || 0
      } catch (error) {
        this.$message.error('加载统计数据失败: ' + error.message)
        console.error('加载统计失败', error)
      }
    },
    handlePageChange(page) {
      this.pagination.current = page
      this.loadOrders()
    },
    getStatusColor(status) {
      const statusMap = {
        0: 'info',
        1: 'warning',
        2: 'success',
        3: 'primary',
        4: 'danger',
        5: 'info'
      }
      return statusMap[status] || 'info'
    },
    getStatusText(status) {
      const statusMap = {
        0: '待支付',
        1: '待接单',
        2: '配送中',
        3: '已完成',
        4: '已取消',
        5: '强制取消'
      }
      return statusMap[status] || '未知'
    },
    getServiceTypeText(type) {
      const typeMap = {
        1: '帮我买',
        2: '帮我送',
        3: '帮我取',
        4: '打印',
        5: '行李代搬'
      }
      return typeMap[type] || '其他'
    }
  }
}
</script>
