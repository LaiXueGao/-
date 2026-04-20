<template>
  <el-card class="beautiful-card">
    <div slot="header">系统平台计次费用算法配置参数调整</div>
    
    <el-table :data="feeRules" border style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="ruleName" label="规则名称" width="200"></el-table-column>
      <el-table-column prop="baseFee" label="基础费用(元)" width="120"></el-table-column>
      <el-table-column prop="distanceFee" label="距离费(元/公里)" width="150"></el-table-column>
      <el-table-column prop="weightFee" label="重量费(元/公斤)" width="150"></el-table-column>
      <el-table-column prop="platformRatio" label="平台抽成(%)" width="120"></el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180">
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

    <el-dialog title="新增计费规则" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" label-width="200px">
        <el-form-item label="规则名称">
          <el-input v-model="form.ruleName" placeholder="请输入规则名称"></el-input>
        </el-form-item>
        <el-form-item label="基础代取代寄服务费 (元)">
          <el-input-number v-model="form.baseFee" :min="0" :step="0.5"></el-input-number>
        </el-form-item>
        <el-form-item label="超距附加费 (元/公里)">
          <el-input-number v-model="form.distanceFee" :min="0" :step="0.5"></el-input-number>
        </el-form-item>
        <el-form-item label="超重续费 (元/公斤)">
          <el-input-number v-model="form.weightFee" :min="0" :step="0.5"></el-input-number>
        </el-form-item>
        <el-form-item label="平台服务费抽成比例 (%)">
          <el-input-number v-model="form.platformRatio" :min="0" :max="100" :step="1"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">保 存</el-button>
      </span>
    </el-dialog>
    
    <el-button type="primary" size="small" icon="el-icon-plus" style="margin-top: 20px;" @click="dialogVisible = true">新增计费规则</el-button>
  </el-card>
</template>

<script>
import { getFeeRules, addFeeRule } from '@/api/config'

export default {
  data() {
    return {
      loading: false,
      feeRules: [],
      dialogVisible: false,
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      form: {
        ruleName: '',
        baseFee: 0,
        distanceFee: 0,
        weightFee: 0,
        platformRatio: 10
      }
    }
  },
  mounted() {
    this.loadFeeRules()
  },
  methods: {
    async loadFeeRules() {
      this.loading = true
      try {
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        const response = await getFeeRules(params)
        this.feeRules = response.records || []
        this.pagination.total = response.total || 0
      } catch (error) {
        this.$message.error('加载计费规则失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.pagination.current = page
      this.loadFeeRules()
    },
    async submitForm() {
      if (!this.form.ruleName) {
        this.$message.warning('请输入规则名称')
        return
      }
      try {
        await addFeeRule(this.form)
        this.$message.success('保存成功')
        this.dialogVisible = false
        this.loadFeeRules()
      } catch (error) {
        this.$message.error('保存失败')
        console.error(error)
      }
    },
    formatTime(time) {
      if (!time) return ''
      return new Date(time).toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.tip { margin-left:15px; font-size:12px; color:#888; }
</style>
