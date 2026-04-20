<template>
  <el-card class="beautiful-card">
    <div slot="header">系统优惠活动及卡券发放管理</div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="一键发放" name="batch">
        <el-form label-width="120px" style="max-width:500px">
          <el-form-item label="优惠券ID">
            <el-input v-model="batchForm.couponId" placeholder="输入优惠券ID"></el-input>
          </el-form-item>
          <el-form-item label="发放说明">
            <el-input v-model="batchForm.description" placeholder="例如：新用户注册福利"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleBatchIssue" :loading="batchIssuing">一键发放给所有用户</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="定向发放" name="target">
        <el-form label-width="120px" style="max-width:500px">
          <el-form-item label="优惠券ID">
            <el-input v-model="targetForm.couponId" placeholder="输入优惠券ID"></el-input>
          </el-form-item>
          <el-form-item label="目标用户ID">
            <el-input v-model="targetForm.userId" placeholder="输入单个用户ID"></el-input>
          </el-form-item>
          <el-form-item label="发放说明">
            <el-input v-model="targetForm.description" placeholder="例如：补偿优惠券"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="success" @click="handleTargetIssue" :loading="targetIssuing">定向发放给该用户</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script>
import { issueCoupons, issueCouponsBatch } from '@/api/config'

export default {
  data() {
    return {
      activeTab: 'batch',
      batchIssuing: false,
      targetIssuing: false,
      batchForm: {
        couponId: '',
        description: ''
      },
      targetForm: {
        couponId: '',
        userId: '',
        description: ''
      }
    }
  },
  methods: {
    async handleBatchIssue() {
      if (!this.batchForm.couponId) {
        this.$message.warning('请输入优惠券ID')
        return
      }

      this.$confirm('确定要将该优惠券发放给所有用户吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          this.batchIssuing = true
          await issueCouponsBatch({
            couponId: this.batchForm.couponId,
            description: this.batchForm.description
          })
          this.$message.success('一键发放成功')
          this.batchForm.couponId = ''
          this.batchForm.description = ''
        } catch (error) {
          this.$message.error('发放失败')
          console.error(error)
        } finally {
          this.batchIssuing = false
        }
      }).catch(() => {})
    },
    async handleTargetIssue() {
      if (!this.targetForm.couponId) {
        this.$message.warning('请输入优惠券ID')
        return
      }
      if (!this.targetForm.userId) {
        this.$message.warning('请输入用户ID')
        return
      }

      try {
        this.targetIssuing = true
        await issueCoupons({
          couponId: this.targetForm.couponId,
          userIds: [parseInt(this.targetForm.userId)]
        })
        this.$message.success('定向发放成功')
        this.targetForm.couponId = ''
        this.targetForm.userId = ''
        this.targetForm.description = ''
      } catch (error) {
        this.$message.error('发放失败')
        console.error(error)
      } finally {
        this.targetIssuing = false
      }
    }
  }
}
</script>
