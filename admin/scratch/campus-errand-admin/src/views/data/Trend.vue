<template>
  <el-card class="beautiful-card">
    <div slot="header">
      <span>周期性趋势分析</span>
    </div>
    <div style="margin-bottom: 20px;">
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" size="small"></el-date-picker>
      <el-button type="primary" size="small" style="margin-left: 10px;" @click="loadTrendData">查询分析</el-button>
    </div>
    <div ref="trendChart" style="height: 500px"></div>
  </el-card>
</template>

<script>
import { getTrendData } from '@/api/data'

export default {
  name: 'Trend',
  data() {
    return {
      dateRange: '',
      loading: false
    }
  },
  mounted() {
    this.loadTrendData()
  },
  methods: {
    async loadTrendData() {
      this.loading = true
      try {
        const params = {}
        if (this.dateRange && this.dateRange.length === 2) {
          params.startDate = this.dateRange[0]
          params.endDate = this.dateRange[1]
        }
        
        const data = await getTrendData(params)
        if (data) {
          this.initChart(data)
        }
      } catch (error) {
        this.$message.error('加载趋势数据失败')
        console.error(error)
        // 加载失败时使用默认数据
        this.initChart()
      } finally {
        this.loading = false
      }
    },
    initChart(trendData) {
      const chart = this.$echarts.init(this.$refs.trendChart)
      const chartData = trendData || {
        xAxis: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
        series: [
          { name: '订单增长率', data: [2.0, 4.9, 7.0, 23.2, 25.6, 76.7, 135.6, 162.2, 32.6, 20.0, 6.4, 3.3] },
          { name: '用户增长率', data: [2.0, 2.2, 3.3, 4.5, 6.3, 10.2, 20.3, 23.4, 23.0, 16.5, 12.0, 6.2] }
        ]
      }
      
      chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: chartData.series.map(item => item.name) },
        xAxis: { type: 'category', data: chartData.xAxis },
        yAxis: { type: 'value' },
        series: chartData.series.map((item, index) => ({
          name: item.name,
          type: index === 0 ? 'bar' : 'line',
          data: item.data,
          itemStyle: { 
            color: index === 0 ? '#722ed1' : '#eb2f96',
            borderRadius: index === 0 ? [4, 4, 0, 0] : undefined
          },
          smooth: index === 1
        }))
      })
    }
  }
}
</script>
