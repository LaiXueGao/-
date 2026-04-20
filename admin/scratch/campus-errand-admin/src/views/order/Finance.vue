<template>
  <el-card class="beautiful-card">
    <div slot="header">
      <span>系统交易详细明细查询</span>
    </div>
    <div style="margin-bottom:20px;">
      <el-form :inline="true">
        <el-form-item label="交易类型">
          <el-select v-model="type" size="small" placeholder="请选择" @change="loadRecords">
            <el-option label="所有" :value="null"></el-option>
            <el-option label="收入" :value="1"></el-option>
            <el-option label="支出" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="small" icon="el-icon-search" @click="loadRecords">搜索账单</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <el-table :data="records" border v-loading="loading">
      <el-table-column prop="id" label="流水ID" width="100"></el-table-column>
      <el-table-column prop="userId" label="用户ID" width="120"></el-table-column>
      <el-table-column prop="amount" label="金额" width="120">
        <template slot-scope="scope">
          <span :style="{color: scope.row.type === 1 ? '#52c41a' : '#f5222d', fontWeight: 'bold'}">
            {{ scope.row.type === 1 ? '+' : '-' }}{{ scope.row.amount }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="type" label="类型" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.type === 1 ? 'success' : 'danger'">
            {{ scope.row.type === 1 ? '收入' : '支出' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="说明"></el-table-column>
      <el-table-column prop="createdAt" label="时间" width="180">
        <template slot-scope="scope">
          {{ formatTime(scope.row.createdAt) }}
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
</template>

<script>
import { getWalletLogs } from '@/api/finance'

export default {
  data(){
    return {
      loading: false,
      type: null,
      records: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadRecords()
  },
  methods: {
    async loadRecords() {
      this.loading = true
      try {
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        if (this.type !== null) {
          params.type = this.type
        }
        const response = await getWalletLogs(params)
        this.records = response.records || []
        this.pagination.total = response.total || 0
      } catch (error) {
        this.$message.error('加载账单失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.pagination.current = page
      this.loadRecords()
    },
    formatTime(time) {
      if (!time) return ''
      return new Date(time).toLocaleString('zh-CN')
    }
  }
}
</script>
