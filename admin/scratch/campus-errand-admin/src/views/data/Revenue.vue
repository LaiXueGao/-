<template>
  <el-card class="beautiful-card">
    <div slot="header">
      <span>平台各项收益分析明细</span>
    </div>
    <div style="margin-bottom: 20px;">
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" size="small"></el-date-picker>
      <el-button type="primary" size="small" style="margin-left: 10px;" @click="loadRevenueData">查询分析</el-button>
    </div>
    <el-table :data="tableData" border style="width: 100%" v-loading="loading">
      <el-table-column prop="date" label="账期" width="180"></el-table-column>
      <el-table-column prop="totalIncome" label="总服务费收益 (元)"></el-table-column>
      <el-table-column prop="expense" label="运营支出 (元)"></el-table-column>
      <el-table-column prop="profit" label="净利润 (元)"></el-table-column>
      <el-table-column prop="status" label="对账状态">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === '已对账' ? 'success' : 'warning'">
            {{ scope.row.status || '未对账' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>
<script>
import { getRevenueData } from '@/api/data'

export default {
  data() {
    return {
      loading: false,
      dateRange: '',
      tableData: []
    }
  },
  mounted() {
    this.loadRevenueData()
  },
  methods: {
    async loadRevenueData() {
      this.loading = true
      try {
        const params = {}
        if (this.dateRange && this.dateRange.length === 2) {
          params.startDate = this.dateRange[0]
          params.endDate = this.dateRange[1]
        }
        
        const data = await getRevenueData(params)
        if (data && data.list) {
          this.tableData = data.list
        }
      } catch (error) {
        this.$message.error('加载收益数据失败')
        console.error(error)
        // 加载失败时使用默认数据
        this.tableData = [
          { date: '2023-11', totalIncome: 15420.50, expense: 3200.00, profit: 12220.50, status: '已对账' },
          { date: '2023-10', totalIncome: 14210.00, expense: 2800.00, profit: 11410.00, status: '已对账' },
          { date: '2023-09', totalIncome: 18000.00, expense: 4100.00, profit: 13900.00, status: '已对账' },
        ]
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
