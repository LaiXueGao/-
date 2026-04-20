<template>
  <el-card class="beautiful-card">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="客诉仲裁大厅" name="complaints">
        <el-table :data="complaints" border stripe v-loading="loading">
          <el-table-column prop="id" label="投诉ID" width="100"></el-table-column>
          <el-table-column prop="orderId" label="投诉订单" width="120"></el-table-column>
          <el-table-column prop="userId" label="投诉人ID" width="120"></el-table-column>
          <el-table-column prop="content" label="投诉内容"></el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="scope.row.status === 0 ? 'warning' : 'success'">
                {{ scope.row.status === 0 ? '待处理' : '已完成' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220">
            <template slot-scope="scope">
              <el-button 
                size="mini" 
                type="primary" 
                @click="handleProcess(scope.row)"
                :disabled="scope.row.status !== 0">
                处理投诉
              </el-button>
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
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="处理投诉" :visible.sync="dialogVisible" width="500px">
      <el-form :model="processForm" label-width="80px">
        <el-form-item label="处理结果">
          <el-input type="textarea" v-model="processForm.result" :rows="4" placeholder="请输入处理结果说明"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitProcess">确 定</el-button>
      </span>
    </el-dialog>
  </el-card>
</template>

<script>
import { getComplaintList, processComplaint } from '@/api/order'

export default {
  data() {
    return {
      activeTab: 'complaints',
      loading: false,
      complaints: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      currentComplaint: null,
      processForm: {
        result: ''
      }
    }
  },
  mounted() {
    this.loadComplaints()
  },
  methods: {
    async loadComplaints() {
      this.loading = true
      try {
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        const response = await getComplaintList(params)
        this.complaints = response.records || []
        this.pagination.total = response.total || 0
      } catch (error) {
        this.$message.error('加载投诉列表失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.pagination.current = page
      this.loadComplaints()
    },
    handleProcess(row) {
      this.currentComplaint = row
      this.processForm.result = ''
      this.dialogVisible = true
    },
    async submitProcess() {
      if (!this.processForm.result) {
        this.$message.warning('请输入处理结果')
        return
      }
      try {
        await processComplaint(this.currentComplaint.id, { result: this.processForm.result })
        this.$message.success('处理成功')
        this.dialogVisible = false
        this.loadComplaints()
      } catch (error) {
        this.$message.error('处理失败')
        console.error(error)
      }
    }
  }
}
</script>
