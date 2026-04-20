<template>
  <el-card class="beautiful-card">
    <div slot="header" style="display: flex; justify-content: space-between; align-items: center;">
      <span>配送员身份认证审核</span>
      <el-radio-group v-model="status" size="small" @change="loadAuditList">
        <el-radio-button label="pending">待审核</el-radio-button>
        <el-radio-button label="approved">已通过</el-radio-button>
        <el-radio-button label="rejected">已驳回</el-radio-button>
      </el-radio-group>
    </div>
    
    <el-table :data="tableData" border style="width: 100%" v-loading="loading">
      <el-table-column prop="createdAt" label="提交时间" width="160"></el-table-column>
      <el-table-column prop="realName" label="姓名" width="120"></el-table-column>
      <el-table-column prop="studentId" label="学号"></el-table-column>
      <el-table-column prop="phone" label="联系电话"></el-table-column>
      <el-table-column prop="idCard" label="身份证号"></el-table-column>
      <el-table-column label="审核资料">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="viewDetail(scope.row)">查看证件</el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" v-if="status === 'pending'">
        <template slot-scope="scope">
          <el-button type="success" size="mini" @click="approve(scope.row)">通过</el-button>
          <el-button type="danger" size="mini" @click="reject(scope.row)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="margin-top: 20px; text-align: center;">
      <el-pagination
        @current-change="handlePageChange"
        :current-page="pagination.current"
        :page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next">
      </el-pagination>
    </div>

    <el-dialog title="证件详情" :visible.sync="dialogVisible" width="400px">
      <div style="text-align: center;">
        <img v-if="currentRow.idCardImage" :src="currentRow.idCardImage" style="width: 100%; border-radius: 8px;" alt="身份证预览">
        <p v-else>暂无证件图片</p>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">关闭</el-button>
      </span>
    </el-dialog>
  </el-card>
</template>

<script>
import { getAuditList, passAudit, rejectAudit } from '@/api/user'

export default {
  data() {
    return {
      loading: false,
      status: 'pending',
      dialogVisible: false,
      currentRow: {},
      tableData: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadAuditList()
  },
  methods: {
    async loadAuditList() {
      this.loading = true
      try {
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        const response = await getAuditList(params)
        
        let filteredRecords = response.records
        if (this.status === 'pending') {
          filteredRecords = filteredRecords.filter(item => item.status === 1)
        } else if (this.status === 'approved') {
          filteredRecords = filteredRecords.filter(item => item.status === 2)
        } else if (this.status === 'rejected') {
          filteredRecords = filteredRecords.filter(item => item.status === 3)
        }
        
        this.tableData = filteredRecords
        this.pagination.total = response.total
      } catch (error) {
        this.$message.error('加载审核列表失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.pagination.current = page
      this.loadAuditList()
    },
    viewDetail(row) {
      this.currentRow = row
      this.dialogVisible = true
    },
    async approve(row) {
      try {
        await this.$confirm(`确定要通过 ${row.realName} 的审核吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'success'
        })
        await passAudit(row.id)
        this.$message.success('审核已通过')
        this.loadAuditList()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('操作失败')
        }
      }
    },
    async reject(row) {
      try {
        const { value } = await this.$prompt('请输入驳回原因', '提示', {
          confirmButtonText: '确定驳回',
          cancelButtonText: '取消',
        })
        await rejectAudit(row.id, { reason: value })
        this.$message.warning('已驳回: ' + row.realName + '，原因: ' + value)
        this.loadAuditList()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('操作失败')
        }
      }
    }
  }
}
</script>
