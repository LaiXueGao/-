<template>
  <el-card class="beautiful-card">
    <div slot="header">黑名单管理</div>

    <el-table :data="list" style="width: 100%" border v-loading="loading">
      <el-table-column prop="id" label="用户ID" width="100"></el-table-column>
      <el-table-column prop="nickname" label="昵称" width="150"></el-table-column>
      <el-table-column prop="phone" label="手机号" width="150"></el-table-column>
      <el-table-column prop="school" label="学校"></el-table-column>
      <el-table-column prop="studentId" label="学号"></el-table-column>
      <el-table-column prop="updateTime" label="封禁时间"></el-table-column>
      <el-table-column label="操作" width="150">
        <template slot-scope="scope">
          <el-button type="success" size="mini" @click="handleUnblock(scope.row)">解封</el-button>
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
  </el-card>
</template>

<script>
import { getBlacklist, unblockUser } from '@/api/user'

export default {
  data() {
    return {
      loading: false,
      list: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadBlacklist()
  },
  methods: {
    async loadBlacklist() {
      this.loading = true
      try {
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        const response = await getBlacklist(params)
        this.list = response.records
        this.pagination.total = response.total
      } catch (error) {
        this.$message.error('加载黑名单失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.pagination.current = page
      this.loadBlacklist()
    },
    async handleUnblock(row) {
      try {
        await this.$confirm(`确定要解封用户 ${row.nickname} 吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        })
        await unblockUser(row.id)
        this.$message.success('解封成功')
        this.loadBlacklist()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('解封失败')
        }
      }
    }
  }
}
</script>
