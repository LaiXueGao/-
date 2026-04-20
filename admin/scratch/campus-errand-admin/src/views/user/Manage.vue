<template>
  <el-card class="beautiful-card">
    <div slot="header">用户状态管理</div>
    
    <div style="margin-bottom: 20px;">
      <el-input v-model="searchPhone" placeholder="搜索手机号" style="width: 200px; margin-right: 15px;" size="small" clearable @clear="loadUsers">
        <el-button slot="append" icon="el-icon-search" @click="loadUsers"></el-button>
      </el-input>
      <el-input v-model="searchSchool" placeholder="搜索学校" style="width: 200px; margin-right: 15px;" size="small" clearable @clear="loadUsers">
        <el-button slot="append" icon="el-icon-search" @click="loadUsers"></el-button>
      </el-input>
      <el-input v-model="searchStudentId" placeholder="搜索学号" style="width: 200px; margin-right: 15px;" size="small" clearable @clear="loadUsers">
        <el-button slot="append" icon="el-icon-search" @click="loadUsers"></el-button>
      </el-input>
    </div>

    <el-table :data="users" style="width: 100%" stripe v-loading="loading">
      <el-table-column prop="id" label="用户ID" width="100"></el-table-column>
      <el-table-column prop="nickname" label="昵称" width="150"></el-table-column>
      <el-table-column prop="phone" label="手机号" width="150"></el-table-column>
      <el-table-column prop="school" label="学校"></el-table-column>
      <el-table-column prop="studentId" label="学号"></el-table-column>
      <el-table-column prop="status" label="账号状态">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
            {{ scope.row.status === 1 ? '正常' : '封禁' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template slot-scope="scope">
          <el-button v-if="scope.row.status === 1" type="danger" size="mini" @click="handleBlock(scope.row)">封禁</el-button>
          <el-button v-else type="success" size="mini" @click="handleUnblock(scope.row)">解封</el-button>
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
import { getUserList, blockUser, unblockUser } from '@/api/user'

export default {
  data() {
    return {
      loading: false,
      searchPhone: '',
      searchSchool: '',
      searchStudentId: '',
      users: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadUsers()
  },
  methods: {
    async loadUsers() {
      this.loading = true
      try {
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        if (this.searchPhone) params.phone = this.searchPhone
        if (this.searchSchool) params.school = this.searchSchool
        if (this.searchStudentId) params.studentId = this.searchStudentId

        const response = await getUserList(params)
        this.users = response.records
        this.pagination.total = response.total
      } catch (error) {
        this.$message.error('加载用户列表失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.pagination.current = page
      this.loadUsers()
    },
    async handleBlock(row) {
      try {
        await this.$confirm(`确定要封禁用户 ${row.nickname} 吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await blockUser(row.id)
        this.$message.success('封禁成功')
        this.loadUsers()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('封禁失败')
        }
      }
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
        this.loadUsers()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('解封失败')
        }
      }
    }
  }
}
</script>
