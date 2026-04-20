<template>
  <div class="dashboard-wrap">
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in cards" :key="item.title">
        <el-card class="beautiful-card data-card">
          <div class="card-title">{{ item.title }}</div>
          <div class="card-value">{{ item.value }}</div>
          <div class="card-desc">
            较昨日 
            <span :class="item.trend > 0 ? 'up' : 'down'">
              <i :class="item.trend > 0 ? 'el-icon-top' : 'el-icon-bottom'"></i>
              {{ Math.abs(item.trend) }}%
            </span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="24" style="margin-top: 24px;">
      <el-col :span="16">
        <el-card class="beautiful-card" header="近期订单与成交量">
          <div ref="chartOrder" style="height: 360px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="beautiful-card" header="平台活跃用户分布">
          <div ref="chartUser" style="height: 360px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getDashboardData } from '@/api/data'

export default {
  name: 'Dashboard',
  data() {
    return {
      loading: false,
      cards: [
        { title: '今日总订单数', value: '0', desc: '较昨日', trend: 0 },
        { title: '平台活跃用户', value: '0', desc: '较昨日', trend: 0 },
        { title: '今日平台营收', value: '￥0', desc: '较昨日', trend: 0 },
        { title: '待处理客诉', value: '0', desc: '较昨日', trend: 0 }
      ],
      chartOptions: null
    }
  },
  mounted() {
    this.loadDashboardData()
  },
  methods: {
    async loadDashboardData() {
      this.loading = true
      try {
        const data = await getDashboardData()
        if (data) {
          // 更新卡片数据
          if (data.cards) {
            this.cards = data.cards
          }
          // 初始化图表
          this.initCharts(data)
        }
      } catch (error) {
        this.$message.error('加载仪表盘数据失败')
        console.error(error)
        // 加载失败时使用默认数据
        this.initCharts()
      } finally {
        this.loading = false
      }
    },
    initCharts(dashboardData) {
      // 订单趋势折线图
      const myChart = this.$echarts.init(this.$refs.chartOrder)
      const orderData = dashboardData?.orderData || {
        xAxis: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        series: [
          { name: '代取件', data: [820, 932, 901, 934, 1290, 1330, 1320] },
          { name: '代买单', data: [220, 182, 191, 234, 290, 330, 310] }
        ]
      }
      
      myChart.setOption({
        tooltip: { trigger: 'axis' },
        color: ['#1890ff', '#52c41a'],
        xAxis: { type: 'category', data: orderData.xAxis },
        yAxis: { type: 'value' },
        series: orderData.series.map(item => ({
          name: item.name,
          data: item.data,
          type: 'line',
          smooth: true,
          areaStyle: { opacity: 0.1 }
        }))
      })

      // 用户占比分析饼图
      const userChart = this.$echarts.init(this.$refs.chartUser)
      const userData = dashboardData?.userData || {
        data: [
          { value: 1048, name: '接单骑手' },
          { value: 735, name: '普通学生' },
          { value: 300, name: '教职工' }
        ]
      }
      
      userChart.setOption({
        tooltip: { trigger: 'item' },
        color: ['#1890ff', '#722ed1', '#eb2f96'],
        series: [
          {
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
            label: { show: false, position: 'center' },
            data: userData.data
          }
        ]
      })
    }
  }
}
</script>

<style scoped>
.data-card {
  padding: 10px;
}
.card-title {
  color: #8c8c8c;
  font-size: 14px;
}
.card-value {
  color: #262626;
  font-size: 30px;
  font-weight: bold;
  margin: 10px 0;
}
.card-desc {
  font-size: 12px;
  color: #8c8c8c;
}
.up { color: #f5222d; }
.down { color: #52c41a; }
</style>
